# Google Play mağaza kaydı taslağı (Türkçe)

Bu metinler Play Console hesabı açıldığında girilecek taslaktır; konsola yüklenmiş değildir.

**Yayın durumu:** Hedef kitle çocukları da kapsıyor. Ayrı çocuk hesabı kaldırıldı; yaşa uygun kayıt ve veri işleme ile Play Families koşulları doğrulanmadan bu taslak yayınlanmaz.

**Uygulama adı:** Dünya Pusulası

**Kısa açıklama:** Ülkeleri ve başkentleri öğren; haritada keşfet ve bilgi yarışmalarında oyna.

**Tam açıklama:**

> Dünya Pusulası ile 195 ülkeyi ve başkentlerini keşfet. Haritada ülkeleri incele, bilgi yarışmalarıyla kendini dene ve skorlarını takip et.
>
> Tek başına soru çözebilir, günlük mücadeleye katılabilir, çevrim içi düello veya fetih maçlarında diğer oyuncularla yarışabilirsin. Sıralama ekranında ilerlemeni görebilir; profilinde avatarını seçebilir veya kendi fotoğrafını kullanabilirsin.
>
> E-posta doğrulamasıyla hesap açabilir veya Google ile giriş yapabilirsin. Uygulamayı kullanmak için internet bağlantısı gerekir.

**Destek e-postası:** gunesmehmetakif288@gmail.com

**Gizlilik politikası:** https://89.168.24.228/privacy

**Dış hesap silme:** https://89.168.24.228/account-deletion

## Data safety formu için veri envanteri

Bu liste koddan çıkarılmıştır; Play Console'daki kategori/amaç kutuları başvuru sırasında gerçek sunucu ayarlarıyla karşılaştırılmalıdır.

| Veri | Kaynak ve kullanım | İsteğe bağlı mı? |
| --- | --- | --- |
| Kullanıcı adı ve e-posta | Kayıt, doğrulama, giriş, profil, sıralama ve destek | Hesap açılırsa gerekli |
| Google hesap kimliği ve doğrulanmış e-posta | Google ile girişte hesap eşleme ve oturum açma | Google girişi seçilirse |
| Parola özeti | Sunucuda BCrypt ile giriş doğrulama | Hesap açılırsa gerekli |
| Profil fotoğrafı | Kullanıcının sistem seçicisinden seçtiği tek görsel sunucuda avatar olarak saklanır | Evet |
| Oyun yanıtları, skor ve ilerleme | Oyun, lig, sıralama ve hata geçmişi | Oyun kullanılırsa |
| Oturum belirteci ve maç kimlikleri | Kimlik doğrulama ve çevrim içi maça geri bağlanma; cihazda güvenli depolama | Hizmet için gerekli |
| IP adresi ve istek zamanlaması | Sunucuda hız sınırlama ve kötüye kullanım önleme | Ağ kullanımında işlenir |

Kodda reklam veya analitik SDK'sı görünmüyor. Sıralama ve maçlarda otomatik takma ad/hazır avatar/skor gösterilir; yüklenen profil fotoğrafı başkalarına açılmaz. Barındırma Oracle Cloud üzerinde; doğrulama e-postası SMTP hizmetinden gönderilir. Konsolda veri paylaşımı, şifreleme ve silme alanları bu gerçek akışa göre işaretlenmelidir.

Çocuklar hedef kitleye dahil edildiği için hesap açma ve oyunda çocuklardan da kimlik doğrulama ve oyun verileri işlenebilir. Ayrı ebeveyn izin akışı yoktur; Data safety ve Families beyanlarını tamamlanmış saymayın.

## Hesap sahibinin tamamlayacağı alanlar

- Geliştirici hesabını oluşturup kimliği doğrulamak; Play App Signing'i ve yükleme anahtarını kaydetmek.
- Varsayılan dili Türkçe, uygulama türünü oyun/bilgi yarışması olarak seçmek; yalnız gerçekten tasarlandığı yaş gruplarını, sosyal özellikleri ve içerik derecelendirmesini doğru beyan etmek. Metin ağırlıklı arayüzün 5 yaş altına uygunluğu gösterilmedi.
- 512×512 Play ikonu, 1024×500 özellik görseli ve gerçek uygulamadan en az iki telefon ekran görüntüsü hazırlamak.
- Reklam, veri güvenliği, hesap silme, hedef kitle ve uygulama erişimi beyanlarını doldurmak. İnceleme için giriş gereksinimini açıklamak ve iki kişilik çevrim içi mod için gerekirse test hesapları sağlamak.
- Hesap yeni bir kişisel geliştirici hesabıysa en az 12 test kullanıcısıyla 14 gün kesintisiz kapalı testi ve üretim erişimi başvurusunu tamamlamak.

Resmî sınırlar: https://support.google.com/googleplay/android-developer/answer/9859152 ve https://support.google.com/googleplay/android-developer/answer/9866151
