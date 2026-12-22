# Prompt 09 — Flutter tema, gezinme, servis ve oturum temelini üret

## Amaç

Flutter tema, gezinme, servis ve oturum temelini üret. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

08 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/theme.json
- reference/screens.json
- reference/contracts.json

## Uygulama

Material3 koyu tema tokenlarını birebir uygula; font ekleme. GeoBackground koyu gradient ve düşük opaklıklı üç mavi/yeşil glow; GlassCard/GeoBottomNav/AppAvatar/ortak form ve hata bileşenleri. Beş sekmeli lazy IndexedStack MainScreen; root AuthProvider, SettingsProvider, GameProvider, ProfileProvider, world-map, duel ve iki conquest provider. HTTP/STOMP model-serileştirmesi contracts ile aynı; base URL .env ve build override, JWT secure storage, UI tercihleri SharedPreferences. Geç gelen eski token401 yeni oturumu kapatmasın; mevcut token reddinde tek logout. Token'ı loglama. ActiveMatchStore yalnız güvenli oda kimliği ve belirsiz cevap kurtarmasını tutar; çıkış ve yanlış kimlikte sınırları uygula. Timer/subscription dispose; klavye ve erişilebilirlik temeli.

## İş kuralları

- Beş sekmeli kabuk doğru hedefi açmalı ve aktif maç kimliği geri yüklenmelidir.
- Eski 401 yeni oturumu kapatmamalı, güncel oturumun eşzamanlı 401 yanıtları tek çıkış yapmalıdır.

Oturum geri yüklemeyi uygulama açılışında tek kez başlat; AuthProvider her bildiriminde aynı Future yeniden oluşturulmasın. Giriş yüklenirken yazılan form alanları korunmalı. Ekranın oturum kararı güncel auth.token üzerinden verilmeli; çıkıştan sonra geçmişte başarılı olmuş geri yükleme sonucu kullanıcıyı tekrar ana ekrana taşımamalı.

## Oluşan dosyalar

- `dunya_ulkeleri_flutter/lib/screens/main_screen.dart`
- `dunya_ulkeleri_flutter/lib/services/active_match_store.dart`
- `dunya_ulkeleri_flutter/lib/widgets/geo_bottom_nav.dart`
- `dunya_ulkeleri_flutter/lib/services/user.service.dart`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-01, M-04, M-05, M-06, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
