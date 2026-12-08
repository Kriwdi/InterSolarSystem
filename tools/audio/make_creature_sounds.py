"""Synthesises the creatures' sounds (mono Ogg Vorbis) with numpy and ffmpeg: grunts and squeals, bleats, croaks,
rotor buzz and gunfire, growls and howls, drills and servo clicks, wing flutter. Seeded noise, stable output.

    python3 tools/audio/make_creature_sounds.py
"""
import json

import numpy as np

from make_sounds import ASSETS, RATE, bandpass, envelope, lowpass, seconds, voice, write


def tone(freqs, amps=None):
    """A sum of sines following per-sample frequency curves (arrays), with optional per-harmonic amplitudes."""
    out = 0
    for i, f in enumerate(freqs):
        out = out + np.sin(2 * np.pi * np.cumsum(f) / RATE) * (1.0 if amps is None else amps[i])
    return out


def saw(f):
    phase = np.cumsum(f) / RATE
    return (phase % 1.0) * 2 - 1


def glide(a, b, n, curve=1.0):
    return a + (b - a) * np.linspace(0, 1, n) ** curve


def pad(x, before=0.0, after=0.05):
    return np.concatenate([np.zeros(seconds(before)), x, np.zeros(seconds(after))])


# ---------------------------------------------------------------- boar
def grunt(seed, length=0.32, pitch=80):
    rnd = np.random.default_rng(seed)
    n = seconds(length)
    f = pitch * (1 + 0.25 * np.sin(np.linspace(0, np.pi, n))) * rnd.uniform(0.9, 1.1)
    src = saw(f) + rnd.normal(size=n) * 0.6
    x = bandpass(src, 120, 900) * envelope(n, 0.1, 0.5)
    return pad(x)


def boar_ambient(seed):
    rnd = np.random.default_rng(seed)
    return np.concatenate([grunt(seed * 3 + i, rnd.uniform(0.18, 0.3)) for i in range(rnd.integers(2, 4))])


def squeal(seed, up=True, length=0.45):
    rnd = np.random.default_rng(seed)
    n = seconds(length)
    base = glide(650, 1150, n) if up else glide(1100, 420, n, 0.6)
    f = base * (1 + 0.04 * np.sin(2 * np.pi * 22 * np.arange(n) / RATE))
    x = bandpass(saw(f), 500, 3500) + bandpass(rnd.normal(size=n), 1500, 4000) * 0.3
    return pad(np.tanh(x * 1.5) * envelope(n, 0.08, 0.4))


def boar_death(seed):
    return np.concatenate([squeal(seed, up=False, length=0.7), grunt(seed + 5, 0.4, 60)])


def boar_charge(seed):
    rnd = np.random.default_rng(seed)
    snort = [bandpass(rnd.normal(size=seconds(0.2)), 300, 2200) * envelope(seconds(0.2), 0.05, 0.6) for _ in range(2)]
    thump = tone([np.full(seconds(0.25), 55.0)]) * np.exp(-np.linspace(0, 8, seconds(0.25)))
    return np.concatenate([snort[0], np.zeros(seconds(0.06)), snort[1], thump * 0.8, np.zeros(seconds(0.05))])


# ---------------------------------------------------------------- ram
def bleat(seed, pitch=180, length=0.75, fall=False):
    rnd = np.random.default_rng(seed)
    n = seconds(length)
    t = np.arange(n) / RATE
    f = pitch * rnd.uniform(0.92, 1.08) * (1 + 0.06 * np.sin(2 * np.pi * 7.5 * t))
    if fall:
        f = f * glide(1.0, 0.6, n)
    src = saw(f)
    x = bandpass(src, 550, 1200) + 0.5 * bandpass(src, 1900, 2700) + bandpass(rnd.normal(size=n), 800, 3000) * 0.08
    # The "b": a short closed start.
    env = envelope(n, 0.12, 0.35) * (0.6 + 0.4 * np.abs(np.sin(2 * np.pi * 7.5 * t)))
    return pad(x * env)


def headbutt(seed):
    rnd = np.random.default_rng(seed)
    n = seconds(0.35)
    click = rnd.normal(size=n) * np.exp(-np.linspace(0, 40, n))
    ring = tone([np.full(n, 870.0), np.full(n, 1430.0), np.full(n, 2210.0)], [1, 0.6, 0.3]) * np.exp(
        -np.linspace(0, 14, n))
    body = tone([np.full(n, 110.0)]) * np.exp(-np.linspace(0, 10, n))
    return pad(click * 0.8 + ring * 0.5 + body * 0.6)


# ---------------------------------------------------------------- toad
def croak(seed, length=0.55):
    rnd = np.random.default_rng(seed)
    n = seconds(length)
    t = np.arange(n) / RATE
    f = 95 * rnd.uniform(0.85, 1.15) * glide(1.1, 0.9, n)
    src = saw(f) * (0.5 + 0.5 * np.sign(np.sin(2 * np.pi * rnd.uniform(18, 28) * t)))
    x = bandpass(src, 100, 1200) + bandpass(rnd.normal(size=n), 200, 800) * 0.15
    return pad(x * envelope(n, 0.05, 0.3))


def toad_hurt(seed):
    n = seconds(0.18)
    return pad(bandpass(saw(glide(700, 1100, n)), 500, 3000) * envelope(n, 0.05, 0.6))


def gurgle(seed):
    rnd = np.random.default_rng(seed)
    out = np.zeros(seconds(0.8))
    for _ in range(14):
        n = seconds(rnd.uniform(0.02, 0.05))
        start = rnd.integers(0, len(out) - n)
        out[start:start + n] += tone([glide(rnd.uniform(300, 700), rnd.uniform(800, 1400), n)]) * envelope(n, 0.1, 0.6)
    return np.concatenate([croak(seed, 0.3), out])


def spit(seed):
    rnd = np.random.default_rng(seed)
    n = seconds(0.25)
    wet = lowpass(rnd.normal(size=n), 2500) * np.exp(-np.linspace(0, 9, n))
    pop = tone([glide(500, 150, n)]) * np.exp(-np.linspace(0, 14, n))
    return pad(wet + pop * 0.7)


# ---------------------------------------------------------------- drone
def rotor_buzz(seed):
    rnd = np.random.default_rng(seed)
    n = seconds(1.6)
    t = np.arange(n) / RATE
    f = 118 * (1 + 0.02 * np.sin(2 * np.pi * 0.7 * t))
    buzz = saw(f) * (0.7 + 0.3 * np.sin(2 * np.pi * 38 * t))
    whine = tone([np.full(n, 1650.0) * (1 + 0.01 * np.sin(2 * np.pi * 3 * t))]) * 0.12
    x = bandpass(buzz, 90, 2500) + whine + bandpass(rnd.normal(size=n), 400, 3000) * 0.1
    return x * envelope(n, 0.2, 0.2)


def beeps(seed):
    n = seconds(0.09)
    b = tone([np.full(n, 1850.0)]) * envelope(n, 0.02, 0.1)
    b2 = tone([np.full(n, 2350.0)]) * envelope(n, 0.02, 0.1)
    return np.concatenate([b, np.zeros(seconds(0.06)), b2, np.zeros(seconds(0.06)), b2, np.zeros(seconds(0.05))])


def shot(seed):
    rnd = np.random.default_rng(seed)
    n = seconds(0.3)
    crack = rnd.normal(size=n) * np.exp(-np.linspace(0, 30, n))
    thump = tone([glide(160, 60, n)]) * np.exp(-np.linspace(0, 12, n))
    ring = tone([np.full(n, 2600.0)]) * np.exp(-np.linspace(0, 20, n)) * 0.2
    return pad(np.tanh((crack + thump * 0.9 + ring) * 2.0))


def clank(seed, length=0.4):
    rnd = np.random.default_rng(seed)
    n = seconds(length)
    partials = [rnd.uniform(400, 700) * k for k in (1.0, 2.76, 5.40, 8.93)]
    x = tone([np.full(n, p) for p in partials], [1, 0.7, 0.4, 0.2]) * np.exp(-np.linspace(0, 10, n))
    x += rnd.normal(size=n) * np.exp(-np.linspace(0, 50, n)) * 0.8
    return pad(x)


def crackle(seed, length=0.6):
    rnd = np.random.default_rng(seed)
    out = np.zeros(seconds(length))
    for _ in range(int(length * 40)):
        p = rnd.integers(0, len(out) - 200)
        out[p:p + 200] += bandpass(rnd.normal(size=200), 2000, 8000) * rnd.uniform(0.3, 1.0)
    return out


def drone_death(seed):
    n = seconds(0.9)
    whine = tone([glide(1700, 200, n, 0.7)]) * envelope(n, 0.02, 0.3) * 0.4
    c = crackle(seed, 0.9)
    return np.concatenate([whine + c, clank(seed + 1, 0.5)])


# ---------------------------------------------------------------- survivor
def masked(x):
    """Speech through a gas mask: muffled, with a rubbery resonance."""
    return lowpass(x, 1400) + bandpass(x, 600, 900) * 0.6


def survivor_hurt(seed):
    rnd = np.random.default_rng(seed)
    n = seconds(0.3)
    f = glide(170, 120, n) * rnd.uniform(0.9, 1.1)
    x = bandpass(saw(f), 300, 1500) + bandpass(rnd.normal(size=n), 500, 2000) * 0.2
    return pad(masked(x * envelope(n, 0.05, 0.5)))


def survivor_death(seed):
    n = seconds(1.0)
    f = glide(160, 80, n, 0.6)
    x = bandpass(saw(f), 250, 1400) * envelope(n, 0.05, 0.6)
    return pad(masked(x))


# ---------------------------------------------------------------- hound
def growl(seed, length=1.0):
    rnd = np.random.default_rng(seed)
    n = seconds(length)
    t = np.arange(n) / RATE
    f = 70 * rnd.uniform(0.9, 1.15) * (1 + 0.05 * np.sin(2 * np.pi * 2 * t))
    src = saw(f) * (0.6 + 0.4 * np.abs(np.sin(2 * np.pi * rnd.uniform(25, 35) * t)))
    x = bandpass(src + rnd.normal(size=n) * 0.5, 80, 700)
    return pad(x * envelope(n, 0.15, 0.3))


def howl(seed):
    rnd = np.random.default_rng(seed)
    n = seconds(2.4)
    t = np.arange(n) / RATE
    k = rnd.uniform(0.9, 1.1)
    curve = np.interp(t, [0, 0.35, 1.6, 2.4], [380 * k, 640 * k, 590 * k, 420 * k])
    f = curve * (1 + 0.012 * np.sin(2 * np.pi * 5.5 * t))
    x = tone([f, f * 2, f * 3], [1, 0.35, 0.12]) + bandpass(rnd.normal(size=n), 500, 2500) * 0.05
    return pad(x * envelope(n, 0.15, 0.35))


def yelp(seed):
    n = seconds(0.22)
    f = np.interp(np.arange(n), [0, n * 0.4, n], [850, 1400, 900])
    return pad(bandpass(saw(f), 600, 3500) * envelope(n, 0.05, 0.5))


def whimper(seed):
    n = seconds(0.9)
    f = glide(1000, 450, n, 0.7) * (1 + 0.03 * np.sin(2 * np.pi * 9 * np.arange(n) / RATE))
    return pad(bandpass(saw(f), 400, 2800) * envelope(n, 0.05, 0.6) * 0.8)


# ---------------------------------------------------------------- crawler
def clicks(seed):
    rnd = np.random.default_rng(seed)
    out = np.zeros(seconds(1.0))
    p = 0
    while True:
        p += int(rnd.uniform(0.04, 0.16) * RATE)
        if p + 300 >= len(out):
            break
        out[p:p + 300] += bandpass(rnd.normal(size=300), 2500, 7000) * np.exp(-np.linspace(0, 12, 300))
    n = len(out)
    servo = tone([glide(rnd.uniform(500, 700), rnd.uniform(800, 1100), n)]) * envelope(n, 0.3, 0.3) * 0.08
    return out + servo


def drill(seed):
    rnd = np.random.default_rng(seed)
    n = seconds(0.6)
    t = np.arange(n) / RATE
    f = 880 * (1 + 0.03 * np.sin(2 * np.pi * 13 * t))
    x = tone([f, f * 2, f * 3.1], [1, 0.5, 0.25]) * 0.4 + bandpass(rnd.normal(size=n), 1500, 6000) * 0.5
    x *= 0.7 + 0.3 * np.sin(2 * np.pi * 45 * t)
    return pad(np.tanh(x * 1.6) * envelope(n, 0.05, 0.25))


def crawler_death(seed):
    rnd = np.random.default_rng(seed)
    n = seconds(0.8)
    whine = tone([glide(1100, 150, n, 0.6)]) * envelope(n, 0.02, 0.3) * 0.5
    clatter = np.concatenate([clank(seed + i, rnd.uniform(0.12, 0.25)) for i in range(4)])
    return np.concatenate([whine + crackle(seed, 0.8) * 0.6, clatter])


# ---------------------------------------------------------------- moth
def flutter(seed):
    rnd = np.random.default_rng(seed)
    n = seconds(0.45)
    t = np.arange(n) / RATE
    beats = np.clip(np.sin(2 * np.pi * rnd.uniform(16, 22) * t), 0, 1) ** 3
    return pad(lowpass(rnd.normal(size=n), 900) * beats * envelope(n, 0.2, 0.3))


SOUNDS = {
    "creature.boar.ambient": [("boar_grunt%d" % i, (lambda i=i: boar_ambient(100 + i))) for i in range(1, 4)],
    "creature.boar.hurt": [("boar_hurt%d" % i, (lambda i=i: squeal(110 + i, True, 0.35 + 0.05 * i))) for i in (1, 2)],
    "creature.boar.death": [("boar_death", lambda: boar_death(120))],
    "creature.boar.charge": [("boar_charge", lambda: boar_charge(130))],
    "creature.ram.ambient": [("ram_bleat%d" % i, (lambda i=i: bleat(140 + i, 170 + 15 * i))) for i in range(1, 4)],
    "creature.ram.hurt": [("ram_hurt", lambda: bleat(150, 240, 0.4))],
    "creature.ram.death": [("ram_death", lambda: bleat(160, 200, 1.0, fall=True))],
    "creature.ram.headbutt": [("ram_headbutt", lambda: headbutt(170))],
    "creature.toad.ambient": [("toad_croak%d" % i, (lambda i=i: croak(180 + i, 0.4 + 0.12 * i))) for i in range(1, 4)],
    "creature.toad.hurt": [("toad_hurt", lambda: toad_hurt(190))],
    "creature.toad.death": [("toad_death", lambda: gurgle(200))],
    "creature.toad.spit": [("toad_spit%d" % i, (lambda i=i: spit(210 + i))) for i in (1, 2)],
    "creature.drone.ambient": [("drone_buzz%d" % i, (lambda i=i: rotor_buzz(220 + i))) for i in (1, 2)],
    "creature.drone.alert": [("drone_alert", lambda: beeps(230))],
    "creature.drone.shot": [("drone_shot%d" % i, (lambda i=i: shot(240 + i))) for i in range(1, 4)],
    "creature.drone.hurt": [("drone_hurt%d" % i, (lambda i=i: clank(250 + i))) for i in (1, 2)],
    "creature.drone.death": [("drone_death", lambda: drone_death(260))],
    "creature.survivor.talk": [("survivor_talk%d" % i, (lambda i=i: masked(voice(270 + i, [120, 150, 185][i - 1]))))
                               for i in range(1, 4)],
    "creature.survivor.hurt": [("survivor_hurt%d" % i, (lambda i=i: survivor_hurt(280 + i))) for i in (1, 2)],
    "creature.survivor.death": [("survivor_death", lambda: survivor_death(290))],
    "creature.hound.ambient": [("hound_growl%d" % i, (lambda i=i: growl(300 + i, 0.7 + 0.2 * i))) for i in (1, 2, 3)],
    "creature.hound.howl": [("hound_howl%d" % i, (lambda i=i: howl(310 + i))) for i in (1, 2)],
    "creature.hound.hurt": [("hound_hurt%d" % i, (lambda i=i: yelp(320 + i))) for i in (1, 2)],
    "creature.hound.death": [("hound_death", lambda: whimper(330))],
    "creature.crawler.ambient": [("crawler_clicks%d" % i, (lambda i=i: clicks(340 + i))) for i in (1, 2)],
    "creature.crawler.drill": [("crawler_drill", lambda: drill(350))],
    "creature.crawler.hurt": [("crawler_hurt%d" % i, (lambda i=i: clank(360 + i, 0.3))) for i in (1, 2)],
    "creature.crawler.death": [("crawler_death", lambda: crawler_death(370))],
    "creature.moth.flutter": [("moth_flutter%d" % i, (lambda i=i: flutter(380 + i))) for i in (1, 2)],
}


def main():
    index_path = ASSETS / "sounds.json"
    index = json.loads(index_path.read_text()) if index_path.exists() else {}
    for event, files in SOUNDS.items():
        for name, make in files:
            write("creature/" + name, make())
        key = "subtitles.intersolarsystem." + event
        index[event] = {"subtitle": key, "sounds": ["intersolarsystem:creature/" + f for f, _ in files]}
    index_path.write_text(json.dumps(index, indent=2) + "\n")
    print("creature sounds written:", len(SOUNDS))


if __name__ == "__main__":
    main()
