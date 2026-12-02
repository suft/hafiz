# Hafiz

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/featureGraphic.png" width="600" alt="Hafiz">
</p>

<p align="center">
  <a href="https://github.com/suft/hafiz/actions/workflows/build.yml"><img src="https://github.com/suft/hafiz/actions/workflows/build.yml/badge.svg?branch=main" alt="build"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/licence-MIT-blue" alt="MIT licence"></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 7.0+ (minSdk 24)">
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin, Jetpack Compose">
  <img src="https://img.shields.io/badge/languages-Arabic%20%C2%B7%20English%20%C2%B7%20Deutsch%20%C2%B7%20Espa%C3%B1ol%20%C2%B7%20Fran%C3%A7ais%20%C2%B7%20Italiano%20%C2%B7%20Portugu%C3%AAs-informational" alt="Languages: Arabic, English, German, Spanish, French, Italian, Portuguese">
</p>

A Quran memorisation quiz for Android, written in **Kotlin + Jetpack Compose** with a **mise** toolchain.

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="200" alt="Main menu">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="200" alt="Guess the Surah question">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="200" alt="Where's the Ayah? question">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="200" alt="Statistics, Surahs tab">
</p>
<p align="center">
  <img src="fastlane/metadata/android/ar/images/phoneScreenshots/1.png" width="200" alt="Main menu (Arabic)">
  <img src="fastlane/metadata/android/ar/images/phoneScreenshots/2.png" width="200" alt="Guess the Surah question (Arabic)">
  <img src="fastlane/metadata/android/ar/images/phoneScreenshots/3.png" width="200" alt="Where's the Ayah? question (Arabic)">
  <img src="fastlane/metadata/android/ar/images/phoneScreenshots/4.png" width="200" alt="Statistics, Surahs tab (Arabic)">
</p>

| Question style | What you do | Levels | Questions / round (Regular) |
|---|---|---|---|
| **آية وسورة** (guess the surah) | Read/hear an ayah and pick the surah it's from | 20 | 20 |
| **آيات** (next ayah) | Read/hear an ayah and pick the one that follows it | 25 | 10 |
| **أين الآية؟** (where's the ayah) | Read/hear an ayah and pick where it starts in the Madinah mushaf (1405H or 1421H print) | 25 | 10 |

From the main menu, **Play** opens the **game modes**; pick a mode, then a question style and a level (Mutashabihat has no levels: it always plays the whole Quran). **How to play** explains the styles, modes, levels and settings in the app.

Above the level table of Regular and Survival (whose built-in levels are grouped into short, middle and long surahs and the whole Quran, with mastered levels folded away), the **custom levels** section lets you save your own levels: several surahs, or several juz' (a juz' is its exact ayahs, bundled in `domain/Juz.kt`), never mixed. They are shared by all three question styles (Guess the Surah needs a selection that spans at least two surahs), get a name from the selection or one you type, can be reordered in the section's edit mode, and keep their own best score per style and mode; changing the selection resets those scores. Custom levels are not counted in the built-in totals ("mastered", points), the Styles and Modes badges or Statistics → Overview.

| Game mode | How it ends | Score |
|---|---|---|
| **عادي** (Regular) | After a fixed-length round | Correct answers out of the round |
| **البقاء** (Survival) | First wrong answer | Correct answers in a row |
| **المتشابهات** (Mutashabihat) | Third wrong answer | Correct answers; the wrong options are *mutashabihat* traps: surahs and next ayahs that resemble the right answer |

In guess-the-surah, wrong surahs are drawn from the whole level, weighted by surah length and (Regular, Survival) by how many of the ayah's words they share, how close their typical ayah length (geometric mean of words per ayah) is to the answer's and whether they were revealed in the same place (Makkah or Madinah), so no option stands out by number, length, topic or style. The word overlap is computed on the device from the bundled Tanzil text (`domain/ThemeIndex.kt`); no topic data set is used. Regular and Survival also swap in one *mutashabihat* look-alike (a surah or next ayah from the same level that resembles the answer) when the prompt has one.

Survival keeps a best score per level; Mutashabihat keeps one best score per style. Their games show up in **إحصائيات** (stats: overall and per-style accuracy, shown once enough questions were answered; the surahs to review, with a "Review weak surahs" round that deals one question per weak surah, the longest unpractised first; per-mode games played, best score, average and longest streak) and its activity history, where the score trend marks the chance level of the style. A day counts towards the day streak after 10 answers, and one missed day is forgiven. A surah's strength is its last 10 answers; "Where's the Ayah?" answers are left out of it because two options are a coin flip. Home offers "Continue" with the last level played.

**مكية أم مدنية** (Makki or Madani) sits next to the modes on the Play screen. It has no styles or levels: five surahs, each answered Makki or Madani (equal chance of each; revelation places are quran.com's `revelation_place`, bundled in `domain/Revelation.kt`). The card shows the best score and every finished game appears in the activity history.

**ترتيب السور** (Surah order) is the second quick game, below Makki or Madani on the Play screen, again with no styles or levels. A game is five rounds; each round offers four random surahs from the whole Quran (all twenty in a game are different) and the player taps them in mushaf order. A tap moves a surah into the next numbered slot, a tap on a filled slot puts it back, and the round is judged once the player has placed all four, so a surah can still be taken back until the last tap. The four slots and the surahs still to place (two per row) fit a phone screen without scrolling. A round counts only when the whole order is right, so the score is out of 5. The card shows the best score and every finished game appears in the activity history.

**أين الآية؟** (Where's the Ayah?) shows an ayah and asks which page of the open Madinah mushaf it starts on (1405H or 1421H print, chosen in Settings): the right or left page, as two buttons with arrow icons and the right page on the right. It reuses the next-ayah levels and is not offered in Mutashabihat mode (its options are fixed, with no look-alikes). Ayahs whose identical copy starts on the other side are never asked.

Recitations stream from [everyayah.com](https://everyayah.com) (26 reciters). Quran text: [Tanzil](https://tanzil.net) (Simple, v1.0.2).

The interface language (Arabic, English, German, Spanish, French, Italian or Brazilian Portuguese; a fresh install follows the device language when it is one of these, else English) and the mushaf print that Where's the Ayah? uses (1405H v1, the default, or 1421H v2) are chosen in Settings, the gear button on the main menu; scores and statistics are shared by both prints. Settings is a list in four groups: **App** (language, and the theme: follow the system, light or dark), **Quran text** (the size of all Quran text, the question prompts and the Next Ayah answers: 14 to 32 sp in steps of 1, default 22; on screen the text never exceeds 48 sp after the system font scale; with a live preview; and the mushaf print), **Quiz** (whether the quiz moves on by itself after an answer; whether touching the options after an answer holds it until Next is tapped (off by default, and only available while auto-advance is on); how long it waits first, set apart for a correct answer (default 1.2 s) and a wrong one (default 2.2 s) with sliders from 0.5 to 8 s in steps of 0.1 s, greyed out while auto-advance is off and lengthened further by the system's accessibility timeout; the reciter; and whether recitations play automatically) and **Reminders** (two notifications, both off by default and sent by the device alone: a daily reminder at a time you pick, default 20:00, on the weekdays you pick, skipped on a day whose 10 streak answers are already done; and a streak reminder at its own time, default 21:00, every day, sent only while a streak is running and today's 10 answers are still missing; tapping either opens the app; Android 13 and later ask for the notification permission when one is turned on). Reminders use inexact alarms, so one can arrive a few minutes late. The reciter and auto-play can also be changed inside a quiz. On Android 13 and later the language is also the app's language in the system settings (Apps → Hafiz → Language), and changing either one changes both. The Quran text is always Arabic.

---

## Build it

You only need [mise](https://mise.jdx.dev/getting-started.html) and `curl`/`unzip`. mise installs the JDK and the tasks download the Android SDK, so Android Studio isn't required.

```bash
cd hafiz
mise trust          # allow this project's mise.toml
mise install        # Temurin JDK 21 and gplay (Google Play CLI)
mise run setup      # Android cmdline-tools + platform 37 + build-tools (first run only)
mise run build      # -> dist/Hafiz-debug.apk
```

Install on a phone with USB debugging enabled: `mise run run` (installs and launches it), or copy `dist/Hafiz-debug.apk` to the phone.

### All tasks (`mise tasks`)

| Task | What it does |
|---|---|
| `setup` / `sdk` | Download the Android SDK into `.android-sdk/` (or use `$ANDROID_HOME` if it's already set) and write `local.properties` |
| `build` (`b`) | Debug APK → `dist/Hafiz-debug.apk` |
| `release` | Minified release APK → `dist/Hafiz-release.apk` |
| `bundle` | Release `.aab` for Google Play |
| `play-upload [track]` | Build the release `.aab` and upload it to a Play track (default `internal`) with `changelogs/<versionCode>.txt` as release notes; `--dry-run` checks it without publishing (needs [gplay](https://gplay.sh) credentials) |
| `play-metadata` | Validate the store listing and graphics in `fastlane/metadata/android` and diff them against Play; `--confirm` publishes them (needs gplay credentials) |
| `store-graphics` | Play Store icon and feature graphic → `fastlane/metadata/android/{en-US,ar}/images/` (ImageMagick 7) |
| `screenshots` | Regenerate every screenshot: `screenshots-extra`, then `screenshots-play` |
| `screenshots-play` | The 8 Play screenshots per locale (1080×1920, each with a localized tagline above the screen; menu, questions, statistics, game modes, Surah order round) in all 7 locales → `fastlane/metadata/android/<locale>/images/phoneScreenshots/` (uploaded to Play). An instrumented test drives the app on a headless emulator that boots from a saved snapshot (python3, KVM; the first run downloads the emulator and saves the snapshot) |
| `screenshots-extra` | Extras in all 7 languages (load screen, credits, one shot per settings card, how to play, levels, Makki or Madani, Survival result) rendered on the JVM with Roborazzi → `fastlane/screenshots-extra/<locale>/` (not uploaded; no emulator) |
| `video` | Narrated preview videos in `dist/video/` (not committed): `Hafiz-landscape.mp4` (1920×1080, at most 85 s) and `Hafiz-vertical.mp4` (1080×1920, at most 60 s). The app is recorded on the screenshots emulator (`VideoFlowsTest`), Claude Code (`claude -p`, signed in) writes the narration, the narrator voice set in `tools/video/voice.toml` (a VoxCPM2 voice of `voice.py`; the engine is a uv project of its own, `tools/video/engines/voxcpm`) speaks it with the Arabic terms said as in `tools/video/pronunciation.toml`, headless Chromium draws the scenes and ffmpeg encodes them; the outro says the voice is AI-generated. `--voice el-<name>-arabic|ipa` uses an ElevenLabs voice of `[elevenlabs.voices]` in `voice.toml` instead (Eleven v4, `ELEVENLABS_API_KEY`; the free plan requires `elevenlabs.io` in published titles, and the outro credits it). Options `--format`, `--new-script`, `--rerecord`, `--keep`, `--voice`, `--device`; the emulator helpers are imported from `tools/screenshots.py`; the script in `build/video/<lang>/<format>/script.json` can be edited by hand and is reused. Needs KVM, ffmpeg, uv and network on the first run (models, Chromium, one recitation) |
| `video-voices` | Audition the narrator candidates: renders one test paragraph with each voice into `dist/video/voices/<id>.wav` and times it (`--only <ids>`, `--device cpu\|rocm`; network on the first run for the models; ElevenLabs clips are cached, so a repeat costs no credits) |
| `video-design` | Design ElevenLabs narrator voices (Voice Design API: paid plans only; `ELEVENLABS_API_KEY`): three previews per description of `DESIGNS` in `tools/video/voice.py` into `dist/video/designs/` (`--only <names>`); `--keep <name>-<n>` saves one to the account (one custom voice slot) and adds it to `tools/video/voice.toml` as the candidates `el-<name>-<n>-arabic` and `el-<name>-<n>-ipa` |
| `keystore` | Create `release.jks` + `keystore.properties` for release signing |
| `mutashabihat` | Regenerate `assets/mutashabihat.txt` from Aswaatul Qurraa (python3) and merge the supplement |
| `mushaf-layout` | Regenerate `assets/mushaf_layout_v1.txt` and `mushaf_layout_v2.txt` (the page and line of every ayah in the 1405H and 1421H Madinah mushaf prints) from quran.com (python3) |
| `icons` | Regenerate the Phosphor and Hugeicons vector drawables in `res/drawable/` from pinned Iconify packages (python3) |
| `pages` | Build the GitHub Pages site (landing pages in English and Arabic, privacy policy) into `_preview/hafiz/` with GitHub's Jekyll image (podman); preview with `python3 -m http.server -d _preview 4000` and open `http://localhost:4000/hafiz/` |
| `reciters` | Check that every reciter has all 6236 ayah files on everyayah.com (python3) |
| `test` (`t`) | JVM unit tests (quiz logic, progress, stats) and Robolectric UI tests |
| `coverage` | The same tests with JaCoCo: line and branch coverage, HTML report in `app/build/reports/jacoco/jacocoDebugUnitTestReport/html/index.html` (no gate in CI) |
| `lint` / `check` | Android lint / tests + lint |
| `install`, `run`, `logcat` | Install on a device via adb, launch it, follow its logs |
| `clean` | Delete build outputs |

**Release signing.** A release build needs a real key: run `mise run keystore` once (then back up `release.jks` and its password; both files are git-ignored), or set `HAFIZ_KEYSTORE_FILE`, `HAFIZ_KEYSTORE_PASSWORD`, `HAFIZ_KEY_ALIAS` and `HAFIZ_KEY_PASSWORD`. Without one, `assembleRelease` stops with an explanation instead of silently signing with the public debug key. For a local test build only, set `HAFIZ_ALLOW_DEBUG_SIGNING=1` (CI's build workflow does); never distribute such an APK. Pushing a `v<versionName>` tag runs `.github/workflows/release.yml`, which first checks that the tagged commit is on `main`, then signs with the `HAFIZ_KEYSTORE_BASE64`/`HAFIZ_KEY*` repository secrets and attaches the APK and AAB to a GitHub Release.

**Debug build.** It uses the package name `suft.android.hafiz.debug`, so it installs alongside the release build.

**Android Studio** works too: open the folder and it will use the Gradle wrapper. Run `mise run sdk` first, or let Studio create `local.properties` itself.

---

## Project layout

```
mise.toml                        tools (JDK, gplay), env (ANDROID_HOME), tasks
gradle/libs.versions.toml        all dependency versions
app/src/main/
  assets/quran_simple.xml        Tanzil Quran text (verbatim, keep the licence header)
  assets/mutashabihat.txt        similar-ayah pairs for Mutashabihat mode (generated: mise run mutashabihat)
  assets/mushaf_layout_v1.txt    page and line where each ayah starts in the Madinah mushaf, 1405H print (generated: mise run mushaf-layout)
  assets/mushaf_layout_v2.txt    the same for the 1421H print
  java/suft/android/hafiz/
    domain/                      pure Kotlin: Quran index, XML parser, levels, question generator, stats
    data/ProgressRepository.kt   DataStore: best scores, per-surah stats, settings
    reminders/                   reminder rules (pure), alarm scheduler, notifier and broadcast receivers
    audio/                       reciters, ExoPlayer wrapper, disk cache
    ui/                          Compose: home, settings, credits, modes, guide, levels, quiz (+ViewModel), stats, theme, icons (HafizIcons)
  res/font/                      Amiri, Rakkas, Marhey, Inter, IBM Plex Sans Arabic (all OFL)
  res/drawable/                  Phosphor and Hugeicons vector icons (generated: mise run icons), the hand-drawn rub el hizb ornament
  res/drawable-nodpi/            Hafiz artwork, monochrome icon (own work)
tools/mutashabihat.py            regenerates assets/mutashabihat.txt from Aswaatul Qurraa (python3; --offline only merges the supplement)
tools/mutashabihat_supplement.txt  hand-curated pairs for the surahs the source does not cover
tools/check_reciters.py          checks every reciter's files on everyayah.com (also .github/workflows/reciters.yml)
tools/mushaf_layout.py           regenerates assets/mushaf_layout_v1.txt and mushaf_layout_v2.txt from the quran.com API (python3)
tools/icons.py                   regenerates res/drawable/ph_*.xml and hi_*.xml from the pinned Iconify packages (python3)
tools/screenshots.py             boots the emulator from a snapshot and runs the instrumented screenshot test per language (mise run screenshots-play)
tools/video/                     the `mise run video` pipeline (uv project: record.py, script.py, lexicon.py + pronunciation.toml, voice.py + voice.toml, voices.py, timeline.py, render.py, stage/ HTML scenes; engines/voxcpm is the TTS engine's own uv project)
tools/pages.sh                   assembles docs/, the en-US and ar Play screenshots, the icon and the web fonts into one folder for Jekyll (mise run pages, pages.yml)
.gplay/config.json               pins the Play package (suft.android.hafiz) for gplay
docs/                            GitHub Pages site (Jekyll): landing page (en, ar) and privacy-policy.md; built with the store screenshots and fonts by tools/pages.sh and .github/workflows/pages.yml (https://suft.github.io/hafiz/)
fastlane/                        Play listing text and graphics (metadata/android/<locale>, 7 locales) and play-console.md (console answers)
app/src/test/                    JVM tests on the real Quran text (QuizLogicTest, QuestionCorrectnessTest, MushafLayoutTest, RevelationQuizTest, SurahOrderQuizTest, StatsTest, ProgressTest, ProgressStoreTest, ReminderRulesTest, StringsTest, StringsContractTest, RecitersTest, PlaybackStatusTest, BundledLicenceTest)
                                 and Robolectric UI tests (AppContainerTest, RecitationPlayerTest, ReminderSchedulerTest, ReminderNotifierTest, HafizRootTest, HomeScreenTest, QuizContentTest, QuizLifecycleTest, QuizViewModelTest, RevelationViewModelTest, SurahOrderViewModelTest, SurahOrderScreenTest, NavigationTest, OverviewTabTest, SurahsTabTest, ActivityTabTest, StatsScreenTest, LevelsScreenTest, CustomLevelScreenTest, SettingsScreenTest, TodayTest); all run in `mise run test`
app/src/androidTest/             StoreScreenshotsTest, Taglines and StoreFrame: the Play screenshots, taken on an emulator (mise run screenshots-play)
                                 VideoFlowsTest: the preview-video recordings (UiAutomator, mise run video)
                                 ExtraScreenshotsTest (in app/src/test) renders the extras with Roborazzi and is skipped unless `mise run screenshots-extra` records it
```

### Versions
AGP 9.4.1 · Gradle 9.8.2 · Kotlin 2.4.21 · Compose BOM 2026.09.00 · Media3 1.11.1 · JaCoCo 0.8.13 (coverage report only) · Roborazzi 1.80.0 (screenshots only) · compileSdk 37 · targetSdk 37 · minSdk 24.

All versions are in `gradle/libs.versions.toml`. Android Studio's *Upgrade Assistant* can bump them. Dependency checksums are verified against `gradle/verification-metadata.xml`; after changing a version, run `./gradlew --write-verification-metadata sha256 :app:testDebugUnitTest :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest :app:jacocoDebugUnitTestReport` and commit the updated file.

---

## Licences & credits
- **This project's code** is under the [MIT licence](LICENSE). It does not cover the third-party and bundled material below: the Quran text, fonts and icons keep their own licences, the mutashabihat data (`assets/mutashabihat.txt`) is used with its owners' permission and is not licensed for reuse, and `assets/mushaf_layout_v1.txt` and `assets/mushaf_layout_v2.txt` are derived from quran.com data.
- **Quran text:** Tanzil Project, CC BY 3.0. The text must not be modified and the source must be credited with a link; the credits screen (the ⓘ button on the main menu) does this.
- **Recitations:** streamed from everyayah.com. One clip is truncated on the server and cannot be fixed here: `mahmoud_ali_al_banna_32kbps/012067.mp3` (surah 12, ayah 67). `mise run reciters` (also a weekly GitHub workflow) checks that every reciter has all 6236 files and lists known defects as warnings.
- **Mutashabihat mode:** ayah pairs derived from the data of [Aswaatul Qurraa](https://www.aswaatulqurraa.com/mutashabihat/), © Team Aswaatul Qurraa; only ayah references and a similarity score are bundled, and the credits screen credits the source. No licence is stated on the site; the developer has Team Aswaatul Qurraa's permission to use the data in Hafiz. The source covers 106 of the 114 surahs; `tools/mutashabihat_supplement.txt` adds hand-curated pairs for the other eight (99, 102, 106, 108, 109, 111, 113, 114) so Mutashabihat mode has traps for them too. Review those pairs before a release.
- **Where's the Ayah?:** the page and line where each ayah starts in the Madinah mushaf (the 1405H print, KFGQPC v1, and the 1421H print, KFGQPC v2: both 604 pages of 15 lines) come from the [quran.com API](https://api.quran.com/api/v4) (`v1_page` / `line_v1` and `v2_page` / `line_v2` of each ayah's first word); only those numbers are bundled (`assets/mushaf_layout_v1.txt`, `assets/mushaf_layout_v2.txt`) and the credits screen credits the source.
- **Fonts:** Amiri / Amiri Quran, Rakkas, Marhey (the Bold instance of its variable font, Latin-script app title only), Inter and IBM Plex Sans Arabic are SIL Open Font License 1.1 (`assets/licenses/*-OFL.txt`). The credits screen lists the fonts and opens each bundled licence text (`BundledLicence`; `BundledLicenceTest` fails when a file in `assets/licenses/` is not listed).
- **Icons:** [Phosphor Icons](https://phosphoricons.com) (MIT, `assets/licenses/Phosphor-MIT.txt`) and [Hugeicons](https://hugeicons.com) free icons (MIT, `assets/licenses/Hugeicons-MIT.txt`: the Kaaba and the Prophet's Mosque), converted to vector drawables by `tools/icons.py`.
- **Artwork:** `res/drawable-nodpi/hafiz.png` (launcher icon, loading screen and the Play icon and feature graphic) and the launcher icons are the developer's own work, all rights reserved; the MIT licence does not cover them.
