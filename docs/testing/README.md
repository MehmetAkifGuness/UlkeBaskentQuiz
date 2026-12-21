# Backend ve web testleri

Bütün test kaynakları backend modülünde bulunur. Flutter testleri yoktur; TypeScript web paketinde de test kaynakları tutulmaz. Bu belgede aksi belirtilmedikçe komutlar DunyaUlkeleri klasöründe çalıştırılır. Java 21, Node 24 ve Python gerekir; Maven yerine wrapper kullanılabilir.

Ders örnekleriyle aynı ortak kök src/test dizinidir. Birim, entegrasyon, Selenium ve LLM Java kaynakları src/test/java altında derlenir; çıktı target/test-classes olur. Birim/entegrasyon komutları e2e paketini çalıştırmaz. e2e profili Selenium senaryolarını, açık AiAgentE2ETest seçimi ise model senaryosunu çalıştırır. [Ders eşleştirmesi](../architecture/course-examples-alignment.md) incelenen arşivleri açıklar.

| Kaynak | Amaç | Komut |
| --- | --- | --- |
| src/test/java | Java birim | `mvn -Punit test` |
| src/test/java | Java entegrasyon | `mvn -Pintegration test` |
| src/test/web | Web kaynaklarının Node birim kontrolleri | `npm test` |
| src/test/java/.../e2e | Selenium web kabulü | `mvn -Pe2e verify` |
| src/test/python/ci | CI kapısı ve dağıtım sağlık kontrolü | `npm run test:ci` |
| src/test/python/ai | AI ajanı doğrulama/koruma | `npm run test:agent` |

Önce `python -m pip install -r src/test/python/requirements.txt` ile Python gereksinimini hazırla. Node kontrolleri yerleşik runner ve native TypeScript desteğini kullanır; backend'e npm bağımlılığı kurulmaz. Maven web'in TypeScript/Vite üretim derlemesini hazırlar.

Java'nın normal testleri H2 kullanır. PostgreSQL migration kontrolü ve tarayıcı/LLM senaryoları için yalnız localhost üzerinde adı codex_ ile başlayan ayrı veritabanı kullanılır. Ortam değişkenleri CODEX_TEST_DB_URL (jdbc:postgresql://127.0.0.1:PORT/codex_NAME), CODEX_TEST_DB_USER ve CODEX_TEST_DB_PASSWORD'dür. Gerçek kullanıcı veya üretim veritabanı kullanılmaz. Selenium için Chrome gerekir; senaryolar fixture hesaplarını temizler.

Gerçek LLM senaryosu: `mvn -Pe2e -Dit.test=AiAgentE2ETest verify`. Önce Ollama servisini ve seçilen modeli hazırla; LLM_BASE_URL (ör. http://127.0.0.1:11434) ve LLM_MODEL ayarla. Üretim aracı tools/ai-test-agent altındadır; buradaki requirements.txt pip dosyası değil, ajan için ürün gereksinimleridir.

Raporlar target/unit-reports, target/integration-reports, target/failsafe-reports; tarayıcı kanıtları target/e2e-artifacts altındadır. GitHub Actions sırası unit → integration → e2e → ai_agent → release_gate → deploy'dur; dört test işi başarılı olmadan dağıtım başlamaz.

PDD girdileri `python tools/validate_pdd.py` ile kontrol edilir. Bu kontrol prompt, kaynak bağı, şema, varlık ve paket bütünlüğünü doğrular; ayrı bir AI ile projenin yeniden yazıldığını kanıtlamaz. PDD'nin kendisi web/test/CI üretim promptu içermez.

[Web kabul kaydı](21-ydg-web-acceptance.md), [test stratejisi](11-test-strategy.md), [AI ajanı sözleşmesi](12-ai-agent-contract.md). Diğer tarihli kabul belgeleri önceki çalışmaları kaydeder; güncel test yerleşimi bu belgededir.

21 Aralık 2026 yerel doğrulaması: 55 Java birim, 23 Java entegrasyon, 22 Node web birim, 25 Selenium, 12 CI/sağlık, 8 ajan koruma ve 1 gerçek LLM testi başarılıdır. Selenium'un diğer 22 senaryosu tam koşuda; yenilenmeye bağlı eski DOM referansı sorunu düzeltilen çok oyunculu grup 3 senaryoyla son koşuda geçti. Beklentiler ve gerçek tarayıcı etkileşimleri korunur.

Node kapsamı, uygulamanın 19 testine ek olarak deploy/legal hesap silme sayfasının 3 testini de içerir. Bu testlerin tamamı src/test/web altındadır ve CI'da zorunludur. Flutter testi çalıştırılmaz. PDD'nin kaynak ve ZIP girdileri ayrıca doğrulanmıştır; bağımsız AI yeniden üretimi yapılmamıştır. Bu düzenleme push/deploy edilmedi.

Ders örneklerine uyum sonrası son koşu: 55 Java birim + 23 Java entegrasyon + 25 Selenium + 22 Node + 12 CI/sağlık + 8 ajan koruma = 145 başarılı test. Selenium'un 25 senaryosu bu kez tam koşuda geçti. Gerçek LLM yeniden çalıştırılmadı; ortak src/test/java içindeki sınıfı derlendi. Önceki paragraftaki model sonucu önceki koşuya aittir.

Gereksinim ve kabul bağları [teslim matrisindedir](../requirements/traceability.md). Proje kökünde `python DunyaUlkeleri/tools/validate_traceability.py` bağların varlığını kontrol eder; senaryoları çalıştırmaz. PDD girdileri güncellendiğinde `python DunyaUlkeleri/tools/refresh_pdd.py` mevcut 17 adımı koruyarak kaynak/migration parmak izlerini ve ZIP’i yeniler.

## 21 Aralık — kod yaşam döngüsü düzeltmesi

Doğrulama/reset durumları ayrıldı; V4 iki reset alanını ekliyor. Eksik oluşturulma zamanı reddediliyor. Yerel tam normal Java: 89 başarılı; PostgreSQL üzerinden Selenium: 25; Node: 22; CI/sağlık: 12; ajan koruma: 8; gerçek LLM: 1 JUnit başarılı (sağlıklı API kabul, kasıtlı hatalı API ret). Toplam 157. Dart analizi hata vermedi. PDD ve teslim bağları ayrıca doğrulandı; bu kontroller bağımsız AI yeniden üretimi değildir. Google pozitif giriş kullanıcı kararıyla beklemededir. Güncel CI/canlı/mobil sonuçları teslim revizyonu üzerinden ayrıca kontrol edilir.

Son uygulama teslimi: [revizyona sabit CI/canlı/mobil sonuçları](delivery-2026-12-21.json). Altı GitHub aşaması başarılı; canlı sunucu aynı SHA, Flyway V4 ve 15 tablo doğrulandı. Mobil temel kabul geçti; bütün ekran/boyut birleşimleri veya Google pozitif giriş doğrulandı iddiası yoktur.
