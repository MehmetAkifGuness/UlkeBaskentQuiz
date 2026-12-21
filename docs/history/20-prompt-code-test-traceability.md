> Tarihsel kayıt: güncel test yerleşimi [test rehberinde](../testing/README.md), yalnız Flutter/backend geliştirme dizisi [PDD içinde](../pdd/README.md) tutulur. Eski aşama sayıları ve sonuçlar kayıt tarihine aittir.

# Prompt, kod ve test eşleştirmesi

Bu eşleştirme hocanın örneği üzerinden güncel uygulama ve web paketine bağlanmıştır. Kaynak/test kimlikleri sonradan eklenmiştir. Güncel testlerin tamamı DunyaUlkeleri/src/test ve DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e altındadır. Mobil ölçütler manuel kabul olarak tutulur.

[YDG web kabulü](../testing/21-ydg-web-acceptance.md), [sıralı promptlar](../pdd/rebuild/README.md) ve yapısal eşleştirme (önceki kapsam kaydı).

    python DunyaUlkeleri/tools/validate_pdd.py --project-root .

Bu komut bağlantı ve tanımları denetler. Gerçek test sonuçları ilgili çalıştırma raporlarında saklanır.

## PDD-00 — Ürünü, sınırları ve kabul matrisini kur

[Prompt](../pdd/rebuild/steps/00-urun-ve-kabul.md).

### AC-00.1

17 ödev ölçütü, 22 prompt ve kabul senaryoları tanımlı olmalıdır.

- [docs/pdd/rebuild/PDD-SPEC.md](../pdd/rebuild/PDD-SPEC.md)
- [docs/pdd/rebuild/sequence.json](../pdd/rebuild/sequence.json)
- [verify_package.py](../../DunyaUlkeleri/tools/validate_pdd.py) içindeki `verify` — Ölçüt, sıra, girdi ve senaryo bağlarının yapısal kontrolü.

Şartnameyi iki kaynak duyuruyla karşılaştır. Yeni üretimde verilen prompt, karar, çıktı ve gerçek test sonucunu REPLAY-LOG içine kaydet.

## PDD-01 — Sabit teknolojiyle iki istemci ve Java iskeleti

[Prompt](../pdd/rebuild/steps/01-altyapi.md).

### AC-01.1

Sabit Java/Spring Boot ve Flutter/Provider temeli normal giriş noktalarından çalışmalıdır.

- [DunyaUlkeleri/pom.xml](../../DunyaUlkeleri/pom.xml)
- [dunya_ulkeleri_flutter/pubspec.yaml](../../dunya_ulkeleri_flutter/pubspec.yaml)
- [dunya_ulkeleri_flutter/lib/main.dart](../../dunya_ulkeleri_flutter/lib/main.dart)

Java derlemesi, flutter pub get, flutter analyze ve Android APK açılışını çalıştır. SDK sürümlerini ve eksik dış ayarları kaydet. Sır/imzalama dosyalarının kaynaklara eklenmediğini incele.

## PDD-02 — 15 tabloyu, ülke kataloğunu ve varlıkları kur

[Prompt](../pdd/rebuild/steps/02-veri-ve-varliklar.md).

### AC-02.1

Şema Flyway history dışında 15 anlamlı tablo içermelidir.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/User.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/entity/User.java)
- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/MultiplayerJdbcSupport.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/MultiplayerJdbcSupport.java)
- [DunyaUlkeleri/src/main/resources/db/migration/common/V3__multiplayer_sessions.sql](../../DunyaUlkeleri/src/main/resources/db/migration/common/V3__multiplayer_sessions.sql)
- [MultiplayerApplicationIntegrationTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/MultiplayerApplicationIntegrationTest.java) içindeki `fifteenApplicationTablesAndRestRoomOwnershipAreEnforced` — 15 tablo sayısı ve oda sahipliği API kontrolü.

Gerçek PostgreSQL ile çalıştır. Eski veritabanının güncellenmesini ve FK/tekillikleri ayrıca doğrula.

### AC-02.2

195 ülke ve 26 varlık sabit içerikle sağlanmalıdır.

- [dunya_ulkeleri_flutter/lib/services/country_catalog_service.dart](../../dunya_ulkeleri_flutter/lib/services/country_catalog_service.dart)
- [dunya_ulkeleri_flutter/assets/countries/country_catalog.json](../../dunya_ulkeleri_flutter/assets/countries/country_catalog.json)
- [verify_package.py](../../DunyaUlkeleri/tools/validate_pdd.py) içindeki `verify` — Paket içindeki 195 ülke, 26 varlık ve SHA256 içerik kontrolü.

Yeni DB üzerinde seed kayıtlarını say ve ikinci başlangıçta çoğalmadığını doğrula.

## PDD-03 — Kayıt, JWT, Google ve merkezi güvenliği üret

[Prompt](../pdd/rebuild/steps/03-kimlik-ve-guvenlik.md).

### AC-03.1

Kayıt, doğrulama, reset ve logout oturum yaşam döngüsünü uygulamalıdır.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/AuthServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/AuthServiceImpl.java)
- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/JwtAuthenticationFilter.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/JwtAuthenticationFilter.java)
- [AuthLifecycleIntegrationTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/AuthLifecycleIntegrationTest.java) içindeki `registerVerifyResetAndLogoutEnforceTheCompleteSessionLifecycle` — E-posta taşıyıcısı test dublörüyle hesap akışı ve JWT iptali.
- [AuthLifecycleIntegrationTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/AuthLifecycleIntegrationTest.java) içindeki `invalidRegistrationPasswordIsRejectedBeforePersistence` — Null/boş/boşluk parolanın kayıt öncesi reddi.

Kod süresi/deneme limitini ve gerçek posta teslimini hesap kabul planıyla tamamla.

### AC-03.2

Google kimliği mevcut hesabı ilerlemesini koruyarak bağlamalıdır.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GoogleAuthService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GoogleAuthService.java)
- [GoogleAuthServiceTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/GoogleAuthServiceTest.java) içindeki `verifiedGoogleEmailLinksExistingAccountWithoutLosingProgress` — Doğrulayıcı test dublörüyle hesap bağlantısı ve ilerleme kontrolü.

Gerçek Google hesabıyla Android OAuth girişini doğrula. Kullanıcı bu manuel testi şimdilik bekletti.

## PDD-04 — Quiz, günlük görev, sonsuz ve devam motoru

[Prompt](../pdd/rebuild/steps/04-tek-kisilik-motor.md).

### AC-04.1

Bayrak sorusu ülkeyi sormalı ve resume aynı soru bilgisini korumalıdır.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameQuestionService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameQuestionService.java)
- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameServiceImpl.java)
- [FlagQuizIntegrationTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/FlagQuizIntegrationTest.java) içindeki `flagQuestionAndResumedQuestionAskForTheCountry` — Başlatılan ve devam edilen bayrak sorusunun metin/cevap kontrolü.

### AC-04.2

Günlük aynı tarihte aynı 10 soruyu vermeli, tekrar başlangıcı 409 ile reddetmelidir. Sonsuz ilk yanlışta bitmeli ve skor formüle uymalıdır.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DailyChallengeService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DailyChallengeService.java)
- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameAnswerService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/GameAnswerService.java)

Sabit tarih/RNG ile iki kullanıcıda günlük soru dizisini karşılaştır, ikinci başlangıçta 409 bekle. Sonsuz ilk yanlışı ve .1/1/2/10/100 saniyede 2000/2000/1000/200/200 puanı doğrula. Bu birleşik kural için özel otomatik test eşleştirilmedi.

## PDD-05 — Hesap CRUD, yanlışlar, lig ve geçmiş sorguları

[Prompt](../pdd/rebuild/steps/05-profil-ve-siralamalar.md).

### AC-05.1

İsim/avatar değişimi ve hesap silme güncel kullanıcı kimliğiyle uygulanmalıdır.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserServiceImpl.java)
- [AuthLifecycleIntegrationTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/AuthLifecycleIntegrationTest.java) içindeki `usernameAvatarAndAccountDeletionRespectTheNewSessionIdentity` — Yeni kimlikle profil, avatar ve silme akışı.
- [UserAccountDeletionTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/UserAccountDeletionTest.java) içindeki `deletingAnAccountKeepsOtherAccountsAndTheirGameData` — Başka kullanıcıların hesap/oyun verilerinin korunması.

### AC-05.2

Sıralama, yanlışlar ve geçmiş sorguları veri ve görünürlük izinlerine uymalıdır.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserProfileQueryServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/UserProfileQueryServiceImpl.java)
- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/LeaderboardServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/LeaderboardServiceImpl.java)
- [PublicIdentityInLeaderboardTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/PublicIdentityInLeaderboardTest.java) içindeki `categoryLeaderboardShowsViewerTheirOwnNameAndProtectsOtherPlayers` — Kategori sıralamasında kendi kimliğinin görünmesi ve diğer oyuncuların gizliliği.

Yanlış silme, kategori skorları, lig sınırları ve kendi geçmişine erişimi ayrı API senaryolarıyla tamamla.

## PDD-06 — Oda rolleri, JDBC kalıcılık ve STOMP protokolü

[Prompt](../pdd/rebuild/steps/06-oda-kalici-altyapi.md).

### AC-06.1

HOST oda kontrolünü yapabilmeli, PARTICIPANT yetkisini yükseltememelidir.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/RoomAccessService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/RoomAccessService.java)
- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/StompSessionAuthInterceptor.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/security/StompSessionAuthInterceptor.java)
- [RoomRoleTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/RoomRoleTest.java) içindeki `participantCanPlayButCannotControlOtherPlayersGame` — Katılımcı izin kümesi.
- [StompSessionAuthInterceptorTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/security/StompSessionAuthInterceptorTest.java) içindeki `authenticatedPlayerCannotSendAsAnotherPlayerOrSubscribeToTheirRoom` — Sahte oyuncu kimliği ve başka odaya abonelik reddi.

### AC-06.2

Eski version yazısı reddedilmeli, sonuç ve skor tek transaction içinde bir kez uygulanmalıdır.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/MultiplayerJdbcSupport.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/repository/persistence/MultiplayerJdbcSupport.java)
- [MultiplayerPersistenceTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/repository/MultiplayerPersistenceTest.java) içindeki `staleDuelWriteIsRejectedWithoutOverwritingScores` — CAS çatışmasında eski yazının skoru ezmemesi.
- [MultiplayerPersistenceTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/repository/MultiplayerPersistenceTest.java) içindeki `finishedResultAndScoresAreCommittedOnceAndRollbackTogetherOnFailure` — Tek sonuç uygulama ve hata halinde rollback.

## PDD-07 — Online/bot düello motoru

[Prompt](../pdd/rebuild/steps/07-duello-motoru.md).

### AC-07.1

Düello motoru tur, şık, cevap kilidi, süre, bot ve sonucu yönetmeli ve kaydı geri yüklemelidir.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelGameServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelGameServiceImpl.java)
- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelAnswerService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/DuelAnswerService.java)
- [MultiplayerPersistenceTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/repository/MultiplayerPersistenceTest.java) içindeki `duelReloadsPlayersPastRoundsOptionsAndAnswersWithDisconnectedPlayers` — Oyuncu/tur/şık/cevap ve bağlantı durumunun geri yüklenmesi.

İki istemcide oluştur/katıl/başlat/cevap/sonuç ve yeniden bağlantıyı çalıştır. 20 saniye ve bot zorluğunu sabit zaman/RNG ile doğrula.

## PDD-08 — Çevrim içi fetih motoru

[Prompt](../pdd/rebuild/steps/08-fetih-motoru.md).

### AC-08.1

Fetihte renkler farklı olmalı ve lobiye dönüş sonrası tekrar duraklatılabilmelidir.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPlayerColors.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPlayerColors.java)
- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPauseService.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPauseService.java)
- [ConquestPlayerColorsTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPlayerColorsTest.java) içindeki `pairedPlayersReceiveDifferentPaletteColors` — Oyuncu renklerinin farklılığı.
- [ConquestPauseServiceTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/service/impl/ConquestPauseServiceTest.java) içindeki `gameCanPauseAgainAfterReturningFromLobby` — Lobiye dönüş sonrası ikinci duraklatma.

### AC-08.2

Fetih ülke sahipliği, ready ve renk verisini saklamalı ve ortak sonuçla tamamlanmalıdır.

- [DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestGameServiceImpl.java](../../DunyaUlkeleri/src/main/java/com/gunes/DunyaUlkeleri/service/impl/ConquestGameServiceImpl.java)
- [MultiplayerPersistenceTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/repository/MultiplayerPersistenceTest.java) içindeki `conquestReloadsOwnershipColorsAndReadyStateAndDeletesAtomically` — Sahiplik/renk/ready geri yükleme ve atomik silme.

İki istemcide ülke/cevap/puan/sonuç, pause/resume ve sunucu yeniden başlangıcını tamamla.

## PDD-09 — Flutter tema, gezinme, servis ve oturum temelini üret

[Prompt](../pdd/rebuild/steps/09-flutter-temel.md).

### AC-09.1

Beş sekmeli kabuk doğru hedefi açmalı ve aktif maç kimliği geri yüklenmelidir.

- [dunya_ulkeleri_flutter/lib/screens/main_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/main_screen.dart)
- [dunya_ulkeleri_flutter/lib/services/active_match_store.dart](../../dunya_ulkeleri_flutter/lib/services/active_match_store.dart)
- [dunya_ulkeleri_flutter/lib/widgets/geo_bottom_nav.dart](../../dunya_ulkeleri_flutter/lib/widgets/geo_bottom_nav.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et. Tembel yüklenen ekranları, tema ve yükleme/hata/boş durumlarını 320/360/600/1024dp üzerinde kontrol et.

### AC-09.2

Eski 401 yeni oturumu kapatmamalı, güncel oturumun eşzamanlı 401 yanıtları tek çıkış yapmalıdır.

- [dunya_ulkeleri_flutter/lib/services/user.service.dart](../../dunya_ulkeleri_flutter/lib/services/user.service.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et.

## PDD-10 — Mobil giriş, kayıt, doğrulama ve sıfırlama UI

[Prompt](../pdd/rebuild/steps/10-flutter-kimlik.md).

### AC-10.1

Giriş/kayıt/doğrulama/sıfırlama ekranları gerçek auth API ile tamamlanmalıdır.

- [dunya_ulkeleri_flutter/lib/screens/login_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/login_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/register_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/register_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/verify_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/verify_screen.dart)
- [dunya_ulkeleri_flutter/lib/providers/auth_provider.dart](../../dunya_ulkeleri_flutter/lib/providers/auth_provider.dart)

Sentetik hesapla kayıt, yerel SMTP kodu, doğrulama, giriş, reset ve yeni girişi Android üzerinde çalıştır. Klavye, ağ hatası, bekleme ve yeniden göndermeyi kontrol et. Tam mobil akış için otomatik test eşleştirilmedi.

## PDD-11 — Dashboard ve oyun merkezini oluştur

[Prompt](../pdd/rebuild/steps/11-flutter-anasayfa.md).

### AC-11.1

Dashboard ve oyun merkezi kısayolları, günlük hak ve aktif oyun bilgisi gerçek durumdan gelmelidir.

- [dunya_ulkeleri_flutter/lib/screens/dashboard_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/dashboard_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/home_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/home_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/setup_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/setup_screen.dart)

Yeni, günlük hakkını kullanmış ve yarım oyunu olan hesapla tüm kart hedeflerini gez. Kategori/mod/kurulum ve geri dönüşü kontrol et. Küçük ekran, yükleme ve hata durumlarını doğrula. Bu ekranlara özel otomatik kabul testi eşleştirilmedi.

## PDD-12 — GameScreen ve tek kişilik oyun deneyimi

[Prompt](../pdd/rebuild/steps/12-flutter-oyun.md).

### AC-12.1

Günlük başarı oyun durumundan belirlenmeli ve mesaj metninden bağımsız olmalıdır.

- [dunya_ulkeleri_flutter/lib/screens/game_screen/game_over_impl.dart](../../dunya_ulkeleri_flutter/lib/screens/game_screen/game_over_impl.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et.

### AC-12.2

Bayrak görseli ve dört seçenek kompakt ekranda taşmamalıdır.

- [dunya_ulkeleri_flutter/lib/screens/game_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/game_screen.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et. 320/600/1024dp ve büyük metin ölçeğinde de kontrol et.

### AC-12.3

Belirsiz cevapta yeniden POST gönderilmemeli ve farklı soru okunana kadar giriş kilitli kalmalıdır.

- [dunya_ulkeleri_flutter/lib/providers/game_provider.dart](../../dunya_ulkeleri_flutter/lib/providers/game_provider.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et. Yeniden başlatmada belirsizlik kaydının korunduğunu gerçek API ile kontrol et.

## PDD-13 — Harita, sözlük, ülke detayı ve hata defteri

[Prompt](../pdd/rebuild/steps/13-flutter-ogrenme.md).

### AC-13.1

Harita ülke kataloğunu etiket taşması olmadan göstermelidir.

- [dunya_ulkeleri_flutter/lib/screens/world_map_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/world_map_screen.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et. Pan/zoom, ülke seçimi ve büyük metin ölçeğini Android üzerinde kontrol et.

### AC-13.2

Sözlük, ülke detayı ve hata defteri arama/detay/silme akışlarını sunmalıdır.

- [dunya_ulkeleri_flutter/lib/screens/dictionary_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/dictionary_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/country_detail_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/country_detail_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/mistake_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/mistake_screen.dart)

Türkçe arama, detay, boş sonuç/ağ hatası/tekrar deneme, kendi yanlışını silme ve yeniden açılışta kalıcılığı doğrula. Bu üç ekranın tam akışı için otomatik test eşleştirilmedi.

## PDD-14 — Düello giriş, canlı oyun ve sonuç UI

[Prompt](../pdd/rebuild/steps/14-flutter-duello.md).

### AC-14.1

Düello giriş/oyun/sonuç ekranları sunucu durumuyla ilerlemeli ve aktif maça dönebilmelidir.

- [dunya_ulkeleri_flutter/lib/screens/duel_entry_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/duel_entry_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/duel_game_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/duel_game_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/duel_result_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/duel_result_screen.dart)
- [dunya_ulkeleri_flutter/lib/providers/duel_provider.dart](../../dunya_ulkeleri_flutter/lib/providers/duel_provider.dart)

İki emülatörde oluştur/katıl/hızlı eşleşme/bot, skor/tur/cevap kilidi, bağlantı kaybı/geri dönüş ve sonuçtan yeniden oyunu çalıştır. Aktif maç deposu testi tam ekran akışını kapsamaz.

## PDD-15 — Pratik, bot ve online fetih ekranları

[Prompt](../pdd/rebuild/steps/15-flutter-fetih.md).

### AC-15.1

Fetih lobisinde hazır HOST başlatabilmeli ve PARTICIPANT başlatma/devam yapamamalıdır.

- [dunya_ulkeleri_flutter/lib/screens/conquest_online_lobby_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/conquest_online_lobby_screen.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et.

### AC-15.2

Fetih güncellemesinde haritanın temeli ve ekran konumu korunmalıdır.

- [dunya_ulkeleri_flutter/lib/screens/conquest_online_game_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/conquest_online_game_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/conquest_practice_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/conquest_practice_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/conquest_bot_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/conquest_bot_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/conquest_online_entry_screen.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et. Pratik/bot/çevrim içi tam maçı, kıta/bot zorluğu ve aktif maça dönüşü Android üzerinde kontrol et.

## PDD-16 — Profil, ayarlar, sıralama ve online geçmiş UI

[Prompt](../pdd/rebuild/steps/16-flutter-hesap.md).

### AC-16.1

Geçmiş hata sonrası tekrar denenmeli ve yalnız aktif maç devam ettirilebilmelidir.

- [dunya_ulkeleri_flutter/lib/screens/multiplayer_history_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/multiplayer_history_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/setup_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/setup_screen.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et.

### AC-16.2

Profil ve sıralama tercihleri korunmalı, fotoğraf ve hesap işlemleri kalıcı olmalıdır.

- [dunya_ulkeleri_flutter/lib/screens/profile_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/profile_screen.dart)
- [dunya_ulkeleri_flutter/lib/screens/leaderboard_screen.dart](../../dunya_ulkeleri_flutter/lib/screens/leaderboard_screen.dart)

Mobil otomatik test kaynakları kullanıcı talebiyle kaldırılmıştır. Bu ölçütü Android üzerinde manuel kontrol et. Android fotoğraf seç/yükle/yeniden aç/geri oku, hazır avatar, isim değişimi, ayarlar ve sentetik hesap SİL onayını çalıştır. Test bu akışların tümünü kapsamaz.

## PDD-17 — Aynı backend'e bağlı web istemcisi

Prompt (önceki kapsam kaydı).

### AC-17.1

Web kullanıcı akışı gerçek Java API ile çalışmalı ve çift dokunma tek cevap göndermelidir.

- [dunya_ulkeleri_web/src/features/quiz/view.ts](../../dunya_ulkeleri_web/src/features/quiz/view.ts)
- [dunya_ulkeleri_web/src/core/api.ts](../../dunya_ulkeleri_web/src/core/api.ts)
- [GeographyWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java) içindeki `realUserCanExplorePlaySeeProfileAndLogout` — Gerçek Chrome ile giriş/sözlük/oyun/profil/çıkış.
- [GeographyWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java) içindeki `rapidDoubleAnswerSubmitsOnlyOnce` — Hızlı çift tıklamada tek cevap.

- Kaynak `dunya_ulkeleri_web/src/features/conquest/local-state.ts`
- Kaynak `dunya_ulkeleri_web/src/features/multiplayer/store.ts`
- Test `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/MultiplayerWebE2ETest.java` içindeki `twoBrowsersJoinDuelExchangeAnswersAndRestoreAfterRefresh` — İki gerçek tarayıcıda düello cevap/yenileme/sonuç.
- Test `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/MultiplayerWebE2ETest.java` içindeki `conquestHostAndParticipantReadyStartScorePauseAndResumeOverWebSocket` — İki gerçek tarayıcıda host/participant hazır/start/skor/pause/resume ve harita örneği.
- Test `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/MultiplayerWebE2ETest.java` içindeki `botDuelStartsWithoutASecondHuman` — Bot düello gerçek backend ile başlar.
- Test `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/ExplorerWebE2ETest.java` içindeki `practiceAndBotConquestKeepTheirOwnScoreAndStopTimers` — Pratik/bot harita seçimi, skor, kıta ve durdurma.
- Test `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/ExplorerWebE2ETest.java` içindeki `dailyAndEndlessStartThroughTheirOwnControls` — Günlük ve sonsuz oyun gerçek ayrı kontrollerden başlar.

### AC-17.2

Geçersiz parola görünümü açmamalı ve kayıp cevap GET recovery ile kurtarılmalıdır.

- [dunya_ulkeleri_web/src/features/quiz/view.ts](../../dunya_ulkeleri_web/src/features/quiz/view.ts)
- [dunya_ulkeleri_web/src/core/api.ts](../../dunya_ulkeleri_web/src/core/api.ts)
- [GeographyWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java) içindeki `invalidPasswordKeepsProtectedViewsHidden` — Yanlış parolada korumalı görünümün kapalı kalması.
- [GeographyWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java) içindeki `lostAnswerResponseRequiresReadOnlyRecoveryNotReplay` — Kayıp cevabın yeniden POST olmadan kurtarılması.
- [api.test.mjs](../../DunyaUlkeleri/src/test/web/api.test.mjs) içindeki `known text endpoint accepts a committed non-JSON success response` — Silme sonrası metin yanıtı açıkça okunur. HTTP istemcisinin 8 Node birim testi vardır.

- Test `DunyaUlkeleri/src/test/web/quiz-session.test.mjs` içindeki `a late quiz response cannot restore the previous account after logout` — Geç oyun yanıtı çıkıştan sonra eski hesabı geri getiremez.

### AC-17.3

Web kayıt, e-posta kodu doğrulama ve şifre sıfırlama aynı Java auth API ile çalışır.

- [dunya_ulkeleri_web/src/features/auth/view.ts](../../dunya_ulkeleri_web/src/features/auth/view.ts)
- [dunya_ulkeleri_web/index.html](../../dunya_ulkeleri_web/index.html)
- [AccountWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AccountWebE2ETest.java) içindeki `browserRegistrationVerificationAndPasswordResetUseRealApis` — Gerçek Chrome ve PostgreSQL ile kayıt/doğrulama/reset, eski parola reddi ve yeni giriş. Posta taşıyıcısı test dublörüdür.
- [AccountWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AccountWebE2ETest.java) içindeki `wrongVerificationCodeKeepsProtectedPagesHidden` — Hatalı doğrulama kodunda korumalı sayfaların kapalı kalması.
- [AccountWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AccountWebE2ETest.java) içindeki `duplicateRegistrationDisplaysTheServerConflict` — Aynı kullanıcı için sunucu 409 yanıtının formda gösterilmesi.

Gerçek e-posta alıcısına teslimi SMTP kurulumu üzerinden ayrıca doğrula.

### AC-17.4

Web profil değişikliği yeni JWT ile sürer. Hesap silme kesin onay ister ve sonraki girişi reddeder.

- [dunya_ulkeleri_web/src/features/profile/view.ts](../../dunya_ulkeleri_web/src/features/profile/view.ts)
- [AccountWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AccountWebE2ETest.java) içindeki `renamePreservesTheNewSessionAndSurvivesAnotherLogin` — Tarayıcıdan isim değişimi, yeni oturumla sorgu ve tekrar giriş.
- [AccountWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AccountWebE2ETest.java) içindeki `accountDeletionRequiresExactConfirmationAndRevokesLogin` — Tam SİL onayı, kalıcı hesap silme ve eski hesabın giriş reddi.

- Kaynak `dunya_ulkeleri_web/src/features/profile/settings.ts`
- Test `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/ExplorerWebE2ETest.java` içindeki `settingsRequireNameConsentAndPersistPreferencesAndAvatar` — Görünürlük onay/iptal, ayar kalıcılığı ve avatar seçimi.
- Test `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/ExplorerWebE2ETest.java` içindeki `customPhotoUploadsDisplaysAndCanBeRemoved` — Fotoğraf upload/blob görüntüleme/silme ve yenileme.

### AC-17.5

Web hata defteri silme işlemi kalıcıdır ve diğer hesabı korur. Sıralama seçilen bölgeye göre API verisini gösterir.

- [dunya_ulkeleri_web/src/features/mistakes/view.ts](../../dunya_ulkeleri_web/src/features/mistakes/view.ts)
- [StudyWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/StudyWebE2ETest.java) içindeki `removingAMistakePersistsAndKeepsAnotherUsersRecord` — Gerçek veritabanında kendi yanlışını silme ve diğer kullanıcının kaydını koruma.
- [StudyWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/StudyWebE2ETest.java) içindeki `leaderboardLoadsTheSelectedCategoryAndItsEmptyState` — Bölge değişiminde API sorgusu ve boş sıralama durumu.

- Kaynak `dunya_ulkeleri_web/src/features/leaderboard/view.ts`

### AC-17.6

Web arayüzü ağ hatasında tekrar denemeyi ve boş aramayı sunar, dar tarayıcıda yatay taşma yapmaz.

- [dunya_ulkeleri_web/index.html](../../dunya_ulkeleri_web/index.html)
- [dunya_ulkeleri_web/src/styles/components.css](../../dunya_ulkeleri_web/src/styles/components.css)
- [StudyWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/StudyWebE2ETest.java) içindeki `dictionaryCanRetryNetworkFailureAndShowEmptySearch` — Bir ağ hatası sonrası başarılı GET tekrarı ve eşleşmeyen arama.
- [StudyWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/StudyWebE2ETest.java) içindeki `webPagesFitANarrowBrowserWithoutHorizontalOverflow` — 390px tarayıcıda sözlük/oyun/profil/hata defteri/sıralama yerleşimi.

## PDD-18 — JUnit ve Selenium kabul paketini kur

Prompt (önceki kapsam kaydı).

- Kaynak `dunya_ulkeleri_web/src/features/countries/world.ts`
- Test `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/ExplorerWebE2ETest.java` içindeki `mapShows195CountriesAndCountryDetailsAt360Pixels` — Gerçek 360px viewport, 195 ülke, bayrak/detay ve profil taşma denetimi.

### AC-18.1

Birim/entegrasyon/E2E profilleri ayrılmalı ve gerçek assertion hatası nonzero çıkmalıdır.

- [DunyaUlkeleri/pom.xml](../../DunyaUlkeleri/pom.xml)
- [DeploymentGateFailureTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/DeploymentGateFailureTest.java) içindeki `injectedTestFailureMustStopTheReleasePipeline` — Opt-in hata enjeksiyon fixture testi.

Profilleri ayrı çalıştır. Hata enjeksiyon özelliğinde nonzero bekle ve GitHub koşusunu kaydet. Fixture varlığı gerçek CI engelleme kanıtı değildir.

### AC-18.2

PostgreSQL ve Selenium web kabul senaryoları raporlanmalı ve kaynaklar temizlenmelidir.

- [DunyaUlkeleri/pom.xml](../../DunyaUlkeleri/pom.xml)
- [DunyaUlkeleri/src/test/resources/application-test.properties](../../DunyaUlkeleri/src/test/resources/application-test.properties)
- [MultiplayerPersistenceTest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/repository/MultiplayerPersistenceTest.java) içindeki `finishedResultAndScoresAreCommittedOnceAndRollbackTogetherOnFailure` — Persistence testinin transaction/rollback senaryosu. Tüm PostgreSQL kabulü ayrıca çalıştırılır.
- [GeographyWebE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/GeographyWebE2ETest.java) içindeki `profileTreatsHtmlInANameAsText` — Gerçek tarayıcıda HTML adının metin olarak gösterilmesi.

Gerçek PostgreSQL/Chrome ile tüm profilleri çalıştır. JUnit XML, hata görüntüleri ve fixture temizliğini doğrula.

## PDD-19 — Gerçek yerel LLM test ajanını üret

Prompt (önceki kapsam kaydı).

### AC-19.1

LLM planı şemaya ve zorunlu beklentilere uymalı, bozuk JSON/model yokluğu hata olmalıdır.

- [DunyaUlkeleri/tools/ai-test-agent/scenario_schema.py](../../DunyaUlkeleri/tools/ai-test-agent/scenario_schema.py)
- [DunyaUlkeleri/tools/ai-test-agent/llm_client.py](../../DunyaUlkeleri/tools/ai-test-agent/llm_client.py)
- [test_agent.py](../../DunyaUlkeleri/src/test/python/ai/test_agent.py) içindeki `test_model_is_required_and_invalid_json_is_failure` — Model yokluğu ve bozuk JSON reddi.
- [test_agent.py](../../DunyaUlkeleri/src/test/python/ai/test_agent.py) içindeki `test_model_cannot_weaken_the_required_http_expectation` — HTTP beklentisinin model tarafından gevşetilmesinin reddi.

### AC-19.2

Gerçek model plan üretmeli, runner API sonucunu sınamalı ve model analiz etmelidir.

- [DunyaUlkeleri/tools/ai-test-agent/agent.py](../../DunyaUlkeleri/tools/ai-test-agent/agent.py)
- [DunyaUlkeleri/tools/ai-test-agent/runner.py](../../DunyaUlkeleri/tools/ai-test-agent/runner.py)
- [AiAgentE2ETest.java](../../DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/AiAgentE2ETest.java) içindeki `realModelGeneratesRunsAndAnalyzesScenariosAndRejectsBrokenBackend` — Yerel LLM/gerçek backend ile ajan ve hatalı backend reddi.

Ollama/model kurulumuyla E2E çalıştır ve gerçek model/rapor çıktısını kaydet.

## PDD-20 — CI kapıları ve kontrollü dağıtımı tanımla

Prompt (önceki kapsam kaydı).

### AC-20.1

Push/PR işleri sıralı Java/web/AI testlerini uygulamalı, failure/skip dağıtımı engellemelidir.

- [.github/workflows/ci.yml](../../.github/workflows/ci.yml)
- [test_workflow.py](../../DunyaUlkeleri/src/test/python/ci/test_workflow.py) içindeki `test_ordered_stages_are_required` — İş bağımlılıklarının sırası.
- [test_workflow.py](../../DunyaUlkeleri/src/test/python/ci/test_workflow.py) içindeki `test_each_failed_or_skipped_gate_prevents_deploy` — Tanımlı failure/skip durumlarında dağıtım kapısı.

Gerçek başarılı/başarısız GitHub koşularının URL/SHA bilgilerini kaydet. Yerel YAML testi gerçek push koşusunun yerine geçmez.

- Test `DunyaUlkeleri/src/test/python/ci/test_workflow.py` içindeki `test_rebuild_ci_contract_matches_actual_workflow` — PDD CI sözleşmesi ve gerçek iş grafiği eşleşir.

### AC-20.2

Dağıtım web 200 ve korumalı API 401 kontrolünü yapmalı ve hatada geri dönmelidir.

- [deploy/server-deploy.sh](../../deploy/server-deploy.sh)
- [deploy/compose.yaml](../../deploy/compose.yaml)
- [test_deploy_health.py](../../DunyaUlkeleri/src/test/python/ci/test_deploy_health.py) içindeki `test_missing_web_blocks_release` — Web hatasında sağlık kapısının engellenmesi.
- [test_deploy_health.py](../../DunyaUlkeleri/src/test/python/ci/test_deploy_health.py) içindeki `test_rollback_can_verify_a_previous_api_only_release` — Eski API sürümüne dönüşte sağlık denetimi.

Yetkili ortamda test edilen SHA, DB yedeği, otomatik dağıtım ve gerçek rollback sonucunu doğrula.

## PDD-21 — Bütünleşik kabul ve benzerlik karşılaştırması

Prompt (önceki kapsam kaydı).

### AC-21.1

Prompt/ölçüt/kaynak/test bağı geçerli dosya ve gerçek test tanımlarını göstermelidir.

- docs/pdd/rebuild/reference/traceability.json (önceki kapsam kaydı)
- [verify_package.py](../../DunyaUlkeleri/tools/validate_pdd.py) içindeki `verify` — Paket yapısı ve --project-root ile gerçek kaynak/test tanımı kontrolü.

Kod incelemesinde assertionların kuralı gerçekten doğruladığını kontrol et. Bağlantı kontrolü test yürütme kanıtı değildir.

### AC-21.2

Yeni üretim tüm A01–A22 senaryolarıyla mevcut ürünle karşılaştırılmalıdır.

- docs/pdd/rebuild/reference/acceptance.json (önceki kapsam kaydı)
- [docs/pdd/rebuild/reference/screens.json](../pdd/rebuild/reference/screens.json)

Kaynak projeye erişimi olmayan ayrı AI oturumunda 00–21 dizisini uygula. Gerçek test raporlarını, aynı viewport/veriyle ekran görüntülerini ve replay logunu karşılaştır. Bağımsız yeniden üretim henüz yapılmadı.
