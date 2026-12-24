package com.merttunay.gece

import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

const val GECE = 0xFF101228.toInt()
const val KREM = 0xFFFFF5DF.toInt()
const val NANE = 0xFF71EFDB.toInt()
const val SARI = 0xFFFFC363.toInt()
const val SOLUK = 0xFFC0C9E5.toInt()
const val PANEL = 0xFF1D2240.toInt()
const val KENAR = 0xFF464F79.toInt()
const val KIRMIZI = 0xFFFF7B86.toInt()
const val KONSOL = 0xFF090D20.toInt()
const val TERMINAL_SOLUK = 0xFF98B0D0.toInt()
const val TERMINAL_MAVI = 0xFF6DAAFF.toInt()

val KALIN_YAZI: Typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)

fun Context.dp(n: Int) = (n * resources.displayMetrics.density).toInt()
fun View.dp(n: Int) = context.dp(n)

fun Context.sutun() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
fun Context.satir() = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
fun genis(agirlik: Float = 1f) = LinearLayout.LayoutParams(0, -2, agirlik)

// Geniş ekranda içeriği ortalar, telefonda tüm eni kullanır.
fun Context.ortala(enFazla: Int = 580) = FrameLayout.LayoutParams(
    if (resources.configuration.screenWidthDp > enFazla) dp(enFazla) else -1, -2, Gravity.CENTER_HORIZONTAL)

fun Context.yazi(metin: String, boy: Int = 16, renk: Int = KREM, kalin: Boolean = false) = TextView(this).apply {
    text = metin
    textSize = boy.toFloat()
    setTextColor(renk)
    if (kalin) typeface = Typeface.DEFAULT_BOLD
}

fun Context.terminalYazisi(metin: String, boy: Int, renk: Int) =
    yazi(metin, boy, renk).apply { typeface = Typeface.MONOSPACE }

fun Context.terminalTusu(ad: String, renk: Int, islem: () -> Unit) = terminalYazisi(ad, 13, renk).apply {
    setPadding(dp(12), 0, dp(12), 0)
    minHeight = dp(46)
    gravity = Gravity.CENTER
    setOnClickListener { islem() }
}

fun View.klavyeyiKapat() {
    windowToken?.let { context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(it, 0) }
}

fun Context.kutu(dolgu: Int, kenar: Int = dolgu, kose: Int = 14) = GradientDrawable().apply {
    cornerRadius = dp(kose).toFloat()
    setColor(dolgu)
    setStroke(dp(1), kenar)
}

// Metni saran çerçeveli kutu: zemin, kenar çizgisi ve iç boşluk.
fun View.panel(yatay: Int, dikey: Int, kenar: Int = KENAR) {
    background = context.kutu(PANEL, kenar)
    setPadding(dp(yatay), dp(dikey), dp(yatay), dp(dikey))
}

fun Context.panelTusu(ad: String, renk: Int, islem: () -> Unit) = Button(this).apply {
    text = ad
    isAllCaps = false
    textSize = 15f
    typeface = Typeface.DEFAULT_BOLD
    minHeight = dp(49)
    setTextColor(renk)
    panel(8, 6)
    setOnClickListener { islem() }
}

fun Context.bilgiPenceresi(baslik: String, metin: String) {
    AlertDialog.Builder(this).setTitle(baslik).setMessage(metin).setPositiveButton("Devam et", null).show()
}

// Üstteki adım çubuğu: her adım için bir parça.
fun LinearLayout.adimCubugu(adet: Int, boy: Int, renk: (Int) -> Int) {
    removeAllViews()
    repeat(adet) { i ->
        addView(View(context).apply { background = context.kutu(renk(i), renk(i), 6) },
            LinearLayout.LayoutParams(0, dp(boy), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
    }
}

fun Context.portre(resim: Int, renk: Int) = FrameLayout(this).apply {
    val pay = dp(2)
    setPadding(pay, pay, pay, pay)
    background = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(renk)
    }
    addView(ImageView(context).apply {
        setImageResource(resim)
        scaleType = ImageView.ScaleType.CENTER_CROP
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(GECE)
        }
        clipToOutline = true
    })
}

fun Context.altinDugme(ad: String, islem: () -> Unit) = Button(this).apply {
    isAllCaps = false
    text = ad
    textSize = 22f
    gravity = Gravity.CENTER
    typeface = KALIN_YAZI
    setTextColor(GECE)
    setPadding(0, 0, 0, dp(5))
    minimumHeight = dp(66)
    stateListAnimator = null
    val taban = kutu(0xFFC26921.toInt(), 0xFFC26921.toInt())
    val yuz = kutu(0xFFFFBF53.toInt(), 0xFFFFDB88.toInt())
    val katman = LayerDrawable(arrayOf(taban, yuz)).apply {
        setLayerInset(1, 0, 0, 0, dp(5))
    }
    background = RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), katman, null)
    setOnClickListener { islem() }
}

fun Context.kilitliHikaye() = satir().apply {
    background = kutu(0xFF292A31.toInt(), 0xFF4B4C55.toInt())
    setPadding(dp(15), dp(12), dp(15), dp(12))
    contentDescription = "İkinci hikâye, Çifte Çekim. Kilitli. Çok yakında."
    addView(ImageView(context).apply { setImageResource(R.drawable.kapali_dosya) })
    addView(sutun().apply {
        setPadding(dp(14), 0, dp(6), 0)
        addView(yazi("HİKÂYE 02", 12, 0xFFB5B6C0.toInt()).apply { typeface = Typeface.MONOSPACE })
        addView(yazi("Çifte Çekim", 18, 0xFFD0D1D6.toInt(), true))
    }, genis())
    addView(yazi("Çok yakında", 13, 0xFFE1E1E6.toInt(), true).apply {
        gravity = Gravity.CENTER
        background = kutu(0xFF3B3C44.toInt(), 0xFF53545D.toInt(), 10)
        setPadding(dp(9), dp(6), dp(9), dp(6))
    }, genis(0.76f))
}
