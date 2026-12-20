# Karakutu

Karakutu, kampüste geçen iki olayı araştırdığın çevrimdışı bir adli bilişim oyunu. Terminalde kurgusal kayıtları incele, üç bulgu topla ve hangi müdahalenin gerekli olduğuna karar ver.

| Vakalar menüsü | Komut | Görev |
| --- | --- | --- |
| Sahte Burs · Eğitim | `lab` | Rehberle e-postadan şüpheli bilgisayara ve gönderilen belgeye ulaş. |
| Gece Oturumu | `gece` | Puanlı ve rehberli incelemede silinen dosyanın izini sür. |
| Sahte Burs · Puanlı | `yeni` | Yeni üretilen kayıtlarda ilk vakayı komut önerileri olmadan çöz. |

Üstteki **Vakalar** menüsünden ya da komut satırından geçiş yapabilirsin. Yeni seçim mevcut oturumun ilerlemesini sıfırlar.

## Android Studio

ZIP arşivini açıp settings.gradle.kts dosyasının yer aldığı GeceMesaisi klasörünü Android Studio ile aç. SDK 37 ve Gradle eşitlemesi tamamlanınca Run düğmesine bas. Uygulamanın görünen adı Karakutu. Android 8 ve üzerini hedefler. Önceki Son Teslim demosuyla aynı Android paketini kullanır.

## İlk kez oynarken

Oyun dokuz adımlık **Sahte Burs** eğitimiyle açılır. Ekranın üstünde neyi araştıracağın ve kullanacağın komutun ne işe yaradığı yazar. Alttaki `cat burs.eml` önerisine dokunup **Çalıştır** düğmesine bas. E-posta açılınca iki bağlantıyı karşılaştır. Kurumun adresiyle uyuşmayan alan adını seçip tekrar **Çalıştır** düğmesine bas.

**İpucu** o adımda nereye bakacağını bir örnekle açıklar. Eğitimde yanlış yanıtlar ve ipuçları puan düşürmez. Yanlış seçim yaptığında açıklamayı okuyup tekrar deneyebilirsin. Komutları elle de yazabilirsin.

Eğitimdeki kayıtlar ayrı sunulan Vaka101.zip paketiyle eşleşir. Tekrar oynamak için **Eğitim** seçeneğine dokun.

## Gece Oturumu

Bir öğrenci gece laboratuvarda bir proje dosyasının kaybolduğunu bildiriyor. `gece` yazıp çalıştır. Seçtiğin öneri önce komut satırına gelir. Çalıştırmadan önce düzenleyebilirsin.

1. `cat ihbar.txt` ile öğrencinin hangi bilgisayarı kullandığını öğren.
2. `giris.log` içinde hesabı süz. FAIL reddedilen, OK başarılı girişi gösterir. Öğrencinin tanımadığı başarılı girişin cihazını kaydet.
3. `oturum.csv` satırlarında cihazı, saati ve kullanıcıyı karşılaştır. Oturum kodunu bul.
4. `islem.log` içinde yalnızca o oturumu incele. Okunan ve silinen dosyaları ayır.
5. `durum.log` ile oturumun güncel durumuna bak. Simülasyonda açık oturumu `kapat S-XX` ile sonlandır. Oturum zaten kapanmışsa `rapor` ile olayı bildir.

Her denemede hesap, cihazlar, oturum kodları, dosyalar ve son durum yeniden seçilir. Bu vakada bir dosyanın silindiğini kanıtlamak, onu geri yüklemek için yeterli değildir.

## Puanlama

İki puanlı modda da 1000 puanla başlarsın. Her adımda ilk ipucu 35 puan düşürür. Aynı ipucunu tekrar açmak ücretsizdir. Yanlış bulgu veya yanlış müdahale 150 puan düşürür. Üç hatada olay başka bir ekibe devredilir. Komut yazım hataları puan düşürmez.

## Sahte Burs · Puanlı

- `cat burs.eml` ile e-postayı incele. Oyundaki kuruma yalnızca ada.test ve onun alt alanları aittir. Alan adının içinde “ada” geçmesi tek başına yeterli olmaz.
- `tshark -r dns.pcap` ile DNS kayıtlarını incele. Şüpheli alanı sorgulayan kaynak IP’yi cihazlar.csv içinde ara. Örneğin `grep 192.0.2.21 cihazlar.csv` tek bir eşlemeyi gösterir.
- `cat aktarim.log` ile günlüğü aç. `grep LAB-11 aktarim.log` gibi bir sorguda kendi bulduğun cihaz adını kullan. `exiftool -Subject *.pdf` ile PDF’lerin sınıfını karşılaştır. GIZLI etiketli iki dosyadan yalnızca biri şüpheli cihaz tarafından dışarı gönderilmiştir.
- Her bulgu için `bulgu DEĞER` yaz. Alan adını protokol ve yol olmadan, cihazı LAB numarasıyla, belgeyi .pdf uzantısıyla gir. İlgili delilleri görmeden yapılan doğru tahminler kabul edilmez.
- Üç bulgu tamamlanınca `izole LAB-XX` komutunda XX yerine seçtiğin cihaz numarasını gir.
- `help`, `gorev`, `ipucu`, `history`, `clear`, yukarı ve aşağı oklar ve TAB kullanılabilir. `grep` düz metin arar. Desteklenen komutlar ve seçenekler sınırlıdır. Ekran kapatılıp uygulamadan çıkıldığında vaka kaydedilmez.

## Kodun sunumda anlatımı

Android kaynakları app/src/main/java/com/merttunay/gece dizinindeki beş Kotlin dosyasındadır.

1. MainActivity.kt ekranı kurar. Öneriye dokununca komutu giriş alanına kopyalar. Kullanıcı komutu çalıştırınca sonucu ve yeni hedefi gösterir.
2. Vaka.kt kurgusal dosya içeriklerini üretir. Sabit laboratuvar örneğinde aynı rastgele sayı tohumu kullanıldığı için veriler tekrarlanır.
3. Komutlar.kt komut satırını ayırır. Örneğin `tshark -r dns.pcap | grep ders` komutunda ilk işlem metin satırları döndürür. İkinci işlem bu satırları süzer.
4. Terminal.kt görülen kanıtları, bulguları, hata sayısını ve puanı tutar. Hangi adımın ve ipucunun gösterileceğini belirler. Bir bulgu kaydedilince dayandığı kaynakların incelenmiş olmasını da kontrol eder.
5. GeceOturumu.kt ihbarı ve günlükleri üretir. Ekranda hangi kanıtların göründüğünü, sıradaki görevi ve oturumun son durumuna göre doğru müdahaleyi belirler.

**Sunum örneği**

“Bir bilgisayarın alan adını sorgulaması tek başına dosya sızdırdığını kanıtlamaz. Bu yüzden kullanıcı önce DNS kaydını cihazla eşleştiriyor, sonra dosyanın gerçekten aktarıldığını ve sınıfını ayrı kaynaklardan kontrol ediyor.”

## Kapsam

Android uygulaması Kotlin ve Android görünüm bileşenlerini kullanır. Tarayıcı örneği aynı oyun motorunun Kotlin/JS derlemesi ve ona özel bir ekranla çalışır. Komutlar uygulamanın ürettiği kurgusal kayıtlar üzerinde uygulanır. İşletim sistemi komutu çalıştırılmaz. Uygulama ağ izni istemez, gerçek dosyalarınızı okumaz. `gece`, `kapat`, `rapor`, `lab`, `bulgu`, `izole`, `ipucu`, `gorev` ve `yeni` oyun komutlarıdır.

TShark ve ExifTool seçeneklerinin bir kısmı eğitim için sadeleştirilmiştir. Ayrı Vaka101.zip paketindeki PCAP ve PDF dosyaları gerçek dosya biçimlerindedir. Gerçek araçların çıktısında ek alanlar ve farklı biçimlendirme görebilirsin.

- [TShark komut kılavuzu](https://www.wireshark.org/docs/man-pages/tshark.html)
- [Kali Linux araç kataloğunda ExifTool](https://www.kali.org/tools/libimage-exiftool-perl/)
