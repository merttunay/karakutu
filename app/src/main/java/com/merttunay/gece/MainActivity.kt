package com.merttunay.gece

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.text.InputFilter
import android.text.InputType
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.os.Build
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher

// Alt çubuğun dışında açılan tam ekranlar. ANA: Oda, Vakalar veya Profil sekmesi.
private enum class Ekran(val ag: AgBolumu? = null) {
    ANA, TERMINAL, DOSYA, KAPI, IKIZ(AgBolumu.IKIZ), ARACI(AgBolumu.ARACI)
}

class MainActivity : Activity() {
    private val depo by lazy { getSharedPreferences("karakutu", MODE_PRIVATE) }
    private lateinit var kariyer: Kariyer
    private lateinit var kok: FrameLayout
    private lateinit var terminal: LinearLayout
    private lateinit var oturum: Oturum
    private val oyun get() = oturum.oyun
    private val masaCizimleri by lazy { MasaCizimleri(resources) }
    private var masa: Masa? = null
    private var hikaye: GirisHikayesi? = null
    private var sonSecim = Mod.EGITIM
    private var sekme = Sekme.ODA
    private var acik = Ekran.ANA
    private val terminalAcik get() = acik == Ekran.TERMINAL
    private val dosya by lazy { DosyaAkisi.yukle(depo.getString("dosya_v1", null)) }
    private var geriKaldir: (() -> Unit)? = null
    private lateinit var sil: TextView
    private lateinit var calistir: TextView
    private var oneriTusu: TextView? = null
    private val kagit = SpannableStringBuilder()
    private val panel = Color.rgb(16, 25, 43)
    private val soluk = Color.rgb(152, 176, 208)
    private val mavi = Color.rgb(109, 170, 255)
    private lateinit var baslik: TextView
    private lateinit var hedef: TextView
    private lateinit var defter: TextView
    private lateinit var aciklama: TextView
    private lateinit var uyari: TextView
    private lateinit var oneriler: LinearLayout
    private lateinit var yonerge: TextView
    private lateinit var yardim: TextView
    private lateinit var tuslar: LinearLayout
    private lateinit var ilerleme: LinearLayout
    private lateinit var puan: TextView
    private lateinit var sahne: OlaySahnesi
    private var pano: View? = null
    private lateinit var arsiv: TextView
    private lateinit var ekran: TextView
    private lateinit var kaydir: ScrollView
    private var sonaKaydir = false
    // Yanlış karardan önce görünen alanın üst ve alt sınırı. Yeni yerleşimde aynı satırlar yerinde kalır.
    private var gorunen: IntRange? = null
    private lateinit var giris: EditText
    private lateinit var komutSatiri: LinearLayout
    private var sira = 0
    private val sesler = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build()
    ).build()
    private var bulguSesi = 0

    private fun sesCal() {
        val acik = Settings.System.getInt(contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 1) == 1
        if (acik && getSystemService(AudioManager::class.java).ringerMode == AudioManager.RINGER_MODE_NORMAL) {
            sesler.play(bulguSesi, 0.45f, 0.45f, 1, 0, 1f)
        }
    }

    override fun onDestroy() {
        sesler.release()
        super.onDestroy()
    }


    private fun metin(s: String, boy: Float, renk: Int) = yazi(s, boy.toInt(), renk).apply { typeface = Typeface.MONOSPACE }

    private fun tus(s: String, renk: Int, islem: () -> Unit) = metin(s, 13f, renk).apply {
        setPadding(dp(12), 0, dp(12), 0)
        minHeight = dp(46)
        gravity = Gravity.CENTER
        setOnClickListener { islem() }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        bulguSesi = sesler.load(this, R.raw.bulgu, 1)
        val kayit = depo.getString("kariyer_v1", null)
        kariyer = try {
            if (kayit == null) Kariyer() else Kariyer.yukle(kayit)
        } catch (e: Exception) {
            depo.edit().putString("okunamayan_kayit", kayit).apply()
            Toast.makeText(this, "Kayıt okunamadı. Eski verinin kopyası saklandı.", Toast.LENGTH_LONG).show()
            Kariyer()
        }
        kok = FrameLayout(this).apply {
            setBackgroundColor(GECE)
            setOnApplyWindowInsetsListener { v, i ->
                if (Build.VERSION.SDK_INT >= 35 && applicationInfo.targetSdkVersion >= 35) {
                    val kenar = i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime() or WindowInsets.Type.displayCutout())
                    v.setPadding(kenar.left, kenar.top, kenar.right, kenar.bottom)
                }
                i
            }
        }
        setContentView(kok)
        terminal = terminalKur()
        val mod = Mod.entries.firstOrNull { it.komut == state?.getString("mod") }
        sonSecim = Mod.entries.firstOrNull { it.komut == state?.getString("secim") } ?: kariyer.sonMod
            ?: if (kariyer.egitimTamam) Mod.GECE else Mod.EGITIM
        val sayfa = Sekme.entries.firstOrNull { it.name == state?.getString("sekme") }
        val onceki = Ekran.entries.firstOrNull { it.name == state?.getString("ekran") } ?: Ekran.ANA
        val davet = AgBolumu.entries.firstOrNull { it.name == state?.getString("agDavet") }
        when {
            onceki == Ekran.DOSYA && sonIzHazir() -> dosyaAc()
            onceki == Ekran.KAPI -> kapiAc()
            onceki.ag != null -> agAc(onceki.ag)
            mod != null && kariyer.devam(mod) != null -> vakaAc(mod)
            sayfa != null && sayfa != Sekme.ODA -> menu(sayfa)
            state == null -> odayaDon()
            else -> masaAc(sonSecim, davet, state.getBoolean("dosyaDavet"))
        }
        val hikayeSayfasi = state?.getInt("hikaye", -1) ?: -1
        if (hikayeSayfasi >= 0) hikayeAc(hikayeSayfasi)
        else if (state == null && kayit == null &&
            !depo.getBoolean("giris_izlendi", false)) hikayeAc()
    }

    private fun hikayeAc(sayfa: Int = 0) {
        geriAyari()
        hikaye = GirisHikayesi(this, sayfa, sekme == Sekme.PROFIL) {
            depo.edit().putBoolean("giris_izlendi", true).apply()
            kok.removeView(hikaye)
            hikaye = null
            kok.getChildAt(0).importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
            if (masa != null) {
                geriKaldir?.invoke()
                geriKaldir = null
            }
        }
        kok.getChildAt(0).importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        kok.addView(hikaye)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        hikaye?.let { outState.putInt("hikaye", it.sayfa) }
        outState.putString("ekran", acik.name)
        outState.putBoolean("dosyaDavet", masa?.dosya != null)
        outState.putString("agDavet", masa?.ag?.bolum?.name)
        if (terminalAcik && !oyun.bitti) outState.putString("mod", oyun.vaka.mod.komut)
        outState.putString("secim", (masa?.mod ?: sonSecim).komut)
        if (!terminalAcik) outState.putString("sekme", sekme.name)
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        if (hikaye != null || masa == null) geriDon() else super.onBackPressed()
    }

    override fun onPause() {
        if (terminalAcik && !oyun.bitti) kaydet()
        super.onPause()
    }

    private fun kaydet() {
        depo.edit().putString("kariyer_v1", kariyer.kayit()).apply()
    }

    private fun klavyeyiGizle() {
        kok.windowToken?.let { getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(it, 0) }
        if (giris.hasFocus()) {
            terminal.requestFocus()
            giris.clearFocus()
        }
    }

    private fun geriAyari() {
        if (Build.VERSION.SDK_INT >= 33 && geriKaldir == null) {
            val geri = OnBackInvokedCallback { geriDon() }
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, geri)
            geriKaldir = { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(geri) }
        }
    }

    private fun sayfa(icerik: View, secili: Sekme) {
        sekme = secili
        acik = Ekran.ANA
        val cubuk = satir().apply { setBackgroundColor(GECE) }
        for (s in Sekme.entries) {
            val renk = if (s == secili) NANE else KREM
            val dugme = tus(s.ad, renk) { if (s != secili) menu(s) }.apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = 15f
                isSelected = s == secili
                setCompoundDrawablesWithIntrinsicBounds(0, s.simge, 0, 0)
                compoundDrawableTintList = android.content.res.ColorStateList.valueOf(renk)
                compoundDrawablePadding = dp(4)
                setPadding(0, dp(9), 0, dp(10))
            }
            cubuk.addView(sutun().apply {
                gravity = Gravity.CENTER_HORIZONTAL
                addView(dugme)
                addView(View(context).apply {
                    background = kutu(if (s == secili) NANE else 0, 0, 2)
                }, dp(60), dp(4))
                setPadding(0, 0, 0, dp(5))
            }, genis())
        }
        kok.removeAllViews()
        kok.addView(sutun().apply {
            addView(icerik, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(View(context).apply { setBackgroundColor(0xFF29304A.toInt()) }, -1, dp(1))
            addView(cubuk)
        })
    }

    private fun tamEkran(yeni: Ekran, icerik: View) {
        klavyeyiGizle()
        masa = null
        acik = yeni
        sekme = Sekme.VAKALAR
        geriAyari()
        kok.removeAllViews()
        kok.addView(icerik)
    }

    private fun agYukle(bolum: AgBolumu) =
        AgVakasi.yukle(bolum, depo.getString("ag_${bolum.name}", null))

    private fun tamamlananAglar() = AgBolumu.entries.filter {
        depo.getBoolean("tamam_${it.name}", false) || agYukle(it).bitti
    }.toSet()

    private fun siradaki() = kariyer.siradaki(tamamlananAglar())

    private fun sonIzHazir() = siradaki() == NobetBolumu.SON_IZ

    private fun siradakiniAc() {
        when (siradaki()) {
            NobetBolumu.BURS -> bursAc()
            NobetBolumu.IKIZ -> agAc(AgBolumu.IKIZ)
            NobetBolumu.ARACI -> agAc(AgBolumu.ARACI)
            NobetBolumu.GECE -> vakaSec(Mod.GECE)
            NobetBolumu.SON_IZ -> dosyaAc()
        }
    }

    private fun odayaDon() {
        val sonAg = depo.getString("son_ag", null)
        val ag = AgBolumu.entries.firstOrNull { it.name == sonAg }
        if (ag != null && !agYukle(ag).bitti) return masaAc(sonSecim, ag)
        val mod = kariyer.sonMod
        if (ag == null && mod != null) return masaAc(mod)
        when (siradaki()) {
            NobetBolumu.BURS -> masaAc(Mod.EGITIM)
            NobetBolumu.IKIZ -> masaAc(sonSecim, AgBolumu.IKIZ)
            NobetBolumu.ARACI -> masaAc(sonSecim, AgBolumu.ARACI)
            NobetBolumu.GECE -> masaAc(Mod.GECE)
            NobetBolumu.SON_IZ -> masaAc(sonSecim, hikayeyeDon = true)
        }
    }

    private fun dosyaAc() {
        if (!sonIzHazir()) return
        tamEkran(Ekran.DOSYA, NobetRaporu(this, dosya, ::geriDon) { yeniAdim ->
            depo.edit().putString("dosya_v1", dosya.kayit()).apply()
            if (yeniAdim) sesCal()
        })
    }

    private fun kapiYukle() = KapiVakasi.yukle(depo.getString("kapi_v1", null))

    private fun kapiAc() {
        val oyun = kapiYukle()
        var sonAdim = oyun.adim
        tamEkran(Ekran.KAPI, KapiEkrani(this, oyun, ::geriDon) { vaka ->
            if (vaka.adim > sonAdim) sesCal()
            sonAdim = vaka.adim
            val kayit = depo.edit().putString("kapi_v1", vaka.kayit())
            if (vaka.bitti) kayit.putBoolean("tamam_KAPI", true)
            kayit.apply()
        })
    }

    private fun agAc(bolum: AgBolumu) {
        val oyun = agYukle(bolum)
        if (oyun.bitti && !depo.getBoolean("tamam_${bolum.name}", false)) {
            depo.edit().putBoolean("tamam_${bolum.name}", true).apply()
        }
        var sonAdim = oyun.adim
        tamEkran(Ekran.entries.first { it.ag == bolum }, AgEkrani(this, oyun, ::geriDon, ::siradaki, ::siradakiniAc) { vaka ->
            if (vaka.adim > sonAdim) sesCal()
            sonAdim = vaka.adim
            val kayit = depo.edit().putString("ag_${bolum.name}", vaka.kayit())
                .putString("son_ag", bolum.name)
            if (vaka.bitti) kayit.putBoolean("tamam_${bolum.name}", true)
            kayit.apply()
        })
    }

    private fun masaAc(mod: Mod, ag: AgBolumu? = null, hikayeyeDon: Boolean = false) {
        klavyeyiGizle()
        geriKaldir?.invoke()
        geriKaldir = null
        sonSecim = mod
        val devam = if (hikayeyeDon && ag == null && sonIzHazir()) dosya else null
        val oda = Masa(this, masaCizimleri, kariyer, mod, ag?.let(::agYukle), devam, { menu(Sekme.PROFIL) }) { secim ->
            if (devam != null) return@Masa dosyaAc()
            if (ag != null) return@Masa agAc(ag)
            if (secim == Mod.EGITIM) bursAc() else vakaAc(secim)
            terminal.alpha = 0f
            terminal.animate().alpha(1f).setDuration(180).start()
        }
        masa = oda
        sayfa(oda, Sekme.ODA)
    }

    private fun menu(secim: Sekme) {
        sonSecim = masa?.mod ?: sonSecim
        if (secim == Sekme.ODA) return odayaDon()
        masa = null
        geriAyari()
        sayfa(AnaMenu(this, kariyer, ::vakaSec, secim, ::adiDuzenle,
            ::agYukle, ::agAc, tamamlananAglar(), dosya, ::dosyaAc,
            kapiYukle(), depo.getBoolean("tamam_KAPI", false), ::kapiAc) { hikayeAc() }, secim)
    }

    private fun bursAc() {
        vakaAc(Mod.EGITIM)
        if (oyun.adim == 0) gonder("cat burs.eml")
    }

    private fun vakaSec(mod: Mod) {
        if (kariyer.devam(mod) == null) masaAc(mod) else vakaAc(mod)
    }

    private fun adiDuzenle() {
        val kutu = EditText(this).apply {
            setSingleLine()
            setText(kariyer.ad)
            selectAll()
            hint = "Analist adı"
            filters = arrayOf(InputFilter.LengthFilter(18))
        }
        val alan = FrameLayout(this).apply {
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(kutu)
        }
        val pencere = AlertDialog.Builder(this)
            .setTitle("Analist adını düzenle")
            .setView(alan)
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Kaydet", null)
            .show()
        pencere.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val ad = kutu.text.toString().trim()
            if (ad.isBlank() || ad.any { it.isISOControl() }) {
                kutu.error = "Bir analist adı gir."
            } else {
                kariyer.adDegistir(ad)
                kaydet()
                pencere.dismiss()
                menu(Sekme.PROFIL)
            }
        }
    }

    private fun vakaAc(mod: Mod, bastan: Boolean = false) {
        depo.edit().remove("son_ag").apply()
        klavyeyiGizle()
        sonSecim = mod
        oturum = kariyer.baslat(mod, bastan)
        kaydet()
        if (!terminalAcik) tamEkran(Ekran.TERMINAL, terminal)
        oneriTusu = null
        taslagiYaz(oturum.taslak)
        goster()
    }

    private fun bastanSor() {
        val mod = oyun.vaka.mod
        AlertDialog.Builder(this)
            .setTitle("Baştan başlansın mı?")
            .setMessage("${mod.baslik} · ${mod.tur} için mevcut ilerleme silinecek. Diğer modlar ve puanların korunacak.")
            .setPositiveButton("Baştan başla") { _, _ -> vakaAc(mod, true) }
            .setNegativeButton("Vazgeç", null)
            .show()
    }

    private fun geriDon() {
        hikaye?.let { return it.geri() }
        if (acik != Ekran.ANA && !terminalAcik) return menu(Sekme.VAKALAR)
        if (pano == null) {
            if (terminalAcik && !oyun.bitti) {
                kaydet()
                return masaAc(sonSecim)
            }
            return odayaDon()
        }
        (pano as? DnsAdimi)?.let { return it.geri() }
        panoKapat()
    }

    private fun panoKapat() {
        kok.removeView(pano)
        pano = null
        terminal.visibility = View.VISIBLE
    }

    private fun ustuneAc(gorunum: View) {
        klavyeyiGizle()
        terminal.visibility = View.GONE
        pano = gorunum
        kok.addView(gorunum)
    }

    private fun defteriAc() = ustuneAc(BulguPanosu(this, oyun, ::geriDon) { deger ->
        geriDon()
        ekle(deger)
    })

    private fun dnsAc() = ustuneAc(DnsAdimi(this, oyun.vaka, oturum.dns, ::panoKapat) { komut ->
        panoKapat()
        gonder(komut)
    })

    private fun terminalKur(): LinearLayout {
        val ana = object : LinearLayout(this) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED && ::tuslar.isInitialized) {
                    val boy = MeasureSpec.getSize(heightMeasureSpec) / resources.configuration.fontScale.coerceAtLeast(1f)
                    val sahneDurum = if (boy < dp(590)) View.GONE else View.VISIBLE
                    val tusDurum = if (boy < dp(500) && (!::oturum.isInitialized || !oyun.bitti)) View.GONE else View.VISIBLE
                    val ilerlemeDurum = if (boy < dp(380)) View.GONE else View.VISIBLE
                    if (sahne.visibility != sahneDurum) sahne.visibility = sahneDurum
                    if (tuslar.visibility != tusDurum) tuslar.visibility = tusDurum
                    if (ilerleme.visibility != ilerlemeDurum) ilerleme.visibility = ilerlemeDurum
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            }
        }.apply {
            orientation = LinearLayout.VERTICAL
            isFocusableInTouchMode = true
            defaultFocusHighlightEnabled = false
        }
        baslik = metin("", 21f, KREM).apply { typeface = KALIN_YAZI }
        puan = metin("", 16f, SARI).apply { typeface = Typeface.DEFAULT_BOLD }
        ana.addView(satir().apply {
            addView(tus("‹", KREM) { geriDon() }.apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = 35f
                minWidth = dp(46)
                contentDescription = "Odaya dön"
            })
            addView(baslik, genis())
            addView(puan)
            addView(tus("⋯", NANE) { araclariAc() }.apply {
                textSize = 23f
                minHeight = dp(48)
                contentDescription = "Terminal araçları"
            }, dp(50), -2)
            setPadding(0, dp(2), dp(2), dp(3))
        })
        ilerleme = satir().apply { setPadding(dp(16), 0, dp(16), 0) }
        ana.addView(ilerleme)
        sahne = OlaySahnesi(this)
        ana.addView(sahne, LinearLayout.LayoutParams(-1, 0, 1.05f))
        hedef = metin("", 21f, KREM).apply {
            typeface = KALIN_YAZI
            setPadding(dp(16), dp(3), dp(12), dp(3))
        }
        ana.addView(hedef)
        aciklama = metin("", 13f, soluk).apply {
            typeface = Typeface.DEFAULT
            setPadding(dp(16), dp(2), dp(14), dp(8))
        }
        ana.addView(aciklama)
        uyari = metin("", 14f, KREM).apply {
            typeface = Typeface.DEFAULT
            background = kutu(0xFF3A1A2B.toInt(), KIRMIZI, 11)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        ana.addView(uyari, LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(12), 0, dp(12), dp(6)) })
        arsiv = metin("", 13f, soluk).apply {
            setTextIsSelectable(true)
            setPadding(dp(14), dp(10), dp(12), 0)
        }
        ekran = metin("", 16f, KREM).apply {
            setTextIsSelectable(true)
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(14), dp(12), dp(12), dp(10))
        }
        kaydir = object : ScrollView(this) {
            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                val boy = MeasureSpec.getSize(heightMeasureSpec) - paddingTop - paddingBottom
                if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED && boy > 0 && ekran.minHeight != boy) {
                    ekran.minHeight = boy
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            }

            override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
                super.onLayout(changed, l, t, r, b)
                if (sonaKaydir) {
                    sonaKaydir = false
                    scrollTo(0, ekran.top)
                }
                // Uyarı kutusu terminali üstten kısaltır. Alt sınırı korumak satırları ekranda kıpırdatmaz.
                gorunen?.let { scrollTo(0, maxOf(it.first, it.last - height)) }
                gorunen = null
            }

            override fun computeScrollDeltaToGetChildRectOnScreen(rect: android.graphics.Rect?) = 0
        }.apply {
            background = kutu(KONSOL, 0xFF8395C4.toInt())
            addView(sutun().apply {
                addView(arsiv)
                addView(ekran)
            })
        }
        ana.addView(kaydir, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            setMargins(dp(12), dp(4), dp(12), dp(6))
        })

        giris = EditText(this).apply {
            setSingleLine()
            typeface = Typeface.MONOSPACE
            textSize = 15f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            imeOptions = EditorInfo.IME_ACTION_GO or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            filters = arrayOf(InputFilter.LengthFilter(240))
            setTextColor(KREM)
            setHintTextColor(soluk)
            hint = "Komut yaz"
            minHeight = dp(48)
            background = null
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if (!terminalAcik) return
                    oturum.taslak = s.toString()
                    taslagiGoster()
                }
            })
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
        yonerge = metin("", 14f, NANE).apply {
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(16), dp(6), dp(12), 0)
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        ana.addView(yonerge)
        oneriler = satir().apply { setPadding(dp(9), dp(5), dp(9), dp(3)) }
        ana.addView(oneriler)
        sil = tus("×", soluk) { giris.text.clear() }.apply {
            textSize = 23f
            contentDescription = "Yazdığım komutu temizle"
            minHeight = dp(48)
        }
        calistir = tus("Çalıştır", GECE) { gonder(giris.text.toString()) }.apply {
            typeface = Typeface.DEFAULT_BOLD
            textSize = 16f
            minHeight = dp(48)
            background = kutu(NANE, NANE, 10)
        }
        komutSatiri = satir().apply {
            background = kutu(0xFF0B1022.toInt(), 0xFF485476.toInt(), 12)
            setPadding(dp(10), dp(3), dp(3), dp(3))
            addView(metin("$ ", 17f, NANE))
            addView(giris, genis())
            addView(sil, dp(48), -2)
            addView(calistir)
        }
        ana.addView(komutSatiri, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(dp(12), dp(4), dp(12), dp(5))
        })
        defter = altTus(R.drawable.kitap, NANE) { defteriAc() }
        yardim = altTus(R.drawable.ampul, SARI) { yardimAc() }.apply { text = "Yardım" }
        tuslar = satir().apply {
            setPadding(dp(12), dp(5), dp(12), dp(14))
            addView(defter, LinearLayout.LayoutParams(0, -2, 1.3f))
            addView(yardim, genis().apply { leftMargin = dp(12) })
        }
        ana.addView(tuslar)
        return ana
    }

    private fun altTus(simge: Int, renk: Int, tikla: () -> Unit) = tus("", KREM, tikla).apply {
        typeface = Typeface.DEFAULT_BOLD
        textSize = 16f
        minHeight = dp(56)
        setCompoundDrawablesWithIntrinsicBounds(simge, 0, 0, 0)
        compoundDrawableTintList = android.content.res.ColorStateList.valueOf(renk)
        compoundDrawablePadding = dp(5)
        background = kutu(0xFF0F1229.toInt(), 0xFF899ACA.toInt(), 11)
    }

    private fun ciktiSatiri(s: String, c: Int) {
        val bas = kagit.length
        kagit.append(s).append("\n")
        kagit.setSpan(ForegroundColorSpan(c), bas, kagit.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    private fun listedenSec(baslik: String, liste: List<String>, sec: (String) -> Unit) {
        AlertDialog.Builder(this).setTitle(baslik)
            .setItems(liste.toTypedArray()) { _, i -> sec(liste[i]) }.show()
    }

    private fun araclariAc() {
        klavyeyiGizle()
        val liste = mutableListOf<Pair<String, () -> Unit>>()
        fun arac(ad: String, bas: () -> Unit) { liste.add(ad to bas) }
        if (!oyun.bitti) {
            arac("Son komutlar") {
                val gecmis = oyun.gecmis.asReversed().distinct()
                listedenSec("Komutu satıra getir", gecmis, ::taslagiYaz)
            }
            arac("Komut ekle") {
                val komutlar = listOf("ls", "cat", "grep", "bulgu") +
                    if (oyun.gece == null) listOf("tshark -r", "exiftool", "izole") else listOf("kapat", "rapor")
                listedenSec("Komut ekle", komutlar, ::ekle)
            }
            arac("Dosya adı ekle") { listedenSec("Dosyalar", oyun.vaka.dosyalar, ::ekle) }
            arac("Yarım kelimeyi tamamla  ·  TAB") { yaz(oyun.tamamla(giris.text.toString())) }
            arac("Komutları bağla  ·  |") { ekle("|") }
            arac("Yardım ve ipucu") { yardimAc() }
        }
        arac("Bulgu panosu") { defteriAc() }
        if (!oyun.bitti) arac("Vakayı baştan başlat") { bastanSor() }
        AlertDialog.Builder(this).setTitle("Terminal araçları")
            .setItems(liste.map { it.first }.toTypedArray()) { _, i -> liste[i].second() }
            .setNegativeButton("Kapat", null).show()
    }

    private fun yardimAc() {
        klavyeyiGizle()
        val aciklama = if (oyun.gece != null)
            "Hangi kayda bakacağına ve neyi arayacağına sen karar verirsin. cat bir dosyayı açar, grep içinde arama yapar. Dosyalar düğmesi eldeki kayıtları listeler.\n\nYanlış komut puan düşürmez. Yanlış karar 150 puan götürür.\n\nTakılırsan önce ücretsiz ipuçlarını aç. Hazır komutu görmek 35 puan."
        else "Turkuaz öneriler komutu hazırlar. Satırı düzenleyebilir veya kendin yazabilirsin. Çalıştır’a dokununca sonuç üstte görünür.\n\nSarı seçenekler karar içindir. Puanlı vakada onay vermeden kararın uygulanmaz.\n\nBulgular’dan eski kayıtlarına, sağ üstteki ⋯ menüsünden komut geçmişine ve dosyalara ulaşabilirsin."
        AlertDialog.Builder(this)
            .setTitle("Nasıl oynanır?")
            .setMessage(aciklama)
            .setNeutralButton("Komutlar") { _, _ -> yardimMetni("help") }
            .setNegativeButton("Dön", null)
            .setPositiveButton(oyun.ipucuDugmesi) { _, _ -> yardimMetni("ipucu") }
            .show()
    }

    private fun yardimMetni(komut: String) {
        val satirlar = oyun.calistir(komut)
        if (komut == "ipucu") {
            kaydet()
            rehber()
        }
        val pencere = AlertDialog.Builder(this).setTitle(satirlar.first())
            .setMessage(satirlar.drop(1).joinToString(if (komut == "ipucu") "\n\n" else "\n"))
            .setPositiveButton("Terminale dön", null)
        if (komut == "ipucu" && oyun.ipucuVar) pencere.setNeutralButton(oyun.ipucuDugmesi) { _, _ -> yardimMetni("ipucu") }
        pencere.show()
    }

    private fun postaKarti() {
        klavyeyiGizle()
        val posta = oyun.vaka.posta
        val kart = sutun().apply {
            setPadding(dp(20), dp(8), dp(20), dp(12))
        }
        val pencere = AlertDialog.Builder(this)
            .setTitle("E-posta  •  ${posta[2].removePrefix("Subject: ")}")
            .setView(ScrollView(this).apply { addView(kart) })
            .setPositiveButton("Kapat", null).create()
        fun bilgi(s: String, renk: Int = KREM) {
            kart.addView(metin(s, 16f, renk).apply {
                typeface = Typeface.DEFAULT
                setPadding(0, dp(6), 0, dp(6))
            })
        }
        bilgi(posta[1].removePrefix("From: "))
        bilgi(posta[4])
        bilgi("Kampüs rehberi  •  ada.test ve .ada.test ile biten adresler okula ait.", NANE)
        bilgi(if (oyun.adim == 1) "Okul dışına giden adresi seç." else "Mesajdaki bağlantılar", SARI)
        for (satir in posta.drop(5)) {
            val adres = satir.substringAfter("https://").substringBefore('/')
            kart.addView(tus(satir.substringBefore(":") + "  ·  " + adres, KREM) {
                if (oyun.adim == 1) {
                    pencere.dismiss()
                    gonder("bulgu $adres")
                }
            }.apply {
                isEnabled = oyun.adim == 1
                textSize = 15f
                minHeight = dp(54)
                background = kutu(panel, mavi)
            }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        }
        pencere.show()
    }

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
        AlertDialog.Builder(this).setTitle(islem).setMessage(risk)
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Onayla") { _, _ -> uygula(komut) }.show()
    }

    private fun gonder(s: String) {
        val komut = s.trim()
        if (komut.isEmpty()) return
        val mod = Mod.entries.firstOrNull { it.komut == komut }
        if (mod != null) {
            if (!oyun.bitti && mod == oyun.vaka.mod) bastanSor() else vakaAc(mod)
            return
        }
        if (!oyun.egitim && onayIster(komut)) kararSor(komut) else uygula(komut)
    }

    private fun uygula(komut: String) {
        val oncekiBulgu = oyun.sayi
        kariyer.calistir(oturum, komut)
        if (oyun.sayi > oncekiBulgu || (oyun.bitti && !oyun.kayip)) sesCal()
        kaydet()
        oneriTusu = null
        taslagiYaz(oturum.taslak)
        klavyeyiGizle()
        goster(konumuKoru = oturum.uyari.isNotEmpty())
        if (oturum.uyari.isNotEmpty()) {
            kok.performHapticFeedback(if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT else HapticFeedbackConstants.LONG_PRESS)
        }
        if (komut == "cat burs.eml" && oyun.gece == null) postaKarti()
        if (oyun.bitti && !oyun.kayip && oyun.gece == null) ustuneAc(CihazAyirma(this, oyun.vaka, ::geriDon))
    }

    private fun goster(konumuKoru: Boolean = false) {
        if (konumuKoru) gorunen = kaydir.scrollY..(kaydir.scrollY + kaydir.height)
        kagit.clear()
        kagit.clearSpans()
        val metin = oturum.ekran.removeSuffix("\n")
        val son = metin.lastIndexOfAny(listOf("\n$ ", "\n[Oyun] ", "┌──")).coerceAtLeast(0)
        arsiv.text = metin.take(son).trimEnd()
        arsiv.visibility = if (arsiv.text.isEmpty()) View.GONE else View.VISIBLE
        val satirlar = metin.drop(son).trimStart().substringAfter("└─").lines()
        val yeni = oturum.sonMesaj
        sahne.goster(oyun, yeni)
        val cikti = if (yeni != null) satirlar.dropLast(1) else satirlar
        for (satr in cikti) {
            val c = when {
                satr.startsWith("$ ") -> NANE
                satr.startsWith("!") -> KIRMIZI
                satr.startsWith("+") -> NANE
                "GIZLI" in satr || satr.startsWith("VAKA") || satr.startsWith("İpucu") -> SARI
                satr.startsWith("→") -> mavi
                else -> KREM
            }
            ciktiSatiri(satr, c)
        }
        if (!oyun.bitti) ciktiSatiri("▊", NANE)
        sira = oyun.gecmis.size
        uyari.text = oturum.uyari
        uyari.visibility = if (oturum.uyari.isEmpty()) View.GONE else View.VISIBLE
        rehber()
        ekran.text = kagit
        if (konumuKoru) kaydir.requestLayout() else sonCiktiyiGoster()
    }

    private fun sonCiktiyiGoster() {
        sonaKaydir = true
        kaydir.requestLayout()
        kaydir.post {
            if (sonaKaydir) {
                sonaKaydir = false
                kaydir.scrollTo(0, ekran.top)
            }
        }
    }

    private fun rehber() {
        val egitim = oyun.egitim
        val adim = minOf(9, oyun.adim + 1)
        val geceVaka = oyun.gece != null
        val sahneBoyutu = sahne.layoutParams as LinearLayout.LayoutParams
        sahneBoyutu.weight = if (!geceVaka && oyun.adim == 7) 0.65f else 1.05f
        sahne.layoutParams = sahneBoyutu
        baslik.text = oyun.vaka.mod.baslik
        puan.text = when {
            egitim -> "Eğitim $adim/9"
            oyun.kayip -> "0 puan"
            else -> "${oyun.puan} puan"
        }
        val tamam = if (oyun.kayip) 0 else oyun.adim
        ilerleme.contentDescription = if (oyun.kayip) "Vaka devredildi" else "9 adımın $tamam tanesi tamamlandı"
        ilerleme.adimCubugu(9, 11) { if (oyun.kayip) KIRMIZI else if (it < tamam) NANE else 0xFF42496B.toInt() }
        hedef.text = if (oyun.rehberli || oyun.bitti || !geceVaka) oyun.ders else oyun.gorev
        defter.text = "Bulgular ${oyun.sayi}/3"
        aciklama.text = when {
            oyun.bitti || egitim -> oyun.anlatim
            geceVaka -> "Hata ${oyun.hata}/3  ·  ${oyun.anlatim}"
            oyun.adim == 0 -> "Postayı aç veya cat burs.eml çalıştır. Gönderen adı tek başına yeterli mi?"
            oyun.adim in listOf(1, 4, 7, 8) -> "Hata ${oyun.hata}/3  ·  ${oyun.anlatim}"
            else -> oyun.anlatim
        }
        yardim.visibility = if (oyun.bitti) View.GONE else View.VISIBLE
        oneriTusu = null
        giris.isEnabled = !oyun.bitti
        komutSatiri.visibility = if (oyun.bitti) View.GONE else View.VISIBLE
        yonerge.visibility = if (oyun.bitti) View.GONE else View.VISIBLE
        oneriler.removeAllViews()
        if (oyun.bitti) {
            oneriler.addView(tus("Odaya dön", mavi) { geriDon() }, genis())
            if (!oyun.kayip) {
                oneriler.addView(tus("Sıradaki\n${siradaki().baslik}  →", SARI, ::siradakiniAc).apply {
                    typeface = Typeface.DEFAULT_BOLD
                    minHeight = dp(52)
                    setPadding(dp(4), dp(6), dp(4), dp(6))
                    background = kutu(0xFF282237.toInt(), SARI, 11)
                }, genis(1.4f))
            }
            oneriler.addView(tus(if (egitim) "Puanlı oyna" else "Tekrar oyna", NANE) {
                masaAc(if (egitim) Mod.BURS else oyun.vaka.mod)
            }, genis())
            return
        }
        if (oyun.dnsAdimi) {
            yonerge.setTextColor(NANE)
            yonerge.text = "Önce kayıtlara bak, sonra komutu kur"
            oneriEkle("Bilgisayarları incele  →", ::dnsAc)
            taslagiGoster()
            return
        }
        if (oyun.komutOnerisi("") != null) {
            oneriTusu = oneriEkle("") {
                val oneri = oyun.komutOnerisi(giris.text.toString())
                oneri?.yeniMetin?.let { taslagiYaz(it) }
            }.apply {
                textSize = 15f
                minHeight = dp(50)
                setPadding(dp(8), dp(6), dp(8), dp(6))
            }
            yonerge.setTextColor(NANE)
            taslagiGoster()
            return
        }
        taslagiGoster()
        if (geceVaka && !kararMi(oyun.oneriler.first())) {
            yonerge.setTextColor(NANE)
            yonerge.text = "Komutu sen kur  •  Yanlış komut puan düşürmez"
            oneriEkle("cat\nDosyayı oku") { taslagiYaz("cat ") }
            oneriEkle("grep\nKayıtta ara", ::grepYaz)
            oneriEkle("Dosyalar\nListeyi aç") { listedenSec("Dosyalar", oyun.vaka.dosyalar, ::ekle) }
            for (i in 0 until oneriler.childCount) (oneriler.getChildAt(i) as TextView).textSize = 14f
            return
        }
        val posta = !geceVaka && oyun.adim == 0
        val secenekler = if (!oyun.rehberli && oyun.adim == 7) oyun.vaka.belgeler.sorted().map { "bulgu $it" } else oyun.oneriler
        val karar = kararMi(secenekler.first())
        yonerge.setTextColor(if (karar) SARI else NANE)
        yonerge.text = when {
            posta -> "Gelen kutusu  •  1 yeni mesaj"
            karar && !egitim -> "Kararını seç  •  Onaylamadan puan değişmez"
            karar && oyun.adim == 8 -> "Müdahale et"
            karar -> "Bulgu olarak kaydet"
            else -> "Bir işlem seç"
        }
        for (komut in secenekler) {
            val ad = komut.substringBefore(' ')
            val etiket = when (ad) {
                "bulgu" -> komut.removePrefix("bulgu ")
                "izole" -> "${komut.substringAfter(' ')} cihazını ağdan ayır"
                "kapat" -> "${komut.substringAfter(' ')} oturumunu kapat"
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
                if (karar) background = kutu(0xFF282237.toInt(), SARI, 11)
            }
        }
    }

    private fun oneriEkle(ad: String, islem: () -> Unit): TextView {
        val dugme = tus(ad, KREM, islem).apply {
            background = kutu(0xFF102937.toInt(), NANE, 11)
            textSize = 16f
            minHeight = dp(56)
            typeface = Typeface.DEFAULT_BOLD
        }
        oneriler.addView(dugme, genis().apply { setMargins(dp(3), 0, dp(3), 0) })
        return dugme
    }

    private fun taslagiGoster() {
        val dolu = giris.text.isNotBlank()
        sil.visibility = if (dolu) View.VISIBLE else View.GONE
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
        getSystemService(InputMethodManager::class.java).showSoftInput(giris, 0)
    }

    private fun ekle(s: String) {
        val onceki = giris.text.toString().trimEnd()
        val metin = if (onceki.isBlank()) s else "$onceki $s"
        taslagiYaz(metin.take(240))
    }

    // Satırda bir komut varsa onun çıktısını süzer, yoksa yeni bir arama başlatır.
    private fun grepYaz() {
        val satir = giris.text.toString().trim()
        yaz(if (' ' in satir && !satir.endsWith("|")) "$satir | grep " else if (satir.endsWith("|")) "$satir grep " else "grep ")
    }

    private fun onceki(adim: Int) {
        sira = (sira+adim).coerceIn(0, oyun.gecmis.size)
        yaz(oyun.gecmis.getOrNull(sira).orEmpty())
    }
}
