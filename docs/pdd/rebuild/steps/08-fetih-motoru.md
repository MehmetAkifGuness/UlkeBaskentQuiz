# Prompt 08 — Çevrim içi fetih motoru

## Amaç

Çevrim içi fetih motoru. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

07 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/contracts.json
- reference/rule-constants.json

## Uygulama

Harita katalogundaki playable ISO listesiyle fetih odası/create/join/quickmatch/ready/start/answer/pause/resume/leave/state/access akışlarını kur. HOST ve hazır koşulunu sunucuda uygula. Hedef ülkeyi fethedilmemiş havuzdan seç; doğru1puan/1ülke ve renk sahipliği, yanlış-1can, turda3can, iki oyuncu cansızsa skip. 900ms geçiş; bitişte tek sonuç. Aynı ülke iki oyuncuya yazılamaz; map claims/players/round/status aynı işlemde saklanır. Katılımcının lobiye dönmesi pause değildir. Sunucu restart ve client rejoin'de ülke renkleri/skor/rol/pausestate ve timer devamı korunur. Kalıcı durumdan zaman aşımı ve boş oda cleanup kurallarını uygula.

## İş kuralları

- Fetihte renkler farklı olmalı ve lobiye dönüş sonrası tekrar duraklatılabilmelidir.
- Fetih ülke sahipliği, ready ve renk verisini saklamalı ve ortak sonuçla tamamlanmalıdır.

## Oluşan dosyalar

- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPlayerColors.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPauseService.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestGameServiceImpl.java`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-06, M-08, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
