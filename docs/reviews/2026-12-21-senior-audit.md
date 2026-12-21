> Tarihsel kayıt: güncel test yerleşimi [test rehberinde](../testing/README.md), yalnız Flutter/backend geliştirme dizisi [PDD içinde](../pdd/README.md) tutulur. Eski aşama sayıları ve sonuçlar kayıt tarihine aittir.

# Dünya Pusulası — kıdemli geliştirici incelemesi

Tarih: 21 Aralık 2026. Sonraki dosya/kullanılmayan kod temizliği [yapı rehberinde](../project-structure.md) kayıtlıdır; aşağıdaki bulgular inceleme anını anlatır. Kapsam: mevcut çalışma ağacındaki Flutter, TypeScript web, Java API, veri modeli, CI/deploy ve iki dersin kaynak duyuruları. Uygulama kaynakları değiştirilmedi, dosya silinmedi, commit/push/deploy yapılmadı. Bu belge inceleme kaydıdır; bulguların giderildiği anlamına gelmez.

Öncelik: P1 teslim/üretim öncesi, P2 takip eden doğruluk ve güvenlik işleri, P3 bakım/temizlik. “Yerelde doğrulandı” gerçek proje koduyla izole işlev kontrolünü; “kod incelemesi” kaynakta saptanan durumu belirtir. Yeni bir güvenlik sızma testi veya canlı sunucu denetimi yapılmadı.

## Öncelikli bulgular

### F01 — P1 / Güvenlik: doğrulama ve reset kodları birbirinin süre kontrolünü bozuyor

Kanıt: [UserCodeServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserCodeServiceImpl.java), satır 29, 38, 53, 76–88; [AuthServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/AuthServiceImpl.java), satır 91–105 ve 135–161.

İki ayrı kod tek `codeGenerationTime` ve `failedAttemptCount` kullanıyor. `clearVerificationCode` reset kodunu bırakırken ortak zamanı null yapıyor. `validateActiveCode`, zaman null olduğunda süre kontrolünü geçiyor. Tersi yönde temizleme de aynı soruna sahip. Böylece diğer amaç için açık kalan kod zaman sınırını kaybedebiliyor. Ayrıca yeni bir amaç için kod üretmek diğer kodun süresini/sayacını da yeniliyor.

Yerelde doğrulandı: gerçek User ve UserCodeServiceImpl sınıflarıyla reset kodu korundu, doğrulama temizlenince zaman null oldu ve validator bu durumu kabul etti. Kod tahmini, gerçek hesap veya canlı istek kullanılmadı.

Düzeltme: amaç başına süre/sayaç/iptal durumunu ayır; aktif kodun zaman bilgisi yoksa reddet. İki kodun aynı anda varlığı, birbirinin temizlenmesi ve süresi dolan kodun yeniden geçerli hâle gelmemesi için regresyon ekle. Mevcut beş deneme/10 dakika koruması var; sorun bu kontrollerin ortak durum alanlarıdır.

### F02 — P1 / Ödev-PDD: yeniden üretim talimatı gerçek CI ile çelişiyor

Kanıt: 20-ci-dagitim.md (önceki kapsam kaydı), satır 18; [ci-contract.json](../../DunyaUlkeleri/src/test/resources/ci-contract.json); [ci.yml](../../.github/workflows/ci.yml), satır 231. Prompt Flutter analyze/test işini zorunlu tutup beş test kapısı diyor; mevcut sözleşme ve workflow dört test aşaması kullanıyor. Flutter testleri kullanıcı kararıyla kaldırılmış durumda.

[README.md](../../README.md), satır 9–10 oturumu yalnız bellekte tarif ediyor; web artık sessionStorage kullanıyor. Satır 21–34 kaldırılan Flutter/Python testlerini ve bunların CI'da çalışmasını anlatıyor. [16-role-acceptance.md](../architecture/16-role-acceptance.md), satır 18 silinmiş `conquest_lobby_roles_test.dart` dosyasını güncel kanıt olarak gösteriyor.

Etki: aynı prompt sırası farklı test yapısı üretebilir; teslimde olmayan testler kanıt gibi sunulabilir. Paket doğrulayıcısının geçmesi bu anlamsal çelişkiyi yakalamıyor.

Düzeltme: güncel kaynak olan 20/21/22 numaralı kayıtlar, kök README, rol kanıtı, prompt 20 ve CI sözleşmesini hizala; sonra manifest/ZIP'i yeniden üret. Tarihli tarihçe kayıtları korunmalı. Prompt-CI iş kümesi eşitliğini doğrulayan kontrol ekle. Bağımsız AI yeniden üretimi hâlâ çalıştırılmadı.

### F03 — P2 / Doğruluk: eski web işlemi yeni sayfanın kilidini açabiliyor

Kanıt: [dom.ts](../../dunya_ulkeleri_web/src/core/dom.ts), satır 26–50; [router.ts](../../dunya_ulkeleri_web/src/app/router.ts), satır 30.

`run` ortak main elemanındaki busy bayrağını kullanıyor. Navigasyon aynı elemanı yeni sayfa için sıfırlıyor. Önceki sayfanın await işlemi tamamlanınca finally yeni işlem sürerken busy=false yazabiliyor; eski başarı/hata mesajı da yeni sayfanın durumunu değiştirebiliyor.

Yerelde doğrulandı: gerçek run fonksiyonuyla iki ertelenmiş işlem ve router'ın elemanı yeniden kullanması modellenince, ikinci işlem bitmeden kilit false oldu.

Düzeltme: işlem kimliği ve sayfa Scope/generation kontrolü kullan; eski işlem yalnız kendi kilidini ve kendi mesaj alanını değiştirsin. Sayfa değişiminde bekleyen istek senaryosunu test et.

### F04 — P2 / Doğruluk: geciken oda yanıtı başka hesaba yazılabiliyor

Kanıt: [multiplayer/store.ts](../../dunya_ulkeleri_web/src/features/multiplayer/store.ts), satır 70–80; [active-match.ts](../../dunya_ulkeleri_web/src/features/multiplayer/active-match.ts).

createRoom/joinRoom isteğinden sonra kullanıcı adı yeniden okunuyor. Bu arada oturum değişirse eski hesabın oda cevabı yeni kullanıcı adıyla kaydedilebiliyor. Quiz store'daki generation koruması burada yok.

Yerelde doğrulandı: gerçek store ile ertelenmiş fetch yanıtı, çıkış ve yeni oturum sonrasında önceki oda kimliği yeni hesap adına kaydedildi. Backend oda yetkisi ayrıca mevcut; bu kontrol başka hesabın odaya erişebildiğini kanıtlamıyor. Sorun istemci durumunun hesaplar arasında karışmasıdır.

Düzeltme: istek başındaki kullanıcı/oturum kimliğini yakala; yanıt sırasında hâlâ aynı oturum olduğunu doğrulamadan depolama, navigasyon veya mevcut oda bağlantısını değiştirme.

### F05 — P2 / Veri bütünlüğü: tek oyunculu oyun mutasyonlarında eşzamanlılık koruması eksik

Kanıt: [GameAnswerService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameAnswerService.java), satır 41 ve 77; [GameSession.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/GameSession.java); [GameSessionRepository.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/GameSessionRepository.java); [GameServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameServiceImpl.java), startGame.

Oturum normal findById ile okunuyor; entity'de version, sorguda yazma kilidi yok. İki eşzamanlı cevap aynı eski soruyu/bitmemiş durumu okuyabilir. Start/daily mutasyonlarında da kullanıcıya göre serileştirme yok. İstemcide çift tıklama kilidi ve sunucudaki 100ms kontrolü, eşzamanlı transaction'ları tekilleştirmez. Skor/can/istatistik kaybı veya tekrar finalizasyon riski var.

Durum: kod incelemesi; bu tur iki paralel PostgreSQL isteğiyle yeniden üretilmedi. Düzeltme: kullanıcı/oyun mutasyon sınırını kilit veya optimistic version ile belirle, soru sürümünü doğrula ve finalizasyonu tekilleştir. İki eşzamanlı cevap ve iki günlük başlangıç için gerçek DB testi ekle. Auth kodlarının sayaç artırımı da kilitsiz findByEmail okuması kullandığından aynı açıdan sınanmalı.

### F06 — P2 / Tekrarlanabilirlik: tam şema Flyway tarafından yönetilmiyor

Kanıt: [application.properties](../../DunyaUlkeleri/src/main/resources/application.properties), satır 18–21; [V1__users_bootstrap.sql](../../DunyaUlkeleri/src/main/resources/db/migration/common/V1__users_bootstrap.sql), ilk iki satır; common V3 ve JPA entity tanımları.

Migration dosyalarında 11 CREATE TABLE var; 15 uygulama tablosunun kalanları ve eski users alanları Hibernate update ile tamamlanıyor. V1 açıklaması da bu bağımlılığı açıkça söylüyor. Üretimde ddl-auto=update ve SQL logu açık. Şema geçmişi, yetki sınırları ve sıfırdan kurulum bütünüyle migration'a bağlı değil.

Düzeltme: mevcut veriyi koruyan ileri migration'larla bütün şemayı kapsa; boş DB ve mevcut DB yükseltmesini doğruladıktan sonra üretimde validate ve kapalı SQL loguna geç. Eksik migration'lar yazılmadan yalnız validate ayarını değiştirmek açılışı bozabilir.

### F07 — P2 / Girdi güvenliği: avatar içeriği doğrulanmıyor, moderasyon çağrılmıyor

Kanıt: [UserServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserServiceImpl.java), satır 148–175; `OpenAiImageModerationService.java` (sonraki temizlikte kaldırıldı), satır 33.

Boyut ve beyan edilen MIME türü sınırı var; gerçek görüntü çözümleme/format/boyut kontrolü yok. Byte dizisi doğrudan saklanıyor. moderateProfileImage için uygulama kaynaklarında çağrı bulunmadı; yalnız servis tanımı ve implementasyonu var. OPENAI_API_KEY verilmesi mevcut yükleme akışında moderasyonun çalıştığını göstermiyor.

Düzeltme: izinli görüntüyü sunucuda okuyup boyut sınırlarıyla doğrula, desteklenen biçime yeniden kodla; bozuk içerik ve aşırı çözünürlük testleri ekle. Moderasyon ürün kapsamındaysa çağrıyı bağla; kapsamda değilse kullanılmayan entegrasyon ve ayarlarını birlikte kaldır. MIME doğrulaması tek başına dosya içerik doğrulaması sağlamaz. [OWASP dosya yükleme rehberi](https://cheatsheetseries.owasp.org/cheatsheets/File_Upload_Cheat_Sheet.html).

### F08 — P2 / Girdi doğruluğu: sunucu bazı seçim alanlarını sınırlandırmıyor

Kanıt: [UserServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserServiceImpl.java), satır 89–95; [GameServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameServiceImpl.java), startGame; [GameQuestionService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameQuestionService.java), satır 117–128.

Hazır avatar ID'si 1–15 aralığına göre doğrulanmadan kaydediliyor. Oyun modu serbest String; tanımsız değer karışık soru dalına düşüp oturumda kalabiliyor. Web formundaki seçenekler sunucu validasyonunun yerine geçmiyor.

Düzeltme: merkezi izinli değer/aralık kontrolü ve tutarlı 400 yanıtı; geçersiz avatar/mod için kalıcılık oluşmadığını doğrulayan testler.

### F09 — P2 / Sözleşme: salt okunur denilen oyun kurtarma zamanı değiştiriyor

Kanıt: [GameQuestionService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameQuestionService.java), satır 34–57; [GameAnswerService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameAnswerService.java), süre hesabı.

GET resume, lastQuestionTime'ı yenileyip oturumu kaydediyor. Böylece toparlama isteği puan hesabındaki zamanı etkiliyor. Kaynak yorumunda bu davranış bilinçli UX kararı olarak geçiyor; PDD/test adlarındaki “read-only recovery” ifadesiyle uyuşmuyor.

Düzeltme: kurtarmanın yalnız okuma mı, süreyi yeniden başlatma mı olduğunu iş kuralı olarak netleştir. Seçilen davranışın puan/tekrar çağrı etkisini test edip prompta yaz. İş kararı verilmeden mevcut UX davranışını tersine çevirme.

## Üretim güvenliği için ek işler

Bunlar yukarıdaki yerelde doğrulanmış hatalardan ayrı, kod/konfigürasyon incelemesine dayanan güçlendirme ve test ihtiyaçlarıdır:

- [CorsConfig.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/CorsConfig.java):16 ve WebSocketConfig geliştirme/IP/ngrok origin listesini tüm ortamlarda kullanıyor. Üretim origin politikasını yapılandırılabilir ve sınırlı yap.
- [Caddyfile](../../deploy/Caddyfile):2–7 otomatik HTTP yönlendirmesini kapatıyor. APP_ADDRESS açık HTTP verilirse ilk blok backend'i HTTP'den sunabilir. Canlı ortamın bu şekilde çalıştığı bu incelemede doğrulanmadı. Üretim için HTTP yönlendirme/ret politikasını ve HTTPS zorunluluğunu test et. CSP şu anda yalnız legal handler'da; web için Google girişini ve blob avatarları dikkate alan ayrı politika gerekiyor.
- [WebSocketConfig.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/config/WebSocketConfig.java):20 ve StompSessionAuthInterceptor gelen mesajları denetliyor. Token iptalinden sonra açık aboneliğin yalnız yayın alma davranışı için regresyon ekle; sunucuda oturum kapatma/outbound denetimi bu akışta görünmüyor. Bu tur canlı yayın sızıntısı testi yapılmadı.
- [profile/view.ts](../../dunya_ulkeleri_web/src/features/profile/view.ts):87 hesap silmede bearer oturumunu ve istemci SİL onayını kullanıyor. Kalıcı silme için sunucuda taze kimlik doğrulama değerlendirilmeli. [OWASP hassas işlemlerde yeniden kimlik doğrulama](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html#require-re-authentication-for-sensitive-features).
- [pom.xml](../../DunyaUlkeleri/pom.xml):8 Spring Boot 3.2.3 tabanı kullanıyor. Java bağımlılıkları için otomatik SCA/SBOM kapısı yok. Güncel destek ve uyumluluk kontrolüyle ayrı bir yükseltme işi planla; yalnız eski sürüm numarasından bu uygulamada kullanılabilir bir CVE bulunduğu sonucu çıkarılmadı. [Spring sürüm/destek kaynağı](https://spring.io/projects/spring-boot).
- [server-deploy.sh](../../deploy/server-deploy.sh):55 sağlık kapısı HTML 200 ve anonim API 401'e bakıyor. Güncel JS/CSS varlıkları, gerçek DB hazır olma durumu, dağıtılan sürüm kimliği ve WebSocket bağlantısı için dağıtım sonrası smoke kapsamı genişletilmeli.

Olumlu kontroller: parolalar BCrypt ile saklanıyor; REST token iptali kontrol ediliyor; oda üyeliği ve HOST/PARTICIPANT izinleri merkezi REST/STOMP kontrollerine bağlı; kullanıcı metinleri web'de escape ediliyor; geç eski 401 yeni oturumu silmiyor; otomatik POST tekrarı yapılmıyor. Anonim SockJS handshake izni, STOMP kimlik kontrolü incelenmeden açık olarak etiketlenmedi.

## Gereksiz/temizlenebilir içerik

Boyutlar yerel dosya ölçümüdür; APK veya tarayıcının ilk indirme boyutu değildir. Hiçbiri bu incelemede silinmedi.

| Yol | Yaklaşık MiB | Karar |
| --- | ---: | --- |
| dunya_ulkeleri_flutter/build | 1077,59 | Yeniden üretilebilir çıktı; önce gerekli APK/kanıtları ayır |
| .m2repo | 84,36 | Yerel Maven önbelleği; tekrar indirme gerekir |
| DunyaUlkeleri/target | 77,91 | Çıktı, JAR ve test kanıtları; raporları koruduktan sonra temizlenebilir |
| dunya_ulkeleri_web/node_modules | 66,88 | npm ci ile geri gelir |
| dunya_ulkeleri_web/dist | 5,85 | npm run build ile geri gelir; üretim derlemesinin girdisidir |
| %SystemDrive% | 0,94 | Projeyle ilgisiz Windows cache dosyaları, Git'te izlenmiyor |
| dunya_ulkeleri_flutter/android/build | 0,13 | Üretilmiş problems-report.html; ayrıca Git'te izleniyor |
| m2repo, _mvn_home, _mvn_repo, NVIDIA Corporation, Flutter .tmp | 0 | İncelemede boş bulunan klasörler |
| kaynak_kod.zip | 17,57 | Çalışma zamanında kullanılmayan kaynak kopyası; teslim arşiviyse tek güncel sürüm olarak ayrı tutulmalı |

İlk beş satır toplam yaklaşık 1,28 GiB. Bu klasörlerin çoğu zaten Git dışında. Tracked android/build HTML dosyası için ignore kuralı yeterli değil; kaynak kontrolünden ayrıca çıkarma gerekir. Docker context'i kök kaynak ZIP'ini ve docs içindeki teslim arşivlerini dışlamıyor; uygulama image'ına kopyalanmasalar da context aktarımında gereksizdir.

kaynak_kod.zip içinde Flutter .env dosyası var. Yalnız anahtar adları/değerin boşluk durumu incelendi: REST_COUNTRIES_API_KEY boş; diğer alanlar API adresi ve public Google client ID. Bu kontrolde gerçek özel anahtar/parola sızıntısı doğrulanmadı. Flutter .env ayrıca Git'te izleniyor ve asset olarak paketleniyor; gelecekte buraya sır konmaması için public yapılandırmayı örnek/üretim akışına ayır.

Kaynak temizliği adayları:

- Çağrılmayan ImageModerationService / ImageModerationResult / OpenAiImageModerationService zinciri. Ürün kararı verilerek bağlanmalı veya ayarlarıyla birlikte kaldırılmalı.
- UserRepository.findByIsGuestTrue() yalnız tanımda bulundu; kullanılan sayfalı misafir temizleme metodu farklıdır.
- Flutter pubspec.yaml:16 cupertino_icons için lib altında kullanım bulunmadı; küçük bir doğrudan bağımlılık temizliği adayıdır. Google web widget'ı, collection ve http_parser gerçekten kullanılıyor.
- REST_COUNTRIES_API_KEY boş ve lib içinde kullanılmıyor; eski yapılandırma girdisi.

Korunması gerekenler: iki istemcinin kaynakları, web tests/e2e ve tests/unit, Java src/test, docs/pdd/rebuild ve yeniden üretim ZIP'i, migration'lar, Maven wrapper, lock dosyaları ve gerçek harita/ülke varlıkları. Misafir girişi kaldırılmış olsa da eski hesap temizliği ve süreli legacy desteği veri/uyumluluk kararı olmadan topluca silinmemeli. Flutter web/iOS/Windows hedefleri isteğe bağlı kapsam kararıdır; otomatik olarak çöp sayılmadı.

## Mimari değerlendirme

Üç paketli yapı uygun: Java controller/service/repository backend; Flutter Provider + servisler + ekranlar; TypeScript app/core/features/styles. Web ve mobilin ayrı arayüzleri aynı API'yi tüketiyor. Yeni bir framework, mikroservis veya tüm klasörleri yeniden adlandırma ihtiyacı bulunmadı.

Üç kaynak kökünde boş dosya bulunmadı; basit boş sınıf taramasında aday çıkmadı. Bu, her sınıfın tüm yansıtmalı/DI kullanımlarının çözüldüğü iddiası değildir. Web kaynakları 300 satırın altında. Java'da DuelRoundScheduler 363 satır; Flutter'da 10 dosya 300'ün üzerinde, en büyük user.service.dart 373 satır. Salt satır sayısı için bölme yerine, değiştirilen sorumlulukları kademeli ayır. Flutter profilindeki part dosyaları da zamanla bağımsız widget'lara dönüştürülebilir.

Öncelikli mimari ihtiyaç, yeni klasörlerden çok oturum/işlem yaşam döngüsü, eşzamanlı veri bütünlüğü ve şema sahipliğidir.

## İki ödeve uygunluk

| İstenen | Mevcut durum | Kalan iş |
| --- | --- | --- |
| Flutter/Dart ve en az bir mobil platform | Kaynak ve Android hedefi var; analiz temiz | Teslim edilecek güncel APK ile temel cihaz demosunu kaydet |
| En az 15 anlamlı tablo | JPA + SQL toplamında 15 uygulama tablosu; önceki entegrasyon kanıtı var | Tam migration ve sıfırdan kurulum kapsamını tamamla; ilişkisel tabloları sırf temizlik için silme |
| En az 15 mobil ekran | lib/screens altında 23 *_screen.dart | Güncel gezinme/durum demosu |
| Remote backend, CRUD, oturum | Gerçek Spring/PostgreSQL, hesap ve oyun API'leri var | Bu çalışma ağacının güncel canlı SHA kabulü yapılmadı |
| Merkezi çoklu rol | HOST/PARTICIPANT REST/STOMP yetkileri var | Kullanıcının kabul ettiği kapsam korunur; yönetici/moderatör önerilmiyor. Bu karar hocanın ayrıca onayı olarak gösterilmez |
| PDD, sıralı prompt ve izlenebilirlik | 22 prompt, 43 ölçüt, girdiler/ZIP var | F02 çelişkileri ve bağımsız yeniden üretim karşılaştırması |
| Java + web | TypeScript web ve ortak Java API var | Güncel kodun GitHub/canlı teslim kanıtı |
| JUnit unit/integration | Önceki yerel XML: 55 + 23, sıfır hata/skip | Bu bulguların regresyonlarını ekle |
| Selenium web E2E | Önceki yerel XML: 25 başarılı senaryo | Sayfa/hesap değişimindeki geç yanıtlar ve eşzamanlı sunucu durumları |
| Gerçek LLM ajanı | Önceki JUnit 1 başarılı; normal ve kasıtlı hatalı backend raporları var | Aynı güncel teslim SHA'sında CI kanıtı |
| Sıralı CI, hata dağıtımı engeller | Workflow ve 11 yerel kapı/health kontrolü mevcut | Yeni web sürümü için güncel olumlu/negatif GitHub koşusu |
| Otomatik deploy ve doğrulama | Deploy/rollback betikleri var; eski sürüm canlı kanıtları tarihçede | Güncel sürüm için Docker build ve dağıtım sonrası kontroller |

Mobil otomasyon kullanıcı talebiyle kaldırıldı. YDG web testleri bunu yerine getirmek için kullanılıyor; Flutter işlevsel kabulünün kanıtı güncel cihaz demosu/manuel listedir. Gerçek Google hesabıyla giriş önceki kullanıcı kararıyla beklemede. Eski canlı başarı kayıtları güncel, henüz commit edilmemiş kodun dağıtım kanıtı olarak kullanılmamalı.

## Bu incelemede yapılan doğrulamalar

- Gerçek proje koduyla üç izole işlev kontrolü: F01 kod süresi, F03 sayfa kilidi ve F04 hesap değişirken geciken oda yanıtı doğrulandı. Bunlar veritabanı/canlı hesap kullanmadı; geçici araçlar çalışma alanı dışında üretildi.
- npm test: 19 başarılı. TypeScript noEmit: başarılı. Tam npm audit ve production-only audit: raporlanan bilinen açık 0. Bu sonuç yalnız npm envanteri/registry kapsamıdır; iş mantığı ve Java/Dart bağımlılık taraması değildir.
- Dart MCP analyze_files: No errors. Serena Java dil sunucusu başlatılamadığı için anlamsal Java çapraz referans incelemesi yerine kaynak okumaları yapıldı.
- CI/health Python: 11 başarılı. AI doğrulayıcı Python: 8 başarılı.
- PDD verify_package --project-root: PASS, 22 adım / 43 ölçüt / 57 paket girdisi. F02'nin varlığı, yapısal doğrulamanın anlamsal yeterlilik kanıtı olmadığını gösteriyor.
- Önceki Java 55 + 23, Selenium 25 ve gerçek LLM 1 XML raporları okundu; bu incelemede yeniden Maven/Selenium/LLM koşusu yapılmadı.
- Arşivlerin dosya listeleri ve yerel alan kullanımı incelendi; sır değerleri rapora veya çıktılarına yazılmadı.

## Uygulama sırası

1. F01 kod yaşam döngüsü ve amaçlar arası regresyonlar.
2. F03/F04 web yaşam döngüsü ve gecikmiş yanıt regresyonları; ardından F05 sunucu eşzamanlılığı.
3. F06 migration; F07/F08 yükleme ve giriş doğrulaması; üretim politikaları.
4. F02 dokümantasyon/prompt uyumu ve otomatik anlam kontrolü. Her düzeltmenin prompt/kod/test izini aynı değişiklikte güncelle.
5. Kanıtları ayırarak kontrollü cache/ölü kod temizliği, bağımlılıkları geri yükleme ve analiz.
6. İlgili testler, güncel mobil demo, PDD girdisinin ayrı proje karşılaştırması; yetkili teslim adımında commit/CI/canlı kontrolleri.

İnceleme sırasında güvenlik düzeltmesi uygulanmadı; bu sıra sonraki çalışma planıdır.
