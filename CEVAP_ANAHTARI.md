# Karakutu · Cevap anahtarı

**v0.13.0** · **Vakalar** sekmesinden ilgili modu seç. Yeni bir vaka için **Masaya geç** düğmesine dokun. Aşağıdaki komutları oyunun terminalinde **her satır için ayrı ayrı** çalıştır. Oyun, bulguyu kabul etmeden önce ilgili kanıtı ekranda görmeni bekler. **Bulgular** düğmesinden hangi cevapları kaydettiğini kontrol edebilirsin.

## Sahte Burs · Eğitim

**Vaka #101** her açılışta aynı kayıtları kullanır. Üç bulgu sırasıyla `ada-kayit.test`, `LAB-17` ve `kayit.pdf`. Son komut `izole LAB-17`.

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
| Kaynak cihaz | DNS kaydında sorgunun kaynağı `192.0.2.27`. Cihaz listesinde bu IP, `LAB-17` ile eşleşir. Bulgu olarak cihaz adını gir. |
| Gizli belge | `LAB-17` iki dosya göndermiş. `kayit.pdf` gizli, `ek.pdf` genel. Diğer gizli dosya `form.pdf` ise `LAB-15` üzerinden gönderilmiş. |
| Müdahale | `LAB-17` izole edilince yeni aktarımlar önlenir. Daha önce gönderilen dosya geri alınamaz. |

## Puanlı vakalarda kendi cevaplarını bulma

Yeni bir denemede değerler değişebilir. **Devam et** ile açtığında kayıtlı değerler korunur. Aşağıdaki örneklerdeki cihaz, dosya ve oturum kodlarını kendi ekranındaki değerlerle değiştir. Vaka numarası tek başına cevapları belirlemez.

### Sahte Burs · Puanlı

1. `cat burs.eml` çıktısında **Form** adresini bul. `https://` ile sonraki `/` arasındaki alan adını `bulgu` komutuyla kaydet.
2. `tshark -r dns.pcap` çıktısında o alanın satırındaki IP’yi bul. `cat cihazlar.csv` ile aynı IP’nin sağındaki cihaz adını okuyup ikinci bulgu olarak gir.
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

| Adım | Hangi kayda bakacaksın? | Hangi değeri gireceksin? |
| --- | --- | --- |
| 1. Şüpheli cihaz | `cat ihbar.txt` ile hesabı ve öğrencinin kendi cihazını öğren. `cat giris.log` içinde aynı hesabın 02.13’teki `OK` satırını bul. | Satırın sonundaki `LAB` kodunu `bulgu` ile kaydet. `FAIL` satırlarını ele. |
| 2. Oturum kodu | `cat oturum.csv` içinde hesap, cihaz ve saati birlikte eşleştir. Aynı cihazı başka biri de kullanmış. | Son sütundaki `S-` ile başlayan kodu `bulgu` ile kaydet. |
| 3. Silinen dosya | `cat islem.log` içinde seçtiğin oturumun `DELETE` satırını bul. `READ` yalnızca okuma işlemidir. | Dosyanın tam adını `bulgu` ile kaydet. |
| 4. Son karar | `cat durum.log` içinde yalnızca ikinci bulgudaki oturuma bak. | `ACTIVE` ise `kapat` ve oturum kodunu gir. `CLOSED` ise tek başına `rapor` yaz. |

**Örnek A · Açık oturum** · Ece kendi cihazı olarak `LAB-15` bildirmiş. 02.13’te `LAB-12` üzerinden açılan `S-22` oturumu `rapor.pdf` dosyasını silmiş. Son durum `ACTIVE`.

```text
cat ihbar.txt
grep ece giris.log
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

## Sunum öncesi kontrol

- `gorev` ile kaydettiğin bulguları ve gelen mesajları kontrol edebilirsin. “Henüz bulunmadı” yazan satırlarda cevap ve mesaj gizli kalır.
- “Önce ilgili kaynakları incele” uyarısı çıkarsa ilgili dosyayı tekrar aç. Filtre kullandıysan aradığın satırın çıktıda göründüğünden emin ol.
- Puanlı vakayı hatasız ve ipucusuz kapatırsan **1000 puan** alırsın. Eğitim profil puanına eklenmez.
