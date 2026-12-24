package com.merttunay.gece

import android.animation.ValueAnimator
import android.content.Context
import android.widget.ImageView

class NobetRaporu(
    context: Context,
    private val oyun: DosyaAkisi,
    private val geri: () -> Unit,
    private val kaydet: (Boolean) -> Unit
) : Sayfa(context) {
    private var sayfa = oyun.adim

    private fun not(s: String, renk: Int = SOLUK) {
        ana.addView(yazi(s, 16, renk))
        ara()
    }

    private fun baslik(etiket: String, ad: String, ipucu: String = "") {
        ust(etiket, geri, if (ipucu.isEmpty()) null else ({ bilgi("İpucu", ipucu) }))
        ana.addView(yazi(ad, 26, KREM, true))
        ara()
    }

    private fun kart(ad: String, metin: String, secili: Boolean = false, tikla: (() -> Unit)? = null) {
        ana.addView(sutun().apply {
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = if (secili) context.kutu(0xFF103339.toInt(), NANE) else context.kutu(PANEL, KENAR)
            addView(yazi((if (secili) "✓   " else "") + ad, 15, if (secili) NANE else SARI, true))
            addView(yazi(metin).apply { setPadding(0, dp(3), 0, 0) })
            if (tikla != null) {
                isFocusable = true
                isSelected = secili
                contentDescription = "$ad. $metin"
                setOnClickListener { tikla() }
            }
        }, -1, -2)
        ara(8)
    }

    private fun sec(i: Int) {
        oyun.isaretle(i)
        yenile()
    }

    private fun pano() {
        baslik("03:30   /   SON İZ", "İlk nöbetin son ipucu", "Bir isim ya da saat arama. Birbirinden farklı ekranlarda görünen web adreslerine bak.")
        not("Ece  •  “Aynı burs adresine çıkan üç kaydı işaretler misin?”", KREM)
        val izler = listOf(
            "21:46   /   Burs formu" to "Başvuru   ·   ada-kayit.test/onay",
            "22:37   /   Kafedeki Wi-Fi" to "Giriş   ·   ada-kayit.test/wifi",
            "23:15   /   Değişen duyuru" to "Son başvuru!   ·   ada-kayit.test",
            "02:18   /   Kayıp proje" to "02:15   ·   Dosya bir oturumdan silindi."
        )
        izler.forEachIndexed { i, (ad, satir) -> kart(ad, satir, oyun.secili(i)) { sec(i) } }
        not("Seçilen kayıt  ·  ${izler.indices.count { oyun.secili(it) }}   ·   Kaldırmak için tekrar dokun.")
        eylem("İzleri birleştir  →") { yenile(oyun.birlestir()) }
    }

    private fun kamera() {
        baslik("03:34   /   KAMPÜS KAFE", "Cihazı kim açtı?", "Aynı dakikada iki cihaz açılmış. Hem etiketi hem saati tutan kaydı seç.")
        not("Üç iz aynı burs sayfasına çıktı. Dosyayı kimin sildiğini henüz bilmiyoruz.")
        kart("Ağ ekibi   •   Bulunan cihaz", "K-41   /   İlk açılış 22:31\nTaklit ağ bu cihazdan yayın yapmış.")
        not("Güvenlik üç kamera kaydı paylaştı. Üçü de turnuva finalisti. Hangi kayıt bulunan cihazla eşleşiyor?", KREM)
        kart("22:31   •   Selin", "K-14 etiketli cihazı açıyor.", oyun.secili(0)) { sec(0) }
        kart("22:31   •   Bora", "K-41 etiketli cihazı açıyor.", oyun.secili(1)) { sec(1) }
        kart("22:45   •   Can", "K-41’in etiketini kontrol ediyor.", oyun.secili(2)) { sec(2) }
        eylem("Güvenliğe bildir  →") { yenile(oyun.guvenligeBildir()) }
    }

    private fun yakalama() {
        baslik("04:10   /   DOSYA 01 KAPANDI", "Bora yakalandı")
        ana.addView(ImageView(context).apply {
            setImageResource(R.drawable.yakalama)
            adjustViewBounds = true
            background = context.kutu(PANEL, KENAR)
            clipToOutline = true
            contentDescription = "Kafede iki güvenlik görevlisi ve cihazın başında Bora."
        }, -1, -2)
        ara(15)
        not("Güvenlik ekibi seçtiğin kayıttan Bora’yı tanıdı. Saat 03:45’te yerinde bırakılan cihazı almaya döndüğünde onu kafede yakaladı.", KREM)
        kart("Bora’nın ifadesi", "“Turnuvada rakip takımı geçemeyecektik. Burs formunu şifre ve belge toplamak için kurdum. Kafedeki ağ ile değişen duyuru da insanları o forma çekiyordu. Rakip takımdan biri şifresini yazmıştı. O değiştirmeden hesabına girdim ve sabah teslim edecekleri projeyi sildim.”")
        kart("Güvenlik notu", "Formdan toplanan şifreler ve gizli belge Bora’nın bilgisayarında bulundu. Belgeye erişim kesildi, başka kopyası olup olmadığı araştırılıyor. Laboratuvar görüntüleri de 02:15’te dosyayı silenin o olduğunu doğruladı.")
        not("Ece  •  “Geçen dönem hesabıma kimin girdiğini bulamamıştık. Bu kez bulduk! Sahte sayfa kapandı, formu dolduranlar şifrelerini değiştiriyor. Projeyi de yedekten kurtardık, sabahki teslime hazır.”", NANE)
        eylem("Vakalara dön  →", geri)
    }

    private fun yenile(uyari: String = "") {
        if (uyari.isNotEmpty()) return bilgi("Tekrar incele", uyari)
        val degisti = sayfa != oyun.adim
        sayfa = oyun.adim
        kaydet(degisti)
        goster()
        if (degisti) scrollTo(0, 0)
    }

    private fun goster() {
        ana.removeAllViews()
        when (sayfa) {
            DosyaAdimi.PANO -> pano()
            DosyaAdimi.KAMERA -> kamera()
            DosyaAdimi.YAKALANDI -> yakalama()
        }
        if (sayfa == DosyaAdimi.YAKALANDI && ValueAnimator.areAnimatorsEnabled()) {
            ana.alpha = 0.3f
            ana.animate().alpha(1f).setDuration(400).start()
        }
    }

    init { goster() }
}
