# Bağlayıcı ürün ve davranış temeli

## Ürün ve yapı

Dünya Pusulası: Türkçe ülke/başkent/bayrak öğrenme ve harita üzerinde yarışma uygulaması. Flutter klasörü dunya_ulkeleri_flutter, Java modülü DunyaUlkeleri, Java paketi com.gunes.DunyaUlkeleri. Hesap açma/oturum olmadan korumalı içerik açılmaz. Misafir endpoint'i yalnız kaldırıldığını bildiren 404 yanıtıdır. Hesap genelinde tek normal kullanıcı vardır; çoklu rol oyun odasında HOST/PARTICIPANT'tır. Bu kapsam öğrenci tarafından kabul edilmiştir; öğretmen onayı varsayılmaz.

MainScreen tembel yüklenen IndexedStack ve beş alt sekme içerir: DashboardScreen, HomeScreen, WorldMapScreen, LeaderboardScreen, ProfileScreen. Sıra Anasayfa/Oyun/Harita/Sıralama/Profil. Diğer ekranlar bu kabuktan veya giriş akışından açılır. Profilde geri oku Anasayfa sekmesine dönebilir; her ekranı ayrı root Navigator sanma. Güncel UI kaynağı tema ve screens.json'dur; geçmişteki reddedilmiş yeni tasarım prototipleri kullanılmaz.

## Sabit veri ve şema

15 uygulama tablosu: users, question, game_session, session_asked_questions, user_category_scores, user_mistakes, duel_sessions, duel_players, duel_rounds, duel_round_options, duel_answers, conquest_sessions, conquest_players, conquest_rounds, conquest_country_claims. Flyway history sayılmaz. data-model.md, table-crud.md, migrations ve contracts.json/entity_declarations birlikte alanları ve ilişkileri tanımlar. question seed'i 195 ülkedir. users boş başlar; örnek gerçek kullanıcı/parola veya üretim verisi yoktur.

V1 mevcut kullanıcı/soru şemasının bootstrap'ı; V2 PostgreSQL ülke seed'i; V3 çok oyunculu tablolar. JPA eski altı tabloyu tamamlayan alan/koleksiyon eşlemelerini yapar, mevcut baseline ddl-auto=update'dir. Dokuz oyun tablosunu JDBC ile işlemsel yönet. Metadata text, ilişkilendirilmiş oyuncu/tur/şık/cevap/ülke sahipliğini ikinci kez kopyalamasın. CAS version, tek oda nesnesi/kilit, başarısız kayıtta rollback, tek sonuç uygulama ve kararlı kullanıcı kilit sırası gereklidir. Tek backend örneği hedeflenir, çoklu örnek desteği iddia edilmez.

## Auth ve hesap

E-posta/kullanıcı adı benzersiz; parola BCrypt. Kayıt parolası null/boş/yalnız boşluk olamaz, minimum 6 karakter. Altı haneli rastgele kod, 10 dakika, 5 hatalı deneme; doğrulama ve reset başarılı olduğunda ilgili kod temizlenir. Doğrulanmamış kullanıcı girişte 403 alır. Forgot-password tanınmayan kullanıcı için de aynı genel başarılı mesajı verir. Reset kullanıcı adı veya e-posta kabul eder; yeni parola eski JWT'yi iptal eder.

JWT kullanıcı adı ve aktif token kimliği taşır. Her REST/STOMP işleminde veritabanındaki aktif oturum doğrulanır; yeni giriş eskisini, logout mevcut oturumu iptal eder; eski token'la gecikmiş logout yeni girişi iptal etmez. AuthProvider güvenli depolama kullanır. API hata zarfı contracts.json/error_envelope'dur; doğrulama 400, auth 401, yetki 403, bulunamayan 404, durum çakışması 409, limit 429. Hata iletisi Türkçe; token/sır/log kişisel veri sızıntısı yok.

Kullanıcı adı güncelleme en az 3/en çok 20 karakter, trim ve benzersizlik; yeni kullanıcı adı ve JWT yanıtı aktif istemci oturumuna yazılır. UserService eski token'lı bir isteğin gecikmiş 401'ini aldığında yeni oturumu kapatmaz. Mevcut token 401 alırsa tek çıkış/yönlendirme yapılır, başarısız yazma hata olarak kalır. Fotoğraf üst sınırı 2 MiB; JPEG/PNG/WebP doğrulama, kendi fotoğrafını yükleme/okuma/temizleme, hazır avatar seçince custom bytes temizliği. Public isim/fotoğraf görünürlüğü izinleri ayrı; fotoğraf için isim izni önkoşuldur. Hesap silme yalnız kişinin hesabını siler, diğer oyuncunun maç geçmişini anonim kimlikle korur.

## Tek kişilik oyun

API modları COUNTRY_TO_CAPITAL, CAPITAL_TO_COUNTRY, MIXED, FLAG_TO_COUNTRY ve ENDLESS; kategori kıta veya Dünya, günlük özel kategori DailyChallenge. Doğru cevap sunucuda doğrulanır; lastCorrectAnswer/lastAnswerCorrect cevap sonrası geri bildirim alanlarıdır. countryName alanı katalogdaki tam Türkçe ülke adını taşır; FLAG_TO_COUNTRY bayrak çizimi bu adla katalogdan ISO bulur, alanı ISO kodu olarak yeniden yorumlama. CAPITAL_TO_COUNTRY sorusunda questionText başkenti belirtir; countryName boş bırakılabilir. Mevcut bayrak görseli lookup verisi tam bir istemci tarafı anti-cheat gizliliği garantisi değildir. Dört farklı şık, doğru şık bir kez; bayrak modu ISO/ülke bilgisiyle görsel soru. Yeni oyunda eski yarım oturum terk edilmiş olarak bitirilir; sahiplik sunucuda kontrol edilir.

Normal oyun 3 can, ENDLESS 1 can ve ilk yanlışta bitiş. Normal yanlış can azaltır, hata defterine kaydeder; doğru yanıt puan kazandırır ve sorulmuşlar kümesine eklenir. Puan = clamp(round(2000/max(0.1,süreSaniye)),200,2000). Örnekler: 0.1→2000, 1→2000, 2→1000, 10→200, 100→200. Sunucu süresinden 500ms tolerans düşülür; client süresi 3 saniyeden fazla avantaj yaratıyorsa sunucu süresi kullanılır. 100ms'den hızlı spam yanıtı reddedilir. ENDLESS soru havuzu tükendiğinde yeniden kullanılabilir; sıradan oyunda veri bitişi doğru işlenir.

DailyChallenge günde tek başlatma hakkını başlangıçta tüketir; ikinci başlatma 409/DAILY_ALREADY_PLAYED. CountryName sıralı katalog Java Random(LocalDate.toEpochDay) ile karıştırılarak ilk 10 soru, tüm hesaplarda aynı tarih için aynı sıradır. Yanlışlar canı bitirip görevi kesmez; 10 yanıt tamamlanır. Seri dün oynandıysa artar, arada gün varsa 1 olur. Eski tarihin günlük oturumuna ertesi gün devam edilmez. Kategori/mod rekoru, max seri/oyun sayısı/ustalık ve yanlışlar merkezi saklanır. Resume yoksa 204; varsa aynı soru/şık/can/skor. İstek yanıtı kaybolursa start/answer POST tekrar edilmez; yeni soru geldiği GET resume ile doğrulanana kadar giriş kilitli, belirsizlik cihazda saklıdır. Sonuç başlığı backend metninin kelimelerine göre belirlenmez: finished/soru sayısı/can ve günlük bilgisi kullanılır.

## Düello ve fetih

REST create/join/quick-match/read/access/leave; STOMP yolları ve DTO alanları contracts.json ile aynı. Ws endpoint ve konu önekleri routing.json'da. Kimlik gövde username'inden değil JWT'den; kullanıcı/oda/playerId eşleşmesi, somut topic aboneliği, wildcard ve doğrudan topic publish reddi. HOST tüm oda izinleri; PARTICIPANT read/answer/ready/leave. Düello iki oyuncu eşleşince otomatik başlar; fetihte hazır koşulu ve host başlatması gerekir. Sahip ayrılınca uygun bekleyen oyuncuya devir sunucuda yapılır.

Düelloda soru başına 20 saniye; oyuncu turda bir yanıt, ilk doğruya +1 ve tur kilidi. İkisi de yanlış veya timeout turu sonlandırır; 900ms geçiş; maksimum tur kategori havuzu ve session ayarıyla sınırlı. Bot zorluğu EASY doğru olasılığı .45 / 2400–8200ms, MEDIUM .65 / 1200–5500ms, HARD .90 / 650–2200ms. Şıklar aynı sırayla geri yüklenir, istemci zamanı skoru manipüle edemez.

Fetihte oynanabilir ISO havuzu kıta/filtreden çıkar, her ülkenin tek sahibi/rengi vardır. Her tur 3 can; yanlış -1 can, doğruya +1 skor/+1 fetih, sahiplik kaydı ve 900ms geçiş. Tüm oyuncuların canı biterse ülke atlanabilir; sıradaki turda canlar yenilenir. Ülke havuzu bittiğinde sonuç tek kez uygulanır. Host pause/resume; katılımcının lobiye dönüşü ortak oyunu durdurmaz. Uygulama/sunucu açılışında oda, rol, skor, ülke renkleri ve zamanlayıcı geri kurulur; bağlantı durumu eski bağlı kabul edilmez.

Yerel pratikte hedef ülkeye haritada dokunulur; Okyanusya 14 ülke örnek kabulüdür. Yerel bot fetih zorluğu düello botundan farklıdır: EASY doğru .30, ilk 4200–6200/retry 5200–8200ms; MEDIUM .55, 2400–3900/2700–4300ms; HARD .75,1000–2100/900–1700ms. Timer'lar dispose/yeni oyun/bitir ile iptal olur. Sayısal varsayılanlar rule-constants.json ve DTO başlangıç değerleriyle birlikte uygulanır.

Lig eşikleri Bronz 0/Gümüş 1000/Altın 2000/Platin 3000/Elmas 4000/Usta 5000. Temel kazanma 30/kaybetme 20, kupa tabanı 0; aylık çarpan .8, ilk sezonda korunma, ay atlamasında üs kadar düşüş. swing=clamp(Java tamsayı bölme((kaybeden-kazanan)/250),-10,10); kazanma faktörleri 1/.97/.94/.91/.88/.85. gain=clamp(round(baseWin*faktör)+swing,1,baseWin+10); loss=clamp(baseLoss+swing,1,baseLoss+10). Sonuç aynı maç için iki defa uygulanmaz; beraberlik/silinmiş/bot/uygun olmayan hesap kuralları korunur, yeni ekonomi icat edilmez.

## Öğrenme ve profil

195 ülke sözlüğü: arama/kıta filtresi/liste→detay; ülke/başkent/kıta/bayrak/harita konumu. Dünya haritası gerçek GeoJSON geometrileri, ISO alias eşlemesi ve representative point; viewport/RNG/data nesnesi her Provider tick'inde yeniden yaratılmaz. Hata defteri kendi yanlışlarını ve silmeyi sunar. Sıralama kategori/mod ve kupa ligi; isim/fotoğraf gizliliği. Profil toplam ustalık, kategori rekoru, günlük seri ve lig; çevrim içi geçmiş en yeni 100, aktif üyelikte devam, bitmişte devam yok. Ayarlar ses/titreşim, görünürlük izinleri, gizlilik ve SİL onaylı hesap silme.

## Açık mobil protokol ayrıntıları

Düello seçimleri COUNTRY_TO_CAPITAL, CAPITAL_TO_COUNTRY ve MIXED ile sınırlıdır; bayrak modu tek kişilik oyuna aittir. Düelloya yeni bayrak alanı veya emoji protokolü ekleme. Uygulama seviyesinde STOMP hataları /topic/duel/{sessionId}/errors ve /topic/conquest/{sessionId}/errors konularında sırasıyla DuelErrorDto(code,message) ve ConquestErrorDto(code,message) taşır. Üyelik/oturum abonelik denetimleri state konularıyla aynıdır; /user öneki ayrı bir hata kuyruğu olduğu anlamına gelmez.
