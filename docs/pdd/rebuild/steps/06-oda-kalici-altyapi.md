# Prompt 06 — Oda rolleri, JDBC kalıcılık ve STOMP protokolü

## Amaç

Oda rolleri, JDBC kalıcılık ve STOMP protokolü. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

05 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/contracts.json
- reference/routing.json
- reference/data-model.md
- reference/authorization.md

## Uygulama

Duel/Conquest store arayüzleri, JDBC adaptörleri, kanonik oda cache ve oda kilidi; version CAS ve transaction içinde alt kayıt güncellemelerini kur. Oda/oyuncu kimliğini kullanıcı FK'siyle çöz; body username/roleCode'a güvenme. Merkezi RoomRole/RoomPermission/RoomAccessService hem REST hem STOMP'ta aynı yetkiyi uygulasın. Routing endpoint/prefix/topic sözleşmesini koru; somut oda aboneliği, CONNECT/SEND/SUBSCRIBE kimliği, başka oda/playerId/wildcard/topic publish reddi. Oda kodu ve oyuncu sırası, ayrılan active=false/entered_match ve archive yaşam döngüsü. Store save hatasında bellekte kirli state bırakma, son kalıcı snapshot'a dön. Yeniden başlatmada timer/quick-match geri kurma API'lerini hazırlayarak bağlantıyı disconnected kabul et.

## İş kuralları

- HOST oda kontrolünü yapabilmeli, PARTICIPANT yetkisini yükseltememelidir.
- Eski version yazısı reddedilmeli, sonuç ve skor tek transaction içinde bir kez uygulanmalıdır.

## Oluşan dosyalar

- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/RoomAccessService.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/StompSessionAuthInterceptor.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/MultiplayerJdbcSupport.java`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-06, M-08, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
