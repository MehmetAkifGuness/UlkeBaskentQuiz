# Account, Map and Google Sign-In Implementation Plan

**Goal:** Keep existing users in rankings, stabilize conquest maps, retire family accounts without losing user data, and add Google sign-in.

**Architecture:** Correct ranking access and client error classification. Keep the map geometry and camera stable while updating conquest colors. Remove family account flows while retaining legacy users' credentials and scores. Exchange Google ID tokens for existing app JWTs after server-side verification.

**Tech Stack:** Flutter, Syncfusion Maps, Spring Boot, PostgreSQL, Docker Compose.

## Tasks

- [ ] Reproduce the ranking 403 for legacy accounts; test and fix server authorization and client 403 handling.
- [ ] Verify map catalog coverage, then test camera/geometry stability after answer updates and reduce repeated GeoJSON work.
- [ ] Remove family account UI, endpoints, access gates, fields in API responses and policy text; keep existing account rows and scores usable.
- [ ] Add Google ID-token verification, account linking and Flutter sign-in, with focused invalid-token and existing-account tests; document required OAuth IDs.
- [ ] Run targeted tests and analysis, verify production backup and migration needs, then deploy only verified server changes and check health.
