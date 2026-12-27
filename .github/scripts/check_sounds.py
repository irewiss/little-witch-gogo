#!/usr/bin/env python3
"""Fails when a short sound is played but never loaded: on the phone it would be silent, with no error (Raphael's fall sound, 2026-12-26).

Short sounds go through a SoundPool, which only plays what was loaded first. The story (ProAudio in Prologue.kt) has its own list and
falls back to the game's list (Sfx.kt); everything else only has the game's list. Music, loops and PStep.Sound / Cue.Sound open their
file themselves and need no list.
"""
import re
import sys
from pathlib import Path

SRC = Path(__file__).resolve().parents[2] / "app/src/main/java/com/littlewitch/gogo"
RAW = re.compile(r"R\.raw\.(\w+)")
STORY = re.compile(r"(?:\bCue\.Hit|\bPStep\.Sfx|\baudio\.sfx)\(")
GAME = re.compile(r"\bSfx\.(?:play|start|loop)\(")


def loaded(name: str) -> set[str]:
    """The sounds in the `listOf(...).forEach { ids[it] = ... }` of a file."""
    text = (SRC / name).read_text()
    end = re.search(r"\.forEach \{ ids\[it\] = \w+\.load\(", text)
    if not end:
        sys.exit(f"{name}: the list of loaded sounds has moved, update {Path(__file__).name}")
    return set(RAW.findall(text[text.rindex("listOf(", 0, end.start()):end.start()]))


def arguments(text: str, start: int) -> str:
    """What is between the brackets of the call that opens just before [start]."""
    depth, i = 1, start
    while depth and i < len(text):
        depth += {"(": 1, ")": -1}.get(text[i], 0)
        i += 1
    return text[start:i]


game = loaded("Sfx.kt")
story = loaded("Prologue.kt") | game
missing, checked = [], 0
for file in sorted(SRC.rglob("*.kt")):
    text = file.read_text()
    for call, ok in ((STORY, story), (GAME, game)):
        for m in call.finditer(text):
            for sound in RAW.findall(arguments(text, m.end())):
                checked += 1
                if sound not in ok:
                    missing.append(f"{file.name}:{text.count(chr(10), 0, m.start()) + 1}: {sound} is played but never loaded")
print("\n".join(missing) or f"{checked} short sounds checked, all of them are loaded.")
sys.exit(1 if missing else 0)
