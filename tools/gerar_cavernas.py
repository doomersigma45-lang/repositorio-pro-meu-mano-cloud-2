"""Modelos e texturas das cavernas: Cave Dweller / Sem Rosto, Limaozinho e Golem de Diamante (IA)."""
import sys, os
sys.path.insert(0, "tools")
from modelgen import build, JAVA

# ---------------------------------------------------------------- terror
H = [("head", None, (0, 0, 0, 0, 0, 0), [(-4, -9, -4, 8, 9, 8, "head")]),
     ("hat", None, (0, 0, 0, 0, 0, 0), []),
     ("body", None, (0, 0, 0, 0, 0, 0), [(-3, 0, -2, 6, 12, 3, "body")]),
     ("right_arm", None, (-4, 2, 0, 0, 0, 0), [(-1, -2, -1, 2, 22, 2, "arm")]),
     ("left_arm", None, (4, 2, 0, 0, 0, 0), [(-1, -2, -1, 2, 22, 2, "arm")]),
     ("right_leg", None, (-1.5, 12, 0, 0, 0, 0), [(-1.2, 0, -1.2, 2.4, 12, 2.4, "leg")]),
     ("left_leg", None, (1.5, 12, 0, 0, 0, 0), [(-1.2, 0, -1.2, 2.4, 12, 2.4, "leg")])]

PAL_D = {"head": ((196, 192, 182), 10), "body": ((176, 172, 162), 10), "arm": ((170, 166, 156), 10), "leg": ((160, 156, 148), 10)}
def sp_d(put, rnd, x0, y0, w, h, kind, name):
    if kind == "head" and name == "front":
        for ex in (1, w - 3):
            for j in range(3, 6):
                for i in range(2):
                    put(x0 + ex + i, y0 + j, (6, 4, 4))
            put(x0 + ex, y0 + 4, (200, 20, 20))
        for i in range(1, w - 1):
            put(x0 + i, y0 + h - 3, (10, 6, 6))
            put(x0 + i, y0 + h - 2, (10, 6, 6))
        for i in range(2, w - 2, 2):
            put(x0 + i, y0 + h - 4, (235, 230, 215))
    if kind == "body" and name in ("front", "back"):
        for j in range(1, h, 2):
            for i in range(1, w - 1):
                put(x0 + i, y0 + j, (110, 106, 98))

PAL_F = {"head": ((238, 238, 236), 6), "body": ((20, 20, 24), 4), "arm": ((18, 18, 22), 4), "leg": ((18, 18, 22), 4)}
def sp_f(put, rnd, x0, y0, w, h, kind, name):
    if kind == "body" and name == "front":
        for j in range(0, h):
            for i in range(1, w - 1):
                put(x0 + i, y0 + j, (232, 232, 230))
        for j in range(0, h - 2):
            for i in (w // 2 - 1, w // 2):
                put(x0 + i, y0 + j, (160, 20, 24))
    if kind == "head" and name == "front":
        for j in range(h - 2, h):
            for i in range(2, w - 2):
                put(x0 + i, y0 + j, (210, 210, 208))

build(H, PAL_D, "cave_dweller.png", "CaveHorrorModel.java", "tools/CaveHorrorModel.java.tpl", 3, 64, sp_d)
build(H, PAL_F, "faceless.png", "_unused.java", "tools/CaveHorrorModel.java.tpl", 3, 64, sp_f)
os.remove(JAVA + "_unused.java")

# ---------------------------------------------------------------- limaozinho
L = [("body", None, (0, 21, 0, 0, 0, 0), [(-4.5, -9, -4, 9, 9, 8, "lemon"), (-1.5, -6, -5.5, 3, 3, 1.5, "tip"), (-1.5, -6, 4, 3, 3, 1.5, "tip")]),
     ("leaf", "body", (0, -9, 0, 0, 0, 0), [(-0.5, -3, -0.5, 1, 3, 1, "stem"), (0.5, -3, -1.5, 4, 1, 3, "leaf")]),
     ("legR", None, (-1.5, 21, 0, 0, 0, 0), [(-1, 0, -1, 2, 3, 2, "leg")]),
     ("legL", None, (1.5, 21, 0, 0, 0, 0), [(-1, 0, -1, 2, 3, 2, "leg")]),
     ("armR", None, (-4.5, 17, 0, 0, 0, 0.3), [(-1, 0, -0.5, 1, 3, 1, "leg")]),
     ("armL", None, (4.5, 17, 0, 0, 0, -0.3), [(0, 0, -0.5, 1, 3, 1, "leg")])]
PAL_L = {"lemon": ((248, 222, 50), 10), "tip": ((222, 190, 30), 8), "stem": ((110, 80, 40), 6), "leaf": ((70, 170, 50), 10), "leg": ((214, 180, 40), 8)}
def sp_l(put, rnd, x0, y0, w, h, kind, name):
    if kind == "lemon" and name == "front":
        for ex in (1, w - 3):
            for j in range(2, 5):
                for i in range(2):
                    put(x0 + ex + i, y0 + j, (30, 24, 8))
            put(x0 + ex, y0 + 2, (255, 255, 255))
        for i in range(3, w - 3):
            put(x0 + i, y0 + h - 3, (150, 70, 30))
        put(x0 + 2, y0 + h - 4, (150, 70, 30)); put(x0 + w - 3, y0 + h - 4, (150, 70, 30))
    if kind == "lemon" and name in ("top", "left", "right", "back"):
        for _ in range(w * h // 8):
            put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), (214, 188, 30))
build(L, PAL_L, "lemon_creature.png", "LemonCreatureModel.java", "tools/LemonCreatureModel.java.tpl", 4, 64, sp_l)

# ---------------------------------------------------------------- golem de diamante
G = [("head", None, (0, 0, 0, 0, 0, 0), [(-4, -10, -4, 8, 10, 8, "dia"), (-1, -4, -6, 2, 4, 2, "dia2")]),
     ("torso", None, (0, 15, 0, 0, 0, 0), [(-9, -15, -5, 18, 15, 10, "dia"), (-5, -11, -6, 10, 8, 1, "block")]),
     ("armR", None, (-12, 3, 0, 0, 0, 0), [(-3, -2, -3, 6, 22, 6, "dia2")]),
     ("armL", None, (12, 3, 0, 0, 0, 0), [(-3, -2, -3, 6, 22, 6, "dia2")]),
     ("legR", None, (-4, 15, 0, 0, 0, 0), [(-3, 0, -3, 6, 9, 6, "dia2")]),
     ("legL", None, (4, 15, 0, 0, 0, 0), [(-3, 0, -3, 6, 9, 6, "dia2")])]
PAL_G = {"dia": ((92, 226, 214), 14), "dia2": ((70, 196, 190), 14), "block": ((60, 235, 235), 8)}
def sp_g(put, rnd, x0, y0, w, h, kind, name):
    if kind in ("dia", "dia2"):
        for _ in range(w * h // 10):
            put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), (190, 255, 250))
    if kind == "dia" and name == "front" and w == 8:
        for ex in (1, w - 3):
            for j in range(3, 5):
                for i in range(2):
                    put(x0 + ex + i, y0 + j, (255, 50, 50))
    if kind == "block":
        for i in range(w):
            put(x0 + i, y0, (20, 140, 150)); put(x0 + i, y0 + h - 1, (20, 140, 150))
        for j in range(h):
            put(x0, y0 + j, (20, 140, 150)); put(x0 + w - 1, y0 + j, (20, 140, 150))
build(G, PAL_G, "diamond_golem.png", "DiamondGolemModel.java", "tools/DiamondGolemModel.java.tpl", 8, 128, sp_g)
