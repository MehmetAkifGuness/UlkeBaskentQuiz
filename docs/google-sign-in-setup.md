# Google ile giriş yapılandırması

Kod, Google ID tokenını sunucuda doğrular ve mevcut e-posta hesabına bağlayarak skorları korur. Web OAuth Client ID uygulama ve Oracle Cloud backend üzerinde tanımlıdır. İstemci gizli anahtarı bu akışta kullanılmaz.

1. Google Cloud Console'da OAuth onay ekranını yapılandırın. **Web application** istemcisi oluşturun; bu istemcinin ID değerini alın. İstemci gizli anahtarını uygulamaya koymayın.
2. Aynı Google Cloud projesindeki [Android türünde OAuth istemcisi](https://codelabs.developers.google.com/sign-in-with-google-android) için kullanıcı `1074106679978-d2l9crl1q1lfu620hjmigtqg3mdvm8om.apps.googleusercontent.com` kimliğini sağladı. Yayın APK'sı `com.gunes.dunyapusulasi` paketini ve `34:55:22:89:A1:13:3A:3E:F4:1E:07:8D:8A:5A:C9:D8:84:88:55:1B` SHA-1 imzasını kullanır; gerçek cihazda Google girişi doğrulandı. Ayrı kurulan test APK'sının paketi `com.gunes.dunyapusulasi.debug`, SHA-1 imzası `6C:95:8C:60:4E:B3:EF:AE:20:F8:A3:6F:5D:94:22:F4:25:9B:31:38` değeridir. Test APK'sında da Google girişini kullanmak için bu **paket ve imza çiftiyle** ayrı bir Android OAuth istemcisi oluşturun. Gelecekte Play App Signing kullanılırsa onun SHA-1 değeri de eklenir. Android istemcisinin kimliği Web istemcisinden farklıdır; uygulama koduna eklenmez.
3. Yerel Chrome testi için Web istemcisinin izinli JavaScript kökenlerine sabit Flutter portunuzla `http://localhost:7357` ekleyin ve `flutter run -d chrome --web-hostname localhost --web-port 7357 --dart-define=GOOGLE_WEB_CLIENT_ID=<WEB_CLIENT_ID>` çalıştırın.
4. Android APK için `flutter build apk --release` kullanın. Web Client ID yerel `.env` içinde de bulunur; Flutter Android eklentisi bunu `serverClientId` olarak kullanır.
5. Sunucudaki `deploy/.env` dosyasındaki `GOOGLE_OAUTH_CLIENT_IDS` Web Client ID ile yapılandırılmıştır. Bu dosya sunucuda kalır; depoya veya uygulama varlığına eklenmez.

Sunucu şu anda IP adresiyle açılıyor. Google, web OAuth kökeninde ham IP kabul etmez; Google girişli **yayınlanan web sürümü** için alan adı gerekir. Yerel `localhost` ve Android APK bunun dışında test edilebilir.

Yapılandırma sonrasında gerçek Google hesabıyla Android ve Chrome girişini, eski e-posta hesabına bağlanmayı, sıralamayı ve hesap silmeyi ayrıca sınayın.
