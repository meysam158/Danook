# Danook Technical Audit and Curriculum Status

**Updated:** 2026-12-31

## Curriculum status

- Current total: **381 playable lessons** across six grade files.
  - Grade 1: 25
  - Grade 2: 106
  - Grade 3: 115
  - Grade 4: 51
  - Grade 5: 39
  - Grade 6: 45
- Lessons per subject (all grades): mathematics 114, Persian 53, science 52, Hediyeh 49, writing 46, social studies 32, Quran 29, thinking 3, technology 3.
- Per-grade subject breakdown:
  - Grade 1: Persian 10, math 6, science 3, Quran 3, writing 3.
  - Grade 2: Persian 17, writing 17, math 24, science 14, Hediyeh 20, Quran 14.
  - Grade 3: Persian 17, writing 17, math 21, science 14, Hediyeh 20, social studies 23, Quran 3.
  - Grade 4: Persian 3, writing 3, math 21, science 15, Hediyeh 3, social studies 3, Quran 3.
  - Grade 5: Persian 3, writing 3, math 21, science 3, Hediyeh 3, social studies 3, Quran 3.
  - Grade 6: Persian 3, writing 3, math 21, science 3, Hediyeh 3, social studies 3, Quran 3, thinking 3, technology 3.
- Review status: **8 verified** lessons (`fa_g1_u1_l1`–`l4`, `ma_g1_u1_l1`–`l4`) and **373 `needs_review`** lessons.
- Grade 2 has 106 lessons across six subjects: Persian (17), writing (17), mathematics (24), science (14), Hediyeh (20), and Quran (14). Its Persian/writing units follow the seven textbook chapter themes; mathematics is structured across the eight chapters; science, Hediyeh and Quran lessons use official lesson titles.
- Grade 3 has 115 lessons: Persian (17), writing (17), mathematics (21), science (14), Hediyeh (20), social studies (23), and Quran (3). Persian/writing follow the seven chapter themes; science and social studies use official lesson titles and chapter groupings.
- Official grade-two PDFs consulted: C201 (Quran), C202 (Hediyeh), C203 (Persian), C204 (writing), C205 (mathematics), and C206 (science).
- Official grade-three PDFs consulted: C302 (Hediyeh), C303 (Persian), C304 (writing), C306 (science), and C307 (social studies). Grade-three math and Quran are not yet mapped to their official lesson sequence.
- Grades 1, 4, 5 and 6 have playable supplementary lessons but are not yet fully mapped lesson-by-lesson to every official textbook chapter.
- All newly authored content remains marked `needs_review`. It is original supplementary content, not copied textbook passages, and is not certified as complete or officially endorsed. Review lesson sequence, terminology, educational progression and answer keys against the official PDFs before changing any status to `verified`.
- Grade selector availability derives from actual playable curriculum data.
- Added units are free while Bazaar/Myket billing remains inactive.

Official Ministry textbook portal: https://chap.sch.ir/school-books

## Verification

- Programmatic integrity check: 381 playable lessons across six grade files, 381 unique lesson IDs, every playable lesson has miniGames, and every `tap_correct` game has exactly one correct answer.
- `CurriculumAssetsTest` decodes all six curriculum assets and asserts the counts, unique IDs and answer structure.
- Fresh local run on 2026-12-31: `./gradlew testDebugUnitTest assembleDebug` passed — **25 unit tests in 10 test classes, 0 failures**, debug APK assembled, and the Room schema JSON generated.
- GitHub Actions workflow `.github/workflows/build-apk.yml` runs `testDebugUnitTest assembleDebug`, re-runs `VoiceAssetsTest`, and uploads the debug APK.
- No production release or device QA is claimed.

## Voice coverage

- `app/src/main/assets/voice_fa.zip` contains 1,937 hash-named `.ogg` (Opus, 48 kHz mono, 24 kbps) clips.
- Distinct spoken texts across the curriculum: **1,609**. Covered: **1,609 (100%)**. Missing: 0.
- The 1,489 clips that were missing (Grade 1: 14, Grade 2: 530, Grade 3: 548, Grade 4: 226, Grade 5: 165, Grade 6: 198) were generated from the lesson texts with Mana-Persian-Piper (`fa_IR-mana-medium`, model license MIT, trained on ManaTTS CC0-1.0) via piper-tts, keyed by `SHA-1(text.trim())[:16]` (see `VOICE_CREDITS.md` and `tools/voice/build_voice_pack.py`).
- `VoiceAssetsTest` now asserts that every grade 1–6 spoken text has a bundled clip and that all sound effects load.
- Clips are synthetic neural speech, not human recordings; a native-speaker spot check of pronunciation before release is still recommended. The app keeps its fallback to cached neural TTS (needs internet/Firebase AI) or device TTS for dynamic texts.

## Room schemas and migrations

- Room schema export is enabled (`exportSchema = true`, KSP `room.schemaLocation` -> `app/schemas/`).
- `app/schemas/com.example.data.db.AppDatabase/2.json` is committed for database version 2.
- `AppDatabase.ALL_MIGRATIONS` contains `MIGRATION_1_2`; destructive fallback is forbidden and `MigrationCoverageTest` guards a contiguous 1..current chain. Updates never erase child progress.

## Release-readiness work (merged in PR #6, feature/release-readiness)

- Parent-gated child profile/data deletion implemented: Parent Area (behind the math gate) has per-profile delete with an explicit irreversible-confirmation dialog. The repository deletes progress, room items, badges and daily missions, then the profile; the oldest remaining profile becomes active (or onboarding when none remain). Covered by `ProfileDeletionTest` (Robolectric, in-memory Room).
- Billing placeholders hardened fail-safe: `isConfigured` is always false until the real SDKs are integrated, unknown SKUs return an error, purchases never fake success, and VIP unlocks only on verified Success/AlreadyOwned. Owner steps (store accounts, SKUs, RSA keys) are in `docs/BILLING.md`. Covered by `BillingFailSafeTest`.
- Persian `README.md` added (features, build, curriculum status, release notes).

## Remaining release blockers

- **Content review:** 373 of 381 lessons are still `needs_review` and must be checked against official textbooks.
- **Billing:** Bazaar/Myket adapters remain placeholders. The owner must create developer accounts, products and RSA keys, then integrate the real SDKs (see `docs/BILLING.md`).
- **AI tutor:** needs internet, Firebase AI and a real `google-services.json` (the build currently uses `MissingGoogleServicesStrategy.WARN`; without config the AI tutor is unavailable, while the rest of the app stays offline).
- **Device QA:** RTL, accessibility, font scaling, offline cold start, and process-death restoration remain outstanding.
