# Mobil kabul matrisi

9 Aralık 2026; Görev 2. Otomatik test ile gerçek cihaz kabulü ayrı tutulur. Bu çalışma anında `adb devices` boştu.

| Akış | Loading/hata/boş ve sınır durumu | Mevcut otomatik kanıt | Cihaz kabulü |
| --- | --- | --- | --- |
| Giriş/kayıt/doğrulama | Geçersiz bilgi, bekleme, doğrulama kodu, ağ kaybı | Backend auth/JWT testleri | Bekliyor |
| Google giriş | Hesap seçimi, iptal, hatanın kullanıcıya gösterilmesi | GoogleAuthServiceTest / GoogleTokenVerifierTest; 7 Aralık tarihsel cihaz kaydı | Güncel sürümde bekliyor |
| Anasayfa/Oyun | Veri yükleme, devam eden oyun, günlük sınır | widget_test / backend oyun testleri | Bekliyor |
| Bayrak sorusu | Küçük ekran, dört şık ve skor | game_screen_layout_test | Bekliyor |
| Dünya haritası | Veri yokluğu, ülke seçimi, zoom | world_map_visual_test / geometry_representative_point_test | Bekliyor |
| Sözlük/arama/ülke detayı | Sonuç yok, uzun ülke ismi, konum | Katalog Python testleri konumu doğrular; UI etkileşimi değildir | Bekliyor |
| Hata defteri | Boş liste, silme, silme hatası/yenileme | Backend hesap silme testleri; UI silme kabulünü kapsamaz | Bekliyor |
| Profil/ayarlar/avatar | Güncelleme, izin, uzun ad ve 401 | leaderboard_name_preference_test, backend görünürlük testleri | Bekliyor |
| Sıralama | Boş kategori, ağ hatası ve yenileme | Backend isim/avatar sıralama testleri | Bekliyor |
| Maç geçmişi | Loading→empty, hata→tekrar dene, etkin/bitmiş maç | multiplayer_history_screen_test, 320px | Bekliyor |
| Fetih pratiği/bot | Başlat/bitir, harita seçimleri | conquest_map_visual_key_test | Bekliyor |
| Online düello | Katıl, oda hatası, cevap, sonuç | Backend oda/kalıcılık/yetki testleri | İki oturum UI bekliyor |
| Fetih lobi/oyun | HOST/PARTICIPANT, hazır, başlat, pause/resume | Yeni conquest_lobby_roles_test, mevcut conquest_online_map_stability_test | İki oturum UI bekliyor |
| Çıkış ve eski token | Korumalı ekran/API'ye dönüş | Backend logoutRevokesTheJwtOnTheServer | Bekliyor |

## Bu görevde düzelen hata

Yeni dört lobi testi 320×640 görünümde önce 54px/125px sağ taşma hatasıyla başarısız oldu. Kaynak `_LobbyRoomCard` içindeki sabit Row/Spacer durum satırıydı. Durum ve bağlantı metni Wrap ile gerektiğinde alt satıra geçirildi; oda kodu ve kopyalama satırı değişmedi. Aynı dört test sonra geçti. HOST hazır/bağlı olduğunda başlatabilir; hazır olmayan veya bağlantısız HOST başlatamaz; katılımcı başlatma/devam etme yetkisini göremez.

Son kontrol: 23 Flutter testi geçti, Dart analizi No errors. Bu sonuç bütün cihaz matrisinin geçtiği anlamına gelmez. Kabulün cihaz kısmı ve genel iki cihaz demosu tamamlanana kadar Görev 2 tam kapatılmaz.
