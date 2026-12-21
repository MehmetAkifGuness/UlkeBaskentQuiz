import json
import os
from pathlib import Path
import subprocess
import sys
import unittest
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from threading import Thread
from unittest.mock import patch

AGENT_DIR = Path(__file__).resolve().parents[4] / "tools" / "ai-test-agent"
sys.path.insert(0, str(AGENT_DIR))

from scenario_schema import validate_plan, local_base
from runner import run_scenario
from llm_client import generate_plan, analyze_results


def plan(action="profile", status=200):
    actions = [action] + [x for x in ["dictionary", "login_valid", "profile"] if x != action][:2]
    return {"scenarios": [
        {"id": f"s{i}", "requirementId": "M-06" if item == "dictionary" else "M-07", "action": item,
         "expectedStatus": status, "reason": "Verify a requirement"}
        for i, item in enumerate(actions)
    ]}


class AgentValidationTest(unittest.TestCase):
    def test_valid_plan_is_preserved(self):
        self.assertEqual(validate_plan(plan()), plan()["scenarios"])

    def test_empty_unknown_duplicate_and_invalid_status_are_rejected(self):
        for value in [{"scenarios": []}, plan("shell"), plan(status=True), plan(status=999)]:
            with self.subTest(value=value), self.assertRaises(ValueError):
                validate_plan(value)
        value = plan()
        value["scenarios"][1]["id"] = "s0"
        with self.assertRaises(ValueError):
            validate_plan(value)

    def test_duplicate_actions_wrong_requirement_and_excess_scenarios_are_rejected(self):
        values = []
        duplicate = plan()
        duplicate["scenarios"][1]["action"] = duplicate["scenarios"][0]["action"]
        values.append(duplicate)
        wrong = plan()
        wrong["scenarios"][1]["requirementId"] = "M-07"
        values.append(wrong)
        too_many = plan()
        too_many["scenarios"] *= 3
        for index, row in enumerate(too_many["scenarios"]):
            row["id"] = str(index)
        values.append(too_many)
        for value in values:
            with self.subTest(value=value), self.assertRaises(ValueError):
                validate_plan(value)

    def test_remote_urls_credentials_and_paths_are_rejected(self):
        for url in ["https://example.com", "http://user:pass@localhost", "http://localhost/api",
                    "http://localhost/?token=secret", "http://localhost/#secret"]:
            with self.subTest(url=url), self.assertRaises(ValueError):
                local_base(url)
        self.assertEqual(local_base("http://127.0.0.1:8080/"), "http://127.0.0.1:8080")

    def test_model_is_required_and_invalid_json_is_failure(self):
        with patch.dict("os.environ", {}, clear=True), self.assertRaises(ValueError):
            generate_plan("requirements")
        with patch("llm_client.chat", return_value="not json"), self.assertRaises(ValueError):
            generate_plan("requirements")

    def test_model_cannot_weaken_the_required_http_expectation(self):
        with self.assertRaises(ValueError):
            validate_plan(plan("protected_without_token", 200))

    def test_analysis_cannot_misstate_the_observed_result_counts(self):
        rows = [{"id": "s1", "passed": True, "actualStatus": 401}]
        invented = {"summary": "Everything returned 200", "passedCount": 0,
                    "failedCount": 1, "nextChecks": {"s1": "check_auth_session"}}
        with patch("llm_client.chat", return_value=json.dumps(invented)):
            with self.assertRaises(ValueError):
                analyze_results(rows)

    def test_runner_checks_real_profile_content_and_expected_status(self):
        class Handler(BaseHTTPRequestHandler):
            def do_POST(self):
                self.rfile.read(int(self.headers.get("Content-Length", "0")))
                self.send_response(200)
                self.end_headers()
                self.wfile.write(b'{"token":"test-token"}')

            def do_GET(self):
                self.send_response(200)
                self.end_headers()
                self.wfile.write(b'{"username":"different-user"}')

            def log_message(self, *args):
                pass

        server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        thread = Thread(target=server.serve_forever, daemon=True)
        thread.start()
        try:
            base = f"http://127.0.0.1:{server.server_port}"
            optimized = subprocess.run(
                [sys.executable, "-O", "-c",
                 "from runner import run_scenario; "
                 f"run_scenario({plan()['scenarios'][0]!r}, {base!r}, 'expected-user', 'test-password')"],
                cwd=AGENT_DIR,
                env={**os.environ, "PYTHONOPTIMIZE": "1"}, capture_output=True, timeout=10)
            self.assertNotEqual(optimized.returncode, 0, "Optimized Python must still enforce assertions")
            with self.assertRaises(AssertionError):
                run_scenario(plan()["scenarios"][0], base, "expected-user", "test-password")
            with self.assertRaises(AssertionError):
                run_scenario(plan("login_valid", 403)["scenarios"][0], base, "name", "test-password")
        finally:
            server.shutdown()
            server.server_close()
            thread.join()


if __name__ == "__main__":
    unittest.main()
