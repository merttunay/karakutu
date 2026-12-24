package com.merttunay.gece

import android.content.Context
import android.graphics.Rect
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.ScrollView

// Terminalin kayan çıktı alanı. Son komutun sonucu en üstte açılır, eskiler yukarı kaydırınca görünür.
class TerminalCiktisi(context: Context) : ScrollView(context) {
    private val arsiv = context.terminalYazisi("", 13, TERMINAL_SOLUK).apply {
        setTextIsSelectable(true)
        setPadding(dp(14), dp(10), dp(12), 0)
    }
    private val ekran = context.terminalYazisi("", 16, KREM).apply {
        setTextIsSelectable(true)
        setLineSpacing(dp(3).toFloat(), 1f)
        setPadding(dp(14), dp(12), dp(12), dp(10))
    }
    private var sonaKaydir = false
    // Yanlış karardan önce görünen alanın üst ve alt sınırı. Yeni yerleşimde aynı satırlar yerinde kalır.
    private var gorunen: IntRange? = null

    init {
        background = context.kutu(KONSOL, 0xFF8395C4.toInt())
        addView(context.sutun().apply {
            addView(arsiv)
            addView(ekran)
        })
    }

    fun goster(oturum: Oturum, konumuKoru: Boolean) {
        if (konumuKoru) gorunen = scrollY..(scrollY + height)
        val metin = oturum.ekran.removeSuffix("\n")
        val son = metin.lastIndexOfAny(listOf("\n$ ", "\n[Oyun] ", "┌──")).coerceAtLeast(0)
        arsiv.text = metin.take(son).trimEnd()
        arsiv.visibility = if (arsiv.text.isEmpty()) View.GONE else View.VISIBLE
        val satirlar = metin.drop(son).trimStart().substringAfter("└─").lines()
        // Son mesaj sahnedeki baloncukta görünür, terminalde tekrarlanmaz.
        val cikti = if (oturum.sonMesaj != null) satirlar.dropLast(1) else satirlar
        ekran.text = SpannableStringBuilder().apply {
            for (satir in cikti) ekle(satir, renk(satir))
            if (!oturum.oyun.bitti) ekle("▊", NANE)
        }
        if (!konumuKoru) sonCiktiyaKaydir()
        requestLayout()
    }

    private fun SpannableStringBuilder.ekle(satir: String, renk: Int) =
        append("$satir\n", ForegroundColorSpan(renk), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

    private fun renk(satir: String) = when {
        satir.startsWith("!") -> KIRMIZI
        satir.startsWith("$ ") || satir.startsWith("+") -> NANE
        "GIZLI" in satir || satir.startsWith("VAKA") || satir.startsWith("İpucu") -> SARI
        satir.startsWith("→") -> TERMINAL_MAVI
        else -> KREM
    }

    private fun sonCiktiyaKaydir() {
        sonaKaydir = true
        post {
            if (sonaKaydir) {
                sonaKaydir = false
                scrollTo(0, ekran.top)
            }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val boy = MeasureSpec.getSize(heightMeasureSpec) - paddingTop - paddingBottom
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED && boy > 0 && ekran.minHeight != boy) {
            ekran.minHeight = boy
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)
        if (sonaKaydir) {
            sonaKaydir = false
            scrollTo(0, ekran.top)
        }
        // Uyarı kutusu terminali üstten kısaltır. Alt sınırı korumak satırları ekranda kıpırdatmaz.
        gorunen?.let { scrollTo(0, maxOf(it.first, it.last - height)) }
        gorunen = null
    }

    override fun computeScrollDeltaToGetChildRectOnScreen(rect: Rect?) = 0
}
