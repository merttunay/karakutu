package com.merttunay.gece

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

enum class DosyaAdimi { PANO, KAMERA, YAKALANDI }

class DosyaAkisi {
    var adim = DosyaAdimi.PANO
        private set
    private val secimler = mutableSetOf<Int>()
    fun secili(i: Int) = i in secimler
    val kapandi get() = adim == DosyaAdimi.YAKALANDI

    fun isaretle(i: Int) {
        val aralik = when (adim) {
            DosyaAdimi.PANO -> 0..3
            DosyaAdimi.KAMERA -> 0..2
            else -> return
        }
        if (i !in aralik) return
        if (adim == DosyaAdimi.KAMERA) secimler.clear()
        if (!secimler.add(i)) secimler.remove(i)
    }

    private fun ilerle(yeni: DosyaAdimi): String {
        secimler.clear()
        adim = yeni
        return ""
    }

    fun birlestir(): String {
        if (adim != DosyaAdimi.PANO) return "Önce olay panosunu aç."
        if (3 in secimler) return "Silme kaydında bir oturum kodu var. Bu kayıt sana hangi web adresinin kullanıldığını söylüyor mu?"
        if (secimler.size != 3) return "Üç kaydın içinde de aynı web adresini ara."
        return ilerle(DosyaAdimi.KAMERA)
    }

    fun guvenligeBildir(): String {
        if (adim != DosyaAdimi.KAMERA) return "Önce kamera kayıtlarını karşılaştır."
        return when (secimler.singleOrNull()) {
            0 -> "Saat tutuyor, ama cihazın üzerindeki numara farklı. Bildirim gönderilmedi."
            1 -> ilerle(DosyaAdimi.YAKALANDI)
            2 -> "Aynı cihaz, farklı saat. Cihaz açıldığında kim oradaydı? Bildirim gönderilmedi."
            else -> "Önce bir kamera kaydı seç."
        }
    }

    fun kayit() = JSONObject().put("adim", adim.name)
        .put("secimler", JSONArray(secimler)).toString()

    companion object {
        fun yukle(veri: String?): DosyaAkisi {
            if (veri == null) return DosyaAkisi()
            return try {
                val json = JSONObject(veri)
                DosyaAkisi().apply {
                    adim = DosyaAdimi.entries.firstOrNull { it.name == json.optString("adim") } ?: DosyaAdimi.PANO
                    json.optJSONArray("secimler")?.let { liste ->
                        repeat(liste.length()) { isaretle(liste.optInt(it, -1)) }
                    }
                }
            } catch (_: JSONException) { DosyaAkisi() }
        }
    }
}
