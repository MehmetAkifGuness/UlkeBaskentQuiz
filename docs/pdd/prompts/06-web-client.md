# Prompt 06 — Java backend ile web istemcisi

Görev 3; 9 Aralık 2026; C-01/C-05, M-06/M-07. Flutter kaynak/API/şema sözleşmelerini koru.

Spring Boot'un `/web` ve `/web/` girişini `/web/index.html` adresine yönlendir. HTML/CSS/JS aynı origin'den servis edilsin. Yalnız web kaynaklarının GET istekleri anonim erişime açık; bütün mevcut korumalı API'ler JWT gerektirsin.

Akış: mevcut doğrulanmış hesapla login(username,password) → bellek içi token → sözlük arama/ülke detayı → category/mode query ile oyun başlat → GameAnswerRequest: sessionId, capitalGuess ve saniye cinsinden timeTaken → backend sonucunu göster → profil → logout. Bu alanlar gerçek DTO'dan doğrulandı. Veri/puan kuralını JS'de yeniden üretme.

Kullanıcı kaynaklı bütün metni textContent ile yaz; token localStorage/URL/log'da tutulmasın. Sayfa yenilemede giriş gerekir. Loading/error/empty ve 401 oturum temizliği olsun. Kararlı data-testid, label ve klavye erişimi ekle. Test fixture veya bypass endpoint'i üretim koduna ekleme.

Önce WebResourceSecurityTest: kaynaklar 200, giriş yönlendirmesi 302, API token yokken 401. Eksik özelliğin testi başarısız olduktan sonra en küçük kodu ekle. Ardından Selenium gerçek davranışı doğrulayacak.
