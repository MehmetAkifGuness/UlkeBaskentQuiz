# Prompt 00 — Ürün kapsamını ve geliştirme sırasını tanımla

## Amaç

Ürün kapsamını ve geliştirme sırasını tanımla. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

İlk adım; ürün kapsamını oluştur.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/screens.json

## Uygulama

Dünya Pusulası için ürün amacını, hedef kullanıcıyı, 15 tablonun sorumluluğunu ve 23 mobil ekranın akışını tanımla. Flutter uygulaması gerçek Java/PostgreSQL backend ile haberleşsin. Kayıt/giriş, ülke-başkent-bayrak quiz, günlük/sonsuz mod, düello, dünya fethi, harita/sözlük, profil ve sıralama kapsamını koru. Misafir/admin/moderatör ekleme; roller oda sahibi HOST ve PARTICIPANT olsun. Renk ve yerleşim kaynağı gerçek koyu mavi Flutter tasarımıdır. Google ve SMTP gibi harici hesap ayarlarını operatör girdisi olarak ayır. Mevcut projeden kod kopyalamadan bu belgelerden üret.

## Oluşan dosyalar

- `docs/pdd/README.md`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
