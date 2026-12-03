"""Procedural placeholder sounds for Invoker Boss (synthesized, no samples).

Writes src/main/resources/assets/invokerboss/sounds/<name>.ogg and sounds.json. Needs numpy and ffmpeg with libvorbis.
Replace any .ogg with a real recording of the same name.

    python3 tools/gen_sounds.py
"""
import json
import os
import subprocess
import tempfile
import wave

import numpy as np

SR = 44100
ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "invokerboss")
rng = np.random.default_rng(1)


def t(sec):
    return np.linspace(0, sec, int(SR * sec), endpoint=False)


def env(n, attack=0.01, release=0.3):
    e = np.ones(n)
    a = max(1, int(SR * attack))
    r = max(1, int(SR * release))
    e[:a] = np.linspace(0, 1, a)
    e[-r:] *= np.linspace(1, 0, r) ** 2
    return e


def noise(n):
    return rng.uniform(-1, 1, n)


def lowpass(x, k):
    """Cheap one-pole lowpass, k in (0,1]: smaller = darker."""
    y = np.empty_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc += k * (v - acc)
        y[i] = acc
    return y


def chime(freqs, sec=0.5, decay=6):
    x = t(sec)
    s = sum(np.sin(2 * np.pi * f * x) * np.exp(-decay * x) / (i + 1) for i, f in enumerate(freqs))
    return s * env(len(x), 0.005, 0.05)


def sweep(f0, f1, sec, kind="sin"):
    x = t(sec)
    f = np.linspace(f0, f1, len(x))
    ph = 2 * np.pi * np.cumsum(f) / SR
    return np.sin(ph) if kind == "sin" else np.sign(np.sin(ph)) * 0.5


def mixdown(*parts):
    n = max(len(p) for p in parts)
    out = np.zeros(n)
    for p in parts:
        out[:len(p)] += p
    return out


SOUNDS = {
    "orb_quas": lambda: chime([1046, 1568, 2093], 0.45, 9) * 0.6,
    "orb_wex": lambda: (chime([880, 1320], 0.35, 10) + lowpass(noise(int(SR * 0.35)), 0.6) * np.exp(-14 * t(0.35)) * 0.4) * 0.6,
    "orb_exort": lambda: (chime([523, 784], 0.45, 7) + lowpass(noise(int(SR * 0.45)), 0.15) * np.exp(-6 * t(0.45)) * 0.5) * 0.6,
    "invoke": lambda: mixdown(sweep(300, 1200, 0.5) * env(int(SR * 0.5), 0.02, 0.2) * 0.4, chime([1318, 1975, 2637], 0.9, 4) * 0.5),
    "cold_snap": lambda: mixdown(lowpass(noise(int(SR * 0.5)), 0.9) * np.exp(-12 * t(0.5)) * 0.6, chime([2093, 3136], 0.6, 6) * 0.5),
    "cold_snap_proc": lambda: lowpass(noise(int(SR * 0.25)), 0.95) * np.exp(-20 * t(0.25)) * 0.6 + chime([2637], 0.25, 14) * 0.3,
    "ghost_walk": lambda: lowpass(noise(int(SR * 1.2)), 0.05) * env(int(SR * 1.2), 0.3, 0.6) * 2.5 + sweep(600, 200, 1.2) * env(int(SR * 1.2), 0.2, 0.8) * 0.15,
    "ice_wall": lambda: lowpass(noise(int(SR * 1.0)), 0.5) * env(int(SR * 1.0), 0.05, 0.5) * 0.6 + chime([1568, 2349], 1.0, 3) * 0.3,
    "emp_charge": lambda: (sweep(80, 400, 2.6) * 0.3 + lowpass(noise(int(SR * 2.6)), 0.3) * 0.2) * env(int(SR * 2.6), 0.4, 0.1) * np.linspace(0.3, 1, int(SR * 2.6)),
    "emp_blast": lambda: lowpass(noise(int(SR * 0.9)), 0.4) * np.exp(-5 * t(0.9)) + sweep(900, 60, 0.9) * np.exp(-4 * t(0.9)) * 0.5,
    "tornado": lambda: lowpass(noise(int(SR * 2.0)), 0.08) * (0.6 + 0.4 * np.sin(2 * np.pi * 3 * t(2.0))) * env(int(SR * 2.0), 0.2, 0.8) * 3,
    "tornado_land": lambda: lowpass(noise(int(SR * 0.4)), 0.08) * np.exp(-10 * t(0.4)) * 3 + np.sin(2 * np.pi * 60 * t(0.4)) * np.exp(-12 * t(0.4)) * 0.6,
    "alacrity": lambda: mixdown(sweep(400, 1600, 0.4) * env(int(SR * 0.4), 0.01, 0.2) * 0.3, chime([1046, 1318, 1568], 0.7, 5) * 0.4),
    "sun_strike_charge": lambda: sweep(200, 700, 1.6) * env(int(SR * 1.6), 0.5, 0.2) * 0.25 + chime([392, 587], 1.6, 1.5) * 0.25,
    "sun_strike_blast": lambda: lowpass(noise(int(SR * 1.2)), 0.25) * np.exp(-3 * t(1.2)) * 1.2 + np.sin(2 * np.pi * 55 * t(1.2)) * np.exp(-4 * t(1.2)) * 0.7,
    "forge_spirit": lambda: lowpass(noise(int(SR * 1.0)), 0.12) * env(int(SR * 1.0), 0.1, 0.5) * 2 + sweep(150, 90, 1.0) * env(int(SR * 1.0), 0.1, 0.5) * 0.3,
    "forge_spirit_attack": lambda: lowpass(noise(int(SR * 0.3)), 0.3) * np.exp(-14 * t(0.3)) + sweep(600, 200, 0.3) * np.exp(-10 * t(0.3)) * 0.3,
    "meteor_incoming": lambda: lowpass(noise(int(SR * 1.4)), 0.1) * np.linspace(0.2, 1, int(SR * 1.4)) ** 2 * 3 + sweep(1200, 300, 1.4) * np.linspace(0.1, 0.5, int(SR * 1.4)) * 0.3,
    "meteor_impact": lambda: lowpass(noise(int(SR * 1.5)), 0.15) * np.exp(-2.5 * t(1.5)) * 2 + np.sin(2 * np.pi * 45 * t(1.5)) * np.exp(-3 * t(1.5)) * 0.8,
    "deafening_blast": lambda: mixdown(sweep(220, 110, 1.0, "sq") * env(int(SR * 1.0), 0.01, 0.6) * 0.5,
                                       lowpass(noise(int(SR * 1.0)), 0.3) * np.exp(-4 * t(1.0)) * 0.5),
}

SUBTITLES = {
    "orb_quas": "Quas", "orb_wex": "Wex", "orb_exort": "Exort", "invoke": "Invoke",
}


def write_ogg(name, data):
    data = np.asarray(data, dtype=np.float64)
    peak = np.max(np.abs(data)) or 1
    data = (data / peak * 0.85 * 32767).astype(np.int16)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        path = tmp.name
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(data.tobytes())
    out = os.path.join(ROOT, "sounds", name + ".ogg")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", path, "-c:a", "libvorbis", "-q:a", "4", out], check=True)
    os.remove(path)


if __name__ == "__main__":
    index = {}
    for name, fn in SOUNDS.items():
        write_ogg(name, fn())
        index[name] = {"sounds": [f"invokerboss:{name}"], "subtitle": f"subtitles.invokerboss.{name}"}
    with open(os.path.join(ROOT, "sounds.json"), "w") as f:
        json.dump(index, f, indent=2)
        f.write("\n")
    print(len(SOUNDS), "sounds generated")
