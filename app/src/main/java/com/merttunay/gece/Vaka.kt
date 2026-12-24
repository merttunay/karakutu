package com.merttunay.gece

import kotlin.random.Random

enum class Mod(val komut: String, val baslik: String, val tur: String) {
    EGITIM("lab", "Sahte Burs", "Eğitim"),
    GECE("gece", "Gece Oturumu", "Puanlı"),
    BURS("yeni", "Sahte Burs", "Puanlı")
}

class Vaka(val mod: Mod, val tohum: Int = if (mod == Mod.EGITIM) 2026 else Random.nextInt()) {
    private val kura = Random(tohum)
    val gece = if (mod == Mod.GECE) GeceOturumu(kura) else null
    val no = if (mod == Mod.EGITIM) 101 else kura.nextInt(102, 990)
    val dizin = "/home/analist/vaka-$no"
    val alan = listOf("ada-burs.test", "ada.test.form.test", "bursada.test", "ada-kayit.test").random(kura)
    private val makineler = (11..18).map { "LAB-$it" }.shuffled(kura)
    private val adresler = (21..28).map { "192.0.2.$it" }
    private val hedef = kura.nextInt(makineler.size)
    val cihaz = makineler[hedef]
    val ip = adresler[hedef]
    val belgeler = listOf("liste.pdf", "form.pdf", "ek.pdf", "kayit.pdf").shuffled(kura)
    val belge = belgeler[0]
    val cevaplar = gece?.cevaplar ?: listOf(alan, cihaz, belge)
    val basliklar = gece?.basliklar ?: listOf("Sahte alan adı", "Kaynak cihaz", "Gizli belge")
    val mesajlar = gece?.mesajlar ?: listOf(
        if (mod == Mod.EGITIM) "Ece › Burs Ofisi’ne sordum, $alan onların değilmiş. Az kalsın ben de dolduracaktım."
        else "Burs Ofisi › $alan bize ait değil. Formu öğrencilere biz göndermedik.",
        "Ağ ekibi › $ip adresi $cihaz ile eşleşiyor. DNS kaydı tek başına dosya gönderildiğini göstermez.",
        "Öğrenci İşleri › $belge gizli bir belge. Bir görevlimiz formu gerçek sanıp başvuru evrakı diye yüklemiş."
    )
    val posta = listOf(
        "Date: 20 Dec 2026 21:40:00 +0300",
        "From: Burs Ofisi <burs@ada.test>",
        "Subject: Burs onayı",
        "",
        "Başvurunu bu gece onayla.",
        "Form: https://$alan/onay",
        "Yardım: https://destek.ada.test"
    )
    val cihazlar = listOf("ip,cihaz") + adresler.mapIndexed { i, adres -> "$adres,${makineler[i]}" }
    // Okun solu soruyu soran bilgisayar, sağı okulun DNS sunucusu.
    val paketler = adresler.mapIndexed { i, adres ->
        val hedefAlan = if (i == hedef) alan else listOf("posta.ada.test", "ders.ada.test", "destek.ada.test").random(kura)
        "$adres -> 192.0.2.1 DNS Standard query A $hedefAlan"
    }.shuffled(kura).mapIndexed { i, satir -> "${i+1}  $satir" }
    val gonderilen = belgeler.take(2)
    val aktarim = (gonderilen.map { cihaz to it } + listOf(
        makineler[(hedef+1)%8] to belgeler[2],
        makineler[(hedef+3)%8] to belgeler[3]
    )).shuffled(kura).mapIndexed { i, kayit ->
        val sunucu = if (kayit.first == cihaz) alan else "ders.ada.test"
        "21:4${i+2}:10 ${kayit.first} POST $sunucu/${kayit.second} 200"
    }
    val metinler = gece?.dosyalar ?: mapOf("burs.eml" to posta, "cihazlar.csv" to cihazlar, "aktarim.log" to aktarim)
    val dosyalar = if (gece == null) (metinler.keys + "dns.pcap" + belgeler).sorted() else metinler.keys.sorted()

    fun meta(ad: String): Map<String, String> {
        val gizli = ad == belge || ad == belgeler[2]
        return linkedMapOf(
            "File Name" to ad,
            "File Type" to "PDF",
            "Author" to if (gizli) "Öğrenci İşleri" else "Tanıtım",
            "Subject" to if (gizli) "GIZLI" else "GENEL",
            "Page Count" to "1"
        )
    }
}
