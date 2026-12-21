> Tarihsel kayıt: güncel test yerleşimi [test rehberinde](../testing/README.md), yalnız Flutter/backend geliştirme dizisi [PDD içinde](../pdd/README.md) tutulur. Eski aşama sayıları ve sonuçlar kayıt tarihine aittir.

# Uygulama yol haritası ve iş bölümü

Durum: 6 Aralık kalıcılık planı; 9 Aralık'ta tarihsel kapsamı netleştirildi. Güncel, kullanıcı tarafından onaylanan iki ödev planı [buradadır](../superpowers/plans/2026-12-09-dual-assignment-compliance.md). Proje tek kişiliktir; aşağıdaki iş bölümü öğrenci ile AI geliştirme yardımcısı arasındadır. [Veri modeli](../architecture/01-data-model.md) teknik kapsamın kaynağıdır. Tamamlandı işareti yalnızca kanıtlanan işler için kullanılır.

## Ölçülebilir hedefler

| Kimlik | Gereksinim | Kabul ölçütü |
| --- | --- | --- |
| DB-01 | En az 15 anlamlı tablo | Düello/fetih ve sıralı soru şıklarıyla 15 uygulama tablosu; her yeni tablo bir iş akışında okunur veya yazılır. |
| AUTH-01 | Çoklu rol ve işlem yetkisi | Kullanıcının onayladığı oda kapsamındaki HOST/PARTICIPANT rolleri; merkezi izin sözlüğü, REST/WebSocket kontrolü ve farklı menüler. Global yönetici/moderatör yok. |
| DATA-01 | Merkezi kalıcı veri | Düello ve fetih oturumları/sonuçları yeniden başlatma sonrasında erişilebilir; sahiplik ve skor tek işlemde tutarlı kalır. |
| UI-01 | Kullanıcı deneyimi | 23 mevcut ekran; profil üzerinden çevrim içi maç geçmişi ve devam akışı, lobi rol bilgisi ve rol bazlı işlemler. |
| PDD-01 | İzlenebilir geliştirme | Her faz için gereksinim → prompt → kod → test bağlantısı belgeye işlenir. |

6 Aralık tarihsel durum kaydı: o tarihte 6 canlı tablo ve bekleyen kalıcılık dağıtımı bildirildi. Bu ifade 9 Aralık canlı sunucu sorgusu değildir. Yerel kod modeli 15 uygulama tablosudur. Eski `users` ek sütunlarını koruma gereği, sentetik eski şema kabul testiyle ayrıca doğrulanır.

Yerel ilerleme (6 Aralık 2026): 9 oyun tablosu eklendi; toplam 15 uygulama tablosu PostgreSQL ve H2 entegrasyonlarında doğrulandı. Kullanıcı HOST/PARTICIPANT oda rollerini onayladı; sunucu yetkileri ve Flutter rol menüleri eklendi. Oyun geçmişi ve devam akışı hazır. Global yönetici/moderatör ve misafir girişi yok. O tarihteki üretim durumu bugünkü dağıtım kanıtı yerine geçmez.

## Fazlar ve çıkış kapıları

Aşağıdaki 6→11→15 sayıları geçmişteki uygulama sırasını anlatır. Güncel iki ödev çalışması yeniden altı tabloya dönmez; 15 tabloluk mevcut modeli korur.

| Sıra | İş paketi | Benim işim | Senin işin | Bitti sayılması için |
| --- | --- | --- | --- | --- |
| 0 | PDD başlangıcı | Veri modeli, gereksinim kimlikleri, prompt ve test izini yazmak. | Maç saklama süresini ve ek veri ihtiyacını kararlaştırmak. | Belgeler kodun mevcut durumunu ve hedefini ayırıyor; açık kararlar işaretli. |
| 1 | Sürüm kontrollü şema | Flyway başlangıcı ve soru seed geçişi; eski sütunları korumak. | Mevcut hesapla giriş akışını doğrulamak. | Boş ve eski PostgreSQL şemasında açılış ve tekrar çalıştırma doğrulanır; uygulama tablo sayısı 6. |
| 2 | Erişim kontrolleri | JWT aktif oturum, HOST/PARTICIPANT işlem izinleri, REST/WebSocket üyelik ve doğrulanmış hesap kontrollerini uygulamak. | Kendi hesabıyla oyun erişimini denemek. | Başkasının odasına işlem yapılamaz; kaldırılmış misafir girişi açılmaz. |
| 3 | Düello kalıcılığı | `duel_sessions`, `duel_players`, `duel_rounds`, `duel_round_options`, `duel_answers` için repository ve geçişi yapmak; mevcut API'yi korumak. | İki oyunculu düello ve yeniden bağlanma akışını denemek. | Sunucu yeniden başlatılınca maç/sonuç geri gelir; eşzamanlı cevap testi geçer; tablo sayısı 11. |
| 4 | Fetih kalıcılığı | `conquest_sessions`, `conquest_players`, `conquest_rounds`, `conquest_country_claims` için repository ve geçişi yapmak. | İki cihazda fetih/harita akışını denemek. | Yeniden başlatmada sahiplik/renk/skor tutarlı kalır; tablo sayısı 15. |
| 5 | Flutter oyun geçmişi ve devam akışı | Kalıcı maç verilerini mevcut oyun akışlarına bağlamak; yükleme/hata/boş durumlarını uygulamak. | Görsel akışı ve gerçek cihaz davranışını onaylamak. | Geçmiş ve yeniden bağlanma akışları doğrulanır. |
| 6 | Son doğrulama ve teslim | Testleri, veri modeli–kod izini, yedek/geri dönüş kontrolünü ve PDD belgelerini güncellemek. | Gerçek cihaz demosu; ders için proje adı/açıklaması/GitHub bağlantısını Excel'e girmek. | CI yeşil, PostgreSQL geçişi ve Android temel akışları kanıtlı, belgeler güncel. |

## Çalışma düzeni

1. Her fazda önce ilgili gereksinim ve prompt güncellenir; sonra kod, odaklı test ve belge birlikte değişir.
2. Mevcut 6 tablo ve API sözleşmesi geriye uyumlu kalır. Kalıcı oda geçişi aşamalı yapılır; canlı maç ortasında veri biçimi değiştirilmez.
3. Her faz önce H2 birim/entegrasyon testinden, sonra gerçek PostgreSQL geçiş testinden geçer. `main` dalındaki her push üretim backend'ini otomatik dağıttığı için veri geçişi ve yedek doğrulanmadan üretime gönderilmez.
4. Test sonucu, değişen kod yolu ve ilgili gereksinim kimliği prompt kaydına eklenir. Başlangıç prompt'u: şema temeli ve kapsam düzeltmesi (önceki kapsam kaydı).

## İş bölümü sınırı

Ben analiz belgesini, uygulama kodunu, SQL geçişlerini, testleri ve teknik doğrulamayı hazırlayacağım. Sen ürün kararlarını ve gerçek cihaz davranışını doğrulayacak ve akademik teslimi yapacaksın. Kimlik bilgileri, üretim sırları ve Excel teslimi senin kontrolünde kalır.
