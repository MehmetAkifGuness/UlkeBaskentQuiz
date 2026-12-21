# Ekranlar ve kullanıcı deneyimi

Mevcut Flutter `lib/screens` altında 23 farklı public `Screen` widget'ı vardır; State yardımcı sınıfları ve parça dosyaları ayrı ekran sayılmaz.

| Akış | Ekranlar |
| --- | --- |
| Kimlik | LoginScreen, RegisterScreen, VerifyScreen |
| Gezinme | MainScreen, DashboardScreen, HomeScreen |
| Öğrenme | WorldMapScreen, DictionaryScreen, CountryDetailScreen, MistakeScreen |
| Tek kişilik oyun | GameScreen, ConquestPracticeScreen, ConquestBotScreen |
| Düello | DuelEntryScreen, DuelGameScreen, DuelResultScreen |
| Çevrim içi fetih | ConquestOnlineEntryScreen, ConquestOnlineLobbyScreen, ConquestOnlineGameScreen |
| Hesap ve sonuç | ProfileScreen, SetupScreen, LeaderboardScreen, MultiplayerHistoryScreen |

## Yeni/etkilenen akışlar

Profil → **Çevrim İçi Maçlarım**: merkezi geçmiş listesi. Başlık, durum, puan ve yerel tarih gösterilir. Etkin üyeliği süren maçlarda **Devam et** mevcut Provider restoreSession yöntemini ve güvenli aktif maç kaydını kullanır; düelloda oyun ekranı, fetihte mevcut duruma göre lobi/oyun açılır. Bitmiş maçta devam düğmesi bulunmaz.

Loading: istek sürerken gösterge. Error: mevcut hata çeviricisiyle mesaj ve tekrar deneme düğmesi. Empty: henüz çevrim içi maç olmadığını açıklayan metin. Liste aşağı çekilerek yenilenebilir. Geniş ekranda içerik 760px ile sınırlanır; küçük ekranda liste kayar. 320px widget testi taşma hatasını kontrol eder.

Fetih lobisi **Oda sahibi/Katılımcı** bilgisini gösterir. Başlatma ve duraklatılmış oyunu devam ettirme seçenekleri oda sahibine açıktır. Katılımcı duraklatıldığında açıklama görür. Devam eden oyunda her katılımcı kendi oyun ekranına dönebilir; katılımcının lobiye dönüşü başkalarının oyununu duraklatmaz.

UI tek başına güvenlik değildir; düğme görünürlüğünden bağımsız sunucu kontrolü vardır. Genel yönetici/moderatör ekranı eklenmez.

## Görsel ve teknik kurallar

Mevcut tema, navigasyon geçişleri, Provider ve hata bileşenleri kullanılır. Ağ çağrısı UI dosyasında yapılmaz; model/servis katmanı vardır. Asenkron dönüşte mounted kontrolü yapılır. Yeniden bağlanma başarısızsa kullanıcı hata mesajı görür; yanlış bir başarı ekranına geçilmez.

Gerçek cihaz kabulü: iki farklı ekran boyutunda profil, geçmiş, lobi, cevap ve geri gezinme akışları denenir. Widget testleri bütün gerçek cihaz etkileşimlerinin yerine geçmez.
