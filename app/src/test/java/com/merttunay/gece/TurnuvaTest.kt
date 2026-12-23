package com.merttunay.gece

import org.junit.Test

class TurnuvaTest {
    private fun pano() = Turnuva().apply {
        ziyaretci = true
        incele(true)
    }

    private fun kapi() = pano().apply {
        kartAcik = false
        uygula()
    }

    @Test fun ziyaretciBakisiVeKanitiGerekli() {
        val oyun = Turnuva()
        oyun.yenile()
        oyun.dene()
        oyun.uygula()
        check(!oyun.yenilendi && oyun.incele(true).isNotEmpty())
        oyun.ziyaretci = true
        check(oyun.incele(false).isNotEmpty() && oyun.asama == Asama.PANO)
        val tekrar = Turnuva.yukle(oyun.kayit())
        check(tekrar.ziyaretci && tekrar.incele(true).isEmpty() && tekrar.asama == Asama.PAYLASIM)
    }

    @Test fun tumPaylasimAyarlariVeTekrarDeneme() {
        for (afis in listOf(true, false)) for (kart in listOf(true, false)) {
            val oyun = pano()
            oyun.afisAcik = afis
            oyun.kartAcik = kart
            val tekrar = Turnuva.yukle(oyun.kayit())
            check(tekrar.afisAcik == afis && tekrar.kartAcik == kart)
            if (!afis || kart) {
                check(tekrar.uygula().isNotEmpty() && tekrar.asama == Asama.PAYLASIM)
                tekrar.afisAcik = true
                tekrar.kartAcik = false
            }
            check(tekrar.uygula().isEmpty() && tekrar.asama == Asama.KAPI)
            check(tekrar.kopyaGecer && tekrar.ekipGecer)
        }
    }

    @Test fun eskiKopyaKilitVeYenileme() {
        val oyun = kapi()
        val eski = oyun.ekipKodu
        check(oyun.dene().isNotEmpty())
        oyun.kilitli = true
        check(!oyun.ekipGecer && !oyun.kopyaGecer && oyun.dene().isNotEmpty())
        oyun.yenile()
        val tekrar = Turnuva.yukle(oyun.kayit())
        check(tekrar.kilitli && tekrar.ekipKodu != eski && tekrar.dene().isNotEmpty())
        tekrar.kilitli = false
        check(tekrar.ekipGecer && !tekrar.kopyaGecer)
        check(tekrar.dene().isEmpty() && Turnuva.yukle(tekrar.kayit()).asama == Asama.SON)
    }

    @Test fun kilitlemedenBitirmeVeYeniOyun() {
        val oyun = kapi()
        oyun.yenile()
        oyun.dene()
        check(oyun.asama == Asama.SON)
        for (veri in listOf(null, "bozuk", "{}", "{\"asama\":\"YOK\"}")) {
            check(Turnuva.yukle(veri).kayit() == Turnuva().kayit())
        }
    }
}
