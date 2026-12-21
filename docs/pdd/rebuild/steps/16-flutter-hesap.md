# Prompt 16 — Profil, ayarlar, sıralama ve online geçmiş UI

## Amaç

Profil, ayarlar, sıralama ve online geçmiş UI. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

15 numaralı adımın kaynakları hazır olmalı.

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

ProfileScreen avatar/isim düzenleme, seviye ve lig, stratejik analiz/kategori ustalıkları, genel istatistik/çevrim içi maçlar/çıkış. SetupScreen ayarlardır: ses/titreşim, isim ve fotoğraf görünürlüğü izinleri, gizlilik/öğrenme linkleri ve Hesabı Sil; yalnız oyun kurulum formuna dönüştürme. Hesap silme SİL onayıyla, yalnız signed-in kullanıcı. LeaderboardScreen kategori/mod ve kupa ligi, boş liste/yenile/hata. MultiplayerHistoryScreen merkezi100 kayıt, aktif ve hâlâ üyelikte resume; bitmişte resume yok. ProfileProvider ile avatar/isim güncellemesi anlık yansısın; custom bytes null ile gerçekten temizlenebilsin. Kayıp/gecikmiş eski-token401 yeni oturuma dokunmasın. Avatar native image picker, yükleme/yeniden açılışta geri alma ve hazır avatara dönüş çalışmalı.

## İş kuralları

- Geçmiş hata sonrası tekrar denenmeli ve yalnız aktif maç devam ettirilebilmelidir.
- Profil ve sıralama tercihleri korunmalı, fotoğraf ve hesap işlemleri kalıcı olmalıdır.

## Oluşan dosyalar

- `dunya_ulkeleri_flutter/lib/screens/multiplayer_history_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/setup_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/profile_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/leaderboard_screen.dart`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-03, M-04, M-05, M-06, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
