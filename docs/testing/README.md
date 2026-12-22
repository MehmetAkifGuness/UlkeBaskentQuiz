# Backend ve web testleri

Aktif testler yalnız backend `DunyaUlkeleri/src/test/java` ve `src/test/resources` altındadır. Kullanıcının paylaştığı ders ZIP'lerindeki JUnit 5, Mockito, H2/JDBC, AssertJ, parametreli test ve Selenium yaklaşımı esas alınır. Flutter testi, Node test runner veya Python unittest paketi yoktur.

| Kapsam | Komut (DunyaUlkeleri içinde) |
| --- | --- |
| Java birim testleri | `mvn -Punit test` |
| Java entegrasyon testleri | `mvn -Pintegration test` |
| Bütün normal Java testleri | `mvn test` |
| Selenium web senaryoları | `mvn -Pe2e verify` |
| YDG yerel model entegrasyonu | `mvn -Pe2e -Dit.test=AiAgentE2ETest verify` |

Windows'ta Maven wrapper `.\mvnw.cmd`, diğer sistemlerde `./mvnw` kullanılabilir. Java 21 ve Maven gerekir. Node yalnız TypeScript web uygulamasını derlemek için kullanılır; bir test çalıştırıcısı değildir. Önceden derlenmiş, değişmemiş web çıktısıyla tekrar testte `-Dweb.skipBuild=true` kullanılabilir.

Birim testleri bağımlılıkları Mockito ile taklit eder; başarı, hata ve sınır durumlarını JUnit assertion'larıyla doğrular. Entegrasyon testleri gerçek servis/repository ve SQL fixture verileri kullanır. Normal Java testleri H2 ile çalışır. PostgreSQL'e özgü migration ve gerçek web senaryoları yalnız localhost üzerindeki `codex_` adlı ayrı test veritabanında çalışır; üretim veritabanı kabul edilmez.

Tarayıcı testleri için Chrome ve `CODEX_TEST_DB_URL` (ör. `jdbc:postgresql://127.0.0.1:55449/codex_ydg_web`), `CODEX_TEST_DB_USER`, `CODEX_TEST_DB_PASSWORD` ayarlanır. Test hesapları senaryo sonunda temizlenir. Gerçek kullanıcı hesabı veya mobil cihaz gerekmez.

Selenium; kayıt/doğrulama/reset, giriş/çıkış, profil/hesap silme, sözlük, quiz, günlük/sonsuz oyun, harita, yerel fetih, düello ve çevrimiçi fetih akışlarını sınar. Deploy/legal hesap silme sayfasının üç Node testi gerçek Chrome ve gerçek test API'sini kullanan `LegalDeletionWebE2ETest` içine taşındı. Geç gelen quiz yanıtının önceki hesabı geri getirmemesi `GeographyWebE2ETest` içinde sınanır. Çıkarılan Node/Python testlerinin birebir tamamının taşındığı iddia edilmez.

YDG'nin yapay zekâ ajanı gereksinimi ayrı ödev şartıdır. Mevcut `AiAgentE2ETest` JUnit entegrasyon testi korunur; `tools/ai-test-agent` üretim aracını çağırır. Python unittest veya ek bir test framework'ü çalıştırmaz. Gerçek koşu için Ollama, `LLM_BASE_URL` ve `LLM_MODEL` gerekir. Bu aracın `requirements.txt` dosyası pip bağımlılık listesi değil, ürün senaryosu girdisidir.

CI sırası `unit → integration → e2e → ai_agent → release_gate → deploy` olarak korunur. Java ve Selenium başarısızsa dağıtım başlamaz. Raporlar `target/unit-reports`, `target/integration-reports`, `target/failsafe-reports`; tarayıcı ekran görüntüleri `target/e2e-artifacts` altındadır.

PDD ve teslim belgeleri `python tools/validate_pdd.py` ile `python tools/validate_traceability.py` kullanılarak denetlenir. Bunlar belge/paket bütünlük araçlarıdır; ürün testi veya ayrı AI yeniden üretimi değildir. PDD yalnız Flutter/backend geliştirme adımlarını kapsar.

[Ders ZIP eşleştirmesi](../architecture/course-examples-alignment.md), [test stratejisi](11-test-strategy.md), [gereksinim matrisi](../requirements/traceability.md).

Önceki [CI/canlı/mobil kanıtı](delivery-2026-12-21.json) kendi sabit revizyonuna aittir. Ders kapsamına uyum değişikliği için yeni push/deploy yapılmadıkça bu tarihli kanıt güncel workflow çalıştırılmış gibi sunulmaz.

## Ders kapsamına uyum sonrası yerel doğrulama

89 normal Java ve 29 Selenium testi başarılı; başarısızlık, hata ve atlanan test yok. Önce değişen iki Selenium sınıfındaki 12 senaryo, ardından tam Java ve web koşuları çalıştırıldı. PDD ve gereksinim bağlantıları ile değişen Markdown dosyalarının yerel bağlantıları doğrulandı. Yeni bağımlılık eklenmedi; geliştirme promptlarının sayısı 17 olarak korundu. Sonraki mobil/PDD iyileştirmeleri aşağıdaki kayıtlardadır.

Mevcut LLM JUnit sınıfı yerelde derlendi. Güncel commitin model, CI ve dağıtım sonuçları GitHub Actions koşusundan ayrıca doğrulanmalıdır. Çıkarılan testler proje dışındaki geri dönüş yedeğinde saklanır.

[Bağımsız PDD yeniden üretimi](pdd-reproduction-2026-12-22.md), asıl uygulamadan ayrı bir klasörde gerçekleştirildi: Java/Android derlemeleri ve izole temel API akışları geçti. Girdi düzeltmeleri ve kabul sınırları kayıtta açıklanır; yalnız paket bağlantı kontrolünün yeniden üretim kanıtı olduğu iddia edilmez.


[22 Aralık mobil kabulü](mobile-acceptance-2026-12-22.json): 23 ekran kaynağı × 2 ölçü görsel inceleme, gerçek normal giriş/yanlış şifre/çıkış/yeniden başlatma kontrolleri. Bellek fixture durumları ve Google/iki oyunculu mobil maç sınırları kayıt içinde ayrıdır. Ekran görüntüleri ve manuel kontrol yardımcıları hesap verilerini korumak için proje dışında tutulur. Flutter test paketi eklenmedi.
