# Prompt 02 — 15 tabloyu, ülke kataloğunu ve varlıkları kur

## Amaç

15 tabloyu, ülke kataloğunu ve varlıkları kur. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

01 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/data-model.md
- reference/table-crud.md
- reference/contracts.json
- reference/assets.zip
- reference/assets-manifest.json

- reference/migrations/common/V4__independent_password_reset_lifecycle.sql

## Uygulama

reference/migrations içindeki SQL'leri aynı common/postgresql Flyway yollarına al. contracts entity alanları ve JPA ilişkileriyle users/question/game_session ve üç koleksiyon tablosunu kur; V3'ün dokuz oyun tablosunu JDBC için hazırlamakla yetin, henüz oyun motoru yazma. PK/FK/unique/check, cascade ve kullanıcı silmede SET NULL sınırları korunmalı. assets.zip'i Flutter köküne aç; GeoJSON/ISO/ülke/avatars/sounds/icon dosyaları özgün yollarında kalmalı. 195 seed kaydını ve harita katalog ISO eşleşmesini doğrula; elle yaklaşık ülke listesi veya sahte koordinat üretme. Boş veritabanı ve mevcut altı tablolu şemadan geçişi migration sırasıyla destekle.

## İş kuralları

- Şema Flyway history dışında 15 anlamlı tablo içermelidir.
- 195 ülke ve 26 varlık sabit içerikle sağlanmalıdır.

## Oluşan dosyalar

- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/User.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/MultiplayerJdbcSupport.java`
- `DunyaUlkeleri/src/main/resources/db/migration/common/V3__multiplayer_sessions.sql`
- `dunya_ulkeleri_flutter/lib/services/country_catalog_service.dart`
- `dunya_ulkeleri_flutter/assets/countries/country_catalog.json`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-02, M-03, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
