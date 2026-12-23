package com.merttunay.gece

import org.junit.Assert.*
import org.junit.Test

class KapiVakasiTest {
    private fun KapiVakasi.coz(hedef: Int) = apply {
        izin = true
        while (adim < hedef) {
            val onceki = adim
            calistir(bilgi!!.cozum)
            if (sifreBekliyor) assertEquals("", sifreSec(KapiVakasi.SIFRELER[2]))
            assertEquals("Adım $onceki çözümle ilerlemeli:\n$ekran", onceki + 1, adim)
        }
    }

    @Test fun ornekCozumlerVakayiBitirir() {
        val oyun = KapiVakasi().coz(9)
        assertTrue(oyun.bitti)
        assertNull(oyun.bilgi)
    }

    @Test fun herCozumParcalardanKurulabilir() {
        for (a in KapiVakasi.ADIMLAR) {
            var kalan = a.cozum
            for (p in a.parcalar.map { it.first }.sortedByDescending { it.length }) kalan = kalan.replaceFirst(p, "")
            assertEquals(a.hedef, "", kalan.trim())
            assertTrue(a.hedef, a.parcalar.size >= 3)
        }
    }

    @Test fun sayimIcinOnceSiralamakGerekir() {
        val oyun = KapiVakasi().coz(1)
        val sonuc = oyun.calistir("grep \"Failed password\" auth.log | awk '{print \$11}' | uniq -c")
        assertEquals(1, oyun.adim)
        assertTrue(sonuc.last().contains("sort"))
        assertTrue(oyun.calistir("grep \"Failed password\" auth.log | uniq -c").last().contains("awk"))
        assertTrue(oyun.calistir("grep \"Failed password\" auth.log | awk '{print \$9}' | sort | uniq -c").last().contains("11."))
        val sirali = oyun.calistir("grep \"Failed password\" auth.log | awk '{print \$11}' | sort | uniq -c | sort -nr")
        assertEquals("48 203.0.113.50", sirali.first().trim())
        assertEquals(2, oyun.adim)
    }

    @Test fun yanlisAdresEngellenmez() {
        val oyun = KapiVakasi().coz(2)
        assertTrue(oyun.calistir("fail2ban-client set sshd banip 192.0.2.41").first().startsWith("!"))
        assertEquals(2, oyun.adim)
    }

    @Test fun testIzniDisinaCikilamaz() {
        val oyun = KapiVakasi().coz(4)
        oyun.izin = false
        assertTrue(oyun.izinGerekli(oyun.bilgi!!.cozum))
        assertTrue(oyun.calistir(oyun.bilgi!!.cozum).first().startsWith("!"))
        oyun.izin = true
        for (k in listOf("hydra -l arda -P liste.txt ssh://192.0.2.10", "hydra -l ece -P liste.txt ssh://203.0.113.77", "nmap -sV 203.0.113.77")) {
            assertTrue(k, oyun.calistir(k).first().startsWith("! "))
        }
        assertEquals(4, oyun.adim)
    }

    @Test fun ayniSaldiriSavunmadanSonraKesilir() {
        val oyun = KapiVakasi().coz(4)
        val hydra = oyun.bilgi!!.cozum
        assertTrue(oyun.calistir(hydra).any { "password: ece2026" in it })
        oyun.coz(6)
        assertTrue(oyun.calistir(hydra).any { "0 valid password" in it })
        assertEquals(6, oyun.adim)
        oyun.coz(7)
        val sonuc = oyun.calistir(hydra)
        assertEquals(5, sonuc.count { it.startsWith("[ATTEMPT]") })
        assertTrue(sonuc.none { "password: " in it })
        assertEquals(8, oyun.adim)
    }

    @Test fun zayifSifreVeAsiriSinirReddedilir() {
        val oyun = KapiVakasi().coz(5)
        oyun.calistir("passwd ece")
        assertTrue(oyun.sifreSec("ece2027").isNotEmpty())
        assertTrue(oyun.sifreSec("Kampus123!").isNotEmpty())
        assertEquals("", oyun.sifreSec("yagmur-kedi-saat-lamba"))
        for (n in listOf("1", "100")) assertTrue(oyun.calistir("fail2ban-client set sshd maxretry $n").first().startsWith("!"))
        assertEquals(6, oyun.adim)
    }

    @Test fun kayitHerAdimdaKorunur() {
        for (i in 0..9) {
            val oyun = KapiVakasi().coz(i)
            val yeni = KapiVakasi.yukle(oyun.kayit())
            assertEquals(oyun.kayit(), yeni.kayit())
            assertTrue(yeni.coz(9).bitti)
        }
        assertEquals(0, KapiVakasi.yukle("bozuk").adim)
    }

    @Test fun bozukKomutOyunuDusurmez() {
        val oyun = KapiVakasi().coz(6)
        for (k in listOf("|", "grep", "awk", "a | b", "hydra", "hydra -l", "hydra -P -l", "nmap", "sort -x", "uniq", "passwd", "sudo",
            "fail2ban-client", "fail2ban-client set", "fail2ban-client status x", "head -n x auth.log", "grep Failed password auth.log", "x".repeat(300))) {
            assertTrue(k, oyun.calistir(k).isNotEmpty())
        }
        assertEquals(6, oyun.adim)
    }
}
