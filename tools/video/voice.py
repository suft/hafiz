"""Text to speech: the narrator candidates, and `Narrator`, which runs the VoxCPM2 engine (a uv project of its own in
engines/voxcpm, so its pinned dependencies stay out of this environment) and turns its output into 48 kHz mono
narration clips."""
import hashlib
import json
import os
import subprocess
import sys
import tomllib
from pathlib import Path

import numpy as np
import soundfile as sf

import lexicon

ROOT = Path(__file__).resolve().parents[2]
HERE = Path(__file__).resolve().parent
OUT_RATE = 48000
TARGET_RMS = 0.1  # -20 dBFS
TRIM_DB = 40  # silence at the ends: this far below the loudest 10 ms frame
PAD = 0.04

VOICE_SHORT = "Adult American man, late thirties, warm calm baritone, documentary narrator, unhurried and clear"
REF_TEXT = ("Every evening the old library stays open a little longer, so that anyone who wants to read can still "
            "find a quiet place to sit.")

# id -> how the terms of the text are written for the voice (lexicon.render) and the engine's settings.
CANDIDATES = {
    "voxcpm-design": {"say": "say", "settings": {"description": VOICE_SHORT, "ref_text": REF_TEXT}},
    "voxcpm-design-arabic": {"say": "arabic", "settings": {"description": VOICE_SHORT, "ref_text": REF_TEXT}},
}
ENGINE = HERE / "engines" / "voxcpm"
DEVICES = ("cpu", "rocm")
# Environment added to the engine's process on the GPU: the ROCm 7.2 wheels have no gfx1103 (Radeon 780M) kernels, so it
# runs the gfx1100 ones.
ROCM_ENV = {"HSA_OVERRIDE_GFX_VERSION": "11.0.0"}


def load_config():
    """(candidate id, device) set in voice.toml."""
    config = tomllib.loads((HERE / "voice.toml").read_text())
    return config["candidate"], config["device"]


def _ffmpeg(audio, rate, args=()):
    """`audio` (mono float32) through ffmpeg: resampled to OUT_RATE, with the filter `args` if any."""
    cmd = ["ffmpeg", "-loglevel", "error", "-f", "f32le", "-ar", str(rate), "-ac", "1", "-i", "-", *args,
           "-ar", str(OUT_RATE), "-ac", "1", "-f", "f32le", "-"]
    out = subprocess.run(cmd, input=np.ascontiguousarray(audio, dtype=np.float32).tobytes(), check=True,
                         capture_output=True).stdout
    return np.frombuffer(out, dtype=np.float32).copy()


def _trim(audio, rate):
    """Without the silence at both ends (40 ms of it stays)."""
    n = int(0.01 * rate)
    frames = audio[:len(audio) // n * n].reshape(-1, n).astype(np.float64)
    db = 20 * np.log10(np.sqrt(np.mean(frames ** 2, axis=1)) + 1e-9)
    loud = np.flatnonzero(db >= db.max() - TRIM_DB)
    pad = int(PAD * rate)
    return audio[max(0, loud[0] * n - pad):min(len(audio), (loud[-1] + 1) * n + pad)]


class Narrator:
    def __init__(self, candidate, device, cache_dir):
        if candidate not in CANDIDATES:
            sys.exit(f"error: unknown voice {candidate}; one of {', '.join(CANDIDATES)}")
        if device not in DEVICES:
            sys.exit(f"error: unknown device {device}; one of {', '.join(DEVICES)}")
        self.id, self.device, self.cache_dir = candidate, device, Path(cache_dir)
        self.spec = CANDIDATES[candidate]

    def _key(self, text):
        rendered = lexicon.render(text, self.spec["say"])
        blob = json.dumps({"candidate": self.id, "settings": self.spec["settings"], "text": rendered},
                          sort_keys=True, ensure_ascii=False)
        return rendered, hashlib.sha1(blob.encode()).hexdigest()

    def _path(self, text):
        return self.cache_dir / f"{self._key(text)[1]}.wav"

    def prepare(self, texts):
        """Synthesises the texts that have no cached clip yet, in one engine run."""
        items = {}
        for text in texts:
            rendered, key = self._key(text)
            path = self.cache_dir / f"{key}.wav"
            if not path.exists():
                items[key] = {"text": rendered, "out": str(path)}
        if not items:
            return
        self.cache_dir.mkdir(parents=True, exist_ok=True)
        job = self.cache_dir / "job.json"
        job.write_text(json.dumps({"settings": self.spec["settings"], "cache": str(ROOT / "build/video/cache/voices"),
                                   "items": list(items.values())}, ensure_ascii=False))
        cmd = ["uv", "run", "--project", str(ENGINE), "--extra", self.device, "python", str(ENGINE / "synth.py"),
               str(job)]
        env = {k: v for k, v in os.environ.items() if k != "VIRTUAL_ENV"}
        if self.device == "rocm":
            env.update(ROCM_ENV)
        if subprocess.run(cmd, cwd=ROOT, env=env, check=False).returncode != 0:
            sys.exit(f"error: the {self.id} voice engine failed (output above)")

    def audio(self, text):
        """The text spoken: 48 kHz mono float32 at -20 dBFS RMS, without the silence at the ends."""
        raw, rate = sf.read(self._path(text), dtype="float32")
        raw = _trim(raw, rate)
        rms = float(np.sqrt(np.mean(raw.astype(np.float64) ** 2))) or 1.0
        return _ffmpeg(raw * (TARGET_RMS / rms), rate)

    @staticmethod
    def stretch(audio, factor):
        """`audio` spoken `factor` times as fast, pitch unchanged."""
        return _ffmpeg(audio, OUT_RATE, ["-af", f"atempo={factor:.4f}"])
