# Mobil kabul matrisi

9 Aralık 2026; güncel emülatör kabulü. Kullanıcının verdiği iki hesap, canlı HTTPS backend ve iki Android API 37 emülatörü kullanıldı. Parolalar kanıtlara yazılmadı. Ayrıntılı sonuçlar `17-mobile-acceptance-results.md` içindedir; fiziksel telefon kabulüyle aynı şey değildir.

| Akış | Loading/hata/boş ve sınır durumu | Mevcut otomatik kanıt | Cihaz kabulü |
| --- | --- | --- | --- |
| Giriş/kayıt/doğrulama | Geçersiz bilgi, bekleme, doğrulama kodu, ağ kaybı | Backend auth/JWT testleri | İki hesapla giriş/yeniden giriş geçti. Sonraki izole Android kabulünde yeni kayıt, SMTP koduyla doğrulama, parola sıfırlama, eski parola reddi ve yeni giriş geçti; gerçek Gmail teslimi bu kanıtın dışındadır (`19-account-acceptance-and-session-fix.md`). |
| Google giriş | Hesap seçimi, iptal, hatanın kullanıcıya gösterilmesi | GoogleAuthServiceTest / GoogleTokenVerifierTest; 7 Aralık tarihsel cihaz kaydı | Kullanıcı isteğiyle şimdilik bekletildi |
| Anasayfa/Oyun | Veri yükleme, devam eden oyun, günlük sınır | widget_test / backend oyun testleri, game_completion_test | Gerçek veriler, uygulama yeniden açılışında 200 puan/3 canla devam ve Sonsuz Mod ilk yanlışta bitiş geçti. Günlük 10 soru tamamlandı; bulunan sonuç başlığı hatası düzeltildi. |
| Bayrak sorusu | Küçük ekran, dört şık ve skor | game_screen_layout_test | 320 mantıksal piksel genişlikte dört şık, doğru cevap/skor, yanlış cevap/can ve bitiş geçti; render taşması görülmedi. |
| Dünya haritası | Veri yokluğu, ülke seçimi, zoom | world_map_visual_test / geometry_representative_point_test | Harita ve Türkiye seçim kartı geçti; bütün yakınlaştırma hareketleri ayrıca sınanmadı. |
| Sözlük/arama/ülke detayı | Sonuç yok, uzun ülke ismi, konum | Katalog Python testleri | Liste, Türkiye araması ve Ankara bilgili detay geçti. Bütün filtre/boş arama birleşimleri ayrıca sınanmadı. |
| Hata defteri | Boş liste, silme, silme hatası/yenileme | Backend hesap silme testleri | Gerçek 22 kayıtlı liste açıldı. Mevcut kullanıcı hatalarını silme testi yapılmadı. |
| Profil/ayarlar/avatar | Güncelleme, izin, uzun ad ve 401 | leaderboard_name_preference_test, backend görünürlük testleri | Profil, ses/titreşim değiştirip geri alma ve kalıcı ayarlar, avatar seçenekleri geçti. Sonraki yerel kabulde gerçek Android seçicisiyle fotoğraf yükleme/yeniden açılışta geri alma, kullanıcı adı değişimi ve hazır avatara dönüş geçti. Bulunan eski-token 401 oturum hatası düzeltildi; rapor 19. |
| Sıralama | Boş kategori, ağ hatası ve yenileme | Backend isim/avatar sıralama testleri | Boş günlük liste ve Avrupa'da gerçek kullanıcı/209 puanlı dolu liste geçti. |
| Maç geçmişi | Loading→empty, hata→tekrar dene, etkin/bitmiş maç | multiplayer_history_screen_test, 320px | İki hesapta bitmiş Fetih/Düello ve skorlar, çevrimdışı hata/yeniden dene, 401 ile girişe yönlendirme geçti. |
| Fetih pratiği/bot | Başlat/bitir, harita seçimleri | conquest_map_visual_key_test | Pratik 14/14; orta bot hamleleri, kolay bota karşı insanın doğru cevabı ve Bitir geçti. Her zorlukta tam maç ayrı ayrı oynanmadı. |
| Online düello | Katıl, oda hatası, cevap, sonuç | Backend oda/kalıcılık/yetki testleri | İki emülatörde 14 tur, 7–7 beraberlik ve iki geçmiş kaydı geçti. |
| Fetih lobi/oyun | HOST/PARTICIPANT, hazır, başlat, pause/resume | conquest_lobby_roles_test, conquest_online_map_stability_test | Hazır olmayanlarda start engeli, rol farkı, sahip pause/resume, katılımcının durduramaması, iki uygulama yeniden açılışı ve normal 14 ülkelik 8–6 bitiş geçti. |
| Çıkış ve eski token | Korumalı ekran/API'ye dönüş | Backend logoutRevokesTheJwtOnTheServer | İki hesapta UI çıkışı; başka girişin eski token'ı 401 yapması ve mobil oturumu kapatması geçti. |

## Önceki otomatik kontrolde düzelen hata

Yeni dört lobi testi 320×640 görünümde önce 54px/125px sağ taşma hatasıyla başarısız oldu. Kaynak `_LobbyRoomCard` içindeki sabit Row/Spacer durum satırıydı. Durum ve bağlantı metni Wrap ile gerektiğinde alt satıra geçirildi; oda kodu ve kopyalama satırı değişmedi. Aynı dört test sonra geçti. HOST hazır/bağlı olduğunda başlatabilir; hazır olmayan veya bağlantısız HOST başlatamaz; katılımcı başlatma/devam etme yetkisini göremez.

Önceki yerel kayıt: 23 Flutter testi/No errors. Güncel kontrol: 34 Flutter testi geçti ve analiz No errors. Yukarıdaki emülatör kanıtları iki cihaz demosunun çekirdeğini kapatır; Google hesabı, gerçek telefon, e-posta ve veri silme/yükleme gibi açık kapsamlar tamamlandı sayılmaz.

İki hesaplı canlı kontrolde ayrıca ham ağ hatası mesajı ve tamamlanan günlük görevin yanlış sonuç başlığı düzeltildi. Güncel APK'da günlük başarı başlığı ve iki hesap için aynı 10 soru doğrulandı; ayrıntılar `17-mobile-acceptance-results.md` içindedir. Bu yeni düzeltmeler henüz push/deploy edilmedi.

Sonraki yerel Android kabulünde sentetik hesabın SİL onayıyla kaldırılması ve aynı bilgilerle girişin reddi de geçti. Güncel ek sonuçlar rapor 19 içindedir; önceki gerçek hesapların verileri silinmedi.
