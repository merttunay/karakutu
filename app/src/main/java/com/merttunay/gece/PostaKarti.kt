package com.merttunay.gece

import android.app.AlertDialog
import android.content.Context
import android.widget.LinearLayout
import android.widget.ScrollView

// Şüpheli e-postayı pencerede gösterir. Seçim yapılabiliyorsa bağlantılara dokununca adres sec’e verilir.
fun Context.postaKarti(posta: List<String>, secilebilir: Boolean, sec: (String) -> Unit) {
    val kart = sutun().apply { setPadding(dp(20), dp(8), dp(20), dp(12)) }
    val pencere = AlertDialog.Builder(this)
        .setTitle("E-posta  •  ${posta[2].removePrefix("Subject: ")}")
        .setView(ScrollView(this).apply { addView(kart) })
        .setPositiveButton("Kapat", null).create()
    fun bilgi(metin: String, renk: Int = KREM) = kart.addView(yazi(metin, 16, renk).apply { setPadding(0, dp(6), 0, dp(6)) })

    bilgi(posta[1].removePrefix("From: "))
    bilgi(posta[4])
    bilgi("Kampüs rehberi  •  ada.test ve .ada.test ile biten adresler okula ait.", NANE)
    bilgi(if (secilebilir) "Okul dışına giden adresi seç." else "Mesajdaki bağlantılar", SARI)
    for (satir in posta.drop(5)) {
        val adres = satir.substringAfter("https://").substringBefore('/')
        kart.addView(terminalTusu(satir.substringBefore(":") + "  ·  " + adres, KREM) {
            pencere.dismiss()
            sec(adres)
        }.apply {
            isEnabled = secilebilir
            textSize = 15f
            minHeight = dp(54)
            background = kutu(0xFF10192B.toInt(), TERMINAL_MAVI)
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
    }
    pencere.show()
}
