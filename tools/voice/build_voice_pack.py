#!/usr/bin/env python3
"""Build offline voice clips for all spoken lesson texts and update voice_fa.zip.

Clips are keyed by SHA-1(text.trim())[:16] + ".ogg" to match AudioManager.voiceKey.
Uses Mana-Persian-Piper (fa_IR-mana-medium, MIT; ManaTTS CC0-1.0) via piper-tts.
See VOICE_CREDITS.md.

Usage:
    pip install piper-tts
    python tools/voice/build_voice_pack.py --model /path/to/fa_IR-mana-medium.onnx
"""

import argparse
import hashlib
import json
import os
import tempfile
import wave
import zipfile

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
ASSETS = os.path.join(ROOT, "app", "src", "main", "assets")
ZIP_PATH = os.path.join(ASSETS, "voice_fa.zip")
GRADES = range(1, 7)


def voice_key(text: str) -> str:
    return hashlib.sha1(text.strip().encode("utf-8")).hexdigest()[:16]


def spoken_texts():
    seen = set()
    for grade in GRADES:
        with open(os.path.join(ASSETS, f"curriculum_grade{grade}.json"), encoding="utf-8") as fh:
            data = json.load(fh)
        for subject in data["subjects"]:
            for unit in subject["units"]:
                for level in unit["levels"]:
                    texts = [s.get("text", "") for s in level.get("storySlides") or []]
                    texts += [g.get("instruction", "") for g in level.get("miniGames") or []]
                    if level.get("finalChallenge"):
                        texts.append(level["finalChallenge"].get("instruction", ""))
                    if level.get("teachingCard"):
                        texts.append(level["teachingCard"].get("title", ""))
                    for text in texts:
                        text = text.strip()
                        if text and text not in seen:
                            seen.add(text)
                            yield text


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--model", required=True, help="Path to fa_IR-mana-medium.onnx")
    parser.add_argument("--out-dir", default=None, help="Directory for generated clips")
    args = parser.parse_args()

    out_dir = args.out_dir or tempfile.mkdtemp(prefix="danook_voice_")
    os.makedirs(out_dir, exist_ok=True)

    with zipfile.ZipFile(ZIP_PATH) as zf:
        existing = {n.rsplit("/", 1)[-1] for n in zf.namelist()}

    texts = list(spoken_texts())
    missing = [t for t in texts if voice_key(t) + ".ogg" not in existing]
    print(f"spoken texts: {len(texts)}, already bundled: {len(texts) - len(missing)}, missing: {len(missing)}", flush=True)

    if missing:
        from piper import PiperVoice

        voice = PiperVoice.load(args.model)
        for index, text in enumerate(missing, 1):
            key = voice_key(text)
            final = os.path.join(out_dir, key + ".ogg")
            if not (os.path.exists(final) and os.path.getsize(final) > 500):
                with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tf:
                    wav_path = tf.name
                with wave.open(wav_path, "wb") as wf:
                    voice.synthesize_wav(text, wf)
                tmp = final + ".part.ogg"
                os.system(
                    f'ffmpeg -v error -y -i "{wav_path}" -c:a libopus -b:a 24k -ar 48000 -ac 1 "{tmp}"'
                )
                os.unlink(wav_path)
                if not os.path.exists(tmp) or os.path.getsize(tmp) < 500:
                    raise RuntimeError(f"ffmpeg failed for {key}: {text[:40]}")
                os.replace(tmp, final)
            if index % 50 == 0:
                print(f"generated {index}/{len(missing)}", flush=True)

        tmp_zip = ZIP_PATH + ".new"
        with zipfile.ZipFile(ZIP_PATH) as src, zipfile.ZipFile(
            tmp_zip, "w", zipfile.ZIP_DEFLATED, compresslevel=6
        ) as dst:
            shipped = set()
            for info in src.infolist():
                dst.writestr(info.filename, src.read(info.filename))
                shipped.add(info.filename.rsplit("/", 1)[-1])
            added = 0
            for text in missing:
                name = voice_key(text) + ".ogg"
                if name not in shipped:
                    dst.write(os.path.join(out_dir, name), name)
                    added += 1
        os.replace(tmp_zip, ZIP_PATH)
        print(f"added {added} clips to voice_fa.zip", flush=True)
    else:
        print("voice_fa.zip already covers all spoken texts", flush=True)


if __name__ == "__main__":
    main()
