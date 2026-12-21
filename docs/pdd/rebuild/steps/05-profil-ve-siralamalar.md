# Prompt 05 — Hesap CRUD, yanlışlar, lig ve geçmiş sorguları

## Amaç

Hesap CRUD, yanlışlar, lig ve geçmiş sorguları. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

04 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/contracts.json
- reference/table-crud.md

## Uygulama

User API'leri: profil/username/avatar upload-read-delete/hazır avatar; isim/fotoğraf görünürlük izinleri; kategori rekorları/recent sessions/leaderboard/lig/mistakes/delete-account. İsim3..20/unique, isim değişince yeni JWT. Fotoğraf2MiB ve uygun içerik; kullanıcı girdisini public kimlik yerine doğrudan yayımlama. Lig basamakları, sezon düşüşü ve kupa formülü product-spec ile aynı. Kendi hesabı/yanlışı dışında silme yok. Silinen kullanıcının diğer katılımcıya ait çok oyunculu sonucu korunur. Tarihçe query sözleşmesini hazırla; çok oyunculu veriler sonraki adımda dolacak. Başlangıçta boş sorgu dönmesini gerçek empty state olarak ele al, sabit sahte istatistik ekleme.

## İş kuralları

- İsim/avatar değişimi ve hesap silme güncel kullanıcı kimliğiyle uygulanmalıdır.
- Sıralama, yanlışlar ve geçmiş sorguları veri ve görünürlük izinlerine uymalıdır.

## Oluşan dosyalar

- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserServiceImpl.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserProfileQueryServiceImpl.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/LeaderboardServiceImpl.java`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-03, M-06, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
