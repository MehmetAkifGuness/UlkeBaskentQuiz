# Dünya Pusulası mobil

Flutter/Dart mobil istemci. Provider ile oturum, oyun ve ayarlar yönetilir; kullanıcı/oyun verisi ortak Java backend'indedir. TypeScript web istemcisi kardeş dunya_ulkeleri_web paketidir.

| Dizin | İçerik |
| --- | --- |
| lib/app, lib/providers | Navigasyon ve uygulama durumu |
| lib/screens, lib/widgets, lib/theme | Ekranlar, ortak bileşenler ve tema |
| lib/models, lib/services, lib/utils | Modeller, servis erişimi ve yardımcılar |
| assets | Gerçek ülke/ISO/harita, avatar, ses ve ikon varlıkları |
| tools | Ülke kataloğu/harita üretim araçları |
| android, ios, web, windows | Flutter platform yapılandırmaları |

## Kurulum

.env yoksa .env.example dosyasını .env adıyla kopyala. API_BASE_URL, backend'in /api ile biten HTTPS adresidir. Google için public Web OAuth client ID kullanılır; bu dosyaya özel anahtar veya sunucu parolası ekleme. Mevcut yerel .env temizleme sırasında korunur.

```sh
flutter pub get
flutter analyze
flutter run
```

Android release için key.properties ve imzalama anahtarı yerel yapılandırmadır. `flutter build apk --release` veya `flutter build appbundle --release` ile çıktı üretilir. iOS doğrulaması macOS/Xcode gerektirir.

Flutter otomasyon testleri kullanıcı talebiyle kaldırılmıştır. Java ve web testlerinin tamamı DunyaUlkeleri backend paketindedir; mobil işlev kabulü güncel cihaz demosuyla kaydedilir. .dart_tool IDE/paket çözümlemesinde kullanılır; build ise yeniden üretilen çıktıdır. Temizlik sonrasında bağımlılıklar `flutter pub get` ile hazırlanmalıdır.

[Proje yapısı](../docs/project-structure.md), [PDD](../docs/pdd/README.md), [özellik notları](../docs/notes/feature-requests.txt).
