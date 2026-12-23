package com.merttunay.gece

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*

class BulguPanosu(context: Context, private val oyun: Terminal, geri: () -> Unit,
                  ekle: (String) -> Unit) : LinearLayout(context) {
    private val vaka = oyun.vaka
    private val koyu = 0xFF13142A.toInt()
    private val altin = 0xFFFFC45F.toInt()
    private val kaynak = if (oyun.gece != null) listOf("giris.log", "oturum.csv", "islem.log")
        else listOf("burs.eml", "cihazlar.csv", "aktarim.log")

    private fun dp(n: Int) = context.piksel(n)
    private fun yazi(metin: String, boy: Int, renk: Int) = context.yazi(metin, boy, renk).apply {
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
        includeFontPadding = false
    }

    private fun kart(i: Int) = LinearLayout(context).apply {
        orientation = VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        val renk = if (i == 0) koyu else KREM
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

    private fun detay(i: Int): String {
        if (!oyun.bulundu[i]) return oyun.gorev
        return "${vaka.mesajlar[i]}\n\nKanıt  •  ${kaynak[i]}\n${oyun.kanitSatiri(i)}"
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(GECE)
        isClickable = true
        addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), dp(19), dp(4))
            addView(yazi("‹", 34, KREM).apply {
                gravity = Gravity.CENTER
                contentDescription = "Terminale dön"
                setOnClickListener { geri() }
            }, dp(48), dp(50))
            addView(yazi("Bulgu panosu", 22, KREM), LayoutParams(0, -2, 1f))
            addView(yazi("${oyun.sayi}/3", 19, KREM))
        })
        val olay = oyun.gece
        if (olay != null && oyun.sayi > 0) {
            addView(yazi("Zaman çizelgesini aç   →", 16, NANE).apply {
                gravity = Gravity.CENTER
                minHeight = dp(48)
                background = context.kutu(0xFF1D2440.toInt(), 0xFF424E70.toInt())
                setOnClickListener {
                    AlertDialog.Builder(context).setTitle("Laboratuvar  •  Olay sırası")
                        .setMessage(olay.zamanCizelgesi(oyun.sayi).joinToString("\n\n"))
                        .setPositiveButton("Panoya dön", null).show()
                }
            }, LayoutParams(-1, -2).apply { setMargins(dp(16), 0, dp(16), dp(6)) })
        }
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
                    val detay = AlertDialog.Builder(context)
                        .setTitle(vaka.basliklar[i])
                        .setMessage(detay(i))
                        .setNegativeButton("Panoya dön", null)
                    if (oyun.bulundu[i] && !oyun.bitti) {
                        detay.setPositiveButton("Komuta ekle") { _, _ -> ekle(vaka.cevaplar[i]) }
                    }
                    detay.show()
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
