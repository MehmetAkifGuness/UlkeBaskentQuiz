# Dünya Pusulası backend

Java 21 / Spring Boot API'si. Flutter ve TypeScript web aynı REST/STOMP servislerini kullanır.

| Dizin | Sorumluluk |
| --- | --- |
| src/main/java/com/gunes/DunyaUlkeleri | Controller, DTO, entity, repository, service, security, config |
| src/main/resources | Uygulama ayarları ve veritabanı migration'ları |
| src/test/java, src/test/resources | Ortak Java test kökü, fixture ve CI sözleşmesi |
| src/test/web | TypeScript web kaynaklarının Node birim testleri |
| src/test/python | CI/sağlık ve AI test ajanı koruma testleri |
| src/test/java/.../e2e | Ortak test kökü içindeki Selenium web ve gerçek yerel LLM senaryoları |
| tools/ai-test-agent | Yerel LLM senaryo üretme/çalıştırma aracı |
| tools/validate_pdd.py | Flutter/backend geliştirme girdilerinin bütünlük kontrolü |
| target | Üretilen sınıf, JAR ve test raporları |

Java 21, Node 24 ve Maven gerekir. Sunucu ortamı [deploy örneğinde](../deploy/.env.example) açıklanır. Bu klasörde:

```sh
./mvnw spring-boot:run
npm test
./mvnw -Punit test
./mvnw -Pintegration test
./mvnw -Pe2e verify
```

Windows'ta wrapper `.\mvnw.cmd` biçimindedir. Python kontrolleri, ayrı PostgreSQL ve LLM ayarları için [test rehberine](../docs/testing/README.md) bak. Backend package.json yalnız test kısayollarıdır; npm bağımlılığı içermez ve npm install gerektirmez.

Maven generate-resources aşaması web için npm ci ve üretim derlemesini çalıştırır. `../dunya_ulkeleri_web/dist`, JAR içinde `static/web` olur. Aynı web çıktısını kullanan tekrar kontrollerinde `-Dweb.skipBuild=true` kullanılabilir. Web kaynaklarını src/main/resources altına kopyalama.

Misafir/admin/moderatör eklenmez; merkezi oda rolleri HOST ve PARTICIPANT'tır. [PDD](../docs/pdd/README.md), [mimari](../docs/architecture/07-technical-architecture.md), [özgün notlar](../docs/notes/feature-requests.txt).
