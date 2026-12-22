# Karakutu · v0.13.0

Karakutu, kampüste geçen iki olayı araştırdığın çevrimdışı bir adli bilişim oyunu. Terminalde kurgusal kayıtları incele, üç bulgu topla ve hangi müdahalenin gerekli olduğuna karar ver.

## Gece vardiyası

Oyun, yağmurlu bir gecede kampüse bakan bir öğrenci odasında açılır. **Vakalar** sekmesinden bir vaka seçip ihbarı oku. Sağ üstteki portre profilini açar. Analistin başının üzerindeki simge seçtiğin vakaya göre değişir. Monitöre veya **Masaya geç** düğmesine dokunduğunda seçtiğin vaka başlar. Kayıtlı bir vakada **Devam et** ile kaldığın adıma dönersin. İhbarlar arasında gezinmek veya kitapların üstünde uyuyan kediyi sevmek kayıtlarını değiştirmez.

Monitördeki hareketli işaretler dekoratiftir. Oyun komutlarını inceleme ekranında yazabilirsin. Cihazda animasyonlar kapalıysa giriş sahnesi sabit görünür.

Zarf, klasör, kilit, uyku ve kalp simgeleri [Twemoji](https://github.com/twitter/twemoji/tree/master/assets/72x72) koleksiyonundan alınmıştır. © 2019 Twitter, Inc. ve katkıda bulunanlar, [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Bu beş PNG dosyası değiştirilmeden kullanılmıştır.

| Vakalar menüsü | Komut | Görev |
| --- | --- | --- |
| Sahte Burs · Eğitim | `lab` | Rehberle e-postadan şüpheli bilgisayara ve gönderilen belgeye ulaş. |
| Gece Oturumu | `gece` | Puanlı ve rehberli incelemede silinen dosyanın izini sür. |
| Sahte Burs · Puanlı | `yeni` | Yeni üretilen kayıtlarda ilk vakayı komut önerileri olmadan çöz. |

**Çözümler** · [Cevap anahtarında](CEVAP_ANAHTARI.md) eğitimin dokuz komutu ve puanlı vakaların örnek çözümleri yer alır.

## Vaka mesajları, bulgu panosu ve rozetler

Yeni bir bulgu kaydettiğinde laboratuvarın üstündeki konuşma balonunda öğrencinin veya ilgili kampüs biriminin mesajı belirir. Örneğin Gece Oturumu’nda kayıp dosyayı bulduğunda öğrenci hesabının hâlâ açık olup olmadığını sorar. Yanıtı öğrenmek için oturumun güncel durumuna bak.

Terminalde en son komut ve çıktısı önde görünür. Önceki satırları görmek için terminalin içinde yukarı kaydır. **Bulgular** düğmesiyle kaydettiğin cevapları ve mesajları tekrar okuyabilirsin. `clear` komutuyla terminali temizlesen bile mesajlar panoda kalır. Onay işareti doğruladığın cevabı, sarı etiket sıradaki bulguyu gösterir. Mesajı okumak için bulunan karta dokun. Diğer kartlarda güncel görevini görürsün. Panoyu açmak puanını veya yazdığın komutu etkilemez. Aynı listeye `gorev` komutuyla da ulaşabilirsin.

Profilde kazandığın rozetlerin yıldızı altın rengine döner. **Eğitim** için eğitimi bitir, **İlk vaka** için bir puanlı vaka çöz, **Tam puan** için tek bir vakadan 1000 puan al.

## Profil ve kayıt

Alt çubukta üç sekme var.

- **Oda** seçili vakanın ihbarını gösterir. Açık bir vakada bulgu sayısını ve puanlı modlarda kalan puanı görürsün.
- **Vakalar** bölümünde kayıtlı vakaya dokununca doğrudan terminal açılır. Yeni bir vaka seçersen önce odada ihbarı okursun.
- **Profil** bölümünde adını düzenleyebilir, rozetlerine ve son sonuçlarına bakabilirsin.

### Kaldığın yerden devam et

- Her komutun ardından ilerleme cihazda otomatik kaydedilir. Aynı vakaya dönünce kayıtlar, bulgular, ipuçları, hatalar ve son terminal çıktıları korunur.
- **‹** ile masaya dön. Vaka değiştirmek için terminalde `lab`, `gece` veya `yeni` de yazabilirsin.
- **↻** düğmesi veya bulunduğun modun komutu baştan başlatmak için onay ister. Yalnızca seçtiğin modun o anki denemesi sıfırlanır.
- Profilde son beş puanlı sonuç, çözülen ve devredilen vaka sayıları, toplam puan ve rekor görünür. Başarı oranı, çözülen vakaların sonuçlanan puanlı vakalara oranıdır. Eğitim ve yarım kalan denemeler hesaba girmez.
- Kayıtlar uygulamanın yerel verilerinde tutulur. Uygulamanın verilerini temizlersen veya uygulamayı kaldırırsan kayıtlar silinir.

## Android Studio

Bu depoyu klonlayıp `settings.gradle.kts` dosyasının yer aldığı klasörü Android Studio ile aç. Android SDK 37 kurulduktan ve Gradle eşitlemesi tamamlandıktan sonra **Run** düğmesine bas. Uygulama Android 8 ve üzerinde çalışır. İlk derleme için bağımlılıkların indirilmesi gerekebilir.

Proje kökünde `./gradlew testDebugUnitTest` komutu kayıt, mod geçişi, puan ve sonuç geçmişi testlerini çalıştırır. Deneme APK’sı için `./gradlew assembleDebug` kullan.

## İlk kez oynarken

Masada **Sahte Burs · Eğitim** seçiliyken **Masaya geç** düğmesine dokun. Ekranın üstünde neyi araştıracağın ve kullanacağın komutun ne işe yaradığı yazar. Alttaki `cat burs.eml` önerisine dokunup **Çalıştır** düğmesine bas. E-posta açılınca iki bağlantıyı karşılaştır. Kurumun adresiyle uyuşmayan alan adını seçip tekrar **Çalıştır** düğmesine bas.

**İpucu** o adımda nereye bakacağını bir örnekle açıklar. Eğitimde yanlış yanıtlar ve ipuçları puan düşürmez. Yanlış seçim yaptığında açıklamayı okuyup tekrar deneyebilirsin. Komutları elle de yazabilirsin.

Eğitim her zaman aynı kayıtları kullanır. Bitirdikten sonra **Puanlı oyna** ile puanlı vakanın girişine geçebilirsin.

## Gece Oturumu

Bir öğrenci gece laboratuvarda bir proje dosyasının kaybolduğunu bildiriyor. `gece` yazıp çalıştır. Seçtiğin öneri önce komut satırına gelir. Çalıştırmadan önce düzenleyebilirsin.

1. `cat ihbar.txt` ile öğrencinin hangi bilgisayarı kullandığını öğren.
2. `giris.log` içinde hesabı süz. FAIL reddedilen, OK başarılı girişi gösterir. Öğrencinin tanımadığı başarılı girişin cihazını kaydet.
3. `oturum.csv` satırlarında cihazı, saati ve kullanıcıyı karşılaştır. Oturum kodunu bul.
4. `islem.log` içinde yalnızca o oturumu incele. Okunan ve silinen dosyaları ayır.
5. `durum.log` ile oturumun güncel durumuna bak. Simülasyonda açık oturumu `kapat S-XX` ile sonlandır. Oturum zaten kapanmışsa `rapor` ile olayı bildir.

Her denemede hesap, cihazlar, oturum kodları, dosyalar ve son durum yeniden seçilir. Bu vakada bir dosyanın silindiğini kanıtlamak, onu geri yüklemek için yeterli değildir.

## Puanlama

İki puanlı modda da 1000 puanla başlarsın. Her adımda ilk ipucu 35 puan düşürür. Aynı ipucunu tekrar açmak ücretsizdir. Yanlış bulgu veya yanlış müdahale 150 puan düşürür. Üç hatada olay başka bir ekibe devredilir ve o denemeden profil puanı kazanamazsın. Yalnızca başarıyla tamamlanan puanlı vakaların puanı toplama eklenir. Komut yazım hataları puan düşürmez.

## Sahte Burs · Puanlı

- `cat burs.eml` ile e-postayı incele. Oyundaki kuruma yalnızca ada.test ve onun alt alanları aittir. Alan adının içinde “ada” geçmesi tek başına yeterli olmaz.
- `tshark -r dns.pcap` ile DNS kayıtlarını incele. Şüpheli alanı sorgulayan kaynak IP’yi cihazlar.csv içinde ara. Örneğin `grep 192.0.2.21 cihazlar.csv` tek bir eşlemeyi gösterir.
- `cat aktarim.log` ile günlüğü aç. `grep LAB-11 aktarim.log` gibi bir sorguda kendi bulduğun cihaz adını kullan. `exiftool -Subject *.pdf` ile PDF’lerin sınıfını karşılaştır. GIZLI etiketli iki dosyadan yalnızca biri şüpheli cihaz tarafından dışarı gönderilmiştir.
- Her bulgu için `bulgu DEĞER` yaz. Alan adını protokol ve yol olmadan, cihazı LAB numarasıyla, belgeyi .pdf uzantısıyla gir. İlgili delilleri görmeden yapılan doğru tahminler kabul edilmez.
- Üç bulgu tamamlanınca `izole LAB-XX` komutunda XX yerine seçtiğin cihaz numarasını gir.
- `help`, `gorev`, `ipucu`, `history`, `clear`, yukarı ve aşağı oklar ve TAB kullanılabilir. `grep` düz metin arar. Desteklenen komutlar ve seçenekler sınırlıdır.

## Kodun sunumda anlatımı

Android kaynakları `app/src/main/java/com/merttunay/gece` dizinindedir.

1. MainActivity.kt masa, menü ve terminal arasındaki geçişleri yönetir. Profili ve açık vakaları SharedPreferences üzerinden saklar. Öneriye dokununca komutu giriş alanına kopyalar. Kullanıcı komutu çalıştırınca sonucu ve yeni hedefi gösterir.
2. Vaka.kt kurgusal dosya içeriklerini üretir. Açık vaka yüklenince kayıtlı rastgele sayı tohumu kullanılarak aynı veriler yeniden üretilir.
3. Komutlar.kt komut satırını ayırır. Örneğin `tshark -r dns.pcap | grep ders` komutunda ilk işlem metin satırları döndürür. İkinci işlem bu satırları süzer.
4. Terminal.kt görülen kanıtları, bulguları, hata sayısını ve puanı tutar. Hangi adımın ve ipucunun gösterileceğini belirler. Bir bulgu kaydedilince dayandığı kaynakların incelenmiş olmasını da kontrol eder.
5. GeceOturumu.kt ihbarı ve günlükleri üretir. Ekranda hangi kanıtların göründüğünü, sıradaki görevi ve oturumun son durumuna göre doğru müdahaleyi belirler.
6. AnaMenu.kt profil bilgilerini, vaka listesini ve son sonuçları gösterir.
7. Kariyer.kt her modun açık oturumunu ve sonuçları yönetir. Biten vakayı açık oturumlardan kaldırarak aynı sonucun iki kez sayılmasını önler.
8. Masa.kt ihbarları ve vaka seçimini gösterir. Oyuncu masaya geçtiğinde monitörden terminale geçişi çizer.
9. MasaEfektleri.kt monitördeki satırları, imleci, yağmur damlalarını ve fincandan yükselen buharı Android Canvas üzerinde çizer.

10. OlaySahnesi.kt konuşan kişinin portresini ve mesajını gösterir. BulguPanosu.kt üç kartın üzerine vaka bilgilerini yerleştirir. Gorsel.kt ortak düğmeleri ve yuvarlak portreleri oluşturur.

**Sunum örneği**

Eğitimde **Bulgular 0/3** düğmesini açıp kapat. Önce `cat burs.eml`, ardından `bulgu ada-kayit.test` komutunu çalıştır. Burs Ofisi formu göndermediğini bildirir. `clear` yazıp **Bulgular 1/3** düğmesine dokun. İlk kartta adres görünür. Karta dokunup mesajı oku. İkinci kartta “Araştırılıyor” yazar. Diğer iki cevap gizli kalır.

“Her bulgunun bir mesajı var. İlk cevabı doğru kaydedince program listedeki ilk mesajı gösteriyor. Panoyu açtığımda bir döngüyle üç bulguyu kontrol ediyor ve sadece bulduklarımın mesajlarını gösteriyor.”

“Bir bilgisayarın alan adını sorgulaması tek başına dosya sızdırdığını kanıtlamaz. Bu yüzden kullanıcı önce DNS kaydını cihazla eşleştiriyor, sonra dosyanın gerçekten aktarıldığını ve sınıfını ayrı kaynaklardan kontrol ediyor.”

## Kapsam

Android uygulaması Kotlin ve Android görünüm bileşenlerini kullanır. Komutlar uygulamanın ürettiği kurgusal kayıtlar üzerinde uygulanır. İşletim sistemi komutu çalıştırılmaz. Uygulama ağ izni istemez, gerçek dosyalarınızı okumaz. `gece`, `kapat`, `rapor`, `lab`, `bulgu`, `izole`, `ipucu`, `gorev` ve `yeni` oyun komutlarıdır.

TShark ve ExifTool seçeneklerinin bir kısmı eğitim için sadeleştirilmiştir. Gerçek araçların çıktısında ek alanlar ve farklı biçimlendirme görebilirsin.

- [TShark komut kılavuzu](https://www.wireshark.org/docs/man-pages/tshark.html)
- [Kali Linux araç kataloğunda ExifTool](https://www.kali.org/tools/libimage-exiftool-perl/)
