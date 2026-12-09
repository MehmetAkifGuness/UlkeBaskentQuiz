"""CLI: requirements -> real model plan -> real API assertions -> model analysis -> report."""
import argparse
from datetime import datetime, timezone
import json
import os
from pathlib import Path
import time
from llm_client import generate_plan, analyze_results
from runner import run_scenario
from scenario_schema import local_base


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--requirements", required=True)
    parser.add_argument("--base-url", required=True)
    parser.add_argument("--output", required=True)
    args = parser.parse_args()
    output = Path(args.output)
    output.mkdir(parents=True, exist_ok=True)
    report = {"startedAt": datetime.now(timezone.utc).isoformat(),
              "model": os.environ.get("LLM_MODEL"), "passed": False, "results": []}
    started = time.monotonic()
    try:
        base = local_base(args.base_url)
        username = os.environ.get("AGENT_TEST_USERNAME", "")
        password = os.environ.get("AGENT_TEST_PASSWORD", "")
        if not username or not password:
            raise ValueError("Isolated test account environment is required")
        requirements = Path(args.requirements).read_text(encoding="utf-8")
        if len(requirements) > 12000:
            raise ValueError("Requirements exceed size limit")
        scenarios = generate_plan(requirements)
        report["scenarios"] = scenarios
        for scenario in scenarios:
            try:
                report["results"].append(run_scenario(scenario, base, username, password))
            except Exception as error:
                # Only assertion messages are included; network errors may contain private response data.
                message = str(error) if isinstance(error, AssertionError) else type(error).__name__
                report["results"].append({"id": scenario["id"], "requirementId": scenario["requirementId"],
                                          "action": scenario["action"], "passed": False, "error": message})
        report["analysis"] = analyze_results(report["results"])
        report["passed"] = bool(report["results"]) and all(row["passed"] for row in report["results"])
    except Exception as error:
        report["error"] = type(error).__name__
        if isinstance(error, ValueError):
            report["validationError"] = str(error)
    report["durationSeconds"] = round(time.monotonic() - started, 2)
    (output / "report.json").write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    (output / "report.md").write_text(
        "# LLM test agent report\n\n```json\n" + json.dumps(report, ensure_ascii=False, indent=2) + "\n```\n",
        encoding="utf-8")
    print("AI agent: " + ("PASS" if report["passed"] else "FAIL"))
    return 0 if report["passed"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
