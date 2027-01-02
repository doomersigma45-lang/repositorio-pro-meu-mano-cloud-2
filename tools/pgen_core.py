"""Nucleo dos modelos de parasitas (1.96.0, feitos por mim/IA): partes + caixas -> JSON do modelo, texturas das 3 fases,
textura de brilho dos olhos e uma previa 3D simples (painter's algorithm) para avaliar sem abrir o jogo."""
import json, math, os, random
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(__file__), "..")
TEX = os.path.join(ROOT, "forge-1.20.1/src/main/resources/assets/netheritesupremo/textures/entity/")
JSN = os.path.join(ROOT, "forge-1.20.1/src/main/resources/assets/netheritesupremo/parasite_models/")
os.makedirs(JSN, exist_ok=True)
FLESH = (128, 22, 34)
DARK = (28, 22, 26)
BONE = (206, 196, 172)


class M:
    def __init__(s, name, seed, skin, flesh=FLESH, dark=DARK, bone=BONE, scale=1.0, shadow=0.6, chitin=None, metal=None):
        s.name, s.seed, s.scale, s.shadow = name, seed, scale, shadow
        s.col = {"skin": skin, "flesh": flesh, "dark": dark, "bone": bone, "tooth": (234, 228, 206), "eye": (255, 44, 30),
                 "blood": (104, 10, 18), "chitin": chitin or tuple(int(c * 0.45) for c in skin), "metal": metal or (96, 98, 104)}
        s.parts = {}
        s.order = []
        s.r = random.Random(seed)
        s.glowcol = (255, 70, 40)  # 1.97.0: cor do brilho (OVNIs/aliens usam outras)
        s.lined = set()  # tipos pintados com linhas de painel
        s.var = {}  # variacao de ruido por tipo extra
        s.custom = {}  # 1.98.0: pintores proprios por tipo: fn(put, x0, y0, w, h, rnd, base)
        s.glowkinds = set()  # 1.98.0: tipos extras que brilham (pintados com a propria cor no mapa de brilho)

    def part(s, n, parent=None, pose=(0, 0, 0, 0, 0, 0), boxes=None, anim=None):
        assert n not in s.parts, n
        s.parts[n] = {"n": n, "p": parent, "pose": list(pose), "boxes": list(boxes or []), "anim": list(anim or [])}
        s.order.append(n)
        return n

    def box(s, n, x, y, z, w, h, d, kind="skin"):
        s.parts[n]["boxes"].append((x, y, z, w, h, d, kind))

    def anim(s, n, *a):
        s.parts[n]["anim"].append(list(a))

    # ---- empacotamento de UV + pintura
    def _pack(s, size):
        W, H = size
        boxes = [(n, i, b) for n in s.order for i, b in enumerate(s.parts[n]["boxes"])]
        foot = lambda b: (math.ceil(2 * b[5] + 2 * b[3]), math.ceil(b[5] + b[4]))
        uv = {}
        x = y = rowh = 0
        for n, i, b in sorted(boxes, key=lambda t: -foot(t[2])[1]):
            fw, fh = foot(b)
            if fw > W:
                return None
            if x + fw > W:
                x = 0; y += rowh; rowh = 0
            uv[(n, i)] = (x, y)
            x += fw; rowh = max(rowh, fh)
        if y + rowh > H:
            return None
        return uv

    def _paint(s, uv, size, phase, glow=False):
        W, H = size
        rnd = random.Random(s.seed * 7 + phase)
        img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        px = img.load()
        p = (0.0, 0.3, 0.6)[phase]

        def put(xx, yy, c, a=255):
            if 0 <= xx < W and 0 <= yy < H:
                px[xx, yy] = (max(0, min(255, int(c[0]))), max(0, min(255, int(c[1]))), max(0, min(255, int(c[2]))), a)

        def face(x0, y0, w, h, kind, fname):
            base = s.col[kind]
            if glow:
                if kind == "eye":
                    for j in range(h):
                        for i in range(w):
                            put(x0 + i, y0 + j, (s.glowcol[0], s.glowcol[1] + rnd.randint(-20, 20), s.glowcol[2]))
                elif kind in s.glowkinds:
                    for j in range(h):
                        for i in range(w):
                            put(x0 + i, y0 + j, s.col[kind])
                return
            if kind in s.custom:
                s.custom[kind](put, x0, y0, w, h, rnd, base)
                return
            if kind == "skin":
                base = tuple(base[k] * (1 - p) + s.col["flesh"][k] * p for k in range(3))
            var = {"skin": 12, "flesh": 16, "dark": 6, "bone": 12, "chitin": 9, "metal": 8, "blood": 10}.get(kind, s.var.get(kind, 4))
            for j in range(h):
                for i in range(w):
                    n = rnd.randint(-var, var)
                    sh = 0.78 if (i in (0, w - 1) or j in (0, h - 1)) and kind not in ("eye", "tooth") else 1.0
                    put(x0 + i, y0 + j, [(base[k] + n) * sh for k in range(3)])
            if kind == "skin":
                for _ in range(int(w * h * (0.02 + 0.10 * p))):
                    put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), s.col["flesh"] if rnd.random() < 0.7 else s.col["blood"])
                if rnd.random() < 0.5 + p:
                    vx = rnd.randrange(w)
                    for j in range(h):
                        put(x0 + (vx + (j // 3) % 2) % w, y0 + j, s.col["blood"])
            elif kind == "flesh":
                for _ in range(max(1, w * h // 9)):
                    put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), (190, 70, 72) if rnd.random() < 0.5 else (70, 8, 14))
            elif kind == "bone":
                for _ in range(max(1, w * h // 14)):
                    put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), (132, 120, 98))
            elif kind == "dark":
                for _ in range(max(1, w * h // 16)):
                    put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), (66, 60, 70))
            elif kind == "metal" or kind in s.lined:
                for j in range(h):
                    if j % 4 == 0:
                        for i in range(w):
                            put(x0 + i, y0 + j, (60, 62, 68))
            if p > 0 and kind in ("skin", "bone", "metal", "chitin") and rnd.random() < 0.6 * p + 0.1:
                for _ in range(max(1, int((w + h) * p))):
                    put(x0 + rnd.randrange(w), y0 + rnd.randrange(h), s.col["blood"])

        for (n, i), (u, v) in uv.items():
            b = s.parts[n]["boxes"][i]
            w, h, d, kind = math.ceil(b[3]), math.ceil(b[4]), math.ceil(b[5]), b[6]
            face(u + d, v, w, d, kind, "top"); face(u + d + w, v, w, d, kind, "bottom")
            face(u, v + d, d, h, kind, "r"); face(u + d, v + d, w, h, kind, "front")
            face(u + d + w, v + d, d, h, kind, "l"); face(u + 2 * d + w, v + d, w, h, kind, "back")
        return img

    def export(s, phases=3, sizes=None):
        uv = None
        for size in sizes or [(64, 64), (128, 64), (128, 128), (128, 256), (256, 256), (256, 512)]:
            uv = s._pack(size)
            if uv:
                break
        assert uv, s.name
        for ph in range(phases):
            s._paint(uv, size, ph).save(TEX + "pm_%s%s.png" % (s.name, "" if ph == 0 else "_%d" % (ph + 1)))
        s._paint(uv, size, 0, glow=True).save(TEX + "pm_%s_glow.png" % s.name)
        parts = []
        for n in s.order:
            pt = s.parts[n]
            parts.append({"n": n, "p": pt["p"], "pose": [round(v, 4) for v in pt["pose"]],
                          "boxes": [[uv[(n, i)][0], uv[(n, i)][1]] + [round(float(v), 3) for v in b[:6]] for i, b in enumerate(pt["boxes"])],
                          "anim": pt["anim"]})
        json.dump({"w": size[0], "h": size[1], "scale": s.scale, "shadow": s.shadow, "parts": parts}, open(JSN + s.name + ".json", "w"), separators=(",", ":"))
        return size

    # ---- previa 3D (painter)
    def _world(s, n, pt):
        P = s.parts[n]
        x, y, z, rx, ry, rz = P["pose"]
        cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
        Rx = [[1, 0, 0], [0, cx, -sx], [0, sx, cx]]; Ry = [[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]; Rz = [[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]
        mm = lambda A, B: [[sum(A[i][k] * B[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
        R = mm(Rz, mm(Ry, Rx))
        q = [sum(R[i][k] * pt[k] for k in range(3)) + (x, y, z)[i] for i in range(3)]
        return s._world(P["p"], q) if P["p"] else q

    def preview_polys(s):
        polys = []
        for n in s.order:
            for b in s.parts[n]["boxes"]:
                x, y, z, w, h, d, kind = b
                v = [[s._world(n, (x + i * w, y + j * h, z + k * d)) for k in (0, 1) for j in (0, 1)] for i in (0, 1)]
                c = [s._world(n, (x + i * w, y + j * h, z + k * d)) for i in (0, 1) for j in (0, 1) for k in (0, 1)]
                polys.append((c, kind))
        return polys


def render(models, path, cols=5, cell=300, yaw=35, pitch=18, bg=(34, 38, 34), both=False):
    rows = (len(models) + cols - 1) // cols
    img = Image.new("RGB", (cols * cell, rows * cell), bg)
    dr = ImageDraw.Draw(img)
    faces = [((0, 1, 3, 2), (-1, 0, 0)), ((4, 5, 7, 6), (1, 0, 0)), ((0, 1, 5, 4), (0, -1, 0)), ((2, 3, 7, 6), (0, 1, 0)),
             ((0, 2, 6, 4), (0, 0, -1)), ((1, 3, 7, 5), (0, 0, 1))]
    # indices: c[i*4 + j*2 + k]
    fidx = [((0, 1, 3, 2), (0, 0, -1)), ((4, 5, 7, 6), (0, 0, 1)), ((0, 1, 5, 4), (0, -1, 0)), ((2, 3, 7, 6), (0, 1, 0)),
            ((0, 2, 6, 4), (-1, 0, 0)), ((1, 3, 7, 5), (1, 0, 0))]
    # reindex: c order = i(x) j(y) k(z) -> idx = i*4 + j*2 + k
    fidx = [((0, 1, 3, 2), (0, 0, -1)) if False else f for f in []]
    F = [((0, 2, 6, 4), (-1, 0, 0)), ((1, 3, 7, 5), (1, 0, 0)), ((0, 1, 5, 4), (0, -1, 0)), ((2, 3, 7, 6), (0, 1, 0)),
         ((0, 1, 3, 2), (0, 0, -1)), ((4, 5, 7, 6), (0, 0, 1))]
    ya, pa = math.radians(yaw), math.radians(pitch)
    for mi, m in enumerate(models):
        polys = m.preview_polys()
        allv = [p for c, _ in polys for p in c]

        def proj(p):
            x, y, z = p
            x1 = x * math.cos(ya) + z * math.sin(ya)
            z1 = -x * math.sin(ya) + z * math.cos(ya)
            y1 = y * math.cos(pa) - z1 * math.sin(pa)
            z2 = y * math.sin(pa) + z1 * math.cos(pa)
            return x1, y1, z2

        pv = [proj(p) for p in allv]
        minx, maxx = min(p[0] for p in pv), max(p[0] for p in pv)
        miny, maxy = min(p[1] for p in pv), max(p[1] for p in pv)
        sc = (cell - 40) / max(maxx - minx, maxy - miny, 1)
        ox = mi % cols * cell + cell / 2 - (minx + maxx) / 2 * sc
        oy = mi // cols * cell + cell / 2 - (miny + maxy) / 2 * sc + 6
        items = []
        for c, kind in polys:
            pc = [proj(p) for p in c]
            for idxs, nrm in F:
                nx, ny, nz = nrm
                # normal aproximada no mundo (sem rotacao da parte): usa vetor entre vertices
                a, b, cc = c[idxs[0]], c[idxs[1]], c[idxs[3]]
                u = [b[i] - a[i] for i in range(3)]; v = [cc[i] - a[i] for i in range(3)]
                nn = [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]
                ln = math.sqrt(sum(t * t for t in nn)) or 1
                nn = [t / ln for t in nn]
                cen = [sum(c[i][k] for i in idxs) / 4 for k in range(3)]
                mid = [sum(p[k] for p in c) / 8 for k in range(3)]
                if sum(nn[k] * (cen[k] - mid[k]) for k in range(3)) < 0:
                    nn = [-t for t in nn]
                # normal em espaco de camera
                cn = proj(tuple(nn))
                cz0 = proj((0, 0, 0))
                nz = cn[2] - cz0[2]
                if nz > 0.02:  # de costas
                    continue
                light = 0.55 + 0.45 * max(0.0, -(cn[1] - cz0[1]) * 0.5 - nz * 0.6 + 0.2)
                depth = sum(pc[i][2] for i in idxs) / 4
                items.append((depth, [(pc[i][0] * sc + ox, pc[i][1] * sc + oy) for i in idxs], m.col[kind], light))
        for depth, pts, col, light in sorted(items, key=lambda t: -t[0]):
            dr.polygon(pts, fill=tuple(int(c * light) for c in col), outline=(10, 10, 10))
        dr.text((mi % cols * cell + 8, mi // cols * cell + 6), m.name, fill=(230, 230, 230))
    img.save(path)
