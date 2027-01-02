"""Modelos dos Bounty Hunters e da nave deles (1.98.0, feitos por mim/IA a partir das imagens de referencia do usuario):
alienigena cinza-azulado de padrao hexagonal, nucleo azul no peito, 5 olhos azuis, antena, mascara de respiracao, ombreiras
grandes, cinto, luvas-blindadas e pistola laser; nave em formato de ovo prateado com para-brisa azul-escuro, dois bracos
laterais com aneis propulsores azuis, antena com luz azul no topo, faixas ciano e bocais sob a barriga.
Uso (da raiz do repo): python3 tools/gerar_bounty_modelos.py [--preview]"""
import math, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from pgen_core import M, render, JSN

ALL = []
SIZES = [(256, 256), (512, 256), (512, 512), (512, 1024), (1024, 1024)]


def reg(m):
    ALL.append(m)
    return m


def hexpaint(line, s=5.0, spread=9):
    """Pintor de favos (hexagonos): cada celula tem um tom levemente diferente e as bordas ficam escuras."""
    r3 = 1.7320508

    def f(put, x0, y0, w, h, rnd, base):
        for j in range(h):
            for i in range(w):
                X, Y = x0 + i + 0.5, y0 + j + 0.5
                best = []
                cs = int(X / (1.5 * s))
                rs = int(Y / (r3 * s))
                for c in range(cs - 2, cs + 3):
                    for r in range(rs - 2, rs + 3):
                        cx = c * 1.5 * s
                        cy = r * r3 * s + (c % 2) * 0.5 * r3 * s
                        best.append(((X - cx) ** 2 + (Y - cy) ** 2, c, r))
                best.sort()
                d1, c1, r1 = best[0]
                d2 = best[1][0]
                if math.sqrt(d2) - math.sqrt(d1) < 0.9:
                    put(x0 + i, y0 + j, line)
                    continue
                tone = ((c1 * 7 + r1 * 13) % 9 - 4) * spread / 4.0
                core = 1.0 + (0.08 if d1 < (0.35 * s) ** 2 else 0.0)
                n = rnd.randint(-3, 3)
                put(x0 + i, y0 + j, [(base[k] + tone + n) * core for k in range(3)])
    return f


def glasspaint(top, bottom):
    def f(put, x0, y0, w, h, rnd, base):
        for j in range(h):
            t = j / max(1, h - 1)
            for i in range(w):
                c = [top[k] * (1 - t) + bottom[k] * t + rnd.randint(-3, 3) for k in range(3)]
                if (i + 2 * j) % 11 == 0 and j < h - 1:
                    c = [min(255, c[k] + 34) for k in range(3)]
                put(x0 + i, y0 + j, c)
    return f


# =====================================================================  BOUNTY HUNTER
bh = reg(M("bounty_hunter", 201, (112, 126, 148), dark=(28, 32, 40), metal=(120, 128, 142), bone=(168, 176, 188), scale=1.0, shadow=0.7))
bh.col.update({"hex": (112, 126, 148), "hexd": (72, 84, 106), "plate": (172, 180, 194), "tech": (40, 52, 72), "techs": (24, 30, 42), "mask": (54, 62, 78)})
bh.col["eye"] = (112, 222, 255)
bh.glowcol = (112, 222, 255)
bh.lined = {"plate", "tech"}
bh.var.update({"plate": 7, "tech": 6, "hex": 0, "hexd": 0, "mask": 5})
bh.custom["hex"] = hexpaint((60, 74, 100), s=3.6, spread=12)
bh.custom["hexd"] = hexpaint((34, 42, 60), s=3.6, spread=8)

for s, nm in ((1, "legL"), (-1, "legR")):
    bh.part(nm, None, (s * 3.3, 10, 0, 0, 0, 0), [
        (-2.4, 0, -2.5, 4.8, 7.5, 5.0, "hex"),
        (-2.2, 7.5, -2.3, 4.4, 4.0, 4.6, "hexd"),
        (-2.8, 5.4, -3.1, 5.6, 2.6, 0.9, "plate"),        # joelheira
        (-2.9, 11.2, -3.6, 5.8, 2.8, 7.2, "plate"),       # bota
        (-2.6, 0.0, -2.8, 5.2, 1.4, 5.6, "hexd"),
        (-0.4, 11.8, -3.8, 0.8, 1.4, 0.3, "eye")])
    bh.anim(nm, "swing", "x", 0.9, 0.6662, math.pi if s > 0 else 0.0)

bh.part("body", None, (0, 10, 0, 0.05, 0, 0), [
    (-6.4, -13.0, -3.6, 12.8, 6.6, 7.2, "hex"),           # peito largo
    (-5.0, -6.6, -3.0, 10.0, 4.6, 6.0, "hex"),            # cintura fina
    (-5.6, -2.2, -3.4, 11.2, 2.2, 6.8, "hexd"),           # quadril
    (-5.9, -2.9, -3.7, 11.8, 1.5, 7.4, "plate"),          # cinto
    (-1.7, -3.0, -4.2, 3.4, 2.0, 0.6, "hexd"), (-0.6, -2.4, -4.6, 1.2, 0.9, 0.4, "eye"),
    # nucleo circular no peito (octogono de caixas)
    (-3.6, -12.0, -3.85, 7.2, 5.6, 0.4, "plate"), (-2.8, -12.8, -3.85, 5.6, 7.2, 0.4, "plate"),
    (-2.6, -11.0, -4.25, 5.2, 3.6, 0.5, "eye"), (-1.8, -11.8, -4.25, 3.6, 5.2, 0.5, "eye"),
    (-0.4, -13.2, -4.0, 0.8, 1.4, 0.4, "eye"), (-0.4, -6.6, -3.7, 0.8, 3.0, 0.4, "eye"),
    (-6.2, -9.0, -3.85, 2.6, 0.6, 0.4, "eye"), (3.6, -9.0, -3.85, 2.6, 0.6, 0.4, "eye"),
    (-3.0, -14.2, -3.0, 6.0, 1.8, 6.0, "hexd"),           # gola
    (-4.6, -12.4, 3.6, 9.2, 8.0, 2.4, "plate"),           # mochila
    (-3.4, -10.6, 6.0, 6.8, 0.7, 0.4, "dark"), (-3.4, -8.6, 6.0, 6.8, 0.7, 0.4, "dark"),
    (-0.6, -11.8, 6.1, 1.2, 1.2, 0.4, "eye")])
bh.anim("body", "sway", "z", 0.015, 0.05, 0.0)

bh.part("head", "body", (0, -13.6, 0.4, 0.06, 0, 0), [
    (-1.7, -1.6, -1.7, 3.4, 3.0, 3.4, "hexd"),            # pescoco
    (-3.6, -3.4, -3.8, 7.2, 2.6, 7.6, "hex"),             # mandibula
    (-4.8, -6.0, -4.2, 9.6, 3.0, 8.4, "hex"),             # cranio (degraus = redondo)
    (-5.0, -8.4, -4.0, 10.0, 2.6, 8.0, "hex"),
    (-4.2, -10.4, -3.4, 8.4, 2.2, 6.8, "hex"),
    (-2.8, -11.6, -2.4, 5.6, 1.4, 4.8, "hexd"),
    (-4.3, -8.0, -4.55, 8.6, 4.6, 0.5, "hexd"),           # placa do rosto
    # 5 olhos azuis em cacho (dado de cinco)
    (-3.3, -7.6, -5.0, 1.7, 1.7, 0.55, "eye"), (1.6, -7.6, -5.0, 1.7, 1.7, 0.55, "eye"),
    (-0.85, -6.5, -5.05, 1.7, 1.7, 0.6, "eye"),
    (-3.3, -5.3, -5.0, 1.7, 1.7, 0.55, "eye"), (1.6, -5.3, -5.0, 1.7, 1.7, 0.55, "eye"),
    # mascara de respiracao (focinho + filtro + mangueiras)
    (-2.8, -3.6, -5.0, 5.6, 3.0, 1.6, "mask"), (-1.6, -3.2, -5.6, 3.2, 2.2, 0.6, "plate"),
    (-1.0, -2.9, -5.85, 0.5, 1.7, 0.3, "dark"), (0.5, -2.9, -5.85, 0.5, 1.7, 0.3, "dark"),
    (-4.4, -3.4, -4.0, 1.6, 2.2, 2.6, "hexd"), (2.8, -3.4, -4.0, 1.6, 2.2, 2.6, "hexd"),
    (-5.6, -6.2, -1.8, 0.8, 3.4, 3.4, "plate"), (4.8, -6.2, -1.8, 0.8, 3.4, 3.4, "plate"),
    (-4.2, -2.0, -3.4, 0.8, 5.4, 0.8, "dark"), (3.4, -2.0, -3.4, 0.8, 5.4, 0.8, "dark"),   # mangueiras
    (-3.6, -16.4, -0.6, 0.8, 5.6, 0.8, "plate"),          # antena
    (-4.0, -17.8, -1.0, 1.6, 1.6, 1.6, "eye")])
bh.anim("head", "look")

for s, nm in ((1, "armL"), (-1, "armR")):
    gun = s < 0
    bh.part(nm, "body", (s * 8.6, -11.4, 0, -0.5 if gun else -0.15, 0, -s * 0.08), [
        (-2.0, 0.8, -2.0, 4.0, 8.0, 4.0, "hex"),
        (-3.2, -2.4, -3.4, 6.4, 3.0, 6.8, "plate"),        # ombreira em degraus (redonda)
        (-4.4, -1.2, -3.8, 8.8, 3.6, 7.6, "plate"),
        (-3.6, -3.4, -3.0, 7.2, 1.2, 6.0, "hexd"),
        (-0.3, -0.6, -3.95, 0.6, 2.6, 0.4, "eye")])
    bh.anim(nm, "swing", "x", 0.6, 0.6662, 0.0 if s > 0 else math.pi)
    bh.anim(nm, "aggro", "x", -0.85 if gun else -0.3)
    bh.anim(nm, "carry", "x", -0.95)
    bh.anim(nm, "carry", "z", s * 0.32)
    fore = [(-1.8, 0, -1.8, 3.6, 3.0, 3.6, "hex"),
            (-2.9, 2.4, -2.9, 5.8, 5.6, 5.8, "plate"),         # luva-blindada do antebraco
            (-3.0, 4.6, -3.0, 6.0, 0.6, 6.0, "eye"),
            (-1.8, 8.0, -1.8, 3.6, 3.0, 3.6, "hexd")]
    if gun:
        fore += [(-1.1, 9.6, -1.5, 2.2, 7.6, 3.0, "plate"),    # pistola laser (segue o antebraco)
                 (-0.7, 17.0, -0.7, 1.4, 3.4, 1.4, "hexd"),
                 (-0.5, 20.2, -0.5, 1.0, 0.8, 1.0, "eye"),
                 (-0.3, 10.2, -1.85, 0.6, 6.2, 0.4, "eye"),
                 (-1.6, 11.6, -1.0, 0.5, 3.0, 2.0, "hexd"), (1.1, 11.6, -1.0, 0.5, 3.0, 2.0, "hexd")]
    bh.part(nm + "2", nm, (0, 8.4, 0, -0.25, 0, 0), fore)
    bh.anim(nm + "2", "carry", "x", -0.8)

bh.part("carrybox", "body", (0, -6, -9.5, 0, 0, 0), [
    (-5.5, -5.5, -5.5, 11, 11, 11, "tech"),
    (-5.9, -5.9, -5.9, 1.2, 11.8, 1.2, "plate"), (4.7, -5.9, -5.9, 1.2, 11.8, 1.2, "plate"),
    (-5.9, -5.9, 4.7, 1.2, 11.8, 1.2, "plate"), (4.7, -5.9, 4.7, 1.2, 11.8, 1.2, "plate"),
    (-5.9, -5.9, -5.9, 11.8, 1.2, 1.2, "plate"), (-5.9, 4.7, -5.9, 11.8, 1.2, 1.2, "plate"),
    (-4.0, -1.0, -5.75, 8.0, 0.9, 0.3, "eye"), (-1.6, -5.8, -1.6, 3.2, 0.3, 3.2, "eye"),
    (-3.0, 1.6, -5.75, 6.0, 2.6, 0.3, "techs"), (-2.0, -7.2, -0.6, 4.0, 1.4, 1.2, "plate")])

# =====================================================================  NAVE
sh = reg(M("bounty_ship", 202, (186, 194, 206), dark=(38, 44, 56), metal=(140, 150, 164), bone=(216, 222, 230), scale=1.0, shadow=2.0))
sh.col.update({"hull": (188, 196, 208), "hull2": (150, 160, 176), "glass": (26, 44, 104), "ring": (74, 82, 98), "cyan": (70, 240, 236), "bluering": (80, 176, 255), "trim": (104, 114, 130)})
sh.col["eye"] = (90, 190, 255)
sh.glowcol = (90, 190, 255)
sh.glowkinds = {"cyan", "bluering"}
sh.lined = {"hull", "hull2", "ring", "trim"}
sh.var.update({"hull": 6, "hull2": 6, "ring": 5, "trim": 5, "glass": 0})
sh.custom["glass"] = glasspaint((16, 28, 84), (44, 74, 150))

sh.part("body", None, (0, 0, 0, 0, 0, 0))
sh.anim("body", "sway", "z", 0.012, 0.05, 0.0)
sh.anim("body", "sway", "x", 0.008, 0.04, 1.0)
CY, RX, RY = -1.0, 24.0, 25.0
ZF, ZB, DZ = 40.0, 44.0, 4.0


def ff(zc):
    t = zc / (ZF if zc < 0 else ZB)
    return math.sqrt(max(0.12, 1 - t * t))


BANDS = [(-1.0, -0.62), (-0.62, -0.24), (-0.24, 0.24), (0.24, 0.62), (0.62, 1.0)]
slices = []
k = 0
zc = -ZF + DZ / 2
while zc < ZB:
    slices.append((k, zc))
    k += 1
    zc += DZ
for k, zc in slices:
    f = ff(zc)
    hw, hh = RX * f, RY * f
    d = DZ + 0.25
    z0 = zc - d / 2
    main = "hull2" if k % 5 == 4 else "hull"
    front = zc < -2.0
    for bi, (y0, y1) in enumerate(BANDS):
        ym = (y0 + y1) / 2
        w = hw * math.sqrt(max(0.0, 1 - ym * ym)) * (1.0 if bi == 2 else 1.02)
        kind = main
        e = 0.0
        if front and bi <= 1:
            kind = "hull2" if k % 3 == 0 else "glass"
            e = 0.3 if kind == "glass" else 0.0
        sh.box("body", -w - e, CY + y0 * hh - (e if bi == 0 else 0), z0, 2 * (w + e), (y1 - y0) * hh + (e if bi == 0 else 0), d, kind)
    if -22.0 <= zc <= 34.0:
        wc = hw * 1.0
        for yy in (CY - 4.6, CY + 2.2):
            sh.box("body", wc - 0.3, yy, z0, 1.0, 1.6, d, "cyan")
            sh.box("body", -wc - 0.7, yy, z0, 1.0, 1.6, d, "cyan")


def hull_bottom(z):
    return CY + RY * ff(z)


# antena do topo com luz azul
sh.box("body", -2.6, CY - RY * ff(14) - 0.8, 11.4, 5.2, 2.2, 5.2, "ring")
sh.box("body", -0.7, CY - RY * ff(14) - 16.0, 13.3, 1.4, 16.0, 1.4, "hull2")
sh.box("body", -1.7, CY - RY * ff(14) - 19.4, 12.3, 3.4, 3.4, 3.4, "eye")
sh.box("body", -2.6, CY - RY * ff(14) - 9.0, 12.0, 5.2, 1.0, 2.0, "trim")
# bocais sob a barriga
for (zz, xx) in ((-8.0, 9.0), (-8.0, -9.0), (20.0, 9.0), (20.0, -9.0)):
    yb = hull_bottom(zz) - 0.6
    sh.box("body", xx - 2.6, yb, zz - 2.6, 5.2, 3.0, 5.2, "ring")
    sh.box("body", xx - 1.6, yb + 3.0, zz - 1.6, 3.2, 0.8, 3.2, "eye")
sh.box("body", -5.0, hull_bottom(6.0) - 0.4, 0.0, 10.0, 1.2, 12.0, "trim")
# para-choque / luz frontal
sh.box("body", -3.0, CY + 6.0, -ZF - 0.3, 6.0, 1.6, 1.2, "cyan")

# bracos laterais com aneis propulsores
RR = 8.5
for s, nm in ((1, "L"), (-1, "R")):
    acy = CY + 4.0
    az = 8.0
    arm_in, arm_out = 19.0, 34.0
    ax0 = arm_in if s > 0 else -arm_out
    sh.part("arm" + nm, None, (0, 0, 0, 0, 0, 0))
    sh.box("arm" + nm, ax0, acy - 3.4, az - 5.0, arm_out - arm_in, 6.8, 10.0, "hull")
    sh.box("arm" + nm, ax0, acy - 4.0, az - 3.0, arm_out - arm_in, 1.2, 6.0, "hull2")
    sh.box("arm" + nm, s * 27.0 - (0 if s > 0 else 2.0), acy - 2.0, az - 4.0, 2.0, 4.0, 8.0, "trim")
    cx = s * (arm_out + RR + 1.5)
    sh.part("ring" + nm, "arm" + nm, (cx, acy, az, 0, 0, 0))
    sh.part("ringg" + nm, "ring" + nm, (0, 0, 0, 0, 0, 0))
    for i in range(8):
        a = i * math.pi / 4
        L = 2 * RR * math.tan(math.pi / 8) + 1.4
        px, py = math.cos(a) * RR, math.sin(a) * RR
        nm2 = "rs%s%d" % (nm, i)
        sh.part(nm2, "ring" + nm, (px, py, 0, 0, 0, a + math.pi / 2), [(-L / 2, -1.5, -4.0, L, 3.0, 8.0, "ring")])
        R2 = RR - 2.4
        L2 = 2 * R2 * math.tan(math.pi / 8) + 1.0
        nm3 = "rg%s%d" % (nm, i)
        sh.part(nm3, "ring" + nm, (math.cos(a) * R2, math.sin(a) * R2, 0, 0, 0, a + math.pi / 2), [(-L2 / 2, -0.8, -3.0, L2, 1.6, 6.4, "bluering")])
    sh.part("thr" + nm, "ring" + nm, (0, 0, 0, 0, 0, 0), [(-4.6, -4.6, 1.2, 9.2, 9.2, 1.0, "bluering"), (-1.3, -1.3, -3.4, 2.6, 2.6, 1.2, "eye")])

if __name__ == "__main__":
    for m in ALL:
        m.export(phases=1, sizes=SIZES)
    open(os.path.join(JSN, "_index_bounty.json"), "w").write("[" + ",".join('"%s"' % m.name for m in ALL) + "]")
    print("modelos bounty:", len(ALL))
    if "--preview" in sys.argv:
        out = os.environ.get("PREVIEW_DIR", "/tmp")
        bh.order.remove("carrybox")
        render([bh], out + "/bounty_front.png", cols=1, cell=520, yaw=0, pitch=4)
        render([bh], out + "/bounty_34.png", cols=1, cell=520, yaw=32, pitch=10)
        render([sh], out + "/ship_34.png", cols=1, cell=640, yaw=35, pitch=14)
        render([sh], out + "/ship_front.png", cols=1, cell=640, yaw=0, pitch=6)
        render([sh], out + "/ship_side.png", cols=1, cell=640, yaw=90, pitch=0)
