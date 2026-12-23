package com.merttunay.gece

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.SystemClock
import android.view.View

class Sinyal(context: Context, private val guc: Int = 3) : View(context) {
    private val kalem = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeWidth = context.piksel(3).toFloat()
    }

    override fun onDraw(c: Canvas) {
        val x = width / 2f
        val y = height * 0.78f
        kalem.color = NANE
        kalem.style = Paint.Style.FILL
        c.drawCircle(x, y, kalem.strokeWidth * 0.75f, kalem)
        kalem.style = Paint.Style.STROKE
        for (i in 1..3) {
            val r = width * 0.2f * i
            kalem.alpha = if (i <= guc) 255 else 65
            c.drawArc(x-r, y-r, x+r, y+r, 228f, 84f, false, kalem)
        }
    }
}

class PaketYolu(context: Context, private val sifreli: Boolean) : View(context) {
    private val kalem = Paint(Paint.ANTI_ALIAS_FLAG)
    private val birim = resources.displayMetrics.density

    override fun onDraw(c: Canvas) {
        val y = height / 2f
        val sol = width / 6f
        val sag = width - sol
        kalem.color = 0xFF48537C.toInt()
        kalem.strokeWidth = 2f * birim
        c.drawLine(sol, y, sag, y, kalem)
        for (i in 0..1) {
            val x = sol + (sag - sol) * (0.25f + i * 0.5f)
            c.drawLine(x - 5 * birim, y - 5 * birim, x, y, kalem)
            c.drawLine(x - 5 * birim, y + 5 * birim, x, y, kalem)
        }
        val hareket = hasWindowFocus() && isShown && ValueAnimator.areAnimatorsEnabled()
        val oran = if (hareket) SystemClock.uptimeMillis() % 2900 / 2900f else 0.73f
        for (i in 0..2) {
            val x = sol + (sag-sol) * i / 2
            kalem.color = if (i == 1 && !sifreli) 0xFFFFBE56.toInt() else NANE
            kalem.alpha = 40
            c.drawCircle(x, y, 11f * birim, kalem)
            kalem.alpha = 255
            c.drawCircle(x, y, 5f * birim, kalem)
        }
        for (i in 0..1) {
            val t = (oran + i * 0.5f) % 1f
            val x = sol + (sag-sol) * t
            kalem.color = if (!sifreli && t > 0.5f) 0xFFFFBE56.toInt() else NANE
            val u = birim * 3f
            c.drawRoundRect(x-u*2, y-u, x+u*2, y+u, u/2, u/2, kalem)
        }
        if (hareket) postInvalidateDelayed(33)
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        invalidate()
    }
}
