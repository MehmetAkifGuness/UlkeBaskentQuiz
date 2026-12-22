"""Check development inputs and source links; does not certify an AI rebuild."""
from pathlib import Path, PurePosixPath
import argparse
import hashlib
import json
import re
import sys
import zipfile

PROJECT = Path(__file__).resolve().parents[2]


def require(condition, message):
    if not condition:
        raise ValueError(message)


def contained(root, relative):
    path = PurePosixPath(relative)
    require(not path.is_absolute() and ".." not in path.parts
            and ":" not in relative and "\\" not in relative, "Unsafe path: " + relative)
    result = (root / relative).resolve()
    require(result.is_relative_to(root), "Outside root: " + relative)
    return result


def verify(package, project):
    def read(name):
        return json.loads(contained(package, name).read_text(encoding="utf-8"))

    manifest = read("manifest.json")
    expected = manifest["files"]
    actual = {p.relative_to(package).as_posix() for p in package.rglob("*")
              if p.is_file() and p.name != "manifest.json"}
    require(actual == set(expected), "Package files differ from manifest")
    require(manifest["steps"] == 17, "Wrong manifest scope")
    for relative, info in expected.items():
        path = contained(package, relative)
        require(path.name not in {".env", ".flutter-plugins-dependencies", "local.properties"}
                and path.suffix not in {".jks", ".p12", ".pem"}
                and not {".dart_tool", ".gradle", ".kotlin", "build", "node_modules", "__pycache__"}
                .intersection(path.parts), "Private/generated input: " + relative)
        data = path.read_bytes()
        require(len(data) == info["bytes"] and hashlib.sha256(data).hexdigest() == info["sha256"],
                "Input mismatch: " + relative)
    stages = read("sequence.json")
    modules = read("reference/source-map.json")["modules"]
    require([s["id"] for s in stages] == list(range(17)), "Order must be 00..16")
    require(len({s["file"] for s in stages}) == 17, "Duplicate prompt file")
    require([m["prompt"] for m in modules] == [f"PDD-{i:02}" for i in range(17)],
            "Source map order differs")
    for index, (stage, module) in enumerate(zip(stages, modules)):
        require(stage["depends_on"] == ([] if index == 0 else [index - 1]), "Broken dependency")
        text = contained(package, stage["file"]).read_text(encoding="utf-8")
        require(all(s in text for s in ["## Amaç", "## Bağımlılık", "## Girdiler",
                                       "## Uygulama", "## Oluşan dosyalar"]), "Incomplete prompt")
        require(not re.search(r"\btest\w*\b|JUnit|Selenium|TypeScript|dunya_ulkeleri_web|src/e2e",
                              text, re.I), "Out-of-scope prompt: " + stage["file"])
        require(len(stage["inputs"]) == len(set(stage["inputs"])), "Duplicate input")
        for name in stage["inputs"]:
            require(contained(package, name).is_file(), "Missing input: " + name)
        require(module["outputs"], "Missing source outputs")
        for name in module["outputs"]:
            require(name.startswith(("DunyaUlkeleri/src/main/", "dunya_ulkeleri_flutter/"))
                    or name in {"DunyaUlkeleri/pom.xml", "docs/pdd/README.md"},
                    "Out-of-scope source: " + name)
            require("/test/" not in name and "/e2e/" not in name, "Test in source map")
            require(contained(project, name).is_file(), "Missing source: " + name)
    screens = read("reference/screens.json")
    assigned = [name for stage in stages for name in stage["screens"]]
    require(len(screens) == len(assigned) == len(set(assigned)) == 23, "Screen coverage")
    require(set(assigned) == {s["screen"] for s in screens}, "Unknown screen")
    contracts = read("reference/contracts.json")
    require(len(contracts["dto_declarations"]) == 38, "DTO coverage")
    require(len(contracts["controller_declarations"]) == 8, "Controller coverage")
    tables = set()
    for sql in (package / "reference/migrations").rglob("*.sql"):
        tables.update(re.findall(r"CREATE TABLE\s+(?:IF NOT EXISTS\s+)?([a-z_]+)",
                                 sql.read_text(encoding="utf-8"), re.I))
    for source in contracts["entity_mapping_reference"].values():
        tables.update(re.findall(r'@(?:Table|CollectionTable|JoinTable)\s*\(\s*name\s*=\s*"([^"]+)"',
                                 source))
    require(len(tables) == 15, "Schema table coverage")
    assets = read("reference/assets-manifest.json")
    require(len(assets) == 26, "Asset coverage")
    with zipfile.ZipFile(package / "reference/assets.zip") as archive:
        require(set(archive.namelist()) == {a["path"] for a in assets}, "Asset members differ")
        for entry in assets:
            contained(package, entry["path"])
            require(entry["path"].startswith("assets/"), "Invalid asset path")
            data = archive.read(entry["path"])
            require(len(data) == entry["bytes"]
                    and hashlib.sha256(data).hexdigest() == entry["sha256"], "Asset mismatch")
        require(len(json.loads(archive.read("assets/countries/country_catalog.json"))) == 195,
                "Country catalog coverage")
    baseline = read("reference/baseline.json")
    for entry in baseline["source_fingerprints"]:
        path = contained(project, entry["path"])
        data = path.read_bytes()
        if baseline.get("fingerprint_format") == "sha256-lf":
            data = data.replace(b"\r\n", b"\n")
        require(hashlib.sha256(data).hexdigest() == entry["sha256"],
                "Source changed: " + entry["path"])
    for path in package.rglob("*.md"):
        for link in re.findall(r"\]\(([^)]+)\)", path.read_text(encoding="utf-8")):
            if "://" not in link and not link.startswith("#"):
                require((path.parent / link.split("#")[0]).resolve().is_file(),
                        "Broken link: " + link)
    return {"status": "PASS", "steps": 17, "screens": 23, "dto_types": 38,
            "controllers": 8, "tables": 15, "countries": 195, "assets": 26,
            "package_files": len(expected), "independent_rebuild": "NOT_EXECUTED_BY_THIS_CHECK"}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project-root", type=Path, default=PROJECT)
    parser.add_argument("--package", type=Path, default=PROJECT / "docs/pdd/rebuild")
    args = parser.parse_args()
    try:
        print(json.dumps(verify(args.package.resolve(), args.project_root.resolve())))
    except (ValueError, OSError, KeyError, zipfile.BadZipFile) as error:
        print(json.dumps({"status": "FAIL", "error": str(error)}, ensure_ascii=True))
        sys.exit(1)
