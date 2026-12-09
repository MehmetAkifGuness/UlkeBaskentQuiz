# Tablo → kullanıcı akışı → API → kalıcılık izi

Tarih: 9 Aralık 2026. Gereksinimler M-02/M-03/M-06, DB-01/DATA-01/CRUD-01. Bu matris kaynak koddan çıkarılmıştır; her satır için ayrı yönetim ekranı veya serbest CRUD API'si yoktur. Oyun geçmişi iş kuralıyla korunur.

Kısaltmalar: C oluşturma, R okuma, U güncelleme, D fiziksel silme; arşiv/aktiflik değişimi U'dur. REST kökü `/api`; gerçek zamanlı eylemler `/app/...` STOMP destinasyonlarıdır.

| Tablo | Gerçek kullanıcı akışı / giriş noktası | İşlem ve kod sorumluluğu | Test bağı |
| --- | --- | --- | --- |
| users | Kayıt/giriş/profil/çıkış, `/auth/*`, `/user/profile`, `/user/username`, `/user/account` | C/R/U/D; UserRepository, auth ve kullanıcı servisleri; hesabın kendisi üzerinden erişim | GoogleAuthServiceTest, UserAccountDeletionTest, JwtAuthenticationFilterTest |
| question | Sözlük ve soru, `/game/dictionary`, `/game/start`, `/game/submit` | R; QuestionRepository. İlk C Flyway V2 seed; kullanıcı soru kataloğunu değiştiremez | FlagQuizIntegrationTest, SchemaBootstrapIntegrationTest |
| game_session | Tek kişilik başlat/cevap/devam, `/game/start`, `/game/submit`, `/game/resume` | C/R/U; GameSessionRepository; temizlik/hesap silme D yaşam döngüsü | GameSessionTest, GameSessionCleanupServiceTest, UserAccountDeletionTest |
| session_asked_questions | Aynı oyunda tekrarsız soru seçimi | C/R ve koleksiyon güncellemesi; GameSession.askedQuestionIds; oturum yaşam döngüsüyle temizlenir | FlagQuizIntegrationTest, UserAccountDeletionTest |
| user_category_scores | Profil/kategori rekoru/sıralama, `/user/my-category-scores`, `/user/leaderboard/{category}` | C/R/U; User.categoryBestScores ve skor servisleri; hesap silmede D | PublicIdentityInLeaderboardTest, UserAccountDeletionTest |
| user_mistakes | Yanlış cevap→Hata Defterim; `/user/mistakes`, `/user/mistakes/{questionId}` DELETE | C/R/D; User.failedQuestions; yalnız kendi yanlışını siler | UserAccountDeletionTest; mobil silme kabulü Görev 2 |
| duel_sessions | Oda oluştur/katıl/oyna/geçmiş; `/duel/sessions`, `/user/multiplayer-history` | C/R/U, boş odada arşiv U; JdbcDuelSessionStore ve MultiplayerJdbcSupport | MultiplayerPersistenceTest, MultiplayerApplicationIntegrationTest |
| duel_players | Oda katılımı, skor, rol ve ayrılma; düello REST/STOMP | C/R/U; DuelSessionPersistence; ayrılma active=false, kullanıcı FK'si hesap silmede null | MultiplayerPersistenceTest, PublicIdentityInMatchTest |
| duel_rounds | Düello sorusu/tur değişimi, `/app/duel.answer` | C/R/U; DuelSessionPersistence; eski turlar geçmiş için saklanır | MultiplayerPersistenceTest |
| duel_round_options | Düello soru şıklarının aynı sırayla geri yüklenmesi | C/R/D; saveRound tur şıklarını işlemsel yeniler; load sıralı okur | MultiplayerPersistenceTest |
| duel_answers | Oyuncu cevabı/süre/puan, `/app/duel.answer` | C/R/U; birleşik PK oyuncunun tur cevabını tekilleştirir | MultiplayerPersistenceTest, MultiplayerApplicationIntegrationTest |
| conquest_sessions | Fetih oda/start/pause/resume/geçmiş; `/conquest/sessions`, pause/resume, STOMP start | C/R/U ve arşiv; JdbcConquestSessionStore, MultiplayerJdbcSupport | MultiplayerApplicationIntegrationTest, MultiplayerRecoveryServiceTest |
| conquest_players | Katıl/hazır/skor/can/rol/ayrıl; REST ve STOMP | C/R/U; ConquestSessionPersistence; ayrılma aktiflik değişimi | MultiplayerPersistenceTest, ConquestPauseServiceTest |
| conquest_rounds | Hedef ülke/tur/cevap, fetih answer | C/R/U; ConquestSessionPersistence; tur geçmişi korunur | MultiplayerPersistenceTest |
| conquest_country_claims | Fethedilen ülke, oyuncu rengi ve geri bağlanmış harita | C/R/U; (session_id,iso_code) tek sahip; ConquestSessionPersistence | MultiplayerPersistenceTest, ConquestPlayerColorsTest |

## Erişim ve silme sınırları

Kullanıcı rolünü veya skoru doğrudan tablo alanı olarak değiştiremez. HOST/PARTICIPANT izinleri RoomAccessService/RoomRole/RoomPermission üzerinden REST ve STOMP'ta denetlenir. Bot oyuncunun user_id'si null olabilir. Hesap silmede maçın diğer katılımcıya ait geçmişi korunur; FK SET NULL ve kişisel kimliğin gösterilmemesi testlenir. Oda arşivlemesi D diye sunulmaz.

Temel şema: JPA eşlemeleri + common/V1; oyun şeması common/V3; PostgreSQL soru kataloğu postgresql/V2. Kodda kullanılan 15 tabloya Flyway history dahil değildir. Bu dosya test kapsamını olduğundan geniş göstermez: özellikle mobil yanlış silme ve bütün kullanıcı senaryoları Görev 2 kabulünde ayrıca yürütülecektir.
