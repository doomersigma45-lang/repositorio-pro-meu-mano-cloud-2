"""Gera textura (IA, feita por mim) e o modelo Java do Cthulhu, inspirado em imagens enviadas pelo usuario.
Uso: python3 tools/gerar_cthulhu.py  (roda na raiz do repo)."""
import random, math
from PIL import Image

W = H = 128
# (nome, pai, pose(x,y,z,rx,ry,rz), [caixas (x,y,z,w,h,d,tipo)])
P = []
def part(name, parent, pose, boxes):
    P.append((name, parent, pose, boxes))

part("body", None, (0, 0, 0, 0, 0, 0), [(-10, -4, -6, 20, 16, 12, "body")])
part("head", None, (0, -4, 0, 0, 0, 0), [(-5, -10, -5, 10, 10, 10, "head")])
for i, (x, L) in enumerate([(-4, 9), (-2, 12), (0, 16), (2, 12), (4, 9)]):
    part(f"tent{i}", "head", (x, -2, -4.5, 0.1, 0, 0), [(-1, 0, -1, 2, L, 2, "tent")])
for side, sx, sg in (("R", -1, 1), ("L", 1, -1)):
    part(f"arm{side}", None, (13 * sx, -1, 0, 0, 0, 0.3 * sg), [(-3, -2, -3, 6, 12, 6, "arm")])
    part(f"fore{side}", f"arm{side}", (0, 10, 0, -0.6, 0, 0), [(-2.5, 0, -2.5, 5, 12, 5, "arm")])
    part(f"hand{side}", f"fore{side}", (0, 12, 0, 0, 0, 0),
         [(-3, 0, -3, 6, 3, 6, "hand"), (-2.5, 3, -2.5, 1.4, 5, 1.4, "claw"), (-0.7, 3, -2.5, 1.4, 6, 1.4, "claw"),
          (1.1, 3, -2.5, 1.4, 5, 1.4, "claw")])
    part(f"leg{side}", None, (6 * sx, 12, 0, 0, 0, 0),
         [(-3.5, 0, -3.5, 7, 10, 7, "leg"), (-4.5, 10, -9, 9, 2, 13, "foot"), (-4.5, 10, -12, 2.4, 2, 3, "claw"),
          (-1.2, 10, -12, 2.4, 2, 3, "claw"), (2.1, 10, -12, 2.4, 2, 3, "claw")])
    # asa: osso + membrana; segunda parte da asa sai da ponta
    d = 1 if sx > 0 else -1
    def wb(x0, ln):  # caixa em x com sinal
        return (x0 if d > 0 else -x0 - ln)
    part(f"wing{side}", None, (7 * sx, -3, 5, 0, 0.5 * sx * -1, 0.7 * sx * -1 if False else -0.7 * sx),
         [(wb(0, 18), -1, -1, 18, 2, 2, "bone"), (wb(0, 18), 1, -0.25, 18, 14, 0.5, "membrane")])
    part(f"wingtip{side}", f"wing{side}", (18 * sx, 0, 0, 0, 0, 0.9 * sx),
         [(wb(0, 14), -1, -1, 14, 2, 2, "bone"), (wb(0, 14), 1, -0.25, 14, 10, 0.5, "membrane")])

# empacota UVs (prateleiras)
boxes = []
for pi, (_, _, _, bl) in enumerate(P):
    for bi, b in enumerate(bl):
        boxes.append((pi, bi, b))
def foot(b):
    w, h, d = b[3], b[4], b[5]
    return (math.ceil(2 * d + 2 * w), math.ceil(d + h))
order = sorted(boxes, key=lambda t: -foot(t[2])[1])
uv = {}
x = y = rowh = 0
for pi, bi, b in order:
    fw, fh = foot(b)
    if x + fw > W:
        x = 0; y += rowh; rowh = 0
    uv[(pi, bi)] = (x, y)
    x += fw; rowh = max(rowh, fh)
assert y + rowh <= H, (y + rowh)

rnd = random.Random(1990)
img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
px = img.load()
PAL = {  # base, variacao
    "body": ((30, 62, 38), 14), "head": ((34, 70, 42), 14), "tent": ((52, 98, 58), 16), "arm": ((28, 58, 36), 14),
    "hand": ((24, 50, 30), 12), "claw": ((150, 160, 120), 18), "leg": ((26, 54, 34), 14), "foot": ((22, 46, 28), 12),
    "bone": ((22, 44, 28), 10), "membrane": ((34, 74, 46), 12)}

def put(xx, yy, c):
    if 0 <= xx < W and 0 <= yy < H:
        px[xx, yy] = (max(0, min(255, c[0])), max(0, min(255, c[1])), max(0, min(255, c[2])), 255)

def face(x0, y0, w, h, kind, name):
    base, var = PAL[kind]
    for j in range(h):
        for i in range(w):
            n = rnd.randint(-var, var)
            shade = 1.0
            if i == 0 or j == 0 or i == w - 1 or j == h - 1:
                shade = 0.78
            c = [int((base[k] + n * (1 if k == 1 else 0.6)) * shade) for k in range(3)]
            put(x0 + i, y0 + j, c)
    if kind == "body" and name == "front":
        cx = w // 2
        for j in range(h):  # placas hexagonais/costelas no peito
            for i in range(w):
                dd = abs(i - cx) + abs(j - h // 2) * 0.7
                if int(dd) % 4 == 0 and dd < 12:
                    put(x0 + i, y0 + j, (52, 104, 64))
        for j in range(2, 7):  # colar de pedras verdes
            put(x0 + cx - 3 + j // 2, y0 + j, (110, 190, 120)); put(x0 + cx + 3 - j // 2, y0 + j, (110, 190, 120))
    if kind == "head" and name == "front":
        for ex in (1, w - 4):  # olhos vermelhos brilhantes
            for j in range(2):
                for i in range(3):
                    put(x0 + ex + i, y0 + 3 + j, (255, 50 + j * 20, 40))
            put(x0 + ex - 1, y0 + 3, (70, 10, 10)); put(x0 + ex + 3, y0 + 3, (70, 10, 10))
        for i in range(3, w - 3):
            put(x0 + i, y0 + h - 2, (40, 12, 14))
        put(x0 + w // 2 - 1, y0 + 6, (10, 20, 12)); put(x0 + w // 2, y0 + 6, (10, 20, 12))
    if kind == "tent" and name in ("front", "back"):
        for j in range(2, h, 3):
            put(x0 + w // 2, y0 + j, (150, 200, 140))
    if kind == "membrane":
        for i in range(0, w, 4):  # veias
            for j in range(h):
                put(x0 + i, y0 + j, (18, 40, 26))
    if kind == "claw":
        for j in range(h):
            for i in range(w):
                put(x0 + i, y0 + j, (170 - j * 4, 175 - j * 4, 140 - j * 3))

for (pi, bi), (u, v) in uv.items():
    bx = P[pi][3][bi]
    w, h, d, kind = bx[3], bx[4], bx[5], bx[6]
    w, h, d = math.ceil(w), math.ceil(h), math.ceil(d)
    face(u + d, v, w, d, kind, "top"); face(u + d + w, v, w, d, kind, "bottom")
    face(u, v + d, d, h, kind, "right"); face(u + d, v + d, w, h, kind, "front")
    face(u + d + w, v + d, d, h, kind, "left"); face(u + 2 * d + w, v + d, w, h, kind, "back")
import os
tex = "forge-1.20.1/src/main/resources/assets/netheritesupremo/textures/entity/cthulhu.png"
img.save(tex)

def f(v):
    return repr(float(v)) + "F"
lines = []
vars_ = {}
for pi, (name, parent, pose, bl) in enumerate(P):
    cb = "CubeListBuilder.create()"
    for bi, b in enumerate(bl):
        u, v = uv[(pi, bi)]
        cb += f".texOffs({u}, {v}).addBox({f(b[0])}, {f(b[1])}, {f(b[2])}, {f(b[3])}, {f(b[4])}, {f(b[5])})"
    pr = "p" if parent is None else vars_[parent]
    ps = f"PartPose.offsetAndRotation({f(pose[0])}, {f(pose[1])}, {f(pose[2])}, {f(pose[3])}, {f(pose[4])}, {f(pose[5])})"
    vars_[name] = "v_" + name
    lines.append(f"            PartDefinition v_{name} = {pr}.addOrReplaceChild(\"{name}\", {cb},\n                    {ps});")
body = "\n".join(lines)
java = open("tools/CthulhuModel.java.tpl").read().replace("//@@PARTS@@", body)
open("forge-1.20.1/src/main/java/com/netheritesupremo/client/CthulhuModel.java", "w").write(java)
print("ok", y + rowh, "px de altura usados")
