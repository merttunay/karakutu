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
        val dosya = vaka.metinler.getValue("islem.log").first().substringAfter("DELETE ")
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

    @Test fun gecmisVeEkranSinirli() {
        val profil = Kariyer()
        repeat(7) {
            val oturum = profil.baslat(Mod.BURS)
            repeat(3) { profil.calistir(oturum, "bulgu yanlis") }
        }
        val kayit = Kariyer.yukle(profil.kayit())
        check(kayit.gecmis.size == 5 && kayit.devredilen == 7 && kayit.basari == 0)
        val oturum = kayit.baslat(Mod.GECE)
        repeat(100) { kayit.calistir(oturum, "help") }
        check(oturum.ekran.length <= 20000 && oturum.oyun.gecmis.size == 80)
        kayit.calistir(oturum, "clear")
        check(Kariyer.yukle(kayit.kayit()).devam(Mod.GECE)!!.ekran.isEmpty())
    }
}
