# Dünya Pusulası

Coğrafya öğrenme ve yarışma uygulaması. Flutter mobil ve HTML/CSS/TypeScript web istemcileri aynı Java 21 / Spring Boot / PostgreSQL backend'ini kullanır.

| Dizin | Sorumluluk |
| --- | --- |
| [DunyaUlkeleri](DunyaUlkeleri/README.md) | API, iş kuralları, veritabanı; backend ve web için tüm testler |
| [dunya_ulkeleri_flutter](dunya_ulkeleri_flutter/README.md) | Flutter mobil uygulaması ve cihaz varlıkları |
| [dunya_ulkeleri_web](dunya_ulkeleri_web/README.md) | TypeScript tarayıcı istemcisi |
| [deploy](deploy/.env.example) | Docker Compose, Caddy ve sunucu dağıtımı |
| [docs/pdd](docs/pdd/README.md) | Yalnız Flutter ve Java backend geliştirme promptları |
| [docs/testing](docs/testing/README.md) | Backend/web test komutları ve kabul kayıtları |
| [docs/architecture](docs/architecture/07-technical-architecture.md) | Veri modeli, yetki ve mimari belgeleri |
| docs/requirements, docs/history, docs/notes, docs/reviews | Ödev metinleri, geçmiş kayıtlar, özgün notlar ve incelemeler |

Java 21, Node 24 ve Flutter gerekir. Kurulum için modül README dosyalarını kullan. Backend çalıştığında web adresi `http://localhost:8081/web/` olur. Maven web'i derler ve JAR'a ekler.

Tüm test kaynakları `DunyaUlkeleri/src/test` altındadır; Flutter ve web paketleri test kaynağı içermez. Testler backend API'sini ve gerçek web davranışını kapsar. CI test kapılarından sonra dağıtım yapar.

PDD tek bir 17 adımlık dizidir: Flutter ve Java backend'in oluşturulmasını anlatır. Web, test otomasyonu ve dağıtım promptları içermez. [Bağımsız yeniden üretim denemesinde](docs/testing/pdd-reproduction-2026-12-22.md) derleme ve temel backend akışları doğrulandı; girdi düzeltmeleri ve kabul sınırları kayıtlıdır.

[Dosya yerleşimi](docs/project-structure.md), [her dosyanın amacı](docs/project-file-guide.md), [test rehberi](docs/testing/README.md), [güvenlik incelemesi](docs/reviews/2026-12-21-senior-audit.md).
