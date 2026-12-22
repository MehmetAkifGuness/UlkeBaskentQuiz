# Prompt 13 — Harita, sözlük, ülke detayı ve hata defteri

## Amaç

Harita, sözlük, ülke detayı ve hata defteri. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

12 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/screens.json
- reference/theme.json
- reference/assets.zip
- reference/assets-manifest.json
- reference/contracts.json

## Uygulama

WorldMapScreen gerçek GeoJSON ve ISO eşlemesiyle pan/zoom/ülke seçimi ve detay kartı sunsun. Antimeridyen ve çok parçalı geometride representative point seçimi; provider tick'lerinde viewport resetlenmesin. DictionaryScreen backend195 kayıt, Türkçe arama/kıta filtresi, boş sonuç; CountryDetailScreen başkent/kıta/bayrak/konum ve bilgi bölümleri. Harita geometrisi/ISO/ülke katalogları verilen assetlerden, listeler gerçek API'den; statik sahte profil/yanlış listesi yok. MistakeScreen kendi yanlışları, ilerleme ve kaydı öğrendim/sil işlemi; silme hatasında yanlış başarı gösterme. Loading/hata/retry/boş, uzun ülke adları ve küçük ekranda kaydırma; her ekrana ayrı harita datası üretme.

## İş kuralları

- Harita ülke kataloğunu etiket taşması olmadan göstermelidir.
- Sözlük, ülke detayı ve hata defteri arama/detay/silme akışlarını sunmalıdır.

Ülke detayında bayrağın tamamını en-boy oranını koruyarak göster; geniş tablet kartında bayrağı kırparak tek renge dönüşmesine izin verme.

## Oluşan dosyalar

- `dunya_ulkeleri_flutter/lib/screens/world_map_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/dictionary_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/country_detail_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/mistake_screen.dart`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-04, M-05, M-06, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
