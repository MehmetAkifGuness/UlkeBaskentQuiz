# Dünya Pusulası veri modeli

Durum: yerel kod modeli, güncelleme 9 Aralık 2026. Kapsam: 15 uygulama tablosu; Flyway geçmiş tablosu bu sayıya dahil değildir. Canlı sunucunun bugünkü şeması bu belgede doğrulanmış sayılmaz. 6 Aralık dağıtım ifadeleri tarihsel kayıttır.

## Mevcut 6 tablo

| No | Tablo | Alanlar ve ilişkiler | Kullanım |
| --- | --- | --- | --- |
| 1 | `users` | `id` PK, benzersiz `username`, `email`, `google_subject`; parola hash'i, `active_token_id`, `is_verified`, profil/skor alanları | Kayıt, doğrulama, giriş/çıkış, profil ve hesap silme. Eski `is_guest` yalnızca temizlik içindir; misafir girişi kaldırılmıştır. |
| 2 | `question` | `id` PK, benzersiz `country_name`, `capital_name`, `continent` | Sözlük, ülke detayı, soru üretimi. |
| 3 | `game_session` | `id` PK, `user_id` FK, kategori/mod, skor/can, güncel soru, oluşturma/güncelleme zamanı | Tek kişilik oyun başlatma, cevap, devam etme ve geçmiş. |
| 4 | `session_asked_questions` | `session_id` FK, `question_id`; mevcut şemada soru FK'si yok | Aynı oturumda sorunun tekrar seçilmesini önler. |
| 5 | `user_category_scores` | `(user_id,category)` PK, `best_score` | Kategori rekorları, profil, sıralama. |
| 6 | `user_mistakes` | `(user_id,question_id)` PK; kullanıcı/soru FK'leri | Yanlışlar listesi ve öğrenilmiş soruyu listeden çıkarma. |

## Eklenen 9 tablo

| No | Tablo | Alanlar ve anahtarlar | Kullanım |
| --- | --- | --- | --- |
| 7 | `duel_sessions` | `session_id` PK, benzersiz etkin `room_code`, `status`, `metadata` text, `version`, `archived`, `result_applied`, `updated_at` | Düello odası, ayarlar, durum, arşiv, eşzamanlı yazma ve kupa tekilleştirme. |
| 8 | `duel_players` | `(session_id,player_id)` PK; `session_id` FK, nullable `user_id` FK; `username`, `score`, `player_order`, `active`, `entered_match`, `role_code` | Katılımcı kimliği, skor, ayrılmış oyuncu geçmişi ve oda rolü; lobiye uğrayanlar gerçek maç katılımcılarından ayrılır. |
| 9 | `duel_rounds` | `(session_id,round_number)` PK; oturum FK; `metadata` text | Tüm turların soru metni/cevap anlık görüntüsü, zamanları, kilit ve kazanan bilgisi. |
| 10 | `duel_round_options` | `(session_id,round_number,option_index)` PK; tur FK; `option_text` | Şıkları sıralarıyla saklar; yeniden yüklemede ekrandaki seçenekler değişmez. |
| 11 | `duel_answers` | `(session_id,round_number,player_id)` PK; tur/oyuncu birleşik FK'leri; `selected_option`, `time_taken_ms`, `earned_score` | Oyuncunun tur başına tek cevabı, süre ve kazanılan skor. |
| 12 | `conquest_sessions` | `session_id` PK; etkin `room_code` unique; `status`, `metadata`, `version`, `archived`, `result_applied`, `updated_at` | Fetih odası, filtre/oynanabilir ülkeler, duraklatma, sonuç ve arşiv. |
| 13 | `conquest_players` | `(session_id,player_id)` PK; oturum/kullanıcı FK'leri; renk, tür, skor, fetih sayısı, can, hazır durumu, sıra, aktiflik, `entered_match`, `role_code` | Oyuncu rengi, canları, hazır durumu, maça katılım ve oda rolü. |
| 14 | `conquest_rounds` | `(session_id,round_number)` PK; oturum FK; `metadata` text | Hedef ülke, tur kazananı, kilit ve zaman anlık görüntüsü. |
| 15 | `conquest_country_claims` | `(session_id,iso_code)` PK; oturum/oyuncu birleşik FK; `player_id`, `color_hex` | Ülkenin tek sahibi; tekrar açılan haritanın ülke renkleri. |

Şema kaynağı: `DunyaUlkeleri/src/main/resources/db/migration/common/V3__multiplayer_sessions.sql`. Tüm bu alt tablolar kayıt ve yeniden yüklemede okunur/yazılır; yalnızca sayıyı artıran tablo yoktur.

## JSON metin alanlarının sözleşmesi

Oturum metadata'sı mevcut Java oturum modelinin skaler ayarlarını taşır: oda sahibi oyuncu kimliği, kategori/mod, bot ayarları, sorulmuş soru kimlikleri, zamanlar ve fetihte oynanabilir ISO listesi. Oyuncular, güncel tur, cevaplar, şıklar ve ülke sahipliği buraya kopyalanmaz; ilişkisel tablolardan yüklenir. Tur metadata'sı soru/hedef metninin ve doğru cevabın geçmiş anlık görüntüsüdür. İleride bu biçim değişirse sürümlü geçiş gerekir; istemciye doğru cevap veya ham metadata sunulmaz.

## Tutarlılık ve yaşam döngüsü

- Oturum sürümü, oyuncular, güncel tur, cevaplar/şıklar/ülke sahipliği ve biten maçın kupa değişimi aynı veritabanı işleminde yazılır. Hata halinde işlem geri alınır; eski sürümle yazma reddedilir.
- Mevcut tek backend sürecinde aynı oda nesnesi kullanılır; oyun servisleri o nesnede `synchronized` ile cevap/katılımı sıralar. Birden fazla backend örneğinde dağıtık oda sahipliği/zamanlayıcı koordinasyonu henüz desteklenmez.
- Eski turlar tutulur; bir sonraki turun kaydı öncekini silmez. Oyuncu ayrıldığında satır silinmez, `active=false` olur. Boş oda arşivlenir ve oda kodu serbest bırakılır.
- İnsan katılımcı `users.id` ile bağlanır; kullanıcı adı değişse de yetki kullanıcı FK'sinden çözülür. Hesap silinince FK `SET NULL` olur; diğer oyuncunun maç skoru korunur ve silinmiş hesabın adı geri yüklenen oyuncuda gösterilmez.
- Sunucu açılışında bekleyen hızlı eşleşmeler ve açık tur zamanlayıcıları geri kurulur. Geri yüklenen oyuncular bağlantısız kabul edilir; istemci yeniden bağlanır.
- Geçmiş `/api/user/multiplayer-history` üzerinden yalnızca oturum açan kullanıcıya sunulur; en yeni 100 kayıt döner. Etkin ve hâlâ katılımcısı olunan maça Flutter'dan devam edilebilir.
- Üretimde kodda bulunmayan eski `users` çocuk hesabı sütunları korunur. `ddl-auto=update` mevcut 6 tablo için geçiş döneminde sürer; yeni tablolar Flyway ile yönetilir. Üretim dağıtımından önce yedek alınır.

## Rol ilişkisi

`role_code` yalnızca oda kapsamındadır: `HOST` ve `PARTICIPANT`. Aynı hesap bir odada sahip, başka odada katılımcı olabilir. Rol, sunucunun oluşturma/katılma/oda sahibi devri işlemleriyle belirlenir; kayıt veya istemci rol seçemez. Global yönetici/moderatör hesabı yoktur. Kurallar: [kimlik doğrulama ve yetki](06-authentication-authorization.md).

## Kod yaşam döngüsü alanları

users.code_generation_time ve failed_attempt_count yalnız e-posta doğrulamasına aittir. V4 ile reset_code_generation_time ve reset_failed_attempt_count eklenir. Kod türleri bağımsız 10 dakika/5 yanlış deneme sınırına sahiptir; oluşturulma zamanı olmayan kod reddedilir. Eski sıfırlama kodları yeni zaman bilgisi taşımadığından yeniden istenir. Yeni tablo eklenmez; hesap/parola verileri korunur.
