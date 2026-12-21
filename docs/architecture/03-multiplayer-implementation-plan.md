# Çok oyunculu kalıcılık uygulama planı

**Amaç:** DB-01 ve DATA-01 için mevcut 6 tabloya 9 işlevsel oyun tablosu eklemek; Flutter API biçimini korumak.
**Mimari:** Mevcut SessionStore sözleşmeleri korunur. Tek backend sürecindeki kanonik oda nesneleri mevcut synchronized kilitleriyle kullanılır. JDBC adaptörleri oturum, oyuncu, tur, cevap, sıralı şık ve ülke sahipliğini tek işlemde kaydeder. Sürümlü güncelleme eski kopyaların yazmasını reddeder. JSON metin alanları yalnızca ek oturum/tur ayarları içindir; ilişkisel alt kayıtlar buradan okunmaz.
**Teknoloji:** Java 21, Spring Boot 3.2.3, JdbcTemplate, PostgreSQL, Flyway; mevcut Jackson.
**Kaynak:** [veri modeli](01-data-model.md), [yol haritası](../history/02-roadmap-and-ownership.md).

## Sınırlar

- Yeni misafir, yönetici veya moderatör hesabı eklenmez. Kullanıcının onayıyla HOST/PARTICIPANT oda rolleri uygulanır; hesap genelinde yönetici/moderatör yoktur.
- Commit/push/üretim dağıtımı bu çalışmanın parçası değildir.
- Yeni tablolar: duel_sessions, duel_players, duel_rounds, duel_round_options, duel_answers; conquest_sessions, conquest_players, conquest_rounds, conquest_country_claims.
- Şık tablosu gerçek sorunun sıra bilgisini korur; yalnızca tablo sayısı için eklenmez.
- İnsan katılımcı kullanıcı FK'siyle bağlanır; hesap silinince FK boşalır. Bot hesabı oluşturulmaz.
- Süreç yeniden açıldığında bağlantılar kopuk kabul edilir; açık oyun zamanlayıcıları yeniden kurulur.

## Uygulama ve doğrulama

- [x] Boş/eski şema geçişi, FK, benzersizlik ve 15 tablo testi.
- [x] Düello tur/şık/cevap yeniden yükleme ve eski sürüm reddi testi; JDBC adaptörü.
- [x] Fetih oyuncu/ülke/renk yeniden yükleme testi; JDBC adaptörü.
- [x] Mevcut servislerde kayıtsız mutasyonları ve yeniden başlatma zamanlayıcılarını bağlamak.
- [x] Lig sonucu işleminin yeniden uygulanmasını önlemek; sahiplik ve hesap silme regresyonları.
- [x] Flutter/backend veri akışı kodu ve PDD gereksinim–prompt–kod–test izini tamamlamak.
- [x] PostgreSQL geçişi, backend/Flutter testleri, analiz ve Android APK derlemesi.
- [ ] Üretime dağıtım ve iki Android cihaz/emülatörle uçtan uca demo (bu oturumda yapılmadı).

Kanıt: [doğrulama kaydı](../testing/08-validation-record.md).

## İnceleme odağı

Tek süreçte aynı odanın iki cevabı; eski sürümle yazma; silinmiş kullanıcı; tekrar kullanılan oda kodu; boş oda silinirken maç geçmişinin kaybolmaması; yarım kalan veritabanı işleminde kısmi tur kaydı oluşmaması.
