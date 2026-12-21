# Dünya Pusulası — iki ödev uygunluğu uygulama planı

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking. Kullanıcı ayrıca istemedikçe alt ajan kullanılmaz.

**Goal:** Mevcut mobil uygulamayı koruyarak Flutter/PDD ve Java/web/Selenium/LLM CI/CD ödevlerini aynı projede kanıtlanabilir biçimde karşılamak.

**Architecture:** Flutter mevcut REST/STOMP backend'ini kullanır. Küçük web istemcisi aynı Spring Boot uygulamasından servis edilir; Selenium bu istemciyi gerçek backend üzerinde test eder. Gerçek yerel LLM test ajanı, izin verilen senaryoları üretip çalıştırır; bütün kontroller dağıtımı engelleyebilen ayrı CI işleridir.

**Tech Stack:** Flutter/Dart + Provider; Java 21 / Spring Boot 3.2.3; PostgreSQL/Flyway; JUnit; planlanan Selenium; yerel LLM adaptörü; mevcut GitHub Actions/Docker/Caddy.

**Spec:** `docs/pdd/10-dual-assignment-audit.md` ve `docs/pdd/sources/` içindeki iki duyuru.

## Global Constraints

- En az 15 anlamlı uygulama tablosu ve en az 15 gerçek mobil ekran; mevcut 15 tablo ve 22 içerik ekranı korunur.
- Misafir girişi, global yönetici/moderatör eklenmez; HOST/PARTICIPANT oda kapsamındadır.
- Mobil tema yeniden tasarlanmaz; API, şema ve kullanıcı verisi gereksiz yere değiştirilmez.
- Her görevden önce prompt kaydı, sonra kod ve hedefli test; yalnız çalıştırılan sonuçlar doğrulama kaydına yazılır.
- Akış: Code Commit → Unit Test → Integration Test → E2E Test → AI Agent Test → Deploy. Hata sonraki aşamaları durdurur.
- Testlerde izole hesap/veritabanı; üretim sırrı, kişisel veri ve canlı maç kullanılmaz. Commit/push/deploy ayrıca açık talimat gerektirir.
- Build/cache klasörleri arşivlenmez veya kaynak kod gibi tutulmaz; bağımlılıklar standart araçlarla yeniden kurulur.

## Review Focus

- Çıkıştan sonra eski token kullanımı ve 401: mobil/web oturumu sonlandırmalı, korumalı API erişimini reddetmeli (Görev 2/3/4).
- Kullanıcı adı veya cevap metninde HTML/script: web düz metin göstermeli, kod çalıştırmamalı (Görev 3/4).
- Ağ kesintisi veya tekrarlı cevap: kullanıcı hatayı görmeli, sonuç/puan iki kez uygulanmamalı (Görev 2/4).
- LLM kapalı, hatalı JSON, bilinmeyen eylem veya boş senaryo: ajan başarısız çıkmalı, deploy açılmamalı (Görev 5/6).
- Boş DB ve eski şema/hesap: 15 tablo oluşmalı; eski veri korunmalı; yanlış SHA veya başarısız smoke dağıtımı durdurmalı (Görev 1/6/7).

## Görev 0 — gereksinim temeli ve başlangıç kanıtı

**Dosyalar:** `docs/pdd/10-dual-assignment-audit.md`, `docs/pdd/sources/`, bu plan ve `docs/pdd/README.md`.

- [x] İki metni okuyup zorunlu/örnek kriterlerini ayır; gereksinim kimliklerini tanımla.
- [x] Şema, ekran, API, güvenlik, test ve CI kanıtlarını karşılaştır.
- [x] Başlangıcı çalıştır: backend 61, Flutter 19, harita 4 test geçti; analiz hatasız.
- [x] Planı kullanıcıyla gözden geçir; kullanıcı onayladı; ayrı worktree tercihi alındı.

## Görev 1 — PDD izlenebilirliği ve şema kabulü

**Dosyalar:** `docs/pdd/01-data-model.md`, `02-roadmap-and-ownership.md`, `04-requirements-and-acceptance.md`, `07-technical-architecture.md`, `08-validation-record.md`, `prompts/`; mevcut `SchemaBootstrapIntegrationTest`, `MultiplayerApplicationIntegrationTest`.

**Arayüz:** Gereksinim kimliği → prompt dosyası → kod yolu → test adı → tarih/sonuç/commit kaydı. Var olmayan geçmiş prompt üretilmez.

- [x] Eski belgelerin yerel/üretim durumunu güncelle; 6 tablo ifadesini tarihsel durum olarak işaretle.
- [x] Görev 1 için kapsam, veri/API, yetki, hata, kabul ve test içeren prompt 04 yazıldı; sonraki görevlerin promptları başlangıçlarında yazılır.
- [x] Her 15 tablonun gerçek okuma/yazma, ilişki ve CRUD bağını `14-table-crud-traceability.md` içinde eşleştir.
- [x] İzole PostgreSQL 18'de boş kurulum/eski şema/tekrar açılış testleri geçti; 15 tablo, 195 soru ve sentetik eski hesap/sütun değerleri korundu.

**Çıkış:** Kod–doküman çelişkisi yok, PostgreSQL kanıtı var. Başarısızlıkta şema değişikliği bağımsız görev olarak yeniden planlanır; eski migration düzenlenmez.

## Görev 2 — mobil kabul açıklarını kapatma

**Dosyalar:** Mevcut `dunya_ulkeleri_flutter/lib/screens/`, `providers/`, `services/` içinde yalnız hata çıkan akışlar; ilgili `test/`; `docs/pdd/05-ui-ux.md`, `09-two-device-demo.md`.

**Arayüz:** Mevcut login/profile/game/room/history API ve Provider sözleşmeleri korunur.

- [ ] Kayıt→doğrulama→giriş→oyun→profil→çıkış; sözlük/arama/detay; yanlış silme ve geçmiş/devam için kabul matrisi yaz.
- [ ] Loading/error/empty, ağ kaybı/yeniden dene, 401, 320px ve klavye senaryolarını dene; hata varsa önce yeniden üreten widget testi ekle.
- [ ] HOST/PARTICIPANT farklı menülerini iki oturumla doğrula; gizli butonun API/STOMP isteği de 403 vermeli.
- [ ] Aynı cevabın yeniden gönderilmesi ve bağlantı sonrası devam için durum/puan tutarlılığını doğrula.
- [ ] Yalnız bulunan hataları mevcut bileşenlerle düzelt; hedefli test ve analiz çalıştır.

**Çıkış:** En az 15 ayrı içerik ekranı ulaşılabilir; temel akışlar Android'de kanıtlı. İki emülatörde bellek yetmezse ayrı cihaz/ardışık istemci kullanılır; API kontrolü iki cihaz UI demosu diye sunulmaz.

## Görev 3 — mevcut Java API'ye bağlı web arayüzü

**Yeni dosyalar:** `DunyaUlkeleri/src/main/resources/static/web/index.html`, `app.css`, `api.js`, `app.js`; `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/WebResourceSecurityTest.java`.
**Değişen:** `SecurityConfig.java` yalnız web statik kaynak izinleri için; web gereksinim/prompt belgesi.

**Arayüz:** `/web/` giriş noktası; `/api/auth/login`, `/api/auth/logout`, `/api/game/dictionary`, `/api/game/start`, `/api/game/submit`, `/api/user/profile`. Kesin request/response alanları controller/DTO üzerinden okunur; yeni API varsayılmaz. JS `apiRequest(path, options)` gövde/hata sözleşmesini tek yerde işler; token yalnız bellek içinde tutulur, sayfa yenilendiğinde giriş gerekir.

- [x] Web kaynak erişiminin 200, JWT'siz API'nin 401 olduğunu kanıtlayan başarısız test ekle.
- [x] Aynı origin statik web kabuğu ve yalnız `/web/**` public izni ekle; API izinleri gevşetilmez.
- [x] Giriş, ülke arama/listesi/detayı, tek kişilik oyun/sonuç, profil ve çıkış görünümünü mevcut API'ye bağla. Backend iş kurallarını tekrarlama.
- [x] Her eylem için loading/error/empty ve erişilebilir label; Selenium için kararlı data-testid ekle.
- [x] İsim/ülke/cevap/hata metnini textContent ile göster; token URL'ye/loga yazılmaz. 401'de bellekteki token temizlenir.
- [x] Kaynak erişim testi, gerçek backend tarayıcı kontrolü ve mobil auth regresyonlarını çalıştır.

**Çıkış:** Mock verisiz web kullanıcı akışı; yeni frontend framework'ü veya kullanıcı rolü yok.

## Görev 4 — Selenium ile gerçek E2E ve test ayrımı

**Dosyalar:** `DunyaUlkeleri/pom.xml`, `src/test/java/.../e2e/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java`, test fixture/başlatma yardımcısı ve `docs/pdd/11-test-strategy.md`.

**Arayüz:** `mvn -Pe2e verify`; `E2E_BASE_URL` yalnız test ortamını gösterir. E2E profilindeki test kaynakları normal unit aşamasına katılmaz. İzole test hesabı doğrulanmış olarak test fixture'ıyla hazırlanır; üretimde fixture endpoint'i açılmaz.

- [x] Mevcut bütün JUnit sınıflarını unit/integration olarak envanterle; isimleri IntegrationTest olmayan Spring/DB testlerini de kapsa.
- [x] Unit ve integration için birbirini dışlayan Maven seçimi oluştur; birleşim eski bütün testleri kapsamalı, sessizce test kaybolmamalı.
- [x] Selenium bağımlılığını test/e2e kapsamıyla ekle; headless tarayıcıda login→arama→detay→oyun/cevap→sonuç veya oyunu sürdürme→profil→logout senaryolarını çalıştır. Sonsuz oyun bitişi gerekiyorsa izole kontrollü veri kullan.
- [x] Geçersiz giriş, 401, HTML/script metni ve tekrarlı cevap senaryolarını doğrula. Sabit sleep yerine durum bekleme kullan.
- [x] Başarısızlıkta screenshot, JUnit XML, tarayıcı ve backend logu üret; driver ve test verisini finally/teardown ile temizle.

**Çıkış:** UI eylemleri gerçek API/DB ile sonuca gidiyor; unit/integration/E2E ayrı raporlanıyor.

## Görev 5 — gerçek LLM test ajanı

**Yeni:** `DunyaUlkeleri/tools/ai-test-agent/` altında küçük Python modülleri: `agent.py` (akış), `llm_client.py` (model çağrısı), `scenario_schema.py` (izinli plan doğrulama), `runner.py` (senaryo çalıştırma), `test_agent.py`; `docs/pdd/12-ai-agent-contract.md`.

**Arayüz:** `python DunyaUlkeleri/tools/ai-test-agent/agent.py --requirements <dosya> --base-url <test-url> --output <rapor-dizini>`; `LLM_BASE_URL` ve `LLM_MODEL` açık yapılandırma. Model/env donanım kapasitesi ölçülerek seçilir. Ücretsiz yerel LLM ilk tercih; sağlayıcı/model olmadan başarılı sonuç üretilmez.

- [x] Önce kapalı model, zaman aşımı, bozuk JSON, boş plan ve izinsiz eylem için başarısızlık testleri yaz.
- [x] Gereksinim/test envanterini modele ver; requirementId, scenarioId, action, expectedStatus gibi alanlarla JSON senaryo iste.
- [x] Model çıktısını boyut/sayı/zaman sınırları ve izinli eylem/URL listesiyle doğrula. Modelin yazdığı shell/Python/SQL çalıştırılmaz.
- [x] Geçerli senaryoyu test ortamında hazır runner ile çalıştır; yalnız başlık üretmek yeterli değildir. İzole API senaryoları ilk kapsamdır; Selenium önceki ayrı aşamada zorunlu kalır.
- [x] Gereksinim→model senaryosu→gerçek assertion sonucu→hata/log açıklaması içeren JSON/Markdown rapor üret. LLM yorumu gerçek test sonucunu geçersiz kılamaz.
- [x] Gerçek yerel model ile en az bir başarılı ve bir kasıtlı hatalı senaryoyu kanıtla. Model yokluğu/boş çıktı/test hatası nonzero exit olmalı.

**Çıkış:** AI yalnız kod yazımı için değil, test senaryosu üretme/çalıştırma/analizinde aktif; çalışma zamanı ve model kimliği raporlu.

## Görev 6 — CI kapılarını bağlama

**Dosyalar:** `.github/workflows/ci.yml`, `pom.xml`, test/ajan çalıştırma betikleri, `docs/pdd/11-test-strategy.md`.

**Arayüz:** Unit → PostgreSQL Integration → Selenium E2E → LLM AI; Flutter analiz/test/harita kontrolü ek zorunlu kapı. Deploy `needs` bütün kapıları kapsar; yalnız main push/production yetkisi mevcut kalır.

- [ ] Her aşama için ayrı iş ve JUnit/artifact yükleme ekle; raporlar hata durumunda da saklansın.
- [ ] Her CI işi kendi izole DB/backend'ini kurar; iş sınırları arasında çalışan süreç varsayılmaz. Tümü aynı commit'i checkout eder.
- [ ] LLM'yi izole CI runner'ında başlat; kurulum/model indirme sürümü sabitlenir. Önce süre/RAM ölçümü yapılır; kapasite yetmiyorsa deploy aşamasını atlatmak yerine altyapı kararı alınır.
- [ ] LLM veya test hatasında deploy'u engelle; continue-on-error, sahte başarılı fallback veya boş test başarısı kullanma. Fork PR üretim sırlarına erişmez.
- [ ] Bilerek unit, integration, E2E ve AI hatası üretip her birinde deploy'un başlamadığını ayrı denemelerle kanıtla.

**Çıkış:** Hata aşaması ve raporu açık; bütün kapılar yeşil olmadan deploy yok. Gerçek GitHub denemeleri push talimatından sonra yapılır.

## Görev 7 — teslim, kontrollü dağıtım ve demo

**Dosyalar:** `deploy/server-deploy.sh` yalnız eksik smoke gerekiyorsa, `docs/pdd/08-validation-record.md`, `09-two-device-demo.md`, README ve demo kayıtları.

- [ ] Onaylanan SHA'nın derleme/test raporunu kaydet; ayrı açık talimat olmadan commit/push/deploy yapma.
- [ ] Yetkili dağıtımda DB yedeği/geri dönüşü koru; API kontrolüne web kaynak smoke kontrolünü ekle. Yanlış SHA ve başarısız smoke senaryosunu test ortamında dene.
- [ ] Geçen commit'in otomatik dağıtıldığını, hata içeren commit'in dağıtılmadığını CI URL/SHA ve sunucu sonucu ile kanıtla.
- [ ] Mobil APK, ekran/table envanteri, rol reddi demosu, Selenium raporu, gerçek LLM raporu ve PDD izini teslim paketine koy.
- [ ] Öğrenci proje adı/açıklaması/GitHub bağlantısını iki duyurunun Excel kaydına girer; bu işlem tamamlanmış varsayılmaz.

**Çıkış:** İki ödevin her gereksinimine somut kanıt; canlı ortama ilişkin iddia yalnız doğrulandıysa yazılır.

## İş bölümü ve uygulama sırası

AI yardımcısı: belge/kod/test/rapor ve teknik inceleme. Öğrenci: kapsam/onay, öğretmenden oda rolü kabulü, Excel kaydı ve demo sunumu. İnsan ekip rolleri uydurulmaz.

Sıra: **0 → 1 → 2 → 3 → 4 → 5 → 6 → 7**. İlk kod görevi varsa kabulde bulunan mobil hatadır; web koduna Görev 3'te geçilir. Her görevin çıkış ölçütü sağlanmadan tamamlandı yazılmaz. Süre, LLM donanım ölçümü ve mobil kabul bulgularından sonra güncellenir.

## Güncel açık kabul

9 Aralık: Görev 1 ve 3/4/5 yerelde tamamlandı. Görev 2 otomatik testleri geçti; cihaz kabulü açık. Görev 6 kaynak uygulaması ve yerel graf testleri hazır, gerçek GitHub hata enjeksiyonu açık. Görev 7 yerel smoke/rollback fonksiyon testleri hazır; commit/push/deploy ve cihaz demosu yapılmadı. Güncel kanıtlar docs/pdd/08-validation-record.md ve 13-execution-log.md içindedir.
