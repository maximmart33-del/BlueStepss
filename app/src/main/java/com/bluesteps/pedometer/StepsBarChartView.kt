package com.bluesteps.pedometer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class StepsBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var values: List<Int> = List(7) { 0 }
        set(value) { field = value; invalidate() }

    var labels: List<String> = StepUtils.DAYS_SHORT
        set(value) { field = value; invalidate() }

    var goal: Int = 10000
        set(value) { field = value.coerceAtLeast(1); invalidate() }

    private val barCyan = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00D2FF") }
    private val barEmerald = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#34D399") }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8")
        textSize = 30f
        textAlign = Paint.Align.CENTER
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CBD5E1")
        textSize = 26f
        textAlign = Paint.Align.CENTER
    }
    private val goalLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8838E8FF")
        strokeWidth = 3f
        pathEffect = DashPathEffect(floatArrayOf(12f, 10f), 0f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.isEmpty()) return

        val bottomPad = 60f
        val topPad = 45f
        val chartHeight = (height - bottomPad - topPad).coerceAtLeast(10f)
        val maxVal = maxOf(goal * 1.2f, (values.maxOrNull() ?: 0) * 1.15f, 3000f)

        val goalY = topPad + chartHeight * (1f - (goal / maxVal).coerceIn(0f, 1f))
        canvas.drawLine(0f, goalY, width.toFloat(), goalY, goalLinePaint)

        val slotW = width.toFloat() / values.size
        val barW = (slotW * 0.48f).coerceAtMost(56f)

        values.forEachIndexed { idx, v ->
            val cx = slotW * idx + slotW / 2f
            val h = (chartHeight * (v / maxVal)).coerceAtLeast(if (v > 0) 14f else 6f)
            val top = topPad + chartHeight - h
            val rect = RectF(cx - barW / 2f, top, cx + barW / 2f, topPad + chartHeight)
            canvas.drawRoundRect(rect, 14f, 14f, if (v >= goal) barEmerald else barCyan)

            if (v > 0) {
                canvas.drawText(StepUtils.formatCompact(v.toLong()), cx, top - 12f, valuePaint)
            }
            if (idx < labels.size) {
                canvas.drawText(labels[idx], cx, height - 16f, labelPaint)
            }
        }
    }
}
