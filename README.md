# Dünya Pusulası

Ülkeler ve başkentler için Flutter istemcisi ve Java 21 / Spring Boot API'si.
Uygulamada alıştırma, düello ve çevrim içi dünya fethi modları bulunur.

İki dersin kapsamı: [kriter analizi](docs/pdd/10-dual-assignment-audit.md),
[uygulama ilerlemesi](docs/pdd/13-execution-log.md). Aynı Java backend'in
`/web/` adresinde giriş, ülke arama/detay, oyun ve profil için tarayıcı istemcisi
bulunur. Mevcut doğrulanmış hesapla giriş yapılır; token yalnız sayfanın
belleğinde tutulur. Sayfa yenilendiğinde tekrar giriş gerekir.

## Yerel doğrulama

Backend testleri H2 test profiliyle çalışır:

```sh
cd DunyaUlkeleri
./mvnw test
```

Windows'ta `./mvnw` yerine `.\mvnw.cmd` kullanın. Flutter ve harita veri testleri:

```sh
cd dunya_ulkeleri_flutter
flutter pub get
flutter analyze
flutter test
python -m unittest discover -s tools -p 'test_*.py'
```

Ülke işaretleyicilerini yeniden üretmek için `dart run tools/generate_country_catalog.dart`
komutunu çalıştırın. `test_country_catalog_locations.py`, üretilen işaretleyicilerin
haritada çizilen ülkelerin içinde kaldığını doğrular. Aynı komutlar `.github/workflows/ci.yml`
üzerinden de çalışır.

## Sunucu

`deploy/compose.yaml` PostgreSQL, backend ve Caddy'yi çalıştırır. Gizli değerler
`deploy/.env` dosyasından okunur; bu dosya Git tarafından yok sayılır.
`deploy/.env.example` gerekli değişkenleri gösterir. PostgreSQL ve Caddy verileri
kalıcı Docker volume'larında tutulur.

Oracle IP kurulumunda Caddy, eski istemciler için HTTP'yi açık tutarken yeni
istemcilere HTTPS sunar. Let’s Encrypt IP sertifikası kısa sürelidir ve Caddy
tarafından otomatik yenilenir. Eski WebSocket istemcileri için geçici destek
15 Aralık 2026 00.00 Türkiye saatinde sona erer.

`main` dalına gönderilen commit için GitHub Actions önce backend ve Flutter
kontrollerini çalıştırır. İkisi de geçerse `production` ortamındaki dağıtım işi,
kısıtlı SSH anahtarıyla sunucuda `deploy/server-deploy.sh` betiğini çalıştırır.
Betik yalnızca güncel `main` commit'ini kabul eder, PostgreSQL yedeği alır,
backend imajını yeniden oluşturur ve API sağlık kontrolü başarısız olursa önceki
imaja döner. Sunucudaki `/home/ubuntu/dunya-ulkeleri-release/deploy/.env` Git
dışında tutulur. Gerekli GitHub sırrı `DEPLOY_SSH_KEY` olarak tanımlıdır.
Mobil uygulama sürümü bu dağıtımdan etkilenmez; APK/AAB ayrıca yayımlanır.

Yeni iki ödev çalışma dalında CI sırası Unit → Integration → Selenium E2E →
gerçek yerel LLM Agent → Deploy olarak tanımlıdır; Flutter kontrolleri ek
zorunlu kapıdır. Bu yeni zincirin canlı GitHub kabulü henüz yapılmadı.
Yeni sürüm sağlık kontrolü API'nin 401 ve web istemcisinin 200 dönmesini ister;
eski API sürümüne rollback kontrolü web arayüzünü şart koşmaz.
Komutlar, test DB ortam değişkenleri ve raporlar:
[test stratejisi](docs/pdd/11-test-strategy.md),
[LLM ajanı](docs/pdd/12-ai-agent-contract.md).

## Mobil sürüm

Flutter API adresi `dunya_ulkeleri_flutter/.env` içindedir. Üretim adresi HTTPS
olmalıdır. Android'in ana manifesti açık metin bağlantıyı kapatır; debug manifesti
yerel geliştirme için buna izin verir.

Android paket kimliği `com.gunes.dunyapusulasi` ve release APK ayrı bir kalıcı
anahtarla imzalanır. `android/key.properties` ile keystore dosyası Git dışında
tutulur; ikisinin de güvenli yedeği APK dağıtımından önce alınmalıdır.
iOS sürümü için macOS/Xcode ve gerçek cihaz doğrulaması gerekir.

## Google Play hazırlığı

Android App Bundle üretimi: `cd dunya_ulkeleri_flutter && flutter build appbundle --release`.
Çıktı `build/app/outputs/bundle/release/app-release.aab` konumundadır. Paket
kimliği `com.gunes.dunyapusulasi`, hedef API 36'dır. Play App Signing kurulurken
mevcut yükleme anahtarının yedeği ve sertifika parmak izi korunmalıdır.

Gizlilik politikası `https://89.168.24.228/privacy`, uygulama dışı hesap silme
sayfası `https://89.168.24.228/account-deletion` adresinde Caddy üzerinden
sunulur. Güncel yayın denetimi ve açık kalan Play Console işleri
`docs/play-store-readiness.md` ile `docs/play-store-listing-tr.md` içindedir.
Çocuklar dahil hedef kitle seçildiğinden, yaşa uygun veri işleme ve Play Families
koşulları doğrulanmadan AAB Play'e gönderilmemelidir. Açık konular
`docs/play-store-readiness.md` içindedir.
