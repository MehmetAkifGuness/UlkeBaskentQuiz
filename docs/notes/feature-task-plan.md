# Eklenecekler görev planı

Kaynak: [özgün özellik notları](feature-requests.txt). Değişiklikler mevcut kullanıcı dosyalarına dokunmadan küçük, doğrulanabilir adımlarla uygulanır.

1. [x] Profil ustalık seviyelerinden Dünya kartını ve ona ait açıklamayı kaldır.
2. [x] Sıralama ekranındaki Dünya kategorisini kaldır; Sonsuz Mod'un veri eşlemesini koru.
3. [x] Alt gezinme çubuğunu telefonun sistem gezinme alanından uzak tut.
4. [x] Paketlenmeyen `.env.local` dosyasının web açılışında istenmesini önle.
5. [x] Kalıcı oyun verilerinin gereksiz büyüme nedenini belirle ve ilgili yazma/saklama akışını düzelt.
6. [x] Aynı hesabın iki cihazda eşzamanlı oturum açmasını sunucu tarafında engelle.
7. [x] Çevrim içi maçtan çıkışta hükmen mağlubiyeti ve odaya dönüşte duraklatmayı tutarlı yap.
8. [ ] Harita erişilebilirliği, kilitlenme ve çıkış akışını düzelt. Başkenti bulunan 195 ülke, Okyanusya ve adalar dahil, fetih modunda korunuyor. Harita pinleri kullanıcı isteğiyle kaldırıldı; küçük ülkelerin fiziksel cihazlarda seçilebilirliği doğrulanacak.
9. [x] Uygulama kapanıp açıldığında etkin çevrim içi maça geri bağlanmayı sağla.
10. [ ] Harita durum güncellemelerinin ağ ve çizim maliyetini azalt. Online fetihte ana harita sabit tutulup yalnız fethedilen şekillerin katmanı güncelleniyor; sarsıntı için widget testi geçti. Ağ maliyeti ölçümü ve fiziksel cihaz doğrulaması bekliyor.
11. [x] Fetih maçında oyuncu renklerini sunucuda rastgele, farklı ve okunur renklerden ata.
12. [ ] Her bir işlev için ayrıntılı otomatik testleri ve kullanıcı deneyimi doğrulamasını tamamla. Odaklı Java, Flutter ve harita veri testleri ile Android emülatöründe üretim akışı geçti; fiziksel Android/iOS doğrulaması ve kapsamlı işlev testleri bekliyor.

Harita ülkeleri, başkent kataloğu ve fetih soruları aynı 195 kayıt üzerinden doğrulanır.
