package com.merttunay.gece

import android.content.Context
import android.graphics.Typeface
import android.view.View
import org.json.JSONArray
import org.json.JSONObject

// Ekran kapansa da kaybolmaması gereken ilerleme. Oturumla birlikte kaydedilir.
class DnsDurumu {
    var asama = 0
    val acilan = mutableSetOf<String>()
    var secili = ""
    var eklenen = 0

    fun kayit(): JSONObject = JSONObject().put("asama", asama).put("acilan", JSONArray(acilan))
        .put("secili", secili).put("eklenen", eklenen)

    companion object {
        fun yukle(veri: JSONObject?) = DnsDurumu().apply {
            if (veri == null) return@apply
            asama = veri.optInt("asama").coerceIn(0, 2)
            veri.optJSONArray("acilan")?.let { liste -> repeat(liste.length()) { acilan.add(liste.optString(it)) } }
            secili = veri.optString("secili")
            eklenen = veri.optInt("eklenen").coerceIn(0, 3)
        }
    }
}

// Eğitimin DNS adımı: önce kayıtlara dokunarak bak, sonra aracı tanı ve komutu parçalarından kur.
class DnsAdimi(
    context: Context,
    private val vaka: Vaka,
    private val durum: DnsDurumu,
    private val kapat: () -> Unit,
    private val calistir: (String) -> Unit
) : Sayfa(context) {
    // Her kayıt "1  192.0.2.21 -> 192.0.2.1 DNS Standard query A ders.ada.test" biçiminde. İlk IP soran bilgisayar, sonuncu bölüm sorulan adres.
    private val sorgular = vaka.paketler.map { it.substringAfter("  ").substringBefore(' ') to it.substringAfterLast(' ') }
    private val parcalar = listOf(
        "tshark" to "Ağ kayıtlarını okuyan araç.",
        "-r dns.pcap" to "-r, read yani oku demek. dns.pcap okunacak ağ kaydı.",
        "| grep ${vaka.alan}" to "| çıktıyı sonraki komuta aktarır. grep yalnızca bu adresin geçtiği satırları bırakır."
    )

    // Önceki aşamaya döner. İlk aşamadaysa ekranı kapatır.
    fun geri() = if (durum.asama > 0) gec(durum.asama - 1) else kapat()

    private fun kart(ip: String, adres: String) = sutun().apply {
        val acik = ip in durum.acilan
        val metin = if (acik) adres else "Dokun ve bak"
        panel(12, 10, if (ip == durum.secili) NANE else KENAR)
        minimumHeight = dp(64)
        addView(yazi(ip, 15, KREM, true).apply { typeface = Typeface.MONOSPACE })
        addView(yazi(metin, 14, if (acik) NANE else SOLUK))
        isFocusable = true
        isSelected = ip == durum.secili
        contentDescription = "$ip. $metin"
        setOnClickListener {
            durum.acilan.add(ip)
            durum.secili = ip
            goster()
        }
    }

    private fun bak() {
        mesaj(R.drawable.ofis, "Ağ ekibi", "Laboratuvardaki 8 bilgisayarın sorduğu adresler burada. ${vaka.alan} adresini hangisi aramış?")
        for (ikili in sorgular.chunked(2)) {
            ana.addView(satir().apply {
                ikili.forEachIndexed { i, (ip, adres) ->
                    addView(kart(ip, adres), genis().apply { if (i > 0) marginStart = dp(8) })
                }
            }, -1, -2)
            ara(8)
        }
        eylem("Sahte adresi arayan bu") {
            when (durum.secili) {
                "" -> bilgi("Bir bilgisayar seç", "Kartlara dokununca hangi adresi sorduğunu görürsün.")
                vaka.ip -> gec(1)
                else -> bilgi("Tekrar bak", "${durum.secili} okulun kendi adresini sormuş. Aradığın adres ${vaka.alan}.")
            }
        }
    }

    private fun bilgiKarti(ad: String, metin: String) {
        ana.addView(sutun().apply {
            panel(14, 12)
            addView(yazi(ad, 18, SARI, true))
            addView(yazi(metin))
        }, -1, -2)
        ara()
    }

    private fun tani() {
        ana.addView(yazi("Buldun  •  ${vaka.ip}", 22, NANE, true))
        ara()
        bilgiKarti("DNS", "Az önce DNS kayıtlarını inceledin. Bilgisayar bir siteyi açmadan önce adının hangi IP adresine ait olduğunu DNS’e sorar. İnternetin telefon rehberi gibi.")
        bilgiKarti("tshark", "Burada 8 kayıt vardı. Gerçek bir ağda binlerce olur ve tek tek bakılmaz. Güvenlik analistleri Wireshark’ı veya onun terminaldeki hâli tshark’ı kullanır. Kayıtta okun solu soruyu soran bilgisayar, sağı okulun DNS sunucusu.")
        eylem("Komutu birlikte kuralım  →") { gec(2) }
    }

    private fun kur() {
        val hazir = durum.eklenen == parcalar.size
        ana.addView(yazi("Az önce elle yaptığını şimdi komuta yaptır. Parçalara sırayla dokun. Önce araç, sonra dosya, en son aradığın adres.", 16, SOLUK))
        ara()
        ana.addView(yazi("$ " + parcalar.take(durum.eklenen).joinToString(" ") { it.first } + if (hazir) "" else " ▊", 17, NANE).apply {
            typeface = Typeface.MONOSPACE
            background = context.kutu(KONSOL, KENAR)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }, -1, -2)
        ara()
        for (i in listOf(2, 0, 1)) {
            val (parca, anlam) = parcalar[i]
            if (i < durum.eklenen) bilgiKarti(parca, anlam)
            else {
                ana.addView(tus(parca) {
                    if (i == durum.eklenen) { durum.eklenen++; goster() }
                    else bilgi("Sıra bunda değil", if (durum.eklenen == 0) "Komut her zaman aracın adıyla başlar." else "Önce tshark’a hangi dosyayı okuyacağını söyle.")
                }, -1, -2)
                ara()
            }
        }
        if (hazir) eylem("Terminalde çalıştır  →") { calistir(parcalar.joinToString(" ") { it.first }) }
    }

    private fun gec(yeni: Int) {
        durum.asama = yeni
        goster()
        scrollTo(0, 0)
    }

    private fun goster() {
        ana.removeAllViews()
        ust(listOf("1/3   Kayıtlara bak", "2/3   Aracı tanı", "3/3   Komutu kur")[durum.asama], ::geri, null, if (durum.asama > 0) "Önceki aşama" else "Terminale dön")
        when (durum.asama) {
            0 -> bak()
            1 -> tani()
            else -> kur()
        }
    }

    init {
        setBackgroundColor(GECE)
        isClickable = true
        goster()
    }
}
