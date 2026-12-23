package com.merttunay.gece

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class KapiAdimi(
    val ece: Boolean, val mesaj: String, val hedef: String, val anlatim: String,
    val ipucu: String, val cozum: String, val parcalar: List<Pair<String, String>>
)

// Kapıdaki Deneme: kaba kuvvet saldırısını kayıtta bul, izinli test et, savunmayı kur, yeniden sına.
// Komutların yazımı gerçek araçlarla aynı. Çıktılar kurgu, hiçbir ağa bağlanılmaz.
class KapiVakasi {
    var adim = 0
        private set
    var izin = false
    var sifreBekliyor = false
        private set
    var ekran = ""
        private set
    private var esik = 0
    val gecmis = mutableListOf<String>()
    val bitti get() = adim == ADIMLAR.size
    val basladi get() = adim > 0 || gecmis.isNotEmpty()
    val bilgi: KapiAdimi? get() = ADIMLAR.getOrNull(adim)

    // --- Kurgu dosyalar ---

    private fun yanlis(saniye: Int, dakika: Int, hesap: String, ip: String, no: Int) =
        "Dec 21 00:%02d:%02d giris sshd[%d]: Failed password for %s from %s port %d ssh2"
            .format(dakika, saniye, 2210 + no, hesap, ip, 40100 + no)

    private val kayitlar: List<String> get() = buildList {
        add("Dec 21 00:49:12 giris sshd[2188]: Accepted password for deniz from 192.0.2.52 port 40022 ssh2")
        add(yanlis(40, 50, "arda", ARDA, 0))
        add("Dec 21 00:50:52 giris sshd[2210]: Accepted password for arda from $ARDA port 40100 ssh2")
        for (i in 1..48) {
            add(yanlis(i, 52, "ece", SALDIRGAN, i))
            if (i == 17 || i == 33) add(yanlis(i, 52, "mert", KUTUPHANE, 60 + i))
        }
        if (adim >= 3) for (i in 1..9) add(yanlis(i * 5, 54, "ece", IKINCI, 100 + i))
    }

    private val dosyalar: Map<String, List<String>> get() = mapOf(
        "auth.log" to kayitlar,
        "izin.txt" to IZIN,
        "liste.txt" to LISTE
    )

    // --- Süzme komutları ---

    private fun hata(metin: String): Nothing = throw IllegalArgumentException(metin)

    private fun oku(adlar: List<String>, giris: List<String>?): List<String> {
        if (adlar.isEmpty()) return giris ?: hata("Dosya adı ekle veya önceki komutun çıktısını | ile aktar.")
        return adlar.flatMap { dosyalar[it.removePrefix("./").removePrefix("/var/log/")] ?: hata("Dosya yok: $it. ls ile dosyalara bak.") }
    }

    private fun grep(args: List<String>, giris: List<String>?): List<String> {
        val bayrak = args.takeWhile { it.startsWith("-") }.joinToString("") { it.drop(1) }
        if (bayrak.any { it !in "ivcnF" }) hata("grep: -i -v -c -n -F desteklenir.")
        val kalan = args.dropWhile { it.startsWith("-") }
        val aranan = kalan.firstOrNull() ?: hata("grep’ten sonra aradığın metni ve dosyayı ekle.")
        if (kalan.size > 2) hata("Boşluk içeren metni tırnak içine al: grep \"Failed password\" auth.log")
        val sonuc = oku(kalan.drop(1), giris).withIndex()
            .filter { it.value.contains(aranan, 'i' in bayrak) != ('v' in bayrak) }
            .map { if ('n' in bayrak) "${it.index + 1}:${it.value}" else it.value }
        return if ('c' in bayrak) listOf("${sonuc.size}") else sonuc
    }

    private fun awk(args: List<String>, giris: List<String>?): List<String> {
        val sutun = args.firstOrNull()?.let { Regex("""\{\s*print \$(\d{1,2}|NF)\s*\}""").matchEntire(it.trim()) }
            ?: hata("Bu vakada awk '{print \$11}' biçimi desteklenir. Tırnakları unutma.")
        return oku(args.drop(1), giris).map { satir ->
            val alanlar = satir.trim().split(Regex("\\s+"))
            val no = sutun.groupValues[1]
            if (no == "0") satir else if (no == "NF") alanlar.last() else alanlar.getOrNull(no.toInt() - 1).orEmpty()
        }
    }

    private fun sort(args: List<String>, giris: List<String>?): List<String> {
        val bayrak = args.filter { it.startsWith("-") }.joinToString("") { it.drop(1) }
        if (bayrak.any { it !in "nr" }) hata("sort: -n ve -r desteklenir.")
        val satirlar = oku(args.filterNot { it.startsWith("-") }, giris)
        val sirali = if ('n' in bayrak) satirlar.sortedWith(compareBy({ sayi(it) }, { it })) else satirlar.sorted()
        return if ('r' in bayrak) sirali.reversed() else sirali
    }

    private fun sayi(s: String) = s.trim().takeWhile { it.isDigit() }.toLongOrNull() ?: 0L

    private fun uniq(args: List<String>, giris: List<String>?): List<String> {
        val say = args.firstOrNull() == "-c"
        val gruplar = mutableListOf<Pair<String, Int>>()
        for (s in oku(if (say) args.drop(1) else args, giris)) {
            val son = gruplar.lastOrNull()
            if (son?.first == s) gruplar[gruplar.lastIndex] = s to son.second + 1 else gruplar.add(s to 1)
        }
        return gruplar.map { (s, n) -> if (say) "${n.toString().padStart(7)} $s" else s }
    }

    private fun kes(ad: String, args: List<String>, giris: List<String>?): List<String> {
        val sayili = args.firstOrNull() == "-n"
        val adet = if (sayili) args.getOrNull(1)?.toIntOrNull()?.takeIf { it >= 0 } ?: hata("$ad -n SAYI DOSYA") else 10
        val satirlar = oku(if (sayili) args.drop(2) else args, giris)
        return if (ad == "head") satirlar.take(adet) else satirlar.takeLast(adet)
    }

    // --- Ağ ve savunma araçları ---

    private fun nmap(args: List<String>): List<String> {
        val hedef = args.lastOrNull { !it.startsWith("-") } ?: hata("nmap’e hangi sunucuya bakacağını söyle.")
        if (hedef != SUNUCU && hedef != "giris.ada.test") hata("$hedef için iznin yok. İzin yalnızca $SUNUCU için geçerli. cat izin.txt")
        val surum = args.any { it == "-sV" || it == "-A" }
        val baslik = if (surum) "PORT    STATE SERVICE VERSION" else "PORT    STATE SERVICE"
        val sonuc = listOf(
            "Nmap scan report for giris.ada.test ($SUNUCU)", "Host is up (0.0021s latency).",
            "Not shown: 998 closed tcp ports", baslik,
            "22/tcp  open  ssh" + if (surum) "     OpenSSH 9.6p1" else "",
            "443/tcp open  https" + if (surum) "   nginx" else "",
            "Nmap done: 1 IP address (1 host up) scanned"
        )
        if (adim != 3) return sonuc
        if (!surum) return sonuc + "→ Kapılar göründü. Arkalarında hangi program çalışıyor? -sV ekle."
        adim++
        return sonuc
    }

    fun izinGerekli(komut: String) = !izin && adim >= 4 && Regex("""(sudo\s+)?hydra\b.*""").matches(komut.trim())

    private fun hydra(args: List<String>): List<String> {
        if (adim < 4) hata("Önce saldırıyı durdur ve sunucuda hangi kapıların açık olduğuna bak.")
        if (!izin) hata("Önce test iznini oku: cat izin.txt")
        val hesap = args.getOrNull(args.indexOf("-l") + 1).takeIf { "-l" in args } ?: hata("Hangi hesabı deneyeceğini ekle: -l ece")
        val liste = args.getOrNull(args.indexOf("-P") + 1).takeIf { "-P" in args } ?: hata("Şifre listesini büyük P ile ekle: -P liste.txt")
        val hedef = args.firstOrNull { "://" in it } ?: hata("Hedefi servisle birlikte yaz: ssh://$SUNUCU")
        if (hedef.substringAfter("://").trimEnd('/').removeSuffix(":22") != SUNUCU) hata("Bu hedef için test iznin yok. İzin yalnızca $SUNUCU için geçerli.")
        if (!hedef.startsWith("ssh://")) hata("Bu testte SSH deneniyor: ssh://$SUNUCU")
        if (hesap != "ece") hata("$hesap testi onaylamadı. İzin yalnızca Ece’nin hesabı için geçerli.")
        if (liste != "liste.txt") hata("Dosya yok: $liste. ls ile dosyalara bak.")

        val zayif = adim < 6
        val kesildi = esik > 0
        val denenen = if (kesildi) LISTE.take(esik) else if (zayif) LISTE.take(LISTE.indexOf(ESKI_SIFRE) + 1) else LISTE
        val sonuc = mutableListOf("Hydra v9.5", "[DATA] ${LISTE.size} login tries (l:1/p:${LISTE.size})", "[DATA] attacking ssh://$SUNUCU:22/")
        denenen.forEachIndexed { i, s -> sonuc.add("[ATTEMPT] \"ece\" - \"$s\" - ${i + 1} of ${LISTE.size}") }
        when {
            kesildi -> {
                sonuc.add("[ERROR] all children were disabled due too many connection errors")
                sonuc.add("0 of 1 target completed, 0 valid password found")
                if (adim == 7) adim++
            }
            zayif -> {
                sonuc.add("[22][ssh] host: $SUNUCU   login: ece   password: $ESKI_SIFRE")
                sonuc.add("1 of 1 target successfully completed, 1 valid password found")
                if (adim == 4) adim++
            }
            else -> {
                sonuc.add("1 of 1 target completed, 0 valid password found")
                sonuc.add("→ Yeni şifre dayandı ama kimse denemeleri durdurmadı. Listede milyonlarca şifre olabilirdi.")
            }
        }
        return sonuc
    }

    private fun fail2ban(args: List<String>): List<String> {
        if (args.firstOrNull() == "status") {
            if (args.size == 1) return listOf("Status", "|- Number of jail: 1", "`- Jail list: sshd")
            if (args[1] != "sshd") hata("${args[1]} adında bir kural yok. Uzaktan giriş servisinin kuralı sshd.")
            return durum()
        }
        if (args.firstOrNull() != "set") hata("fail2ban-client ile status veya set kullan.")
        if (args.getOrNull(1) != "sshd") hata("set’ten sonra kuralın adını yaz: sshd")
        val deger = args.getOrNull(3)
        return when (args.getOrNull(2)) {
            "banip" -> engelle(deger ?: hata("banip’ten sonra engellenecek adresi yaz."))
            "maxretry" -> sinirla(deger?.toIntOrNull() ?: hata("maxretry’dan sonra bir sayı yaz."))
            else -> hata("Bu vakada banip ve maxretry ayarları var.")
        }
    }

    private fun engelle(ip: String): List<String> {
        if (adim < 2) hata("Kimi engelleyeceğini henüz bilmiyorsun. Önce kayıtlardaki adresleri say.")
        return when (ip) {
            SALDIRGAN -> {
                if (adim == 2) adim++
                listOf("1")
            }
            IKINCI -> listOf("1", "→ Bu da engellendi. Saldırgan yine adres değiştirebilir, kalıcı bir kural gerekiyor.")
            ARDA -> hata("Bu adres Arda’nın. Bir kez yanılmış, ardından giriş yapmış. Engel geri alındı.")
            KUTUPHANE -> hata("Bu kütüphane bilgisayarı. İki yanlış deneme insan hatası olabilir. Engel geri alındı.")
            else -> hata("Bu adres kayıtlardaki saldırıyla eşleşmiyor.")
        }
    }

    private fun sinirla(sinir: Int): List<String> {
        if (adim < 5) hata("Kural için erken. Önce sıradaki göreve bak.")
        if (adim == 5) hata("Ece’nin şifresi artık biliniyor. Önce onu değiştir.")
        if (sinir < 3) hata("$sinir çok sıkı. Ece şifresini bir iki kez yanlış yazarsa kendi hesabına giremez.")
        if (sinir > 10) hata("$sinir çok gevşek. Saldırgan her adresten $sinir şifre deneyebilir.")
        esik = sinir
        if (adim == 6) adim++
        return listOf("$sinir")
    }

    private fun durum(): List<String> {
        val engelli = buildList {
            if (adim >= 3) add(SALDIRGAN)
            if (esik > 0) add(IKINCI)
            if (adim >= 8) add(BEN)
        }
        if (adim == 8) adim++
        return listOf(
            "Status for the jail: sshd", "|- Filter",
            "|  |- Total failed: ${kayitlar.count { "Failed password" in it }}", "|  `- File list: /var/log/auth.log",
            "`- Actions", "   |- Currently banned: ${engelli.size}",
            "   `- Banned IP list: ${engelli.joinToString(" ")}"
        )
    }

    private fun passwd(args: List<String>): List<String> {
        if (args.firstOrNull() != "ece") hata("Şifresi bulunan hesap ece. passwd ece yaz.")
        if (adim < 5) hata("Şifreyi değiştirmek için henüz bir neden yok. Önce sıradaki göreve bak.")
        if (adim > 5) hata("Ece’nin şifresi zaten değişti.")
        sifreBekliyor = true
        return listOf("Changing password for ece.", "New password:")
    }

    // Boş metin, seçimin kabul edildiğini gösterir.
    fun sifreSec(sifre: String): String {
        if (!sifreBekliyor || adim != 5) return ""
        when (sifre) {
            SIFRELER[0] -> return "Ad ve yıl. ece2026 kadar kolay, saldırgan bir sonraki yılı da dener."
            SIFRELER[1] -> return "Karışık görünüyor ama çok bilinen bir kalıp: kelime, 123 ve ünlem. Hazır listelerde bulunur."
        }
        sifreBekliyor = false
        adim++
        yaz("passwd: password updated successfully")
        return ""
    }

    // --- Çalıştırma ---

    private fun calis(ad: String, args: List<String>, giris: List<String>?): List<String> = when (ad) {
        "grep" -> grep(args, giris)
        "awk" -> awk(args, giris)
        "sort" -> sort(args, giris)
        "uniq" -> uniq(args, giris)
        "head", "tail" -> kes(ad, args, giris)
        "cat" -> oku(args, giris)
        "wc" -> if (args.firstOrNull() == "-l") listOf("${oku(args.drop(1), giris).size}") else hata("wc -l DOSYA")
        else -> {
            if (giris != null) hata("$ad borudan sonra kullanılamaz. grep, awk, sort, uniq, head, tail veya wc dene.")
            when (ad) {
                "ls" -> dosyalar.keys.toList()
                "whoami" -> listOf("analist")
                "history" -> gecmis.mapIndexed { i, s -> "${i + 1}  $s" }
                "nmap" -> nmap(args)
                "hydra" -> hydra(args)
                "fail2ban-client" -> fail2ban(args)
                "passwd" -> passwd(args)
                "help" -> YARDIM
                else -> hata("$ad: komut bulunamadı. help yaz.")
            }
        }
    }

    private fun incele(satir: String, sonuc: List<String>): List<String> {
        if (adim == 0) {
            if (sonuc.size > 40 && sonuc.all { "Failed password" in it }) adim++
            else if (sonuc.isNotEmpty() && sonuc.all { "Accepted" in it }) return sonuc + "→ Bunlar başarılı girişler. Bize yanlış denemeler lazım."
        } else if (adim == 1) {
            if (sonuc.any { it.trim() == "48 $SALDIRGAN" }) adim++
            else sayimIpucu(satir, sonuc)?.let { return sonuc + it }
        }
        return sonuc
    }

    // Komut çalıştı ama sayım henüz işe yaramıyorsa eksik parçayı söyler.
    private fun sayimIpucu(satir: String, sonuc: List<String>) = when {
        "uniq" !in satir -> null
        sonuc.any { it.endsWith("ssh2") } -> "→ Her satırın saati farklı, hepsi bir kez sayıldı. Önce awk ile yalnızca adresi ayır."
        sonuc.none { it.trim().endsWith(SALDIRGAN) } -> "→ Bu sütunda adres yok. Adres 11. sütunda."
        "-c" !in satir -> "→ Kaç kez geçtiklerini görmek için uniq -c kullan."
        else -> "→ Aynı adres parça parça sayıldı. uniq yalnızca alt alta gelenleri sayar, önce sort kullan."
    }

    private fun yaz(metin: String) {
        ekran = (ekran + metin + "\n").takeLast(9000)
    }

    fun calistir(girdi: String): List<String> {
        val satir = girdi.trim().replace('’', '\'').replace('‘', '\'').replace('“', '"').replace('”', '"')
        if (satir.isEmpty() || bitti) return emptyList()
        if (satir == "clear") {
            ekran = ""
            return emptyList()
        }
        sifreBekliyor = false
        if (gecmis.size == 40) gecmis.removeAt(0)
        gecmis.add(satir.take(240))
        val sonuc = try {
            if (satir.length > 240) hata("Komut en fazla 240 karakter olabilir.")
            var onceki: List<String>? = null
            for (bolum in satir.split('|')) {
                val kelimeler = Regex("""'[^']*'|"[^"]*"|[^\s'"]+""").findAll(bolum).map { it.value.trim('\'', '"') }.toList()
                val ad = kelimeler.firstOrNull() ?: hata("| işaretinin iki yanında da komut olmalı.")
                onceki = calis(if (ad == "sudo") kelimeler.getOrNull(1).orEmpty() else ad, kelimeler.drop(if (ad == "sudo") 2 else 1), onceki)
            }
            incele(satir, onceki.orEmpty()).ifEmpty { listOf("→ Eşleşme yok. Aradığın metni kontrol et.") }
        } catch (e: IllegalArgumentException) {
            listOf("! ${e.message}")
        }
        yaz("${istem(satir)} $satir\n" + sonuc.joinToString("\n"))
        return sonuc
    }

    fun kayit() = JSONObject().put("adim", adim).put("izin", izin).put("esik", esik)
        .put("ekran", ekran).put("gecmis", JSONArray(gecmis)).toString()

    companion object {
        const val SUNUCU = "192.0.2.10"
        const val SALDIRGAN = "203.0.113.50"
        const val ESKI_SIFRE = "ece2026"
        private const val IKINCI = "203.0.113.77"
        private const val ARDA = "192.0.2.41"
        private const val KUTUPHANE = "192.0.2.52"
        private const val BEN = "192.0.2.5"

        val SIFRELER = listOf("ece2027", "Kampus123!", "yagmur-kedi-saat-lamba")
        val IZIN = listOf(
            "TEST İZNİ  /  Kampüs ağ ekibi", "Hedef : $SUNUCU (giris.ada.test)", "Hesap : ece, kendi onayıyla",
            "Süre  : yalnızca bu gece", "İzinsiz bir sistemi denemek suçtur."
        )
        private val LISTE = listOf("123456", "password", "qwerty", "111111", "sifre123", "ada1234",
            "kampus", "merhaba", "ece123", "ece2025", ESKI_SIFRE, "iloveyou")
        private val YARDIM = listOf(
            "ls   cat DOSYA         Dosyalara bak", "grep \"METİN\" DOSYA     Satırları süz", "awk '{print \$N}'        N. sütunu al",
            "sort   uniq -c         Sırala, tekrarları say", "nmap -sV ADRES         Açık kapıları gör",
            "hydra -l -P ssh://     İzinli şifre testi", "fail2ban-client        Saldırgan adresleri engelle",
            "passwd HESAP           Şifreyi değiştir", "clear   history"
        )

        // Saldırı araçları analistin Kali’sinde, kayıt ve savunma araçları sunucuda çalışır.
        fun istem(komut: String) = if (komut.substringBefore(' ') in listOf("nmap", "hydra")) "kali$" else "giris#"

        private const val HYDRA = "hydra -V -l ece -P liste.txt ssh://$SUNUCU"
        private val HYDRA_PARCALARI = listOf(
            "-P liste.txt" to "-P, sırayla denenecek şifrelerin dosyası.",
            "hydra" to "Bir şifre listesini giriş servisinde deneyen araç.",
            "-l arda" to "-l, denenecek hesabın adı. Arda bu teste izin verdi mi?",
            "ssh://$SUNUCU" to "Denenecek servis ve sunucu.",
            "-l ece" to "-l, denenecek hesabın adı.",
            "-V" to "Her denemeyi ekrana yazar."
        )

        val ADIMLAR = listOf(
            KapiAdimi(true, "Telefonuma giriş uyarıları yağıyor. Ben hiçbir şey denemedim!",
                "Yanlış giriş denemelerini bul",
                "auth.log, sunucudaki her giriş denemesini tutar. Yanlış şifre satırlarında “Failed password” yazar.",
                "grep önce aranacak metni, sonra dosyayı ister. Metinde boşluk varsa tırnak gerekir.",
                "grep \"Failed password\" auth.log", listOf(
                    "auth.log" to "Sunucunun giriş kayıtları.", "\"Accepted\"" to "Başarılı girişlerin satırlarında yazar.",
                    "grep" to "Bir metnin geçtiği satırları seçer.", "\"Failed password\"" to "Yanlış şifre denemelerinin satırlarında yazar.")),
            KapiAdimi(false, "Bir sürü yanlış deneme var. Hepsi aynı yerden mi geliyor?",
                "Hangi adres kaç kez denemiş?",
                "Adres her satırın 11. sütununda. Onu ayır, aynı adresleri yan yana getir ve say. | her çıktıyı sonraki komuta aktarır.",
                "Sıra şöyle: grep satırları seçer, awk adresi alır, sort aynı adresleri alt alta getirir, uniq -c sayar.",
                "grep \"Failed password\" auth.log | awk '{print \$11}' | sort | uniq -c", listOf(
                    "| uniq -c" to "Alt alta gelen aynı satırları birleştirir ve sayar.", "| sort" to "Satırları sıralar, aynı olanlar alt alta gelir.",
                    "grep \"Failed password\" auth.log" to "Az önceki süzme.", "| awk '{print \$9}'" to "9. sütunu alır. Orada hesabın adı var.",
                    "| awk '{print \$11}'" to "11. sütunu alır. Orada adres var.")),
            KapiAdimi(false, "Tek adresten bir dakikada 48 deneme! Bir program şifreleri sırayla deniyor. Buna kaba kuvvet (brute force) denir.",
                "Saldıran adresi engelle",
                "fail2ban sunucuyu koruyan bir araç. sshd uzaktan giriş kuralının adı, banip ise verdiğin adresi engeller.",
                "Bir iki yanlış deneme insan hatası olabilir. Sayım çıktısında en büyük sayının yanındaki adresi kullan.",
                "fail2ban-client set sshd banip $SALDIRGAN", listOf(
                    ARDA to "1 yanlış denemesi var.", "fail2ban-client set sshd" to "Uzaktan giriş kuralının bir ayarını değiştirir.",
                    SALDIRGAN to "48 yanlış denemesi var.", "banip" to "Sonraki adresi engeller.", KUTUPHANE to "2 yanlış denemesi var.")),
            KapiAdimi(false, "Engelledik ama şimdi de $IKINCI deniyor. Adres değiştirmiş. Sunucumuza bir de onun gözünden bakalım.",
                "Sunucunun açık kapılarını gör",
                "nmap bir sunucuda hangi kapıların (port) açık olduğunu gösterir. Bizim sunucumuzun adresi $SUNUCU.",
                "-sV, açık kapının arkasındaki programı ve sürümünü de yazar. En sona sunucunun adresi gelir.",
                "nmap -sV $SUNUCU", listOf(
                    SUNUCU to "Kampüsün giriş sunucusu. Test iznimiz var.", "-sV" to "Çalışan programı ve sürümünü de gösterir.",
                    IKINCI to "Saldırganın adresi. Burayı taramak için iznin yok.", "nmap" to "Açık kapıları bulan araç.")),
            KapiAdimi(false, "22 numaralı kapı, yani SSH herkese açık. Ece’nin şifresi dayanır mı? İznimiz var, saldırgandan önce biz deneyelim.",
                "Ece’nin şifresini izinli test et",
                "hydra, listedeki şifreleri sırayla dener. Hesabı, şifre listesini ve hedefi ister. İzni okumak için: cat izin.txt",
                "Küçük -l tek bir hesap, büyük -P bir şifre dosyası alır. Hedef ssh:// ile başlar.",
                HYDRA, HYDRA_PARCALARI),
            KapiAdimi(true, "Şifrem on bir denemede mi bulundu? Hemen değiştirelim!",
                "Ece’nin şifresini değiştir",
                "passwd bir hesabın şifresini değiştirir. Komutu çalıştırınca yeni şifreyi birlikte seçeceksiniz.",
                "passwd’den sonra hesabın adını yaz. Şifrede uzunluk ve rastgelelik, bilinen kalıplardan daha değerlidir.",
                "passwd ece", listOf("arda" to "Arda’nın şifresi bulunmadı.", "passwd" to "Şifre değiştirir.", "ece" to "Şifresi bulunan hesap.")),
            KapiAdimi(false, "Şifre güçlendi ama saldırganın deneme hakkı hâlâ sınırsız.",
                "Deneme hakkını sınırla",
                "maxretry, bir adresin kaç yanlıştan sonra kendiliğinden engelleneceğini belirler. Ece de arada bir yanılabilir.",
                "1 olursa Ece ilk hatasında dışarıda kalır, 100 olursa saldırgana çok hak verirsin. Arada bir sayı seç.",
                "fail2ban-client set sshd maxretry 5", listOf(
                    "100" to "Yüz yanlış denemeye izin verir.", "maxretry" to "İzin verilen yanlış deneme sayısı.",
                    "1" to "İlk yanlışta engeller.", "fail2ban-client set sshd" to "Uzaktan giriş kuralının bir ayarını değiştirir.",
                    "5" to "Beş yanlıştan sonra engeller.")),
            KapiAdimi(false, "Kural hazır. Çalıştığını nereden bileceğiz? Aynı saldırıyı bir daha dene.",
                "Savunmayı aynı komutla sına",
                "Bir savunmayı kurmak yetmez, denemek gerekir. Az önceki hydra komutunu tekrar çalıştır.",
                "Yukarı ok veya ↑ düğmesi önceki komutlarını getirir.",
                HYDRA, HYDRA_PARCALARI),
            KapiAdimi(false, "Bu kez yarıda kesildi! Kimler engellenmiş, son bir kez bakalım.",
                "Engellenen adresleri kontrol et",
                "fail2ban-client status, bir kuralın kaç deneme gördüğünü ve kimleri engellediğini listeler.",
                "status’tan sonra kuralın adını yaz: sshd",
                "fail2ban-client status sshd", listOf(
                    "sshd" to "Uzaktan giriş kuralı.", "fail2ban-client" to "fail2ban’e komut gönderir.", "status" to "Kuralın durumunu gösterir."))
        )

        fun yukle(veri: String?): KapiVakasi {
            if (veri == null) return KapiVakasi()
            return try {
                val json = JSONObject(veri)
                KapiVakasi().apply {
                    adim = json.getInt("adim").coerceIn(0, ADIMLAR.size)
                    izin = json.optBoolean("izin")
                    esik = json.optInt("esik").takeIf { it in 3..10 } ?: if (adim > 6) 5 else 0
                    ekran = json.optString("ekran")
                    json.optJSONArray("gecmis")?.let { a -> repeat(minOf(a.length(), 40)) { gecmis.add(a.optString(it)) } }
                }
            } catch (_: JSONException) { KapiVakasi() }
        }
    }
}
