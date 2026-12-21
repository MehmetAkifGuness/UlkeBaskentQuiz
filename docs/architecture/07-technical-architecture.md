# Teknik mimari ve iş kuralları

Flutter/Dart Android istemcisi mevcut Provider durum yönetimi ve HTTP/STOMP servislerini kullanır. Remote Spring Boot 3.2.3 / Java 21 API, PostgreSQL ve JWT kimlik doğrulaması sağlar. Docker Compose ve mevcut GitHub Actions dağıtım akışı korunur.

```mermaid
flowchart LR
  UI[Flutter ekranları] --> P[Provider]
  P --> HTTP[HTTP ve STOMP servisleri]
  HTTP --> API[REST / WebSocket + JWT ve oda izni]
  API --> S[Oyun servisleri]
  S --> Store[SessionStore]
  Store --> Cache[Kanonik oda nesnesi ve kilit]
  Store --> DB[PostgreSQL + Flyway]
```

## Veri akışı

Oda oluşturma/katılma/cevap işlemlerinin mevcut API biçimi korunur. JDBC SessionStore adaptörleri, aynı süreçte oda nesnesini koruyup kayıtları veritabanına yazar. `version` eşleşmeyen yazma başarısız olur; başarısız kayıt sonrası aynı oda nesnesi ve kilidi korunarak son başarılı kaydın bağımsız anlık görüntüsüne dönülür. Veritabanı da erişilemiyorsa bekleyen isteğin değişiklikleri de geri alınır; yeni yazma kurtarma tamamlanana kadar reddedilir. İlişkisel turlar/şıklar/cevaplar kayıttan tekrar oluşturulur. Oyuncu bağlantı durumu kalıcı gerçek kabul edilmez.

Kupa sonucu, biten oturumun `result_applied` işaretiyle aynı işlemde kullanıcı skorlarına uygulanır. Karşılıklı kullanıcı kilitleri kararlı sırayla alınır. Tek maçın tekrar kaydı veya yeniden başlatma kupayı ikinci kez artırmaz.

## Hata ve güvenlik

Mevcut `ApiErrorResponse` JSON biçimi korunur. JWT geçersizliği 401, oda/işlem izni 403, iş durumu çakışması 409 olarak sunulur. FK, PK ve oda kodu benzersizliği veritabanında uygulanır. Girişte rol seçimi yoktur; HTTP gövdesindeki kullanıcı adı güven kaynağı değildir.

## Geçiş ve geri dönüş

Flyway ortak şema geçişlerini `db/migration/common`, PostgreSQL soru verilerini `db/migration/postgresql` altından yükler. Eski şema sürüm 1'de temel alınır; boş kurulumda V1 kullanıcı/soru çekirdeği oluşturur, V2 195 soru ekler, V3 oyun tablolarını kurar. H2 testleri PostgreSQL'e özel seed'i çalıştırmaz. Flyway geçmiş tablosu uygulama tablo sayısına katılmaz.

Mevcut `ddl-auto=update` eski altı tablo için korunmuştur; tüm eski şema sürümlü geçişe taşınmadan `validate` yapılmaz. Yeni geçişler eklemelidir; eski kullanıcı verisi/sütunları silinmez. Dağıtım betiği zaten DB yedeği ve backend sağlık kontrolü yapar. Uygulama geri dönüşü, yeni oyun tablolarını otomatik silmez; üretim yedeği bağımsız saklanır.

9 Aralık yerel CI tanımı: backend işi bütün testlerden sonra izole PostgreSQL 16 servisiyle migration/rol/üyelik/logout/kupa entegrasyon testlerini çalıştırır. GitHub'daki son çalışma sonucu bu yerel YAML incelemesiyle doğrulanmış değildir.

## Onaylanan iki ödev genişlemesi

Mevcut mobil istemci ve API korunarak aynı Spring Boot uygulamasına `/web/` statik istemcisi eklendi. Selenium gerçek Chrome/Java backend/izole PostgreSQL akışında sekiz testi geçti. Yerel LLM ajanı sınırlı JSON senaryolar üretti; doğrulanmış runner altı gerçek API kontrolünü ve kasıtlı hata sunucusunu çalıştırdı. Yeni CI needs zinciri kaynakta Unit→Integration→E2E→AI→Deploy ve ek Flutter kapısıyla tanımlı; GitHub ve canlı kabulü henüz yapılmadı. Ayrıntılar [test stratejisinde](../testing/11-test-strategy.md) ve [ajan sözleşmesinde](../testing/12-ai-agent-contract.md).

Bu sürüm tek backend örneği içindir. Çoklu örneğe geçilirse yalnızca CAS yeterli değildir; oda ve zamanlayıcı sahipliği ayrıca koordine edilmelidir. Üretime push yapılmadan PostgreSQL geçişi, testler ve gerçek cihaz akışı gözden geçirilmelidir.
