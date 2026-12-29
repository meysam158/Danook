# Danook Technical Audit and Curriculum Status

**Updated:** 2026-12-29  
**Remediation branch:** `fix/audit-hardening`

## Curriculum expansion

- Added playable, original supplementary lessons to grades 2–6.
- Grade 2 includes Persian, writing, mathematics, science, and Quran/religious-life learning. Grades 3–6 also include social studies.
- Each added subject currently contains one free unit with three playable lessons. Each lesson includes a learning goal, explanation, two story cards, a teaching card, a supported multiple-choice mini-game, and a final challenge.
- All new curriculum content remains marked `needs_review`. It is original supplementary content, not copied textbook pages and not yet certified as an exact chapter-by-chapter mapping to the official 1405–1406 books.
- The official Ministry textbook portal is https://chap.sch.ir/. Verify lesson order, terminology, exercises, and answers against those PDFs before changing any content to `verified`.
- Grade selector availability is now derived from playable curriculum data instead of hard-coding grade 1 as the only available grade.
- New units are free while Bazaar/Myket billing remains inactive.

## Verification caveat

The new lessons use supported `tap_correct` mini-games, each with one correct answer and two distractors. JSON is generated to match the app's curriculum model. CI and runtime decoding still need to pass. Subject-matter review against official textbook PDFs remains outstanding.

## Other known release blockers

- Bazaar/Myket billing adapters remain placeholders.
- AI/Gemini is not implemented in the offline Android app.
- Parent-only child profile/data deletion flow is not implemented.
- Room schema export and explicit migrations still need to be established.
- Device QA (RTL, accessibility, font scaling, offline cold start, and process-death restoration) remains outstanding.
