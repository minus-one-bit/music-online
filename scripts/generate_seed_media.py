"""Generate original, royalty-free demo media for Music Online.

The audio files are simple synthesized tones (no third-party samples).
Covers are hand-built SVG gradients drawn by this script.
Run: py -I scripts/generate_seed_media.py
"""
from __future__ import annotations

import math
import os
import struct
import wave

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SEED = os.path.join(ROOT, "backend", "src", "main", "resources", "seed")
AUDIO_DIR = os.path.join(SEED, "audio")
COVER_DIR = os.path.join(SEED, "covers")

SAMPLE_RATE = 8000

# duration (seconds), base frequency (Hz)
TRACKS = [
    (12, 220.00),
    (10, 246.94),
    (14, 261.63),
    (11, 293.66),
    (13, 329.63),
    (9, 349.23),
    (15, 392.00),
    (12, 440.00),
    (14, 196.00),
    (10, 174.61),
    (16, 261.63),
    (13, 220.00),
]

COVER_PALETTES = [
    ("#0f2027", "#2c5364", "#7ad7c4"),
    ("#1a1a2e", "#16213e", "#e94560"),
    ("#3a1c71", "#d76d77", "#ffaf7b"),
    ("#141e30", "#243b55", "#5bc0be"),
    ("#42275a", "#734b6d", "#f2c1d1"),
    ("#0b3d2e", "#1f6f50", "#b7e4c7"),
]


def write_tone(path: str, duration: int, base: float) -> None:
    n = int(SAMPLE_RATE * duration)
    frames = bytearray()
    for i in range(n):
        t = i / SAMPLE_RATE
        attack = min(1.0, i / (0.6 * SAMPLE_RATE))
        release = min(1.0, (n - i) / (1.2 * SAMPLE_RATE))
        envelope = max(0.0, min(attack, release))
        lfo = 0.82 + 0.18 * math.sin(2 * math.pi * 0.18 * t)
        value = (
            0.22 * math.sin(2 * math.pi * base * t)
            + 0.10 * math.sin(2 * math.pi * base * 1.5 * t)
            + 0.06 * math.sin(2 * math.pi * base * 2.0 * t)
        )
        sample = int(max(-1.0, min(1.0, value * lfo * envelope)) * 32767)
        frames += struct.pack("<h", sample)
    with wave.open(path, "wb") as handle:
        handle.setnchannels(1)
        handle.setsampwidth(2)
        handle.setframerate(SAMPLE_RATE)
        handle.writeframes(bytes(frames))


def cover_svg(title: str, palette: tuple[str, str, str]) -> str:
    dark, mid, accent = palette
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="600" height="600" viewBox="0 0 600 600">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="{dark}"/>
      <stop offset="100%" stop-color="{mid}"/>
    </linearGradient>
    <radialGradient id="glow" cx="50%" cy="42%" r="55%">
      <stop offset="0%" stop-color="{accent}" stop-opacity="0.75"/>
      <stop offset="100%" stop-color="{accent}" stop-opacity="0"/>
    </radialGradient>
  </defs>
  <rect width="600" height="600" fill="url(#bg)"/>
  <circle cx="300" cy="250" r="230" fill="url(#glow)"/>
  <circle cx="300" cy="250" r="150" fill="none" stroke="{accent}" stroke-opacity="0.55" stroke-width="2"/>
  <circle cx="300" cy="250" r="96" fill="none" stroke="{accent}" stroke-opacity="0.8" stroke-width="2"/>
  <circle cx="300" cy="250" r="20" fill="{accent}"/>
  <text x="46" y="520" fill="#ffffff" fill-opacity="0.9" font-family="Segoe UI, Arial, sans-serif" font-size="34" font-weight="600">{title}</text>
  <text x="46" y="556" fill="{accent}" font-family="Segoe UI, Arial, sans-serif" font-size="18" letter-spacing="4">MUSIC ONLINE</text>
</svg>
"""


def main() -> None:
    os.makedirs(AUDIO_DIR, exist_ok=True)
    os.makedirs(COVER_DIR, exist_ok=True)

    for index, (duration, base) in enumerate(TRACKS, start=1):
        write_tone(os.path.join(AUDIO_DIR, f"track-{index:02d}.wav"), duration, base)

    names = [
        "林间电台", "Neon Harbor", "北纬三十度",
        "Blue Lantern Trio", "纸飞机乐队", "晨雾钢琴",
        "松针与晚风", "Night Signal", "城市温度",
        "Small Hours", "逆风起飞", "清晨练习曲",
        "深夜循环", "通勤歌单", "周末放松",
    ]
    for index, name in enumerate(names, start=1):
        palette = COVER_PALETTES[(index - 1) % len(COVER_PALETTES)]
        if index <= 6:
            filename = f"artist-{index:02d}.svg"
        elif index <= 12:
            filename = f"album-{index - 6:02d}.svg"
        else:
            filename = f"playlist-{index - 12:02d}.svg"
        with open(os.path.join(COVER_DIR, filename), "w", encoding="utf-8") as handle:
            handle.write(cover_svg(name, palette))

    print("generated", len(TRACKS), "audio files and", len(names), "covers in", SEED)


if __name__ == "__main__":
    main()
