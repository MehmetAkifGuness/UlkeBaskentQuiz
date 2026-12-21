"""Validate model plans and constrain test traffic to a local environment."""
from urllib.parse import urlsplit

ACTIONS = {"login_valid", "login_invalid", "protected_without_token",
           "dictionary", "profile", "logout_revocation"}
REQUIREMENTS = {"M-06", "M-07", "C-06"}
REQUIRED_STATUS = {action: (401 if action in {
    "login_invalid", "protected_without_token", "logout_revocation"} else 200) for action in ACTIONS}
REQUIRED_REQUIREMENT = {action: "M-06" if action == "dictionary" else "M-07" for action in ACTIONS}
PLAN_SCHEMA = {
    "type": "object", "required": ["scenarios"], "additionalProperties": False,
    "properties": {"scenarios": {"type": "object", "minProperties": 3, "maxProperties": 6,
        "required": ["login_valid", "login_invalid", "protected_without_token", "dictionary"],
        "additionalProperties": False,
        "properties": {action: {"type": "object", "additionalProperties": False,
            "required": ["requirementId", "expectedStatus", "reason"],
            "properties": {"requirementId": {"type": "string", "enum": [REQUIRED_REQUIREMENT[action]]},
                "expectedStatus": {"type": "integer", "enum": [REQUIRED_STATUS[action]]},
                "reason": {"type": "string"}}} for action in sorted(ACTIONS)}}},
}


def local_base(value):
    url = urlsplit(value)
    if (url.scheme != "http" or url.hostname not in {"localhost", "127.0.0.1"}
            or url.username or url.password or url.query or url.fragment
            or url.path not in {"", "/"}):
        raise ValueError("Only a credential-free localhost HTTP base URL is allowed")
    _ = url.port  # Reject malformed ports before any request.
    return value.rstrip("/")


def validate_plan(value):
    if not isinstance(value, dict) or set(value) != {"scenarios"}:
        raise ValueError("Expected only the scenarios field")
    rows = value["scenarios"]
    if not isinstance(rows, list) or not 3 <= len(rows) <= 6:
        raise ValueError("Expected 3 to 6 scenarios")
    ids = set()
    actions = set()
    for row in rows:
        if not isinstance(row, dict) or set(row) != {
                "id", "requirementId", "action", "expectedStatus", "reason"}:
            raise ValueError("Invalid scenario fields")
        if not isinstance(row["id"], str) or not 1 <= len(row["id"]) <= 80 or row["id"] in ids:
            raise ValueError("Scenario IDs must be unique nonempty strings")
        ids.add(row["id"])
        if row["action"] not in ACTIONS or row["requirementId"] not in REQUIREMENTS:
            raise ValueError("Unknown action or requirement")
        if row["action"] in actions or row["requirementId"] != REQUIRED_REQUIREMENT[row["action"]]:
            raise ValueError("Actions must be distinct and match their requirement")
        actions.add(row["action"])
        status = row["expectedStatus"]
        if type(status) is not int or not 100 <= status <= 599:
            raise ValueError("Invalid expected HTTP status")
        if status != REQUIRED_STATUS[row["action"]]:
            raise ValueError("Model cannot weaken the requirement's HTTP expectation")
        if not isinstance(row["reason"], str) or not 1 <= len(row["reason"]) <= 500:
            raise ValueError("Expected a bounded scenario reason")
    return rows
