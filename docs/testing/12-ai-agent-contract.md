# Yerel LLM test ajanı sözleşmesi

9 Aralık 2026; C-06/C-07. Kod `DunyaUlkeleri/tools/ai-test-agent/`; gerçek model entegrasyonu `AiAgentE2ETest`.

## Veri akışı ve sınırlar

`requirements.txt → Ollama JSON senaryo üretimi → bağımsız doğrulayıcı → gerçek API assertion → model sonuç sınıflaması → JSON/Markdown raporu + exit code`.

Model yalnız 3–6 farklı senaryo ve izinli altı eylemi seçebilir: login_valid, login_invalid, protected_without_token, dictionary, profile, logout_revocation. Uygulama kurallarının HTTP beklentileri modele göre gevşetilemez: geçerli login/dictionary/profile 200; yanlış parola/anonim erişim/eski token 401. Model eylem anahtarlı JSON üretir; rapor ID'si eylemden türetilir. Dictionary M-06, diğer eylemler M-07 ile eşleşir. ID ve eylemler benzersizdir; komut, URL, SQL veya Python kodu çalıştırılmaz. Model bağlamı 2048, üretim en fazla 1200 token; response boyutu 64 KiB, çağrı zaman aşımı 180 sn. Model çıktısı yine ayrı Python doğrulamasından geçer.

Backend/model URL'leri yalnız http localhost veya 127.0.0.1; kullanıcı bilgisi/query/fragment/path kabul edilmez. Sistem proxy'si ve redirect takibi kapalıdır. Modelin adı/servis adresi LLM_MODEL/LLM_BASE_URL ile zorunludur. AGENT_TEST_USERNAME/PASSWORD yalnız test runner'a verilir; modele ve rapora gönderilmez. API isteği 20 sn ve 1 MiB cevap sınırına sahiptir.

Sonuç analizi serbest olgusal anlatım değildir: model gerçek passedCount/failedCount ve senaryo başına nextCheck üretir. Sayımlar doğrulanır; geçen testin nextCheck'i none olmalı. Başarısızlıkta check_auth_session/check_test_backend/check_api_response tanısal öneridir, kanıtlanmış neden değildir. Böylece küçük modelin bir 401 sonucunu 200 diye yorumlaması raporun gerçek sonucunu değiştiremez. Test başarısı her zaman gerçek assertion'lardan hesaplanır.

## Komut ve hata davranışı

`python DunyaUlkeleri/tools/ai-test-agent/agent.py --requirements DunyaUlkeleri/tools/ai-test-agent/requirements.txt --base-url http://127.0.0.1:PORT --output TEST_REPORT_DIR`

Geçerli plan, başarılı bütün assertion'lar ve doğrulanmış model analizi olmadan exit 0 yoktur. Model yokluğu, timeout, bozuk/boş plan, yasak eylem, yanlış beklenti veya çelişkili analiz başarısız rapor üretir. report.json/report.md ve üst testin process.log dosyası artifact olur. Markdown raporu model çıktısını kod bloğu içinde veri olarak gösterir; modelden gelen bir komut çalıştırılmaz.

## Gerçek koşu ve bulunan sorunlar

Windows yerel denemesi: resmî Ollama v0.40.21 Windows arşivinden CPU dosyaları range download ile 29,9 MiB indirildi; ollama.exe Authenticode imzası Valid / Ollama Inc. Runtime ve yaklaşık 398 MB model `LOCALAPPDATA/CodexDunyaTestTools` altında; proje veya APK içinde değil. Resmî paket GPU dosyaları indirilmedi.

İlk gerçek model planı dictionary/profile için 401 üretti ve bağımsız validator reddetti. JSON şeması eylem–durum eşleşmesini sabitleyecek biçimde düzeltildi. İlk serbest metin analizinde 401/200 karıştığından, bu hata önce birim testle tekrar üretildi ve yapılandırılmış analizle giderildi.

Son gerçek koşu: 6 senaryo/6 başarılı assertion; analiz 6 geçti/0 kaldı; yaklaşık 14 sn. Kasıtlı HTTP 500 backend koşusu: 6 başarısız assertion, analiz 0 geçti/6 kaldı, CLI nonzero; yaklaşık 13 sn. AiAgentE2ETest her iki sonucu aynı testte doğruladı. Kesin JSON kanıtları `DunyaUlkeleri/target/ai-agent-report` ve `ai-agent-negative-report` altında; build çıktısı oldukları için Git'e eklenmez.

Bu ajan genel amaçlı serbest keşif ajanı değildir; gereksinim temelli ve izinli API senaryolarıyla sınırlıdır. Selenium ayrı zorunlu aşamadır. Model üretimi rastlantısal hatalara açıktır; doğru davranış hatalı koşuyu durdurmaktır, sabit planla başarılıya çevirmek değil.

Kaynaklar: [Ollama API](https://github.com/ollama/ollama/blob/main/docs/api.md), [JSON çıktısı](https://github.com/ollama/ollama/blob/main/docs/capabilities/structured-outputs.mdx), [Qwen 0.5B](https://ollama.com/library/qwen2.5:0.5b), [sürüm dosyaları](https://github.com/ollama/ollama/releases/tag/v0.40.21).

Son bağımsız inceleme düzeltmesi: decoder dört temel auth/veri kontrolünü zorunlu tutar, iki ek kontrolü model seçebilir. Son gerçek koşu 5/5; kasıtlı HTTP500 koşusu 0/5 ve CLI nonzero. Python -O altında da açık kontroller çalışır. Önceki altı senaryolu kayıt tarihsel koşudur.
