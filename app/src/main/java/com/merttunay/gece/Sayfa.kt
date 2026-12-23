package com.merttunay.gece

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ScrollView

// Vaka ekranlarının ve menünün ortak iskeleti: kaydırılan tek sütun.
abstract class Sayfa(context: Context) : ScrollView(context) {
    protected val ana = context.sutun()

    init {
        ana.setPadding(dp(16), dp(10), dp(16), dp(24))
        addView(ana, context.ortala())
    }

    protected fun dp(n: Int) = context.piksel(n)
    protected fun sutun() = context.sutun()
    protected fun satir() = context.satir()
    protected fun ara(boy: Int = 10) = ana.addView(View(context), -1, dp(boy))

    protected fun yazi(metin: String, boy: Int = 16, renk: Int = KREM, kalin: Boolean = false) =
        context.yazi(metin, boy, renk, kalin).apply { setLineSpacing(dp(2).toFloat(), 1f) }

    protected fun tus(ad: String, renk: Int = NANE, bas: () -> Unit) = Button(context).apply {
        text = ad
        isAllCaps = false
        textSize = 15f
        typeface = Typeface.DEFAULT_BOLD
        minHeight = dp(49)
        setTextColor(renk)
        setPadding(dp(8), dp(6), dp(8), dp(6))
        background = context.kutu(PANEL, KENAR)
        setOnClickListener { bas() }
    }

    protected fun eylem(ad: String, bas: () -> Unit) {
        ara()
        ana.addView(context.altinDugme(ad, bas).apply { textSize = 18f }, -1, -2)
    }

    protected fun bilgi(baslik: String, metin: String) {
        AlertDialog.Builder(context).setTitle(baslik).setMessage(metin)
            .setPositiveButton("Devam et", null).show()
    }

    protected fun ust(baslik: String, geri: () -> Unit, ipucu: (() -> Unit)?) {
        ana.addView(satir().apply {
            addView(tus("‹", KREM, geri).apply {
                textSize = 25f
                contentDescription = "Vakalara dön"
            }, dp(48), -2)
            addView(yazi(baslik, 17, KREM, true).apply { gravity = Gravity.CENTER }, genis())
            if (ipucu != null) addView(tus("İpucu", SARI, ipucu))
        })
        ara()
    }

    protected fun mesaj(resim: Int, kim: String, metin: String, kutulu: Boolean = false) {
        ana.addView(satir().apply {
            addView(context.portre(resim, NANE), dp(50), dp(50))
            addView(sutun().apply {
                addView(yazi(kim, 15, NANE, true))
                addView(yazi(metin))
                if (kutulu) {
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    background = context.kutu(PANEL, KENAR)
                }
            }, genis().apply { marginStart = dp(if (kutulu) 10 else 12) })
        })
        ara(14)
    }
}
