# Android-native CAD prototype

This directory is intentionally separate from the existing app's WebView entry point.

## Implemented source
- `CadEntity.kt`: Kotlin data types for line, circle, and rectangle.
- `CadCanvasView.kt`: Android Canvas rendering, 10 mm grid, model-space axes, pinch zoom, and one-finger pan.

## Integration status
The source is not yet wired into the existing Android Gradle app or launcher. Keeping it isolated protects the current CNC Simulator WebView APK while we establish a separate compile/test target. Next stage: add a dedicated native CAD screen/module and connect the CAD model to project save/load.
