# İki hesapla mobil kabul sonuçları — 9 Aralık 2026

Canlı HTTPS backend ve kullanıcı tarafından test için verilen iki mevcut hesap kullanıldı. Flutter kaynağı `263d69d` üzerine aşağıdaki yerel düzeltmeleri içerir. Test giriş noktası `test_driver/app.dart`; üretim giriş noktası değişmedi. Parolalar ve JWT'ler kaynak veya rapora yazılmadı.

## Ortam ve yöntem

İki Android API 37 emülatörü, 3072 MB RAM, 540×1200 piksel/240 dpi (360×800 mantıksal piksel). Bayrak ekranı ayrıca 320 piksel genişlikte sınandı. Gerçek dokunma, harita koordinatları ve görünür cevaplar kullanıldı; oyun sonuçları backend'e doğrudan yazılmadı. İlk düşük bellekli düello Android `LOW_MEMORY` ile kesildi; yeterli RAM ile yeni odada tam maç tekrarlandı.

Yerel kanıt klasörü: `C:/Users/gunes/codex-worktrees/evidence/mobile-20261209`. `results.json` 51 gözlem kaydı içerir; bu sayı bağımsız başarılı test sayısı değildir. Ara ekranlar, kesilen ilk maç ve düzeltme öncesi hata da kayıtlardadır. Görseller kişisel hesap verisi içerebildiğinden Git'e eklenmedi.

## Doğrulanan akışlar

| Alan | Gözlenen sonuç |
| --- | --- |
| Kimlik doğrulama | İki hesapla mobil giriş, yeniden giriş ve çıkış. İkinci oturumun önceki token'ı geçersiz kılması; mobilde 401 sonrası giriş ekranı. Son API çıkışları 204, iptal edilen token'lar 401. |
| Çevrim içi Fetih | HOST/PARTICIPANT ayrımı, hazır olmayanlarda başlatma engeli, sahibin durdurma/devam yetkisi, katılımcının ortak oyunu durduramaması. İki uygulama yeniden açılınca duraklatılmış oda/roller/skor geri geldi. Okyanusya'nın 14 ülkesi sonunda aynı 8–6 sonucu iki cihazda ve geçmişte görüldü. |
| Çevrim içi Düello | Yeni odada 14 tur, iki oyuncunun cevapları ve iki cihazda 7–7 beraberlik. Geçmiş kaydı iki hesapta doğrulandı. Bellek nedeniyle kesilen ilk maç ayrıca kayıtlıdır. |
| Maç geçmişi/ağ | Önceden var olan maçlar ve yeni sonuçlar açıldı. İnternet kesilince hata, bağlantı geri gelince Tekrar dene ile iyileşme. Son API geçmiş sayıları ilk hesapta 7, ikinci hesapta 3. |
| Günlük görev | İki hesap aynı sıradaki 10 soruyu tamamladı; skorlar 9738 ve 6541. Düzeltilmiş APK'da ikinci hesapta GÖREV TAMAMLANDI! görüldü. Dönüşte Tamamlandı kartı; iki hesapta tekrar başlatma 409/DAILY_ALREADY_PLAYED. |
| Bayrak/tek oyuncu | 320 piksel genişlikte dört seçenek, doğru cevapla 200 puan, uygulama yeniden açılışında 200 puan/3 can/1 soru ilerleme korunması. Yanlışlarla can kaybı ve oyun sonu. Render taşması görülmedi. Sonsuz Mod ilk yanlışta bitti. |
| Pratik/bot | Okyanusya pratiğinde 14/14 doğru seçim. Orta botta otomatik hamleler; kolay bota karşı insanın doğru seçimi/skoru ve Bitir ile ayarlara dönüş. Her bot zorluğunda tam maç tamamlandığı iddia edilmez. |
| Öğrenme | 195 ülkelik sözlük, Türkiye araması ve Ankara detay bilgisi; dünya haritasında Türkiye kartı; mevcut 22 hata defteri kaydının açılması. |
| Profil/sıralama | Gerçek profil, boş günlük sıralama ve dolu Avrupa sıralaması. Ses/titreşim değiştirilip eski değerlerine alındı ve kalıcılığı görüldü. Avatar seçim seçenekleri açıldı. |

## Bulunan ve yerelde giderilen iki hata

1. Ağ kesildiğinde ham `ClientException` ve istek adresi gösteriliyordu. `error_message_utils.dart` artık bağlantı ve zaman aşımı için anlaşılır Türkçe mesaj veriyor; mevcut API hata mesajını koruyor. Üç birim testi ve emülatörde çevrimdışı/yeniden dene kontrolüyle doğrulandı.
2. Günlük görev başarıyla tamamlandığı halde genel backend mesajı nedeniyle GÜZEL DENEME! başlığı çıkıyordu. Sonuç artık mesajın kelimeleri yerine bitiş/soru/can durumundan belirleniyor. Dört widget testi günlük başarıyı, normal başarıyı, can kaybını ve Sonsuz Mod sonucunu kapsıyor. Güncel APK'da ikinci hesabın gerçek günlük göreviyle doğrulandı.

Son doğrulama: `flutter test` 34/34 başarılı; `flutter analyze --no-pub` exit 0, No issues found. Debug APK derlemesi başarılı. Backend kodu bu mobil test çalışmasında değişmedi; önceki 68 Java testi tarihsel ayrı kanıttır.

## Açık kapsam ve yan etkiler

- Güncel sürümde Google hesabıyla başarılı OAuth, yeni kayıt/e-posta doğrulama/parola sıfırlama, fotoğraf yükleme, kullanıcı adı değiştirme ve veri/hesap silme denenmedi. Bütün filtre/zoom birleşimleri ve fiziksel telefon ayrıca kabul edilmedi.
- Mevcut hesaplar, fotoğraflar ve geçmiş kayıtları silinmedi. Oyun testleri gerçek maç/skor/istatistik kayıtları oluşturdu; iki hesabın bugünkü günlük görev hakkı kullanıldı. Ses/titreşim eski değerlerine döndürüldü, ağ yeniden açıldı ve test oturumlarından çıkıldı.
- Oda sahibi/katılımcı modelinin hocanın çoklu rol şartına akademik uygunluğu hâlâ hocaya sorulmalı; teknik test başarısı bu onayın yerine geçmez.
- İki mobil düzeltme ve test araçları yereldedir; bu çalışma için commit/push/deploy yapılmadı. Canlı backend SHA `263d69d6efad7379eba34f7559a23669510dd40b`; son dış erişim kontrolünde web 200, anonim korumalı API 401. Önceki başarılı dağıtım: [CI #6](https://github.com/MehmetAkifGuness/UlkeBaskentQuiz/actions/runs/48334411257).
