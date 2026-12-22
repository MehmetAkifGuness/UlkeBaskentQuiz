# Prompt 11 — Dashboard ve oyun merkezini oluştur

## Amaç

Dashboard ve oyun merkezini oluştur. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

10 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/screens.json
- reference/theme.json

## Uygulama

DashboardScreen theme.json ile tanımlanan koyu mavi düzen: Hoş geldin kullanıcı, keşif altmetni; Oyuna Başla ve Kısa Rehber; sıralama/profil kısayolları, Dünya Haritası, Dünya Fethi Pratik, Botlarla Dünya Fethi, Online Dünya Fethi ve gerçek günlük seri. HomeScreen oyun merkezi kategori/mod seçimlerini, Günün Görevi ve Sonsuz'u ve düello/fetih girişlerini product-spec içindeki mod ve aşağıdaki navigasyon kurallarıyla birleştirsin. Ekran referansındaki metin/icon/düzen değerlerini kullan; sahte XP, harita kahraman görseli, bildirim rozeti veya olmayan ödül kartı ekleme. API loading/error/empty, devam eden oyun seçeneği ve yeni oyunun eski oturumu terk etmesi görünür olmalı. Günlük hak kullanıldı durumunu sunucudan yansıt.

## İş kuralları

- Dashboard ve oyun merkezi kısayolları, günlük hak ve aktif oyun bilgisi gerçek durumdan gelmelidir.

Dar ekranlarda anasayfanın Sıralama/Profil kısa yol kartlarını tek sütuna, yeterli genişlikte iki sütuna yerleştir. Başlık ve açıklamalar harf/hece halinde parçalanmadan okunabilmeli; gezinme hedeflerini koru.

## Oluşan dosyalar

- `dunya_ulkeleri_flutter/lib/screens/dashboard_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/home_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/setup_screen.dart`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-04, M-05, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
