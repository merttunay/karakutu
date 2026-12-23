package com.merttunay.gece

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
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

fun Context.piksel(n: Int) = (n * resources.displayMetrics.density).toInt()

fun Context.sutun() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
fun Context.satir() = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
fun genis(agirlik: Float = 1f) = LinearLayout.LayoutParams(0, -2, agirlik)

// Geniş ekranda içeriği ortalar, telefonda tüm eni kullanır.
fun Context.ortala(enFazla: Int = 580) = FrameLayout.LayoutParams(
    if (resources.configuration.screenWidthDp > enFazla) piksel(enFazla) else -1, -2, Gravity.CENTER_HORIZONTAL)

fun Context.yazi(metin: String, boy: Int = 16, renk: Int = KREM, kalin: Boolean = false) = TextView(this).apply {
    text = metin
    textSize = boy.toFloat()
    setTextColor(renk)
    if (kalin) typeface = Typeface.DEFAULT_BOLD
}

fun Context.kutu(dolgu: Int, kenar: Int = dolgu, kose: Int = 14) = GradientDrawable().apply {
    cornerRadius = piksel(kose).toFloat()
    setColor(dolgu)
    setStroke(piksel(1), kenar)
}

fun Context.portre(resim: Int, renk: Int) = FrameLayout(this).apply {
    val pay = piksel(2)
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
    typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
    setTextColor(GECE)
    setPadding(0, 0, 0, piksel(5))
    minimumHeight = piksel(66)
    stateListAnimator = null
    val taban = kutu(0xFFC26921.toInt(), 0xFFC26921.toInt())
    val yuz = kutu(0xFFFFBF53.toInt(), 0xFFFFDB88.toInt())
    val katman = LayerDrawable(arrayOf(taban, yuz)).apply {
        setLayerInset(1, 0, 0, 0, piksel(5))
    }
    background = RippleDrawable(ColorStateList.valueOf(0x44FFFFFF), katman, null)
    setOnClickListener { islem() }
}

fun Context.kilitliHikaye() = satir().apply {
    background = kutu(0xFF292A31.toInt(), 0xFF4B4C55.toInt())
    setPadding(piksel(15), piksel(12), piksel(15), piksel(12))
    contentDescription = "İkinci hikâye, Çifte Çekim. Kilitli. Çok yakında."
    addView(ImageView(context).apply { setImageResource(R.drawable.kapali_dosya) })
    addView(sutun().apply {
        setPadding(piksel(14), 0, piksel(6), 0)
        addView(yazi("HİKÂYE 02", 12, 0xFFB5B6C0.toInt()).apply { typeface = Typeface.MONOSPACE })
        addView(yazi("Çifte Çekim", 18, 0xFFD0D1D6.toInt(), true))
    }, genis())
    addView(yazi("Çok yakında", 13, 0xFFE1E1E6.toInt(), true).apply {
        gravity = Gravity.CENTER
        background = kutu(0xFF3B3C44.toInt(), 0xFF53545D.toInt(), 10)
        setPadding(piksel(9), piksel(6), piksel(9), piksel(6))
    }, genis(0.76f))
}
