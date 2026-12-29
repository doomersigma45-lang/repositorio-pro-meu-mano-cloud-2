"""Gera textura do Gigant Crab, textura do item Garra e modelo Java (IA, inspirado na imagem enviada).
Uso na raiz do repo: python3 tools/gerar_giant_crab.py"""
import random, math
from PIL import Image, ImageDraw

W = H = 128
TEX = "forge-1.20.1/src/main/resources/assets/netheritesupremo/textures/"
JAVA = "forge-1.20.1/src/main/java/com/netheritesupremo/client/"

P = []
P.append(("body", None, (0, 14, 0, 0, 0, 0), [(-9, -4, -7, 18, 8, 14, "body")]))
P.append(("shell", None, (0, 14, 0, 0, 0, 0), [(-8, -6, -6, 16, 2, 12, "shell2")]))
for side, sx in (("R", -1), ("L", 1)):
    P.append((f"eye{side}", None, (4 * sx, 10, -5, 0, 0, 0), [(-1, -6, -1, 2, 6, 2, "stalk"), (-1.5, -9, -1.5, 3, 3, 3, "eye")]))
    P.append((f"spike{side}", None, (9 * sx, 12, 0, 0, 0, 0),
              [((0 if sx > 0 else -2), -1, z, 2, 2, 2, "shell2") for z in (-5, 0, 5)]))
    for i in range(3):
        x0 = 0 if sx > 0 else -8
        P.append((f"leg{side}{i}", None, (9 * sx, 14, -4 + 4 * i, 0, 0, -0.4 * sx), [(x0, -1, -1, 8, 2, 2, "leg")]))
        P.append((f"tip{side}{i}", f"leg{side}{i}", (8 * sx, 0, 0, 0, 0, 0.2 * sx), [(-1, 0, -1, 2, 13, 2, "leg")]))
    big = sx < 0
    k = 1.25 if big else 1.0
    up = 0.0 if big else -1.1
    def r(v): return round(v * k * 2) / 2
    P.append((f"arm{side}", None, (9 * sx, 12, -6, up, 0.15 * sx, 0), [(-2, -2, -8, 4, 4, 8, "leg")]))
    P.append((f"claw{side}", f"arm{side}", (0, 0, -8, 0, 0, 0), [(-r(4), -r(4), -r(9), r(8), r(7), r(9), "claw")]))
    P.append((f"jawU{side}", f"claw{side}", (0, -1, -r(9), 0, 0, 0), [(-r(3.5), -r(3), -r(10), r(7), r(3), r(10), "claw")]))
    P.append((f"jawD{side}", f"claw{side}", (0, 1, -r(9), 0, 0, 0), [(-r(3.5), 0, -r(10), r(7), r(3), r(10), "jaw")]))

PAL = {"body": ((205, 40, 20), 18), "shell2": ((245, 100, 62), 16), "stalk": ((230, 80, 42), 12), "eye": ((18, 18, 18), 6),
       "leg": ((222, 62, 32), 18), "claw": ((208, 42, 20), 20), "jaw": ((238, 235, 226), 10)}

boxes = [(pi, bi, b) for pi, (_, _, _, bl) in enumerate(P) for bi, b in enumerate(bl)]
def foot(b): return (math.ceil(2 * b[5] + 2 * b[3]), math.ceil(b[5] + b[4]))
uv = {}
x = y = rowh = 0
for pi, bi, b in sorted(boxes, key=lambda t: -foot(t[2])[1]):
    fw, fh = foot(b)
    if x + fw > W:
        x = 0; y += rowh; rowh = 0
    uv[(pi, bi)] = (x, y)
    x += fw; rowh = max(rowh, fh)
assert y + rowh <= H, y + rowh
rnd = random.Random(777)
img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
px = img.load()
def put(a, b, c):
    if 0 <= a < W and 0 <= b < H:
        px[a, b] = tuple(max(0, min(255, v)) for v in c) + (255,)

def face(x0, y0, w, h, kind, name):
    base, var = PAL[kind]
    white = kind == "body" and name in ("front", "bottom")
    if white:
        base, var = (240, 238, 232), 8
    for j in range(h):
        for i in range(w):
            n = rnd.randint(-var, var)
            shade = 0.82 if i in (0, w - 1) or j in (0, h - 1) else 1.0
            put(x0 + i, y0 + j, [int((base[k] + n) * shade) for k in range(3)])
    if white:  # manchas laranja
        for _ in range(max(3, w * h // 14)):
            a, b = rnd.randrange(w), rnd.randrange(h)
            for da in range(2):
                for db in range(2):
                    put(x0 + a + da, y0 + b + db, (250, 105, 62))
        if name == "front":
            for j in range(h):
                put(x0 + w // 2, y0 + j, (30, 30, 30))
            for ex in (2, w - 5):
                for j in range(2, 5):
                    for i in range(3):
                        put(x0 + ex + i, y0 + j, (250, 105, 62))
    if kind == "eye":
        for i in range(w):
            for j in range(h):
                if name == "front" and 1 <= i <= 2 and 1 <= j <= 2:
                    put(x0 + i, y0 + j, (220, 30, 20))
    if kind in ("claw", "jaw") and name in ("top", "bottom"):
        for i in range(0, w, 2):
            for j in range(h):
                put(x0 + i, y0 + j, (250, 250, 245) if kind == "claw" else (30, 20, 20))

for (pi, bi), (u, v) in uv.items():
    bx = P[pi][3][bi]
    w, h, d, kind = math.ceil(bx[3]), math.ceil(bx[4]), math.ceil(bx[5]), bx[6]
    face(u + d, v, w, d, kind, "top"); face(u + d + w, v, w, d, kind, "bottom")
    face(u, v + d, d, h, kind, "right"); face(u + d, v + d, w, h, kind, "front")
    face(u + d + w, v + d, d, h, kind, "left"); face(u + 2 * d + w, v + d, w, h, kind, "back")
img.save(TEX + "entity/giant_crab.png")

# item: garra (16x16)
it = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(it)
red, org, wht, blk = (205, 40, 20, 255), (250, 105, 62, 255), (240, 238, 230, 255), (40, 12, 8, 255)
d.polygon([(1, 14), (4, 15), (9, 10), (6, 8)], fill=red, outline=blk)      # braco
d.polygon([(5, 9), (7, 3), (11, 1), (13, 3), (12, 7), (9, 10)], fill=red, outline=blk)  # palma
d.polygon([(11, 3), (15, 4), (13, 9), (10, 8)], fill=wht, outline=blk)     # pinca branca
for p in [(7, 5), (8, 7), (9, 4)]:
    it.putpixel(p, org)
for p in [(12, 5), (12, 7), (13, 6)]:
    it.putpixel(p, blk)
it.save(TEX + "item/crab_claw.png")

f = lambda v: repr(float(v)) + "F"
lines = []
for pi, (name, parent, pose, bl) in enumerate(P):
    cb = "CubeListBuilder.create()"
    for bi, b in enumerate(bl):
        u, v = uv[(pi, bi)]
        cb += f".texOffs({u}, {v}).addBox({f(b[0])}, {f(b[1])}, {f(b[2])}, {f(b[3])}, {f(b[4])}, {f(b[5])})"
    pr = "p" if parent is None else "v_" + parent
    lines.append(f"        PartDefinition v_{name} = {pr}.addOrReplaceChild(\"{name}\", {cb},\n                PartPose.offsetAndRotation({', '.join(f(q) for q in pose)}));")
java = open("tools/GiantCrabModel.java.tpl").read().replace("//@@PARTS@@", "\n".join(lines))
open(JAVA + "GiantCrabModel.java", "w").write(java)
print("ok", y + rowh)
