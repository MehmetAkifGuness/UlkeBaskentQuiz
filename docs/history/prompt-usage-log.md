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
