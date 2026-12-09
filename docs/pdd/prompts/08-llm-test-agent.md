# Prompt 08 — gerçek yerel LLM test ajanı

Görev 5; C-06/C-07. Python stdlib kullan; yeni paket yükleme gerektirme. Ollama /api/chat, stream=false, JSON formatıyla gereksinimlerden en az üç çalıştırılabilir senaryo üret. İkinci model çağrısı gerçek assertion sonuçlarını değerlendirsin. Model olmadan veya hatalı/boş yanıtla başarılı çıkış yok.

Yalnız localhost test backend ve yerel model servisi; URL kullanıcı/parola/query/fragment/redirect kabul etme. Üretim hesabı yok. Test hesabı ortam değişkenlerinden alınır, modele gönderilmez veya rapora yazılmaz. Sınırlı eylemler: geçerli/geçersiz login, token'sız erişim, dictionary, profile, logout sonrası token reddi. Model kodu/SQL/shell/URL seçemez; sadece izinli eylem ve beklenen durum üretir. Senaryo kimlikleri benzersiz, boyut/sayı/süre sınırlı olsun.

Önce validator/runner/kapalı model/hatalı JSON/boş çıktı için birim testleri yaz ve çalıştır. Geçerli çıktılar gerçek API üzerinden assertion'lara gitmeli; model yorumu başarısız testi başarılı yapamaz. JSON/Markdown raporu gereksinim, model, süre, model planı ve gerçek sonucu içersin. Gerçek model kanıtı ayrı yürütülür; sahte model birim testi gerçek LLM başarısı diye yazılmaz.
