package com.merttunay.gece

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.os.Build
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher

class MainActivity : Activity() {
    private val depo by lazy { getSharedPreferences("karakutu", MODE_PRIVATE) }
    private lateinit var kariyer: Kariyer
    private lateinit var kok: FrameLayout
    private lateinit var terminal: LinearLayout
    private lateinit var oturum: Oturum
    private val oyun get() = oturum.oyun
    private val masaCizimleri by lazy { MasaCizimleri(resources) }
    private var masa: Masa? = null
    private var sonSecim = Mod.EGITIM
    private var terminalAcik = false
    private var geriKaldir: (() -> Unit)? = null
    private lateinit var yeniden: TextView
    private val kagit = SpannableStringBuilder()
    private val gece = Color.rgb(8, 13, 25)
    private val panel = Color.rgb(16, 25, 43)
    private val yazi = Color.rgb(215, 228, 247)
    private val soluk = Color.rgb(152, 176, 208)
    private val mavi = Color.rgb(109, 170, 255)
    private val nane = Color.rgb(89, 241, 202)
    private val sari = Color.rgb(255, 200, 106)
    private val kirmizi = Color.rgb(255, 123, 134)
    private lateinit var baslik: TextView
    private lateinit var hedef: TextView
    private lateinit var aciklama: TextView
    private lateinit var oneriler: LinearLayout
    private lateinit var yardim: TextView
    private lateinit var araclar: HorizontalScrollView
    private lateinit var ilerleme: ProgressBar
    private lateinit var puan: TextView
    private lateinit var ekran: TextView
    private lateinit var kaydir: ScrollView
    private lateinit var giris: EditText
    private lateinit var komutSatiri: LinearLayout
    private var sira = 0

    private fun dp(n: Int) = (n*resources.displayMetrics.density).toInt()
    private fun satirGrubu() = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
    private fun genis() = LinearLayout.LayoutParams(0, -2, 1f)

    private fun metin(s: String, boy: Float, renk: Int) = TextView(this).apply {
        text = s
        typeface = Typeface.MONOSPACE
        textSize = boy
        setTextColor(renk)
    }

    private fun tus(s: String, renk: Int, islem: () -> Unit) = metin(s, 13f, renk).apply {
        setPadding(dp(12), 0, dp(12), 0)
        minHeight = dp(46)
        gravity = Gravity.CENTER
        setOnClickListener { islem() }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val kayit = depo.getString("kariyer_v1", null)
        kariyer = try {
            if (kayit == null) Kariyer() else Kariyer.yukle(kayit)
        } catch (e: Exception) {
            depo.edit().putString("okunamayan_kayit", kayit).apply()
            Toast.makeText(this, "Kayıt okunamadı. Eski verinin kopyası saklandı.", Toast.LENGTH_LONG).show()
            Kariyer()
        }
        kok = FrameLayout(this).apply {
            setBackgroundColor(gece)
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
        when {
            mod != null && kariyer.devam(mod) != null -> vakaAc(mod)
            state?.getBoolean("menu") == true -> menu()
            else -> masaAc(sonSecim)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (terminalAcik && !oyun.bitti) outState.putString("mod", oyun.vaka.mod.komut)
        outState.putString("secim", (masa?.mod ?: sonSecim).komut)
        outState.putBoolean("menu", !terminalAcik && masa == null)
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        if (masa == null) masaAc(sonSecim) else super.onBackPressed()
    }

    private fun kaydet() {
        depo.edit().putString("kariyer_v1", kariyer.kayit()).apply()
    }

    private fun klavyeyiGizle() {
        kok.windowToken?.let { getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(it, 0) }
        giris.clearFocus()
    }

    private fun geriAyari() {
        if (Build.VERSION.SDK_INT >= 33 && geriKaldir == null) {
            val geri = OnBackInvokedCallback { masaAc(sonSecim) }
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, geri)
            geriKaldir = { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(geri) }
        }
    }

    private fun masaAc(mod: Mod) {
        klavyeyiGizle()
        geriKaldir?.invoke()
        geriKaldir = null
        terminalAcik = false
        sonSecim = mod
        kok.removeAllViews()
        masa = Masa(this, masaCizimleri, kariyer, mod, ::menu) { secim ->
            vakaAc(secim)
            terminal.alpha = 0f
            terminal.animate().alpha(1f).setDuration(180).start()
        }
        kok.addView(masa)
    }

    private fun menu() {
        klavyeyiGizle()
        sonSecim = masa?.mod ?: sonSecim
        masa = null
        geriAyari()
        terminalAcik = false
        kok.removeAllViews()
        kok.addView(AnaMenu(this, kariyer, ::masaAc, ::adiDuzenle) { masaAc(sonSecim) })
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
                menu()
            }
        }
    }

    private fun vakaAc(mod: Mod, bastan: Boolean = false) {
        klavyeyiGizle()
        sonSecim = mod
        masa = null
        oturum = kariyer.baslat(mod, bastan)
        kaydet()
        if (!terminalAcik) {
            terminalAcik = true
            kok.removeAllViews()
            kok.addView(terminal)
            geriAyari()
        }
        giris.setText("")
        giris.hint = if (oyun.rehberli) "Komut yaz veya seç" else "Komut yaz"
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

    private fun terminalKur(): LinearLayout {
        val ana = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        baslik = metin("", 12f, nane)
        puan = metin("", 12f, sari)
        hedef = metin("", 18f, yazi).apply {
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(14), dp(12), dp(12), dp(3))
        }
        aciklama = metin("", 14f, soluk).apply {
            typeface = Typeface.DEFAULT
            setPadding(dp(14), dp(2), dp(14), dp(12))
        }
        ilerleme = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            progressTintList = android.content.res.ColorStateList.valueOf(nane)
        }
        yeniden = tus("↻", mavi) { bastanSor() }.apply {
            contentDescription = "Vakayı baştan başlat"
            textSize = 21f
            minWidth = dp(48)
        }
        val ust = satirGrubu().apply {
            setBackgroundColor(panel)
            addView(tus("‹ Menü", mavi) { menu() })
            addView(baslik, genis())
            addView(puan)
            addView(yeniden)
        }
        ana.addView(ust)
        ana.addView(ilerleme, LinearLayout.LayoutParams(-1, dp(5)))
        ana.addView(hedef)
        ana.addView(aciklama)
        ana.addView(View(this).apply { setBackgroundColor(panel) }, -1, dp(1))
        ekran = metin("", 13f, yazi).apply {
            setTextIsSelectable(true)
            setLineSpacing(dp(2).toFloat(), 1f)
            setPadding(dp(12), dp(7), dp(10), dp(14))
        }
        kaydir = ScrollView(this).apply { addView(ekran) }
        ana.addView(kaydir, LinearLayout.LayoutParams(-1, 0, 1f))

        giris = EditText(this).apply {
            setSingleLine()
            typeface = Typeface.MONOSPACE
            textSize = 15f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            imeOptions = EditorInfo.IME_ACTION_GO or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            filters = arrayOf(InputFilter.LengthFilter(240))
            setTextColor(yazi)
            setHintTextColor(soluk)
            hint = "Komut yaz veya seç"
            background = null
            setOnEditorActionListener { _, _, e ->
                if (e == null || e.action == KeyEvent.ACTION_DOWN) gonder(text.toString())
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
        val arac = satirGrubu()
        arac.addView(tus("↑", mavi) { onceki(-1) })
        arac.addView(tus("↓", mavi) { onceki(1) })
        arac.addView(tus("TAB", nane) { yaz(oyun.tamamla(giris.text.toString())) })
        arac.addView(tus("|", nane) { ekle(" | ") })
        for (s in listOf("ls", "cat ", "grep ", "tshark -r ", "exiftool ", "bulgu ", "izole ")) {
            arac.addView(tus(s.trim(), yazi) { ekle(s) })
        }
        araclar = HorizontalScrollView(this).apply {
            setBackgroundColor(panel)
            isHorizontalScrollBarEnabled = false
            addView(arac)
        }
        ana.addView(araclar)
        oneriler = satirGrubu().apply {
            setBackgroundColor(panel)
            setPadding(dp(9), dp(7), dp(9), dp(7))
        }
        ana.addView(oneriler)
        yardim = tus("İpucu", sari) { gonder("ipucu", false) }
        komutSatiri = satirGrubu().apply {
            setPadding(dp(12), 0, 0, 0)
            addView(metin("$  ", 17f, nane))
            addView(giris, genis())
            addView(yardim)
            addView(tus("Çalıştır", nane) { gonder(giris.text.toString()) }.apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = 15f
                minHeight = dp(54)
            })
        }
        ana.addView(komutSatiri)
        return ana
    }

    private fun satir(s: String, c: Int) {
        val bas = kagit.length
        kagit.append(s).append("\n")
        kagit.setSpan(ForegroundColorSpan(c), bas, kagit.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    private fun gonder(s: String, temizle: Boolean = true) {
        val komut = s.trim()
        if (komut.isEmpty()) {
            giris.hint = if (oyun.rehberli) "Öneriye dokun" else "help yaz"
            return
        }
        val mod = Mod.entries.firstOrNull { it.komut == komut }
        if (mod != null) {
            if (!oyun.bitti && mod == oyun.vaka.mod) bastanSor() else vakaAc(mod)
            return
        }
        kariyer.calistir(oturum, komut)
        kaydet()
        if (temizle) giris.setText("")
        if (oyun.bitti) klavyeyiGizle()
        goster()
    }

    private fun goster() {
        kagit.clear()
        kagit.clearSpans()
        for (satr in oturum.ekran.removeSuffix("\n").lineSequence()) {
            val c = when {
                satr.startsWith("┌──") -> mavi
                satr.startsWith("└─") -> nane
                satr.startsWith("!") -> kirmizi
                satr.startsWith("+") -> nane
                "GIZLI" in satr || satr.startsWith("VAKA") || satr.startsWith("İpucu") -> sari
                satr.startsWith("→") -> mavi
                else -> yazi
            }
            satir(satr, c)
        }
        sira = oyun.gecmis.size
        rehber()
        ekran.text = kagit
        kaydir.post { kaydir.scrollTo(0, ekran.height) }
    }

    private fun rehber() {
        val egitim = oyun.egitim
        val adim = minOf(9, oyun.adim + 1)
        val geceVaka = oyun.gece != null
        baslik.text = when {
            oyun.kayip -> ">_ #${oyun.vaka.no}"
            geceVaka -> ">_ GECE  $adim/9"
            egitim -> ">_ KARAKUTU"
            else -> ">_ BURS #${oyun.vaka.no}"
        }
        puan.text = when {
            egitim -> "Eğitim $adim/9"
            oyun.kayip -> "0 puan"
            else -> "${oyun.puan} puan"
        }
        ilerleme.max = if (oyun.rehberli) 9 else 3
        ilerleme.progress = when {
            oyun.kayip -> 0
            oyun.rehberli -> oyun.adim
            else -> oyun.sayi
        }
        ilerleme.progressTintList = android.content.res.ColorStateList.valueOf(if (oyun.kayip) kirmizi else nane)
        hedef.text = if (oyun.rehberli || oyun.bitti) oyun.ders else oyun.gorev
        aciklama.text = when {
            oyun.bitti || egitim -> oyun.anlatim
            geceVaka -> "Hata ${oyun.hata}/3  ·  ${oyun.anlatim}"
            else -> "${oyun.sayi}/3 bulgu   •   Hata ${oyun.hata}/3   •   help ile yardım al"
        }
        yardim.text = if (oyun.ipucuBedeli == 0) "İpucu" else "İpucu −35"
        yardim.visibility = if (oyun.bitti) View.GONE else View.VISIBLE
        yeniden.visibility = if (oyun.bitti) View.INVISIBLE else View.VISIBLE
        giris.isEnabled = !oyun.bitti
        komutSatiri.visibility = if (oyun.bitti) View.GONE else View.VISIBLE
        val goster = oyun.rehberli || oyun.bitti
        araclar.visibility = if (goster) View.GONE else View.VISIBLE
        oneriler.visibility = if (goster) View.VISIBLE else View.GONE
        oneriler.removeAllViews()
        if (!goster) return
        if (oyun.bitti) {
            oneriler.addView(tus("Ana menü", mavi) { menu() }, genis())
            oneriler.addView(tus(if (egitim) "Puanlı oyna" else "Tekrar oyna", nane) {
                masaAc(if (egitim) Mod.BURS else oyun.vaka.mod)
            }, genis())
            return
        }
        val secenekler = oyun.oneriler
        for (komut in secenekler) {
            val etiket = if (komut.startsWith("bulgu ")) komut.removePrefix("bulgu ") else "↳  $komut"
            val dugme = tus(etiket, mavi) {
                giris.setText(komut)
                giris.setSelection(komut.length)
                giris.requestFocus()
                getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(giris.windowToken, 0)
            }.apply {
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(4), dp(4), dp(4))
                minHeight = dp(48)
                textSize = if (etiket.length > 34 || secenekler.size > 2) 12f else 13f
                background = GradientDrawable().apply {
                    cornerRadius = dp(9).toFloat()
                    setColor(Color.rgb(22, 42, 66))
                    setStroke(dp(1), Color.rgb(43, 77, 108))
                }
            }
            oneriler.addView(dugme, genis().apply { setMargins(dp(3), 0, dp(3), 0) })
        }
    }

    private fun yaz(s: String) {
        giris.setText(s)
        giris.setSelection(giris.text.length)
        giris.requestFocus()
        getSystemService(InputMethodManager::class.java).showSoftInput(giris, 0)
    }

    private fun ekle(s: String) {
        yaz((giris.text.toString() + s).take(240))
    }

    private fun onceki(adim: Int) {
        sira = (sira+adim).coerceIn(0, oyun.gecmis.size)
        yaz(oyun.gecmis.getOrNull(sira).orEmpty())
    }
}
