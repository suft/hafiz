#!/usr/bin/env python3
"""Designs ElevenLabs narrator voices (mise run video-design): sends each description of voice.DESIGNS to the Voice
Design API and saves its three previews to dist/video/designs/<name>-<n>.mp3; --keep <name>-<n> saves one preview to
the account (one custom voice slot) and adds it to voice.toml, which makes the candidates el-<name>-<n>-arabic and
el-<name>-<n>-ipa.

Usage: uv run --project tools/video python tools/video/design.py [--only NAME,NAME | --keep NAME-N,NAME-N]
"""
import argparse
import base64
import json
import sys
import tomllib
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))

import lexicon  # noqa: E402
import voice  # noqa: E402

ROOT = voice.ROOT
OUT = ROOT / "dist" / "video" / "designs"
STATE = ROOT / "build" / "video" / "designs"
VOICE_TOML = voice.HERE / "voice.toml"
PREVIEW_CHARS = (100, 1000)
DESIGN_MODEL = "eleven_ttv_v3"


def design(names):
    unknown = [n for n in names if n not in voice.DESIGNS]
    if unknown:
        sys.exit(f"error: unknown design {', '.join(unknown)}; one of {', '.join(voice.DESIGNS)}")
    text = lexicon.render(voice.AUDITION, "arabic")
    if not PREVIEW_CHARS[0] <= len(text) <= PREVIEW_CHARS[1]:
        sys.exit(f"error: the preview text has {len(text)} characters; the API takes {PREVIEW_CHARS[0]}-"
                 f"{PREVIEW_CHARS[1]}")
    OUT.mkdir(parents=True, exist_ok=True)
    STATE.mkdir(parents=True, exist_ok=True)
    for name in names:
        description = voice.DESIGNS[name]
        print(f"{name}: {len(text)} characters")
        response = json.loads(voice.el_request(
            "POST", "text-to-voice/design", query={"output_format": voice.EL_FORMAT},
            body={"voice_description": description, "model_id": DESIGN_MODEL, "text": text, "seed": voice.EL_SEED}))
        previews = {}
        for n, preview in enumerate(response["previews"], 1):
            path = OUT / f"{name}-{n}.mp3"
            path.write_bytes(base64.b64decode(preview["audio_base_64"]))
            previews[str(n)] = preview["generated_voice_id"]
            print(f"  {path.relative_to(ROOT)}")
        (STATE / f"{name}.json").write_text(json.dumps({"description": description, "previews": previews}, indent=1))
    print("Listen, then keep one: mise run video-design --keep <name>-<n> (uses one of your custom voice slots)")


def keep(ids):
    kept = tomllib.loads(VOICE_TOML.read_text()).get("elevenlabs", {}).get("voices", {})
    for id_ in ids:
        name, _, n = id_.rpartition("-")
        state = STATE / f"{name}.json"
        saved = json.loads(state.read_text()) if state.exists() else {}
        generated = saved.get("previews", {}).get(n)
        if generated is None:
            sys.exit(f"error: no preview {id_}; run mise run video-design --only {name or id_} first")
        if id_ in kept:
            sys.exit(f"error: {id_} is already kept in {VOICE_TOML.relative_to(ROOT)}")
        response = json.loads(voice.el_request("POST", "text-to-voice", body={
            "voice_name": f"Hafiz narrator {id_}", "voice_description": saved["description"],
            "generated_voice_id": generated}))
        text = VOICE_TOML.read_text()
        VOICE_TOML.write_text(text + ("" if text.endswith("\n") else "\n") + f'"{id_}" = "{response["voice_id"]}"\n')
        print(f"kept {id_} as candidates el-{id_}-arabic and el-{id_}-ipa")


def main():
    parser = argparse.ArgumentParser(description="Design ElevenLabs narrator voices.")
    group = parser.add_mutually_exclusive_group()
    group.add_argument("--only", help="comma-separated design names (default: every design)")
    group.add_argument("--keep", help="comma-separated <name>-<n> previews to save to the account and voice.toml")
    args = parser.parse_args()
    if args.keep:
        keep(args.keep.split(","))
    else:
        design(args.only.split(",") if args.only else list(voice.DESIGNS))


if __name__ == "__main__":
    main()
