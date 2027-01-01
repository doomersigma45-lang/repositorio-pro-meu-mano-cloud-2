"""Modelos dos OVNIs e criaturas alienigenas (1.97.0, feitos por mim/IA): 4 naves, alien de Eagle River, alien de Voronezh,
robo acompanhante e Mothman. Usa o mesmo formato JSON do gerador de parasitas.
Uso (da raiz do repo): python3 tools/gerar_ufo_modelos.py [--preview]"""
import math, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from pgen_core import M, render, JSN
from pgen_arch import tent, lumps

ALL = []
SIZES = [(256, 256), (512, 256), (512, 512), (512, 1024)]


def reg(m):
    ALL.append(m)
    return m


def add_cage(m, bar="dark", ring="metal"):
    """Gaiola pendurada sob a nave (so aparece durante a abducao): 3x3 blocos, piso em y=80 (3,5 blocos abaixo da origem)."""
    m.part("cage", None, (0, 0, 0, 0, 0, 0))
    h = 24.0
    for sx in (-1, 1):
        for sz in (-1, 1):
            m.box("cage", sx * 23 - 1.5, h, sz * 23 - 1.5, 3, 56, 3, ring)
    for y in (h, 50.0, 76.0):
        m.box("cage", -24, y, -24.6, 48, 2, 2, ring); m.box("cage", -24, y, 22.6, 48, 2, 2, ring)
        m.box("cage", -24.6, y, -24, 2, 2, 48, ring); m.box("cage", 22.6, y, -24, 2, 2, 48, ring)
    for k in range(-2, 3):
        o = k * 8.0
        m.box("cage", o - 0.8, h + 2, -24, 1.6, 52, 1.6, bar); m.box("cage", o - 0.8, h + 2, 22.4, 1.6, 52, 1.6, bar)
        m.box("cage", -24, h + 2, o - 0.8, 1.6, 52, 1.6, bar); m.box("cage", 22.4, h + 2, o - 0.8, 1.6, 52, 1.6, bar)
    m.box("cage", -24, 80, -24, 48, 2, 48, ring)
    m.box("cage", -6, 26, -6, 12, 2, 12, "eye")  # luz do raio no teto da gaiola


def octo(m, parent, name, boxes, kind_map=None):
    """Caixas quadradas + copia girada 45 graus = cortes octogonais (parece redondo)."""
    m.part(name, parent, (0, 0, 0, 0, math.pi / 4, 0))
    for (y, h, w, kind) in boxes:
        m.box(name, -w / 2, y, -w / 2, w, h, w, kind)


# ------------------------------------------------------------------ nave 0: disco classico
ud = reg(M("ufo_disc", 101, (150, 158, 168), dark=(46, 50, 58), metal=(128, 136, 148), bone=(92, 100, 112), scale=1.0, shadow=1.6))
ud.col["glass"] = (120, 190, 220); ud.col["eye"] = (120, 230, 255); ud.glowcol = (120, 225, 255); ud.lined = {"metal", "bone"}
ud.part("hull", None, (0, 0, 0, 0, 0, 0)); ud.anim("hull", "spin", "y", 0.035)
layers = [(22, 2, 30, "bone"), (18, 4, 52, "metal"), (14, 4, 76, "bone"), (10, 4, 92, "metal"), (6, 4, 72, "bone"), (2, 4, 50, "metal")]
for (y, h, w, k) in layers:
    ud.box("hull", -w / 2, y, -w / 2, w, h, w, k)
octo(ud, "hull", "hull2", layers)
ud.box("hull", -13, -8, -13, 26, 10, 26, "glass"); ud.box("hull", -7, -11, -7, 14, 3, 14, "metal")
octo(ud, "hull", "hull3", [(-8, 10, 26, "glass")])
for i in range(12):
    a = i * math.pi / 6 + 0.26
    ud.box("hull", math.cos(a) * 45 - 2, 11, math.sin(a) * 45 - 2, 4, 2.4, 4, "eye")
for i in range(4):
    a = i * math.pi / 2 + 0.78
    ud.box("hull", math.cos(a) * 14 - 2, 22.4, math.sin(a) * 14 - 2, 4, 2, 4, "eye")
add_cage(ud)

# ------------------------------------------------------------------ nave 1: oval (ovo achatado)
uo = reg(M("ufo_oval", 102, (176, 182, 188), dark=(52, 58, 66), metal=(150, 158, 164), bone=(110, 120, 128), scale=1.0, shadow=1.6))
uo.col["glass"] = (110, 200, 150); uo.col["eye"] = (130, 255, 160); uo.glowcol = (130, 255, 160); uo.lined = {"metal", "bone"}
uo.part("hull", None, (0, 0, 0, 0, 0, 0)); uo.anim("hull", "spin", "y", 0.012)
RX, RZ, HH = 50.0, 32.0, 44.0
n = 11
for k in range(n):
    yt = 24 - HH + k * HH / n
    yc = yt + HH / n / 2
    t = (yc - (24 - HH / 2)) / (HH / 2)
    f = max(0.34, math.sqrt(max(0.0, 1 - t * t)))
    kind = "glass" if k < 3 else ("bone" if k % 3 == 0 else "metal")
    uo.box("hull", -RX * f, yt, -RZ * f, 2 * RX * f, HH / n + 0.2, 2 * RZ * f, kind)
for s_ in (-1, 1):
    for i in range(4):
        uo.box("hull", s_ * (RX * 0.86) - (0 if s_ < 0 else 1.2), 24 - HH * 0.55, -9 + i * 6.5, 1.4, 4, 3.4, "eye")
for i in range(5):
    uo.box("hull", -13 + i * 6.5, 24 - HH * 0.55, -RZ * 0.9, 3.4, 4, 1.4, "eye"); uo.box("hull", -13 + i * 6.5, 24 - HH * 0.55, RZ * 0.9 - 0.4, 3.4, 4, 1.4, "eye")
uo.box("hull", -8, 22, -8, 16, 2.4, 16, "dark")
add_cage(uo)

# ------------------------------------------------------------------ nave 2: organica (casca viva com tentaculos)
ug = reg(M("ufo_organic", 103, (104, 74, 98), flesh=(152, 52, 84), dark=(40, 22, 40), bone=(196, 184, 160), scale=1.0, shadow=1.6))
ug.col["eye"] = (176, 255, 80); ug.glowcol = (176, 255, 80)
ug.part("hull", None, (0, 0, 0, 0, 0, 0)); ug.anim("hull", "sway", "z", 0.025, 0.07, 0.0); ug.anim("hull", "sway", "x", 0.02, 0.05, 1.0)
RX, RZ, HH = 42.0, 36.0, 40.0
n = 10
for k in range(n):
    yt = 24 - HH + k * HH / n
    yc = yt + HH / n / 2
    t = (yc - (24 - HH / 2)) / (HH / 2)
    f = max(0.36, math.sqrt(max(0.0, 1 - t * t)))
    ox, oz = ug.r.uniform(-3.5, 3.5), ug.r.uniform(-3.5, 3.5)
    kind = "flesh" if k % 4 == 1 else "skin"
    ug.box("hull", -RX * f + ox, yt, -RZ * f + oz, 2 * RX * f, HH / n + 0.2, 2 * RZ * f, kind)
lumps(ug, "hull", ug.r, 16, -44, 36, -14, 20, -38, 30, kinds=("flesh", "skin", "bone", "flesh"))
for i in range(9):  # poros brilhantes
    a = ug.r.uniform(0, 6.28)
    rr = ug.r.uniform(0.55, 0.9)
    ug.box("hull", math.cos(a) * RX * rr - 1.5, ug.r.uniform(-8, 16), math.sin(a) * RZ * rr - 1.5, 3, 3, 3, "eye")
for i in range(6):
    a = i * math.pi / 3 + 0.4
    tent(ug, "ot%d" % i, "hull", (math.cos(a) * 34, 22, math.sin(a) * 28, 0.0, 0, 0.0), segs=4, ln=9, th=4.6, kind="flesh", phase=i * 1.2, amp=0.22, speed=0.08, tip="bone")
for i in range(3):
    ug.box("hull", -9 + i * 9, -17 - i % 2 * 2, -4, 5, 7, 5, "bone")
add_cage(ug, bar="bone", ring="flesh")

# ------------------------------------------------------------------ nave 3: esfera vermelha brilhante (Voronezh)
us = reg(M("ufo_sphere", 104, (150, 20, 22), dark=(58, 10, 12), metal=(84, 24, 26), bone=(120, 30, 32), scale=1.0, shadow=1.3))
us.col["eye"] = (255, 52, 40); us.glowcol = (255, 60, 44)
us.part("hull", None, (0, 0, 0, 0, 0, 0)); us.anim("hull", "spin", "y", 0.05)
R, C, nl = 27.0, -2.0, 11
lay = []
for k in range(nl):
    yt = C - R + k * 2 * R / nl
    yc = yt + R / nl
    f = max(0.22, math.sqrt(max(0.0, 1 - ((yc - C) / R) ** 2)))
    lay.append((yt, 2 * R / nl + 0.2, 2 * R * f * 0.94, "eye"))
for (y, h, w, k) in lay:
    us.box("hull", -w / 2, y, -w / 2, w, h, w, k)
us.part("hull2", "hull", (0, 0, 0, 0, math.pi / 4, 0))
for (y, h, w, k) in lay:
    us.box("hull2", -w / 2, y, -w / 2, w, h, w, k)
us.box("hull", -30, C - 2, -30, 60, 3, 60, "dark"); us.part("ring2", "hull", (0, 0, 0, 0, math.pi / 4, 0)); us.box("ring2", -30, C - 2, -30, 60, 3, 60, "dark")
for i in range(8):
    a = i * math.pi / 4
    us.box("hull", math.cos(a) * 29 - 2, C - 3, math.sin(a) * 29 - 2, 4, 5, 4, "metal")
us.box("hull", -10, 20, -10, 20, 4, 20, "metal")
add_cage(us, bar="metal", ring="dark")

# ------------------------------------------------------------------ Eagle River: pequenos seres de traje (sem glow)
er = reg(M("eagle_river_alien", 105, (206, 168, 140), dark=(40, 40, 46), metal=(150, 156, 166), bone=(206, 196, 172), scale=0.62, shadow=0.35))
er.col.update({"face": (206, 168, 140), "suit": (164, 170, 182), "suit2": (132, 138, 150), "glove": (60, 60, 68), "eyedark": (14, 14, 18), "belt": (96, 72, 40), "emb": (210, 170, 60)})
er.lined = {"suit", "suit2"}
er.glowcol = (0, 0, 0)
er.part("legL", None, (2, 12, 0, 0, 0, 0), [(-2, 0, -2, 4, 12, 4, "suit2"), (-2.4, 8.6, -3, 4.8, 3.4, 5.4, "glove")]); er.anim("legL", "swing", "x", 1.0, 0.6662, math.pi)
er.part("legR", None, (-2, 12, 0, 0, 0, 0), [(-2, 0, -2, 4, 12, 4, "suit2"), (-2.4, 8.6, -3, 4.8, 3.4, 5.4, "glove")]); er.anim("legR", "swing", "x", 1.0, 0.6662, 0.0)
er.part("body", None, (0, 12, 0, 0, 0, 0), [(-4, -12, -2, 8, 12, 4, "suit"), (-4.2, -4.6, -2.2, 8.4, 1.6, 4.4, "belt"), (-1.4, -4.4, -2.5, 2.8, 1.2, 0.6, "emb"), (-2.4, -10, -2.4, 4.8, 3.6, 0.6, "suit2")])
er.part("head", None, (0, 0, 0, 0, 0, 0), [(-4, -8, -4, 8, 8, 8, "suit"), (-3.4, -6.8, -4.5, 6.8, 5.6, 0.6, "face"), (-3.0, -5.7, -5.2, 2.1, 2.6, 0.9, "eyedark"), (0.9, -5.7, -5.2, 2.1, 2.6, 0.9, "eyedark"),
                                   (-1.4, -3.0, -5.0, 2.8, 0.7, 0.5, "flesh"), (-4.4, -3.2, -3, 0.6, 3, 5, "suit2"), (3.8, -3.2, -3, 0.6, 3, 5, "suit2"), (-1, -9.4, -1, 2, 1.6, 2, "suit2")]); er.anim("head", "look")
for s, nm in ((1, "armL"), (-1, "armR")):
    er.part(nm, None, (s * 6, 2, 0, 0, 0, -s * 0.06), [(-2, 0, -2, 4, 12, 4, "suit"), (-2.3, 9.6, -2.3, 4.6, 3.4, 4.6, "glove")]); er.anim(nm, "swing", "x", 0.9, 0.6662, 0.0 if s > 0 else math.pi)

# ------------------------------------------------------------------ Voronezh: gigante de 3 olhos, macacao prateado e botas bronze
va = reg(M("voronezh_alien", 106, (122, 132, 120), dark=(34, 36, 40), metal=(150, 154, 162), bone=(206, 196, 172), scale=1.0, shadow=1.0))
va.col.update({"hskin": (122, 132, 120), "suit": (178, 182, 190), "suit2": (146, 150, 160), "bronze": (150, 100, 48), "bronze2": (112, 74, 34), "glove": (54, 54, 60), "disc": (120, 124, 132), "eyedark": (14, 10, 12), "ewhite": (244, 244, 240)})
va.col["eye"] = (255, 46, 30); va.glowcol = (255, 60, 40); va.lined = {"suit", "suit2", "bronze", "bronze2", "disc"}
for s, nm in ((1, "legL"), (-1, "legR")):
    va.part(nm, None, (s * 5.2, 2, 0, 0, 0, 0), [(-3.5, 0, -3.5, 7, 9, 7, "suit2"), (-4.2, 8, -4.6, 8.4, 14, 9.2, "bronze"), (-4.6, 19.5, -7.4, 9.2, 2.6, 4.2, "bronze2"), (-4.4, 8, -4.8, 8.8, 1.8, 9.6, "bronze2")])
    va.anim(nm, "swing", "x", 0.55, 0.42, math.pi if s > 0 else 0.0)
va.part("body", None, (0, 2, 0, 0.06, 0, 0), [(-11, -24, -7, 22, 24, 14, "suit"), (-14, -24, -6.5, 28, 7, 13, "suit"), (-9, -15, -8.6, 18, 12, 2.4, "suit2"), (-11.4, -6, -7.4, 22.8, 2.4, 14.8, "bronze2"),
                                             (-4.5, -18, -9.6, 9, 9, 1.4, "disc"), (-2.6, -16.1, -10.4, 5.2, 5.2, 0.9, "eye"), (-12, -3.6, -7, 24, 3.6, 14, "suit2")])
va.anim("body", "sway", "z", 0.025, 0.05, 0.0)
va.part("head", "body", (0, -22, 0, 0.05, 0, 0), [(-8.5, -10, -7, 17, 10, 14, "hskin"), (-9, -11, -7.4, 18, 1.6, 14.8, "suit2"), (-7.6, -6.8, -7.6, 5.2, 4.2, 0.9, "eyedark"), (2.4, -6.8, -7.6, 5.2, 4.2, 0.9, "eyedark"),
                                                   (-6.9, -6.3, -8.4, 3.8, 3.2, 0.8, "ewhite"), (3.1, -6.3, -8.4, 3.8, 3.2, 0.8, "ewhite"), (-3, -2.2, -7.6, 6, 1.2, 0.7, "eyedark")]); va.anim("head", "look")
va.part("eye3", "head", (0, -7.4, -7.6, 0, 0, 0), [(-2.3, -2.3, -2.0, 4.6, 4.6, 3.6, "eye"), (-2.7, -0.55, -1.4, 5.4, 1.1, 2.6, "dark"), (-0.55, -2.7, -1.4, 1.1, 5.4, 2.6, "dark")]); va.anim("eye3", "spin", "z", 0.22)
for s, nm in ((1, "armL"), (-1, "armR")):
    va.part(nm, "body", (s * 14.6, -21, 0, 0, 0, -s * 0.06), [(-3.6, 0, -3.6, 7.2, 19, 7.2, "suit"), (-4.2, -1.2, -4.2, 8.4, 4, 8.4, "suit2")]); va.anim(nm, "swing", "x", 0.45, 0.42, 0.0 if s > 0 else math.pi)
    va.anim(nm, "aggro", "x", -0.7)
    va.part(nm + "2", nm, (0, 19, 0, -0.2, 0, 0), [(-3.2, 0, -3.2, 6.4, 17, 6.4, "suit"), (-4.2, 15, -4.2, 8.4, 6.4, 8.4, "glove"), (-3.6, 20, -1.4, 1.6, 3.4, 2.8, "dark"), (-0.8, 20.4, -1.4, 1.6, 3.6, 2.8, "dark"), (2, 20, -1.4, 1.6, 3.4, 2.8, "dark")])

# ------------------------------------------------------------------ robo acompanhante (caixa com bracos e pernas articulados)
rb = reg(M("voronezh_robot", 107, (120, 124, 132), dark=(36, 38, 44), metal=(134, 138, 148), bone=(176, 172, 160), scale=0.8, shadow=0.5))
rb.col.update({"panel": (92, 98, 108), "screen": (22, 32, 30)})
rb.col["eye"] = (255, 70, 40); rb.glowcol = (255, 80, 40); rb.lined = {"metal", "panel"}
for s, nm in ((1, "legL"), (-1, "legR")):
    rb.part(nm, None, (s * 3.2, 14, 0, 0, 0, 0), [(-1.6, 0, -1.6, 3.2, 5, 3.2, "dark"), (-2.4, 8.4, -3.6, 4.8, 1.6, 6, "panel")]); rb.anim(nm, "swing", "x", 0.9, 0.7, math.pi if s > 0 else 0.0)
    rb.part(nm + "2", nm, (0, 5, 0, 0.2, 0, 0), [(-1.4, 0, -1.4, 2.8, 5, 2.8, "metal")])
rb.part("body", None, (0, 14, 0, 0, 0, 0), [(-6.5, -13, -5.5, 13, 13, 11, "metal"), (-6.9, -13.4, -5.9, 13.8, 2, 11.8, "panel"), (-5.5, -14.6, -1, 11, 1.6, 6, "dark"), (-1, -19, 2, 1.2, 5, 1.2, "dark"), (-1.6, -20, 1.6, 2.4, 1.6, 2.4, "eye"),
                                            (-5, -10.4, -6.0, 10, 5, 0.7, "screen"), (-4.2, -4.6, -6.0, 2, 2, 0.8, "eye"), (-1, -4.6, -6.0, 2, 2, 0.8, "eye"), (2.2, -4.6, -6.0, 2, 2, 0.8, "eye"), (-4.2, -1.8, -6.0, 8.4, 1.0, 0.8, "dark"),
                                            (-5.2, -9.4, -6.3, 2.6, 2.6, 0.5, "eye"), (2.6, -9.4, -6.3, 2.6, 2.6, 0.5, "eye"), (-2.6, -8.4, -6.3, 5.2, 0.8, 0.4, "dark")])
for s, nm in ((1, "armL"), (-1, "armR")):
    rb.part(nm, "body", (s * 8.2, -10.5, 0, 0, 0, -s * 0.1), [(-1.6, 0, -1.6, 3.2, 5.4, 3.2, "dark"), (-2.2, -1.4, -2.2, 4.4, 3, 4.4, "panel")]); rb.anim(nm, "swing", "x", 0.8, 0.7, 0.0 if s > 0 else math.pi); rb.anim(nm, "aggro", "x", -0.9)
    rb.part(nm + "2", nm, (0, 5.4, 0, -0.3, 0, 0), [(-1.4, 0, -1.4, 2.8, 5, 2.8, "metal"), (-2, 4, -2, 4, 3.2, 4, "dark"), (-1.4, 6.8, -0.4, 1, 2, 1, "bone"), (0.4, 6.8, -0.4, 1, 2, 1, "bone")])

# ------------------------------------------------------------------ Mothman: humanoide alado, pelagem escura, olhos vermelhos brilhantes
mo = reg(M("mothman", 108, (40, 36, 42), dark=(22, 20, 26), metal=(84, 80, 88), bone=(120, 112, 108), scale=1.0, shadow=0.6))
mo.col.update({"fur": (44, 40, 46), "fur2": (26, 24, 30), "chest": (92, 88, 96), "wing": (30, 28, 34), "wing2": (54, 50, 58)})
mo.col["eye"] = (255, 30, 24); mo.glowcol = (255, 40, 30); mo.var.update({"fur": 10, "fur2": 8, "chest": 12, "wing": 8, "wing2": 9})
for s, nm in ((1, "legL"), (-1, "legR")):
    mo.part(nm, None, (s * 2.4, 11.5, 0, -0.18, 0, 0), [(-1.9, 0, -1.9, 3.8, 7, 3.8, "fur")]); mo.anim(nm, "swing", "x", 0.9, 0.6662, math.pi if s > 0 else 0.0)
    mo.part(nm + "2", nm, (0, 7, 0, 0.5, 0, 0), [(-1.5, 0, -1.5, 3, 6, 3, "fur2"), (-1.8, 5.4, -4, 3.6, 1.6, 5.6, "fur2")])
mo.part("body", None, (0, 11.5, 0, 0.16, 0, 0), [(-4.2, -13, -2.6, 8.4, 13, 5.2, "fur"), (-3.2, -12.6, -3.0, 6.4, 8, 1.2, "chest"), (-4.8, -14.4, -3.2, 9.6, 3.4, 6.4, "fur2"), (-3.6, -2.4, -2.9, 7.2, 3, 5.8, "fur2"), (-2.6, -14.8, -3.4, 5.2, 2.4, 2, "chest")])
mo.anim("body", "sway", "x", 0.02, 0.09, 0.0)
mo.part("head", "body", (0, -13.2, -0.4, -0.16, 0, 0), [(-3, -5.6, -3, 6, 5.6, 5.6, "fur2"), (-2.4, -7.4, -2.2, 1.6, 2.4, 1.6, "fur2"), (0.8, -7.4, -2.2, 1.6, 2.4, 1.6, "fur2"), (-2.6, -2.6, -3.4, 5.2, 2.2, 1.0, "fur"),
                                              (-3.7, -5.0, -4.0, 3.3, 3.8, 1.3, "eye"), (0.4, -5.0, -4.0, 3.3, 3.8, 1.3, "eye")]); mo.anim("head", "look")
for s, nm in ((1, "armL"), (-1, "armR")):
    mo.part(nm, "body", (s * 5.2, -12, 0, 0.1, 0, -s * 0.12), [(-1.5, 0, -1.5, 3, 7, 3, "fur")]); mo.anim(nm, "swing", "x", 0.7, 0.6662, 0.0 if s > 0 else math.pi)
    mo.part(nm + "2", nm, (0, 7, 0, -0.35, 0, 0), [(-1.3, 0, -1.3, 2.6, 7, 2.6, "fur2"), (-1.5, 6, -1.5, 3, 2.4, 3, "fur"), (-1.2, 8.2, -0.8, 0.7, 2, 0.7, "bone"), (0.5, 8.2, -0.8, 0.7, 2, 0.7, "bone")])
    # asas grandes: membrana em faixas que descem ate as pontas (como no desenho)
    mo.part(nm + "w", "body", (s * 3.2, -12, 2.6, 0.22, -s * 0.2, s * 0.5), [])
    mo.anim(nm + "w", "sway", "z", 0.32, 0.34, 0.0 if s > 0 else math.pi)
    segs = [(0, -22, 7, 34), (7, -26, 7, 40), (14, -28, 7, 44), (21, -24, 6, 44), (27, -16, 6, 38), (33, -6, 5, 30), (38, 2, 4, 22), (42, 10, 3, 12)]
    for i, (x0, y0, w, h) in enumerate(segs):
        xx = x0 if s > 0 else -x0 - w
        mo.box(nm + "w", xx, y0, 0, w, h, 1.2, "wing" if i % 2 == 0 else "wing2")
        mo.box(nm + "w", xx, y0 - 0.4, 0.1, w, 1.4, 1.6, "fur2")
    mo.box(nm + "w", (0 if s > 0 else -4), -24, -0.6, 4, 7, 2.6, "fur")

if __name__ == "__main__":
    for m in ALL:
        m.export(phases=1, sizes=SIZES)
    open(os.path.join(JSN, "_index_ufo.json"), "w").write("[" + ",".join('"%s"' % m.name for m in ALL) + "]")
    print("modelos ufo:", len(ALL))
    if "--preview" in sys.argv:
        out = os.environ.get("PREVIEW_DIR", "/tmp")
        render(ALL[:4], out + "/ufo_naves.png", cols=2, cell=420, yaw=25, pitch=8)
        render(ALL[4:], out + "/ufo_criaturas.png", cols=4, cell=360, yaw=25, pitch=12)
