package com.merttunay.gece

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

data class Sonuc(val mod: Mod, val no: Int, val puan: Int, val basarili: Boolean)

class Oturum(val oyun: Terminal, var ekran: String, var taslak: String = "", val dns: DnsDurumu = DnsDurumu()) {
    // Reddedilen karar. Terminale yazılmaz, böylece incelenen kayıtlar ekranda kalır.
    var uyari = ""
        private set

    val sonMesaj: String?
        get() = oyun.vaka.mesajlar.firstOrNull { ekran.endsWith("→ $it\n") }

    fun isle(komut: String) {
        val satirlar = oyun.calistir(komut)
        val ilk = satirlar.firstOrNull().orEmpty()
        val duzelt = ilk.startsWith("!") || ilk.startsWith("Eşleşme yok") || ilk.startsWith("Kullanım")
        taslak = if (!kararMi(komut) && duzelt) komut.take(240) else ""
        val ret = kararMi(komut) && ilk.startsWith("!") && !oyun.bitti
        uyari = if (ret) satirlar.joinToString("\n").removePrefix("! ") else ""
        if (ret) return
        if (komut == "clear") {
            ekran = ""
            return
        }
        val deger = komut.substringAfter(" ", "")
        val islem = when (komut.substringBefore(" ").lowercase()) {
            "bulgu" -> "Bulgu seç: $deger"
            "izole" -> "Cihazı izole et: $deger"
            "kapat" -> "Oturumu kapat: $deger"
            "rapor" -> "Rapor"
            "ipucu" -> "İpucu"
            "gorev" -> "Görev"
            "help", "yardim" -> "Yardım"
            else -> null
        }
        val istem = if (islem != null) "\n[Oyun] $islem\n" else "\n\$ $komut\n"
        ekran += istem + satirlar.joinToString("\n", postfix = "\n")
        if (ekran.length > 20000) ekran = ekran.takeLast(15000).substringAfter('\n')
    }
}

enum class NobetBolumu(val baslik: String) {
    BURS(Mod.EGITIM.baslik),
    IKIZ(AgBolumu.IKIZ.baslik),
    ARACI(AgBolumu.ARACI.baslik),
    GECE(Mod.GECE.baslik),
    SON_IZ("Son İz")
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
    var geceTamam = false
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

    fun siradaki(tamamlananAglar: Set<AgBolumu>) = when {
        !egitimTamam -> NobetBolumu.BURS
        AgBolumu.IKIZ !in tamamlananAglar -> NobetBolumu.IKIZ
        AgBolumu.ARACI !in tamamlananAglar -> NobetBolumu.ARACI
        !geceTamam -> NobetBolumu.GECE
        else -> NobetBolumu.SON_IZ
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
            if (mod == Mod.GECE) geceTamam = true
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
        .put("geceTamam", geceTamam)
        .put("cozulen", cozulen)
        .put("devredilen", devredilen)
        .put("toplam", toplamPuan)
        .put("rekor", rekor)
        .put("oturumlar", JSONArray(acik.values.map { it.oyun.kayit().put("ekran", it.ekran).put("taslak", it.taslak).put("dns", it.dns.kayit()) }))
        .put("sonuclar", JSONArray(sonuclar.map {
            JSONObject().put("mod", it.mod.komut).put("no", it.no)
                .put("puan", it.puan).put("basarili", it.basarili)
        })).toString()

    companion object {
        // 0.19.1 ve öncesinde Gece Oturumu'nun öğrencisi Ece olabiliyordu. Yarım kalan vakada yerini Deniz alır.
        private fun eceyiDegistir(kayit: JSONObject): JSONObject {
            if (kayit.getString("mod") != Mod.GECE.komut) return kayit
            // Yeni ihbardaki "Ece'yle" takım arkadaşı olan Ece, ona dokunulmaz.
            fun cevir(s: String) = s.replace(Regex("\\bece\\b"), "deniz").replace(Regex("\\bEce\\b(?!')"), "Deniz")
            val gecmis = kayit.getJSONArray("gecmis")
            return kayit.put("ekran", cevir(kayit.getString("ekran"))).put("taslak", cevir(kayit.optString("taslak")))
                .put("gecmis", JSONArray((0 until gecmis.length()).map { cevir(gecmis.getString(it)) }))
        }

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
                    val kayit = eceyiDegistir(oturumlar.getJSONObject(it))
                    val oyun = Terminal.yukle(kayit)
                    acik[oyun.vaka.mod] = Oturum(oyun, kayit.getString("ekran"), kayit.optString("taslak").take(240),
                        DnsDurumu.yukle(kayit.optJSONObject("dns")))
                }
                val liste = veri.getJSONArray("sonuclar")
                repeat(liste.length()) {
                    val s = liste.getJSONObject(it)
                    val mod = Mod.entries.first { m -> m.komut == s.getString("mod") }
                    sonuclar.add(Sonuc(mod, s.getInt("no"), s.getInt("puan"), s.getBoolean("basarili")))
                }
                geceTamam = veri.optBoolean("geceTamam", sonuclar.any { it.mod == Mod.GECE && it.basarili })
            }
        }
    }
}
