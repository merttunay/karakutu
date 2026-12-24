# Karakutu · v0.20.2

Karakutu, bir öğrenci yurdunda başlayan çevrimdışı siber güvenlik oyunu. Ece’nin ilettiği burs e-postasını incele, kampüs kafesindeki Wi-Fi bilmecesini çöz ve bir duyurunun yolda nasıl değiştiğini keşfet. Laboratuvardan gelen ihbarı araştırıp gecenin sonunda burs tuzağını kimin kurduğunu bul.

## İndir ve oyna

[**Son sürümün sayfasındaki**](https://github.com/merttunay/karakutu/releases/latest) `.apk` dosyasını Android 8 veya üzeri bir telefona indirip aç. Telefon sorarsa tarayıcına bu kaynaktan yükleme izni ver. Uygulama Google Play’den gelmediği için Android uyarı gösterebilir. Uygulama hiçbir izin istemez ve internete bağlanmaz.

## İlk nöbetin

Geçen dönem Ece tam karşında otururken onun hesabından şüpheli bir burs mesajı geldi. O geceden sonra kampüsteki öğrencilerin yardım isteyebileceği Karakutu’yu birlikte kurdunuz. Şimdi Ece kampüsün yazılım turnuvasında finalde. Projeler sabah dokuzda teslim edilecek, bu gece mesajlara bakma sırası sende.

İlk açılışta bu hikâyeyi üç sayfalık bir çizgi roman anlatır. Kareler sırayla kendiliğinden açılır, dokunmak hızlandırır. Sayfayı **Devam et** ile sen çevirirsin. Sonda **Nöbeti devral** ile başla. **Girişi atla** seni doğrudan odaya götürür. Kayıtlı oyuncular **Profil → Karakutu nasıl başladı?** ile üç sayfayı ilerlemelerini değiştirmeden tekrar görebilir.

## Nöbet boyunca

İlk kez oynarken odada **E-postayı aç** ile başla. **Vakalar** sekmesinde dört ana bölümü istediğin sırayla açabilirsin. Her bölümün ilerlemesi ayrı saklanır.

1. **21:46 · Sahte Burs** — Ece’nin ilettiği e-postadaki adresi kontrol et. DNS kayıtlarına önce dokunarak bak, sonra komutu parçalarından kur. Geri tuşu bir önceki aşamaya döner, açtığın kartlar ve kurduğun komut korunur. Terminaldeki kayıtları karşılaştırıp dışarı gönderilen belgeyi ve cihazı bul.
2. **22:37 · İkiz Sinyal** — Kafedeki iki bağlantının adı aynı. Kayıtlı okul profilini ve Ece’nin hangi ağa bağlandığını incele. Açılan sayfada kanıta dokun. Telefonda yaptığın müdahalenin bağlantıya ve otomatik katılıma etkisini izle.
3. **23:15 · Aradaki Yabancı** — Haritada okul, aracı ve telefon noktalarına dokun. Duyurunun ilk hâlini ve telefona gelen kopyayı karşılaştır. Doğrulanmış HTTPS denemesinde aynı yolu yeniden incele. Son olarak Ece’ye bir tarayıcı uyarısında yardım et.
4. **02:18 · Gece Oturumu** — Sahte Burs’tan sonra kontrol için kapatılan laboratuvar 00:40’ta yeniden açıldı. Şimdi bir öğrencinin sabah teslim edeceği turnuva projesi kayıp. Bu kez komutları sen kurarsın: hangi kayda bakacağına ve neyi arayacağına kendin karar ver. Oturumun izini sür ve durumuna göre müdahale et.

İki ağ vakasında **İpucu** ve yeniden deneme ücretsiz. Ekrandan çıkarsan incelediğin noktalar dâhil ilerlemen korunur. **Tekrar oyna** seçtiğin ağ vakasını başa alır, rozeti korur. Dört ana bölümü çözdüğünde **Vakalar → 03:30 · Son İz** açılır.

### Son İz

İlk nöbetin kapanışında ortak adrese çıkan üç kaydı işaretle ve **İzleri birleştir** düğmesine bas. Güvenliğin paylaştığı kamera kayıtlarını cihazın etiketi ve ilk açılış saatiyle karşılaştır. Seçimini **Güvenliğe bildir** ile doğrula. Yanlış eşleşmede ipucunu okuyup tekrar dene. Doğru kayıtta yakalanma sahnesi açılır, Bora burs tuzağını neden kurduğunu ve projeyi neden sildiğini anlatır, dosya kapanır. Son sahneyi Vakalar menüsünden yeniden izleyebilirsin.

### Ek görev · Kapıdaki Deneme

**00:54** · Ece’nin telefonuna giriş uyarıları yağıyor. Bu saldırının burs tuzağıyla bağı yok. **Vakalar → Ek görev** altından aç. Dokuz adımda gerçek araçların komutlarını kullanırsın:

1. `grep`, `awk`, `sort` ve `uniq` ile giriş kayıtlarında saldıran adresi bul.
2. `fail2ban-client` ile adresi engelle, `nmap` ile sunucunun açık kapılarına bak.
3. İzinli testte `hydra` ile Ece’nin şifresini dene, sonra `passwd` ile değiştir. Güçlü örneği sen seçersin, Ece kendi şifresini ona göre belirler.
4. Yanlış deneme hakkını sınırla, aynı `hydra` komutunu tekrar çalıştır ve savunmanın onu yarıda kesmesini izle. Son adımda engellenen adreslere bak.

Komutu elle yazabilir veya açıklamalı parçalara dokunarak kurabilirsin. Her adımda işe yaramayan parçalar da vardır. Yanlış komut puan düşürmez, nedenini açıklar. İpucu ücretsizdir. Vakayı çözünce **Kalkan** rozeti açılır.

**Hikâye 02 · Çifte Çekim** gri kilitli bir tanıtım kartıdır. Üzerinde **Çok yakında** yazar. İlk hikâye tamamlandığında da oynanamaz.

## Gece vardiyası

Oyun, yağmurlu bir gecede kampüse bakan bir öğrenci odasında açılır. **Vakalar** sekmesinden bir terminal vakası seçip ihbarı oku. Sağ üstteki portre profilini açar. Analistin başının üzerindeki simge seçtiğin vakaya göre değişir. Monitöre veya **Masaya geç** düğmesine dokunduğunda seçtiğin vaka başlar. Kayıtlı bir vakada odada sıradaki görevi görür ve **Devam et** ile kaldığın adıma dönersin. İhbarlar arasında gezinmek veya kitapların üstünde uyuyan kediyi sevmek kayıtlarını değiştirmez.

Monitördeki hareketli işaretler dekoratiftir. Oyun komutlarını inceleme ekranında yazabilirsin. Cihazda animasyonlar kapalıysa giriş sahnesi sabit görünür.

Zarf, klasör, kilit, uyku ve kalp simgeleri [Twemoji](https://github.com/twitter/twemoji/tree/master/assets/72x72) koleksiyonundan alınmıştır. © 2019 Twitter, Inc. ve katkıda bulunanlar, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Bu beş PNG dosyası değiştirilmeden kullanılmıştır.

| Vakalar menüsü | Komut | Görev |
| --- | --- | --- |
| Sahte Burs · Eğitim | `lab` | Rehberle e-postadan şüpheli bilgisayara ve gönderilen belgeye ulaş. |
| İkiz Sinyal | Dokunarak | Ağ profilini ve bağlantı sayfasını kontrol et. |
| Aradaki Yabancı | Dokunarak | Mesajın yolunu ve sertifika uyarısını incele. |
| Gece Oturumu | `gece` | Hazır komut olmadan, puanlı incelemede silinen dosyanın izini sür. |
| Kapıdaki Deneme | Kendi terminali | Şifre saldırısını kayıtta bul, izinli test et, savunmayı kur. |
| Sahte Burs · Puanlı | `yeni` | Yeni üretilen kayıtlarda ilk vakayı kendi komutlarını tamamlayarak çöz. Eğitimin sonundaki **Puanlı oyna** ile açılır, yarım kalırsa menüde görünür. |

**Çözümler** · [Cevap anahtarında](CEVAP_ANAHTARI.md) ağ vakalarının adımları, eğitimin dokuz komutu ve puanlı vakaların örnek çözümleri yer alır.

## Terminal ve bulgular

- Sahte Burs’ta turkuaz öneri komutu yazı alanına getirir, **Çalıştır** sonucu gösterir. Komutu elle yazabilir, düzenleyebilir veya **×** ile temizleyebilirsin.
- Gece Oturumu’nda **cat**, **grep** ve **Dosyalar** düğmeleri yalnızca başlangıç verir, aranacak değeri sen yazarsın.
- Sarı çerçeveli seçenekler bulgu veya müdahale kararıdır. Eğitimde hemen uygulanır, puanlı vakalarda **Onayla** veya **Vazgeç** seçersin.
- Yanlış karar kırmızı kutuda açıklanır. İncelediğin kayıtlar ekranda kalır.
- Her bulgu için `bulgu DEĞER` yazabilirsin. İlgili kanıtı görmeden yapılan doğru tahmin kabul edilmez. Bir kaydı erkenden açtıysan, sırası gelince ona yeniden bakarsın.
- **Bulgular** düğmesi kaydettiğin cevapları, gelen mesajları ve dayandıkları kayıt satırını gösterir. **Komuta ekle** değeri satıra aktarır. Gece Oturumu’nda aynı yerden zaman çizelgesi de açılır.
- **Yardım** komut listesini ve ipucunu açar. Sağ üstteki **⋯** menüsünde son komutlar, komut ve dosya adı ekleme, `TAB` tamamlaması, `|` borusu ve **Vakayı baştan başlat** var.
- `help`, `gorev`, `ipucu`, `history`, `clear` ile yukarı ve aşağı oklar da çalışır. `grep` basit desenleri destekler, nokta gibi karakterleri olduğu gibi aramak için `grep -F` kullan.

## Profil ve kayıt

Alt çubukta üç sekme var.

- **Oda** seçili vakanın ihbarını gösterir. Açık bir vakada bulgu sayısını ve puanlı modlarda kalan puanı görürsün.
- **Vakalar** bölümünde hikâyede eksik kalan ilk bölüm **Sıradaki** olarak işaretlenir. Daha önce çözdüğün bir bölümü tekrar açtığında ilerlemen korunur ve deneme **Tekrar denemesi** olarak ayrı gösterilir. Ağ vakaları kendi ekranlarında açılır; terminal vakalarında açık kayıt varsa terminale, yoksa odadaki ihbara geçersin.
- **Profil** bölümünde adını düzenleyebilir, hikâye ilerlemene, rozetlerine ve son sonuçlarına bakabilirsin. Rozete dokununca nasıl kazanıldığı yazar. **Eğitim** rozeti eğitimi bitirince, **İlk puanlı vaka** puanlı bir vaka çözünce, **Tam puan** tek vakadan 1000 puan alınca, **Ağ izcisi** iki ağ vakasını, **Kalkan** Kapıdaki Deneme’yi çözünce açılır.

### Kaldığın yerden devam et

- Her komutun ardından ilerleme cihazda otomatik kaydedilir. Aynı vakaya dönünce kayıtlar, bulgular, ipuçları, hatalar, yarım bıraktığın komut ve son terminal çıktıları korunur.
- **‹** ile masaya dön. Vaka değiştirmek için terminalde `lab`, `gece` veya `yeni` de yazabilirsin.
- **Vakayı baştan başlat** onay ister ve yalnızca seçtiğin modun o anki denemesini sıfırlar.
- Profilde son beş puanlı sonuç, çözülen ve devredilen vaka sayıları, toplam puan ve rekor görünür. Çözme oranı, çözülen vakaların sonuçlanan puanlı vakalara oranıdır. Eğitim ve yarım kalan denemeler hesaba girmez.
- Kayıtlar uygulamanın yerel verilerinde tutulur. Uygulamanın verilerini temizlersen veya uygulamayı kaldırırsan kayıtlar silinir.

## Android Studio

Bu depoyu klonlayıp `settings.gradle.kts` dosyasının yer aldığı klasörü Android Studio ile aç. Android SDK 37 kurulduktan ve Gradle eşitlemesi tamamlandıktan sonra **Run** düğmesine bas. Uygulama Android 8 ve üzerinde çalışır. İlk derleme için bağımlılıkların indirilmesi gerekebilir.

Proje kökünde `./gradlew testDebugUnitTest` komutu bütün testleri çalıştırır: kayıt ve mod geçişi, puan ve sonuç geçmişi, terminal komutları, ağ vakaları, Kapıdaki Deneme ve Son İz. Deneme APK’sı için `./gradlew assembleDebug` kullan.

## Puanlama

İki puanlı modda da 1000 puanla başlarsın. Gece Oturumu’nda ipuçları ücretsizdir: ilki hangi kayda bakacağını, ikincisi nasıl arayacağını anlatır. Hazır komutu görmek 35 puan düşürür. Puanlı Sahte Burs’ta her adımın ilk ipucu 35 puandır. Ödediğin yardımı tekrar açmak ücretsizdir. Yanlış bulgu veya yanlış müdahale 150 puan düşürür. Üç hatada olay başka bir ekibe devredilir ve o denemeden profil puanı kazanamazsın. Yalnızca başarıyla tamamlanan puanlı vakaların puanı toplama eklenir. Komut yazım hataları puan düşürmez.

## Kodun sunumda anlatımı

Android kaynakları `app/src/main/java/com/merttunay/gece` dizinindedir.

1. MainActivity.kt masa, menü ve terminal arasındaki geçişleri yönetir. Hangi tam ekranın açık olduğunu tek bir `Ekran` değerinde tutar. Profili ve açık vakaları SharedPreferences üzerinden saklar. TerminalEkrani.kt burs ve gece vakalarının oynandığı ekrandır: komut önerileri yazı alanına gelir, puanlı bulgu ve müdahale kararlarında önce onay istenir. TerminalCiktisi.kt sonuçları renklendirip kaydırır, PostaKarti.kt şüpheli e-postayı gösterir.
2. Vaka.kt kurgusal dosya içeriklerini üretir. Açık vaka yüklenince kayıtlı rastgele sayı tohumu kullanılarak aynı veriler yeniden üretilir.
3. Kabuk.kt iki terminalin ortak kısmıdır. Komut satırını ayırır, `grep`, `awk`, `sort`, `uniq`, `head`, `tail` ve `wc` süzmelerini yapar. Komutlar.kt buna burs ve gece vakalarının komutlarını ekler. DNS satırlarında okun solu soruyu soran bilgisayar, sağı okulun DNS sunucusudur. Örneğin `tshark -r dns.pcap | grep ders` komutunda ilk işlem metin satırları döndürür. İkinci işlem bu satırları süzer.
4. Terminal.kt görülen kanıtları, bulguları, hata sayısını ve puanı tutar. Hangi adımın ve ipucunun gösterileceğini belirler. Gece Oturumu’nda önce ücretsiz ipuçlarını, sonra ücretli hazır komutu açar. Bir bulgu kaydedilince dayandığı kaynakların incelenmiş olmasını da kontrol eder.
5. GeceOturumu.kt ihbarı ve günlükleri üretir. Ekranda hangi kanıtların göründüğünü, sıradaki görevi ve oturumun son durumuna göre doğru müdahaleyi belirler.
6. AnaMenu.kt profil bilgilerini, vaka listesini, hikâye ilerlemesini, rozetleri ve son sonuçları gösterir.
7. Kariyer.kt her modun açık oturumunu ve sonuçları yönetir. Biten vakayı açık oturumlardan kaldırarak aynı sonucun iki kez sayılmasını önler.
8. Masa.kt ihbarları ve vaka seçimini gösterir. Oyuncu masaya geçtiğinde monitörden terminale geçişi çizer.
9. MasaEfektleri.kt monitördeki satırları, imleci, yağmur damlalarını ve fincandan yükselen buharı Android Canvas üzerinde çizer.
10. OlaySahnesi.kt konuşan kişinin portresini ve mesajını gösterir. BulguPanosu.kt üç kartın üzerine vaka bilgilerini yerleştirir. Gorsel.kt ortak renkleri, yazıları, kutuları, düğmeleri, adım çubuğunu ve portreleri oluşturur. Sayfa.kt menünün ve vaka ekranlarının ortak iskeletidir: üst çubuk, ipucu, mesaj ve ana düğme burada bir kez yazılır.
11. AgVakasi.kt ağ vakalarındaki kararları ve kayıtları yönetir. Örneğin bağlantıyı kesince yalnızca bağlanma durumu değişir. Ağı unutunca kayıtlı profil de silinir.
12. AgEkrani.kt oyuncunun seçimlerini işler. AgCizimi.kt sinyal simgesini ve hareketli paketleri Canvas ile çizer. CihazAyirma.kt eğitimin ve puanlı Sahte Burs’un sonunda belge akışının nasıl kesildiğini gösterir. Bunların tamamı kurgu. Uygulama gerçek ağları taramaz ve şifre almaz.
13. DnsAdimi.kt eğitimin DNS adımını üç sayfada anlatır: bilgisayarların sorduğu adreslere bakma, aracı tanıma, komutu kurma. Kurulan komut terminale aynen gönderilir ve elle yazılmış gibi çalışır.
14. GirisHikayesi.kt nöbetin nasıl başladığını üç sayfalık çizgi romanla anlatır ve kareleri sırayla açar. CizgiRoman.kt tek bir kareyi ve konuşma balonunu çizer. Her kare, büyük bir çizimin hangi noktasını göstereceğini bilir; böylece aynı görsel farklı ekran boylarında doğru yerden kırpılır. NobetRaporu.kt bulguları ve yakalanma sahnesini gösterir. DosyaAkisi.kt işaretlenen kayıtları ve kamera seçimini kontrol eder, ilerlemeyi saklar.
15. KapiVakasi.kt Kapıdaki Deneme’nin kayıtlarını üretir, Kabuk.kt’deki süzmelere `nmap`, `hydra`, `passwd` ve `fail2ban-client` komutlarını ekler. İzinli testin yanlış denemeleri de giriş kaydına eklenir. Savunma ayarı saklanır, bu yüzden aynı `hydra` komutu kuraldan önce ve sonra farklı sonuç verir. KapiEkrani.kt bu vakanın terminalini ve komut parçalarını gösterir.

**Sunum örneği**

İkiz Sinyal’de bağlantıyı kes ve otomatik katılımın hâlâ açık olduğunu göster. Ağı unutunca hangi iki bilginin değiştiğini anlat. Aradaki Yabancı’da aynı duyurunun iki aktarımındaki orta noktayı karşılaştır.

Kapıdaki Deneme’de `sort` olmadan say, aynı adresin parça parça sayıldığını göster. Sonra `sort` ekle. `hydra` komutunu savunmadan önce ve sonra çalıştırıp iki çıktıyı karşılaştır.

Eğitimde **Bulgular 0/3** düğmesini açıp kapat. Önce `cat burs.eml`, ardından `bulgu ada-kayit.test` komutunu çalıştır. Ece adresin Burs Ofisi’ne ait olmadığını öğrenip sana yazar. `clear` yazıp **Bulgular 1/3** düğmesine dokun. İlk kartta adres görünür. Karta dokunup mesajı oku. İkinci kartta “Araştırılıyor” yazar. Diğer iki cevap gizli kalır.

“Her bulgunun bir mesajı var. İlk cevabı doğru kaydedince program listedeki ilk mesajı gösteriyor. Panoyu açtığımda bir döngüyle üç bulguyu kontrol ediyor ve sadece bulduklarımın mesajlarını gösteriyor.”

“Bir bilgisayarın alan adını sorgulaması tek başına dosya sızdırdığını kanıtlamaz. Bu yüzden kullanıcı önce DNS kaydını cihazla eşleştiriyor, sonra dosyanın gerçekten aktarıldığını ve sınıfını ayrı kaynaklardan kontrol ediyor.”

## Kapsam

Android uygulaması Kotlin ve Android görünüm bileşenlerini kullanır. Komutlar uygulamanın ürettiği kurgusal kayıtlar üzerinde uygulanır. İşletim sistemi komutu çalıştırılmaz. Uygulama ağ izni istemez, gerçek dosyalarınızı okumaz. `gece`, `kapat`, `rapor`, `lab`, `bulgu`, `izole`, `ipucu`, `gorev` ve `yeni` oyun komutlarıdır.

TShark, ExifTool, Nmap, Hydra ve Fail2ban seçeneklerinin bir kısmı eğitim için sadeleştirilmiştir. Gerçek araçların çıktısında ek alanlar ve farklı biçimlendirme görebilirsin.

- [TShark komut kılavuzu](https://www.wireshark.org/docs/man-pages/tshark.html)
- [Kali Linux araç kataloğunda Nmap](https://www.kali.org/tools/nmap/)
- [Kali Linux araç kataloğunda Hydra](https://www.kali.org/tools/hydra/)
- [Kali Linux araç kataloğunda ExifTool](https://www.kali.org/tools/libimage-exiftool-perl/)
