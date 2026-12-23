package com.merttunay.gece

import android.content.Context
import android.graphics.Typeface
import android.view.View

// Eğitimin DNS adımı: önce kayıtlara dokunarak bak, sonra aracı tanı ve komutu parçalarından kur.
class DnsAdimi(
    context: Context,
    private val vaka: Vaka,
    private val geri: () -> Unit,
    private val calistir: (String) -> Unit
) : Sayfa(context) {
    private var asama = 0
    private val acilan = mutableSetOf<String>()
    private var secili = ""
    private var eklenen = 0

    // Her kayıt "1  192.0.2.21 DNS A ders.ada.test" biçiminde. İkinci bölüm IP, sonuncusu sorulan adres.
    private val sorgular = vaka.paketler.map { it.substringAfter("  ").substringBefore(' ') to it.substringAfterLast(' ') }
    private val parcalar = listOf(
        "tshark" to "Ağ kayıtlarını okuyan araç.",
        "-r dns.pcap" to "-r, read yani oku demek. dns.pcap okunacak ağ kaydı.",
        "| grep ${vaka.alan}" to "| çıktıyı sonraki komuta aktarır. grep yalnızca bu adresin geçtiği satırları bırakır."
    )

    private fun kart(ip: String, adres: String) = sutun().apply {
        val acik = ip in acilan
        val metin = if (acik) adres else "Dokun ve bak"
        background = context.kutu(PANEL, if (ip == secili) NANE else KENAR)
        setPadding(dp(12), dp(10), dp(12), dp(10))
        minimumHeight = dp(64)
        addView(yazi(ip, 15, KREM, true).apply { typeface = Typeface.MONOSPACE })
        addView(yazi(metin, 14, if (acik) NANE else SOLUK))
        isFocusable = true
        isSelected = ip == secili
        contentDescription = "$ip. $metin"
        setOnClickListener {
            acilan.add(ip)
            secili = ip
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
            when (secili) {
                "" -> bilgi("Bir bilgisayar seç", "Kartlara dokununca hangi adresi sorduğunu görürsün.")
                vaka.ip -> gec(1)
                else -> bilgi("Tekrar bak", "$secili okulun kendi adresini sormuş. Aradığın adres ${vaka.alan}.")
            }
        }
    }

    private fun bilgiKarti(ad: String, metin: String) {
        ana.addView(sutun().apply {
            background = context.kutu(PANEL, KENAR)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            addView(yazi(ad, 18, SARI, true))
            addView(yazi(metin))
        }, -1, -2)
        ara()
    }

    private fun tani() {
        ana.addView(yazi("Buldun  •  ${vaka.ip}", 22, NANE, true))
        ara()
        bilgiKarti("DNS", "Az önce DNS kayıtlarını inceledin. Bilgisayar bir siteyi açmadan önce adının hangi IP adresine ait olduğunu DNS’e sorar. İnternetin telefon rehberi gibi.")
        bilgiKarti("tshark", "Burada 8 kayıt vardı. Gerçek bir ağda binlerce olur ve tek tek bakılmaz. Güvenlik analistleri Wireshark’ı veya onun terminaldeki hâli tshark’ı kullanır.")
        eylem("Komutu birlikte kuralım  →") { gec(2) }
    }

    private fun kur() {
        val hazir = eklenen == parcalar.size
        ana.addView(yazi("Az önce elle yaptığını şimdi komuta yaptır. Parçalara sırayla dokun. Önce araç, sonra dosya, en son aradığın adres.", 16, SOLUK))
        ara()
        ana.addView(yazi("$ " + parcalar.take(eklenen).joinToString(" ") { it.first } + if (hazir) "" else " ▊", 17, NANE).apply {
            typeface = Typeface.MONOSPACE
            background = context.kutu(0xFF090D20.toInt(), KENAR)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }, -1, -2)
        ara()
        for (i in listOf(2, 0, 1)) {
            val (parca, anlam) = parcalar[i]
            if (i < eklenen) bilgiKarti(parca, anlam)
            else {
                ana.addView(tus(parca) {
                    if (i == eklenen) { eklenen++; goster() }
                    else bilgi("Sıra bunda değil", if (eklenen == 0) "Komut her zaman aracın adıyla başlar." else "Önce tshark’a hangi dosyayı okuyacağını söyle.")
                }, -1, -2)
                ara()
            }
        }
        if (hazir) eylem("Terminalde çalıştır  →") { calistir(parcalar.joinToString(" ") { it.first }) }
    }

    private fun gec(yeni: Int) {
        asama = yeni
        goster()
        scrollTo(0, 0)
    }

    private fun goster() {
        ana.removeAllViews()
        ust(listOf("1/3   Kayıtlara bak", "2/3   Aracı tanı", "3/3   Komutu kur")[asama], geri, null)
        when (asama) {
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
