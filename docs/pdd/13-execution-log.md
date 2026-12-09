# Uygulama kaydı — 9 Aralık 2026

Plan: `docs/superpowers/plans/2026-12-09-dual-assignment-compliance.md`.
Kullanıcı planı ve ayrı çalışma alanını onayladı.
Çalışma alanı: `C:/Users/gunes/codex-worktrees/dunya-compliance`; dal `feat/dual-assignment`; başlangıç `37113d3`.

## Kararlar ve görevler

- Ruling: Windows uzun yol sorunlarını azaltmak için worktree repo dışındaki kısa kullanıcı yolunda oluşturuldu. Kaynak çalışma alanındaki PDD belgeleri kopyalandı; kullanıcıya ait diğer değişiklikler taşınmadı. Risk: yeni çalışma alanındaki yerel yapılandırma ayrıca hazırlanmalı.
- Ruling: Plan commit/push/deploy için ayrıca talimat istiyor; beceri betiklerinin otomatik commit adımları uygulanmayacak. Kanıtlar bu dosyada ve test raporlarında tutulacak.
- Ön kontrol 1→2: mevcut mobil API/roller değişmiyor; PDD kabul matrisi sonraki mobil testlere girdi.
- Ön kontrol 3→4: web data-testid işaretleri Selenium seçicilerinin sözleşmesi; UI ve test birlikte doğrulanacak.
- Ön kontrol 4→5→6: ayrı test raporları ve ajan nonzero çıkışı CI kapılarını besleyecek; hiçbir eksik aşama başarılı sayılmayacak.
- Task 0: complete — kullanıcı onayı alındı; başlangıç 61 backend, 19 Flutter, 4 harita testi ve hatasız analiz önceki oturum adımında kaydedildi.
- Task 1: in progress — prompt 04 yazıldı; izole PostgreSQL 18 boş DB testi exit 0; eski DB örneği başlangıçta 6 tablo. İlk örnek insert'i max_win_streak zorunlu alanı yüzünden reddedildi; fixture 0 değeriyle düzeltildi. Uygulama kodu değişmedi.
- Task 1: complete — boş DB, altı tabloluk sentetik eski DB ve aynı DB'de tekrar açılış koşuları exit 0. Son iki koşunun her birinde 3 JUnit testi/0 hata; SQL: 15 tablo/195 soru/eski hesap ve iki ek sütun değeri korundu. Belgeler ve 15 tablo izi güncellendi; kaynak program değişmedi.
- Task 2: otomatik kabul tamamlandı, cihaz kabulü açık — yeni dört rol/lobi testi RED (54/125px overflow) → GREEN. Durum satırına Wrap; tüm Flutter testleri 23/23, analiz No errors. Kabul matrisi 15-mobile-acceptance-matrix.md. Bağlı adb cihazı yok.
- Task 2: Ruling: cihaz demosu beklerken aynı API'yi tüketen bağımsız web/Selenium işini yürütmek — cihaz eksikliği web kodunun geliştirilmesini engellemez; planın sıralı çıkış kuralında bu bağımsız iş için istisna. Risk: mobil manuel kabulde ek hata bulunabilir; Görev 2 tamamlandı işaretlenmez ve teslim kapısı açık kalır.
- Task 3: in progress — prompt 06 ve WebResourceSecurityTest yazıldı; anonim web erişimi için RED kontrolü çalışıyor.
- Task 3: complete — web güvenliği 2 RED (401 yerine 200/302 bekleniyor) → 3 GREEN; gerçek Selenium akışıyla web/API bağları doğrulandı.
- Task 4: complete — Unit 51 + Integration 13; sınıf kesişimi ve kayıp sınıf yok. Selenium gerçek Chrome/PostgreSQL 5/5 geçti. Varsayılan mvn test de exit 0.
- Task 4: Ruling: build-helper bağımlılığı yerine e2e profilinde test kaynak/çıktı dizini özellikleri kullanıldı; ek plugin gereksinimi azaldı. Selenium normal test/üretim kapsamına girmiyor. Risk: e2e destek kaynakları ayrı dizinde tutulmalı.
- Task 5: complete — 7 Python testi; yanlış HTTP beklentisi ve yanlış analiz RED→GREEN. Gerçek qwen2.5:0.5b modelinde 6/6 başarı ve kasıtlı backend hatasında 0/6; test ajanı başarısız çıktı kodu doğrulandı.
- Task 5: Ruling: küçük modelin serbest anlatımı kodları karıştırdığı için analiz, gerçek sayımlarla doğrulanan alanlar ve sınırlı tanısal önerilere dönüştürüldü. Modelin yanlış yorumunu gerçek test sonucu gibi sunma riski azaldı; serbest doğal dil kök neden analizi bu sürümün kapsamı dışında.
- Task 6: kaynak uygulaması hazır — yeni needs zinciri ve always raporları yerel sözleşme testlerinden geçti. GitHub'da gerçek hata enjeksiyonu açık; push izni yokken bu kontrol yapılamaz.
- Task 7: yerel hazırlık hazır — health_ok yalnız yeni sürümde web 200 ister; API-only eski sürüm rollback'i korunur. İki sağlık regresyonu RED→GREEN; toplam CI/deploy sözleşmesi 7/7. Tam dağıtım yapılmadı.
- Task 7: Ruling: commit/push olmadan review-package betiğinin commit aralığı boş olur; son inceleme, 37113d3 bazına karşı çalışma ağacı diff'i ve yeni dosyaların tamamını kapsayacak. Risk: kaydedilmemiş dosyalar inceleme kapsamına açıkça listelenmeli.

## Bağımsız inceleme ve tek düzeltme geçişi

Bağımsız read-only inceleme yapıldı. Yeni inceleme turu açılmadan bulgular regresyon testleriyle düzeltildi:

- Critical: job env içinde runner.temp geçersizdi; önce workflow testi başarısız oldu, OLLAMA_MODELS step içinde export edilince geçti.
- Important: web ve mobil cevapta yanıt kaybı eski şıkkın tekrar gönderilmesine izin veriyordu. Gerçek backend commit'inden sonra response'u düşüren Selenium testleri önce başarısız oldu; POST otomatik tekrarı kaldırıldı, eski şıklar kilitlendi ve GET resume ile farklı soru anlık görüntüsü doğrulanmadan açılmıyor. Mobil belirsizlik cihaz deposunda da saklanıyor. 8 Selenium ve 27 Flutter testi geçti.
- Important: non-JSON 401 web token'ını, maç geçmişi 401 mobil oturumu açık tutuyordu. İşlem status üzerinden yapılıyor; HTML/bozuk UTF8 regresyonları ve mobil logout/ekrandan ayrılma testi geçti.
- Important: model tekrarlı eylem ve yanlış requirementId üretebiliyordu. 3–6 farklı eylem, dictionary→M-06/diğerleri→M-07 eşlemesi zorunlu; normalleştirilmiş raporda kimlik eylemden türetiliyor.
- Important: Python assert optimizasyonda kaldırılabiliyordu. Runner açık AssertionError kontrolleri kullanıyor; -O alt süreç testi önce başarısız, sonra başarılı oldu.
- Re-grade: bayrak oyununa web'den devamda görünmeyen soru kullanıcı akışını engellediğinden işlevsel kabul olarak ele alındı. Yeni Selenium testi önce başarısız; bu web sürümü mobilde devam açıklaması gösteriyor ve cevap almıyor. Yeni bir bayrak modu eklenmedi.
- Ruling: küçük modelin ürettiği keyfi kimlikler yerine seçtiği eylemlerden stabil ID türetildi; model yanıtı eylem anahtarlı JSON olarak normalleştiriliyor. Decoder en az giriş/yanlış giriş/anonim erişim/sözlük kapsamını ister; profil ve eski token kontrolü eklenebilir. Risk/maliyet: ajan serbest keşif yapmaz; sınırlı gereksinim testleri üretir. Hiçbir model yokluğu veya geçersiz çıktı sabit başarılı planla kapatılmaz.
- Final: minor (deferred): tekrar kullanılan yerel test DB'sindeki fixture hesap/oyunlarının satır bazında teardown'u yok; CI DB servisi geçicidir. Kalıcı geliştirme test DB'sinde yeniden koşu veri biriktirebilir.
- Final: minor (deferred): negatif Java ajan harness'i nonzero ve en az üç gerçek sonuç kontrol ediyor; bütün negatif satırların başarısız ve analiz sayımlarının eşit olduğunu ayrıca assertion ile sınamak ek güvence olacaktır. Son gerçek raporda 0/5 ve doğrulanmış analiz mevcut.
- Final: Ruling: fiziksel Android/iki cihaz, gerçek GitHub hata enjeksiyonu, Linux model provisioning süresi, canlı SHA/rollback ve üretim şeması bu yerel koşuda doğrulanmadı. Bunlar teslim kabulünde açık kalır; maliyet, bütün ödev tamamlandı veya canlı akış sağlıklı iddiasının henüz yapılamamasıdır.

Son kaynak doğrulaması: normal Java 64; Selenium 8; Flutter 27 + analiz No errors; ajan Python 8; CI/deploy Python 8. Gerçek LLM son koşu 5/5, kasıtlı hata 0/5; Java AI harness exit 0. Önceki 6 senaryolu koşular tarihsel kayıt, son koşu beş farklı eylemdir. Commit/push/deploy yapılmadı.

## Kullanıcının canlı CI/dağıtım talimatı

Kullanıcı GitHub test kanıtını, başarısız testin dağıtımı engellemesini ve canlı dağıtımı açıkça istedi. Önceki push/deploy yapılmaması kaydı tarihsel durumdur; bu adımlar artık yetkilidir.

- Normal Java: 68 test, sıfır hata/başarısızlık (Surefire XML).
- Gerçek Chrome/PostgreSQL Selenium 8 ve gerçek yerel LLM Java harness 1: toplam 9 E2E testi, verify exit 0.
- Önceki iki minor bulgu giderildi: E2E kendi fixture hesaplarını UserService ile kaldırır ve yokluğunu doğrular; negatif ajan raporunun bütün satırları ve analiz sayımları ayrıca doğrulanır.
- CI/deploy Python 9; ajan Python 8 başarılı.
- `release_gate` beş test işinin tamamına bağlıdır; deploy yalnız bu kapıdan sonra main push için çalışır. `ci-proof/failing-test*` dalı gerçek bir JUnit assertion hatası üretir; üretim dalında bu hata etkin değildir.
- Dağıtım öncesi sunucu: 37113d3, 15 uygulama tablosu, korumalı API 401; mevcut container'lar ayakta.
- Oda rol kanıtı ve hocaya sorulacak kapsam sorusu: `16-role-acceptance.md`. Akademik kabul henüz alınmadı.
- Yerel hata enjeksiyonu: `-Dci.injectFailure=true` gerçek assertion ile exit 1; false ile exit 0. Son unit profili 55/55 başarılıdır.
- GitHub gerçek negatif kanıt: [CI #5](https://github.com/MehmetAkifGuness/UlkeBaskentQuiz/actions/runs/48333253721), `dccc313230b202f918718bbd029effe12f06d993`. Unit 55 test/1 kasıtlı hata/0 error, exit 1; integration, e2e, ai_agent, release_gate ve deploy skipped. Flutter ayrıca başarılıdır. Hatalı commit main'e gönderilmedi.
- GitHub olumlu kanıt: [CI #4](https://github.com/MehmetAkifGuness/UlkeBaskentQuiz/actions/runs/48333245579), `86431892d6c499453c95d749f4c1395abcdc8dc3`. Unit, integration (PostgreSQL rol kontrolü dahil), Selenium, gerçek LLM/negatif backend kontrolü, Flutter ve release_gate başarılıdır. Deploy feature dalında main koşulu nedeniyle skipped.
- Sunucunun SSH zorunlu komutu `/home/ubuntu/dunya-ulkeleri-deploy.sh` ayrı bir kopyadır. Yeni betik LF satır sonuyla, Git blob kimliği `b00655f045eeccd42b1ef2264a21c7efb146d139` ve SHA256 `1de39cb15db2ffdc6d6997549151022b478ecba3101670931ff0737b8b400b95` eşleştirilerek hazırlandı; `bash -n` başarılı. Eski betik yedeklenerek bu kopya da güncellenir. Uygulama dağıtımı yalnız GitHub kapısından yapılır.
