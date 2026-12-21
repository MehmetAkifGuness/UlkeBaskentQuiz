# Gerçek prompt kullanım günlüğü

Bu kayıt gerçek istekleri ve uygulama etkilerini tutar. PDD 00–16 dizisi mevcut üründen çıkarılmış yeniden üretim tarifidir; geçmişte birebir bu komutların kullanıldığı iddia edilmez. Önceki sohbetlerin zaman damgalı tam dökümü elde bulunmadığından geçmiş kayıtlar uydurulmaz. Eski yürütme/kabul belgeleri kendi tarihleriyle korunur.

## 21 Aralık 2026 — Teslim açıklarını sırayla kapatma

Gerçek kullanıcı isteği: “TAMAM SIRASI İLE DÜZELTİLMESİ GEREKEN YERLERİ DÜZELTELİM”.

Öncelik: kimlik kodu yaşam döngüsü → PDD izlenebilirliği → güncel CI/dağıtım → son mobil kabul. Mevcut sınırlar: admin/moderatör yok; HOST/PARTICIPANT; Flutter testi yok; testler backend/src/test içinde; web/test üretim promptları PDD dışında; Google pozitif giriş beklemede.

Uygulama: iki reset alanı ve V4 migration; doğrulama/reset süre ve sayaçlarının ayrılması; oluşturulma zamanı olmayan kodun reddi; AuthService çağrılarının amaca göre ayrılması. HTTP/JSON sözleşmeleri korunur. Eski reset kodları yeni bağımsız zaman taşımıyorsa tekrar istenir.

Regresyon kanıtı: UserCodeLifecycleTest ilk iki testinde eski kodla iki başarısızlık gözlendi (birinde zaman null oldu, diğerinde yenilendi). Düzeltme ve ilgili sayaç beklentilerinin güncellenmesi sonrası tam normal Java koşusu 89 test, 0 hata/başarısızlık/skip ile geçti. İleri doğrulamalar ve yayın revizyonu teslim kaydına yazılacaktır.

Belge etkisi: 17 PDD modülü M-01..M-09 ile bağlandı; ayrı teslim matrisinde C-01..C-08 dahil 17 gereksinim kaynak ve kabul kontrollerine bağlandı. Bu matris yeni geliştirme promptu değildir. Yeni çalışmalarda gerçek istek, değişen kaynaklar, doğrulama ve commit/CI kanıtı bu günlüğe eklenir.
