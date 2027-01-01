"""Modelos novos dos parasitas (1.96.0): cada criatura tem modelo proprio, bem mais deformado (feito por mim/IA).
Uso (da raiz do repo): python3 tools/gerar_parasitas_modelos.py [--preview]"""
import math, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from pgen_core import M, render
from pgen_arch import biped, quad, spider, tent, lumps

ALL = []


def reg(m):
    ALL.append(m)
    return m


def leg2(m, n, parent, pose, l1, l2, t, phase, kind="dark", rest2=0.6):
    m.part(n, parent, pose, [(-t / 2, 0, -t / 2, t, l1, t, kind)])
    m.anim(n, "swing", "x", 0.8, 0.6662, phase)
    m.part(n + "b", n, (0, l1, 0, rest2, 0, 0), [(-t / 2 + 0.2, 0, -t / 2 + 0.2, t - 0.4, l2, t - 0.4, kind), (-t / 2 - 0.3, l2 - 0.6, -t - 1.6, t + 0.6, 1.2, t + 2.4, kind)])
    for c in range(3):
        m.box(n + "b", -t / 2 + c * (t - 0.6) / 2, l2 - 0.6, -t - 2.6, 0.7, 1, 1.1, "bone")


def skull_head(m, n, parent, pose, hx, hy, hz, jaw=True, kind="bone", teeth=4, eyes=2, look=True, jawname=None):
    m.part(n, parent, pose, [(-hx / 2, -hy, -hz / 2, hx, hy, hz, kind)])
    if look:
        m.anim(n, "look")
    for s in range(eyes):
        # 1.97.0: com 3+ olhos o terceiro saia da cabeca (flutuava); agora distribui dentro da largura
        ex = -hx / 2 + 0.8 + s * (hx - 3.0) / max(1, eyes - 1) if eyes > 1 else -hx / 2 + 0.8 + (hx - 3.0) / 2
        ey_ = -hy * 0.7 + (1.6 if (eyes > 2 and s % 2) else 0.0)
        m.box(n, ex, ey_, -hz / 2 - 0.35, 2.2, 2.2, 0.5, "dark")
        m.box(n, ex + 0.5, ey_ + 0.5, -hz / 2 - 0.6, 1.1, 1.1, 0.4, "eye")
    if jaw:
        jn = jawname or n + "_jaw"
        m.part(jn, n, (0, 0, hz / 2 - 1, 0, 0, 0), [(-hx / 2 + 0.6, 0, -hz + 1.6, hx - 1.2, 2.2, hz - 1.6, kind), (-hx / 2 + 1, -0.3, -hz + 2.4, hx - 2, 0.8, hz - 3.5, "blood")])
        m.anim(jn, "sway", "x", 0.07, 0.12, 0.0)
        m.anim(jn, "aggro", "x", 0.7)
        for i in range(teeth):
            m.box(jn, -hx / 2 + 1 + i * (hx - 2.6) / max(1, teeth - 1), -1.0, -hz + 1.4, 0.9, 1.6, 0.9, "tooth")
            m.box(n, -hx / 2 + 1 + i * (hx - 2.6) / max(1, teeth - 1), 0, -hz / 2, 0.9, 1.7, 0.9, "tooth")


# ---------------------------------------------------------------- bipedes
z = reg(M("zombie", 11, (74, 112, 80), scale=1.0))
biped(z, L=18, T=16, W=7, D=4, N=3, head=(8, 11, 8), AU=16, AL=16, at=1.8, bend=0.3, hunch=0.2, ribs=3, tents=2, claws=4, teeth=5, nlumps=7, wide=0.5, legt=2.2, legsep=2.0, headkind="skin", arms_fwd=True)
z.box("head", -4.5, -3-9+4, -2, 9, 5, 3, "bone")

sk = reg(M("skeleton", 12, (196, 188, 166), scale=1.0))
biped(sk, L=19, T=15, W=6, D=3.5, N=3, head=(7, 8, 7), AU=15, AL=16, at=1.4, ribs=5, claws=5, torsokind="bone", armkind="bone", legkind="bone", headkind="bone", tents=3, horns=2, nlumps=5, hunch=0.12, legt=1.8, arms_fwd=True)

vi = reg(M("villager", 13, (148, 110, 84), scale=1.0))
biped(vi, L=14, T=17, W=8, D=5, N=4, head=(8, 11, 8), nose=(3, 7, 3), AU=12, AL=12, at=2, bend=0.35, hunch=0.22, tents=2, nlumps=9, eyes=3, claws=3, headkind="skin", arms_fwd=True)

tr = reg(M("wandering_trader", 14, (70, 88, 132), scale=1.15))
biped(tr, L=14, T=18, W=9, D=6, N=3, head=(8, 10, 8), AU=10, AL=10, at=2.4, bend=0.3, hunch=0.15, armtent=4, crown=True, nlumps=6, headkind="skin", jaw=True, legt=3, arms_fwd=True)
for i in range(3):
    tent(tr, "pack%d" % i, "body", ((i - 1) * 3, -12, 3.2, 1.2, 0, (i - 1) * 0.5), segs=4, ln=6, th=2.4, phase=i * 1.3)
tr.box("body", -4, -16, 3, 8, 11, 5, "dark")  # mochila
tr.box("body", -3, -14, 7.5, 6, 6, 2, "flesh")

ab = reg(M("abomination", 15, (132, 92, 78), scale=1.45))
biped(ab, L=16, T=17, W=12, D=7, N=1, head=(7, 7, 7), AU=17, AL=17, at=2.4, bend=0.2, hunch=0.1, sjaws=True, arms4=True, tents=4, ribs=2, eyes=4, nlumps=8, claws=4, legt=3.4, legsep=3.2, arms_fwd=True)

sz = reg(M("strongest_zombie", 16, (60, 100, 66), scale=1.5))
biped(sz, L=16, T=18, W=14, D=8, N=2, head=(8, 8, 8), AU=15, AL=15, at=4.2, bend=0.25, hunch=0.18, ribs=4, horns=4, nlumps=10, claws=5, legt=4, legsep=3.4, wide=1.2, tents=3, crown=True, teeth=6, arms_fwd=True)

wi = reg(M("witch", 17, (98, 62, 112), scale=1.2))
biped(wi, L=14, T=15, W=7, D=5, N=3, head=(8, 9, 8), nose=(2, 5, 4), AU=11, AL=12, at=1.8, hunch=0.4, tents=3, nlumps=6, claws=5, headkind="skin", arms_fwd=True)
wi.box("head", -7, -3 - 9 - 0.6, -7, 14, 1.2, 14, "dark")
wi.box("head", -4.5, -3 - 9 - 5, -4.5, 9, 4.4, 9, "dark")
wi.box("head", -2.5, -3 - 9 - 10, -2.5, 5, 5, 5, "dark")
wi.box("head", -1, -3 - 9 - 13, -1, 2, 3.4, 2, "flesh")

wd = reg(M("warden", 18, (22, 44, 48), flesh=(120, 30, 50), dark=(10, 16, 18), bone=(170, 190, 182), scale=1.0))
biped(wd, L=20, T=22, W=16, D=9, N=1, head=(14, 9, 10), AU=20, AL=19, at=5, bend=0.25, hunch=0.18, ribs=6, horns=4, nlumps=12, claws=3, legt=5, legsep=4, tents=4, eyes=2, teeth=6, wide=1.5)
wd.box("head", -11, -1 - 9 + 1, -0.5, 4, 6, 1.4, "skin"); wd.box("head", 7, -1 - 9 + 1, -0.5, 4, 6, 1.4, "skin")
wd.box("body", -5, -22, -5.4, 10, 7, 1.6, "flesh")

en = reg(M("enderman", 19, (22, 18, 28), flesh=(120, 24, 60), dark=(8, 6, 10), bone=(196, 176, 200), scale=1.0))
biped(en, L=30, T=20, W=6, D=4, N=3, head=(8, 7, 8), AU=23, AL=24, at=1.6, bend=0.18, hunch=0.22, tents=4, claws=5, nlumps=6, eyes=2, teeth=6, legt=2, legsep=1.8, horns=2)

# golems (nao organicos): modelo parecido ao original, com buraco no corpo e carne parasita dentro
ig = reg(M("iron_golem", 20, (176, 178, 180), metal=(150, 152, 156), scale=1.0))
biped(ig, L=15, T=14, W=18, D=11, N=1, head=(8, 10, 8), nose=(2, 4, 2), AU=20, AL=14, at=5.5, bend=0.1, hunch=0.05, hole=(10, 9), torsokind="metal", armkind="metal", legkind="metal",
      headkind="metal", claws=0, jaw=False, legt=5.4, legsep=4.6, eyes=2, nlumps=0, wide=1.0, ribs=0)
ig.box("armL", -3, 6, -3, 6, 4, 6, "flesh"); ig.box("head", 2, -12, -3, 3, 4, 3, "flesh")
tent(ig, "igt", "body", (3, -9, -3, 0.5, 0, 0.0), segs=3, ln=4, th=2.4, phase=0.0, amp=0.4, kind="flesh", tip="blood")
tent(ig, "igt2", "body", (-4, -5, -3, 0.3, 0, 0.0), segs=3, ln=3.5, th=2.0, phase=1.5, amp=0.4, kind="flesh", tip="bone")

ng = reg(M("netherite_golem", 21, (58, 46, 50), metal=(64, 54, 58), flesh=(140, 26, 38), dark=(18, 12, 14), scale=1.25))
biped(ng, L=16, T=16, W=20, D=12, N=1, head=(9, 10, 9), nose=(2, 4, 2), AU=22, AL=15, at=6.2, bend=0.1, hunch=0.05, hole=(11, 8), torsokind="metal", armkind="metal", legkind="metal",
      headkind="metal", claws=0, jaw=False, legt=6, legsep=5, eyes=2, nlumps=0, wide=1.2, ribs=0, crown=True, horns=2)
ng.box("body", W := 6, -3.5, -6.6, 3.5, 5, 1.0, "blood")
ng.box("armR", -3.2, 3, -3.4, 6.4, 5, 6.8, "flesh")
tent(ng, "ngt", "body", (-5, -4, -4, 0.4, 0, 0.0), segs=3, ln=4.5, th=2.6, phase=0.4, amp=0.4, kind="flesh", tip="bone")
tent(ng, "ngt2", "body", (5, -12, 5, 1.2, 0, 0.4), segs=4, ln=5, th=2.6, phase=1.4, amp=0.4, kind="dark", tip="flesh")

# ---------------------------------------------------------------- quadrupedes
co = reg(M("cow", 22, (98, 66, 50)))
quad(co, headkind="skin", L=15, BL=20, BW=11, BH=11, neck=7, head=(8, 8, 9), horns=4, udder=True, tents=2, spikes=5, hump=1, tail=3, snout=5)
pg = reg(M("pig", 23, (186, 120, 120)))
quad(pg, headkind="skin", L=9, BL=15, BW=9, BH=8, neck=4, head=(8, 7, 9), snout=6, spikes=4, tents=3, tail=2, legt=2.6, legbend=0.9)
sh = reg(M("sheep", 24, (204, 198, 188), bone=(226, 220, 204)))
quad(sh, headkind="flesh", L=13, BL=17, BW=10, BH=10, neck=7, head=(6, 7, 8), spikes=7, tents=3, tail=1, horns=2)
for i in range(7):
    sh.box("body", -6 + (i % 3) * 4.5, -1 + (i // 3) * 5, -7 + i * 2, 3.5, 3.5, 3.5, "flesh" if i % 2 else "bone")
wo = reg(M("wolf", 25, (110, 108, 112)))
quad(wo, headkind="dark", L=12, BL=16, BW=6, BH=7, neck=5, head=(6, 5, 8), jawlen=8, spikes=8, tents=2, tail=4, legbend=0.9, legt=1.8, stance=0.08)
ch = reg(M("chimera", 26, (84, 70, 76), scale=1.5))
quad(ch, headkind="skin", L=15, BL=22, BW=10, BH=10, neck=6, head=(7, 7, 9), heads=3, horns=2, tents=3, tail=4, spikes=9, hump=2, snout=3, legt=2.6)

# ---------------------------------------------------------------- aranha
sp = reg(M("spider", 27, (44, 34, 34), chitin=(26, 20, 22)))
spider(sp, ll=(12, 14), abd=(10, 9, 12), head=(8, 6, 7), tents=2, spikes=6)

# ---------------------------------------------------------------- creeper (petalas abertas)
cr = reg(M("creeper", 28, (66, 116, 60)))
cr.part("body", None, (0, 24 - 11, 0, 0.15, 0, 0), [(-3.5, -15, -2.5, 7, 15, 5, "skin"), (-3, -15, -2.5, 6, 5, 1, "flesh")])
lumps(cr, "body", cr.r, 7, -4.5, 2, -15, -2, -3, 2)
for i in range(4):
    cr.box("body", -0.6, -13 + i * 3.2, 2.5, 1.2, 1.3, 2.6 + (i % 2), "bone")
cr.part("head", "body", (0, -15, 0, -0.15, 0, 0), [(-3, -4, -3, 6, 4, 6, "flesh"), (-2, -4.5, -2, 4, 1, 4, "blood")])
cr.anim("head", "look")
for nm, px, pz, rx, rz in (("pF", 0, -3, 0.65, 0), ("pB", 0, 3, -0.65, 0), ("pL", 3, 0, 0, 0.65), ("pR", -3, 0, 0, -0.65)):
    bx = (-3, -9, -0.7, 6, 9, 1.4) if nm in ("pF", "pB") else (-0.7, -9, -3, 1.4, 9, 6)
    cr.part(nm, "head", (px, -1, pz, rx, 0, rz), [bx + ("skin",)])
    cr.anim(nm, "sway", "x" if nm in ("pF", "pB") else "z", 0.12, 0.12, px + pz)
    cr.anim(nm, "aggro", "x" if nm in ("pF", "pB") else "z", (0.5 if nm == "pF" else -0.5 if nm == "pB" else 0.5 if nm == "pL" else -0.5))
    for i in range(3):
        if nm in ("pF", "pB"):
            cr.box(nm, -2 + i * 2, -8.5 + i * 0.3, (0.7 if nm == "pF" else -1.9), 0.8, 2.0, 1.2, "tooth")
        else:
            cr.box(nm, (0.7 if nm == "pL" else -1.9), -8.5 + i * 0.3, -2 + i * 2, 1.2, 2.0, 0.8, "tooth")
for ex in (-2.3, 0.3):
    cr.box("body", ex, -13.2, -2.9, 2.0, 2.0, 0.5, "dark"); cr.box("body", ex + 0.4, -12.8, -3.2, 1.2, 1.2, 0.4, "eye")
for s, sd in ((1, "L"), (-1, "R")):
    for i, zz in enumerate((-2.5, 2.5)):
        leg2(cr, "leg%s%d" % (sd, i), None, (s * 2.6, 24 - 11, zz, 0, 0, s * 0.2), 6, 7, 1.8, (0 if i else math.pi) + (0 if s > 0 else math.pi), "dark", 0.7)
for i in range(4):
    sx = -1 if i % 2 == 0 else 1
    tent(cr, "ct%d" % i, "body", (sx * 3.5, -10 + (i // 2) * 4, 0, 0.1, 0, sx * 0.6), segs=4, ln=5, th=1.8, phase=i * 0.9, tip="flesh")

# ---------------------------------------------------------------- galinha
ck = reg(M("chicken", 29, (222, 214, 198), bone=(230, 222, 204)))
ck.part("body", None, (0, 24 - 13, 0, 0.5, 0, 0), [(-3.5, -4, -5, 7, 8, 10, "skin")])
lumps(ck, "body", ck.r, 5, -4.5, 2, -4, 3, -5, 3)
for i in range(4):
    ck.box("body", -0.6, -5.5 - (i % 2), -4 + i * 2.6, 1.2, 2.5 + i % 2, 1.2, "bone")
ck.part("neck", "body", (0, -3, -4, -0.9, 0, 0), [(-1.2, -9, -1.2, 2.4, 9, 2.4, "flesh")])
ck.anim("neck", "sway", "x", 0.12, 0.1, 0.0)
skull_head(ck, "head", "neck", (0, -9, 0, 0.9, 0, 0), 5, 5, 6, jaw=True, teeth=4)
ck.box("head", -1.5, -2.5, -6.0, 3, 1.5, 3.5, "bone")
for s, nm in ((1, "armL"), (-1, "armR")):
    ck.part(nm, "body", (s * 3.8, -2, 1, 0, 0, s * 0.3), [(-0.8, 0, -0.8, 1.6, 8, 1.6, "bone"), (-1.6, 0, -1.2, 3.2, 3, 2.4, "flesh")])
    ck.anim(nm, "sway", "z", 0.45, 0.35, s); ck.anim(nm, "aggro", "z", s * 0.6)
    ck.part(nm + "2", nm, (0, 8, 0, -0.2, 0, s * 0.3), [(-0.6, 0, -0.6, 1.2, 7, 1.2, "bone"), (-0.4, 7, -0.4, 0.8, 3, 0.8, "tooth")])
for s, sd in ((1, "L"), (-1, "R")):
    leg2(ck, "leg" + sd, None, (s * 2.2, 24 - 12, 1.5, 0, 0, 0), 6, 7, 1.4, 0 if s > 0 else math.pi, "bone", 0.7)
tent(ck, "tail", "body", (0, -1, 5, 1.7, 0, 0), segs=3, ln=4, th=2.6, kind="flesh", tip="bone")

# ---------------------------------------------------------------- vermes
wm = reg(M("worm", 30, (62, 30, 52), chitin=(40, 20, 36), scale=1.0))
prev = None
for i in range(6):
    w = 6 - i * 0.6
    n = "seg%d" % i
    if i == 0:
        wm.part(n, None, (0, 24 - 4, -8, 0, 0, 0), [(-w / 2, -3.5, -2, w, 4, 5, "chitin")])
        for s in (1, -1):
            wm.part("mand%d" % s, n, (s * 1.9, -1.5, -2, 0, -s * 0.2, 0), [(-0.4, -0.4, -3.6, 0.8, 0.8, 3.6, "bone"), (-0.3, -0.3, -5.6, 0.6, 1.2, 2, "tooth")])
            wm.anim("mand%d" % s, "sway", "y", s * 0.07, 0.2, 0.0)
        wm.box(n, -1.6, -3.0, -2.35, 1, 1, 0.4, "eye"); wm.box(n, 0.6, -3.0, -2.35, 1, 1, 0.4, "eye")
    else:
        wm.part(n, prev, (0, 0.2, 4.6, 0, 0, 0), [(-w / 2, -3.6 + i * 0.2, -0.5, w, 4 - i * 0.2, 5, "chitin")])
        wm.anim(n, "sway", "y", 0.3, 0.2, i * 0.8)
        wm.anim(n, "swing", "y", 0.0, 0.6662, 0.0)
    wm.box(n, -0.5, -4.6 + i * 0.2, 0.5, 1, 1.4, 2.4, "bone" if i % 2 else "flesh")
    for s in (1, -1):
        wm.box(n, s * (w / 2) - (0 if s > 0 else 1.6), 0, 0.5, 1.6, 1.2 + i * 0.05, 1.0, "dark")
    prev = n
tent(wm, "wt", prev, (0, -1.5, 5, 1.2, 0, 0), segs=3, ln=4, th=1.6, kind="flesh", tip="bone")

sf = reg(M("silverfish", 31, (94, 96, 110), chitin=(56, 58, 70), scale=1.8))
prev = None
for i in range(7):
    w = 7 - i * 0.7
    n = "seg%d" % i
    if i == 0:
        sf.part(n, None, (0, 24 - 5, -9, 0, 0, 0), [(-w / 2, -4.5, -2, w, 5, 5, "chitin"), (-w / 2 + 1, -6, -1, w - 2, 1.6, 4, "metal")])
        for s in (1, -1):
            sf.part("pin%d" % s, n, (s * 2.6, -2, -2, 0, -s * 0.22, 0), [(-0.6, -0.6, -6, 1.2, 1.2, 6, "bone"), (-0.4, -0.4, -9, 0.8, 1.6, 3.4, "tooth")])
            sf.anim("pin%d" % s, "sway", "y", s * 0.08, 0.2, 0.0)
            sf.anim("pin%d" % s, "aggro", "y", s * 0.12)
        sf.box(n, -2.2, -3.6, -2.4, 1.3, 1.3, 0.4, "eye"); sf.box(n, 0.9, -3.6, -2.4, 1.3, 1.3, 0.4, "eye")
    else:
        sf.part(n, prev, (0, 0.2, 4.8, 0, 0, 0), [(-w / 2, -4.8 + i * 0.25, -0.5, w, 5 - i * 0.25, 5, "chitin"), (-w / 2 + 0.8, -5.9 + i * 0.25, 0, w - 1.6, 1.3, 4, "metal")])
        sf.anim(n, "sway", "y", 0.28, 0.2, i * 0.7)
    for s in (1, -1):
        sf.box(n, s * (w / 2) - (0 if s > 0 else 2.2), -1, 0.5, 2.2, 1.0, 1.0, "bone")
    sf.box(n, -0.6, -7.6 + i * 0.3, 1, 1.2, 2.6, 1.2, "bone" if i % 2 else "flesh")
    prev = n
for s in (1, -1):
    tent(sf, "sft%d" % s, prev, (s * 1, -2, 5, 1.3, 0, s * 0.3), segs=3, ln=5, th=1.6, kind="chimera" if False else "dark", tip="bone", phase=s)

# ---------------------------------------------------------------- lulas
sq = reg(M("squid", 32, (46, 66, 120), flesh=(140, 30, 60), scale=1.0))
sq.part("body", None, (0, 6, 0, 0, 0, 0), [(-5, 0, -5, 10, 8, 10, "skin"), (-4, -5, -4, 8, 5, 8, "skin"), (-2.5, -9, -2.5, 5, 4, 5, "skin"), (-3, -9.5, -3, 6, 1, 6, "flesh")])
lumps(sq, "body", sq.r, 6, -6, 4, -6, 6, -6, 4)
for s in (1, -1):
    sq.box("body", s * 4.2 - 1.5, 2, -5.4, 3, 3, 0.6, "dark"); sq.box("body", s * 4.2 - 0.8, 2.6, -5.7, 1.6, 1.6, 0.4, "eye")
sq.box("body", -2, 7.5, -3, 4, 3, 6, "blood")
for i in range(4):
    sq.box("body", -2 + i * 1.3, 8.5, -3 + (i % 2) * 5, 0.8, 1.8, 0.8, "tooth")
for i in range(8):
    a = i * math.pi / 4
    tent(sq, "sqt%d" % i, "body", (math.cos(a) * 3.8, 8, math.sin(a) * 3.8, math.sin(a) * 0.35, 0, -math.cos(a) * 0.35), segs=5, ln=4.6, th=2.2, kind="skin", bend=0.18, phase=i * 0.8, amp=0.28)
for s in (1, -1):
    tent(sq, "sqa%d" % s, "body", (s * 1.3, 8, -1.5, -0.3, 0, s * 0.2), segs=4, ln=7, th=1.4, kind="flesh", tip="bone", phase=s * 2, amp=0.5)
sq.anim("body", "sway", "y", 0.12, 0.05, 0.0)

gs = reg(M("glow_squid", 33, (24, 112, 120), flesh=(150, 40, 90), scale=1.0))
gs.part("body", None, (0, 7, 0, 0.2, 0, 0), [(-6, 0, -6, 12, 7, 12, "skin"), (-5, -4, -5, 10, 4, 10, "skin"), (-4, -7, -3, 8, 3, 7, "skin")])
lumps(gs, "body", gs.r, 5, -6, 5, -4, 6, -6, 5)
gs.part("mouth", "body", (0, 6, -6, 0, 0, 0), [(-4.5, 0, -1, 9, 1.6, 6, "flesh"), (-4, 1.6, -1, 8, 0.8, 5, "blood")])
gs.anim("mouth", "sway", "x", 0.1, 0.12, 0.0); gs.anim("mouth", "aggro", "x", -0.4)
for i in range(6):
    gs.box("mouth", -3.6 + i * 1.5, -1.3, -1.2, 0.9, 1.8, 0.9, "tooth")
for s in (1, -1):
    gs.box("body", s * 5.2 - 1.5, 2, -6.4, 3, 3, 0.6, "dark"); gs.box("body", s * 5.2 - 0.8, 2.6, -6.7, 1.6, 1.6, 0.4, "eye")
last = tent(gs, "lure", "body", (0, -6, -2, -1.0, 0, 0), segs=3, ln=4.5, th=1.0, kind="dark", tip="eye", phase=0.0, amp=0.35)
for i in range(5):
    a = (i - 2) * 0.7
    tent(gs, "gst%d" % i, "body", (math.sin(a) * 4.5, 7, 1 + math.cos(a) * 2.5, 0.2, 0, -math.sin(a) * 0.4), segs=4, ln=5.4, th=3.0, kind="skin", bend=0.22, phase=i * 1.1, amp=0.3)

# ---------------------------------------------------------------- wither
wt = reg(M("wither", 34, (32, 30, 38), flesh=(120, 26, 40), bone=(150, 148, 158), scale=1.0))
wt.part("spine", None, (0, 24 - 10, 0, 0.2, 0, 0), [(-1.6, -18, -1.6, 3.2, 18, 3.2, "bone"), (-2.5, 0, -2, 5, 3, 4, "dark")])
for i in range(4):
    for s in (1, -1):
        yy = -16 + i * 3.6
        wt.box("spine", 0.8 if s > 0 else -9.2, yy, -0.7, 8.4 - i * 0.8, 1.1, 1.4, "bone")
        wt.box("spine", (8.0 - i * 0.8) if s > 0 else -9.2 - 0.0, yy + 0.2, -0.7, 1.2, 4.6, 1.4, "bone") if False else None
        wt.box("spine", (0.8 + 7.4 - i * 0.8) if s > 0 else (-9.2), yy, -0.7, 1.2, 4.2, 1.4, "bone")
lumps(wt, "spine", wt.r, 6, -5, 3, -16, -2, -2.5, 2)
tent(wt, "wtail", "spine", (0, 3, 0.5, 0.3, 0, 0), segs=4, ln=5, th=2.6, kind="bone", tip="flesh", amp=0.25)
skull_head(wt, "head0", "spine", (0, -18, 0, -0.2, 0, 0), 10, 8, 9, teeth=5, jawname="jaw0")
wt.box("head0", -1.2, -8 - 1.6, -0.8, 2.4, 1.6, 2.4, "flesh")
for i in range(4):
    wt.box("head0", -4.5 + i * 3, -8 - 3.2, 0, 1.0, 3.2 + i % 2, 1.0, "flesh")
for s, nm in ((1, "head1"), (-1, "head2")):
    wt.part(nm + "n", "spine", (s * 2, -15, 0, 0, 0, s * 1.1), [(-0.8, -8, -0.8, 1.6, 8, 1.6, "flesh")])
    wt.anim(nm + "n", "sway", "z", 0.06, 0.09, s)
    skull_head(wt, nm, nm + "n", (0, -8, 0, 0, 0, -s * 1.1), 7, 6, 6, teeth=3, jawname=nm + "_jaw")
    wt.box(nm, -2.8, -6.4, -1, 1, 3.4, 1, "flesh")

# ---------------------------------------------------------------- hibridos distintos
am = reg(M("amalgam", 35, (120, 80, 84), flesh=(150, 24, 40), scale=1.1))
am.part("body", None, (0, 24 - 15, 0, 0.08, 0, 0.05),
        [(-9, -8, -10, 18, 14, 20, "skin"), (-7, -11, -6, 14, 4, 12, "flesh"), (-11, -5, -6, 3, 9, 9, "blood"), (8, -7, -3, 3.5, 8, 10, "flesh"),
         (-6, 6, -9, 12, 3, 16, "flesh"), (-10, 2, 2, 4, 6, 6, "skin"), (6, -10, 3, 5, 4, 6, "bone"), (-8, -10, -2, 4, 3, 5, "flesh")])
lumps(am, "body", am.r, 16, -10, 8, -10, 5, -10, 9, kinds=("flesh", "blood", "bone", "skin"))
for i in range(9):
    am.box("body", -5 + (i % 3) * 4.2, -12 - am.r.random() * 2.5, -8 + i * 2.2, 1.3, 4 + am.r.random() * 4, 1.3, "bone" if i % 2 else "flesh")
for i in range(6):  # olhos espalhados pelo corpo
    ex, ey, ez = am.r.uniform(-8, 6), am.r.uniform(-6, 3), -10.4
    am.box("body", ex, ey, ez, 2, 2, 0.5, "dark"); am.box("body", ex + 0.4, ey + 0.4, ez - 0.3, 1.2, 1.2, 0.4, "eye")
am.box("body", 9, -2, -2, 0.8, 7, 8, "blood")  # boca na lateral
for i in range(5):
    am.box("body", 9.3, -1.5 + i * 1.3, -1.5 + (i % 2) * 5, 1.4, 1.0, 1.0, "tooth")
skull_head(am, "headA", "body", (-4, -8, -8, 0.35, 0, 0), 9, 8, 10, teeth=6, jawname="jawA", kind="bone", eyes=3)
am.box("headA", -5.2, -9, -1, 1.4, 5, 1.4, "bone"); am.box("headA", 3.8, -9, -1, 1.4, 5, 1.4, "bone"); am.box("headA", -6.6, -12, -1, 1.4, 4, 1.4, "bone")
skull_head(am, "headB", "body", (6, -9, -7, 0.1, 0.25, 0.35), 5, 5, 7, teeth=3, jawname="jawB", kind="skin", eyes=1)
am.box("headB", -2.4, -3, -4.8, 4.8, 2.8, 2.6, "flesh")
am.part("neckC", "body", (0, -10, 4, -0.5, 0, 0), [(-1, -10, -1, 2, 10, 2, "flesh")])
am.anim("neckC", "sway", "x", 0.15, 0.1, 0.0)
skull_head(am, "headC", "neckC", (0, -10, 0, 0.5, 0, 0), 5, 5, 5, teeth=3, jawname="jawC", kind="bone", eyes=2)
for i in range(4):
    for s in (1, -1):
        leg2(am, "leg%s%d" % ("L" if s > 0 else "R", i), None, (s * 7.5, 24 - 12, -7 + i * 4.6, 0, 0, s * 0.35), 7 + (i % 2) * 3, 8, 2.2 + (i % 2) * 1.4, (i % 2) * math.pi + (0 if s > 0 else math.pi), "dark", 0.6)
for s, nm in ((1, "armL"), (-1, "armR")):
    tent(am, nm, "body", (s * 9, -6, -4, 0.2, 0, s * 0.7), segs=4, ln=5.5, th=3, kind="skin", tip="bone", phase=s * 2, amp=0.4)
    tent(am, nm + "x", "body", (s * 9, -1, 2, 0.5, 0, s * 0.9), segs=3, ln=4.5, th=2.4, kind="flesh", tip="tooth", phase=s * 3, amp=0.5)
for i in range(4):
    tent(am, "amt%d" % i, "body", ((i - 1.5) * 3.4, -6, 10, 1.3, 0, (i - 1.5) * 0.3), segs=4, ln=6, th=2.6, phase=i * 1.3)
tent(am, "sting", "body", (0, 0, 10, 1.7, 0, 0), segs=4, ln=5, th=2.8, kind="skin", tip="bone", amp=0.2)

bu = reg(M("burster", 36, (108, 90, 70), flesh=(156, 42, 50), scale=0.8))
core = [(-5, -13, -5, 10, 2, 10, "skin"), (-7, -11, -7, 14, 2, 14, "skin"), (-9, -9, -9, 18, 16, 18, "skin"), (-7, 7, -7, 14, 2, 14, "flesh"), (-5, 9, -5, 10, 2, 10, "flesh")]
bu.part("body", None, (0, 24 - 15, 0, 0, 0, 0), core)
for i in range(7):  # bolhas de carne estourando
    bx, by_, bz = bu.r.uniform(-11, 8), bu.r.uniform(-9, 5), bu.r.uniform(-11, 8)
    sz = bu.r.uniform(2.5, 5)
    bu.box("body", bx, by_, -9.6 if i % 3 == 0 else bz if abs(bz) > 6 else 9.2, sz, sz, 1.8, "flesh" if i % 2 else "blood")
for i in range(3):
    bu.box("body", -9.6, -6 + i * 4, -6 + i * 5, 1.6, 3.4, 3.4, "flesh"); bu.box("body", 8.0, -7 + i * 4.5, -5 + i * 4, 1.6, 3.4, 3.4, "blood")
for i in range(4):  # rachaduras brilhantes
    bu.box("body", -7 + i * 4.6, -9, -9.4, 0.8, 15 - (i % 2) * 5, 0.6, "blood")
bu.box("body", -6, -6, -9.6, 12, 10, 1.6, "blood")
bu.box("body", -3, -3, -8.2, 6, 5, 1.0, "eye")  # nucleo que brilha
for i in range(7):
    bu.box("body", -5.4 + i * 1.7, -6.6, -10.8, 0.9, 3.0, 0.9, "tooth"); bu.box("body", -5.4 + i * 1.7, 2.6, -10.8, 0.9, 2.6, 0.9, "tooth")
for i in range(5):
    bx = -7 + i * 3.6
    bu.box("body", bx, -13.0 + (i % 2), -2 + (i - 2) * 1.2, 1.3, 3.6, 1.3, "bone")
for i in range(7):
    ex, ey = bu.r.uniform(-8, 5), bu.r.uniform(-8, -6.8)
    sz = bu.r.choice([1.6, 2.2, 2.8])
    bu.box("body", ex, ey - 4.5, -9.2, sz, sz, 0.5, "dark"); bu.box("body", ex + 0.3, ey - 4.2, -9.5, sz * 0.55, sz * 0.55, 0.4, "eye")
bu.anim("body", "sway", "y", 0.05, 0.09, 0.0)
for i in range(3):
    for s in (1, -1):
        leg2(bu, "leg%s%d" % ("L" if s > 0 else "R", i), None, (s * 6.5, 24 - 9, -7 + i * 7, 0, 0, s * 0.2), 6, 6, 1.8, (i % 2) * math.pi + (0 if s > 0 else math.pi), "dark", 0.9)
for s, nm in ((1, "armL"), (-1, "armR")):
    tent(bu, nm, "body", (s * 9.5, -2, -3, 0.2, 0, s * 0.5), segs=4, ln=5, th=2.6, kind="skin", tip="bone", phase=s * 2, amp=0.35)
for i in range(5):
    sx = -1 if i % 2 == 0 else 1
    tent(bu, "but%d" % i, "body", (sx * (2 + i), 8, 2 + (i // 2) * 3, 0.5, 0, sx * 0.4), segs=3, ln=4.4, th=2.4, phase=i * 1.1)

if __name__ == "__main__":
    for m in ALL:
        size = m.export()
    print("modelos:", len(ALL))
    open(os.path.join(os.path.dirname(__file__), "..", "forge-1.20.1/src/main/resources/assets/netheritesupremo/parasite_models/_index.json"), "w").write(
        "[" + ",".join('"%s"' % m.name for m in ALL) + "]")
    if "--preview" in sys.argv:
        out = os.environ.get("PREVIEW_DIR", "/tmp")
        render(ALL[:13], out + "/parasitas_a.png", cols=5, cell=320)
        render(ALL[13:], out + "/parasitas_b.png", cols=5, cell=320)
