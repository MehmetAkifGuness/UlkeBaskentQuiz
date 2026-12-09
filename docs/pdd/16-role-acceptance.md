# Oda rollerinin akademik kabulü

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
- Flutter `conquest_lobby_roles_test.dart`: rol göstergesi ve dar ekranda sahip/katılımcı görünümü.

## Hocaya netleştirilecek kabul sorusu

“Çoklu rol koşulunu, veritabanında saklanan ve REST/STOMP tarafında merkezi olarak uygulanan oda sahibi ve katılımcı rolleriyle karşılıyoruz. Oda sahibi başlatma/duraklatma/devam yetkisine sahip; katılımcıda bu yetkiler yok. Global yönetici rolü bulunmayan bu kapsam ödevin rol koşulu için uygun mudur?”

**Durum:** Teknik rol ayrımı uygulanmıştır; hocanın bu kapsamı kabul ettiği henüz doğrulanmamıştır. Otomatik testlerin geçmesi akademik onayın yerine geçmez. Yanıt alındığında bu kayıt güncellenmelidir.
