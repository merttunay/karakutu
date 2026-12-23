package com.merttunay.gece

import org.junit.Assert.*
import org.junit.Test

class KabukTest {
    private val kabuk = object : Kabuk() {
        override fun metin(ad: String) = if (ad == "a.txt") listOf("b 2", "a 10", "b 2", "c 1") else hata("Dosya yok: $ad")
        override fun calis(ad: String, args: List<String>) = hata("$ad: komut bulunamadı.")
    }

    private fun hatali(satir: String) = assertThrows(satir, IllegalArgumentException::class.java) { kabuk.isle(satir) }

    @Test fun suzmelerBirbirineBaglanir() {
        assertEquals(listOf("a 10", "b 2"), kabuk.isle("cat a.txt | sort | uniq | head -n 2"))
        assertEquals(listOf("      2 b 2"), kabuk.isle("sort a.txt | uniq -c | grep b"))
        assertEquals(listOf("10", "2", "2", "1"), kabuk.isle("awk '{print \$2}' a.txt | sort -nr"))
        assertEquals(listOf("2"), kabuk.isle("sudo grep -v b a.txt | wc -l"))
        assertEquals(listOf("4:c 1"), kabuk.isle("grep -n c a.txt | tail -n 1"))
    }

    @Test fun hataliSatirAciklanir() {
        for (s in listOf("", "|", "grep", "grep b", "cat yok.txt", "head -n x a.txt", "sort -x a.txt", "cat a.txt | ls", "wc a.txt")) hatali(s)
    }
}
