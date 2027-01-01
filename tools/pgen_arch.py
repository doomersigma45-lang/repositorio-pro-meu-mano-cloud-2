"""Arquetipos dos parasitas: bipede, quadrupede, aranha, tentaculos (1.96.0)."""
import math
from pgen_core import M


def tent(m, name, parent, pose, segs=4, ln=6.0, th=2.0, kind="dark", bend=-0.12, phase=0.0, amp=0.35, speed=0.09, tip="flesh"):
    """Tentaculo: cadeia de segmentos que balancam."""
    prev = parent
    for i in range(segs):
        t = max(0.7, th * (0.82 ** i))
        k = tip if (i == segs - 1 and tip) else kind
        n = "%s_%d" % (name, i)
        pz = pose if i == 0 else (0, ln, 0, bend, 0, 0)
        m.part(n, prev, pz, [(-t / 2, 0, -t / 2, t, ln, t, k)])
        m.anim(n, "sway", "x", amp, speed, phase + i * 0.7)
        m.anim(n, "sway", "z", amp * 0.6, speed * 0.8, phase * 1.3 + i * 0.5)
        prev = n
    return prev


def lumps(m, part, r, n, x0, x1, y0, y1, z0, z1, kinds=("flesh", "flesh", "blood", "bone")):
    for _ in range(n):
        s = r.uniform(1.2, 2.8)
        m.box(part, r.uniform(x0, x1), r.uniform(y0, y1), r.uniform(z0, z1), s, s * r.uniform(0.8, 1.4), s, r.choice(kinds))


def biped(m, L=16, T=14, W=8, D=5, N=2, head=(8, 8, 8), AU=9, AL=9, at=2, bend=0.2, legsep=2.4, legt=2.6, claws=3, tents=0,
          ribs=0, nlumps=4, hole=None, armtent=0, eyes=2, jaw=True, sjaws=False, horns=0, nose=None, hunch=0.0, arm_rest=(0.0, 0.18),
          arms4=False, crown=False, headkind="bone", torsokind="skin", armkind="skin", legkind="dark", teeth=4, drag=False, wide=0.0, arms_fwd=False):
    r = m.r
    hipY = 24 - L * 0.95
    m.part("body", None, (0, hipY, 0, bend + hunch, 0, 0))
    if hole:
        hw, hh = hole
        sw = (W - hw) / 2
        m.box("body", -W / 2, -T, -D / 2, sw, T, D, torsokind)
        m.box("body", W / 2 - sw, -T, -D / 2, sw, T, D, torsokind)
        th = (T - hh) / 2
        m.box("body", -hw / 2, -T, -D / 2, hw, th * 0.7, D, torsokind)
        m.box("body", -hw / 2, -T + th * 0.7 + hh + th * 0.3, -D / 2, hw, th * 0.7 if th * 0.7 > 0 else 1, D, torsokind)
        m.box("body", -hw / 2, -T + th * 0.7, D / 2 - 2.2, hw, hh + th * 0.3, 1.6, "dark")
        m.box("body", -hw / 2 + 0.5, -T + th * 0.7 + 0.5, -D / 2 + 1.2, hw - 1, 1.8, D - 3.4, "flesh")
        m.box("body", -hw / 2 + 0.3, -T + th * 0.7 + hh - 1.5, -D / 2 + 1.0, hw - 0.6, 1.6, D - 3.0, "blood")
        for i in range(3):
            m.box("body", -hw / 2 + 0.8 + i * (hw - 2.2) / 2, -T + th * 0.7 + 1.0, -D / 2 + 0.4, 1.0, hh - 0.8, 1.0, "bone")
        lumps(m, "body", r, 3, -hw / 2, hw / 2 - 1.5, -T + th * 0.7 + 1, -T + th * 0.7 + hh - 2, -D / 2 + 0.2, -D / 2 + 2)
    else:
        m.box("body", -W / 2, -T, -D / 2, W, T, D, torsokind)
    for i in range(ribs):
        y = -T + 2 + i * (T - 4) / max(1, ribs)
        m.box("body", -W / 2 - 1.8, y, -D / 2 + 0.3, 1.8, 0.9, D - 0.6, "bone")
        m.box("body", W / 2, y, -D / 2 + 0.3, 1.8, 0.9, D - 0.6, "bone")
    for i in range(5):
        m.box("body", -0.6, -T + 0.5 + i * T / 5.3, D / 2, 1.2, 1.3, r.uniform(1.8, 3.6), "bone" if i % 2 else "flesh")
    lumps(m, "body", r, nlumps, -W / 2 - 1, W / 2 - 1, -T, -2, -D / 2 - 0.8, D / 2 - 0.5)
    m.box("body", -W / 2 + 0.6, 0, -D / 2 + 0.6, W - 1.2, 2.2, D - 1.2, "dark")  # pelve
    # cabeca
    hx, hy, hz = head
    m.part("head", "body", (0, -T, 0, -(bend + hunch) * 0.8, 0, 0), [(-1.3, -N, -1.3, 2.6, N, 2.6, "flesh")])
    m.anim("head", "look")
    m.anim("head", "sway", "z", 0.04, 0.07, 0.0)
    m.box("head", -hx / 2, -N - hy, -hz / 2, hx, hy, hz, headkind)
    ey = -N - hy * 0.62
    for s in range(eyes):
        ex = (-hx / 2 + 1.0) if eyes == 1 else (-hx / 2 + 1.0 + s * (hx - 3.2 + (0 if eyes == 2 else 0)))
        if eyes > 2:
            ex = -hx / 2 + 0.8 + s * (hx - 2.4) / (eyes - 1)
            ey2 = ey + (0.0 if s % 2 == 0 else 2.2)
        else:
            ey2 = ey
        m.box("head", ex, ey2, -hz / 2 - 0.35, 2.2, 2.2, 0.5, "dark")
        m.box("head", ex + 0.5, ey2 + 0.5, -hz / 2 - 0.6, 1.1, 1.1, 0.4, "eye")
    m.box("head", -0.8, ey + 2.6, -hz / 2 - 0.3, 1.6, 2.0, 0.5, "dark")  # nariz
    for i in range(horns):
        sx = -1 if i % 2 == 0 else 1
        m.box("head", sx * (hx / 2 - 0.6) - 0.5, -N - hy - 1.5 - i * 0.8, -0.5, 1.2, 3.5 + i, 1.2, "bone")
    m.box("head", hx / 2 - 2.0, -N - hy - 1.2, -2.5, 2.4, 2.2, 3.4, "flesh")
    for i in range(3):
        m.box("head", -hx / 2 + 0.5 + i * 2.2, -N - hy - 2.6, r.uniform(-2.5, 1.5), 0.9, 2.8 + r.random() * 2, 0.9, "flesh")
    if nose:
        m.box("head", -nose[0] / 2, -N - hy * 0.5, -hz / 2 - nose[2], nose[0], nose[1], nose[2], "flesh")
    if crown:
        for i in range(5):
            m.box("head", -hx / 2 + i * (hx - 1.2) / 4, -N - hy - 3.5, -hz / 2 + 1, 1.2, 3.5, 1.2, "bone")
    if jaw:
        m.part("jaw", "head", (0, -N, hz / 2 - 1, 0, 0, 0), [(-hx / 2 + 0.6, 0, -hz + 1.6, hx - 1.2, 2.4, hz - 1.6, headkind)])
        m.anim("jaw", "sway", "x", 0.08, 0.13, 0.0)
        m.anim("jaw", "aggro", "x", 0.7)
        for i in range(teeth):
            m.box("jaw", -hx / 2 + 1.0 + i * (hx - 2.6) / max(1, teeth - 1), -1.0, -hz + 1.2, 0.9, 1.6, 0.9, "tooth")
            m.box("head", -hx / 2 + 1.0 + i * (hx - 2.6) / max(1, teeth - 1), -N, -hz / 2, 0.9, 1.8, 0.9, "tooth")
        m.box("jaw", -hx / 2 + 1.0, 0.2, -hz + 2.4, hx - 2.0, 0.8, hz - 3.5, "blood")
    # bracos
    for s, nm in ((1, "armL"), (-1, "armR")):
        if armtent:
            tent(m, nm, "body", (s * (W / 2 + 1), -T + 2, 0, -1.0 if arms_fwd else 0.1, 0, -s * 0.2 if arms_fwd else -s * 0.35), segs=armtent, ln=AU * 0.6, th=at + 1.2, kind="dark", bend=-0.05,
                 phase=0.0 if s > 0 else 2.0, amp=0.3, tip="flesh")
            continue
        # 1.97.0: bracos para frente (zombie/esqueleto/etc) ou caidos com abertura para FORA (golems); antes apontavam para dentro
        m.part(nm, "body", (s * (W / 2 + at / 2 + wide), -T + 2, 0, -1.15 if arms_fwd else 0, 0, 0 if arms_fwd else -s * 0.08), [(-at / 2, 0, -at / 2, at, AU, at, armkind)])
        m.box(nm, -at / 2 - 0.6, -1.2, -at / 2 - 0.6, at + 1.2, 3.2, at + 1.2, "flesh")
        m.anim(nm, "swing", "x", 0.12 if arms_fwd else 0.9, 0.6662, 0.0 if s > 0 else math.pi)
        if not arms_fwd:
            m.anim(nm, "aggro", "x", -1.15)
        fa = nm + "2"
        m.part(fa, nm, (0, AU, 0, -0.25, 0, 0), [(-at / 2 + 0.2, 0, -at / 2 + 0.2, at - 0.4, AL, at - 0.4, armkind)])
        m.box(fa, -at / 2 - 0.5, AL * 0.4, -at / 2 - 0.5, at + 1, 2.4, at + 1, r.choice(["flesh", "bone", "blood"]))
        for c in range(claws):
            cx = -at / 2 + 0.2 + c * (at - 0.8) / max(1, claws - 1) if claws > 1 else -0.3
            m.box(fa, cx, AL, -0.4, 0.7, 2.6 + r.random() * 2.2, 0.7, "bone")
        m.anim(fa, "sway", "x", 0.06, 0.08, s)
        if arms4:
            a2 = nm + "b"
            m.part(a2, "body", (s * (W / 2 + at / 2), -T + 6.5, 0, -0.95 if arms_fwd else 0, 0, -s * (0.2 if arms_fwd else 0.5)), [(-at / 2 + 0.3, 0, -at / 2 + 0.3, at - 0.6, AU * 0.9, at - 0.6, armkind)])
            m.anim(a2, "swing", "x", 0.1 if arms_fwd else 0.6, 0.6662, math.pi if s > 0 else 0.0)
            m.part(a2 + "2", a2, (0, AU * 0.9, 0, -0.3, 0, 0), [(-at / 2 + 0.5, 0, -at / 2 + 0.5, at - 1, AL * 0.8, at - 1, "flesh")])
            for c in range(2):
                m.box(a2 + "2", -0.4 + c * 0.8, AL * 0.8, -0.4, 0.6, 2.4, 0.6, "bone")
    if sjaws:
        for s, nm in ((1, "sjL"), (-1, "sjR")):
            m.part(nm, "body", (s * (W / 2 + 1.0), -T + 1, 0, 0.0, 0, s * 0.5), [(0 if s > 0 else -5, -11, -3.6, 5, 11, 7.2, "skin")])
            for i in range(5):
                m.box(nm, (-0.9 if s > 0 else -4.1) + s * 0.0, -10 + i * 2.0, -3 + (i % 2) * 0.2, 1.4, 1.2, 1.2, "tooth")
            m.box(nm, 0.5 if s > 0 else -4.5, -10.5, -2.6, 4, 9.5, 5.2, "blood")
            m.anim(nm, "sway", "z", 0.09, 0.1, s)
            m.anim(nm, "aggro", "z", s * 0.4)
    # pernas
    Ls = L * 0.5
    for s, nm in ((1, "legL"), (-1, "legR")):
        m.part(nm, None, (s * legsep, 24 - L * 0.95, 0, -0.32 - hunch * 0.3, 0, s * 0.05), [(-legt / 2, 0, -legt / 2, legt, Ls, legt, legkind)])
        m.box(nm, -legt / 2 - 0.5, Ls * 0.7, -legt / 2 - 0.5, legt + 1, 2.2, legt + 1, r.choice(["flesh", "flesh", "blood"]))
        m.anim(nm, "swing", "x", 0.9, 0.6662, 0.0 if s < 0 else math.pi)
        sh = nm + "2"
        m.part(sh, nm, (0, Ls, 0, 0.62, 0, 0), [(-legt / 2 + 0.3, 0, -legt / 2 + 0.3, legt - 0.6, Ls + 1, legt - 0.6, legkind)])
        m.box(sh, -legt / 2 - 0.4, Ls - 0.6, -legt - 2.2, legt + 0.8, 1.4, legt + 3.6, "dark")
        for c in range(3):
            m.box(sh, -legt / 2 + c * (legt - 0.6) / 2, Ls - 0.6, -legt - 3.4, 0.7, 1.0, 1.2, "bone")
    for i in range(tents):
        sx = -1 if i % 2 == 0 else 1
        tent(m, "bt%d" % i, "body", (sx * W * 0.3, -T * (0.35 + 0.2 * (i // 2)), D / 2, 1.5 + 0.2 * (i // 2), 0, sx * 0.5 + r.uniform(-0.2, 0.2)),
             segs=4, ln=6.5, th=2.4, kind="dark", bend=-0.12, phase=i * 1.1, amp=0.3)
    return m


def quad(m, L=12, BL=16, BW=9, BH=9, legt=2.2, neck=7, head=(7, 6, 9), tail=0, tents=0, spikes=6, horns=0, snout=0, jawlen=None, legbend=0.6,
         heads=1, udder=False, eyes=2, armor=False, stance=0.0, kind="skin", spread=0.0, hump=0, headkind="bone"):
    r = m.r
    by = 24 - L * 0.92 - BH
    m.part("body", None, (0, by, 0, stance, 0, 0), [(-BW / 2, 0, -BL / 2, BW, BH, BL, kind)])
    m.box("body", -BW / 2 + 1, -1.5, -BL / 2 + 2, BW - 2, 2.5, BL - 4, "dark")
    for i in range(spikes):
        m.box("body", -0.6, -2.6 - r.random() * 2.2, -BL / 2 + 1.5 + i * (BL - 3) / max(1, spikes - 1), 1.2, 3 + r.random() * 2, 1.2, "bone" if i % 2 else "flesh")
    lumps(m, "body", r, 5, -BW / 2 - 1.2, BW / 2 - 1, -1, BH - 2, -BL / 2, BL / 2 - 2)
    for i in range(hump):
        m.box("body", -2.5 + i, -4 - i, -BL / 4 + i * 3, 5 - i * 2, 5, 6, "flesh")
    if udder:
        m.box("body", -2.2, BH, BL / 2 - 6, 4.4, 3.5, 4.4, "flesh")
        for i in range(3):
            m.box("body", -1.6 + i * 1.6, BH + 3.5, BL / 2 - 4.5, 0.8, 1.6, 0.8, "blood")
    for h in range(heads):
        hs = "" if h == 0 else str(h)
        off = 0 if heads == 1 else (h - (heads - 1) / 2) * 6.5
        nk = neck + (h % 2) * 3 + h * 1.5
        m.part("neck" + hs, "body", (off, 1.0, -BL / 2 + 1, 0.75 - 0.15 * (h % 2), off * 0.09, off * 0.06), [(-1.6, -nk, -1.6, 3.2, nk, 3.2, "skin"), (-1.0, -nk + 1, -2.3, 2.0, nk - 2, 1.0, "flesh")])
        m.anim("neck" + hs, "sway", "x", 0.08, 0.08, h * 1.5)
        hx, hy, hz = head if h == 0 else (head[0] * 0.8, head[1] * 0.8, head[2] * 0.85)
        ph = "head" + hs
        m.part(ph, "neck" + hs, (0, -nk, 0, -0.75 + 0.15 * (h % 2), 0, 0), [(-hx / 2, -hy, -hz + 2, hx, hy, hz, headkind)])
        m.anim(ph, "look")
        ey = -hy * 0.7
        for s in range(eyes):
            ex = -hx / 2 + 0.6 + s * (hx - 2.4)
            m.box(ph, ex, ey, -hz + 1.7, 1.6, 1.6, 0.5, "dark")
            m.box(ph, ex + 0.3, ey + 0.3, -hz + 1.5, 0.9, 0.9, 0.4, "eye")
        for i in range(horns):
            sx = -1 if i % 2 == 0 else 1
            m.box(ph, sx * (hx / 2 - 0.3) - (0.9 if sx < 0 else -0.0), -hy - 2.2 - i, -hz / 2, 1.0, 3.5 + i, 1.0, "bone")
        if snout:
            m.box(ph, -snout / 2, -hy * 0.55, -hz + 2 - 2.6, snout, hy * 0.5, 2.6, "flesh")
        jl = jawlen or hz
        m.part("jaw" + hs, ph, (0, -0.4, 0, 0, 0, 0), [(-hx / 2 + 0.5, 0, -jl + 2.4, hx - 1, 1.8, jl - 1.4, "bone"), (-hx / 2 + 1.0, -0.4, -jl + 2.8, hx - 2, 0.8, jl - 3, "blood")])
        m.anim("jaw" + hs, "sway", "x", 0.06, 0.12, h)
        m.anim("jaw" + hs, "aggro", "x", 0.6)
        for i in range(4):
            m.box("jaw" + hs, -hx / 2 + 0.9 + i * (hx - 2.6) / 3, -1.2, -jl + 2.4, 0.8, 1.6, 0.8, "tooth")
            m.box(ph, -hx / 2 + 0.9 + i * (hx - 2.6) / 3, -0.4, -hz + 1.9, 0.8, 1.4, 0.8, "tooth")
        for i in range(3):
            m.box(ph, -hx / 2 + 0.5 + i * 2.2, -hy - 2.4, -hz / 2 + r.uniform(-1, 1), 0.9, 2.6 + r.random() * 2.2, 0.9, "flesh")
    lg = L * 0.5
    for fi, (zz, nm) in enumerate(((-BL / 2 + 2, "f"), (BL / 2 - 2, "b"))):
        for s, sd in ((1, "L"), (-1, "R")):
            n = "leg" + nm + sd
            m.part(n, None, (s * (BW / 2 - 0.2 + spread), by + BH - 1, zz, 0, 0, s * 0.1), [(-legt / 2, 0, -legt / 2, legt, lg, legt, "dark")])
            m.box(n, -legt / 2 - 0.5, lg * 0.6, -legt / 2 - 0.5, legt + 1, 2, legt + 1, r.choice(["flesh", "blood"]))
            m.anim(n, "swing", "x", 0.85, 0.6662, (0.0 if fi == 0 else math.pi) + (0 if s > 0 else math.pi))
            n2 = n + "2"
            m.part(n2, n, (0, lg, 0, 0.0 + legbend * (1 if fi else -1) * 0.6, 0, 0), [(-legt / 2 + 0.3, 0, -legt / 2 + 0.3, legt - 0.6, lg + 1, legt - 0.6, "dark"), (-legt / 2 - 0.4, lg - 0.5, -legt - 1.2, legt + 0.8, 1.3, legt + 2.4, "dark")])
            for c in range(3):
                m.box(n2, -legt / 2 + c * (legt - 0.6) / 2, lg - 0.5, -legt - 2.2, 0.7, 1.0, 1.1, "bone")
    for i in range(tents):
        sx = -1 if i % 2 == 0 else 1
        tent(m, "qt%d" % i, "body", (sx * BW * 0.3, 1, BL / 2 - 1 - (i // 2) * 2, 1.5, 0, sx * 0.5), segs=4, ln=6, th=2.2, bend=-0.1, phase=i * 1.2, amp=0.3)
    if tail:
        tent(m, "tail", "body", (0, 2, BL / 2 - 0.5, 1.9, 0, 0), segs=tail, ln=5, th=2.6, kind="skin", bend=-0.1, tip="bone", amp=0.25)
    return m


def spider(m, legs=8, ll=(11, 13), bodyw=8, abd=(9, 8, 11), head=(8, 6, 7), legt=1.4, eyes=4, jawspread=2.4, spikes=5, tents=0):
    r = m.r
    H = 24 - ll[1] * 0.75
    m.part("body", None, (0, H - 6, 1, 0, 0, 0), [(-bodyw / 2, 0, -4, bodyw, 6, 9, "skin"), (-bodyw / 2 + 1.5, -1.5, -3, bodyw - 3, 2, 7, "dark")])
    lumps(m, "body", r, 3, -bodyw / 2, bodyw / 2 - 1, 0, 4, -4, 4)
    m.part("abd", "body", (0, 2, 5, -0.15, 0, 0), [(-abd[0] / 2, -abd[1] / 2, 0, abd[0], abd[1], abd[2], "skin"), (-abd[0] / 2 + 1.5, -abd[1] / 2 - 1.5, 1.5, abd[0] - 3, 2, abd[2] - 3, "flesh")])
    for i in range(spikes):
        m.box("abd", -0.6 + (i % 3 - 1) * 2.2, -abd[1] / 2 - 2.6, 1 + i * abd[2] / spikes, 1.2, 3 + r.random() * 2, 1.2, "bone")
    for i in range(3):
        m.box("abd", -abd[0] / 2 - 1.2 + (i % 2) * (abd[0] + 1.4), -abd[1] / 2 + 1 + i * 1.5, 2 + i * 2.5, 2.4, 2.8, 2.4, "blood")
    m.anim("abd", "sway", "x", 0.04, 0.09, 0.0)
    hx, hy, hz = head
    m.part("head", "body", (0, 1.5, -4, 0, 0, 0), [(-hx / 2, -1, -hz, hx, hy, hz, "bone")])
    m.anim("head", "look")
    for s in range(eyes):
        m.box("head", -hx / 2 + 0.8 + (s % 2) * (hx - 3.2), -0.6 + (s // 2) * 2.0, -hz - 0.3, 1.5, 1.5, 0.5, "dark")
        m.box("head", -hx / 2 + 1.1 + (s % 2) * (hx - 3.2), -0.3 + (s // 2) * 2.0, -hz - 0.5, 0.8, 0.8, 0.4, "eye")
    for s, nm in ((1, "mandL"), (-1, "mandR")):
        m.part(nm, "head", (s * jawspread, hy - 1, -hz + 0.5, 0, 0, 0), [(-0.7, 0, -0.7, 1.4, 5, 1.4, "bone"), (-0.5, 3.6, -2.2, 1.0, 1.4, 2.4, "tooth")])
        m.anim(nm, "sway", "z", 0.18, 0.16, s)
        m.anim(nm, "aggro", "z", -s * 0.35)
    m.box("head", -hx / 2 + 1, hy - 0.2, -hz + 0.6, hx - 2, 1.6, 3, "blood")
    for i in range(legs // 2):
        yaw = (0.85 - i * 0.55) if legs <= 8 else (0.95 - i * 0.4)
        for s, sd in ((1, "R"), (-1, "L")):
            nm = "leg%s%d" % (sd, i)
            z = -2.5 + i * 2.6
            m.part(nm, "body", (s * bodyw / 2 * 0.7, 3, z, 0, s * yaw, s * -0.85), [(-0.0 if s > 0 else -ll[0], -legt / 2, -legt / 2, ll[0], legt, legt, "dark")])
            m.box(nm, -1.2 if s > 0 else -2.2, -legt / 2 - 0.6, -legt / 2 - 0.6, 2.2, legt + 1.2, legt + 1.2, r.choice(["flesh", "blood", "flesh"]))
            m.anim(nm, "swing", "y", 0.45, 0.6662, (i % 2) * math.pi + (0 if s > 0 else math.pi))
            n2 = nm + "b"
            m.part(n2, nm, (s * ll[0], 0, 0, 0, 0, s * 1.95), [(-0.0 if s > 0 else -ll[1], -legt / 2 + 0.1, -legt / 2 + 0.1, ll[1], legt - 0.2, legt - 0.2, "dark")])
            m.box(n2, (ll[1] - 1.2) if s > 0 else -ll[1], -0.3, -0.3, 1.2, 0.6, 0.6, "bone")
    for i in range(tents):
        sx = -1 if i % 2 == 0 else 1
        tent(m, "st%d" % i, "abd", (sx * 2, 1, abd[2], 1.3, 0, sx * 0.5), segs=3, ln=5, th=2.0, phase=i)
    return m
