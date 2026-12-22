# YDG web uygulaması ve test kabulü

21 Aralık 2026. Web istemcisi `dunya_ulkeleri_web` içinde HTML/CSS/TypeScript ile yeniden yazıldı. Flutter ürünündeki hesap, öğrenme ve oyun akışları aynı Java REST/STOMP API sözleşmeleriyle çalışır. Backend veri modeli değiştirilmedi.

## Kaynak ve mimari

- [HTML başlangıcı](../../dunya_ulkeleri_web/index.html), [router](../../dunya_ulkeleri_web/src/app/router.ts), [uygulama kayıtları](../../dunya_ulkeleri_web/src/app/main.ts).
- [HTTP/JWT istemcisi](../../dunya_ulkeleri_web/src/core/api.ts), [quiz durumu ve kurtarma](../../dunya_ulkeleri_web/src/features/quiz/store.ts).
- [Tema](../../dunya_ulkeleri_web/src/styles/tokens.css), [yerleşim](../../dunya_ulkeleri_web/src/styles/layout.css), [bileşenler](../../dunya_ulkeleri_web/src/styles/components.css).
- [Paket yapısı, kurulum ve tüm özellikler](../../dunya_ulkeleri_web/README.md).

Maven generate-resources aşaması npm ci ve TypeScript/Vite üretim derlemesini çalıştırır. `dist`, JAR içinde `static/web` olur. Docker aynı çıktıyı ayrı Node aşamasında üretir. API ve STOMP aynı origin üzerindedir. POST otomatik yinelenmez; belirsiz quiz yazmaları GET resume ile kurtarılır. Yeni JWT eski isteğin 401 yanıtıyla silinmez; çıkış sonrası geç oyun yanıtı önceki hesabı geri getiremez.

## Selenium kapsamı

25 gerçek Chrome senaryosu çalışan Spring HTTP/WS sunucusu ve ayrı localhost PostgreSQL test veritabanını kullanır. Hesaplar her senaryoda temizlenir. Posta taşıyıcısı test dublörüdür; avatar senaryosunda harici moderasyon çağrılmaz.

| Sınıf | Sayı | Doğrulanan davranış |
| --- | --- | --- |
| [GeographyWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java) | 8 | 195 ülke/arama/detay, quiz, bayrakla devam, yanlış giriş, oturum iptali, XSS metni, çift cevap ve kayıp POST yanıtının GET ile kurtarılması |
| [AccountWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AccountWebE2ETest.java) | 5 | Kayıt/doğrulama/reset/eski parola reddi, yanlış kod, aynı kullanıcı, isim/yeni JWT/tekrar giriş ve kesin SİL onayı |
| [StudyWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/StudyWebE2ETest.java) | 4 | Kalıcı hata silme/diğer hesabı koruma, sıralama filtresi/boş durum, GET tekrar/boş arama, gerçek 390px viewport |
| [ExplorerWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/ExplorerWebE2ETest.java) | 5 | Gerçek 360px harita/detay/profil, pratik/bot kıta/skor/durdurma, ayar/görünürlük onayı/avatar, günlük/sonsuz, fotoğraf yükleme/görüntüleme/silme |
| [MultiplayerWebE2ETest](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/MultiplayerWebE2ETest.java) | 3 | İki ayrı tarayıcıda düello cevap/yenileme/sonuç, fetih host/participant hazır/start/skor/pause/resume ve harita örneğinin korunması; bot düello |

[Ortak fixture](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/WebBrowserTestSupport.java) yalnız localhost `codex_*` DB kabul eder. 360/390px boyutları CDP viewport emülasyonu ve gerçek innerWidth assertion'ıyla doğrulanır. Selenium tıklamaları normal WebDriver tıklamasıdır; iş akışı API çağrısıyla atlanmaz.

## Son yerel sonuçlar

| Kontrol | Sonuç |
| --- | --- |
| TypeScript strict ve Vite üretim derlemesi | Geçti; worktree ve ana çalışma alanında doğrulandı |
| Node web birim | 19 geçti: 8 HTTP/oturum, 10 sonuç/yerel fetih/katalog, 1 çıkış sonrası geç yanıt |
| Selenium web | 25 geçti, 0 hata/skip |
| Java birim | 55 geçti |
| Java entegrasyon | 23 geçti; public index ve derlenmiş JS/CSS, korumalı API 401 dahil |
| Gerçek yerel LLM | 1 JUnit geçti; qwen2.5:0.5b ile 5 gerçek API kontrolü başarılı, kasıtlı hatalı backend reddedildi |
| CI/health sözleşmesi | 12 geçti |
| AI doğrulayıcı birim | 8 geçti |
| Üretim JAR | Geçti; statik içerik dist ile dosya ve byte düzeyinde aynı |
| Yerel üretim smoke | /web/index.html + 2 derlenmiş varlık 200; 3 korumalı API 401 |

Komutlar web klasöründe `npm run build`; backend klasöründe `npm test`, `mvn -Punit test`, `mvn -Pintegration test`, `mvn -Pe2e verify` ve gerçek model için `mvn -Pe2e -Dit.test=AiAgentE2ETest verify` şeklindedir. Node 24, Java 21, Maven, Chrome ve ayrı PostgreSQL gerekir. CODEX_TEST_DB_URL/USER/PASSWORD test DB'sini; LLM_BASE_URL ve LLM_MODEL yerel modeli belirtir.

Raporlar `DunyaUlkeleri/target/unit-reports`, `integration-reports`, `failsafe-reports`, `e2e-artifacts`, `ai-agent-report` ve `ai-agent-negative-report` altındadır. Bu koşunun sonuçları yerel doğrulamadır; GitHub koşusu veya canlı dağıtım olarak sunulmaz.

## Manuel ve ortam kontrolleri

Gerçek Google OAuth hesabıyla giriş kullanıcı kararıyla bekletilmiştir. VITE_GOOGLE_CLIENT_ID/public Web client ID, backend audience allowlist ve origin yapılandırması gerekir. Gerçek alıcıya SMTP teslimi bu tarayıcı fixture'ının kapsamı dışındadır. Docker derleme tanımı güncellendi; yerel Docker Engine kapalı olduğundan image build çalıştırılmadı. Bu değişiklikler push/deploy edilmedi. PDD girdisinin ayrı bir AI oturumunda bağımsız yeniden üretimi henüz yapılmadı.

Flutter test kaynakları önceki kullanıcı talebiyle kaldırılmıştır. Güncel web testleri yalnız DunyaUlkeleri/src/test/java içindeki JUnit/Selenium kaynaklarıdır; eski Node testleri ders kapsamına uyum için kaldırılmıştır; mobil uygulama kaynakları bu TypeScript aktarımında değiştirilmedi.

PDD ayrı geliştirme kapsamıdır: yalnız Flutter ve Java backend için 17 prompt bulunur. Web/test/CI geliştirme adımları PDD dizisine dahil değildir. Güncel komutlar [test rehberindedir](README.md).
