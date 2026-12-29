# Danook Technical Audit

**Audit date:** 2026-12-29  
**Audited branch:** `main` at `e58d3b6`  
**Remediation branch:** `fix/audit-hardening`

## Scope and limits

Static review of the Android project, Gradle configuration, Room persistence, curriculum JSON assets, lesson/game flow, parent area, billing adapters, manifest, and GitHub Actions build. This is not a device QA pass. A successful CI build and tests are still required before calling the project build-verified.

## Fixes applied on this branch

1. **CI debug signing:** removed the hard-coded reference to a missing repository `debug.keystore`. Debug builds now use Gradle/Android's normal debug signing configuration.
2. **Repeat-play coin farming:** lesson coins are awarded only on the first successful completion of a level. Replaying a completed level no longer grants the same coin reward again.
3. **Streak calculation:** streaks now continue only when the previous activity was on the immediately preceding calendar day; same-day activity does not increment twice, and a missed day resets the streak.
4. **Profile grade synchronization:** the selected curriculum grade is restored from the active child's saved profile on startup and updated when switching profiles.
5. **Child-data backup:** automatic Android app backup is disabled to reduce unintended copying of children's local learning/profile data.
6. **Time-limit wording:** the parent setting is described as a per-session rest reminder, matching the current implementation, which resets when dismissed. It is not represented as a persistent daily quota.
7. **Unfinished game placeholders:** the future lab/timeline game placeholders no longer report a successful game completion when the child taps a continue button. They now fail closed until implemented.
8. **Database migration safety:** removed destructive fallback migration, which could silently erase local progress after a future schema change without a migration.
9. **Signing-key hygiene:** added JKS/keystore patterns to `.gitignore` so local signing material is less likely to be committed accidentally.
10. **Letter tracing:** removed the self-declared completion button; the child must cover most of the displayed guide path before the activity can complete.
11. **Unknown mini-game types:** unknown curriculum game types now fail closed as unsupported instead of silently falling back to the tap-picture game.
12. **Regression tests:** added unit tests for streak continuity/reset and one-time lesson coin rewards. CI now runs unit tests before assembling the debug APK.
13. **Android application identity:** set Gradle `applicationId` to `ir.hooshina.danook`, as confirmed by the owner before first publication. The internal Gradle `namespace` remains `com.example` for now because Kotlin source files currently use the `com.example` package; this does not change the installed package ID. A separate source-package migration can be done later if desired, with imports and generated `R`/BuildConfig references updated together.

## Findings still requiring product decisions or implementation

### Release blockers

- **Store billing is placeholder-only:** Cafe Bazaar and Myket classes currently return `GatewayNotActive` for purchases and restore operations. No purchase can unlock VIP yet. Implement and test each store SDK, product IDs, signature verification, purchase acknowledgement/consumption as appropriate, restore flow, and entitlement persistence before selling VIP.
- **Curriculum coverage is not six-grade complete:** grade 1 has three playable Persian levels and three playable math levels; grade 1 science and Quran are marked `needs_review` and have no playable levels. Grades 2–6 contain scaffold entries only; all their subjects are `needs_review` and have zero playable levels. Do not market all six grades as available.
- **Curriculum verification:** audit the lesson text, answer keys, media IDs, educational progression, and source references against the current official textbooks before changing any `needs_review` or `verified` status. A source URL/reference by itself is not proof that generated lesson content has been checked.
- **AI capability mismatch:** `metadata.json` declares a server-side Gemini capability and `.env.example` mentions a Gemini key, but the Android manifest has no Internet permission and the app dependencies contain no network/Gemini client. The current Android app is offline-only; an operational AI feature is not present.
- **Store readiness:** define the final app name, publisher identity, privacy policy, support contact, age rating, and store listing before release.

### Product and quality risks

- The parental gate is a simple arithmetic question, not strong authentication. It is a friction layer, not a security boundary. Do not rely on it to protect sensitive operations without server/store-side purchase validation.
- Parent area currently supports adding and switching child profiles but does not expose a profile/data deletion action. Add a clearly confirmed parent-only delete flow before release. Because automatic backup is disabled, uninstalling the app also removes locally stored progress; explain this clearly to parents or design a privacy-conscious export/restore path.
- Room schema export is disabled and no migration path is currently defined. Before changing the schema, add explicit Room migrations and enable schema export/version control.
- The session timer currently increments in the ViewModel while it exists, including periods when the app may be backgrounded. If the intended feature is actual foreground screen-time control, tie accounting to app foreground lifecycle and persist daily usage.
- Add broader automated tests for repository reward transactions, multiple profiles, daily missions, VIP gating, curriculum parsing, and every mini-game's win conditions.
- Perform RTL/layout checks on small screens and tablets, TalkBack/content-description checks, font scaling, offline cold-start, process-death restore, and real-device tests.
- Audit all game configurations for supported game types and ensure every game has a valid win condition. Future game types must not be marked playable until their implementation and tests exist.
- Review dependency versions and release shrinking/signing configuration before a production release.

## Current curriculum asset snapshot

| Grade | Status | Playable levels |
|---|---|---:|
| 1 | Partially populated | 6 |
| 2 | Needs review | 0 |
| 3 | Needs review | 0 |
| 4 | Needs review | 0 |
| 5 | Needs review | 0 |
| 6 | Needs review | 0 |

## Verification status

- Initial GitHub Actions run failed at `:app:validateSigningDebug` because `debug.keystore` was absent. The source compilation had not yet been proven by that run.
- Remediation branch includes a CI workflow change to run `testDebugUnitTest` and `assembleDebug`.
- Package ID `ir.hooshina.danook` has now been configured on the remediation branch; CI must verify the resulting build.
- Treat the fixes as **implemented but not yet CI-verified** until the latest workflow run completes successfully.
- No production APK, store submission, real payment, or device acceptance test is claimed by this report.
