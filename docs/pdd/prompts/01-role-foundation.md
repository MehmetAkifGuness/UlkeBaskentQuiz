# Prompt 01 — Şema temeli ve kapsam düzeltmesi

**Bağlı gereksinimler:** DB-01, AUTH-01, PDD-01. **Durum:** kapsam kullanıcı kararıyla güncellendi, 6 Aralık 2026.

## Güncel görev

Misafir girişi kaldırılmıştır. Kullanıcı yönetici ve moderatör rolü de istemiyor. Tek kullanıcı türünü koru; rol/izin tabloları, rol ataması ve yönetim API'si oluşturma. JWT aktif oturum, hesap doğrulama ve oyun odası sahipliği kontrollerini koru. Eski `is_guest` verilerini ve temizlik görevini silme.

Sürümlü veritabanı geçiş temelini koru. Sonraki iş, düello ve fetih kalıcılığıdır. Dört rol tablosu çıkarıldığından mevcut 6 tablo + 8 oyun tablosu = 14 tablo planlanıyor. En az 15 tablo için gerçek ek veri ihtiyacı henüz kararlaştırılmadı. Ödevdeki çoklu rol şartı karşılanmış sayılmayacak.

## Kod ve doğrulama

- `V1__users_bootstrap.sql`: boş veritabanında kullanıcı ve soru çekirdeği; mevcut şema sürüm 1'de temel alınır.
- `V2__question_seed.sql`: mevcut 195 soruyu koruyan `ON CONFLICT` seed geçişi.
- `SchemaBootstrapIntegrationTest`: altı uygulama tablosu ve rol altyapısının yokluğu.
- Mevcut JWT, WebSocket sahiplik, Google giriş ve kaldırılmış misafir giriş testleri çalıştırılır.
- Üretime gönderim yapılmadı. Yalnızca bu oturumda oluşturulan, dağıtılmamış geçiş dosyaları yeniden düzenlendi; üretimde uygulanmış geçiş değiştirilmedi.

Güncel doğrulama: `mvn -q clean test` ile 49 test geçti (0 hata/başarısızlık). İzole PostgreSQL 18 boş veritabanında uygulama açıldı; 2 Flyway geçişi, 6 uygulama tablosu, 195 soru ve 0 rol/izin tablosu doğrulandı. Test veritabanı sunucusu durduruldu.

## Karar kaydı

6 Aralık 2026: İlk rol tasarımı uygulamanın güncel ihtiyacına uymuyordu. Kullanıcı önce misafir, ardından yönetici ve moderatör rollerini reddetti; yerel rol kodu, testleri ve yönetim API'si kaldırıldı. Önceki 10 tablo ve rol testi sonuçları bu yeni kapsamın kanıtı değildir.

## Sonraki karar

Kullanıcı daha sonra kriterleri tamamlamak için oda sahibi/katılımcı rol ayrımını açıkça onayladı. Yukarıdaki tek kullanıcı türü kararı hesap genelini ifade eder; güncel oda rolleri ve 15 tablo tasarımı [Prompt 02](02-multiplayer-persistence.md) ve güncel gereksinim belgelerinde tanımlıdır. Bu dosyadaki önceki 14 tablo/rol kapsam dışı notları tarihsel karardır.
