from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"


def test_validate_basic_entities():
    document = {
        "name": "Part 01",
        "units": "mm",
        "entities": [
            {"type": "line", "start": {"x": 0, "y": 0}, "end": {"x": 20, "y": 0}},
            {"type": "circle", "center": {"x": 10, "y": 10}, "radius": 5},
            {"type": "rectangle", "origin": {"x": 0, "y": 0}, "width": 30, "height": 15},
        ],
    }
    response = client.post("/api/cad/validate", json=document)
    assert response.status_code == 200
    assert response.json()["entity_count"] == 3


def test_reject_zero_radius():
    document = {
        "entities": [{"type": "circle", "center": {"x": 0, "y": 0}, "radius": 0}]
    }
    response = client.post("/api/cad/validate", json=document)
    assert response.status_code == 422


def test_export_dxf():
    document = {
        "entities": [
            {"type": "line", "start": {"x": 0, "y": 0}, "end": {"x": 10, "y": 10}}
        ]
    }
    response = client.post("/api/cad/generate-dxf", json=document)
    assert response.status_code == 200
    assert response.headers["content-type"].startswith("application/dxf")
    assert b"SECTION" in response.content\n    assert b"LINE" in response.content\n    assert response.content.endswith(b"EOF\\n")
