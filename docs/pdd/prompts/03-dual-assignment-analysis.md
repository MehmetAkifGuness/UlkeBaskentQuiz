# PDD kaydı 03 — iki duyurunun mevcut projeye uygulanması

Tarih: 9 Aralık 2026. Bu kayıt bu oturumda hazırlanan analiz içindir; geçmiş çalışmalara sonradan prompt kanıtı atamaz.

## Kullanıcı talebi

Paylaşılan Flutter/PDD ve CI/CD–AI test duyurularını analiz et; mevcut projeyi karşılaştır; düzenleme aşamalarını ve yol haritasını oluştur; sonra uygulamayı düzenlemeye başla.

Kullanıcı açıklaması: web/Selenium ikinci ödevde de isteniyor. Önceki ürün kararları: misafir yok, global yönetici/moderatör yok, oda sahibi ve katılımcı var. Tasarım çalışması beklemede.

## Analiz promptunun kapsamı

- Yalnız gerçek kod, test, migration ve CI kanıtlarıyla durum belirt.
- En az 15 anlamlı tablo ve 15 farklı ekranı ayrı değerlendir; örnek bildirim/yönetici ekranlarını zorunlu sayma.
- Java API'nin varlığını web kullanıcı arayüzü veya Selenium testi yapılmış gibi sunma.
- Unit, DB/API integration, Selenium E2E ve gerçek LLM Agent aşamalarının deploy kapısını ayrı tanımla.
- API/şema/iş kurallarını koru; web için aynı backend'e bağlı en küçük gerçek kullanıcı akışını öner.
- Ajanın model çıktısını doğrula, sınırlı test runner'ıyla gerçek assertion çalıştır ve rapor üret; model eksikse başarılı sayma.
- Her faz için dosya kapsamı, kabul, test ve teslim kanıtı belirle. Canlı ortam veya yeni GitHub koşusu doğrulanmadan tamamlandı deme.

## Çıktı ve test izi

Gereksinimler M-01..M-09, C-01..C-08 → `10-dual-assignment-audit.md` → `docs/superpowers/plans/2026-12-09-dual-assignment-compliance.md` Görev 0..7.

Bu oturumda uygulama kaynak kodu, API veya veritabanı şeması değiştirilmedi. Başlangıç doğrulaması: Maven çıkış 0, 61 test/0 hata; Flutter 19 test geçti ve analiz No errors; Python harita testleri 4/4. Gerçek PostgreSQL, web, Selenium, LLM ve canlı dağıtım bu oturumda doğrulanmadı.

Sonraki promptlar her görev başlamadan ilgili kesin request/response sözleşmesi, beklenen hata ve test adlarını içerecek. Bu plan, gelecekteki testlerin geçtiğine dair kanıt değildir.
