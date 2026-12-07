# Dünya Pusulası — PDD belgeleri

Proje: Flutter ile ülke, başkent, bayrak ve harita bilgisi öğrenme/yarışma uygulaması. İstemci uzak Spring Boot/PostgreSQL backend'iyle HTTP ve STOMP üzerinden haberleşir.

## Güncel kaynaklar

- [Veri modeli ve 15 tablo](01-data-model.md)
- [Yol haritası ve öğrenci–AI iş bölümü](02-roadmap-and-ownership.md)
- [Kalıcılık uygulama planı](03-multiplayer-implementation-plan.md)
- [Gereksinimler ve kabul](04-requirements-and-acceptance.md)
- [23 ekran ve UX kuralları](05-ui-ux.md)
- [Kimlik doğrulama ve oda rolleri](06-authentication-authorization.md)
- [Teknik mimari ve geçiş](07-technical-architecture.md)
- [Doğrulama ve teslim kaydı](08-validation-record.md)
- [İki cihazlı demo senaryosu](09-two-device-demo.md)
- [Güncel kalıcılık/rol prompt'u](prompts/02-multiplayer-persistence.md)

`prompts/01-role-foundation.md` önceki tasarımın değişim kaydıdır. Güncel kullanıcı kararı: misafir girişsiz, global yönetici/moderatörsüz; oda kapsamında HOST/PARTICIPANT rolleri. Güncel gereksinim belgeleri eski tasarımın önüne geçer.

## Süreç

Gereksinim → veri/API/iş kuralı → prompt → kod → test → kabul kanıtı. Geçmişe dönük sahte prompt veya test kanıtı üretilmez. Yerel test/derleme ve üretim/gerçek cihaz onayı ayrı kaydedilir. Bu çalışmada üretime push yapılmamıştır.
