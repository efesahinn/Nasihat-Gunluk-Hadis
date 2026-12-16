# Nasihat

Kilit ekranında her gün bir kısa hadis. İnternet ve üyelik istemez, izin sormaz.

| Klasör | İçinde ne var |
|---|---|
| `ortak/` | Hadis listesi (`hadisler.json`) ve yazı tipleri. İki uygulama da buradan okur. |
| `android/` | Android uygulaması. Hadisi kilit ekranının duvar kâğıdına yazar, çünkü çoğu Android telefon kilit ekranına widget kabul etmez. |
| `ios/` | iPhone uygulaması, kilit ekranı ve ana ekran widget'ları |
| `araclar/` | Hadis metinlerini girmek için küçük bir sayfa |
| `.github/workflows/` | İki uygulamayı GitHub'da kendiliğinden derleyen ayar |

## Hadis eklemek

`araclar/hadis-girisi.html` dosyasını tarayıcıda aç, metinleri yapıştır, `hadisler.json` dosyasını indirip `ortak/` klasörüne koy. İlk hadis 16 Aralık 2026'da görünür, sonra her gün sıradakine geçer, liste bitince başa döner. Şu an yalnızca ilk kayıt gerçek hadistir; diğer ikisi deneme yazısıdır ve yayından önce silinmelidir.

Kurallar: metinler değiştirilmez, her hadisin kaynağı yazılır, en fazla 365 hadis konur. Uygulama ücretsiz ve reklamsız kalır, gelir amacı taşımaz.

## Android

Android Studio'da **Open** ile `android` klasörünü aç, telefonu bağla, **Run**'a bas.

## iPhone

iPhone uygulaması Mac olmadan derlenemez. Proje GitHub'a yüklenince **Actions** sekmesinde kendiliğinden derlenir ve simülatörden bir ekran görüntüsü çıkar. Mac varsa: `brew install xcodegen`, `cd ios`, `xcodegen`, sonra `Nasihat.xcodeproj` dosyasını aç.

## Yayından önce

- Diyanet'ten yazılı izin, ardından gerçek hadis metinleri
- Uygulama kimliği `app.nasihat.gunlukhadis` ilk yayından sonra değiştirilemez
- Mağaza imza anahtarı (kaybedilmemeli, projeye konmamalı)
