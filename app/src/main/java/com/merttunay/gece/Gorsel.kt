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

fun Context.piksel(n: Int) = (n * resources.displayMetrics.density).toInt()

fun Context.kutu(dolgu: Int, kenar: Int, kose: Int = 14) = GradientDrawable().apply {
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
            setColor(0xFF101228.toInt())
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
    setTextColor(0xFF101228.toInt())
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
