# Dünya Pusulası web

Flutter ürününün HTML/CSS/TypeScript ile yeniden yazılmış tarayıcı istemcisi. Aynı Spring Boot REST/STOMP servislerini ve PostgreSQL verisini kullanır. Flutter mobil paketi ayrı kalır.

## Yapı

```text
index.html                 HTML başlangıcı
src/app/                   Router, sayfa yaşam döngüsü, gezinme kabuğu
src/core/                  Tipler, HTTP/JWT, DOM, ses/titreşim, Scope
src/features/auth/         Giriş, kayıt, doğrulama, parola ve Google
src/features/dashboard/    Gerçek profil ve oturum özeti
src/features/quiz/         Serbest, günlük, sonsuz ve bayrak oyunu
src/features/countries/    Katalog, sözlük, detay, Canvas dünya haritası
src/features/mistakes/     Kişisel hata defteri
src/features/profile/      Profil, avatar, ayarlar, maç geçmişi
src/features/leaderboard/  Kategori ve kupa ligi
src/features/conquest/     Yerel pratik/bot oyun kuralları ve ekranı
src/features/multiplayer/  Düello/fetih REST, STOMP, oda/lobi/oyun/sonuç
src/styles/                Tema tokenları, temel stil, yerleşim, bileşenler
public/assets/             195 ülke, ISO, harita, bayrak/avatar/ses
```

`features` modülleri ortak `core` altyapısını kullanır. Scope sayfa değişiminde timer/abonelik/görsel URL kaynaklarını temizler. REST yanıtları ve WebSocket oda durumu sunucuya aittir; skorlar istemcide uydurulmaz. Yerel fetih kuralları ayrı saf modeldedir. Misafir, admin ve moderatör yoktur; oda rolleri HOST/PARTICIPANT'tır.

## Çalıştırma

Node 24+, Java 21 ve Maven gerekir. Backend DB/JWT/SMTP ortamını mevcut proje yapılandırmasına göre hazırla. Bu klasörde:

```sh
npm ci
npm start
```

Maven TypeScript denetimini ve Vite üretim derlemesini çalıştırır, `dist` çıktısını JAR içinde `static/web` olarak paketler. Varsayılan adres `http://localhost:8081/web/` olur. Uygulama API ve WebSocket için aynı origin'i kullanır.

Arayüzü hızlı geliştirmek için backend çalışırken başka terminalde `npm run dev` kullan. Vite `/api` ve `/ws` isteklerini `127.0.0.1:8081` adresine yönlendirir. Proxy hedefi `vite.config.ts` içindedir. Üretim çıktısı için `npm run build` çalıştır; `dist` üretilen çıktıdır, Git'e eklenmez.

## Oturum ve Google

JWT yalnız açık sekmenin `sessionStorage` alanında saklanır; yenileme korunur, sekme kapatılınca tarayıcı oturumu sona erer. Çıkış sunucu tokenını iptal eder. Kayıp yazma yanıtı otomatik POST tekrarına dönüşmez; quiz güncel durumu GET resume ile alınır. Aktif oda kaydı kullanıcıya bağlıdır ve backend erişim kontrolünün yerine geçmez.

Google düğmesi için `.env.example` örneğinden `.env.local` oluşturup public Web OAuth client ID değerini `VITE_GOOGLE_CLIENT_ID` olarak ver ve yeniden derle. Backend `AUTH_GOOGLE_CLIENT_IDS` allowlist'inde aynı ID bulunmalı; Google Console JavaScript origin'i uygulama adresi olmalıdır. Client secret tarayıcıya konmaz. Docker Compose derlemesinde `deploy/.env` içindeki `GOOGLE_WEB_CLIENT_ID` build arg olarak kullanılır. Gerçek Google oturum testi kullanıcı kararıyla bekletilmiştir.

## Testler

Web testlerinin tümü backend modülündeki DunyaUlkeleri/src/test/java altında JUnit/Selenium olarak tutulur. Ders ZIP'lerinde olmayan Node test runner ve Python unittest paketleri kaldırıldı. Bu pakette test klasörü veya test script'i bulunmaz. Komut ve ortam bilgileri [merkezi test rehberinde](../docs/testing/README.md), sonuçlar [YDG kabul kaydında](../docs/testing/21-ydg-web-acceptance.md) bulunur.

## Varlıklar

Ülke/ISO, avatar, ses, ikon ve Natural Earth tabanlı sadeleştirilmiş GeoJSON mevcut Flutter varlıklarından alınmıştır. Büyük kaynak haritalar ve native platform/build klasörleri web'e kopyalanmaz. Bayrak SVG'leri mevcut `flag` 7.0.2 paketinin 4:3 setinden gelir; BSD lisansı `public/assets/flags/LICENSE` içinde korunur.
