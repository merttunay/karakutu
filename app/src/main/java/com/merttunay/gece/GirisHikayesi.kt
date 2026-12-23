package com.merttunay.gece

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Rect
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.widget.*

// Üç sayfalık çizgi roman açılışı. Kareler sırayla kendiliğinden açılır, dokunmak hızlandırır.
@SuppressLint("ViewConstructor")
class GirisHikayesi(context: Context, baslangic: Int, private val tekrar: Boolean, private val bitir: () -> Unit) : ScrollView(context) {
    var sayfa = baslangic.coerceIn(0, SON)
        private set
    private val gizli = ArrayDeque<View>()
    private lateinit var ana: LinearLayout
    private lateinit var dugme: Button
    private val otomatik = Runnable { ac() }

    init {
        isFillViewport = true
        setBackgroundColor(GECE)
        goster()
    }

    fun geri() {
        if (sayfa == 0) return bitir()
        sayfa--
        goster(hepsi = true)
    }

    private fun ilerle() {
        when {
            gizli.isNotEmpty() -> while (gizli.isNotEmpty()) ac()
            sayfa < SON -> {
                sayfa++
                goster()
            }
            else -> bitir()
        }
    }

    // Sıradaki kareyi gösterir ve bir sonrakini zamanlar. Dokunmak beklemeyi kısaltır.
    private fun ac() {
        removeCallbacks(otomatik)
        val siradaki = gizli.removeFirstOrNull() ?: return
        siradaki.visibility = View.VISIBLE
        siradaki.alpha = 0f
        siradaki.translationY = dp(14).toFloat()
        siradaki.animate().alpha(1f).translationY(0f).setDuration(260).start()
        siradaki.requestRectangleOnScreen(Rect(0, 0, siradaki.width, siradaki.height))
        dugmeYaz()
        if (gizli.isNotEmpty()) postDelayed(otomatik, ARALIK)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(otomatik)
        super.onDetachedFromWindow()
    }

    // Animasyonlar kapalıysa veya ekran okuyucu açıksa kareler beklemeden görünür.
    private fun beklemesiz() = !ValueAnimator.areAnimatorsEnabled() ||
        context.getSystemService(AccessibilityManager::class.java).isTouchExplorationEnabled

    private fun dugmeYaz() {
        dugme.text = when {
            sayfa < SON || gizli.isNotEmpty() -> "Devam et"
            tekrar -> "Profile dön"
            else -> "Nöbeti devral"
        }
    }

    private fun goster(hepsi: Boolean = false) {
        removeCallbacks(otomatik)
        gizli.clear()
        ana = context.sutun().apply {
            setPadding(dp(12), 0, dp(12), dp(14))
            setOnClickListener { ac() }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        ust()
        when (sayfa) {
            0 -> mesajSayfasi()
            1 -> karakutuSayfasi()
            else -> nobetSayfasi()
        }
        if (hepsi || beklemesiz()) {
            gizli.forEach { it.visibility = View.VISIBLE }
            gizli.clear()
        }
        dugme = context.altinDugme("") { ilerle() }
        dugmeYaz()
        ana.addView(dugme, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
        removeAllViews()
        addView(ana, context.ortala())
        scrollTo(0, 0)
        ana.alpha = 0.4f
        ana.animate().alpha(1f).setDuration(260).start()
        if (gizli.isNotEmpty()) postDelayed(otomatik, ARALIK)
    }

    private fun ust() {
        ana.addView(context.satir().apply {
            if (sayfa > 0) addView(context.yazi("‹", 26, NANE).apply {
                gravity = Gravity.CENTER
                contentDescription = "Önceki sayfa"
                setOnClickListener { geri() }
            }, dp(48), dp(52))
            addView(context.satir().apply {
                contentDescription = "Sayfa ${sayfa + 1} / ${SON + 1}"
                for (i in 0..SON) addView(View(context).apply {
                    background = context.kutu(if (i == sayfa) NANE else KENAR, kose = 2)
                }, LinearLayout.LayoutParams(dp(24), dp(4)).apply { marginEnd = dp(6) })
            }, genis())
            addView(context.yazi("Girişi atla", 15).apply {
                gravity = Gravity.CENTER
                setPadding(dp(14), 0, dp(8), 0)
                setOnClickListener { bitir() }
            }, -2, dp(52))
        }, -1, -2)
    }

    // --- Sayfalar ---

    private fun mesajSayfasi() {
        sira(232, kare("Geçen dönem, Lab 12. Saat 23:47. Yağmurlu bir gece.",
            Kadraj(R.drawable.lab, 0.524f, 0.485f, 0.85f)) {
            kutucuk("Geçen dönem. Lab 12.")
            kutucuk("23:47", Gravity.BOTTOM or Gravity.END)
        })
        sira(128, kare("Ece’nin hesabından mesaj: Burs listesi açıklanmış! Şu linke bir baksana.",
            Kadraj(R.drawable.lab, 0.41f, 0.477f, 0.4f)) {
            perde = 0x99101228.toInt()
            bildirim(R.drawable.ece, "Ece  ·  şimdi", "Burs listesi açıklanmış! Şu linke bir baksana.")
        })
        sira(176, kare("Ama Ece tam karşında oturuyordu. Ece: Ben sana bir şey göndermedim.",
            Kadraj(R.drawable.kafe, 0.573f, 0.275f, 0.49f)) {
            kutucuk("Ama Ece tam karşında oturuyordu.")
            addView(Balon(context, "Ben sana bir şey göndermedim.", Kuyruk.SAG),
                FrameLayout.LayoutParams(dp((152 * resources.configuration.fontScale.coerceIn(1f, 1.25f)).toInt()), -2, Gravity.BOTTOM).apply { setMargins(dp(12), dp(42), 0, dp(14)) })
        })
        sira(62, kare("O mesajı kim attı?") {
            addView(context.yazi("O mesajı kim attı?", 23).apply {
                typeface = KALIN_YAZI
                gravity = Gravity.CENTER
                setPadding(dp(10), dp(8), dp(10), dp(8))
            }, FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
        })
    }

    private fun karakutuSayfasi() {
        fun konusma(kim: String, resim: Int, soz: String) = kare("$kim: $soz", Kadraj(resim)) {
            addView(Balon(context, soz, Kuyruk.UST),
                FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply { setMargins(dp(9), dp(60), dp(9), dp(9)) })
        }
        sira(200, konusma("Ece", R.drawable.ece, "Hesabıma biri girmiş."),
            konusma("Sen", R.drawable.analist, "Kimden yardım isteyeceğiz?"))
        sira(192, kare("Siz de bir yer kurdunuz: Karakutu. Şüpheli bir şey mi gördün? Yaz.",
            Kadraj(R.drawable.masa, 0.664f, 0.318f, 0.303f)) {
            monitor = listOf(">_KARAKUTU", "Şüpheli bir şey", "mi gördün? Yaz.")
            kutucuk("Biz de bir yer kurduk.")
        })
        sira(216, kare("Mesajlar gelmeye başladı. Deniz: Dosyamı bulamıyorum. Arda: Bu link güvenli mi?",
            zemin = MOR) {
            kutucuk("Mesajlar gelmeye başladı.")
            addView(context.sutun().apply {
                addView(balonSatiri(R.drawable.deniz, "Deniz", "Dosyamı bulamıyorum."),
                    LinearLayout.LayoutParams(-1, -2).apply { marginEnd = dp(26) })
                addView(balonSatiri(R.drawable.arda, "Arda", "Bu link güvenli mi?"),
                    LinearLayout.LayoutParams(-1, -2).apply { marginStart = dp(26); topMargin = dp(10) })
            }, FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_VERTICAL).apply { setMargins(dp(14), dp(42), dp(14), dp(12)) })
        })
    }

    private fun nobetSayfasi() {
        sira(350, kare("Bu gece, yurt odan. Saat 21:30.", Kadraj(R.drawable.masa, 0.5f, 0.478f, 0.89f)) {
            kutucuk("Bu gece. Yurt odan. 21:30")
        })
        sira(100, kare("Ece: $FINAL", zemin = MOR) {
            bildirim(R.drawable.ece, "Ece", FINAL)
        })
        fun adim(ad: String, x: Float, y: Float) = kare(ad, Kadraj(R.drawable.pano, x, y, 0.273f)) {
            kutucuk(ad, Gravity.BOTTOM, -1)
        }
        sira(140, adim("İhbarı oku", 0.277f, 0.239f), adim("Kanıtı bul", 0.318f, 0.522f), adim("Karar ver", 0.333f, 0.755f))
    }

    // --- Yapı taşları ---

    private fun kare(anlatim: String, kadraj: Kadraj? = null, zemin: Int = GECE, icerik: Kare.() -> Unit) =
        Kare(context, kadraj, zemin, anlatim).apply {
            icerik()
            // Ekran okuyucu karenin tamamını tek cümlede okur.
            for (i in 0 until childCount) getChildAt(i).importantForAccessibility =
                View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }

    // Boy hem en küçük yüksekliği hem de boş alandan alınan payı belirler. Büyük yazıda sayfa kayar.
    private fun sira(boy: Int, vararg kareler: Kare) {
        val enAz = dp(boy * 7 / 10)
        val satir: View = kareler.singleOrNull()?.apply { minimumHeight = enAz } ?: LinearLayout(context).apply {
            isBaselineAligned = false
            kareler.forEachIndexed { i, k ->
                k.minimumHeight = enAz
                addView(k, LinearLayout.LayoutParams(0, -1, 1f).apply { if (i > 0) marginStart = dp(10) })
            }
        }
        if (ana.childCount > 1) {
            satir.visibility = View.INVISIBLE
            gizli.add(satir)
        }
        ana.addView(satir, LinearLayout.LayoutParams(-1, -2, boy.toFloat()).apply { bottomMargin = dp(10) })
    }

    private fun Kare.kutucuk(metin: String, yer: Int = Gravity.TOP or Gravity.START, en: Int = -2) {
        addView(context.yazi(metin, 14, GECE, true).apply {
            setBackgroundColor(SARI)
            setPadding(dp(10), dp(6), dp(10), dp(6))
        }, FrameLayout.LayoutParams(en, -2, yer))
    }

    private fun balonSatiri(resim: Int, ad: String, metin: String) = context.satir().apply {
        background = context.kutu(PANEL)
        setPadding(dp(11), dp(9), dp(11), dp(9))
        addView(context.portre(resim, NANE), dp(46), dp(46))
        addView(context.sutun().apply {
            setPadding(dp(11), 0, 0, 0)
            addView(context.yazi(ad, 14, NANE, true))
            addView(context.yazi(metin, 15))
        }, genis())
    }

    private fun Kare.bildirim(resim: Int, ad: String, metin: String) {
        addView(balonSatiri(resim, ad, metin),
            FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_VERTICAL).apply { setMargins(dp(12), dp(10), dp(12), dp(10)) })
    }

    private companion object {
        const val SON = 2
        const val FINAL = "Kampüsün yazılım turnuvasında finaldeyiz. Projeler sabah dokuzda teslim edilecek. Bu gece Karakutu’ya sen bakar mısın?"
        const val ARALIK = 1300L
        const val MOR = 0xFF2A2150.toInt()
    }
}
