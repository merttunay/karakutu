package com.merttunay.gece

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class TurnuvaEkrani(
    context: Context,
    private var oyun: Turnuva,
    private val geri: () -> Unit,
    private val bursBasligi: String,
    private val bursAc: () -> Unit,
    private val kaydet: (String) -> Unit
) : Sayfa(context) {
    private val uyari = yazi("", 16, SARI).apply {
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }

    private fun sekme(ad: String, izleyici: Boolean) = tus(ad) { oyun.ziyaretci = izleyici; goster() }.apply {
        isSelected = oyun.ziyaretci == izleyici
        if (isSelected) {
            setTextColor(GECE)
            background = context.kutu(NANE, KENAR)
        }
    }

    private fun ipucu() {
        val metin = when (oyun.asama) {
            Asama.PANO -> "İzleyici görünümüne geç. Afişle kartı karşılaştır. Kapıdaki okuyucu hangisinde bir geçiş kodu bulur?"
            Asama.PAYLASIM -> "İzleyicinin maça gelmek için hangi bilgilere ihtiyacı var? Hangi bilgi yayın odasının kapısını açıyor?"
            Asama.KAPI -> "Kapı, ekrandaki kod geçerliyse açılır. İzleyicinin kaydettiği eski kodu nasıl geçersiz kılabilirsin?"
            Asama.SON -> return
        }
        bilgi("İpucu", metin)
    }

    private fun ece(metin: String) = mesaj(R.drawable.ece, "Ece  ·  Yayın görevlisi", metin, true)

    private fun sonuc(hata: String) {
        if (hata.isEmpty()) {
            goster()
            return
        }
        uyari.text = hata
        uyari.visibility = VISIBLE
        post { smoothScrollTo(0, ana.height) }
    }

    private fun afis() = FrameLayout(context).apply {
        background = context.kutu(PANEL, KENAR)
        clipToOutline = true
        addView(ImageView(context).apply {
            setImageResource(R.drawable.lab)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.CENTER_CROP
            maxHeight = dp(166)
        }, -1, -1)
        addView(sutun().apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(0x24090C21, 0xFF090C21.toInt()))
            gravity = Gravity.BOTTOM
            setPadding(dp(16), dp(45), dp(16), dp(14))
            addView(yazi("KAMPÜS LİGİ     /     FİNAL", 14, NANE, true))
            addView(yazi("Gece Turnuvası", 26, KREM, true))
            addView(yazi("22.00   •   LAB 12   •   İzleyici girişi", 15))
        }, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
    }

    private fun kart() = satir().apply {
        background = context.kutu(SARI, KREM)
        setPadding(dp(16), dp(12), dp(16), dp(12))
        addView(sutun().apply {
            addView(yazi("YAYIN ODASI   /   EKİP KARTI", 13, GECE, true))
            addView(yazi(Turnuva.ESKI_KOD, 30, GECE, true).apply { typeface = Typeface.MONOSPACE })
            addView(yazi("Sadece görevliler için", 14, GECE))
        }, genis())
        addView(ImageView(context).apply {
            setImageResource(R.drawable.kilit)
            setColorFilter(GECE)
        }, dp(44), dp(44))
    }

    private fun pano() {
        ece(if (oyun.ziyaretci) "İzleyici de iki paylaşımı görmüş. Sence kapıyı hangisiyle açtı? O paylaşıma dokun."
              else "Finali birazdan canlı yayınlayacağız. Bir izleyici yayın odasına girmiş. Ona kart vermedik. Nasıl girdiğini bulabilir misin?")
        ana.addView(yazi("Turnuva panosu", 21, KREM, true))
        ana.addView(yazi("Ekip yayını yönetir. İzleyici maçı tribünden izler. İki sekmeye de dokun ve paylaşımları karşılaştır.", 15, SOLUK))
        ara()
        ana.addView(satir().apply {
            addView(sekme("Ekip", false), genis())
            addView(sekme("İzleyici", true), genis().apply { marginStart = dp(8) })
        })
        ara()
        val kimlik = if (oyun.ziyaretci) "İZLEYİCİ   •   Herkese açık pano" else "EKİP   •   Ece’nin gördüğü pano"
        ana.addView(yazi(kimlik, 14, if (oyun.ziyaretci) SARI else NANE, true).apply {
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        })
        ara()
        ana.addView(afis().apply {
            contentDescription = "Final afişi, saat 22, LAB 12, izleyici girişi"
            setOnClickListener { sonuc(oyun.incele(false)) }
        })
        ara()
        ana.addView(kart().apply {
            contentDescription = "Yayın odası ekip kartı, ${Turnuva.ESKI_KOD}, sadece görevliler için"
            setOnClickListener {
                if (oyun.ziyaretci) sonuc(oyun.incele(true))
                else AlertDialog.Builder(context).setTitle("Ekip panosu")
                    .setMessage(oyun.incele(true))
                    .setPositiveButton("İzleyici olarak bak") { _, _ ->
                        oyun.ziyaretci = true
                        goster()
                    }.setNegativeButton("Geri", null).show()
            }
        })
    }

    private fun anahtar(ad: String, acik: Boolean, degistir: (Boolean) -> Unit) = Switch(context).apply {
        text = ad
        textSize = 16f
        setTextColor(KREM)
        minHeight = dp(54)
        switchPadding = dp(8)
        isChecked = acik
        setOnCheckedChangeListener { _, durum ->
            degistir(durum)
            uyari.visibility = GONE
            kaydet(oyun.kayit())
        }
    }

    private fun paylasim() {
        ece("Kartı herkes görebiliyormuş! İzleyiciler maçı bulabilsin ama yayın odasına sadece görevliler girebilsin.")
        ana.addView(yazi("İzleyici ne görsün?", 21, KREM, true))
        ana.addView(yazi("Bir seçeneği kapatınca altındaki paylaşım izleyiciden gizlenir. Ekip ikisini de görür.", 15, SOLUK))
        fun izin(ad: String, ornek: View, acik: Boolean, degistir: (Boolean) -> Unit) {
            val gizli = yazi("İzleyiciden gizli", 16, SOLUK).apply {
                gravity = Gravity.CENTER
                background = context.kutu(PANEL, KENAR)
            }
            fun onizle(goster: Boolean) {
                ornek.visibility = if (goster) VISIBLE else INVISIBLE
                gizli.visibility = if (goster) GONE else VISIBLE
            }
            ana.addView(anahtar(ad, acik) { degistir(it); onizle(it) })
            ana.addView(FrameLayout(context).apply {
                addView(ornek, -1, -2)
                addView(gizli, -1, -1)
            })
            onizle(acik)
        }
        izin("Final afişi", afis(), oyun.afisAcik) { oyun.afisAcik = it }
        izin("Ekip kartı", kart(), oyun.kartAcik) { oyun.kartAcik = it }
        ara()
        ana.addView(context.altinDugme("Ayarları uygula") { sonuc(oyun.uygula()) })
    }

    private fun kapi() {
        val bitti = oyun.asama == Asama.SON
        ece(when {
            bitti -> "Eski kodla kapı açılmadı. Ekibimiz yayın odasında, izleyiciler tribünde. Canlı yayına giriyoruz!"
            oyun.yenilendi -> "Yeni kodu sadece ekibe gönderdim. Şimdi eski kopyayı ve benim kartımı kapıda dene."
            else -> "İzleyici kartın ekran görüntüsünü almış. Kartı artık panoda göremiyor. Peki eski kopya kapıyı açar mı? “Geçişi dene” düğmesine bas."
        })
        if (bitti) {
            ana.addView(afis())
            ara()
        }
        ana.addView(yazi(if (bitti) "Geçiş sonucu" else "Yayın odası kapısı", 22, KREM, true))
        ara()
        val okuyucu = sutun().apply {
            background = context.kutu(PANEL, KENAR)
            setPadding(dp(15), dp(14), dp(15), dp(14))
        }
        okuyucu.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        fun tara(okunan: Int) {
            okuyucu.removeAllViews()
            fun sonucSatiri(kim: String, kod: String, gecer: Boolean, okundu: Boolean) {
                val renk = if (!okundu) SOLUK else if (gecer) NANE else SARI
                val durum = if (!okundu) "Bekliyor" else if (gecer) "✓ Geçti" else "× Reddedildi"
                okuyucu.addView(satir().apply {
                    addView(View(context).apply { background = context.kutu(renk, renk, 3) }, dp(5), dp(42))
                    addView(sutun().apply {
                        setPadding(dp(12), 0, 0, 0)
                        addView(yazi(kim, 15, SOLUK))
                        addView(yazi("$kod   •   $durum", 19, renk, true))
                    }, genis())
                })
            }
            sonucSatiri("İzleyici  /  Ekran görüntüsü", Turnuva.ESKI_KOD, oyun.kopyaGecer, okunan >= 1)
            okuyucu.addView(View(context), -1, dp(16))
            sonucSatiri("Ece  /  Ekip kartı", oyun.ekipKodu, oyun.ekipGecer, okunan >= 2)
        }
        ana.addView(okuyucu)
        tara(if (bitti) 2 else 0)
        ara()
        if (bitti) {
            ana.addView(yazi("Vaka çözüldü", 22, NANE, true))
            ana.addView(yazi("Kartı panodan gizledin. Eski kopya hâlâ geçerliydi. Kodu yenileyince o kopya da kapıyı açamadı.", 16))
            ara()
            ana.addView(yazi("Aklında kalsın  •  Paylaştığın bir kodu gizlemek yetmez, yenilemen gerekir.", 15, SARI))
            ara(18)
            ana.addView(yazi("21.46   •   Ece’den yeni mesaj", 14, NANE, true))
            ana.addView(yazi("“Turnuva grubuna bir burs formu geldi. Geçen dönemki mesajı hatırladın mı? Bu kez gerçekten okul mu göndermiş?”", 16))
            ara()
            ana.addView(context.altinDugme("$bursBasligi  →", bursAc).apply { textSize = 18f })
            ara()
            ana.addView(tus("Tekrar oyna") { oyun = Turnuva(); goster() })
        } else {
            val kilit = anahtar("Kapıyı herkese kilitle", oyun.kilitli) {
                oyun.kilitli = it
                tara(0)
            }
            val yenile = tus("Ekip kodunu yenile") { oyun.yenile(); goster() }
            ana.addView(kilit)
            if (!oyun.yenilendi) {
                ana.addView(yenile)
                ara()
            }
            val dene = context.altinDugme("Geçişi dene") {}
            ana.addView(dene)
            dene.setOnClickListener {
                uyari.visibility = GONE
                dene.isEnabled = false
                kilit.isEnabled = false
                yenile.isEnabled = false
                dene.text = "Ece’nin kartı okunuyor…"
                tara(1)
                dene.postDelayed({
                    if (!dene.isAttachedToWindow) return@postDelayed
                    tara(2)
                    dene.text = "Tekrar dene"
                    kilit.isEnabled = true
                    yenile.isEnabled = true
                    dene.isEnabled = true
                    sonuc(oyun.dene())
                }, if (android.animation.ValueAnimator.areAnimatorsEnabled()) 700L else 0L)
            }
        }
    }

    private fun goster() {
        kaydet(oyun.kayit())
        ana.removeAllViews()
        val baslik = when (oyun.asama) {
            Asama.PANO -> "1/3   Pano"
            Asama.PAYLASIM -> "2/3   Paylaşım"
            Asama.KAPI -> "3/3   Kapı"
            Asama.SON -> "Final"
        }
        ust(baslik, geri, if (oyun.asama == Asama.SON) null else ::ipucu)
        when (oyun.asama) {
            Asama.PANO -> pano()
            Asama.PAYLASIM -> paylasim()
            Asama.KAPI, Asama.SON -> kapi()
        }
        uyari.visibility = GONE
        uyari.setPadding(0, dp(12), 0, dp(8))
        ana.addView(uyari)
        scrollTo(0, 0)
        ana.alpha = 0.6f
        ana.animate().alpha(1f).setDuration(160).start()
    }

    init { goster() }
}
