# Prompt 04 — PDD güncellemesi ve PostgreSQL kabulü

Tarih: 9 Aralık 2026. Onaylanan plan: `docs/superpowers/plans/2026-12-09-dual-assignment-compliance.md`, Görev 1.
Gereksinimler: M-02, M-03, M-09; mevcut DB-01, DATA-01, CRUD-01, PDD-01.

## Görev

Eski 6 Aralık belgelerindeki canlı ve yerel durum iddialarını tarihsel kayıt olarak ayır. Mevcut 15 tablonun ekran/API/okuma-yazma/test bağlantısını açık bir matrisle tamamla. Yeni tablo, rol veya API ekleme. İki ödevin kabul kimliklerini eski gereksinimlerle eşleştir.

## Veri ve sözleşme

Mevcut V1/V2/V3 Flyway ve Hibernate eşlemelerini koru. Ayrı localhost PostgreSQL 18 sunucusunda boş DB ve altı tabloluk eski şema örneğini kullan. Eski örnek users kaydı, iki sentetik ek sütun ve değerleri geçiş sonrası aynı kalmalı. Bu örnek üretimin birebir kopyası değildir. Her kurulumda 15 uygulama tablosu, 195 soru; tekrar çalıştırmada duplicate seed olmaması beklenir. Başka veritabanına bağlanma.

## Hata ve test

`MultiplayerApplicationIntegrationTest` gerçek PostgreSQL bağlantısını CODEX_TEST_DB_URL/USER/PASSWORD ile alır. Boş ve eski DB koşularının exit code, JUnit sonuçları ve SQL sayımları kaydedilir. Eksik test fixture alanı uygulama hatası diye sunulmaz. Yetki/kalıcılık testleri mevcut haliyle çalıştırılır; migration dosyası geçmişi değiştirilmez. Test sunucusu sonunda durdurulur.

## Çıktı

01/02/04/07/08 PDD belgeleri, tablo-CRUD eşlemesi, yürütme kaydı ve onaylı planın gerçek ilerlemesi. Gelecekteki web/Selenium/LLM çalışmalarına yeni görev promptu yazılmadan kod başlanmaz.
