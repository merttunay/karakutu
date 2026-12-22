package com.merttunay.gece

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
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
    private var sekme = Sekme.ODA
    private var terminalAcik = false
    private var geriKaldir: (() -> Unit)? = null
    private lateinit var yeniden: TextView
    private val kagit = SpannableStringBuilder()
    private val gece = 0xFF101228.toInt()
    private val panel = Color.rgb(16, 25, 43)
    private val yazi = 0xFFFFF5DF.toInt()
    private val soluk = Color.rgb(152, 176, 208)
    private val mavi = Color.rgb(109, 170, 255)
    private val nane = Color.rgb(89, 241, 202)
    private val sari = Color.rgb(255, 200, 106)
    private val kirmizi = Color.rgb(255, 123, 134)
    private lateinit var baslik: TextView
    private lateinit var hedef: TextView
    private lateinit var defter: TextView
    private lateinit var aciklama: TextView
    private lateinit var oneriler: LinearLayout
    private lateinit var yardim: TextView
    private lateinit var araclar: HorizontalScrollView
    private lateinit var ilerleme: LinearLayout
    private lateinit var puan: TextView
    private lateinit var sahne: OlaySahnesi
    private var pano: BulguPanosu? = null
    private lateinit var arsiv: TextView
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
        val sayfa = Sekme.entries.firstOrNull { it.name == state?.getString("sekme") }
        when {
            mod != null && kariyer.devam(mod) != null -> vakaAc(mod)
            sayfa != null && sayfa != Sekme.ODA -> menu(sayfa)
            else -> masaAc(sonSecim)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (terminalAcik && !oyun.bitti) outState.putString("mod", oyun.vaka.mod.komut)
        outState.putString("secim", (masa?.mod ?: sonSecim).komut)
        if (!terminalAcik) outState.putString("sekme", sekme.name)
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        if (masa == null) geriDon() else super.onBackPressed()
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
            val geri = OnBackInvokedCallback { geriDon() }
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, geri)
            geriKaldir = { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(geri) }
        }
    }

    private fun sayfa(icerik: View, secili: Sekme) {
        sekme = secili
        terminalAcik = false
        val cubuk = satirGrubu().apply { setBackgroundColor(0xFF101228.toInt()) }
        for (s in Sekme.entries) {
            val renk = if (s == secili) nane else yazi
            val dugme = tus(s.ad, renk) { if (s != secili) menu(s) }.apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = 15f
                isSelected = s == secili
                setCompoundDrawablesWithIntrinsicBounds(0, s.simge, 0, 0)
                compoundDrawableTintList = android.content.res.ColorStateList.valueOf(renk)
                compoundDrawablePadding = dp(4)
                setPadding(0, dp(9), 0, dp(10))
            }
            cubuk.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                addView(dugme)
                addView(View(context).apply {
                    background = kutu(if (s == secili) nane else 0, 0, 2)
                }, dp(60), dp(4))
                setPadding(0, 0, 0, dp(5))
            }, genis())
        }
        kok.removeAllViews()
        kok.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(icerik, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(View(context).apply { setBackgroundColor(0xFF29304A.toInt()) }, -1, dp(1))
            addView(cubuk)
        })
    }

    private fun masaAc(mod: Mod) {
        klavyeyiGizle()
        geriKaldir?.invoke()
        geriKaldir = null
        sonSecim = mod
        val oda = Masa(this, masaCizimleri, kariyer, mod, { menu(Sekme.PROFIL) }) { secim ->
            vakaAc(secim)
            terminal.alpha = 0f
            terminal.animate().alpha(1f).setDuration(180).start()
        }
        masa = oda
        sayfa(oda, Sekme.ODA)
    }

    private fun menu(secim: Sekme) {
        sonSecim = masa?.mod ?: sonSecim
        if (secim == Sekme.ODA) return masaAc(sonSecim)
        masa = null
        geriAyari()
        sayfa(AnaMenu(this, kariyer, ::vakaSec, secim, ::adiDuzenle), secim)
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

    private fun geriDon() {
        if (pano == null) return masaAc(sonSecim)
        kok.removeView(pano)
        pano = null
        terminal.visibility = View.VISIBLE
    }

    private fun defteriAc() {
        klavyeyiGizle()
        terminal.visibility = View.GONE
        pano = BulguPanosu(this, oyun, ::geriDon)
        kok.addView(pano)
    }

    private fun terminalKur(): LinearLayout {
        val ana = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        baslik = metin("", 21f, yazi).apply { typeface = Typeface.create("sans-serif-black", Typeface.NORMAL) }
        puan = metin("", 16f, sari).apply { typeface = Typeface.DEFAULT_BOLD }
        yeniden = tus("↻", soluk) { bastanSor() }.apply {
            contentDescription = "Vakayı baştan başlat"
            textSize = 21f
            minWidth = dp(48)
        }
        ana.addView(satirGrubu().apply {
            addView(tus("‹", yazi) { masaAc(sonSecim) }.apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = 35f
                minWidth = dp(46)
                contentDescription = "Odaya dön"
            })
            addView(baslik, genis())
            addView(puan)
            setPadding(0, dp(2), dp(16), dp(4))
        })
        ilerleme = satirGrubu().apply { setPadding(dp(16), 0, dp(16), 0) }
        ana.addView(ilerleme)
        sahne = OlaySahnesi(this)
        ana.addView(sahne, LinearLayout.LayoutParams(-1, 0, 1.05f))
        hedef = metin("", 21f, yazi).apply {
            typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
            setPadding(dp(16), dp(3), dp(12), dp(3))
        }
        ana.addView(hedef)
        aciklama = metin("", 13f, soluk).apply {
            typeface = Typeface.DEFAULT
            setPadding(dp(16), dp(2), dp(14), dp(8))
        }
        ana.addView(aciklama)
        arsiv = metin("", 13f, soluk).apply {
            setTextIsSelectable(true)
            setPadding(dp(14), dp(10), dp(12), 0)
        }
        ekran = metin("", 16f, yazi).apply {
            setTextIsSelectable(true)
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(14), dp(12), dp(12), dp(10))
        }
        kaydir = ScrollView(this).apply {
            background = kutu(0xFF090D20.toInt(), 0xFF8395C4.toInt())
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(arsiv)
                addView(ekran)
            })
            addOnLayoutChangeListener { _, _, t, _, b, _, _, _, _ ->
                ekran.minHeight = b - t
                post { scrollTo(0, arsiv.height) }
            }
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
        oneriler = satirGrubu().apply { setPadding(dp(9), dp(5), dp(9), dp(3)) }
        ana.addView(oneriler)
        komutSatiri = satirGrubu().apply {
            setPadding(dp(14), 0, dp(8), 0)
            addView(metin("$ ", 17f, nane))
            addView(giris, genis())
            addView(yeniden)
            addView(tus("Çalıştır", nane) { gonder(giris.text.toString()) }.apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = 16f
                minHeight = dp(50)
            })
        }
        ana.addView(komutSatiri)
        defter = altTus(R.drawable.kitap, nane) { defteriAc() }
        yardim = altTus(R.drawable.ampul, sari) { gonder("ipucu", false) }
        val tuslar = satirGrubu().apply {
            setPadding(dp(12), dp(5), dp(12), dp(14))
            addView(defter, LinearLayout.LayoutParams(0, -2, 1.3f))
            addView(yardim, genis().apply { leftMargin = dp(12) })
        }
        ana.addView(tuslar)
        ana.addOnLayoutChangeListener { _, _, t, _, b, _, _, _, _ ->
            val dar = b - t < dp(540)
            sahne.visibility = if (dar) View.GONE else View.VISIBLE
            tuslar.visibility = if (b - t < dp(430)) View.GONE else View.VISIBLE
        }
        return ana
    }

    private fun altTus(simge: Int, renk: Int, tikla: () -> Unit) = tus("", yazi, tikla).apply {
        typeface = Typeface.DEFAULT_BOLD
        textSize = 16f
        minHeight = dp(56)
        setCompoundDrawablesWithIntrinsicBounds(simge, 0, 0, 0)
        compoundDrawableTintList = android.content.res.ColorStateList.valueOf(renk)
        compoundDrawablePadding = dp(5)
        background = kutu(0xFF0F1229.toInt(), 0xFF899ACA.toInt(), 11)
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
        val metin = oturum.ekran.removeSuffix("\n")
        arsiv.text = metin.substringBeforeLast("┌──", "").trimEnd()
        arsiv.visibility = if (arsiv.text.isEmpty()) View.GONE else View.VISIBLE
        val satirlar = metin.substringAfterLast("└─").lines()
        val yeni = oturum.sonMesaj
        sahne.goster(oyun, yeni)
        val cikti = if (yeni != null) satirlar.dropLast(1) else satirlar
        for (satr in cikti) {
            val c = when {
                satr.startsWith("$ ") -> nane
                satr.startsWith("!") -> kirmizi
                satr.startsWith("+") -> nane
                "GIZLI" in satr || satr.startsWith("VAKA") || satr.startsWith("İpucu") -> sari
                satr.startsWith("→") -> mavi
                else -> yazi
            }
            satir(satr, c)
        }
        if (!oyun.bitti) satir("▊", nane)
        sira = oyun.gecmis.size
        rehber()
        ekran.text = kagit
        kaydir.post { kaydir.scrollTo(0, if (arsiv.visibility == View.VISIBLE) arsiv.height else 0) }
    }

    private fun rehber() {
        val egitim = oyun.egitim
        val adim = minOf(9, oyun.adim + 1)
        val geceVaka = oyun.gece != null
        baslik.text = oyun.vaka.mod.baslik
        puan.text = when {
            egitim -> "Eğitim $adim/9"
            oyun.kayip -> "0 puan"
            else -> "${oyun.puan} puan"
        }
        val adet = if (oyun.rehberli) 9 else 3
        val tamam = if (oyun.rehberli) oyun.adim else oyun.sayi
        ilerleme.removeAllViews()
        ilerleme.contentDescription = "$adet adımın $tamam tanesi tamamlandı"
        repeat(adet) { i ->
            val renk = if (oyun.kayip) kirmizi else if (i < tamam) nane else 0xFF42496B.toInt()
            ilerleme.addView(View(this).apply {
                background = kutu(renk, renk, 6)
            }, LinearLayout.LayoutParams(0, dp(11), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
        }
        hedef.text = if (oyun.rehberli || oyun.bitti) oyun.ders else oyun.gorev
        defter.text = "Bulgular ${oyun.sayi}/3"
        aciklama.text = when {
            oyun.bitti || egitim -> oyun.anlatim
            geceVaka -> "Hata ${oyun.hata}/3  ·  ${oyun.anlatim}"
            else -> "Hata ${oyun.hata}/3   •   help ile yardım al"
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
            oneriler.addView(tus("Odaya dön", mavi) { masaAc(sonSecim) }, genis())
            oneriler.addView(tus(if (egitim) "Puanlı oyna" else "Tekrar oyna", nane) {
                masaAc(if (egitim) Mod.BURS else oyun.vaka.mod)
            }, genis())
            return
        }
        val secenekler = oyun.oneriler
        for (komut in secenekler) {
            val etiket = if (komut.startsWith("bulgu ")) komut.removePrefix("bulgu ") else "↳  $komut"
            val dugme = tus(etiket, yazi) {
                giris.setText(komut)
                giris.setSelection(komut.length)
                giris.requestFocus()
                getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(giris.windowToken, 0)
            }.apply {
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(4), dp(4), dp(4))
                minHeight = dp(56)
                typeface = Typeface.DEFAULT_BOLD
                textSize = when {
                    etiket.length <= 6 && secenekler.size == 2 -> 23f
                    etiket.length > 28 || secenekler.size > 2 -> 14f
                    else -> 16f
                }
                background = kutu(0xFF12162D.toInt(), 0xFFA6B7D9.toInt(), 11)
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
