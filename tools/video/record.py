"""Footage: records the app on the headless emulator, one VideoFlowsTest method per flow, and cuts it into frames."""
import contextlib
import json
import os
import shutil
import subprocess
import sys
import urllib.request
from pathlib import Path

import screenshots
from scenes import FLOWS, LANGUAGE_TAG

ROOT = screenshots.ROOT
BUILD = ROOT / "build" / "video"
TEST_CLASS = "suft.android.hafiz.video.VideoFlowsTest"
DEMO = "com.android.systemui.demo"
FRAME_SIZE = "720:1600"


REC = BUILD / "rec"


def _recorded():
    return all((REC / f"{f}.mp4").exists() and (REC / f"{f}.json").exists() for f in FLOWS)


@contextlib.contextmanager
def session(keep):
    """Boots the screenshots emulator (as screenshots.main does), installs both APKs and kills it afterwards."""
    home = screenshots.android_home()
    avd_home = Path(os.environ.setdefault("ANDROID_AVD_HOME", str(home / "avd")))
    avd_home.mkdir(parents=True, exist_ok=True)
    screenshots.ensure_sdk_packages(home)
    screenshots.ensure_avd()
    snapshot_ready = (screenshots.avd_dir() / "snapshots" / screenshots.SNAPSHOT).is_dir()
    proc = screenshots.boot(home, snapshot_ready)
    try:
        screenshots.wait_for_boot(proc, snapshot_ready)
        screenshots.prepare_system()
        if not snapshot_ready and proc is not None:
            screenshots.save_snapshot()
        screenshots.install()
        yield
    finally:
        if proc is not None and not keep:
            screenshots.run(["adb", "-s", screenshots.SERIAL, "emu", "kill"])
            try:
                proc.wait(timeout=30)
            except subprocess.TimeoutExpired:
                proc.kill()


def _demo_mode():
    """Animations on (prepare_system turned them off) and a clean status bar: 9:30, full battery and signal."""
    for key in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        screenshots.sh(f"settings put global {key} 1")
    screenshots.sh("settings put global sysui_demo_allowed 1")
    for extra in ("-e command enter", "-e command clock -e hhmm 0930",
                  "-e command battery -e level 100 -e plugged false",
                  "-e command network -e wifi show -e level 4 -e mobile show -e datatype none",
                  "-e command notifications -e visible false"):
        screenshots.sh(f"am broadcast -a {DEMO} {extra}")


def _leave_demo_mode():
    """Back to the state screenshots.py expects: animations off, no demo status bar."""
    for key in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        screenshots.sh(f"settings put global {key} 0", check=False)
    screenshots.sh(f"am broadcast -a {DEMO} -e command exit", check=False)
    screenshots.sh("settings put global sysui_demo_allowed 0", check=False)


def _record_flow(flow):
    out = REC
    screenshots.seed(LANGUAGE_TAG)
    result = screenshots.adb("shell", "am", "instrument", "-w", "-e", "language", LANGUAGE_TAG, "-e", "class",
                             f"{TEST_CLASS}#{flow}", screenshots.RUNNER, check=False)
    if "OK (1 test)" not in result:
        screenshots.fail(f"the {flow} flow did not pass:\n{result}")
    screenshots.adb("pull", f"/data/local/tmp/hafiz-video/{flow}.mp4", str(out / f"{flow}.mp4"))
    data = screenshots.adb("exec-out", "run-as", screenshots.PKG, "cat", f"files/video/{flow}.json", binary=True)
    try:
        json.loads(data)
    except ValueError:
        screenshots.fail(f"files/video/{flow}.json is not JSON: {data[:200]!r}")
    (out / f"{flow}.json").write_bytes(data)
    if (out / f"{flow}.mp4").stat().st_size == 0:
        screenshots.fail(f"screenrecord wrote an empty {flow}.mp4")
    print(f"✓ recorded {flow}")


def _frames(flow):
    """Cuts the recording into 30 fps frames (the fps filter makes screenrecord's variable rate constant).

    screenrecord only writes a frame when the screen changes, so a screen that never moves (the main menu) is a
    one-frame video of zero length, which the fps filter turns into no frames; that one frame is kept as it is (the
    stage holds the last frame of a clip)."""
    out = REC
    meta = json.loads((out / f"{flow}.json").read_text())
    frames = out / "frames" / flow
    if frames.is_dir() and meta.get("frames"):
        return
    scale = f"scale={FRAME_SIZE}:flags=lanczos,format=yuvj420p"
    for vf, extra in ((f"fps=30,{scale}", []), (scale, ["-frames:v", "1"])):
        shutil.rmtree(frames, ignore_errors=True)
        frames.mkdir(parents=True)
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(out / f"{flow}.mp4"), "-vf", vf, *extra,
                        "-q:v", "3", str(frames / "%05d.jpg")], check=True)
        meta["frames"] = len(list(frames.glob("*.jpg")))
        if meta["frames"]:
            break
    else:
        screenshots.fail(f"the {flow} recording has no picture")
    (out / f"{flow}.json").write_text(json.dumps(meta))


def ensure_recordings(rerecord, keep):
    """Footage of every flow; the emulator is only started when some recording is missing."""
    if rerecord or not _recorded():
        screenshots.preflight()
        with session(keep):
            _demo_mode()
            try:
                shutil.rmtree(REC, ignore_errors=True)
                REC.mkdir(parents=True)
                for flow in FLOWS:
                    _record_flow(flow)
                shutil.rmtree(REC / "frames", ignore_errors=True)
            finally:
                _leave_demo_mode()
    else:
        print("Reusing the recordings in build/video/")
    for flow in FLOWS:
        _frames(flow)


def load_flows():
    return {f: json.loads((REC / f"{f}.json").read_text()) for f in FLOWS}


def ensure_recitation(rec):
    """The recited ayah of the guess flow as 48 kHz mono float32, downloaded from everyayah.com once."""
    import numpy as np

    r = rec["recitation"]
    name = f"{r['surah']:03d}{r['ayah']:03d}.mp3"
    path = BUILD / "cache" / "recitation" / r["folder"] / name
    if not path.exists():
        path.parent.mkdir(parents=True, exist_ok=True)
        url = f"https://everyayah.com/data/{r['folder']}/{name}"
        with urllib.request.urlopen(url, timeout=30) as response:
            if response.status != 200:
                sys.exit(f"error: {url} answered {response.status}")
            path.write_bytes(response.read())
    pcm = subprocess.run(["ffmpeg", "-loglevel", "error", "-i", str(path), "-f", "f32le", "-ac", "1", "-ar", "48000",
                          "-"], check=True, capture_output=True).stdout
    return np.frombuffer(pcm, dtype=np.float32).copy()
