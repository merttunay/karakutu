package com.merttunay.gece

import android.app.Activity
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

class MainActivity : Activity() {
    private val oyun = Terminal()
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
        val ana = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(gece)
            setOnApplyWindowInsetsListener { v, i ->
                if (Build.VERSION.SDK_INT >= 35 && applicationInfo.targetSdkVersion >= 35) {
                    val kenar = i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime() or WindowInsets.Type.displayCutout())
                    v.setPadding(kenar.left, kenar.top, kenar.right, kenar.bottom)
                }
                i
            }
        }
        setContentView(ana)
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
        val sec = tus("Vakalar ▾", mavi) { vakaSec() }
        val ust = satirGrubu().apply {
            setPadding(dp(12), 0, dp(10), 0)
            setBackgroundColor(panel)
            addView(baslik, genis())
            addView(sec)
            addView(puan)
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
        ana.addView(satirGrubu().apply {
            setPadding(dp(12), 0, 0, 0)
            addView(metin("$  ", 17f, nane))
            addView(giris, genis())
            addView(yardim)
            addView(tus("Çalıştır", nane) { gonder(giris.text.toString()) }.apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = 15f
                minHeight = dp(54)
            })
        })
        ac()
        gonder("ls")
    }

    private fun vakaSec() {
        val adlar = arrayOf("Sahte Burs · Eğitim", "Gece Oturumu · Rehberli ve puanlı", "Sahte Burs · Puanlı")
        val komutlar = listOf("lab", "gece", "yeni")
        val uyari = if (oyun.bitti || (oyun.adim == 0 && oyun.puan == 1000)) "Vaka seç" else "Yeni seçim mevcut vakayı sıfırlar"
        android.app.AlertDialog.Builder(this)
            .setTitle(uyari)
            .setItems(adlar) { _, i -> gonder(komutlar[i]) }
            .setNegativeButton("Geri dön", null)
            .show()
    }

    private fun ac() {
        kagit.clear()
        oyun.acilis().forEach { satir(it, if (it.startsWith("VAKA")) sari else soluk) }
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
        val sonuc = oyun.calistir(komut)
        if (temizle) giris.setText("")
        if (komut in listOf("gece", "lab", "yeni")) {
            getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(giris.windowToken, 0)
            giris.hint = if (oyun.rehberli) "Komut yaz veya seç" else "Komut yaz"
        }
        if (komut in listOf("clear", "yeni", "lab", "gece")) kagit.clear()
        else {
            satir("\n┌──(analist@kali)─[~/vaka-${oyun.vaka.no}]", mavi)
            satir("└─$ $komut", nane)
        }
        for (satr in sonuc) {
            val c = when {
                satr.startsWith("!") -> kirmizi
                satr.startsWith("+") -> nane
                "GIZLI" in satr || satr.startsWith("VAKA") || satr.startsWith("İpucu") -> sari
                satr.startsWith("→") -> mavi
                else -> yazi
            }
            satir(satr, c)
        }
        if (kagit.length > 20000) kagit.delete(0, kagit.length-15000)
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
            geceVaka -> ">_ GECE  $adim/9"
            egitim -> ">_ KARAKUTU"
            else -> ">_ BURS #${oyun.vaka.no}"
        }
        puan.text = if (egitim) "Eğitim $adim/9" else "${oyun.puan} puan"
        ilerleme.max = if (oyun.rehberli) 9 else 3
        ilerleme.progress = if (oyun.rehberli) oyun.adim else oyun.sayi
        ilerleme.progressTintList = android.content.res.ColorStateList.valueOf(if (oyun.kayip) kirmizi else nane)
        hedef.text = if (oyun.rehberli || oyun.bitti) oyun.ders else oyun.gorev
        aciklama.text = when {
            oyun.bitti || egitim -> oyun.anlatim
            geceVaka -> "Hata ${oyun.hata}/3  ·  ${oyun.anlatim}"
            else -> "${oyun.sayi}/3 bulgu   •   Hata ${oyun.hata}/3   •   help ile yardım al"
        }
        yardim.text = if (oyun.ipucuBedeli == 0) "İpucu" else "İpucu −35"
        yardim.visibility = if (oyun.bitti) View.GONE else View.VISIBLE
        val goster = oyun.rehberli || oyun.bitti
        araclar.visibility = if (goster) View.GONE else View.VISIBLE
        oneriler.visibility = if (goster) View.VISIBLE else View.GONE
        oneriler.removeAllViews()
        if (!goster) return
        val secenekler = oyun.oneriler
        for (komut in secenekler) {
            val secim = komut.startsWith("bulgu ")
            val etiket = when {
                komut == "lab" -> "Eğitim"
                komut == "gece" -> "Gece Oturumu"
                komut == "yeni" -> "Sahte Burs"
                secim -> komut.removePrefix("bulgu ")
                else -> "↳  $komut"
            }
            val dugme = tus(etiket, mavi) {
                if (oyun.bitti) gonder(komut) else {
                    giris.setText(komut)
                    giris.setSelection(komut.length)
                    giris.requestFocus()
                    getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(giris.windowToken, 0)
                }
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
