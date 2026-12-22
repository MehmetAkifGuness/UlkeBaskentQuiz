# Flutter ve backend üretim promptları

Amaç, Dünya Pusulası'nın Flutter mobil istemcisinin ve Java backend'inin nasıl kurulduğunu modül modül anlatmak ve aynı sırayla benzer ürünü üretebilmektir. Tek geliştirme dizisi 00–16 arasındaki 17 adımdır.

reference/pubspec.yaml.txt dosyası üretilecek Flutter kökünde pubspec.yaml adıyla kullanılır; .txt uzantısı girdi kopyasının IDE tarafından ayrı proje olarak açılmasını önler. reference/backend-pom.xml backend kökünde pom.xml olur. reference/android içindeki settings.gradle.kts.txt ve app/build.gradle.kts.txt, .txt uzantısı çıkarılarak Flutter Android dizinine yerleştirilir.

Önce MASTER.md ve PDD-SPEC.md dosyalarını ver. Ardından sequence.json sırasındaki promptları, her adımın listelenen girdileri ve önceki kaynak çıktılarıyla uygula. Ülke/harita/görsel verisini reference/assets.zip içinden Flutter köküne çıkar. API, tema, veri modeli ve ekran girdilerini atlama.

| Sıra | Geliştirme adımı |
| --- | --- |
| 00 | [Ürün kapsamını ve geliştirme sırasını tanımla](steps/00-urun-ve-kabul.md) |
| 01 | [Flutter ve Java backend altyapısını kur](steps/01-altyapi.md) |
| 02 | [15 tabloyu, ülke kataloğunu ve varlıkları kur](steps/02-veri-ve-varliklar.md) |
| 03 | [Kayıt, JWT, Google ve merkezi güvenliği üret](steps/03-kimlik-ve-guvenlik.md) |
| 04 | [Quiz, günlük görev, sonsuz ve devam motoru](steps/04-tek-kisilik-motor.md) |
| 05 | [Hesap CRUD, yanlışlar, lig ve geçmiş sorguları](steps/05-profil-ve-siralamalar.md) |
| 06 | [Oda rolleri, JDBC kalıcılık ve STOMP protokolü](steps/06-oda-kalici-altyapi.md) |
| 07 | [Online/bot düello motoru](steps/07-duello-motoru.md) |
| 08 | [Çevrim içi fetih motoru](steps/08-fetih-motoru.md) |
| 09 | [Flutter tema, gezinme, servis ve oturum temelini üret](steps/09-flutter-temel.md) |
| 10 | [Mobil giriş, kayıt, doğrulama ve sıfırlama UI](steps/10-flutter-kimlik.md) |
| 11 | [Dashboard ve oyun merkezini oluştur](steps/11-flutter-anasayfa.md) |
| 12 | [GameScreen ve tek kişilik oyun deneyimi](steps/12-flutter-oyun.md) |
| 13 | [Harita, sözlük, ülke detayı ve hata defteri](steps/13-flutter-ogrenme.md) |
| 14 | [Düello giriş, canlı oyun ve sonuç UI](steps/14-flutter-duello.md) |
| 15 | [Pratik, bot ve online fetih ekranları](steps/15-flutter-fetih.md) |
| 16 | [Profil, ayarlar, sıralama ve online geçmiş UI](steps/16-flutter-hesap.md) |

Ürün kuralları reference/product-spec.md; 15 tablo reference/data-model.md; 23 ekran reference/screens.json; HTTP/JSON API-CONTRACT.md ve reference/contracts.json; mobil STOMP kanalları reference/routing.json içindedir. İş kuralları ve yerel/çevrim içi bot sabitleri korunur.

Bu paket mevcut üründen hazırlanmış üretim tarifidir. İlk geliştirme sohbetlerinin eksiksiz dökümü değildir. 21–22 Aralık bağımsız denemesinde girdi düzeltmeleri sonrası Android/Java derlemeleri ve temel backend akışları doğrulandı; eksiksiz ürün eşitliği veya son birleştirilmiş paketin yeniden temiz baştan oynatıldığı iddia edilmez. Ayrıntılar proje kökünde docs/testing/pdd-reproduction-2026-12-22.md dosyasındadır.
