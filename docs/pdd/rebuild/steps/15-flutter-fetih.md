# Prompt 15 — Pratik, bot ve online fetih ekranları

## Amaç

Pratik, bot ve online fetih ekranları. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

14 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/screens.json
- reference/theme.json
- reference/contracts.json

## Uygulama

ConquestPracticeScreen harita/hedef/doğru-yanlış/bitir; ConquestBotScreen zorluk/insan-bot skor/can ve otomatik hamleler. Yerel bot profillerini product-spec'ten al; cevap/retry timerlarını yeni tur/bitir/dispose'da temizle. OnlineEntry oda/kod/hızlı eşleşme; OnlineLobby oda kodu kopyala, rol, ready/bağlantı/başlat/devam ve ortakpause açıklaması. OnlineGame canlı hedef, skor/can/renkli sahiplik, pause/resume/bağlantı ve sonuç. HOST ile PARTICIPANT menülerini ayır, tüm yetkiyi backend'e de bırak. Filtreye göre aynı playable ISO listesi; map datasource/palette state kimliği sabit kalmalı. Widget olmayan varlıkla yeni tasarım üretme.

## İş kuralları

- Fetih lobisinde hazır HOST başlatabilmeli ve PARTICIPANT başlatma/devam yapamamalıdır.
- Fetih güncellemesinde haritanın temeli ve ekran konumu korunmalıdır.

## Oluşan dosyalar

- `dunya_ulkeleri_flutter/lib/screens/conquest_online_lobby_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/conquest_online_game_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/conquest_practice_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/conquest_bot_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen.dart`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-04, M-05, M-06, M-08, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
