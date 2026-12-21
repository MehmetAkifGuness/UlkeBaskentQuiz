"""Validate requirement/prompt/source/acceptance links without executing tests."""
from pathlib import Path
import json
import re
import sys

ROOT = Path(__file__).resolve().parents[2]


def require(condition, message):
    if not condition:
        raise ValueError(message)


def local_path(name):
    path = (ROOT / name).resolve()
    require(path.is_relative_to(ROOT) and path.is_file(), "Missing/unsafe path: " + name)
    return path


def verify():
    data = json.loads(local_path("docs/requirements/traceability.json").read_text(encoding="utf-8"))
    mapping = json.loads(local_path("docs/pdd/rebuild/reference/source-map.json").read_text(encoding="utf-8"))
    modules = {m["prompt"]: m for m in mapping["modules"]}
    rows = data["requirements"]
    identifiers = {f"M-{i:02}" for i in range(1, 10)} | {f"C-{i:02}" for i in range(1, 9)}
    require(len(rows) == len(identifiers) and {r["id"] for r in rows} == identifiers,
            "Requirement coverage differs")
    scenarios = set()
    for row in rows:
        require(row["title"] and row["sources"] and row["scenarios"], "Incomplete requirement")
        for name in row["sources"]:
            local_path(name)
        require(set(row["prompts"]) <= modules.keys(), "Unknown development prompt")
        if row["id"].startswith("M-"):
            require(row["prompts"], "Missing mobile development link")
            require(set(row["prompts"]) == {m["prompt"] for m in modules.values()
                                            if row["id"] in m["requirements"]}, "Prompt mapping differs")
        else:
            require(not row["prompts"], "Web/CI must remain outside mobile development prompts")
        for scenario in row["scenarios"]:
            require(scenario["id"] not in scenarios, "Duplicate acceptance ID")
            scenarios.add(scenario["id"])
            require(all(scenario.get(k, "").strip() for k in ["given", "when", "then"]),
                    "Incomplete acceptance scenario")
            require(scenario["checks"] or scenario["manual_record"], "Acceptance has no evidence link")
            if scenario["manual_record"]:
                local_path(scenario["manual_record"])
            for check in scenario["checks"]:
                path = local_path(check["path"])
                require(path.relative_to(ROOT).as_posix().startswith("DunyaUlkeleri/"),
                        "Checks must reside in backend")
                selector = check.get("selector")
                if selector:
                    text = path.read_text(encoding="utf-8")
                    require(re.search(r"\b(?:class|def)\s+" + re.escape(selector) + r"\b", text),
                            "Missing class/function: " + selector)
    return {"status": "PASS", "requirements": len(rows), "prompts": len(modules),
            "scenarios": len(scenarios), "execution": "NOT_RUN_BY_THIS_CHECK"}


if __name__ == "__main__":
    try:
        print(json.dumps(verify()))
    except (ValueError, OSError, KeyError) as error:
        print(json.dumps({"status": "FAIL", "error": str(error)}))
        sys.exit(1)
