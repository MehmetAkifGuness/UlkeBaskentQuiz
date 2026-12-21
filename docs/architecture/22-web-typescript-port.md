# Flutter işlevlerinin TypeScript web paketine aktarımı

Kullanıcı Flutter Web yerine HTML/CSS/TypeScript yeniden yazımını seçti. Kaynaklar `dunya_ulkeleri_web/src` içinde app/core/features/styles olarak düzenlendi. Aynı Java REST/STOMP sözleşmesi, hesaplar ve veritabanı korunur. UI state, servis erişimi ve yerel oyun modeli ayrı modüllerdedir; boş kaynak dosyası yoktur ve yeni kaynak dosyaları 300 satırın altındadır.

| Ürün alanı | Web modülü |
| --- | --- |
| Giriş/kayıt/doğrulama/şifre/Google | features/auth |
| Anasayfa | features/dashboard |
| Oyun merkezi, normal/günlük/sonsuz/bayrak, sonuç/kurtarma | features/quiz |
| Dünya haritası/sözlük/ülke detayı | features/countries |
| Hata defteri | features/mistakes |
| Profil/avatar/fotoğraf/ayarlar/maç geçmişi | features/profile |
| Kategori ve kupa ligi | features/leaderboard |
| Pratik ve yerel bot fetih | features/conquest |
| Düello ve çevrim içi fetih oda/lobi/oyun/sonuç | features/multiplayer |

23 native ekranın işlevleri web rotaları ve oyun içi durum görünümlerine taşındı; sonuç ekranları ilgili oyun rotasında gösterilir. Misafir/admin/moderatör eklenmedi. HOST/PARTICIPANT izinleri backend access yanıtına bağlıdır. Aktif oda kullanıcıya bağlı saklanır; bağlantı yeniden kurulur, quiz yazmaları otomatik tekrarlanmaz. Sayfa Scope'u timer/abonelik/görsel URL temizliğini yapar.

Koyu lacivert/camgöbeği/yeşil/altın tema, masaüstünde yan menü ve dar ekranda alt gezinme kullanılır. Gerçek ülke/ISO/GeoJSON, bayrak/avatar/ses varlıkları korundu. Büyük kullanılmayan haritalar ve eski JS kaynakları web paketinde bırakılmadı; eski kaynaklar çalışma alanı dışındaki geçici kurtarma yedeğindedir. Avatar ID'leri mobildeki 1–15 numaralandırmasını kullanır.

Maven, Docker ve CI TypeScript üretim çıktısına bağlandı. 19 Node, 25 Selenium, 55 Java birim, 23 entegrasyon ve gerçek LLM JUnit kabulü geçti. [Ayrıntılı kapsam ve sınırlamalar](../testing/21-ydg-web-acceptance.md). PDD 17/18/20 adımları, kaynak/test bağı ve sabit web build girdileri yeni yapıya göre güncellendi. Bu kayıt bağımsız AI yeniden üretim kanıtı değildir.
