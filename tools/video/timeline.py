"""Timing, captions and the audio mix of one video; its output is what the stage and the encoder consume."""
import math
import re
import sys
from pathlib import Path

import numpy as np

from scenes import DISCLOSURE, FORMATS, FPS, LOCALE, scenes_for

ROOT = Path(__file__).resolve().parents[2]
BUILD = ROOT / "build" / "video"
RATE = 48000
MAXC = {"landscape": 90, "vertical": 76}
LISTEN_MAX = 6.0
URL = "github.com/suft/hafiz"


# ---------------------------------------------------------------- SFX

def _tone(freq, seconds, tau, attack=0.005):
    t = np.arange(int(seconds * RATE)) / RATE
    env = np.exp(-t / tau) * np.minimum(1.0, t / attack)
    return np.sin(2 * np.pi * freq * t) * env


def _peak(x, peak):
    return (x / np.max(np.abs(x)) * peak).astype(np.float32)


def sfx():
    rng = np.random.default_rng(7)
    t = np.arange(int(0.025 * RATE)) / RATE
    tap = _peak(np.sin(2 * np.pi * 1800 * t) * np.exp(-t / 0.006), 0.15)
    first, second = _tone(880, 0.09, 0.06), _tone(1318.5, 0.16, 0.06)
    correct = np.zeros(len(first) + len(second), dtype=np.float64)
    correct[:len(first)] += first
    correct[len(first):] += second
    correct = _peak(correct, 0.25)
    noise = rng.standard_normal(int(0.45 * RATE))
    for _ in range(3):
        noise = np.convolve(noise, np.ones(64) / 64, mode="same")
    whoosh = _peak(noise * np.hanning(len(noise)), 0.08)
    return {"tap": tap, "correct": correct, "whoosh": whoosh}


# ---------------------------------------------------------------- timeline

def _chunks(text, maxc):
    """Splits a sentence at word boundaries into ceil(len / maxc) chunks of roughly equal length."""
    n = math.ceil(len(text) / maxc)
    if n <= 1:
        return [text]
    words = text.split()
    target = len(text) / n
    out, current = [], []
    for w in words:
        current.append(w)
        if len(" ".join(current)) >= target and len(out) < n - 1:
            out.append(" ".join(current))
            current = []
    if current:
        out.append(" ".join(current))
    return out


def split_sentences(text):
    return [p for p in re.split(r"(?<=[.!?؟…])\s+", text.strip()) if p]


def sentence_spans(audio, sentences):
    """(start, end) in seconds of each sentence within the clip `audio` that speaks them in order.

    A boundary goes to the pause (at least 120 ms below the clip's loudest 10 ms frame minus 35 dB) whose centre is
    nearest to where the sentence boundary falls by character count, within 1.5 s; with no such pause it stays there."""
    duration = len(audio) / RATE
    if len(sentences) == 1:
        return [(0.0, duration)]
    n = RATE // 100
    frames = audio[:len(audio) // n * n].reshape(-1, n).astype(np.float64)
    db = 20 * np.log10(np.sqrt(np.mean(frames ** 2, axis=1)) + 1e-9)
    silent = np.append(db < db.max() - 35, False)
    pauses, run = [], None
    for i, quiet in enumerate(silent):
        if quiet and run is None:
            run = i
        elif not quiet and run is not None:
            if i - run >= 12:
                pauses.append((run + i) / 2 * 0.01)
            run = None
    total = sum(len(x) for x in sentences)
    bounds, before = [0.0], 0
    for k in range(1, len(sentences)):
        before += len(sentences[k - 1])
        target = duration * before / total
        near = [p for p in pauses if p > bounds[-1] and abs(p - target) <= 1.5]
        bounds.append(min(near, key=lambda p: abs(p - target)) if near else max(target, bounds[-1]))
    bounds.append(duration)
    return list(zip(bounds[:-1], bounds[1:]))


def _layout(fmt, script, recitation, clips):
    """Places every scene, sentence, caption and speech clip; `clips` maps a narrated scene id to its audio."""
    t = 0.0
    scenes, captions, speech = [], [], 0.0
    for index, spec in enumerate(scenes_for(fmt)):
        start = t
        sentences, audio, at = [], None, start
        if spec["narrated"]:
            audio = clips[spec["id"]]
            at = start + (0.4 if index == 0 else 0.2)
            texts = split_sentences(script_text(script, spec["id"]))
            for text, (a, b) in zip(texts, sentence_spans(audio, texts)):
                sentences.append({"start": at + a, "end": at + b, "text": text})
            length = len(audio) / RATE
            speech += length
            tail = {"intro": 0.6, "hood": 0.6, "outro": 1.5}.get(spec["id"], 0.5) if spec["kind"] == "card" else 0.5
            end = at + length + tail
            if spec["kind"] == "clip":
                end = max(end, start + 2.0)
        else:  # listen: nothing is spoken over the recitation
            end = start + min(len(recitation) / RATE, LISTEN_MAX) + 0.5
        scenes.append({"id": spec["id"], "kind": spec["kind"], "start": start, "end": end, "spec": spec,
                       "sentences": sentences, "audio": audio, "audio_at": at})
        for s in sentences:
            words = _chunks(s["text"], MAXC[fmt])
            total = sum(len(w) for w in words)
            cursor = s["start"]
            for w in words:
                span = (s["end"] - s["start"]) * len(w) / total
                captions.append({"start": round(cursor, 3), "end": round(cursor + span, 3), "text": w})
                cursor += span
        t = end
    return scenes, captions, speech, t


def script_text(script, scene_id):
    return next(s["narration"] for s in script["scenes"] if s["id"] == scene_id)


def build(fmt, script, flows, recitation, narrator, out_dir):
    """Returns (manifest, mix) for one video. `narrator` (voice.Narrator) speaks one clip per narrated scene."""
    max_duration = FORMATS[fmt][2]
    ids = [s["id"] for s in scenes_for(fmt) if s["narrated"]]
    narrator.prepare([script_text(script, i) for i in ids])
    clips = {i: narrator.audio(script_text(script, i)) for i in ids}
    scenes, captions, speech, duration = _layout(fmt, script, recitation, clips)
    if duration > max_duration:
        overflow = duration - max_duration
        factor = min(1.15, speech / (speech - overflow)) if speech > overflow else 1.15
        print(f"{fmt}: {duration:.1f} s is over {max_duration:.0f} s, speaking at {factor:.2f}x")
        clips = {i: narrator.stretch(c, factor) for i, c in clips.items()}
        scenes, captions, speech, duration = _layout(fmt, script, recitation, clips)
        if duration > max_duration:
            lines = "\n".join(f"  {s['id']}: {s['end'] - s['start']:.1f} s" for s in scenes)
            sys.exit(f"error: {fmt} is {duration:.1f} s, over {max_duration:.0f} s even at {factor:.2f}x:\n"
                     f"{lines}\nShorten the narration in {out_dir / 'script.json'} and run again.")

    meta = ROOT / "fastlane/metadata/android" / LOCALE
    app_name = (meta / "title.txt").read_text().strip().split(":")[0].strip()
    by_id = {s["id"]: s for s in script["scenes"]}
    rec = flows["guess"]["recitation"]
    sounds = sfx()
    mix = np.zeros(math.ceil(duration * RATE), dtype=np.float32)

    def put(sound, at):
        i = int(round(at * RATE))
        n = min(len(sound), len(mix) - i)
        if n > 0:
            mix[i:i + n] += sound[:n]

    out_scenes = []
    for sc in scenes:
        spec, dur = sc["spec"], sc["end"] - sc["start"]
        if sc["audio"] is not None:
            put(sc["audio"], sc["audio_at"])
        entry = {"id": sc["id"], "kind": spec["kind"], "start": round(sc["start"], 3), "end": round(sc["end"], 3),
                 "heading": by_id[sc["id"]]["heading"] if sc["id"] in by_id else "", "chips":
                 by_id.get(sc["id"], {}).get("chips") or [], "clip": None, "taps": [], "label": None}
        if sc["id"] in ("hood", "outro"):
            put(sounds["whoosh"], sc["start"])
        if spec["kind"] == "clip":
            flow = flows[spec["flow"]]
            frm = flow["marks"][spec["mark"]]
            to = flow["marks"][spec["until"]] if spec["until"] else None
            entry["clip"] = {"frames": (BUILD / "rec" / "frames" / spec["flow"]).as_uri() + "/",
                             "count": flow["frames"], "from": frm,
                             "to": to}
            for tap in flow["taps"]:
                tau = tap["t"] - frm
                if 0 <= tau < dur and (to is None or tap["t"] < to):
                    entry["taps"].append({"t": round(tau, 3), "x": tap["x"], "y": tap["y"]})
                    put(sounds["tap"], sc["start"] + tau)
            for answer in flow["answers"]:
                tau = answer["t"] - frm
                if answer["correct"] and 0 <= tau < dur and (to is None or answer["t"] < to):
                    put(sounds["correct"], sc["start"] + tau + 0.08)
        if sc["id"] == "listen":
            entry["heading"] = rec["nameLatin"]
            entry["label"] = "everyayah.com"
            ayah = recitation[:int(LISTEN_MAX * RATE)].copy()
            if len(recitation) > LISTEN_MAX * RATE:
                fade = int(0.8 * RATE)
                ayah[-fade:] *= np.linspace(1.0, 0.0, fade, dtype=np.float32)
            rms = float(np.sqrt(np.mean(ayah ** 2))) or 1.0
            put(ayah * (10 ** (-22 / 20) / rms), sc["start"] + 0.15)
        out_scenes.append(entry)

    mix = np.clip(mix, -1.0, 1.0)
    width, height, _ = FORMATS[fmt]
    manifest = {
        "format": fmt, "width": width, "height": height, "fps": FPS, "duration": round(duration, 3),
        "appName": app_name, "title": script["title"], "url": URL,
        "disclosure": DISCLOSURE + (f" · {narrator.credit}" if narrator.credit else ""),
        "icon": (meta / "images" / "icon.png").as_uri(),
        "scenes": out_scenes, "captions": captions,
    }
    return manifest, mix
