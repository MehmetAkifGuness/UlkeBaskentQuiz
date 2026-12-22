# Gereksinim, prompt, kod ve kabul izi

Bu dizin geliştirme promptu değildir. PDD yalnız Flutter/backend üretimini anlatır; web ve test kanıtları teslim kapsamı olarak burada bağlanır. Bağlantı kontrolü başarılı olmak, her senaryonun yeni sürümde çalıştırıldığı anlamına gelmez. verification_status doğrulama sınırını açıklar.

| Gereksinim | Kapsam | Geliştirme adımları |
| --- | --- | --- |
| M-01 | Flutter/Dart ve Android | PDD-01, PDD-09 |
| M-02 | 15 anlamlı tablo ve ilişkiler | PDD-02 |
| M-03 | Veri bütünlüğü ve uygun CRUD | PDD-02, PDD-04, PDD-05, PDD-16 |
| M-04 | 15 farklı ekran ve navigasyon | PDD-09, PDD-10, PDD-11, PDD-12, PDD-13, PDD-14, PDD-15, PDD-16 |
| M-05 | Responsive, loading/error/empty | PDD-09, PDD-10, PDD-11, PDD-12, PDD-13, PDD-14, PDD-15, PDD-16 |
| M-06 | Online merkezi backend ve kalıcılık | PDD-01, PDD-04, PDD-05, PDD-06, PDD-07, PDD-08, PDD-09, PDD-12, PDD-13, PDD-14, PDD-15, PDD-16 |
| M-07 | Kimlik ve oturum güvenliği | PDD-03, PDD-10 |
| M-08 | HOST/PARTICIPANT ve merkezi izinler | PDD-06, PDD-07, PDD-08, PDD-14, PDD-15 |
| M-09 | PDD ve izlenebilirlik | PDD-00, PDD-01, PDD-02, PDD-03, PDD-04, PDD-05, PDD-06, PDD-07, PDD-08, PDD-09, PDD-10, PDD-11, PDD-12, PDD-13, PDD-14, PDD-15, PDD-16 |
| C-01 | Java backend ile gerçek web | PDD kapsamı dışında |
| C-02 | Commit/push ile CI tetikleme | PDD kapsamı dışında |
| C-03 | JUnit birim ve başarısızlık raporu | PDD kapsamı dışında |
| C-04 | DB/servis/API entegrasyonu | PDD kapsamı dışında |
| C-05 | Selenium web uçtan uca | PDD kapsamı dışında |
| C-06 | Gerçek LLM test ajanı | PDD kapsamı dışında |
| C-07 | Zorunlu CI aşamaları ve hata kapısı | PDD kapsamı dışında |
| C-08 | Build, dağıtım ve sağlık doğrulaması | PDD kapsamı dışında |

## M-01 — Flutter/Dart ve Android

Durum: 23_screen_visual_states_at_2_sizes_and_auth_smoke_passed_full_behavior_not_claimed.

Kabul M-01-A1:

- Önkoşul: Güncel APK Android cihaz/emülatöre kuruludur.
- İşlem: Uygulama açılır ve giriş yapılır.
- Beklenen: Anasayfa açılır; temel gezinme kullanılabilir.
- Mobil kayıt: [önceki kabul](../../docs/testing/19-account-acceptance-and-session-fix.md)

## M-02 — 15 anlamlı tablo ve ilişkiler

Durum: linked.

Kabul M-02-A1:

- Önkoşul: Boş veya önceki sürüm veritabanı bulunur.
- İşlem: Migration ve backend başlatılır; oda oluşturulup saklanır.
- Beklenen: 15 uygulama tablosu, ilişkiler ve hesaplar korunur; reset alanları eklenir.
- Kontrol: [MultiplayerApplicationIntegrationTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/MultiplayerApplicationIntegrationTest.java)
- Kontrol: [UserCodeMigrationTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/UserCodeMigrationTest.java)

## M-03 — Veri bütünlüğü ve uygun CRUD

Durum: linked.

Kabul M-03-A1:

- Önkoşul: Kimliği doğrulanmış kullanıcı ve başka hesap verisi vardır.
- İşlem: Profil/avatar güncellenir; kişisel yanlış ve sentetik hesap silinir.
- Beklenen: Değişiklik kalıcıdır; başka hesabın verisine erişilemez.
- Kontrol: [AuthLifecycleIntegrationTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/AuthLifecycleIntegrationTest.java)
- Kontrol: [StudyWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/StudyWebE2ETest.java)
- Mobil kayıt: [önceki kabul](../../docs/testing/19-account-acceptance-and-session-fix.md)

## M-04 — 15 farklı ekran ve navigasyon

Durum: 23_screen_visual_states_at_2_sizes_and_auth_smoke_passed_full_behavior_not_claimed.

Kabul M-04-A1:

- Önkoşul: Kayıtlı mobil ekranlar hazırdır.
- İşlem: Ana menü ve özellik akışları gezilir; geri dönülür.
- Beklenen: En az 15 anlamlı ekran erişilebilir; navigasyon hedefleri korunur.
- Kontrol: [validate_pdd.py](../../DunyaUlkeleri/tools/validate_pdd.py)
- Mobil kayıt: [önceki kabul](../../docs/testing/17-mobile-acceptance-results.md)

## M-05 — Responsive, loading/error/empty

Durum: web_checked_mobile_full_matrix_pending.

Kabul M-05-A1:

- Önkoşul: Dar ekran, boş liste ve kesilebilir ağ bulunur.
- İşlem: Liste açılır; ağ kesilip geri getirilir; yeniden dene kullanılır.
- Beklenen: Taşma olmadan yükleniyor/boş/hata gösterilir ve veri yeniden yüklenir.
- Kontrol: [ExplorerWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/ExplorerWebE2ETest.java)
- Kontrol: [StudyWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/StudyWebE2ETest.java)
- Mobil kayıt: [önceki kabul](../../docs/testing/17-mobile-acceptance-results.md)

## M-06 — Online merkezi backend ve kalıcılık

Durum: linked.

Kabul M-06-A1:

- Önkoşul: Kullanıcı ve aktif maç backend üzerinden yönetilir.
- İşlem: Değişiklik yapılır; oturum/uygulama yeniden açılır.
- Beklenen: Profil, oda, tur, skor ve geçmiş merkezi kaynaktan geri gelir.
- Kontrol: [MultiplayerPersistenceTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/repository/MultiplayerPersistenceTest.java)
- Kontrol: [MultiplayerWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/MultiplayerWebE2ETest.java)
- Mobil kayıt: [önceki kabul](../../docs/testing/17-mobile-acceptance-results.md)

## M-07 — Kimlik ve oturum güvenliği

Durum: backend_verified_core_mobile_smoke_passed_google_deferred.

Kabul M-07-A1:

- Önkoşul: Yeni hesap ve doğrulama/sıfırlama kodları vardır.
- İşlem: Kayıt, doğrulama, giriş, yanlış/süresi dolmuş kod, sıfırlama ve çıkış uygulanır.
- Beklenen: Kod türleri birbirini etkilemez; parola/token kuralları korunur; yetkisiz istek reddedilir.
- Kontrol: [UserCodeLifecycleTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/UserCodeLifecycleTest.java)
- Kontrol: [AuthCodeAttemptPersistenceTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/AuthCodeAttemptPersistenceTest.java)
- Kontrol: [AuthLifecycleIntegrationTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/AuthLifecycleIntegrationTest.java)
- Mobil kayıt: [önceki kabul](../../docs/testing/19-account-acceptance-and-session-fix.md)

## M-08 — HOST/PARTICIPANT ve merkezi izinler

Durum: linked.

Kabul M-08-A1:

- Önkoşul: İki hesap aynı odada HOST ve PARTICIPANT olarak bulunur.
- İşlem: Katılımcı başlat/duraklat işlemini UI veya API üzerinden dener.
- Beklenen: Yalnız HOST yönetir; yetkisiz REST/STOMP işlemi reddedilir.
- Kontrol: [RoomRoleTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/RoomRoleTest.java)
- Kontrol: [MultiplayerApplicationIntegrationTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/MultiplayerApplicationIntegrationTest.java)
- Kontrol: [MultiplayerWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/MultiplayerWebE2ETest.java)
- Mobil kayıt: [önceki kabul](../../docs/testing/17-mobile-acceptance-results.md)

## M-09 — PDD ve izlenebilirlik

Durum: independent_rebuild_build_and_core_api_verified_with_documented_limits.

Kabul M-09-A1:

- Önkoşul: Sıralı 17 geliştirme adımı ve teslim matrisi vardır.
- İşlem: Gereksinimden prompt, kaynak ve kabul kaydına geçilir.
- Beklenen: Bağlar geçerlidir; gerçek günlük ile yeniden üretim tarifi ayrılır.
- Kontrol: [validate_pdd.py](../../DunyaUlkeleri/tools/validate_pdd.py)
- Kontrol: [validate_traceability.py](../../DunyaUlkeleri/tools/validate_traceability.py)

- Bağımsız deneme: [17 adım, derleme/API sonuçları ve sınırlar](../testing/pdd-reproduction-2026-12-22.md).

## C-01 — Java backend ile gerçek web

Durum: linked.

Kabul C-01-A1:

- Önkoşul: Web ve Java API aynı origin üzerinden sunulur.
- İşlem: Giriş, ülke arama, quiz, profil ve çıkış yapılır.
- Beklenen: İşlemler gerçek API/veritabanıyla tamamlanır.
- Kontrol: [GeographyWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java)

## C-02 — Commit/push ile CI tetikleme

Durum: verified_for_pinned_application_revision.

Kabul C-02-A1:

- Önkoşul: Güncel kod GitHub commit SHA ile kayıtlıdır.
- İşlem: Push yapılır.
- Beklenen: Aynı SHA için CI otomatik başlar.
- Tarihli CI/canlı kanıtı: [teslim kaydı](../testing/delivery-2026-12-21.json); bu senaryo yerel birim testiyle CI çalışmış gibi doğrulanmaz.

## C-03 — JUnit birim ve başarısızlık raporu

Durum: linked.

Kabul C-03-A1:

- Önkoşul: Birim testler ve hata kanıtlama kontrolü vardır.
- İşlem: Unit aşaması normal ve kasıtlı hatalı girdilerle çalışır.
- Beklenen: JUnit raporları oluşur; başarısız aşama sonraki kapıyı açmaz.
- Kontrol: [DeploymentGateFailureTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/DeploymentGateFailureTest.java)
- Kontrol: [UserCodeLifecycleTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/UserCodeLifecycleTest.java)

## C-04 — DB/servis/API entegrasyonu

Durum: linked.

Kabul C-04-A1:

- Önkoşul: İzole H2/PostgreSQL bulunur.
- İşlem: Servis/API çağrıları ve migration uygulanır.
- Beklenen: Gerçek kalıcılık, HTTP durumları ve şema geçişi doğrulanır.
- Kontrol: [AuthLifecycleIntegrationTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/AuthLifecycleIntegrationTest.java)
- Kontrol: [MultiplayerApplicationIntegrationTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/MultiplayerApplicationIntegrationTest.java)
- Kontrol: [UserCodeMigrationTest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/UserCodeMigrationTest.java)

## C-05 — Selenium web uçtan uca

Durum: linked.

Kabul C-05-A1:

- Önkoşul: Chrome ve izole backend/veritabanı çalışır.
- İşlem: Gerçek UI giriş, quiz, CRUD ve iki tarayıcı oda akışları kullanılır.
- Beklenen: Kullanıcı akışları baştan sona doğru tamamlanır.
- Kontrol: [AccountWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AccountWebE2ETest.java)
- Kontrol: [GeographyWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java)
- Kontrol: [ExplorerWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/ExplorerWebE2ETest.java)
- Kontrol: [StudyWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/StudyWebE2ETest.java)
- Kontrol: [MultiplayerWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/MultiplayerWebE2ETest.java)
- Kontrol: [LegalDeletionWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/LegalDeletionWebE2ETest.java)

## C-06 — Gerçek LLM test ajanı

Durum: verified_for_pinned_application_revision.

Kabul C-06-A1:

- Önkoşul: Yerel model ve izin verilen API gereksinimleri hazırdır.
- İşlem: Model plan üretir; runner gerçek istekleri çalıştırır ve analiz ister.
- Beklenen: Sağlıklı backend kabul edilir; kasıtlı hatalı backend reddedilir.
- Kontrol: [AiAgentE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AiAgentE2ETest.java)

## C-07 — Zorunlu CI aşamaları ve hata kapısı

Durum: verified_for_pinned_application_revision.

Kabul C-07-A1:

- Önkoşul: unit/integration/e2e/ai_agent ve release_gate tanımlıdır.
- İşlem: Bir test aşaması başarısız veya atlanmış olur.
- Beklenen: Deploy çalışmaz; dört başarılı test işi release kapısını açar.
- Tarihli CI/canlı kanıtı: [teslim kaydı](../testing/delivery-2026-12-21.json); bu senaryo yerel birim testiyle CI çalışmış gibi doğrulanmaz.

## C-08 — Build, dağıtım ve sağlık doğrulaması

Durum: verified_for_pinned_application_revision.

Kabul C-08-A1:

- Önkoşul: Test edilmiş commit ve dağıtım ortamı vardır.
- İşlem: Aynı SHA derlenip yayına alınır.
- Beklenen: Web/korumalı API sağlık kontrolü geçer ve dağıtılan revizyon kaydedilir.
- Tarihli CI/canlı kanıtı: [teslim kaydı](../testing/delivery-2026-12-21.json); bu senaryo yerel birim testiyle CI çalışmış gibi doğrulanmaz.

Uygulama revizyonuna sabitlenmiş [CI/canlı/mobil teslim kanıtı](../testing/delivery-2026-12-21.json) güncel sonuçları içerir. Sonraki yalnız-belge değişiklikleri bu uygulama kanıtının kapsamını değiştirmez.


22 Aralık güncel [mobil kabul kaydı](../testing/mobile-acceptance-2026-12-22.json): 23 ekran kaynağı iki ölçüde görsel olarak incelendi; belirli çevrimiçi/sonuç ekranları yalnız bellek fixture verisiyle açıldı. Normal giriş, form korunması, oturum geri yükleme ve çıkış ayrıca canlı API ile doğrulandı. Tam davranış/iki cihazlı maç ve Google pozitif giriş kabulü iddia edilmez.
