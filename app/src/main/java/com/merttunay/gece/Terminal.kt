package com.merttunay.gece

import org.json.JSONArray
import org.json.JSONObject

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
    val komutlar get() = listOf("ls","cat","grep","file","head","tail","sort","uniq","wc","pwd","whoami","history","clear","help","ipucu","gorev","bulgu","yeni","lab","gece") +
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
        "02:18  Kampüs laboratuvarı",
        "Bir proje dosyası kayıp. Silme işlemini",
        "yapan oturumu bul ve durumunu kontrol et.",
        "",
        "3 hata hakkın var. İpucu adım başına −35.",
        "Öneriye dokun, sonra Çalıştır’a bas."
    ) else listOf(
        "VAKA #${vaka.no}   /   SAHTE BURS",
        "21:46  Öğrenciler sahte bir burs formu",
        "bildirdi. Bir belge dışarı gönderildi.",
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
        7 -> "Hangi gizli belge gönderildi?"
        8 -> "İlgili cihazı ağdan ayır"
        else -> if (kayip) "Vaka devredildi" else "Vaka kapandı"
    }

    val anlatim: String get() = gece?.anlatim?.getOrNull(adim) ?: when (adim) {
        0 -> "cat bir dosyanın içini gösterir. Aşağıdaki komuta dokun, sonra Çalıştır’a bas."
        1 -> "Kurumun adresi ada.test. Yalnızca bu adres ve .ada.test ile biten adresler kuruma ait. Şüpheli olanı seç."
        2 -> "DNS kaydı, hangi cihazın hangi adresi sorduğunu gösterir. tshark kayıtları okur, grep eşleşen satırı seçer."
        3 -> "192 ile başlayan sayı, sorguyu yapan cihazın IP adresi. grep ile cihaz listesinde bu sayıyı ara."
        4 -> "Virgülden önce IP adresi, sonra cihaz adı yazıyor. Cihazın adını seçerek bulgu olarak kaydet."
        5 -> "Bir siteyi sorgulamak dosya göndermek demek değil. Aktarım günlüğünde bu cihazın satırlarına bak."
        6 -> "POST satırlarındaki iki dosya adını aklında tut. exiftool ile PDF’lerin Subject etiketini karşılaştır."
        7 -> "İki PDF gizli. Hem bu cihazın gönderdiği hem de GIZLI etiketi taşıyan belgeyi seç."
        8 -> "izole komutu seçtiğin cihazın bağlantısını oyunda keser. Cihaz adını kontrol edip çalıştır."
        else -> when {
            kayip -> "Üç hata yaptın. Yeni bir vaka açıp tekrar deneyebilirsin."
            egitim -> "Eğitimi bitirdin. Şimdi aynı türde bir vakayı yardımsız çözebilirsin."
            else -> "Profiline $puan puan eklendi. Sonuçlarını Profil sekmesinde görebilirsin."
        }
    }

    val oneriler: List<String> get() {
        if (bitti) return emptyList()
        return gece?.oneriler(adim) ?: bursOnerileri()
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
        8 -> listOf("izole ${vaka.cihaz}")
        else -> listOf("lab", "yeni")
    }

    private val acilan = mutableSetOf<Int>()
    val ipucuBedeli get() = if (egitim || adim in acilan) 0 else 35

    private fun ipucuVer(): List<String> {
        val bedel = ipucuBedeli
        acilan.add(adim)
        val baslik = "İpucu  •  " + if (bedel == 0) "Ücretsiz" else "−35 puan"
        gece?.let {
            val ornek = when (adim) {
                2 -> "bulgu LAB-XX"
                4 -> "bulgu S-XX"
                6 -> "bulgu DOSYA"
                8 -> "kapat S-XX veya rapor"
                else -> oneriler.first()
            }
            return listOf(baslik, it.ipuclari[adim], "→ $ornek")
        }
        val ornek = when (adim) {
            0 -> ".eml uzantısı e-posta dosyasını gösterir."
            1 -> "https:// ile sonraki / arasına bak. a.ada.test içeride, ada.test.x.test dışarıda."
            2 -> "Dikey çizgi | ilk komutun çıktısını ikinci komuta aktarır. IP, DNS yazısının solunda."
            3 -> "cihazlar.csv bir eşleştirme tablosu. Her satırda bir IP ve bir cihaz adı var."
            4 -> "LAB ile başlayan kısmı tire ve numarasıyla birlikte kullan."
            5 -> "POST veri gönderimini, sondaki 200 ise bu kayıtta gönderimin kabul edildiğini gösterir."
            6 -> "Subject dosyanın konu alanı. Bu vakada GIZLI veya GENEL yazıyor. *.pdf tüm PDF’leri seçer."
            7 -> "Önceki POST satırlarına dön. Başka bir cihazdan gönderilen gizli dosyayı ele."
            else -> "Ağdan ayırmak yeni aktarımı önler. Gönderilmiş belgeyi geri getirmez."
        }
        val komut = if (oneriler.size == 1) oneriler.first() else "bulgu " + when (adim) {
            1 -> "ALAN_ADI"
            4 -> "LAB-XX"
            else -> "DOSYA.pdf"
        }
        return listOf(baslik, ornek, "→ $komut")
    }

    private fun izle(satirlar: List<String>, kaynak: List<String>) {
        gece?.let { return it.incele(satirlar, kaynak, kanit) }
        val sonuc = satirlar.joinToString("\n")
        if ("burs.eml" in kaynak && sonuc.contains(vaka.alan)) kanit.add("posta")
        if ("dns.pcap" in kaynak && satirlar.any { vaka.ip in it && vaka.alan in it }) kanit.add("dns")
        if ("cihazlar.csv" in kaynak && sonuc.contains("${vaka.ip},${vaka.cihaz}")) kanit.add("cihaz")
        if ("aktarim.log" in kaynak && satirlar.any { vaka.cihaz in it && vaka.belge in it }) kanit.add("log")
        if (vaka.belge in kaynak) {
            val bolum = if (kaynak.size == 1) sonuc else
                sonuc.substringAfter("======== ${vaka.belge}", "").substringBefore("======== ")
            if ("GIZLI" in bolum) kanit.add("pdf")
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

    private fun kaydet(deger: String): List<String> {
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
                deger in vaka.belgeler && adim == 7 -> "Gizlilik tek başına yetmez. Dosya bu cihazın POST satırlarında da yer almalı."
                deger.contains("://") -> "Sadece alan adını yaz. https:// ve devamındaki /onay kısmını çıkar."
                else -> "Bu değer kanıtlarla eşleşmiyor. İpucu ile kontrol et."
            }
            return hata(neden)
        }
        if (bulundu[id]) return listOf("Bu bulgu zaten kayıtlı.")
        val gerekli = listOf(listOf("posta"), listOf("dns","cihaz"), listOf("log","pdf"))
        if (!kanit.containsAll(gerekli[id])) {
            return listOf("! Önce ilgili kaynakları incele.", listOf("burs.eml", "dns.pcap + cihazlar.csv", "aktarim.log + PDF üst verisi")[id])
        }
        return kaydaEkle(id)
    }

    private fun kaydaEkle(id: Int): List<String> {
        bulundu[id] = true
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
            "Önceki aktarım geri alınamadı.")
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
            }
        }
    }

    fun calistir(girdi: String): List<String> {
        val satir = girdi.trim()
        if (satir.isEmpty()) return emptyList()
        if (satir.length > 240) return listOf("! Komut en fazla 240 karakter olabilir.")
        if (gecmis.size == 80) gecmis.removeAt(0)
        gecmis.add(satir)
        val komut = satir.substringBefore(' ').lowercase()
        val deger = satir.substringAfter(' ', "").trim()
        if (satir == "clear") return emptyList()
        if (satir == "help" || satir == "yardim") return yardim()
        if (satir == "gorev") return bulguListesi() + gorev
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
