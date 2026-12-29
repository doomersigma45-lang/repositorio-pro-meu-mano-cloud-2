"""Modelos e texturas do Lider da Tribo e dos Ajudantes (estilo Barako: mascara de sol / mascaras de madeira). IA."""
import sys, os
sys.path.insert(0, "tools")
from modelgen import build, TEX, JAVA

# ------------------------------------------------------------------ lider
C = []
C.append(("head", None, (0, 0, 0, 0, 0, 0), [(-4, -8, -4, 8, 8, 8, "skin"),
        (-8, -12, -6, 16, 16, 2, "mask"), (-2, -17, -6, 4, 5, 2, "gold")]))
C.append(("hat", None, (0, 0, 0, 0, 0, 0), []))
C.append(("body", None, (0, 0, 0, 0, 0, 0), [(-6, 0, -3, 12, 12, 6, "paint"), (-6.5, 9, -3.5, 13, 5, 7, "straw")]))
for i, x in enumerate((-5, -2.5, 0, 2.5)):
    C.append((f"bone{i}", "body", (0, 0, 0, 0, 0, 0), [(x - 0.5, 0.5 + (0 if i in (1, 2) else 1), -3.7, 1.5, 3, 1, "bone")]))
C.append(("right_arm", None, (-8.5, 2, 0, 0, 0, 0), [(-2.5, -2, -2.5, 5, 14, 5, "paint"), (-3, 1, -3, 6, 2, 6, "gold")]))
C.append(("left_arm", None, (8.5, 2, 0, 0, 0, 0), [(-2.5, -2, -2.5, 5, 14, 5, "paint"), (-3, 1, -3, 6, 2, 6, "gold")]))
C.append(("right_leg", None, (-3, 12, 0, 0, 0, 0), [(-2.5, 0, -2.5, 5, 12, 5, "skin"), (-3, 8, -3, 6, 2, 6, "bone")]))
C.append(("left_leg", None, (3, 12, 0, 0, 0, 0), [(-2.5, 0, -2.5, 5, 12, 5, "skin"), (-3, 8, -3, 6, 2, 6, "bone")]))
for name, pose, box in [("rayTR", (6, -10, -6, 0, 0, 0.785), (-1.5, -6, 0, 3, 6, 2)), ("rayTL", (-6, -10, -6, 0, 0, -0.785), (-1.5, -6, 0, 3, 6, 2)),
                        ("rayR", (8, -4, -6, 0, 0, 0), (0, -1.5, 0, 5, 3, 2)), ("rayL", (-8, -4, -6, 0, 0, 0), (-5, -1.5, 0, 5, 3, 2)),
                        ("rayBR", (6, 2, -6, 0, 0, -0.785), (-1.5, 0, 0, 3, 5, 2)), ("rayBL", (-6, 2, -6, 0, 0, 0.785), (-1.5, 0, 0, 3, 5, 2))]:
    C.append((name, "head", pose, [box + ("gold",)]))
for i, (ang, kind) in enumerate([(-0.9, "red"), (-0.45, "orange"), (0.0, "red"), (0.45, "orange"), (0.9, "red")]):
    C.append((f"fe{i}", "head", (0, -8, 2, 0, 0, ang), [(-1.2, -11, 0, 2.4, 11, 1, kind)]))

CP = {"skin": ((150, 96, 64), 10), "paint": ((140, 88, 58), 10), "mask": ((226, 176, 40), 10), "gold": ((236, 190, 52), 12),
      "straw": ((196, 164, 72), 18), "bone": ((236, 228, 200), 8), "red": ((206, 40, 32), 12), "orange": ((240, 130, 30), 12)}

def special_c(put, rnd, x0, y0, w, h, kind, name):
    if kind == "paint":
        for j in range(h):
            if j % 5 in (1, 2):
                for i in range(w):
                    put(x0 + i, y0 + j, (236, 226, 200))
    if kind == "straw":
        for i in range(0, w, 2):
            for j in range(h):
                put(x0 + i, y0 + j, (150, 120, 50))
    if kind == "mask":
        if name == "front":
            for (ex, ey) in ((3, 5), (w - 6, 5)):
                for dj in range(3):
                    for di in range(3):
                        put(x0 + ex + di, y0 + ey + dj, (20, 10, 5)); 
                put(x0 + ex + 1, y0 + ey + 1, (230, 40, 20))
            for i in range(4, w - 4):
                put(x0 + i, y0 + h - 5, (40, 15, 8)); put(x0 + i, y0 + h - 4, (40, 15, 8))
            for i in range(5, w - 5, 2):
                put(x0 + i, y0 + h - 3, (245, 240, 220))
            for i in range(w):
                put(x0 + i, y0, (160, 100, 20)); put(x0 + i, y0 + h - 1, (160, 100, 20))
            for j in range(h):
                put(x0, y0 + j, (160, 100, 20)); put(x0 + w - 1, y0 + j, (160, 100, 20))
    if kind == "skin" and name == "front" and w == 8 and h == 8:
        pass

build(C, CP, "tribe_chief.png", "TribeChiefModel.java", "tools/TribeChiefModel.java.tpl", 5, 128, special_c)

# ------------------------------------------------------------------ ajudantes
def member(mask_base, mask_trim, tex):
    M = []
    M.append(("head", None, (0, 8, 0, 0, 0, 0), [(-3, -6, -3, 6, 6, 6, "skin"), (-6, -11, -5, 12, 12, 2, "mask")]))
    M.append(("hat", None, (0, 8, 0, 0, 0, 0), []))
    M.append(("body", None, (0, 8, 0, 0, 0, 0), [(-3, 0, -2, 6, 8, 4, "paint"), (-3.5, 6, -2.5, 7, 3, 5, "straw")]))
    M.append(("right_arm", None, (-4.5, 9, 0, 0, 0, 0), [(-1.5, -1, -1.5, 3, 9, 3, "skin")]))
    M.append(("left_arm", None, (4.5, 9, 0, 0, 0, 0), [(-1.5, -1, -1.5, 3, 9, 3, "skin")]))
    M.append(("right_leg", None, (-1.5, 16, 0, 0, 0, 0), [(-1.5, 0, -1.5, 3, 8, 3, "skin")]))
    M.append(("left_leg", None, (1.5, 16, 0, 0, 0, 0), [(-1.5, 0, -1.5, 3, 8, 3, "skin")]))
    for i, ang in enumerate((-0.5, 0.0, 0.5)):
        M.append((f"fe{i}", "head", (0, -6, 1, 0, 0, ang), [(-1, -7, 0, 2, 7, 1, "feather")]))
    MP = {"skin": ((158, 106, 72), 10), "paint": ((150, 98, 66), 10), "mask": (mask_base, 10), "straw": ((190, 160, 70), 16),
          "feather": (mask_trim, 12)}

    def sp(put, rnd, x0, y0, w, h, kind, name):
        if kind == "paint":
            for j in range(h):
                if j % 4 == 1:
                    for i in range(w):
                        put(x0 + i, y0 + j, mask_trim)
        if kind == "mask":
            if name == "front":
                for (ex, ey) in ((2, 4), (w - 5, 4)):
                    for dj in range(2):
                        for di in range(3):
                            put(x0 + ex + di, y0 + ey + dj, (15, 8, 4))
                for i in range(3, w - 3):
                    put(x0 + i, y0 + h - 4, (30, 12, 6))
                for i in range(3, w - 3, 2):
                    put(x0 + i, y0 + h - 3, (240, 236, 220))
                for i in range(w):
                    put(x0 + i, y0, mask_trim); put(x0 + i, y0 + h - 1, mask_trim)
                for j in range(h):
                    put(x0, y0 + j, mask_trim); put(x0 + w - 1, y0 + j, mask_trim)
    return M, MP, sp

M, MP, sp = member((196, 52, 40), (240, 200, 60), "x")      # guerreiro: mascara vermelha
build(M, MP, "tribe_member_warrior.png", "TribeMemberModel.java", "tools/TribeMemberModel.java.tpl", 9, 128, sp)
M, MP, sp = member((52, 150, 90), (240, 240, 230), "x")     # arqueiro: mascara verde
build(M, MP, "tribe_member_archer.png", "_unused.java", "tools/TribeMemberModel.java.tpl", 9, 128, sp)
os.remove(JAVA + "_unused.java")
for old in ("tribe_chief.png", "tribe_member.png"):
    pass
