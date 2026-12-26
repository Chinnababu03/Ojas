# Ojas — Native Android Life Planner (Kotlin + Jetpack Compose)

A 100% standalone pure native Android personal life planner crafted in an **iOS 18 / iOS 26 Liquid Glass ("frost glass")** aesthetic — zero WebView, zero Capacitor, and completely independent of any web codebase or legacy database schema. Configured for **India (`en-IN`, `₹ INR` lakh/crore grouping, `DD/MM/YYYY`, Monday-first weeks, 12h AM/PM)** and starts completely clean with zero demo data.

## Highlights

- **Pure Native Android + iOS Liquid Glass UI:** Kotlin 2.0 + Jetpack Compose + custom multi-stop frosted glass surfaces (`OjasAmbientCanvas` with Android 12+ GPU blur orbs, `LiquidGlassCard` with 1dp specular top highlights, frosted recessed `OjasGlassTextField`, spring-animated `OjasGlassButton`, `OjasLiquidSwitch`, `OjasSegmentedPill`, floating 5-tab frosted pill bar).
- **Hybrid Offline + Online Architecture (Zero Clerk, Zero `sanctuary`):**
  - **Offline-First Local Storage:** All structured records live in app-private **Room SQLite (`ojas_local.db`)**. User photos (**Moments**) save as **separate compressed `.jpg` files** inside app-private `filesDir/moments/` via Android's zero-permission **Photo Picker** (`PickVisualMedia`). Works 100% offline in Guest mode (*"Continue locally without an account"*).
  - **Built-From-Scratch Login, Register & Cloud Sync:** Custom frosted Login & Register screens backed by native Supabase Auth (`/auth/v1/signup`, `/auth/v1/token`, `/auth/v1/logout`), Android Keystore **AES-256-GCM** `EncryptedSharedPreferences` (`AuthSessionStore`), an isolated **`ojas` Postgres schema** (`ojas.profiles`, `ojas.user_snapshots`, atomic compare-and-swap `ojas.upsert_snapshot_if_match` RPC with conflict detection), and private per-user **`ojas-moments`** Storage bucket.
- **7 Full-Surface Liquid Glass Themes + Solid Paper Toggle:** `Pearl (Light)`, `Twilight (Dark)`, `Meadow`, `Monsoon`, `Sandalwood`, `Lotus`, and `Matcha Night` with dynamic edge-to-edge system bars.
- **All 10 Mobile-First Spaces + Custom Auth Gate:**
  - **Auth:** Frosted Login & Register + email confirmation screen + instant offline Guest mode.
  - **Today:** Breathing 4-stone Cairn hero, Monday-first week strip, Priority Tiers (`Top 3` · `Also Today` · `From Before`), Day Schedule, Focus Timer, animated Water Glass, Mood & Energy, Habits, Reminders, and **Three Good Things** evening check-in.
  - **Calendar:** `Month | Week | Year | Sheet` views (Monday-first grid, swipeable week strip, 12-month Year overview, Morning Plan Sheet).
  - **Care:** Morning / Night / Hair routines + Products & Medicine shelf (expiry, dose logging, `+30` refill).
  - **Money (`₹ INR`):** `Overview | Bills` — `₹` left this month, cashflow pace bar, 7-category split, editable savings target, emergency runway, W1–W5 weekly spend rhythm bars, recurring monthly bills checklist, no-spend streak, and quick expense/saving logger.
  - **Wellness:** Interactive **8-Axis Life Balance Wheel** (`Growth, Health, Mind, Work, Money, People, Home, Adventure`), historical comparison, **Guided Life Audit → Top 3** converter, and Sleep logger.
  - **Notebook:** **Future-Self Letters** (sealed until unlock date + *"Break the seal"*), separate-file **Photo Moments** (synced to private `ojas-moments` bucket when signed in), **Wishes**, and pinned **Notes**.
  - **Groceries & Pantry:** Shopping/Pantry tabs with smart Indian shelf-life defaults (`Milk +3d`, `Paneer +5d`, `Greens +4d`).
  - **Growth & Trips:** 16-week rhythm heatmap, Personal Bests, and Multi-Trip Planner with packing checklist & streak freeze.
  - **Unwind:** Interactive touch **Zen Ripple Pond**, Gratitude Jar, and Prompt Roulette.
  - **Settings:** Account & Cloud Sync (Sync Now, Pull Cloud, Conflict Resolution, Sign Out), 7 Themes + Frost/Paper toggle, Native Android Notification channels + editable Quiet Hours + Test Alert, Haptics, and safe CSV export.

## Cloud Database Setup (Isolated `ojas` Schema)

The app works offline immediately without any server setup. To enable online Login, Register & multi-device Cloud Sync on your Supabase project:

1. **Apply the isolated SQL migration** in **Supabase Dashboard → SQL Editor**:
   Run [`supabase/migrations/20261226000000_init_ojas.sql`](supabase/migrations/20261226000000_init_ojas.sql). This creates only the isolated `ojas` schema (`ojas.profiles`, `ojas.user_snapshots`, `ojas.upsert_snapshot_if_match`) and private `ojas-moments` bucket with strict forced RLS.
2. **Expose the `ojas` schema** in **Supabase Dashboard → Settings → Integrations → Data API → Exposed schemas**:
   Add `ojas` to the list of exposed schemas and save.
3. **Configure untracked `local.properties`** in the repo root (gitignored):
   ```properties
   sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
   OJAS_SUPABASE_URL=https://<your-project>.supabase.co
   OJAS_SUPABASE_PUBLISHABLE_KEY=<your-publishable-key>
   ```

## Security Boundaries (OWASP MASVS v2.1.0 Aligned)

- **At-Rest Protection:** `android:allowBackup="false"`, `android:fullBackupContent="false"`, and `android:usesCleartextTraffic="false"` in `AndroidManifest.xml`. JWT & refresh tokens stored exclusively in Android Keystore AES-256-GCM `EncryptedSharedPreferences` (fail-closed reset on keyset corruption — never falls back to plaintext `SharedPreferences`).
- **Least-Privilege Permissions:** Only `INTERNET`, `POST_NOTIFICATIONS` (Android 13+ 3-state runtime flow), and `VIBRATE`. Zero broad storage or location permissions.
- **Database & Storage Isolation:** Forced Row-Level Security (`TO authenticated`, `(SELECT auth.uid())`) on every `ojas.*` table and `storage.objects` folder for `ojas-moments`; `SECURITY INVOKER` + `SET search_path = ''` atomic compare-and-swap RPC with 2 MB JSONB size bound.
- **Input & File Hardening:** Strict UUID + relative filename validation (`IndianFormat.sanitizeRelativeFileName`), canonical path containment in `LocalImageStore`, HTTPS-only enforcement in `OjasCloudClient`, and spreadsheet formula neutralization (`IndianFormat.neutralizeCsvCell`, OWASP CWE-1236) on CSV export.

## Build, Test & Install APK

Requires **JDK 17** and Android SDK (`ANDROID_HOME` / `local.properties`).

```powershell
# Run Kotlin unit tests
.\gradlew.bat testDebugUnitTest

# Build installable Android Debug APK
.\gradlew.bat assembleDebug
```

Generated APK: `app/build/outputs/apk/debug/app-debug.apk`
