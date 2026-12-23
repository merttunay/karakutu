package com.merttunay.gece

import android.animation.ValueAnimator
import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*

// Kapıdaki Deneme’nin terminali. Komut elle yazılır veya açıklamalı parçalardan kurulur.
class KapiEkrani(
    context: Context,
    private var oyun: KapiVakasi,
    private val geri: () -> Unit,
    private val kaydet: (KapiVakasi) -> Unit
) : LinearLayout(context) {
    private val ilerleme = context.satir()
    private val sayac = yazi("", 15, SARI, true)
    private val ipucuTusu = tus("İpucu", SARI) { ipucu() }
    private val gorev = context.sutun()
    private val cikti = yazi("", 12).apply { setTextIsSelectable(true) }
    private val kaydir = ScrollView(context)
    private val yonerge = yazi("", 14, NANE, true)
    private val parcalar = context.sutun()
    private val yonergeSatiri = context.satir()
    private val parcaAlani = sinirli { 0.29f }
    private val istem = yazi("", 14, NANE)
    private val giris = EditText(context)
    private val komutSatiri = context.satir()
    private val alt = context.sutun()
    private var sira = 0
    private var akiyor = false
    private var dar = false
    private var tamBoy = 0

    private fun dp(n: Int) = context.piksel(n)
    private fun yazi(metin: String, boy: Int = 15, renk: Int = KREM, kalin: Boolean = false) =
        context.yazi(metin, boy, renk, kalin).apply { setLineSpacing(dp(2).toFloat(), 1f) }

    private fun tus(ad: String, renk: Int, bas: () -> Unit) = Button(context).apply {
        text = ad
        isAllCaps = false
        textSize = 15f
        typeface = Typeface.DEFAULT_BOLD
        minWidth = 0
        minimumWidth = dp(48)
        minHeight = dp(48)
        setTextColor(renk)
        setPadding(dp(10), 0, dp(10), 0)
        background = context.kutu(PANEL, KENAR)
        setOnClickListener { bas() }
    }

    // --- Ekranın bölümleri ---

    private fun ustKur() {
        addView(context.satir().apply {
            setPadding(dp(12), dp(8), dp(12), dp(8))
            addView(tus("‹", KREM, geri).apply {
                textSize = 24f
                contentDescription = "Vakalara dön"
            }, dp(48), -2)
            addView(yazi("Kapıdaki Deneme", 18, KREM, true).apply { setPadding(dp(12), 0, 0, 0) }, genis())
            addView(sayac.apply { setPadding(dp(8), 0, dp(10), 0) })
            addView(ipucuTusu)
        })
        addView(ilerleme.apply { setPadding(dp(12), 0, dp(12), dp(8)) })
    }

    // Büyük yazı tipinde görev ve parçalar terminali ekrandan itmesin.
    private fun sinirli(oran: () -> Float) = object : ScrollView(context) {
        override fun onMeasure(en: Int, boy: Int) {
            val sinir = (resources.displayMetrics.heightPixels * oran()).toInt()
            super.onMeasure(en, MeasureSpec.makeMeasureSpec(sinir, MeasureSpec.AT_MOST))
        }
    }

    private fun gorevKur() {
        addView(sinirli { if (dar) 0.12f else 0.3f }.apply { addView(gorev.apply { setPadding(dp(14), 0, dp(14), dp(8)) }) }, -1, -2)
    }

    private fun terminalKur() {
        cikti.typeface = Typeface.MONOSPACE
        cikti.setPadding(dp(12), dp(10), dp(12), dp(10))
        kaydir.background = context.kutu(0xFF090D20.toInt(), 0xFF8395C4.toInt())
        kaydir.addView(cikti)
        addView(kaydir, LayoutParams(-1, 0, 1f).apply { setMargins(dp(12), 0, dp(12), dp(6)) })
    }

    private fun girisKur() {
        addView(yonergeSatiri.apply {
            setPadding(dp(14), 0, dp(12), 0)
            addView(yonerge, genis())
            addView(duzTus("↑ Önceki", "Önceki komutu getir", 14) { onceki(-1) }, -2, dp(40))
        })
        parcaAlani.addView(parcalar.apply { setPadding(dp(12), 0, dp(12), 0) })
        addView(parcaAlani, -1, -2)
        giris.apply {
            setSingleLine()
            setHorizontallyScrolling(false)
            maxLines = 4
            typeface = Typeface.MONOSPACE
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            imeOptions = EditorInfo.IME_ACTION_GO or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            filters = arrayOf(InputFilter.LengthFilter(240))
            setTextColor(KREM)
            setHintTextColor(SOLUK)
            hint = "Komut yaz"
            minHeight = dp(48)
            background = null
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) { istem.text = KapiVakasi.istem(s.toString().trim()) }
            })
            setOnEditorActionListener { _, _, e ->
                if (e == null || e.action == KeyEvent.ACTION_DOWN) gonder()
                true
            }
            setOnKeyListener { _, kod, e ->
                val ok = kod == KeyEvent.KEYCODE_DPAD_UP || kod == KeyEvent.KEYCODE_DPAD_DOWN
                if (ok && e.action == KeyEvent.ACTION_DOWN) onceki(if (kod == KeyEvent.KEYCODE_DPAD_UP) -1 else 1)
                ok
            }
        }
        komutSatiri.apply {
            background = context.kutu(0xFF0B1022.toInt(), 0xFF485476.toInt(), 12)
            setPadding(dp(10), dp(3), dp(3), dp(3))
            addView(istem.apply { typeface = Typeface.MONOSPACE; setPadding(0, 0, dp(4), 0) })
            addView(giris, genis())
            addView(duzTus("×", "Yazdığım komutu temizle") { giris.text.clear() }, dp(44), dp(48))
            addView(tus("Çalıştır", GECE) { gonder() }.apply { background = context.kutu(NANE, NANE, 10) })
        }
        addView(komutSatiri, LayoutParams(-1, -2).apply { setMargins(dp(12), dp(6), dp(12), dp(12)) })
        addView(alt.apply { setPadding(dp(14), dp(4), dp(14), dp(12)) })
    }

    private fun duzTus(ad: String, aciklama: String, boy: Int = 21, bas: () -> Unit) = yazi(ad, boy, SOLUK, true).apply {
        gravity = Gravity.CENTER
        contentDescription = aciklama
        setOnClickListener { if (!akiyor) bas() }
    }

    override fun onMeasure(en: Int, boy: Int) {
        // Klavye açılınca yer daralır: görevin yalnızca başlığı ve parçalar kalkar, terminal görünür kalır.
        val yer = MeasureSpec.getSize(boy)
        tamBoy = maxOf(tamBoy, yer)
        val yeni = yer < tamBoy * 0.8f
        if (yeni != dar) {
            dar = yeni
            gorunurluk()
            sonaKaydir()
        }
        super.onMeasure(en, boy)
    }

    private fun gorunurluk() {
        val oynaniyor = !oyun.bitti
        for (i in 0 until gorev.childCount) {
            val v = gorev.getChildAt(i)
            v.visibility = if (dar && v.tag != "hedef") View.GONE else View.VISIBLE
        }
        val parca = oynaniyor && (!dar || oyun.sifreBekliyor)
        parcaAlani.visibility = if (parca) View.VISIBLE else View.GONE
        yonergeSatiri.visibility = parcaAlani.visibility
        komutSatiri.visibility = if (oynaniyor) View.VISIBLE else View.GONE
        ipucuTusu.visibility = if (oynaniyor) View.VISIBLE else View.GONE
        alt.visibility = if (oynaniyor) View.GONE else View.VISIBLE
    }

    // --- İçerik ---

    private fun goster() {
        val a = oyun.bilgi
        sayac.text = if (a == null) "Çözüldü" else "${oyun.adim + 1}/${KapiVakasi.ADIMLAR.size}"
        ilerleme.removeAllViews()
        repeat(KapiVakasi.ADIMLAR.size) { i ->
            val renk = if (i < oyun.adim) NANE else 0xFF42496B.toInt()
            ilerleme.addView(View(context).apply { background = context.kutu(renk, renk, 6) },
                LayoutParams(0, dp(8), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
        }
        gorev.removeAllViews()
        val ece = a?.ece ?: true
        gorev.addView(context.satir().apply {
            addView(context.portre(if (ece) R.drawable.ece else R.drawable.ofis, NANE), dp(44), dp(44))
            addView(context.sutun().apply {
                addView(yazi(if (ece) "Ece" else "Ağ ekibi", 13, NANE, true))
                addView(yazi(a?.mesaj ?: "Uyarılar kesildi! Yeni şifremi de ezberledim. Artık uyuyabilirim."))
            }, genis().apply { marginStart = dp(10) })
        })
        gorev.addView(yazi(a?.hedef ?: "Kapı artık korunuyor", 20, KREM, true).apply {
            tag = "hedef"
            setPadding(0, dp(8), 0, dp(2))
        })
        gorev.addView(yazi(a?.anlatim ?: "Saldırıyı kayıtta buldun, izinli testle zayıf noktayı gördün, savunmayı kurdun ve çalıştığını kanıtladın.", 14, SOLUK))
        parcalariGoster()
        alt.removeAllViews()
        if (a == null) sonuGoster()
        gorunurluk()
        terminaliYaz(oyun.ekran.ifEmpty { "Dec 21 00:54  giris.ada.test\nDosyalar: auth.log  izin.txt  liste.txt\nParçalara dokun veya komutu kendin yaz." })
        sira = oyun.gecmis.size
    }

    private fun kart(ad: String, anlam: String, renk: Int, bas: () -> Unit) = context.sutun().apply {
        background = context.kutu(PANEL, renk)
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(10), dp(6), dp(10), dp(6))
        addView(yazi(ad, 13, renk, true).apply { typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) })
        if (anlam.isNotEmpty()) addView(yazi(anlam, 12, SOLUK).apply { setLineSpacing(0f, 1f) })
        minimumHeight = dp(48)
        isFocusable = true
        contentDescription = "$ad. $anlam"
        setOnClickListener { if (!akiyor) bas() }
    }

    private fun parcalariGoster() {
        parcalar.removeAllViews()
        parcaAlani.scrollTo(0, 0)
        if (oyun.sifreBekliyor) {
            yonerge.text = "Ece’ye hangi şifreyi önerirsin?"
            yonerge.setTextColor(SARI)
            for (s in KapiVakasi.SIFRELER) parcalar.addView(kart(s, "", SARI) { sifreSec(s) },
                LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
            return
        }
        yonerge.text = "Sırayla ekle  •  Hepsi gerekmeyebilir"
        yonerge.setTextColor(NANE)
        for (ikili in oyun.bilgi?.parcalar.orEmpty().chunked(2)) {
            parcalar.addView(context.satir().apply {
                ikili.forEachIndexed { i, (ad, anlam) ->
                    addView(kart(ad, anlam, NANE) { yaz("${giris.text.toString().trimEnd()} $ad".trimStart()) },
                        LayoutParams(0, -1, 1f).apply { if (i > 0) marginStart = dp(6) })
                }
                if (ikili.size == 1) addView(View(context), LayoutParams(0, -1, 1f).apply { marginStart = dp(6) })
            }, LayoutParams(-1, -2).apply { bottomMargin = dp(6) })
        }
    }

    private fun sonuGoster() {
        alt.addView(context.sutun().apply {
            background = context.kutu(PANEL, KENAR)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            addView(yazi("Aklında kalsın", 16, SARI, true))
            addView(yazi("Uzun ve benzersiz bir şifre, sınırlı deneme hakkı ve düzenli kayıt kontrolü birlikte korur. Bu araçlar gerçek. Yalnızca kendi sisteminde veya açık izin aldığın yerde kullan.", 14))
        }, -1, -2)
        alt.addView(context.satir().apply {
            setPadding(0, dp(8), 0, 0)
            addView(tus("Tekrar oyna", KREM) { bastan() }, genis())
            addView(tus("Vakalara dön", SARI, geri), genis().apply { marginStart = dp(8) })
        })
    }

    private fun terminaliYaz(metin: String) {
        val kagit = SpannableStringBuilder()
        for (s in metin.trimEnd().lines()) {
            val renk = when {
                s.startsWith("giris# ") || s.startsWith("kali$ ") -> NANE
                s.startsWith("!") || s.startsWith("[ERROR]") -> 0xFFFF7B86.toInt()
                s.startsWith("→") || s.startsWith("[22]") -> SARI
                else -> KREM
            }
            val bas = kagit.length
            kagit.append(s).append('\n')
            kagit.setSpan(ForegroundColorSpan(renk), bas, kagit.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        cikti.text = kagit
        sonaKaydir()
    }

    private fun sonaKaydir() {
        kaydir.post { kaydir.scrollTo(0, cikti.height) }
    }

    // --- Oyuncunun işlemleri ---

    private fun yaz(s: String) {
        giris.setText(s)
        giris.setSelection(giris.text.length)
    }

    private fun onceki(yon: Int) {
        sira = (sira + yon).coerceIn(0, oyun.gecmis.size)
        yaz(oyun.gecmis.getOrNull(sira).orEmpty())
    }

    private fun klavyeyiGizle() {
        context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(windowToken, 0)
        requestFocus()
    }

    private fun gonder() {
        val komut = giris.text.toString().trim()
        if (komut.isEmpty() || akiyor) return
        klavyeyiGizle()
        if (oyun.izinGerekli(komut)) {
            AlertDialog.Builder(context).setTitle("Bu test için iznin var")
                .setMessage(KapiVakasi.IZIN.drop(1).joinToString("\n"))
                .setNegativeButton("Vazgeç", null)
                .setPositiveButton("Testi başlat") { _, _ -> oyun.izin = true; calistir(komut) }.show()
        } else calistir(komut)
    }

    private fun calistir(komut: String) {
        val onceki = oyun.ekran
        val adim = oyun.adim
        val sonuc = oyun.calistir(komut)
        kaydet(oyun)
        val hatali = sonuc.firstOrNull()?.startsWith("!") == true
        val canli = !hatali && KapiVakasi.istem(komut) == "kali$" && ValueAnimator.areAnimatorsEnabled()
        if (!hatali) giris.text.clear()
        if (canli) akit("$onceki${KapiVakasi.istem(komut)} $komut", sonuc, 0) else bitir(adim)
    }

    // hydra ve nmap satırları gerçek araçtaki gibi tek tek düşer.
    private fun akit(bas: String, satirlar: List<String>, i: Int) {
        akiyor = true
        terminaliYaz(bas + satirlar.take(i).joinToString("") { "\n$it" })
        postDelayed({
            if (!isAttachedToWindow) return@postDelayed
            if (i < satirlar.size) akit(bas, satirlar, i + 1) else bitir(-1)
        }, if (satirlar.getOrNull(i)?.startsWith("[ERROR]") == true) 900L else 240L)
    }

    private fun bitir(oncekiAdim: Int) {
        akiyor = false
        if (oncekiAdim == oyun.adim && !oyun.sifreBekliyor) {
            // Görev değişmediyse parçaların kaydırma konumunu koru.
            terminaliYaz(oyun.ekran)
            sira = oyun.gecmis.size
        } else goster()
    }

    private fun sifreSec(sifre: String) {
        val neden = oyun.sifreSec(sifre)
        if (neden.isNotEmpty()) return bilgi("Kolay tahmin edilir", neden)
        kaydet(oyun)
        goster()
    }

    private fun bilgi(baslik: String, metin: String) {
        AlertDialog.Builder(context).setTitle(baslik).setMessage(metin).setPositiveButton("Devam et", null).show()
    }

    private fun ipucu() {
        val a = oyun.bilgi ?: return
        if (akiyor) return
        AlertDialog.Builder(context).setTitle("İpucu  ·  Ücretsiz").setMessage(a.ipucu)
            .setNegativeButton("Komutu yaz") { _, _ -> yaz(a.cozum) }
            .setPositiveButton("Devam et", null).show()
    }

    private fun bastan() {
        oyun = KapiVakasi()
        kaydet(oyun)
        goster()
    }

    init {
        orientation = VERTICAL
        setBackgroundColor(GECE)
        isClickable = true
        isFocusableInTouchMode = true
        defaultFocusHighlightEnabled = false
        ustKur()
        gorevKur()
        terminalKur()
        girisKur()
        istem.text = KapiVakasi.istem("")
        goster()
    }
}
