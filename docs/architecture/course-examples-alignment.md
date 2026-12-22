# Ders örnekleriyle yapı eşleştirmesi

Kullanıcının paylaştığı 10 ZIP'in kaynak dosya yolları, Java testleri, Maven tanımları ve Flutter katmanları incelendi. Örnekler çalıştırılmadı; derleme çıktıları/bağımlılıklar projeye kopyalanmadı.

| Ders arşivi | İncelenen yapı | Projedeki karşılığı |
| --- | --- | --- |
| UnitAndIntegrationTest.zip | JUnit birim ve StudentServiceIT aynı src/test/java altında; Surefire/Failsafe ayrımı | Bütün Java testleri src/test/java; normal testler ve e2e ayrı Maven aşamaları |
| untitled.zip | JUnit sınır/hata testleri, CsvSource/MethodSource; özel test/java kökü | Mevcut JUnit testleri korunur; ortak standart kök src/test/java seçilir |
| untitled1.zip | Service/repository ayrımı, Mockito birim testleri, H2/JDBC entegrasyon testleri | Backend service/repository katmanları, birim/entegrasyon testleri |
| untitled2(1).zip | TheInternetTest: JUnit/Selenium, BeforeEach/AfterEach; src/test/java | Web Selenium sınıfları backend src/test/java içindeki e2e paketinde |
| untitled2.zip | TheInternetTest ve TodoTest; tarayıcı etkileşimi Java test projesinde | Aynı backend test ağacından gerçek web sayfasını test etme |
| untitled3.zip | Domain/service/repository/JDBC; test ağacında unit/integration/support paketleri | Mevcut entity/service/repository ayrımı; test türleri JUnit etiketi ve Maven profilleriyle ayrılır |
| flutter_http_sample.zip | lib/models, screens, services, widgets; HTTP erişimi | Mobilin aynı sorumluluklara ayrılmış mevcut katmanları korunur |
| flutter_hello_world(1).zip | lib/sample1–sample6 widget örnekleri | Mobilin ekran/widget sunum katmanı |
| flutter_hello_world.zip | lib/main.dart ve stful.dart; durumlu widget örneği | Mobil başlangıcı ve ekran durum yönetimi |
| flutter_netive_service.zip | Dart MethodChannel ve Android MainActivity bağlantısı | Mevcut Flutter/platform yapısı korunur; örnek native özelliği ürüne eklenmez |

Java örneklerinin çoğu standart src/test/java kullanır. untitled.zip, Maven testSourceDirectory ile test/java yolunu seçen istisnadır. Flutter HTTP ve native örneklerinde widget_test.dart şablonları da bulunur; kullanıcının açık tercihi doğrultusunda projeye Flutter testi eklenmez.

## Uygulanan yerleşim

```text
DunyaUlkeleri/
  src/main/java/com/gunes/DunyaUlkeleri/
    controller/, dto/, entity/, mapper/, repository/, security/, service/
  src/test/
    java/com/gunes/DunyaUlkeleri/
      entity/, repository/, security/, service/, ...  # Backend JUnit
      e2e/                                         # Web Selenium ve LLM JUnit
    resources/                                     # Test ayarları ve SQL fixture verileri
```

Selenium kaynakları eski src/e2e kökünden src/test/java içine taşındı. Maven'in ayrı test kaynak/çıktı dizini tanımları kaldırıldı. Selenium bağımlılığı test kapsamındadır; normal Java çalıştırmaları e2e paketini çalıştırmaz. e2e profili web senaryolarını Failsafe ile seçer. Bütün Java testleri target/test-classes altında derlenir; raporlar unit-reports, integration-reports ve failsafe-reports olarak ayrılır.

Aktif testler yalnız Java/JUnit kaynaklarıdır. Node test runner ve Python unittest paketleri ders kapsamı dışında olduğu için çıkarıldı; backend test kısayollarından oluşan gereksiz package.json ve kullanılmayan ci-contract.json da kaldırıldı. Flutter ve TypeScript web paketlerinde test kaynağı bulunmaz. API'ler, kalıcı veri biçimi ve mobil/web iş akışları bu düzenlemede değiştirilmedi.

PDD yalnız Flutter ve Java backend geliştirme anlatımıdır. Web/test/CI üretim promptları PDD'ye eklenmedi. Bu belge ders yapısının eşleştirmesidir; yeni bir geliştirme promptu değildir.

Güncel çalıştırma komutları [test rehberinde](../testing/README.md), dosyaların görevleri [dosya rehberinde](../project-file-guide.md) bulunur.

## Ders konularıyla güncel sınır

- UnitAndIntegrationTest: JUnit assertion, normal/hatalı girdi, servis ile repository durumunun birlikte sınanması.
- untitled: sınır değerler, assertThrows, CsvSource/MethodSource parametreleri; Apache POI örneği bulunur, projeye ihtiyaç olmadığı için eklenmez.
- untitled1 ve untitled3: Mockito mock/verify, servis iş kuralları, H2/JDBC kalıcı veri ve SQL fixture'ları; untitled3 içinde AssertJ de vardır.
- untitled2 ve untitled2(1): ChromeDriver, By/WebElement, BeforeEach/AfterEach, WebDriverWait, Select, dosya yükleme ve JavaScript etkileşimleri.

Mevcut Spring Boot uygulama başlatma altyapısı korunur. Canlı sistem PostgreSQL kullandığından veritabanına özgü kontroller ayrı localhost test veritabanında yürütülür. Yeni bir test framework'ü eklenmez.

Deploy/legal hesap silmenin başarılı, yanlış parola ve eksik onay senaryoları gerçek sayfa/Chrome/test API'siyle LegalDeletionWebE2ETest içine taşındı. Geç gelen quiz yanıtının çıkıştan sonra başka hesabı etkilememesi GeographyWebE2ETest içine taşındı. Çıkarılan tüm Node/Python yardımcı kontrollerinin aynı sayıda yeniden yazıldığı iddia edilmez; ana web kabul akışları mevcut Selenium sınıflarında kalır.

YDG'nin ayrıca istediği yerel yapay zekâ ajanı mevcut JUnit entegrasyonuyla korunur; ders ZIP'lerinde ajan örneği bulunduğu iddia edilmez. Python burada ürün aracının dili olarak kalır, unittest çalıştırıcısı kullanılmaz. PDD/web belge bütünlük betikleri test framework'ü değildir.

Önceki sayı ve yayın sonuçları tarihli kabul/teslim kayıtlarında saklanır. Bu uyarlamanın yerel doğrulaması test rehberine kaydedilir; yeni push/deploy yapılmış kabul edilmez.
