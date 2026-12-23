package com.merttunay.gece

class Komutlar(private val vaka: Vaka, private val gecmis: List<String>) {
    val kaynak = mutableListOf<String>()

    private fun dosya(ad: String): String {
        val isim = ad.removePrefix("./")
        require(isim in vaka.dosyalar) { "Dosya yok: $isim" }
        kaynak.add(isim)
        return isim
    }

    private fun metin(ad: String): List<String> {
        return vaka.metinler[dosya(ad)] ?: throw IllegalArgumentException("İkili dosya. file $ad ile türüne bak.")
    }

    private fun oku(girdi: List<String>?, adlar: List<String>): List<String> {
        if (adlar.isNotEmpty()) {
            kaynak.clear()
            return adlar.flatMap { metin(it) }
        }
        return girdi ?: throw IllegalArgumentException("Dosya adı ekle veya önceki komutun çıktısını | ile aktar.")
    }

    private fun grep(args: List<String>, giris: List<String>?): List<String> {
        val bayrak = args.takeWhile { it.startsWith("-") }.joinToString("")
        require(bayrak.all { it in "-invFc" }) { "grep: -i -n -v -F -c desteklenir." }
        val liste = args.dropWhile { it.startsWith("-") }
        require(liste.isNotEmpty()) {
            if (giris == null) "grep’ten sonra aradığın değeri ve dosya adını ekle."
            else "grep’ten sonra aradığın değeri ekle."
        }
        require(liste.size > 1 || giris != null) {
            "Dosya eksik. Aradığın değerden sonra dosya adını ekle."
        }
        val eslesme = liste.first()
        val duz = 'F' in bayrak
        require(duz || (eslesme.none { it in "\\[]+?()|{}" } && eslesme.count { it == '*' } <= 1)) {
            "grep: bu desen desteklenmiyor. Düz metin için -F kullan."
        }
        val secenek = if ('i' in bayrak) setOf(RegexOption.IGNORE_CASE) else emptySet()
        val desen = Regex(if (duz) Regex.escape(eslesme) else eslesme, secenek)
        val sonuc = oku(giris, liste.drop(1)).mapIndexedNotNull { i, s ->
            val buldu = desen.containsMatchIn(s)
            if (buldu == ('v' in bayrak)) null else if ('n' in bayrak) "${i+1}:$s" else s
        }
        return if ('c' in bayrak) listOf(sonuc.size.toString()) else sonuc
    }

    private fun exif(args: List<String>): List<String> {
        val alanlar = args.filter { it.startsWith("-") }.map { it.drop(1).lowercase() }
        val adlar = args.filterNot { it.startsWith("-") }.flatMap {
            if (it == "*.pdf") vaka.belgeler.sorted() else listOf(it)
        }
        require(adlar.isNotEmpty()) { "exiftool [-Subject] DOSYA.pdf" }
        return adlar.flatMap { ad ->
            val isim = dosya(ad)
            require(isim.endsWith(".pdf")) { "Labda yalnız PDF üst verisi var." }
            val baslik = if (adlar.size > 1) listOf("======== $isim") else emptyList()
            val alan = vaka.meta(isim).filterKeys { alanlar.isEmpty() || it.lowercase().replace(" ","") in alanlar }
            require(alan.isNotEmpty()) { "Etiket bulunamadı." }
            baslik + alan.map { (k,v) -> "${k.padEnd(12)}: $v" }
        }
    }

    private fun tshark(args: List<String>): List<String> {
        require(args.take(2) == listOf("-r","dns.pcap")) { "Lab kullanımı: tshark -r dns.pcap" }
        val filtre = args.drop(2)
        require(filtre.isEmpty() || filtre == listOf("-Y","dns")) { "Filtre: -Y dns veya | grep METİN" }
        dosya("dns.pcap")
        return vaka.paketler
    }

    private fun calis(k: String, args: List<String>, giris: List<String>?): List<String> {
        return when(k) {
            "whoami" -> listOf("analist")
            "pwd" -> listOf(vaka.dizin)
            "history" -> gecmis.mapIndexed { i,s -> "${i+1}  $s" }
            "ls" -> {
                require(args.all { it in listOf("-l","-la","-a","-al",".","-1") }) { "ls [-la]" }
                val adlar = if (args.any { 'a' in it }) listOf(".","..")+vaka.dosyalar else vaka.dosyalar
                if (args.any { 'l' in it }) adlar.map { (if (it.startsWith(".")) "dr-xr-xr-x" else "-r--r-----") + "  analist  $it" }
                else if ("-1" in args) adlar else adlar.chunked(2).map { it.joinToString("") { s -> s.padEnd(17) }.trimEnd() }
            }
            "cat" -> oku(giris,args)
            "grep" -> grep(args,giris)
            "exiftool" -> exif(args)
            "tshark" -> tshark(args)
            "file" -> {
                require(args.isNotEmpty()) { "file DOSYA" }
                args.map {
                    val ad = dosya(it)
                    val tur = when(ad.substringAfterLast('.')) {
                        "pdf" -> "PDF document"
                        "pcap" -> "pcap capture file"
                        "eml" -> "UTF-8 mail text"
                        else -> "ASCII text"
                    }
                    "$ad: $tur"
                }
            }
            "head","tail" -> {
                val sayili = args.firstOrNull() == "-n"
                val adet = if (sayili) args.getOrNull(1)?.toIntOrNull() else 10
                require(adet != null && adet in 0..500) { "$k -n SAYI [DOSYA]" }
                val satirlar = oku(giris, if (sayili) args.drop(2) else args)
                if (k=="head") satirlar.take(adet) else satirlar.takeLast(adet)
            }
            "sort" -> oku(giris,args).sorted()
            "uniq" -> {
                val say = args.firstOrNull() == "-c"
                val satirlar = oku(giris,if(say) args.drop(1) else args)
                val sonuc = mutableListOf<String>()
                var n = 0
                for ((i,s) in satirlar.withIndex()) {
                    n++
                    if (s != satirlar.getOrNull(i+1)) {
                        sonuc.add(if(say) "$n $s" else s)
                        n = 0
                    }
                }
                sonuc
            }
            "wc" -> {
                require(args.firstOrNull()=="-l") { "wc -l [DOSYA]" }
                listOf(oku(giris,args.drop(1)).size.toString())
            }
            else -> throw IllegalArgumentException("$k: komut bulunamadı. help yaz.")
        }
    }

    fun isle(satir: String): List<String> {
        val zincir = satir.split('|')
        require(zincir.size <= 6) { "En fazla 6 komut bağlanabilir." }
        var onceki: List<String>? = null
        for ((i,bolum) in zincir.withIndex()) {
            val kelimeler = Regex("""'[^']*'|"[^"]*"|[^\s'"]+""").findAll(bolum).map {
                it.value.trim('\'', '"')
            }.toList()
            val ad = kelimeler.firstOrNull() ?: throw IllegalArgumentException("Boş komut.")
            if (i>0) require(ad in listOf("grep","head","tail","sort","uniq","wc")) { "Boru sonrası süzme komutu kullan." }

            onceki = calis(ad, kelimeler.drop(1), onceki)
        }
        return onceki.orEmpty()
    }
}
