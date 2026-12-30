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
