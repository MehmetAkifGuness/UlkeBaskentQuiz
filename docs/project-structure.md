# Proje dosya yerleşimi

Tüm kaynak, varlık, yapılandırma ve belge dosyalarının tek tek görevleri [ayrıntılı dosya rehberinde](project-file-guide.md) listelenir. Bağımlılık/derleme önbellekleri rehberde toplu açıklanır.

```text
DunyaUlkeleri/
  src/main/                 Java API, iş kuralları, kaynaklar ve migration
  src/test/java/            Backend JUnit birim/entegrasyon testleri
  src/test/java/.../e2e/    Selenium web ve gerçek LLM JUnit senaryoları
  src/test/resources/       Test ayarları ve CI sözleşmesi
  src/test/web/             Web TypeScript kaynak testleri
  src/test/python/ci/       CI ve sunucu sağlık kontrol testleri
  src/test/python/ai/       Yerel LLM ajanı koruma testleri
  tools/ai-test-agent/      Senaryo üretme/çalıştırma aracı
  tools/validate_pdd.py     PDD girdi bütünlüğü kontrolü
  package.json             Merkezi test komutları, npm bağımlılığı yok
  pom.xml, mvnw, mvnw.cmd   Java derleme ve test profilleri
dunya_ulkeleri_flutter/
  lib/                     Native Flutter uygulaması
  assets/, tools/          Mobil varlıklar ve katalog/harita üreticileri
  android/, ios/, web/, windows/   Platform yapılandırmaları
dunya_ulkeleri_web/
  src/app/, src/core/      Router, yaşam döngüsü, HTTP/JWT ve ortak altyapı
  src/features/            Ürün alanları ve web ekranları
  src/styles/              Tokenlar, yerleşim ve bileşen stilleri
  public/assets/           Ülke, harita, bayrak, avatar ve ses
  index.html, package.json, tsconfig.json, vite.config.ts
deploy/                    Compose, Caddy ve dağıtım betikleri
.github/workflows/         GitHub Actions
docs/
  pdd/rebuild/             Yalnız Flutter/backend için 00–16 promptları
  pdd/dunya-pusulasi-rebuild.zip    Aynı girdilerin taşınabilir kopyası
  architecture/            Mimari, veri modeli ve yetki belgeleri
  testing/                 Test komutları ve kabul kayıtları
  requirements/            Hocanın özgün ödev metinleri
  history/                 Önceki yol haritası ve yürütme kayıtları
  notes/                   Özgün özellik istekleri ve görev planı
  reviews/                 Tarihli kod/güvenlik incelemeleri
```

Tüm testler backend modülündedir; Flutter ve TypeScript web paketlerinde test klasörü yoktur. Web uygulaması kaldırılmaz: Maven web'i derler ve dist çıktısını Java JAR'ının static/web yoluna yerleştirir. Mobil ağ/Google ve platform yapılandırmaları korunur.

PDD yalnız Flutter ve Java backend'in geliştirme sırasını anlatır. Web, test, CI ve dağıtım belgeleri ayrı dizinlerdedir. Önceki kayıtlar tarihsel bilgi olarak tutulur. reference/pubspec.yaml.txt ve reference/android altındaki .kts.txt şablonları hedef yollarda .txt uzantısı çıkarılarak kullanılır. Böylece IDE girdi kopyalarını ayrı Flutter/Gradle projeleri gibi işlemez.

Backend target, Flutter build, web dist, node_modules ve .dart_tool standart üretilen/yerel dosyalardır. Kaynak olarak Git'e alınmazlar. Aktif .dart_tool, SDK, imzalama anahtarı ve yerel ortam değerleri temizlik hedefi değildir.

Dosyalar çalışma alanı dışındaki geri dönüş yedeklerinde korunur: `C:/Users/gunes/codex-backups/UlkeBaskentProjesiDemo1`. Bu görevde commit/push/deploy yapılmadı.

[Backend](../DunyaUlkeleri/README.md), [mobil](../dunya_ulkeleri_flutter/README.md), [web](../dunya_ulkeleri_web/README.md), [test rehberi](testing/README.md), [PDD](pdd/README.md).

[Ders örnekleriyle yapı eşleştirmesi](architecture/course-examples-alignment.md), paylaşılan 10 arşivdeki kalıpların projedeki karşılığını açıklar.
