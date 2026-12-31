# Danook Technical Audit and Curriculum Status

**Updated:** 2026-12-29  
**Remediation branch:** `fix/audit-hardening`

## Curriculum expansion and official source mapping

- Expanded playable original supplementary lessons across grades 1–6.
- Current total: **295 playable lessons**.
  - Grade 1: 23
  - Grade 2: 106
  - Grade 3: 97
  - Grade 4: 21
  - Grade 5: 21
  - Grade 6: 27
- Grade 2 has 106 lessons across six subjects: Persian (17), writing (17), mathematics (24), science (14), Hediyeh (20), and Quran (14). Its Persian/writing units follow the seven textbook chapter themes; mathematics is structured across the eight chapters; science, Hediyeh and Quran lessons use official lesson titles.
- Grade 3 has 97 lessons: Persian (17), writing (17), mathematics (3), science (14), Hediyeh (20), social studies (23), and Quran (3). Persian/writing follow the seven chapter themes; science and social studies use official lesson titles and chapter groupings.
- Official grade-two PDFs consulted: C201 (Quran), C202 (Hediyeh), C203 (Persian), C204 (writing), C205 (mathematics), and C206 (science).
- Official grade-three PDFs consulted: C302 (Hediyeh), C303 (Persian), C304 (writing), C306 (science), and C307 (social studies). Grade-three math and Quran are not yet mapped to their official lesson sequence.
- Grades 1, 4, 5 and 6 have playable supplementary lessons but are not yet fully mapped lesson-by-lesson to every official textbook chapter.
- All newly authored content remains marked `needs_review`. It is original supplementary content, not copied textbook passages, and is not certified as complete or officially endorsed. Review lesson sequence, terminology, educational progression and answer keys against the official PDFs before changing any status to `verified`.
- Grade selector availability derives from actual playable curriculum data.
- Added units are free while Bazaar/Myket billing remains inactive.

Official Ministry textbook portal: https://chap.sch.ir/school-books

## Verification

- Programmatic integrity check: 295 playable lessons across six grade files, 295 unique lesson IDs, supported `tap_correct` games with exactly one correct answer.
- Added an Android/Robolectric test to decode all six curriculum assets and verify lesson IDs and answer structure.
- The previous CI run passed Kotlin compilation, unit tests and debug APK assembly after changing the template Robolectric test to SDK 35. A fresh run including the latest curriculum-integrity test is pending.
- No production release or device QA is claimed.

## Other known release blockers

- Bazaar/Myket billing adapters remain placeholders.
- AI/Gemini is not implemented in the offline Android app.
- Parent-only child profile/data deletion flow is not implemented.
- Room schema export and explicit migrations still need to be established.
- Device QA (RTL, accessibility, font scaling, offline cold start, and process-death restoration) remains outstanding.

## Curriculum expansion branch (2026-12-31)

Branch: `feature/curriculum-grades-1-6-expansion` (separate branch for owner review; not merged to main).

- Playable lessons expanded from **381 to 626** (+245 original supplementary lessons).
  - Grade 1: 25 → 63 (farsi 18, math 14, science 11, quran 10, writing 10)
  - Grade 2: 106 (unchanged)
  - Grade 3: 115 → 124 (Quran gap filled: 3 → 12)
  - Grade 4: 51 → 104 (farsi 15, writing 11, math 21, science 15, hediye 15, social 17, quran 10)
  - Grade 5: 39 → 102 (farsi 15, writing 11, math 21, science 15, hediye 15, social 15, quran 10)
  - Grade 6: 45 → 127 (farsi 16, writing 11, math 21, science 17, hediye 15, social 17, quran 10, thinking 10, technology 10)
- Each new lesson has **3 game stages + 1 final challenge** (980 new stages) using the existing supported `tap_correct` mechanic; no schema or game-engine code changed.
- Alignment: official Ministry textbook titles/chapters via https://chap.sch.ir/school-books (book codes already recorded per subject, e.g. 101–106, 301, 401–407, 501–507, 601–607/612/617). Science grade 5 (12 lessons) and grade 6 (14 lessons) follow official lesson order; Farsi/Hediyeh/Social follow official chapter themes.
- All new content is original supplementary material (no copied textbook passages), marked `needs_review`. Review sequence, terminology and answer keys against official PDFs before changing any status to `verified`.
- Validation: programmatic check of all six assets — 626 unique playable lesson IDs, every playable lesson has mini-games, every `tap_correct` game/final has exactly one correct option. `CurriculumAssetsTest` expected count updated 381 → 626.
