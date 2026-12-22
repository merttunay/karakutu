package com.merttunay.gece

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

enum class Sekme(val ad: String, val simge: Int) {
    ODA("Oda", R.drawable.oda),
    VAKALAR("Vakalar", R.drawable.klasor),
    PROFIL("Profil", R.drawable.profil)
}

class AnaMenu(
    context: Context,
    private val profil: Kariyer,
    private val ac: (Mod) -> Unit,
    private val sekme: Sekme,
    private val duzenle: () -> Unit
) : ScrollView(context) {
    private val beyaz = Color.rgb(234, 242, 255)
    private val soluk = Color.rgb(160, 181, 207)
    private val nane = Color.rgb(89, 241, 202)
    private val mavi = Color.rgb(126, 184, 255)
    private val sari = Color.rgb(255, 200, 106)
    private val panel = Color.rgb(16, 26, 44)
    private val gece = Color.rgb(8, 13, 25)
    private val cizgi = Color.rgb(37, 53, 74)

    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun genis() = LinearLayout.LayoutParams(0, -2, 1f)
    private fun satir() = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
    private fun sutun() = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

    private fun yazi(s: String, boy: Int, renk: Int, kalin: Boolean = false) = TextView(context).apply {
        text = s
        textSize = boy.toFloat()
        setTextColor(renk)
        if (kalin) typeface = Typeface.DEFAULT_BOLD
    }

    private fun etiket(s: String, renk: Int = soluk) = yazi(s, 11, renk).apply {
        typeface = Typeface.MONOSPACE
        letterSpacing = 0.10f
    }

    private fun kutu(dolgu: Int, kenar: Int = dolgu) = GradientDrawable().apply {
        setColor(dolgu)
        setStroke(dp(1), kenar)
        cornerRadius = dp(16).toFloat()
    }

    private fun View.bagla(aciklama: String, islem: () -> Unit) {
        isFocusable = true
        contentDescription = aciklama
        foreground = RippleDrawable(ColorStateList.valueOf(0x337DAFFF), null, kutu(beyaz))
        setOnClickListener { islem() }
    }

    private fun LinearLayout.bosluk(n: Int) = addView(View(context), -1, dp(n))

    private fun LinearLayout.bolum(ad: String) {
        bosluk(22)
        addView(etiket(ad))
        bosluk(9)
    }

    private fun LinearLayout.ayir() = addView(View(context).apply { setBackgroundColor(cizgi) }, -1, dp(1))

    private fun rozet(ad: String, kazanildi: Boolean) = sutun().apply {
        gravity = Gravity.CENTER
        val simge = if (kazanildi) "★" else "☆"
        val renk = if (kazanildi) sari else soluk
        addView(yazi(simge, 26, renk).apply { gravity = Gravity.CENTER })
        addView(yazi(ad, 13, renk, kazanildi).apply { gravity = Gravity.CENTER })
        contentDescription = if (kazanildi) "$ad rozeti kazanıldı" else "$ad rozeti kilitli"
    }

    private fun profilKarti() = sutun().apply {
        background = kutu(panel, cizgi)
        setPadding(dp(18), dp(12), dp(18), dp(15))
        addView(satir().apply {
            addView(sutun().apply {
                addView(etiket("ANALİST PROFİLİ", nane))
                bosluk(4)
                addView(yazi(profil.ad, 24, beyaz, true).apply {
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                })
                addView(yazi("Adı düzenle  ›", 13, mavi))
            }, genis())
            addView(context.portre(R.drawable.analist, nane), dp(72), dp(72))
            bagla("Analist adı ${profil.ad}. Adı düzenle", duzenle)
        })
        bosluk(12)
        ayir()
        bosluk(12)
        val oran = profil.basari?.let { "%$it" } ?: "—"
        val sayilar = listOf("Çözülen" to "${profil.cozulen}", "Başarı" to oran, "Toplam puan" to "${profil.toplamPuan}")
        addView(satir().apply {
            sayilar.forEach { (ad, deger) ->
                addView(sutun().apply {
                    addView(yazi(deger, 20, beyaz, true).apply { typeface = Typeface.MONOSPACE })
                    addView(yazi(ad, 12, soluk))
                }, genis())
            }
        })
    }

    private fun vakaSatiri(mod: Mod) = satir().apply {
        val oyun = profil.devam(mod)?.oyun
        val (simge, renk) = when (mod) {
            Mod.EGITIM -> R.drawable.kitap to nane
            Mod.GECE -> R.drawable.ay to mavi
            Mod.BURS -> R.drawable.posta to sari
        }
        val durum = when {
            oyun != null -> "Devam et  ·  ${oyun.sayi}/3 bulgu"
            mod == Mod.EGITIM && profil.egitimTamam -> "Tamamlandı"
            else -> ""
        }
        val konu = when (mod) {
            Mod.EGITIM -> "Burs e-postasındaki sahte bağlantıyı bul."
            Mod.GECE -> "Gece silinen projenin izini sür."
            Mod.BURS -> "Kampüsten hangi gizli belge gönderildi?"
        }
        setPadding(dp(14), dp(16), dp(14), dp(16))
        minimumHeight = dp(72)
        addView(ImageView(context).apply {
            setImageResource(simge)
            setColorFilter(renk)
            background = kutu(Color.argb(22, Color.red(renk), Color.green(renk), Color.blue(renk)))
            setPadding(dp(9), dp(9), dp(9), dp(9))
        }, dp(40), dp(40))
        addView(sutun().apply {
            setPadding(dp(12), 0, dp(4), 0)
            addView(yazi(mod.baslik, 16, beyaz, true))
            addView(yazi(mod.tur, 13, renk))
            bosluk(5)
            addView(yazi(konu, 14, soluk))
            if (durum.isNotEmpty()) {
                bosluk(6)
                addView(yazi(durum, 12, nane))
            }
        }, genis())
        addView(yazi("›", 24, soluk))
        bagla("${mod.baslik}, ${mod.tur}. $konu $durum") { ac(mod) }
    }

    private fun LinearLayout.vakalar() {
        addView(sutun().apply {
            background = kutu(panel, cizgi)
            Mod.entries.forEachIndexed { i, mod ->
                if (i > 0) ayir()
                addView(vakaSatiri(mod))
            }
        })
        bosluk(10)
        addView(yazi("Her modun ilerlemesi bu cihazda ayrı kaydedilir.", 13, soluk))
    }

    private fun LinearLayout.profilBilgileri() {
        addView(profilKarti())
        bolum("ROZETLER")
        addView(satir().apply {
            background = kutu(panel, cizgi)
            setPadding(0, dp(6), 0, dp(12))
            addView(rozet("Eğitim", profil.egitimTamam), genis())
            addView(rozet("İlk vaka", profil.cozulen > 0), genis())
            addView(rozet("Tam puan", profil.rekor == 1000), genis())
        })
        bolum("SON SONUÇLAR")
        if (profil.gecmis.isEmpty()) {
            addView(yazi("Puanlı bir vakayı bitirdiğinde sonucunu burada göreceksin.", 14, soluk))
        } else {
            addView(yazi("Rekor ${profil.rekor} puan   ·   Devredilen ${profil.devredilen}", 14, mavi))
            bosluk(8)
            profil.gecmis.forEach { s ->
                ayir()
                addView(satir().apply {
                    setPadding(0, dp(12), 0, dp(12))
                    addView(yazi("${s.mod.baslik}  #${s.no}", 14, beyaz), genis())
                    addView(if (s.basarili) yazi("+${s.puan} puan", 14, nane) else yazi("Devredildi", 14, sari))
                })
            }
        }
        bosluk(24)
        addView(yazi("Sahne simgeleri · Twemoji\n© 2019 Twitter, Inc. ve katkıda bulunanlar\nhttps://github.com/twitter/twemoji\nhttps://creativecommons.org/licenses/by/4.0/", 11, soluk))
    }

    init {
        isVerticalScrollBarEnabled = false
        val ana = sutun().apply {
            setPadding(dp(18), dp(24), dp(18), dp(25))
            addView(etiket("KARAKUTU    /    v0.13.0", nane))
            bosluk(6)
            addView(yazi(sekme.ad, 30, beyaz, true))
            bosluk(20)
            if (sekme == Sekme.VAKALAR) vakalar() else profilBilgileri()
        }
        val en = if (resources.configuration.screenWidthDp > 580) dp(580) else -1
        addView(ana, FrameLayout.LayoutParams(en, -2, Gravity.CENTER_HORIZONTAL))
    }
}
