# Ojas — Native Android Life Planner (Kotlin + Jetpack Compose)

A 100% standalone pure native Android personal life planner crafted in an **iOS 18 / iOS 26 Liquid Glass ("frost glass")** aesthetic — zero WebView, zero Capacitor, configured for **India (`en-IN`, `₹ INR` lakh/crore grouping, `DD/MM/YYYY`, Monday-first weeks, 12h AM/PM, IST)** and starts completely clean with zero demo data.

## Highlights (v2)

- **Pure Native Android + 64-Icon iOS 26 Liquid Glass Pack:** Kotlin 2.0 + Jetpack Compose + custom multi-layer frosted surfaces (`OjasAmbientCanvas`, `LiquidGlassCard`, `OjasGlassTextField`, `OjasGlassButton`, `OjasLiquidSwitch`, `OjasSegmentedPill`) + 64 sculpted vector icons ([OjasIconPack.kt](app/src/main/java/app/ojas/planner/ui/components/OjasIconPack.kt)).
- **Day & Night Appearance + Living IST Backdrop:** Two clean themes — **Day (Pearl Frost)** and **Night (Twilight Frost)** — plus an animated IST time-reactive **Living Atmosphere Hero** (`Auto IST`, `Sunrise`, `Clear Sky`, `Golden Dusk`, `Starlight`, `Aurora`) with Small Wins & Level badges and 4 live tracker tiles.
- **Hybrid Offline + Automatic Cloud Sync (Isolated `ojas` Schema):**
  - **Offline-First Local Storage:** Lossless Room SQLite (`ojas_local.db`, schema v2) + separate compressed `.jpg` photos in private `filesDir/moments/`.
  - **Auto-Sync Cloud & Finora KPIs:** Built-from-scratch Login & Register backed by native Supabase Auth, Android Keystore AES-256-GCM encrypted sessions, automatic debounced background sync (`ojas.user_snapshots` + `ojas-moments` bucket), and read-only Finora KPI aggregation (`ojas.get_finora_kpis(p_range)`).
- **10 Complete Mobile-First Spaces:**
  - **Today:** Living IST animated backdrop hero, realistic dual-wave Liquid Glass water carafe, Priority Tiers, Day Schedule (native TimePicker), Bloom-enhanced Habits (Mon–Sun dots, weekly %, Seed → Sprout → Budding → In Bloom stages), Focus Timer, Mood & Energy (live insight + note + 7-day sparkline), Reminders, and Three Good Things.
  - **Calendar:** `Month | Week | Year | Sheet` views + full frosted **Event & Meeting Editor** (native DatePicker & Start/End TimePickers, All-Day toggle, category color tags, location/meeting link, repeat, reminder alerts, agenda notes, tap-to-edit).
  - **Care:** Morning, Night, and Hair & Scalp routines (+ *"Pick one for me"* randomizer) + **Volume-Aware Shelf** (`ml`, `L`, `g`, `tablets`, `caps`, `drops`, `pcs`) with remaining liquid progress bar, smart per-use deduction (e.g. `−1.5 ml` from `50 ml` sunscreen), DatePicker expiry, and PAO tracking.
  - **Money (`₹ INR`):** Focused 7-KPI Executive Dashboard (**Net Worth**, **Income**, **Total Expense**, **Savings**, **Assets**, **Liabilities**, **Credit Spends**) with live **Finora Sync** + `This Month | Last Month | 6M | 12M | All` filters and offline cache/fallback.
  - **Fitness & Health:** Live Android hardware **Step Counter** (`Sensor.TYPE_STEP_COUNTER`) + weekly movement bar chart, **Gym** workout logger (`sets × reps × kg` & duration), **Food & Macros** logger (daily kcal/protein bars + 1-tap Indian & fitness presets), and **Sleep** logger with visible saved 7-day history.
  - **Groceries & Pantry:** Category selector with Liquid Glass icons, custom **Expiry DatePicker + quick presets** for any product, category/expiring filters, and live expiry warning badges.
  - **Growth & Trips:** Annual Goals progress ring, measurable goals with `+ / −` progress controls, multi-pillar consistency heatmap, and **Trips** with countdown & interactive packing checkboxes.
  - **Notebook:** Sealed Future-Self Letters (DatePicker unlock + *"Break the seal"*), Photo Moments (`All / Favorites` filter), Wishes, and pinned Notes.
  - **Zen & Breathe:** Interactive guided breathing studio (`4-7-8 Calm`, `4-4-4-4 Box`, `5-5 Focus`) with animated blooming orb, multi-ripple Zen Water Pond, Gratitude Jar, and Prompt Dice.
  - **Settings:** Account & Auto-Sync status, Day & Night theme cards, Profile, Android Notifications + editable Quiet Hours + test alert, haptics, and formula-safe CSV export.

## Cloud Database & Finora Sync Setup (Supabase SQL Editor)

Offline mode works immediately on install. To activate cloud sync + live Finora KPIs:

1. Run [`supabase/migrations/20261226000000_init_ojas.sql`](supabase/migrations/20261226000000_init_ojas.sql) in **Supabase SQL Editor**.
2. Run [`supabase/migrations/20261226183000_ojas_v2_upgrades.sql`](supabase/migrations/20261226183000_ojas_v2_upgrades.sql) in **Supabase SQL Editor** (adds `ojas.get_finora_kpis(p_range)` for Finora sync).
3. Ensure `ojas` is added to **Supabase Dashboard → Settings → Integrations → Data API → Exposed schemas**.

## Build, Test & Release APK

Requires **JDK 17** and Android SDK (`local.properties` gitignored):

```powershell
# Run release unit tests & build R8-optimized signed production APK
.\gradlew.bat testReleaseUnitTest assembleRelease
```

Signed Production APK: `app/build/outputs/apk/release/app-release.apk`
