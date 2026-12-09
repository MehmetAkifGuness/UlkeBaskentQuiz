# Prompt 09 — bütün testler dağıtım kapısı

Görev 6; C-02..C-08. Mevcut GitHub Actions, deploy SSH/yedek/rollback ve Flutter kontrollerini koru. Unit→Integration→Selenium E2E→gerçek yerel LLM AI→Deploy zincirini ayrı needs işleriyle kur; Flutter ek zorunlu kapı olsun. Hata/skip/timeout deploy'u açamaz; testte continue-on-error ve başarılı fallback yok.

Her iş aynı SHA'yı checkout eder, ayrı PostgreSQL test DB/backend kurar. LLM paketi sürüm/hash ile sabitlenir, test model servisi yalnız loopback'te açılır. Production sırları yalnız main push deploy işinde kalır. JUnit, browser, model ve backend kanıtları hata durumunda da artifact olarak saklanır. Üretim ortamını burada çalıştırma; gerçek GitHub hata enjeksiyonu push yetkisi sonrasında ayrıca yapılır.

Önce workflow ihtiyaç grafiğini ve artifact koşullarını test et; eksik aşamada test başarısız olsun. Yerel graf kontrolünü gerçek GitHub koşusu gibi sunma. Model yokluğu gerçek ajan aşamasını nonzero ile durdursun.
