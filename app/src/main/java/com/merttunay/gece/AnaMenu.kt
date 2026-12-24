package com.merttunay.gece

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.RippleDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout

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
    private val duzenle: () -> Unit,
    private val agYukle: (AgBolumu) -> AgVakasi,
    private val agAc: (AgBolumu) -> Unit,
    private val tamamlananAglar: Set<AgBolumu>,
    private val dosya: DosyaAkisi,
    private val dosyaAc: () -> Unit,
    private val kapi: KapiVakasi,
    private val kapiTamam: Boolean,
    private val kapiAc: () -> Unit,
    private val hikayeAc: () -> Unit
) : Sayfa(context) {
    private val siradaki = profil.siradaki(tamamlananAglar)
    private val cozulenBolum = listOf(profil.egitimTamam, profil.geceTamam).count { it } + tamamlananAglar.size
    private val rozetler = listOf(
        Rozet("Eğitim", profil.egitimTamam, "Sahte Burs eğitimini bitir."),
        Rozet("Ağ izcisi", tamamlananAglar.size == AgBolumu.entries.size, "İkiz Sinyal ve Aradaki Yabancı bölümlerini çöz."),
        Rozet("Kalkan", kapiTamam, "Kapıdaki Deneme ek görevini çöz."),
        Rozet("İlk puanlı vaka", profil.cozulen > 0, "Gece Oturumu gibi puanlı bir vakayı çöz."),
        Rozet("Tam puan", profil.rekor == 1000, "Puanlı bir vakayı hatasız ve hazır komut almadan bitir. 1000 puan gerekir.")
    )
    private val beyaz = Color.rgb(234, 242, 255)
    private val soluk = Color.rgb(160, 181, 207)
    private val mavi = Color.rgb(126, 184, 255)
    private val panel = Color.rgb(16, 26, 44)
    private val cizgi = Color.rgb(37, 53, 74)

    private fun kutu(dolgu: Int, kenar: Int = dolgu) = context.kutu(dolgu, kenar, 16)

    private fun etiket(s: String, renk: Int = soluk) = yazi(s, 11, renk).apply {
        typeface = Typeface.MONOSPACE
        letterSpacing = 0.10f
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

    private class Rozet(val ad: String, val kazanildi: Boolean, val nasil: String)

    private fun rozet(r: Rozet) = sutun().apply {
        val (ad, kazanildi) = r.ad to r.kazanildi
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(2), dp(4), dp(2), dp(4))
        val simge = if (kazanildi) "★" else "☆"
        val renk = if (kazanildi) SARI else soluk
        addView(yazi(simge, 26, renk).apply { gravity = Gravity.CENTER })
        addView(yazi(ad, 13, renk, kazanildi).apply { gravity = Gravity.CENTER })
        bagla(if (kazanildi) "$ad rozeti kazanıldı" else "$ad rozeti kilitli") {
            bilgi(ad, (if (kazanildi) "★  Kazandın\n\n" else "☆  Henüz kazanmadın\n\n") + r.nasil)
        }
    }

    private fun profilKarti() = sutun().apply {
        background = kutu(panel, cizgi)
        setPadding(dp(18), dp(12), dp(18), dp(15))
        addView(satir().apply {
            addView(sutun().apply {
                addView(etiket("ANALİST PROFİLİ", NANE))
                bosluk(4)
                addView(yazi(profil.ad, 24, beyaz, true).apply {
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                })
                addView(yazi("Adı düzenle  ›", 13, mavi))
            }, genis())
            addView(context.portre(R.drawable.analist, NANE), dp(72), dp(72))
            bagla("Analist adı ${profil.ad}. Adı düzenle", duzenle)
        })
        bosluk(12)
        ayir()
        bosluk(12)
        addView(satir().apply {
            addView(yazi("İlk Nöbet", 15, beyaz, true), genis())
            addView(yazi(when {
                cozulenBolum < BOLUM -> "$cozulenBolum/$BOLUM bölüm"
                dosya.kapandi -> "Dosya kapandı"
                else -> "Sırada Son İz"
            }, 14, NANE, true))
        })
        bosluk(8)
        addView(satir().apply { adimCubugu(BOLUM, 8) { if (it < cozulenBolum) NANE else cizgi } }, -1, -2)
        bosluk(14)
        val sayilar = listOf("Rozet" to "${rozetler.count { it.kazanildi }}/${rozetler.size}",
            "Puanlı vaka" to "${profil.cozulen}", "Toplam puan" to "${profil.toplamPuan}")
        addView(satir().apply {
            sayilar.forEach { (ad, deger) ->
                addView(sutun().apply {
                    addView(yazi(deger, 20, beyaz, true).apply { typeface = Typeface.MONOSPACE })
                    addView(yazi(ad, 12, soluk))
                }, genis())
            }
        })
    }

    private fun vakaSatiri(ikon: View, baslik: String, tur: String, renk: Int, konu: String,
                           durum: String, aktif: Boolean, sec: () -> Unit) = satir().apply {
        setPadding(dp(14), dp(12), dp(14), dp(12))
        minimumHeight = dp(72)
        ikon.background = kutu(Color.argb(22, Color.red(renk), Color.green(renk), Color.blue(renk)))
        ikon.setPadding(dp(9), dp(9), dp(9), dp(9))
        addView(ikon, dp(40), dp(40))
        addView(sutun().apply {
            setPadding(dp(12), 0, dp(4), 0)
            addView(yazi(baslik, 16, beyaz, true))
            addView(yazi(tur, 13, renk))
            bosluk(5)
            addView(yazi(konu, 14, soluk))
            if (durum.isNotEmpty()) {
                bosluk(6)
                addView(yazi(if (aktif) "Sıradaki  ·  $durum" else durum, 13, if (aktif) SARI else NANE, true))
            }
        }, genis())
        if (aktif) background = kutu(0xFF102937.toInt(), NANE)
        addView(yazi(if (aktif) "→" else "›", 23, if (aktif) NANE else soluk))
        val aciklama = "$baslik, $tur. $konu $durum"
        bagla(if (aktif) "Sıradaki bölüm. $aciklama" else aciklama, sec)
    }

    private fun simge(resim: Int) = ImageView(context).apply { setImageResource(resim) }

    private fun terminalVakasi(mod: Mod): View {
        val oyun = profil.devam(mod)?.oyun
        val (resim, renk) = when (mod) {
            Mod.EGITIM -> R.drawable.kitap to NANE
            Mod.GECE -> R.drawable.ay to mavi
            Mod.BURS -> R.drawable.posta to SARI
        }
        val tamam = (mod == Mod.EGITIM && profil.egitimTamam) || (mod == Mod.GECE && profil.geceTamam)
        val aktif = (mod == Mod.EGITIM && siradaki == NobetBolumu.BURS) ||
            (mod == Mod.GECE && siradaki == NobetBolumu.GECE)
        val durum = when {
            oyun != null && tamam -> "Çözüldü  ·  Tekrar denemesi  ${oyun.sayi}/3"
            oyun != null -> "Devam et  ·  ${oyun.sayi}/3 bulgu"
            tamam -> "Çözüldü  ·  Yeniden oyna"
            aktif -> "Başla"
            else -> ""
        }
        val konu = oyun?.ders ?: when (mod) {
            Mod.EGITIM -> "E-postayı incele, komutları cezasız dene."
            Mod.GECE -> "Gece silinen projenin izini sür."
            Mod.BURS -> "Kampüsten hangi gizli belge gönderildi?"
        }
        return vakaSatiri(simge(resim).apply { setColorFilter(renk) }, mod.baslik, mod.tur, renk, konu, durum, aktif) { ac(mod) }
    }

    private fun agVakasi(bolum: AgBolumu): View {
        val oyun = agYukle(bolum)
        val ikiz = bolum == AgBolumu.IKIZ
        val aktif = siradaki == if (ikiz) NobetBolumu.IKIZ else NobetBolumu.ARACI
        val durum = when {
            oyun.bitti -> "Çözüldü  ·  Sonucu gör"
            bolum in tamamlananAglar -> "Çözüldü  ·  Tekrar denemesi  ${oyun.adim + 1}/3"
            oyun.basladi -> "Devam et  ·  Adım ${oyun.adim + 1}/3"
            else -> "Başla"
        }
        val konu = when {
            oyun.basladi && !oyun.bitti -> oyun.gorev
            ikiz -> "Ece’nin telefonunda aynı isimli iki ağ var."
            else -> "Bir duyuru yolda değişebilir mi?"
        }
        val ikon = if (ikiz) Sinyal(context) else simge(R.drawable.radar)
        val tur = "${bolum.saat}  •  " + if (ikiz) "Wi-Fi" else "Ağ haritası"
        return vakaSatiri(ikon, bolum.baslik, tur, NANE, konu, durum, aktif) { agAc(bolum) }
    }

    private fun kapiVakasi(): View {
        val adet = KapiVakasi.ADIMLAR.size
        val durum = when {
            kapi.bitti -> "Çözüldü  ·  Sonucu gör"
            kapiTamam -> "Çözüldü  ·  Tekrar denemesi  ${kapi.adim + 1}/$adet"
            kapi.basladi -> "Devam et  ·  Adım ${kapi.adim + 1}/$adet"
            else -> "Başla"
        }
        val konu = kapi.bilgi?.takeIf { kapi.basladi }?.hedef ?: "Biri Ece’nin şifresini deniyor. Saldırıyı bul, savunmayı kur."
        return vakaSatiri(simge(R.drawable.kalkan).apply { setColorFilter(SARI) }, "Kapıdaki Deneme",
            "00:54  •  Kali araçları", SARI, konu, durum, false, kapiAc)
    }

    private fun LinearLayout.vakalar() {
        val hazir = siradaki == NobetBolumu.SON_IZ
        addView(etiket(if (hazir && dosya.kapandi) "HİKÂYE 01   /   DOSYA KAPANDI" else "HİKÂYE 01   /   İLK NÖBET", NANE))
        bosluk(9)
        addView(sutun().apply {
            background = kutu(panel, cizgi)
            addView(terminalVakasi(Mod.EGITIM))
            for (bolum in AgBolumu.entries) {
                ayir()
                addView(agVakasi(bolum))
            }
            ayir()
            addView(terminalVakasi(Mod.GECE))
        })
        bosluk(12)
        if (hazir && !dosya.kapandi) {
            addView(context.altinDugme("03:30   •   Son İz   ›") { dosyaAc() }, -1, -2)
        } else if (hazir) {
            addView(yazi("✓  Son İz   ·   Yakalanma sahnesini izle  ›", 16, NANE, true).apply {
                gravity = Gravity.CENTER
                minimumHeight = dp(54)
                background = kutu(panel, cizgi)
                bagla("İlk dosyanın sonunu izle") { dosyaAc() }
            }, -1, -2)
        } else {
            addView(yazi("Son İz   •   $cozulenBolum/$BOLUM bölüm çözüldü. Dördünü de çözünce son ipucu açılır.", 14, soluk))
        }
        bolum("EK GÖREV")
        addView(sutun().apply {
            background = kutu(panel, cizgi)
            addView(kapiVakasi())
            // Yarım kalmış puanlı deneme varsa ona da dönülebilsin.
            if (profil.devam(Mod.BURS) != null) {
                ayir()
                addView(terminalVakasi(Mod.BURS))
            }
        })
        bosluk(22)
        addView(context.kilitliHikaye(), -1, -2)
        bosluk(10)
        addView(yazi("Her modun ilerlemesi bu cihazda ayrı kaydedilir.", 13, soluk))
    }

    private fun LinearLayout.profilBilgileri() {
        addView(profilKarti())
        bosluk(12)
        addView(yazi("Karakutu nasıl başladı?    ›", 16, NANE, true).apply {
            gravity = Gravity.CENTER
            minimumHeight = dp(50)
            background = kutu(panel, cizgi)
            bagla("Giriş hikâyesini tekrar izle", hikayeAc)
        }, -1, -2)
        bolum("ROZETLER")
        addView(satir().apply {
            background = kutu(panel, cizgi)
            isBaselineAligned = false
            setPadding(dp(4), dp(6), dp(4), dp(8))
            rozetler.forEach { addView(rozet(it), genis().apply { height = -1 }) }
        })
        bosluk(6)
        addView(yazi("Nasıl kazanıldığını görmek için rozete dokun.", 13, soluk))
        bolum("SON SONUÇLAR")
        if (profil.gecmis.isEmpty()) {
            addView(yazi("Puanlı bir vakayı bitirdiğinde sonucunu burada göreceksin.", 14, soluk))
        } else {
            addView(yazi("Rekor ${profil.rekor} puan   ·   Çözme oranı %${profil.basari ?: 0}   ·   Devredilen ${profil.devredilen}", 14, mavi))
            bosluk(8)
            profil.gecmis.forEach { s ->
                ayir()
                addView(satir().apply {
                    setPadding(0, dp(12), 0, dp(12))
                    addView(yazi("${s.mod.baslik}  #${s.no}", 14, beyaz), genis())
                    addView(if (s.basarili) yazi("+${s.puan} puan", 14, NANE) else yazi("Devredildi", 14, SARI))
                })
            }
        }
        bosluk(24)
        addView(yazi("Sahne simgeleri · Twemoji\n© 2019 Twitter, Inc. ve katkıda bulunanlar\nhttps://github.com/twitter/twemoji\nhttps://creativecommons.org/licenses/by/4.0/", 11, soluk))
    }

    init {
        isVerticalScrollBarEnabled = false
        ana.apply {
            setPadding(dp(18), dp(24), dp(18), dp(25))
            addView(etiket("KARAKUTU    /    v0.20.1", NANE))
            bosluk(6)
            addView(yazi(sekme.ad, 30, beyaz, true))
            bosluk(20)
            if (sekme == Sekme.VAKALAR) vakalar() else profilBilgileri()
        }
    }

    private companion object {
        const val BOLUM = 4
    }
}
