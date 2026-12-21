# Prompt 10 — Mobil giriş, kayıt, doğrulama ve sıfırlama UI

## Amaç

Mobil giriş, kayıt, doğrulama ve sıfırlama UI. Önceki adımların ürettiği kaynakları ve bu adımın girdilerini birlikte kullan.

## Bağımlılık

09 numaralı adımın kaynakları hazır olmalı.

## Girdiler

- MASTER.md
- PDD-SPEC.md
- API-CONTRACT.md
- reference/product-spec.md
- reference/source-map.json
- reference/screens.json
- reference/theme.json
- reference/contracts.json

## Uygulama

LoginScreen: kullanıcı adı/parola, giriş, Google butonu, şifremi unuttum, kayıt ve gizlilik. RegisterScreen: kullanıcı adı/e-posta/min6 parola; success VerifyScreen'e e-posta ile replacement. VerifyScreen 6hane/kodu tekrar gönder/onayla; başarılıysa girişe dön. Forgot dialog iki aşama: e-posta veya kullanıcı adı→kod gönder, ardından kod/yeni parola→değiştir. İstek sırasında buton/spinner, hata/iptal/ağ ve keyboard-scroll; plaintext parolayı saklama. Google SDK serverClientId ve auth event stream; iptal hata gibi gösterilmez, gerçek başarısızlık görünür, subscription dispose. Google kurulu değilse sahte başarılı token üretme. UI/servis ayrımı ve Türkçe metinleri screen referansından al.

## İş kuralları

- Giriş/kayıt/doğrulama/sıfırlama ekranları gerçek auth API ile tamamlanmalıdır.

## Oluşan dosyalar

- `dunya_ulkeleri_flutter/lib/screens/login_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/register_screen.dart`
- `dunya_ulkeleri_flutter/lib/screens/verify_screen.dart`
- `dunya_ulkeleri_flutter/lib/providers/auth_provider.dart`

Yazılan dosyaları, API/veri akışını ve önemli uygulama kararlarını kısaca kaydet. Var olan davranışı koruyarak sıradaki adıma ilerle.

## Gereksinim bağı

M-04, M-05, M-07, M-09. Proje kökündeki docs/requirements/traceability.json bu kimlikleri kaynak ve kabul kanıtlarıyla eşler; teslim belgesidir, ek bir üretim adımı değildir.
