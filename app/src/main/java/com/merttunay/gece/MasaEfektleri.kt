package com.merttunay.gece

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

class MasaEfektleri(
    private val simgeler: List<Bitmap>,
    private val uyku: Bitmap,
    private val kalp: Bitmap
) {
    private val boya = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val cizgi = Path()
    private val isik = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(0f, 0f, 1f, 0xFFFFFFFF.toInt(), 0x00FFFFFF, Shader.TileMode.CLAMP)
    }
    private val kura = Random(19)
    private val yesil = 0xFFA5FFE2.toInt()
    private val turkuaz = 0xFF54DECC.toInt()
    private val sari = 0xFFFFCD76.toInt()
    private val soluk = 0xFF7DAEB3.toInt()
    private val satirlar = listOf(
        intArrayOf(5, 4, 11, 6),
        intArrayOf(7, 9, 4, 10, 5),
        intArrayOf(4, 6, 9),
        intArrayOf(6, 11, 5, 8),
        intArrayOf(3, 7, 5, 4)
    ).map { satir -> satir.map { glifler(it) } }
    private val renkler = listOf(
        intArrayOf(yesil, soluk, sari, yesil),
        intArrayOf(soluk, turkuaz, soluk, yesil, turkuaz),
        intArrayOf(sari, yesil, soluk),
        intArrayOf(turkuaz, soluk, sari, yesil),
        intArrayOf(yesil, sari, turkuaz, yesil)
    )

    private class Parca(val genislik: Float, val izler: FloatArray)
    private class Damla(val x: Float, val baslangic: Float, val sure: Float, val boy: Float)
    private val damlalar = List(64) {
        val x = if (it % 2 == 0) kura.nextInt(12, 106) else kura.nextInt(145, 298)
        Damla(x.toFloat(), kura.nextFloat(), 1.8f + kura.nextFloat() * 3f, 1f + kura.nextFloat() * 1.2f)
    }

    private fun glifler(adet: Int): Parca {
        val iz = mutableListOf<Float>()
        repeat(adet) { i ->
            val x = i * 10f
            val y = kura.nextInt(0, 5).toFloat()
            val w = kura.nextInt(4, 8).toFloat()
            val h = 13f - y
            val v = h * 0.5f
            val noktalar = floatArrayOf(
                0f,0f,w,0f, 0f,0f,0f,v, w,0f,w,v, 0f,v,w,v,
                0f,v,0f,h, w,v,w,h, 0f,h,w,h, 0f,h,w,0f
            )
            val maske = kura.nextInt(1, 175)
            for (j in 0..7) {
                if (maske and (1 shl j) == 0) continue
                val k = j * 4
                iz.addAll(listOf(x + noktalar[k], y + noktalar[k + 1], x + noktalar[k + 2], y + noktalar[k + 3]))
            }
        }
        return Parca(adet * 10f, iz.toFloatArray())
    }

    private fun dalga(t: Float) = sin(t.toDouble()).toFloat()

    private fun pus(c: Canvas, x: Float, y: Float, en: Float, boy: Float, alfa: Int) {
        c.save()
        c.translate(x, y)
        c.scale(en, boy)
        isik.alpha = alfa
        c.drawCircle(0f, 0f, 1f, isik)
        c.restore()
    }

    private fun oda(c: Canvas, t: Float) {
        for (d in damlalar) {
            val f = (t / d.sure + d.baslangic) % 1f
            val x = d.x - 9f * f + 1.1f * dalga(8f * f + d.x)
            val bas = 85f + (d.x - 107f) * (d.x - 107f) * .0046f
            val alt = if (d.x < 175f) 447f else 580f
            val y = bas + (alt - bas) * (0.5f * f + 0.5f * f * f)
            if (y in 204f..254f || y in 381f..415f) continue
            val alfa = (dalga(f * PI.toFloat()) * 200).toInt()
            boya.color = 0xFFACDDF6.toInt()
            boya.alpha = alfa / 2
            boya.strokeWidth = d.boy
            c.drawLine(x, y, x + 2f, y - 18f * d.boy * f, boya)
            boya.alpha = alfa
            c.drawCircle(x, y, d.boy, boya)
        }

        for (i in 0..35) {
            val f = (i / 36f + t / 3.2f) % 1f
            val x = 1061f + (5f + f * 12f) * dalga(9f * f - t * 1.7f) + 5f * dalga(18f * f - t * 2f)
            pus(c, x, 596f - 92f * f, 7f + 12f * f, 12f, (18 * dalga(f * 3.14f)).toInt())
        }
        val parilti = dalga(t * 2.1f)
        pus(c, 744f, 349f, 115f, 92f, (49 + 14 * parilti).toInt())
        pus(c, 490f, 431f, 25f, 27f, (42 + 32 * parilti).toInt())
        pus(c, 950f, 434f, 206f, 159f, (25 + 9 * parilti).toInt())
    }

    private fun karakter(c: Canvas, t: Float) {
        val an = t % 9.7f
        val goz = ((.118f - minOf(abs(an - 2.2f), abs(an - 6.55f), abs(an - 6.88f))) / .076f).coerceIn(0f, 1f)
        if (goz > 0f) {
            val kapak = 417f + 11f * goz
            cizgi.rewind()
            cizgi.moveTo(562f, 422f)
            cizgi.quadTo(573f, 412f, 591f, 417f)
            cizgi.lineTo(589f, kapak)
            cizgi.quadTo(579f, kapak + 9f * goz, 562f, 422f)
            boya.color = 0xFFDF7633.toInt()
            c.drawPath(cizgi, boya)
            cizgi.rewind()
            cizgi.moveTo(563f, 422f)
            cizgi.quadTo(579f, kapak + 10f * goz, 590f, kapak)
            cizgi.quadTo(580f, kapak + 6f * goz - 3f, 563f, 422f)
            boya.color = 0xFF1F111A.toInt()
            c.drawPath(cizgi, boya)
        }
        val yaz = t % 7f
        if (yaz in 0.25f..2.7f || yaz in 3.3f..5.2f) {
            val tus = (yaz * 6f).toInt()
            val bas = dalga((yaz * 6f - tus) * PI.toFloat())
            val x = if (tus % 2 == 0) 855f else 843f
            val y = if (tus % 2 == 0) 629f else 635f
            pus(c, x + 3f, y + 4f, 24f, 7f, (109 * bas).toInt())
            c.save()
            c.translate(x, y)
            cizgi.rewind()
            cizgi.moveTo(-13f, -8f)
            cizgi.quadTo(-7f, 1f + 4f * bas, 0f, 1f + 4f * bas)
            cizgi.quadTo(4f, -1f + 4f * bas, -4f, -9f)
            boya.color = 0xFF100F22.toInt()
            c.drawPath(cizgi, boya)
            c.translate(-1.5f, -2.1f)
            boya.color = 0xFFF29048.toInt()
            c.drawPath(cizgi, boya)
            c.restore()
        }
    }

    private fun simge(c: Canvas, resim: Bitmap, x: Float, y: Float, en: Float, alfa: Int = 255) {
        c.save()
        c.translate(x - en / 2f, y - en / 2f)
        c.scale(en / resim.width, en / resim.height)
        boya.alpha = alfa.coerceIn(0, 255)
        c.drawBitmap(resim, 0f, 0f, boya)
        c.restore()
    }

    private fun bildirim(c: Canvas, t: Float, mod: Int, sure: Float) {
        val f = (sure / .38f).coerceIn(0f, 1f)
        val k = 0.62f + 0.38f * f + 0.27f * dalga(PI.toFloat() * f)
        c.save()
        c.translate(365f, 281f + 6f * dalga(2.4f * t))
        c.scale(k, k)
        c.rotate(-6f + 1.5f * dalga(t * 1.8f))
        boya.color = 0xFF0B0C21.toInt()
        c.drawCircle(59f, 72f, 11f, boya)
        c.drawCircle(38f, 51f, 17f, boya)
        c.drawRoundRect(-68f, -56f, 68f, 61f, 38f, 38f, boya)
        boya.color = 0xFFFFF4DC.toInt()
        c.drawCircle(59f, 71f, 7f, boya)
        c.drawCircle(38f, 51f, 12f, boya)
        c.drawRoundRect(-63f, -51f, 63f, 53f, 34f, 34f, boya)
        simge(c, simgeler[mod], 0f, 0f, 74f)
        boya.color = 0xFF19122B.toInt()
        c.drawCircle(52f, -42f, 18f, boya)
        boya.color = 0xFFFF594B.toInt()
        c.drawCircle(52f, -42f, 14f, boya)
        boya.color = 0xFFFFF8DE.toInt()
        c.drawCircle(48f, -46f, 4f, boya)
        c.restore()
    }

    private fun kedi(c: Canvas, t: Float, sevgi: Float) {
        if (sevgi < 1.8f) {
            for (i in 0..2) {
                val f = (sevgi - .28f * i) / 1.24f
                if (f <= 0f || f >= 1f) continue
                val x = 172f + (i - 1) * 37f + 11f * dalga(f * 6f + i)
                simge(c, kalp, x, 830f - 147f * f, 43f + 9f * dalga(f * 4f), (410f * dalga(f * PI.toFloat())).toInt())
            }
        } else {
            val f = (t / 3.2f) % 1f
            simge(c, uyku, 221f + f * 22f, 817f - 77f * f, 61f + 19f * f, (375f * dalga(f * PI.toFloat())).toInt())
        }
    }

    fun ciz(c: Canvas, t: Float, mod: Int, sure: Float, sevgi: Float) {
        oda(c, t)
        karakter(c, t)
        bildirim(c, t, mod, sure)
        kedi(c, t, sevgi)
        komut(c, t)
    }

    private fun komut(c: Canvas, t: Float) {
        c.save()
        c.translate(955f + 3f * dalga(t * 1.37f), 443f + 3.7f * dalga(t * 1.85f))
        c.rotate(-4.2f + 0.85f * dalga(t * 1.41f))
        c.skew(-.15f, 0f)
        c.scale(.405f, .56f)
        c.translate(-280f, -123f)
        boya.color = 0x66000308
        c.drawRoundRect(-6f, 3f, 566f, 257f, 12f, 12f, boya)
        boya.color = 0xFF50D5C4.toInt()
        c.drawRoundRect(0f, 0f, 560f, 246f, 9f, 9f, boya)
        boya.color = 0xFF08162B.toInt()
        c.drawRoundRect(2f, 2f, 558f, 244f, 8f, 8f, boya)
        boya.color = 0xFF1A4357.toInt()
        c.drawRoundRect(2f, 2f, 558f, 34f, 7f, 7f, boya)
        boya.color = sari
        c.drawCircle(20f, 18f, 4.3f, boya)
        boya.color = soluk
        c.drawCircle(37f, 18f, 4.3f, boya)
        boya.color = turkuaz
        c.drawCircle(54f, 18f, 4.3f, boya)
        boya.color = 0xFF43676B.toInt()
        c.drawRoundRect(239f, 16f, 321f, 20f, 2f, 2f, boya)

        val an = t % 7f
        for (i in satirlar.indices) {
            val satir = satirlar[i]
            val y = 56f + 36f * i
            val oran = when (i) {
                3 -> ((an - 0.25f) / 2.45f).coerceIn(0f, 1f)
                4 -> ((an - 3.3f) / 1.9f).coerceIn(0f, 1f)
                else -> 1f
            }
            if (i == 4 && an < 3.3f) continue
            val alfa = if (i < 3) 1f else ((7f - an) / 0.45f).coerceIn(0f, 1f)
            val komut = i == 0 || i == 2 || i == 4
            if (komut) {
                boya.color = turkuaz
                boya.alpha = (255 * alfa).toInt()
                boya.strokeWidth = 3.5f
                c.drawLine(23f, y, 31f, y + 6f, boya)
                c.drawLine(31f, y + 6f, 23f, y + 12f, boya)
            }
            var x = if (komut) 45f else 67f
            var uzunluk = -13f
            for (parca in satir) uzunluk += parca.genislik + 13f
            val son = x + (oran * uzunluk / 10f).toInt() * 10f
            c.save()
            c.clipRect(0f, y - 8f, son, y + 26f)
            for (j in satir.indices) {
                val parca = satir[j]
                if (x >= son) break
                c.save()
                c.translate(x, y)
                boya.color = renkler[i][j]
                boya.strokeWidth = 7f
                boya.alpha = (23 * alfa).toInt()
                c.drawLines(parca.izler, boya)
                boya.strokeWidth = 3.6f
                boya.alpha = (239 * alfa).toInt()
                c.drawLines(parca.izler, boya)
                c.restore()
                x += parca.genislik + 13f
            }
            c.restore()
            if (i == (if (an < 3.3f) 3 else 4)) {
                boya.color = yesil
                boya.alpha = ((166 + 86 * dalga(t * 7f)) * alfa).toInt()
                c.drawRect(son + 5f, y - 2f, son + 15f, y + 15f, boya)
            }
        }
        c.restore()
    }
}
