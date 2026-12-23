package com.merttunay.gece

import android.animation.ValueAnimator
import android.app.AlertDialog
import android.content.Context
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.*

class AgEkrani(
    context: Context,
    private var oyun: AgVakasi,
    private val geri: () -> Unit,
    private val siradaki: () -> NobetBolumu,
    private val devam: () -> Unit,
    private val kaydet: (AgVakasi) -> Unit
) : Sayfa(context) {
    private val ikiz = oyun.bolum == AgBolumu.IKIZ
    private var oncekiAdim = -1

    private fun sonuc(uyari: String = "") {
        if (uyari.isNotEmpty()) return bilgi("Tekrar incele", uyari)
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        goster()
    }

    private fun ipucu() {
        val metin = if (ikiz) when (oyun.adim) {
            0 -> "Birden fazla erişim noktası aynı adı taşıyabilir. Kayıtlı profil ile Ece’nin bağlantısında güvenlik türü aynı mı?"
            1 -> "Okulun adresi ada.test. Sonundaki .test dâhil tam alan adını karşılaştır. Bir logoyu herkes kopyalayabilir."
            else -> "Telefon kaydettiği bir ağa tekrar katılabilir. Kaydedilen profili kaldırıp olayı kampüs ekibine bildir."
        } else when (oyun.adim) {
            0 -> "Aynı duyuru numarasına bak. Okul ne gönderdi? Telefon ne aldı? Kayıtlar hangi iddiayı destekliyor?"
            1 -> "Üç noktayı tekrar incele. Ortadaki cihaz bağlantıyı görebiliyor. Mesajı da okuyabiliyor mu?"
            else -> "Kimlik uyarısının birden çok nedeni olabilir. Doğrulanmamış sayfada bilgi paylaşmadan nasıl yardım alırsın?"
        }
        bilgi("İpucu  ·  Ücretsiz", metin)
    }

    private fun girisBolumu() {
        ust(oyun.bolum.baslik, geri, if (oyun.bitti) null else ::ipucu)
        ana.addView(yazi("${oyun.bolum.saat}   •   " + (if (ikiz) "KAMPÜS KAFE" else "AĞ LABORATUVARI") +
            if (oyun.bitti) "   /   ÇÖZÜLDÜ" else "   /   ${oyun.adim + 1} / 3", 13, NANE, true))
        ara()
        if (ikiz && (oyun.adim == 0 || oyun.bitti)) {
            ana.addView(ImageView(context).apply {
                setImageResource(R.drawable.kafe)
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = context.kutu(PANEL, PANEL)
                clipToOutline = true
            }, -1, dp(138))
            ara()
        }
    }

    private fun mesaj(metin: String, ece: Boolean = ikiz) {
        mesaj(if (ece) R.drawable.ece else R.drawable.ofis, if (ece) "Ece" else "Ağ ekibi", metin)
    }

    private fun baslik(ad: String, detay: String) {
        ana.addView(yazi(ad, 20, KREM, true))
        ana.addView(yazi(detay, 15, SOLUK))
        ara()
    }

    private fun aglar() {
        mesaj(oyun.bolum.mesaj)
        baslik("Hangi bağlantı şüpheli?", "Ece’nin Wi-Fi listesini okulun profiliyle karşılaştır. Ayrıntılar için bir ağa dokun.")
        ana.addView(tus(if (oyun.profilGoruldu) "Okul profili   •   ADA-KAMPUS / Kurumsal" else "Okulun kayıtlı profilini aç  ›") {
            oyun.profilAc()
            goster()
            bilgi("Kampüs rehberi", "ADA-KAMPUS  •  Kurumsal\nAda-Misafir  •  Açık\n\nKampüs ağı kurulu okul profilini kullanır. Wi-Fi için web sayfasında burs şifresi istenmez.")
        })
        fun satirEkle(ag: AgSecimi, ad: String, tur: String, sinyal: Int) {
            val bagli = ag == AgSecimi.ACIK
            val durum = if (bagli) "Bağlı  •  $tur" else tur
            ara(7)
            ana.addView(satir().apply {
                background = context.kutu(PANEL, if (bagli) NANE else KENAR)
                setPadding(dp(14), dp(10), dp(14), dp(10))
                addView(Sinyal(context, sinyal), dp(28), dp(28))
                addView(sutun().apply {
                    setPadding(dp(16), 0, 0, 0)
                    addView(yazi(ad, 16, KREM, true))
                    addView(yazi(durum, 14, if (bagli) NANE else SOLUK))
                }, genis())
                addView(yazi("›", 24, SOLUK))
                isFocusable = true
                contentDescription = "$ad, $durum. Ağ ayrıntılarını incele"
                setOnClickListener {
                    val guc = if (sinyal == 3) "Çok iyi" else "Orta"
                    val kayit = if (bagli) "Otomatik katılım açık" else "Bağlı değil"
                    AlertDialog.Builder(context).setTitle(ad)
                        .setMessage("Güvenlik  •  $tur\nSinyal  •  $guc\n$kayit\n\nBu bağlantı okulun profiliyle çelişiyor mu?")
                        .setNegativeButton("Geri", null)
                        .setPositiveButton("Şüpheli olarak işaretle") { _, _ -> sonuc(oyun.agSec(ag)) }.show()
                }
            })
        }
        satirEkle(AgSecimi.KURUMSAL, "ADA-KAMPUS", "Kurumsal", 3)
        satirEkle(AgSecimi.ACIK, "ADA-KAMPUS", "Açık", 3)
        satirEkle(AgSecimi.MISAFIR, "Ada-Misafir", "Açık", 2)
        ara()
        ana.addView(yazi("Ece’nin telefonu  •  Kurgu kayıtlar", 13, SOLUK))
    }

    private fun portal() {
        mesaj("Bağlandığım ağ açıkmış. Bu sayfayı gösterdi. Henüz şifre girmedim.")
        baslik("Sayfa kime ait?", "Okul ada.test ve alt alanlarını kullanır. Okul dışına gittiğini gösteren kanıta dokun.")
        ana.addView(sutun().apply {
            background = context.kutu(PANEL, KENAR)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            addView(yazi("SAYFA ÖNİZLEMESİ   •   22:37", 13, SOLUK))
            addView(tus("https://ada-kayit.test/wifi") {
                oyun.adresSec()
                sonuc()
            }, -1, -2)
            addView(yazi("Wi-Fi erişimi", 24, KREM, true).apply { setPadding(0, dp(22), 0, dp(12)) })
            addView(tus("Ada Üniversitesi  •  Öğrenci girişi", KREM) {
                bilgi("Sayfa başlığı", "Okulun adını başka bir sayfa da yazabilir. Adres çubuğunu incele.")
            }, -1, -2)
            addView(yazi("Burs hesabınla devam et", 16, SOLUK).apply { setPadding(0, dp(16), 0, dp(8)) })
            addView(tus("Burs şifresi isteniyor", SARI) {
                bilgi("Şüpheli istek", "Bu istek okulun kuralına uymuyor. Şifrenin hangi siteye gideceğini nereden anlayabilirsin?")
            }, -1, -2)
        })
        ara()
        ana.addView(yazi("Ece’nin ekran görüntüsü  •  Bilgi girilemez.", 14, SOLUK))
    }

    private fun koru() {
        mesaj(when {
            oyun.bagli -> "ada-kayit.test! Burs formundaki adresin aynısı. Sayfayı kapattım ama Wi-Fi simgesi hâlâ yanıyor."
            oyun.kayitli -> "Bağlantı kesildi. Kafeye tekrar gelirsem telefonum bu ağa kendiliğinden katılır mı?"
            else -> "Artık o ağ kayıtlı değil. Ekran görüntüsü bende. Kampüs ekibine haber verelim mi?"
        })
        baslik("Ece’nin telefonunu koru", "Şüpheli bağlantıyı sonlandır, tekrar bağlanmasını önle ve bulguyu bildir.")
        ana.addView(sutun().apply {
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = context.kutu(PANEL, KENAR)
            addView(yazi("ADA-KAMPUS   /   Açık", 18, KREM, true))
            addView(yazi(if (oyun.bagli) "Bağlı" else "Bağlantı kesildi", 16, if (oyun.bagli) SARI else NANE))
            addView(yazi(if (oyun.kayitli) "Otomatik katılım açık" else "Profil unutuldu", 16, if (oyun.kayitli) SARI else NANE))
        })
        if (oyun.bagli) {
            ara()
            ana.addView(tus("Bağlantıyı kes") { oyun.baglantiyiKes(); goster() })
        }
        if (oyun.kayitli) {
            ara()
            ana.addView(tus("Bu ağı unut") { oyun.unut(); goster() })
        }
        eylem("Kampüs ekibine bildir  →") { sonuc(oyun.bildir()) }
    }

    private fun yol() {
        val sifreli = oyun.adim == 1
        mesaj(if (sifreli) "Şimdi aynı duyuruyu doğrulanmış HTTPS bağlantısıyla tekrar oynatıyoruz. Aracı ne görebiliyor?"
            else oyun.bolum.mesaj)
        baslik(if (sifreli) "İkinci deneme  •  HTTPS" else "Duyuru 47  •  HTTP",
            if (sifreli) "Okulun kimliği doğrulandı. Üç noktayı yeniden incele."
            else "Kafedeki şifresiz aktarımın canlandırması. Duyuruyu takip etmek için üç noktaya dokun.")
        val noktalar = listOf("Okul", "Aracı", "Telefon")
        val orijinal = "47  /  Burs başvuruları kapandı."
        val kayitlar = listOf(
            orijinal,
            if (sifreli) "İçerik şifreli  •  ▪▪▪▪ ▪▪▪▪" else "47  /  Metin okunabiliyor. Çıkışta bir bağlantı var.",
            if (sifreli) orijinal else "47  /  Son başvuru! ada-kayit.test"
        )
        fun kaydiAc(i: Int) {
            if (i in oyun.okunan) return
            oyun.incele(i)
            goster()
        }
        ana.addView(sutun().apply {
            setPadding(dp(6), dp(8), dp(6), dp(10))
            background = context.kutu(0xFF0D1228.toInt(), KENAR)
            addView(FrameLayout(context).apply {
                addView(PaketYolu(context, sifreli), -1, -1)
                addView(satir().apply {
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                    for (i in noktalar.indices) {
                        addView(View(context).apply { setOnClickListener { kaydiAc(i) } },
                            LinearLayout.LayoutParams(0, -1, 1f))
                    }
                }, -1, -1)
            }, -1, dp(48))
            addView(satir().apply {
                noktalar.forEachIndexed { i, ad ->
                    val goruldu = i in oyun.okunan
                    addView(tus(if (goruldu) "✓ $ad" else ad, if (goruldu) NANE else KREM) {
                        kaydiAc(i)
                    }, genis().apply { setMargins(dp(3), 0, dp(3), 0) })
                }
            })
        })
        noktalar.forEachIndexed { i, ad ->
            ara(7)
            val goruldu = i in oyun.okunan
            ana.addView(yazi("$ad   •   " + if (goruldu) kayitlar[i] else "İncelenmedi", 15, if (goruldu) KREM else SOLUK).apply {
                background = context.kutu(PANEL, if (goruldu) KENAR else PANEL)
                minimumHeight = dp(48)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                if (goruldu) accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
                else setOnClickListener { kaydiAc(i) }
            })
        }
        ara(14)
        if (oyun.okunan.size < 3) {
            ana.addView(yazi("${oyun.okunan.size}/3 nokta incelendi", 15, NANE, true))
            return
        }
        ana.addView(yazi(if (sifreli) "Aracı ne gördü?" else "Kayıtlar neyi kanıtlıyor?", 18, KREM, true))
        ara()
        ana.addView(tus(if (sifreli) "Veri geçti, metin okunamadı" else "Ece’nin şifresi çalındı", KREM) {
            sonuc(oyun.karar(sifreli))
        })
        ara()
        ana.addView(tus(if (sifreli) "Duyurunun tamamını okudu" else "Duyuru yolda değişti", KREM) {
            sonuc(oyun.karar(!sifreli))
        })
    }

    private fun uyari() {
        mesaj("Duyuruyu güvenli bağlantıda aynen aldım. Şimdi okulun sayfasını açarken bu uyarı çıktı. Devam edeyim mi?", true)
        baslik("Son karar", "Ece’nin ekranındaki uyarıyı incele.")
        ana.addView(sutun().apply {
            background = context.kutu(PANEL, SARI)
            setPadding(dp(16), dp(18), dp(16), dp(18))
            addView(yazi("https://portal.ada.test", 15, SOLUK))
            addView(yazi("Bağlantı gizli değil", 22, SARI, true))
            addView(yazi("Tarayıcı bu sitenin kimliğini doğrulayamadı. Beklenen ad ile sunucunun sertifikası uyuşmuyor."))
        })
        ara(16)
        ana.addView(tus("Adresi tanıyorum, devam et", KREM) { sonuc(oyun.karar(false)) })
        ara()
        ana.addView(tus("Sayfayı kapat ve okuldan doğrula", KREM) { sonuc(oyun.karar(true)) })
    }

    private fun kapanis() {
        mesaj(if (ikiz) "Bildirimi inceledik. Açık ADA-KAMPUS okula ait değil. Kafede ağı taklit eden bir cihaz bulduk."
            else "Ece sayfayı kapattı ve kayıtlı numaramızı aradı. Uyarı tek başına saldırıyı kanıtlamaz. İnceleme başlattık.", false)
        baslik(if (ikiz) "Sahte ikiz  /  Evil Twin" else "Araya girme  /  MITM",
            if (ikiz) "Taklit ağ okulun adını kullandı. Ece şifresini girmedi. HTTPS görülmesi sayfanın okula ait olduğunu kanıtlamaz."
            else "Aracı, şifresiz duyuruyu değiştirip burs adresini ekledi. Doğrulanmış HTTPS denemesinde içerik korunarak ulaştı.")
        ana.addView(yazi("Aklında kalsın  •  " + if (ikiz) "Tanıdık bir ağ adı güvenli olduğunu göstermez. Şifre isteyen sayfanın adresine bak."
            else "HTTPS içeriği yolda korur. Tarayıcı kimlik uyarısı verirse devam etme.", 15, SARI))
        ara()
        val hedef = siradaki()
        val haber = when (hedef) {
            NobetBolumu.BURS -> "21:46   •   Ece\nHer şey turnuva grubundaki burs mesajıyla başladı. Bağlantıyı birlikte inceleyelim."
            NobetBolumu.IKIZ -> "22:37   •   Ece\nKafede aynı isimde iki ağ vardı. Telefonum hangisine bağlandı?"
            NobetBolumu.ARACI -> "23:15   •   Ağ ekibi\nKafede burs sayfasına yönlendiren bir duyuru da var. Okulun kopyasıyla eşleşmiyor."
            NobetBolumu.GECE -> "02:18   •   Yeni ihbar\nLaboratuvar yeniden açık ama bir proje kayıp. Oturum kayıtlarına bakalım."
            NobetBolumu.SON_IZ -> "03:30   •   Ece\nDört bölümün kayıtları elimizde. Burs tuzağını kimin kurduğunu bulalım."
        }
        ana.addView(yazi(haber, 16).apply {
            background = context.kutu(PANEL, KENAR)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        })
        eylem("${hedef.baslik}  →", devam)
        ara()
        ana.addView(tus("Tekrar oyna") { oyun = AgVakasi(oyun.bolum); goster() })
    }

    private fun goster() {
        kaydet(oyun)
        ana.removeAllViews()
        girisBolumu()
        when {
            oyun.bitti -> kapanis()
            !ikiz && oyun.adim < 2 -> yol()
            !ikiz -> uyari()
            oyun.adim == 0 -> aglar()
            oyun.adim == 1 -> portal()
            else -> koru()
        }
        if (oyun.adim != oncekiAdim) {
            oncekiAdim = oyun.adim
            scrollTo(0, 0)
            if (ValueAnimator.areAnimatorsEnabled()) {
                ana.alpha = 0.45f
                ana.animate().alpha(1f).setDuration(190).start()
            }
        }
    }

    init { goster() }
}
