# Prompt 04 — Quiz, günlük görev, sonsuz ve devam motoru

## Amaç

Quiz, günlük görev, sonsuz ve devam motoru. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

03 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/contracts.json
- reference/rule-constants.json

## Uygulama

GameController query/body ve GameStatusResponse alanlarını aynen uygula. Kategori/mod filtreli soru seçimi, dört benzersiz şık ve sunucuda doğru cevap; bayrakta ISO sorusu. SessionStore/JPA üzerinden skor/can/sorulmuşlar/güncel soru/şık ve zaman kalıcı olsun. Önceki yarım oturum yeni oyunda terk edilsin. Puan clamp(round(2000/max(.1,t)),200,2000); .5sn ağ toleransı, 3sn sapma ve 100ms spam sınırı. Günlük tarih seed'i, aynı10 soru, tek başlatma409 ve yanlışta devam; ENDLESS ilk yanlışta bitiş. Doğru/yanlış sonrası profil/hata defteri/final istatistik değişikliklerini işleme dahil et. Resume204/aynı sorunun korunması, yanlış sahiplik ve bitmiş oturuma tekrar cevap sınırlarını ele al.

## İş kuralları

- Bayrak sorusu ülkeyi sormalı ve resume aynı soru bilgisini korumalıdır.
- Günlük aynı tarihte aynı 10 soruyu vermeli, tekrar başlangıcı 409 ile reddetmelidir. Sonsuz ilk yanlışta bitmeli ve skor formüle uymalıdır.

## Oluşan dosyalar

- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameQuestionService.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameServiceImpl.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DailyChallengeService.java`
- `DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameAnswerService.java`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-03, M-06, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
