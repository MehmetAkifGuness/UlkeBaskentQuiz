# Prompt 01 — Flutter ve Java backend altyapısını kur

## Amaç

Flutter ve Java backend altyapısını kur. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

00 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/backend-pom.xml
- reference/pubspec.yaml.txt
- reference/pubspec.lock
- reference/android/settings.gradle.kts.txt
- reference/android/gradle/wrapper/gradle-wrapper.properties
- reference/android/app/build.gradle.kts.txt

## Uygulama

DunyaUlkeleri adlı Java modülünü com.gunes.DunyaUlkeleri paketinde ve dunya_ulkeleri_flutter adlı Flutter modülünü oluştur. Java 21/Spring Boot 3.2.3 ve Flutter 3.41.3/Dart 3.11.1 sürümleri ile reference/backend-pom.xml dosyasını DunyaUlkeleri/pom.xml; reference/pubspec.yaml.txt dosyasını dunya_ulkeleri_flutter/pubspec.yaml; reference/pubspec.lock dosyasını aynı Flutter kökünde pubspec.lock olarak yerleştir. Controller/service/repository/entity/dto/security/config ve Flutter provider/service/model/screen/widget/theme ayrımını kur. Provider, HTTP, STOMP, secure storage, harita, image picker ve Google kimlik altyapısını hazırla. Backend DB/JWT/SMTP değerleri ortamdan; mobil API_BASE_URL ve GOOGLE_WEB_CLIENT_ID public istemci ayarlarından gelsin. .env.example dosyası ekle. reference/android altındaki .txt şablonlarını Android kökündeki aynı yollara .txt uzantısını çıkararak yerleştir. Android release açık HTTP kullanmasın, geliştirme ortamı yerel bağlantıyı desteklesin. Yerel çalıştırmada API_BASE_URL_OVERRIDE seçeneğini koru.

## Oluşan dosyalar

- `DunyaUlkeleri/pom.xml`
- `dunya_ulkeleri_flutter/pubspec.yaml`
- `dunya_ulkeleri_flutter/lib/main.dart`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-01, M-06, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
