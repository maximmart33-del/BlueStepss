package com.bluesteps.pedometer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SweepGradient
import android.util.AttributeSet
import android.view.View

class CircularProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var steps: Int = 0
        set(value) { field = value; invalidate() }

    var goal: Int = 10000
        set(value) { field = value.coerceAtLeast(1); invalidate() }

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 34f
        color = Color.parseColor("#132035")
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 34f
        strokeCap = Paint.Cap.ROUND
    }

    private val topLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 36f
        isFakeBoldText = true
    }

    private val stepsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = Color.WHITE
        textSize = 112f
        isFakeBoldText = true
    }

    private val goalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        color = Color.parseColor("#94A3B8")
        textSize = 36f
    }

    private val rect = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = minOf(width, height).toFloat()
        val pad = 42f
        val left = (width - size) / 2f + pad
        val top = (height - size) / 2f + pad
        rect.set(left, top, left + size - pad * 2, top + size - pad * 2)

        val cx = width / 2f
        val cy = height / 2f

        canvas.drawArc(rect, 0f, 360f, false, trackPaint)

        val ratio = (steps.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
        progressPaint.shader = SweepGradient(
            cx, cy,
            intArrayOf(Color.parseColor("#0077FF"), Color.parseColor("#38E8FF"), Color.parseColor("#0077FF")),
            null
        )
        canvas.drawArc(rect, -90f, ratio * 360f, false, progressPaint)

        val met = steps >= goal
        topLabelPaint.color = if (met) Color.parseColor("#34D399") else Color.parseColor("#38E8FF")
        val pct = (ratio * 100).toInt()
        val topText = if (met) "✓ Цель выполнена" else "$pct% от цели"

        canvas.drawText(topText, cx, cy - 82f, topLabelPaint)
        canvas.drawText(StepUtils.formatNumber(steps), cx, cy + 36f, stepsPaint)
        canvas.drawText("из ${StepUtils.formatNumber(goal)} шагов", cx, cy + 102f, goalPaint)
    }
}
