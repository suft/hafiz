"""VoxCPM2 job runner: synth.py <job.json>; the job protocol is documented in tools/video/voice.py."""
import hashlib
import json
import os
import sys
from pathlib import Path

import soundfile as sf
import torch
from voxcpm import VoxCPM

job = json.load(open(sys.argv[1]))
settings, cache = job["settings"], Path(job["cache"])
description, ref_text = settings["description"], settings["ref_text"]
torch.set_num_threads(os.cpu_count())
model = VoxCPM.from_pretrained("openbmb/VoxCPM2", load_denoiser=False)
rate = model.tts_model.sample_rate
print(f"voxcpm on {next(model.tts_model.parameters()).device}")


def generate(text, **kwargs):
    torch.manual_seed(1234)
    return model.generate(text=text, cfg_value=2.0, inference_timesteps=10, **kwargs)


digest = hashlib.sha1(f"{description}|{ref_text}".encode()).hexdigest()[:10]
ref = cache / f"voxcpm-{digest}.wav"
if not ref.exists():
    cache.mkdir(parents=True, exist_ok=True)
    sf.write(ref, generate(f"({description}){ref_text}"), rate, subtype="FLOAT")


def with_reference(text):
    return generate(text, prompt_wav_path=str(ref), prompt_text=ref_text, reference_wav_path=str(ref))


def by_design(text):
    return generate(f"({description}){text}")


synthesise = with_reference
for item in job["items"]:
    try:
        wav = synthesise(item["text"])
    except Exception as e:  # noqa: BLE001  torchcodec cannot load the reference when FFmpeg is too new or missing
        if synthesise is by_design or not any(k in f"{type(e).__name__} {e}".lower() for k in ("torchcodec", "ffmpeg")):
            raise
        print(f"voxcpm: reference cloning unavailable ({e}), using voice design per item")
        synthesise = by_design
        wav = synthesise(item["text"])
    sf.write(item["out"], wav, rate, subtype="FLOAT")
    print(f"voxcpm: {item['text'][:60]!r}")
