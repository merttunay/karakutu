package com.merttunay.gece

import kotlin.random.Random

class GeceOturumu(kura: Random) {
    private val ad = listOf("deniz", "ece", "arda", "mert").random(kura)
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

    val ogrenci = ad.replaceFirstChar { it.uppercase() }
    val cevaplar = listOf(cihaz, oturum, silinen)
    val basliklar = listOf("Şüpheli cihaz", "Oturum kodu", "Silinen dosya")
    val mesajlar = listOf(
        "$ogrenci › $cihaz mı? Ben $normal başındaydım.",
        "Laboratuvar › Aynı cihazda iki farklı hesap var. 02:13’te açılan oturumun kodu $oturum.",
        "$ogrenci › Evet, kaybolan dosya $silinen. Hesabım hâlâ orada açık mı?"
    )
    val dosyalar = mapOf(
        "ihbar.txt" to listOf("Hesap: $ad", "Yalnızca $normal cihazını kullandım.", "02:10'da projeyi kaydettim. Sonra dosyam kayboldu."),
        "giris.log" to listOf(
            "01:48 $ad OK $normal",
            "02:05 elif OK $cihaz",
            "02:11 $ad FAIL $ret",
            "02:13 $ad OK $cihaz",
            "02:17 $ad FAIL $ret"
        ),
        "oturum.csv" to listOf(
            "saat,hesap,cihaz,kod",
            "01:48,$ad,$normal,${kodlar[2]}",
            "02:05,elif,$cihaz,${kodlar[1]}",
            "02:13,$ad,$cihaz,$oturum"
        ),
        "islem.log" to listOf(
            "02:06 ${kodlar[1]} DELETE ${belgeler[2]}",
            "02:12 ${kodlar[2]} READ $silinen",
            "02:14 $oturum READ ${belgeler[1]}",
            "02:15 $oturum DELETE $silinen"
        ),
        "durum.log" to listOf("${kodlar[1]} CLOSED", "${kodlar[2]} ACTIVE", "$oturum $durum").shuffled(kura)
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
            add("02.05   elif hesabıyla $cihaz üzerinden giriş yapıldı.")
            add("02.10   $ogrenci projeyi kaydettiğini bildirdi.")
            add("02.13   $ad hesabıyla aynı bilgisayarda yeni bir giriş var.")
        }
        if (bulgu >= 2) add("02.13   Bu girişe $oturum kodu verildi.")
        if (bulgu >= 3) add("02.15   $oturum oturumunda $silinen silindi.")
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
        "Öğrencinin ihbarını oku", "Giriş kayıtlarını süz", "Hangi giriş şüpheli?",
        "Oturum tablosunu incele", "02:13’te hangi oturum açıldı?", "Oturumdaki işlemleri bul",
        "Hangi dosya silindi?", "Oturum hâlâ açık mı?", "Nasıl müdahale edersin?"
    )
    val anlatim = listOf(
        "Bir öğrenci gece bir dosyasının kaybolduğunu bildirdi. Önce kendi kullandığı cihazı öğren.",
        "grep ile $ad hesabının satırlarını bul. OK başarılı, FAIL başarısız giriş demek.",
        "$normal öğrencinin kendi cihazı. Başka bir cihazdan yapılan başarılı girişi seç.",
        "Cihazda iki farklı hesap var. Cihazın oturumlarını yan yana getir.",
        "Hesap ve saati kontrol et. Her oturumun S- ile başlayan ayrı bir kodu var.",
        "Seçtiğin kodla işlem günlüğünü süz. Böylece başka kullanıcıların işlemlerini elersin.",
        "READ dosyanın okunduğunu, DELETE silindiğini gösterir. Silinen dosyayı seç.",
        "Müdahale etmeden önce güncel durumu kontrol et. Öğrencinin kendi oturumunu açık bırak.",
        "ACTIVE açık, CLOSED kapalı demek. Yalnızca açık oturumu kapat. Zaten kapalıysa raporla."
    )
    val ipuclari = listOf(
        "cat bir metin dosyasını açar. Hesap adını ve LAB numarasını aklında tut.",
        "grep sonrasında önce hesap adı, sonra dosya adı gelir. Saatler solda.",
        "İki başarısız deneme dikkati dağıtıyor. 02:10 sonrasındaki OK satırına bak.",
        "Virgülle ayrılmış sütunlar sırasıyla saat, hesap, cihaz ve oturum kodu.",
        "02:13 satırının en sonundaki kodu seç. Diğer oturum başka bir kullanıcıya ait.",
        "Aynı cihazda farklı hesaplar var. Oturum kodu tek bir girişi izler.",
        "Sadece 02:15 satırındaki işlemi incele. Son sütun dosya adı.",
        "Oturumun açıldığı saat, şu anda açık olup olmadığını söylemez.",
        "Bulduğun kodun yanındaki durumu kontrol et. ACTIVE için kapat, CLOSED için rapor kullan."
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
        belgeler[2] -> "02:06’daki silme başka bir oturuma ait. Oturum kodlarını karşılaştır."
        else -> "Kayıtlarla eşleşmedi. İpucu ile kontrol et."
    }

    fun karar(komut: String) = if (acik) komut == "kapat $oturum" else komut == "rapor"

    fun ozet() = listOf(
        "02:13  $ad • $cihaz • $oturum",
        "02:15  $silinen silindi.",
        if (acik) "+ $oturum kapatıldı." else "+ $oturum zaten kapalıydı. Olay raporlandı.",
        "Öğrencinin kendi oturumu korundu.",
        "Kayıtlar oturumu gösteriyor. Klavyeyi kimin kullandığı belirsiz.",
        "Kurtarma için yedekleri kontrol et.",
        "Burs olayıyla bağlantı gösteren bir kayıt yok."
    )
}
