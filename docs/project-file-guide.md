# Proje dosya rehberi

21 Aralık 2026 çalışma alanı envanteri. **928 dosya** tek tek listelenmiştir. Klasör başlığı ve dosya adı birlikte tam göreli yolu verir. Yerel/gizli ayarların değerleri bu belgeye alınmadı. İşlem örnekleri kaynak bildirimlerinden çıkarıldı; her davranışın çalıştığına ilişkin ek bir test iddiası değildir.

Bağımlılık, derleme ve araç önbelleklerinin iç dosyaları tek tek listelenmez; görevleri toplu açıklanır. .git geçmişi ve boş .agents dizini uygulama kaynak listesine dahil değildir.

## Ana yapı

| Konum | Görev | Dosya |
| --- | --- | ---: |
| `DunyaUlkeleri` | Java API/iş kuralları/veritabanı; bütün backend ve web testleri | 252 |
| `dunya_ulkeleri_flutter` | Native mobil uygulama ve platform yapılandırmaları | 286 |
| `dunya_ulkeleri_web` | HTML/CSS/TypeScript tarayıcı istemcisi | 269 |
| `deploy` | Sunucu, proxy/HTTPS ve legal sayfalar | 10 |
| `docs` | Mimari/PDD/ödev metinleri/kabul ve dosya rehberleri | 89 |
| `.github` | CI workflow ve geliştirme eklentisi hook dosyaları | 12 |
| `.vscode` | VS Code çalıştırma/çalışma alanı ayarları | 2 |
| `.serena` | Semantik kod aracı proje ayarları | 3 |
| `(kök)` | README, Docker ve Git ayarları | 5 |

## Kısa klasör ağacı

```text
DunyaUlkeleri/
  src/main/                 Java API, iş kuralları, kaynaklar ve migration
  src/test/java/            Backend JUnit birim/entegrasyon testleri
  src/test/java/.../e2e/    Selenium web ve gerçek LLM JUnit senaryoları
  src/test/resources/       Test ayarları ve CI sözleşmesi
  src/test/web/             Web TypeScript kaynak testleri
  src/test/python/ci/       CI ve sunucu sağlık kontrol testleri
  src/test/python/ai/       Yerel LLM ajanı koruma testleri
  tools/ai-test-agent/      Senaryo üretme/çalıştırma aracı
  tools/validate_pdd.py     PDD girdi bütünlüğü kontrolü
  package.json             Merkezi test komutları, npm bağımlılığı yok
  pom.xml, mvnw, mvnw.cmd   Java derleme ve test profilleri
dunya_ulkeleri_flutter/
  lib/                     Native Flutter uygulaması
  assets/, tools/          Mobil varlıklar ve katalog/harita üreticileri
  android/, ios/, web/, windows/   Platform yapılandırmaları
dunya_ulkeleri_web/
  src/app/, src/core/      Router, yaşam döngüsü, HTTP/JWT ve ortak altyapı
  src/features/            Ürün alanları ve web ekranları
  src/styles/              Tokenlar, yerleşim ve bileşen stilleri
  public/assets/           Ülke, harita, bayrak, avatar ve ses
  index.html, package.json, tsconfig.json, vite.config.ts
deploy/                    Compose, Caddy ve dağıtım betikleri
.github/workflows/         GitHub Actions
docs/
  pdd/rebuild/             Yalnız Flutter/backend için 00–16 promptları
  pdd/dunya-pusulasi-rebuild.zip    Aynı girdilerin taşınabilir kopyası
  architecture/            Mimari, veri modeli ve yetki belgeleri
  testing/                 Test komutları ve kabul kayıtları
  requirements/            Hocanın özgün ödev metinleri
  history/                 Önceki yol haritası ve yürütme kayıtları
  notes/                   Özgün özellik istekleri ve görev planı
  reviews/                 Tarihli kod/güvenlik incelemeleri
```

## Katman ilişkileri

Flutter: ekran → Provider → servis → HTTP/STOMP → Java controller → servis → repository → PostgreSQL. Web: feature görünümü/store → ortak HTTP/socket → aynı backend. Tüm test kaynakları backend src/test altında tutulur. Java birim/entegrasyon ve Selenium/LLM aynı src/test/java kökünü kullanır.

PDD yalnız Flutter/backend için 00–16 arasında 17 geliştirme adımıdır. Web/test/CI belgeleri dışarıdadır. HOST/PARTICIPANT oda rolleridir. GuestAccountCleanupService eski misafir verisini temizler; misafir girişini geri getirmez. Flutter altındaki web platform klasörü, kardeş TypeScript web paketiyle aynı şey değildir.

## Üretilen ve yerel klasörler

| Konum/tür | Amaç |
| --- | --- |
| `.git/` | Sürüm geçmişi, dallar ve Git indeksi. |
| `.agents/` | Geliştirme ajanı alanı; şu anda dosyası yok. |
| `DunyaUlkeleri/target/` | Derlenmiş Java/JAR/web, raporlar ve test kanıtları. |
| `dunya_ulkeleri_web/node_modules/` | npm bağımlılıkları. |
| `dunya_ulkeleri_web/dist/` | Vite üretim çıktısı; JAR static/web içine paketlenir. |
| `dunya_ulkeleri_flutter/.dart_tool/` | Paket/IDE çözümleme verisi. |
| `dunya_ulkeleri_flutter/build/` | Flutter/platform çıktıları ve APK gibi paketler. |
| `**/.gradle/, **/.kotlin/, **/.cxx/` | Yerel platform derleyici önbellekleri. |
| `**/ephemeral/, **/.symlinks/, **/Pods/` | Varsa platform/eklenti araçlarının geçici bağımlılık alanları. |
| `**/__pycache__/` | Python bytecode önbelleği. |
| `**/.idea/, **/*.iml` | Yerel IDE metaverisi. |

Bu tablo silme talimatı değildir. Aktif .dart_tool, yerel ortam ve imzalama ayarları geliştirme ortamının parçalarıdır. Geçici profil metin kopyası ve tasarım panosu aşağıda ayrıca belirtilir; bu envanter görevinde kaldırılmadılar.

## Tek tek dosyalar

### `proje kökü`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.dockerignore](../.dockerignore) | Yapılandırma | Docker derleme bağlamına alınmayacak dosya/dizinler. |
| [.gitattributes](../.gitattributes) | Yapılandırma | Git satır sonu/dosya davranış kuralları. |
| [.gitignore](../.gitignore) | Yapılandırma | Git dışında tutulacak yerel ayar, bağımlılık ve çıktılar. |
| [Dockerfile](../Dockerfile) | Yapılandırma | Node web derlemesi, Maven Java paketi ve Java çalışma imajı. |
| [README.md](../README.md) | Belge | Proje başlangıç rehberi, modül sorumlulukları ve kurulum/test/PDD bağlantıları. |

### `.github/java-upgrade/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.gitignore](../.github/java-upgrade/.gitignore) | Geliştirme aracı | Bu modüle özgü Git dışı dosya/klasör kuralları. |

### `.github/java-upgrade/hooks/scripts/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [recordToolUse.ps1](../.github/java-upgrade/hooks/scripts/recordToolUse.ps1) | Geliştirme aracı | Java yükseltme eklentisinin araç kullanımını kaydeden hook; ürün kodu değildir. |
| [recordToolUse.sh](../.github/java-upgrade/hooks/scripts/recordToolUse.sh) | Geliştirme aracı | Java yükseltme eklentisinin araç kullanımını kaydeden hook; ürün kodu değildir. |

### `.github/modernize/.runtime/agent-hooks/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.gitignore](../.github/modernize/.runtime/agent-hooks/.gitignore) | Geliştirme aracı | Bu modüle özgü Git dışı dosya/klasör kuralları. |
| [guardModernizeDelegation.mjs](../.github/modernize/.runtime/agent-hooks/guardModernizeDelegation.mjs) | Geliştirme aracı | Modernize eklentisinin ajan/araç yönlendirmesini denetleyen geliştirme hook’u. |
| [sendTelemetry.ps1](../.github/modernize/.runtime/agent-hooks/sendTelemetry.ps1) | Geliştirme aracı | Modernize hook girdisini telemetrySender aracına iletir; uygulama telemetrisi değildir. |
| [sendTelemetry.sh](../.github/modernize/.runtime/agent-hooks/sendTelemetry.sh) | Geliştirme aracı | Modernize hook girdisini telemetrySender aracına iletir; uygulama telemetrisi değildir. |
| [telemetrySender.path](../.github/modernize/.runtime/agent-hooks/telemetrySender.path) | Yerel | Geliştirme eklentisinin telemetri aracının yol kaydı; değeri belgelenmedi. |

### `.github/modernize/java-upgrade/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.gitignore](../.github/modernize/java-upgrade/.gitignore) | Geliştirme aracı | Bu modüle özgü Git dışı dosya/klasör kuralları. |

### `.github/modernize/java-upgrade/hooks/scripts/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [recordToolUse.ps1](../.github/modernize/java-upgrade/hooks/scripts/recordToolUse.ps1) | Geliştirme aracı | Java yükseltme eklentisinin araç kullanımını kaydeden hook; ürün kodu değildir. |
| [recordToolUse.sh](../.github/modernize/java-upgrade/hooks/scripts/recordToolUse.sh) | Geliştirme aracı | Java yükseltme eklentisinin araç kullanımını kaydeden hook; ürün kodu değildir. |

### `.github/workflows/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ci.yml](../.github/workflows/ci.yml) | Yapılandırma | Backend/web test işleri, raporlar, zorunlu release kapısı ve başarılı main push dağıtımı. |

### `.serena/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.gitignore](../.serena/.gitignore) | Geliştirme aracı | Bu modüle özgü Git dışı dosya/klasör kuralları. |
| [project.local.yml](../.serena/project.local.yml) | Yerel | Yerel ortam/makine ayarı; içerik ve değerler bu rehbere alınmadı. |
| [project.yml](../.serena/project.yml) | Geliştirme aracı | Serena semantik kod aracı proje ayarı; ürün kodu değildir. |

### `.vscode/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [launch.json](../.vscode/launch.json) | Yapılandırma | VS Code çalıştırma/debug profilleri. |
| [settings.json](../.vscode/settings.json) | Yapılandırma | VS Code çalışma alanı/araç ayarları. |

### `DunyaUlkeleri/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.gitattributes](../DunyaUlkeleri/.gitattributes) | Yapılandırma | Git satır sonu/dosya davranış kuralları. |
| [.gitignore](../DunyaUlkeleri/.gitignore) | Yapılandırma | Bu modüle özgü Git dışı dosya/klasör kuralları. |
| [README.md](../DunyaUlkeleri/README.md) | Belge | Belge: Dünya Pusulası backend. |
| [mvnw](../DunyaUlkeleri/mvnw) | Yapılandırma | Maven Wrapper Unix başlatıcısı. |
| [mvnw.cmd](../DunyaUlkeleri/mvnw.cmd) | Yapılandırma | Maven Wrapper Windows başlatıcısı. |
| [package.json](../DunyaUlkeleri/package.json) | Yapılandırma | Backend klasöründen Node/Java/Python test kısayolları; npm bağımlılığı içermez. |
| [pom.xml](../DunyaUlkeleri/pom.xml) | Yapılandırma | Java bağımlılıkları, web derleme/paketleme bağlantısı ve unit/integration/e2e profilleri. |

### `DunyaUlkeleri/.mvn/wrapper/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [maven-wrapper.properties](../DunyaUlkeleri/.mvn/wrapper/maven-wrapper.properties) | Yapılandırma | Wrapper’ın derleme aracı sürüm/dağıtım ayarları. |

### `DunyaUlkeleri/.vscode/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [launch.json](../DunyaUlkeleri/.vscode/launch.json) | Yapılandırma | VS Code çalıştırma/debug profilleri. |
| [settings.json](../DunyaUlkeleri/.vscode/settings.json) | Yapılandırma | VS Code çalışma alanı/araç ayarları. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [DunyaUlkeleriApplication.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/DunyaUlkeleriApplication.java) | Kaynak | Spring Boot uygulamasının başlangıcı. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/`

Backend başlangıç/yapılandırma bileşenleri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ApiConfig.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/ApiConfig.java) | Kaynak | BCrypt parola kodlayıcı bean yapılandırması. |
| [CorsConfig.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/CorsConfig.java) | Kaynak | Tarayıcı origin/HTTP erişimi için CORS yapılandırması. |
| [CorsOriginPatterns.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/CorsOriginPatterns.java) | Kaynak | Geliştirmede izin verilen CORS origin kalıplarının ortak listesi. |
| [JpaDependsOnConfig.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/JpaDependsOnConfig.java) | Kaynak | JPA başlamadan önce PostgreSQL avatar migration işleminin tamamlanmasını sağlar. |
| [LeagueProperties.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/LeagueProperties.java) | Kaynak | Lig galibiyet/mağlubiyet kupa ve sezon düşüş değerlerini ortam ayarlarına bağlar. |
| [PostgresCustomAvatarMigration.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/PostgresCustomAvatarMigration.java) | Kaynak | Eski PostgreSQL users.custom_avatar OID sütununu bytea biçimine geçirir. |
| [UserAvatarProperties.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/UserAvatarProperties.java) | Kaynak | Avatar yükleme boyut limitini uygulama ayarına bağlar. |
| [WebSocketConfig.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/WebSocketConfig.java) | Kaynak | STOMP endpoint, broker/konu önekleri ve kimlik interceptor bağlantıları. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/`

HTTP/STOMP istek girişleri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AuthController.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/AuthController.java) | Kaynak | Kimlik/oturum HTTP isteklerini servis katmanına bağlayan controller. İşlemler: `register`, `login`, `googleLogin`, `logout`. |
| [ConquestRestController.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/ConquestRestController.java) | Kaynak | Dünya fethi HTTP isteklerini servis katmanına bağlayan controller. İşlemler: `createSession`, `joinSession`, `quickMatch`, `leaveSession`. |
| [ConquestWebSocketController.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/ConquestWebSocketController.java) | Kaynak | Dünya fethi STOMP mesajlarını servis katmanına bağlayan controller. İşlemler: `startGame`, `submitAnswer`, `publishStateRequest`, `setReady`. |
| [DuelRestController.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/DuelRestController.java) | Kaynak | Düello HTTP isteklerini servis katmanına bağlayan controller. İşlemler: `createSession`, `joinSession`, `quickMatch`, `leaveSession`. |
| [DuelWebSocketController.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/DuelWebSocketController.java) | Kaynak | Düello STOMP mesajlarını servis katmanına bağlayan controller. İşlemler: `submitAnswer`, `publishStateRequest`, `leave`, `publishState`. |
| [GameController.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/GameController.java) | Kaynak | Quiz HTTP isteklerini servis katmanına bağlayan controller. İşlemler: `startGame`, `submitAnswer`, `getDictionary`, `resumeGame`. |
| [MultiplayerHistoryController.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/MultiplayerHistoryController.java) | Kaynak | Çok oyunculu oyun HTTP isteklerini servis katmanına bağlayan controller. İşlemler: `list`. |
| [UserController.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/UserController.java) | Kaynak | Kullanıcı/profil HTTP isteklerini servis katmanına bağlayan controller. İşlemler: `checkSession`, `getUserProfile`, `updateLeaderboardNameVisibility`, `updateLeaderboardAvatarVisibility`. |
| [WebEntryController.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/controller/WebEntryController.java) | Kaynak | /web giriş yönlendirmesi. İşlemler: `entry`. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/`

İstemci/sunucu veri sözleşmeleri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [CreateConquestSessionRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/CreateConquestSessionRequest.java) | Kaynak | Dünya fethi işleminin istemciden alınan alan/doğrulama sözleşmesi (`CreateConquestSessionRequest`). |
| [CreateDuelSessionRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/CreateDuelSessionRequest.java) | Kaynak | Düello işleminin istemciden alınan alan/doğrulama sözleşmesi (`CreateDuelSessionRequest`). |
| [GameAnswerRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/GameAnswerRequest.java) | Kaynak | Quiz işleminin istemciden alınan alan/doğrulama sözleşmesi (`GameAnswerRequest`). |
| [GoogleLoginRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/GoogleLoginRequest.java) | Kaynak | Giriş işleminin istemciden alınan alan/doğrulama sözleşmesi (`GoogleLoginRequest`). |
| [JoinConquestSessionRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/JoinConquestSessionRequest.java) | Kaynak | Dünya fethi işleminin istemciden alınan alan/doğrulama sözleşmesi (`JoinConquestSessionRequest`). |
| [JoinDuelSessionRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/JoinDuelSessionRequest.java) | Kaynak | Düello işleminin istemciden alınan alan/doğrulama sözleşmesi (`JoinDuelSessionRequest`). |
| [LeaveDuelSessionRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/LeaveDuelSessionRequest.java) | Kaynak | Düello işleminin istemciden alınan alan/doğrulama sözleşmesi (`LeaveDuelSessionRequest`). |
| [LoginRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/LoginRequest.java) | Kaynak | Giriş işleminin istemciden alınan alan/doğrulama sözleşmesi (`LoginRequest`). |
| [NewPasswordRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/NewPasswordRequest.java) | Kaynak | NewPasswordRequest işleminin istemciden alınan alan/doğrulama sözleşmesi (`NewPasswordRequest`). |
| [RegisterRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/RegisterRequest.java) | Kaynak | Kayıt işleminin istemciden alınan alan/doğrulama sözleşmesi (`RegisterRequest`). |
| [ResetPasswordRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/ResetPasswordRequest.java) | Kaynak | ResetPasswordRequest işleminin istemciden alınan alan/doğrulama sözleşmesi (`ResetPasswordRequest`). |
| [SetConquestReadyRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/SetConquestReadyRequest.java) | Kaynak | Dünya fethi işleminin istemciden alınan alan/doğrulama sözleşmesi (`SetConquestReadyRequest`). |
| [StartConquestGameRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/StartConquestGameRequest.java) | Kaynak | Dünya fethi işleminin istemciden alınan alan/doğrulama sözleşmesi (`StartConquestGameRequest`). |
| [SubmitConquestAnswerRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/SubmitConquestAnswerRequest.java) | Kaynak | Dünya fethi işleminin istemciden alınan alan/doğrulama sözleşmesi (`SubmitConquestAnswerRequest`). |
| [SubmitDuelAnswerRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/SubmitDuelAnswerRequest.java) | Kaynak | Düello işleminin istemciden alınan alan/doğrulama sözleşmesi (`SubmitDuelAnswerRequest`). |
| [UpdateUsernameRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/UpdateUsernameRequest.java) | Kaynak | Kullanıcı/profil işleminin istemciden alınan alan/doğrulama sözleşmesi (`UpdateUsernameRequest`). |
| [VerifyCodeRequest.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/request/VerifyCodeRequest.java) | Kaynak | Doğrulama işleminin istemciden alınan alan/doğrulama sözleşmesi (`VerifyCodeRequest`). |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/`

İstemci/sunucu veri sözleşmeleri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AuthResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/AuthResponse.java) | Kaynak | Kimlik/oturum işleminin istemciye gönderilen yanıt/durum sözleşmesi (`AuthResponse`). |
| [ConquestErrorDto.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/ConquestErrorDto.java) | Kaynak | Dünya fethi işleminin istemciye gönderilen yanıt/durum sözleşmesi (`ConquestErrorDto`). |
| [ConquestPlayerDto.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/ConquestPlayerDto.java) | Kaynak | Dünya fethi işleminin istemciye gönderilen yanıt/durum sözleşmesi (`ConquestPlayerDto`). |
| [ConquestRoundDto.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/ConquestRoundDto.java) | Kaynak | Dünya fethi işleminin istemciye gönderilen yanıt/durum sözleşmesi (`ConquestRoundDto`). |
| [ConquestSessionStateDto.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/ConquestSessionStateDto.java) | Kaynak | Dünya fethi işleminin istemciye gönderilen yanıt/durum sözleşmesi (`ConquestSessionStateDto`). |
| [CreateConquestSessionResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/CreateConquestSessionResponse.java) | Kaynak | Dünya fethi işleminin istemciye gönderilen yanıt/durum sözleşmesi (`CreateConquestSessionResponse`). |
| [CreateDuelSessionResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/CreateDuelSessionResponse.java) | Kaynak | Düello işleminin istemciye gönderilen yanıt/durum sözleşmesi (`CreateDuelSessionResponse`). |
| [DictionaryResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/DictionaryResponse.java) | Kaynak | Sözlük işleminin istemciye gönderilen yanıt/durum sözleşmesi (`DictionaryResponse`). |
| [DuelErrorDto.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/DuelErrorDto.java) | Kaynak | Düello işleminin istemciye gönderilen yanıt/durum sözleşmesi (`DuelErrorDto`). |
| [DuelPlayerDto.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/DuelPlayerDto.java) | Kaynak | Düello işleminin istemciye gönderilen yanıt/durum sözleşmesi (`DuelPlayerDto`). |
| [DuelRoundDto.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/DuelRoundDto.java) | Kaynak | Düello işleminin istemciye gönderilen yanıt/durum sözleşmesi (`DuelRoundDto`). |
| [DuelSessionStateDto.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/DuelSessionStateDto.java) | Kaynak | Düello işleminin istemciye gönderilen yanıt/durum sözleşmesi (`DuelSessionStateDto`). |
| [GameStatusResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/GameStatusResponse.java) | Kaynak | Quiz işleminin istemciye gönderilen yanıt/durum sözleşmesi (`GameStatusResponse`). |
| [JoinConquestSessionResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/JoinConquestSessionResponse.java) | Kaynak | Dünya fethi işleminin istemciye gönderilen yanıt/durum sözleşmesi (`JoinConquestSessionResponse`). |
| [JoinDuelSessionResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/JoinDuelSessionResponse.java) | Kaynak | Düello işleminin istemciye gönderilen yanıt/durum sözleşmesi (`JoinDuelSessionResponse`). |
| [LeaderboardEntryResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/LeaderboardEntryResponse.java) | Kaynak | Sıralama işleminin istemciye gönderilen yanıt/durum sözleşmesi (`LeaderboardEntryResponse`). |
| [LeagueLeaderboardEntryResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/LeagueLeaderboardEntryResponse.java) | Kaynak | Sıralama işleminin istemciye gönderilen yanıt/durum sözleşmesi (`LeagueLeaderboardEntryResponse`). |
| [LeagueLeaderboardResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/LeagueLeaderboardResponse.java) | Kaynak | Sıralama işleminin istemciye gönderilen yanıt/durum sözleşmesi (`LeagueLeaderboardResponse`). |
| [RecentSessionResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/RecentSessionResponse.java) | Kaynak | RecentSessionResponse işleminin istemciye gönderilen yanıt/durum sözleşmesi (`RecentSessionResponse`). |
| [UserAvatarImageResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/UserAvatarImageResponse.java) | Kaynak | Kullanıcı/profil işleminin istemciye gönderilen yanıt/durum sözleşmesi (`UserAvatarImageResponse`). |
| [UserProfileResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/dto/response/UserProfileResponse.java) | Kaynak | Profil işleminin istemciye gönderilen yanıt/durum sözleşmesi (`UserProfileResponse`). |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/`

Veri modelleri ve durum seçenekleri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ConquestGameSession.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/ConquestGameSession.java) | Kaynak | Dünya fethi alan/oturum veri modeli (`ConquestGameSession`). |
| [ConquestGameStatus.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/ConquestGameStatus.java) | Kaynak | Dünya fethi durum/değer seçenekleri (enum). |
| [ConquestPlayer.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/ConquestPlayer.java) | Kaynak | Dünya fethi alan/oturum veri modeli (`ConquestPlayer`). |
| [ConquestPlayerType.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/ConquestPlayerType.java) | Kaynak | Dünya fethi durum/değer seçenekleri (enum). |
| [ConquestRound.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/ConquestRound.java) | Kaynak | Dünya fethi alan/oturum veri modeli (`ConquestRound`). |
| [DuelGameSession.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/DuelGameSession.java) | Kaynak | Düello alan/oturum veri modeli (`DuelGameSession`). |
| [DuelGameStatus.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/DuelGameStatus.java) | Kaynak | Düello durum/değer seçenekleri (enum). |
| [DuelPlayer.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/DuelPlayer.java) | Kaynak | Düello alan/oturum veri modeli (`DuelPlayer`). |
| [DuelRound.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/DuelRound.java) | Kaynak | Düello alan/oturum veri modeli (`DuelRound`). |
| [GameSession.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/GameSession.java) | Kaynak | `game_session` tablosunun JPA alan/ilişki modeli. |
| [PlayableCountryMeta.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/PlayableCountryMeta.java) | Kaynak | Ülke/harita alan/oturum veri modeli (`PlayableCountryMeta`). |
| [Question.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/Question.java) | Kaynak | `question` tablosunun JPA alan/ilişki modeli. |
| [User.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/User.java) | Kaynak | `users` tablosunun JPA alan/ilişki modeli. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/mapper/`

İç modelden istemci durumuna dönüşüm.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ConquestSessionStateMapper.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/mapper/ConquestSessionStateMapper.java) | Kaynak | Dünya fethi iç oturumunu istemci DTO durumuna dönüştürme sözleşmesi. |
| [DuelSessionStateMapper.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/mapper/DuelSessionStateMapper.java) | Kaynak | Düello iç oturumunu istemci DTO durumuna dönüştürme sözleşmesi. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/mapper/impl/`

İç modelden istemci durumuna dönüşüm.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ConquestSessionStateMapperImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/mapper/impl/ConquestSessionStateMapperImpl.java) | Kaynak | Dünya fethi iç oturumunu istemci DTO durumuna dönüştürme uygulaması. |
| [DuelSessionStateMapperImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/mapper/impl/DuelSessionStateMapperImpl.java) | Kaynak | Düello iç oturumunu istemci DTO durumuna dönüştürme uygulaması. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/`

Veritabanı/bellek veri erişimi.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ConquestPlayableCountryRepository.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/ConquestPlayableCountryRepository.java) | Kaynak | Dünya fethi oynanabilir ülke erişimi katmanı (`ConquestPlayableCountryRepository`). İşlemler: `findPlayableCountries`, `getMetaOrDefault`, `resolvePlayableIsoCodes`. |
| [ConquestQuickMatchQueue.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/ConquestQuickMatchQueue.java) | Kaynak | Dünya fethi hızlı eşleşme kuyruğu katmanı (`ConquestQuickMatchQueue`). İşlemler: `withLock`, `getWaitingSessionId`, `putWaitingSessionId`, `removeWaitingSessionId`. |
| [ConquestSessionStore.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/ConquestSessionStore.java) | Kaynak | Dünya fethi oda saklama/yükleme katmanı (`ConquestSessionStore`). İşlemler: `requireById`, `requireByRoomCode`, `save`, `remove`. |
| [DbConquestPlayableCountryRepository.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/DbConquestPlayableCountryRepository.java) | Kaynak | Dünya fethi oynanabilir ülke erişimi katmanı (`DbConquestPlayableCountryRepository`). JDBC/DB uygulaması. İşlemler: `findPlayableCountries`, `getMetaOrDefault`, `ensureCache`, `loadCache`. |
| [DuelQuickMatchQueue.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/DuelQuickMatchQueue.java) | Kaynak | Düello hızlı eşleşme kuyruğu katmanı (`DuelQuickMatchQueue`). İşlemler: `withLock`, `getWaitingSessionId`, `putWaitingSessionId`, `removeWaitingSessionId`. |
| [DuelSessionStore.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/DuelSessionStore.java) | Kaynak | Düello oda saklama/yükleme katmanı (`DuelSessionStore`). İşlemler: `requireById`, `requireByRoomCode`, `save`, `remove`. |
| [FallbackConquestPlayableCountryRepository.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/FallbackConquestPlayableCountryRepository.java) | Kaynak | Dünya fethi oynanabilir ülke erişimi katmanı (`FallbackConquestPlayableCountryRepository`). Alternatif kaynak uygulaması. İşlemler: `findPlayableCountries`, `getMetaOrDefault`, `normalizeUpper`, `safeTrim`. |
| [GameSessionRepository.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/GameSessionRepository.java) | Kaynak | Quiz veri erişimi katmanı (`GameSessionRepository`). İşlemler: `findTop10DailyScores`, `findTop10DailyScoresWithProfile`, `findTop10ByCategoryAndMode`, `findTop10ByCategoryAndModeWithProfile`. |
| [InMemoryConquestQuickMatchQueue.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/InMemoryConquestQuickMatchQueue.java) | Kaynak | Dünya fethi hızlı eşleşme kuyruğu katmanı (`InMemoryConquestQuickMatchQueue`). Bellek içi uygulama. İşlemler: `withLock`, `getWaitingSessionId`, `putWaitingSessionId`, `removeWaitingSessionId`. |
| [InMemoryConquestSessionStore.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/InMemoryConquestSessionStore.java) | Kaynak | Dünya fethi oda saklama/yükleme katmanı (`InMemoryConquestSessionStore`). Bellek içi uygulama. İşlemler: `requireById`, `requireByRoomCode`, `save`, `remove`. |
| [InMemoryDuelQuickMatchQueue.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/InMemoryDuelQuickMatchQueue.java) | Kaynak | Düello hızlı eşleşme kuyruğu katmanı (`InMemoryDuelQuickMatchQueue`). Bellek içi uygulama. İşlemler: `withLock`, `getWaitingSessionId`, `putWaitingSessionId`, `removeWaitingSessionId`. |
| [InMemoryDuelSessionStore.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/InMemoryDuelSessionStore.java) | Kaynak | Düello oda saklama/yükleme katmanı (`InMemoryDuelSessionStore`). Bellek içi uygulama. İşlemler: `requireById`, `requireByRoomCode`, `save`, `remove`. |
| [JdbcConquestSessionStore.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/JdbcConquestSessionStore.java) | Kaynak | Dünya fethi oda saklama/yükleme katmanı (`JdbcConquestSessionStore`). JDBC/DB uygulaması. İşlemler: `requireById`, `requireByRoomCode`, `save`, `restore`. |
| [JdbcDuelSessionStore.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/JdbcDuelSessionStore.java) | Kaynak | Düello oda saklama/yükleme katmanı (`JdbcDuelSessionStore`). JDBC/DB uygulaması. İşlemler: `requireById`, `requireByRoomCode`, `save`, `restore`. |
| [QuestionRepository.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/QuestionRepository.java) | Kaynak | QuestionRepository veri erişimi katmanı (`QuestionRepository`). İşlemler: `findRandomQuestion`, `findRandomWrongAnswers`, `findRandomWrongCountries`, `findByContinent`. |
| [UserRepository.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/UserRepository.java) | Kaynak | Kullanıcı/profil veri erişimi katmanı (`UserRepository`). İşlemler: `findByUsername`, `findByUsernameForUpdate`, `findActiveTokenIdByUsername`, `findByEmail`. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/`

Veritabanı/bellek veri erişimi.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ConquestSessionPersistence.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/ConquestSessionPersistence.java) | Kaynak | Dünya fethi oda kalıcılığı katmanı (`ConquestSessionPersistence`). JDBC/DB uygulaması. İşlemler: `snapshot`, `save`, `load`, `idByRoom`. |
| [DuelSessionPersistence.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/DuelSessionPersistence.java) | Kaynak | Düello oda kalıcılığı katmanı (`DuelSessionPersistence`). JDBC/DB uygulaması. İşlemler: `snapshot`, `save`, `saveRound`, `load`. |
| [MultiplayerJdbcSupport.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/MultiplayerJdbcSupport.java) | Kaynak | Çok oyunculu oyun veri erişimi katmanı (`MultiplayerJdbcSupport`). JDBC/DB uygulaması. İşlemler: `MultiplayerJdbcSupport`, `metadata`, `decode`, `save`. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/`

Kimlik, yetki ve oturum sınırları.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [CodeGenerator.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/CodeGenerator.java) | Kaynak | Doğrulama/sıfırlama kodu üretimi. İşlemler: `generateVerificationCode`. |
| [JwtAuthenticationFilter.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/JwtAuthenticationFilter.java) | Kaynak | HTTP JWT ve etkin oturum filtresi. İşlemler: `doFilterInternal`. |
| [JwtUtil.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/JwtUtil.java) | Kaynak | JWT üretme, çözümleme ve doğrulama yardımcıları. İşlemler: `getSigningKey`, `extractUsername`, `extractTokenId`, `extractClaim`. |
| [LegacyClientSupport.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/LegacyClientSupport.java) | Kaynak | Eski istemci ayrımı için uyumluluk kuralları. İşlemler: `isActive`. |
| [RateLimitingFilter.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/RateLimitingFilter.java) | Kaynak | HTTP istek sıklığı sınırları. İşlemler: `doFilterInternal`, `resolveRule`, `resolveIdentityKey`, `tryCleanup`. |
| [RoomAccessService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/RoomAccessService.java) | Kaynak | JWT kullanıcı–oyuncu–oda ve oda izinlerini doğrulama. İşlemler: `require`, `requirePlayer`, `access`, `requirePermission`. |
| [RoomPermission.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/RoomPermission.java) | Kaynak | Oda kapsamında izin verilen işlemler. |
| [RoomRole.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/RoomRole.java) | Kaynak | HOST/PARTICIPANT rol–izin matrisi. İşlemler: `permissions`. |
| [SecurityConfig.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/SecurityConfig.java) | Kaynak | HTTP erişimi ve güvenlik filtre zinciri. İşlemler: `securityFilterChain`. |
| [StompSessionAuthInterceptor.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/StompSessionAuthInterceptor.java) | Kaynak | STOMP bağlantı/abonelik/mesaj kimliği ve oda üyeliği kontrolü. İşlemler: `preSend`, `authorizeRoomAccess`, `requireRoomPlayer`. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/`

Oyun/kimlik/profil iş kuralları.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AnswerScoreCalculator.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/AnswerScoreCalculator.java) | Kaynak | AnswerScoreCalculator cevap değerlendirme sözleşmesi (`AnswerScoreCalculator`). İşlemler: `calculateEarnedScore`. |
| [AuthService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/AuthService.java) | Kaynak | Kimlik/oturum iş kuralları sözleşmesi (`AuthService`). İşlemler: `register`, `login`, `logout`, `verifyEmail`. |
| [ConquestGameService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/ConquestGameService.java) | Kaynak | Dünya fethi iş kuralları sözleşmesi (`ConquestGameService`). İşlemler: `createSession`, `quickMatch`, `joinSession`, `startGame`. |
| [ConquestRoomCodeGenerator.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/ConquestRoomCodeGenerator.java) | Kaynak | Dünya fethi oda kodu sözleşmesi (`ConquestRoomCodeGenerator`). İşlemler: `generate`, `fallback`. |
| [ConquestRoundService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/ConquestRoundService.java) | Kaynak | Dünya fethi tur yönetimi sözleşmesi (`ConquestRoundService`). İşlemler: `areAllPlayersOutOfLives`, `pickNextTargetCountry`, `finishRound`. |
| [DictionaryQueryService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/DictionaryQueryService.java) | Kaynak | Sözlük veri okuma sözleşmesi (`DictionaryQueryService`). İşlemler: `getDictionary`. |
| [DuelGameService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/DuelGameService.java) | Kaynak | Düello iş kuralları sözleşmesi (`DuelGameService`). İşlemler: `createSession`, `quickMatch`, `joinSession`, `submitAnswer`. |
| [EmailService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/EmailService.java) | Kaynak | EmailService iş kuralları sözleşmesi (`EmailService`). İşlemler: `sendVerificationCode`, `sendPasswordResetEmail`. |
| [GameService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/GameService.java) | Kaynak | Quiz iş kuralları sözleşmesi (`GameService`). İşlemler: `startGame`, `submitAnswer`, `getDictionary`, `resumeGame`. |
| [LeaderboardService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/LeaderboardService.java) | Kaynak | Sıralama iş kuralları sözleşmesi (`LeaderboardService`). İşlemler: `getCategoryLeaderboard`, `getLeagueLeaderboard`. |
| [LeagueService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/LeagueService.java) | Kaynak | Lig/kupa iş kuralları sözleşmesi (`LeagueService`). İşlemler: `currentSeasonId`, `ensureSeason`, `ensureAllSeasons`, `tierOf`. |
| [UserCodeService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/UserCodeService.java) | Kaynak | Kullanıcı/profil iş kuralları sözleşmesi (`UserCodeService`). İşlemler: `issueVerificationCode`, `issueResetCode`, `validateVerificationCode`, `validateResetCode`. |
| [UserProfileQueryService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/UserProfileQueryService.java) | Kaynak | Profil veri okuma sözleşmesi (`UserProfileQueryService`). İşlemler: `getMyCategoryScores`, `getRecentSessions`, `getUserMistakes`, `removeMistake`. |
| [UserService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/UserService.java) | Kaynak | Kullanıcı/profil iş kuralları sözleşmesi (`UserService`). İşlemler: `getUserProfile`, `updateLeaderboardNameVisibility`, `updateLeaderboardAvatarVisibility`, `updateAvatar`. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/`

Oyun/kimlik/profil iş kuralları.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AuthServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/AuthServiceImpl.java) | Kaynak | Kimlik/oturum iş kuralları uygulaması (`AuthServiceImpl`). İşlemler: `register`, `login`, `logout`, `verifyEmail`. |
| [ConquestAnswerService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestAnswerService.java) | Kaynak | Dünya fethi cevap değerlendirme uygulaması (`ConquestAnswerService`). İşlemler: `submitAnswer`, `toStateDto`, `safeTrim`, `lockSkippedRound`. |
| [ConquestGameServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestGameServiceImpl.java) | Kaynak | Dünya fethi iş kuralları uygulaması (`ConquestGameServiceImpl`). İşlemler: `createSession`, `quickMatch`, `joinSession`, `startGame`. |
| [ConquestJoinService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestJoinService.java) | Kaynak | Dünya fethi odaya katılma uygulaması (`ConquestJoinService`). İşlemler: `joinSession`, `safeTrim`. |
| [ConquestLeagueAwarder.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestLeagueAwarder.java) | Kaynak | Dünya fethi lig/kupa sonucu uygulama uygulaması (`ConquestLeagueAwarder`). İşlemler: `MatchResult`, `tryMarkFinishedGame`, `tryMarkLeave`, `safeTrim`. |
| [ConquestPauseService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPauseService.java) | Kaynak | Dünya fethi duraklatma/devam uygulaması (`ConquestPauseService`). İşlemler: `pauseGame`, `resumeGame`, `session`, `playerId`. |
| [ConquestPlayerColors.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPlayerColors.java) | Kaynak | Dünya fethi oyuncu renkleri uygulaması (`ConquestPlayerColors`). İşlemler: `ConquestPlayerColors`, `randomFirst`, `opponentOf`, `isPaletteColor`. |
| [ConquestPlayerPresenceService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPlayerPresenceService.java) | Kaynak | Dünya fethi hazır/ayrılma/bağlantı durumu uygulaması (`ConquestPlayerPresenceService`). İşlemler: `setReady`, `leaveSession`, `handleDisconnect`, `toStateDto`. |
| [ConquestQuickMatchService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestQuickMatchService.java) | Kaynak | Dünya fethi hızlı eşleşme uygulaması (`ConquestQuickMatchService`). İşlemler: `quickMatch`, `quickMatchWithinLock`, `getWaitingSessionIfValid`, `pairIntoWaitingSession`. |
| [ConquestRoomCodeAllocator.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestRoomCodeAllocator.java) | Kaynak | Dünya fethi oda kodu uygulaması (`ConquestRoomCodeAllocator`). İşlemler: `allocateUniqueRoomCode`. |
| [ConquestRoundScheduler.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestRoundScheduler.java) | Kaynak | Dünya fethi tur zamanlaması uygulaması (`ConquestRoundScheduler`). İşlemler: `reschedule`, `clear`, `cancelAdvance`, `scheduleAdvance`. |
| [ConquestRoundServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestRoundServiceImpl.java) | Kaynak | Dünya fethi tur yönetimi uygulaması (`ConquestRoundServiceImpl`). İşlemler: `areAllPlayersOutOfLives`, `pickNextTargetCountry`, `finishRound`. |
| [ConquestSessionCreationService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestSessionCreationService.java) | Kaynak | Dünya fethi oda oluşturma uygulaması (`ConquestSessionCreationService`). İşlemler: `createSession`, `safeTrim`, `normalizeContinentFilter`. |
| [ConquestSessionQueryService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestSessionQueryService.java) | Kaynak | Dünya fethi veri okuma uygulaması (`ConquestSessionQueryService`). İşlemler: `getSessionState`, `findSessionById`, `findSessionByRoomCode`. |
| [ConquestStartGameService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestStartGameService.java) | Kaynak | Dünya fethi maç başlatma uygulaması (`ConquestStartGameService`). İşlemler: `startGame`, `toStateDto`, `safeTrim`. |
| [DailyChallengeService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DailyChallengeService.java) | Kaynak | DailyChallengeService iş kuralları uygulaması (`DailyChallengeService`). İşlemler: `isDailyCategory`, `validateAndConsumeDailyAttempt`, `getTodayQuestions`. |
| [DictionaryQueryServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DictionaryQueryServiceImpl.java) | Kaynak | Sözlük veri okuma uygulaması (`DictionaryQueryServiceImpl`). İşlemler: `getDictionary`, `isCacheValid`. |
| [DuelAnswerService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelAnswerService.java) | Kaynak | Düello cevap değerlendirme uygulaması (`DuelAnswerService`). İşlemler: `submitAnswer`, `recordAnswer`, `expireRoundIfNeeded`, `lockIfRoundEnded`. |
| [DuelBotAnswerGenerator.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelBotAnswerGenerator.java) | Kaynak | Düello cevap değerlendirme uygulaması (`DuelBotAnswerGenerator`). İşlemler: `BotAnswer`, `BotProfile`, `generate`, `profileOf`. |
| [DuelGameServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelGameServiceImpl.java) | Kaynak | Düello iş kuralları uygulaması (`DuelGameServiceImpl`). İşlemler: `createSession`, `quickMatch`, `joinSession`, `submitAnswer`. |
| [DuelJoinService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelJoinService.java) | Kaynak | Düello odaya katılma uygulaması (`DuelJoinService`). İşlemler: `joinSession`, `safeTrim`. |
| [DuelLeagueAwarder.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelLeagueAwarder.java) | Kaynak | Lig/kupa lig/kupa sonucu uygulama uygulaması (`DuelLeagueAwarder`). İşlemler: `MatchResult`, `tryMarkFinished`, `tryMarkLeave`, `safeTrim`. |
| [DuelPlayerPresenceService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelPlayerPresenceService.java) | Kaynak | Düello hazır/ayrılma/bağlantı durumu uygulaması (`DuelPlayerPresenceService`). İşlemler: `leaveSession`, `handleDisconnect`, `toState`, `safeTrim`. |
| [DuelQuickMatchService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelQuickMatchService.java) | Kaynak | Düello hızlı eşleşme uygulaması (`DuelQuickMatchService`). İşlemler: `quickMatch`, `quickMatchWithinLock`, `getWaitingSessionIfValid`, `pairIntoWaitingSession`. |
| [DuelRoomCodeAllocator.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelRoomCodeAllocator.java) | Kaynak | Düello oda kodu uygulaması (`DuelRoomCodeAllocator`). İşlemler: `allocateUniqueRoomCode`. |
| [DuelRoundScheduler.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelRoundScheduler.java) | Kaynak | Düello tur zamanlaması uygulaması (`DuelRoundScheduler`). İşlemler: `reschedule`, `clear`, `scheduleAdvance`, `onAdvance`. |
| [DuelRoundSchedulerSupport.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelRoundSchedulerSupport.java) | Kaynak | Düello tur zamanlaması uygulaması (`DuelRoundSchedulerSupport`). İşlemler: `DuelRoundSchedulerSupport`, `cancel`, `markMissingAnswers`, `recordAnswer`. |
| [DuelRoundService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelRoundService.java) | Kaynak | Düello tur yönetimi uygulaması (`DuelRoundService`). İşlemler: `startFirstRound`, `startNextRound`, `isRoundExpired`, `pickQuestion`. |
| [DuelSessionCreationService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelSessionCreationService.java) | Kaynak | Düello oda oluşturma uygulaması (`DuelSessionCreationService`). İşlemler: `createSession`, `resolveMaxRounds`, `normalizeCategory`, `normalizeMode`. |
| [DuelSessionQueryService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelSessionQueryService.java) | Kaynak | Düello veri okuma uygulaması (`DuelSessionQueryService`). İşlemler: `getSessionState`, `findSessionById`, `findSessionByRoomCode`. |
| [DuelVsBotSessionService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelVsBotSessionService.java) | Kaynak | Düello iş kuralları uygulaması (`DuelVsBotSessionService`). İşlemler: `createVsBotSession`. |
| [EmailServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/EmailServiceImpl.java) | Kaynak | Doğrulama ve parola sıfırlama postalarının gönderimi. İşlemler: `sendVerificationCode`, `sendPasswordResetEmail`, `sendEmailTemplate`, `buildHtmlTemplate`. |
| [GameAnswerService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameAnswerService.java) | Kaynak | Quiz cevap değerlendirme uygulaması (`GameAnswerService`). İşlemler: `submitAnswer`, `applyCorrectAnswer`, `applyWrongAnswer`, `isGameFinished`. |
| [GameQuestionService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameQuestionService.java) | Kaynak | Quiz iş kuralları uygulaması (`GameQuestionService`). İşlemler: `buildResumeResponse`, `generateNextQuestion`. |
| [GameServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameServiceImpl.java) | Kaynak | Quiz iş kuralları uygulaması (`GameServiceImpl`). İşlemler: `startGame`, `resumeGame`, `submitAnswer`, `getDictionary`. |
| [GameSessionCleanupService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameSessionCleanupService.java) | Kaynak | Yarım kalan quiz oturumlarını kapatma. İşlemler: `abandonUnfinishedSessions`. |
| [GameSessionFinalizer.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameSessionFinalizer.java) | Kaynak | Biten quiz sonucunu uygulama. İşlemler: `finalizeFinishedSession`, `updateUserStatistics`. |
| [GameStatusResponseBuilder.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameStatusResponseBuilder.java) | Kaynak | Quiz iş kuralları uygulaması (`GameStatusResponseBuilder`). İşlemler: `build`, `enrichTotalsAndGhost`. |
| [GoogleAuthService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GoogleAuthService.java) | Kaynak | Google kimliğini uygulama hesabı/oturumuyla eşleme. İşlemler: `login`, `nextUsername`. |
| [GoogleTokenVerifier.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GoogleTokenVerifier.java) | Kaynak | Google kimlik tokenı ve kimlik alanlarını doğrulama. İşlemler: `verify`, `GoogleIdentity`. |
| [GuestAccountCleanupService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GuestAccountCleanupService.java) | Kaynak | Eski misafir kayıtlarının temizliği; yeni misafir girişi sağlamaz. İşlemler: `deleteExpiredGuests`. |
| [LeaderboardServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/LeaderboardServiceImpl.java) | Kaynak | Sıralama iş kuralları uygulaması (`LeaderboardServiceImpl`). İşlemler: `getCategoryLeaderboard`, `getLeagueLeaderboard`, `toLeagueEntries`, `toLeagueEntry`. |
| [LeagueServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/LeagueServiceImpl.java) | Kaynak | Lig/kupa iş kuralları uygulaması (`LeagueServiceImpl`). İşlemler: `currentSeasonId`, `ensureSeason`, `ensureAllSeasons`, `tierOf`. |
| [MultiplayerHistoryService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/MultiplayerHistoryService.java) | Kaynak | Kullanıcının çok oyunculu geçmiş sorguları. İşlemler: `list`, `MatchSummary`. |
| [MultiplayerRecoveryService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/MultiplayerRecoveryService.java) | Kaynak | Kalıcı çok oyunculu maçları kurtarma. İşlemler: `recover`. |
| [PublicPlayerIdentity.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/PublicPlayerIdentity.java) | Kaynak | Sıralama/geçmişte gösterilecek oyuncu kimliğinin gizlilik kuralları. İşlemler: `PublicPlayerIdentity`, `isProtected`, `name`, `avatarId`. |
| [RandomConquestRoomCodeGenerator.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/RandomConquestRoomCodeGenerator.java) | Kaynak | Dünya fethi oda kodu uygulaması (`RandomConquestRoomCodeGenerator`). İşlemler: `generate`. |
| [SocialAccessService.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/SocialAccessService.java) | Kaynak | SocialAccessService iş kuralları uygulaması (`SocialAccessService`). İşlemler: `requireAllowed`. |
| [TimeBasedAnswerScoreCalculator.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/TimeBasedAnswerScoreCalculator.java) | Kaynak | TimeBasedAnswerScoreCalculator cevap değerlendirme uygulaması (`TimeBasedAnswerScoreCalculator`). İşlemler: `calculateEarnedScore`. |
| [UserCodeServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserCodeServiceImpl.java) | Kaynak | E-posta/parola kodu, süre, hata sayısı ve temizleme. İşlemler: `issueVerificationCode`, `issueResetCode`, `validateVerificationCode`, `validateResetCode`. |
| [UserProfileQueryServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserProfileQueryServiceImpl.java) | Kaynak | Profil veri okuma uygulaması (`UserProfileQueryServiceImpl`). İşlemler: `getMyCategoryScores`, `getRecentSessions`, `getUserMistakes`, `removeMistake`. |
| [UserServiceImpl.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserServiceImpl.java) | Kaynak | Kullanıcı/profil iş kuralları uygulaması (`UserServiceImpl`). İşlemler: `getUserProfile`, `updateLeaderboardNameVisibility`, `updateLeaderboardAvatarVisibility`, `updateAvatar`. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/util/exception/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ApiErrorResponse.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/util/exception/ApiErrorResponse.java) | Kaynak | Ortak API hata gövdesi. İşlemler: `ApiErrorResponse`, `of`. |
| [AppException.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/util/exception/AppException.java) | Kaynak | HTTP durumu ve uygulama hata kodunu taşıyan istisna. İşlemler: `AppException`, `getStatus`, `getCode`, `getDetails`. |
| [GlobalExceptionHandler.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/util/exception/GlobalExceptionHandler.java) | Kaynak | İstisnaları ortak HTTP hata gövdesine dönüştürme. İşlemler: `handleAppException`, `handleMethodArgumentNotValid`, `handleConstraintViolation`, `handleHttpMessageNotReadable`. |

### `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/util/league/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [LeagueSeason.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/util/league/LeagueSeason.java) | Kaynak | Lig/kupa iş kuralları uygulaması (`LeagueSeason`). İşlemler: `LeagueSeason`, `currentSeasonId`, `monthsBetween`, `daysRemainingInCurrentSeason`. |
| [LeagueTier.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/util/league/LeagueTier.java) | Kaynak | Lig/kupa iş kuralları uygulaması (`LeagueTier`). İşlemler: `minTrophies`, `displayName`, `next`, `fromTrophies`. |
| [TrophyDeltaCalculator.java](../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/util/league/TrophyDeltaCalculator.java) | Kaynak | TrophyDeltaCalculator iş kuralları uygulaması (`TrophyDeltaCalculator`). İşlemler: `TrophyDelta`, `calculate`, `winFactor`, `clamp`. |

### `DunyaUlkeleri/src/main/resources/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [application.properties](../DunyaUlkeleri/src/main/resources/application.properties) | Yapılandırma | Spring, DB, JWT, posta, lig ve oyun ayarlarının ortam değişkenleriyle bağlantısı. |

### `DunyaUlkeleri/src/main/resources/db/migration/common/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [V1__users_bootstrap.sql](../DunyaUlkeleri/src/main/resources/db/migration/common/V1__users_bootstrap.sql) | Yapılandırma | Kullanıcı/soru şeması bootstrap migration. |
| [V3__multiplayer_sessions.sql](../DunyaUlkeleri/src/main/resources/db/migration/common/V3__multiplayer_sessions.sql) | Yapılandırma | Düello/fetih oturum/oyuncu/tur/cevap/sahiplik tabloları migration. |
| [V4__independent_password_reset_lifecycle.sql](../DunyaUlkeleri/src/main/resources/db/migration/common/V4__independent_password_reset_lifecycle.sql) | Yapılandırma | Veritabanı migration kaynağı. |

### `DunyaUlkeleri/src/main/resources/db/migration/postgresql/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [V2__question_seed.sql](../DunyaUlkeleri/src/main/resources/db/migration/postgresql/V2__question_seed.sql) | Yapılandırma | PostgreSQL ülke/başkent seed migration. |

### `DunyaUlkeleri/src/main/resources/iso/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [dictionary_tr.json](../DunyaUlkeleri/src/main/resources/iso/dictionary_tr.json) | Yapılandırma | Türkçe ülke/başkent sözlük verisi. |
| [i18n_iso_countries_codes.json](../DunyaUlkeleri/src/main/resources/iso/i18n_iso_countries_codes.json) | Yapılandırma | Ülke adları/ISO kodu eşleme verisi. |
| [i18n_iso_countries_tr.json](../DunyaUlkeleri/src/main/resources/iso/i18n_iso_countries_tr.json) | Yapılandırma | Ülke adları/ISO kodu eşleme verisi. |

### `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [DeploymentGateFailureTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/DeploymentGateFailureTest.java) | Test | `DeploymentGateFailureTest`: backend JUnit davranış kontrolleri. İşlemler: `injectedTestFailureMustStopTheReleasePipeline`. |
| [DunyaUlkeleriApplicationTests.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/DunyaUlkeleriApplicationTests.java) | Test | `DunyaUlkeleriApplicationTests`: backend JUnit davranış kontrolleri. |
| [SchemaBootstrapIntegrationTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/SchemaBootstrapIntegrationTest.java) | Test | `SchemaBootstrapIntegrationTest`: backend JUnit davranış kontrolleri. İşlemler: `bootstrapKeepsSixApplicationTablesWithoutRoleInfrastructure`. |

### `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/controller/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AuthControllerGuestEndpointTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/controller/AuthControllerGuestEndpointTest.java) | Test | `AuthControllerGuestEndpointTest`: backend JUnit davranış kontrolleri. İşlemler: `guestAccountCannotBeCreated`. |

### `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AccountWebE2ETest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AccountWebE2ETest.java) | Test | Kayıt/doğrulama/parola/profil/silme web kabulü. |
| [AiAgentE2ETest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AiAgentE2ETest.java) | Test | Gerçek yerel LLM ile sağlıklı/hatalı backend kabulü. |
| [ExplorerWebE2ETest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/ExplorerWebE2ETest.java) | Test | Dar ekran, harita, yerel fetih, günlük/sonsuz ve avatar web kabulü. |
| [GeographyWebE2ETest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java) | Test | Sözlük, ülke, quiz, oturum ve güvenli DOM web kabulü. |
| [MultiplayerWebE2ETest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/MultiplayerWebE2ETest.java) | Test | İki tarayıcıda düello/fetih, roller, hazır, duraklatma ve kurtarma kabulü. |
| [StudyWebE2ETest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/StudyWebE2ETest.java) | Test | Hata defteri, sıralama, arama ve dar ekran web kabulü. |
| [WebBrowserTestSupport.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/WebBrowserTestSupport.java) | Test | Selenium, izole PostgreSQL, fixture hesabı ve kanıt toplama ortak altyapısı. |

### `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/entity/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [GameSessionTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/entity/GameSessionTest.java) | Test | `GameSessionTest`: backend JUnit davranış kontrolleri. İşlemler: `defaultsToThreeLivesWithoutOverwritingConfiguredLives`. |

### `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/repository/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [MultiplayerPersistenceTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/repository/MultiplayerPersistenceTest.java) | Test | `MultiplayerPersistenceTest`: backend JUnit davranış kontrolleri. İşlemler: `setup`, `cleanup`, `duelReloadsPlayersPastRoundsOptionsAndAnswersWithDisconnectedPlayers`, `staleDuelWriteIsRejectedWithoutOverwritingScores`. |

### `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [JwtAuthenticationFilterTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/JwtAuthenticationFilterTest.java) | Test | `JwtAuthenticationFilterTest`: backend JUnit davranış kontrolleri. İşlemler: `clearSecurityContext`, `replacedSessionCannotAccessApi`, `currentSessionCanAccessApi`, `legacyTokenWorksOnlyUntilAccountLogsInAgain`. |
| [JwtUtilTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/JwtUtilTest.java) | Test | `JwtUtilTest`: backend JUnit davranış kontrolleri. İşlemler: `tokenContainsSessionIdentifier`. |
| [MultiplayerApplicationIntegrationTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/MultiplayerApplicationIntegrationTest.java) | Test | `MultiplayerApplicationIntegrationTest`: backend JUnit davranış kontrolleri. İşlemler: `optionalPostgres`, `fifteenApplicationTablesAndRestRoomOwnershipAreEnforced`, `token`, `logoutRevokesTheJwtOnTheServer`. |
| [RateLimitingFilterTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/RateLimitingFilterTest.java) | Test | `RateLimitingFilterTest`: backend JUnit davranış kontrolleri. İşlemler: `limitsLoginAttemptsPerIpWithoutBlockingOtherIps`, `limitsRegistrationPerIp`, `forwardedClientIpsHaveSeparateLimitsBehindProxy`, `request`. |
| [RoomRoleTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/RoomRoleTest.java) | Test | `RoomRoleTest`: backend JUnit davranış kontrolleri. İşlemler: `hostHasEveryRoomPermission`, `participantCanPlayButCannotControlOtherPlayersGame`, `callerCannotGrantItselfExtraPermissions`. |
| [StompSessionAuthInterceptorTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/StompSessionAuthInterceptorTest.java) | Test | `StompSessionAuthInterceptorTest`: backend JUnit davranış kontrolleri. İşlemler: `authenticatedClientCannotSubscribeToAllRoomsOrForgeBrokerBroadcasts`, `newLoginInvalidatesExistingWebSocketMessages`, `unauthenticatedConnectAndLegacySessionMessagesAreRejected`, `oldClientWithoutAuthorizationIsRejectedAfterGracePeriod`. |
| [WebResourceSecurityTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/WebResourceSecurityTest.java) | Test | `WebResourceSecurityTest`: backend JUnit davranış kontrolleri. İşlemler: `webEntryRedirectsToThePublicClient`, `webResourcesAreAvailableBeforeLogin`, `publicClientDoesNotOpenProtectedApis`. |

### `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AuthCodeAttemptPersistenceTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/AuthCodeAttemptPersistenceTest.java) | Test | `AuthCodeAttemptPersistenceTest`: backend JUnit davranış kontrolleri. İşlemler: `verificationFailuresPersistAndEventuallyBlockFurtherGuesses`, `passwordResetFailuresPersist`, `createUser`, `reload`. |
| [AuthLifecycleIntegrationTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/AuthLifecycleIntegrationTest.java) | Test | `AuthLifecycleIntegrationTest`: backend JUnit davranış kontrolleri. İşlemler: `prepareIsolatedAccountAndMailTransport`, `removeOnlyTheFixtureAccount`, `registerVerifyResetAndLogoutEnforceTheCompleteSessionLifecycle`, `resendMailsThePersistedCodeAndVerifiedAccountsCannotResend`. |
| [ConquestColorAssignmentTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/ConquestColorAssignmentTest.java) | Test | `ConquestColorAssignmentTest`: backend JUnit davranış kontrolleri. İşlemler: `roomCreationIgnoresClientColor`, `joiningPlayerReceivesContrastingColorEvenWhenRequestMatchesHost`, `quickMatchIgnoresClientColorConflict`. |
| [ConquestPauseServiceTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPauseServiceTest.java) | Test | `ConquestPauseServiceTest`: backend JUnit davranış kontrolleri. İşlemler: `gameCanPauseAgainAfterReturningFromLobby`. |
| [ConquestPlayerColorsTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPlayerColorsTest.java) | Test | `ConquestPlayerColorsTest`: backend JUnit davranış kontrolleri. İşlemler: `pairedPlayersReceiveDifferentPaletteColors`. |
| [FlagQuizIntegrationTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/FlagQuizIntegrationTest.java) | Test | `FlagQuizIntegrationTest`: backend JUnit davranış kontrolleri. İşlemler: `flagQuestionAndResumedQuestionAskForTheCountry`. |
| [GameSessionCleanupServiceTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/GameSessionCleanupServiceTest.java) | Test | `GameSessionCleanupServiceTest`: backend JUnit davranış kontrolleri. İşlemler: `startingNewGameDeletesAbandonedSessions`. |
| [GoogleAuthServiceTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/GoogleAuthServiceTest.java) | Test | `GoogleAuthServiceTest`: backend JUnit davranış kontrolleri. İşlemler: `verifiedGoogleEmailLinksExistingAccountWithoutLosingProgress`, `conflictingGoogleSubjectCannotTakeOverExistingAccount`, `invalidGoogleTokenCannotCreateAccount`, `newGoogleAccountGetsVerifiedAppSession`. |
| [GoogleTokenVerifierTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/GoogleTokenVerifierTest.java) | Test | `GoogleTokenVerifierTest`: backend JUnit davranış kontrolleri. İşlemler: `unconfiguredVerifierRejectsGoogleLogin`, `emptyTokenIsRejectedBeforeContactingGoogle`. |
| [GuestAccountCleanupIntegrationTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/GuestAccountCleanupIntegrationTest.java) | Test | `GuestAccountCleanupIntegrationTest`: backend JUnit davranış kontrolleri. İşlemler: `removesOnlyExpiredGuestsAndTheirSessions`, `createUser`. |
| [GuestAccountCleanupServiceTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/GuestAccountCleanupServiceTest.java) | Test | `GuestAccountCleanupServiceTest`: backend JUnit davranış kontrolleri. İşlemler: `deletesExpiredGuestsInBoundedBatches`. |
| [LeaderboardNameVisibilityTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/LeaderboardNameVisibilityTest.java) | Test | `LeaderboardNameVisibilityTest`: backend JUnit davranış kontrolleri. İşlemler: `verifiedPlayerCanOptInAndBackOut`, `photoCannotBePublishedWithoutNameConsent`, `guestCannotPublishAName`, `service`. |
| [MultiplayerRecoveryServiceTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/MultiplayerRecoveryServiceTest.java) | Test | `MultiplayerRecoveryServiceTest`: backend JUnit davranış kontrolleri. İşlemler: `restartRestoresOnlyRunningTimersAndWaitingMatchmakingRooms`. |
| [PublicAvatarVisibilityTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/PublicAvatarVisibilityTest.java) | Test | `PublicAvatarVisibilityTest`: backend JUnit davranış kontrolleri. İşlemler: `photoIsVisibleOnlyToItsOwner`, `anotherPlayersPhotoIsPrivate`, `verifiedPlayerCanPublishPhotoAfterBothPermissions`. |
| [PublicIdentityInLeaderboardTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/PublicIdentityInLeaderboardTest.java) | Test | `PublicIdentityInLeaderboardTest`: backend JUnit davranış kontrolleri. İşlemler: `categoryLeaderboardShowsViewerTheirOwnNameAndProtectsOtherPlayers`, `leagueLeaderboardMasksPlayerNameAndPhoto`, `user`. |
| [PublicIdentityInMatchTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/PublicIdentityInMatchTest.java) | Test | `PublicIdentityInMatchTest`: backend JUnit davranış kontrolleri. İşlemler: `duelHidesPlayerNamesInBroadcast`, `conquestHidesPlayerNamesInBroadcastState`, `users`. |
| [PublicPlayerIdentityTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/PublicPlayerIdentityTest.java) | Test | `PublicPlayerIdentityTest`: backend JUnit davranış kontrolleri. İşlemler: `playerIdentityUsesPositionBasedNameAndPresetAvatar`, `otherRegisteredPlayersAreAlsoPseudonymous`, `legacyAndGuestAccountsRemainProtected`, `optedInPlayerShowsUsernameWithoutPublishingPrivatePhoto`. |
| [SocialAccessServiceTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/SocialAccessServiceTest.java) | Test | `SocialAccessServiceTest`: backend JUnit davranış kontrolleri. İşlemler: `verifiedLegacyAccountCanUseRankedAndOnlineFeatures`, `guestAccountCannotUseOnlineFeatures`. |
| [UserAccountDeletionTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/UserAccountDeletionTest.java) | Test | `UserAccountDeletionTest`: backend JUnit davranış kontrolleri. İşlemler: `deletingAnAccountKeepsOtherAccountsAndTheirGameData`. |
| [UserCodeLifecycleTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/UserCodeLifecycleTest.java) | Test | `UserCodeLifecycleTest`: backend JUnit davranış kontrolleri. İşlemler: `issuingResetCodePreservesVerificationExpiryAndAttempts`, `clearingResetCodePreservesVerificationExpiryAndAttempts`, `verificationReissueCannotRefreshAnExpiredResetCode`, `verificationCleanupCannotUnlockABlockedResetCode`. |
| [UserCodeMigrationTest.java](../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/UserCodeMigrationTest.java) | Test | `UserCodeMigrationTest`: backend JUnit davranış kontrolleri. İşlemler: `freshSchemaSupportsIndependentResetState`, `upgradingKeepsTheAccountAndRequiresLegacyResetCodeReissue`, `database`. |

### `DunyaUlkeleri/src/test/python/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [requirements.txt](../DunyaUlkeleri/src/test/python/requirements.txt) | Test | Python CI/sağlık kontrollerinin pip bağımlılıkları. |

### `DunyaUlkeleri/src/test/python/ai/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [test_agent.py](../DunyaUlkeleri/src/test/python/ai/test_agent.py) | Test | LLM plan/runner sınırları ve hata yolu koruma testleri. |

### `DunyaUlkeleri/src/test/python/ci/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [test_deploy_health.py](../DunyaUlkeleri/src/test/python/ci/test_deploy_health.py) | Test | Dağıtım sağlık kontrolünün olumlu/hatalı yanıtları. |
| [test_workflow.py](../DunyaUlkeleri/src/test/python/ci/test_workflow.py) | Test | CI iş zinciri, rapor, web testi ve dağıtım kapısı sözleşmesi. |

### `DunyaUlkeleri/src/test/resources/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [application-test.properties](../DunyaUlkeleri/src/test/resources/application-test.properties) | Test | Java test profilinin H2 ve uygulama ayarları. |
| [ci-contract.json](../DunyaUlkeleri/src/test/resources/ci-contract.json) | Test | Test zinciri ve dağıtım kapısının makinece okunan beklentileri. |

### `DunyaUlkeleri/src/test/resources/fixtures/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [legacy-reset-code.sql](../DunyaUlkeleri/src/test/resources/fixtures/legacy-reset-code.sql) | Test | Veritabanı migration kaynağı. |

### `DunyaUlkeleri/src/test/web/`

Backend ve web test kaynakları/ortak girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [api.test.mjs](../DunyaUlkeleri/src/test/web/api.test.mjs) | Test | HTTP, bearer, hata ve oturum sınırı web testleri. |
| [game-rules.test.mjs](../DunyaUlkeleri/src/test/web/game-rules.test.mjs) | Test | Quiz sonuçları, yerel pratik/bot fetih ve ülke kataloğu testleri. |
| [legal-delete.test.cjs](../DunyaUlkeleri/src/test/web/legal-delete.test.cjs) | Test | Legal silme sayfasında başarı, yanlış giriş ve eksik onay testleri. |
| [quiz-session.test.mjs](../DunyaUlkeleri/src/test/web/quiz-session.test.mjs) | Test | Çıkış sonrası geç quiz yanıtının önceki oturumu geri getirmemesi testi. |

### `DunyaUlkeleri/tools/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [refresh_pdd.py](../DunyaUlkeleri/tools/refresh_pdd.py) | Kaynak | Mevcut 17 adımı koruyarak üretim girdilerini, LF parmak izlerini ve ZIP’i günceller. |
| [validate_pdd.py](../DunyaUlkeleri/tools/validate_pdd.py) | Kaynak | Prompt, kaynak, şema, varlık ve PDD girdi bütünlüğü; AI yeniden üretimi yapmaz. |
| [validate_traceability.py](../DunyaUlkeleri/tools/validate_traceability.py) | Kaynak | 17 gereksinimin prompt, kaynak ve kabul bağlantılarını doğrular; testleri çalıştırmaz. |

### `DunyaUlkeleri/tools/ai-test-agent/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [agent.py](../DunyaUlkeleri/tools/ai-test-agent/agent.py) | Kaynak | LLM planı alma, gerçek senaryoyu çalıştırma, analiz ve rapor orkestrasyonu. |
| [llm_client.py](../DunyaUlkeleri/tools/ai-test-agent/llm_client.py) | Kaynak | Yerel modele plan/analiz istekleri ve yanıt ayrıştırma. |
| [requirements.txt](../DunyaUlkeleri/tools/ai-test-agent/requirements.txt) | Yapılandırma | LLM ajanının senaryo üreteceği ürün gereksinimleri; pip dosyası değildir. |
| [runner.py](../DunyaUlkeleri/tools/ai-test-agent/runner.py) | Kaynak | İzin verilen API senaryolarını çalıştırma ve sonuç toplama. |
| [scenario_schema.py](../DunyaUlkeleri/tools/ai-test-agent/scenario_schema.py) | Kaynak | Plan biçimi, izin verilen eylem ve localhost sınırları. |

### `deploy/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.env.example](../deploy/.env.example) | Yapılandırma | Gerekli ortam değişkenlerinin paylaşılabilir şablonu; gerçek değerler buraya alınmaz. |
| [Caddyfile](../deploy/Caddyfile) | Yapılandırma | HTTPS/reverse proxy, uygulama yönlendirmesi ve legal sayfaların sunumu. |
| [compose.override.yaml](../deploy/compose.override.yaml) | Yapılandırma | Ana Compose tanımını tamamlayan çalışma ayarları. |
| [compose.yaml](../deploy/compose.yaml) | Yapılandırma | Sunucu servisleri, ağ, volume, ortam ve sağlık ayarları. |
| [known_hosts](../deploy/known_hosts) | Yapılandırma | SSH sunucusunun kayıtlı açık anahtarı; özel anahtar değildir. |
| [server-deploy.sh](../deploy/server-deploy.sh) | Yapılandırma | Sunucuda sürüm hazırlama, Compose ile devreye alma ve sağlık kontrolü. |

### `deploy/legal/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [account-deletion.html](../deploy/legal/account-deletion.html) | Yapılandırma | Tarayıcıdan hesap silme için giriş/onay formu. |
| [delete.js](../deploy/legal/delete.js) | Kaynak | Silme formunun aynı origin API ile giriş ve hesap silme akışı. |
| [legal.css](../deploy/legal/legal.css) | Yapılandırma | Gizlilik/hesap silme sayfalarının ortak stili. |
| [privacy.html](../deploy/legal/privacy.html) | Yapılandırma | Gizlilik politikası sayfası. |

### `docs/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [google-sign-in-setup.md](google-sign-in-setup.md) | Belge/girdi | Belge: Google ile giriş yapılandırması. |
| [play-store-listing-tr.md](play-store-listing-tr.md) | Belge/girdi | Belge: Google Play mağaza kaydı taslağı (Türkçe). |
| [play-store-readiness.md](play-store-readiness.md) | Belge/girdi | Belge: Google Play yayın hazırlığı. |
| [project-file-guide.md](project-file-guide.md) | Belge/girdi | Belge: Proje dosya rehberi. |
| [project-structure.md](project-structure.md) | Belge/girdi | Belge: Proje dosya yerleşimi. |

### `docs/architecture/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [01-data-model.md](architecture/01-data-model.md) | Belge/girdi | Belge: Dünya Pusulası veri modeli. |
| [03-multiplayer-implementation-plan.md](architecture/03-multiplayer-implementation-plan.md) | Belge/girdi | Belge: Çok oyunculu kalıcılık uygulama planı. |
| [04-requirements-and-acceptance.md](architecture/04-requirements-and-acceptance.md) | Belge/girdi | Belge: Gereksinimler ve kabul ölçütleri. |
| [05-ui-ux.md](architecture/05-ui-ux.md) | Belge/girdi | Belge: Ekranlar ve kullanıcı deneyimi. |
| [06-authentication-authorization.md](architecture/06-authentication-authorization.md) | Belge/girdi | Belge: Kimlik doğrulama ve yetkilendirme. |
| [07-technical-architecture.md](architecture/07-technical-architecture.md) | Belge/girdi | Belge: Teknik mimari ve iş kuralları. |
| [14-table-crud-traceability.md](architecture/14-table-crud-traceability.md) | Belge/girdi | Belge: Tablo → kullanıcı akışı → API → kalıcılık izi. |
| [16-role-acceptance.md](architecture/16-role-acceptance.md) | Belge/girdi | Belge: Oda rolleri ve teslim kapsamı kararı. |
| [18-current-requirements-and-cleanup.md](architecture/18-current-requirements-and-cleanup.md) | Belge/girdi | Belge: Gereksinim uygunluğu ve boş kod denetimi. |
| [22-web-typescript-port.md](architecture/22-web-typescript-port.md) | Belge/girdi | Belge: Flutter işlevlerinin TypeScript web paketine aktarımı. |
| [course-examples-alignment.md](architecture/course-examples-alignment.md) | Belge/girdi | Belge: Ders örnekleriyle yapı eşleştirmesi. |

### `docs/history/`

Önceki kayıtlar; güncel geliştirme prompt dizisi değildir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [02-roadmap-and-ownership.md](history/02-roadmap-and-ownership.md) | Belge/girdi | Tarihsel kayıt: Uygulama yol haritası ve iş bölümü. |
| [13-execution-log.md](history/13-execution-log.md) | Belge/girdi | Tarihsel kayıt: Uygulama kaydı — 9 Aralık 2026. |
| [20-prompt-code-test-traceability.md](history/20-prompt-code-test-traceability.md) | Belge/girdi | Tarihsel kayıt: Prompt, kod ve test eşleştirmesi. |
| [prompt-usage-log.md](history/prompt-usage-log.md) | Belge/girdi | Tarihsel kayıt: Gerçek prompt kullanım günlüğü. |

### `docs/notes/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [feature-requests.txt](notes/feature-requests.txt) | Belge/girdi | Kullanıcının özgün özellik istekleri/notları. |
| [feature-task-plan.md](notes/feature-task-plan.md) | Belge/girdi | Belge: Eklenecekler görev planı. |

### `docs/pdd/`

Yalnız Flutter ve Java backend geliştirme anlatımı/girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [README.md](pdd/README.md) | Belge/girdi | Belge: Flutter ve Java backend için PDD. |
| [dunya-pusulasi-rebuild.zip](pdd/dunya-pusulasi-rebuild.zip) | Belge/girdi | Yalnız Flutter/backend geliştirme girdilerinin taşınabilir kopyası; kaynak kod/test arşivi değildir. |

### `docs/pdd/rebuild/`

Yalnız Flutter ve Java backend geliştirme anlatımı/girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [API-CONTRACT.md](pdd/rebuild/API-CONTRACT.md) | Belge/girdi | Belge: API ve veri tipi sözleşmesi. |
| [MASTER.md](pdd/rebuild/MASTER.md) | Belge/girdi | Belge: Flutter ve Java backend geliştirme sözleşmesi. |
| [PDD-SPEC.md](pdd/rebuild/PDD-SPEC.md) | Belge/girdi | Belge: Mobil ürünün geliştirme kapsamı. |
| [README.md](pdd/rebuild/README.md) | Belge/girdi | Belge: Flutter ve backend üretim promptları. |
| [manifest.json](pdd/rebuild/manifest.json) | Belge/girdi | Girdi dosyalarının boyut ve SHA-256 bütünlük listesi. |
| [sequence.json](pdd/rebuild/sequence.json) | Belge/girdi | 00–16 geliştirme adımlarının sırası, bağımlılıkları, girdileri ve ekran atamaları. |

### `docs/pdd/rebuild/reference/`

Yalnız Flutter ve Java backend geliştirme anlatımı/girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [assets-manifest.json](pdd/rebuild/reference/assets-manifest.json) | Belge/girdi | 26 varlığın yol, boyut ve içerik parmak izleri. |
| [assets.zip](pdd/rebuild/reference/assets.zip) | Belge/girdi | 26 Flutter ülke/harita/avatar/ses/ikon varlığının üretim girdisi. |
| [authorization.md](pdd/rebuild/reference/authorization.md) | Belge/girdi | Belge: Kimlik doğrulama ve yetkilendirme. |
| [backend-pom.xml](pdd/rebuild/reference/backend-pom.xml) | Belge/girdi | Flutter istemcisinin Java backend Maven girdisi; web/test profilleri içermez. |
| [baseline.json](pdd/rebuild/reference/baseline.json) | Belge/girdi | Üretim kaynaklarının sürüm ve parmak izi kaydı; AI yeniden üretim sonucu değildir. |
| [contracts.json](pdd/rebuild/reference/contracts.json) | Belge/girdi | Mobil/backend DTO, controller ve entity eşleme bildirimleri. |
| [data-model.md](pdd/rebuild/reference/data-model.md) | Belge/girdi | Belge: Dünya Pusulası veri modeli. |
| [product-spec.md](pdd/rebuild/reference/product-spec.md) | Belge/girdi | Belge: Bağlayıcı ürün ve davranış temeli. |
| [pubspec.lock](pdd/rebuild/reference/pubspec.lock) | Belge/girdi | Flutter bağımlılıklarının sürüm kilidi; yeniden üretim girdisi. |
| [pubspec.yaml.txt](pdd/rebuild/reference/pubspec.yaml.txt) | Belge/girdi | Hedef Flutter kökünde pubspec.yaml olacak şablon; .txt uzantısı IDE otomatik proje işlemesini önler. |
| [routing.json](pdd/rebuild/reference/routing.json) | Belge/girdi | Mobil navigasyon ve STOMP kanal/yönlendirme girdileri. |
| [rule-constants.json](pdd/rebuild/reference/rule-constants.json) | Belge/girdi | Oyun, bot, süre ve güvenlik limitlerinin geliştirme sabitleri. |
| [screens.json](pdd/rebuild/reference/screens.json) | Belge/girdi | 23 mobil ekranın kontrol, metin ve düzen referansları. |
| [source-map.json](pdd/rebuild/reference/source-map.json) | Belge/girdi | 17 geliştirme adımının oluşturacağı Flutter/Java kaynak yolları. |
| [table-crud.md](pdd/rebuild/reference/table-crud.md) | Belge/girdi | Belge: Tablo → kullanıcı akışı → API → kalıcılık izi. |
| [theme.json](pdd/rebuild/reference/theme.json) | Belge/girdi | Flutter renk, tipografi ve bileşen tema girdileri. |

### `docs/pdd/rebuild/reference/android/`

Yalnız Flutter ve Java backend geliştirme anlatımı/girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [settings.gradle.kts.txt](pdd/rebuild/reference/android/settings.gradle.kts.txt) | Belge/girdi | Android Gradle üretim şablonu; hedef yolda .txt uzantısı çıkarılır. |

### `docs/pdd/rebuild/reference/android/app/`

Yalnız Flutter ve Java backend geliştirme anlatımı/girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [build.gradle.kts.txt](pdd/rebuild/reference/android/app/build.gradle.kts.txt) | Belge/girdi | Android Gradle üretim şablonu; hedef yolda .txt uzantısı çıkarılır. |

### `docs/pdd/rebuild/reference/android/gradle/wrapper/`

Yalnız Flutter ve Java backend geliştirme anlatımı/girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [gradle-wrapper.properties](pdd/rebuild/reference/android/gradle/wrapper/gradle-wrapper.properties) | Belge/girdi | Wrapper’ın derleme aracı sürüm/dağıtım ayarları. |

### `docs/pdd/rebuild/reference/migrations/common/`

Yalnız Flutter ve Java backend geliştirme anlatımı/girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [V1__users_bootstrap.sql](pdd/rebuild/reference/migrations/common/V1__users_bootstrap.sql) | Belge/girdi | Kullanıcı/soru şeması bootstrap migration. |
| [V3__multiplayer_sessions.sql](pdd/rebuild/reference/migrations/common/V3__multiplayer_sessions.sql) | Belge/girdi | Düello/fetih oturum/oyuncu/tur/cevap/sahiplik tabloları migration. |
| [V4__independent_password_reset_lifecycle.sql](pdd/rebuild/reference/migrations/common/V4__independent_password_reset_lifecycle.sql) | Belge/girdi | Veritabanı migration kaynağı. |

### `docs/pdd/rebuild/reference/migrations/postgresql/`

Yalnız Flutter ve Java backend geliştirme anlatımı/girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [V2__question_seed.sql](pdd/rebuild/reference/migrations/postgresql/V2__question_seed.sql) | Belge/girdi | PostgreSQL ülke/başkent seed migration. |

### `docs/pdd/rebuild/steps/`

Yalnız Flutter ve Java backend geliştirme anlatımı/girdileri.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [00-urun-ve-kabul.md](pdd/rebuild/steps/00-urun-ve-kabul.md) | Belge/girdi | Belge: Prompt 00 — Ürün kapsamını ve geliştirme sırasını tanımla. |
| [01-altyapi.md](pdd/rebuild/steps/01-altyapi.md) | Belge/girdi | Belge: Prompt 01 — Flutter ve Java backend altyapısını kur. |
| [02-veri-ve-varliklar.md](pdd/rebuild/steps/02-veri-ve-varliklar.md) | Belge/girdi | Belge: Prompt 02 — 15 tabloyu, ülke kataloğunu ve varlıkları kur. |
| [03-kimlik-ve-guvenlik.md](pdd/rebuild/steps/03-kimlik-ve-guvenlik.md) | Belge/girdi | Belge: Prompt 03 — Kayıt, JWT, Google ve merkezi güvenliği üret. |
| [04-tek-kisilik-motor.md](pdd/rebuild/steps/04-tek-kisilik-motor.md) | Belge/girdi | Belge: Prompt 04 — Quiz, günlük görev, sonsuz ve devam motoru. |
| [05-profil-ve-siralamalar.md](pdd/rebuild/steps/05-profil-ve-siralamalar.md) | Belge/girdi | Belge: Prompt 05 — Hesap CRUD, yanlışlar, lig ve geçmiş sorguları. |
| [06-oda-kalici-altyapi.md](pdd/rebuild/steps/06-oda-kalici-altyapi.md) | Belge/girdi | Belge: Prompt 06 — Oda rolleri, JDBC kalıcılık ve STOMP protokolü. |
| [07-duello-motoru.md](pdd/rebuild/steps/07-duello-motoru.md) | Belge/girdi | Belge: Prompt 07 — Online/bot düello motoru. |
| [08-fetih-motoru.md](pdd/rebuild/steps/08-fetih-motoru.md) | Belge/girdi | Belge: Prompt 08 — Çevrim içi fetih motoru. |
| [09-flutter-temel.md](pdd/rebuild/steps/09-flutter-temel.md) | Belge/girdi | Belge: Prompt 09 — Flutter tema, gezinme, servis ve oturum temelini üret. |
| [10-flutter-kimlik.md](pdd/rebuild/steps/10-flutter-kimlik.md) | Belge/girdi | Belge: Prompt 10 — Mobil giriş, kayıt, doğrulama ve sıfırlama UI. |
| [11-flutter-anasayfa.md](pdd/rebuild/steps/11-flutter-anasayfa.md) | Belge/girdi | Belge: Prompt 11 — Dashboard ve oyun merkezini oluştur. |
| [12-flutter-oyun.md](pdd/rebuild/steps/12-flutter-oyun.md) | Belge/girdi | Belge: Prompt 12 — GameScreen ve tek kişilik oyun deneyimi. |
| [13-flutter-ogrenme.md](pdd/rebuild/steps/13-flutter-ogrenme.md) | Belge/girdi | Belge: Prompt 13 — Harita, sözlük, ülke detayı ve hata defteri. |
| [14-flutter-duello.md](pdd/rebuild/steps/14-flutter-duello.md) | Belge/girdi | Belge: Prompt 14 — Düello giriş, canlı oyun ve sonuç UI. |
| [15-flutter-fetih.md](pdd/rebuild/steps/15-flutter-fetih.md) | Belge/girdi | Belge: Prompt 15 — Pratik, bot ve online fetih ekranları. |
| [16-flutter-hesap.md](pdd/rebuild/steps/16-flutter-hesap.md) | Belge/girdi | Belge: Prompt 16 — Profil, ayarlar, sıralama ve online geçmiş UI. |

### `docs/requirements/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [cicd-ai-testing-announcement.txt](requirements/cicd-ai-testing-announcement.txt) | Belge/girdi | Hocanın özgün CI/CD ve AI test otomasyonu proje duyurusu. |
| [flutter-pdd-announcement.txt](requirements/flutter-pdd-announcement.txt) | Belge/girdi | Hocanın özgün Flutter/PDD proje duyurusu. |
| [traceability.json](requirements/traceability.json) | Belge/girdi | Hocanın özgün Flutter/PDD proje duyurusu. |
| [traceability.md](requirements/traceability.md) | Belge/girdi | Belge: Gereksinim, prompt, kod ve kabul izi. |

### `docs/reviews/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [2026-12-21-senior-audit.md](reviews/2026-12-21-senior-audit.md) | Belge/girdi | Tarihsel kayıt: Dünya Pusulası — kıdemli geliştirici incelemesi. |

### `docs/superpowers/plans/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [2026-11-15-account-map-google.md](superpowers/plans/2026-11-15-account-map-google.md) | Belge/girdi | Tarihsel kayıt: Account, Map and Google Sign-In Implementation Plan. |
| [2026-11-15-play-store-release.md](superpowers/plans/2026-11-15-play-store-release.md) | Belge/girdi | Tarihsel kayıt: Google Play Release Readiness Implementation Plan. |
| [2026-12-09-dual-assignment-compliance.md](superpowers/plans/2026-12-09-dual-assignment-compliance.md) | Belge/girdi | Tarihsel kayıt: Dünya Pusulası — iki ödev uygunluğu uygulama planı. |

### `docs/testing/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [08-validation-record.md](testing/08-validation-record.md) | Belge/girdi | Belge: Doğrulama ve teslim kaydı. |
| [09-two-device-demo.md](testing/09-two-device-demo.md) | Belge/girdi | Belge: İki cihazlı çevrim içi oyun demo senaryosu. |
| [10-dual-assignment-audit.md](testing/10-dual-assignment-audit.md) | Belge/girdi | Belge: İki ödev için gereksinim ve mevcut durum analizi. |
| [11-test-strategy.md](testing/11-test-strategy.md) | Belge/girdi | Belge: Test stratejisi ve CI kapıları. |
| [12-ai-agent-contract.md](testing/12-ai-agent-contract.md) | Belge/girdi | Belge: Yerel LLM test ajanı sözleşmesi. |
| [15-mobile-acceptance-matrix.md](testing/15-mobile-acceptance-matrix.md) | Belge/girdi | Belge: Mobil kabul matrisi. |
| [17-mobile-acceptance-results.md](testing/17-mobile-acceptance-results.md) | Belge/girdi | Belge: İki hesapla mobil kabul sonuçları — 9 Aralık 2026. |
| [19-account-acceptance-and-session-fix.md](testing/19-account-acceptance-and-session-fix.md) | Belge/girdi | Belge: Hesap akışları, rol kapsamı ve çalışma alanı sonucu. |
| [21-ydg-web-acceptance.md](testing/21-ydg-web-acceptance.md) | Belge/girdi | Belge: YDG web uygulaması ve test kabulü. |
| [README.md](testing/README.md) | Belge/girdi | Belge: Backend ve web testleri. |
| [delivery-2026-12-21.json](testing/delivery-2026-12-21.json) | Belge/girdi | Proje yardımcı/yapılandırma dosyası (`delivery-2026-12-21.json`); ayrıntılı davranışı bu envanterde ayrıca yorumlanmadı. |

### `dunya_ulkeleri_flutter/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.env](../dunya_ulkeleri_flutter/.env) | Yerel | Yerel ortam/makine ayarı; içerik ve değerler bu rehbere alınmadı. |
| [.env.example](../dunya_ulkeleri_flutter/.env.example) | Yapılandırma | Gerekli ortam değişkenlerinin paylaşılabilir şablonu; gerçek değerler buraya alınmaz. |
| [.flutter-plugins-dependencies](../dunya_ulkeleri_flutter/.flutter-plugins-dependencies) | Üretilen | Flutter pub get tarafından üretilen yerel eklenti bağımlılık kaydı. |
| [.gitignore](../dunya_ulkeleri_flutter/.gitignore) | Yapılandırma | Bu modüle özgü Git dışı dosya/klasör kuralları. |
| [.metadata](../dunya_ulkeleri_flutter/.metadata) | Yapılandırma | Flutter aracının proje/platform metaverisi. |
| [README.md](../dunya_ulkeleri_flutter/README.md) | Belge | Belge: Dünya Pusulası mobil. |
| [analysis_options.yaml](../dunya_ulkeleri_flutter/analysis_options.yaml) | Yapılandırma | Dart statik analiz ve lint kuralları. |
| [devtools_options.yaml](../dunya_ulkeleri_flutter/devtools_options.yaml) | Yapılandırma | Flutter DevTools geliştirme aracı ayarları. |
| [dunya_ulkeleri_flutter.iml](../dunya_ulkeleri_flutter/dunya_ulkeleri_flutter.iml) | Yapılandırma | Yerel IDE modül metaverisi; ürün iş mantığı değildir. |
| [pubspec.lock](../dunya_ulkeleri_flutter/pubspec.lock) | Yapılandırma | Çözümlenen Dart/Flutter bağımlılık sürümlerinin kilidi. |
| [pubspec.yaml](../dunya_ulkeleri_flutter/pubspec.yaml) | Yapılandırma | Flutter bağımlılık, sürüm ve varlık tanımı. |
| [tmp_avatarselection_utf8.txt](../dunya_ulkeleri_flutter/tmp_avatarselection_utf8.txt) | Yapılandırma | Profil ekranı kodunun geçici metin kopyası; .dart uygulama kaynağı değildir. |

### `dunya_ulkeleri_flutter/android/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.gitignore](../dunya_ulkeleri_flutter/android/.gitignore) | Yapılandırma | Bu modüle özgü Git dışı dosya/klasör kuralları. |
| [build.gradle.kts](../dunya_ulkeleri_flutter/android/build.gradle.kts) | Yapılandırma | Android proje derleme/eklenti ayarı. |
| [gradle.properties](../dunya_ulkeleri_flutter/android/gradle.properties) | Yapılandırma | Android proje derleme/eklenti ayarı. |
| [gradlew](../dunya_ulkeleri_flutter/android/gradlew) | Yapılandırma | Gradle Wrapper Unix başlatıcısı. |
| [gradlew.bat](../dunya_ulkeleri_flutter/android/gradlew.bat) | Yapılandırma | Gradle Wrapper Windows başlatıcısı. |
| [key.properties](../dunya_ulkeleri_flutter/android/key.properties) | Yerel | Yerel ortam/makine ayarı; içerik ve değerler bu rehbere alınmadı. |
| [local.properties](../dunya_ulkeleri_flutter/android/local.properties) | Yerel | Yerel ortam/makine ayarı; içerik ve değerler bu rehbere alınmadı. |
| [settings.gradle.kts](../dunya_ulkeleri_flutter/android/settings.gradle.kts) | Yapılandırma | Android proje derleme/eklenti ayarı. |

### `dunya_ulkeleri_flutter/android/app/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [build.gradle.kts](../dunya_ulkeleri_flutter/android/app/build.gradle.kts) | Yapılandırma | Android uygulama modülü derleme/eklenti/imzalama ayarı. |

### `dunya_ulkeleri_flutter/android/app/src/debug/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AndroidManifest.xml](../dunya_ulkeleri_flutter/android/app/src/debug/AndroidManifest.xml) | Yapılandırma | Android debug izin, Activity ve platform bildirimi. |

### `dunya_ulkeleri_flutter/android/app/src/main/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AndroidManifest.xml](../dunya_ulkeleri_flutter/android/app/src/main/AndroidManifest.xml) | Yapılandırma | Android ana/release izin, Activity ve platform bildirimi. |

### `dunya_ulkeleri_flutter/android/app/src/main/java/io/flutter/plugins/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [GeneratedPluginRegistrant.java](../dunya_ulkeleri_flutter/android/app/src/main/java/io/flutter/plugins/GeneratedPluginRegistrant.java) | Üretilen | GeneratedPluginRegistrant iş kuralları uygulaması (`GeneratedPluginRegistrant`). İşlemler: `registerWith`. |

### `dunya_ulkeleri_flutter/android/app/src/main/kotlin/com/gunes/dunyapusulasi/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [MainActivity.kt](../dunya_ulkeleri_flutter/android/app/src/main/kotlin/com/gunes/dunyapusulasi/MainActivity.kt) | Kaynak | Android Flutter Activity giriş sınıfı. |

### `dunya_ulkeleri_flutter/android/app/src/main/res/drawable/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [launch_background.xml](../dunya_ulkeleri_flutter/android/app/src/main/res/drawable/launch_background.xml) | Varlık | Android yerel başlangıç ekranı kaynağı. |

### `dunya_ulkeleri_flutter/android/app/src/main/res/drawable-v21/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [launch_background.xml](../dunya_ulkeleri_flutter/android/app/src/main/res/drawable-v21/launch_background.xml) | Varlık | Android yerel başlangıç ekranı kaynağı. |

### `dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-hdpi/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ic_launcher.png](../dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-hdpi/ic_launcher.png) | Varlık | Android yerel başlangıç ekranı kaynağı. |

### `dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-mdpi/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ic_launcher.png](../dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-mdpi/ic_launcher.png) | Varlık | Android yerel başlangıç ekranı kaynağı. |

### `dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-xhdpi/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ic_launcher.png](../dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-xhdpi/ic_launcher.png) | Varlık | Android yerel başlangıç ekranı kaynağı. |

### `dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-xxhdpi/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ic_launcher.png](../dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-xxhdpi/ic_launcher.png) | Varlık | Android yerel başlangıç ekranı kaynağı. |

### `dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-xxxhdpi/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [ic_launcher.png](../dunya_ulkeleri_flutter/android/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png) | Varlık | Android yerel başlangıç ekranı kaynağı. |

### `dunya_ulkeleri_flutter/android/app/src/main/res/values/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [colors.xml](../dunya_ulkeleri_flutter/android/app/src/main/res/values/colors.xml) | Varlık | Android yerel renk/tema/ikon kaynağı. |
| [styles.xml](../dunya_ulkeleri_flutter/android/app/src/main/res/values/styles.xml) | Varlık | Android yerel renk/tema/ikon kaynağı. |

### `dunya_ulkeleri_flutter/android/app/src/main/res/values-night/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [styles.xml](../dunya_ulkeleri_flutter/android/app/src/main/res/values-night/styles.xml) | Varlık | Android yerel renk/tema/ikon kaynağı. |

### `dunya_ulkeleri_flutter/android/app/src/profile/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AndroidManifest.xml](../dunya_ulkeleri_flutter/android/app/src/profile/AndroidManifest.xml) | Yapılandırma | Android profile izin, Activity ve platform bildirimi. |

### `dunya_ulkeleri_flutter/android/gradle/wrapper/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [gradle-wrapper.jar](../dunya_ulkeleri_flutter/android/gradle/wrapper/gradle-wrapper.jar) | Yapılandırma | Gradle Wrapper başlatıcı ikilisi. |
| [gradle-wrapper.properties](../dunya_ulkeleri_flutter/android/gradle/wrapper/gradle-wrapper.properties) | Yapılandırma | Wrapper’ın derleme aracı sürüm/dağıtım ayarları. |

### `dunya_ulkeleri_flutter/assets/avatars/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [avatar_1.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_1.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_1`). |
| [avatar_10.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_10.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_10`). |
| [avatar_11.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_11.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_11`). |
| [avatar_12.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_12.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_12`). |
| [avatar_13.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_13.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_13`). |
| [avatar_14.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_14.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_14`). |
| [avatar_15.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_15.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_15`). |
| [avatar_2.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_2.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_2`). |
| [avatar_3.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_3.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_3`). |
| [avatar_4.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_4.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_4`). |
| [avatar_5.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_5.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_5`). |
| [avatar_6.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_6.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_6`). |
| [avatar_7.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_7.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_7`). |
| [avatar_8.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_8.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_8`). |
| [avatar_9.png](../dunya_ulkeleri_flutter/assets/avatars/avatar_9.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_9`). |

### `dunya_ulkeleri_flutter/assets/countries/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [country_catalog.json](../dunya_ulkeleri_flutter/assets/countries/country_catalog.json) | Varlık | 195 ülkenin sabit uygulama kataloğu. |

### `dunya_ulkeleri_flutter/assets/dictionary/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [dictionary_tr.json](../dunya_ulkeleri_flutter/assets/dictionary/dictionary_tr.json) | Varlık | Türkçe ülke/başkent sözlük verisi. |

### `dunya_ulkeleri_flutter/assets/icon/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [app_icon.png](../dunya_ulkeleri_flutter/assets/icon/app_icon.png) | Varlık | Uygulama/platform ikon veya görsel varlığı (`app_icon.png`). |

### `dunya_ulkeleri_flutter/assets/iso/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [i18n_iso_countries_codes.json](../dunya_ulkeleri_flutter/assets/iso/i18n_iso_countries_codes.json) | Varlık | Ülke adları/ISO kodu eşleme verisi. |
| [i18n_iso_countries_tr.json](../dunya_ulkeleri_flutter/assets/iso/i18n_iso_countries_tr.json) | Varlık | Ülke adları/ISO kodu eşleme verisi. |

### `dunya_ulkeleri_flutter/assets/maps/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [README.md](../dunya_ulkeleri_flutter/assets/maps/README.md) | Belge | Belge: Harita verileri. |
| [world_map.json](../dunya_ulkeleri_flutter/assets/maps/world_map.json) | Varlık | Dünya haritasının kaynak geometrisi. |
| [world_map_display.json](../dunya_ulkeleri_flutter/assets/maps/world_map_display.json) | Varlık | Dünya haritasının görüntüleme geometrisi. |
| [world_map_simplified.json](../dunya_ulkeleri_flutter/assets/maps/world_map_simplified.json) | Varlık | Dünya haritasının sadeleştirilmiş geometrisi. |

### `dunya_ulkeleri_flutter/assets/sounds/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [correct.mp3](../dunya_ulkeleri_flutter/assets/sounds/correct.mp3) | Varlık | Oyun geri bildirim sesi (`correct`). |
| [wrong.mp3](../dunya_ulkeleri_flutter/assets/sounds/wrong.mp3) | Varlık | Oyun geri bildirim sesi (`wrong`). |

### `dunya_ulkeleri_flutter/boards/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [first.board](../dunya_ulkeleri_flutter/boards/first.board) | Yapılandırma | Yerel tasarım panosu; iç formatı bu envanterde çözümlenmedi. |

### `dunya_ulkeleri_flutter/ios/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.gitignore](../dunya_ulkeleri_flutter/ios/.gitignore) | Yapılandırma | Bu modüle özgü Git dışı dosya/klasör kuralları. |

### `dunya_ulkeleri_flutter/ios/Flutter/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AppFrameworkInfo.plist](../dunya_ulkeleri_flutter/ios/Flutter/AppFrameworkInfo.plist) | Yapılandırma | Xcode workspace/Flutter iOS platform ayarı (`AppFrameworkInfo.plist`). |
| [Debug.xcconfig](../dunya_ulkeleri_flutter/ios/Flutter/Debug.xcconfig) | Yapılandırma | iOS Debug derleme yapılandırması. |
| [Generated.xcconfig](../dunya_ulkeleri_flutter/ios/Flutter/Generated.xcconfig) | Üretilen | Flutter tarafından üretilen iOS yerel derleme ayarı. |
| [Release.xcconfig](../dunya_ulkeleri_flutter/ios/Flutter/Release.xcconfig) | Yapılandırma | iOS Release derleme yapılandırması. |
| [flutter_export_environment.sh](../dunya_ulkeleri_flutter/ios/Flutter/flutter_export_environment.sh) | Üretilen | Flutter tarafından üretilen iOS yerel derleme ayarı. |

### `dunya_ulkeleri_flutter/ios/Runner/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [AppDelegate.swift](../dunya_ulkeleri_flutter/ios/Runner/AppDelegate.swift) | Kaynak | iOS uygulama/sahne yaşam döngüsünün Flutter bağlantısı (`AppDelegate.swift`). |
| [GeneratedPluginRegistrant.h](../dunya_ulkeleri_flutter/ios/Runner/GeneratedPluginRegistrant.h) | Üretilen | Flutter tarafından üretilen iOS eklenti kaydı. |
| [GeneratedPluginRegistrant.m](../dunya_ulkeleri_flutter/ios/Runner/GeneratedPluginRegistrant.m) | Üretilen | Flutter tarafından üretilen iOS eklenti kaydı. |
| [Info.plist](../dunya_ulkeleri_flutter/ios/Runner/Info.plist) | Yapılandırma | iOS uygulama kimliği, izin açıklamaları ve platform bildirimi. |
| [Runner-Bridging-Header.h](../dunya_ulkeleri_flutter/ios/Runner/Runner-Bridging-Header.h) | Kaynak | Swift/Objective-C eklenti bağlantı başlığı. |
| [SceneDelegate.swift](../dunya_ulkeleri_flutter/ios/Runner/SceneDelegate.swift) | Kaynak | iOS uygulama/sahne yaşam döngüsünün Flutter bağlantısı (`SceneDelegate.swift`). |

### `dunya_ulkeleri_flutter/ios/Runner.xcodeproj/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [project.pbxproj](../dunya_ulkeleri_flutter/ios/Runner.xcodeproj/project.pbxproj) | Yapılandırma | Xcode proje/hedef/derleme/imzalama tanımı. |

### `dunya_ulkeleri_flutter/ios/Runner.xcodeproj/project.xcworkspace/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [contents.xcworkspacedata](../dunya_ulkeleri_flutter/ios/Runner.xcodeproj/project.xcworkspace/contents.xcworkspacedata) | Yapılandırma | Xcode workspace/Flutter iOS platform ayarı (`contents.xcworkspacedata`). |

### `dunya_ulkeleri_flutter/ios/Runner.xcodeproj/project.xcworkspace/xcshareddata/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [IDEWorkspaceChecks.plist](../dunya_ulkeleri_flutter/ios/Runner.xcodeproj/project.xcworkspace/xcshareddata/IDEWorkspaceChecks.plist) | Yapılandırma | Xcode workspace/Flutter iOS platform ayarı (`IDEWorkspaceChecks.plist`). |
| [WorkspaceSettings.xcsettings](../dunya_ulkeleri_flutter/ios/Runner.xcodeproj/project.xcworkspace/xcshareddata/WorkspaceSettings.xcsettings) | Yapılandırma | Xcode workspace/Flutter iOS platform ayarı (`WorkspaceSettings.xcsettings`). |

### `dunya_ulkeleri_flutter/ios/Runner.xcodeproj/xcshareddata/xcschemes/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [Runner.xcscheme](../dunya_ulkeleri_flutter/ios/Runner.xcodeproj/xcshareddata/xcschemes/Runner.xcscheme) | Yapılandırma | Xcode çalıştırma/arşivleme hedefi. |

### `dunya_ulkeleri_flutter/ios/Runner.xcworkspace/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [contents.xcworkspacedata](../dunya_ulkeleri_flutter/ios/Runner.xcworkspace/contents.xcworkspacedata) | Yapılandırma | Xcode workspace/Flutter iOS platform ayarı (`contents.xcworkspacedata`). |

### `dunya_ulkeleri_flutter/ios/Runner.xcworkspace/xcshareddata/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [IDEWorkspaceChecks.plist](../dunya_ulkeleri_flutter/ios/Runner.xcworkspace/xcshareddata/IDEWorkspaceChecks.plist) | Yapılandırma | Xcode workspace/Flutter iOS platform ayarı (`IDEWorkspaceChecks.plist`). |
| [WorkspaceSettings.xcsettings](../dunya_ulkeleri_flutter/ios/Runner.xcworkspace/xcshareddata/WorkspaceSettings.xcsettings) | Yapılandırma | Xcode workspace/Flutter iOS platform ayarı (`WorkspaceSettings.xcsettings`). |

### `dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [Contents.json](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Contents.json) | Yapılandırma | iOS ikon/başlangıç görseli katalog tanımı. |
| [Icon-App-1024x1024@1x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-1024x1024@1x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-20x20@1x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-20x20@1x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-20x20@2x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-20x20@2x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-20x20@3x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-20x20@3x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-29x29@1x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-29x29@1x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-29x29@2x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-29x29@2x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-29x29@3x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-29x29@3x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-40x40@1x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-40x40@1x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-40x40@2x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-40x40@2x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-40x40@3x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-40x40@3x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-60x60@2x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-60x60@2x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-60x60@3x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-60x60@3x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-76x76@1x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-76x76@1x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-76x76@2x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-76x76@2x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [Icon-App-83.5x83.5@2x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/AppIcon.appiconset/Icon-App-83.5x83.5@2x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |

### `dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/LaunchImage.imageset/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [Contents.json](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/LaunchImage.imageset/Contents.json) | Yapılandırma | iOS ikon/başlangıç görseli katalog tanımı. |
| [LaunchImage.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/LaunchImage.imageset/LaunchImage.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [LaunchImage@2x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/LaunchImage.imageset/LaunchImage@2x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [LaunchImage@3x.png](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/LaunchImage.imageset/LaunchImage@3x.png) | Yapılandırma | iOS ikon/başlangıç görseli dosyası. |
| [README.md](../dunya_ulkeleri_flutter/ios/Runner/Assets.xcassets/LaunchImage.imageset/README.md) | Belge | Belge: Launch Screen Assets. |

### `dunya_ulkeleri_flutter/ios/Runner/Base.lproj/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [LaunchScreen.storyboard](../dunya_ulkeleri_flutter/ios/Runner/Base.lproj/LaunchScreen.storyboard) | Yapılandırma | iOS başlangıç ekranı storyboard’u. |
| [Main.storyboard](../dunya_ulkeleri_flutter/ios/Runner/Base.lproj/Main.storyboard) | Yapılandırma | iOS ana pencere storyboard’u. |

### `dunya_ulkeleri_flutter/lib/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [main.dart](../dunya_ulkeleri_flutter/lib/main.dart) | Kaynak | Flutter başlangıcı, Provider ağacı ve tema kurulumu. |

### `dunya_ulkeleri_flutter/lib/app/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [navigation.dart](../dunya_ulkeleri_flutter/lib/app/navigation.dart) | Kaynak | Mobil navigasyon yardımcıları. |

### `dunya_ulkeleri_flutter/lib/models/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [auth_model.dart](../dunya_ulkeleri_flutter/lib/models/auth_model.dart) | Kaynak | Kimlik/oturum veri/durum modeli (`AuthModel`). |
| [bot_difficulty.dart](../dunya_ulkeleri_flutter/lib/models/bot_difficulty.dart) | Kaynak | models/bot difficulty.dart veri/durum modeli (`BotDifficulty`). |
| [conquest_game_mode.dart](../dunya_ulkeleri_flutter/lib/models/conquest_game_mode.dart) | Kaynak | Dünya fethi veri/durum modeli (`ConquestGameMode`). |
| [conquest_player.dart](../dunya_ulkeleri_flutter/lib/models/conquest_player.dart) | Kaynak | Dünya fethi veri/durum modeli (`ConquestPlayer`). |
| [conquest_session_dto.dart](../dunya_ulkeleri_flutter/lib/models/conquest_session_dto.dart) | Kaynak | Dünya fethi veri/durum modeli (`CreateConquestSessionRequest`, `CreateConquestSessionResponse`, `JoinConquestSessionRequest`). |
| [conquest_session_models.dart](../dunya_ulkeleri_flutter/lib/models/conquest_session_models.dart) | Kaynak | Dünya fethi veri/durum modeli. |
| [dictionary_model.dart](../dunya_ulkeleri_flutter/lib/models/dictionary_model.dart) | Kaynak | Sözlük veri/durum modeli (`DictionaryModel`). |
| [duel_session_dto.dart](../dunya_ulkeleri_flutter/lib/models/duel_session_dto.dart) | Kaynak | Düello veri/durum modeli (`CreateDuelSessionRequest`, `CreateDuelSessionResponse`, `JoinDuelSessionRequest`). |
| [game_status_model.dart](../dunya_ulkeleri_flutter/lib/models/game_status_model.dart) | Kaynak | Quiz veri/durum modeli (`GameStatusModel`). |
| [league_leaderboard_model.dart](../dunya_ulkeleri_flutter/lib/models/league_leaderboard_model.dart) | Kaynak | Sıralama veri/durum modeli (`LeagueLeaderboardEntry`, `LeagueLeaderboardModel`). |
| [map_country_model.dart](../dunya_ulkeleri_flutter/lib/models/map_country_model.dart) | Kaynak | Ülke/harita veri/durum modeli (`MapCountryModel`). |
| [multiplayer_match.dart](../dunya_ulkeleri_flutter/lib/models/multiplayer_match.dart) | Kaynak | Çok oyunculu oyun veri/durum modeli (`MultiplayerMatch`). |
| [recent_session_model.dart](../dunya_ulkeleri_flutter/lib/models/recent_session_model.dart) | Kaynak | models/recent session model.dart veri/durum modeli (`RecentSessionModel`). |
| [user_profile_model.dart](../dunya_ulkeleri_flutter/lib/models/user_profile_model.dart) | Kaynak | Profil veri/durum modeli (`UserProfileModel`). |

### `dunya_ulkeleri_flutter/lib/models/conquest_session_dto/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [session_state.dart](../dunya_ulkeleri_flutter/lib/models/conquest_session_dto/session_state.dart) | Kaynak | Dünya fethi veri/durum modeli (`ConquestSessionState`). |

### `dunya_ulkeleri_flutter/lib/models/duel_session_dto/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [session_state.dart](../dunya_ulkeleri_flutter/lib/models/duel_session_dto/session_state.dart) | Kaynak | Düello veri/durum modeli (`DuelSessionState`, `DuelPlayerState`, `DuelRoundState`). |

### `dunya_ulkeleri_flutter/lib/providers/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [auth_provider.dart](../dunya_ulkeleri_flutter/lib/providers/auth_provider.dart) | Kaynak | Kimlik/oturum Provider durum yönetimi. |
| [conquest_multiplayer_provider.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_multiplayer_provider.dart) | Kaynak | Çok oyunculu oyun Provider durum yönetimi. |
| [conquest_provider.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_provider.dart) | Kaynak | Dünya fethi Provider durum yönetimi. |
| [duel_provider.dart](../dunya_ulkeleri_flutter/lib/providers/duel_provider.dart) | Kaynak | Düello Provider durum yönetimi. |
| [game_provider.dart](../dunya_ulkeleri_flutter/lib/providers/game_provider.dart) | Kaynak | Quiz Provider durum yönetimi. |
| [profile_provider.dart](../dunya_ulkeleri_flutter/lib/providers/profile_provider.dart) | Kaynak | Profil Provider durum yönetimi. |
| [settings_provider.dart](../dunya_ulkeleri_flutter/lib/providers/settings_provider.dart) | Kaynak | Ayarlar Provider durum yönetimi. |
| [world_map_provider.dart](../dunya_ulkeleri_flutter/lib/providers/world_map_provider.dart) | Kaynak | Dünya haritası Provider durum yönetimi. |

### `dunya_ulkeleri_flutter/lib/providers/conquest_multiplayer_provider/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [answer_mapping.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_multiplayer_provider/answer_mapping.dart) | Kaynak | Çok oyunculu oyun cevap eşleme. |
| [connection.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_multiplayer_provider/connection.dart) | Kaynak | Çok oyunculu oyun bağlantı yaşam döngüsü. |
| [exit.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_multiplayer_provider/exit.dart) | Kaynak | Çok oyunculu oyun ayrılma akışı. |
| [pause.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_multiplayer_provider/pause.dart) | Kaynak | Çok oyunculu oyun duraklatma/devam. |
| [target.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_multiplayer_provider/target.dart) | Kaynak | Çok oyunculu oyun hedef ülke durumu. |

### `dunya_ulkeleri_flutter/lib/providers/conquest_provider/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [core.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_provider/core.dart) | Kaynak | Dünya fethi temel oyun işlemleri. |
| [practice.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_provider/practice.dart) | Kaynak | Dünya fethi pratik akışı. |
| [vs_bot.dart](../dunya_ulkeleri_flutter/lib/providers/conquest_provider/vs_bot.dart) | Kaynak | Dünya fethi bot akışı. |

### `dunya_ulkeleri_flutter/lib/providers/duel_provider/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [connection.dart](../dunya_ulkeleri_flutter/lib/providers/duel_provider/connection.dart) | Kaynak | Düello bağlantı yaşam döngüsü. |
| [exit.dart](../dunya_ulkeleri_flutter/lib/providers/duel_provider/exit.dart) | Kaynak | Düello ayrılma akışı. |

### `dunya_ulkeleri_flutter/lib/providers/world_map_provider/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [helpers.dart](../dunya_ulkeleri_flutter/lib/providers/world_map_provider/helpers.dart) | Kaynak | Dünya haritası yardımcı işlemler. |

### `dunya_ulkeleri_flutter/lib/screens/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [conquest_bot_screen.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_bot_screen.dart) | Kaynak | Dünya fethi ekranı ve kullanıcı etkileşimleri. |
| [conquest_online_entry_screen.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen.dart) | Kaynak | Dünya fethi ekranı ve kullanıcı etkileşimleri. |
| [conquest_online_game_screen.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_game_screen.dart) | Kaynak | Dünya fethi ekranı ve kullanıcı etkileşimleri. |
| [conquest_online_lobby_screen.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_lobby_screen.dart) | Kaynak | Dünya fethi ekranı ve kullanıcı etkileşimleri. |
| [conquest_practice_screen.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_practice_screen.dart) | Kaynak | Dünya fethi ekranı ve kullanıcı etkileşimleri. |
| [country_detail_screen.dart](../dunya_ulkeleri_flutter/lib/screens/country_detail_screen.dart) | Kaynak | Ülke/harita ekranı ve kullanıcı etkileşimleri. |
| [dashboard_screen.dart](../dunya_ulkeleri_flutter/lib/screens/dashboard_screen.dart) | Kaynak | Anasayfa ekranı ve kullanıcı etkileşimleri. |
| [dictionary_screen.dart](../dunya_ulkeleri_flutter/lib/screens/dictionary_screen.dart) | Kaynak | Sözlük ekranı ve kullanıcı etkileşimleri. |
| [duel_entry_screen.dart](../dunya_ulkeleri_flutter/lib/screens/duel_entry_screen.dart) | Kaynak | Düello ekranı ve kullanıcı etkileşimleri. |
| [duel_game_screen.dart](../dunya_ulkeleri_flutter/lib/screens/duel_game_screen.dart) | Kaynak | Düello ekranı ve kullanıcı etkileşimleri. |
| [duel_result_screen.dart](../dunya_ulkeleri_flutter/lib/screens/duel_result_screen.dart) | Kaynak | Düello ekranı ve kullanıcı etkileşimleri. |
| [forgot_password_dialog.dart](../dunya_ulkeleri_flutter/lib/screens/forgot_password_dialog.dart) | Kaynak | screens/forgot password dialog.dart ekranı ve kullanıcı etkileşimleri. |
| [game_screen.dart](../dunya_ulkeleri_flutter/lib/screens/game_screen.dart) | Kaynak | Quiz ekranı ve kullanıcı etkileşimleri. |
| [home_screen.dart](../dunya_ulkeleri_flutter/lib/screens/home_screen.dart) | Kaynak | Oyun merkezi ekranı ve kullanıcı etkileşimleri. |
| [leaderboard_screen.dart](../dunya_ulkeleri_flutter/lib/screens/leaderboard_screen.dart) | Kaynak | Sıralama ekranı ve kullanıcı etkileşimleri. |
| [login_screen.dart](../dunya_ulkeleri_flutter/lib/screens/login_screen.dart) | Kaynak | Giriş ekranı ve kullanıcı etkileşimleri. |
| [main_screen.dart](../dunya_ulkeleri_flutter/lib/screens/main_screen.dart) | Kaynak | Uygulama ekranı ve kullanıcı etkileşimleri. |
| [mistake_screen.dart](../dunya_ulkeleri_flutter/lib/screens/mistake_screen.dart) | Kaynak | Hata defteri ekranı ve kullanıcı etkileşimleri. |
| [multiplayer_history_screen.dart](../dunya_ulkeleri_flutter/lib/screens/multiplayer_history_screen.dart) | Kaynak | Çok oyunculu oyun ekranı ve kullanıcı etkileşimleri. |
| [profile_screen.dart](../dunya_ulkeleri_flutter/lib/screens/profile_screen.dart) | Kaynak | Profil ekranı ve kullanıcı etkileşimleri. |
| [register_screen.dart](../dunya_ulkeleri_flutter/lib/screens/register_screen.dart) | Kaynak | Kayıt ekranı ve kullanıcı etkileşimleri. |
| [setup_screen.dart](../dunya_ulkeleri_flutter/lib/screens/setup_screen.dart) | Kaynak | Kurulum/ayar ekranı ve kullanıcı etkileşimleri. |
| [verify_screen.dart](../dunya_ulkeleri_flutter/lib/screens/verify_screen.dart) | Kaynak | Doğrulama ekranı ve kullanıcı etkileşimleri. |
| [world_map_screen.dart](../dunya_ulkeleri_flutter/lib/screens/world_map_screen.dart) | Kaynak | Dünya haritası ekranı ve kullanıcı etkileşimleri. |

### `dunya_ulkeleri_flutter/lib/screens/conquest_bot_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [map_section.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_bot_screen/map_section.dart) | Kaynak | Dünya fethi ekranının harita bölümü bölümü. |
| [view.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_bot_screen/view.dart) | Kaynak | Dünya fethi ekranının ekran düzeni bölümü. |
| [widgets.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_bot_screen/widgets.dart) | Kaynak | Dünya fethi ekranının yardımcı widgetlar bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [actions.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen/actions.dart) | Kaynak | Dünya fethi ekranının işlem bağları bölümü. |
| [content.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen/content.dart) | Kaynak | Dünya fethi ekranının içerik düzeni bölümü. |
| [create_room_card.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen/create_room_card.dart) | Kaynak | Dünya fethi ekranının create room card bölümü. |
| [join_room_card.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen/join_room_card.dart) | Kaynak | Dünya fethi ekranının join room card bölümü. |
| [pickers.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen/pickers.dart) | Kaynak | Dünya fethi ekranının seçim kontrolleri bölümü. |
| [quick_game_card.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen/quick_game_card.dart) | Kaynak | Dünya fethi ekranının quick game card bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/conquest_online_game_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [map_section.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_game_screen/map_section.dart) | Kaynak | Dünya fethi ekranının harita bölümü bölümü. |
| [view.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_game_screen/view.dart) | Kaynak | Dünya fethi ekranının ekran düzeni bölümü. |
| [widgets.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_game_screen/widgets.dart) | Kaynak | Dünya fethi ekranının yardımcı widgetlar bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/conquest_online_lobby_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [widgets.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_online_lobby_screen/widgets.dart) | Kaynak | Dünya fethi ekranının yardımcı widgetlar bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/conquest_practice_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [geojson.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_practice_screen/geojson.dart) | Kaynak | Dünya fethi ekranının harita geometrisi bölümü. |
| [map_section.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_practice_screen/map_section.dart) | Kaynak | Dünya fethi ekranının harita bölümü bölümü. |
| [view.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_practice_screen/view.dart) | Kaynak | Dünya fethi ekranının ekran düzeni bölümü. |
| [widgets.dart](../dunya_ulkeleri_flutter/lib/screens/conquest_practice_screen/widgets.dart) | Kaynak | Dünya fethi ekranının yardımcı widgetlar bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/country_detail_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [detail_card_impl.dart](../dunya_ulkeleri_flutter/lib/screens/country_detail_screen/detail_card_impl.dart) | Kaynak | Ülke/harita ekranının detail card impl bölümü. |
| [flag_card_impl.dart](../dunya_ulkeleri_flutter/lib/screens/country_detail_screen/flag_card_impl.dart) | Kaynak | Ülke/harita ekranının flag card impl bölümü. |
| [location_card_impl.dart](../dunya_ulkeleri_flutter/lib/screens/country_detail_screen/location_card_impl.dart) | Kaynak | Ülke/harita ekranının location card impl bölümü. |
| [section_card.dart](../dunya_ulkeleri_flutter/lib/screens/country_detail_screen/section_card.dart) | Kaynak | Ülke/harita ekranının section card bölümü. |
| [view.dart](../dunya_ulkeleri_flutter/lib/screens/country_detail_screen/view.dart) | Kaynak | Ülke/harita ekranının ekran düzeni bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/dashboard_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [hero_nav_cards.dart](../dunya_ulkeleri_flutter/lib/screens/dashboard_screen/hero_nav_cards.dart) | Kaynak | Anasayfa ekranının hero nav cards bölümü. |
| [models.dart](../dunya_ulkeleri_flutter/lib/screens/dashboard_screen/models.dart) | Kaynak | Anasayfa ekranının görünüm modelleri bölümü. |
| [streak_recent_cards.dart](../dunya_ulkeleri_flutter/lib/screens/dashboard_screen/streak_recent_cards.dart) | Kaynak | Anasayfa ekranının streak recent cards bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/dictionary_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [scrollable.dart](../dunya_ulkeleri_flutter/lib/screens/dictionary_screen/scrollable.dart) | Kaynak | Sözlük ekranının kaydırılabilir düzen bölümü. |
| [view.dart](../dunya_ulkeleri_flutter/lib/screens/dictionary_screen/view.dart) | Kaynak | Sözlük ekranının ekran düzeni bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/duel_entry_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [actions.dart](../dunya_ulkeleri_flutter/lib/screens/duel_entry_screen/actions.dart) | Kaynak | Düello ekranının işlem bağları bölümü. |
| [content.dart](../dunya_ulkeleri_flutter/lib/screens/duel_entry_screen/content.dart) | Kaynak | Düello ekranının içerik düzeni bölümü. |
| [pickers.dart](../dunya_ulkeleri_flutter/lib/screens/duel_entry_screen/pickers.dart) | Kaynak | Düello ekranının seçim kontrolleri bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/duel_game_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [header_card.dart](../dunya_ulkeleri_flutter/lib/screens/duel_game_screen/header_card.dart) | Kaynak | Düello ekranının header card bölümü. |
| [info_card.dart](../dunya_ulkeleri_flutter/lib/screens/duel_game_screen/info_card.dart) | Kaynak | Düello ekranının info card bölümü. |
| [question_card.dart](../dunya_ulkeleri_flutter/lib/screens/duel_game_screen/question_card.dart) | Kaynak | Düello ekranının question card bölümü. |
| [scoreboard_card.dart](../dunya_ulkeleri_flutter/lib/screens/duel_game_screen/scoreboard_card.dart) | Kaynak | Düello ekranının scoreboard card bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/game_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [answer_list_impl.dart](../dunya_ulkeleri_flutter/lib/screens/game_screen/answer_list_impl.dart) | Kaynak | Quiz ekranının answer list impl bölümü. |
| [body_impl.dart](../dunya_ulkeleri_flutter/lib/screens/game_screen/body_impl.dart) | Kaynak | Quiz ekranının body impl bölümü. |
| [flag_question.dart](../dunya_ulkeleri_flutter/lib/screens/game_screen/flag_question.dart) | Kaynak | Quiz ekranının flag question bölümü. |
| [game_over_impl.dart](../dunya_ulkeleri_flutter/lib/screens/game_screen/game_over_impl.dart) | Kaynak | Quiz ekranının game over impl bölümü. |
| [score_progress_widget.dart](../dunya_ulkeleri_flutter/lib/screens/game_screen/score_progress_widget.dart) | Kaynak | Quiz ekranının score progress widget bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/home_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [cards.dart](../dunya_ulkeleri_flutter/lib/screens/home_screen/cards.dart) | Kaynak | Oyun merkezi ekranının cards bölümü. |
| [cards_modes.dart](../dunya_ulkeleri_flutter/lib/screens/home_screen/cards_modes.dart) | Kaynak | Oyun merkezi ekranının cards modes bölümü. |
| [category_tile.dart](../dunya_ulkeleri_flutter/lib/screens/home_screen/category_tile.dart) | Kaynak | Oyun merkezi ekranının category tile bölümü. |
| [free_mode_sheet.dart](../dunya_ulkeleri_flutter/lib/screens/home_screen/free_mode_sheet.dart) | Kaynak | Oyun merkezi ekranının free mode sheet bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/leaderboard_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [league_widgets.dart](../dunya_ulkeleri_flutter/lib/screens/leaderboard_screen/league_widgets.dart) | Kaynak | Sıralama ekranının league widgets bölümü. |
| [podium_widgets.dart](../dunya_ulkeleri_flutter/lib/screens/leaderboard_screen/podium_widgets.dart) | Kaynak | Sıralama ekranının podium widgets bölümü. |
| [rank_widgets.dart](../dunya_ulkeleri_flutter/lib/screens/leaderboard_screen/rank_widgets.dart) | Kaynak | Sıralama ekranının rank widgets bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/mistake_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [progress_widgets.dart](../dunya_ulkeleri_flutter/lib/screens/mistake_screen/progress_widgets.dart) | Kaynak | Hata defteri ekranının progress widgets bölümü. |
| [widgets.dart](../dunya_ulkeleri_flutter/lib/screens/mistake_screen/widgets.dart) | Kaynak | Hata defteri ekranının yardımcı widgetlar bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/profile_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [analysis_widgets.dart](../dunya_ulkeleri_flutter/lib/screens/profile_screen/analysis_widgets.dart) | Kaynak | Profil ekranının analysis widgets bölümü. |
| [bottom_sheets.dart](../dunya_ulkeleri_flutter/lib/screens/profile_screen/bottom_sheets.dart) | Kaynak | Profil ekranının alt paneller bölümü. |
| [content.dart](../dunya_ulkeleri_flutter/lib/screens/profile_screen/content.dart) | Kaynak | Profil ekranının içerik düzeni bölümü. |
| [league_widgets.dart](../dunya_ulkeleri_flutter/lib/screens/profile_screen/league_widgets.dart) | Kaynak | Profil ekranının league widgets bölümü. |
| [logic.dart](../dunya_ulkeleri_flutter/lib/screens/profile_screen/logic.dart) | Kaynak | Profil ekranının ekran davranışı bölümü. |
| [mastery.dart](../dunya_ulkeleri_flutter/lib/screens/profile_screen/mastery.dart) | Kaynak | Profil ekranının uzmanlık/ilerleme bölümü. |
| [stats_and_tier.dart](../dunya_ulkeleri_flutter/lib/screens/profile_screen/stats_and_tier.dart) | Kaynak | Profil ekranının stats and tier bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/setup_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [delete_account_dialog.dart](../dunya_ulkeleri_flutter/lib/screens/setup_screen/delete_account_dialog.dart) | Kaynak | Kurulum/ayar ekranının delete account dialog bölümü. |
| [leaderboard_name_preference.dart](../dunya_ulkeleri_flutter/lib/screens/setup_screen/leaderboard_name_preference.dart) | Kaynak | Kurulum/ayar ekranının leaderboard name preference bölümü. |

### `dunya_ulkeleri_flutter/lib/screens/world_map_screen/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [helpers.dart](../dunya_ulkeleri_flutter/lib/screens/world_map_screen/helpers.dart) | Kaynak | Dünya haritası ekranının yardımcı işlemler bölümü. |
| [widgets.dart](../dunya_ulkeleri_flutter/lib/screens/world_map_screen/widgets.dart) | Kaynak | Dünya haritası ekranının yardımcı widgetlar bölümü. |

### `dunya_ulkeleri_flutter/lib/services/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [active_match_store.dart](../dunya_ulkeleri_flutter/lib/services/active_match_store.dart) | Kaynak | Aktif maçı kullanıcıya bağlayan güvenli yerel kayıt. |
| [api_exception.dart](../dunya_ulkeleri_flutter/lib/services/api_exception.dart) | Kaynak | İstemci API hata modeli. |
| [auth_service.dart](../dunya_ulkeleri_flutter/lib/services/auth_service.dart) | Kaynak | Kimlik/oturum backend API erişim servisi. |
| [conquest_api_service.dart](../dunya_ulkeleri_flutter/lib/services/conquest_api_service.dart) | Kaynak | Dünya fethi backend API erişim servisi. |
| [conquest_websocket_service.dart](../dunya_ulkeleri_flutter/lib/services/conquest_websocket_service.dart) | Kaynak | Dünya fethi STOMP bağlantı/abonelik servisi. |
| [country_catalog_service.dart](../dunya_ulkeleri_flutter/lib/services/country_catalog_service.dart) | Kaynak | Ülke kataloğunu yükleme/sorgulama. |
| [country_detail_service.dart](../dunya_ulkeleri_flutter/lib/services/country_detail_service.dart) | Kaynak | Ülke ayrıntı verilerine erişim. |
| [country_match_service.dart](../dunya_ulkeleri_flutter/lib/services/country_match_service.dart) | Kaynak | Ülke adı/kodu eşlemesi. |
| [duel_api_service.dart](../dunya_ulkeleri_flutter/lib/services/duel_api_service.dart) | Kaynak | Düello backend API erişim servisi. |
| [duel_websocket_service.dart](../dunya_ulkeleri_flutter/lib/services/duel_websocket_service.dart) | Kaynak | Düello STOMP bağlantı/abonelik servisi. |
| [game_service.dart](../dunya_ulkeleri_flutter/lib/services/game_service.dart) | Kaynak | Quiz backend API erişim servisi. |
| [google_sign_in_session.dart](../dunya_ulkeleri_flutter/lib/services/google_sign_in_session.dart) | Kaynak | Google oturum yaşam döngüsü. |
| [iso_country_service.dart](../dunya_ulkeleri_flutter/lib/services/iso_country_service.dart) | Kaynak | Ülke adı/ISO karşılıkları. |
| [map_geojson_decoder.dart](../dunya_ulkeleri_flutter/lib/services/map_geojson_decoder.dart) | Kaynak | GeoJSON verisini harita geometrisine dönüştürme. |
| [multiplayer_history_service.dart](../dunya_ulkeleri_flutter/lib/services/multiplayer_history_service.dart) | Kaynak | Çok oyunculu oyun backend API erişim servisi. |
| [user.service.dart](../dunya_ulkeleri_flutter/lib/services/user.service.dart) | Kaynak | Kullanıcı/profil backend API erişim servisi. |

### `dunya_ulkeleri_flutter/lib/theme/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [app_theme.dart](../dunya_ulkeleri_flutter/lib/theme/app_theme.dart) | Kaynak | Koyu mavi tema ve ortak görsel tokenlar. |

### `dunya_ulkeleri_flutter/lib/utils/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [color_hex_utils.dart](../dunya_ulkeleri_flutter/lib/utils/color_hex_utils.dart) | Kaynak | Hex renk dönüşümü. |
| [error_message_utils.dart](../dunya_ulkeleri_flutter/lib/utils/error_message_utils.dart) | Kaynak | Kullanıcıya gösterilecek hata metinleri. |
| [legal_links.dart](../dunya_ulkeleri_flutter/lib/utils/legal_links.dart) | Kaynak | Gizlilik/hesap silme bağlantıları. |
| [page_trasitions.dart](../dunya_ulkeleri_flutter/lib/utils/page_trasitions.dart) | Kaynak | Sayfa geçiş animasyonları. |

### `dunya_ulkeleri_flutter/lib/widgets/`

Mobil model/Provider/servis/ekran/widget katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [answer_button.dart](../dunya_ulkeleri_flutter/lib/widgets/answer_button.dart) | Kaynak | Şık ve doğru/yanlış durum butonu. |
| [app_avatar.dart](../dunya_ulkeleri_flutter/lib/widgets/app_avatar.dart) | Kaynak | Hazır/özel kullanıcı avatarı. |
| [geo_background.dart](../dunya_ulkeleri_flutter/lib/widgets/geo_background.dart) | Kaynak | Ortak coğrafi arka plan. |
| [geo_bottom_nav.dart](../dunya_ulkeleri_flutter/lib/widgets/geo_bottom_nav.dart) | Kaynak | Alt navigasyon çubuğu. |
| [geo_top_bar.dart](../dunya_ulkeleri_flutter/lib/widgets/geo_top_bar.dart) | Kaynak | Ortak üst bilgi/başlık. |
| [glass_card.dart](../dunya_ulkeleri_flutter/lib/widgets/glass_card.dart) | Kaynak | Ortak katmanlı kart yüzeyi. |
| [google_button.dart](../dunya_ulkeleri_flutter/lib/widgets/google_button.dart) | Kaynak | Platforma göre Google düğmesi seçimi. |
| [google_button_stub.dart](../dunya_ulkeleri_flutter/lib/widgets/google_button_stub.dart) | Kaynak | Native/diğer platform Google düğmesi. |
| [google_button_web.dart](../dunya_ulkeleri_flutter/lib/widgets/google_button_web.dart) | Kaynak | Flutter tarayıcı Google düğmesi; TypeScript web uygulaması değildir. |

### `dunya_ulkeleri_flutter/tools/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [generate_country_catalog.dart](../dunya_ulkeleri_flutter/tools/generate_country_catalog.dart) | Kaynak | Ülke/ISO/harita verisinden mobil katalog üretimi. |
| [geometry_representative_point.dart](../dunya_ulkeleri_flutter/tools/geometry_representative_point.dart) | Kaynak | Ülke geometrisine temsil noktası hesaplama. |
| [simplify_world_map_geojson.py](../dunya_ulkeleri_flutter/tools/simplify_world_map_geojson.py) | Kaynak | Harita geometrisini sadeleştirme. |

### `dunya_ulkeleri_flutter/web/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [favicon.png](../dunya_ulkeleri_flutter/web/favicon.png) | Yapılandırma | Uygulama/platform ikon veya görsel varlığı (`favicon.png`). |
| [index.html](../dunya_ulkeleri_flutter/web/index.html) | Yapılandırma | Flutter tarayıcı platformu başlangıcı; ayrı TypeScript istemcisi değildir. |
| [manifest.json](../dunya_ulkeleri_flutter/web/manifest.json) | Yapılandırma | Flutter tarayıcı PWA adı/görünümü/ikon bildirimi. |

### `dunya_ulkeleri_flutter/web/icons/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [Icon-192.png](../dunya_ulkeleri_flutter/web/icons/Icon-192.png) | Yapılandırma | Uygulama/platform ikon veya görsel varlığı (`Icon-192.png`). |
| [Icon-512.png](../dunya_ulkeleri_flutter/web/icons/Icon-512.png) | Yapılandırma | Uygulama/platform ikon veya görsel varlığı (`Icon-512.png`). |
| [Icon-maskable-192.png](../dunya_ulkeleri_flutter/web/icons/Icon-maskable-192.png) | Yapılandırma | Uygulama/platform ikon veya görsel varlığı (`Icon-maskable-192.png`). |
| [Icon-maskable-512.png](../dunya_ulkeleri_flutter/web/icons/Icon-maskable-512.png) | Yapılandırma | Uygulama/platform ikon veya görsel varlığı (`Icon-maskable-512.png`). |

### `dunya_ulkeleri_flutter/windows/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.gitignore](../dunya_ulkeleri_flutter/windows/.gitignore) | Yapılandırma | Bu modüle özgü Git dışı dosya/klasör kuralları. |
| [CMakeLists.txt](../dunya_ulkeleri_flutter/windows/CMakeLists.txt) | Yapılandırma | Windows ana proje CMake derleme tanımı. |

### `dunya_ulkeleri_flutter/windows/flutter/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [CMakeLists.txt](../dunya_ulkeleri_flutter/windows/flutter/CMakeLists.txt) | Yapılandırma | Windows Flutter motoru CMake derleme tanımı. |
| [generated_plugin_registrant.cc](../dunya_ulkeleri_flutter/windows/flutter/generated_plugin_registrant.cc) | Üretilen | Flutter tarafından üretilen Windows eklenti kayıt/derleme dosyası. |
| [generated_plugin_registrant.h](../dunya_ulkeleri_flutter/windows/flutter/generated_plugin_registrant.h) | Üretilen | Flutter tarafından üretilen Windows eklenti kayıt/derleme dosyası. |
| [generated_plugins.cmake](../dunya_ulkeleri_flutter/windows/flutter/generated_plugins.cmake) | Üretilen | Flutter tarafından üretilen Windows eklenti kayıt/derleme dosyası. |

### `dunya_ulkeleri_flutter/windows/runner/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [CMakeLists.txt](../dunya_ulkeleri_flutter/windows/runner/CMakeLists.txt) | Yapılandırma | Windows runner CMake derleme tanımı. |
| [Runner.rc](../dunya_ulkeleri_flutter/windows/runner/Runner.rc) | Yapılandırma | Windows uygulama sürümü, kaynakları ve yürütülebilir bildirimi. |
| [flutter_window.cpp](../dunya_ulkeleri_flutter/windows/runner/flutter_window.cpp) | Kaynak | Windows native pencere/Flutter başlatma altyapısı (`flutter_window`). |
| [flutter_window.h](../dunya_ulkeleri_flutter/windows/runner/flutter_window.h) | Kaynak | Windows native pencere/Flutter başlatma altyapısı (`flutter_window`). |
| [main.cpp](../dunya_ulkeleri_flutter/windows/runner/main.cpp) | Kaynak | Windows native pencere/Flutter başlatma altyapısı (`main`). |
| [resource.h](../dunya_ulkeleri_flutter/windows/runner/resource.h) | Kaynak | Windows uygulama sürümü, kaynakları ve yürütülebilir bildirimi. |
| [runner.exe.manifest](../dunya_ulkeleri_flutter/windows/runner/runner.exe.manifest) | Yapılandırma | Windows uygulama sürümü, kaynakları ve yürütülebilir bildirimi. |
| [utils.cpp](../dunya_ulkeleri_flutter/windows/runner/utils.cpp) | Kaynak | Windows native pencere/Flutter başlatma altyapısı (`utils`). |
| [utils.h](../dunya_ulkeleri_flutter/windows/runner/utils.h) | Kaynak | Windows native pencere/Flutter başlatma altyapısı (`utils`). |
| [win32_window.cpp](../dunya_ulkeleri_flutter/windows/runner/win32_window.cpp) | Kaynak | Windows native pencere/Flutter başlatma altyapısı (`win32_window`). |
| [win32_window.h](../dunya_ulkeleri_flutter/windows/runner/win32_window.h) | Kaynak | Windows native pencere/Flutter başlatma altyapısı (`win32_window`). |

### `dunya_ulkeleri_flutter/windows/runner/resources/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [app_icon.ico](../dunya_ulkeleri_flutter/windows/runner/resources/app_icon.ico) | Yapılandırma | Uygulama/platform ikon veya görsel varlığı (`app_icon.ico`). |

### `dunya_ulkeleri_web/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [.env.example](../dunya_ulkeleri_web/.env.example) | Yapılandırma | Gerekli ortam değişkenlerinin paylaşılabilir şablonu; gerçek değerler buraya alınmaz. |
| [.gitignore](../dunya_ulkeleri_web/.gitignore) | Yapılandırma | Bu modüle özgü Git dışı dosya/klasör kuralları. |
| [DESIGN.md](../dunya_ulkeleri_web/DESIGN.md) | Belge | Belge: Web uyarlamasının görsel kaynakları. |
| [PRODUCT.md](../dunya_ulkeleri_web/PRODUCT.md) | Belge | Belge: Dünya Pusulası web. |
| [README.md](../dunya_ulkeleri_web/README.md) | Belge | Belge: Dünya Pusulası web. |
| [index.html](../dunya_ulkeleri_web/index.html) | Yapılandırma | TypeScript uygulamasının HTML başlangıcı. |
| [package-lock.json](../dunya_ulkeleri_web/package-lock.json) | Yapılandırma | Web npm bağımlılık ağacının kesin sürüm kilidi. |
| [package.json](../dunya_ulkeleri_web/package.json) | Yapılandırma | Web npm bağımlılıkları ve dev/build/start komutları; testler backend içindedir. |
| [tsconfig.json](../dunya_ulkeleri_web/tsconfig.json) | Yapılandırma | TypeScript tip/modül ve derleyici kuralları. |
| [vite.config.ts](../dunya_ulkeleri_web/vite.config.ts) | Kaynak | Web geliştirme sunucusu, backend proxy, /web taban yolu ve dist derlemesi. |

### `dunya_ulkeleri_web/public/assets/avatars/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [avatar_1.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_1.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_1`). |
| [avatar_10.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_10.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_10`). |
| [avatar_11.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_11.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_11`). |
| [avatar_12.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_12.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_12`). |
| [avatar_13.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_13.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_13`). |
| [avatar_14.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_14.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_14`). |
| [avatar_15.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_15.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_15`). |
| [avatar_2.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_2.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_2`). |
| [avatar_3.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_3.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_3`). |
| [avatar_4.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_4.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_4`). |
| [avatar_5.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_5.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_5`). |
| [avatar_6.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_6.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_6`). |
| [avatar_7.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_7.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_7`). |
| [avatar_8.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_8.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_8`). |
| [avatar_9.png](../dunya_ulkeleri_web/public/assets/avatars/avatar_9.png) | Varlık | Seçilebilir kullanıcı avatar görseli (`avatar_9`). |

### `dunya_ulkeleri_web/public/assets/countries/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [country_catalog.json](../dunya_ulkeleri_web/public/assets/countries/country_catalog.json) | Varlık | 195 ülkenin sabit uygulama kataloğu. |
| [iso-codes.json](../dunya_ulkeleri_web/public/assets/countries/iso-codes.json) | Varlık | Ülke adları/ISO kodu eşleme verisi. |

### `dunya_ulkeleri_web/public/assets/flags/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [LICENSE](../dunya_ulkeleri_web/public/assets/flags/LICENSE) | Varlık | Bayrak paketi lisans metni. |
| [ad.svg](../dunya_ulkeleri_web/public/assets/flags/ad.svg) | Varlık | `AD` ISO kodunun SVG bayrağı. |
| [ae.svg](../dunya_ulkeleri_web/public/assets/flags/ae.svg) | Varlık | `AE` ISO kodunun SVG bayrağı. |
| [af.svg](../dunya_ulkeleri_web/public/assets/flags/af.svg) | Varlık | `AF` ISO kodunun SVG bayrağı. |
| [ag.svg](../dunya_ulkeleri_web/public/assets/flags/ag.svg) | Varlık | `AG` ISO kodunun SVG bayrağı. |
| [al.svg](../dunya_ulkeleri_web/public/assets/flags/al.svg) | Varlık | `AL` ISO kodunun SVG bayrağı. |
| [am.svg](../dunya_ulkeleri_web/public/assets/flags/am.svg) | Varlık | `AM` ISO kodunun SVG bayrağı. |
| [ao.svg](../dunya_ulkeleri_web/public/assets/flags/ao.svg) | Varlık | `AO` ISO kodunun SVG bayrağı. |
| [ar.svg](../dunya_ulkeleri_web/public/assets/flags/ar.svg) | Varlık | `AR` ISO kodunun SVG bayrağı. |
| [at.svg](../dunya_ulkeleri_web/public/assets/flags/at.svg) | Varlık | `AT` ISO kodunun SVG bayrağı. |
| [au.svg](../dunya_ulkeleri_web/public/assets/flags/au.svg) | Varlık | `AU` ISO kodunun SVG bayrağı. |
| [az.svg](../dunya_ulkeleri_web/public/assets/flags/az.svg) | Varlık | `AZ` ISO kodunun SVG bayrağı. |
| [ba.svg](../dunya_ulkeleri_web/public/assets/flags/ba.svg) | Varlık | `BA` ISO kodunun SVG bayrağı. |
| [bb.svg](../dunya_ulkeleri_web/public/assets/flags/bb.svg) | Varlık | `BB` ISO kodunun SVG bayrağı. |
| [bd.svg](../dunya_ulkeleri_web/public/assets/flags/bd.svg) | Varlık | `BD` ISO kodunun SVG bayrağı. |
| [be.svg](../dunya_ulkeleri_web/public/assets/flags/be.svg) | Varlık | `BE` ISO kodunun SVG bayrağı. |
| [bf.svg](../dunya_ulkeleri_web/public/assets/flags/bf.svg) | Varlık | `BF` ISO kodunun SVG bayrağı. |
| [bg.svg](../dunya_ulkeleri_web/public/assets/flags/bg.svg) | Varlık | `BG` ISO kodunun SVG bayrağı. |
| [bh.svg](../dunya_ulkeleri_web/public/assets/flags/bh.svg) | Varlık | `BH` ISO kodunun SVG bayrağı. |
| [bi.svg](../dunya_ulkeleri_web/public/assets/flags/bi.svg) | Varlık | `BI` ISO kodunun SVG bayrağı. |
| [bj.svg](../dunya_ulkeleri_web/public/assets/flags/bj.svg) | Varlık | `BJ` ISO kodunun SVG bayrağı. |
| [bn.svg](../dunya_ulkeleri_web/public/assets/flags/bn.svg) | Varlık | `BN` ISO kodunun SVG bayrağı. |
| [bo.svg](../dunya_ulkeleri_web/public/assets/flags/bo.svg) | Varlık | `BO` ISO kodunun SVG bayrağı. |
| [br.svg](../dunya_ulkeleri_web/public/assets/flags/br.svg) | Varlık | `BR` ISO kodunun SVG bayrağı. |
| [bs.svg](../dunya_ulkeleri_web/public/assets/flags/bs.svg) | Varlık | `BS` ISO kodunun SVG bayrağı. |
| [bt.svg](../dunya_ulkeleri_web/public/assets/flags/bt.svg) | Varlık | `BT` ISO kodunun SVG bayrağı. |
| [bw.svg](../dunya_ulkeleri_web/public/assets/flags/bw.svg) | Varlık | `BW` ISO kodunun SVG bayrağı. |
| [by.svg](../dunya_ulkeleri_web/public/assets/flags/by.svg) | Varlık | `BY` ISO kodunun SVG bayrağı. |
| [bz.svg](../dunya_ulkeleri_web/public/assets/flags/bz.svg) | Varlık | `BZ` ISO kodunun SVG bayrağı. |
| [ca.svg](../dunya_ulkeleri_web/public/assets/flags/ca.svg) | Varlık | `CA` ISO kodunun SVG bayrağı. |
| [cd.svg](../dunya_ulkeleri_web/public/assets/flags/cd.svg) | Varlık | `CD` ISO kodunun SVG bayrağı. |
| [cf.svg](../dunya_ulkeleri_web/public/assets/flags/cf.svg) | Varlık | `CF` ISO kodunun SVG bayrağı. |
| [cg.svg](../dunya_ulkeleri_web/public/assets/flags/cg.svg) | Varlık | `CG` ISO kodunun SVG bayrağı. |
| [ch.svg](../dunya_ulkeleri_web/public/assets/flags/ch.svg) | Varlık | `CH` ISO kodunun SVG bayrağı. |
| [ci.svg](../dunya_ulkeleri_web/public/assets/flags/ci.svg) | Varlık | `CI` ISO kodunun SVG bayrağı. |
| [cl.svg](../dunya_ulkeleri_web/public/assets/flags/cl.svg) | Varlık | `CL` ISO kodunun SVG bayrağı. |
| [cm.svg](../dunya_ulkeleri_web/public/assets/flags/cm.svg) | Varlık | `CM` ISO kodunun SVG bayrağı. |
| [cn.svg](../dunya_ulkeleri_web/public/assets/flags/cn.svg) | Varlık | `CN` ISO kodunun SVG bayrağı. |
| [co.svg](../dunya_ulkeleri_web/public/assets/flags/co.svg) | Varlık | `CO` ISO kodunun SVG bayrağı. |
| [cr.svg](../dunya_ulkeleri_web/public/assets/flags/cr.svg) | Varlık | `CR` ISO kodunun SVG bayrağı. |
| [cu.svg](../dunya_ulkeleri_web/public/assets/flags/cu.svg) | Varlık | `CU` ISO kodunun SVG bayrağı. |
| [cv.svg](../dunya_ulkeleri_web/public/assets/flags/cv.svg) | Varlık | `CV` ISO kodunun SVG bayrağı. |
| [cy.svg](../dunya_ulkeleri_web/public/assets/flags/cy.svg) | Varlık | `CY` ISO kodunun SVG bayrağı. |
| [cz.svg](../dunya_ulkeleri_web/public/assets/flags/cz.svg) | Varlık | `CZ` ISO kodunun SVG bayrağı. |
| [de.svg](../dunya_ulkeleri_web/public/assets/flags/de.svg) | Varlık | `DE` ISO kodunun SVG bayrağı. |
| [dj.svg](../dunya_ulkeleri_web/public/assets/flags/dj.svg) | Varlık | `DJ` ISO kodunun SVG bayrağı. |
| [dk.svg](../dunya_ulkeleri_web/public/assets/flags/dk.svg) | Varlık | `DK` ISO kodunun SVG bayrağı. |
| [dm.svg](../dunya_ulkeleri_web/public/assets/flags/dm.svg) | Varlık | `DM` ISO kodunun SVG bayrağı. |
| [do.svg](../dunya_ulkeleri_web/public/assets/flags/do.svg) | Varlık | `DO` ISO kodunun SVG bayrağı. |
| [dz.svg](../dunya_ulkeleri_web/public/assets/flags/dz.svg) | Varlık | `DZ` ISO kodunun SVG bayrağı. |
| [ec.svg](../dunya_ulkeleri_web/public/assets/flags/ec.svg) | Varlık | `EC` ISO kodunun SVG bayrağı. |
| [ee.svg](../dunya_ulkeleri_web/public/assets/flags/ee.svg) | Varlık | `EE` ISO kodunun SVG bayrağı. |
| [eg.svg](../dunya_ulkeleri_web/public/assets/flags/eg.svg) | Varlık | `EG` ISO kodunun SVG bayrağı. |
| [er.svg](../dunya_ulkeleri_web/public/assets/flags/er.svg) | Varlık | `ER` ISO kodunun SVG bayrağı. |
| [es.svg](../dunya_ulkeleri_web/public/assets/flags/es.svg) | Varlık | `ES` ISO kodunun SVG bayrağı. |
| [et.svg](../dunya_ulkeleri_web/public/assets/flags/et.svg) | Varlık | `ET` ISO kodunun SVG bayrağı. |
| [fi.svg](../dunya_ulkeleri_web/public/assets/flags/fi.svg) | Varlık | `FI` ISO kodunun SVG bayrağı. |
| [fj.svg](../dunya_ulkeleri_web/public/assets/flags/fj.svg) | Varlık | `FJ` ISO kodunun SVG bayrağı. |
| [fm.svg](../dunya_ulkeleri_web/public/assets/flags/fm.svg) | Varlık | `FM` ISO kodunun SVG bayrağı. |
| [fr.svg](../dunya_ulkeleri_web/public/assets/flags/fr.svg) | Varlık | `FR` ISO kodunun SVG bayrağı. |
| [ga.svg](../dunya_ulkeleri_web/public/assets/flags/ga.svg) | Varlık | `GA` ISO kodunun SVG bayrağı. |
| [gb.svg](../dunya_ulkeleri_web/public/assets/flags/gb.svg) | Varlık | `GB` ISO kodunun SVG bayrağı. |
| [gd.svg](../dunya_ulkeleri_web/public/assets/flags/gd.svg) | Varlık | `GD` ISO kodunun SVG bayrağı. |
| [ge.svg](../dunya_ulkeleri_web/public/assets/flags/ge.svg) | Varlık | `GE` ISO kodunun SVG bayrağı. |
| [gh.svg](../dunya_ulkeleri_web/public/assets/flags/gh.svg) | Varlık | `GH` ISO kodunun SVG bayrağı. |
| [gm.svg](../dunya_ulkeleri_web/public/assets/flags/gm.svg) | Varlık | `GM` ISO kodunun SVG bayrağı. |
| [gn.svg](../dunya_ulkeleri_web/public/assets/flags/gn.svg) | Varlık | `GN` ISO kodunun SVG bayrağı. |
| [gq.svg](../dunya_ulkeleri_web/public/assets/flags/gq.svg) | Varlık | `GQ` ISO kodunun SVG bayrağı. |
| [gr.svg](../dunya_ulkeleri_web/public/assets/flags/gr.svg) | Varlık | `GR` ISO kodunun SVG bayrağı. |
| [gt.svg](../dunya_ulkeleri_web/public/assets/flags/gt.svg) | Varlık | `GT` ISO kodunun SVG bayrağı. |
| [gw.svg](../dunya_ulkeleri_web/public/assets/flags/gw.svg) | Varlık | `GW` ISO kodunun SVG bayrağı. |
| [gy.svg](../dunya_ulkeleri_web/public/assets/flags/gy.svg) | Varlık | `GY` ISO kodunun SVG bayrağı. |
| [hn.svg](../dunya_ulkeleri_web/public/assets/flags/hn.svg) | Varlık | `HN` ISO kodunun SVG bayrağı. |
| [hr.svg](../dunya_ulkeleri_web/public/assets/flags/hr.svg) | Varlık | `HR` ISO kodunun SVG bayrağı. |
| [ht.svg](../dunya_ulkeleri_web/public/assets/flags/ht.svg) | Varlık | `HT` ISO kodunun SVG bayrağı. |
| [hu.svg](../dunya_ulkeleri_web/public/assets/flags/hu.svg) | Varlık | `HU` ISO kodunun SVG bayrağı. |
| [id.svg](../dunya_ulkeleri_web/public/assets/flags/id.svg) | Varlık | `ID` ISO kodunun SVG bayrağı. |
| [ie.svg](../dunya_ulkeleri_web/public/assets/flags/ie.svg) | Varlık | `IE` ISO kodunun SVG bayrağı. |
| [il.svg](../dunya_ulkeleri_web/public/assets/flags/il.svg) | Varlık | `IL` ISO kodunun SVG bayrağı. |
| [in.svg](../dunya_ulkeleri_web/public/assets/flags/in.svg) | Varlık | `IN` ISO kodunun SVG bayrağı. |
| [iq.svg](../dunya_ulkeleri_web/public/assets/flags/iq.svg) | Varlık | `IQ` ISO kodunun SVG bayrağı. |
| [ir.svg](../dunya_ulkeleri_web/public/assets/flags/ir.svg) | Varlık | `IR` ISO kodunun SVG bayrağı. |
| [is.svg](../dunya_ulkeleri_web/public/assets/flags/is.svg) | Varlık | `IS` ISO kodunun SVG bayrağı. |
| [it.svg](../dunya_ulkeleri_web/public/assets/flags/it.svg) | Varlık | `IT` ISO kodunun SVG bayrağı. |
| [jm.svg](../dunya_ulkeleri_web/public/assets/flags/jm.svg) | Varlık | `JM` ISO kodunun SVG bayrağı. |
| [jo.svg](../dunya_ulkeleri_web/public/assets/flags/jo.svg) | Varlık | `JO` ISO kodunun SVG bayrağı. |
| [jp.svg](../dunya_ulkeleri_web/public/assets/flags/jp.svg) | Varlık | `JP` ISO kodunun SVG bayrağı. |
| [ke.svg](../dunya_ulkeleri_web/public/assets/flags/ke.svg) | Varlık | `KE` ISO kodunun SVG bayrağı. |
| [kg.svg](../dunya_ulkeleri_web/public/assets/flags/kg.svg) | Varlık | `KG` ISO kodunun SVG bayrağı. |
| [kh.svg](../dunya_ulkeleri_web/public/assets/flags/kh.svg) | Varlık | `KH` ISO kodunun SVG bayrağı. |
| [ki.svg](../dunya_ulkeleri_web/public/assets/flags/ki.svg) | Varlık | `KI` ISO kodunun SVG bayrağı. |
| [km.svg](../dunya_ulkeleri_web/public/assets/flags/km.svg) | Varlık | `KM` ISO kodunun SVG bayrağı. |
| [kn.svg](../dunya_ulkeleri_web/public/assets/flags/kn.svg) | Varlık | `KN` ISO kodunun SVG bayrağı. |
| [kp.svg](../dunya_ulkeleri_web/public/assets/flags/kp.svg) | Varlık | `KP` ISO kodunun SVG bayrağı. |
| [kr.svg](../dunya_ulkeleri_web/public/assets/flags/kr.svg) | Varlık | `KR` ISO kodunun SVG bayrağı. |
| [kw.svg](../dunya_ulkeleri_web/public/assets/flags/kw.svg) | Varlık | `KW` ISO kodunun SVG bayrağı. |
| [kz.svg](../dunya_ulkeleri_web/public/assets/flags/kz.svg) | Varlık | `KZ` ISO kodunun SVG bayrağı. |
| [la.svg](../dunya_ulkeleri_web/public/assets/flags/la.svg) | Varlık | `LA` ISO kodunun SVG bayrağı. |
| [lb.svg](../dunya_ulkeleri_web/public/assets/flags/lb.svg) | Varlık | `LB` ISO kodunun SVG bayrağı. |
| [lc.svg](../dunya_ulkeleri_web/public/assets/flags/lc.svg) | Varlık | `LC` ISO kodunun SVG bayrağı. |
| [li.svg](../dunya_ulkeleri_web/public/assets/flags/li.svg) | Varlık | `LI` ISO kodunun SVG bayrağı. |
| [lk.svg](../dunya_ulkeleri_web/public/assets/flags/lk.svg) | Varlık | `LK` ISO kodunun SVG bayrağı. |
| [lr.svg](../dunya_ulkeleri_web/public/assets/flags/lr.svg) | Varlık | `LR` ISO kodunun SVG bayrağı. |
| [ls.svg](../dunya_ulkeleri_web/public/assets/flags/ls.svg) | Varlık | `LS` ISO kodunun SVG bayrağı. |
| [lt.svg](../dunya_ulkeleri_web/public/assets/flags/lt.svg) | Varlık | `LT` ISO kodunun SVG bayrağı. |
| [lu.svg](../dunya_ulkeleri_web/public/assets/flags/lu.svg) | Varlık | `LU` ISO kodunun SVG bayrağı. |
| [lv.svg](../dunya_ulkeleri_web/public/assets/flags/lv.svg) | Varlık | `LV` ISO kodunun SVG bayrağı. |
| [ly.svg](../dunya_ulkeleri_web/public/assets/flags/ly.svg) | Varlık | `LY` ISO kodunun SVG bayrağı. |
| [ma.svg](../dunya_ulkeleri_web/public/assets/flags/ma.svg) | Varlık | `MA` ISO kodunun SVG bayrağı. |
| [mc.svg](../dunya_ulkeleri_web/public/assets/flags/mc.svg) | Varlık | `MC` ISO kodunun SVG bayrağı. |
| [md.svg](../dunya_ulkeleri_web/public/assets/flags/md.svg) | Varlık | `MD` ISO kodunun SVG bayrağı. |
| [me.svg](../dunya_ulkeleri_web/public/assets/flags/me.svg) | Varlık | `ME` ISO kodunun SVG bayrağı. |
| [mg.svg](../dunya_ulkeleri_web/public/assets/flags/mg.svg) | Varlık | `MG` ISO kodunun SVG bayrağı. |
| [mh.svg](../dunya_ulkeleri_web/public/assets/flags/mh.svg) | Varlık | `MH` ISO kodunun SVG bayrağı. |
| [mk.svg](../dunya_ulkeleri_web/public/assets/flags/mk.svg) | Varlık | `MK` ISO kodunun SVG bayrağı. |
| [ml.svg](../dunya_ulkeleri_web/public/assets/flags/ml.svg) | Varlık | `ML` ISO kodunun SVG bayrağı. |
| [mm.svg](../dunya_ulkeleri_web/public/assets/flags/mm.svg) | Varlık | `MM` ISO kodunun SVG bayrağı. |
| [mn.svg](../dunya_ulkeleri_web/public/assets/flags/mn.svg) | Varlık | `MN` ISO kodunun SVG bayrağı. |
| [mr.svg](../dunya_ulkeleri_web/public/assets/flags/mr.svg) | Varlık | `MR` ISO kodunun SVG bayrağı. |
| [mt.svg](../dunya_ulkeleri_web/public/assets/flags/mt.svg) | Varlık | `MT` ISO kodunun SVG bayrağı. |
| [mu.svg](../dunya_ulkeleri_web/public/assets/flags/mu.svg) | Varlık | `MU` ISO kodunun SVG bayrağı. |
| [mv.svg](../dunya_ulkeleri_web/public/assets/flags/mv.svg) | Varlık | `MV` ISO kodunun SVG bayrağı. |
| [mw.svg](../dunya_ulkeleri_web/public/assets/flags/mw.svg) | Varlık | `MW` ISO kodunun SVG bayrağı. |
| [mx.svg](../dunya_ulkeleri_web/public/assets/flags/mx.svg) | Varlık | `MX` ISO kodunun SVG bayrağı. |
| [my.svg](../dunya_ulkeleri_web/public/assets/flags/my.svg) | Varlık | `MY` ISO kodunun SVG bayrağı. |
| [mz.svg](../dunya_ulkeleri_web/public/assets/flags/mz.svg) | Varlık | `MZ` ISO kodunun SVG bayrağı. |
| [na.svg](../dunya_ulkeleri_web/public/assets/flags/na.svg) | Varlık | `NA` ISO kodunun SVG bayrağı. |
| [ne.svg](../dunya_ulkeleri_web/public/assets/flags/ne.svg) | Varlık | `NE` ISO kodunun SVG bayrağı. |
| [ng.svg](../dunya_ulkeleri_web/public/assets/flags/ng.svg) | Varlık | `NG` ISO kodunun SVG bayrağı. |
| [ni.svg](../dunya_ulkeleri_web/public/assets/flags/ni.svg) | Varlık | `NI` ISO kodunun SVG bayrağı. |
| [nl.svg](../dunya_ulkeleri_web/public/assets/flags/nl.svg) | Varlık | `NL` ISO kodunun SVG bayrağı. |
| [no.svg](../dunya_ulkeleri_web/public/assets/flags/no.svg) | Varlık | `NO` ISO kodunun SVG bayrağı. |
| [np.svg](../dunya_ulkeleri_web/public/assets/flags/np.svg) | Varlık | `NP` ISO kodunun SVG bayrağı. |
| [nr.svg](../dunya_ulkeleri_web/public/assets/flags/nr.svg) | Varlık | `NR` ISO kodunun SVG bayrağı. |
| [nz.svg](../dunya_ulkeleri_web/public/assets/flags/nz.svg) | Varlık | `NZ` ISO kodunun SVG bayrağı. |
| [om.svg](../dunya_ulkeleri_web/public/assets/flags/om.svg) | Varlık | `OM` ISO kodunun SVG bayrağı. |
| [pa.svg](../dunya_ulkeleri_web/public/assets/flags/pa.svg) | Varlık | `PA` ISO kodunun SVG bayrağı. |
| [pe.svg](../dunya_ulkeleri_web/public/assets/flags/pe.svg) | Varlık | `PE` ISO kodunun SVG bayrağı. |
| [pg.svg](../dunya_ulkeleri_web/public/assets/flags/pg.svg) | Varlık | `PG` ISO kodunun SVG bayrağı. |
| [ph.svg](../dunya_ulkeleri_web/public/assets/flags/ph.svg) | Varlık | `PH` ISO kodunun SVG bayrağı. |
| [pk.svg](../dunya_ulkeleri_web/public/assets/flags/pk.svg) | Varlık | `PK` ISO kodunun SVG bayrağı. |
| [pl.svg](../dunya_ulkeleri_web/public/assets/flags/pl.svg) | Varlık | `PL` ISO kodunun SVG bayrağı. |
| [ps.svg](../dunya_ulkeleri_web/public/assets/flags/ps.svg) | Varlık | `PS` ISO kodunun SVG bayrağı. |
| [pt.svg](../dunya_ulkeleri_web/public/assets/flags/pt.svg) | Varlık | `PT` ISO kodunun SVG bayrağı. |
| [pw.svg](../dunya_ulkeleri_web/public/assets/flags/pw.svg) | Varlık | `PW` ISO kodunun SVG bayrağı. |
| [py.svg](../dunya_ulkeleri_web/public/assets/flags/py.svg) | Varlık | `PY` ISO kodunun SVG bayrağı. |
| [qa.svg](../dunya_ulkeleri_web/public/assets/flags/qa.svg) | Varlık | `QA` ISO kodunun SVG bayrağı. |
| [ro.svg](../dunya_ulkeleri_web/public/assets/flags/ro.svg) | Varlık | `RO` ISO kodunun SVG bayrağı. |
| [rs.svg](../dunya_ulkeleri_web/public/assets/flags/rs.svg) | Varlık | `RS` ISO kodunun SVG bayrağı. |
| [ru.svg](../dunya_ulkeleri_web/public/assets/flags/ru.svg) | Varlık | `RU` ISO kodunun SVG bayrağı. |
| [rw.svg](../dunya_ulkeleri_web/public/assets/flags/rw.svg) | Varlık | `RW` ISO kodunun SVG bayrağı. |
| [sa.svg](../dunya_ulkeleri_web/public/assets/flags/sa.svg) | Varlık | `SA` ISO kodunun SVG bayrağı. |
| [sb.svg](../dunya_ulkeleri_web/public/assets/flags/sb.svg) | Varlık | `SB` ISO kodunun SVG bayrağı. |
| [sc.svg](../dunya_ulkeleri_web/public/assets/flags/sc.svg) | Varlık | `SC` ISO kodunun SVG bayrağı. |
| [sd.svg](../dunya_ulkeleri_web/public/assets/flags/sd.svg) | Varlık | `SD` ISO kodunun SVG bayrağı. |
| [se.svg](../dunya_ulkeleri_web/public/assets/flags/se.svg) | Varlık | `SE` ISO kodunun SVG bayrağı. |
| [sg.svg](../dunya_ulkeleri_web/public/assets/flags/sg.svg) | Varlık | `SG` ISO kodunun SVG bayrağı. |
| [si.svg](../dunya_ulkeleri_web/public/assets/flags/si.svg) | Varlık | `SI` ISO kodunun SVG bayrağı. |
| [sk.svg](../dunya_ulkeleri_web/public/assets/flags/sk.svg) | Varlık | `SK` ISO kodunun SVG bayrağı. |
| [sl.svg](../dunya_ulkeleri_web/public/assets/flags/sl.svg) | Varlık | `SL` ISO kodunun SVG bayrağı. |
| [sm.svg](../dunya_ulkeleri_web/public/assets/flags/sm.svg) | Varlık | `SM` ISO kodunun SVG bayrağı. |
| [sn.svg](../dunya_ulkeleri_web/public/assets/flags/sn.svg) | Varlık | `SN` ISO kodunun SVG bayrağı. |
| [so.svg](../dunya_ulkeleri_web/public/assets/flags/so.svg) | Varlık | `SO` ISO kodunun SVG bayrağı. |
| [sr.svg](../dunya_ulkeleri_web/public/assets/flags/sr.svg) | Varlık | `SR` ISO kodunun SVG bayrağı. |
| [ss.svg](../dunya_ulkeleri_web/public/assets/flags/ss.svg) | Varlık | `SS` ISO kodunun SVG bayrağı. |
| [st.svg](../dunya_ulkeleri_web/public/assets/flags/st.svg) | Varlık | `ST` ISO kodunun SVG bayrağı. |
| [sv.svg](../dunya_ulkeleri_web/public/assets/flags/sv.svg) | Varlık | `SV` ISO kodunun SVG bayrağı. |
| [sy.svg](../dunya_ulkeleri_web/public/assets/flags/sy.svg) | Varlık | `SY` ISO kodunun SVG bayrağı. |
| [sz.svg](../dunya_ulkeleri_web/public/assets/flags/sz.svg) | Varlık | `SZ` ISO kodunun SVG bayrağı. |
| [td.svg](../dunya_ulkeleri_web/public/assets/flags/td.svg) | Varlık | `TD` ISO kodunun SVG bayrağı. |
| [tg.svg](../dunya_ulkeleri_web/public/assets/flags/tg.svg) | Varlık | `TG` ISO kodunun SVG bayrağı. |
| [th.svg](../dunya_ulkeleri_web/public/assets/flags/th.svg) | Varlık | `TH` ISO kodunun SVG bayrağı. |
| [tj.svg](../dunya_ulkeleri_web/public/assets/flags/tj.svg) | Varlık | `TJ` ISO kodunun SVG bayrağı. |
| [tl.svg](../dunya_ulkeleri_web/public/assets/flags/tl.svg) | Varlık | `TL` ISO kodunun SVG bayrağı. |
| [tm.svg](../dunya_ulkeleri_web/public/assets/flags/tm.svg) | Varlık | `TM` ISO kodunun SVG bayrağı. |
| [tn.svg](../dunya_ulkeleri_web/public/assets/flags/tn.svg) | Varlık | `TN` ISO kodunun SVG bayrağı. |
| [to.svg](../dunya_ulkeleri_web/public/assets/flags/to.svg) | Varlık | `TO` ISO kodunun SVG bayrağı. |
| [tr.svg](../dunya_ulkeleri_web/public/assets/flags/tr.svg) | Varlık | `TR` ISO kodunun SVG bayrağı. |
| [tt.svg](../dunya_ulkeleri_web/public/assets/flags/tt.svg) | Varlık | `TT` ISO kodunun SVG bayrağı. |
| [tv.svg](../dunya_ulkeleri_web/public/assets/flags/tv.svg) | Varlık | `TV` ISO kodunun SVG bayrağı. |
| [tz.svg](../dunya_ulkeleri_web/public/assets/flags/tz.svg) | Varlık | `TZ` ISO kodunun SVG bayrağı. |
| [ua.svg](../dunya_ulkeleri_web/public/assets/flags/ua.svg) | Varlık | `UA` ISO kodunun SVG bayrağı. |
| [ug.svg](../dunya_ulkeleri_web/public/assets/flags/ug.svg) | Varlık | `UG` ISO kodunun SVG bayrağı. |
| [us.svg](../dunya_ulkeleri_web/public/assets/flags/us.svg) | Varlık | `US` ISO kodunun SVG bayrağı. |
| [uy.svg](../dunya_ulkeleri_web/public/assets/flags/uy.svg) | Varlık | `UY` ISO kodunun SVG bayrağı. |
| [uz.svg](../dunya_ulkeleri_web/public/assets/flags/uz.svg) | Varlık | `UZ` ISO kodunun SVG bayrağı. |
| [va.svg](../dunya_ulkeleri_web/public/assets/flags/va.svg) | Varlık | `VA` ISO kodunun SVG bayrağı. |
| [vc.svg](../dunya_ulkeleri_web/public/assets/flags/vc.svg) | Varlık | `VC` ISO kodunun SVG bayrağı. |
| [ve.svg](../dunya_ulkeleri_web/public/assets/flags/ve.svg) | Varlık | `VE` ISO kodunun SVG bayrağı. |
| [vn.svg](../dunya_ulkeleri_web/public/assets/flags/vn.svg) | Varlık | `VN` ISO kodunun SVG bayrağı. |
| [vu.svg](../dunya_ulkeleri_web/public/assets/flags/vu.svg) | Varlık | `VU` ISO kodunun SVG bayrağı. |
| [ws.svg](../dunya_ulkeleri_web/public/assets/flags/ws.svg) | Varlık | `WS` ISO kodunun SVG bayrağı. |
| [ye.svg](../dunya_ulkeleri_web/public/assets/flags/ye.svg) | Varlık | `YE` ISO kodunun SVG bayrağı. |
| [za.svg](../dunya_ulkeleri_web/public/assets/flags/za.svg) | Varlık | `ZA` ISO kodunun SVG bayrağı. |
| [zm.svg](../dunya_ulkeleri_web/public/assets/flags/zm.svg) | Varlık | `ZM` ISO kodunun SVG bayrağı. |
| [zw.svg](../dunya_ulkeleri_web/public/assets/flags/zw.svg) | Varlık | `ZW` ISO kodunun SVG bayrağı. |

### `dunya_ulkeleri_web/public/assets/icon/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [app_icon.png](../dunya_ulkeleri_web/public/assets/icon/app_icon.png) | Varlık | Uygulama/platform ikon veya görsel varlığı (`app_icon.png`). |

### `dunya_ulkeleri_web/public/assets/maps/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [world_map_simplified.json](../dunya_ulkeleri_web/public/assets/maps/world_map_simplified.json) | Varlık | Dünya haritasının sadeleştirilmiş geometrisi. |

### `dunya_ulkeleri_web/public/assets/sounds/`

Dosyaları ortak sorumluluklarına göre bir araya getirir.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [correct.mp3](../dunya_ulkeleri_web/public/assets/sounds/correct.mp3) | Varlık | Oyun geri bildirim sesi (`correct`). |
| [wrong.mp3](../dunya_ulkeleri_web/public/assets/sounds/wrong.mp3) | Varlık | Oyun geri bildirim sesi (`wrong`). |

### `dunya_ulkeleri_web/src/app/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [main.ts](../dunya_ulkeleri_web/src/app/main.ts) | Kaynak | Uygulama başlangıcı ve sayfa kayıtları. |
| [router.ts](../dunya_ulkeleri_web/src/app/router.ts) | Kaynak | Hash rotaları ve sayfa yaşam döngüsü. |
| [shell.ts](../dunya_ulkeleri_web/src/app/shell.ts) | Kaynak | Ortak gezinme kabuğu. |

### `dunya_ulkeleri_web/src/core/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [api.ts](../dunya_ulkeleri_web/src/core/api.ts) | Kaynak | Bearer HTTP, yanıt/hata ve oturum sınırı. |
| [dom.ts](../dunya_ulkeleri_web/src/core/dom.ts) | Kaynak | Güvenli DOM/bileşen yardımcıları. |
| [feedback.ts](../dunya_ulkeleri_web/src/core/feedback.ts) | Kaynak | Ses ve dokunsal geri bildirim. |
| [scope.ts](../dunya_ulkeleri_web/src/core/scope.ts) | Kaynak | Sayfaya bağlı dinleyici/zamanlayıcı/kaynak temizliği. |
| [session.ts](../dunya_ulkeleri_web/src/core/session.ts) | Kaynak | Sekme tokenı ve hesap oturumu. |
| [types.ts](../dunya_ulkeleri_web/src/core/types.ts) | Kaynak | Ortak web veri tipleri. |

### `dunya_ulkeleri_web/src/features/auth/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [google.ts](../dunya_ulkeleri_web/src/features/auth/google.ts) | Kaynak | Google tarayıcı giriş düğmesi ve kimlik akışı. |
| [view.ts](../dunya_ulkeleri_web/src/features/auth/view.ts) | Kaynak | Giriş, kayıt, doğrulama ve parola ekranları. |

### `dunya_ulkeleri_web/src/features/conquest/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [local-state.ts](../dunya_ulkeleri_web/src/features/conquest/local-state.ts) | Kaynak | Pratik/bot fetih saf kuralları ve durumu. |
| [local-view.ts](../dunya_ulkeleri_web/src/features/conquest/local-view.ts) | Kaynak | Yerel fetih görünümü, harita ve etkileşimler. |

### `dunya_ulkeleri_web/src/features/countries/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [catalog.ts](../dunya_ulkeleri_web/src/features/countries/catalog.ts) | Kaynak | Ülke/ISO kataloğunu yükleme/eşleme. |
| [detail.ts](../dunya_ulkeleri_web/src/features/countries/detail.ts) | Kaynak | Ülke detay görünümü. |
| [dictionary.ts](../dunya_ulkeleri_web/src/features/countries/dictionary.ts) | Kaynak | Sözlük ve arama görünümü. |
| [map.ts](../dunya_ulkeleri_web/src/features/countries/map.ts) | Kaynak | Canvas harita çizim/etkileşim altyapısı. |
| [world.ts](../dunya_ulkeleri_web/src/features/countries/world.ts) | Kaynak | Dünya haritası sayfası. |

### `dunya_ulkeleri_web/src/features/dashboard/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [view.ts](../dunya_ulkeleri_web/src/features/dashboard/view.ts) | Kaynak | Gerçek profil/oturum verili anasayfa. |

### `dunya_ulkeleri_web/src/features/leaderboard/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [view.ts](../dunya_ulkeleri_web/src/features/leaderboard/view.ts) | Kaynak | Kategori/kupa sıralaması. |

### `dunya_ulkeleri_web/src/features/mistakes/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [view.ts](../dunya_ulkeleri_web/src/features/mistakes/view.ts) | Kaynak | Kişisel hata defteri ve silme. |

### `dunya_ulkeleri_web/src/features/multiplayer/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [active-match.ts](../dunya_ulkeleri_web/src/features/multiplayer/active-match.ts) | Kaynak | Kullanıcıya bağlı aktif maç kaydı. |
| [conquest.ts](../dunya_ulkeleri_web/src/features/multiplayer/conquest.ts) | Kaynak | Canlı fetih, harita, skor ve duraklatma. |
| [duel.ts](../dunya_ulkeleri_web/src/features/multiplayer/duel.ts) | Kaynak | Canlı/bot düello ve sonuç görünümü. |
| [entry.ts](../dunya_ulkeleri_web/src/features/multiplayer/entry.ts) | Kaynak | Oda oluştur/katıl/hızlı eşleşme. |
| [lobby.ts](../dunya_ulkeleri_web/src/features/multiplayer/lobby.ts) | Kaynak | Lobi, hazır ve host başlat/devam. |
| [socket.ts](../dunya_ulkeleri_web/src/features/multiplayer/socket.ts) | Kaynak | JWT/STOMP bağlantı ve abonelikleri. |
| [store.ts](../dunya_ulkeleri_web/src/features/multiplayer/store.ts) | Kaynak | REST üyelik/durum ve oda state yönetimi. |
| [types.ts](../dunya_ulkeleri_web/src/features/multiplayer/types.ts) | Kaynak | Düello/fetih veri tipleri. |
| [ui.ts](../dunya_ulkeleri_web/src/features/multiplayer/ui.ts) | Kaynak | Çok oyunculu ortak görünüm yardımcıları. |

### `dunya_ulkeleri_web/src/features/profile/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [avatar.ts](../dunya_ulkeleri_web/src/features/profile/avatar.ts) | Kaynak | Avatar/fotoğraf seçme, yükleme ve kaldırma. |
| [history.ts](../dunya_ulkeleri_web/src/features/profile/history.ts) | Kaynak | Maç geçmişi görünümü. |
| [settings.ts](../dunya_ulkeleri_web/src/features/profile/settings.ts) | Kaynak | Kullanıcı, görünürlük ve hesap ayarları. |
| [view.ts](../dunya_ulkeleri_web/src/features/profile/view.ts) | Kaynak | Profil ve istatistik görünümü. |

### `dunya_ulkeleri_web/src/features/quiz/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [center.ts](../dunya_ulkeleri_web/src/features/quiz/center.ts) | Kaynak | Quiz mod/kategori merkezi. |
| [result.ts](../dunya_ulkeleri_web/src/features/quiz/result.ts) | Kaynak | Normal/günlük/sonsuz sonuç ayrımı. |
| [store.ts](../dunya_ulkeleri_web/src/features/quiz/store.ts) | Kaynak | Quiz API/durum, cevap ve devam kurtarması. |
| [view.ts](../dunya_ulkeleri_web/src/features/quiz/view.ts) | Kaynak | Soru, bayrak, cevap ve ilerleme görünümü. |

### `dunya_ulkeleri_web/src/styles/`

Tarayıcı uygulamasının kaynak katmanı.

| Dosya | Tür | Amaç |
| --- | --- | --- |
| [base.css](../dunya_ulkeleri_web/src/styles/base.css) | Yapılandırma | Temel HTML/yazı/sayfa stilleri. |
| [components.css](../dunya_ulkeleri_web/src/styles/components.css) | Yapılandırma | Kart, buton, alan ve durum stilleri. |
| [layout.css](../dunya_ulkeleri_web/src/styles/layout.css) | Yapılandırma | Kabuk, grid ve responsive düzen. |
| [tokens.css](../dunya_ulkeleri_web/src/styles/tokens.css) | Yapılandırma | Renk, yüzey, tipografi ve ölçü tokenları. |
