"""Gera texturas (IA, feitas por mim) e modelos Java do Cthulhu (pai, tentaculos) e do Filho do Cthulhu (pernas),
inspirados nas imagens enviadas pelo usuario. Uso na raiz do repo: python3 tools/gerar_cthulhu.py"""
import random, math
from PIL import Image

W = H = 128
TEX = "forge-1.20.1/src/main/resources/assets/netheritesupremo/textures/entity/"
JAVA = "forge-1.20.1/src/main/java/com/netheritesupremo/client/"


def arms_and_wings(P, shoulder_x, shoulder_y, wing_y):
    for side, sx, sg in (("R", -1, 1), ("L", 1, -1)):
        P.append((f"arm{side}", None, (shoulder_x * sx, shoulder_y, 0, 0, 0, 0.3 * sg), [(-3, -2, -3, 6, 12, 6, "arm")]))
        P.append((f"fore{side}", f"arm{side}", (0, 10, 0, -0.6, 0, 0), [(-2.5, 0, -2.5, 5, 12, 5, "arm")]))
        P.append((f"hand{side}", f"fore{side}", (0, 12, 0, 0, 0, 0),
                  [(-3, 0, -3, 6, 3, 6, "hand"), (-2.5, 3, -2.5, 1.4, 5, 1.4, "claw"), (-0.7, 3, -2.5, 1.4, 6, 1.4, "claw"),
                   (1.1, 3, -2.5, 1.4, 5, 1.4, "claw")]))
        x0 = 0 if sx > 0 else -20
        P.append((f"wing{side}", None, (6 * sx, wing_y, 6, 0, -0.35 * sx, -0.5 * sx),
                  [(x0, -1, -1, 20, 2, 2, "bone"), (x0, 1, -0.25, 20, 14, 0.5, "membrane")]))
        t0 = 0 if sx > 0 else -14
        P.append((f"wingtip{side}", f"wing{side}", (19 * sx, 0, 0, 0, 0, -0.2 * sx),
                  [(t0, -1, -1, 14, 2, 2, "bone"), (t0, 1, -0.25, 14, 14, 0.5, "membrane")]))


def head_parts(P, head_y, head_z):
    P.append(("head", None, (0, head_y, head_z, 0, 0, 0), [(-5, -10, -5, 10, 10, 10, "head")]))
    for i, (x, L) in enumerate([(-4, 9), (-2, 12), (0, 16), (2, 12), (4, 9)]):
        P.append((f"tent{i}", "head", (x, -2, -4.5, 0, 0, 0), [(-1, 0, -1, 2, L, 2, "tent")]))


def son_parts():
    P = []
    P.append(("body", None, (0, 0, 0, 0, 0, 0), [(-10, -4, -6, 20, 16, 12, "body")]))
    head_parts(P, -4, -7)
    arms_and_wings(P, 13, -1, -3)
    for side, sx in (("R", -1), ("L", 1)):
        P.append((f"leg{side}", None, (6 * sx, 12, 0, 0, 0, 0),
                  [(-3.5, 0, -3.5, 7, 10, 7, "leg"), (-4.5, 10, -9, 9, 2, 13, "foot"), (-4.5, 10, -12, 2.4, 2, 3, "claw"),
                   (-1.2, 10, -12, 2.4, 2, 3, "claw"), (2.1, 10, -12, 2.4, 2, 3, "claw")]))
    return P


def father_parts():
    P = []
    P.append(("chest", None, (0, 0, 0, 0, 0, 0), [(-8, -8, -4.5, 16, 8, 9, "body")]))
    P.append(("belly", None, (0, 0, 0, 0, 0, 0), [(-5.5, 0, -3.5, 11, 8, 7, "belly")]))
    head_parts(P, -8, -6)
    arms_and_wings(P, 11, -6, -6)
    for k in range(8):
        a = k * math.pi / 4
        cx, cz = math.cos(a), math.sin(a)
        P.append((f"leg{k}", None, (cx * 3.5, 8, cz * 3.5, cz * 0.15, 0, -cx * 0.15), [(-1.5, 0, -1.5, 3, 9, 3, "tent")]))
        P.append((f"legtip{k}", f"leg{k}", (0, 9, 0, 0, 0, 0), [(-1.2, 0, -1.2, 2.4, 7, 2.4, "tent")]))
    return P


PAL = {
    "body": ((30, 62, 38), 14), "belly": ((44, 84, 52), 12), "head": ((34, 70, 42), 14), "tent": ((52, 98, 58), 16),
    "arm": ((28, 58, 36), 14), "hand": ((24, 50, 30), 12), "claw": ((150, 160, 120), 18), "leg": ((26, 54, 34), 14),
    "foot": ((22, 46, 28), 12), "bone": ((22, 44, 28), 10), "membrane": ((34, 74, 46), 12)}


def generate(P, tex_name, java_name, tpl, seed):
    boxes = [(pi, bi, b) for pi, (_, _, _, bl) in enumerate(P) for bi, b in enumerate(bl)]

    def foot(b):
        return (math.ceil(2 * b[5] + 2 * b[3]), math.ceil(b[5] + b[4]))
    uv = {}
    x = y = rowh = 0
    for pi, bi, b in sorted(boxes, key=lambda t: -foot(t[2])[1]):
        fw, fh = foot(b)
        if x + fw > W:
            x = 0; y += rowh; rowh = 0
        uv[(pi, bi)] = (x, y)
        x += fw; rowh = max(rowh, fh)
    assert y + rowh <= H, (y + rowh)
    rnd = random.Random(seed)
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    px = img.load()

    def put(xx, yy, c):
        if 0 <= xx < W and 0 <= yy < H:
            px[xx, yy] = tuple(max(0, min(255, v)) for v in c) + (255,)

    def face(x0, y0, w, h, kind, name):
        base, var = PAL[kind]
        for j in range(h):
            for i in range(w):
                n = rnd.randint(-var, var)
                shade = 0.78 if i in (0, w - 1) or j in (0, h - 1) else 1.0
                put(x0 + i, y0 + j, [int((base[k] + n * (1 if k == 1 else 0.6)) * shade) for k in range(3)])
        if kind in ("body", "belly") and name == "front":
            cx = w // 2
            for j in range(h):
                for i in range(w):
                    dd = abs(i - cx) + abs(j - h // 2) * 0.7
                    if int(dd) % 4 == 0 and dd < 12:
                        put(x0 + i, y0 + j, (52, 104, 64) if kind == "body" else (70, 124, 80))
        if kind == "head" and name == "front":
            for ex in (1, w - 4):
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
            for i in range(0, w, 4):
                for j in range(h):
                    put(x0 + i, y0 + j, (18, 40, 26))
        if kind == "claw":
            for j in range(h):
                for i in range(w):
                    put(x0 + i, y0 + j, (170 - j * 4, 175 - j * 4, 140 - j * 3))

    for (pi, bi), (u, v) in uv.items():
        bx = P[pi][3][bi]
        w, h, d, kind = math.ceil(bx[3]), math.ceil(bx[4]), math.ceil(bx[5]), bx[6]
        face(u + d, v, w, d, kind, "top"); face(u + d + w, v, w, d, kind, "bottom")
        face(u, v + d, d, h, kind, "right"); face(u + d, v + d, w, h, kind, "front")
        face(u + d + w, v + d, d, h, kind, "left"); face(u + 2 * d + w, v + d, w, h, kind, "back")
    img.save(TEX + tex_name)

    f = lambda v: repr(float(v)) + "F"
    lines = []
    for pi, (name, parent, pose, bl) in enumerate(P):
        cb = "CubeListBuilder.create()"
        for bi, b in enumerate(bl):
            u, v = uv[(pi, bi)]
            cb += f".texOffs({u}, {v}).addBox({f(b[0])}, {f(b[1])}, {f(b[2])}, {f(b[3])}, {f(b[4])}, {f(b[5])})"
        pr = "p" if parent is None else "v_" + parent
        ps = ", ".join(f(q) for q in pose)
        lines.append(f"        PartDefinition v_{name} = {pr}.addOrReplaceChild(\"{name}\", {cb},\n                PartPose.offsetAndRotation({ps}));")
    java = open(tpl).read().replace("//@@PARTS@@", "\n".join(lines))
    open(JAVA + java_name, "w").write(java)
    print("ok", tex_name, y + rowh)


generate(son_parts(), "cthulhu_son.png", "CthulhuSonModel.java", "tools/CthulhuSonModel.java.tpl", 1990)
generate(father_parts(), "cthulhu.png", "CthulhuModel.java", "tools/CthulhuModel.java.tpl", 2026)
