# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project state

PastiYa is a native Android medication-reminder app (Kotlin + Jetpack Compose), currently at the **initial scaffold stage**: the Gradle project builds and runs the default "Hello Android" Compose template (`MainActivity.kt`, generic `Purple80`/`Pink80` theme colors). The Room persistence layer (MVP entities, DAOs, `PastiYaDatabase`, converters) is implemented under `core/database/` and each feature's `data/local/`; no repositories, use cases, UI, or DI exist yet.

The real spec for what to build lives under `app/src/main/java/com/innovarx/pastiya/specs/`:

- `global-specs/001-PastiYa_Especificaciones.md` — product requirements: MVP scope (medication registration, flexible schedules, persistent notifications, take/skip/snooze confirmation, adherence history calendar) vs. Premium scope (inventory tracking, drug-interaction alerts, caregiver mode, cloud sync, stats/widgets/Wear OS). Includes a medical disclaimer requirement: the app must never recommend doses or medication changes.
- `global-specs/002-arquitectura.md` — the mandated software architecture (see below).
- `global-specs/003-design.md` — the full design system (color tokens, typography scale incl. an "elderly mode" 1.3x scale, shape/radius rules, elevation, spacing). **Not yet ported into `ui/theme/`** — `Color.kt`/`Theme.kt`/`Type.kt` still hold Compose's default template values and need to be replaced with the tokens from this doc before building real UI.
- `global-specs/004-database-design.md` — the full Room schema (entities, indices, FK cascade rules, sync-status fields for future caregiver mode), including the rationale for each design decision. Read this before touching persistence.
- `screens-designs specs/001` through `010` — per-screen UI specs (Home, medication registration, adherence history/calendar, medication detail/edit, empty state, settings, navigation, onboarding, medications list, progress/"Avance"). The bottom bar has 5 tabs: Inicio, Medicamentos, Calendario, Avance, Más (`007-navigation-ui.md` §3).

When implementing a feature, read the relevant spec doc(s) first — they contain the reasoning (not just the requirement), including deliberate product decisions like "history reflects the medication's current data, not a snapshot" (§3.2 of the database doc) that aren't derivable from code alone.

## Commands

Build and test with the Gradle wrapper from the repo root:

```bash
./gradlew build                    # full build
./gradlew assembleDebug            # debug APK only
./gradlew test                     # unit tests (app/src/test)
./gradlew testDebugUnitTest --tests "com.innovarx.pastiya.ExampleUnitTest"   # single unit test
./gradlew connectedAndroidTest     # instrumented tests (app/src/androidTest), needs a device/emulator
./gradlew lint                     # Android Lint
```

There is no separate lint/format config beyond standard Android Lint and `kotlin.code.style=official` (set in `gradle.properties`).

## Architecture (mandated, not yet built)

Per `002-arquitectura.md`, all feature work must follow these three principles together:

- **MVVM** for the presentation layer (Compose UI + `ViewModel`, `State`/`StateFlow`).
- **Single Responsibility Principle** at the class/function level.
- **Clean Architecture**: dependencies always point inward toward `domain`. `domain` depends on nothing (no Room, no Retrofit, no Android framework types); `data` and `presentation` both depend on `domain`, never the reverse.

### Package-by-feature layout (target structure)

```
com.innovarx.pastiya/
├── core/
│   ├── di/             # cross-cutting Hilt modules (DB, network, etc.)
│   ├── database/       # RoomDatabase setup, migrations
│   ├── network/        # HTTP client, interceptors (only needed for caregiver mode)
│   ├── ui/             # shared Composables (buttons, cards, theme)
│   ├── notifications/  # shared WorkManager/AlarmManager logic
│   └── utils/
├── feature_medications/
│   ├── data/{local,remote,repository}/
│   ├── domain/{model,repository,usecase}/
│   └── presentation/{ui,viewmodel}/
├── feature_reminders/
├── feature_adherence_history/
├── feature_caregiver_mode/   # Premium, requires backend — build last
└── MainActivity.kt
```

Each feature is internally split into `domain` (pure Kotlin business models, repository interfaces, use cases — no Room/Retrofit annotations), `data` (Room DAOs/entities, remote DTOs if any, repository implementations that map entity ↔ domain model), and `presentation` (ViewModels that call use cases, never DAOs/repositories directly; Composables). No feature should depend on another feature directly — shared code goes in `core`.

Planned dependency injection: **Hilt**, with one Hilt module per feature (`FeatureNameModule.kt`) for feature-local bindings, and truly cross-cutting singletons (Room database instance, HTTP client, SharedPreferences) provided from `core/di`. Hilt is not yet added to `app/build.gradle.kts`.

### Persistence (Room) — MVP schema implemented

Room is offline-first and is the single source of truth; a future caregiver-mode backend (FastAPI) only syncs on top of it, never replaces it. Key conventions from `004-database-design.md`:

- One `@Entity` per feature, living in that feature's `data/local/`; the single `RoomDatabase` instance lives in `core/database/`.
- Room entities never leak into `domain/` — repositories map entity → domain model.
- Enums are persisted as `TEXT` (their name), never as ordinal ints. Room has no generic enum converter, so a single `core/database/Converters` class holds one `fromX`/`toX` pair per enum.
- Every FK declares an explicit `onDelete` (`CASCADE` or `SET_NULL`) matching the product rule for that relation (e.g. deleting a medication cascades to its dose history; archiving instead of deleting is the way to preserve history).
- Adherence history is **materialized**: a `dose_event` row is pre-created per scheduled dose (status `PENDING`, later updated to `TAKEN`/`SKIPPED`/`SNOOZED`, or to `MISSED` by the system 1 minute after its time if unanswered — still actionable afterwards; see doc §3.6) rather than computed on the fly from the schedule pattern at render time. A background job (WorkManager) must periodically extend this horizon — the exact horizon length is still an open question (see doc §11).
- `dose_event` intentionally does **not** snapshot medication name/dose/time at creation — it only stores `medication_id`, so correcting a medication's data retroactively updates all its history. This is a deliberate product decision, not an oversight.
- Tables that will eventually sync with a caregiver backend (`user_profile`, `medication`, `schedule`, `schedule_time`, `schedule_day_of_week`, `dose_event`) carry `remote_id` / `sync_status` / `deleted_at` (tombstone) fields directly, rather than a separate sync-queue table.
- `minSdk = 24` means `java.time` (`LocalDate`, `Instant`) requires `coreLibraryDesugaring` — already enabled in `app/build.gradle.kts`.
- DAOs should return `Flow`/`Flow<List<T>>` for reactive reads, consistent with `StateFlow` in ViewModels.
- Migrations: `exportSchema = true`; never use `fallbackToDestructiveMigration()` in production, since that would destroy real adherence history.

Room (`room-runtime`, `room-ktx`, `room-compiler` via KSP) is configured, with schema JSON exported to `app/schemas/`.

## Project-specific rules

- **No hardcoded user-facing text.** Every string must go in `strings.xml` (or a per-feature strings file once volume justifies it) — required both for future i18n and because Android's TalkBack (voice readout, a planned accessibility feature) depends on proper string resources rather than plain text baked into Composables.
- **Medical disclaimer requirement:** any feature touching drug interactions or dosing information must present it as informational only, with a visible disclaimer — the app must never suggest dose changes or substitute medical judgment (spec §4).
- **Design tokens**: once implementing UI, source colors/typography/spacing from `003-design.md` rather than Material defaults — the palette, capsule-shaped action buttons, and the "elderly mode" accessibility type scale are specific product decisions, not arbitrary Material defaults.
