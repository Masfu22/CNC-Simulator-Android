package com.ai.cad

sealed interface CadEntity {
    data class Line(
        val x1: Float, val y1: Float,
        val x2: Float, val y2: Float
    ) : CadEntity

    data class Circle(
        val cx: Float, val cy: Float, val radius: Float
    ) : CadEntity

    data class Rectangle(
        val x: Float, val y: Float,
        val width: Float, val height: Float
    ) : CadEntity
}
