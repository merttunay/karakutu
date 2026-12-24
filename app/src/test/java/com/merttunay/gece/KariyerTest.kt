package com.merttunay.gece

import org.junit.Test

class KariyerTest {
    private fun cozum(v: Vaka): List<String> {
        val (a, b, c) = v.cevaplar
        val gece = v.gece
        return if (gece == null) listOf(
            "cat burs.eml", "bulgu $a", "tshark -r dns.pcap | grep $a",
            "grep ${v.ip} cihazlar.csv", "bulgu $b", "grep $b aktarim.log",
            "exiftool -Subject *.pdf", "bulgu $c", "izole $b"
        ) else listOf(
            "cat ihbar.txt", "cat giris.log", "bulgu $a", "grep $a oturum.csv",
            "bulgu $b", "grep $b islem.log", "bulgu $c", "grep $b durum.log",
            if ("$b ACTIVE" in gece.dosyalar.getValue("durum.log")) "kapat $b" else "rapor"
        )
    }

    @Test fun onerilerSorguyuHazirlarKarariOyuncuyaBirakir() {
        for (mod in Mod.entries) repeat(10) { tohum ->
            val oyun = Terminal(Vaka(mod, tohum))
            for ((adim, komut) in cozum(oyun.vaka).withIndex()) {
                val once = oyun.kayit().toString()
                val karar = komut.substringBefore(' ') in listOf("bulgu", "izole", "kapat", "rapor")
                if (karar || komut == "cat burs.eml") {
                    check(oyun.komutOnerisi("") == null)
                    oyun.calistir(komut)
                } else {
                    if (mod == Mod.GECE) {
                        // Hazır komut ancak istenince görünür. Test her adımda baştan başlar.
                        check(oyun.komutOnerisi("") == null)
                        oyun.calistir(komut)
                        check(oyun.adim == adim + 1)
                        continue
                    }
                    var metin = ""
                    repeat(3) {
                        val oneri = checkNotNull(oyun.komutOnerisi(metin))
                        metin = oneri.yeniMetin ?: metin
                    }
                    check(oyun.komutOnerisi(metin)?.yeniMetin == null)
                    check(metin == oyun.oneriler.single())
                    check(oyun.kayit().toString() == once)
                    oyun.calistir(metin)
                }
                check(oyun.adim == adim + 1)
            }
            check(oyun.bitti && oyun.puan == 1000 && oyun.komutOnerisi("") == null)
        }
    }

    @Test fun gorselDnsAdimiYalnizcaEgitimdeAcilir() {
        for (mod in listOf(Mod.EGITIM, Mod.BURS)) {
            val oyun = Terminal(Vaka(mod))
            val komutlar = cozum(oyun.vaka)
            check(!oyun.dnsAdimi)
            komutlar.take(2).forEach { oyun.calistir(it) }
            check(oyun.dnsAdimi == (mod == Mod.EGITIM))
            oyun.calistir(komutlar[2])
            check(!oyun.dnsAdimi && oyun.adim == 3)
        }
    }

    @Test fun eksikKomutDuzeltilebilirVeOneriSiraylaIlerler() {
        val profil = Kariyer()
        val k = profil.baslat(Mod.BURS)
        val v = k.oyun.vaka
        cozum(v).take(3).forEach { profil.calistir(k, it) }
        for (komut in listOf("grep", "grep ${v.ip}", "grep yok cihazlar.csv", "grepp ${v.ip}")) {
            profil.calistir(k, komut)
            check(k.taslak == komut && k.oyun.hata == 0 && k.oyun.adim == 3)
        }
        val ip = k.oyun.komutOnerisi("  grep ")!!.yeniMetin!!
        check(ip.trim() == "grep ${v.ip}")
        val komut = k.oyun.komutOnerisi(ip)!!.yeniMetin!!
        check(komut == "grep ${v.ip} cihazlar.csv")
        profil.calistir(k, komut)
        check(k.taslak.isEmpty() && k.oyun.adim == 4)
        profil.calistir(k, "bulgu ${v.ip}")
        check(k.taslak.isEmpty() && k.oyun.hata == 1)
    }

    @Test fun taslaklarAyriSaklanirVeEskiKayitAcilir() {
        val profil = Kariyer()
        val burs = profil.baslat(Mod.BURS)
        burs.taslak = "grep "
        profil.baslat(Mod.GECE).taslak = "cat ih"
        val yeni = Kariyer.yukle(profil.kayit())
        check(yeni.baslat(Mod.BURS).taslak == "grep ")
        check(yeni.baslat(Mod.GECE).taslak == "cat ih")
        check(yeni.baslat(Mod.GECE, true).taslak.isEmpty())
        val eski = org.json.JSONObject(profil.kayit())
        eski.getJSONArray("oturumlar").getJSONObject(0).remove("taslak")
        val devam = Kariyer.yukle(eski.toString()).baslat(Mod.BURS)
        check(devam.taslak.isEmpty() && devam.ekran == burs.ekran && devam.oyun.vaka.no == burs.oyun.vaka.no)
    }

    @Test fun bolumSirasiTekrarDenemelerindenEtkilenmez() {
        val profil = Kariyer()
        fun coz(mod: Mod) {
            val k = profil.baslat(mod)
            cozum(k.oyun.vaka).forEach { profil.calistir(k, it) }
        }
        val tumu = AgBolumu.entries.toSet()
        coz(Mod.BURS)
        check(profil.siradaki(tumu) == NobetBolumu.BURS)
        coz(Mod.EGITIM)
        check(profil.siradaki(tumu) == NobetBolumu.GECE)
        coz(Mod.GECE)
        profil.baslat(Mod.GECE)
        profil.baslat(Mod.EGITIM)
        val devam = Kariyer.yukle(profil.kayit())
        check(devam.siradaki(setOf(AgBolumu.ARACI)) == NobetBolumu.IKIZ)
        check(devam.siradaki(setOf(AgBolumu.IKIZ)) == NobetBolumu.ARACI)
        check(devam.siradaki(tumu) == NobetBolumu.SON_IZ)
    }

    @Test fun defterSadeceKaydedilenBulgulariGosterir() {
        for (mod in Mod.entries) {
            val profil = Kariyer()
            val oturum = profil.baslat(mod)
            val oyun = oturum.oyun
            for (komut in cozum(oyun.vaka)) {
                val once = profil.kayit()
                val liste = oyun.bulguListesi()
                check(liste.size == 3 && profil.kayit() == once)
                for (i in liste.indices) {
                    check(oyun.vaka.basliklar[i] in liste[i])
                    check((oyun.vaka.cevaplar[i] in liste[i]) == oyun.bulundu[i])
                    check((oyun.vaka.mesajlar[i] in liste[i]) == oyun.bulundu[i])
                }
                profil.calistir(oturum, komut)
            }
            check(oyun.bulguListesi().all { it.startsWith("✓") })
        }
    }

    @Test fun mesajYalnizcaYeniBulguIcinGelir() {
        for (mod in Mod.entries) {
            val oyun = Terminal(Vaka(mod))
            val vaka = oyun.vaka
            val mesaj = vaka.mesajlar.first()
            val cevap = "bulgu ${vaka.cevaplar.first()}"
            check(mesaj !in oyun.calistir(cevap).joinToString())
            for (komut in cozum(vaka).takeWhile { it != cevap }) oyun.calistir(komut)
            check(mesaj !in oyun.calistir("bulgu hatali").joinToString())
            check(mesaj in oyun.calistir(cevap).joinToString())
            check(mesaj !in oyun.calistir(cevap).joinToString())
            oyun.calistir("clear")
            val devam = Terminal.yukle(oyun.kayit())
            check(mesaj in devam.calistir("gorev").joinToString())
            check(devam.sayi == 1)
        }
    }

    @Test fun baskaOturumunSilmeIslemiAciklanir() {
        val vaka = Vaka(Mod.GECE)
        val oyun = Terminal(vaka)
        for (komut in cozum(vaka).take(6)) oyun.calistir(komut)
        val dosya = vaka.metinler.getValue("islem.log").first { it.startsWith("02:06") }.substringAfter("DELETE ")
        val sonuc = oyun.calistir("bulgu $dosya")
        check("başka bir oturuma ait" in sonuc.first())
        check(oyun.sayi == 2 && oyun.hata == 1 && oyun.puan == 850)
    }

    @Test fun panoVeMesajKayitlaBirlikteGuncellenir() {
        for (mod in Mod.entries) {
            val profil = Kariyer()
            val oturum = profil.baslat(mod)
            val oyun = oturum.oyun
            val vaka = oyun.vaka
            check(oturum.sonMesaj == null)
            for (komut in cozum(vaka)) {
                val once = oyun.sayi
                profil.calistir(oturum, komut)
                if (oyun.sayi > once) {
                    check(oturum.sonMesaj == vaka.mesajlar[once])
                    val devam = Kariyer.yukle(profil.kayit()).baslat(mod)
                    check(devam.sonMesaj == oturum.sonMesaj)
                } else check(oturum.sonMesaj == null)
                for (i in vaka.basliklar.indices) {
                    val durum = oyun.bulguDurumu(i)
                    check((vaka.cevaplar[i] in durum) == oyun.bulundu[i])
                    check((durum == "Araştırılıyor") == (i == oyun.sayi))
                }
            }
        }
    }

    @Test fun devirSonrasiBekleyenBulguKalmaz() {
        val oyun = Terminal(Vaka(Mod.BURS))
        repeat(3) { oyun.calistir("bulgu hatali") }
        check(oyun.siradakiBulgu == -1)
        check(oyun.bulundu.indices.all { oyun.bulguDurumu(it) == "Bulunamadı" })
    }

    @Test fun herAdimdaKaydetVeDevamEt() {
        for (mod in Mod.entries) {
            var profil = Kariyer()
            val vaka = profil.baslat(mod).oyun.vaka
            for ((i, komut) in cozum(vaka).withIndex()) {
                val onceki = profil.devam(mod)!!
                profil = Kariyer.yukle(profil.kayit())
                val oturum = profil.baslat(mod)
                val oyun = oturum.oyun
                check(oyun.vaka.no == vaka.no && oyun.vaka.cevaplar == vaka.cevaplar)
                check(oyun.vaka.metinler == vaka.metinler && oyun.vaka.paketler == vaka.paketler)
                check(oyun.adim == i && oturum.ekran == onceki.ekran)
                check(oyun.gecmis == onceki.oyun.gecmis)
                check(oyun.bulguListesi() == onceki.oyun.bulguListesi())
                profil.calistir(oturum, komut)
            }
            val sonuc = Kariyer.yukle(profil.kayit())
            check(sonuc.sonMod == null)
            if (mod == Mod.EGITIM) {
                check(sonuc.egitimTamam && sonuc.basari == null && sonuc.gecmis.isEmpty())
                check(sonuc.toplamPuan == 0L)
            } else {
                check(sonuc.gecmis.single() == Sonuc(mod, vaka.no, 1000, true))
                check(sonuc.cozulen == 1 && sonuc.basari == 100 && sonuc.rekor == 1000)
            }
        }
    }

    @Test fun modlarBagimsizVeIpuclariTekUcretli() {
        val profil = Kariyer()
        profil.adDegistir("  Mert  ")
        val burs = profil.baslat(Mod.BURS)
        profil.calistir(burs, "ipucu")
        profil.calistir(burs, "bulgu hata")
        val gece = profil.baslat(Mod.GECE)
        profil.calistir(gece, "cat ihbar.txt")
        val egitim = profil.baslat(Mod.EGITIM)
        profil.calistir(egitim, "ipucu")
        val yeni = Kariyer.yukle(profil.kayit())
        check(yeni.ad == "Mert" && yeni.sonMod == Mod.EGITIM)
        check(yeni.devam(Mod.EGITIM)!!.oyun.puan == 1000)
        val devam = yeni.baslat(Mod.BURS)
        yeni.calistir(devam, "ipucu")
        check(devam.oyun.puan == 815 && devam.oyun.hata == 1 && devam.oyun.ipucu == 1)
        yeni.calistir(devam, "cat burs.eml")
        yeni.calistir(devam, "ipucu")
        check(devam.oyun.puan == 780)
        val tekrar = yeni.baslat(Mod.BURS, true)
        check(tekrar.oyun.adim == 0 && tekrar.oyun.puan == 1000)
        check(yeni.devam(Mod.GECE)!!.oyun.adim == 1 && yeni.sonMod == Mod.BURS)
        check(yeni.basari == null)
    }

    @Test fun ayniSonucTekKezKaydedilir() {
        val profil = Kariyer()
        val burs = profil.baslat(Mod.BURS)
        profil.calistir(burs, "ipucu")
        cozum(burs.oyun.vaka).forEach { profil.calistir(burs, it) }
        profil.calistir(burs, "izole ${burs.oyun.vaka.cihaz}")
        val gece = profil.baslat(Mod.GECE)
        profil.calistir(gece, "cat ihbar.txt")
        profil.calistir(gece, "cat giris.log")
        repeat(4) { profil.calistir(gece, "bulgu yanlis") }
        val son = Kariyer.yukle(profil.kayit())
        check(son.cozulen == 1 && son.devredilen == 1 && son.basari == 50)
        check(son.rekor == 965 && son.toplamPuan == 965L)
        check(son.gecmis.size == 2 && !son.gecmis.first().basarili && son.gecmis.first().puan == 0)
        check(son.sonMod == null)
    }

    @Test fun terminalYalnizcaVakaVerisiniSorgular() {
        val oyun = Terminal(Vaka(Mod.EGITIM))
        val satir = oyun.calistir("grep -F 192.0.2.27 cihazlar.csv")
        check(satir.single().contains("LAB-17"))
        check(oyun.calistir("cat cihazlar.csv | grep -i lab-17") == satir)
        check(oyun.calistir("grep -F 192x0x2x27 cihazlar.csv").single().startsWith("Eşleşme yok"))
        for (komut in listOf("cat ../olmayan.txt", "grep .*.* cihazlar.csv", "baglan kampus.test")) {
            check(oyun.calistir(komut).single().startsWith("!"))
        }
        check(oyun.sayi == 0 && oyun.hata == 0)
    }

    @Test fun panoYalnizcaKaydedilenKanitlariGosterir() {
        for (mod in Mod.entries) repeat(20) { tohum ->
            val vaka = Vaka(mod, tohum)
            var oyun = Terminal(vaka)
            for (komut in cozum(vaka)) {
                oyun.calistir(komut)
                oyun = Terminal.yukle(oyun.kayit())
                for (i in 0..2) {
                    val satir = oyun.kanitSatiri(i)
                    if (oyun.bulundu[i]) check(vaka.cevaplar[i] in satir)
                    else check(satir.isEmpty())
                }
                vaka.gece?.let { gece ->
                    val olay = gece.zamanCizelgesi(oyun.sayi).joinToString()
                    check((vaka.cevaplar[1] in olay) == oyun.bulundu[1])
                    check((vaka.cevaplar[2] in olay) == oyun.bulundu[2])
                }
            }
        }
    }

    @Test fun taslakVeYardimKarariOyuncuyaBirakir() {
        val oyun = Terminal(Vaka(Mod.BURS))
        val dns = "tshark -r dns.pcap | grep ${oyun.vaka.alan}"
        check(oyun.komutTaslagi(dns) == "tshark -r dns.pcap | grep ")
        check(oyun.komutTaslagi("grep ${oyun.vaka.ip} cihazlar.csv") == "grep ")
        check(Terminal(Vaka(Mod.EGITIM)).komutTaslagi(dns) == dns)
        oyun.calistir("help")
        check(oyun.puan == 1000 && oyun.ipucu == 0 && oyun.adim == 0)
        repeat(2) { oyun.calistir("ipucu") }
        check(oyun.puan == 965 && oyun.ipucu == 1)
    }

    @Test fun belgeSecimiCihazinGonderdigiIkiDosyayiHatirlatir() {
        for (mod in listOf(Mod.BURS, Mod.EGITIM)) repeat(20) { tohum ->
            val vaka = Vaka(mod, tohum)
            val oyun = Terminal(vaka)
            cozum(vaka).take(7).forEach { oyun.calistir(it) }
            val giden = vaka.aktarim.filter { vaka.cihaz in it }
                .map { it.substringAfterLast('/').substringBefore(' ') }.sorted()
            check(oyun.adim == 7 && vaka.cihaz in oyun.anlatim)
            check(giden.size == 2 && giden.joinToString(" ve ") in oyun.anlatim)
            check(vaka.belgeler.filterNot { it in giden }.none { it in oyun.anlatim })
            check(oyun.puan == 1000 && oyun.ipucu == 0)
            val diger = vaka.belgeler.first { it !in giden && vaka.meta(it)["Subject"] == "GIZLI" }
            check("başka bir cihaz" in oyun.calistir("bulgu $diger").first())
            val genel = giden.first { vaka.meta(it)["Subject"] == "GENEL" }
            check("GENEL" in oyun.calistir("bulgu $genel").first())
            oyun.calistir("bulgu ${vaka.belge}")
            check(oyun.adim == 8)
        }
    }

    @Test fun geceYardimiOnceUcretsizSonraUcretli() {
        repeat(10) { tohum ->
            var oyun = Terminal(Vaka(Mod.GECE, tohum))
            var bedel = 0
            for (komut in cozum(oyun.vaka)) {
                val karar = oyun.oneriler.size > 1
                check(oyun.oneriler.none { it.substringBefore(' ') !in listOf("bulgu", "rapor") && it in oyun.anlatim })
                if (karar) {
                    // Kararın hazır cevabı yok, ipucu hep ücretsiz.
                    repeat(3) { check(oyun.oneriler.none { o -> o != "rapor" && o in oyun.calistir("ipucu").joinToString() }) }
                    check(!oyun.ipucuVar)
                } else {
                    val hazir = oyun.oneriler.single()
                    repeat(2) {
                        check(oyun.ipucuBedeli == 0 && hazir !in oyun.calistir("ipucu").joinToString())
                        check(oyun.puan == 1000 - bedel && oyun.komutOnerisi("") == null)
                    }
                    check(oyun.ipucuVar && oyun.ipucuBedeli == 35)
                    check(hazir in oyun.calistir("ipucu").joinToString())
                    bedel += 35
                    check(oyun.puan == 1000 - bedel && oyun.komutOnerisi("")?.yeniMetin == hazir)
                    oyun = Terminal.yukle(oyun.kayit())
                    repeat(4) { oyun.calistir("ipucu") }
                    check(oyun.puan == 1000 - bedel && !oyun.ipucuVar)
                }
                oyun.calistir("grep yok")
                oyun.calistir("nmap")
                oyun.calistir(komut)
                check(oyun.hata == 0)
            }
            check(oyun.bitti && bedel == 5 * 35)
        }
    }

    @Test fun uzunKayittaAramaTekSilmeyiBirakir() {
        repeat(200) { tohum ->
            val vaka = Vaka(Mod.GECE, tohum)
            val (cihaz, kod, dosya) = vaka.cevaplar
            val kayit = vaka.metinler.getValue("islem.log")
            check(kayit.size == 12 && kayit == kayit.sortedBy { it.take(5) })
            check(kayit.count { "DELETE" in it } == 5)
            val oyun = Terminal(vaka)
            check(oyun.calistir("grep $kod islem.log").filter { "DELETE" in it } == listOf("02:15 $kod DELETE $dosya"))
            check(oyun.calistir("grep $cihaz oturum.csv").size == 2)
            check(vaka.metinler.getValue("durum.log").size == 5)
            val hesap = vaka.metinler.getValue("ihbar.txt").first().substringAfter(": ")
            check(oyun.calistir("grep $hesap giris.log").size == 4)
            // Ece formu açmadığını söylüyor, bu yüzden hesabı çalınan öğrenci o olamaz.
            check(hesap != "ece" && vaka.gece!!.ogrenci != "Ece")
            // Diğer oturumların sildiği her dosya için yanıtın nedeni açıklanır.
            kayit.filter { "DELETE" in it && kod !in it }.forEach {
                check("başka bir oturum" in vaka.gece!!.hata(it.substringAfter("DELETE ")))
            }
        }
    }

    @Test fun yanlisKararKanitlariEkrandanSilmez() {
        for (mod in Mod.entries) {
            val profil = Kariyer()
            val k = profil.baslat(mod)
            val komutlar = cozum(k.oyun.vaka)
            val ilkKarar = komutlar.indexOfFirst { it.startsWith("bulgu") }
            komutlar.take(ilkKarar).forEach { profil.calistir(k, it) }
            val once = k.ekran
            repeat(2) { profil.calistir(k, "bulgu yanlis") }
            check(k.ekran == once && k.uyari.isNotEmpty() && !k.uyari.startsWith("!"))
            if (mod == Mod.EGITIM) check(k.oyun.hata == 0)
            else check(k.oyun.hata == 2 && "Kalan hata hakkı: 1" in k.uyari)
            check(Kariyer.yukle(profil.kayit()).devam(mod)!!.oyun.hata == k.oyun.hata)
            profil.calistir(k, komutlar[ilkKarar])
            check(k.uyari.isEmpty() && k.oyun.sayi == 1 && k.ekran.startsWith(once))
        }
        val profil = Kariyer()
        val k = profil.baslat(Mod.BURS)
        repeat(3) { profil.calistir(k, "bulgu yanlis") }
        check(k.uyari.isEmpty() && "Vaka devredildi" in k.ekran)
    }

    @Test fun dnsIlerlemesiOturumlaSaklanir() {
        val profil = Kariyer()
        val k = profil.baslat(Mod.EGITIM)
        k.dns.asama = 2
        k.dns.acilan.addAll(listOf("192.0.2.21", "192.0.2.27"))
        k.dns.secili = "192.0.2.27"
        k.dns.eklenen = 1
        val yeni = Kariyer.yukle(profil.kayit())
        val dns = yeni.baslat(Mod.EGITIM).dns
        check(dns.asama == 2 && dns.acilan == k.dns.acilan && dns.secili == "192.0.2.27" && dns.eklenen == 1)
        check(yeni.baslat(Mod.EGITIM, true).dns.acilan.isEmpty())
        val eski = org.json.JSONObject(profil.kayit())
        eski.getJSONArray("oturumlar").getJSONObject(0).remove("dns")
        check(Kariyer.yukle(eski.toString()).devam(Mod.EGITIM)!!.dns.asama == 0)
    }

    @Test fun geceBasarisiEskiKayittanAlinirVeGecmisDolsaDaKorunur() {
        val profil = Kariyer()
        val gece = profil.baslat(Mod.GECE)
        cozum(gece.oyun.vaka).forEach { profil.calistir(gece, it) }
        val eski = org.json.JSONObject(profil.kayit())
        eski.remove("geceTamam")
        val devam = Kariyer.yukle(eski.toString())
        check(devam.geceTamam && !devam.egitimTamam)
        repeat(6) {
            val burs = devam.baslat(Mod.BURS)
            repeat(3) { devam.calistir(burs, "bulgu yanlis") }
        }
        check(devam.gecmis.none { it.mod == Mod.GECE })
        check(Kariyer.yukle(devam.kayit()).geceTamam)
        check(!Kariyer().geceTamam)
    }

    @Test fun eksikDosyaYardimiKomutaUygun() {
        val oyun = Terminal(Vaka(Mod.EGITIM))
        check("dosya adını ekle" in oyun.calistir("grep").single())
        check("dosya adını" !in oyun.calistir("cat burs.eml | grep").single())
        check("Dosya eksik" in oyun.calistir("grep ada-kayit.test").single())
        check("grep" !in oyun.calistir("sort").single())
        check(oyun.hata == 0)
    }

    // Eski sürümde öğrenci listesi deniz, ece, arda, mert sırasındaydı.
    @Test fun eskiGeceKaydindaAdlarCelismez() {
        for ((sira, beklenen) in listOf("deniz", "deniz", "arda", "mert").withIndex()) {
            val eskiAd = listOf("deniz", "ece", "arda", "mert")[sira]
            val tohum = (0..999).first { kotlin.random.Random(it).nextInt(4) == sira }
            val profil = Kariyer()
            profil.baslat(Mod.GECE)
            val veri = org.json.JSONObject(profil.kayit())
            veri.getJSONArray("oturumlar").getJSONObject(0).put("tohum", tohum)
                .put("ekran", "$ cat ihbar.txt\nHesap: $eskiAd\n01:48,$eskiAd,LAB-12\nGece Oturumu\n")
                .put("taslak", "grep $eskiAd giris.log")
                .put("gecmis", org.json.JSONArray(listOf("grep $eskiAd giris.log")))
            val oturum = Kariyer.yukle(veri.toString()).devam(Mod.GECE)!!
            check(oturum.oyun.gece!!.ogrenci.lowercase() == beklenen)
            check(oturum.ekran == "$ cat ihbar.txt\nHesap: $beklenen\n01:48,$beklenen,LAB-12\nGece Oturumu\n")
            check(oturum.taslak == "grep $beklenen giris.log" && oturum.oyun.gecmis == listOf(oturum.taslak))
            check(oturum.oyun.calistir(oturum.taslak).size == 4)
        }
    }

    @Test fun takimArkadasiEceKayittanSonraDegismez() {
        val profil = Kariyer()
        profil.calistir(profil.baslat(Mod.GECE), "cat ihbar.txt")
        val oturum = Kariyer.yukle(profil.kayit()).devam(Mod.GECE)!!
        check("Ece'yle turnuva projemizdi" in oturum.ekran)
        check("Ece'yle" in Kariyer.yukle(Kariyer.yukle(profil.kayit()).kayit()).devam(Mod.GECE)!!.ekran)
    }

    @Test fun kaydedilenProjeIslemKaydindaGorunur() {
        repeat(50) { tohum ->
            val gece = Vaka(Mod.GECE, tohum).gece!!
            val kayit = gece.dosyalar.getValue("islem.log")
            check(kayit == kayit.sortedBy { it.take(5) })
            check(kayit.single { "WRITE" in it }.let { it.startsWith("02:10") && it.endsWith(" ${gece.cevaplar[2]}") })
            check("WRITE" !in gece.zamanCizelgesi(2).joinToString() && "WRITE" in gece.zamanCizelgesi(3).joinToString())
        }
    }

    @Test fun ucretsizIpucuKademesiKaydedilir() {
        val oyun = Terminal(Vaka(Mod.GECE, 7))
        repeat(2) { oyun.calistir("ipucu") }
        val devam = Terminal.yukle(oyun.kayit())
        check(devam.ipucuDugmesi == oyun.ipucuDugmesi && "Komutu göster" in devam.ipucuDugmesi)
        val eski = oyun.kayit().apply { remove("kademe"); remove("ipucuAdimi") }
        check(Terminal.yukle(eski).ipucuDugmesi == "Ücretsiz ipucu")
    }

    @Test fun yalnizTamKararOnayIster() {
        for (k in listOf("bulgu ek.pdf", "izole LAB-12", "KAPAT S-22", "rapor", " Rapor ")) check(onayIster(k)) { k }
        for (k in listOf("bulgu", "izole ", "kapat", "rapor S-22", "cat burs.eml", "ls")) check(!onayIster(k)) { k }
    }

    @Test fun buyukHarfAyniAciklamayiVerir() {
        fun dene(deger: String) = Terminal(Vaka(Mod.EGITIM)).run { calistir("cat burs.eml"); calistir("bulgu $deger") }
        check(dene("DESTEK.ADA.TEST") == dene("destek.ada.test"))
        check("alt alanı" in dene("DESTEK.ADA.TEST").first() && "✓" !in dene("x").first())
        check(dene("ADA-KAYIT.TEST").first().startsWith("+"))
        val oyun = Terminal(Vaka(Mod.EGITIM))
        check(oyun.calistir("HELP") == oyun.calistir("help") && oyun.calistir("GOREV") == oyun.calistir("gorev"))
        check(oyun.tamamla("aw") == "awk ")
    }

    @Test fun dnsSatiriKaynagiVeHedefiGosterir() {
        val vaka = Vaka(Mod.EGITIM)
        val oyun = Terminal(vaka)
        val satir = oyun.calistir("tshark -r ./dns.pcap | grep ${vaka.alan}").single()
        check(satir.endsWith("${vaka.ip} -> 192.0.2.1 DNS Standard query A ${vaka.alan}"))
        check("uniq" in oyun.calistir("uniq -x cihazlar.csv").first())
    }

    // Kayıtlar baştan açılsa da her sorudan önce arama adımı gelir ve ilgili satır ekranda olur.
    @Test fun erkenOkunanKayitAramaAdiminiAtlatmaz() {
        for (mod in Mod.entries) repeat(20) { tohum ->
            val oyun = Terminal(Vaka(mod, tohum))
            val hepsi = if (mod == Mod.GECE) listOf("giris.log", "oturum.csv", "islem.log", "durum.log", "ihbar.txt").map { "cat $it" }
                else listOf("exiftool *.pdf", "cat aktarim.log", "cat cihazlar.csv", "tshark -r dns.pcap", "cat burs.eml")
            hepsi.forEach { oyun.calistir(it) }
            val adimlar = mutableListOf<Int>()
            while (oyun.adim < 8) {
                adimlar.add(oyun.adim)
                val oneri = oyun.oneriler
                oyun.calistir(if (oneri.size == 1) oneri[0] else "bulgu ${oyun.vaka.cevaplar[oyun.sayi]}")
            }
            check(adimlar == (1..7).toList()) { "$mod $adimlar" }
            check(oyun.hata == 0)
        }
    }

    @Test fun gecmisVeEkranSinirli() {
        val profil = Kariyer()
        repeat(7) {
            val oturum = profil.baslat(Mod.BURS)
            repeat(3) { profil.calistir(oturum, "bulgu yanlis") }
        }
        val kayit = Kariyer.yukle(profil.kayit())
        check(kayit.gecmis.size == 5 && kayit.devredilen == 7 && kayit.basari == 0)
        val oturum = kayit.baslat(Mod.GECE)
        val onceki = oturum.oyun.gecmis.toList()
        repeat(100) { kayit.calistir(oturum, "help") }
        check(oturum.oyun.gecmis == onceki)
        repeat(100) { kayit.calistir(oturum, "ls") }
        check(oturum.ekran.length <= 20000 && oturum.oyun.gecmis.size == 80)
        kayit.calistir(oturum, "clear")
        check(Kariyer.yukle(kayit.kayit()).devam(Mod.GECE)!!.ekran.isEmpty())
    }
}
