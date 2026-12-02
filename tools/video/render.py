"""Frames to MP4: the stage is seeked frame by frame in headless Chromium and piped to ffmpeg with the mix."""
import math
import subprocess
from pathlib import Path

from playwright.sync_api import sync_playwright

from scenes import FPS

STAGE = Path(__file__).resolve().parent / "stage" / "index.html"


def render(manifest, mix_path, out_path):
    width, height = manifest["width"], manifest["height"]
    out_path.parent.mkdir(parents=True, exist_ok=True)
    frames = math.ceil(manifest["duration"] * FPS)
    ffmpeg = subprocess.Popen(
        ["ffmpeg", "-y", "-loglevel", "error", "-f", "image2pipe", "-framerate", str(FPS), "-c:v", "mjpeg", "-i", "-",
         "-i", str(mix_path), "-map", "0:v", "-map", "1:a", "-c:v", "libx264", "-preset", "medium", "-crf", "18",
         "-pix_fmt", "yuv420p", "-r", str(FPS), "-af", "loudnorm=I=-16:TP=-1.5:LRA=11", "-ar", "48000",
         "-c:a", "aac", "-b:a", "192k", "-shortest", "-movflags", "+faststart", str(out_path)],
        stdin=subprocess.PIPE)
    try:
        with sync_playwright() as p:
            browser = p.chromium.launch(args=["--allow-file-access-from-files", "--font-render-hinting=none"])
            page = browser.new_page(viewport={"width": width, "height": height}, device_scale_factor=1)
            page.goto(STAGE.as_uri())
            page.evaluate("m => window.__load(m)", manifest)
            for f in range(frames):
                page.evaluate("t => window.__renderSeek(t)", f / FPS)
                ffmpeg.stdin.write(page.screenshot(type="jpeg", quality=92))
                if f and f % 300 == 0:
                    print(f"  {f}/{frames} frames", flush=True)
            browser.close()
    finally:
        ffmpeg.stdin.close()
    if ffmpeg.wait() != 0:
        raise SystemExit(f"error: ffmpeg failed encoding {out_path}")
