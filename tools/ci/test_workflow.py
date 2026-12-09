"""Local contract checks; these do not claim to have executed GitHub Actions."""
from pathlib import Path
import unittest
import yaml

ROOT = Path(__file__).resolve().parents[2]


class WorkflowGateTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.workflow = yaml.load((ROOT / ".github/workflows/ci.yml").read_text(encoding="utf-8"),
                                 Loader=yaml.BaseLoader)
        cls.jobs = cls.workflow["jobs"]

    def ancestors(self, name):
        result = set()
        pending = [name]
        while pending:
            job = pending.pop()
            needs = self.jobs[job].get("needs", [])
            if isinstance(needs, str):
                needs = [needs]
            for dependency in needs:
                self.assertIn(dependency, self.jobs)
                if dependency not in result:
                    result.add(dependency)
                    pending.append(dependency)
        return result

    def test_ordered_stages_are_required(self):
        for before, after in [("unit", "integration"), ("integration", "e2e"),
                              ("e2e", "ai_agent"), ("ai_agent", "deploy")]:
            with self.subTest(stage=after):
                self.assertIn(before, self.ancestors(after))

    def test_release_gate_is_the_actual_deploy_dependency_on_every_branch(self):
        self.assertIn("release_gate", self.jobs)
        self.assertEqual(self.jobs["deploy"]["needs"], ["release_gate"])
        self.assertEqual(set(self.jobs["release_gate"]["needs"]),
                         {"unit", "integration", "e2e", "ai_agent", "flutter"})
        self.assertNotIn("if", self.jobs["release_gate"])

    def test_job_environment_uses_only_supported_contexts(self):
        for job in self.jobs.values():
            self.assertNotRegex(str(job.get("env", {})), r"\$\{\{\s*runner\.")

    def test_each_failed_or_skipped_gate_prevents_deploy(self):
        dependencies = self.ancestors("deploy")
        for gate in ["unit", "integration", "e2e", "ai_agent", "flutter"]:
            with self.subTest(gate=gate):
                self.assertIn(gate, dependencies)
                self.assertNotIn("always()", self.jobs[gate].get("if", ""))
                self.assertNotEqual(self.jobs[gate].get("continue-on-error"), "true")
                for step in self.jobs[gate]["steps"]:
                    self.assertNotEqual(step.get("continue-on-error"), "true")
        self.assertNotIn("always()", self.jobs["deploy"].get("if", ""))
        self.assertIn("refs/heads/main", self.jobs["deploy"]["if"])
        self.assertEqual(self.jobs["deploy"]["environment"], "production")

    def test_every_test_stage_saves_evidence_on_failure(self):
        for name in ["unit", "integration", "e2e", "ai_agent", "flutter"]:
            artifacts = [s for s in self.jobs[name]["steps"]
                         if s.get("uses", "").startswith("actions/upload-artifact@")]
            self.assertTrue(artifacts, name)
            self.assertTrue(all(s.get("if") == "always()" for s in artifacts), name)


if __name__ == "__main__":
    unittest.main()
