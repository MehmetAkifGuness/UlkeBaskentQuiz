# İki ödev için gereksinim ve mevcut durum analizi

Tarih: 9 Aralık 2026. Kapsam: yerel çalışma alanı; canlı sunucu ve GitHub çalışma geçmişi bu incelemede sorgulanmadı.

Bu matris uygulama öncesi eksik analizidir. Aynı gün onay sonrası ilerleme: web/Selenium/LLM uygulandı, yerelde doğrulandı; CI kapıları kaynakta bağlandı. Güncel sonuçlar [doğrulama kaydı](08-validation-record.md) ve [uygulama kaydı](../history/13-execution-log.md) içindedir. Mobil cihaz ve gerçek GitHub/canlı kabulü açık kaldığından bütün ödev tamamlandı denmez.

Kaynaklar: öğrencinin 9 Aralık'ta paylaştığı Flutter/PDD ve CI/CD–AI test otomasyonu duyurularının tam metinleri `sources/` altındadır. Örnek ekranlar, örnek roller ve önerilen araçlar ile zorunlu sonuçlar ayrılmıştır.

## Kapsam kararları

- Kullanıcı tek başına çalışıyor; geliştirme ve teknik doğrulamada AI yardımcısı var.
- Flutter/Dart, Provider, Java 21, Spring Boot 3.2.3, PostgreSQL, REST/STOMP ve mevcut API sözleşmeleri korunacak.
- Misafir girişi, global yönetici ve moderatör eklenmeyecek. Mevcut oda kapsamındaki HOST/PARTICIPANT rolleri korunacak.
- Kullanıcı ikinci ödev için web/Selenium'un da istendiğini doğruladı. Mevcut backend'e bağlı küçük web arayüzü plan kapsamındadır; mobil uygulamanın yerine geçmez.
- Tasarım yenilemesi beklemede. Uygunluk çalışması mevcut mobil tasarımı baştan değiştirmez.
- Bu çalışma commit/push/deploy izni içermez. Üretim verileri veya sırlar test girdisi olarak kullanılmaz.

## Kriter matrisi

Durumlar: **Var** = yerel kod kanıtı var; **Kısmi** = ek kabul/uygulama gerekiyor; **Eksik** = mevcut kapsamda bulunamadı. Var etiketi canlı ortam onayı değildir.

| Kimlik | Duyurudaki kriter | Durum ve somut kanıt | Kalan kabul |
| --- | --- | --- | --- |
| M-01 | Flutter/Dart, en az bir mobil platform | Var: `dunya_ulkeleri_flutter/pubspec.yaml`, Android projesi | Teslim sürümü APK ve cihaz demosu |
| M-02 | En az 15 anlamlı tablo ve ilişkiler | Var: `01-data-model.md`, V3 SQL, `User`/`GameSession` eşlemeleri; `MultiplayerApplicationIntegrationTest` 15 tabloyu sayıyor | Gerçek PostgreSQL'de yeni ve eski şema kabulünü güncel çalıştırmak; üretim sayısını ayrı doğrulamak |
| M-03 | Modeller, alanlar, bütünlük ve uygun CRUD | Var/Kısmi: PK/FK/unique, profil güncelleme, yanlış silme, oyun oluşturma/cevap, hesap silme | CRUD–ekran–API–tablo eşlemesi ve hata senaryolarını tamamlamak; her tabloya ayrı CRUD ekranı gerekmiyor |
| M-04 | En az 15 farklı ekran, anlamlı navigasyon | Var: 23 public Screen sınıfı, `05-ui-ux.md` | MainScreen kabuğu hariç 22 ekran da eşiği geçiyor; erişilebilirliği ve ayrı kullanıcı amacını demo ile kanıtlamak |
| M-05 | Loading/error/empty ve responsive davranış | Kısmi: geçmiş, oyun düzeni ve harita testleri var | Ana akışlarda ağ kesintisi, boş veri, tekrar dene, dar ekran/klavye kabul matrisi |
| M-06 | Online merkezi backend, uzaktan CRUD | Var: HTTP/STOMP, Spring API, PostgreSQL, JDBC oyun saklama | Hesap/oyun değişikliğini ikinci oturumda ve yeniden başlatmadan sonra doğrulamak |
| M-07 | Authentication, session, güvenli kimlik bilgisi | Var: JWT, giriş/kayıt/doğrulama/çıkış/Google; JWT iptal testleri | Güncel gerçek cihaz Google ve oturum süresi testi; testler üretim hesabı kullanmayacak |
| M-08 | Çoklu rol, merkezi ve backend işlem yetkisi | Var/Kısmi: `RoomRole`, `RoomPermission`, `RoomAccessService`, REST/STOMP ve `role_code` | HOST/PARTICIPANT farklı menüleri ve 403 senaryosu uçtan uca; oda rolünün ders kapsamına kabulünü sunumda açık belirtmek |
| M-09 | Analiz, mimari, veri modeli, UX, iş kuralları, PDD | Kısmi: `docs/pdd/01..09` ve iki prompt var | İki ödevin bütün görevleri için güncel gereksinim→prompt→kod→test→sonuç izi; eski üretim iddialarını tarihlemek |
| C-01 | Java tabanlı web uygulaması | Kısmi: Java API var, uygulama web arayüzü yok | Aynı API ile çalışan gerçek tarayıcı arayüzü; gizlilik/silme bilgi sayfaları bu akışın yerine geçmez |
| C-02 | Commit/push ile otomatik tetikleme | Var: `.github/workflows/ci.yml` push ve pull_request | Yeni aşamaları gerçek GitHub koşusunda commit SHA ile kanıtlamak |
| C-03 | JUnit birim testi ve hata halinde durma | Var: JUnit testleri, backend CI işi | Birim/entegrasyon testlerini görünür ayrı aşamalara ayırmak; JUnit raporlarını saklamak |
| C-04 | DB/servis/API entegrasyon testi | Var: Spring/MockMvc/H2; CI'da PostgreSQL 16 servisi | Mevcut bütün entegrasyon testlerini envanterlemek, PostgreSQL kabulünü ayrı zorunlu iş yapmak |
| C-05 | Web kullanıcı akışı için Selenium E2E | Eksik: pom'da Selenium, tarayıcı testleri ve E2E CI işi yok | Gerçek tarayıcı + çalışan backend + izole DB; login→liste→oyun→sonuç/logout |
| C-06 | Testte aktif rol alan LLM AI Agent | Eksik: ajan, model adaptörü ve ajan CI işi bulunamadı | Gerçek LLM çağrısı, doğrulanmış senaryo üretimi, çalıştırma ve kanıtlı rapor; yalnız sabit testleri AI diye adlandırmamak |
| C-07 | Unit→Integration→E2E→AI→Deploy; hata olursa durma | Kısmi: deploy yalnız backend/flutter işlerine bağlı | E2E ve AI zorunlu needs zinciri; başarısız/atlanmış/timed-out aşama deploy'u engellemeli |
| C-08 | Build/paketleme, otomatik dağıtım, sonuç kontrolü | Var/Kısmi: Docker ve `deploy/server-deploy.sh`, DB yedeği, 401 sağlık kontrolü, geri dönüş | Test edilmiş aynı SHA, web smoke, rollback demosu; 401 tek başına bütün işlevlerin sağlıklı olduğunu göstermez |

Bildirim ekranı ve global rol yönetimi ilk metinde örnek ekranlardır; ayrıca zorunlu özellik gibi eklenmez. Jenkins adı zorunlu değil: uygun CI/CD platformu isteniyor, mevcut GitHub Actions yeterli tabandır.

## Tablo ve ekran sayımı

15 uygulama tablosu: users, question, game_session, session_asked_questions, user_category_scores, user_mistakes, duel_sessions, duel_players, duel_rounds, duel_round_options, duel_answers, conquest_sessions, conquest_players, conquest_rounds, conquest_country_claims. Flyway geçmişi dahil değil. Yalnız JPA @Entity sayımı yanlış sonuç verir; dokuz oyun tablosu JDBC ile yönetiliyor.

23 ekranın listesi `05-ui-ux.md` içinde. MainScreen gezinme kabuğudur; dialoglar ve widget parçaları sayıya eklenmez. Kriter için yeni ekran veya tablo uydurmaya ihtiyaç yok.

## Veri ve kullanıcı akışları

1. Kayıt/doğrulama/giriş → AuthProvider → REST → auth servisleri → users; JWT korumalı işlemler için kullanılır.
2. Oyun seçimi/başlat/cevap/devam → oyun Provider/HTTP → GameController → oyun/soru/skor ve yanlış tabloları.
3. Oda oluştur/katıl → REST; hazır/başlat/cevap → STOMP; JWT + üyelik + oda izni → oyun servisleri → JDBC store → PostgreSQL.
4. Profil/yanlışlar/sıralama/geçmiş → kullanıcı API'leri → kullanıcıya ait merkezi veri. Yetki UI görünürlüğüyle sınırlı değil.
5. Planlanan web arayüzü aynı REST API'lerini kullanır; oyun kuralları JavaScript'te tekrar uygulanmaz. İlk teslim için web'de bütün fetih modlarının kopyalanması gerekmiyor.

## Önerilen web kapsamı ve alternatifler

Seçilen öneri: Spring Boot'un `/web/` altında sunduğu HTML/CSS/JavaScript. Ek frontend framework'ü, yeni servis veya veritabanı gerekmez. Giriş, ülke listesi/arama, ülke detayı, tek kişilik oyun/sonuç, profil ve çıkış akışları mevcut Java API'lerine bağlanır. UI test için kararlı `data-testid` işaretleri taşır.

Alternatif Flutter Web: kod paylaşımı sağlar; ancak tarayıcı eklenti uyumu ve Flutter'ın DOM/erişilebilirlik katmanı üzerinden Selenium seçicileri ek doğrulama gerektirir. Yalnız API testleri en küçük değişikliktir fakat istenen web/Selenium kabulünü sağlamaz. Öneri henüz uygulama koduna geçirilmedi.

## Güncel doğrulama — 9 Aralık 2026

| Komut/araç | Bu incelemede sonuç |
| --- | --- |
| `mvn -q test` | Çıkış 0; Surefire XML: 28 rapor, 61 test, 0 failure/error/skipped |
| Dart MCP analyze_files | No errors |
| Dart MCP run_tests | 19 test geçti |
| `python -m unittest discover -s tools -p 'test_*.py'` | 4 test geçti |
| Gerçek PostgreSQL, Selenium, LLM, GitHub CI, üretim | Bu incelemede çalıştırılmadı; tamamlandı kabul edilmiyor |

## Teslim tarihleri ve açık kabul

Duyurular proje adı/açıklaması/GitHub bağlantısının Excel'e girilmesini istiyor: CI/CD için **9 Aralık Çarşamba 23:59**, Flutter/PDD için **10 Aralık Perşembe 23:59**. Bu satırlar tam uygulama teslim tarihi belirtmiyor. Excel işlemi öğrenciye ait; yapıldığı doğrulanmadı.

Kalan kararlar: oda kapsamındaki rol modelinin akademik kabulü; yerel LLM'nin çalışacağı CI donanımı/model boyutu. Kullanıcı yönetici/moderatör istemediğinden hesap genelinde rol eklemek ayrıca ürün kararı gerektirir.

İcra sırası ve çıkış ölçütleri: [uygulama planı](../superpowers/plans/2026-12-09-dual-assignment-compliance.md).
