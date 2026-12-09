"""Execute only the extracted health function with a stub curl, never the deploy script."""
import os
from pathlib import Path
import re
import shutil
import subprocess
import unittest

ROOT = Path(__file__).resolve().parents[2]


class DeployHealthTest(unittest.TestCase):
    def check_health(self, api, web, argument=""):
        source = (ROOT / "deploy/server-deploy.sh").read_text(encoding="utf-8")
        match = re.search(r"health_ok\(\) \{\n.*?\n\}", source, re.S)
        self.assertIsNotNone(match)
        bash = r"C:\Program Files\Git\bin\bash.exe" if os.name == "nt" else shutil.which("bash")
        self.assertTrue(bash)
        stub = ('curl() { if [[ "$*" == *"/web/index.html"* ]]; then printf "%s" "$WEB"; '
                'else printf "%s" "$API"; fi; }; sleep() { :; };\n')
        result = subprocess.run([bash, "-c", stub + match.group(0) + "\nhealth_ok " + argument],
                                env={**os.environ, "API": api, "WEB": web}, capture_output=True, timeout=10)
        return result.returncode

    def test_healthy_api_and_web_pass(self):
        self.assertEqual(self.check_health("401", "200"), 0)

    def test_api_failure_blocks_release(self):
        self.assertNotEqual(self.check_health("500", "200"), 0)

    def test_missing_web_blocks_release(self):
        self.assertNotEqual(self.check_health("401", "404"), 0)

    def test_rollback_can_verify_a_previous_api_only_release(self):
        self.assertEqual(self.check_health("401", "404", "false"), 0)


if __name__ == "__main__":
    unittest.main()
