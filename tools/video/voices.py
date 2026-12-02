#!/usr/bin/env python3
"""Auditions the narrator voices (mise run video-voices): renders one test paragraph with every candidate of
voice.py into dist/video/voices/<id>.wav and appends how long each took to dist/video/voices/timings.tsv.

Usage: uv run --project tools/video python tools/video/voices.py [--only ID,ID] [--device cpu|rocm]
"""
import argparse
import shutil
import sys
import time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))

import soundfile as sf  # noqa: E402

import voice  # noqa: E402

ROOT = voice.ROOT
OUT = ROOT / "dist" / "video" / "voices"
AUDITION = ("Hafiz helps you revise what you have memorised of the Quran. Each question shows an ayah, and you choose "
            "the surah it comes from. In Where's the Ayah, you say whether it starts on the right or the left page of "
            "the Madinah mushaf. Mutashabihat mode tests ayahs that look alike, and a quick game asks whether a surah "
            "is Makki or Madani.")


def main():
    parser = argparse.ArgumentParser(description="Render the narrator candidates saying one test paragraph.")
    parser.add_argument("--only", help="comma-separated candidate ids (default: every candidate)")
    parser.add_argument("--device", choices=voice.DEVICES, default="cpu")
    args = parser.parse_args()
    ids = args.only.split(",") if args.only else list(voice.CANDIDATES)
    unknown = [i for i in ids if i not in voice.CANDIDATES]
    if unknown:
        sys.exit(f"error: unknown voice {', '.join(unknown)}; one of {', '.join(voice.CANDIDATES)}")
    OUT.mkdir(parents=True, exist_ok=True)
    timings = OUT / "timings.tsv"
    if not timings.exists():
        timings.write_text("id\tdevice\twall_s\taudio_s\n")
    rows, failed = [], []
    for i in ids:
        work = ROOT / "build" / "video" / "voices" / f"{i}-{args.device}"
        shutil.rmtree(work, ignore_errors=True)
        try:
            narrator = voice.Narrator(i, args.device, work)
            started = time.monotonic()
            narrator.prepare([AUDITION])
            wall = time.monotonic() - started
            audio = narrator.audio(AUDITION)
        except (SystemExit, Exception) as e:  # noqa: BLE001  one failing candidate must not stop the audition
            print(f"{i}: FAILED: {e}")
            failed.append(i)
            continue
        name = f"{i}.wav" if args.device == "cpu" else f"{i}-{args.device}.wav"
        sf.write(OUT / name, audio, voice.OUT_RATE, subtype="PCM_16")
        row = (i, args.device, wall, len(audio) / voice.OUT_RATE)
        rows.append(row)
        with open(timings, "a") as f:
            f.write(f"{row[0]}\t{row[1]}\t{row[2]:.1f}\t{row[3]:.1f}\n")
        print(f"{i}: {wall:.1f} s for {row[3]:.1f} s of audio -> {(OUT / name).relative_to(ROOT)}")
    print(f"\n{'voice':<24}{'device':<8}{'wall s':>8}{'audio s':>9}")
    for i, device, wall, length in rows:
        print(f"{i:<24}{device:<8}{wall:>8.1f}{length:>9.1f}")
    if failed:
        sys.exit(f"error: failed: {', '.join(failed)}")


if __name__ == "__main__":
    main()
