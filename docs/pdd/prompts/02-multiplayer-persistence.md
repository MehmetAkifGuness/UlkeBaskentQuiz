# Prompt 02 — Çok oyunculu kalıcılık, geçmiş ve oda yetkisi

**Kaynak:** veri modeli, yol haritası ve kullanıcının kriterleri tamamlama talebi. **Tarih:** 6 Aralık 2026.
**Gereksinimler:** DB-01, DATA-01, CRUD-01, AUTH-01, ROLE-01, SEC-01, UI-01, UX-01, PDD-01.

## Görev ve sınırlar

Mevcut SessionStore arayüzlerini ve Flutter API biçimlerini koru. Düello/fetih oturumlarını, katılımcıları, turları, sıralı şıkları, cevapları ve ülke sahipliğini PostgreSQL'e kaydet. Birden fazla backend süreci varsayma; mevcut oda nesnesi kilitlerini koru. CAS sürümü eski yazmayı reddetsin. Katılımcı ve geçmiş FK'leri aynı oturumda tutarlı kalsın; boş odalar arşivlenebilsin.

Kupa sonucu ve result_applied işareti aynı işlemde kaydedilsin; bir kayıt hatasında kısmi kupa veya tur yazılmasın. Sunucu açılışında bağlantılar kopuk sayılsın; bekleyen eşleşme ve açık tur zamanlayıcıları geri kurulsun. Hesap silme başka oyuncunun geçmişini bozmasın.

Profilde yalnızca kullanıcının kendi maç geçmişini göster; etkin maçtan mevcut Provider restoreSession akışına dön. Loading/error/empty/yenileme durumları ve küçük ekran testi ekle. Güvenli cihaz deposu aktif maç kaydını kullansın.

Kullanıcı global yönetici/moderatör istemedi. Bu çalışma sırasında sorulan soruya **“Oda sahibi ve katılımcı rollerini uygula”** yanıtı geldi. Bu nedenle oda kapsamındaki HOST/PARTICIPANT rolleri katılımcı satırlarında tutulur; merkezdeki izin sözlüğüyle REST ve WebSocket işlemleri denetlenir. İstemciden rol seçimi kabul edilmez. Fetihte start/pause/resume yalnızca host'a açıktır. Katılımcı kendi cevabı/hazır/ayrılma işlemlerini yapar. UI erişim farkını gösterir; backend tekrar kontrol eder.

Çıkış isteği JWT'yi sunucuda da iptal etsin; gecikmiş istek yeni oturumu iptal etmesin. Üretime commit/push/dağıtım yapma.

## Kod bağı

- SQL: `common/V3__multiplayer_sessions.sql`, ortak V1 ve PostgreSQL V2 seed geçişi.
- Kalıcılık: `repository/persistence/`, `JdbcDuelSessionStore`, `JdbcConquestSessionStore`.
- Oyun servisleri: Conquest join/start/ready/leave/quick-match kayıt noktaları; recovery ve geçmiş servisleri.
- Güvenlik: `RoomAccessService`, `RoomRole`, `RoomPermission`, REST oda controller'ları, `StompSessionAuthInterceptor`, logout.
- Flutter: `multiplayer_match.dart`, `multiplayer_history_service.dart`, `MultiplayerHistoryScreen`, profil bağlantısı ve fetih rol görünürlüğü.

## Kabul senaryoları

1. Boş ve mevcut 6 tablodan gelen PostgreSQL'de 15 uygulama tablosu; Flyway tekrarı veri çoğaltmaz, eski sütunlar durur.
2. Yeni store nesnesi aynı tur/şık sırası/cevap/süre/skor/renk/hazır durumunu yükler; bağlantılar kopuktur.
3. Eski kopya yeni skoru ezemez. Hatalı kupa işlemi oturum yazmasını geri alır. Aynı maç tekrar kaydedilirse kupa artmaz.
4. Üye olmayanın REST read/leave ve STOMP erişimi reddedilir; bir katılımcı host işlemi yapamaz.
5. Silinmiş hesabın kullanıcı adını alan hesap eski oyuncu kimliğine erişemez.
6. Kendi geçmişi ve aktif maça dönüş; loading/error/empty ve tekrar deneme.
7. Logout sonrası aynı JWT 401 alır; misafir girişi kapalı kalır.

**Test dosyaları:** `MultiplayerPersistenceTest`, `MultiplayerApplicationIntegrationTest`, `StompSessionAuthInterceptorTest`, mevcut JWT/hesap testleri; `multiplayer_history_screen_test.dart`. Nihai sonuçlar kabul kaydına eklenir; tek başına test dosyasının varlığı başarı kanıtı sayılmaz.
