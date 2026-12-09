# Prompt 11 — gerçek GitHub, Java kabulü ve canlı dağıtım

Kullanıcı 9 Aralık 2026'da GitHub test/hata kapısı, canlı dağıtım/kontroller ve Java testlerini tamamlamayı açıkça istedi. Commit/push ve bu sürümün deploy'u yetkilidir; üretim verisi silinmez. Hocaya mesaj gönderme yetkisi yok; akademik rol kabulü onun yanıtı olmadan onaylandı sayılamaz.

Java: HOST/PARTICIPANT izin sözlüğünü test et; Selenium/AI fixture hesap ve oyunlarını finally/AfterEach ile temizle; negatif ajan raporunda her satırın failed ve analiz sayımlarının eşitliğini doğrula. Mevcut testlerin tamamını ve yeni testleri çalıştır.

CI: negatif kanıt için yalnız ci-proof/failing-test* dalında sistem özelliğiyle bilinçli başarısız olan gerçek JUnit testi kullan. Normal main/feature dallarında aynı test geçer. Gerçek deploy'un bağımlı olduğu release_gate tüm test aşamalarına bağlı olsun ve bütün dallarda değerlendirilsin; böylece negatif daldaki skip yalnız main koşulundan kaynaklanmış gibi sunulmaz. Negatif dal asla canlıya dağıtılmaz.

Pozitif feature koşusu ve negatif JUnit koşusu için GitHub run/job sonuçlarını kaydet. Sonra temiz kanıt commit'ini main'e gönder, bütün kapılar geçtikten sonra otomatik deploy'u ve API/web sürüm kontrollerini doğrula. Sorun varsa kök nedenini düzelt, başarısız kapıyı atlama. Rol için teknik kanıt ve öğretmene sorulacak net kabul maddesini hazırla; öğretmen onayı uydurma.
