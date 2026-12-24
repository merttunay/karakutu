package com.merttunay.gece

import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Build
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

// Terminal ekranının ana ekrandan istedikleri: kayıt, ses ve ekranlar arası geçiş.
interface Gezinti {
    fun kaydet()
    fun sesCal()
    fun geriDon()
    fun siradaki(): NobetBolumu
    fun siradakiniAc()
    fun masaAc(mod: Mod, ag: AgBolumu? = null, hikayeyeDon: Boolean = false)
    fun vakaAc(mod: Mod, bastan: Boolean = false)
    fun ustuneAc(gorunum: View)
    fun panoKapat()
}

// Sahte Burs ve Gece Oturumu’nun oynandığı ekran. Kurallar Terminal’de, burada yalnızca görünüm ve girdi var.
class TerminalEkrani(
    context: Context,
    private val kariyer: Kariyer,
    private val oturum: Oturum,
    private val gezinti: Gezinti
) : LinearLayout(context) {
    val oyun = oturum.oyun
    private val egitim = oyun.egitim
    private val geceVaka = oyun.gece != null
    private var sira = 0
    private var oneriTusu: TextView? = null

    private val puan = metin("", 16, SARI).apply { typeface = Typeface.DEFAULT_BOLD }
    private val ilerleme = context.satir().apply { setPadding(dp(16), 0, dp(16), 0) }
    private val sahne = OlaySahnesi(context)
    private val hedef = metin("", 21, KREM).apply {
        typeface = KALIN_YAZI
        setPadding(dp(16), dp(3), dp(12), dp(3))
    }
    private val aciklama = metin("", 13, TERMINAL_SOLUK).apply {
        typeface = Typeface.DEFAULT
        setPadding(dp(16), dp(2), dp(14), dp(8))
    }
    private val uyari = metin("", 14, KREM).apply {
        typeface = Typeface.DEFAULT
        background = context.kutu(0xFF3A1A2B.toInt(), KIRMIZI, 11)
        setPadding(dp(12), dp(8), dp(12), dp(8))
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }
    private val cikti = TerminalCiktisi(context)
    private val yonerge = metin("", 14, NANE).apply {
        typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(16), dp(6), dp(12), 0)
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }
    private val oneriler = context.satir().apply { setPadding(dp(9), dp(5), dp(9), dp(3)) }
    private val giris = girisKur()
    private val sil = tus("×", TERMINAL_SOLUK) { giris.text.clear() }.apply {
        textSize = 23f
        contentDescription = "Yazdığım komutu temizle"
        minHeight = dp(48)
    }
    private val calistir = tus("Çalıştır", GECE) { gonder(giris.text.toString()) }.apply {
        typeface = Typeface.DEFAULT_BOLD
        textSize = 16f
        minHeight = dp(48)
        background = context.kutu(NANE, NANE, 10)
    }
    private val komutSatiri = context.satir().apply {
        background = context.kutu(0xFF0B1022.toInt(), 0xFF485476.toInt(), 12)
        setPadding(dp(10), dp(3), dp(3), dp(3))
        addView(metin("$ ", 17, NANE))
        addView(giris, genis())
        addView(sil, dp(48), -2)
        addView(calistir)
    }
    private val defter = altTus(R.drawable.kitap, NANE, ::defteriAc)
    private val yardim = altTus(R.drawable.ampul, SARI, ::yardimAc).apply { text = "Yardım" }
    private val tuslar = context.satir().apply {
        setPadding(dp(12), dp(5), dp(12), dp(14))
        addView(defter, LayoutParams(0, -2, 1.3f))
        addView(yardim, genis().apply { leftMargin = dp(12) })
    }

    init {
        orientation = VERTICAL
        isFocusableInTouchMode = true
        defaultFocusHighlightEnabled = false
        addView(ustSatir())
        addView(ilerleme)
        addView(sahne, LayoutParams(-1, 0, 1.05f))
        addView(hedef)
        addView(aciklama)
        addView(uyari, LayoutParams(-1, -2).apply { setMargins(dp(12), 0, dp(12), dp(6)) })
        addView(cikti, LayoutParams(-1, 0, 1f).apply { setMargins(dp(12), dp(4), dp(12), dp(6)) })
        addView(yonerge)
        addView(oneriler)
        addView(komutSatiri, LayoutParams(-1, -2).apply { setMargins(dp(12), dp(4), dp(12), dp(5)) })
        addView(tuslar)
        taslagiYaz(oturum.taslak)
        goster()
        // Yalnızca oyuncunun yazdıkları taslağı değiştirsin diye ekran hazır olunca bağlanır.
        giris.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                oturum.taslak = s.toString()
                taslagiGoster()
            }
        })
    }

    // --- Kurulum ---

    private fun metin(s: String, boy: Int, renk: Int) = context.terminalYazisi(s, boy, renk)
    private fun tus(ad: String, renk: Int, islem: () -> Unit) = context.terminalTusu(ad, renk, islem)

    private fun ustSatir() = context.satir().apply {
        addView(tus("‹", KREM, gezinti::geriDon).apply {
            typeface = Typeface.DEFAULT_BOLD
            textSize = 35f
            minWidth = dp(46)
            contentDescription = "Odaya dön"
        })
        addView(metin(oyun.vaka.mod.baslik, 21, KREM).apply { typeface = KALIN_YAZI }, genis())
        addView(puan)
        addView(tus("⋯", NANE, ::araclariAc).apply {
            textSize = 23f
            minHeight = dp(48)
            contentDescription = "Terminal araçları"
        }, dp(50), -2)
        setPadding(0, dp(2), dp(2), dp(3))
    }

    private fun girisKur() = EditText(context).apply {
        setSingleLine()
        typeface = Typeface.MONOSPACE
        textSize = 15f
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        imeOptions = EditorInfo.IME_ACTION_GO or EditorInfo.IME_FLAG_NO_EXTRACT_UI
        filters = arrayOf(InputFilter.LengthFilter(240))
        setTextColor(KREM)
        setHintTextColor(TERMINAL_SOLUK)
        hint = "Komut yaz"
        minHeight = dp(48)
        background = null
        setOnEditorActionListener { _, _, e ->
            if (text.isNotBlank() && (e == null || e.action == KeyEvent.ACTION_DOWN)) gonder(text.toString())
            true
        }
        setOnKeyListener { _, kod, e ->
            if (e.action != KeyEvent.ACTION_DOWN) false
            else when (kod) {
                KeyEvent.KEYCODE_DPAD_UP -> { onceki(-1); true }
                KeyEvent.KEYCODE_DPAD_DOWN -> { onceki(1); true }
                KeyEvent.KEYCODE_TAB -> { yaz(oyun.tamamla(text.toString())); true }
                else -> false
            }
        }
    }

    private fun altTus(simge: Int, renk: Int, islem: () -> Unit) = tus("", KREM, islem).apply {
        typeface = Typeface.DEFAULT_BOLD
        textSize = 16f
        minHeight = dp(56)
        setCompoundDrawablesWithIntrinsicBounds(simge, 0, 0, 0)
        compoundDrawableTintList = ColorStateList.valueOf(renk)
        compoundDrawablePadding = dp(5)
        background = context.kutu(0xFF0F1229.toInt(), 0xFF899ACA.toInt(), 11)
    }

    // Klavye açılınca yer daralır: önce sahne, sonra alt düğmeler, en son ilerleme çubuğu kalkar.
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED) {
            val boy = MeasureSpec.getSize(heightMeasureSpec) / resources.configuration.fontScale.coerceAtLeast(1f)
            sahne.gorunsun(boy >= dp(590))
            tuslar.gorunsun(boy >= dp(500) || oyun.bitti)
            ilerleme.gorunsun(boy >= dp(380))
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
    }

    private fun View.gorunsun(evet: Boolean) {
        val yeni = if (evet) View.VISIBLE else View.GONE
        if (visibility != yeni) visibility = yeni
    }

    // --- Görünüm ---

    private fun goster(konumuKoru: Boolean = false) {
        sira = oyun.gecmis.size
        sahne.goster(oyun, oturum.sonMesaj)
        uyari.text = oturum.uyari
        uyari.gorunsun(oturum.uyari.isNotEmpty())
        rehber()
        cikti.goster(oturum, konumuKoru)
    }

    private fun rehber() {
        ustBilgi()
        for (v in listOf(yardim, komutSatiri, yonerge)) v.gorunsun(!oyun.bitti)
        giris.isEnabled = !oyun.bitti
        oneriTusu = null
        oneriler.removeAllViews()
        when {
            oyun.bitti -> return bitisTuslari()
            oyun.dnsAdimi -> {
                yonergeYaz("Önce kayıtlara bak, sonra komutu kur")
                oneriEkle("Bilgisayarları incele  →", ::dnsAc)
            }
            oyun.komutOnerisi("") != null -> komutTusu()
            geceVaka && !kararMi(oyun.oneriler.first()) -> aramaTuslari()
            else -> secenekTuslari()
        }
        taslagiGoster()
    }

    private fun ustBilgi() {
        val sahneBoyutu = sahne.layoutParams as LayoutParams
        sahneBoyutu.weight = if (!geceVaka && oyun.adim == 7) 0.65f else 1.05f
        sahne.layoutParams = sahneBoyutu
        puan.text = when {
            egitim -> "Eğitim ${minOf(9, oyun.adim + 1)}/9"
            oyun.kayip -> "0 puan"
            else -> "${oyun.puan} puan"
        }
        val tamam = if (oyun.kayip) 0 else oyun.adim
        ilerleme.contentDescription = if (oyun.kayip) "Vaka devredildi" else "9 adımın $tamam tanesi tamamlandı"
        ilerleme.adimCubugu(9, 11) { if (oyun.kayip) KIRMIZI else if (it < tamam) NANE else 0xFF42496B.toInt() }
        hedef.text = oyun.ders
        defter.text = "Bulgular ${oyun.sayi}/3"
        aciklama.text = when {
            oyun.bitti || egitim -> oyun.anlatim
            !geceVaka && oyun.adim == 0 -> "Postayı aç veya cat burs.eml çalıştır. Gönderen adı tek başına yeterli mi?"
            geceVaka || oyun.adim in listOf(1, 4, 7, 8) -> "Hata ${oyun.hata}/3  ·  ${oyun.anlatim}"
            else -> oyun.anlatim
        }
    }

    private fun yonergeYaz(metin: String, renk: Int = NANE) {
        yonerge.setTextColor(renk)
        yonerge.text = metin
    }

    private fun bitisTuslari() {
        oneriler.addView(tus("Odaya dön", TERMINAL_MAVI, gezinti::geriDon), genis())
        if (!oyun.kayip) {
            oneriler.addView(tus("Sıradaki\n${gezinti.siradaki().baslik}  →", SARI, gezinti::siradakiniAc).apply {
                typeface = Typeface.DEFAULT_BOLD
                minHeight = dp(52)
                setPadding(dp(4), dp(6), dp(4), dp(6))
                background = context.kutu(0xFF282237.toInt(), SARI, 11)
            }, genis(1.4f))
        }
        oneriler.addView(tus(if (egitim) "Puanlı oyna" else "Tekrar oyna", NANE) {
            gezinti.masaAc(if (egitim) Mod.BURS else oyun.vaka.mod)
        }, genis())
    }

    // Komutu parça parça tamamlayan tek düğme. Yazısını taslagiGoster doldurur.
    private fun komutTusu() {
        yonerge.setTextColor(NANE)
        oneriTusu = oneriEkle("") {
            oyun.komutOnerisi(giris.text.toString())?.yeniMetin?.let(::taslagiYaz)
        }.apply {
            textSize = 15f
            minHeight = dp(50)
            setPadding(dp(8), dp(6), dp(8), dp(6))
        }
    }

    private fun aramaTuslari() {
        yonergeYaz("Komutu sen kur  •  Yanlış komut puan düşürmez")
        oneriEkle("cat\nDosyayı oku") { taslagiYaz("cat ") }.textSize = 14f
        oneriEkle("grep\nKayıtta ara", ::grepYaz).textSize = 14f
        oneriEkle("Dosyalar\nListeyi aç", ::dosyaSec).textSize = 14f
    }

    private fun secenekTuslari() {
        val posta = !geceVaka && oyun.adim == 0
        val secenekler = if (!oyun.rehberli && oyun.adim == 7) oyun.vaka.belgeler.sorted().map { "bulgu $it" } else oyun.oneriler
        val karar = kararMi(secenekler.first())
        yonergeYaz(when {
            posta -> "Gelen kutusu  •  1 yeni mesaj"
            karar && !egitim -> "Kararını seç  •  Onaylamadan puan değişmez"
            karar && oyun.adim == 8 -> "Müdahale et"
            karar -> "Bulgu olarak kaydet"
            else -> "Bir işlem seç"
        }, if (karar) SARI else NANE)
        for (komut in secenekler) {
            val deger = komut.substringAfter(' ')
            val etiket = when (komut.substringBefore(' ')) {
                "bulgu" -> deger
                "izole" -> "$deger cihazını ağdan ayır"
                "kapat" -> "$deger oturumunu kapat"
                "rapor" -> "Olayı raporla"
                else -> if (posta) "Postayı aç  •  burs.eml" else komut
            }
            oneriEkle(etiket) { gonder(komut) }.apply {
                setPadding(dp(4), dp(4), dp(4), dp(4))
                textSize = when {
                    etiket.length <= 6 && secenekler.size == 2 -> 23f
                    etiket.length > 28 || secenekler.size > 2 -> 14f
                    else -> 16f
                }
                if (karar) background = context.kutu(0xFF282237.toInt(), SARI, 11)
            }
        }
    }

    private fun oneriEkle(ad: String, islem: () -> Unit): TextView {
        val dugme = tus(ad, KREM, islem).apply {
            background = context.kutu(0xFF102937.toInt(), NANE, 11)
            textSize = 16f
            minHeight = dp(56)
            typeface = Typeface.DEFAULT_BOLD
        }
        oneriler.addView(dugme, genis().apply { setMargins(dp(3), 0, dp(3), 0) })
        return dugme
    }

    // --- Komut satırı ---

    private fun taslagiGoster() {
        val dolu = giris.text.isNotBlank()
        sil.gorunsun(dolu)
        calistir.isEnabled = dolu
        calistir.alpha = if (dolu) 1f else 0.45f
        val dugme = oneriTusu ?: return
        val oneri = oyun.komutOnerisi(giris.text.toString()) ?: return
        dugme.text = oneri.etiket
        dugme.isEnabled = oneri.yeniMetin != null
        dugme.setTextColor(if (dugme.isEnabled) KREM else NANE)
        yonerge.text = oneri.aciklama
    }

    private fun taslagiYaz(s: String) {
        giris.setText(s)
        giris.setSelection(giris.text.length)
    }

    private fun yaz(s: String) {
        taslagiYaz(s)
        giris.requestFocus()
        context.getSystemService(InputMethodManager::class.java).showSoftInput(giris, 0)
    }

    private fun ekle(s: String) {
        val onceki = giris.text.toString().trimEnd()
        val metin = if (onceki.isBlank()) s else "$onceki $s"
        taslagiYaz(metin.take(240))
    }

    // Satırda bir komut varsa onun çıktısını süzer, yoksa yeni bir arama başlatır.
    private fun grepYaz() {
        val satir = giris.text.toString().trim()
        yaz(when {
            satir.endsWith("|") -> "$satir grep "
            ' ' in satir -> "$satir | grep "
            else -> "grep "
        })
    }

    private fun onceki(yon: Int) {
        sira = (sira + yon).coerceIn(0, oyun.gecmis.size)
        yaz(oyun.gecmis.getOrNull(sira).orEmpty())
    }

    private fun klavyeyiGizle() {
        klavyeyiKapat()
        girisiBirak()
    }

    fun girisiBirak() {
        if (giris.hasFocus()) {
            requestFocus()
            giris.clearFocus()
        }
    }

    fun gonder(s: String) {
        val komut = s.trim()
        if (komut.isEmpty()) return
        val mod = Mod.entries.firstOrNull { it.komut == komut }
        when {
            mod != null -> if (!oyun.bitti && mod == oyun.vaka.mod) bastanSor() else gezinti.vakaAc(mod)
            !egitim && onayIster(komut) -> kararSor(komut)
            else -> uygula(komut)
        }
    }

    private fun uygula(komut: String) {
        val oncekiBulgu = oyun.sayi
        kariyer.calistir(oturum, komut)
        val cozuldu = oyun.bitti && !oyun.kayip
        if (oyun.sayi > oncekiBulgu || cozuldu) gezinti.sesCal()
        gezinti.kaydet()
        oneriTusu = null
        taslagiYaz(oturum.taslak)
        klavyeyiGizle()
        val reddedildi = oturum.uyari.isNotEmpty()
        goster(konumuKoru = reddedildi)
        if (reddedildi) {
            performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS)
        }
        if (geceVaka) return
        if (komut == "cat burs.eml") postayiAc()
        if (cozuldu) gezinti.ustuneAc(CihazAyirma(context, oyun.vaka, gezinti::geriDon))
    }

    // --- Pencereler ---

    private fun postayiAc() =
        context.postaKarti(oyun.vaka.posta, secilebilir = oyun.adim == 1) { adres -> gonder("bulgu $adres") }

    private fun defteriAc() = gezinti.ustuneAc(BulguPanosu(context, oyun, gezinti::geriDon) { deger ->
        gezinti.geriDon()
        ekle(deger)
    })

    private fun dnsAc() = gezinti.ustuneAc(DnsAdimi(context, oyun.vaka, oturum.dns, gezinti::panoKapat) { komut ->
        gezinti.panoKapat()
        gonder(komut)
    })

    private fun listedenSec(baslik: String, liste: List<String>, sec: (String) -> Unit) {
        AlertDialog.Builder(context).setTitle(baslik)
            .setItems(liste.toTypedArray()) { _, i -> sec(liste[i]) }.show()
    }

    private fun dosyaSec() = listedenSec("Dosyalar", oyun.vaka.dosyalar, ::ekle)

    private fun araclariAc() {
        klavyeyiGizle()
        val araclar: List<Pair<String, () -> Unit>> = if (oyun.bitti) listOf("Bulgu panosu" to ::defteriAc) else listOf(
            "Son komutlar" to { listedenSec("Komutu satıra getir", oyun.gecmis.asReversed().distinct(), ::taslagiYaz) },
            "Komut ekle" to {
                val vakaya = if (geceVaka) listOf("kapat", "rapor") else listOf("tshark -r", "exiftool", "izole")
                listedenSec("Komut ekle", listOf("ls", "cat", "grep", "bulgu") + vakaya, ::ekle)
            },
            "Dosya adı ekle" to ::dosyaSec,
            "Yarım kelimeyi tamamla  ·  TAB" to { yaz(oyun.tamamla(giris.text.toString())) },
            "Komutları bağla  ·  |" to { ekle("|") },
            "Yardım ve ipucu" to ::yardimAc,
            "Bulgu panosu" to ::defteriAc,
            "Vakayı baştan başlat" to ::bastanSor
        )
        AlertDialog.Builder(context).setTitle("Terminal araçları")
            .setItems(araclar.map { it.first }.toTypedArray()) { _, i -> araclar[i].second() }
            .setNegativeButton("Kapat", null).show()
    }

    private fun bastanSor() {
        val mod = oyun.vaka.mod
        AlertDialog.Builder(context)
            .setTitle("Baştan başlansın mı?")
            .setMessage("${mod.baslik} · ${mod.tur} için mevcut ilerleme silinecek. Diğer modlar ve puanların korunacak.")
            .setPositiveButton("Baştan başla") { _, _ -> gezinti.vakaAc(mod, true) }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun yardimAc() {
        klavyeyiGizle()
        val metin = if (geceVaka)
            "Hangi kayda bakacağına ve neyi arayacağına sen karar verirsin. cat bir dosyayı açar, grep içinde arama yapar. Dosyalar düğmesi eldeki kayıtları listeler.\n\nYanlış komut puan düşürmez. Yanlış karar 150 puan götürür.\n\nTakılırsan önce ücretsiz ipuçlarını aç. Hazır komutu görmek 35 puan."
        else "Turkuaz öneriler komutu hazırlar. Satırı düzenleyebilir veya kendin yazabilirsin. Çalıştır’a dokununca sonuç üstte görünür.\n\nSarı seçenekler karar içindir. Puanlı vakada onay vermeden kararın uygulanmaz.\n\nBulgular’dan eski kayıtlarına, sağ üstteki ⋯ menüsünden komut geçmişine ve dosyalara ulaşabilirsin."
        AlertDialog.Builder(context)
            .setTitle("Nasıl oynanır?")
            .setMessage(metin)
            .setNeutralButton("Komutlar") { _, _ -> komutlariGoster() }
            .setNegativeButton("Dön", null)
            .setPositiveButton(oyun.ipucuDugmesi) { _, _ -> ipucuGoster() }
            .show()
    }

    private fun komutlariGoster() {
        satirPenceresi(oyun.calistir("help"), "\n").show()
    }

    private fun ipucuGoster() {
        val satirlar = oyun.calistir("ipucu")
        gezinti.kaydet()
        rehber()
        val pencere = satirPenceresi(satirlar, "\n\n")
        if (oyun.ipucuVar) pencere.setNeutralButton(oyun.ipucuDugmesi) { _, _ -> ipucuGoster() }
        pencere.show()
    }

    private fun satirPenceresi(satirlar: List<String>, ara: String) = AlertDialog.Builder(context)
        .setTitle(satirlar.first())
        .setMessage(satirlar.drop(1).joinToString(ara))
        .setPositiveButton("Terminale dön", null)

    private fun kararSor(komut: String) {
        klavyeyiGizle()
        val deger = komut.substringAfter(' ', "")
        val islem = when (komut.substringBefore(' ').lowercase()) {
            "bulgu" -> "Bulgu olarak kaydet  •  $deger"
            "izole" -> "Ağdan ayır  •  $deger"
            "kapat" -> "Oturumu kapat  •  $deger"
            else -> "Olayı raporla"
        }
        val risk = if (oyun.hata == 2) "Son hakkın. Yanlış kararda vaka devredilir."
            else "Yanlış karar 150 puan götürür. Vazgeçersen puanın değişmez."
        AlertDialog.Builder(context).setTitle(islem).setMessage(risk)
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Onayla") { _, _ -> uygula(komut) }.show()
    }
}
