# Dünya Pusulası — PDD belgeleri

Proje: Flutter ile ülke, başkent, bayrak ve harita bilgisi öğrenme/yarışma uygulaması. İstemci uzak Spring Boot/PostgreSQL backend'iyle HTTP ve STOMP üzerinden haberleşir.

## Güncel kaynaklar

- [Uygulama ilerleme kaydı](13-execution-log.md)
- [15 tablonun ekran/API/CRUD/test izi](14-table-crud-traceability.md)
- [Mobil kabul matrisi ve açık cihaz kontrolleri](15-mobile-acceptance-matrix.md)
- [Test stratejisi ve CI kapıları](11-test-strategy.md)
- [Gerçek yerel LLM ajanı sözleşmesi](12-ai-agent-contract.md)

- [9 Aralık: iki ödev için güncel kriter analizi](10-dual-assignment-audit.md)
- [İki ödevin aşamalı uygulama planı](../superpowers/plans/2026-12-09-dual-assignment-compliance.md)
- [Bu analizin prompt ve doğrulama kaydı](prompts/03-dual-assignment-analysis.md)
- Kaynak duyurular: [Flutter/PDD](sources/flutter-pdd-announcement.txt), [CI/CD ve AI test](sources/cicd-ai-testing-announcement.txt)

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

9 Aralık kapsamı: ikinci ödevin web/Selenium şartı kullanıcı tarafından doğrulandı. Aynı Java backend'e bağlı web arayüzü, Selenium ve yerel LLM test ajanı ayrı worktree'de uygulandı. [CI #4](https://github.com/MehmetAkifGuness/UlkeBaskentQuiz/actions/runs/48333245579) bütün test kapılarından geçti; [CI #5](https://github.com/MehmetAkifGuness/UlkeBaskentQuiz/actions/runs/48333253721) gerçek JUnit hatasının yayın kapısını ve dağıtımı engellediğini gösterir. Güncel işlem ve dağıtım kanıtı `13-execution-log.md` dosyasındadır.

## Süreç

- [Oda rolleri: teknik kanıt ve akademik kabul sorusu](16-role-acceptance.md)

Gereksinim → veri/API/iş kuralı → prompt → kod → test → kabul kanıtı. Geçmişe dönük sahte prompt veya test kanıtı üretilmez. Yerel test/derleme ve üretim/gerçek cihaz onayı ayrı kaydedilir. Kullanıcı canlı CI ve dağıtımı açıkça yetkilendirmiştir; fiziksel/iki cihaz demosu ve hocanın rol kapsamına onayı ayrı kabul maddeleridir.
