"""Modelo e textura do Nether Fusion (fusao de Cavaleiro de Netherite + Netherbot, sem corpo de player). IA."""
import sys
sys.path.insert(0, "tools")
from modelgen import build

P = []
P.append(("hips", None, (0, 8, 0, 0, 0, 0), [(-5, 0, -4, 10, 5, 8, "iron")]))
for side, sx in (("R", -1), ("L", 1)):
    P.append((f"thigh{side}", None, (4 * sx, 12, 0, 0, 0, 0), [(-3, 0, -3, 6, 6, 6, "nether"), (-2, 3, -3.8, 4, 2, 1, "red")]))
    P.append((f"shin{side}", f"thigh{side}", (0, 6, 0, 0, 0, 0), [(-2.5, 0, -2.5, 5, 6, 5, "nether"), (-3, 4, -5, 6, 2, 8, "iron"), (-1.5, 1, -3.4, 3, 2, 1, "red")]))
    P.append((f"pauldron{side}", None, (13 * sx, -4, 0, 0, 0, 0.2 * -sx), [(-5, -3, -5, 10, 6, 10, "nether")]))
    P.append((f"arm{side}", None, (14 * sx, -2, 0, -0.5 if side == "R" else -0.2, 0, 0), [(-3, 0, -3, 6, 10, 6, "iron")]))
    P.append((f"fore{side}", f"arm{side}", (0, 10, 0, -0.6, 0, 0), [(-3, 0, -3, 6, 10, 6, "nether"), (-2.5, 10, -2.5, 5, 3, 5, "red")]))
P.append(("sword", "foreR", (0, 12, 0, 0.8, 0, 0), [(-0.75, -3.5, -26, 1.5, 7, 26, "blade"), (-1.5, -1.5, 0, 3, 3, 6, "iron"), (-4, -1, -1, 8, 2, 2, "iron")]))
P.append(("torso", None, (0, 8, 0, 0, 0, 0), [(-9, -14, -5, 18, 14, 10, "torso")]))
P.append(("pack", None, (0, 8, 0, 0, 0, 0), [(-6, -13, 5, 12, 12, 4, "iron")]))
P.append(("head", None, (0, -6, 0, 0, 0, 0), [(-5, -9, -5, 10, 9, 10, "helmet"), (-1, -12, -1, 2, 3, 2, "red")]))

PAL = {"nether": ((58, 50, 56), 8), "iron": ((188, 190, 196), 12), "red": ((210, 28, 24), 10), "blade": ((170, 172, 180), 10),
       "torso": ((62, 54, 60), 8), "helmet": ((66, 58, 64), 8)}

def special(put, rnd, x0, y0, w, h, kind, name):
    if kind == "torso" and name == "front":
        cx, cy = w // 2, h // 2
        for j in range(-3, 4):
            for i in range(-3, 4):
                put(x0 + cx + i, y0 + cy + j, (230, 40, 30) if abs(i) + abs(j) < 5 else (120, 20, 20))
        for j in range(h):
            put(x0 + 2, y0 + j, (190, 190, 196)); put(x0 + w - 3, y0 + j, (190, 190, 196))
    if kind == "helmet" and name == "front":
        for i in range(1, w - 1):
            for j in range(3, 5):
                put(x0 + i, y0 + j, (255, 70, 30))
    if kind == "blade" and name in ("left", "right"):
        for j in range(h):
            put(x0 + w // 2, y0 + j, (110, 112, 120))
    if kind == "nether":
        if rnd.random() < 0.02:
            put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), (200, 40, 30))

build(P, PAL, "nether_fusion.png", "NetherFusionModel.java", "tools/NetherFusionModel.java.tpl", 77, 128, special)
