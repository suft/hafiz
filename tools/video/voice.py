"""Text to speech: the narrator candidates, and `Narrator`, which runs one of two engines and turns its output into
48 kHz mono narration clips. VoxCPM2 is local (a uv project of its own in engines/voxcpm, so its pinned dependencies
stay out of this environment); ElevenLabs (Eleven v4) is called over HTTPS with ELEVENLABS_API_KEY, for the voices kept
in voice.toml [elevenlabs.voices]."""
import hashlib
import json
import os
import subprocess
import sys
import tomllib
import urllib.error
import urllib.parse
import urllib.request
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

# ElevenLabs: the API, the model (Eleven v4: multilingual, audio tags, inline IPA), the mp3 format every plan has, a
# delivery direction sent before every clip (not part of the captions), and lower stability for a livelier voice.
EL_API = "https://api.elevenlabs.io/v1"
EL_MODEL = "eleven_v4"
EL_FORMAT = "mp3_44100_128"
EL_DIRECTION = "[warm, deep, expressive documentary narration]"
EL_SETTINGS = {"stability": 0.4, "similarity_boost": 0.75}
EL_SEED = 1234

# Voice Design descriptions (mise run video-design): name -> description.
DESIGNS = {
    "storyteller": "Native English, General American. Male, 45-50. Studio-quality recording. Persona: late-night documentary storyteller. Emotion: warm, intimate, quietly intrigued. Deep, resonant bass-baritone with a soft grain; unhurried pacing with lively rise and fall in pitch, leaning into key words, never flat or monotone. Says Arabic words with correct Arabic pronunciation.",
    "mentor": "Native English, General American. Male, 55-60. Studio-quality recording. Persona: seasoned, kind mentor. Emotion: grounded, reassuring, encouraging. Deep, rich voice with gentle authority; measured pace, expressive emphasis and natural pauses, varied intonation that keeps the listener engaged. Says Arabic words with correct Arabic pronunciation.",
    "grounded": "Native English, General American. Male, 40-45. Studio-quality recording. Persona: warm, grounded storyteller. Emotion: sincere, calm, quietly confident. Deep, smooth baritone close to the microphone; relaxed, conversational pacing with clear dynamic range and expressive phrasing. Says Arabic words with correct Arabic pronunciation.",
    "baritone": "Native English, Southern British (Received Pronunciation). Male, 45-50. Studio-quality recording. Persona: crisp documentary narrator. Emotion: thoughtful, assured, gently curious. Deep, polished baritone with precise diction; steady but lively pacing with expressive pitch movement and deliberate emphasis. Says Arabic words with correct Arabic pronunciation.",
}

# The test paragraph of the auditions (video-voices) and the text the voice designs preview.
AUDITION = ("Hafiz helps you revise what you have memorised of the Quran. Each question shows an ayah, and you choose "
            "the surah it comes from. In Where's the Ayah, you say whether it starts on the right or the left page of "
            "the Madinah mushaf. Mutashabihat mode tests ayahs that look alike, and a quick game asks whether a surah "
            "is Makki or Madani.")

# id -> how the terms of the text are written for the voice (lexicon.render) and the engine's settings.
CANDIDATES = {
    "voxcpm-design": {"engine": "voxcpm", "say": "say",
                      "settings": {"description": VOICE_SHORT, "ref_text": REF_TEXT}},
    "voxcpm-design-arabic": {"engine": "voxcpm", "say": "arabic",
                             "settings": {"description": VOICE_SHORT, "ref_text": REF_TEXT}},
}


def _elevenlabs_voices():
    """name -> voice id of the narrator voices kept in voice.toml."""
    return tomllib.loads((HERE / "voice.toml").read_text()).get("elevenlabs", {}).get("voices", {})


for _name, _voice_id in _elevenlabs_voices().items():
    for _say in ("arabic", "ipa"):
        CANDIDATES[f"el-{_name}-{_say}"] = {"engine": "elevenlabs", "say": _say, "settings": {
            "voice_id": _voice_id, "model": EL_MODEL, "direction": EL_DIRECTION, "voice_settings": EL_SETTINGS,
            "seed": EL_SEED, "format": EL_FORMAT}}


def el_request(method, path, body=None, query=None):
    """One ElevenLabs API call: the response body (bytes). Exits with the API's message on an HTTP error."""
    key = os.environ.get("ELEVENLABS_API_KEY")
    if not key:
        sys.exit("error: set ELEVENLABS_API_KEY to an ElevenLabs API key "
                 "(Text to Speech, Voices and Voice Generation permissions)")
    url = f"{EL_API}/{path}" + (f"?{urllib.parse.urlencode(query)}" if query else "")
    data = json.dumps(body, ensure_ascii=False).encode() if body is not None else None
    request = urllib.request.Request(url, data=data, method=method,
                                     headers={"xi-api-key": key, "Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(request, timeout=300) as response:
            return response.read()
    except urllib.error.HTTPError as e:
        raw = e.read().decode("utf-8", "replace")
        try:
            detail = json.loads(raw).get("detail", raw)
            message = detail.get("message", detail) if isinstance(detail, dict) else detail
        except (ValueError, AttributeError):
            message = raw
        sys.exit(f"error: ElevenLabs {path}: HTTP {e.code}: {message}")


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
        self.credit = "elevenlabs.io" if self.spec["engine"] == "elevenlabs" else None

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
        if self.spec["engine"] == "elevenlabs":
            self._prepare_elevenlabs(list(items.values()))
        else:
            self._prepare_voxcpm(list(items.values()))

    def _prepare_voxcpm(self, items):
        job = self.cache_dir / "job.json"
        job.write_text(json.dumps({"settings": self.spec["settings"], "cache": str(ROOT / "build/video/cache/voices"),
                                   "items": items}, ensure_ascii=False))
        cmd = ["uv", "run", "--project", str(ENGINE), "--extra", self.device, "python", str(ENGINE / "synth.py"),
               str(job)]
        env = {k: v for k, v in os.environ.items() if k != "VIRTUAL_ENV"}
        if self.device == "rocm":
            env.update(ROCM_ENV)
        if subprocess.run(cmd, cwd=ROOT, env=env, check=False).returncode != 0:
            sys.exit(f"error: the {self.id} voice engine failed (output above)")

    def _prepare_elevenlabs(self, items):
        s = self.spec["settings"]
        spoken = [f"{s['direction']} {item['text']}" for item in items]
        print(f"elevenlabs: {sum(len(t) for t in spoken)} characters for {len(items)} clips")
        for item, text in zip(items, spoken):
            mp3 = el_request("POST", f"text-to-speech/{s['voice_id']}", query={"output_format": s["format"]},
                             body={"text": text, "model_id": s["model"], "voice_settings": s["voice_settings"],
                                   "seed": s["seed"]})
            subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-f", "mp3", "-i", "-", "-c:a", "pcm_f32le",
                            "-f", "wav", item["out"]], input=mp3, check=True)
            print(f"elevenlabs: {item['text'][:60]!r}")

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
