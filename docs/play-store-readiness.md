# Google Play yayın hazırlığı

Denetim tarihi: 15 Kasım 2026. Uygulama: Dünya Pusulası (`com.gunes.dunyapusulasi`). Geliştirici: gunes; iletişim: gunesmehmetakif288@gmail.com.

## Doğrulanan durum ve eksikler

| Alan | Durum | Tamamlanma ölçütü |
| --- | --- | --- |
| Hedef Android sürümü | Flutter 3.41.3 varsayılanı API 36; Play'in yeni uygulama alt sınırını karşılıyor | AAB manifestinde API 36 doğrulanır |
| Dağıtım paketi | Son kaynakla AAB ve APK yeniden üretildi; AAB arşivi sağlam ve yayın SHA-1 imzası doğrulandı | Play Console yüklemesi ve cihaz dağıtımı ayrıca sınanır |
| Fotoğraf izni | Geniş galeri izinleri kaldırıldı; AAB manifestinde yok | Gerçek cihazda sistem fotoğraf seçicisi sınanır |
| Gizlilik politikası | Hesap, Google girişi ve isteğe bağlı sıralama adı akışı metne işlendi | Güncel sayfa canlıya alınır ve gerçek veri akışı yeniden sınanır |
| Google ile giriş | Web Client ID uygulama ve sunucuda tanımlı; kullanıcı Android OAuth Client ID sağladı. Yayın APK'si Google hesap ekleme akışını açtı; emülatörde Google hesabı yok ve hesap ekleme ekranı hata verdi. Gerçek giriş doğrulanmadı | Android istemcisinin paket adı ve yayın SHA-1'i kontrol edilir; Google hesabı olan gerçek cihazda giriş ve eski hesap eşleme sınanır |
| Hesap silme | HTTPS `/account-deletion` yayında; sayfa akışı testte geçti. Önceki sürümde geçici misafir hesapla profil 200 → silme 204 → eski token 401 doğrulandı | Parolalı hesabın dış sayfadan silinmesi ve aktif maç verisi temizliği doğrulanır |
| Veri güvenliği beyanı | Play Console hesabı yok | Gerçek veri akışıyla uyumlu Data safety formu doldurulur |
| Mağaza kaydı | Başlık/açıklama, 512×512 ikon, ekran görüntüleri, görsel ve içerik derecelendirmesi hazırlanmadı | Konsolda doğrulanmış kayıt tamamlanır |
| Cihaz kalitesi | Harita için widget testi var; fiziksel cihazlarda iki oyunculu maç kanıtı yok | Farklı Android ekran/sürüm ve kopma/geri bağlanma testleri geçer |
| 16 KB sayfa boyutu | AAB `PAGE_ALIGNMENT_16K`; tüm 64 bit ELF yükleme hizaları en az 16 KB | 16 KB cihazda kararlı açılış ve oynanış sınanır |
| Çocuklar dahil hedef kitle | Ayrı çocuk hesabı ve ebeveyn izin akışı yok; sıralamada kullanıcı adı gösterimi isteğe bağlıdır | Çocukların kişisel veri paylaşımı için Play Families ve ilgili hukuk koşulları ayrıca incelenir; kullanıcı onayı tek başına yeterli sayılmaz |
| Kullanıcı içeriği | Kullanıcı adı yalnız açık izinle sıralamada görünür; profil fotoğrafı başkalarına kapalı | Tüm halka açık veri uçları ve aktif maç durumları gerçek cihazda sınanır |
| Üretim işlemleri | 15 Kasım güncellemesinden önce PostgreSQL, kaynak ve eski backend imajı yedeklendi; şema `ddl-auto=update` | Geri yükleme provası ve uygulama izleme eklenir |
| Konsol erişimi | Geliştirici hesabı henüz yok | Hesap doğrulanır; kişisel hesap koşulu varsa kapalı test tamamlanır |

## Uygulama ilkeleri

- Kullanıcı hesabı, e-posta, profil fotoğrafı, oyun ilerlemesi ve skorlar sunucuda tutulur. Parola doğrulama için saklanır; açık parola yayınlanmaz.
- Fotoğraf seçimi sistem seçicisi üzerinden devam eder. Uygulama galeriye geniş okuma izni istemez.
- Gizlilik politikası, hesap silme ve Play Data safety beyanı aynı gerçek veri akışını anlatır.
- Mevcut paket kimliği ve yükleme anahtarı korunur. Play App Signing kaydı bu anahtarla planlanır.
- Yayın/Play Console formu, hesap sahibi tarafından doldurulur; hazır olmayan koşullar tamamlandı diye işaretlenmez.
- Kullanıcının belirttiği hedef kitle çocukları da kapsar. Play Console'da yalnızca uygulamanın gerçekten tasarlandığı yaş grupları seçilir; metin ağırlıklı mevcut akışın 5 yaş altına uygunluğu kanıtlanmış değildir.

## Öncelikli yayın engelleri

1. Ayrı çocuk hesabı kaldırıldı, ancak hedef kitle hâlâ çocukları kapsıyor. E-posta, Google kimliği, profil fotoğrafı ve oyun verilerinin yaşa göre işlenmesi için Play Families ve ilgili hukuk incelemesi yapılmadı.
2. İsteğe bağlı kullanıcı adı gösterimi çocuklar için ayrıca değerlendirilmelidir. Özel fotoğraf kapalı kalsa da veri uçlarının tamamı ve eski istemci davranışı canlı ortamda gözden geçirilmelidir.
3. Silinen hesabın aktif çevrim içi maçlarda kalan geçici verisinin temizlendiği ve Google ile açılan hesabın uygulama dışından silme akışı henüz doğrulanmadı.
4. Sağlanan Android OAuth istemcisinin paket ve SHA-1 eşleşmesi Google Cloud Console'da doğrulanmalı; ardından farklı gerçek Android cihazlarda Google girişi, iki oyunculu çevrim içi maç, fotoğraf seçimi, kopma/geri bağlanma ve silme uçtan uca sınanmalıdır.
5. Play Console hesabı, mağaza görselleri, veri güvenliği ve içerik beyanları, varsa yeni kişisel hesap kapalı testi tamamlanmalıdır.

## Resmî kaynaklar

- Hedef API: https://support.google.com/googleplay/android-developer/answer/11926878
- Fotoğraf izinleri: https://support.google.com/googleplay/android-developer/answer/16935362
- Kullanıcı verisi ve hesap silme: https://support.google.com/googleplay/android-developer/answer/10144311
- Play içerik beyanları: https://support.google.com/googleplay/android-developer/answer/9859455
- Yeni kişisel hesap testi: https://support.google.com/googleplay/android-developer/answer/14151465
- 16 KB uyumluluk: https://developer.android.com/guide/practices/page-sizes
- Çocukları kapsayan uygulamalar: https://support.google.com/googleplay/android-developer/answer/9893335
- Kullanıcı içeriği: https://support.google.com/googleplay/android-developer/answer/18265346
- Çocuk verisi ve ebeveyn rızası: https://www.ftc.gov/business-guidance/resources/complying-coppa-frequently-asked-questions
