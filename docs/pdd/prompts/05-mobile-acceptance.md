# Prompt 05 — mobil kabul ve oda rolü regresyonu

9 Aralık 2026; Görev 2; M-04/M-05/M-07/M-08, UX-01/ROLE-01/SEC-01.

Mevcut Flutter tasarımını ve API'leri koru. Önce dar ekranda HOST ve PARTICIPANT lobi eylemlerini test et. HOST yalnız en az iki hazır oyuncu ve bağlantı varken başlatabilmeli; PARTICIPANT başlatamamalı. PAUSED katılımcıya oda sahibini bekleme açıklaması göstermeli. Bağlantı kaybında başlatma devre dışı olmalı. Testler sahte ağ/model üretmeden mevcut Provider durumunu kullanabilir; gerçek backend izin kontrolünün yerini tutmaz.

Önce testi çalıştır; gözlenen taşma veya davranış hatasını mevcut bileşende en küçük değişiklikle düzelt. Geçmiş loading/error/empty/retry, bayrak şıkları ve harita testlerini tekrar çalıştır. adb cihaz yoksa cihaz kabulünü geçti diye işaretleme. Google, kayıt e-postası, iki cihaz ve ağ kesintisi gerçek cihaz kabulü ayrıca kalır.
