# Karakutu · Cevap anahtarı

Sürüm **0.20.3** · [README](README.md)

> Bu sayfa bütün vakaların çözümünü ve hikâyenin sonunu içerir. Önce kendin denemek istersen oyundaki ipuçlarını kullan.

| Bölüm | Cevap nasıl bulunur? |
| --- | --- |
| [Sahte Burs · Eğitim](#sahte-burs) | Hep aynı, komutlar aynen çalışır |
| [İkiz Sinyal](#ikiz-sinyal) | Hep aynı, dokunarak |
| [Aradaki Yabancı](#aradaki-yabanci) | Hep aynı, dokunarak |
| [Puanlı vakalar](#puanli-vakalar) | Her denemede değişir, yöntem ve örnekler verilir |
| [Son İz](#son-iz) | Hep aynı, dokunarak |
| [Kapıdaki Deneme](#kapidaki-deneme) | Hep aynı, komutlar aynen çalışır |

**Nasıl kullanılır?**

- Vakaları **Vakalar** sekmesinden aç. Komutları terminalde **her satır için ayrı ayrı** çalıştır.
- Komutları verilen sırayla yaz. Oyun bir bulguyu, dayandığı kaydı ekranda gördükten sonra kabul eder. Bir kaydı sırası gelmeden açtıysan o adımda yeniden açman gerekir.
- Puanlı kararları **Onayla** ile kesinleştir. Kaydettiğin cevapları **Bulgular** düğmesinden görebilirsin.

<a id="sahte-burs"></a>

## Sahte Burs · Eğitim

E-posta zaten açıldıysa ilk komutu atlayabilir, **Form** satırını seçerek ilk bulguyu ekleyebilirsin. Adresi doğrudan seçtiysen üçüncü komuttan devam et.

**Vaka #101** her açılışta aynı kayıtları kullanır. Üç bulgu sırasıyla `ada-kayit.test`, `LAB-17` ve `kayit.pdf`. Son komut `izole LAB-17`.

Üçüncü komutu yazmak yerine **Bilgisayarları incele** ile de kurabilirsin: **192.0.2.27** kartına dokun → **Sahte adresi arayan bu** → **Komutu birlikte kuralım** → `tshark`, `-r dns.pcap`, `| grep ada-kayit.test` → **Terminalde çalıştır**.

```text
cat burs.eml
bulgu ada-kayit.test
tshark -r dns.pcap | grep ada-kayit.test
grep 192.0.2.27 cihazlar.csv
bulgu LAB-17
grep LAB-17 aktarim.log
exiftool -Subject *.pdf
bulgu kayit.pdf
izole LAB-17
```

| Karar | Kanıt |
| --- | --- |
| Sahte alan adı | `destek.ada.test` kurumun alt alanıdır. Formun adresi `ada-kayit.test` ise kurumun alanı dışında kalır. |
| Kaynak cihaz | DNS kaydında okun solundaki kaynak `192.0.2.27`. Sağdaki `192.0.2.1` okulun DNS sunucusu. Cihaz listesinde bu IP, `LAB-17` ile eşleşir. Bulgu olarak cihaz adını gir. |
| Gizli belge | `LAB-17` iki dosya göndermiş. `kayit.pdf` gizli, `ek.pdf` genel. Diğer gizli dosya `form.pdf` ise `LAB-15` üzerinden okulun kendi sunucusuna gönderilmiş. |
| Müdahale | `LAB-17` izole edilince bağlantının koptuğunu gösteren kısa bir sahne açılır ve yeni aktarımlar önlenir. Daha önce gönderilen dosya geri alınamaz. |

<a id="ikiz-sinyal"></a>

## İkiz Sinyal · 22:37

1. **Okulun kayıtlı profilini aç → Devam et**. Okulun ADA-KAMPUS ağı kurumsal, Ada-Misafir ağı açık. Aynı isim veya yüksek sinyal tek başına karar vermek için yetersiz.
2. **ADA-KAMPUS · Bağlı · Açık → Şüpheli olarak işaretle**. Bağlı ağ okulun kayıtlı güvenlik türüyle uyuşmuyor.
3. Önizlemede **https://ada-kayit.test/wifi** adresine dokun. Bu alan adı okulun ada.test alanının dışında. Başlıktaki okul adı kolayca taklit edilebilir.
4. **Bağlantıyı kes → Bu ağı unut → Kampüs ekibine bildir**. Bağlantıyı kesmek kayıtlı profili bırakır. Doğrudan ağı unutmak da iki sorunu birden çözer. Ekip taklit ağı doğrular ve yayınını kapatır. **Aradaki Yabancı** düğmesiyle ilerle.

<a id="aradaki-yabanci"></a>

## Aradaki Yabancı · 23:15

1. **Okul**, **Aracı** ve **Telefon** kayıtlarını aç. 47 numaralı duyuru okulda başvuruların kapandığını söylüyor. Telefonda farklı bir metin ve burs bağlantısı var. **Duyuru yolda değişti** seçeneğine dokun.
2. Doğrulanmış HTTPS canlandırmasında aynı üç noktayı tekrar aç. İki uçtaki metin aynı, ortadaki kayıt şifreli. **Veri geçti, metin okunamadı** seçeneğine dokun.
3. Ece’nin tarayıcısı sitenin kimliğini doğrulayamıyor. **Sayfayı kapat ve okuldan doğrula** seçeneğini kullan. Tek başına bu uyarı saldırının kanıtı sayılmaz. **Gece Oturumu** ile laboratuvar ihbarına geç.

<a id="puanli-vakalar"></a>

## Puanlı vakalarda kendi cevaplarını bulma

Yeni bir denemede değerler değişebilir. **Devam et** ile açtığında kayıtlı değerler korunur. Aşağıdaki örneklerdeki cihaz, dosya ve oturum kodlarını kendi ekranındaki değerlerle değiştir. Vaka numarası tek başına cevapları belirlemez.

### Sahte Burs · Puanlı

1. `cat burs.eml` çıktısında **Form** adresini bul. `https://` ile sonraki `/` arasındaki alan adını `bulgu` komutuyla kaydet.
2. `tshark -r dns.pcap` çıktısında o alanın satırında okun solundaki IP’yi bul. `cat cihazlar.csv` ile aynı IP’nin sağındaki cihaz adını okuyup ikinci bulgu olarak gir.
3. `cat aktarim.log` çıktısında yalnızca o cihazın gönderdiği iki PDF’yi al. `exiftool -Subject *.pdf` çıktısında bu ikisinden `GIZLI` yazanı seç. Dosya adını uzantısıyla kaydet.
4. `izole` komutuna ikinci bulgudaki cihaz adını ekle.

**Örnek çözüm** · Bu denemede `LAB-13`, `ek.pdf` ve `kayit.pdf` dosyalarını göndermiş. Bunlardan yalnızca `ek.pdf` gizli.

```text
cat burs.eml
bulgu ada-burs.test
tshark -r dns.pcap | grep ada-burs.test
grep 192.0.2.28 cihazlar.csv
bulgu LAB-13
grep LAB-13 aktarim.log
exiftool -Subject *.pdf
bulgu ek.pdf
izole LAB-13
```

### Gece Oturumu

Bu vakada hazır komut önerilmez. **cat**, **grep** ve **Dosyalar** düğmeleriyle satırı başlat, aradığın değeri kendin yaz. **Yardım** içindeki ilk iki ipucu ücretsiz, **Komutu göster** 35 puan.

| Adım | Hangi kayda bakacaksın? | Hangi değeri gireceksin? |
| --- | --- | --- |
| 1. Şüpheli cihaz | `cat ihbar.txt` ile hesabı ve öğrencinin kendi cihazını öğren. `cat giris.log` içinde aynı hesabın 02:13’teki `OK` satırını bul. | Satırın sonundaki `LAB` kodunu `bulgu` ile kaydet. `FAIL` satırlarını ele. |
| 2. Oturum kodu | `cat oturum.csv` içinde hesap, cihaz ve saati birlikte eşleştir. Aynı cihazı başka biri de kullanmış. | Son sütundaki `S-` ile başlayan kodu `bulgu` ile kaydet. |
| 3. Silinen dosya | `cat islem.log` içinde seçtiğin oturumun `DELETE` satırını bul. `READ` okuma, `WRITE` kaydetme işlemidir. | Dosyanın tam adını `bulgu` ile kaydet. |
| 4. Son karar | `cat durum.log` içinde yalnızca ikinci bulgudaki oturuma bak. | `ACTIVE` ise `kapat` ve oturum kodunu gir. `CLOSED` ise tek başına `rapor` yaz. |

**Örnek A · Açık oturum** · Deniz kendi cihazı olarak `LAB-15` bildirmiş. 02:13’te `LAB-12` üzerinden açılan `S-22` oturumu `rapor.pdf` dosyasını silmiş. Son durum `ACTIVE`.

```text
cat ihbar.txt
grep deniz giris.log
bulgu LAB-12
grep LAB-12 oturum.csv
bulgu S-22
grep S-22 islem.log
bulgu rapor.pdf
grep S-22 durum.log
kapat S-22
```

**Örnek B · Kapalı oturum** · Arda kendi cihazı olarak `LAB-12` bildirmiş. `LAB-14` üzerinden açılan `S-26` oturumu `taslak.zip` dosyasını silmiş. Son durum `CLOSED`.

```text
cat ihbar.txt
grep arda giris.log
bulgu LAB-14
grep LAB-14 oturum.csv
bulgu S-26
grep S-26 islem.log
bulgu taslak.zip
grep S-26 durum.log
rapor
```

<a id="son-iz"></a>

## Son İz · 03:30

Dört ana bölüm çözüldükten sonra **Vakalar → Son İz** yolunu izle.

1. **Burs formu**, **Kafedeki Wi-Fi** ve **Değişen duyuru** kayıtlarını seç. Üçü de ada-kayit.test adresine çıkıyor. Kayıp proje kaydında yalnızca silme işlemi doğrulanmış. **İzleri birleştir** düğmesine dokun.
2. Ağ ekibi cihazın etiketini K-41, ilk açılışını 22:31 olarak bildiriyor. Selin’in cihaz numarası, Can’ın saati farklı. **22:31 · Bora → Güvenliğe bildir** yolunu izle.
3. Güvenlik Bora’yı yakalar. İfadesinde nedenini anlatır: Sahte formla şifre ve belge toplamış, rakip takımdan birinin hesabına girip turnuva projesini silmiş. Laboratuvar görüntüleri bunu doğrular. **Vakalara dön** ile kapat. Yakalanma sahnesini tekrar izleyebilirsin.

**Hikâye 02 · Çifte Çekim** bu sürümde kilitlidir. Açmak için bir komut veya görev yoktur.

<a id="kapidaki-deneme"></a>

## Kapıdaki Deneme · 00:54

**Vakalar → Ek görev** altından aç. Ana hikâyeden bağımsızdır, istediğin zaman oynayabilirsin.

```text
grep "Failed password" auth.log
grep "Failed password" auth.log | awk '{print $11}' | sort | uniq -c
fail2ban-client set sshd banip 203.0.113.50
nmap -sV 192.0.2.10
hydra -V -l ece -P liste.txt ssh://192.0.2.10
passwd ece
fail2ban-client set sshd maxretry 5
hydra -V -l ece -P liste.txt ssh://192.0.2.10
fail2ban-client status sshd
```

İlk `hydra` komutunda **Testi başlat** seç. `passwd` sonrasında **yagmur-kedi-saat-lamba** örneğini seç. Son çıktıdaki `192.0.2.5` senin test bilgisayarın, kural onu da engeller. `maxretry` için 3 ile 10 arasındaki sayılar kabul edilir.

## Takılırsan

- `gorev` ile kaydettiğin bulguları ve gelen mesajları kontrol edebilirsin. “Henüz bulunmadı” yazan satırlarda cevap ve mesaj gizli kalır.
- “Önce ilgili kaynakları incele” veya “Önce mevcut görevi tamamla” uyarısı çıkarsa ilgili dosyayı tekrar aç. Filtre kullandıysan aradığın satırın çıktıda göründüğünden emin ol.
- Puanlı vakayı hatasız ve ücretli yardım almadan kapatırsan **1000 puan** alırsın. Eğitim profil puanına eklenmez.
