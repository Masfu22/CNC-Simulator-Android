from __future__ import annotations

from io import StringIO

import ezdxf
from fastapi import FastAPI, HTTPException
from fastapi.responses import Response

from .models import CADDocument, CircleEntity, LineEntity, RectangleEntity

app = FastAPI(
    title="AI CAD Engineering API",
    version="0.1.1",
    description="Stage 1: validated 2D CAD geometry and DXF export.",
)


@app.get("/health")
def health():
    return {"status": "ok", "service": "ai-cad-engineering", "stage": 1}


@app.post("/api/cad/validate")
def validate_document(document: CADDocument):
    return {
        "valid": True,
        "name": document.name,
        "units": document.units,
        "entity_count": len(document.entities),
        "entity_types": [entity.type for entity in document.entities],
    }


@app.post("/api/cad/generate-dxf")
def generate_dxf(document: CADDocument):
    try:
        drawing = ezdxf.new("R2010")
        drawing.units = ezdxf.units.MM
        modelspace = drawing.modelspace()

        for entity in document.entities:
            if isinstance(entity, LineEntity):
                modelspace.add_line(
                    (entity.start.x, entity.start.y),
                    (entity.end.x, entity.end.y),
                )
            elif isinstance(entity, CircleEntity):
                modelspace.add_circle(
                    (entity.center.x, entity.center.y), entity.radius
                )
            elif isinstance(entity, RectangleEntity):
                x, y = entity.origin.x, entity.origin.y
                points = [
                    (x, y),
                    (x + entity.width, y),
                    (x + entity.width, y + entity.height),
                    (x, y + entity.height),
                    (x, y),
                ]
                modelspace.add_lwpolyline(points, close=True)

        # ezdxf writes text to a text stream; encode only for the HTTP response.
        output = StringIO()
        drawing.write(output)
        dxf_bytes = output.getvalue().encode("utf-8")
        return Response(
            content=dxf_bytes,
            media_type="application/dxf",
            headers={"Content-Disposition": 'attachment; filename="ai-cad-export.dxf"'},
        )
    except (ValueError, ezdxf.DXFError) as exc:
        raise HTTPException(status_code=422, detail=f"DXF generation failed: {exc}") from exc
