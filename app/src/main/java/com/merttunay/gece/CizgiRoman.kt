package com.merttunay.gece

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.widget.FrameLayout
import android.widget.TextView

// Çizimin karede görünen yeri: merkez noktası ve yüksekliğinin ne kadarının sığacağı (0..1).
class Kadraj(val resim: Int, val x: Float = 0.5f, val y: Float = 0.5f, val oran: Float = 1f)

// Krem çerçeveli tek çizgi roman karesi. Çizimi, ekran boyu değişse de aynı noktaya odaklar.
@SuppressLint("ViewConstructor")
class Kare(context: Context, private val kadraj: Kadraj?, zemin: Int, anlatim: String) : FrameLayout(context) {
    private val cizim: Bitmap? = kadraj?.let { (context.getDrawable(it.resim) as BitmapDrawable).bitmap }
    private val matris = Matrix()
    private val firca = Paint(Paint.FILTER_BITMAP_FLAG)
    private val kalem = Paint(Paint.ANTI_ALIAS_FLAG)

    // Odadaki monitörün üstünde, çizimle birlikte ölçeklenen yazı.
    var monitor: List<String> = emptyList()

    // Üstündeki yazı okunsun diye çizimi karartır.
    var perde = 0

    init {
        setWillNotDraw(false)
        setBackgroundColor(zemin)
        foreground = GradientDrawable().apply { setStroke(context.piksel(3), KREM) }
        contentDescription = anlatim
    }

    override fun onSizeChanged(w: Int, h: Int, eskiW: Int, eskiH: Int) {
        super.onSizeChanged(w, h, eskiW, eskiH)
        val b = cizim ?: return
        val k = kadraj ?: return
        val olcek = maxOf(h / (b.height * k.oran), w / b.width.toFloat(), h / b.height.toFloat())
        val en = b.width * olcek
        val boy = b.height * olcek
        matris.setScale(olcek, olcek)
        matris.postTranslate(
            (w / 2f - en * k.x).coerceIn(minOf(w - en, 0f), 0f),
            (h / 2f - boy * k.y).coerceIn(minOf(h - boy, 0f), 0f))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val b = cizim ?: return
        canvas.drawBitmap(b, matris, firca)
        canvas.drawColor(perde)
        if (monitor.isEmpty()) return
        canvas.save()
        canvas.concat(matris)
        monitor.forEachIndexed { i, satir ->
            kalem.typeface = Typeface.create(Typeface.MONOSPACE, if (i == 0) Typeface.BOLD else Typeface.NORMAL)
            kalem.textSize = b.width * if (i == 0) 0.035f else 0.0235f
            kalem.color = if (i == 0) NANE else KREM
            canvas.drawText(satir, b.width * 0.738f, b.height * (0.31f + i * 0.026f), kalem)
        }
        canvas.restore()
    }
}

enum class Kuyruk { SAG, UST }

@SuppressLint("ViewConstructor")
class Balon(context: Context, metin: String, private val kuyruk: Kuyruk) : TextView(context) {
    private val uc = context.piksel(10)
    private val kose = context.piksel(16).toFloat()
    private val yol = Path()
    private val firca = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = KREM }

    init {
        text = metin
        textSize = 15f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        setTextColor(GECE)
        val yan = context.piksel(12)
        val dik = context.piksel(8)
        setPadding(yan, dik + if (kuyruk == Kuyruk.UST) uc else 0, yan + if (kuyruk == Kuyruk.SAG) uc else 0, dik)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        yol.rewind()
        if (kuyruk == Kuyruk.SAG) {
            canvas.drawRoundRect(0f, 0f, w - uc, h, kose, kose, firca)
            yol.moveTo(w - uc - 1, h * 0.3f)
            yol.lineTo(w, h * 0.42f)
            yol.lineTo(w - uc - 1, h * 0.54f)
        } else {
            canvas.drawRoundRect(0f, uc.toFloat(), w, h, kose, kose, firca)
            yol.moveTo(w / 2 - uc, uc + 1f)
            yol.lineTo(w / 2, 0f)
            yol.lineTo(w / 2 + uc, uc + 1f)
        }
        yol.close()
        canvas.drawPath(yol, firca)
        super.onDraw(canvas)
    }
}
