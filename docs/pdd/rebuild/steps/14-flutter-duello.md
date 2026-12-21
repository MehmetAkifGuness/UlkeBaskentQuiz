# Prompt 14 — Düello giriş, canlı oyun ve sonuç UI

## Amaç

Düello giriş, canlı oyun ve sonuç UI. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

13 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/screens.json
- reference/theme.json
- reference/contracts.json
- reference/routing.json

## Uygulama

DuelEntryScreen oda oluştur/koda katıl/hızlı eşleşme/bot zorluğu ve kategori/mod akışlarını sunar. DuelProvider REST ile üyelik, STOMP ile canlıstate/answer ve bağlantı; oyuncu kimlikleri güvenli ActiveMatchStore'a. DuelGameScreen iki skor/oyuncu, round/20sn, dört şık/kilit ve bağlantı durumu. Sonuç ekranı skor/beraberlik/kazanan ve yeniden oyun/merkeze dönüş. Doğru yanıtı istemcide belirleyip sunucuyu atlama. Yeniden bağlanma ve sürdürmede aynı tur/şık; kapanışta subscription/timer temizliği; yetkisiz odada dürüst hata.

## İş kuralları

- Düello giriş/oyun/sonuç ekranları sunucu durumuyla ilerlemeli ve aktif maça dönebilmelidir.

## Oluşan dosyalar

- `dunya_ulkeleri_flutter/lib/screens/duel_entry_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/duel_game_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/duel_result_screen.dart`
- `dunya_ulkeleri_flutter/lib/providers/duel_provider.dart`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-04, M-05, M-06, M-08, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
