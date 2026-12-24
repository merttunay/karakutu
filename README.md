# Karakutu

**Android için Türkçe, internetsiz çalışan bir siber güvenlik ve dijital iz sürme oyunu.**

Sahte bir burs e-postası kampüste dolaşıyor. Oyuncu bir gece nöbetini devralır, kayıtları gerçek komutlarla inceler, kanıtları birleştirir ve tuzağı kimin kurduğunu bulur.

Sürüm **0.20.3** · [APK’yı indir](https://github.com/merttunay/karakutu/releases/latest) · [Cevap anahtarı](CEVAP_ANAHTARI.md)

| Oda | Ağ haritası | Terminal | Kali araçları |
| :---: | :---: | :---: | :---: |
| <img src="docs/oda.jpg" width="200" alt="Yağmurlu gecede masasında çalışan analist ve sıradaki vaka"> | <img src="docs/ag.jpg" width="200" alt="Bir duyurunun okuldan telefona giderken değiştiğini gösteren harita"> | <img src="docs/terminal.jpg" width="200" alt="grep çıktısında silinen dosyanın bulunduğu terminal"> | <img src="docs/kapi.jpg" width="200" alt="hydra denemesinin fail2ban tarafından kesildiği terminal"> |

## İçindekiler

- [Amaç](#amaç)
- [Nasıl çalışıyor?](#nasıl-çalışıyor)
- [Bölümler ve kazandırdıkları](#bölümler-ve-kazandırdıkları)
- [Öne çıkan özellikler](#öne-çıkan-özellikler)
- [Kurulum](#kurulum)
- [Oynanış](#oynanış)
- [Teknik yapı](#teknik-yapı)
- [Testler](#testler)
- [Geliştirme ortamı](#geliştirme-ortamı)
- [Sınırlar](#sınırlar)
- [Kaynaklar](#kaynaklar)

## Amaç

Güvenlik tavsiyeleri çoğu zaman tek cümledir: “Şüpheli bağlantıya tıklama”, “Güçlü şifre kullan”. Bu cümleler ne yapılacağını söyler ama nedenini göstermez. Bağlantıya tıklanınca ne olur, olay kayıtlarda nasıl iz bırakır, bir uzman o izi nasıl bulur?

Bunu denemek de kolay değildir. Araçları kurmak, uygun kayıtları bulmak ve başkasının sistemine zarar vermeyecek güvenli bir ortam hazırlamak gerekir.

Karakutu bu boşluğu bir hikâyeyle doldurur:

- **Hazırlık istemez.** Terminal, kayıtlar ve ağ telefonun içinde kurgulanır. Hiçbir komut gerçek bir sisteme ulaşmaz.
- **Ezber yerine kanıt ister.** Doğru cevabı tahmin etmek yetmez, oyuncunun o cevabı gösteren kaydı açmış olması gerekir.
- **Saldırıyı savunmayla birlikte gösterir.** Oyuncu bir şifre saldırısını izinli olarak dener, savunmayı kurar ve aynı saldırının bu kez yarıda kesildiğini görür.
- **Ön bilgi beklemez.** Terimler ilk geçtikleri yerde açıklanır. İlk vaka rehberlidir, sonrakilerde yardım azalır.

Hedef kitlesi, siber güvenliği merak eden ama terminal kullanmamış kişilerdir.

## Nasıl çalışıyor?

Vakalar aynı düşünme sırasını izler:

1. **İhbar gelir.** Bir öğrenci, laboratuvar veya ağ ekibi sorununu anlatır.
2. **Kayıtlar incelenir.** Oyuncu komut yazar, komutu parçalardan kurar ya da haritadaki noktalara dokunur.
3. **Bulgu kaydedilir.** Oyun, cevabın dayandığı kaydın gerçekten görülüp görülmediğini kontrol eder.
4. **Müdahale edilir.** Cihaz ağdan ayrılır, oturum kapatılır veya olay raporlanır. Yanlış kararın nedeni açıklanır.

Örneğin bir bilgisayarın sahte bir adresi sorgulaması, o bilgisayardan belge sızdığını tek başına kanıtlamaz. Bu yüzden oyuncu önce DNS kaydındaki IP adresini bir cihazla eşleştirir, ardından belgenin gerçekten gönderildiğini ve gizli olduğunu iki ayrı kaynaktan doğrular.

## Bölümler ve kazandırdıkları

Hikâye tek bir gecede geçer. Dört ana bölüm istenen sırayla açılabilir. Hepsi çözülünce kapanış bölümü **Son İz** gelir.

| Saat | Bölüm | Oyuncu ne yapar? | Ne öğrenir? | Araçlar |
| --- | --- | --- | --- | --- |
| 21:46 | **Sahte Burs** | Sahte e-postadan sızan belgeye ve onu gönderen bilgisayara ulaşır. | Oltalama, alan adı okuma, DNS kaydı, üst veri, cihazı ağdan ayırma | `cat` `grep` `tshark` `exiftool` |
| 22:37 | **İkiz Sinyal** | Aynı adı taşıyan iki Wi-Fi ağından hangisinin sahte olduğunu bulur. | Taklit ağ, sahte giriş sayfası, otomatik bağlanma riski | Dokunarak |
| 23:15 | **Aradaki Yabancı** | Bir duyurunun yolda nasıl değiştiğini haritada izler. | Araya girme saldırısı, HTTP ile HTTPS farkı, sertifika uyarısı | Dokunarak |
| 02:18 | **Gece Oturumu** | Silinen bir projenin izini sürer ve oturumun durumuna göre karar verir. | Günlükleri ilişkilendirme, oturum takibi, olaya müdahale | `cat` `grep` |
| 03:30 | **Son İz** | Önceki bölümlerin kanıtlarını birleştirir. | Farklı kaynaklardan tek sonuca varma | Olay panosu |
| 00:54 | **Kapıdaki Deneme** (ek görev) | Bir şifre saldırısını kayıtlarda bulur, izinli test yapar, savunmayı kurar. | Kaba kuvvet saldırısı, port tarama, güçlü şifre, deneme sınırı | `awk` `sort` `uniq` `nmap` `hydra` `passwd` `fail2ban-client` |

Sahte Burs’un bir de **puanlı** sürümü vardır. Adres, cihaz ve belge her yeni denemede yeniden üretilir. **Hikâye 02 · Çifte Çekim** henüz oynanamayan bir tanıtım kartıdır.

## Öne çıkan özellikler

- **Çalışan bir terminal.** Komutlar hazır cevaplarla eşleştirilmez, gerçekten yorumlanır. Oyuncu farklı bir komutla da aynı kanıta ulaşabilir ve `|` ile altı komuta kadar birbirine bağlayabilir.
- **Her denemede yeni vaka.** Puanlı vakaların cihazları, adresleri ve dosyaları rastgele üretilir.
- **Kademeli yardım.** Gece Oturumu’nda önce nereye bakılacağı, sonra nasıl aranacağı anlatılır. Hazır komut en son gelir.
- **Kaldığı yerden devam.** İlerleme her adımda cihazda saklanır. Sahte Burs ve Gece Oturumu’nda yarım yazılmış komut bile durur.
- **Yanlıştan öğrenme.** Hatalı kararın gerekçesi yazılır, incelenen kayıtlar ekranda kalır.
- **Gizlilik.** Uygulama hiçbir izin istemez, internete bağlanmaz, telefondaki dosyaları okumaz.
- **Hikâye.** Açılışta üç sayfalık bir çizgi roman, vakalar boyunca süren karakterler ve bir kapanış sahnesi vardır.

## Kurulum

1. [Son sürümün sayfasından](https://github.com/merttunay/karakutu/releases/latest) `.apk` dosyasını Android 8 veya üzeri bir telefona indir.
2. Dosyayı aç. Uygulama Google Play’den gelmediği için Android uyarı gösterebilir ve tarayıcıya yükleme izni isteyebilir.
3. Kurulum bitince tarayıcıya verdiğin izni geri kapat.

Yeni sürüm eskisinin üstüne kurulur, ilerleme silinmez.

## Oynanış

**Başlangıç.** Odada **E-postayı aç** ile ilk vaka başlar. **Vakalar** sekmesi bütün bölümleri, **Profil** sekmesi rozetleri ve sonuçları gösterir.

**Terminal.** Turkuaz düğmeler komutu hazırlamaya yardım eder, sarı düğmeler karar içindir. Komutlar elle de yazılabilir.

| Komut | İşlevi |
| --- | --- |
| `ls`, `cat DOSYA`, `grep METİN DOSYA` | Dosyaları listeler, okur, içinde arar |
| `bulgu DEĞER` | Bulunan kanıtı kaydeder |
| `izole LAB-XX` | Sahte Burs’ta cihazı ağdan ayırır |
| `kapat S-XX`, `rapor` | Gece Oturumu’nda açık oturumu kapatır, kapalı oturumu bildirir |
| `gorev`, `ipucu`, `help` | İlerlemeyi, ipucunu ve komut listesini gösterir |
| `lab`, `gece`, `yeni` | Eğitim, Gece Oturumu ve puanlı Sahte Burs arasında geçer |

**Puanlama.** Gece Oturumu ve puanlı Sahte Burs 1000 puanla başlar. Diğer bölümler puansızdır.

| Durum | Etkisi |
| --- | --- |
| Yanlış bulgu veya müdahale | −150 puan |
| Gece Oturumu’nda ilk iki ipucu | Ücretsiz |
| Gece Oturumu’nda hazır komut, puanlı Sahte Burs’ta adımın ilk ipucu | −35 puan |
| Komut yazım hatası | Puan düşmez |
| Üç yanlış karar | Vaka başka bir ekibe devredilir, puan kazanılmaz |

Puanlı kararlar **Onayla** denmeden uygulanmaz.

## Teknik yapı

| | |
| --- | --- |
| Dil | Kotlin |
| Arayüz | Android View sistemi ve Canvas çizimleri. Ek arayüz kütüphanesi yok. |
| Android sürümü | En düşük 8.0 (API 26), hedef API 37 |
| Veri saklama | SharedPreferences içinde JSON |
| Derleme | Gradle 9.6, Android Gradle Plugin 9.4 |
| Test | JUnit 4 |
| Boyut | 28 Kotlin dosyası, yaklaşık 5.400 satır uygulama ve 900 satır test kodu |

### Genel yapı

Oyunun kuralları ekranlardan ayrıdır. Kural dosyaları Android arayüzüne bağlı olmadığı için telefon veya emülatör olmadan test edilir.

```mermaid
flowchart TD
    A["MainActivity<br>geçişler, kayıt, ses"] --> B["Oda ve menü<br>Masa, AnaMenu"]
    A --> C[TerminalEkrani]
    A --> D[KapiEkrani]
    A --> E[AgEkrani]
    A --> F[NobetRaporu]
    C --> G["Terminal<br>adım, kanıt, puan"]
    G --> H["Vaka ve GeceOturumu<br>kurgusal kayıtlar"]
    G --> I[Komutlar]
    I --> J["Kabuk<br>ortak komut yorumlayıcı"]
    D --> K[KapiVakasi]
    K --> J
    E --> L[AgVakasi]
    F --> M[DosyaAkisi]
```

### Bir komutun yolculuğu

`tshark -r dns.pcap | grep ada-kayit.test` yazıldığında:

1. `TerminalEkrani` satırı alır. Puanlı bir karar komutuysa önce onay ister.
2. `Terminal` komutun oyun komutu mu, yoksa inceleme komutu mu olduğunu ayırır.
3. `Kabuk` satırı `|` işaretinden böler ve her parçanın çıktısını sonrakine aktarır.
4. `Komutlar` `tshark` için vakanın kurgusal DNS kayıtlarını verir, `grep` bunları süzer.
5. `Terminal` çıktıda aranan kanıtın görünüp görünmediğine bakar ve sıradaki adımı belirler.
6. `Kariyer` durumu güncelleyip JSON’a çevirir, `MainActivity` cihaza kaydeder.
7. `TerminalCiktisi` sonucu renklendirip gösterir.

### Kaynak dosyaları

Kod `app/src/main/java/com/merttunay/gece` dizinindedir.

**Oyun kuralları**

| Dosya | Görevi |
| --- | --- |
| `Vaka.kt` | Sahte Burs’un e-posta, DNS, cihaz, aktarım ve PDF kayıtlarını üretir. |
| `GeceOturumu.kt` | Gece Oturumu’nun ihbarını, günlüklerini ve doğru müdahalesini belirler. |
| `Terminal.kt` | Kanıtları, bulguları, ipuçlarını, hataları ve puanı yönetir. |
| `Kabuk.kt` | İki terminalin ortak yorumlayıcısı: `cat`, `grep`, `awk`, `sort`, `uniq`, `head`, `tail`, `wc` ve `\|`. |
| `Komutlar.kt` | `Kabuk` üzerine `ls`, `file`, `tshark`, `exiftool` gibi vaka komutlarını ekler. |
| `KapiVakasi.kt` | Kapıdaki Deneme’nin sunucusunu, `nmap`, `hydra`, `passwd` ve `fail2ban-client` komutlarını canlandırır. |
| `AgVakasi.kt` | İkiz Sinyal ve Aradaki Yabancı’nın adımlarını ve kararlarını yönetir. |
| `DosyaAkisi.kt` | Son İz’de seçilen kanıtları doğrular. |
| `Kariyer.kt` | Açık oturumları, sonuçları, toplam puanı ve sıradaki bölümü tutar. |

**Ekranlar**

| Dosya | Görevi |
| --- | --- |
| `MainActivity.kt` | Ekranlar arası geçişi, kaydı ve sesi yönetir. |
| `Masa.kt`, `MasaEfektleri.kt` | Odayı, ihbarı ve yağmur, buhar, monitör animasyonlarını çizer. |
| `AnaMenu.kt` | Vaka listesi, profil, rozetler ve sonuçlar. |
| `TerminalEkrani.kt`, `TerminalCiktisi.kt`, `PostaKarti.kt` | Terminalin düğmeleri ve komut satırı, sonuç alanı, e-posta penceresi. |
| `OlaySahnesi.kt`, `BulguPanosu.kt` | Konuşan karakterin mesajı ve toplanan kanıtların panosu. |
| `DnsAdimi.kt`, `CihazAyirma.kt` | DNS adımının görsel anlatımı ve cihazın ağdan ayrılma sahnesi. |
| `AgEkrani.kt`, `AgCizimi.kt` | Ağ vakaları, sinyal ve paket çizimleri. |
| `KapiEkrani.kt` | Kapıdaki Deneme’nin terminali ve komut parçaları. |
| `NobetRaporu.kt` | Son İz’in olay panosu ve yakalanma sahnesi. |
| `GirisHikayesi.kt`, `CizgiRoman.kt` | Açılıştaki çizgi roman. |
| `Gorsel.kt`, `Sayfa.kt` | Ortak renkler, düğmeler ve ekran iskeleti. |

### Tasarım kararları

- **Kayıtlar tohumdan üretilir.** Her vaka bir rastgele sayı tohumuyla oluşur. Oyun bütün dosyaları değil yalnızca tohumu saklar ve vaka açılınca aynı kayıtları yeniden üretir.
- **Kanıt sırası korunur.** Sırası gelmeden açılan bir kayıt sayılmaz. Oyuncu ne aradığını öğrenince o kayda yeniden bakar, böylece soru geldiğinde cevap ekrandadır.
- **Savunma durumu gerçekten değiştirir.** `fail2ban-client` ile konan sınır saklanır. Bu yüzden aynı `hydra` komutu kuraldan önce ve sonra farklı sonuç verir, denemeler sunucu kaydına da düşer.
- **Eski kayıtlar korunur.** Yeni alanlar eksikse varsayılan değer kullanılır, güncelleme ilerlemeyi silmez.

## Testler

60 birim testi oyunun kurallarını denetler:

| Test dosyası | Sayı | Neyi denetler? |
| --- | ---: | --- |
| `KariyerTest` | 32 | Vakaların baştan sona çözümü, kanıt sırası, puan, ipucu, kayıt ve geri yükleme |
| `KapiVakasiTest` | 16 | Kali araçlarının davranışı, izin sınırı, savunmanın etkisi |
| `AgVakasiTest` | 6 | Ağ vakalarının adımları ve yanlış seçimler |
| `DosyaAkisiTest` | 4 | Son İz’de kanıt seçimi ve bozuk kayıtlar |
| `KabukTest` | 2 | Komutların birbirine bağlanması ve hatalı satırlar |

```bash
./gradlew testDebugUnitTest
```

## Geliştirme ortamı

1. Depoyu klonla ve `settings.gradle.kts` dosyasının bulunduğu klasörü Android Studio ile aç.
2. Android SDK 37’yi kur, Gradle eşitlemesini bekle.
3. **Run** ile çalıştır veya APK üret:

```bash
./gradlew assembleDebug
```

Dosya, `app/build/outputs/apk/debug` klasöründe oluşur.

## Sınırlar

- Bütün kişiler, adresler, şifreler ve kayıtlar kurgudur. `.test` alan adları ve `192.0.2.x`, `203.0.113.x` adresleri örnek kullanım için ayrılmıştır.
- Komutlar işletim sisteminde çalışmaz. Uygulama gerçek ağları taramaz, gerçek şifre denemez.
- `tshark`, `exiftool`, `nmap`, `hydra` ve `fail2ban-client` çıktıları sadeleştirilmiştir. Gerçek araçlarda daha fazla seçenek ve alan bulunur.
- Kayıtlar yalnızca cihazdadır. Uygulama kaldırılınca veya verileri temizlenince silinir.

`nmap` ve `hydra` gibi araçlar gerçek hayatta yalnızca kendi sisteminde veya açık izin aldığın yerde kullanılmalıdır. Oyunda da şifre testi izin onayı olmadan başlamaz.

## Kaynaklar

- [TShark kılavuzu](https://www.wireshark.org/docs/man-pages/tshark.html)
- [Nmap](https://www.kali.org/tools/nmap/), [Hydra](https://www.kali.org/tools/hydra/) ve [ExifTool](https://www.kali.org/tools/libimage-exiftool-perl/) · Kali Linux araç kataloğu
- Zarf, klasör, kilit, uyku ve kalp simgeleri [Twemoji](https://github.com/twitter/twemoji/tree/master/assets/72x72) koleksiyonundan, değiştirilmeden alınmıştır. © 2019 Twitter, Inc. ve katkıda bulunanlar, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
