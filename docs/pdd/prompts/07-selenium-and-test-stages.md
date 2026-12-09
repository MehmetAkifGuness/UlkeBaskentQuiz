# Prompt 07 — Selenium ve görünür test aşamaları

Görev 4; C-03/C-04/C-05; 9 Aralık 2026. Mevcut 28 JUnit sınıfı ve yeni web güvenlik testi korunur.

Spring context/DB kullanan sınıfları JUnit integration etiketiyle ayır. Unit ve integration Maven profillerinin birleşimi varsayılan bütün testleri kapsamalı, kesişimleri boş olmalı. Varsayılan `mvn test` eski davranışı korusun. E2E ayrı src/e2e/java kaynak dizininde ve yalnız e2e profilinde derlensin; Selenium üretim bağımlılığı olmasın.

Headless Chrome + gerçek Spring Boot HTTP sunucusu + izole PostgreSQL kullan. Fixture sadece test kodundan DB'ye eklenir; doğrulanmış kullanıcı ve hash'lenmiş parola. Testler login→arama/detay→başlat/cevap→profil→logout, geçersiz parola, sunucuda iptal edilmiş token ve HTML metninin güvenli gösterilmesini kapsasın. Bekleme explicit wait; hata olursa screenshot/log/JUnit raporu; driver her koşulda kapansın.

Ruling: dış E2E_BASE_URL yerine Spring RANDOM_PORT test sunucusu kullanmak test hesabının yanlışlıkla canlıya gönderilmesini önler. CODEX_TEST_DB_URL yalnız localhost test PostgreSQL'i göstermeli; ortam yoksa test açıkça başarısız olur. Bu değişiklik üretim API'sini etkilemez. Sabit bekleme veya boş geçen test yok.

Kaynak: Selenium resmi kurulum/CI/Manager belgeleri; Maven Surefire/Failsafe includes/excludes belgeleri. Selenium 4.54.0 resmi downloads sayfasından 9 Aralık'ta kontrol edildi. Mevcut Maven test plugin sürümü 3.1.2 korunur.
