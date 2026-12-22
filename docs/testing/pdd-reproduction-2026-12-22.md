# Bağımsız PDD yeniden üretim denemesi

Bu kayıt yalnızca yeniden üretilen kopyaya aittir; asıl uygulamanın mobil kabulü ayrıdır. 17 adım bağımsız bağlamda uygulandı, bulunan girdi eksikleri dört sürümlü düzeltmeyle tamamlandı. Derleme ve temel backend akışları doğrulandı; bu sonuç eksiksiz görsel/işlevsel eşitlik veya son paketin sorunsuz tek geçişle yeniden üretildiği anlamına gelmez. Geçmiş geliştirme sohbetlerinin birebir kaydı olduğu da iddia edilmez.

Makinece okunabilir [sonuç ve hashler](pdd-reproduction-2026-12-22.json). Aşağıdaki ayrıntılı kayıt bağımsız ajanın gerçek denemelerini ve sınırlarını korur. Kaynak/JAR/APK kopyaları depoya eklenmedi.

# Independent PDD reproduction report

## Result and input scope

All 17 numbered generation phases were executed in order and have `step-00.json` through `step-16.json` evidence. The resulting native Flutter client and Java backend contain substantive implementations. This is source/contract coverage plus compilation and a limited live backend smoke, not a claim of full product equivalence or exhaustive functional acceptance.

Only the supplied inputs, explicitly supplied amendments, generated output, SDK/package documentation and ordinary dependencies were used. Original inputs remain unchanged. Original application files/history/screenshots were not read or copied. No additional agents, cloud execution, commits, deployment, generated web targets, CI or test suite were used. Serena's initial mandatory manual reported activated-project metadata; no original-project file or symbol access followed.

Version history: initial truncated CORS, rate and palette constants required `inputs-v2`; amendment02 clarified startup auth restoration; amendment03 clarified responsive dashboard/question cards; amendment04 clarified flag field semantics, duel modes, error topics and uncropped flags. The unamended package was therefore not sufficient to reproduce all final decisions. Manifests and adoption records are retained in `evidence/`.

## Exact coverage

| Item | Evidence |
|---|---|
| Application sources | 96 Java files; 52 Dart files, excluding operational generator/smoke tools |
| Named outputs | 62/62 source-map paths exist |
| Mobile screens | 23/23 named screen classes |
| Contract DTOs/enums | 38/38 DTO declarations; 6 enums |
| REST/STOMP declarations | 44/44 REST mappings; 8/8 STOMP actions (static inventory, not exhaustive runtime requests) |
| Persisted schema | 15 application tables observed; Flyway history excluded; schema version 4 |
| Country data | 195 DB questions; 195 catalogue and seed names match; 195 resolved real map geometries; Oceania 14 |
| Assets | 26/26 supplied SHA256 hashes match; France/Norway `-99` geometry aliases resolve to FR/NO |

`final-coverage.json` contains the machine-counted inventory. The earlier manual report of 26 screens was incorrect and corrected: both supplied screen inventory and sequence name exactly 23.

## Build/analyzer results

| Command | Exit |
|---|---:|
| flutter pub get --offline | 0 |
| flutter analyze (final Dart source) | 0 |
| mvn -DskipTests package (final timer-order artifact) | 0 |
| dart run flutter_launcher_icons | 0 |
| flutter build apk --debug (amendment04 final artifact) | 0 |

Complete logs and exit-code JSON files are retained, including failed initial attempts. Initial generated SQL quoting caused two Maven failures; generated string/ternary errors and one later import replacement caused failed analyzer attempts. Subsequent fixes were compiled/analyzed. Builds used one Gradle worker, 768 MiB Gradle heap, 384 MiB metaspace; Maven used 512 MiB. Debug APK and packaged JAR paths, sizes and hashes are in `artifacts.json`.

## Actual isolated runtime smoke

The generated JAR started with 256 MiB heap on **127.0.0.1:18083**, connecting only to the explicitly authorized **codex_pdd_repro_20261222** database at localhost:55449. Flyway applied v1–v4 to that empty database, then Hibernate completed the six legacy tables. Exactly 15 non-Flyway tables and 195 questions were queried successfully.

Observed HTTP results: anonymous profile 401 with structured AUTH_REQUIRED envelope; anonymous dictionary 401; removed guest 404; login 200; authenticated dictionary 200 with 195 records; authenticated profile 200; logout 204; revoked-token profile 401. A synthetic bot duel was created through REST (200), its own persisted first-round deadline was forced into the past in the authorized DB, and the running scheduler advanced it to round 2; leaving returned 204. This verifies the final timeout-before-bot ordering correction against a persisted expired round, rather than claiming a full multiplayer game or actual restart acceptance. Synthetic verified accounts were inserted directly into this isolated DB with generated BCrypt passwords. This does **not** validate registration or e-mail verification. No mail or Google action was called; neither plaintext passwords nor JWTs were printed or persisted in evidence.

Evidence: initial `backend-startup.log` / `backend-runtime-smoke.txt`; final-artifact `backend-startup-final.log` / `backend-runtime-final.txt` / `backend-runtime-final-result.json` / `backend-stop-final-result.json`. Both runtime smokes exited 0. The backend was intentionally stopped after each smoke (process exit -1 from explicit termination); startup and HTTP smoke themselves succeeded. The database was left intact with synthetic smoke records. PostgreSQL 18 emitted the supplied Flyway version's compatibility warning (latest tested version 17); migrations nevertheless succeeded in this smoke. No generated backend or Gradle build is left running at handoff.

## Decisions and remaining limits

- Source creation timing deviations are recorded: the step02 Flutter catalogue service was implemented with its consumers in step13; the step03 UserCodeService interface was wired during final source-map review; settings presentation and complete root provider registration were finalized with step16. Thus final named-output coverage is complete, while exact per-step file delivery timing was not strict in these cases.
- Existing entity/API fields were retained. One necessary internal schema field, `game_session.current_win_streak` with default 0, was added to preserve the existing maxWinStreak statistic across restart; it adds no table or public API field. Supplied legacy JPA update mode applies it. Stable question IDs and deterministic option reconstruction preserve solo resume order without adding an options table.
- The empty-database path was exercised. Migration from an existing six-table installation and the provided V2 comment's legacy OID-avatar conversion are implemented but were **not** exercised against a legacy database.
- The complete Flutter app was compiled, not installed or visually compared in an emulator by this agent. Gesture behavior, responsive layouts, native image picker/secure storage/audio and all 23 screens still need runtime UI acceptance.
- Online room REST/STOMP implementation, room roles, live error topics, reconnect/restart timers, scores and claims are present; complete two-client game, bot, ranking, privacy and account CRUD acceptance was not run. Static endpoint counts do not prove all behaviors.
- SMTP registration/verification/reset and Google identity flows require operator configuration and were not called. No external privacy-policy URL was supplied; the UI explicitly reports that the external address is unconfigured. WebP checks recognize its container header; a complete independent decoder validation was not added.
- Solo FLAG_TO_COUNTRY deliberately retains the full Turkish countryName lookup per amendment04. That visual lookup is not a complete client anti-cheat secrecy guarantee. CAPITAL_TO_COUNTRY redacts countryName; native duel offers only the three declared non-flag modes.
- The implementation targets the specified single backend process. No multi-instance coordination or production deployment was attempted.

## Final source and artifact hashes

Application source/configuration/assets manifest SHA256: `89774281ba9f2b66489cd6ecfdec35c2328a7377616a651e588dada618f7bb82` (215 files; definition and per-file hashes in `generated-source-manifest.json`). Java/Dart path-and-content digests are in `source-hashes.json`. Final JAR/APK SHA256 values and byte sizes are in `artifacts.json`.
