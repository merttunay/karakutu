package com.merttunay.gece

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class OlaySahnesi(context: Context) : FrameLayout(context) {
    private val gece = 0xFF101228.toInt()
    private val nane = 0xFF71EFDB.toInt()
    private val sohbet = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
    private fun dp(n: Int) = context.piksel(n)

    init {
        addView(ImageView(context).apply {
            setImageResource(R.drawable.lab)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }, LayoutParams(-1, -1).apply { topMargin = dp(34) })
        addView(View(context).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(gece, 0x55101228, 0x00101228, 0x00101228, gece))
        })
        addView(sohbet, LayoutParams(-1, -2).apply { setMargins(dp(12), dp(10), dp(12), 0) })
    }

    fun goster(oyun: Terminal, sonMesaj: String?) {
        val ogrenci = oyun.gece?.ogrenci
        val guncel = oyun.bulundu.indexOfLast { it }
        val mesaj = when {
            sonMesaj != null -> sonMesaj
            guncel >= 0 -> oyun.vaka.mesajlar[guncel]
            ogrenci != null -> "$ogrenci › Projemi 02:10’da kaydettim. Şimdi dosyamı bulamıyorum."
            else -> "Burs Ofisi › Öğrenciler şüpheli bir burs formu bildirdi. Bağlantıyı kontrol eder misin?"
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
        sohbet.addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = context.kutu(0xEE191D38.toInt(), 0xFF717DAC.toInt())
            setPadding(dp(12), dp(7), dp(9), dp(8))
            addView(TextView(context).apply {
                text = ad
                textSize = 17f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(nane)
            })
            addView(TextView(context).apply {
                text = mesaj.substringAfter(" › ")
                textSize = 14f
                setTextColor(0xFFFFF5DF.toInt())
            })
        }, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = dp(6) })
    }
}
