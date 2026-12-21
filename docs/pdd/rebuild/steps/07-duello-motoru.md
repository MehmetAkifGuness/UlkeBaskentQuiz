# Prompt 07 — Online/bot düello motoru

## Amaç

Online/bot düello motoru. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

06 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/contracts.json
- reference/rule-constants.json

## Uygulama

Create/join/quick-match/leave/state/access düello akışlarını ve WebSocket answer protokolünü gerçekleştir. İki oyuncu eşleşince otomatik başla; soru havuzu, maxRounds ve mode varsayılanlarını DTO ve kurallardan al. Tur20s; her oyuncudan bir cevap; ilk doğruya1puan ve kilit; iki yanlış/timeout sonlandırır. 900ms sonraki tur. Bot Easy/Medium/Hard profillerini yerel fetih botuyla karıştırma. Şıkları, verilen cevapları, süreleri, geçmiş turları ve sonuç tekilliğini kalıcılaştır. Disconnection/rejoin/host devri ve oyundan ayrılma, eski timer yarışını önleyen scheduler cleanup. Çıkış state'inde doğru cevabı henüz cevaplanmamış istemciye sızdırma.

## İş kuralları

- Düello motoru tur, şık, cevap kilidi, süre, bot ve sonucu yönetmeli ve kaydı geri yüklemelidir.

## Oluşan dosyalar

- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelGameServiceImpl.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelAnswerService.java`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-06, M-08, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
