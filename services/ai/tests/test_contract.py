import json
from pathlib import Path

import pytest
from fastapi.testclient import TestClient
from pydantic import ValidationError

from app.main import AnalyzeRequest, AnalyzeResponse, app


FIXTURES = Path(__file__).resolve().parents[3] / "contracts" / "ai-fixtures"


def load(name):
    return json.loads((FIXTURES / name).read_text(encoding="utf-8"))


@pytest.fixture
def client():
    with TestClient(app) as test_client:
        yield test_client


def test_health(client):
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "UP"}


def test_valid_request_fixture_matches_response(client):
    request_payload = load("analyze-request.json")
    response = client.post("/v1/analyze", json=request_payload)
    assert response.status_code == 200
    AnalyzeResponse.model_validate(response.json())

    body = response.json()
    assert body["modelVersion"]
    assert body["processingTimeMs"] >= 1
    assert len(body["report"]["targetGroups"]) <= 1
    assert body["images"][0]["filter"]["invalid"] is False
    assert body["images"][0]["fingerprint"]["version"] == "mock-1"


def test_extra_request_field_is_rejected():
    with pytest.raises(ValidationError):
        AnalyzeRequest.model_validate(load("analyze-request-extra-field.json"))


def test_extra_response_field_is_rejected():
    with pytest.raises(ValidationError):
        AnalyzeResponse.model_validate(load("analyze-response-extra-field.json"))


def test_empty_target_group_fixture():
    AnalyzeResponse.model_validate(load("empty-target-group-response.json"))
