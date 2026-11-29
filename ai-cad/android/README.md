# CAD Android integration

The native 2D CAD editor is now wired into the existing Android application without replacing its CNC Simulator WebView.

## Android app source
- `android/app/src/main/java/com/cncsmartgen/simulator/cad/CadDrawingView.java`: model-space canvas, 10 mm grid, X/Y axes, pan, pinch zoom, and entity rendering.
- `android/app/src/main/java/com/cncsmartgen/simulator/cad/CadActivity.java`: CAD tools, geometry input, API connection/validation, and DXF export.
- `android/app/src/main/java/com/cncsmartgen/simulator/MainActivity.java`: entry button and JavaScript bridge method `AndroidCnc.openCadScreen()`.
- `android/app/src/main/AndroidManifest.xml`: registers the CAD activity and internet permission.

## How to use
1. Build/install the Android debug APK from the GitHub Actions artifact.
2. Tap **Buka CAD 2D** on the app's top bar.
3. Add a line, circle, or rectangle using millimetre coordinates.
4. Drag the canvas to pan; pinch to zoom.
5. Tap **Ekspor DXF** and choose a destination in Android's file picker.
6. To connect the backend, enter its public HTTPS base URL, tap **Cek API**, then **Validasi dokumen**. The validation endpoint is `POST /api/cad/validate`.

The CAD editor works offline for drawing and DXF export. Backend validation is optional until a FastAPI deployment URL is configured.

## Current limits
- AI prompt-to-CAD generation is not connected yet.
- DXF import, project save/load, dimensions, layers, and 3D CadQuery are future work.
- The original CNC Simulator renderer and its existing features are preserved.
