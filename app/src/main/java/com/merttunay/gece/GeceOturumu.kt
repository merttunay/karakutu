package com.merttunay.gece

import kotlin.random.Random

class GeceOturumu(kura: Random) {
    // Liste dört kişilik kalır, böylece eski kayıtlardaki öğrenciler değişmez. İkinci sırada önceden Ece vardı.
    private val ad = listOf("deniz", "deniz", "arda", "mert").random(kura)
    private val lablar = (11..18).shuffled(kura).take(3).map { "LAB-$it" }
    private val normal = lablar[0]
    private val cihaz = lablar[1]
    private val ret = lablar[2]
    private val kodlar = (21..89).shuffled(kura).take(3).map { "S-$it" }
    private val oturum = kodlar[0]
    private val belgeler = listOf("taslak.zip", "rapor.pdf", "sunum.odp").shuffled(kura)
    private val silinen = belgeler[0]
    private val acik = kura.nextBoolean()
    private val durum = if (acik) "ACTIVE" else "CLOSED"

    // Kalabalık kayıtlar için iki oturum daha. Ayrı kura, eski kayıtlardaki vakanın cevaplarını değiştirmez.
    private val ekKura = Random(kodlar.joinToString().hashCode())
    private val ekKodlar = (21..89).map { "S-$it" }.filter { it !in kodlar }.shuffled(ekKura).take(2)
    private val ekLablar = (11..18).map { "LAB-$it" }.filter { it !in lablar }.shuffled(ekKura).take(2)

    val ogrenci = ad.replaceFirstChar { it.uppercase() }
    val cevaplar = listOf(cihaz, oturum, silinen)
    val basliklar = listOf("Şüpheli cihaz", "Oturum kodu", "Silinen dosya")
    val mesajlar = listOf(
        "$ogrenci › $cihaz mı? Ben $normal başındaydım.",
        "Laboratuvar › Aynı cihazda iki farklı hesap var. 02:13’te açılan oturumun kodu $oturum.",
        "$ogrenci › Evet, kaybolan dosya $silinen. Üç haftadır üzerinde çalışıyorduk. Hesabım hâlâ orada açık mı?"
    )
    val dosyalar = mapOf(
        "ihbar.txt" to listOf("Hesap: $ad", "Yalnızca $normal cihazını kullandım.", "02:10'da projeyi kaydettim. Sonra dosyam kayboldu.", "Ece'yle turnuva projemizdi. Teslim sabah 09:00'da."),
        "giris.log" to listOf(
            "01:48 $ad OK $normal",
            "01:52 kerem OK ${ekLablar[0]}",
            "02:04 zeynep OK ${ekLablar[1]}",
            "02:05 elif OK $cihaz",
            "02:11 $ad FAIL $ret",
            "02:13 $ad OK $cihaz",
            "02:17 $ad FAIL $ret"
        ),
        "oturum.csv" to listOf(
            "saat,hesap,cihaz,kod",
            "01:48,$ad,$normal,${kodlar[2]}",
            "01:52,kerem,${ekLablar[0]},${ekKodlar[0]}",
            "02:04,zeynep,${ekLablar[1]},${ekKodlar[1]}",
            "02:05,elif,$cihaz,${kodlar[1]}",
            "02:13,$ad,$cihaz,$oturum"
        ),
        "islem.log" to listOf(
            "01:50 ${kodlar[2]} READ ${belgeler[1]}",
            "01:56 ${ekKodlar[0]} READ odev.docx",
            "02:03 ${ekKodlar[0]} DELETE odev.docx",
            "02:06 ${kodlar[1]} DELETE ${belgeler[2]}",
            "02:08 ${ekKodlar[1]} READ poster.png",
            "02:09 ${kodlar[1]} READ notlar.txt",
            "02:10 ${kodlar[2]} WRITE $silinen",
            "02:13 ${ekKodlar[1]} DELETE poster.png",
            "02:14 $oturum READ ${belgeler[1]}",
            "02:15 $oturum DELETE $silinen",
            "02:15 ${ekKodlar[0]} READ veri.csv",
            "02:16 ${ekKodlar[1]} DELETE eski.zip"
        ),
        "durum.log" to listOf("${kodlar[1]} CLOSED", "${kodlar[2]} ACTIVE", "$oturum $durum").shuffled(kura) +
            listOf("${ekKodlar[0]} ACTIVE", "${ekKodlar[1]} CLOSED")
    )

    private val kanitlar = listOf(
        "ihbar.txt" to "Yalnızca $normal",
        "giris.log" to "$ad OK $cihaz",
        "oturum.csv" to "$ad,$cihaz,$oturum",
        "islem.log" to "$oturum DELETE $silinen",
        "durum.log" to "$oturum $durum"
    )

    fun kanitSatiri(i: Int) = when (i) {
        0 -> dosyalar.getValue("giris.log").first { "$ad OK $cihaz" in it }
        1 -> dosyalar.getValue("oturum.csv").first { it.endsWith(",$oturum") }
        else -> dosyalar.getValue("islem.log").first { "$oturum DELETE" in it }
    }

    fun zamanCizelgesi(bulgu: Int) = buildList {
        if (bulgu >= 1) {
            add("02:05   elif hesabıyla $cihaz üzerinden giriş yapıldı.")
            add("02:10   $ogrenci projeyi " + if (bulgu >= 3) "kaydetti. İşlem kaydındaki WRITE satırı bunu doğruluyor." else "kaydettiğini bildirdi.")
            add("02:13   $ad hesabıyla aynı bilgisayarda yeni bir giriş var.")
        }
        if (bulgu >= 2) add("02:13   Bu girişe $oturum kodu verildi.")
        if (bulgu >= 3) add("02:15   $oturum oturumunda $silinen silindi.")
    }

    fun incele(satirlar: List<String>, kaynak: List<String>, kanit: MutableSet<String>) {
        kanitlar.forEach { (dosya, iz) ->
            if (dosya in kaynak && satirlar.any { iz in it }) kanit.add(dosya)
        }
    }

    fun adim(bulundu: BooleanArray, kanit: Set<String>) = when {
        "ihbar.txt" !in kanit -> 0
        "giris.log" !in kanit -> 1
        !bulundu[0] -> 2
        "oturum.csv" !in kanit -> 3
        !bulundu[1] -> 4
        "islem.log" !in kanit -> 5
        !bulundu[2] -> 6
        "durum.log" !in kanit -> 7
        else -> 8
    }

    val dersler = listOf(
        "Öğrencinin ihbarını oku", "Şüpheli girişi ara", "Hangi giriş şüpheli?",
        "Bu girişin oturum kodunu ara", "02:13’te hangi oturum açıldı?", "Bu oturumda ne yapılmış?",
        "Şüpheli oturumda hangi dosya silindi?", "Oturum hâlâ açık mı?", "Nasıl müdahale edersin?"
    )
    val anlatim = listOf(
        "Bir öğrenci gece bir dosyasının kaybolduğunu bildirdi. Önce ne anlattığını öğren.",
        "$ogrenci yalnızca $normal bilgisayarını kullandığını söylüyor. Hesabına başka bir bilgisayardan girilmiş olabilir mi?",
        "$normal öğrencinin kendi cihazı. OK başarılı, FAIL başarısız giriş demek. Şüpheli girişin cihazını seç.",
        "$cihaz cihazını aynı gece başka biri de kullanmış. Şüpheli girişe hangi kod verilmiş?",
        "Hesap ve saati kontrol et. Her oturumun S- ile başlayan ayrı bir kodu var.",
        "Şüpheli oturumun kodu $oturum. Bu oturumda dosyalara ne olmuş? Kayıt uzun, hepsini okumak zorunda değilsin.",
        "READ okundu, WRITE kaydedildi, DELETE silindi demek. Yalnızca $oturum satırlarına bak.",
        "Müdahale etmeden önce $oturum oturumunun güncel durumunu öğren.",
        "ACTIVE açık, CLOSED kapalı demek. Yalnızca açık oturumu kapat. Zaten kapalıysa raporla."
    )

    // Önce hangi kayda bakılacağı, sonra nasıl aranacağı. Karar adımlarında tek ipucu var.
    val ipuclari = listOf(
        listOf("Öğrencinin anlattıkları ihbar.txt dosyasında.",
            "cat bir metin dosyasını açar. Bir boşluk bırakıp dosya adını ekle."),
        listOf("Kimin, ne zaman, hangi cihazdan girdiği giris.log dosyasında yazar.",
            "grep sonrasında önce aradığın değer, sonra dosya adı gelir. İhbardaki hesap adını arayabilirsin."),
        listOf("FAIL satırları birinin denediğini gösterir ama oturum açmaz. 02:10 sonrasında içeri giren OK satırını bul."),
        listOf("Her girişin kodu oturum.csv dosyasında. Sütunlar sırasıyla saat, hesap, cihaz ve oturum kodu.",
            "Kaydettiğin cihaz adını ararsan o cihazda açılan oturumlar yan yana gelir."),
        listOf("02:13 satırının en sonundaki kodu seç. Diğer oturum başka bir kullanıcıya ait."),
        listOf("Dosyalarla yapılan işlemler islem.log dosyasında tutulur.",
            "Aynı cihazda farklı hesaplar var. Oturum kodunu ararsan yalnızca o girişin işlemleri kalır."),
        listOf("Şüpheli oturumun DELETE satırını bul. Son sütun dosya adı."),
        listOf("Oturumların son durumu durum.log dosyasında. Açıldığı saat, şu anda açık olup olmadığını söylemez.",
            "Aynı oturum kodunu bu kez durum kaydında ara."),
        listOf("Bulduğun kodun yanındaki durumu kontrol et. ACTIVE için oturumu kapat, CLOSED için olayı raporla.")
    )

    fun oneriler(adim: Int) = when (adim) {
        0 -> listOf("cat ihbar.txt")
        1 -> listOf("grep $ad giris.log")
        2 -> lablar.sorted().map { "bulgu $it" }
        3 -> listOf("grep $cihaz oturum.csv")
        4 -> kodlar.take(2).sorted().map { "bulgu $it" }
        5 -> listOf("grep $oturum islem.log")
        6 -> belgeler.sorted().map { "bulgu $it" }
        7 -> listOf("grep $oturum durum.log")
        else -> listOf("kapat $oturum", "rapor")
    }

    fun hata(deger: String) = when (deger.lowercase()) {
        normal.lowercase() -> "Öğrenci bu cihazı kullandığını söyledi."
        ret.lowercase() -> "FAIL girişin reddedildiğini gösteriyor. Oturum açılmadı."
        kodlar[1].lowercase() -> "Bu oturum başka bir kullanıcıya ait. Hesap adını kontrol et."
        kodlar[2].lowercase() -> "Bu, öğrencinin kendi bilgisayarındaki oturum."
        belgeler[1] -> "Bu oturumda dosya yalnızca okundu. DELETE satırına bak."
        "odev.docx", "poster.png", "eski.zip" -> "Bu dosyayı başka bir oturum sildi. Şüpheli oturumun koduna bak."
        in ekKodlar.map { it.lowercase() }, in ekLablar.map { it.lowercase() } -> "Bu, olayla ilgisi olmayan başka bir kullanıcı."
        belgeler[2] -> "02:06’daki silme başka bir oturuma ait. Oturum kodlarını karşılaştır."
        else -> "Kayıtlarla eşleşmedi. İpucu ile kontrol et."
    }

    fun karar(komut: String) = if (acik) komut == "kapat $oturum" else komut == "rapor"

    fun ozet() = listOf(
        "02:13  $ad • $cihaz • $oturum",
        "02:15  $silinen silindi.",
        if (acik) "+ $oturum kapatıldı." else "+ $oturum zaten kapalıydı. Olay raporlandı.",
        "Şifre hemen değişmeli, yoksa aynı kişi yeniden girebilir.",
        "Öğrencinin kendi oturumu korundu.",
        "Kayıtlar oturumu gösteriyor. Klavyeyi kimin kullandığı belirsiz.",
        "Kurtarma için yedekleri kontrol et.",
        "Şifrenin nasıl ele geçtiği henüz bilinmiyor."
    )
}
