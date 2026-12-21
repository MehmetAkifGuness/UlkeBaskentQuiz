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

## 9 Aralık 2026 — iki ödev başlangıcı ve PostgreSQL kabulü

Çalışma dalı `feat/dual-assignment`, başlangıç SHA `37113d3`. Yerel kaynak kodu bu şema kontrolü için değiştirilmedi. Kullanıcı planı ve ayrı çalışma alanını onayladı.

| Kontrol | Sonuç |
| --- | --- |
| Başlangıç backend | `mvn -q test`: 61 test, 0 failure/error/skipped; 28 Surefire raporu. |
| Başlangıç Flutter/harita | MCP analyze: No errors; MCP run_tests: 19 geçti; Python unittest: 4 geçti. |
| PostgreSQL 18 boş DB | İzole `127.0.0.1:55439/codex_pdd_blank`: MultiplayerApplicationIntegrationTest exit 0. |
| PostgreSQL 18 eski şema | Yeni test DB'si `codex_pdd_legacy`, başlangıçta altı eski tablo; boş kurulumdan sadece altı tablonun şeması alınmış sentetik fixture, üretim kopyası değil. MultiplayerApplicationIntegrationTest: 3 test, 0 hata. |
| Tekrar açılış | Aynı eski DB'de aynı test sınıfı tekrar çalıştırıldı: exit 0, 3 test/0 hata. Soru sayısı 195 kaldı; migration 1/2/3 success=true. |
| SQL son kontrol | 15 uygulama tablosu (Flyway hariç), 195 soru; `codex-pdd-legacy-preserved` hesabı ve `legacy_child_flag=true`, `legacy_parent_username=preserved-parent` yerinde. |
| Fixture düzeltmesi | İlk örnek kullanıcı INSERT'i zorunlu max_win_streak alanı boş olduğu için reddedildi; fixture'a 0 verildi. Bu, uygulama migration/test başarısızlığı değildi. |

Test komutu: test DB URL/USER/PASSWORD ortam değişkenleriyle `mvn -q -Dtest=MultiplayerApplicationIntegrationTest test`. Test DB'leri geçici yerel kümeye aittir; üretim 5432 sunucusu kullanılmadı. Bu doğrulama üretim tablosu sayısını veya GitHub'da çalışan son sürümü kanıtlamaz.

### Aynı gün — uygulama ve otomasyon

| Kontrol | Sonuç |
| --- | --- |
| Mobil dar ekran | Yeni lobi testleri önce 54/125px taşma ile başarısız; durum satırı Wrap sonrası geçti. Toplam 23 Flutter testi; analiz No errors. |
| Web kaynak güvenliği | Önce beklenen 200/302 yerine 401 ile iki başarısız test; public GET web kaynakları eklendikten sonra 3/3 geçti. Korumalı API'ler 401 kalır. |
| Ayrı Java aşamaları | Unit 21 sınıf/51 test; integration 8 sınıf/13 test. Sınıflar kesişmiyor; kaynak envanterinde dışarıda kalan yok. |
| Varsayılan Maven davranışı | Son `mvn -q test` exit 0; normal testlerin tamamı tekrar geçti. |
| Selenium | `mvn -Pe2e verify`, gerçek Chrome/Java HTTP/yerel PostgreSQL: 8 test, 0 hata. XML ve ekran/log kanıtları target altında. |
| Ajan birim testleri | 7 geçti; modelin yanlış HTTP beklentisi ve yanlış sonuç yorumu testle reddedilir. |
| Gerçek LLM | Ollama v0.40.21 + qwen2.5:0.5b: 6 gerçek API senaryosu geçti; yapılandırılmış analiz 6/0. Kasıtlı HTTP 500 sunucusunda 6 assertion başarısız; CLI nonzero ve analiz 0/6. AiAgentE2ETest exit 0, iki alt koşu doğrulandı. |
| Yerel CI/deploy sözleşmesi | 7 test geçti. Yeni web 404 ise sağlık başarısız; API-only eski sürüm rollback kontrolü geçer. Tam deploy betiği çalıştırılmadı. |

Model ağırlığı yerel digest: `a8b0c51577010a279d933d14c2a8ab4b268079d44c5c8830c0a93900f1827c67`. Modelin ilk yanlış planı ve yanlış serbest yorumunun reddi/düzeltmesi `12-ai-agent-contract.md` içinde açıklanır. Gerçek LLM kanıtı sahte modele dayanmıyor.

Açık kabul: güncel fiziksel cihaz/emülatör ve iki oyunculu UI demosu; gerçek GitHub aşama hata enjeksiyonları; onaylı commit/push ve canlı deploy/rollback. Yeni çalışma için bunlar yapıldı denmez.

### Bağımsız inceleme sonrası son kabul

27 Flutter testi ve analiz No errors; 8 gerçek Selenium testi; 8 ajan Python ve 8 CI/deploy Python testi geçti. Gerçek model son koşuda beş farklı senaryoyu doğru gereksinim kimlikleriyle üretti: 5 başarılı/0 başarısız, kasıtlı HTTP500 sunucusunda 0/5 ve CLI nonzero. Önceki 6 senaryolu sonuçlar önceki kaynak sürümünün tarihsel kaydıdır. Güncel raporlar target/ai-agent-report ve ai-agent-negative-report altında. İnceleme bulguları ve iki ertelenen küçük test altyapısı maddesi 13-execution-log.md içinde. Cihaz ve gerçek GitHub/canlı kabulü açık.
