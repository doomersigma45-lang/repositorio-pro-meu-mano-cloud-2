"""Modelos e texturas 3D (IA): Lime Monster / Lemon Monster, peixes-limao, Omnidens e Submarino."""
import sys, os
sys.path.insert(0, "tools")
from modelgen import build, JAVA

Z = (0, 0, 0, 0, 0, 0)

# ---------------------------------------------------------------- Lime Monster (3 blocos, esqueletico, bracos retorcidos)
def arm(side):
    s = 1 if side == "left" else -1
    n = side[0]
    return [
        (f"{side}_arm", None, (5 * s, 2, 0, 0, 0, 0.1 * s), [(-1, -2, -1, 2, 9, 2, "arm")]),
        (f"{n}fore", f"{side}_arm", (0, 7, 0, -0.7 if s < 0 else -0.4, 0.6 * -s * -1 if False else (0.6 if s < 0 else -0.7), -0.3 if s < 0 else 0.4),
         [(-1, 0, -1, 2, 10, 2, "arm"), (-1.5, 3, -1.5, 3, 1, 3, "joint")]),
        (f"{n}hand", f"{n}fore", (0, 10, 0, 0.6 if s < 0 else 0.9, -0.9 if s < 0 else 0.7, 0.5 if s < 0 else -0.3),
         [(-1.5, 0, -1.5, 3, 4, 3, "hand"), (-1.5, 4, -1.5, 1, 3, 1, "claw"), (0, 4, -1.5, 1, 3, 1, "claw"), (-0.5, 4, 0.5, 1, 3, 1, "claw")]),
    ]

LM = [("head", None, Z, [(-4.5, -9, -4.5, 9, 9, 9, "head"), (-0.5, -11, -0.5, 1, 2, 1, "stem")]),
      ("hat", None, Z, []),
      ("body", None, Z, [(-3.5, 0, -2, 7, 12, 4, "body"), (-2.5, 1, -2.4, 5, 8, 1, "ribs")])]
LM += arm("right") + arm("left")
LM += [("right_leg", None, (-2, 12, 0, 0, 0, 0), [(-1, 0, -1, 2, 12, 2, "leg")]),
       ("left_leg", None, (2, 12, 0, 0, 0, 0), [(-1, 0, -1, 2, 12, 2, "leg")]),
       ("rfoot", "right_leg", (0, 11, 0, 0, 0, 0), [(-1.5, 0, -3.5, 3, 1, 5, "hand")]),
       ("lfoot", "left_leg", (0, 11, 0, 0, 0, 0), [(-1.5, 0, -3.5, 3, 1, 5, "hand")])]

def pal_lime(g):
    return {"head": (g[0], 10), "stem": (g[1], 6), "body": (g[2], 9), "ribs": (g[3], 6), "arm": (g[4], 8), "joint": (g[5], 6),
            "hand": (g[5], 8), "claw": (g[6], 5), "leg": (g[4], 8)}

GREEN = [(106, 170, 46), (70, 110, 30), (150, 190, 70), (70, 120, 36), (184, 206, 104), (78, 134, 40), (226, 236, 170)]
YELLOW = [(238, 208, 48), (120, 130, 40), (228, 206, 104), (170, 140, 28), (238, 220, 128), (196, 166, 30), (252, 244, 190)]

def sp_lime(eye):
    def sp(put, rnd, x0, y0, w, h, kind, name):
        if kind == "head" and name == "front":
            for ex in (1, w - 4):
                for j in range(3, 6):
                    for i in range(3):
                        put(x0 + ex + i, y0 + j, (14, 18, 6))
                put(x0 + ex + 1, y0 + 4, eye)
            for i in range(1, w - 1):
                put(x0 + i, y0 + h - 3, (20, 26, 8))
                put(x0 + i, y0 + h - 2, (20, 26, 8))
            for i in range(1, w - 1, 2):
                put(x0 + i, y0 + h - 4, (236, 240, 200))
        if kind == "head" and name == "top":
            for a in range(0, w, 2):
                put(x0 + a, y0 + h // 2, (60, 100, 26))
                put(x0 + w // 2, y0 + a % h, (60, 100, 26))
        if kind == "ribs" and name in ("front", "back"):
            for j in range(1, h, 2):
                for i in range(w):
                    put(x0 + i, y0 + j, (50, 80, 24))
        if kind == "body" and name == "front":
            put(x0 + w // 2, y0 + h - 3, (50, 80, 24))
    return sp

build(LM, pal_lime(GREEN), "lime_monster.png", "LimeMonsterModel.java", "tools/LimeMonsterModel.java.tpl", 21, 64, sp_lime((190, 255, 90)))
build(LM, pal_lime(YELLOW), "lemon_monster.png", "_unused.java", "tools/LimeMonsterModel.java.tpl", 22, 64, sp_lime((255, 255, 255)))
os.remove(JAVA + "_unused.java")

# ---------------------------------------------------------------- peixes de limao
F = [("body", None, (0, 22, 0, 0, 0, 0), [(-1.5, -2.5, -4, 3, 5, 8, "fish")]),
     ("head", "body", (0, 0, -4, 0, 0, 0), [(-1.25, -2, -3, 2.5, 4, 3, "fhead")]),
     ("tail", "body", (0, 0, 4, 0, 0, 0), [(-0.5, -2.5, 0, 1, 5, 4, "ffin")]),
     ("topfin", "body", (0, -2.5, -1, 0, 0, 0), [(-0.5, -2, 0, 1, 2, 5, "ffin")]),
     ("finL", "body", (1.5, 1.5, -1.5, 0, 0, -0.6), [(0, 0, -1, 3, 1, 2, "ffin")]),
     ("finR", "body", (-1.5, 1.5, -1.5, 0, 0, 0.6), [(-3, 0, -1, 3, 1, 2, "ffin")])]

def sp_fish(stripe):
    def sp(put, rnd, x0, y0, w, h, kind, name):
        if kind == "fhead" and name in ("left", "right"):
            put(x0 + 1, y0 + 1, (255, 255, 255)); put(x0 + 1, y0 + 2, (10, 10, 10))
        if kind == "fish" and name in ("left", "right", "top"):
            for j in range(h):
                put(x0 + w // 2, y0 + j, stripe)
    return sp

build(F, {"fish": ((246, 216, 52), 8), "fhead": ((250, 228, 84), 6), "ffin": ((214, 172, 30), 6)}, "lemon_fish.png", "LemonFishModel.java",
      "tools/LemonFishModel.java.tpl", 23, 32, sp_fish((200, 160, 20)))
build(F, {"fish": ((116, 196, 60), 8), "fhead": ((144, 216, 88), 6), "ffin": ((80, 150, 40), 6)}, "lime_fish.png", "_unused.java",
      "tools/LemonFishModel.java.tpl", 24, 32, sp_fish((70, 130, 34)))
os.remove(JAVA + "_unused.java")

# ---------------------------------------------------------------- Omnidens (caranguejo-ferradura)
O = [("shield", None, (0, 20, 0, 0, 0, 0), [(-6, -3, -7, 12, 3, 8, "shell")]),
     ("shieldL", "shield", (6, 0, -3, 0, 0, 0.35), [(0, -2.5, -4, 3, 2.5, 7, "shell")]),
     ("shieldR", "shield", (-6, 0, -3, 0, 0, -0.35), [(-3, -2.5, -4, 3, 2.5, 7, "shell")]),
     ("eyeL", "shield", (2.2, -3, -2.5, 0, 0, 0), [(-0.7, -1, -0.7, 1.4, 1, 1.4, "eye")]),
     ("eyeR", "shield", (-2.2, -3, -2.5, 0, 0, 0), [(-0.7, -1, -0.7, 1.4, 1, 1.4, "eye")]),
     ("abdomen", None, (0, 20, 1, 0, 0, 0), [(-4.5, -2.5, 0, 9, 2.5, 6, "shell2")]),
     ("telson", "abdomen", (0, -1.2, 6, -0.15, 0, 0), [(-0.5, -0.5, 0, 1, 1, 9, "tail")])]
for i in range(3):
    z = -4 + i * 3.2
    O.append((f"legL{i}", None, (3.5, 20, z, 0, 0, -0.6), [(-0.5, 0, -0.5, 1, 5, 1, "leg")]))
    O.append((f"legR{i}", None, (-3.5, 20, z, 0, 0, 0.6), [(-0.5, 0, -0.5, 1, 5, 1, "leg")]))
PAL_O = {"shell": ((96, 86, 64), 9), "shell2": ((84, 76, 58), 9), "eye": ((20, 18, 14), 4), "tail": ((60, 54, 42), 6), "leg": ((70, 62, 48), 6)}
def sp_o(put, rnd, x0, y0, w, h, kind, name):
    if kind in ("shell", "shell2") and name == "top":
        for i in range(0, w, 3):
            for j in range(h):
                put(x0 + i, y0 + j, (122, 110, 82))
        for _ in range(w * h // 12):
            put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), (66, 58, 42))
    if kind == "shell" and name in ("front", "left", "right"):
        for i in range(w):
            put(x0 + i, y0 + h - 1, (60, 52, 38))
build(O, PAL_O, "omnidens.png", "OmnidensModel.java", "tools/OmnidensModel.java.tpl", 25, 64, sp_o)

# ---------------------------------------------------------------- Submarino
S = [("hull", None, (0, 24, 0, 0, 0, 0), [(-9, -14, -15, 18, 14, 30, "hull")]),
     ("nose", None, (0, 24, 0, 0, 0, 0), [(-6, -11, -20, 12, 10, 5, "nose")]),
     ("tail", None, (0, 24, 0, 0, 0, 0), [(-5, -11, 15, 10, 8, 6, "nose")]),
     ("dome", None, (0, 10, 0, 0, 0, 0), [(-6, -6, -12, 12, 6, 12, "glass")]),
     ("fin", None, (0, 10, 11, 0, 0, 0), [(-1, -8, 0, 2, 8, 7, "nose")]),
     ("finL", None, (0, 19, 9, 0, 0, 0), [(9, -1, -3, 7, 2, 8, "nose")]),
     ("finR", None, (0, 19, 9, 0, 0, 0), [(-16, -1, -3, 7, 2, 8, "nose")]),
     ("lamp", None, (0, 18, -20, 0, 0, 0), [(-2, -2, -1, 4, 3, 1, "lamp")]),
     ("hub", None, (0, 17, 21, 0, 0, 0), [(-1.5, -1.5, 0, 3, 3, 3, "dark")]),
     ("prop", None, (0, 17, 24, 0, 0, 0), [(-1, -8, 0, 2, 16, 1, "prop"), (-8, -1, 0, 16, 2, 1, "prop")])]
PAL_S = {"hull": ((234, 182, 34), 7), "nose": ((206, 148, 28), 7), "glass": ((150, 206, 236), 6), "lamp": ((255, 250, 200), 3),
         "dark": ((60, 56, 52), 4), "prop": ((92, 92, 100), 5)}
def sp_s(put, rnd, x0, y0, w, h, kind, name):
    if kind == "hull" and name in ("left", "right"):
        for j in range(h):
            for i in range(w):
                if j in (3, h - 4) or (j % 5 == 0 and i % 6 == 0):
                    put(x0 + i, y0 + j, (110, 80, 16))
        for i in range(2, w - 2, 5):
            put(x0 + i, y0 + h // 2, (255, 226, 120))
    if kind == "hull" and name == "top":
        for i in range(w):
            put(x0 + i, y0 + h // 2, (150, 108, 18))
    if kind == "nose" and name in ("front", "back"):
        for i in range(w):
            put(x0 + i, y0 + h // 2, (130, 92, 16))
    if kind == "glass":
        for j in range(h):
            for i in range(w):
                edge = i in (0, w - 1) or j in (0, h - 1) or i % 4 == 0
                put(x0 + i, y0 + j, (70, 104, 124, 210) if edge else (170 + rnd.randint(-8, 8), 222, 246, 85))
build(S, PAL_S, "submarine.png", "SubmarineModel.java", "tools/SubmarineModel.java.tpl", 26, 128, sp_s)
