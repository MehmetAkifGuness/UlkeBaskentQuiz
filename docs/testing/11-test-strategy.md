# Test stratejisi ve CI kapıları

Güncel YDG web kapsamı ve test kanıtı [web kabul belgesinde](21-ydg-web-acceptance.md) tutulur. Aşağıdaki tarihli sayılar önceki geliştirme kaydıdır.

9 Aralık 2026. Yerel testler çalıştırıldı; bu yeni workflow henüz GitHub'a gönderilmedi.

| Aşama | Komut | Yerel sonuç / kapsam |
| --- | --- | --- |
| Unit | `cd DunyaUlkeleri; mvn -Punit test` | 21 sınıf, 51 test; Spring context dışındaki testler |
| Integration | `mvn -Pintegration test` | 8 sınıf, 13 test; Spring/MockMvc/H2 |
| PostgreSQL | CODEX_TEST_DB_URL/USER/PASSWORD ile `mvn -Dtest=MultiplayerApplicationIntegrationTest test` | Boş/eski/tekrar kurulum 3'er test; 15 tablo/195 soru |
| Selenium | `mvn -Pe2e verify` | 8 test; gerçek Chrome + Java HTTP + izole PostgreSQL |
| AI doğrulayıcı | `python -m unittest discover -s DunyaUlkeleri/src/test/python/ai -p 'test_*.py'` | Model ve runner sınırlarının birim testleri; gerçek LLM koşusunun yerine geçmez |
| Gerçek LLM | `mvn -Pe2e -Dit.test=AiAgentE2ETest verify` | Gerçek model + API; ardından kasıtlı HTTP 500 sunucusu; 1 JUnit testi iki alt koşuyu denetler |
| CI/deploy sözleşmesi | `python -m unittest discover -s DunyaUlkeleri/src/test/python/ci -p 'test_*.py'` | YAML needs/artifact kapıları ve yalnız izole health_ok fonksiyonu; gerçek GitHub veya deploy çalıştırmaz |

Varsayılan `mvn test` bütün normal Java testlerini çalıştırmayı sürdürür. Unit/integration JUnit etiketleri birbirini dışlar; 21+8=29 sınıf, 51+13=64 test. Eski 61 test ve yeni üç web kaynak güvenliği testi bu birleşimdedir; kaynak envanterinde dışarıda kalan sınıf yok. E2E kaynak ve çıktıları ayrı (`../DunyaUlkeleri/src/test/java`, `target/test-classes`); Selenium normal derlemeye/üretim paketine katılmaz.

## Yerel web/E2E çalıştırma

Önce izole PostgreSQL test DB'si oluşturulur; adı `codex_` ile başlamalı, URL localhost açık port içermeli. E2E testleri canlı URL kabul etmez. Ortam: CODEX_TEST_DB_URL, CODEX_TEST_DB_USER, CODEX_TEST_DB_PASSWORD. Spring test gerçek HTTP sunucusunu RANDOM_PORT üzerinde başlatır; fixture hesapları yalnız test kodundan eklenir. ChromeDriver Selenium Manager aracılığıyla hazırlanır. CHROME_BINARY isteğe bağlıdır.

Selenium kontrolleri (hızlı çift cevapta tek POST da denetlenir): 195 ülkeyi gerçek API'den alma; Almanya araması ve Berlin detayı; oyun başlatma/şık cevabı; profil ve logout; yanlış parola; sunucudan token iptali; HTML içeren kullanıcı adının DOM'a metin olarak yazılması. Screenshot ve tarayıcı logları `target/e2e-artifacts`, JUnit XML `target/failsafe-reports` altında. Backend logu CI komutunda dosyaya yönlendirilir. Fixture kayıtları yalnız izole test DB'sindedir; üretimde test endpoint'i yoktur.

## CI sırası

`unit → integration → e2e → ai_agent → deploy`; Web JavaScript birim testleri Unit aşamasında zorunludur. Deploy bütün beş işe needs ile bağlıdır ve yalnız main push/production ortamında çalışır. Testlerde continue-on-error veya model yokken başarılı fallback yoktur. Her iş aynı SHA'nın kendi checkout/servislerini kullanır. Unit/entegrasyon/JUnit, Selenium görselleri, model raporları ve loglar always artifact adımıyla 14 gün saklanır.

LLM CI paketi Ollama v0.40.21 ve resmi Linux amd64 arşiv SHA256'sı ile sabittir; yerel küçük model qwen2.5:0.5b. İndirilen model ve runtime APK'ye/Git'e eklenmez. Model kurulumu veya çıktısı başarısızsa zincir durur. Model etiketinin gelecekte aynı ağırlıklara işaret ettiği varsayılmaz; gerçek koşu/model kimliği kanıtla saklanır.

Yerel workflow testleri bağımlılıkları ve hata/skip durumlarında gereken kapıların grafikte bulunduğunu denetler. Gerçek GitHub üzerinde her aşamaya kasıtlı hata ekleyip deploy'un başlamadığını kanıtlamak, ayrı push yetkisi sonrasındaki kabul maddesidir; burada yapıldı denmez.

Kaynaklar: [Selenium kurulum](https://www.selenium.dev/documentation/webdriver/getting_started/), [Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/), [Maven Failsafe test seçimi](https://maven.apache.org/surefire/maven-failsafe-plugin/examples/inclusion-exclusion.html), [GitHub needs](https://docs.github.com/en/actions/reference/workflows-and-actions/workflow-syntax#jobsjob_idneeds).

Son inceleme sonrası: ajan 8 Python testi, CI/deploy 8 Python testi. Gerçek LLM son koşusunda 5 gerçek senaryo geçti ve aynı 5 kontrol kasıtlı hatada başarısız oldu. Pipeline model digest kontrolü de sabitlenmiştir.
