"""Gera as texturas da 1.91.0 (tribo, ciclope, itens, jetpack). Tudo desenhado proceduralmente (IA)."""
from PIL import Image, ImageDraw
import random, os
R = "forge-1.20.1/src/main/resources/assets/netheritesupremo/textures"
rnd = random.Random(191)

def noise(img, box, base, var):
    px = img.load()
    x0, y0, x1, y1 = box
    for y in range(y0, y1):
        for x in range(x0, x1):
            v = rnd.randint(-var, var)
            px[x, y] = tuple(max(0, min(255, c + v)) for c in base) + (255,)

def fill(img, box, col):
    ImageDraw.Draw(img).rectangle([box[0], box[1], box[2] - 1, box[3] - 1], fill=col)

def humanoid(path, skin, shirt, pants, hair, extra=None):
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    # cabeca 0,0 ; corpo 16,16 ; braco dir 40,16 ; perna dir 0,16 ; braco esq 32,48 ; perna esq 16,48
    for box, col in [((0, 0, 32, 16), skin), ((16, 16, 40, 32), shirt), ((40, 16, 56, 32), skin),
                     ((0, 16, 16, 32), pants), ((32, 48, 48, 64), skin), ((16, 48, 32, 64), pants)]:
        noise(img, box, col, 8)
    fill(img, (8, 0, 24, 8), hair)          # topo/cabelo
    fill(img, (8, 8, 24, 10), hair)         # franja
    d = ImageDraw.Draw(img)
    d.rectangle([10, 12, 11, 13], fill=(255, 255, 255, 255)); d.rectangle([12, 12, 12, 13], fill=(30, 30, 30, 255))
    d.rectangle([20, 12, 21, 13], fill=(255, 255, 255, 255)); d.rectangle([19, 12, 19, 13], fill=(30, 30, 30, 255))
    d.rectangle([14, 14, 17, 14], fill=(110, 60, 40, 255))  # boca
    # pintura de guerra
    d.line([8, 10, 12, 10], fill=(200, 40, 30, 255)); d.line([19, 10, 23, 10], fill=(200, 40, 30, 255))
    if extra:
        extra(img, d)
    img.save(path)

def chief_extra(img, d):
    # coroa de penas na camada do chapeu (32,0)
    cols = [(220, 40, 40), (240, 200, 40), (40, 160, 220), (60, 190, 80), (220, 40, 40)]
    for i, c in enumerate(cols):
        x = 40 + i * 3
        d.rectangle([x, 8, x + 1, 15], fill=c + (255,))
        d.rectangle([x, 0, x + 1, 7], fill=c + (255,))
    d.rectangle([32, 8, 63, 9], fill=(120, 70, 30, 255))   # faixa
    for x in range(32, 64, 2):
        d.point((x, 8), fill=(200, 160, 60, 255))
    # colar no peito
    for x in range(20, 36, 2):
        d.point((x, 17), fill=(240, 230, 200, 255)); d.point((x, 18), fill=(200, 60, 40, 255))
    d.rectangle([16, 28, 39, 29], fill=(120, 70, 30, 255))  # cinto

def member_extra(img, d):
    d.rectangle([16, 28, 39, 29], fill=(90, 60, 30, 255))
    d.rectangle([32, 8, 63, 9], fill=(150, 100, 50, 255))

humanoid(f"{R}/entity/tribe_chief.png", (150, 100, 70), (130, 80, 40), (90, 60, 30), (40, 25, 15), chief_extra)
humanoid(f"{R}/entity/tribe_member.png", (165, 115, 80), (100, 120, 70), (110, 85, 55), (50, 35, 20), member_extra)

# esqueleto ciclope 64x32 (layout de esqueleto vanilla)
img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
for box in [(0, 0, 32, 16), (16, 16, 40, 32), (40, 16, 56, 32), (0, 16, 16, 32)]:
    noise(img, box, (205, 205, 190), 14)
d = ImageDraw.Draw(img)
# olho unico grande no meio do rosto (frente da cabeca: x8-16,y8-16)
d.rectangle([10, 9, 13, 13], fill=(250, 250, 240, 255))
d.rectangle([11, 10, 12, 12], fill=(220, 30, 20, 255)); d.point((11, 11), fill=(0, 0, 0, 255))
d.rectangle([10, 14, 13, 15], fill=(40, 40, 35, 255))  # dentes/boca
for x in range(16, 40, 3):  # costelas
    d.line([x, 20, x + 1, 20], fill=(60, 60, 55, 255)); d.line([x, 23, x + 1, 23], fill=(60, 60, 55, 255)); d.line([x, 26, x + 1, 26], fill=(60, 60, 55, 255))
img.save(f"{R}/entity/cyclops_skeleton.png")

def icon(path, size, draw):
    im = Image.new("RGBA", (size, size), (0, 0, 0, 0)); draw(ImageDraw.Draw(im)); im.save(path)

def staff(d):
    for i in range(14):
        d.point((2 + i, 13 - i), fill=(110, 70, 30, 255)); d.point((3 + i, 13 - i), fill=(80, 50, 20, 255))
    d.ellipse([9, 0, 14, 5], fill=(60, 200, 90, 255), outline=(20, 110, 50, 255))
    d.point((11, 2), fill=(220, 255, 220, 255))
    d.line([8, 6, 10, 4], fill=(230, 210, 120, 255))
icon(f"{R}/item/tribe_staff.png", 16, staff)

def eye(d):
    d.ellipse([2, 3, 13, 12], fill=(245, 245, 235, 255), outline=(150, 150, 140, 255))
    d.ellipse([5, 5, 10, 10], fill=(220, 30, 20, 255)); d.ellipse([7, 7, 8, 8], fill=(0, 0, 0, 255))
    d.line([4, 11, 6, 12], fill=(200, 60, 60, 255)); d.line([10, 4, 12, 5], fill=(200, 60, 60, 255))
icon(f"{R}/item/cyclops_eye.png", 16, eye)

def venom(d):
    d.rectangle([6, 1, 9, 3], fill=(120, 80, 40, 255))
    d.rectangle([4, 4, 11, 14], fill=(130, 40, 200, 255), outline=(70, 20, 110, 255))
    d.rectangle([5, 8, 10, 13], fill=(180, 80, 240, 255))
    d.point((6, 6), fill=(230, 200, 255, 255))
icon(f"{R}/item/scorpion_venom.png", 16, venom)

def jet(d):
    d.rectangle([4, 2, 11, 14], fill=(150, 150, 160, 255), outline=(70, 70, 80, 255))
    d.rectangle([1, 4, 3, 12], fill=(200, 40, 30, 255), outline=(100, 20, 20, 255))
    d.rectangle([12, 4, 14, 12], fill=(200, 40, 30, 255), outline=(100, 20, 20, 255))
    d.rectangle([6, 6, 9, 9], fill=(230, 60, 40, 255))
    d.point((2, 14), fill=(255, 190, 40, 255)); d.point((13, 14), fill=(255, 190, 40, 255)); d.point((2, 15), fill=(255, 120, 20, 255)); d.point((13, 15), fill=(255, 120, 20, 255))
icon(f"{R}/item/jetpack.png", 16, jet)

def eff(d):
    d.ellipse([2, 2, 15, 15], fill=(110, 30, 170, 255), outline=(50, 10, 90, 255))
    d.line([9, 4, 9, 8], fill=(220, 160, 255, 255)); d.line([7, 8, 11, 8], fill=(220, 160, 255, 255)); d.line([9, 8, 12, 12], fill=(220, 160, 255, 255))
os.makedirs(f"{R}/mob_effect", exist_ok=True)
icon(f"{R}/mob_effect/scorpion_venom.png", 18, eff)

# camada de armadura do jetpack 64x32 (corpo em 16,16; bracos em 40,16)
img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
noise(img, (16, 16, 40, 32), (170, 170, 180), 10)
noise(img, (40, 16, 56, 32), (150, 150, 160), 10)
d = ImageDraw.Draw(img)
# costas (x 32-40, y 20-32): dois tanques vermelhos e bocais
d.rectangle([33, 20, 35, 29], fill=(200, 40, 30, 255), outline=(100, 20, 20, 255))
d.rectangle([37, 20, 39, 29], fill=(200, 40, 30, 255), outline=(100, 20, 20, 255))
d.rectangle([33, 30, 35, 31], fill=(60, 60, 65, 255)); d.rectangle([37, 30, 39, 31], fill=(60, 60, 65, 255))
d.rectangle([20, 22, 35, 22], fill=(90, 90, 100, 255))
img.save(f"{R}/models/armor/jetpack_layer_1.png")
print("ok")
