# Gereksinimler ve kabul ölçütleri

Kaynak: kullanıcının paylaştığı Flutter/PDD proje duyurusu. Durum 6 Aralık 2026; yerel doğrulama ile üretim/gerçek cihaz kanıtları ayrı değerlendirilir.

| Kimlik | Gereksinim ve iş kuralı | Kod/belge bağı | Kabul kanıtı |
| --- | --- | --- | --- |
| DB-01 | En az 15 anlamlı tablo, PK/FK/benzersizlik ve uygun CRUD | [Veri modeli](01-data-model.md), V3 geçişi, JDBC store adaptörleri | Entegrasyon testi 15 uygulama tablosunu sayar. Her yeni alt tablo kayıt ve geri yüklemede kullanılır. |
| DATA-01 | Kullanıcı ve oyun verileri merkezi backend'de kalıcı olmalı | `JdbcDuelSessionStore`, `JdbcConquestSessionStore`, `MultiplayerRecoveryService` | Yeni store örneğinde tur/şık/cevap/renk/skor geri yüklenir; açık zamanlayıcılar açılışta kurulur. |
| CRUD-01 | Kullanıcıya ait işlemler uzaktan yapılmalı | Profil/isim/avatar güncelleme, yanlış listesi silme, oyun oluşturma/cevap, hesap silme API'leri | Mevcut hesap silme/giriş testleri ve yeni oda/oyun entegrasyon testleri. |
| AUTH-01 | Kayıt, giriş/çıkış, güvenli kimlik bilgisi ve oturum yönetimi | `AuthServiceImpl`, `JwtAuthenticationFilter`, `StompSessionAuthInterceptor` | Çıkış ve yeni giriş eski JWT'yi geçersiz kılar; doğrulanmamış/misafir hesap çevrim içi oyuna alınmaz. |
| ROLE-01 | Birden fazla rol ve farklı işlem/menü erişimi | [Oda rolleri](06-authentication-authorization.md), `RoomRole`, `RoomPermission`, `RoomAccessService` | HOST/katılımcı bilgisi merkezde saklanır; katılımcı başlatma/duraklatma/devam yapamaz. Global yönetici/moderatör yoktur. |
| SEC-01 | Backend'de ekran/modül/işlem erişimi | REST ve STOMP ortak oda kontrolü | Başka odanın state/leave isteği 403; sahte playerId reddi; JWT yoksa 401. |
| UI-01 | En az 15 farklı ekran ve anlamlı navigasyon | [Ekran envanteri](05-ui-ux.md) | 23 public Screen sınıfı; profil → çevrim içi maçlar → mevcut oyuna devam akışı. |
| UX-01 | Loading/error/empty ve responsive davranış | `MultiplayerHistoryScreen`, mevcut ekranlar | Yeni ekran için loading→empty, hata→tekrar dene, aktif maça devam ve 320px testleri. Diğer ekranların tüm cihazlarda manuel kabulü ayrı yapılır. |
| MOBILE-01 | Android veya iOS'ta çalışma | Flutter Android projesi | Android APK derlemesi ve gerçek cihaz/emülatör demosu. Cihaz bağlı değilse derleme tek başına gerçek cihaz kanıtı sayılmaz. |
| PDD-01 | Analiz, veri modeli, mimari, UI, iş kuralı, modül prompt ve test izi | Bu klasör ve `prompts/` | Her değişiklik için amaç, API/veri sözleşmesi ve test senaryosu kayıtlıdır. |

## İşlevsel senaryolar

1. Kullanıcı kayıt olur, kodunu doğrular ve giriş yapar. Google girişi mevcut ilerlemeyle birleştirilir.
2. Tek kişilik oyunu başlatır/cevaplar/devam eder; yanlışlarını ve profil istatistiklerini görür.
3. Doğrulanmış hesap oda oluşturur (HOST) veya mevcut odaya katılır (PARTICIPANT). Başkasının oyuncusu olarak cevap veremez/ayrılamaz.
4. Fetih katılımcıları hazır olur; oda sahibi başlatır. Host lobiye dönüp oyunu duraklatabilir/devam ettirebilir; katılımcının lobiye dönüşü ortak durumu değiştirmez.
5. Düelloda tur başına tek cevap ve sıra korunur; fetihte ülkenin tek sahibi vardır. Bitmiş maç kupa değişimi bir kez uygulanır.
6. Sunucu tekrar açıldığında oyun kayıtları ve süreç zamanlayıcıları geri kurulur. Profildeki geçmişten etkin maça devam edilir.
7. Kullanıcı çıkış yapar; eski JWT korumalı REST/STOMP işlemlerinde kullanılamaz. Hesap silinirse diğer oyuncunun maç skoru korunur.

## Teslimde ayrıca doğrulanacaklar

- Üretime dağıtım ve canlı PostgreSQL tablo sayısı bu yerel çalışmadan ayrı adımdır.
- İki Android cihaz/emülatörle oluşturma, katılma, hazır, start, answer, pause/resume, leave ve sunucu yeniden başlatma demosu.
- Dersin Excel kaydı/proje adı/açıklaması/GitHub bağlantısı öğrenci tarafından tamamlanır.
- Rol modelinin oda kapsamı sunumda belirtilir; öğretmenin hesap genelinde rol beklentisi varsa bu tasarım farkı görüşülür.
