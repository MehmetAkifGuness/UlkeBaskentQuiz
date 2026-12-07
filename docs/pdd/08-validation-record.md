# Doğrulama ve teslim kaydı

Tarih: 6 Aralık 2026. Bu dosya yalnızca çalıştırılan doğrulamaları kaydeder.

| Kontrol | Sonuç / kanıt |
| --- | --- |
| Backend bütün testler | `mvn -q test`: 59 test, 0 başarısızlık, 0 hata. Temiz derlemede bulunan iki etkilenen test sorunu düzeltildi; sonraki bütün test koşusu geçti. |
| Flutter bütün testler | Dart/Flutter MCP `run_tests`: 18 test geçti. |
| Flutter bütün analiz | Dart/Flutter MCP `analyze_files`: No errors. |
| PostgreSQL boş kurulum | İzole PostgreSQL 18 `codex_multiplayer_final` DB'sinde `MultiplayerApplicationIntegrationTest` geçti. |
| PostgreSQL eski şema | İzole `codex_multiplayer_legacy_final`: başlangıçta altı eski tablo, örnek eski hesap ve iki eski çocuk hesabı sütunu; aynı entegrasyon testleri geçti. Sorgu sonucu: 15 uygulama tablosu, 195 soru, iki eski sütun, eski hesap yerinde. |
| Veri geri yükleme | `MultiplayerPersistenceTest`: tur/şık/cevap/süre/skor, hazır ve ülke/renk verileri yeni store örneğinde yüklendi; bağlantılar false. |
| İşlem tutarlılığı | CAS eski yazmayı reddetti; kupa hatasında oturum yazması geri alındı; tekrar bitiş kaydı kupayı artırmadı; lobi geçmişi gerçek maç katılımcılarından ayrıldı. |
| Kayıt hatası / kesinti | Başarısız yazma ve başarısız DB geri yüklemesinde kanonik nesne son başarılı anlık görüntüye döner; sıradaki ikinci değişiklik de geri alınır. |
| Yetki | REST oda okuma/ayrılma için başkasına 403; katılımcıya host işlemi reddi; oda rolü endpoint'i; STOMP sahte oyuncu, wildcard abonelik ve broker'a sahte yayın reddi. |
| Çıkış | Sunucuda JWT iptali sonrası aynı token 401; misafir girişi 404 kalır. |
| Kod inceleme | Bağımsız odaklı incelemede bulunan dört önemli sorun ve kesinti durumunun ek hata yolu regresyonlarla düzeltildi. |
| CI ayarı | PostgreSQL 16 servisli entegrasyon adımı eklendi; YAML parse edildi. GitHub'da bu yeni workflow henüz çalıştırılmadı. |

Ek odaklı kontrol: `MultiplayerRecoveryServiceTest` geçti; açık oyunların zamanlayıcıları ve bekleyen eşleşme odaları geri kurulur, PAUSED oyuna zamanlayıcı başlatılmaz. Böylece toplam 60 farklı backend testi doğrulandı (59 bütün test koşusu + 1 son eklenen odaklı test).

Android: `flutter build apk --debug --no-pub` başarılı (430,2 sn). Dosya: `dunya_ulkeleri_flutter/build/app/outputs/flutter-apk/app-debug.apk`.

Derleme sırasında Android cihaz/emülatör bağlı değildi. Daha sonra bir Android telefon bağlandı; iki cihazlı gerçek demo hâlâ yapılmadı. Üretime commit/push/dağıtım yapılmadı. İzole PostgreSQL test sunucusu durduruldu.

## 7 Aralık 2026 — dağıtım öncesi tekrar kontrol

| Kontrol | Sonuç |
| --- | --- |
| Backend | 61 test, 0 hata; günlük ve sonsuz oyunun 1 can ayarını koruyan regresyon testi eklendi. |
| PostgreSQL | Boş veritabanında 15 uygulama tablosu ve 195 soru; gerçek PostgreSQL entegrasyon testleri geçti. |
| Flutter | 19 widget/birim testi geçti; `flutter analyze` hatasız. Dar ekranda bayraktan ülke sorusu ve skor satırı taşması testle yeniden üretildi ve düzeltildi. |
| Harita verisi | 4 Python testi ve katalog üretiminde değişiklik olmaması kontrolü geçti. |
| API | Tek oyunculu başlat/devam/cevap, günlük tekrar sınırı, sonsuz mod, profil, sıralama, düello/fetih oda oluşturma-katılma, HOST/PARTICIPANT yetkileri, geçmiş, çıkış ve JWT iptali yerel PostgreSQL üzerinde doğrulandı. |
| Android Google | Test paketindeki (`.debug`) hesap seçimi `[16] Account reauth failed` ile başarısızdı. Yayın paketi ve kayıtlı imzayla gerçek telefonda Google hesap seçimi, izin ve uygulamaya giriş tamamlandı; çıkıştan sonra aynı test hesabıyla yeniden giriş de geçti. Hata bildirimi ile Google oturumunu çıkışta temizleme eklendi. |
| Android bayrak modu | Güncel yayın APK'sında gerçek telefonda bayrak sorusu ve dört şık taşma olmadan gösterildi. |
| Canlı sunucu | Maç geçmişi için yeni backend dağıtımı bekleniyor. Bu bölüm yazıldığında yeni commit henüz gönderilmedi. |

İki sanal cihaz aynı anda başlatıldı ancak bellek baskısı ve Android System UI yanıt vermeme durumu yüzünden arayüz demosu tamamlanamadı. İki ayrı kullanıcıyla oda katılımı ve yetki kontrolleri yerel API üzerinden tamamlandı.
