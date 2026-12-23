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
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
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
    val mod: Mod,
    val ag: AgVakasi?,
    val dosya: DosyaAkisi?,
    profilAc: () -> Unit,
    private val basla: (Mod) -> Unit
) : ScrollView(context) {
    private val kalin = Typeface.create("sans-serif-black", Typeface.NORMAL)
    private val efekt = MasaEfektleri(cizimler.simgeler, cizimler.uyku, cizimler.kalp)
    private val boya = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val alan = RectF()
    private val baslangic = SystemClock.uptimeMillis()
    private var kediAni = baslangic - 3000L
    private val bilgi = metin("", 15, NANE)
    private val ad = metin("", 35, KREM)
    private val ihbar = metin("", 16, 0xFFE1E2F2.toInt())
    private val oyku = LinearLayout(context)
    private val gir = context.altinDugme("") { gec() }
    private val masa = FrameLayout(context)
    private val kedi = View(context)
    private var gecis: ValueAnimator? = null
    private var oran = 0f

    private fun dp(n: Int) = context.piksel(n)

    private fun metin(s: String, boy: Int, renk: Int) = context.yazi(s, boy, renk).apply { includeFontPadding = false }

    private fun ihbariGoster() {
        val oyun = kariyer.devam(mod)?.oyun
        if (dosya != null) {
            bilgi.text = if (dosya.kapandi) "04:10  •  DOSYA 01 KAPANDI" else "03:30  •  DOSYA 01"
            ad.text = if (dosya.kapandi) "İlk Nöbet" else "Son İz"
            ihbar.text = if (dosya.kapandi) "Burs tuzağını çözdün. Ece’den son bir mesaj var."
                else "Ece’den yeni kayıtlar geldi. Burs tuzağını kimin kurduğunu bul."
            gir.text = if (dosya.kapandi) "Son sahneyi izle  →" else "Son ipucunu incele  →"
            masa.contentDescription = "${ad.text}. ${gir.text}"
            return
        }
        if (ag != null) {
            val bolum = ag.bolum
            bilgi.text = "${bolum.saat}  •  " + if (bolum == AgBolumu.IKIZ) "ECE  /  KAFE" else "AĞ EKİBİ"
            ad.text = bolum.baslik
            ihbar.text = if (ag.basladi) {
                "Adım ${ag.adim + 1}/3   ·   ${ag.gorev}"
            } else "“${bolum.mesaj}”"
            gir.text = if (ag.basladi) "Devam et  →" else if (bolum == AgBolumu.IKIZ) "Wi-Fi listesini aç  →" else "Haritayı aç  →"
            masa.contentDescription = "${bolum.baslik}. ${gir.text}"
            return
        }
        val saat = if (mod == Mod.GECE) "02:18" else "21:46"
        val tur = mod.tur.uppercase(Locale.forLanguageTag("tr"))
        bilgi.text = "$saat  •  $tur" + if (oyun == null || mod == Mod.GECE) "" else "  #${oyun.vaka.no}"
        ad.text = mod.baslik
        ihbar.text = if (oyun != null) {
            val puan = if (oyun.egitim) "" else "  ·  ${oyun.puan} puan"
            "${oyun.sayi}/3 bulgu$puan\nSırada  ·  ${oyun.ders}"
        } else when (mod) {
            Mod.EGITIM -> "“Geçen dönemki mesajı hatırlıyor musun? Turnuva grubuna yine bir burs formu geldi. Okul mu göndermiş?”"
            Mod.GECE -> "“Saat 02:10’da projemi kaydettim. Sekiz dakika sonra klasörü açtığımda dosyam yoktu.”"
            Mod.BURS -> "Aynı burs mesajı yine kampüste dolaşıyor. Bu kez laboratuvardan gizli bir belge gönderilmiş."
        }
        gir.text = when {
            oyun != null -> "Devam et  →"
            mod == Mod.EGITIM -> "E-postayı aç  →"
            else -> "Masaya geç  →"
        }
        gir.contentDescription = "${mod.baslik}, ${mod.tur}. ${gir.text}"
        masa.contentDescription = "Kulaklıklı bir genç bilgisayar başında. ${gir.contentDescription}"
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
                GECE, 0x00101228, Shader.TileMode.CLAMP)
            golge.shader = LinearGradient(0f, sinir - 176f * k, 0f, sinir + 120f * k,
                intArrayOf(0x00101228, 0xF0101228.toInt(), GECE), floatArrayOf(0f, 0.59f, 1f), Shader.TileMode.CLAMP)
            val ustKedi = (y + 751f * k).toInt() - masa.top
            kedi.layout(0, ustKedi, (258f * k).toInt(), ustKedi + (216f * k).toInt())
        }

        override fun onDraw(c: Canvas) {
            val anima = hasWindowFocus() && isShown && ValueAnimator.areAnimatorsEnabled()
            val simdi = SystemClock.uptimeMillis()
            val t = if (anima) (simdi - baslangic) / 1000f else 5.6f
            c.drawColor(GECE)
            boya.alpha = 255
            c.drawBitmap(cizimler.oda, null, alan, boya)
            c.save()
            c.translate(alan.left, alan.top)
            c.scale(alan.width() / 1122f, alan.height() / 1402f)
            val sevgi = (simdi - kediAni) / 1000f
            efekt.ciz(c, t, mod.ordinal, if (anima) t else 1f,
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
        setBackgroundColor(GECE)
        val satir = Sahne()
        val kenar = dp(22)
        satir.addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(kenar, dp(6), dp(14), 0)
            addView(metin(">_ ", 26, NANE).apply { typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) })
            addView(metin("KARAKUTU", 24, KREM).apply {
                typeface = kalin
                paint.textSkewX = -0.1f
                letterSpacing = 0.07f
                setShadowLayer(dp(4).toFloat(), 0f, 2f, 0xFF090A17.toInt())
            }, genis())
            addView(context.portre(R.drawable.analist, NANE).apply {
                contentDescription = "Profili aç"
                setOnClickListener { profilAc() }
            }, dp(58), dp(58))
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
        val masaBoyu = minOf(ekranEni * 9 / 10, (resources.configuration.screenHeightDp - 370).coerceAtLeast(218))
        satir.addView(masa, LinearLayout.LayoutParams(-1, dp(masaBoyu), 1f))
        oyku.apply {
            orientation = LinearLayout.VERTICAL
            setPadding(kenar, 0, kenar, 0)
            bilgi.typeface = Typeface.MONOSPACE
            bilgi.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ay, 0, 0, 0)
            bilgi.compoundDrawableTintList = ColorStateList.valueOf(NANE)
            bilgi.compoundDrawablePadding = dp(8)
            addView(bilgi)
            ad.typeface = kalin
            ad.accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            ad.setPadding(0, dp(7), 0, dp(8))
            addView(ad)
            ihbar.setLineSpacing(dp(3).toFloat(), 1f)
            addView(ihbar)
        }
        satir.addView(oyku)
        satir.addView(gir, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(kenar, dp(16), kenar, dp(16))
        })
        ihbariGoster()
        addView(satir, context.ortala(600))
    }
}
