package com.merttunay.gece

import android.animation.ValueAnimator
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MasaCizimleri(private val kaynak: Resources) {
    private fun oku(id: Int) = requireNotNull(BitmapFactory.decodeResource(kaynak, id))
    val oda = oku(R.drawable.masa)
    val simgeler = Mod.entries.map {
        oku(when (it) {
            Mod.EGITIM -> R.drawable.sahne_posta
            Mod.GECE -> R.drawable.sahne_kayip
            Mod.BURS -> R.drawable.sahne_kilit
        })
    }
    val uyku = oku(R.drawable.sahne_uyku)
    val kalp = oku(R.drawable.sahne_kalp)
}

class Masa(
    context: Context,
    private val cizimler: MasaCizimleri,
    private val kariyer: Kariyer,
    ilk: Mod,
    private val menu: () -> Unit,
    private val basla: (Mod) -> Unit
) : ScrollView(context) {
    var mod = ilk
        private set
    private val zemin = 0xFF101228.toInt()
    private val beyaz = 0xFFFFF5DF.toInt()
    private val nane = 0xFF71EFDB.toInt()
    private val altin = 0xFFFFBE52.toInt()
    private val kalin = Typeface.create("sans-serif-black", Typeface.NORMAL)
    private val efekt = MasaEfektleri(cizimler.simgeler, cizimler.uyku, cizimler.kalp)
    private val boya = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val alan = RectF()
    private val baslangic = SystemClock.uptimeMillis()
    private var secimAni = baslangic
    private var kediAni = baslangic - 3000L
    private val bilgi = metin("", 12, nane)
    private val ad = metin("", 34, beyaz)
    private val ihbar = metin("", 16, 0xFFE1E2F2.toInt())
    private val oyku = LinearLayout(context)
    private val isaretler = Array(Mod.entries.size) { View(context) }
    private val gir = dugme("", "Masaya geç", true) { gec() }
    private val masa = FrameLayout(context)
    private val kedi = View(context)
    private var gecis: ValueAnimator? = null
    private var oran = 0f

    private fun dp(n: Int) = (resources.displayMetrics.density * n).toInt()
    private fun genis() = LinearLayout.LayoutParams(0, -2, 1f)

    private fun metin(s: String, boy: Int, renk: Int) = TextView(context).apply {
        text = s
        textSize = boy.toFloat()
        setTextColor(renk)
        includeFontPadding = false
    }

    private fun dugme(s: String, aciklama: String, ana: Boolean = false, islem: () -> Unit) =
        Button(context).apply {
            isAllCaps = false
            text = s
            contentDescription = aciklama
            textSize = if (ana) 17f else 26f
            typeface = kalin
            setTextColor(if (ana) zemin else beyaz)
            gravity = Gravity.CENTER
            setPadding(dp(4), 0, dp(4), dp(4))
            minimumWidth = dp(48)
            minimumHeight = dp(50)
            stateListAnimator = null
            val taban = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(if (ana) 0xFFC26921.toInt() else 0xFF080B1B.toInt())
            }
            val yuz = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(if (ana) altin else 0xF1232746.toInt())
                setStroke(dp(1), if (ana) 0xFFFFDB88.toInt() else 0xFF50577D.toInt())
            }
            val katman = LayerDrawable(arrayOf(taban, yuz)).apply {
                setLayerInset(1, 0, 0, 0, dp(4))
            }
            background = RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), katman, null)
            setOnClickListener { if (gecis == null) islem() }
        }

    private fun sec(yeni: Mod) {
        mod = yeni
        secimAni = SystemClock.uptimeMillis()
        val oyun = kariyer.devam(mod)?.oyun
        val saat = if (mod == Mod.GECE) "02:18" else "21:46"
        val tur = mod.tur.uppercase(Locale.forLanguageTag("tr"))
        bilgi.text = "$saat  •  $tur"
        ad.text = mod.baslik
        ihbar.text = if (oyun != null && (oyun.adim > 0 || oyun.sayi > 0)) {
            "Vaka #${oyun.vaka.no}  ·  ${oyun.sayi}/3 bulgu\n${oyun.gorev}"
        } else when (mod) {
            Mod.EGITIM -> "“Burs ofisinden bir e-posta geldi. Bağlantıya tıkladım ama açılan sayfa bizimki değildi.”"
            Mod.GECE -> "“Saat 02:10’da projemi kaydettim. Sekiz dakika sonra klasörü açtığımda dosyam yoktu.”"
            Mod.BURS -> "Aynı burs mesajı yine kampüste dolaşıyor. Bu kez laboratuvardan gizli bir belge gönderilmiş."
        }
        gir.text = if (oyun == null) "Masaya geç  →" else "Devam et  →"
        gir.contentDescription = "${mod.baslik}, ${mod.tur}. ${gir.text}"
        masa.contentDescription = "Kulaklıklı bir genç bilgisayar başında. ${gir.contentDescription}"
        for ((i, nokta) in isaretler.withIndex()) {
            val aktif = mod.ordinal == i
            nokta.background = GradientDrawable().apply {
                setColor(if (aktif) altin else 0xFF464D71.toInt())
                cornerRadius = dp(3).toFloat()
            }
            nokta.layoutParams = LinearLayout.LayoutParams(dp(if (aktif) 21 else 6), dp(5)).apply {
                setMargins(dp(3), 0, dp(3), 0)
            }
        }
    }

    private fun degistir(yon: Int) {
        val liste = Mod.entries
        sec(liste[(mod.ordinal + yon + liste.size) % liste.size])
        if (ValueAnimator.areAnimatorsEnabled()) {
            oyku.alpha = 0.3f
            oyku.translationX = (yon * dp(12)).toFloat()
            oyku.animate().alpha(1f).translationX(0f).setDuration(220).start()
        }
    }

    private fun gec() {
        if (gecis != null) return
        if (!ValueAnimator.areAnimatorsEnabled()) {
            basla(mod)
            return
        }
        val anim = ValueAnimator.ofFloat(0f, 1f)
        gecis = anim
        anim.duration = 470
        anim.addUpdateListener {
            oran = it.animatedValue as Float
            invalidate()
            if (oran >= 1f && isAttachedToWindow) basla(mod)
        }
        anim.start()
    }

    override fun onDetachedFromWindow() {
        gecis?.cancel()
        gecis = null
        super.onDetachedFromWindow()
    }

    override fun dispatchDraw(c: Canvas) {
        super.dispatchDraw(c)
        if (oran <= 0f) return
        val p = 1f - oran
        val k = alan.width() / 1122f
        val x = (width - alan.width()) / 2f
        val y = alan.top - scrollY
        c.save()
        c.translate(0f, scrollY.toFloat())
        boya.shader = null
        boya.color = 0xFF102E34.toInt()
        boya.alpha = (255 * (oran * 4f).coerceAtMost(1f)).toInt()
        val sol = (x + 840f * k) * p
        val ust = (y + 374f * k) * p
        val sag = width * oran + (x + 1068f * k) * p
        val alt = height * oran + (y + 514f * k) * p
        val yaricap = k * 15f * p
        c.rotate(-4f * p, (sol + sag) / 2f, (ust + alt) / 2f)
        c.drawRoundRect(sol, ust, sag, alt, yaricap, yaricap, boya)
        boya.color = 0xFF080D19.toInt()
        boya.alpha = (255 * oran).toInt()
        c.drawRoundRect(sol, ust, sag, alt, yaricap, yaricap, boya)
        c.restore()
    }

    private inner class Sahne : LinearLayout(context) {
        private val golge = Paint()
        private val ust = Paint()
        init {
            orientation = VERTICAL
            setWillNotDraw(false)
        }

        override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
            super.onLayout(changed, l, t, r, b)
            if (width == 0) return
            val sinir = oyku.top.toFloat()
            val k = width / 1122f
            val y = (sinir - k * 1280f).coerceAtLeast(-k * 175f)
            alan.set(0f, y, width.toFloat(), y + 1402f * k)
            val yukari = y.coerceAtLeast(0f)
            ust.shader = LinearGradient(0f, yukari, 0f, maxOf(masa.top * 1.4f, yukari + 212f * k),
                zemin, 0x00101228, Shader.TileMode.CLAMP)
            golge.shader = LinearGradient(0f, sinir - 176f * k, 0f, sinir + 120f * k,
                intArrayOf(0x00101228, 0xF0101228.toInt(), zemin), floatArrayOf(0f, 0.59f, 1f), Shader.TileMode.CLAMP)
            val ustKedi = (y + 751f * k).toInt() - masa.top
            kedi.layout(0, ustKedi, (258f * k).toInt(), ustKedi + (216f * k).toInt())
        }

        override fun onDraw(c: Canvas) {
            val anima = hasWindowFocus() && isShown && ValueAnimator.areAnimatorsEnabled()
            val simdi = SystemClock.uptimeMillis()
            val t = if (anima) (simdi - baslangic) / 1000f else 5.6f
            c.drawColor(zemin)
            boya.alpha = 255
            c.drawBitmap(cizimler.oda, null, alan, boya)
            c.save()
            c.translate(alan.left, alan.top)
            c.scale(alan.width() / 1122f, alan.height() / 1402f)
            val sevgi = (simdi - kediAni) / 1000f
            efekt.ciz(c, t, mod.ordinal, if (anima) (simdi - secimAni) / 1000f else 1f,
                if (anima || sevgi >= 1.8f) sevgi else 0.8f)
            c.restore()
            c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), ust)
            c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), golge)
            if (anima) postInvalidateDelayed(33) else if (sevgi < 1.8f) postInvalidateDelayed(1800L - (simdi - kediAni))
        }

        override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
            super.onWindowFocusChanged(hasWindowFocus)
            invalidate()
        }
    }

    init {
        isFillViewport = true
        isVerticalScrollBarEnabled = false
        setBackgroundColor(zemin)
        val satir = Sahne()
        val kenar = dp(22)
        satir.addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(kenar, dp(10), kenar, 0)
            addView(metin(">_ ", 21, nane).apply { typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) })
            addView(metin("KARAKUTU", 19, beyaz).apply {
                typeface = kalin
                paint.textSkewX = -0.1f
                letterSpacing = 0.07f
                setShadowLayer(dp(4).toFloat(), 0f, 2f, 0xFF090A17.toInt())
            }, genis())
            addView(dugme("Menü", "Profil ve vakalar", islem = menu).apply {
                textSize = 14f
                setPadding(dp(14), 0, dp(14), dp(4))
            })
        })
        masa.setOnClickListener { gec() }
        masa.addView(kedi.apply {
            contentDescription = "Uyuyan kediyi sev"
            setOnClickListener {
                kediAni = SystemClock.uptimeMillis()
                satir.invalidate()
            }
        })
        val ekranEni = resources.configuration.screenWidthDp.coerceAtMost(600)
        val masaBoyu = maxOf(254, ekranEni * 9 / 10)
        satir.addView(masa, LinearLayout.LayoutParams(-1, dp(masaBoyu), 1f))
        oyku.apply {
            orientation = LinearLayout.VERTICAL
            setPadding(kenar, 0, kenar, 0)
            bilgi.typeface = Typeface.MONOSPACE
            bilgi.letterSpacing = 0.06f
            addView(bilgi)
            ad.typeface = kalin
            ad.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            ad.setPadding(0, dp(7), 0, dp(8))
            addView(ad)
            ihbar.setLineSpacing(dp(3).toFloat(), 1f)
            ihbar.minLines = 3
            addView(ihbar)
        }
        satir.addView(oyku)
        satir.addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(kenar, dp(18), kenar, 0)
            addView(dugme("‹", "Önceki vaka") { degistir(-1) }, dp(52), dp(56))
            addView(gir, LinearLayout.LayoutParams(0, dp(56), 1f).apply { setMargins(dp(10), 0, dp(10), 0) })
            addView(dugme("›", "Sonraki vaka") { degistir(1) }, dp(52), dp(56))
        })
        satir.addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(17), 0, dp(19))
            isaretler.forEach { addView(it) }
        })
        sec(ilk)
        val en = if (resources.configuration.screenWidthDp > 600) dp(600) else -1
        addView(satir, FrameLayout.LayoutParams(en, -2, Gravity.CENTER_HORIZONTAL))
    }
}
