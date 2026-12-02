#!/usr/bin/env python3
"""Captures the eight Play screenshots of every listing locale (1080x1920, with a tagline) on a headless emulator.

Boots a dedicated AVD (created on first run) from a saved snapshot (`hafiz_ready_3`, taken on the first run once the
system is set up), installs dist/Hafiz-debug.apk and the instrumented screenshot test, seeds the statistics and runs
`StoreScreenshotsTest` (app/src/androidTest) once per language. The test drives the real app, takes each capture
with UiAutomation and frames it with a localized tagline (StoreFrame); this script pulls the PNGs from the app's
files directory into fastlane/metadata/android/{ar,en-US,de-DE,es-ES,fr-FR,it-IT,pt-BR}/images/phoneScreenshots/{1..8}.png
(what Play uploads, at most 8). StoreFrame draws the phone around the capture (bezel, punch-hole camera and a
Pixel-style status bar over the emulator's own); nothing about the AVD's profile shows in the result.

  1 main menu, 2 a Guess the Surah question, 3 a Where's the Ayah? question, 4 Statistics -> Surahs tab,
  5 a Next Ayah question, 6 a Mutashabihat question, 7 the game modes (scrolled to the quick games),
  8 a Surah order round with two surahs placed.

The extra pictures in fastlane/screenshots-extra/ are made on the JVM by ExtraScreenshotsTest (mise run
screenshots-extra), not here.

Needs KVM, adb/sdkmanager/avdmanager on PATH and ANDROID_HOME set (mise does both). The first run downloads the
emulator and a system image (about 2 GB) into the SDK and cold-boots once to save the snapshot. Python 3 standard
library only.

Usage: python3 tools/screenshots.py [--lang en,ar] [--shots 1,3] [--keep]
(or: mise run screenshots-play, which builds both APKs first and takes everything)
"""
import argparse
import json
import os
import platform
import re
import struct
import subprocess
import sys
import tempfile
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
os.chdir(ROOT)

PKG = "suft.android.hafiz.debug"
APK = "dist/Hafiz-debug.apk"
TEST_APK = "app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
RUNNER = f"{PKG}.test/androidx.test.runner.AndroidJUnitRunner"
TEST_CLASS = "suft.android.hafiz.screenshots.StoreScreenshotsTest"
SHOTS = 8
# StoreScreenshotsTest's test methods, in shot order.
SHOT_TESTS = ["home", "guessSurah", "ayahPosition", "statistics", "nextAyah", "mutashabihat", "quickGames",
              "surahOrder"]
AVD = "hafiz_screenshots"
# Bump the suffix when prepare_system or the display size changes: a snapshot taken by an older version would keep the old state.
SNAPSHOT = "hafiz_ready_3"
PORT = 5580
SERIAL = f"emulator-{PORT}"
# A 20:9 phone screen at 420 dpi (Pixel-like); StoreFrame draws each capture into a 1080x1920 listing image, as Play
# takes nothing taller than 2:1.
WIDTH, HEIGHT, DENSITY = 1080, 2400, 420
FRAME_WIDTH, FRAME_HEIGHT = 1080, 1920
ABI = "x86_64" if platform.machine() in ("x86_64", "AMD64") else "arm64-v8a"
# API 33+ is needed for `cmd locale set-app-locales`. Not android-37.0: its current image (rev 7) crash-loops
# surfaceflinger on the software renderers, which restarts system_server every ~10 s.
IMAGE = f"system-images;android-36;google_apis_playstore;{ABI}"
IMAGE_DIR = f"system-images/android-36/google_apis_playstore/{ABI}"
OUT = {
    "ar": "fastlane/metadata/android/ar/images/phoneScreenshots",
    "en": "fastlane/metadata/android/en-US/images/phoneScreenshots",
    "de": "fastlane/metadata/android/de-DE/images/phoneScreenshots",
    "es": "fastlane/metadata/android/es-ES/images/phoneScreenshots",
    "fr": "fastlane/metadata/android/fr-FR/images/phoneScreenshots",
    "it": "fastlane/metadata/android/it-IT/images/phoneScreenshots",
    "pt": "fastlane/metadata/android/pt-BR/images/phoneScreenshots",
}
LANGUAGE = {"ar": "Arabic", "en": "English", "de": "German", "es": "Spanish", "fr": "French", "it": "Italian",
            "pt": "Portuguese"}
BUILD = ROOT / "build"
BOOT_TIMEOUT_S = 600


def fail(message):
    print(f"error: {message}", file=sys.stderr)
    sys.exit(1)


def run(cmd, **kwargs):
    return subprocess.run(cmd, check=False, capture_output=True, **kwargs)


def adb(*args, check=True, binary=False, input=None):
    result = run(["adb", "-s", SERIAL, *args], input=input)
    if check and result.returncode != 0:
        detail = (result.stderr + result.stdout).decode(errors="replace").strip()
        fail(f"adb {' '.join(args)} failed ({result.returncode}): {detail}")
    return result.stdout if binary else result.stdout.decode(errors="replace")


def sh(command, check=True):
    return adb("shell", command, check=check)


# ---------------------------------------------------------------------------------------------------------------
# Setup


def android_home():
    home = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if not home:
        fail("ANDROID_HOME is not set (run through mise)")
    return Path(home)


def preflight():
    if sys.platform.startswith("linux"):
        if not os.access("/dev/kvm", os.R_OK | os.W_OK):
            fail("KVM is required: /dev/kvm is missing or not writable")
    if not Path(APK).exists():
        fail("run mise run build first")
    if not Path(TEST_APK).exists():
        fail("run ./gradlew :app:assembleDebugAndroidTest first")


def ensure_sdk_packages(home):
    if (home / "emulator/emulator").exists() and (home / IMAGE_DIR).is_dir():
        return
    print("Installing the emulator and system image (first run only, about 2 GB)...")
    # Licences are only accepted once; the exit status of `yes` (SIGPIPE) is irrelevant.
    subprocess.run(f'yes | sdkmanager --sdk_root="{home}" --licenses > /dev/null', shell=True, check=False)
    subprocess.run(["sdkmanager", f"--sdk_root={home}", "--install", "emulator", IMAGE], check=True)


def avd_dir():
    """The AVD's directory as avdmanager reports it (it follows ANDROID_AVD_HOME and XDG_CONFIG_HOME)."""
    listing = run(["avdmanager", "list", "avd"]).stdout.decode()
    for block in listing.split("---------"):
        if re.search(rf"^\s*Name: {AVD}$", block, re.M):
            m = re.search(r"^\s*Path: (.+)$", block, re.M)
            if m:
                return Path(m.group(1).strip())
    fail(f"avdmanager does not list the {AVD} AVD")


def _uses_image(directory):
    config = directory / "config.ini"
    return config.exists() and f"image.sysdir.1={IMAGE_DIR}/" in config.read_text().replace(" = ", "=")


def ensure_avd():
    listed = run(["avdmanager", "list", "avd", "-c"]).stdout.decode().split()
    if AVD not in listed or not _uses_image(avd_dir()):
        print(f"Creating the {AVD} AVD...")
        created = run(["avdmanager", "create", "avd", "-n", AVD, "-k", IMAGE, "-d", "pixel_5", "--force"],
                      input=b"no\n")
        if created.returncode != 0:
            fail(f"avdmanager create avd failed: {created.stderr.decode(errors='replace').strip()}")
    config = avd_dir() / "config.ini"
    if not config.exists():
        fail(f"{config} not found after creating the AVD")
    wanted = {
        "hw.lcd.width": WIDTH,
        "hw.lcd.height": HEIGHT,
        "hw.lcd.density": DENSITY,
        "hw.keyboard": "no",
        "showDeviceFrame": "no",
    }
    lines = config.read_text().splitlines()
    seen = set()
    for i, line in enumerate(lines):
        key = line.split("=", 1)[0].strip()
        if key in wanted:
            lines[i] = f"{key}={wanted[key]}"
            seen.add(key)
    lines += [f"{key}={value}" for key, value in wanted.items() if key not in seen]
    config.write_text("\n".join(lines) + "\n")


def device_is_up():
    for line in run(["adb", "devices"]).stdout.decode().splitlines()[1:]:
        parts = line.split()
        if len(parts) == 2 and parts[0] == SERIAL and parts[1] == "device":
            return True
    return False


def boot(home, snapshot_ready):
    """Starts the emulator; returns its process, or None if one is already running (it is then left alone).

    With a saved snapshot the emulator resumes it (and never writes it back); without one it cold-boots.
    """
    if device_is_up():
        print(f"Reusing the running {SERIAL}")
        return None
    BUILD.mkdir(exist_ok=True)
    log_path = BUILD / "screenshots-emulator.log"
    print(f"Booting {AVD} {'from the ' + SNAPSHOT + ' snapshot' if snapshot_ready else '(cold)'} "
          f"(log: {log_path.relative_to(ROOT)})...")
    log = open(log_path, "wb")
    return subprocess.Popen(
        [str(home / "emulator/emulator"), "-avd", AVD, "-port", str(PORT), "-skin", f"{WIDTH}x{HEIGHT}",
         "-no-window", "-no-audio", "-no-boot-anim", "-snapshot", SNAPSHOT, "-no-snapshot-save",
         "-gpu", "swiftshader_indirect"],
        stdout=log, stderr=log, stdin=subprocess.DEVNULL, start_new_session=True,
    )


def wait_for_boot(proc, snapshot_ready):
    log_path = (BUILD / "screenshots-emulator.log").relative_to(ROOT)
    deadline = time.time() + BOOT_TIMEOUT_S
    while time.time() < deadline:
        if proc is not None and proc.poll() is not None:
            fail(f"the emulator exited with status {proc.returncode}; see {log_path}")
        if (device_is_up() and adb("shell", "getprop", "sys.boot_completed", check=False).strip() == "1"
                and "package:" in adb("shell", "pm", "path", "android", check=False)):
            if not snapshot_ready:
                time.sleep(5)  # system services keep starting after sys.boot_completed
            return
        time.sleep(2)
    fail(f"the emulator did not finish booting within {BOOT_TIMEOUT_S} s; see {log_path}")


def prepare_system():
    for key in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        sh(f"settings put global {key} 0")
    sh("cmd uimode night no")


def save_snapshot():
    """Saves the booted, prepared system, before any install, so later runs resume it instead of cold-booting."""
    print(f"Saving the {SNAPSHOT} snapshot (first run only)...")
    adb("emu", "avd", "snapshot", "save", SNAPSHOT)


def install():
    for apk in (APK, TEST_APK):
        for attempt in range(5):
            # -d: the persistent AVD may hold a build with a higher versionCode than the one being captured.
            installed = run(["adb", "-s", SERIAL, "install", "-r", "-d", apk])
            if installed.returncode == 0:
                break
            time.sleep(3)
        else:
            fail(f"adb install {apk} failed: {(installed.stderr + installed.stdout).decode(errors='replace').strip()}")


def fixture(lang):
    """Progress JSON matching data/ProgressRepository.kt (unlisted fields take their defaults)."""
    correct, wrong = {}, {}
    for i in range(77, 114):
        correct[i], wrong[i] = 6 + (i * 7) % 9, (i * 5) % 4
    for i in range(66, 77):
        correct[i], wrong[i] = 3 + i % 4, 1 + i % 3
    for i, (c, w) in {0: (12, 0), 1: (4, 5), 17: (5, 3), 35: (6, 2)}.items():
        correct[i], wrong[i] = c, w
    return json.dumps({
        "totalCorrect": sum(correct.values()),
        "totalWrong": sum(wrong.values()),
        "surahCorrect": {str(k): v for k, v in correct.items()},
        "surahWrong": {str(k): v for k, v in wrong.items()},
        # Home offers "Continue" with this level (Guess the Surah, Al-'Adiyat to An-Nas), whatever test ran before it.
        "lastPlayed": {"mode": "regular", "levelId": "surah:100-114"},
        "autoPlay": False,  # an idle play button, and no audio download
        "language": LANGUAGE[lang],
    })


def seed(lang):
    sh(f"am force-stop {PKG}")
    adb("shell", "pm", "clear", PKG)
    with tempfile.NamedTemporaryFile("w", suffix=".json", delete=False) as tmp:
        tmp.write(fixture(lang))
    try:
        adb("push", tmp.name, "/data/local/tmp/hafiz-progress.json")
    finally:
        os.unlink(tmp.name)
    sh("chmod 644 /data/local/tmp/hafiz-progress.json")
    adb("shell", "run-as", PKG, "sh", "-c",
        "'mkdir -p files/datastore && cp /data/local/tmp/hafiz-progress.json files/datastore/progress.json'")
    # The system value is what the app adopts on launch: this exercises the system -> app language sync.
    sh(f"cmd locale set-app-locales {PKG} --locales {lang}")


def pull(n):
    png = adb("exec-out", "run-as", PKG, "cat", f"files/screenshots/{n}.png", binary=True)
    if png[:8] != b"\x89PNG\r\n\x1a\n":
        fail(f"files/screenshots/{n}.png is not a PNG")
    width, height = struct.unpack(">II", png[16:24])
    if (width, height) != (FRAME_WIDTH, FRAME_HEIGHT):
        fail(f"screenshot {n} is {width}x{height}, expected {FRAME_WIDTH}x{FRAME_HEIGHT}")
    return png


def capture(lang, shots):
    seed(lang)
    cls = TEST_CLASS if len(shots) == SHOTS else ",".join(f"{TEST_CLASS}#{SHOT_TESTS[n - 1]}" for n in shots)
    result = adb("shell", "am", "instrument", "-w", "-e", "language", lang, "-e", "class", cls, RUNNER, check=False)
    if f"OK ({len(shots)} test" not in result:
        fail(f"the {lang} screenshot test did not pass:\n{result}")
    for n in shots:
        path = Path(OUT[lang]) / f"{n}.png"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(pull(n))
        print(f"✓ {path}")


def main():
    parser = argparse.ArgumentParser(description="Capture the Play screenshots on a headless emulator.")
    parser.add_argument("--lang", default=",".join(LANGUAGE), help="comma-separated language tags (default: all)")
    parser.add_argument("--shots", default=",".join(map(str, range(1, SHOTS + 1))),
                        help="comma-separated shot numbers 1-8 (default: all); for quick iterations")
    parser.add_argument("--keep", action="store_true",
                        help="leave the emulator running; the next run reuses it instead of booting")
    args = parser.parse_args()
    langs = args.lang.split(",")
    shots = [int(n) for n in args.shots.split(",")]
    if any(lang not in LANGUAGE for lang in langs) or any(not 1 <= n <= SHOTS for n in shots):
        fail(f"--lang takes {', '.join(LANGUAGE)}; --shots takes 1-{SHOTS}")
    preflight()
    home = android_home()
    # Keep the AVD inside the SDK: avdmanager and the emulator otherwise disagree about where AVDs live
    # (avdmanager follows XDG_CONFIG_HOME, the emulator only $HOME/.android/avd).
    avd_home = Path(os.environ.setdefault("ANDROID_AVD_HOME", str(home / "avd")))
    avd_home.mkdir(parents=True, exist_ok=True)
    ensure_sdk_packages(home)
    ensure_avd()
    # Re-creating the AVD (a changed image) wipes its snapshots, so a stale snapshot is never used.
    snapshot_ready = (avd_dir() / "snapshots" / SNAPSHOT).is_dir()
    proc = boot(home, snapshot_ready)
    try:
        wait_for_boot(proc, snapshot_ready)
        prepare_system()
        if not snapshot_ready and proc is not None:
            save_snapshot()
        install()
        for lang in langs:
            capture(lang, shots)
    finally:
        if proc is not None and not args.keep:
            run(["adb", "-s", SERIAL, "emu", "kill"])
            try:
                proc.wait(timeout=30)
            except subprocess.TimeoutExpired:
                proc.kill()


if __name__ == "__main__":
    main()
