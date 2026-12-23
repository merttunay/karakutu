package com.merttunay.gece

import org.json.JSONObject

enum class Asama { PANO, PAYLASIM, KAPI, SON }

class Turnuva {
    var asama = Asama.PANO
        private set
    var ziyaretci = false
    var afisAcik = true
    var kartAcik = true
    var kilitli = false
    var yenilendi = false
        private set

    val kopyaGecer get() = !kilitli && !yenilendi
    val ekipGecer get() = !kilitli
    val ekipKodu get() = if (yenilendi) "MAVİ 24" else ESKI_KOD

    fun incele(kart: Boolean): String {
        if (asama != Asama.PANO) return ""
        if (!ziyaretci) return "Ece yayın ekibinde olduğu için bu kartı görebilir. Maçı izlemeye gelen biri de görebiliyor mu?"
        if (!kart) return "Afişte maçın yeri ve saati var. Kapıda okutulacak bir kod görebiliyor musun? Diğer paylaşıma da bak."
        asama = Asama.PAYLASIM
        return ""
    }

    fun uygula(): String {
        if (asama != Asama.PAYLASIM) return ""
        if (kartAcik) return "İzleyiciler hâlâ geçiş kodunu görebiliyor. Panoda hangi paylaşımı gizlemelisin?"
        if (!afisAcik) return "Kart gizlendi ama izleyiciler maçın yerini ve saatini de göremiyor. Duyuruyu nasıl geri getirebilirsin?"
        asama = Asama.KAPI
        return ""
    }

    fun yenile() {
        if (asama == Asama.KAPI) yenilendi = true
    }

    fun dene(): String {
        if (asama != Asama.KAPI) return ""
        if (!ekipGecer) return "Ece  ·  “İzleyici giremedi ama biz de dışarıda kaldık. Yayını başlatabilmemiz için kapının kilidini aç.”"
        if (kopyaGecer) return "Ece  ·  “İzleyici yine geçti! Panodaki kartı gizledik ama telefonundaki kopya benim kartımla aynı kodu taşıyor.”"
        asama = Asama.SON
        return ""
    }

    fun kayit() = JSONObject()
        .put("asama", asama.name).put("ziyaretci", ziyaretci)
        .put("afis", afisAcik).put("kart", kartAcik)
        .put("kilit", kilitli).put("yeni", yenilendi).toString()

    companion object {
        const val ESKI_KOD = "AY 07"

        fun yukle(veri: String?): Turnuva {
            val oyun = Turnuva()
            if (veri == null) return oyun
            val json = try { JSONObject(veri) } catch (_: org.json.JSONException) { return oyun }
            oyun.asama = Asama.entries.firstOrNull { it.name == json.optString("asama") } ?: return oyun
            oyun.ziyaretci = json.optBoolean("ziyaretci")
            oyun.afisAcik = json.optBoolean("afis", true)
            oyun.kartAcik = json.optBoolean("kart", true)
            oyun.kilitli = json.optBoolean("kilit")
            oyun.yenilendi = json.optBoolean("yeni")
            return oyun
        }
    }
}
