# AGENTS.md

Hafiz: a Quran memorisation quiz for Android, written in Kotlin with Jetpack Compose. The toolchain is mise; Android Studio is not needed. `README.md` is the user-facing reference (modes, styles, tasks, licences); this file covers how to work in the repo.

## Commands

Run every command from the repo root.

| Command | Use |
|---|---|
| `mise install` then `mise run setup` | First run: Temurin JDK 21 and the Android SDK in `.android-sdk/` |
| `mise run check` | **Required before calling any change done**: JVM + Robolectric tests, Android lint and compiling the screenshot instrumented test |
| `mise run test` | Tests only (`./gradlew :app:testDebugUnitTest`) |
| `./gradlew :app:testDebugUnitTest --tests 'suft.android.hafiz.domain.QuizLogicTest'` | One test class |
| `mise run build` | Debug APK → `dist/Hafiz-debug.apk` |
| `mise run mutashabihat` / `mise run mushaf-layout` / `mise run icons` | Regenerate the generated assets (python3, network) |
| `mise run lint` | Android lint only |
| `mise run coverage` | Tests with JaCoCo; HTML report, no gate in CI |
| `mise run pages` | Build the GitHub Pages site locally into `_preview/hafiz/` (podman) |
| `mise run reciters` | Check every reciter's ayah files on everyayah.com (python3, network) |
| `mise run install` / `run` / `logcat` | Install the debug APK via adb, launch it, follow its logs |
| `mise run keystore` / `release` / `bundle` / `play-upload` / `play-metadata` / `store-graphics` | Release signing, bundles and the Play listing; read README → Build it first |
| `mise run screenshots` | Regenerate every screenshot: `screenshots-extra` (JVM, Roborazzi, all 7 languages, one shot per settings card) then `screenshots-play` (headless emulator from a snapshot, KVM, instrumented test in `app/src/androidTest`; 8 framed shots in all 7 locales). Counts, locales and output folders are in the task descriptions in `mise.toml` |

CI: `build.yml` runs test, lint, the debug build and the release bundle; `release.yml` publishes a signed GitHub Release for each `v*` tag; `reciters.yml` runs `mise run reciters` weekly; `pages.yml` deploys `docs/` to GitHub Pages.

## Layout

- `app/src/main/java/suft/android/hafiz/domain/`: pure Kotlin with no Android imports. Quran index, levels (`Levels.kt`, `CustomLevel.kt`), game modes, `QuestionGenerator`, `ThemeIndex`, `Mutashabihat`, `MushafLayout`, the quick games (`Revelation.kt` Makki or Madani, `SurahOrder.kt` Surah order), stats. Keep it Android-free so it stays unit-testable.
- `data/ProgressRepository.kt`: DataStore (scores, stats, settings). `audio/`: reciters, ExoPlayer, disk cache. `reminders/`: reminder rules (pure), alarm scheduler, notifier, receivers. `ui/`: Compose screens and ViewModels.
- `app/src/test/`: JVM tests on the real bundled Quran text, plus Robolectric UI tests. Load assets through `testing/TestData.kt` (`TestData.quran`, `.mutashabihat`, `.mushafLayout(edition)`).
- `tools/`: python generators and checkers behind the mise tasks.

## Code style

- Follow `.editorconfig`: UTF-8 and LF; 4-space indent; Kotlin max line 120 with trailing commas allowed; 2-space indent for TOML, XML and YAML.
- Dependency versions live only in `gradle/libs.versions.toml`; after changing one, refresh `gradle/verification-metadata.xml` with the command in README → Versions.
- UI text: every non-Quran string goes through the `Strings` interface in `ui/i18n/Strings.kt`. Add each new member to every language object (`ArabicStrings`, `EnglishStrings`, `GermanStrings`, `SpanishStrings`, `FrenchStrings`, `ItalianStrings`, `PortugueseStrings`, one file each in `ui/i18n/`), and format numbers with `number()` (Arabic-Indic digits in Arabic). Every non-Arabic language takes the Latin path: LTR, Inter, ASCII digits, transliterated surah and reciter names. Quran text always stays Arabic.

## Data and licences

- `app/src/main/assets/quran_simple.xml` is the Tanzil text: never modify it, and keep its licence header.
- `assets/mutashabihat.txt`, `assets/mushaf_layout_v1.txt`, `assets/mushaf_layout_v2.txt` and `res/drawable/ph_*.xml` / `hi_*.xml` are generated. Never hand-edit them; change `tools/` (hand-curated pairs go in `tools/mutashabihat_supplement.txt`; icons are listed in `tools/icons.py` and used through `ui/icons/HafizIcons.kt`) and rerun the mise task (`mutashabihat`, `mushaf-layout`, `icons`).
- Never commit signing material or local config: `keystore.properties`, `*.jks`, `local.properties`, `.env*` (see `.gitignore`).

## Keep docs in sync

Update these in the same change as the code. A change is not done while one of them describes old behaviour.

- **`ALGORITHMS.md`**: when behaviour changes in how prompts are chosen or answer options are built. That covers:
  - `domain/QuestionGenerator.kt` (prompt pool, deck/recent window, traps, wrong-option picking, constants);
  - `domain/ThemeIndex.kt` (relatedness);
  - `domain/Mutashabihat.kt` (look-alike data);
  - `domain/MushafLayout.kt` (cells);
  - `domain/Levels.kt` (surah ranges, openings, practice levels);
  - `domain/GameMode.kt` (`trapOptions`, `wholeQuranOnly`, `offers`);
  - `domain/SurahOrder.kt` and `domain/Revelation.kt` (how the quick games deal rounds: section 7);
  - `GameStyle` (styles, `hasLookAlikes`).

  Edit the affected mermaid diagram(s) and the Summary table; add a section for a new style or mode. Check every number in the doc (weights, window sizes, trap counts) against the code constants.
- **`README.md`**: when modes, styles, level counts, questions per round, mise tasks, project layout, the test class list, assets, versions or licences change.
- **`docs/privacy-policy.md`** and the Data safety section of `fastlane/play-console.md`: when data leaving the device changes (new network endpoint, new SDK, backup rules).
- **`fastlane/metadata/android/*/`** (ar, en-US, de-DE, es-ES, fr-FR, it-IT, pt-BR): when modes, styles, level counts or the reciter count change; add `changelogs/<versionCode>.txt` (every locale) for every release.
- **How-to-play text** in `ui/i18n/Strings.kt` (every language object: the `guide*` members and the style/mode titles and subtitles): when the rules a player sees change (modes, levels, mastery, lives).
- **Screenshots** (`fastlane/metadata/android/*/images/phoneScreenshots/`, 1–4 shown in `README.md`; extras per language in `fastlane/screenshots-extra/`, not uploaded): rerun `mise run screenshots` when any of these visibly change, or when a tagline in `app/src/androidTest/java/suft/android/hafiz/screenshots/Taglines.kt` changes:
  - the main menu, the quiz screens, Statistics → Surahs, the game modes;
  - the Surah order round, the Makki or Madani and Survival result screens;
  - the load screen, the Credits page, the Settings page, How to play, the levels list.

## Commits

Use Conventional Commits with an imperative description that starts lowercase, `type(scope): description`, and imperative `- ` bullets in the body. Mark breaking changes with `!` and a `BREAKING CHANGE:` footer. Examples from history:
`feat(modes): restrict Mutashabihat to the whole Quran without levels`, `docs: add answer-option algorithm documentation`. Types in use: `feat`, `fix`, `refactor`, `style`, `docs`, `chore`, `ci`, `test`.
