package com.merttunay.gece

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.Gravity
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout

private const val SURE = 1900L
private const val KOPMA = 0.5f

// Sahte Burs'un sonu: belge dışarı akarken bağlantı kesilir, oyuncu müdahalesinin sonucunu görür.
class CihazAyirma(context: Context, vaka: Vaka, kapat: () -> Unit) : Sayfa(context) {
    private val cizim = AyirmaCizimi(context)
    private val durum = yazi("Ağdan ayrılıyor…", 22, KREM, true)
    private val sonuclar = sutun()
    private var canlandirma: ValueAnimator? = null

    init {
        isFillViewport = true
        setBackgroundColor(GECE)
        isClickable = true
        ust("Müdahale", kapat, null, "Terminale dön")
        ana.addView(durum)
        ara()
        ana.addView(sutun().apply {
            panel(12, 14)
            addView(cizim, -1, dp(150))
            addView(satir().apply {
                addView(yazi(vaka.cihaz, 15, KREM, true), genis())
                addView(yazi(vaka.alan, 15, SARI, true).apply { gravity = Gravity.END }, genis(1.6f))
            })
        })
        ara(14)
        fun kutucuk(baslik: String, metin: String, renk: Int) = sonuclar.addView(sutun().apply {
            panel(14, 12, renk)
            addView(yazi(baslik, 17, renk, true))
            addView(yazi(metin, 15))
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        kutucuk("✓  Yeni gönderimler engellendi", "${vaka.cihaz} artık dışarıya belge gönderemez.", NANE)
        kutucuk("!  ${vaka.belge} hâlâ dışarıda", "Ağdan ayırmak daha önce gönderilen gizli belgeyi geri getirmez.", SARI)
        ana.addView(sonuclar)
        eylem("Devam et  →", kapat)
    }

    private fun goster(oran: Float) {
        cizim.oran = oran
        cizim.invalidate()
        if (oran >= KOPMA && durum.text != "Bağlantı kesildi") durum.text = "Bağlantı kesildi"
        sonuclar.alpha = ((oran - 0.75f) / 0.25f).coerceIn(0f, 1f)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!ValueAnimator.areAnimatorsEnabled()) return goster(1f)
        goster(0f)
        canlandirma = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = SURE
            interpolator = LinearInterpolator()
            addUpdateListener { goster(it.animatedValue as Float) }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        canlandirma?.cancel()
        super.onDetachedFromWindow()
    }
}

private class AyirmaCizimi(context: Context) : View(context) {
    var oran = 0f
    private val birim = resources.displayMetrics.density
    private val kalem = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    init {
        contentDescription = "Soldaki bilgisayardan sağdaki siteye giden bağlantı kesiliyor, belge akışı duruyor."
    }

    private fun cizgi(renk: Int, kalinlik: Float = 3f) {
        kalem.style = Paint.Style.STROKE
        kalem.color = renk
        kalem.strokeWidth = kalinlik * birim
    }

    private fun dolgu(renk: Int) {
        kalem.style = Paint.Style.FILL
        kalem.color = renk
    }

    override fun onDraw(c: Canvas) {
        val y = height / 2f
        val u = birim
        val bilgisayar = 36 * u
        val site = width - 36 * u
        val sol = bilgisayar + 40 * u
        val sag = site - 38 * u
        val orta = (sol + sag) / 2
        val kopuk = ((oran - KOPMA) / 0.12f).coerceIn(0f, 1f)

        // Bağlantı ortadan ayrılır.
        val bosluk = 20 * u * kopuk
        cizgi(if (kopuk > 0) KENAR else SARI)
        c.drawLine(sol, y, orta - bosluk, y, kalem)
        c.drawLine(orta + bosluk, y, sag, y, kalem)
        if (kopuk > 0) {
            cizgi(KIRMIZI, 4f)
            val r = 9 * u * kopuk
            c.drawLine(orta - r, y - r, orta + r, y + r, kalem)
            c.drawLine(orta - r, y + r, orta + r, y - r, kalem)
        }

        // Kesintiden önce ortayı geçen belge siteye ulaşır, geride kalan yolda durup silinir.
        for (i in 0..3) {
            val cikis = i * 0.17f
            val yol = (oran - cikis) / 0.4f
            if (yol <= 0f || yol >= 1f) continue
            val kesintide = (KOPMA - cikis) / 0.4f
            if (kesintide <= 0f) continue
            val gecti = kesintide >= 0.5f
            val konum = if (gecti || oran < KOPMA) yol else kesintide
            belge(c, sol + (sag - sol) * konum, y, if (gecti || oran < KOPMA) 1f else 1f - kopuk)
        }

        val renk = if (kopuk > 0) NANE else KREM
        cizgi(renk)
        c.drawRoundRect(bilgisayar - 28 * u, y - 24 * u, bilgisayar + 28 * u, y + 14 * u, 5 * u, 5 * u, kalem)
        c.drawLine(bilgisayar, y + 14 * u, bilgisayar, y + 24 * u, kalem)
        c.drawLine(bilgisayar - 13 * u, y + 24 * u, bilgisayar + 13 * u, y + 24 * u, kalem)
        if (kopuk > 0) {
            c.drawLine(bilgisayar - 10 * u, y - 5 * u, bilgisayar - 3 * u, y + 2 * u, kalem)
            c.drawLine(bilgisayar - 3 * u, y + 2 * u, bilgisayar + 11 * u, y - 13 * u, kalem)
        }

        cizgi(SARI)
        c.drawCircle(site, y, 26 * u, kalem)
        c.drawOval(site - 11 * u, y - 26 * u, site + 11 * u, y + 26 * u, kalem)
        c.drawLine(site - 26 * u, y, site + 26 * u, y, kalem)
        // Dışarı çıkan belge sitede kalır.
        if (oran > 0.42f) belge(c, site + 16 * u, y + 22 * u, 1f)
    }

    private fun belge(c: Canvas, x: Float, y: Float, gorunur: Float) {
        val en = 9 * birim
        val boy = 12 * birim
        dolgu(SARI)
        kalem.alpha = (255 * gorunur).toInt()
        c.drawRoundRect(x - en, y - boy, x + en, y + boy, 3 * birim, 3 * birim, kalem)
        cizgi(GECE, 2f)
        kalem.alpha = (255 * gorunur).toInt()
        for (i in -1..1) c.drawLine(x - en / 2, y + i * 5 * birim, x + en / 2, y + i * 5 * birim, kalem)
    }
}
