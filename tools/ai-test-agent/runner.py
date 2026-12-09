"""Run an allowlisted action against the real test backend; never execute model code."""
import json
from urllib.error import HTTPError
from urllib.request import Request, build_opener, ProxyHandler, HTTPRedirectHandler
from scenario_schema import local_base


def require(condition, message):
    if not condition:
        raise AssertionError(message)


class NoRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


def request(base, path, method="GET", body=None, token=None):
    url = local_base(base) + path
    headers = {"Accept": "application/json"}
    payload = None
    if body is not None:
        payload = json.dumps(body).encode()
        headers["Content-Type"] = "application/json"
    if token:
        headers["Authorization"] = "Bearer " + token
    opener = build_opener(ProxyHandler({}), NoRedirect())
    try:
        response = opener.open(Request(url, payload, headers, method=method), timeout=20)
    except HTTPError as error:
        response = error
    with response:
        raw = response.read(1_048_577)
        if len(raw) > 1_048_576:
            raise ValueError("Response exceeds size limit")
        return response.status, json.loads(raw) if raw else None


def run_scenario(scenario, base, username, password):
    def login():
        status, data = request(base, "/api/auth/login", "POST",
                               {"username": username, "password": password})
        require(status == 200 and isinstance(data, dict) and data.get("token"), "Fixture login failed")
        return data["token"]

    action = scenario["action"]
    if action in {"login_valid", "login_invalid"}:
        status, data = request(base, "/api/auth/login", "POST", {
            "username": username,
            "password": password if action == "login_valid" else password + "-invalid",
        })
        if action == "login_valid" and status == 200:
            require(isinstance(data, dict) and data.get("token"), "Login did not return a token")
    elif action == "protected_without_token":
        status, data = request(base, "/api/user/profile")
    elif action == "dictionary":
        status, data = request(base, "/api/game/dictionary", token=login())
        if status == 200:
            require(isinstance(data, list) and data, "Dictionary is empty or malformed")
            require(all("countryName" in item and "capitalName" in item for item in data), "Missing country fields")
    elif action == "profile":
        status, data = request(base, "/api/user/profile", token=login())
        if status == 200:
            require(isinstance(data, dict) and data.get("username") == username, "Profile ownership mismatch")
    elif action == "logout_revocation":
        token = login()
        logout_status, _ = request(base, "/api/auth/logout", "POST", token=token)
        require(logout_status == 204, "Logout failed")
        status, data = request(base, "/api/user/profile", token=token)
    else:
        raise ValueError("Unknown action")
    require(status == scenario["expectedStatus"],
            f"Expected HTTP {scenario['expectedStatus']}; got {status}")
    return {"id": scenario["id"], "requirementId": scenario["requirementId"],
            "action": action, "expectedStatus": scenario["expectedStatus"],
            "actualStatus": status, "passed": True}
