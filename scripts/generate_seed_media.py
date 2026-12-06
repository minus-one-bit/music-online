"""Generate original, royalty-free demo media for Music Online.

The audio files are simple synthesized tones (no third-party samples).
Covers are hand-built SVGs in the site's black-and-gold editorial style.
Run: py -I scripts/generate_seed_media.py
"""
from __future__ import annotations

import math
import os
import struct
import wave
from html import escape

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

INK = "#f2ead9"
MUTED = "#8d8375"
GOLD = "#c8a66b"
BG = "#0a0908"
ACCENTS = ["#c8a66b", "#d8b47a", "#a98a58", "#e0c48f"]
SERIF = "Georgia, 'Times New Roman', 'STZhongsong', 'Songti SC', SimSun, serif"
SANS = "'Segoe UI', 'Microsoft YaHei', Arial, sans-serif"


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


def monogram(name: str) -> str:
    text = name.strip()
    if not text:
        return "M"
    if any("一" <= char <= "鿿" for char in text):
        return text[0]
    words = text.split()
    if len(words) >= 2:
        return (words[0][0] + words[1][0]).upper()
    return text[:2].upper()


def cover_svg(title: str, kind: str, index: int) -> str:
    accent = ACCENTS[(index - 1) % len(ACCENTS)]
    safe_title = escape(title)
    number = f"{index:02d}"

    if kind == "artist":
        motif = f"""
  <circle cx="300" cy="248" r="186" fill="none" stroke="{accent}" stroke-opacity="0.22"/>
  <circle cx="300" cy="248" r="150" fill="none" stroke="{accent}" stroke-opacity="0.4" stroke-dasharray="2 9"/>
  <circle cx="300" cy="248" r="112" fill="none" stroke="{accent}" stroke-opacity="0.6"/>
  <circle cx="300" cy="248" r="78" fill="none" stroke="{accent}" stroke-opacity="0.85"/>
  <text x="300" y="300" text-anchor="middle" fill="{accent}" font-family="{SERIF}"
        font-size="128" font-style="italic" fill-opacity="0.92">{escape(monogram(title))}</text>
  <line x1="52" y1="420" x2="548" y2="420" stroke="{accent}" stroke-opacity="0.3"/>
  <text x="52" y="452" fill="{MUTED}" font-family="{SANS}" font-size="11" letter-spacing="6">ARTIST</text>
  <text x="52" y="512" fill="{INK}" font-family="{SERIF}" font-size="42">{safe_title}</text>
  <text x="52" y="550" fill="{accent}" font-family="{SANS}" font-size="10" letter-spacing="5">MUSIC ONLINE</text>
"""
    elif kind == "playlist":
        motif = f"""
  <text x="548" y="238" text-anchor="end" fill="none" stroke="{accent}" stroke-opacity="0.5"
        stroke-width="1.1" font-family="{SERIF}" font-size="190">{number}</text>
  <line x1="52" y1="286" x2="548" y2="286" stroke="{accent}" stroke-opacity="0.55"/>
  <line x1="196" y1="302" x2="404" y2="302" stroke="{accent}" stroke-opacity="0.28"/>
  <line x1="140" y1="318" x2="460" y2="318" stroke="{accent}" stroke-opacity="0.16"/>
  <circle cx="505" cy="352" r="4" fill="{accent}"/>
  <circle cx="520" cy="352" r="4" fill="{accent}" fill-opacity="0.5"/>
  <circle cx="535" cy="352" r="4" fill="{accent}" fill-opacity="0.22"/>
  <text x="52" y="440" fill="{MUTED}" font-family="{SANS}" font-size="11" letter-spacing="6">PLAYLIST</text>
  <text x="52" y="500" fill="{INK}" font-family="{SERIF}" font-size="44">{safe_title}</text>
  <text x="52" y="546" fill="{MUTED}" font-family="{SANS}" font-size="10" letter-spacing="4">CURATED · MUSIC ONLINE</text>
"""
    else:
        cx = 396 + (index % 3 - 1) * 30
        cy = 206 + (index % 2) * 16
        angle = (index * 23) % 360
        motif = f"""
  <text x="130" y="470" text-anchor="middle" fill="{accent}" fill-opacity="0.055"
        font-family="{SERIF}" font-size="330" font-style="italic">{number}</text>
  <g transform="translate({cx} {cy}) rotate({angle})">
    <circle r="168" fill="none" stroke="{accent}" stroke-opacity="0.16"/>
    <circle r="132" fill="none" stroke="{accent}" stroke-opacity="0.34" stroke-dasharray="2 10"/>
    <circle r="96" fill="none" stroke="{accent}" stroke-opacity="0.55"/>
    <circle r="58" fill="none" stroke="{accent}" stroke-opacity="0.85"/>
    <circle r="5" fill="{accent}"/>
    <line x1="-212" y1="0" x2="-172" y2="0" stroke="{accent}" stroke-opacity="0.55"/>
    <line x1="172" y1="0" x2="212" y2="0" stroke="{accent}" stroke-opacity="0.55"/>
  </g>
  <line x1="52" y1="414" x2="548" y2="414" stroke="{accent}" stroke-opacity="0.3"/>
  <text x="52" y="448" fill="{MUTED}" font-family="{SANS}" font-size="11" letter-spacing="6">ALBUM · NO. {number}</text>
  <text x="52" y="508" fill="{INK}" font-family="{SERIF}" font-size="46">{safe_title}</text>
  <text x="52" y="548" fill="{accent}" font-family="{SANS}" font-size="10" letter-spacing="5">MUSIC ONLINE · 2026</text>
"""

    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="600" height="600" viewBox="0 0 600 600">
  <defs>
    <radialGradient id="glow" cx="26%" cy="16%" r="86%">
      <stop offset="0%" stop-color="#2b2214"/>
      <stop offset="55%" stop-color="#12100c"/>
      <stop offset="100%" stop-color="{BG}"/>
    </radialGradient>
    <filter id="grain">
      <feTurbulence type="fractalNoise" baseFrequency="0.82" numOctaves="3" stitchTiles="stitch"/>
      <feColorMatrix type="saturate" values="0"/>
    </filter>
  </defs>
  <rect width="600" height="600" fill="url(#glow)"/>
  <rect width="600" height="600" filter="url(#grain)" opacity="0.055"/>
  <rect x="24" y="24" width="552" height="552" fill="none" stroke="{accent}" stroke-opacity="0.22"/>
  <text x="52" y="70" fill="{accent}" font-family="{SANS}" font-size="10" letter-spacing="5">MUSIC ONLINE</text>
  <text x="548" y="70" text-anchor="end" fill="{MUTED}" font-family="{SANS}" font-size="10" letter-spacing="3">NO. {number} / 2026</text>
  <text x="576" y="300" transform="rotate(90 576 300)" text-anchor="middle" fill="{MUTED}"
        font-family="{SANS}" font-size="9" letter-spacing="5">SIDE A</text>
{motif}</svg>
"""


def main() -> None:
    os.makedirs(AUDIO_DIR, exist_ok=True)
    os.makedirs(COVER_DIR, exist_ok=True)

    for index, (duration, base) in enumerate(TRACKS, start=1):
        write_tone(os.path.join(AUDIO_DIR, f"track-{index:02d}.wav"), duration, base)

    entries = [
        ("artist", 1, "林间电台"),
        ("artist", 2, "Neon Harbor"),
        ("artist", 3, "北纬三十度"),
        ("artist", 4, "Blue Lantern Trio"),
        ("artist", 5, "纸飞机乐队"),
        ("artist", 6, "晨雾钢琴"),
        ("album", 1, "松针与晚风"),
        ("album", 2, "Night Signal"),
        ("album", 3, "城市温度"),
        ("album", 4, "Small Hours"),
        ("album", 5, "逆风起飞"),
        ("album", 6, "清晨练习曲"),
        ("playlist", 1, "深夜循环"),
        ("playlist", 2, "通勤歌单"),
        ("playlist", 3, "周末放松"),
    ]

    for kind, index, name in entries:
        filename = f"{kind}-{index:02d}.svg"
        with open(os.path.join(COVER_DIR, filename), "w", encoding="utf-8") as handle:
            handle.write(cover_svg(name, kind, index))

    print("generated", len(TRACKS), "audio files and", len(entries), "covers in", SEED)


if __name__ == "__main__":
    main()
