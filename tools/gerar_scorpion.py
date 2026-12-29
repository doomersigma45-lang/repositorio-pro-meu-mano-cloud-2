"""Modelo e textura do Escorpiao (boss e filhote). IA. Uso: python3 tools/gerar_scorpion.py"""
import sys
sys.path.insert(0, "tools")
from modelgen import build

P = []
P.append(("abdomen", None, (0, 16, 0, 0, 0, 0), [(-6, -3, -2, 12, 6, 12, "shell")]))
P.append(("thorax", None, (0, 16, 0, 0, 0, 0), [(-5, -3.5, -8, 10, 7, 7, "shell2"), (-3, -4.5, -8, 2, 1.5, 2, "eye"), (1, -4.5, -8, 2, 1.5, 2, "eye")]))
P.append(("t1", None, (0, 14, 9, 0.6, 0, 0), [(-2, -2, 0, 4, 4, 6, "tail")]))
P.append(("t2", "t1", (0, 0, 6, 0.7, 0, 0), [(-1.8, -1.8, 0, 3.6, 3.6, 6, "tail")]))
P.append(("t3", "t2", (0, 0, 6, 0.7, 0, 0), [(-1.6, -1.6, 0, 3.2, 3.2, 5, "tail")]))
P.append(("sting", "t3", (0, 0, 5, 0.5, 0, 0), [(-1, -1, 0, 2, 2, 4, "sting"), (-0.5, -0.5, 4, 1, 1, 3, "sting")]))
for side, sx in (("R", -1), ("L", 1)):
    P.append((f"arm{side}", None, (5 * sx, 16, -8, 0, -0.55 * sx, 0), [(-1.5, -1.5, -7, 3, 3, 7, "claw")]))
    P.append((f"claw{side}", f"arm{side}", (0, 0, -7, 0, 0.9 * sx, 0), [(-3, -2, -6, 6, 4, 6, "claw")]))
    P.append((f"jawU{side}", f"claw{side}", (0, -1, -6, 0, 0, 0), [(-2.5, -1.5, -6, 5, 1.5, 6, "claw")]))
    P.append((f"jawD{side}", f"claw{side}", (0, 1, -6, 0, 0, 0), [(-2.5, 0, -6, 5, 1.5, 6, "claw")]))
    for i in range(4):
        x0 = 0 if sx > 0 else -6
        P.append((f"leg{side}{i}", None, (5 * sx, 18, -5 + 4 * i, 0, 0, -0.5 * sx), [(x0, -1, -1, 6, 2, 2, "leg")]))
        P.append((f"tip{side}{i}", f"leg{side}{i}", (6 * sx, 0, 0, 0, 0, 0.25 * sx), [(-1, 0, -1, 2, 9, 2, "leg")]))

PAL = {"shell": ((150, 108, 58), 16), "shell2": ((136, 96, 50), 14), "eye": ((200, 20, 20), 6), "tail": ((176, 130, 66), 14),
       "sting": ((60, 30, 70), 8), "claw": ((110, 76, 42), 14), "leg": ((92, 64, 38), 12)}

def special(put, rnd, x0, y0, w, h, kind, name):
    if kind == "shell" and name in ("top", "bottom"):
        for j in range(0, h, 3):
            for i in range(w):
                put(x0 + i, y0 + j, (90, 62, 32))
    if kind == "tail" and name in ("top", "front", "back"):
        for j in range(0, h, 3):
            for i in range(w):
                put(x0 + i, y0 + j, (120, 84, 44))

build(P, PAL, "scorpion.png", "ScorpionModel.java", "tools/ScorpionModel.java.tpl", 31, 128, special)
