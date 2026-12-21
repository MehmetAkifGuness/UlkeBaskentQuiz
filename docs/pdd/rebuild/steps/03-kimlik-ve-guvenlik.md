# Prompt 03 — Kayıt, JWT, Google ve merkezi güvenliği üret

## Amaç

Kayıt, JWT, Google ve merkezi güvenliği üret. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

02 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/contracts.json
- reference/authorization.md

## Uygulama

AuthController ve auth DTO sözleşmelerini aynen uygula; BCrypt, tek aktif JWT, kayıt/e-posta kodu/resend/forgot/reset/logout. Kod altı rakam/10dk/5 yanlış; parola @NotBlank ve min6. Forgot bilinmeyen kimliği açığa vurmasın; reset eski JWT'yi iptal etsin. Google ID token imza/issuer/audience/email doğrulaması ve mevcut hesapla güvenli eşleme; istemci sırrı mobilde bulunmasın. JWT filtresi ve STOMP kimlik sınırını hazırla; guest404, korumalı alan401, yetki403 ve ortak JSON hata zarfı. Rate limit ve avatar boyut sınırları için reference/rule-constants.json'daki deklarasyonları kullan. SMTP taşımasını yapılandır; gönderim hatalarını ele al ve kullanıcıya anlamlı geri bildirim ver.

## İş kuralları

- Kayıt, doğrulama, reset ve logout oturum yaşam döngüsünü uygulamalıdır.
- Google kimliği mevcut hesabı ilerlemesini koruyarak bağlamalıdır.

## Oluşan dosyalar

- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/AuthServiceImpl.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/JwtAuthenticationFilter.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GoogleAuthService.java`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

Doğrulama ve parola sıfırlama yaşam döngülerini bağımsız tut. codeGenerationTime/failedAttemptCount yalnız e-posta doğrulamasına, resetCodeGenerationTime/resetFailedAttemptCount yalnız parola sıfırlamaya aittir. Her türün oluşturma, 10 dakika süre, 5 yanlış deneme ve tüketme işlemleri diğer türü değiştirmesin. Oluşturulma zamanı bulunmayan veya tüketilmiş kodu reddet. V4 migration ile iki yeni reset alanını ekle; eski sıfırlama kodu bağımsız zaman taşımıyorsa yeniden istenmesi gerekir. HTTP/JSON sözleşmesini koru.

## Gereksinim bağı

M-07, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
