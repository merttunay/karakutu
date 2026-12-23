package com.merttunay.gece

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.*

class OlaySahnesi(context: Context) : FrameLayout(context) {
    private val sohbet = context.satir()
    private fun dp(n: Int) = context.piksel(n)

    init {
        addView(ImageView(context).apply {
            setImageResource(R.drawable.lab)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }, LayoutParams(-1, -1).apply { topMargin = dp(34) })
        addView(View(context).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(GECE, 0x55101228, 0x00101228, 0x00101228, GECE))
        })
        addView(sohbet, LayoutParams(-1, -2).apply { setMargins(dp(12), dp(10), dp(12), 0) })
    }

    fun goster(oyun: Terminal, sonMesaj: String?) {
        val ogrenci = oyun.gece?.ogrenci
        val guncel = oyun.bulundu.indexOfLast { it }
        val mesaj = when {
            oyun.kayip -> "Kampüs ekibi › Kayıtlar bizde. İstersen yeni bir ihbarla tekrar dene."
            oyun.bitti && ogrenci != null -> "$ogrenci › Kendi oturumum açık kaldı. Şimdi projenin yedeğini arayacağım."
            oyun.bitti -> "Burs Ofisi › Yeni gönderimler durdu. Etkilenen öğrencilere haber veriyoruz."
            sonMesaj != null -> sonMesaj
            guncel >= 0 -> oyun.vaka.mesajlar[guncel]
            ogrenci != null -> "$ogrenci › Projemi 02:10’da kaydettim. Şimdi dosyamı bulamıyorum."
            oyun.egitim -> "Ece › Formu açmadım. Adresi kontrol eder misin? Okulun alan adı ada.test."
            else -> "Burs Ofisi › Bir burs mesajı daha dolaşıyor. Bu kez sen inceleyebilir misin?"
        }
        val ad = mesaj.substringBefore(" › ")
        val resim = when (ad) {
            "Ece" -> R.drawable.ece
            "Deniz" -> R.drawable.deniz
            "Arda" -> R.drawable.arda
            "Mert" -> R.drawable.mert
            else -> R.drawable.ofis
        }
        sohbet.removeAllViews()
        sohbet.addView(context.portre(resim, 0xFFD6ACEB.toInt()), dp(68), dp(68))
        sohbet.addView(context.sutun().apply {
            background = context.kutu(0xEE191D38.toInt(), 0xFF717DAC.toInt())
            setPadding(dp(12), dp(7), dp(9), dp(8))
            addView(context.yazi(ad, 17, NANE, true))
            addView(context.yazi(mesaj.substringAfter(" › "), 14))
        }, genis().apply { leftMargin = dp(6) })
    }
}
