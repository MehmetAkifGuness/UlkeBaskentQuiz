"""Refresh existing mobile/backend inputs without adding development prompts."""
from pathlib import Path
import hashlib
import json
import shutil
import zipfile

from validate_pdd import verify

ROOT = Path(__file__).resolve().parents[2]
PACKAGE = ROOT / "docs/pdd/rebuild"


def write_json(path, data):
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def refresh():
    migrations = ROOT / "DunyaUlkeleri/src/main/resources/db/migration"
    shutil.copytree(migrations, PACKAGE / "reference/migrations", dirs_exist_ok=True)
    contracts_path = PACKAGE / "reference/contracts.json"
    contracts = json.loads(contracts_path.read_text(encoding="utf-8"))
    entities = ROOT / "DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity"
    for name in contracts["entity_mapping_reference"]:
        contracts["entity_mapping_reference"][name] = (entities / (name + ".java")).read_text(encoding="utf-8")
    write_json(contracts_path, contracts)

    baseline_path = PACKAGE / "reference/baseline.json"
    baseline = json.loads(baseline_path.read_text(encoding="utf-8"))
    sources = []
    for directory in ["DunyaUlkeleri/src/main", "dunya_ulkeleri_flutter/lib"]:
        sources.extend(p for p in (ROOT / directory).rglob("*")
                       if p.is_file() and p.name != "WebEntryController.java")
    baseline["includes_local_uncommitted_fixes"] = True
    baseline["fingerprint_format"] = "sha256-lf"
    baseline["source_fingerprints"] = [
        {"path": p.relative_to(ROOT).as_posix(),
         "sha256": hashlib.sha256(p.read_bytes().replace(b"\r\n", b"\n")).hexdigest()}
        for p in sorted(sources)
    ]
    write_json(baseline_path, baseline)

    manifest = {"scope": "Flutter mobile and Java backend development", "steps": 17, "files": {}}
    for path in sorted(PACKAGE.rglob("*")):
        if path.is_file() and path.name != "manifest.json":
            data = path.read_bytes()
            if path.suffix != ".zip":
                normalized = data.replace(b"\r\n", b"\n")
                if normalized != data:
                    path.write_bytes(normalized)
                data = normalized
            manifest["files"][path.relative_to(PACKAGE).as_posix()] = {
                "bytes": len(data), "sha256": hashlib.sha256(data).hexdigest()
            }
    write_json(PACKAGE / "manifest.json", manifest)
    result = verify(PACKAGE, ROOT)
    with zipfile.ZipFile(ROOT / "docs/pdd/dunya-pusulasi-rebuild.zip", "w", zipfile.ZIP_DEFLATED) as archive:
        for name in [*manifest["files"], "manifest.json"]:
            archive.write(PACKAGE / name, name)
    print(json.dumps(result))


if __name__ == "__main__":
    refresh()
