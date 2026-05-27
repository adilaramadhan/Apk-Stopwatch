package com.example.stopwacth

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

class CircleTimerView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val circlePaint = Paint().apply {
        color = 0x44FFFFFF     // warna lingkaran (abu2 transparan)
        strokeWidth = 6f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    private val dotPaint = Paint().apply {
        color = 0xFF00E6C3.toInt()  // warna titik (hijau kebiruan seperti contoh)
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    var progress = 0f   // 0 - 360 derajat
        set(value) {
            field = value
            invalidate() // gambar ulang
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val radius = (minOf(cx, cy)) - 20

        // gambar lingkaran
        canvas.drawCircle(cx, cy, radius, circlePaint)

        // posisi titik
        val angle = Math.toRadians(progress.toDouble() - 90)
        val dx = cx + radius * cos(angle)
        val dy = cy + radius * sin(angle)

        // gambar titik
        canvas.drawCircle(dx.toFloat(), dy.toFloat(), 10f, dotPaint)
    }
}