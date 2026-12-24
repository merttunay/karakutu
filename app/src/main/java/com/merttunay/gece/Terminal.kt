package com.merttunay.gece

import org.json.JSONArray
import org.json.JSONObject

// Vakayı etkileyen komutlar. Puanlı modda önce onay istenir.
private val KARARLAR = setOf("bulgu", "izole", "kapat", "rapor")
fun kararMi(komut: String) = komut.trim().substringBefore(' ').lowercase() in KARARLAR

// Değeri eksik veya fazla karar yalnızca kullanım bilgisini gösterir, onay istemeye gerek yok.
fun onayIster(komut: String): Boolean {
    val degerli = ' ' in komut.trim()
    val rapor = komut.trim().substringBefore(' ').lowercase() == "rapor"
    return kararMi(komut) && rapor != degerli
}

data class KomutOnerisi(val aciklama: String, val etiket: String, val yeniMetin: String?)

class Terminal(val vaka: Vaka) {
    val gecmis = mutableListOf<String>()
    val bulundu = BooleanArray(3)
    private val kanit = mutableSetOf<String>()
    var hata = 0
        private set
    val ipucu get() = if (egitim) 0 else acilan.size
    var bitti = false
        private set
    val kayip get() = hata >= 3
    val puan get() = maxOf(0, 1000 - hata*150 - ipucu*35)
    val sayi get() = bulundu.count { it }
    val komutlar get() = listOf("ls","cat","grep","awk","file","head","tail","sort","uniq","wc","pwd","whoami","history","clear","help","ipucu","gorev","bulgu","yeni","lab","gece") +
        if (gece == null) listOf("izole","tshark","exiftool") else listOf("kapat","rapor")

    val gece get() = vaka.gece
    val rehberli get() = egitim || gece != null

    val siradakiBulgu get() = if (bitti) -1 else bulundu.indexOfFirst { !it }

    fun bulguDurumu(i: Int) = when {
        bulundu[i] -> "✓  ${vaka.cevaplar[i]}"
        i == siradakiBulgu -> "Araştırılıyor"
        bitti -> "Bulunamadı"
        else -> "Bekliyor"
    }

    fun bulguListesi(): List<String> {
        val liste = mutableListOf<String>()
        for (i in vaka.basliklar.indices) {
            val ad = vaka.basliklar[i]
            if (bulundu[i]) {
                liste.add("✓  $ad  ·  ${vaka.cevaplar[i]}\n→ ${vaka.mesajlar[i]}")
            } else {
                liste.add("○  $ad\n     Henüz bulunmadı")
            }
        }
        return liste
    }

    val gorev: String get() = when {
        kayip -> "Vaka devredildi."
        bitti -> "Vaka kapandı."
        gece != null -> ders
        !bulundu[0] -> "E-postadaki sahte alan adını bul."
        !bulundu[1] -> "Sahte alanı sorgulayan LAB cihazını bul."
        !bulundu[2] -> "Bu cihazın gönderdiği GIZLI PDF hangisi?"
        else -> "Kanıtlar hazır. Kaynak cihazı izole et."
    }

    fun acilis() = if (gece != null) listOf(
        "VAKA #${vaka.no}   /   GECE OTURUMU",
        "00:40  Teknik ekip kontrolü bitirdi.",
        "Kapatılan laboratuvar yeniden açıldı.",
        "02:18  Kampüs laboratuvarı",
        "Bir proje dosyası kayıp. Silme işlemini",
        "yapan oturumu bul ve durumunu kontrol et.",
        "",
        "3 hata hakkın var. İlk ipuçları ücretsiz.",
        "Bu kez komutları sen kuruyorsun."
    ) else listOf(
        "VAKA #${vaka.no}   /   SAHTE BURS",
        if (egitim) "21:46  Ece bir burs formunu sordu. Formu" else "21:46  Öğrenciler sahte bir burs formu",
        if (egitim) "açan bir bilgisayardan belge gönderilmiş." else "bildirdi. Bir belge dışarı gönderildi.",
        "Kurum: ada.test ve alt alanları.",
        "",
        if (egitim) "Hatalar ve ipuçları puan düşürmez." else "3 hata hakkın var. İpucu adım başına −35.",
        if (egitim) "Puanlı vakaya geçmek için yeni yaz." else "Rehberli eğitim için lab yaz."
    )

    private fun yardim() = listOf(
        "KOMUTLAR   /   ÇEVRİMDIŞI LAB",
        "ls                  Dosyaları listele",
        if (gece == null) "cat burs.eml        E-postayı oku" else "cat ihbar.txt       İhbarı oku",
        if (gece == null) "tshark -r dns.pcap  DNS kaydını incele" else "kapat S-XX          Açık oturumu kapat",
        "grep METİN DOSYA    Satırları süz",
        if (gece == null) "exiftool DOSYA      Üst veriyi oku" else "rapor               Kapalı oturumu bildir",
        "file DOSYA          Dosya türü",
        "head / tail -n 2    İlk / son satırlar",
        "sort | uniq -c      Sırala ve say",
        "wc -l               Satır sayısı",
        "pwd   whoami   history   clear",
        "",
        "bulgu DEĞER         Kanıt kaydet",
        if (gece == null) "izole LAB-XX        Vakaya müdahale" else "cat durum.log       Oturumları incele",
        "gorev               İlerlemeyi gör",
        "ipucu               Adımı açıkla",
        "lab                 Ücretsiz eğitim",
        "yeni                Sahte Burs • puanlı",
        "gece                Gece Oturumu • puanlı",
        "Her mod kaldığın yerden devam eder.",
        if (gece == null) "Örnek: cat aktarim.log | grep POST" else "Örnek: cat giris.log | grep OK"
    )

    val egitim get() = vaka.mod == Mod.EGITIM
    val dnsAdimi get() = egitim && adim == 2
    val adim: Int get() {
        if (bitti) return 9
        return gece?.adim(bulundu, kanit) ?: bursAdimi()
    }

    private fun bursAdimi() = when {
        "posta" !in kanit -> 0
        !bulundu[0] -> 1
        "dns" !in kanit -> 2
        "cihaz" !in kanit -> 3
        !bulundu[1] -> 4
        "log" !in kanit -> 5
        "pdf" !in kanit -> 6
        !bulundu[2] -> 7
        else -> 8
    }

    val ders: String get() = gece?.dersler?.getOrNull(adim) ?: when (adim) {
        0 -> "E-postayı aç"
        1 -> "Hangi adres kuruma ait değil?"
        2 -> "Sahte adresi kim sorguladı?"
        3 -> "IP adresini bir cihazla eşleştir"
        4 -> "Cihazın adını kaydet"
        5 -> "Gönderilen belgeleri bul"
        6 -> "Belgelerin gizlilik etiketini oku"
        7 -> "${vaka.cihaz} hangi gizli belgeyi gönderdi?"
        8 -> "İlgili cihazı ağdan ayır"
        else -> if (kayip) "Vaka devredildi" else "Vaka kapandı"
    }

    val anlatim: String get() = gece?.anlatim?.getOrNull(adim) ?: when (adim) {
        0 -> "Postayı aç veya cat burs.eml yazıp Çalıştır’a bas. cat dosyanın içini gösterir."
        1 -> "Okul ada.test ve .ada.test ile biten adresleri kullanıyor. Gönderen adresi taklit edilebilir, bağlantıya bak. Şüpheli adresi seç."
        2 -> if (egitim) "Okuldaki bilgisayarların hangi adresleri sorduğuna bak. Sahte adresi arayanı bul." else "DNS kayıtları hangi cihazın hangi adresi aradığını gösterir. tshark kayıtları okur, grep ilgili satırı seçer."
        3 -> "Okun solundaki sayı, soruyu soran bilgisayarın IP adresi. grep ile cihaz listesinde bu sayıyı ara."
        4 -> "Virgülden önce IP adresi, sonra cihaz adı yazıyor. Cihazın adını seçerek bulgu olarak kaydet."
        5 -> "Aktarım kaydında ${vaka.cihaz} cihazını ara. Bu günlükte PDF gönderimleri POST olarak işaretli."
        6 -> "exiftool ile tüm PDF’lerin etiketlerini oku. Subject satırı bu oyunda belgenin gizlilik düzeyini gösterir."
        7 -> "${vaka.cihaz} gönderdi → ${vaka.gonderilen.sorted().joinToString(" ve ")}\nBu iki dosyanın Subject satırına bak. GIZLI olanı seç."
        8 -> "Ağdan ayırmak yeni gönderimleri durdurur. Önce bulgu panosundan cihazı doğrula."
        else -> when {
            kayip -> "Üç hata yaptın. Yeni bir vaka açıp tekrar deneyebilirsin."
            egitim -> "SOC analisti denen güvenlik izleme uzmanları da böyle çalışır: mesajı inceler, izi kayıtlarda sürer, cihazı ayırır.\n\nTeknik ekip kontrol için laboratuvarı geçici olarak kapattı. Bu sırada Ece kafeden yazdı: Wi-Fi’ye bağlanınca karşısına bir giriş sayfası çıkmış."
            gece != null -> "Adli bilişim uzmanları da olayı böyle kayıtlardan kurar. Profiline $puan puan eklendi."
            else -> "Profiline $puan puan eklendi. Sonuçlarını Profil sekmesinde görebilirsin."
        }
    }

    val oneriler: List<String> get() {
        if (bitti) return emptyList()
        return gece?.oneriler(adim) ?: bursOnerileri()
    }

    fun komutTaslagi(komut: String): String {
        if (rehberli) return komut
        return when (komut.substringBefore(' ')) {
            "tshark" -> "tshark -r dns.pcap | grep "
            "exiftool" -> "exiftool -Subject "
            else -> komut.substringBefore(' ') + " "
        }
    }

    fun komutOnerisi(girdi: String): KomutOnerisi? {
        val hedef = oneriler.singleOrNull() ?: return null
        if (hedef.substringBefore(' ') !in listOf("cat", "grep", "tshark", "exiftool")) return null
        if (if (gece == null) adim == 0 else adim !in acilan) return null
        val metin = girdi.trim().split(Regex("\\s+")).joinToString(" ")
        if (metin == hedef) return KomutOnerisi("Komut hazır. Çalıştır’a dokun.", "✓  $hedef", null)
        val bas = komutTaslagi(hedef).trim()
        if (metin.isEmpty()) {
            val bilgi = if (rehberli) "Öneriye dokun veya komutu kendin yaz." else "Komutu adım adım oluştur veya kendin yaz."
            return KomutOnerisi(bilgi, "＋  $bas", komutTaslagi(hedef))
        }
        if (!rehberli && bas.startsWith("$metin ")) {
            return KomutOnerisi("Komutun ilk kısmını tamamla.", "＋  ${bas.removePrefix(metin).trim()}", komutTaslagi(hedef))
        }
        if (!rehberli && hedef.startsWith("$metin ")) {
            val parca = hedef.removePrefix(metin).trim().substringBefore(' ')
            val bilgi = when (parca) {
                vaka.alan -> "Bulduğun alan adını ekle."
                vaka.ip -> "DNS kaydındaki IP adresini ekle."
                vaka.cihaz -> "Kaydettiğin cihaz adını ekle."
                "*.pdf" -> "Tüm PDF’leri karşılaştırmak için ekle."
                else -> "Şimdi arama yapılacak dosyayı ekle."
            }
            val yeni = "$metin $parca"
            return KomutOnerisi(bilgi, "＋  $parca", if (yeni == hedef) yeni else "$yeni ")
        }
        return KomutOnerisi("Satırı düzenle veya öneriye dön.", "Öneriyi kullan  ·  $bas", komutTaslagi(hedef))
    }

    fun kanitSatiri(i: Int): String {
        if (!bulundu[i]) return ""
        return gece?.kanitSatiri(i) ?: when (i) {
            0 -> vaka.posta.first { it.startsWith("Form:") }
            1 -> vaka.paketler.first { it.endsWith(" " + vaka.alan) } + "\n" +
                vaka.cihazlar.first { it.endsWith("," + vaka.cihaz) }
            else -> vaka.aktarim.first { "/${vaka.belge} " in it } +
                "\n${vaka.belge}  •  ${vaka.meta(vaka.belge)["Subject"]}"
        }
    }

    private fun bursOnerileri() = when (adim) {
        0 -> listOf("cat burs.eml")
        1 -> listOf(vaka.alan, "destek.ada.test").sorted().map { "bulgu $it" }
        2 -> listOf("tshark -r dns.pcap | grep ${vaka.alan}")
        3 -> listOf("grep ${vaka.ip} cihazlar.csv")
        4 -> listOf("bulgu ${vaka.ip}", "bulgu ${vaka.cihaz}")
        5 -> listOf("grep ${vaka.cihaz} aktarim.log")
        6 -> listOf("exiftool -Subject *.pdf")
        7 -> vaka.belgeler.sorted().filter { vaka.meta(it)["Subject"] == "GIZLI" }.map { "bulgu $it" }
        else -> listOf("izole ${vaka.cihaz}")
    }

    private val acilan = mutableSetOf<Int>()
    private var ipucuAdimi = -1
    private var kademe = 0
    private val acikKademe get() = if (ipucuAdimi == adim) kademe else 0

    // Gece Oturumu'nda önce ücretsiz ipuçları açılır. Yalnızca hazır komut ücretlidir, kararların hazır cevabı yoktur.
    private val komutSirasi get() = gece?.let { acikKademe >= it.ipuclari[adim].size } ?: true
    val ipucuBedeli get() = if (egitim || adim in acilan || !komutSirasi || (gece != null && oneriler.size > 1)) 0 else 35
    val ipucuVar get() = gece != null && !bitti && (!komutSirasi || (oneriler.size == 1 && adim !in acilan))
    val ipucuDugmesi get() = when {
        gece != null && komutSirasi && oneriler.size == 1 -> "Komutu göster" + if (ipucuBedeli == 0) "" else " (−35 puan)"
        ipucuBedeli == 0 -> "Ücretsiz ipucu"
        else -> "İpucu al (−35 puan)"
    }

    private fun geceIpucu(olay: GeceOturumu): List<String> {
        val metinler = olay.ipuclari[adim]
        if (!komutSirasi || oneriler.size > 1) {
            kademe = minOf(acikKademe + 1, metinler.size)
            ipucuAdimi = adim
            return listOf("İpucu $kademe/${metinler.size}  •  Ücretsiz", metinler[kademe - 1])
        }
        val baslik = "Hazır komut" + if (ipucuBedeli == 0) "" else "  •  −35 puan"
        acilan.add(adim)
        return listOf(baslik, "→ ${oneriler.single()}")
    }

    private fun ipucuVer(): List<String> {
        gece?.let { return geceIpucu(it) }
        val bedel = ipucuBedeli
        acilan.add(adim)
        val baslik = "İpucu  •  " + if (bedel == 0) "Ücretsiz" else "−35 puan"
        val ornek = when (adim) {
            0 -> ".eml uzantısı e-posta dosyasını gösterir."
            1 -> "https:// ile sonraki / arasına bak. a.ada.test içeride, ada.test.x.test dışarıda."
            2 -> "Dikey çizgi | ilk komutun çıktısını ikinci komuta aktarır. Okun solundaki IP soruyu soran bilgisayar, sağındaki 192.0.2.1 okulun DNS sunucusu."
            3 -> "cihazlar.csv bir eşleştirme tablosu. Her satırda bir IP ve bir cihaz adı var."
            4 -> "LAB ile başlayan kısmı tire ve numarasıyla birlikte kullan."
            5 -> "Bu günlükte POST satırının sonundaki PDF adına bak. 200, isteğin başarılı olduğunu gösterir."
            6 -> "Subject dosyanın konu alanı. Bu vakada GIZLI veya GENEL yazıyor. *.pdf tüm PDF’leri seçer."
            7 -> "GIZLI etiketli iki dosyadan birini başka bir cihaz okulun kendi sunucusuna gönderdi.\n" +
                "1. grep ${vaka.cihaz} aktarim.log ile gönderilen iki PDF’yi bul.\n" +
                "2. exiftool -Subject *.pdf ile etiketleri oku.\n" +
                "3. Bu iki dosyadan Subject satırında GIZLI yazanı seç. GENEL olanı ele."
            else -> "Ağdan ayırmak yeni aktarımı önler. Gönderilmiş belgeyi geri getirmez."
        }
        val komut = if (oneriler.size == 1) oneriler.first() else "bulgu " + when (adim) {
            1 -> "ALAN_ADI"
            4 -> "LAB-XX"
            else -> "DOSYA.pdf"
        }
        return listOf(baslik, ornek, "→ $komut")
    }

    // Sıradaki kayıt erkenden açılmışsa sayılmaz. Oyuncu ne aradığını öğrenince ona yeniden bakar, soru gelirken kayıt ekranda olur.
    private fun izle(satirlar: List<String>, kaynak: List<String>) {
        val yeni = gece?.incele(satirlar, kaynak) ?: bursKaniti(satirlar, kaynak)
        for ((once, sonra) in listOf("ihbar.txt" to "giris.log", "dns" to "cihaz", "log" to "pdf"))
            if (once in yeni && once !in kanit) kanit.remove(sonra)
        kanit.addAll(yeni)
    }

    private fun bursKaniti(satirlar: List<String>, kaynak: List<String>) = buildSet {
        val sonuc = satirlar.joinToString("\n")
        if ("burs.eml" in kaynak && sonuc.contains(vaka.alan)) add("posta")
        if ("dns.pcap" in kaynak && satirlar.any { vaka.ip in it && vaka.alan in it }) add("dns")
        if ("cihazlar.csv" in kaynak && sonuc.contains("${vaka.ip},${vaka.cihaz}")) add("cihaz")
        if ("aktarim.log" in kaynak && satirlar.any { vaka.cihaz in it && vaka.belge in it }) add("log")
        if (vaka.belge in kaynak) {
            val bolum = if (kaynak.size == 1) sonuc else
                sonuc.substringAfter("======== ${vaka.belge}", "").substringBefore("======== ")
            if ("GIZLI" in bolum) add("pdf")
        }
    }

    private fun hata(metin: String): List<String> {
        if (egitim) return listOf("! $metin", "Tekrar dene. Puan kaybetmedin.")
        hata++
        if (kayip) {
            bitti = true
            return listOf("! $metin", "! 3 hata. Vaka devredildi.", "Bu denemeden puan kazanamadın.")
        }
        return listOf("! $metin", "Kalan hata hakkı: ${3-hata}")
    }

    private fun kaydet(girilen: String): List<String> {
        val deger = girilen.lowercase()
        if (deger.isBlank()) return listOf("Kullanım: bulgu DEĞER")
        gece?.let {
            if (adim !in listOf(2,4,6)) return listOf("! Önce mevcut görevi tamamla.", ders)
            if (!deger.equals(vaka.cevaplar[sayi], true)) {
                if (bulundu.indices.any { i -> bulundu[i] && vaka.cevaplar[i].equals(deger,true) }) return listOf("Bu bulgu zaten kayıtlı.")
                return hata(it.hata(deger))
            }
            return kaydaEkle(sayi)
        }
        val id = vaka.cevaplar.indexOfFirst { it.equals(deger, true) }
        if (id < 0) {
            val neden = when {
                deger == "destek.ada.test" -> "Bu adres .ada.test ile bitiyor. Kurumun kendi alt alanı."
                deger == vaka.ip -> "Bu bir IP adresi. Virgülün sağındaki cihaz adını kullan."
                deger in vaka.gonderilen && adim == 7 -> "${vaka.cihaz} bu dosyayı gönderdi ama etiketi GENEL. GIZLI etiketini ara."
                deger in vaka.belgeler && adim == 7 -> "Bu dosyayı başka bir cihaz, okulun kendi sunucusuna gönderdi. ${vaka.cihaz} cihazının sahte siteye gönderdiği iki PDF’yi karşılaştır."
                deger.contains("://") -> "Sadece alan adını yaz. https:// ve devamındaki /onay kısmını çıkar."
                else -> "Bu değer kanıtlarla eşleşmiyor. İpucu ile kontrol et."
            }
            return hata(neden)
        }
        if (bulundu[id]) return listOf("Bu bulgu zaten kayıtlı.")
        if (id != siradakiBulgu) return listOf("! Önce sıradaki bulguyu kaydet.", gorev)
        val gerekli = listOf(listOf("posta"), listOf("dns","cihaz"), listOf("log","pdf"))
        if (!kanit.containsAll(gerekli[id])) {
            return listOf("! Önce ilgili kaynakları incele.", listOf("burs.eml", "dns.pcap + cihazlar.csv", "aktarim.log + PDF üst verisi")[id])
        }
        return kaydaEkle(id)
    }

    private fun kaydaEkle(id: Int): List<String> {
        bulundu[id] = true
        kanit.removeAll(if (gece != null) setOf(listOf("oturum.csv", "islem.log", "durum.log")[id])
            else listOf(setOf("dns", "cihaz"), setOf("log", "pdf"), emptySet())[id])
        return listOf(
            "+ ${vaka.basliklar[id]}  /  ${vaka.cevaplar[id]}",
            "→ ${vaka.mesajlar[id]}"
        )
    }

    private fun mudahale(komut: String, deger: String): List<String> {
        val olay = gece ?: return listOf("Bu vakada izole LAB-XX kullan.")
        if (adim != 8) return listOf("! Önce bulguları ve oturum durumunu kontrol et.", ders)
        if (komut == "kapat" && deger.isBlank()) return listOf("Kullanım: kapat S-XX")
        if (komut == "rapor" && deger.isNotEmpty()) return listOf("Kullanım: rapor")
        val secim = if (komut == "kapat") "kapat ${deger.uppercase()}" else "rapor"
        if (!olay.karar(secim)) return hata("İşlem yapılmadı. Oturum kodunu ve ACTIVE / CLOSED bilgisini kontrol et.")
        bitti = true
        return listOf("+ VAKA KAPANDI   /   $puan puan") + olay.ozet()
    }

    private fun izole(deger: String): List<String> {
        if (gece != null) return listOf("Bu vakada tek bir oturum inceleniyor. help yaz.")
        if (sayi < 3) return listOf("! İzolasyon için üç bulgu gerekli.", gorev)
        if (deger.isEmpty()) return listOf("Kullanım: izole LAB-XX")
        if (!deger.equals(vaka.cihaz,true)) return hata("Yanlış cihaz. İşlem iptal edildi.")
        bitti = true
        return listOf("+ ${vaka.cihaz} simülasyonda izole edildi.", if (egitim) "+ EĞİTİM TAMAMLANDI" else "+ VAKA KAPANDI   /   $puan puan",
            "Alan  ${vaka.alan}", "Cihaz ${vaka.ip} • ${vaka.cihaz}", "Belge ${vaka.belge}",
            "+ Yeni gönderimler durdu.", "! Önceden gönderilen belge hâlâ dışarıda.")
    }

    fun tamamla(s: String): String {
        val parca = s.substringAfterLast(' ')
        if (parca.isEmpty()) return s
        val onceki = s.substringBeforeLast(' ', "").trim()
        val secenekler = if (onceki.isEmpty() || onceki.endsWith("|")) komutlar else vaka.dosyalar
        val eslesen = secenekler.filter { it.startsWith(parca, true) }
        if (eslesen.size != 1) return s
        return s.dropLast(parca.length) + eslesen[0] + if (secenekler == komutlar) " " else ""
    }

    fun kayit(): JSONObject = JSONObject()
        .put("mod", vaka.mod.komut)
        .put("tohum", vaka.tohum)
        .put("hata", hata)
        .put("bulgular", JSONArray(bulundu.indices.filter { bulundu[it] }))
        .put("kanit", JSONArray(kanit))
        .put("ipuclari", JSONArray(acilan))
        .put("gecmis", JSONArray(gecmis))
        .put("ipucuAdimi", ipucuAdimi)
        .put("kademe", kademe)

    companion object {
        fun yukle(veri: JSONObject): Terminal {
            val mod = Mod.entries.first { it.komut == veri.getString("mod") }
            return Terminal(Vaka(mod, veri.getInt("tohum"))).apply {
                hata = veri.getInt("hata")
                require(hata in 0..2)
                val bulgular = veri.getJSONArray("bulgular")
                repeat(bulgular.length()) { bulundu[bulgular.getInt(it)] = true }
                val kanitlar = veri.getJSONArray("kanit")
                repeat(kanitlar.length()) { kanit.add(kanitlar.getString(it)) }
                val ipuclari = veri.getJSONArray("ipuclari")
                repeat(ipuclari.length()) { acilan.add(ipuclari.getInt(it)) }
                val komutlar = veri.getJSONArray("gecmis")
                require(komutlar.length() <= 80)
                repeat(komutlar.length()) { gecmis.add(komutlar.getString(it)) }
                ipucuAdimi = veri.optInt("ipucuAdimi", -1)
                kademe = veri.optInt("kademe").coerceIn(0, 2)
            }
        }
    }

    fun calistir(girdi: String): List<String> {
        val satir = girdi.trim()
        if (satir.isEmpty()) return emptyList()
        if (satir.length > 240) return listOf("! Komut en fazla 240 karakter olabilir.")
        val komut = satir.substringBefore(' ').lowercase()
        if (!kararMi(satir) && komut !in listOf("ipucu", "gorev", "help", "yardim") && Mod.entries.none { it.komut == komut }) {
            if (gecmis.size == 80) gecmis.removeAt(0)
            gecmis.add(satir)
        }
        val deger = satir.substringAfter(' ', "").trim()
        if (satir == "clear") return emptyList()
        val oyunKomutu = satir.lowercase()
        if (oyunKomutu == "help" || oyunKomutu == "yardim") return yardim()
        if (oyunKomutu == "gorev") return bulguListesi() + gorev
        if (bitti) return listOf(gorev)
        when (komut) {
            "bulgu" -> return kaydet(deger)
            "izole" -> return izole(deger)
            "kapat","rapor" -> return mudahale(komut, deger)
            "ipucu" -> return ipucuVer()
        }
        return try {
            val motor = Komutlar(vaka,gecmis)
            val sonuc = motor.isle(satir)
            izle(sonuc, motor.kaynak)
            if (sonuc.isEmpty()) listOf("Eşleşme yok. Aradığın değeri kontrol et.") else sonuc
        } catch (e: IllegalArgumentException) {
            listOf("! " + (e.message ?: "Komut okunamadı."))
        }
    }
}
