package com.cncsmartgen.simulator.cad;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

/** Native 2D CAD viewport. Model coordinates are millimetres. */
public class CadDrawingView extends View {
    public static final class Entity {
        public final String type;
        public final double a, b, c, d;
        private Entity(String type, double a, double b, double c, double d) {
            this.type = type; this.a = a; this.b = b; this.c = c; this.d = d;
        }
        public static Entity line(double x1, double y1, double x2, double y2) {
            return new Entity("line", x1, y1, x2, y2);
        }
        public static Entity circle(double x, double y, double radius) {
            return new Entity("circle", x, y, radius, 0);
        }
        public static Entity rectangle(double x, double y, double width, double height) {
            return new Entity("rectangle", x, y, width, height);
        }
    }

    private final List<Entity> entities = new ArrayList<>();
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint objectPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float scale = 4f, panX, panY, lastX, lastY;
    private final ScaleGestureDetector scaleDetector;

    public CadDrawingView(Context context) {
        super(context);
        gridPaint.setColor(0xFFE7EAF0); gridPaint.setStrokeWidth(1f);
        axisPaint.setColor(0xFF8A94A6); axisPaint.setStrokeWidth(1.5f);
        objectPaint.setColor(0xFF1769D2); objectPaint.setStrokeWidth(2.5f);
        objectPaint.setStyle(Paint.Style.STROKE);
        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override public boolean onScale(ScaleGestureDetector detector) {
                scale = Math.max(0.3f, Math.min(60f, scale * detector.getScaleFactor()));
                invalidate(); return true;
            }
        });
        setBackgroundColor(0xFFFFFFFF);
    }

    public void addEntity(Entity entity) { entities.add(entity); invalidate(); }
    public void clearEntities() { entities.clear(); invalidate(); }
    public List<Entity> getEntities() { return new ArrayList<>(entities); }
    public int getEntityCount() { return entities.size(); }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(0xFFFFFFFF);
        float cx = getWidth() / 2f + panX, cy = getHeight() / 2f + panY;
        float spacing = Math.max(8f, 10f * scale);
        for (float x = cx + (float)Math.floor(-cx / spacing) * spacing; x < getWidth(); x += spacing)
            canvas.drawLine(x, 0, x, getHeight(), gridPaint);
        for (float y = cy + (float)Math.floor(-cy / spacing) * spacing; y < getHeight(); y += spacing)
            canvas.drawLine(0, y, getWidth(), y, gridPaint);
        canvas.drawLine(0, cy, getWidth(), cy, axisPaint);
        canvas.drawLine(cx, 0, cx, getHeight(), axisPaint);

        canvas.save();
        canvas.translate(cx, cy);
        canvas.scale(scale, -scale);
        for (Entity e : entities) {
            if ("line".equals(e.type)) canvas.drawLine((float)e.a, (float)e.b, (float)e.c, (float)e.d, objectPaint);
            else if ("circle".equals(e.type)) canvas.drawCircle((float)e.a, (float)e.b, (float)e.c, objectPaint);
            else if ("rectangle".equals(e.type)) canvas.drawRect((float)e.a, (float)e.b,
                    (float)(e.a + e.c), (float)(e.b + e.d), objectPaint);
        }
        canvas.restore();
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lastX = event.getX(); lastY = event.getY(); return true;
            case MotionEvent.ACTION_MOVE:
                if (event.getPointerCount() == 1 && !scaleDetector.isInProgress()) {
                    panX += event.getX() - lastX; panY += event.getY() - lastY; invalidate();
                }
                lastX = event.getX(); lastY = event.getY(); return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: performClick(); return true;
            default: return true;
        }
    }

    @Override public boolean performClick() { super.performClick(); return true; }
}
