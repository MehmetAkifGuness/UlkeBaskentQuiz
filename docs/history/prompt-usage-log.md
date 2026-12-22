# Gerçek prompt kullanım günlüğü

Bu kayıt gerçek istekleri ve uygulama etkilerini tutar. PDD 00–16 dizisi mevcut üründen çıkarılmış yeniden üretim tarifidir; geçmişte birebir bu komutların kullanıldığı iddia edilmez. Önceki sohbetlerin zaman damgalı tam dökümü elde bulunmadığından geçmiş kayıtlar uydurulmaz. Eski yürütme/kabul belgeleri kendi tarihleriyle korunur.

## 21 Aralık 2026 — Teslim açıklarını sırayla kapatma

Gerçek kullanıcı isteği: “TAMAM SIRASI İLE DÜZELTİLMESİ GEREKEN YERLERİ DÜZELTELİM”.

Öncelik: kimlik kodu yaşam döngüsü → PDD izlenebilirliği → güncel CI/dağıtım → son mobil kabul. Mevcut sınırlar: admin/moderatör yok; HOST/PARTICIPANT; Flutter testi yok; testler backend/src/test içinde; web/test üretim promptları PDD dışında; Google pozitif giriş beklemede.

Uygulama: iki reset alanı ve V4 migration; doğrulama/reset süre ve sayaçlarının ayrılması; oluşturulma zamanı olmayan kodun reddi; AuthService çağrılarının amaca göre ayrılması. HTTP/JSON sözleşmeleri korunur. Eski reset kodları yeni bağımsız zaman taşımıyorsa tekrar istenir.

Regresyon kanıtı: UserCodeLifecycleTest ilk iki testinde eski kodla iki başarısızlık gözlendi (birinde zaman null oldu, diğerinde yenilendi). Düzeltme ve ilgili sayaç beklentilerinin güncellenmesi sonrası tam normal Java koşusu 89 test, 0 hata/başarısızlık/skip ile geçti. İleri doğrulamalar ve yayın revizyonu teslim kaydına yazılacaktır.

Belge etkisi: 17 PDD modülü M-01..M-09 ile bağlandı; ayrı teslim matrisinde C-01..C-08 dahil 17 gereksinim kaynak ve kabul kontrollerine bağlandı. Bu matris yeni geliştirme promptu değildir. Yeni çalışmalarda gerçek istek, değişen kaynaklar, doğrulama ve commit/CI kanıtı bu günlüğe eklenir.

### Uygulama teslimi tamamlandı

Uygulama revizyonu f15707aff37958fcb53766b18e5482d993d8441e; [gerçek CI ve dağıtım](https://github.com/MehmetAkifGuness/UlkeBaskentQuiz/actions/runs/50846709471) altı aşamada başarılı. Canlı sunucu Git revizyonu aynı; V4 başarılı, iki reset alanı ve 15 tablo doğrulandı. TLS doğrulamasıyla web/index, derlenmiş JS/CSS/ikon 200; anonim session API 401. Android debug APK derlendi, 360dp emülatörde temel akışlar ve sunucu güncellemesi sonrası oturum/ilerleme sınandı; sonunda çıkış yapıldı. [Sabit teslim kaydı](../testing/delivery-2026-12-21.json) kapsam ve ertelenen kontrolleri açıklar. Bu kapanış kaydı uygulama kaynaklarını değiştirmez.

### Başarısız testin dağıtımı engellediğine dair güncel kanıt

Yalnız belge içeren 2b0a5e8 revizyonunun [CI koşusunda](https://github.com/MehmetAkifGuness/UlkeBaskentQuiz/actions/runs/50852158384) unit ve integration geçti; e2e başarısız olduğunda ai_agent, release_gate ve deploy atlandı. SSH kontrolünde canlı revizyon f15707a olarak kaldı. Failsafe XML, GeographyWebE2ETest içindeki answer-feedback beklemesinde DOM yenilenirken StaleElementReferenceException oluştuğunu gösterdi.

Ortak WebDriverWait bu geçici durumda koşulu yeniden değerlendirerek elemanı tekrar bulacak şekilde düzeltildi; 20 saniyelik sınır ve doğrulamalar korundu, test tekrarı veya test atlama eklenmedi. Düzeltme sonrası yerel Selenium koşusu: 25 test, 0 başarısızlık/hata/skip. Bu ek çalışma uygulama kaynaklarını değiştirmez; yeni yayın sonucu GitHub Actions koşusunda ve canlı revizyon kontrolünde ayrıca doğrulanır.

## 21 Aralık 2026 — Testleri ders ZIP konularıyla sınırlama

Gerçek kullanıcı isteği: “yazdığımız testler sana attığım zip dosayalrındaki konular üzerinde olsun başka bir şey kullanma”.

Altı Java ZIP'inin gerçek kaynak/bağımlılıkları yeniden incelendi. JUnit 5, Mockito, H2/JDBC, AssertJ, parametreli test ve Selenium örnekleri esas alındı. Node test runner ve Python unittest kaynakları, kullanılmayan test kısayolu package.json ve ci-contract.json proje dışındaki geri dönüş yedeğine taşındı. CI'daki bu test komutları kaldırıldı; unit/integration/e2e/ai_agent/release_gate/deploy bağımlılık zinciri korundu.

Legal hesap silmenin üç senaryosu ve geç gelen quiz yanıtı regresyonu Java/Selenium'a taşındı. Diğer ana web senaryoları mevcut Selenium sınıflarında kaldı; çıkarılan her yardımcı testin birebir yeniden yazıldığı iddia edilmez. Ayrı YDG şartı olan LLM aracı mevcut JUnit entegrasyonundan çağrılmaya devam eder. Ürün kodu ve PDD geliştirme dizisi değiştirilmedi. Bu isteğin test/CI ayrıntıları PDD üretim promptlarına eklenmedi.

Son doğrulama: 89 Java + 29 Selenium başarılı, 0 hata/başarısızlık/skip. Mevcut gerçek LLM testi derlendi, model yeniden koşturulmadı. Belge/PDD bağlantıları ve whitespace kontrolü geçti. Commit/push/deploy yapılmadı.

## 21–22 Aralık 2026 — Kalan kabul işlerini tamamlama

Gerçek kullanıcı isteği: “kalan işleri de yapalım”. Bağımsız ajan için ayrıca “Evet, bağımsız Local Codex ajanını başlat” yanıtı verildi. Yeni test altyapısı eklenmedi; Flutter test kaynağı oluşturulmadı. Mevcut JUnit/Selenium düzeni korundu.

Bağımsız PDD denemesi temiz klasörde, yalnız PDD girdileri ve kendi kaynak çıktılarıyla yürütüldü. Eksik/kesik sabitler, oturum başlangıcı, dar ekran yerleşimi, hata konuları ve alan anlamları dört sürümlü girdi düzeltmesiyle netleştirildi. 17 adım, 23 ekran, Java/Android derlemeleri ve izole 15 tablo/195 soru/API kontrolleri kayıtlıdır. Bazı çıktıların geç entegrasyonu ve doğrulanmamış alanlar açıkça korunur; tek geçişte eksiksiz eşitlik iddiası yapılmaz. Ayrıntı: docs/testing/pdd-reproduction-2026-12-22.md.

Asıl mobil uygulamanın kabulünde başlangıç oturumunun her Provider bildiriminde yeniden okunması/formun sıfırlanması, dar anasayfa kart metinleri, kısa soru alanında bayrak altı metninin görünmemesi ve tablette bayrak kırpılması düzeltildi. Hata defteri GET isteğine 15 saniyelik sınır eklendi. Bunlar UI/oturum sunumu ve hata yönetimi kapsamındadır; merkezi backend sözleşmeleri değiştirilmedi. Son cihaz/CI/canlı sonuçları doğrulanmadan başarılı sayılmaz. Google pozitif giriş önceki kullanıcı kararıyla beklemededir.

Son mobil kabul: 23 ekran kaynağı 360×800 ve 800×1280 dp ölçülerinde incelendi. Düello/fetih/sonuç/maç geçmişi/doğrulama görsellerinin bir bölümü geçici bellek fixture durumudur; gerçek iki istemcili maç veya e-posta kabulü sayılmaz. Yanlış parola reddi ve formun korunması, geçerli parola ile giriş, kayıtlı oturumdan çıkış, uygulama yeniden başlatılınca oturum geri yükleme ve son profil çıkışı gerçek uygulamada doğrulandı. Hata Defteri canlıdan 23 kayıt yükledi. Son bağlı runtime kontrolü hata bildirmedi. Kaynak: docs/testing/mobile-acceptance-2026-12-22.json.
