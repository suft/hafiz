#!/usr/bin/env python3
"""Renders the narrated preview videos of Hafiz into dist/video/ (mise run video).

The app is recorded on the headless emulator (record.py, VideoFlowsTest), Claude Code writes the
narration (script.py), the narrator voice set in voice.toml speaks it (voice.py; the VoxCPM2 engine runs in its own uv project,
engines/voxcpm), timeline.py places scenes, captions and sounds, and render.py draws the stage in headless Chromium
frame by frame and encodes it.

Usage: uv run --project tools/video python tools/video/video.py [--format landscape,vertical]
                                                                  [--new-script] [--rerecord] [--keep]
                                                                  [--voice ID] [--device cpu|rocm]
"""
import argparse
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))

import screenshots as emulator  # noqa: E402  (also makes the repo root the working directory)
import record  # noqa: E402
import script as scripts  # noqa: E402
import timeline  # noqa: E402
import voice  # noqa: E402
from render import render  # noqa: E402
from scenes import FORMATS  # noqa: E402

ROOT = emulator.ROOT
BUILD = ROOT / "build" / "video"
DIST = ROOT / "dist" / "video"


def make(fmt, new_script, flows, candidate, device):
    out_dir = BUILD / fmt
    script = scripts.get_script(fmt, new_script)
    recitation = record.ensure_recitation(flows["guess"])
    narrator = voice.Narrator(candidate, device, out_dir / "voice")
    manifest, mix = timeline.build(fmt, script, flows, recitation, narrator, out_dir)
    import soundfile as sf

    (out_dir / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=1))
    sf.write(out_dir / "mix.wav", mix, timeline.RATE, subtype="PCM_16")
    out = DIST / f"Hafiz-{fmt}.mp4"
    render(manifest, out_dir / "mix.wav", out)
    print(f"✓ {out.relative_to(ROOT)} ({manifest['duration']:.1f} s)")
    if narrator.credit:
        print(f"  ElevenLabs free plan: published titles must include {narrator.credit}")


def main():
    parser = argparse.ArgumentParser(description="Render the narrated preview videos.")
    parser.add_argument("--format", default=",".join(FORMATS), help="comma-separated: landscape, vertical")
    parser.add_argument("--new-script", action="store_true", help="ask Claude for a new narration")
    parser.add_argument("--rerecord", action="store_true", help="record the app again")
    parser.add_argument("--voice", help="narrator: a candidate id from voice.py (default: voice.toml)")
    parser.add_argument("--device", choices=voice.DEVICES, help="cpu or rocm (default: voice.toml)")
    parser.add_argument("--keep", action="store_true", help="leave the emulator running")
    args = parser.parse_args()
    formats = args.format.split(",")
    if any(fmt not in FORMATS for fmt in formats):
        emulator.fail(f"--format takes {', '.join(FORMATS)}")
    record.ensure_recordings(args.rerecord, args.keep)
    flows = record.load_flows()
    candidate, device = voice.load_config()
    candidate, device = args.voice or candidate, args.device or device
    for fmt in formats:
        make(fmt, args.new_script, flows, candidate, device)


if __name__ == "__main__":
    main()
