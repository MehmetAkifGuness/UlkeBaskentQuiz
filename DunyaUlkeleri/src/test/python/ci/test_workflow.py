"""Local contract checks; these do not claim to have executed GitHub Actions."""
from pathlib import Path
import json
import unittest
import yaml
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[5]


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
                         {"unit", "integration", "e2e", "ai_agent"})
        self.assertNotIn("if", self.jobs["release_gate"])

    def test_job_environment_uses_only_supported_contexts(self):
        for job in self.jobs.values():
            self.assertNotRegex(str(job.get("env", {})), r"\$\{\{\s*runner\.")

    def test_ci_contract_matches_actual_workflow(self):
        contract = json.loads((ROOT / "DunyaUlkeleri/src/test/resources/ci-contract.json")
                              .read_text(encoding="utf-8"))
        self.assertEqual(set(contract["jobs"]), set(self.jobs))
        self.assertEqual(set(contract["release_requires"]),
                         set(self.jobs["release_gate"]["needs"]))
        self.assertEqual(contract["deploy_requires"], self.jobs["deploy"]["needs"])
        for before, after in zip(contract["test_chain"], contract["test_chain"][1:]):
            self.assertIn(before, self.ancestors(after))

    def test_web_package_tests_are_required_by_the_unit_stage(self):
        self.assertNotIn("flutter", self.jobs)
        steps = [step for step in self.jobs["unit"]["steps"]
                 if step.get("working-directory") == "DunyaUlkeleri"
                 and "node --test" in step.get("run", "")]
        self.assertEqual(len(steps), 1)
        self.assertIn("node --test", steps[0]["run"])
        self.assertIn("src/test/web/*.test.cjs", steps[0]["run"])
        package = json.loads((ROOT / "DunyaUlkeleri/package.json").read_text(encoding="utf-8"))
        self.assertIn("src/test/web/*.test.cjs", package["scripts"]["test"])
        self.assertNotEqual(steps[0].get("continue-on-error"), "true")
        pom = (ROOT / "DunyaUlkeleri/pom.xml").read_text(encoding="utf-8")
        self.assertIn("**/*WebE2ETest.java", pom)
        namespace = {"m": "http://maven.apache.org/POM/4.0.0"}
        model = ET.fromstring(pom)
        self.assertEqual(model.findall(".//m:testSourceDirectory", namespace), [])
        self.assertEqual(model.findall(".//m:testOutputDirectory", namespace), [])
        self.assertIn("**/e2e/**", pom)
        test_package = ROOT / "DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e"
        self.assertTrue((test_package / "AiAgentE2ETest.java").is_file())
        self.assertTrue(list(test_package.glob("*WebE2ETest.java")))
        self.assertFalse((ROOT / "DunyaUlkeleri/src/e2e").exists())
        selenium = [d for d in model.findall("m:dependencies/m:dependency", namespace)
                    if d.findtext("m:artifactId", namespaces=namespace) == "selenium-java"]
        self.assertEqual(len(selenium), 1)
        self.assertEqual(selenium[0].findtext("m:scope", namespaces=namespace), "test")

    def test_each_failed_or_skipped_gate_prevents_deploy(self):
        dependencies = self.ancestors("deploy")
        for gate in ["unit", "integration", "e2e", "ai_agent"]:
            with self.subTest(gate=gate):
                self.assertIn(gate, dependencies)
                self.assertNotIn("always()", self.jobs[gate].get("if", ""))
                self.assertNotEqual(self.jobs[gate].get("continue-on-error"), "true")
                for step in self.jobs[gate]["steps"]:
                    self.assertNotEqual(step.get("continue-on-error"), "true")
        self.assertNotIn("always()", self.jobs["deploy"].get("if", ""))
        self.assertIn("refs/heads/main", self.jobs["deploy"]["if"])
        self.assertEqual(self.jobs["deploy"]["environment"], "production")

    def test_all_maven_stages_have_node_for_the_typescript_build(self):
        for name in ["unit", "integration", "e2e", "ai_agent"]:
            node = [s for s in self.jobs[name]["steps"]
                    if s.get("uses", "").startswith("actions/setup-node@")]
            self.assertEqual(len(node), 1, name)
            self.assertEqual(node[0]["with"]["node-version"], "24", name)

    def test_every_test_stage_saves_evidence_on_failure(self):
        for name in ["unit", "integration", "e2e", "ai_agent"]:
            artifacts = [s for s in self.jobs[name]["steps"]
                         if s.get("uses", "").startswith("actions/upload-artifact@")]
            self.assertTrue(artifacts, name)
            self.assertTrue(all(s.get("if") == "always()" for s in artifacts), name)


if __name__ == "__main__":
    unittest.main()
