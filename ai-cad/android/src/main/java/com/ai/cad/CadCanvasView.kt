package com.ai.cad

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.floor

/**
 * Isolated Android-native 2D CAD canvas prototype.
 * Coordinates are model millimetres; screen scale is pixels per mm.
 */
class CadCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE5E7EB.toInt()
        strokeWidth = 1f
    }
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF9CA3AF.toInt()
        strokeWidth = 1.5f
    }
    private val entityPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF2563EB.toInt()
        strokeWidth = 2f
        style = Paint.Style.STROKE
    }

    val entities: MutableList<CadEntity> = mutableListOf()

    private var scale = 4f
    private var panX = 0f
    private var panY = 0f
    private var previousX = 0f
    private var previousY = 0f

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                scale = (scale * detector.scaleFactor).coerceIn(0.25f, 80f)
                invalidate()
                return true
            }
        }
    )

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFFFFFFFF.toInt())
        drawGrid(canvas)
        canvas.save()
        canvas.translate(width / 2f + panX, height / 2f + panY)
        canvas.scale(scale, -scale)
        entities.forEach { entity ->
            when (entity) {
                is CadEntity.Line -> canvas.drawLine(
                    entity.x1, entity.y1, entity.x2, entity.y2, entityPaint
                )
                is CadEntity.Circle -> canvas.drawCircle(
                    entity.cx, entity.cy, entity.radius, entityPaint
                )
                is CadEntity.Rectangle -> canvas.drawRect(
                    entity.x, entity.y,
                    entity.x + entity.width, entity.y + entity.height,
                    entityPaint
                )
            }
        }
        canvas.restore()
    }

    private fun drawGrid(canvas: Canvas) {
        val spacing = (10f * scale).coerceAtLeast(8f)
        val centerX = width / 2f + panX
        val centerY = height / 2f + panY
        var x = centerX + (floor((-centerX) / spacing) * spacing)
        while (x < width) {
            canvas.drawLine(x, 0f, x, height.toFloat(), gridPaint)
            x += spacing
        }
        var y = centerY + (floor((-centerY) / spacing) * spacing)
        while (y < height) {
            canvas.drawLine(0f, y, width.toFloat(), y, gridPaint)
            y += spacing
        }
        canvas.drawLine(0f, centerY, width.toFloat(), centerY, axisPaint)
        canvas.drawLine(centerX, 0f, centerX, height.toFloat(), axisPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                previousX = event.x
                previousY = event.y
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount == 1 && !scaleDetector.isInProgress) {
                    panX += event.x - previousX
                    panY += event.y - previousY
                    invalidate()
                }
                previousX = event.x
                previousY = event.y
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                performClick()
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}
