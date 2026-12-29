# Danook Technical Audit and Curriculum Status

**Updated:** 2026-12-29  
**Remediation branch:** `fix/audit-hardening`

## Curriculum expansion and official source mapping

- Expanded playable original supplementary lessons across grades 1–6.
- Current total: **219 playable lessons**.
  - Grade 1: 23
  - Grade 2: 106
  - Grade 3: 21
  - Grade 4: 21
  - Grade 5: 21
  - Grade 6: 27
- Grade 2 now has 106 lessons across six subjects: Persian (17), writing (17), mathematics (24), science (14), Hediyeh (20), and Quran (14).
- Grade-two Persian and writing units are grouped under the seven chapter themes listed in the official textbook. Mathematics is organized across the eight chapters of the official grade-two math book. Science, Hediyeh, and Quran lessons are structured around the official contents/lesson titles.
- The official 1405–1406 textbook catalog and PDFs were consulted for the grade-two books. Their book codes are C201 (Quran), C202 (Hediyeh), C203 (Persian), C204 (writing), C205 (mathematics), and C206 (science).
- Grades 1, 3, 4, 5 and 6 have playable supplementary lessons but are not yet fully mapped lesson-by-lesson to every official textbook chapter.
- All newly authored content remains marked `needs_review`. It is original supplementary content, not copied textbook passages, and is not certified as complete or officially endorsed. Review lesson sequence, terminology, educational progression and answer keys against the PDFs before changing any status to `verified`.
- Grade selector availability derives from actual playable curriculum data.
- Added units are free while Bazaar/Myket billing remains inactive.

Official Ministry textbook portal: https://chap.sch.ir/school-books

## Verification

- JSON syntax, lesson IDs, supported mini-game type and exactly-one-correct-answer structure are checked programmatically.
- Debug APK assembly and Kotlin compilation succeeded in CI; the previous CI failure was caused by the template Robolectric test using SDK 36. It has been adjusted to SDK 35. A new CI run against the latest commit is still required.
- No production release or device QA is claimed.

## Other known release blockers

- Bazaar/Myket billing adapters remain placeholders.
- AI/Gemini is not implemented in the offline Android app.
- Parent-only child profile/data deletion flow is not implemented.
- Room schema export and explicit migrations still need to be established.
- Device QA (RTL, accessibility, font scaling, offline cold start, and process-death restoration) remains outstanding.
