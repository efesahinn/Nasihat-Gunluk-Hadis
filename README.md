# Nasihat

Kilit ekranında her gün bir kısa hadis. İnternet ve üyelik istemez, izin sormaz.

| Klasör | İçinde ne var |
|---|---|
| `ortak/` | Hadis listesi (`hadisler.json`) ve yazı tipleri. İki uygulama da buradan okur. |
| `android/` | Android uygulaması. Hadisi, kullanıcının seçtiği fotoğrafın ya da gece manzarasının üstüne yazıp kilit ekranına koyar, çünkü çoğu Android telefon kilit ekranına widget kabul etmez. |
| `ios/` | iPhone uygulaması, kilit ekranı ve ana ekran widget'ları |
| `araclar/` | Hocalar için onay listesi |
| `.github/workflows/` | İki uygulamayı GitHub'da kendiliğinden derleyen ayar |

## Hadisler

`ortak/hadisler.json` içinde 204 hadis var. İlki 16 Aralık 2026'da görünür, sonra her gün sıradakine geçer, liste bitince başa döner.

Türkçe metinler Arapça asıllarından hazırlanmış **taslak çevirilerdir** (uzun hadislerin yalnızca kendi başına anlamlı bir bölümü alındı) ve yayından önce bir ilahiyatçı tarafından onaylanmalıdır. Arapça asılları, kaynakları ve dereceleriyle birlikte onay listesi: `araclar/hadis-kontrol.csv`. Listede "kontrol edilecek" yazan kaynak numaraları ayrıca teyit edilmelidir.

## Android

Android Studio'da **Open** ile `android` klasörünü aç, telefonu bağla, **Run**'a bas.

## iPhone

iPhone uygulaması Mac olmadan derlenemez. Proje GitHub'a yüklenince **Actions** sekmesinde kendiliğinden derlenir ve simülatörden bir ekran görüntüsü çıkar. Mac varsa: `brew install xcodegen`, `cd ios`, `xcodegen`, sonra `Nasihat.xcodeproj` dosyasını aç.

## Yayından önce

- Hadis çevirilerinin ilahiyatçı onayı; istenirse Diyanet metinleriyle değiştirilmesi
- Uygulama kimliği `app.nasihat.gunlukhadis` ilk yayından sonra değiştirilemez
- Mağaza imza anahtarı (kaybedilmemeli, projeye konmamalı)
