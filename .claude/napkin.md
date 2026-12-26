# Napkin Runbook — Ojas Native Android

## Curation Rules
- Re-prioritize on every read.
- Keep recurring, high-value notes only.
- Max 10 items per category.
- Each item includes date + "Do instead".

## Execution & Validation (Highest Priority)
1. **[2026-12-26] JDK 17 + Gradle 8.9 + AGP 8.7.3 + Kotlin 2.0.21**
   Do instead: keep `compileOptions` and `jvmTarget` at Java 17 so `.\gradlew.bat testDebugUnitTest assembleDebug` runs natively with the machine's JDK 17.
2. **[2026-12-26] Zero Capacitor / Zero WebView architecture**
   Do instead: build 100% native Kotlin + Jetpack Compose with Room SQLite (`ojas_local.db`) for structured records and `LocalImageStore` (`filesDir/moments/*.jpg`) for separate photo files.
3. **[2026-12-26] Kotlin nested block comments trap (`/*` inside KDoc)**
   Do instead: never write `/auth/v1/*` inside `/** ... */` KDoc blocks (Kotlin nests `/*` comments); write `/auth/v1/` instead.

## Domain, UI & Security Guardrails
1. **[2026-12-26] Hybrid Offline + Online Auth on isolated `ojas` schema (Zero Clerk, Zero `sanctuary`)**
   Do instead: use custom frosted Login & Register (`AuthScreen`) against native Supabase Auth + isolated `ojas` Postgres schema (`20261226000000_init_ojas.sql`) + private `ojas-moments` bucket, while allowing instant offline Guest mode. Never depend on Clerk or touch `sanctuary`.
2. **[2026-12-26] Pure iOS Liquid Glass controls everywhere**
   Do instead: use `OjasAmbientCanvas`, `LiquidGlassCard`, `OjasGlassTextField`, `OjasGlassButton`, `OjasLiquidSwitch`, and `OjasSegmentedPill` across every screen — never default boxy Material `OutlinedTextField`, `Button`, or `Switch`.
3. **[2026-12-26] OWASP MASVS Android hardening**
   Do instead: keep `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, least-privilege permissions (`INTERNET`, `POST_NOTIFICATIONS`, `VIBRATE`), Android Keystore AES-256-GCM `EncryptedSharedPreferences` with fail-closed recovery (no plaintext fallback), UUID + relative filename sanitization, and CSV formula neutralization.
4. **[2026-12-26] Indian locale (`en-IN`, `₹ INR`, `DD/MM/YYYY`, Monday-first week)**
   Do instead: format currency exclusively via `IndianFormat.formatInr()` and dates via `IndianFormat.formatDdMmYyyy()`.
