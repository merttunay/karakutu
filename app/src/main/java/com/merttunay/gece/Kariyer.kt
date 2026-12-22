package com.merttunay.gece

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

data class Sonuc(val mod: Mod, val no: Int, val puan: Int, val basarili: Boolean)

class Oturum(val oyun: Terminal, var ekran: String) {
    val sonMesaj: String?
        get() = oyun.vaka.mesajlar.firstOrNull { ekran.endsWith("→ $it\n") }

    fun isle(komut: String) {
        val satirlar = oyun.calistir(komut)
        if (komut == "clear") {
            ekran = ""
            return
        }
        val istem = "\n┌──(analist@kali)─[~/vaka-${oyun.vaka.no}]\n└─$ $komut\n"
        ekran += istem + satirlar.joinToString("\n", postfix = "\n")
        if (ekran.length > 20000) ekran = ekran.takeLast(15000).substringAfter('\n')
    }
}

class Kariyer {
    private val acik = linkedMapOf<Mod, Oturum>()
    private val sonuclar = mutableListOf<Sonuc>()
    val gecmis: List<Sonuc> get() = sonuclar
    val sonMod get() = acik.keys.lastOrNull()
    var ad = "Analist"
        private set
    var egitimTamam = false
        private set
    var cozulen = 0
        private set
    var devredilen = 0
        private set
    var toplamPuan = 0L
        private set
    var rekor = 0
        private set
    val basari get() = if (cozulen + devredilen == 0) null else
        (100.0 * cozulen / (cozulen + devredilen)).roundToInt()

    fun adDegistir(yeni: String) {
        val temiz = yeni.trim()
        require(temiz.length in 1..18 && temiz.none { it.isISOControl() })
        ad = temiz
    }

    fun devam(mod: Mod) = acik[mod]

    fun baslat(mod: Mod, bastan: Boolean = false): Oturum {
        val onceki = acik.remove(mod)
        val oturum = if (!bastan && onceki != null) onceki else {
            val oyun = Terminal(Vaka(mod))
            Oturum(oyun, oyun.acilis().joinToString("\n", postfix = "\n")).apply { isle("ls") }
        }
        acik[mod] = oturum
        return oturum
    }

    fun calistir(oturum: Oturum, komut: String) {
        val oyun = oturum.oyun
        val mod = oyun.vaka.mod
        if (acik[mod] !== oturum || komut.isBlank()) return
        oturum.isle(komut.trim())
        if (!oyun.bitti) return
        acik.remove(mod)
        if (oyun.egitim) {
            egitimTamam = true
            return
        }
        if (oyun.kayip) {
            devredilen++
        } else {
            cozulen++
            toplamPuan += oyun.puan
            rekor = maxOf(rekor, oyun.puan)
        }
        sonuclar.add(0, Sonuc(mod, oyun.vaka.no, if (oyun.kayip) 0 else oyun.puan, !oyun.kayip))
        if (sonuclar.size > 5) sonuclar.removeAt(5)
    }

    fun kayit(): String = JSONObject()
        .put("ad", ad)
        .put("egitim", egitimTamam)
        .put("cozulen", cozulen)
        .put("devredilen", devredilen)
        .put("toplam", toplamPuan)
        .put("rekor", rekor)
        .put("oturumlar", JSONArray(acik.values.map { it.oyun.kayit().put("ekran", it.ekran) }))
        .put("sonuclar", JSONArray(sonuclar.map {
            JSONObject().put("mod", it.mod.komut).put("no", it.no)
                .put("puan", it.puan).put("basarili", it.basarili)
        })).toString()

    companion object {
        fun yukle(metin: String): Kariyer {
            val veri = JSONObject(metin)
            return Kariyer().apply {
                adDegistir(veri.getString("ad"))
                egitimTamam = veri.getBoolean("egitim")
                cozulen = veri.getInt("cozulen")
                devredilen = veri.getInt("devredilen")
                toplamPuan = veri.getLong("toplam")
                rekor = veri.getInt("rekor")
                val oturumlar = veri.getJSONArray("oturumlar")
                repeat(oturumlar.length()) {
                    val kayit = oturumlar.getJSONObject(it)
                    val oyun = Terminal.yukle(kayit)
                    acik[oyun.vaka.mod] = Oturum(oyun, kayit.getString("ekran"))
                }
                val liste = veri.getJSONArray("sonuclar")
                repeat(liste.length()) {
                    val s = liste.getJSONObject(it)
                    val mod = Mod.entries.first { m -> m.komut == s.getString("mod") }
                    sonuclar.add(Sonuc(mod, s.getInt("no"), s.getInt("puan"), s.getBoolean("basarili")))
                }
            }
        }
    }
}
