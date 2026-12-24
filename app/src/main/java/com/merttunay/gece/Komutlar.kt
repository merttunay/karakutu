package com.merttunay.gece

class Komutlar(private val vaka: Vaka, private val gecmis: List<String>) : Kabuk() {
    private fun dosya(ad: String): String {
        val isim = ad.removePrefix("./")
        require(isim in vaka.dosyalar) { "Dosya yok: $isim" }
        kaynak.add(isim)
        return isim
    }

    override fun metin(ad: String): List<String> {
        return vaka.metinler[dosya(ad)] ?: hata("İkili dosya. file $ad ile türüne bak.")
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
        require(args.take(2).map { it.removePrefix("./") } == listOf("-r","dns.pcap")) { "Lab kullanımı: tshark -r dns.pcap" }
        val filtre = args.drop(2)
        require(filtre.isEmpty() || filtre == listOf("-Y","dns")) { "Filtre: -Y dns veya | grep METİN" }
        dosya("dns.pcap")
        return vaka.paketler
    }

    override fun calis(ad: String, args: List<String>): List<String> {
        return when(ad) {
            "whoami" -> listOf("analist")
            "pwd" -> listOf(vaka.dizin)
            "history" -> gecmis.mapIndexed { i,s -> "${i+1}  $s" }
            "ls" -> {
                require(args.all { it in listOf("-l","-la","-a","-al",".","-1") }) { "ls [-la]" }
                val adlar = if (args.any { 'a' in it }) listOf(".","..")+vaka.dosyalar else vaka.dosyalar
                if (args.any { 'l' in it }) adlar.map { (if (it.startsWith(".")) "dr-xr-xr-x" else "-r--r-----") + "  analist  $it" }
                else if ("-1" in args) adlar else adlar.chunked(2).map { it.joinToString("") { s -> s.padEnd(17) }.trimEnd() }
            }
            "exiftool" -> exif(args)
            "tshark" -> tshark(args)
            "file" -> {
                require(args.isNotEmpty()) { "file DOSYA" }
                args.map {
                    val isim = dosya(it)
                    val tur = when(isim.substringAfterLast('.')) {
                        "pdf" -> "PDF document"
                        "pcap" -> "pcap capture file"
                        "eml" -> "UTF-8 mail text"
                        else -> "ASCII text"
                    }
                    "$isim: $tur"
                }
            }
            else -> hata("$ad: komut bulunamadı. help yaz.")
        }
    }
}
