# AI CAD Engineering — Stage 1

This feature is being developed **inside the existing CNC-Simulator-Android repository** in an isolated `ai-cad/` directory. Existing CNC Simulator files and the current Android packaging workflow are intentionally untouched.

## Stage 1 scope
- CAD 2D API model with millimetres as the default unit.
- Validate basic entities: line, circle, rectangle.
- Generate a DXF file from validated geometry.
- Android-native drawing prototype source (Canvas view) kept separate from the existing WebView app until integration can be tested.

## Backend
Python 3.11+; FastAPI; Pydantic; ezdxf.

Run:
```bash
cd ai-cad/backend
python -m pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Health: `GET /health`
Validate: `POST /api/cad/validate`
DXF: `POST /api/cad/generate-dxf`

## Safety and limitations
- The AI layer is not connected yet. No arbitrary AI-generated Python is executed.
- No 3D/CadQuery or CNC toolpath/G-code generation is included in Stage 1.
- Android source is a prototype and is not yet wired into the existing APK entry point.
- This stage is not a machine-ready CAD/CAM system. Validate exported DXF in your CAD software before CNC use.
