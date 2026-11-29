# AI CAD Engineering — Android integration stage

CAD development is kept inside the existing `Masfu22/CNC-Simulator-Android` repository and feature branch. The existing CNC Simulator renderer remains intact.

## Implemented
- Native Android CAD 2D screen opened from the existing app's **Buka CAD 2D** button.
- Line, circle, and rectangle creation using millimetre coordinates.
- Canvas grid, X/Y axes, pan, and pinch zoom.
- Offline DXF export through Android's file picker.
- Optional HTTPS connection to the FastAPI backend:
  - `GET /health`
  - `POST /api/cad/validate`
- Backend validation and DXF generation with FastAPI, Pydantic, and ezdxf.
- GitHub Actions checks for Python API tests and Android APK build.

## Run backend locally or deploy
Python 3.11+:
```bash
cd ai-cad/backend
python -m pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Routes:
- Health: `GET /health`
- Validate geometry: `POST /api/cad/validate`
- Generate backend DXF: `POST /api/cad/generate-dxf`

The Android editor works offline for drawing and DXF export. To connect API validation, enter the deployed backend's public HTTPS URL in the CAD screen. A backend has not been deployed or assigned a URL in this stage.

## Android build
GitHub Actions workflow: `.github/workflows/android-apk.yml`
It runs npm typecheck/lint/tests, builds the renderer, packages the Android debug APK, and uploads the APK artifact when the workflow succeeds.

## Not implemented yet
- AI prompt-to-CAD generation/API provider.
- DXF import, project persistence, dimensions, layers, and undo/redo.
- 3D CadQuery and CNC toolpath/G-code generation.

DXF output is a 2D geometry exchange file, not a machine-ready CNC program. Verify geometry and machining setup in a suitable CAD/CAM application before production.
