package com.merttunay.gece

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

enum class AgBolumu(val baslik: String, val saat: String, val mesaj: String) {
    IKIZ("İkiz Sinyal", "22:37", "Molada kafeye geldim. Listeden ADA-KAMPUS’u seçtim ama bu kez burs hesabımı soruyor."),
    ARACI("Aradaki Yabancı", "23:15", "Kafedeki sahte ağ cihazının kaydında, Ece’nin telefonuna giden bir duyuru var. Okulun kopyasıyla eşleşmiyor.")
}

enum class AgSecimi { KURUMSAL, ACIK, MISAFIR }

class AgVakasi(val bolum: AgBolumu) {
    var adim = 0
        private set
    val bitti get() = adim == 3
    var profilGoruldu = false
        private set
    var bagli = true
        private set
    var kayitli = true
        private set
    private val noktalar = mutableSetOf<Int>()
    val okunan: Set<Int> get() = noktalar
    val basladi get() = adim > 0 || profilGoruldu || okunan.isNotEmpty()

    val gorev: String get() = when {
        bitti -> "Vaka çözüldü"
        bolum == AgBolumu.ARACI -> when {
            adim == 2 -> "Tarayıcı uyarısını değerlendir"
            okunan.size == 3 -> "Duyurunun iki kopyasını karşılaştır"
            else -> "Haritayı incele  ·  ${okunan.size}/3 nokta"
        }
        adim == 0 -> "Ağları okul profiliyle karşılaştır"
        adim == 1 -> "Giriş sayfasının adresini incele"
        bagli -> "Ece’nin bağlantısını güvene al"
        kayitli -> "Otomatik katılımı kontrol et"
        else -> "Durumu ağ ekibine bildir"
    }

    private fun ilerle(): String {
        adim++
        noktalar.clear()
        return ""
    }

    fun profilAc() { if (bolum == AgBolumu.IKIZ && adim == 0) profilGoruldu = true }

    fun agSec(ag: AgSecimi): String {
        if (bolum != AgBolumu.IKIZ || adim != 0) return ""
        if (!profilGoruldu) return "İsim ve sinyal yetmez. Önce okulun kayıtlı profilini aç."
        return when (ag) {
            AgSecimi.MISAFIR -> "Misafir ağı da açık ama Ece ona bağlı değil. Telefonun bağlı olduğu adı kontrol et."
            AgSecimi.KURUMSAL -> "Bu satır okulun güvenlik ayarıyla uyumlu. Ece’nin bağlı olduğu diğer satıra bak."
            AgSecimi.ACIK -> ilerle()
        }
    }

    fun adresSec() {
        if (bolum == AgBolumu.IKIZ && adim == 1) ilerle()
    }

    fun baglantiyiKes() {
        if (bolum == AgBolumu.IKIZ && adim == 2) bagli = false
    }

    fun unut() {
        if (bolum == AgBolumu.IKIZ && adim == 2) {
            bagli = false
            kayitli = false
        }
    }

    fun bildir(): String {
        if (bolum != AgBolumu.IKIZ || adim != 2) return ""
        if (bagli) return "Ece hâlâ bu ağa bağlı. Önce bağlantıyı güvenli biçimde sonlandır."
        if (kayitli) return "Bağlantı kesildi ama otomatik katılım açık. Telefonun bu profili yeniden kullanmasını önle."
        return ilerle()
    }

    fun incele(nokta: Int) {
        if (bolum == AgBolumu.ARACI && adim < 2 && nokta in 0..2) noktalar.add(nokta)
    }

    fun karar(dogru: Boolean): String {
        if (bolum != AgBolumu.ARACI || bitti) return ""
        if (adim < 2 && okunan.size < 3) return "Önce haritadaki üç noktaya dokun. Her biri yolculuğun farklı bir anını gösteriyor."
        if (dogru) return ilerle()
        return when (adim) {
            0 -> "Şifre girildiğine dair kayıt yok. Aynı numaralı duyurunun başında ve sonunda yazanları karşılaştır."
            1 -> "Aracı verinin geçtiğini gördü. Şifreli pakette duyurunun metnini okuyabildi mi?"
            else -> "İşlem durduruldu. Sunucunun kimliği doğrulanamadı. Uyarının nedenini henüz bilmiyoruz."
        }
    }

    fun kayit() = JSONObject()
        .put("adim", adim).put("profil", profilGoruldu)
        .put("bagli", bagli).put("kayitli", kayitli)
        .put("okunan", JSONArray(okunan)).toString()

    companion object {
        fun yukle(bolum: AgBolumu, veri: String?): AgVakasi {
            if (veri == null) return AgVakasi(bolum)
            return try {
                val json = JSONObject(veri)
                AgVakasi(bolum).apply {
                    adim = json.getInt("adim").takeIf { it in 0..3 } ?: 0
                    profilGoruldu = bolum == AgBolumu.IKIZ && json.optBoolean("profil")
                    kayitli = json.optBoolean("kayitli", true)
                    bagli = kayitli && json.optBoolean("bagli", true)
                    json.optJSONArray("okunan")?.let { a -> repeat(a.length()) { incele(a.optInt(it, -1)) } }
                }
            } catch (_: JSONException) { AgVakasi(bolum) }
        }
    }
}
