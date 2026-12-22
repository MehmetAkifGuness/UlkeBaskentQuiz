# Test stratejisi ve CI kapıları

Aktif kapsam, kullanıcının paylaştığı ders örnekleriyle sınırlıdır: JUnit 5 assertion ve yaşam döngüsü, parametreli testler, Mockito servis birim testleri, H2/JDBC veri erişimi entegrasyonu ve Selenium tarayıcı etkileşimleri. Projenin mevcut Spring Boot test altyapısı gerçek uygulamayı başlatır. Yeni bir test bağımlılığı eklenmez.

| Tür | Sorumluluk | Çalıştırma |
| --- | --- | --- |
| Birim | İş kuralı, normal/hatalı girdi, sınır, Mockito etkileşimi | `mvn -Punit test` |
| Entegrasyon | Servis/repository, kalıcı veri, HTTP ve yetki sınırı | `mvn -Pintegration test` |
| Web | Gerçek Chrome, form, seçim, tıklama, dinamik içerik, dosya yükleme, hesap ve oyun akışları | `mvn -Pe2e verify` |
| YDG model entegrasyonu | Sağlıklı API kabulü ve kasıtlı hatalı API'nin reddi | `mvn -Pe2e -Dit.test=AiAgentE2ETest verify` |

Tüm test kaynakları backend `src/test/java` altındadır. Fixture ve ayarlar `src/test/resources` içindedir. `@BeforeEach` hazırlığı, `@AfterEach` temizliği, Arrange/Act/Assert ve açık beklemeler kullanılır. Testler eksik model veya başarısız istek nedeniyle sessizce atlanmaz.

Normal Java testleri H2 kullanır; üretim PostgreSQL'ine özgü migration ve tarayıcı kabulü izole localhost `codex_` veritabanında çalışır. Bu veritabanı seçimi yeni bir test framework'ü değildir. Gerçek kullanıcı/üretim verisi kullanılmaz.

Node web ve Python unittest testleri kaldırıldı. Web'in kullanıcı akışları JUnit/Selenium'da sınanır; model aracı mevcut JUnit entegrasyonu üzerinden korunur. Node web derlemesi ve Python model/belge araçları çalışma sorumluluklarını sürdürür. ZIP örneklerinde olmayan test runner'ları çalıştırılmaz.

GitHub Actions bağımlılık zinciri `unit → integration → e2e → ai_agent → release_gate → deploy` şeklindedir. Deploy yalnız başarılı main push ve production ortamında çalışır. Her aşama aynı commit'i kullanır; raporlar hata durumunda da artifact olarak saklanır. `continue-on-error`, beklenti gevşetme veya otomatik başarılı fallback yoktur.

Gerçek CI hatası ve dağıtımın engellenme kanıtı [sabit teslim kaydındadır](delivery-2026-12-21.json). Bu, workflow metnini yerelde incelemenin gerçek dağıtım testi yerine sunulmasını önler. Güncel komut/ortam ayrıntıları [test rehberindedir](README.md).
