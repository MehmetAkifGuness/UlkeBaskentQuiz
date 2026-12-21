# Hesap akışları, rol kapsamı ve çalışma alanı sonucu

## Kapsam kararı

Kullanıcı HOST/PARTICIPANT modelini teslim kapsamı olarak kabul etti; olası puan kaybını göze alarak ek rol olmadan devam edilmesini istedi. Hocadan ayrıca yanıt almak engelleyici bir teslim adımı değildir. Bu, hocanın akademik onayı olarak sunulmaz. Yönetici/moderatör eklenmedi.

Google pozitif giriş testi kullanıcı tarafından **şimdilik bekletildi**. Emülatörde Google'ın hesap giriş ekranına ulaşılması başarılı OAuth kabulü sayılmadı.

## Çalışma alanları

- Ana VS Code klasörü `main`, `263d69d6efad7379eba34f7559a23669510dd40b` sürümüne fast-forward güncellendi. Başlangıçtaki iki commit fark kapatıldı.
- Güncel ayrı çalışma alanı `C:/Users/gunes/codex-worktrees/dunya-compliance`. Bekleyen mobil düzeltmeler/testler ve güncel kabul belgeleri ana klasöre de aktarıldı.
- Çakışan eski belgeler ve mevcut yerel değişiklikler önce `C:/Users/gunes/codex-worktrees/evidence/workspace-sync/a1b721f4f7` altına içerikleri doğrulanarak yedeklendi. Kullanıcının `eklenecekler.txt`, `.metadata` ve mevcut build raporu gibi ilgisiz değişiklikleri korundu.
- Yeni kaynak değişiklikleri commit/push/deploy edilmedi. Canlı backend bu çalışmadaki yeni kayıt doğrulama kuralını henüz içermiyor.

## Bulunan ve düzeltilen hatalar

1. **Tamamen boşluklardan oluşan parola kabul ediliyordu.** `RegisterRequest.password` alanına `@NotBlank` eklendi. Null/boş/boşluk/kısa parola doğrulama hatası verir ve hesap/e-posta üretmez. Eksik parolanın encoder katmanına kadar gitmesi de önlendi.
2. **Kullanıcı adı/token yenilendikten sonra eski isteklerin 401 yanıtı yeni oturumu kapatıyordu.** `UserService` özel 401 işleyicisi artık istekte kullanılan token'ı aktif token ile karşılaştırıyor. Eski GET/PUT yanıtı yeni oturumu kapatmıyor; başarısız yazma yine hata bildiriyor. Mevcut token reddedilince çıkış sürüyor, eşzamanlı retlerde tekrarlı yönlendirme engelleniyor. Üç widget regresyonu önce başarısız, düzeltmeden sonra başarılı oldu. Emülatörde kullanıcı adı değişimi→hazır avatar seçimi yeniden çalıştırılarak oturumun korunduğu görüldü.

API yolları, veri modeli, global roller ve oyun kuralları değiştirilmedi.

## Yeni otomatik kapsam

`AuthLifecycleIntegrationTest` 10 senaryo içerir ve 300 satırın altındadır. Gerçek Spring MVC/Security/servisler, H2 ve gerçek e-posta MIME şablonu çalışır; bu JUnit sınıfında yalnız JavaMailSender taşıması yakalanır.

- Kayıt→e-posta doğrulama→giriş→parola sıfırlama→eski token/parola reddi→yeni giriş→çıkış.
- Doğrulanmamış hesabın reddi, tekrar kullanılan/süresi dolmuş/hatalı kod, tekrar kod gönderme ve doğrulanmış hesapta tekrar kod engeli.
- Geçersiz parola girdileri, kullanıcı adı ve JWT yenileme, fotoğraf yükleme/okuma/silme ve hesap silme.
- Yanlış sıfırlama kodunda mevcut parola ve oturumun korunması; test hesabının temizlenmesi.

`user_service_session_test.dart` üç widget testiyle geç gelen eski profil 401'ini, eski avatar PUT reddini ve aynı oturumdaki eşzamanlı 401 çıkışını kapsar. Yeni bağımlılık eklenmedi.

## Gerçek mobil UI ve yerel SMTP kabulü

BilDunya Android emülatöründe normal uygulama akışları kullanıldı. Yalnız test giriş noktası FlutterDriver kontrolünü açar; üretim giriş noktası `lib/main.dart` aynı kaldı. Derleme parametresiyle localhost'a yönlendirilmiş gerçek Java backend ve H2 kullanıldı. Gerçek JavaMailSender SMTP üzerinden loopback posta yakalayıcısına gönderdi; kodlar veritabanından okunmadan bu iletilerden alındı. Üretim hesabı, veritabanı veya gerçek alıcıya e-posta gönderimi kullanılmadı.

| Akış | Gözlenen sonuç |
| --- | --- |
| Kayıt ve doğrulama | Mobil kayıt başarılı; gerçek yerel SMTP iletisi alındı, kod mobil doğrulama ekranına girildi, başarıyla girişe dönüldü. |
| Doğrulanmış giriş/çıkış | Yeni test hesabıyla anasayfa açıldı; profil üzerinden çıkış yapıldı. |
| Şifre sıfırlama | Mobil dialog kod istedi; ikinci SMTP iletisindeki kod ve yeni parola girildi. Eski parola mobil girişte reddedildi, yeni parola kabul edildi. |
| Fotoğraf yükleme/kalıcılık | Yalnız oluşturulan sentetik PNG, Android'in gerçek fotoğraf seçicisinden seçildi ve yüklendi. Uygulama tekrar açıldığında profil sunucudan fotoğrafı geri aldı. |
| Kullanıcı adı/oturum | İsim dialogundan ad değişti. İlk koşudaki oturum kapanması giderildi; aynı akış ve takip eden avatar işlemi tekrarlandı, yeni oturum korundu. |
| Özel fotoğrafı kaldırma | Hazır avatar seçildi; profilin özel MemoryImage içeriği temizlendi. Ayrı DELETE API'si JUnit'te de doğrulandı. |
| Hesap silme | Yalnız yerel sentetik hesap için SİL onayı girildi; giriş ekranına dönüldü. Az önce çalışan kullanıcı adı/parola artık reddedildi. |

İlk ortam denemesinde Android System UI yanıt vermedi. Teste ait boşta derleme süreci kapatılıp ortam toparlandıktan sonra akışlar tekrarlandı; bu kesinti uygulama testi başarısı sayılmadı. İlk küçük PNG fixture'ında CRC sorunu görülünce geçerli 32×32 PNG üretildi ve fotoğraf adımları yeniden yürütüldü.

Yerel kanıtlar: `C:/Users/gunes/codex-worktrees/evidence/account-acceptance/mobile-checks.json`, `local-password-reset-login.png`, `local-avatar-persisted.png`, `local-profile-after-session-fix.png`, `local-deleted-account-rejected.png`. Araçlar ve görseller uygulama kaynaklarına veya Git'e eklenmedi. Kod/parola/JWT'ler bu rapora yazılmadı.

Bu kabul gerçek Gmail teslimi, gerçek cihaz veya Google OAuth başarısı değildir. Bunlar ayrı kapsam olarak kalır. Tüm bot zorlukları ve her ekran/boyut birleşimi bu çalışmada yeniden sınanmadı.

## Son doğrulama

- Tam Java koşusu: **78 test**, 0 failure/error/skipped. Geçerli PNG fixture güncellemesi sonrasında yeni 10 test ayrıca tekrar geçti.
- Tam Flutter koşusu: **37 test başarılı**; önceki 34 ve yeni 3 oturum regresyonu.
- Ana klasöre aktarılan önceki mobil düzeltmeler: günlük görev sonuç başlığı ve anlaşılır ağ hata mesajı korundu.
- Dart statik analiz: iki Flutter kökü de **No errors**.
- Normal uygulama APK derlemesi başarılı: `lib/main.dart`, debug, açık HTTPS API override `https://89.168.24.228/api`. Test giriş noktası ve yerel API kullanılmıyor.
- APK: `C:/Users/gunes/codex-worktrees/dunya-compliance/dunya_ulkeleri_flutter/build/app/outputs/flutter-apk/app-debug.apk` (186.4 MiB); SHA256 `279d47faa01ddb504756b1f053d4b35537d98d154d181e8771c546111e8e37fe`. Yerel backend test APK kopyası kaldırıldı.

Yerel test hesabı uygulamanın kendi silme akışından kaldırıldı. Test backend/SMTP/kontrol servisleri ve test emülatörleri kapatıldı. Kullanıcı Google testini ertelediği için Google oturumu açılmadı. Yeni yayın yapılmadı.
