package com.merttunay.gece

// Oyundaki terminallerin ortak kabuğu. Satırı | işaretlerinden böler, her komutun çıktısını sonrakine aktarır.
// Süzme komutları burada, vakaya özel komutlar ve dosyalar alt sınıflarda.
abstract class Kabuk {
    // Son çıktının dayandığı dosyalar.
    val kaynak = mutableListOf<String>()

    protected abstract fun metin(ad: String): List<String>
    protected abstract fun calis(ad: String, args: List<String>): List<String>

    protected fun hata(metin: String): Nothing = throw IllegalArgumentException(metin)

    private fun oku(adlar: List<String>, giris: List<String>?): List<String> {
        if (adlar.isEmpty()) return giris ?: hata("Dosya adı ekle veya önceki komutun çıktısını | ile aktar.")
        kaynak.clear()
        return adlar.flatMap { metin(it) }
    }

    private fun grep(args: List<String>, giris: List<String>?): List<String> {
        val bayrak = args.takeWhile { it.startsWith("-") }.joinToString("") { it.drop(1) }
        require(bayrak.all { it in "invFc" }) { "grep: -i -n -v -F -c desteklenir." }
        val liste = args.dropWhile { it.startsWith("-") }
        require(liste.isNotEmpty()) {
            if (giris == null) "grep’ten sonra aradığın değeri ve dosya adını ekle."
            else "grep’ten sonra aradığın değeri ekle."
        }
        require(liste.size > 1 || giris != null) { "Dosya eksik. Aradığın değerden sonra dosya adını ekle." }
        val eslesme = liste.first()
        val duz = 'F' in bayrak
        require(duz || (eslesme.none { it in "\\[]+?()|{}" } && eslesme.count { it == '*' } <= 1)) {
            "grep: bu desen desteklenmiyor. Düz metin için -F kullan."
        }
        val secenek = if ('i' in bayrak) setOf(RegexOption.IGNORE_CASE) else emptySet()
        val desen = Regex(if (duz) Regex.escape(eslesme) else eslesme, secenek)
        val sonuc = oku(liste.drop(1), giris).withIndex()
            .filter { desen.containsMatchIn(it.value) != ('v' in bayrak) }
            .map { if ('n' in bayrak) "${it.index + 1}:${it.value}" else it.value }
        return if ('c' in bayrak) listOf("${sonuc.size}") else sonuc
    }

    private fun awk(args: List<String>, giris: List<String>?): List<String> {
        val sutun = args.firstOrNull()?.let { Regex("""\{\s*print \$(\d{1,2}|NF)\s*\}""").matchEntire(it.trim()) }
            ?: hata("awk '{print \$11}' biçimi desteklenir. Tırnakları unutma.")
        val no = sutun.groupValues[1]
        return oku(args.drop(1), giris).map { satir ->
            val alanlar = satir.trim().split(Regex("\\s+"))
            when (no) {
                "0" -> satir
                "NF" -> alanlar.last()
                else -> alanlar.getOrNull(no.toInt() - 1).orEmpty()
            }
        }
    }

    private fun sort(args: List<String>, giris: List<String>?): List<String> {
        val bayrak = args.filter { it.startsWith("-") }.joinToString("") { it.drop(1) }
        require(bayrak.all { it in "nr" }) { "sort: -n ve -r desteklenir." }
        val satirlar = oku(args.filterNot { it.startsWith("-") }, giris)
        val sirali = if ('n' in bayrak) satirlar.sortedWith(compareBy({ sayi(it) }, { it })) else satirlar.sorted()
        return if ('r' in bayrak) sirali.reversed() else sirali
    }

    private fun sayi(s: String) = s.trim().takeWhile { it.isDigit() }.toLongOrNull() ?: 0L

    private fun uniq(args: List<String>, giris: List<String>?): List<String> {
        val say = args.firstOrNull() == "-c"
        require(args.drop(if (say) 1 else 0).none { it.startsWith("-") }) { "uniq: yalnızca -c desteklenir." }
        val gruplar = mutableListOf<Pair<String, Int>>()
        for (s in oku(if (say) args.drop(1) else args, giris)) {
            val son = gruplar.lastOrNull()
            if (son?.first == s) gruplar[gruplar.lastIndex] = s to son.second + 1 else gruplar.add(s to 1)
        }
        return gruplar.map { (s, n) -> if (say) "${n.toString().padStart(7)} $s" else s }
    }

    private fun kes(ad: String, args: List<String>, giris: List<String>?): List<String> {
        val sayili = args.firstOrNull() == "-n"
        val adet = if (sayili) args.getOrNull(1)?.toIntOrNull() else 10
        require(adet != null && adet in 0..500) { "$ad -n SAYI [DOSYA]" }
        val satirlar = oku(if (sayili) args.drop(2) else args, giris)
        return if (ad == "head") satirlar.take(adet) else satirlar.takeLast(adet)
    }

    private fun say(args: List<String>, giris: List<String>?): List<String> {
        require(args.firstOrNull() == "-l") { "wc -l [DOSYA]" }
        return listOf("${oku(args.drop(1), giris).size}")
    }

    fun isle(satir: String): List<String> {
        val zincir = satir.split('|')
        require(zincir.size <= 6) { "En fazla 6 komut bağlanabilir." }
        var onceki: List<String>? = null
        for (bolum in zincir) {
            val kelimeler = Regex("""'[^']*'|"[^"]*"|[^\s'"]+""").findAll(bolum)
                .map { it.value.trim('\'', '"') }.toList().let { if (it.firstOrNull() == "sudo") it.drop(1) else it }
            val ad = kelimeler.firstOrNull() ?: hata("Boş komut.")
            val args = kelimeler.drop(1)
            onceki = when (ad) {
                "cat" -> oku(args, onceki)
                "grep" -> grep(args, onceki)
                "awk" -> awk(args, onceki)
                "sort" -> sort(args, onceki)
                "uniq" -> uniq(args, onceki)
                "head", "tail" -> kes(ad, args, onceki)
                "wc" -> say(args, onceki)
                else -> {
                    require(onceki == null) { "Borudan sonra grep, awk, sort, uniq, head, tail veya wc kullan." }
                    calis(ad, args)
                }
            }
        }
        return onceki.orEmpty()
    }
}
