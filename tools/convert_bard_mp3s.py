"""Convert parody MP3s in mp3tracks/ into bard_songs JSON charts. Not shipped in the jar."""
from __future__ import annotations

import json
import os
import re
import sys

import numpy as np

try:
    import librosa
except ImportError:
    sys.stderr.write("librosa is required. pip install librosa soundfile\n")
    raise

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MP3_DIR = os.path.join(ROOT, "mp3tracks")
OUT_DIR = os.path.join(ROOT, "src", "main", "resources", "data", "solarsmobs", "bard_songs")

MIDI_MIN = 48
MIDI_MAX = 72
HOP = 512
SAMPLE_RATE = 22050
MIN_DURATION = 4
STABILITY_FRAMES = 2
MIN_GAP = 3

TRACKS = [
    ("Min Wrappi -  Accelerating in the 80s.mp3", "accelerating_in_the_80s", "Min Wrappi", "Accelerating in the 80s"),
    ("Sensible Citizen - Real Affection.mp3", "real_affection", "Sensible Citizen", "Real Affection"),
    ("Unknown - The Epic Theme.mp3", "the_epic_theme", "Unknown", "The Epic Theme"),
    ("Banye East - Gladiator.mp3", "gladiator", "Banye East", "Gladiator"),
    ("Gogi - you rock charles.mp3", "you_rock_charles", "Gogi", "you rock charles"),
    ("Sunset Empress - Main Theme.mp3", "main_theme", "Sunset Empress", "Main Theme"),
]


def octave_wrap(midi: float) -> int:
    value = int(round(midi))
    while value < MIDI_MIN:
        value += 12
    while value > MIDI_MAX:
        value -= 12
    return value


def melody_hz(y: np.ndarray, sr: int) -> tuple[np.ndarray, np.ndarray]:
    y = librosa.effects.harmonic(y, margin=3.0)
    pitches, mags = librosa.piptrack(
        y=y,
        sr=sr,
        hop_length=HOP,
        fmin=librosa.note_to_hz("G3"),
        fmax=librosa.note_to_hz("C6"),
        threshold=0.08,
    )
    freqs = np.empty(mags.shape[1], dtype=np.float64)
    strengths = np.empty(mags.shape[1], dtype=np.float64)
    for i in range(mags.shape[1]):
        col = mags[:, i]
        peak = float(col.max()) if col.size else 0.0
        strengths[i] = peak
        freqs[i] = float(pitches[int(col.argmax()), i]) if peak > 0 else np.nan
    median = float(np.median(strengths[strengths > 0])) if np.any(strengths > 0) else 0.0
    cutoff = max(0.04, median * 0.25)
    freqs[strengths < cutoff] = np.nan
    times = librosa.frames_to_time(np.arange(len(freqs)), sr=sr, hop_length=HOP)
    return freqs, times


def convert(path: str) -> list[dict]:
    y, sr = librosa.load(path, sr=SAMPLE_RATE, mono=True)
    f0, times = melody_hz(y, sr)

    raw: list[tuple[int, int | None]] = []
    pending: int | None = None
    pending_count = 0
    current_midi: int | None = None
    for freq, t in zip(f0, times):
        tick = int(round(float(t) * 20.0))
        if freq is None or np.isnan(freq) or freq <= 0:
            pending = None
            pending_count = 0
            current_midi = None
            raw.append((tick, None))
            continue
        midi = octave_wrap(librosa.hz_to_midi(freq))
        if pending == midi:
            pending_count += 1
        else:
            pending = midi
            pending_count = 1
        if pending_count >= STABILITY_FRAMES:
            current_midi = midi
        raw.append((tick, current_midi))

    values = [midi for _, midi in raw]
    half = 2
    smoothed: list[int | None] = []
    for i, midi in enumerate(values):
        if midi is None:
            smoothed.append(None)
            continue
        chunk = [x for x in values[max(0, i - half):i + half + 1] if x is not None]
        smoothed.append(int(np.median(chunk)) if chunk else midi)
    raw = [(tick, midi) for (tick, _), midi in zip(raw, smoothed)]

    notes: list[dict] = []
    start_tick = 0
    active: int | None = None
    last_tick = 0
    for tick, midi in raw:
        last_tick = tick
        if midi == active:
            continue
        if active is not None:
            duration = max(MIN_DURATION, tick - start_tick)
            notes.append({"t": start_tick, "n": active, "d": duration})
        active = midi
        start_tick = tick
    if active is not None:
        notes.append({"t": start_tick, "n": active, "d": max(MIN_DURATION, last_tick - start_tick)})

    thinned: list[dict] = []
    for note in notes:
        if thinned and note["t"] - thinned[-1]["t"] < MIN_GAP:
            continue
        thinned.append(note)
    return thinned


def main() -> int:
    os.makedirs(OUT_DIR, exist_ok=True)
    if not os.path.isdir(MP3_DIR):
        sys.stderr.write(f"Missing {MP3_DIR}\n")
        return 1
    available = {name.lower(): name for name in os.listdir(MP3_DIR)}
    for filename, song_id, artist, title in TRACKS:
        actual = None
        if os.path.isfile(os.path.join(MP3_DIR, filename)):
            actual = filename
        else:
            target = re.sub(r"\s+", " ", filename).strip().lower()
            for key, original in available.items():
                if re.sub(r"\s+", " ", key).strip() == target:
                    actual = original
                    break
        if actual is None:
            sys.stderr.write(f"Missing track: {filename}\n")
            continue
        src = os.path.join(MP3_DIR, actual)
        print(f"Converting {actual} ...")
        notes = convert(src)
        payload = {
            "id": song_id,
            "catalog": True,
            "artist": artist,
            "title": title,
            "notes": notes,
        }
        dest = os.path.join(OUT_DIR, f"{song_id}.json")
        with open(dest, "w", encoding="utf-8") as handle:
            json.dump(payload, handle, separators=(",", ":"))
        print(f"  {len(notes)} notes -> {dest}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
