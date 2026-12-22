package com.merttunay.gece

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*

class BulguPanosu(context: Context, private val oyun: Terminal, geri: () -> Unit) : LinearLayout(context) {
    private val vaka = oyun.vaka
    private val krem = 0xFFFFF5DF.toInt()
    private val koyu = 0xFF13142A.toInt()
    private val altin = 0xFFFFC45F.toInt()
    private val kaynak = if (oyun.gece != null) listOf("giris.log", "oturum.csv", "islem.log")
        else listOf("burs.eml", "cihazlar.csv", "aktarim.log")

    private fun dp(n: Int) = context.piksel(n)
    private fun yazi(metin: String, boy: Int, renk: Int) = TextView(context).apply {
        text = metin
        setTextColor(renk)
        textSize = boy.toFloat()
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
        includeFontPadding = false
    }

    private fun kart(i: Int) = LinearLayout(context).apply {
        orientation = VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        val renk = if (i == 0) koyu else krem
        val bulundu = oyun.bulundu[i]
        val aktif = i == oyun.siradakiBulgu
        val metin = if (bulundu) vaka.cevaplar[i] else oyun.bulguDurumu(i)
        addView(yazi(vaka.basliklar[i], 17, renk))
        val sonuc = yazi(metin, if (bulundu && metin.length < 10) 23 else 15, renk).apply {
            if (aktif) {
                background = context.kutu(altin, altin, 4)
                setTextColor(koyu)
                setPadding(dp(5), dp(3), dp(5), dp(3))
            }
            if (!bulundu && !aktif && !oyun.bitti) {
                setCompoundDrawablesWithIntrinsicBounds(R.drawable.kilit, 0, 0, 0)
                compoundDrawablePadding = dp(5)
            }
        }
        addView(sonuc, LayoutParams(-2, -2).apply { topMargin = dp(6) })
        if (bulundu) {
            addView(yazi("✓  ${kaynak[i]}", 12, if (i == 0) 0xFF09645C.toInt() else 0xFF87FFDD.toInt()).apply {
                typeface = Typeface.MONOSPACE
                setPadding(0, dp(6), 0, 0)
            })
        }
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(0xFF101228.toInt())
        isClickable = true
        addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), dp(19), dp(4))
            addView(yazi("‹", 34, krem).apply {
                gravity = Gravity.CENTER
                contentDescription = "Terminale dön"
                setOnClickListener { geri() }
            }, dp(48), dp(50))
            addView(yazi("Bulgu panosu", 22, krem), LayoutParams(0, -2, 1f))
            addView(yazi("${oyun.sayi}/3", 19, krem))
        })
        val tahta = LinearLayout(context).apply {
            orientation = VERTICAL
            minimumHeight = dp((525 * resources.configuration.fontScale.coerceAtLeast(1f)).toInt())
            setBackgroundResource(R.drawable.pano)
            fun pay(agirlik: Float) = addView(View(context), LayoutParams(-1, 0, agirlik))
            pay(0.10f)
            val oranlar = listOf(0.25f, 0.23f, 0.19f)
            for (i in vaka.basliklar.indices) {
                val satir = LinearLayout(context)
                satir.addView(View(context), LayoutParams(0, -1, 0.53f))
                satir.addView(kart(i), LayoutParams(0, -1, 0.38f))
                satir.weightSum = 1f
                satir.contentDescription = "${vaka.basliklar[i]}, ${oyun.bulguDurumu(i)}"
                satir.setOnClickListener {
                    AlertDialog.Builder(context)
                        .setTitle(vaka.basliklar[i])
                        .setMessage(if (oyun.bulundu[i]) vaka.mesajlar[i] else oyun.gorev)
                        .setPositiveButton("Panoya dön", null).show()
                }
                addView(satir, LayoutParams(-1, 0, oranlar[i]))
                pay(if (i == 2) 0.14f else 0.045f)
            }
        }
        val govde = ScrollView(context).apply {
            isFillViewport = true
            addView(tahta)
        }
        addView(govde, LayoutParams(-1, 0, 1f))
        addView(context.altinDugme("Terminale dön   →", geri), LayoutParams(-1, -2).apply {
            setMargins(dp(16), dp(10), dp(16), dp(16))
        })
    }
}
