# Google Play Release Readiness Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Prepare a compliant, signed Android App Bundle and the public account/privacy paths needed for a first Google Play submission.

**Architecture:** Keep the existing Flutter app and Spring API. Caddy serves small HTTPS legal pages alongside the API; the external deletion page uses the existing authentication and account deletion endpoints. Flutter settings links to the public policy. No package ID or signing key rotation.

**Tech Stack:** Flutter 3.41.3, Android Gradle Plugin 8.11.1, Spring Boot, Caddy, PostgreSQL.

**Spec:** `docs/play-store-readiness.md`

## Global Constraints

- Android package ID remains `com.gunes.dunyapusulasi`.
- Target SDK is at least API 36.
- Preserve the existing upload keystore; never commit signing credentials.
- Do not publish a Play release or claim console requirements are complete without a Play Console account.
- Do not commit, push or deploy without existing user authorization.

## Review Focus

- A profile photo can still be selected on Android after broad media permissions are removed.
- External deletion fails safely on wrong credentials and never stores passwords or tokens.
- Account deletion removes associated profile/game data and does not leave a usable session.
- Public policy and deletion pages load without authentication over HTTPS.
- Release AAB is signed, targets API 36 and includes no broad media permission.

---

### Task 1: Android permission and bundle gate

**Files:** `dunya_ulkeleri_flutter/android/app/src/main/AndroidManifest.xml`, Android resources and release artifacts.

**Interfaces:** Keeps `image_picker`'s system picker; outputs a signed `.aab`.

- [x] Remove broad storage/media permissions while keeping Internet and vibration.
- [x] Verify the merged release manifest and build `flutter build appbundle --release`.
- [x] Inspect target SDK, package ID, signing and native library compatibility.

### Task 2: Privacy and account deletion access

**Files:** `deploy/Caddyfile`, `deploy/compose.yaml`, `deploy/legal/*`, Flutter settings, backend deletion tests if needed.

**Interfaces:** Public `GET /privacy` and `GET /account-deletion`; external page calls existing `/api/auth/login` and `/api/user/account` on the same origin.

- [x] Draft policy against actual data flows and include developer contact.
- [x] Add public HTTPS pages and an external deletion flow with mocked success/failure tests.
- [x] Add an in-app privacy link; verify URL construction and live pages.
- [ ] Confirm account deletion removes associated server data.

### Task 3: Evidence and console handoff

**Files:** `docs/play-store-readiness.md`, store listing material, test reports.

**Interfaces:** Produces a Play upload checklist with only verified pass/fail states.

- [x] Run Flutter and targeted backend tests, plus AAB inspection.
- [x] Prepare truthful store copy, Data safety inventory and account test instructions.
- [x] List remaining owner-only steps: account verification, listing graphics, declarations, and closed testing if applicable.

### Task 4: Children and user content release gate

**Spec:** `docs/child-safety-implementation.md`.

- [x] Add server-enforced child account, parental online control and protected public identity; existing WebSocket subscription revocation remains unresolved.
- [x] Add parent ability to reset child password and delete the child account.
- [ ] Add UGC terms acceptance, image/name moderation, player/content reporting and blocking.
- [ ] Verify data deletion and parental consent withdrawal clear active data and tokens.
- [ ] Test on actual devices with child/adult accounts and complete Play Families declarations.
