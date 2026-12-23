package com.merttunay.gece

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.ScrollView

// Vaka ekranlarının ve menünün ortak iskeleti: kaydırılan tek sütun.
abstract class Sayfa(context: Context) : ScrollView(context) {
    protected val ana = context.sutun()

    init {
        ana.setPadding(dp(16), dp(10), dp(16), dp(24))
        addView(ana, context.ortala())
    }

    protected fun sutun() = context.sutun()
    protected fun satir() = context.satir()
    protected fun ara(boy: Int = 10) = ana.addView(View(context), -1, dp(boy))

    protected fun yazi(metin: String, boy: Int = 16, renk: Int = KREM, kalin: Boolean = false) =
        context.yazi(metin, boy, renk, kalin).apply { setLineSpacing(dp(2).toFloat(), 1f) }

    protected fun tus(ad: String, renk: Int = NANE, bas: () -> Unit) = context.panelTusu(ad, renk, bas)

    protected fun eylem(ad: String, bas: () -> Unit) {
        ara()
        ana.addView(context.altinDugme(ad, bas).apply { textSize = 18f }, -1, -2)
    }

    protected fun bilgi(baslik: String, metin: String) = context.bilgiPenceresi(baslik, metin)

    protected fun ust(baslik: String, geri: () -> Unit, ipucu: (() -> Unit)?, geriAdi: String = "Vakalara dön") {
        ana.addView(satir().apply {
            addView(tus("‹", KREM, geri).apply {
                textSize = 25f
                contentDescription = geriAdi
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
                    panel(12, 10)
                }
            }, genis().apply { marginStart = dp(if (kutulu) 10 else 12) })
        })
        ara(14)
    }
}
