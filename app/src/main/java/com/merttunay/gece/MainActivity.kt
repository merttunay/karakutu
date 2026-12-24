package com.merttunay.gece

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputFilter
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.*
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher

// Alt çubuğun dışında açılan tam ekranlar. ANA: Oda, Vakalar veya Profil sekmesi.
private enum class Ekran(val ag: AgBolumu? = null) {
    ANA, TERMINAL, DOSYA, KAPI, IKIZ(AgBolumu.IKIZ), ARACI(AgBolumu.ARACI)
}

class MainActivity : Activity(), Gezinti {
    private val depo by lazy { getSharedPreferences("karakutu", MODE_PRIVATE) }
    private lateinit var kariyer: Kariyer
    private lateinit var kok: FrameLayout
    // En son açılan vakanın terminali. Başka bir ekrana geçilince arkada kalır.
    private var terminal: TerminalEkrani? = null
    private val masaCizimleri by lazy { MasaCizimleri(resources) }
    private var masa: Masa? = null
    private var hikaye: GirisHikayesi? = null
    private var sonSecim = Mod.EGITIM
    private var sekme = Sekme.ODA
    private var acik = Ekran.ANA
    private val terminalAcik get() = acik == Ekran.TERMINAL
    private val surenVaka get() = terminal?.oyun?.takeIf { terminalAcik && !it.bitti }
    private var pano: View? = null
    private val dosya by lazy { DosyaAkisi.yukle(depo.getString("dosya_v1", null)) }
    private var geriKaldir: (() -> Unit)? = null
    private val sesler = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).build()
    ).build()
    private var bulguSesi = 0

    override fun sesCal() {
        val acik = Settings.System.getInt(contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 1) == 1
        if (acik && getSystemService(AudioManager::class.java).ringerMode == AudioManager.RINGER_MODE_NORMAL) {
            sesler.play(bulguSesi, 0.45f, 0.45f, 1, 0, 1f)
        }
    }

    override fun onDestroy() {
        sesler.release()
        super.onDestroy()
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
        surenVaka?.let { outState.putString("mod", it.vaka.mod.komut) }
        outState.putString("secim", (masa?.mod ?: sonSecim).komut)
        if (!terminalAcik) outState.putString("sekme", sekme.name)
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        if (hikaye != null || masa == null) geriDon() else super.onBackPressed()
    }

    override fun onPause() {
        if (surenVaka != null) kaydet()
        super.onPause()
    }

    override fun kaydet() {
        depo.edit().putString("kariyer_v1", kariyer.kayit()).apply()
    }

    private fun klavyeyiGizle() {
        kok.klavyeyiKapat()
        terminal?.girisiBirak()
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
            val dugme = terminalTusu(s.ad, renk) { if (s != secili) menu(s) }.apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = 15f
                isSelected = s == secili
                setCompoundDrawablesWithIntrinsicBounds(0, s.simge, 0, 0)
                compoundDrawableTintList = ColorStateList.valueOf(renk)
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

    override fun siradaki() = kariyer.siradaki(tamamlananAglar())

    private fun sonIzHazir() = siradaki() == NobetBolumu.SON_IZ

    override fun siradakiniAc() {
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

    override fun masaAc(mod: Mod, ag: AgBolumu?, hikayeyeDon: Boolean) {
        klavyeyiGizle()
        geriKaldir?.invoke()
        geriKaldir = null
        sonSecim = mod
        val devam = if (hikayeyeDon && ag == null && sonIzHazir()) dosya else null
        val oda = Masa(this, masaCizimleri, kariyer, mod, ag?.let(::agYukle), devam, { menu(Sekme.PROFIL) }) { secim ->
            if (devam != null) return@Masa dosyaAc()
            if (ag != null) return@Masa agAc(ag)
            if (secim == Mod.EGITIM) bursAc() else vakaAc(secim)
            terminal?.apply {
                alpha = 0f
                animate().alpha(1f).setDuration(180).start()
            }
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
        terminal?.apply { if (oyun.adim == 0) gonder("cat burs.eml") }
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

    override fun vakaAc(mod: Mod, bastan: Boolean) {
        depo.edit().remove("son_ag").apply()
        sonSecim = mod
        val oturum = kariyer.baslat(mod, bastan)
        kaydet()
        val yeni = TerminalEkrani(this, kariyer, oturum, this)
        tamEkran(Ekran.TERMINAL, yeni)
        terminal = yeni
    }

    override fun geriDon() {
        hikaye?.let { return it.geri() }
        if (acik != Ekran.ANA && !terminalAcik) return menu(Sekme.VAKALAR)
        if (pano == null) {
            if (surenVaka == null) return odayaDon()
            kaydet()
            return masaAc(sonSecim)
        }
        (pano as? DnsAdimi)?.let { return it.geri() }
        panoKapat()
    }

    override fun panoKapat() {
        kok.removeView(pano)
        pano = null
        terminal?.visibility = View.VISIBLE
    }

    override fun ustuneAc(gorunum: View) {
        klavyeyiGizle()
        terminal?.visibility = View.GONE
        pano = gorunum
        kok.addView(gorunum)
    }
}
