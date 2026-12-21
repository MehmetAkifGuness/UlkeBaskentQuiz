# Kimlik doğrulama ve yetkilendirme

## Hesap

E-posta/parola kaydı, kodla e-posta doğrulama, Google kimlik doğrulama ve parola sıfırlama mevcut API'lerle yapılır. Parolalar BCrypt ile saklanır. JWT kullanıcı adı ve oturum kimliği taşır; filtre her REST isteğinde, STOMP interceptor her mesajda veritabanındaki etkin oturumu denetler. Yeni giriş önceki oturumu geçersiz kılar. `POST /api/auth/logout` oturum kimliğini değiştirir; eski JWT sonraki istekte 401 alır. Gecikmiş çıkış isteği daha yeni bir girişi sonlandıramaz.

Flutter çıkışta güvenli depoyu temizler ve backend'e çıkış isteği gönderir. Ağ erişimi yoksa cihazdan çıkış yapılabilir; sunucuda iptal isteği ulaşmadığı için JWT'nin geçerliliği son kullanım süresi/yeni girişe kadar sürebilir.

Misafir girişi kaldırılmıştır; `/api/auth/guest` 404 döndürür. Eski `is_guest` kayıtları mevcut temizlik görevine bırakılır. Çevrim içi oyun ve sıralama için doğrulanmış normal hesap şartı korunur.

## Oda rolleri

Kullanıcı 6 Aralık 2026'da yönetici/moderatör yerine oda sahibi/katılımcı ayrımını onayladı. Roller hesaba global atanmaz; `duel_players.role_code` ve `conquest_players.role_code` üzerinde oda kapsamıyla saklanır.

| İşlem | HOST | PARTICIPANT |
| --- | :---: | :---: |
| Kendi odasının durumunu ve geçmişini okuma | ✓ | ✓ |
| Kendi cevabını gönderme | ✓ | ✓ |
| Kendi hazır durumunu değiştirme | ✓ | ✓ |
| Kendisi olarak ayrılma | ✓ | ✓ |
| Fetih oyununu başlatma | ✓ | |
| Fetih oyununu duraklatma/devam ettirme | ✓ | |

Düello iki oyuncu eşleştiğinde otomatik başlar; o akışa gereksiz bir başlatma menüsü eklenmez. Tüm kullanıcılar oda oluşturabilir; yalnızca oluşturdukları odada HOST olurlar. Bekleme durumunda sahip ayrılırsa kalan oyuncuya sahiplik sunucu tarafından devredilir.

Merkezi izin sözlüğü `security/RoomPermission.java`, rol matrisi `RoomRole.java`, kimlik–oyuncu–oda eşleştirmesi `RoomAccessService.java` içindedir. `GET /api/{duel|conquest}/sessions/{id}/access` kullanıcının o odadaki rolünü ve izinlerini sunar. İstemciden roleCode/username verilerek yetki yükseltilemez; katılma/oluşturma kullanıcı adı JWT'den alınır.

REST durum okuma/ayrılma/duraklatma/devam işlemleri ve STOMP abonelik/mesajları aynı oda üyeliği kontrolünü kullanır. Başkasının playerId değeriyle işlem yapılamaz. URL oturum kimliği istemci gövdesindeki başka kimlikle değiştirilemez. Oyuncu–kullanıcı bağı isim karşılaştırması yerine kullanıcı FK'siyle doğrulanır; silinmiş hesabın adını alan başka hesap geçmiş odaya erişemez.

STOMP'ta token'sız eski istemci geçiş istisnası kaldırılmıştır. Abonelik yalnızca izin verilen somut oda kanalına yapılır; wildcard abonelik reddedilir. İstemci broker'ın `/topic` adreslerine doğrudan yayın gönderemez; yalnızca tanımlı `/app` oyun işlemleri kabul edilir.

Flutter lobisinde rol gösterilir. Başlatma ve duraklatılmış oyunu devam ettirme seçenekleri oda sahibine açıktır. Katılımcı lobiye dönebilir; bu hareket ortak oyunu duraklatmaz. Sunucu, menü gizlense de gösterilse de aynı izinleri uygular.

## Test senaryoları

- JWT'siz/iptal edilmiş oturum: 401; geçerli oturumla başkasının odası/oyuncusu: 403.
- Katılımcı oda sahibinin işlemini yapamaz; rol değişimi sonraki mesajda veritabanından okunur.
- Hesap silme maç skorunu bozmaz; yeni hesap eski oyuncu kimliğini devralamaz.
- Çıkış JWT'yi sunucuda geçersiz kılar.
- Kaynaklar: `MultiplayerApplicationIntegrationTest`, `StompSessionAuthInterceptorTest`, `JwtAuthenticationFilterTest`, `UserAccountDeletionTest`.

Akademik sunumda rol modelinin oda kapsamında olduğu açıkça anlatılmalıdır; global yönetim ekranı yapıldığı iddia edilmez.
