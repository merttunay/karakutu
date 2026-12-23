package com.merttunay.gece

import org.junit.Test

class DosyaAkisiTest {
    private fun kamera(): DosyaAkisi {
        val oyun = DosyaAkisi()
        repeat(3, oyun::isaretle)
        check(oyun.birlestir().isEmpty())
        return oyun
    }

    @Test fun yalnizOrtakAdresiGosterenUcIzBirlesir() {
        repeat(16) { maske ->
            val oyun = DosyaAkisi()
            for (i in 0..3) if (maske and (1 shl i) != 0) oyun.isaretle(i)
            val devam = DosyaAkisi.yukle(oyun.kayit())
            check(devam.guvenligeBildir().isNotEmpty())
            check(devam.birlestir().isEmpty() == (maske == 7))
            check(!devam.kapandi)
        }
    }

    @Test fun secimKaldirilabilirVeYanlisKayitBildirilmez() {
        val oyun = DosyaAkisi()
        repeat(4, oyun::isaretle)
        oyun.isaretle(3)
        check(oyun.birlestir().isEmpty())
        check(oyun.guvenligeBildir().isNotEmpty())
        for (i in listOf(0,2)) {
            oyun.isaretle(i)
            check(oyun.guvenligeBildir().isNotEmpty())
            check(oyun.adim == DosyaAdimi.KAMERA)
        }
        oyun.isaretle(1)
        check(oyun.secili(1) && !oyun.secili(2))
        check(DosyaAkisi.yukle(oyun.kayit()).guvenligeBildir().isEmpty())
    }

    @Test fun dosyaKapandigindaYeniBirAsamayaGecmez() {
        val oyun = kamera()
        oyun.isaretle(1)
        oyun.guvenligeBildir()
        val son = DosyaAkisi.yukle(oyun.kayit())
        check(son.kapandi)
        repeat(4, son::isaretle)
        check(son.guvenligeBildir().isNotEmpty() && son.birlestir().isNotEmpty())
        check(son.kayit() == oyun.kayit() && son.kapandi)
    }

    @Test fun eskiVeyaBilinmeyenKayitFinaliAtlayamaz() {
        for (veri in listOf(null, "{", """{"adim":"DOSYA_02"}""")) {
            check(DosyaAkisi.yukle(veri).adim == DosyaAdimi.PANO)
        }
    }
}
