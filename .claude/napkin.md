# Napkin Runbook — Ojas Native Android

## Curation Rules
- Re-prioritize on every read.
- Keep recurring, high-value notes only.
- Max 10 items per category.
- Each item includes date + "Do instead".

## Execution & Validation (Highest Priority)
1. **[2026-12-30] Room v1 → v2 lossless migrations**
   Do instead: always add an explicit `Migration` (e.g. `OjasDatabase.MIGRATION_1_2`) when adding tables or columns so live phone installs preserve user data across upgrades.
2. **[2026-12-30] Edge-to-edge IME keyboard overlap prevention**
   Do instead: always apply `.imePadding()` on the root `Scaffold` content area AND hide the floating bottom tab bar when `WindowInsets.ime.getBottom(density) > 0`.
3. **[2026-12-26] JDK 17 + R8 Release ProGuard rules**
   Do instead: keep `com.google.errorprone.annotations.**` `-dontwarn` (for Tink in `security-crypto`), keep `kotlinx.serialization` DTOs & `OjasDigestWorker`, and verify with `.\gradlew.bat testReleaseUnitTest assembleRelease`.

## Domain, UI & Security Guardrails
1. **[2026-12-30] Day & Night themes only + Living IST Backdrop**
   Do instead: keep Settings streamlined to **Day (Pearl)** and **Night (Twilight)** while offering selectable IST-reactive animated Hero backdrops on Today.
2. **[2026-12-30] Isolated `ojas` schema + `ojas.get_finora_kpis(p_range)`**
   Do instead: never modify `public` or touch `sanctuary`. Read Finora KPIs strictly via `SECURITY DEFINER` RPC `ojas.get_finora_kpis` scoped to `(SELECT auth.uid())`, auto-sync user snapshots with 2.5s debounce, and cache Finora KPIs locally for offline display.
3. **[2026-12-26] OWASP MASVS Android hardening**
   Do instead: keep `allowBackup="false"`, `usesCleartextTraffic="false"`, least-privilege permissions (`INTERNET`, `POST_NOTIFICATIONS`, `ACTIVITY_RECOGNITION`, `VIBRATE`), Android Keystore AES-256-GCM encrypted sessions (fail-closed reset, no plaintext fallback), and CSV formula neutralization.
