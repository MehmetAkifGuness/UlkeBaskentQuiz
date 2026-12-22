# Prompt 12 — GameScreen ve tek kişilik oyun deneyimi

## Amaç

GameScreen ve tek kişilik oyun deneyimi. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

11 numaralı adımın kaynakları hazır olmalı.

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

Üst skor/can veya günlük/sonsuz başlığı, soru/skor ilerlemesi, soru metni, bayrak/harita görseli gerekiyorsa görsel, dört şık ve cevap geri bildirimini GameScreen'de kur. Soru animasyonu500ms/skor800ms; cevap işlenirken çift dokunma engeli. Referansta bulunmayan joker/mağaza/ödül barı ekleme. Bayrakla ülke sorusunda dört seçenek 320dp'de sığmalı; kısa ekranda esnek/kayan içerik. Start/answer yanıtı kaybolursa yeniden POST yerine recovery ekranı, GET resume ile farklı soru snapshot'ı doğrulanınca aç; belirsizlik yeniden açılışta sürsün. Game over günlük başarıyı metin kelimesine göre değil state ile, normal can kaybını ve sonsuz bitişini ayrı ele alsın. Ses/titreşim ayarlarına uy; geri basma devam/terk davranışını koru.

## İş kuralları

- Günlük başarı oyun durumundan belirlenmeli ve mesaj metninden bağımsız olmalıdır.
- Bayrak görseli ve dört seçenek kompakt ekranda taşmamalıdır.
- Belirsiz cevapta yeniden POST gönderilmemeli ve farklı soru okunana kadar giriş kilitli kalmalıdır.

Soru alanını kullanılabilir yüksekliğe uyarlayan bağımsız QuizQuestionCard widget'ını üret. Dar/yüksekliği sınırlı alanda bayrak veya simge ile soru metnini yan yana göster; geniş alanda dikey kart kullan. Bayrak/soru metni birlikte görünmeli, uzun içerik gerektiğinde kaydırılabilmeli. Şıkların tıklama ve cevap iş mantığını koru.

## Oluşan dosyalar

- `dunya_ulkeleri_flutter/lib/widgets/quiz_question_card.dart`

- `dunya_ulkeleri_flutter/lib/screens/game_screen/game_over_impl.dart`
- `dunya_ulkeleri_flutter/lib/screens/game_screen.dart`
- `dunya_ulkeleri_flutter/lib/providers/game_provider.dart`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-04, M-05, M-06, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
