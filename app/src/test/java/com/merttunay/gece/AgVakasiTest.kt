package com.merttunay.gece

import org.junit.Test

class AgVakasiTest {
    private fun tekrarAc(oyun: AgVakasi) = AgVakasi.yukle(oyun.bolum, oyun.kayit())

    @Test fun isimTekBasinaYeterliDegil() {
        val ilk = AgVakasi(AgBolumu.IKIZ)
        check(ilk.agSec(AgSecimi.ACIK).isNotEmpty())
        ilk.adresSec()
        ilk.unut()
        check(ilk.adim == 0 && ilk.bagli)
        ilk.profilAc()
        val oyun = tekrarAc(ilk)
        check(oyun.agSec(AgSecimi.MISAFIR).isNotEmpty())
        check(oyun.agSec(AgSecimi.KURUMSAL).isNotEmpty())
        check(oyun.agSec(AgSecimi.ACIK).isEmpty())
        check(tekrarAc(oyun).adim == 1)
    }

    @Test fun baglantiyiKesmekProfiliSilmez() {
        for (kes in listOf(true, false)) {
            val ilk = AgVakasi(AgBolumu.IKIZ)
            ilk.profilAc()
            ilk.agSec(AgSecimi.ACIK)
            ilk.adresSec()
            val oyun = tekrarAc(ilk)
            check(oyun.bildir().isNotEmpty() && oyun.adim == 2)
            if (kes) {
                oyun.baglantiyiKes()
                check(!oyun.bagli && oyun.kayitli)
                check(oyun.bildir().isNotEmpty())
            }
            val devam = tekrarAc(oyun)
            check(devam.bagli == !kes && devam.kayitli)
            devam.unut()
            check(!devam.kayitli && !devam.bagli)
            check(devam.bildir().isEmpty() && tekrarAc(devam).bitti)
        }
    }

    @Test fun herAktarimdaUcFarkliKayitIncelenmeli() {
        var oyun = AgVakasi(AgBolumu.ARACI)
        for (adim in 0..1) {
            check(oyun.okunan.isEmpty())
            listOf(2, 0, 0, 4).forEach(oyun::incele)
            oyun = tekrarAc(oyun)
            check(oyun.okunan == setOf(0, 2))
            check(oyun.karar(true).isNotEmpty() && oyun.adim == adim)
            oyun.incele(1)
            check(oyun.karar(false).isNotEmpty() && oyun.adim == adim)
            check(oyun.karar(true).isEmpty() && oyun.adim == adim + 1)
        }
        oyun = tekrarAc(oyun)
        check(oyun.karar(false).isNotEmpty() && !oyun.bitti)
        oyun.karar(true)
        check(tekrarAc(oyun).bitti)
    }

    @Test fun hataliKayitVeBaskaVakaninIslemleriIlerletmez() {
        val oyun = AgVakasi.yukle(AgBolumu.ARACI, "{")
        oyun.profilAc()
        oyun.agSec(AgSecimi.ACIK)
        oyun.adresSec()
        oyun.unut()
        oyun.bildir()
        check(oyun.adim == 0)
        val ikiz = AgVakasi.yukle(AgBolumu.IKIZ, """{"adim":7}""")
        repeat(3, ikiz::incele)
        ikiz.karar(true)
        check(ikiz.adim == 0 && ikiz.okunan.isEmpty())
    }

    @Test fun bursBelgesiDigerBulgulariAtlatamaz() {
        val v = Vaka(Mod.BURS)
        val oyun = Terminal(v)
        oyun.calistir("cat aktarim.log")
        oyun.calistir("exiftool -Subject *.pdf")
        oyun.calistir("bulgu ${v.belge}")
        check(oyun.sayi == 0 && oyun.hata == 0)
    }

    @Test fun geceKayitlarindaSilinmisDosyaSonradanOkunamaz() {
        repeat(50) { tohum ->
            val log = Vaka(Mod.GECE, tohum).metinler.getValue("islem.log")
            val silinen = mutableSetOf<String>()
            for (satir in log) {
                val belge = satir.substringAfterLast(' ')
                if (" DELETE " in satir) silinen.add(belge)
                if (" READ " in satir) check(belge !in silinen)
            }
        }
    }
}
