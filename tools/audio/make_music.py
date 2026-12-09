"""The worlds' music: one generative piece per world (two for the dead Earth), composed and synthesised here with
numpy/scipy, encoded to stereo Ogg Vorbis with ffmpeg. Seeded, stable output.

Each piece has a scale, a chord progression, a tempo and an arc (an intro of pads, the melody, a fuller middle, an
outro) and its own instruments: warm or glassy pads, FM bells, plucked strings (Karplus-Strong), a soft piano, a
bowed voice, a formant choir, drones, a frame drum; all through a long stereo convolution reverb.

    python3 tools/audio/make_music.py            (all)
    python3 tools/audio/make_music.py moon mars  (some)

Writes assets/intersolarsystem/sounds/music/<name>.ogg and the music.* entries of sounds.json. The worlds' dimension
types and the dead Earth's biomes point at them (minecraft:audio/background_music), see apply_attributes().
"""
import json
import subprocess
import sys
import tempfile
import wave
from pathlib import Path

import numpy as np
from scipy.signal import butter, fftconvolve, sosfilt

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/intersolarsystem"
DATA = ROOT / "src/main/resources/data/intersolarsystem"
RATE = 32000

SCALES = {
    "aeolian": [0, 2, 3, 5, 7, 8, 10],
    "dorian": [0, 2, 3, 5, 7, 9, 10],
    "lydian": [0, 2, 4, 6, 7, 9, 11],
    "phrygian": [0, 1, 3, 5, 7, 8, 10],
    "mixolydian": [0, 2, 4, 5, 7, 9, 10],
    "harmonic": [0, 2, 3, 5, 7, 8, 11],
    "mixob6": [0, 2, 4, 5, 7, 8, 10],
    "whole": [0, 2, 4, 6, 8, 10],
    "majpent": [0, 2, 4, 7, 9],
    "minpent": [0, 3, 5, 7, 10],
}


def hz(midi):
    return 440.0 * 2 ** ((midi - 69) / 12)


def n(sec):
    return int(round(sec * RATE))


def lp(x, f, order=2):
    return sosfilt(butter(order, min(f, RATE / 2 - 100), btype="low", fs=RATE, output="sos"), x)


def hp(x, f, order=2):
    return sosfilt(butter(order, f, btype="high", fs=RATE, output="sos"), x)


def bp(x, lo, hi, order=2):
    return sosfilt(butter(order, [lo, hi], btype="band", fs=RATE, output="sos"), x)


def adsr(length, a, r, sustain=1.0, d=0.0):
    """An envelope: attack a s, decay d s to sustain, release r s at the end (all clipped to the length)."""
    env = np.full(length, sustain, dtype=float)
    na = min(n(a), length)
    nd = min(n(d), length - na)
    nr = min(n(r), length - na)
    if na:
        env[:na] = np.linspace(0, 1, na) ** 1.5
    if nd:
        env[na:na + nd] = np.linspace(1, sustain, nd)
    if nr:
        env[length - nr:] *= np.linspace(1, 0, nr) ** 1.6
    return env


# ---------------------------------------------------------------- instruments (mono, return samples)

def pad(f, dur, rnd, bright=0.5, detune=7.0, voices=3, a=2.5, r=3.0, partials=10, wobble=0.15):
    """A warm additive pad: detuned voices, harmonics rolling off by brightness, slow per-partial shimmer."""
    length = n(dur)
    t = np.arange(length) / RATE
    out = np.zeros(length)
    roll = 2.2 - 1.4 * bright
    for v in range(voices):
        cents = (v - (voices - 1) / 2) * detune + rnd.uniform(-2, 2)
        fv = f * 2 ** (cents / 1200)
        for k in range(1, partials + 1):
            if fv * k > RATE / 2.4:
                break
            amp = 1.0 / k ** roll
            shimmer = 1 + wobble * np.sin(2 * np.pi * rnd.uniform(0.05, 0.3) * t + rnd.uniform(0, 6.28))
            out += amp * shimmer * np.sin(2 * np.pi * fv * k * t + rnd.uniform(0, 6.28))
    return out * adsr(length, a, r) / voices


def glass(f, dur, rnd, a=1.5, r=3.0):
    """A glassy pad: a pure tone, its octave and twelfth, slowly beating against a detuned twin."""
    length = n(dur)
    t = np.arange(length) / RATE
    out = np.zeros(length)
    for k, amp in ((1, 1.0), (2, 0.35), (3, 0.18), (5, 0.06)):
        for c in (-4, 4):
            out += amp * np.sin(2 * np.pi * f * k * 2 ** (c / 1200) * t + rnd.uniform(0, 6.28))
    return out * adsr(length, a, r) * 0.5


def bell(f, dur, rnd, ratio=3.5, index=2.0, decay=2.2):
    """An FM bell: the modulator dies away faster than the carrier, so it starts bright and ends pure."""
    length = n(dur)
    t = np.arange(length) / RATE
    env = np.exp(-t / decay) * np.minimum(1, t / 0.004)
    mod = index * np.exp(-t / (decay * 0.35)) * np.sin(2 * np.pi * f * ratio * t)
    out = np.sin(2 * np.pi * f * t + mod) + 0.25 * np.sin(2 * np.pi * f * 2.01 * t) * np.exp(-t / (decay * 0.5))
    return out * env


def pluck(f, dur, rnd, bright=0.5, decay=0.996):
    """Karplus-Strong string: a burst of filtered noise in a delay line, averaged a little each pass."""
    length = n(dur)
    period = max(2, int(round(RATE / f)))
    buf = lp(rnd.uniform(-1, 1, period * 2), 1500 + 6000 * bright)[-period:]
    out = np.empty(length)
    # The loop in blocks of one period: each block is the last one, averaged with itself shifted by one sample.
    prev = buf.copy()
    pos = 0
    while pos < length:
        nxt = decay * 0.5 * (prev + np.roll(prev, -1))
        nxt[-1] = decay * 0.5 * (prev[-1] + nxt[0])
        take = min(period, length - pos)
        out[pos:pos + take] = prev[:take]
        pos += take
        prev = nxt
    return out * adsr(length, 0.002, 0.15)


def piano(f, dur, rnd, bright=0.5):
    """A soft piano: slightly stretched partials, each dying faster than the one below, a felt hammer thump."""
    length = n(dur)
    t = np.arange(length) / RATE
    out = np.zeros(length)
    for k in range(1, 9):
        fk = f * k * (1 + 0.0004 * k * k)
        if fk > RATE / 2.4:
            break
        amp = (1.0 / k ** (1.6 - bright * 0.6))
        out += amp * np.sin(2 * np.pi * fk * t) * np.exp(-t * (0.5 + 0.35 * k) * (220 / max(f, 60)) ** 0.3)
    thump = lp(rnd.standard_normal(n(0.03)), 400) * np.linspace(1, 0, n(0.03)) * 0.3
    out[:len(thump)] += thump[:length]
    return out * adsr(length, 0.004, 0.4)


def bowed(f, dur, rnd, a=0.6, r=1.0, bright=0.4):
    """A bowed voice: a filtered sawtooth with delayed vibrato and a little bow noise."""
    length = n(dur)
    t = np.arange(length) / RATE
    vib = 1 + 0.004 * np.minimum(1, t / 0.8) * np.sin(2 * np.pi * 5.2 * t)
    phase = np.cumsum(f * vib) / RATE
    saw = (phase % 1.0) * 2 - 1
    x = lp(saw, f * (3 + 6 * bright)) + 0.03 * bp(rnd.standard_normal(length), f * 2, min(f * 8, 12000))
    return x * adsr(length, a, r) * 0.7


def choir(f, dur, rnd, vowel="a", a=2.0, r=2.5):
    """A wordless choir: a breathy pulse train through the formants of a vowel, several voices out of step."""
    formants = {"a": (800, 1150, 2900), "o": (450, 800, 2830), "u": (325, 700, 2530), "e": (400, 1600, 2700)}
    length = n(dur)
    t = np.arange(length) / RATE
    out = np.zeros(length)
    for v in range(4):
        fv = f * 2 ** (rnd.uniform(-9, 9) / 1200)
        vib = 1 + 0.005 * np.sin(2 * np.pi * rnd.uniform(4.5, 5.5) * t + rnd.uniform(0, 6))
        phase = np.cumsum(fv * vib) / RATE
        src = ((phase % 1.0) * 2 - 1) + 0.15 * rnd.standard_normal(length)
        for i, fm in enumerate(formants[vowel]):
            out += bp(src, fm * 0.88, fm * 1.12) * (1.0, 0.5, 0.2)[i]
    return out * adsr(length, a, r) * 0.6


def drone(f, dur, rnd, fifth=True):
    """A low drone: the root and (optionally) its fifth, a sub octave, slow beating."""
    length = n(dur)
    t = np.arange(length) / RATE
    out = np.sin(2 * np.pi * f * t) + 0.5 * np.sin(2 * np.pi * f * 0.5 * t)
    out += 0.3 * np.sin(2 * np.pi * f * 2.003 * t)
    if fifth:
        out += 0.45 * np.sin(2 * np.pi * f * 1.5 * 1.0015 * t)
    swell = 0.75 + 0.25 * np.sin(2 * np.pi * rnd.uniform(0.03, 0.07) * t + rnd.uniform(0, 6))
    return out * swell * adsr(length, 6, 6)


def frame_drum(rnd, low=True):
    length = n(0.6)
    t = np.arange(length) / RATE
    f = (90 if low else 180) * (1 + 0.6 * np.exp(-t / 0.02))
    body = np.sin(2 * np.pi * np.cumsum(f) / RATE) * np.exp(-t / (0.22 if low else 0.1))
    skin = bp(rnd.standard_normal(length), 300, 3000) * np.exp(-t / 0.03) * 0.25
    return body + skin


def shaker(rnd):
    length = n(0.12)
    return lp(hp(rnd.standard_normal(length), 4000), 9000) * np.exp(-np.arange(length) / RATE / 0.025) * 0.12


def wind(rnd, length, lo=200, hi=1200):
    noise = rnd.standard_normal(length + n(1))
    w = bp(noise, lo, hi)[n(1):]
    pts = max(4, int(length / RATE * 0.3) + 3)
    curve = np.interp(np.linspace(0, pts - 1, length), np.arange(pts), 0.6 + 0.4 * rnd.random(pts))
    return w * curve


# ---------------------------------------------------------------- the score

class Track:
    """A stereo canvas notes are placed on, with pan; reverb and mastering at the end."""

    def __init__(self, seconds, seed):
        self.length = n(seconds)
        self.L = np.zeros(self.length)
        self.R = np.zeros(self.length)
        self.rnd = np.random.default_rng(seed)

    def add(self, at, x, gain=1.0, pan=0.0):
        i = n(at)
        if i >= self.length:
            return
        x = x[:self.length - i] * gain
        a = (pan + 1) * np.pi / 4
        self.L[i:i + len(x)] += x * np.cos(a)
        self.R[i:i + len(x)] += x * np.sin(a)

    def master(self, reverb=4.0, wet=0.35, tone=9000, fade_in=3.0, fade_out=8.0):
        dry_l, dry_r = self.L, self.R
        ir_len = n(reverb)
        t = np.arange(ir_len) / RATE
        decay = np.exp(-t * 6.9 / reverb)
        wet_ch = []
        for ch, dry in enumerate((dry_l, dry_r)):
            ir = lp(self.rnd.standard_normal(ir_len), tone) * decay
            ir[:n(0.02)] *= np.linspace(0, 1, n(0.02))
            ir /= np.sqrt(np.sum(ir ** 2))
            wet_ch.append(fftconvolve(dry, ir)[:self.length])
        out = np.stack([dry_l * (1 - wet) + wet_ch[0] * wet * 1.8, dry_r * (1 - wet) + wet_ch[1] * wet * 1.8])
        out = hp(out, 30)
        out[:, :n(fade_in)] *= np.linspace(0, 1, n(fade_in))
        out[:, -n(fade_out):] *= np.linspace(1, 0, n(fade_out)) ** 1.5
        peak = np.max(np.abs(out))
        out = np.tanh(out / peak * 1.1) / np.tanh(1.1) * 0.84
        return out


def chord(root, scale, degree, size=3, spread=0):
    """The notes (midi) of the triad (or seventh) on a degree of the scale, optionally spread over two octaves."""
    s = SCALES[scale]
    notes = []
    for k in range(size):
        d = degree + 2 * k
        notes.append(root + s[d % len(s)] + 12 * (d // len(s)))
    if spread and len(notes) >= 3:
        notes[1] += 12
    return notes


def degree_note(root, scale, d):
    s = SCALES[scale]
    return root + s[d % len(s)] + 12 * (d // len(s))


def motif(rnd, beats, density, span=(0, 9), start=4):
    """A short phrase: (beat offset, length in beats, scale degree), a walk with leaps and rests."""
    out = []
    b = 0.0
    d = start
    lengths = [0.5, 1, 1, 1.5, 2, 2, 3]
    while b < beats - 0.5:
        ln = float(rnd.choice(lengths))
        if rnd.random() < density:
            out.append((b, ln, d))
        step = int(rnd.choice([-2, -1, -1, 1, 1, 2, 3, -3, 0]))
        d = int(np.clip(d + step, span[0], span[1]))
        b += ln
    return out


def vary(rnd, phrase, span):
    """The phrase again, a note or two moved, an ending changed."""
    out = []
    for b, ln, d in phrase:
        if rnd.random() < 0.25:
            d = int(np.clip(d + int(rnd.choice([-1, 1, 2])), span[0], span[1]))
        out.append((b, ln, d))
    if out and rnd.random() < 0.6:
        b, ln, d = out[-1]
        out[-1] = (b, ln, int(np.clip(span[0] + 2 * int(rnd.integers(0, 3)), span[0], span[1])))
    return out


def compose(spec):
    """Lays out a piece from its spec (see PIECES): sections of chords, a melody built from motifs, layers that come
    and go over the arc."""
    rnd = np.random.default_rng(spec["seed"])
    beat = 60.0 / spec["bpm"]
    bar = beat * spec.get("meter", 4)
    prog = spec["prog"]
    chord_bars = spec.get("chord_bars", 2)
    sections = spec["sections"]  # list of (name, cycles of the progression)
    total_bars = sum(c for _, c in sections) * len(prog) * chord_bars
    seconds = total_bars * bar + spec.get("tail", 8)
    tr = Track(seconds, spec["seed"])
    root, scale = spec["root"], spec["scale"]
    span = spec.get("span", (2, 11))
    phrase = motif(rnd, chord_bars * spec.get("meter", 4) * 2, spec.get("density", 0.7), span, start=span[0] + 3)
    time = 0.0
    for name, cycles in sections:
        layers = spec["layers"][name]
        for cyc in range(cycles):
            for ci, deg in enumerate(prog):
                dur = chord_bars * bar
                notes = chord(root, scale, deg, size=spec.get("chord_size", 3), spread=1)
                inst = spec["voices"]
                if "pad" in layers:
                    for k, m in enumerate(notes):
                        x = inst["pad"](hz(m), dur + 3.0, tr.rnd)
                        tr.add(time, x, spec.get("pad_gain", 0.16), pan=(k - 1) * 0.5)
                if "drone" in layers and ci == 0:
                    x = drone(hz(root - 24 + spec.get("drone_shift", 0)), dur * len(prog) + 4, tr.rnd,
                              fifth=spec.get("drone_fifth", True))
                    tr.add(time, x, spec.get("drone_gain", 0.12))
                if "bass" in layers:
                    x = inst.get("bass", bowed)(hz(notes[0] - 12), dur * 0.95, tr.rnd)
                    tr.add(time, x, spec.get("bass_gain", 0.18))
                if "arp" in layers:
                    pattern = spec.get("arp", [0, 1, 2, 1])
                    step = beat * spec.get("arp_step", 0.5)
                    k = 0
                    while k * step < dur - 0.01:
                        m = notes[pattern[k % len(pattern)] % len(notes)] + 12 * spec.get("arp_octave", 1)
                        x = inst["arp"](hz(m), step * 3 + 0.8, tr.rnd)
                        tr.add(time + k * step, x, spec.get("arp_gain", 0.12) * (0.8 + 0.4 * tr.rnd.random()),
                               pan=np.sin(k * 0.9) * 0.6)
                        k += 1
                if "drum" in layers:
                    for b in spec.get("drum_beats", [0, 2.5, 3]):
                        for bb in range(chord_bars):
                            t0 = time + bb * bar + b * beat
                            tr.add(t0, frame_drum(tr.rnd, low=(b % 2 == 0)), spec.get("drum_gain", 0.25), pan=-0.15)
                    if spec.get("shaker"):
                        for k in range(int(chord_bars * spec.get("meter", 4) * 2)):
                            tr.add(time + k * beat / 2, shaker(tr.rnd), 0.35 if k % 2 else 0.2, pan=0.35)
                if "wind" in layers and ci == 0:
                    length = n(dur * len(prog) + 2)
                    tr.add(time, wind(tr.rnd, length, *spec.get("wind_band", (200, 1200))),
                           spec.get("wind_gain", 0.05))
                if "sparkle" in layers:
                    for _ in range(spec.get("sparkle_n", 2)):
                        at = time + tr.rnd.uniform(0, dur)
                        m = degree_note(root + 24, scale, int(tr.rnd.integers(0, 10)))
                        tr.add(at, inst.get("sparkle", bell)(hz(m), 5.0, tr.rnd), spec.get("sparkle_gain", 0.05),
                               pan=tr.rnd.uniform(-0.9, 0.9))
                time += dur
            # The melody: over each pair of chords the phrase or a variation of it.
            if "melody" in layers or "melody2" in layers:
                start = time - len(prog) * chord_bars * bar
                lead = spec["voices"]["lead"]
                cur = phrase
                for pair in range(0, len(prog), 2):
                    cur = phrase if (pair // 2 + cyc) % 2 == 0 else vary(rnd, phrase, span)
                    base = start + pair * chord_bars * bar
                    for b, ln, d in cur:
                        m = degree_note(root + 12 * spec.get("lead_octave", 1), scale, d)
                        x = lead(hz(m), ln * beat * spec.get("legato", 1.4) + 0.6, tr.rnd)
                        tr.add(base + b * beat, x, spec.get("lead_gain", 0.2), pan=spec.get("lead_pan", 0.1))
                        if "melody2" in layers and tr.rnd.random() < 0.5:
                            m2 = degree_note(root + 12 * spec.get("lead_octave", 1), scale, d - 2)
                            x2 = spec["voices"].get("second", lead)(hz(m2), ln * beat * 1.4 + 0.6, tr.rnd)
                            tr.add(base + b * beat + 0.02, x2, spec.get("lead_gain", 0.2) * 0.55, pan=-0.35)
    return tr.master(reverb=spec.get("reverb", 4.0), wet=spec.get("wet", 0.35), tone=spec.get("tone", 9000))


# ---------------------------------------------------------------- Vael'eth: just intonation and glides

def vael_piece(seed):
    """The Vael's music: just-intoned chords with the seventh and eleventh harmonics, glass voices sliding between
    them, a subharmonic pulse like the station's breathing, and a choir that never quite lands on a pitch we know."""
    rnd = np.random.default_rng(seed)
    base = 98.0
    chords = [(1, 7 / 6, 3 / 2, 7 / 4), (1, 11 / 8, 3 / 2, 15 / 8), (8 / 9, 7 / 6, 4 / 3, 7 / 4),
              (1, 9 / 8, 11 / 8, 13 / 8), (7 / 8, 21 / 16, 3 / 2, 7 / 4), (1, 7 / 6, 3 / 2, 2)]
    dur = 10.0
    order = [0, 1, 2, 3, 0, 4, 1, 5, 2, 3, 4, 5]
    tr = Track(len(order) * dur + 10, seed)
    t0 = 0.0
    prev = None
    for idx, ci in enumerate(order):
        c = chords[ci]
        for k, ratio in enumerate(c):
            f = base * ratio * (2 if k >= 2 else 1)
            tr.add(t0, glass(f, dur + 4, rnd, a=3.0, r=4.0), 0.12, pan=(k - 1.5) * 0.45)
        if idx >= 2:
            tr.add(t0, choir(base * c[1] * 2, dur + 3, rnd, vowel="u" if idx % 2 else "o", a=3, r=3), 0.06)
        # A glide from the last chord's top to this one's, an octave up.
        if prev is not None:
            length = n(4.0)
            t = np.arange(length) / RATE
            f = np.geomspace(base * prev[-1] * 4, base * c[-1] * 4, length)
            x = np.sin(2 * np.pi * np.cumsum(f) / RATE) * np.sin(np.pi * t / 4.0) ** 2
            x += 0.3 * np.sin(2 * np.pi * np.cumsum(f * 1.5) / RATE) * np.sin(np.pi * t / 4.0) ** 3
            tr.add(t0 + 2.0, x, 0.05, pan=rnd.uniform(-0.7, 0.7))
        # The station breathing: a subharmonic pulse.
        if 3 <= idx <= 10:
            for b in range(5):
                length = n(1.6)
                t = np.arange(length) / RATE
                x = np.sin(2 * np.pi * base / 2 * t) * np.exp(-t / 0.5) * np.minimum(1, t / 0.05)
                tr.add(t0 + b * 2.0, x, 0.18)
        # High crystal tones from the chord, one or two.
        for _ in range(2 if idx > 1 else 0):
            f = base * c[int(rnd.integers(0, 4))] * 8
            tr.add(t0 + rnd.uniform(0, dur), bell(f, 6, rnd, ratio=2.76, index=1.2, decay=2.5), 0.04,
                   pan=rnd.uniform(-0.8, 0.8))
        prev = c
        t0 += dur
    return tr.master(reverb=7.0, wet=0.55, tone=7000)


# ---------------------------------------------------------------- the pieces

def soft_pad(bright):
    return lambda f, d, r: pad(f, d, r, bright=bright)


PIECES = {
    # The dead Earth: grief, and something still going on under it.
    "dead_earth_1": dict(seed=101, bpm=54, root=50, scale="aeolian", prog=[0, 5, 2, 6], chord_bars=2,
                         sections=[("intro", 1), ("a", 2), ("b", 2), ("outro", 1)],
                         layers={"intro": {"pad", "drone", "wind"}, "a": {"pad", "drone", "melody", "wind"},
                                 "b": {"pad", "bass", "melody", "melody2", "sparkle"}, "outro": {"pad", "wind"}},
                         voices={"pad": soft_pad(0.25), "lead": piano, "bass": bowed,
                                 "sparkle": lambda f, d, r: bell(f, d, r, ratio=1.41, index=1.0, decay=1.6)},
                         density=0.55, lead_gain=0.32, pad_gain=0.12, wind_gain=0.04, reverb=4.5, wet=0.4,
                         span=(2, 10)),
    "dead_earth_2": dict(seed=102, bpm=60, root=45, scale="dorian", prog=[0, 3, 5, 4], chord_bars=2,
                         sections=[("intro", 1), ("a", 2), ("b", 2), ("outro", 1)],
                         layers={"intro": {"pad", "arp"}, "a": {"pad", "arp", "melody"},
                                 "b": {"pad", "bass", "melody", "arp", "drone"}, "outro": {"pad", "arp"}},
                         voices={"pad": soft_pad(0.3), "lead": lambda f, d, r: bowed(f, d, r, a=0.4, r=0.8),
                                 "arp": lambda f, d, r: pluck(f, d, r, bright=0.3, decay=0.993), "bass": bowed},
                         arp=[0, 2, 1, 2], arp_step=0.5, arp_gain=0.1, density=0.6, lead_gain=0.17, pad_gain=0.1,
                         reverb=3.5, wet=0.35),
    # Low Earth orbit: the planet turning under you, bright and enormous.
    "orbit": dict(seed=103, bpm=62, root=52, scale="lydian", prog=[0, 1, 0, 4], chord_bars=2,
                  sections=[("intro", 1), ("a", 2), ("b", 2), ("outro", 1)],
                  layers={"intro": {"pad", "sparkle"}, "a": {"pad", "arp", "sparkle"},
                          "b": {"pad", "arp", "melody", "bass"}, "outro": {"pad", "sparkle"}},
                  voices={"pad": soft_pad(0.6), "lead": lambda f, d, r: bell(f, d, r, ratio=2.0, index=1.2, decay=2.5),
                          "arp": lambda f, d, r: bell(f, d, r, ratio=3.0, index=0.8, decay=1.2), "bass": bowed},
                  arp=[0, 1, 2, 3, 2, 1], arp_step=0.5, arp_octave=1, chord_size=4, arp_gain=0.07, density=0.5,
                  lead_gain=0.12, pad_gain=0.1, sparkle_n=3, reverb=6.0, wet=0.5),
    # The Moon: grey glass, a long way from anything.
    "moon": dict(seed=104, bpm=48, root=47, scale="dorian", prog=[0, 3, 0, 6], chord_bars=3,
                 sections=[("intro", 1), ("a", 1), ("outro", 1)],
                 layers={"intro": {"pad", "drone"}, "a": {"pad", "melody", "sparkle", "drone"},
                         "outro": {"pad", "sparkle"}},
                 voices={"pad": lambda f, d, r: glass(f, d, r, a=3, r=4),
                         "lead": lambda f, d, r: bell(f, d, r, ratio=3.5, index=1.6, decay=3.0),
                         "sparkle": lambda f, d, r: bell(f, d, r, ratio=3.5, index=1.0, decay=3.5)},
                 density=0.4, lead_gain=0.16, pad_gain=0.09, drone_gain=0.08, sparkle_n=2, reverb=7.0, wet=0.55,
                 tone=6000),
    # Mars: rust, heat haze, a long horizon.
    "mars": dict(seed=105, bpm=66, root=40, scale="phrygian", prog=[0, 1, 0, 6], chord_bars=2,
                 sections=[("intro", 1), ("a", 2), ("b", 2), ("outro", 1)],
                 layers={"intro": {"drone", "wind"}, "a": {"drone", "pad", "melody", "wind"},
                         "b": {"drone", "pad", "melody", "arp", "drum"}, "outro": {"drone", "wind"}},
                 voices={"pad": soft_pad(0.2), "lead": lambda f, d, r: pluck(f, d, r, bright=0.55, decay=0.995),
                         "arp": lambda f, d, r: pluck(f, d, r, bright=0.3, decay=0.99)},
                 arp=[0, 0, 2, 0, 1, 0], arp_step=0.5, arp_octave=0, arp_gain=0.07, drum_beats=[0, 3],
                 drum_gain=0.18, density=0.75, lead_gain=0.2, pad_gain=0.08, drone_gain=0.15, lead_octave=2,
                 wind_band=(150, 900), wind_gain=0.06, span=(0, 9), reverb=3.5, wet=0.35),
    # Venus and Mercury: the furnace.
    "inner": dict(seed=106, bpm=50, root=37, scale="harmonic", prog=[0, 5, 4, 0], chord_bars=2,
                  sections=[("intro", 1), ("a", 2), ("b", 1), ("outro", 1)],
                  layers={"intro": {"drone", "pad"}, "a": {"drone", "pad", "bass", "sparkle"},
                          "b": {"drone", "pad", "bass", "melody"}, "outro": {"drone"}},
                  voices={"pad": lambda f, d, r: pad(f, d, r, bright=0.7, detune=16, wobble=0.5),
                          "lead": lambda f, d, r: bowed(f, d, r, a=1.0, r=1.5, bright=0.8),
                          "sparkle": lambda f, d, r: bell(f, d, r, ratio=1.41, index=3.0, decay=1.5)},
                  density=0.45, lead_gain=0.12, pad_gain=0.09, drone_gain=0.18, drone_fifth=False,
                  sparkle_gain=0.04, reverb=5.0, wet=0.45, tone=5000),
    # The belt: tumbling rock, a pulse.
    "belt": dict(seed=107, bpm=76, root=43, scale="mixolydian", prog=[0, 6, 3, 0], chord_bars=2,
                 sections=[("intro", 1), ("a", 2), ("b", 2), ("outro", 1)],
                 layers={"intro": {"arp", "pad"}, "a": {"arp", "pad", "bass"},
                         "b": {"arp", "pad", "bass", "melody", "sparkle"}, "outro": {"arp"}},
                 voices={"pad": soft_pad(0.45), "lead": lambda f, d, r: bell(f, d, r, ratio=2.0, index=1.5, decay=1.8),
                         "arp": lambda f, d, r: pluck(f, d, r, bright=0.6, decay=0.992), "bass": bowed},
                 arp=[0, 2, 1, 2, 0, 2, 1, 3], arp_step=0.5, chord_size=4, arp_gain=0.1, density=0.55,
                 lead_gain=0.12, pad_gain=0.08, reverb=4.5, wet=0.4),
    # The giants: storm bands wider than the Earth.
    "giants": dict(seed=108, bpm=44, root=36, scale="aeolian", prog=[0, 5, 3, 4], chord_bars=2,
                   sections=[("intro", 1), ("a", 1), ("b", 1), ("outro", 1)],
                   layers={"intro": {"pad", "drone", "wind"}, "a": {"pad", "drone", "choir", "melody"},
                           "b": {"pad", "drone", "bass", "melody", "melody2"}, "outro": {"pad", "drone", "wind"}},
                   voices={"pad": lambda f, d, r: pad(f, d, r, bright=0.35, voices=4, a=4, r=4),
                           "lead": lambda f, d, r: bowed(f, d, r, a=0.8, r=1.6, bright=0.3), "bass": bowed,
                           "second": lambda f, d, r: choir(f, d, r, vowel="o", a=0.8, r=1.5)},
                   density=0.5, lead_gain=0.17, pad_gain=0.13, drone_gain=0.2, lead_octave=1, wind_band=(80, 500),
                   wind_gain=0.07, reverb=6.5, wet=0.5, tone=5000),
    # The icy moons: bells under the ice, cold water moving.
    "icy_moons": dict(seed=109, bpm=56, root=54, scale="lydian", prog=[0, 4, 1, 0], chord_bars=2,
                      sections=[("intro", 1), ("a", 2), ("b", 2), ("outro", 1)],
                      layers={"intro": {"pad", "sparkle"}, "a": {"pad", "melody", "sparkle"},
                              "b": {"pad", "melody", "arp", "bass"}, "outro": {"pad", "sparkle"}},
                      voices={"pad": lambda f, d, r: glass(f, d, r, a=2, r=3),
                              "lead": lambda f, d, r: bell(f, d, r, ratio=2.76, index=1.4, decay=2.8),
                              "arp": lambda f, d, r: bell(f, d, r, ratio=4.0, index=0.6, decay=0.9), "bass": bowed,
                              "sparkle": lambda f, d, r: bell(f, d, r, ratio=5.4, index=0.8, decay=2.0)},
                      arp=[0, 2, 1, 2], arp_step=1.0, arp_octave=2, arp_gain=0.05, density=0.5, lead_gain=0.15,
                      pad_gain=0.09, sparkle_n=3, reverb=6.0, wet=0.5, tone=7000),
    # The edge: the Sun a bright star behind you, and almost nothing.
    "edge": dict(seed=110, bpm=40, root=45, scale="minpent", prog=[0, 3, 1, 0], chord_bars=2,
                 sections=[("intro", 1), ("a", 1), ("b", 1), ("outro", 1)],
                 layers={"intro": {"drone", "sparkle"}, "a": {"drone", "pad", "melody"},
                         "b": {"pad", "melody", "sparkle"}, "outro": {"drone"}},
                 voices={"pad": lambda f, d, r: glass(f, d, r, a=4, r=5),
                         "lead": lambda f, d, r: piano(f, d, r, bright=0.2),
                         "sparkle": lambda f, d, r: bell(f, d, r, ratio=3.5, index=0.8, decay=4.0)},
                 density=0.3, lead_gain=0.24, pad_gain=0.07, drone_gain=0.1, sparkle_n=1, reverb=8.0, wet=0.6,
                 tone=5000),
    # Redwell, Proxima b: a village under a red sun; a tune people could sing.
    "proxima_b": dict(seed=111, bpm=88, root=55, scale="majpent", prog=[0, 3, 4, 0, 0, 2, 3, 4], chord_bars=1,
                      meter=3, chord_size=3,
                      sections=[("intro", 1), ("a", 3), ("b", 3), ("outro", 1)],
                      layers={"intro": {"arp", "pad"}, "a": {"arp", "pad", "melody", "drum"},
                              "b": {"arp", "pad", "melody", "melody2", "drum", "bass"}, "outro": {"arp", "pad"}},
                      voices={"pad": soft_pad(0.4), "lead": lambda f, d, r: pluck(f, d, r, bright=0.7, decay=0.996),
                              "second": lambda f, d, r: bowed(f, d, r, a=0.15, r=0.4, bright=0.5),
                              "arp": lambda f, d, r: pluck(f, d, r, bright=0.4, decay=0.993), "bass": bowed},
                      arp=[0, 1, 2], arp_step=1.0, arp_octave=0, arp_gain=0.1, drum_beats=[0, 2], drum_gain=0.2,
                      shaker=True, density=0.85, lead_gain=0.2, pad_gain=0.06, legato=1.1, reverb=2.5, wet=0.28,
                      span=(3, 12)),
    # Proxima c and d: a red dwarf's flares and a strange, hopeful light.
    "proxima": dict(seed=112, bpm=58, root=50, scale="mixob6", prog=[0, 5, 6, 4], chord_bars=2,
                    sections=[("intro", 1), ("a", 2), ("b", 2), ("outro", 1)],
                    layers={"intro": {"pad", "drone"}, "a": {"pad", "melody", "drone", "sparkle"},
                            "b": {"pad", "melody", "arp", "bass"}, "outro": {"pad", "sparkle"}},
                    voices={"pad": soft_pad(0.5), "lead": lambda f, d, r: bowed(f, d, r, a=0.5, r=1.0, bright=0.5),
                            "arp": lambda f, d, r: bell(f, d, r, ratio=1.99, index=1.0, decay=1.0), "bass": bowed,
                            "sparkle": lambda f, d, r: bell(f, d, r, ratio=3.5, index=1.0, decay=2.5)},
                    arp=[0, 1, 2, 1], arp_step=0.5, arp_gain=0.06, density=0.55, lead_gain=0.15, pad_gain=0.09,
                    reverb=5.0, wet=0.45),
}

# Which sound event each piece is, and which worlds play which.
EVENTS = {
    "dead_earth": ["dead_earth_1", "dead_earth_2"],
    "orbit": ["orbit"],
    "moon": ["moon"],
    "mars": ["mars"],
    "inner": ["inner"],
    "belt": ["belt"],
    "giants": ["giants"],
    "icy_moons": ["icy_moons"],
    "edge": ["edge"],
    "proxima_b": ["proxima_b"],
    "proxima": ["proxima"],
    "umbra": ["umbra"],
}
WORLDS = {
    "orbit": ["orbit", "ship_interior"],
    "moon": ["moon"],
    "mars": ["mars"],
    "inner": ["venus", "mercury"],
    "belt": ["asteroid_belt", "ceres"],
    "giants": ["jupiter", "saturn", "uranus", "neptune", "saturn_rings"],
    "icy_moons": ["io", "europa", "ganymede", "callisto", "titan", "enceladus", "miranda", "titania", "triton",
                  "nameless"],
    "edge": ["pluto", "charon", "kuiper_belt", "oort_cloud"],
    "proxima_b": ["proxima_b"],
    "proxima": ["proxima_c", "proxima_d"],
    "umbra": ["umbra"],
}


def write_stereo(name, x):
    out = ASSETS / "sounds/music" / f"{name}.ogg"
    out.parent.mkdir(parents=True, exist_ok=True)
    pcm = (np.clip(x.T, -1, 1) * 32767).astype("<i2")
    with tempfile.TemporaryDirectory() as tmp:
        wav = Path(tmp) / "x.wav"
        with wave.open(str(wav), "wb") as w:
            w.setnchannels(2)
            w.setsampwidth(2)
            w.setframerate(RATE)
            w.writeframes(pcm.tobytes())
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav), "-c:a", "libvorbis", "-q:a", "0",
                        str(out)], check=True)
    return out


def sounds_json():
    p = ASSETS / "sounds.json"
    d = json.loads(p.read_text(encoding="utf-8"))
    for ev, files in EVENTS.items():
        d[f"music.{ev}"] = {"sounds": [{"name": f"intersolarsystem:music/{f}", "stream": True} for f in files]}
    p.write_text(json.dumps(d, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def music_attr(ev, lo=3600, hi=9600):
    entry = {"sound": f"intersolarsystem:music.{ev}", "min_delay": lo, "max_delay": hi}
    return {"default": entry, "creative": entry}


def apply_attributes():
    """Points each world's dimension type, and the dead Earth's biomes, at their music."""
    for ev, worlds in WORLDS.items():
        for w in worlds:
            p = DATA / "dimension_type" / f"{w}.json"
            d = json.loads(p.read_text(encoding="utf-8"))
            d.setdefault("attributes", {})["minecraft:audio/background_music"] = music_attr(ev)
            p.write_text(json.dumps(d, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    for p in sorted((DATA / "worldgen/biome").glob("*.json")):
        d = json.loads(p.read_text(encoding="utf-8"))
        if p.stem in EARTH_BIOMES:
            d.setdefault("attributes", {})["minecraft:audio/background_music"] = music_attr("dead_earth")
            p.write_text(json.dumps(d, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


EARTH_BIOMES = {"ash_desert", "dried_seabed", "petrified_forest", "irradiated_crater", "frozen_megalopolis",
                "acid_swamp", "junk_mountains", "salt_flats", "deep_canyons", "oasis", "abandoned_farmland",
                "oil_field"}


def main():
    only = set(sys.argv[1:])
    for name, spec in PIECES.items():
        if only and name not in only:
            continue
        x = compose(spec)
        out = write_stereo(name, x)
        print(f"{name}: {x.shape[1] / RATE:.0f} s, {out.stat().st_size // 1024} KiB")
    if not only or "umbra" in only:
        x = vael_piece(113)
        out = write_stereo("umbra", x)
        print(f"umbra: {x.shape[1] / RATE:.0f} s, {out.stat().st_size // 1024} KiB")
    sounds_json()
    apply_attributes()


if __name__ == "__main__":
    main()
