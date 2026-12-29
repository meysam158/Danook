# Danook Technical Audit and Curriculum Status

**Updated:** 2026-12-29  
**Remediation branch:** `fix/audit-hardening`

## Curriculum expansion and official subject catalog

The subject catalog has been aligned with the Ministry's official elementary book list for academic year 1405–1406. Each subject stores its official book code and a link to its official catalog page on chap.sch.ir.

- Grade 1: Persian, writing, mathematics, science, and Quran.
- Grade 2: Persian, writing, mathematics, science, Quran, and Hediyeh.
- Grades 3–5: the grade-two subjects plus social studies.
- Grade 6: the grades 3–5 subjects plus Thinking & Research and Work & Technology.

The currently playable authored lesson count is **131**:
- Grade 1: 23
- Grade 2: 18
- Grade 3: 21
- Grade 4: 21
- Grade 5: 21
- Grade 6: 27

Each added lesson includes a learning goal, explanation, story cards, a teaching card, a supported multiple-choice mini-game, and a final challenge. The grade selector derives availability from actual playable curriculum data.

## Important content status

All newly authored content remains marked `needs_review`. It is original supplementary content and is not copied textbook material. Although subject codes and official book links have been attached, this is **not yet a complete chapter-by-chapter transcription or verified coverage of every lesson/activity in the official books**. Lesson titles, sequence, vocabulary, reading passages, Quran recitation content, and answer keys must be reviewed against the current official PDFs before changing any content to `verified`.

Official primary textbook catalog: https://chap.sch.ir/school-books

## Verification caveat

The newly added lessons use supported `tap_correct` mini-games, each with one correct answer and two distractors. JSON syntax, lesson IDs, and the correct-answer structure have been checked programmatically. CI and Android runtime decoding still need to pass. Subject-matter review against official textbook PDFs remains outstanding.

## Other known release blockers

- Bazaar/Myket billing adapters remain placeholders.
- AI/Gemini is not implemented in the offline Android app.
- Parent-only child profile/data deletion flow is not implemented.
- Room schema export and explicit migrations still need to be established.
- Device QA (RTL, accessibility, font scaling, offline cold start, and process-death restoration) remains outstanding.
