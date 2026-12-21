# Oda rolleri ve teslim kapsamı kararı

Uygulamada iki rol vardır: oda sahibi (`HOST`) ve katılımcı (`PARTICIPANT`). Aynı hesap bir odada sahibi, başka bir odada katılımcı olabilir. Yönetici, moderatör ve misafir girişi eklenmez.

| Yetki | Oda sahibi | Katılımcı |
|---|---|---|
| Üyesi olduğu odayı okuma, cevaplama, hazır olma, ayrılma | Var | Var |
| Oyunu başlatma, duraklatma, devam ettirme | Var | Yok |
| Üyesi olmadığı odaya erişme / başka oyuncu adına işlem | Yok | Yok |

Roller `duel_players.role_code` ve `conquest_players.role_code` alanlarında saklanır. `RoomAccessService`, JWT kimliği ile veritabanındaki oda üyeliğini eşleştirir; REST ve STOMP aynı merkezi izinleri kullanır. Flutter menüleri izinleri yansıtır, ancak güvenlik yalnız menü gizlemeye dayanmaz.

## Tekrarlanabilir kanıtlar

- `RoomRoleTest`: sahip izinleri, katılımcı kısıtları, izin kümesinin değiştirilememesi (3 test).
- `MultiplayerApplicationIntegrationTest.fifteenApplicationTablesAndRestRoomOwnershipAreEnforced`: gerçek uygulama bağlamında iki hesap/oda, HOST/PARTICIPANT cevapları ve yetkisiz işlem reddi. CI ayrıca PostgreSQL üzerinde çalıştırır.
- `StompSessionAuthInterceptorTest`: mesaj kanalındaki kimlik ve oturum sınırları.
- `DunyaUlkeleri/src/test/java/com/gunes/DunyaUlkeleri/e2e/MultiplayerWebE2ETest.java` içindeki `conquestHostAndParticipantReadyStartScorePauseAndResumeOverWebSocket`: iki tarayıcıda oda sahibi/katılımcı kontrolleri ve yetkili oyun akışı. Flutter otomasyon kaynakları kullanıcı talebiyle kaldırılmıştır; geçmiş mobil demo kaydı `17-mobile-acceptance-results.md` içindedir.

## Ders değerlendirmesinde açıklanacak kapsam

“Çoklu rol koşulunu, veritabanında saklanan ve REST/STOMP tarafında merkezi olarak uygulanan oda sahibi ve katılımcı rolleriyle karşılıyoruz. Oda sahibi başlatma/duraklatma/devam yetkisine sahip; katılımcıda bu yetkiler yok. Global yönetici rolü bulunmayan bu kapsam ödevin rol koşulu için uygun mudur?”

**Kullanıcı kararı:** Kullanıcı, oda sahibi ve katılımcı rollerini teslim kapsamı olarak kabul etti; olası puan kaybını göze alarak ek rol geliştirmeden devam edilmesini istedi. Hocadan ayrıca yanıt almak geliştirmeyi veya teslim hazırlığını engelleyen bir adım değildir. Bu karar hocanın akademik onayı olarak kaydedilmez. Teknik HOST/PARTICIPANT yetkileri korunur; yönetici/moderatör eklenmez.
