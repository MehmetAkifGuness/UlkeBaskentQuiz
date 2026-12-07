# İki cihazlı çevrim içi oyun demo senaryosu

Durum: **uygulama bekliyor**. 6 Aralık 2026 itibarıyla bir Android telefon bağlı; ikinci cihaz olarak bilgisayardaki Android emülatörü kullanılacak. Bu belge çalıştırılmış test kanıtı değildir.

## Hazırlık

- Telefon ve emülatörde aynı uygulama sürümü, aynı erişilebilir backend adresi ve internet bağlantısı olmalı. Yeni özellikler için backend dağıtımı tamamlanmış olmalı.
- E-postası doğrulanmış iki **ayrı normal hesap** kullan: A (telefon), B (emülatör). Misafir hesap kullanılmaz. Parolaları ve JWT'leri ekran kaydına alma.
- Her iki cihazda `Profil → Çevrim İçi Maçlarım` listesinin başlangıç durumunu kaydet. Oyun tamamlanırsa yeni kaydı ayırt etmek kolaylaşır.
- Demo boyunca oda kodu, oturum durumu, skor ve rol ekranlarının ekran görüntülerini al. Her adımın sonucunu aşağıdaki kabul tablosuna işle.

## Fetih: oda rolleri ve eşzamanlı oyun

| Adım | İşlem | Beklenen sonuç |
| --- | --- | --- |
| 1 | A, çevrim içi Fetih odası oluşturur ve oda kodunu B'ye verir. | A lobide **oda sahibi** görünür; oda kodu oluşturulur. |
| 2 | B, kodla aynı odaya katılır. | B **katılımcı** görünür; iki cihaz da aynı oyuncu listesini görür. B'de başlatma yetkisi bulunmaz. |
| 3 | A ve B hazır durumuna geçer. A oyunu başlatır. | İki cihazda aynı oyun/tur açılır. Hazır olmayan oyuncu varken başlatma kabul edilmez. |
| 4 | A ve B kendi cihazlarında cevap verir; ülke sahipliği ve skorları karşılaştırır. | İki cihaz aynı tur sonucunu, ülke renklerini/sahiplerini ve skorları görür. Bir oyuncu diğerinin kimliğiyle cevap veremez. |
| 5 | A oyunu duraklatır. B lobiyi açar; sonra A oyuna devam eder. | B'de devam ettirme yetkisi yoktur; B'nin lobiye dönmesi ortak oyunu duraklatmaz. A devam ettirince iki cihazda oyun sürer. |
| 6 | Her iki cihazda uygulamayı kapatıp tekrar aç; `Çevrim İçi Maçlarım` içindeki aktif maçtan **Devam Et** seç. | Aynı oturum ve skorlar geri gelir; oyuncular kendi hesaplarına bağlı kalır. |
| 7 | Oyunu normal bitişe kadar oyna. Her iki hesapta geçmişi aç. | Biten maç iki hesapta kendi skoruyla görünür; aktif maça özel **Devam Et** seçeneği artık görünmez. |

## Düello: ikinci oyun akışı

| Adım | İşlem | Beklenen sonuç |
| --- | --- | --- |
| 8 | A Düello odası oluşturur, B kodla katılır. | İkinci oyuncu katılınca maç otomatik başlar; ayrıca bir başlatma düğmesi gerekmez. |
| 9 | Her iki oyuncu turları tamamlar ve sonuç ekranına geçer. | Tur/cevap/skor iki cihazda tutarlıdır. Biten maç iki hesabın `Çevrim İçi Maçlarım` listesinde görünür. |
| 10 | A çıkış yapar; aynı telefonda korumalı sayfaya dönmeyi dener. | Yeniden giriş istenir. B'nin oturumu etkilenmez. Sunucuda eski JWT'nin reddi ayrıca otomatik entegrasyon testiyle doğrulanır. |

## Sonuç kaydı

Her adımı **geçti / kaldı / uygulanamadı** olarak kaydet. Kalan adım için cihaz, kullanıcı rolü, oda kodunun gizlenmiş biçimi, saat, beklenen/gerçek sonuç ve ilgili ekran görüntüsü veya logu ekle. İki cihazda uygulama çalışıp Fetih ve Düello tamamlanmadan “uçtan uca demo geçti” denmez.

Backend yeniden başlatma sonrası kalıcılık ayrıca kontrollü yerel/test ortamında denenebilir: aktif maçı başlat, backend'i yeniden başlat, iki cihazdan tekrar bağlan ve tur/skor/oda durumunun korunduğunu doğrula. Canlı sunucu yeniden başlatması bu senaryonun zorunlu adımı değildir.
