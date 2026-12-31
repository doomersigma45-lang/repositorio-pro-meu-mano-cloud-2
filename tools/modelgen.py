"""Biblioteca comum dos geradores de modelo/textura (IA): empacota UVs, pinta faces e gera o Java do modelo."""
import random, math
from PIL import Image

TEX = "forge-1.20.1/src/main/resources/assets/netheritesupremo/textures/"
JAVA = "forge-1.20.1/src/main/java/com/netheritesupremo/client/"


def build(P, PAL, tex_name, java_name, tpl, seed, size=128, special=None):
    W, H = (size, size) if isinstance(size, int) else size
    boxes = [(pi, bi, b) for pi, (_, _, _, bl) in enumerate(P) for bi, b in enumerate(bl)]
    foot = lambda b: (math.ceil(2 * b[5] + 2 * b[3]), math.ceil(b[5] + b[4]))
    uv = {}
    x = y = rowh = 0
    for pi, bi, b in sorted(boxes, key=lambda t: -foot(t[2])[1]):
        fw, fh = foot(b)
        if x + fw > W:
            x = 0; y += rowh; rowh = 0
        uv[(pi, bi)] = (x, y)
        x += fw; rowh = max(rowh, fh)
    assert y + rowh <= H, (tex_name, y + rowh)
    rnd = random.Random(seed)
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    px = img.load()

    def put(xx, yy, c):
        if 0 <= xx < W and 0 <= yy < H:
            a = int(c[3]) if len(c) > 3 else 255
            px[xx, yy] = tuple(max(0, min(255, int(v))) for v in c[:3]) + (a,)

    def face(x0, y0, w, h, kind, name):
        base, var = PAL[kind]
        for j in range(h):
            for i in range(w):
                n = rnd.randint(-var, var)
                shade = 0.8 if i in (0, w - 1) or j in (0, h - 1) else 1.0
                put(x0 + i, y0 + j, [(base[k] + n) * shade for k in range(3)])
        if special:
            special(put, rnd, x0, y0, w, h, kind, name)

    for (pi, bi), (u, v) in uv.items():
        bx = P[pi][3][bi]
        w, h, d, kind = math.ceil(bx[3]), math.ceil(bx[4]), math.ceil(bx[5]), bx[6]
        face(u + d, v, w, d, kind, "top"); face(u + d + w, v, w, d, kind, "bottom")
        face(u, v + d, d, h, kind, "right"); face(u + d, v + d, w, h, kind, "front")
        face(u + d + w, v + d, d, h, kind, "left"); face(u + 2 * d + w, v + d, w, h, kind, "back")
    img.save(TEX + "entity/" + tex_name)
    f = lambda v: repr(float(v)) + "F"
    lines = []
    for pi, (name, parent, pose, bl) in enumerate(P):
        cb = "CubeListBuilder.create()"
        for bi, b in enumerate(bl):
            u, v = uv[(pi, bi)]
            cb += f".texOffs({u}, {v}).addBox({f(b[0])}, {f(b[1])}, {f(b[2])}, {f(b[3])}, {f(b[4])}, {f(b[5])})"
        pr = "p" if parent is None else "v_" + parent
        lines.append(f"        PartDefinition v_{name} = {pr}.addOrReplaceChild(\"{name}\", {cb},\n                PartPose.offsetAndRotation({', '.join(f(q) for q in pose)}));")
    open(JAVA + java_name, "w").write(open(tpl).read().replace("//@@PARTS@@", "\n".join(lines)))
    print("ok", tex_name, y + rowh)
