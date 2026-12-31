"""Texturas, modelos, loot, tags, receitas, worldgen e lang da 1.94.0: rios de limao, petroleo, oceano primordial, submarino (IA)."""
import json, math, os, random
from PIL import Image, ImageDraw
RS = "forge-1.20.1/src/main/resources/"
A = RS + "assets/netheritesupremo/"
D = RS + "data/netheritesupremo/"
rnd = random.Random(1940)
def wj(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); open(p, "w", encoding="utf-8").write(json.dumps(o, indent=2, ensure_ascii=False))
T = A + "textures/block/"
TI = A + "textures/item/"

# ---------------------------------------------------------------- bloco: pedra primordial
im = Image.new("RGBA", (16, 16)); px = im.load()
for y in range(16):
    for x in range(16):
        v = rnd.randint(-10, 10); px[x, y] = (150 + v, 180 + v, 198 + v, 255)
for _ in range(26):
    px[rnd.randrange(16), rnd.randrange(16)] = (214, 236, 244, 255)
for _ in range(22):
    px[rnd.randrange(16), rnd.randrange(16)] = (104, 134, 154, 255)
x, y = 5, 0
for _ in range(12):
    px[x % 16, y % 16] = (92, 120, 140, 255); y += 1; x += rnd.choice((-1, 0, 1))
im.save(T + "primordial_stone.png")

# ---------------------------------------------------------------- fluidos (animados 16x256)
def fluid_tex(name, base, alpha, wave, frametime, flow):
    im = Image.new("RGBA", (16, 256)); px = im.load()
    for f in range(16):
        for y in range(16):
            for x in range(16):
                ph = f / 16.0 * 2 * math.pi
                if flow:
                    v = math.sin((y * 0.55 - f * 0.4) + x * 0.35) * 0.5 + math.sin(x * 0.9 + y * 0.2 + ph) * 0.3
                else:
                    v = math.sin(x * 0.7 + y * 0.45 + ph) * 0.5 + math.sin(x * 0.3 - y * 0.8 + ph) * 0.4
                k = 1.0 + v * wave
                px[x, f * 16 + y] = tuple(max(0, min(255, int(c * k))) for c in base) + (alpha,)
    im.save(T + name + ".png")
    wj(T + name + ".png.mcmeta", {"animation": {"frametime": frametime, "interpolate": True}})
FLUIDS = {"lemon_juice": ((250, 226, 70), 200, 0.12, 2), "lime_juice": ((120, 208, 62), 200, 0.12, 2),
          "primordial_water": ((150, 222, 252), 190, 0.10, 2), "petroleum": ((26, 22, 26), 255, 0.5, 6)}
for n, (base, alpha, wave, ft) in FLUIDS.items():
    fluid_tex(n + "_still", base, alpha, wave, ft, False)
    fluid_tex(n + "_flow", base, alpha, wave, ft, True)
    wj(A + f"blockstates/{n}.json", {"variants": {"": {"model": f"netheritesupremo:block/{n}"}}})
    wj(A + f"models/block/{n}.json", {"textures": {"particle": f"netheritesupremo:block/{n}_still"}})

# ---------------------------------------------------------------- baldes
def bucket(fill, fish=None):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.polygon([(3, 3), (12, 3), (11, 14), (4, 14)], fill=(176, 176, 184, 255), outline=(96, 96, 104, 255))
    d.line([(3, 3), (12, 3)], fill=(220, 220, 228, 255))
    if fill:
        d.polygon([(4, 5), (11, 5), (11, 8), (4, 8)], fill=fill + (255,))
        d.line([(4, 5), (11, 5)], fill=tuple(min(255, c + 40) for c in fill) + (255,))
    if fish:
        d.ellipse([5, 6, 10, 9], fill=fish + (255,)); d.polygon([(10, 7), (12, 5), (12, 10)], fill=fish + (255,)); im.putpixel((6, 7), (20, 20, 20, 255))
    d.arc([2, 0, 13, 6], 190, 350, fill=(96, 96, 104, 255))
    return im
bucket((250, 226, 70)).save(TI + "lemon_juice_bucket.png")
bucket((120, 208, 62)).save(TI + "lime_juice_bucket.png")
bucket((150, 222, 252)).save(TI + "primordial_water_bucket.png")
bucket((30, 26, 30)).save(TI + "petroleum_bucket.png")
bucket((250, 226, 70), (250, 226, 52)).save(TI + "lemon_fish_bucket.png")
bucket((120, 208, 62), (96, 190, 50)).save(TI + "lime_fish_bucket.png")
for n in ("lemon_juice", "lime_juice", "primordial_water", "petroleum", "lemon_fish", "lime_fish"):
    wj(A + f"models/item/{n}_bucket.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"netheritesupremo:item/{n}_bucket"}})

# ---------------------------------------------------------------- limao taiti (lima) e submarino (icones)
it = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(it)
d.ellipse([3, 4, 12, 12], fill=(112, 196, 64, 255), outline=(52, 120, 32, 255))
d.ellipse([5, 6, 8, 8], fill=(156, 222, 104, 255))
d.line([7, 4, 8, 2], fill=(90, 70, 36, 255)); d.polygon([(8, 2), (12, 1), (11, 4)], fill=(50, 150, 40, 255))
it.save(TI + "lime.png")
sb = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(sb)
d.ellipse([1, 6, 13, 13], fill=(234, 182, 34, 255), outline=(130, 92, 16, 255))
d.ellipse([5, 3, 10, 8], fill=(170, 220, 244, 255), outline=(70, 104, 124, 255))
d.rectangle([13, 8, 14, 11], fill=(92, 92, 100, 255)); d.point((3, 9), fill=(255, 250, 200, 255)); d.line([(2, 11), (11, 11)], fill=(150, 108, 18, 255))
sb.save(TI + "submarine.png")
wj(A + "models/item/lime.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "netheritesupremo:item/lime"}})
wj(A + "models/item/submarine.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "netheritesupremo:item/submarine"}})
wj(A + "models/block/primordial_stone.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "netheritesupremo:block/primordial_stone"}})
wj(A + "blockstates/primordial_stone.json", {"variants": {"": {"model": "netheritesupremo:block/primordial_stone"}}})
wj(A + "models/item/primordial_stone.json", {"parent": "netheritesupremo:block/primordial_stone"})
for n in ("lime_monster", "lemon_monster", "omnidens", "lemon_fish", "lime_fish"):
    wj(A + f"models/item/{n}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})

# ---------------------------------------------------------------- loot
def item(name, lo, hi, chance=None):
    e = {"type": "minecraft:item", "name": name, "functions": [{"function": "minecraft:set_count", "count": {"min": lo, "max": hi}}]}
    pool = {"rolls": 1, "bonus_rolls": 0, "entries": [e]}
    if chance: pool["conditions"] = [{"condition": "minecraft:random_chance", "chance": chance}]
    return pool
def ent(n, pools): wj(D + f"loot_tables/entities/{n}.json", {"type": "minecraft:entity", "pools": pools})
ent("lime_monster", [item("netheritesupremo:lime", 1, 3), item("minecraft:bone", 0, 2), item("netheritesupremo:lemon", 0, 1, 0.5)])
ent("lemon_monster", [item("netheritesupremo:lemon", 1, 3), item("netheritesupremo:lime", 0, 1, 0.4), item("minecraft:bone", 0, 1, 0.5)])
ent("lemon_fish", [item("netheritesupremo:lemon", 0, 1, 0.5), item("minecraft:bone_meal", 0, 1, 0.3)])
ent("lime_fish", [item("netheritesupremo:lime", 0, 1, 0.5), item("minecraft:bone_meal", 0, 1, 0.3)])
ent("omnidens", [item("minecraft:bone_meal", 1, 2), item("minecraft:prismarine_shard", 0, 1, 0.3)])
ent("submarine", [item("netheritesupremo:submarine", 1, 1)])
wj(D + "loot_tables/blocks/primordial_stone.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:survives_explosion"}],
    "entries": [{"type": "minecraft:item", "name": "netheritesupremo:primordial_stone"}]}]})
silk = {"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}
shears = {"condition": "minecraft:match_tool", "predicate": {"items": ["minecraft:shears"]}}
either = {"condition": "minecraft:any_of", "terms": [shears, silk]}
fruit = lambda n: {"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:inverted", "term": either}, {"condition": "minecraft:random_chance", "chance": 0.12}],
                   "entries": [{"type": "minecraft:item", "name": f"netheritesupremo:{n}"}]}
wj(D + "loot_tables/blocks/lemon_leaves.json", {"type": "minecraft:block", "pools": [
    {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": "netheritesupremo:lemon_leaves", "conditions": [either]},
        {"type": "minecraft:item", "name": "netheritesupremo:lemon_sapling", "conditions": [{"condition": "minecraft:survives_explosion"}, {"condition": "minecraft:random_chance", "chance": 0.06}]}]}]},
    fruit("lemon"), fruit("lime")]})

# ---------------------------------------------------------------- tags
def addtag(path, vals):
    j = json.load(open(path)); j["values"] += [v for v in vals if v not in j["values"]]; wj(path, j)
addtag(RS + "data/minecraft/tags/blocks/mineable/pickaxe.json", ["netheritesupremo:primordial_stone"])
wj(RS + "data/minecraft/tags/fluids/water.json", {"replace": False, "values": [
    "netheritesupremo:lemon_juice", "netheritesupremo:flowing_lemon_juice", "netheritesupremo:lime_juice", "netheritesupremo:flowing_lime_juice",
    "netheritesupremo:primordial_water", "netheritesupremo:flowing_primordial_water"]})
wj(D + "tags/blocks/lemon_edible.json", {"replace": False, "values": [
    "netheritesupremo:lemon_stone", "netheritesupremo:lime_stone", "netheritesupremo:lemon_ore", "netheritesupremo:lemon_leaves", "netheritesupremo:lemon_sapling"]})

# ---------------------------------------------------------------- receita do submarino
wj(D + "recipes/submarine.json", {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["IGI", "IFI", "IBI"],
    "key": {"I": {"item": "minecraft:iron_ingot"}, "G": {"item": "minecraft:glass"}, "F": {"item": "minecraft:furnace"}, "B": {"item": "minecraft:iron_block"}},
    "result": {"item": "netheritesupremo:submarine"}})

# ---------------------------------------------------------------- worldgen: petroleo e omnidens
wj(D + "worldgen/configured_feature/petroleum.json", {"type": "netheritesupremo:petroleum", "config": {}})
wj(D + "worldgen/placed_feature/petroleum.json", {"feature": "netheritesupremo:petroleum", "placement": [
    {"type": "minecraft:rarity_filter", "chance": 40}, {"type": "minecraft:in_square"}, {"type": "minecraft:biome"}]})
wj(D + "forge/biome_modifier/add_petroleum.json", {"type": "forge:add_features", "biomes": "#minecraft:is_overworld", "features": "netheritesupremo:petroleum", "step": "underground_decoration"})
wj(D + "forge/biome_modifier/add_omnidens_ocean.json", {"type": "forge:add_spawns", "biomes": "#minecraft:is_ocean",
    "spawners": {"type": "netheritesupremo:omnidens", "weight": 6, "minCount": 1, "maxCount": 3}})
wj(D + "forge/biome_modifier/add_omnidens_beach.json", {"type": "forge:add_spawns", "biomes": "#minecraft:is_beach",
    "spawners": {"type": "netheritesupremo:omnidens", "weight": 12, "minCount": 1, "maxCount": 3}})

# ---------------------------------------------------------------- lang
def lang(f, d):
    p = A + "lang/" + f; s = open(p, encoding="utf-8").read().rstrip(); s = s[:-1].rstrip() + ",\n" + ",\n".join(f"  {json.dumps(k)}: {json.dumps(v, ensure_ascii=False)}" for k, v in d.items()) + "\n}\n"
    open(p, "w", encoding="utf-8").write(s)
def L(pt, en):
    return pt, en
rows = {
 "block.netheritesupremo.primordial_stone": ("Pedra Primordial", "Primordial Stone"),
 "block.netheritesupremo.lemon_juice": ("Suco de Limão", "Lemon Juice"),
 "block.netheritesupremo.lime_juice": ("Suco de Limão Taiti", "Lime Juice"),
 "block.netheritesupremo.primordial_water": ("Água Primordial", "Primordial Water"),
 "block.netheritesupremo.petroleum": ("Petróleo", "Petroleum"),
 "fluid_type.netheritesupremo.lemon_juice": ("Suco de Limão", "Lemon Juice"),
 "fluid_type.netheritesupremo.lime_juice": ("Suco de Limão Taiti", "Lime Juice"),
 "fluid_type.netheritesupremo.primordial_water": ("Água Primordial", "Primordial Water"),
 "fluid_type.netheritesupremo.petroleum": ("Petróleo", "Petroleum"),
 "item.netheritesupremo.lemon_juice_bucket": ("Balde de Suco de Limão", "Lemon Juice Bucket"),
 "item.netheritesupremo.lime_juice_bucket": ("Balde de Suco de Limão Taiti", "Lime Juice Bucket"),
 "item.netheritesupremo.primordial_water_bucket": ("Balde de Água Primordial", "Primordial Water Bucket"),
 "item.netheritesupremo.petroleum_bucket": ("Balde de Petróleo", "Petroleum Bucket"),
 "item.netheritesupremo.lemon_fish_bucket": ("Balde com Peixe-Limão", "Bucket of Lemon Fish"),
 "item.netheritesupremo.lime_fish_bucket": ("Balde com Peixe-Lima", "Bucket of Lime Fish"),
 "item.netheritesupremo.lime": ("Limão Taiti", "Lime"),
 "item.netheritesupremo.submarine": ("Submarino", "Submarine"),
 "entity.netheritesupremo.lime_monster": ("Lime Monster", "Lime Monster"),
 "entity.netheritesupremo.lemon_monster": ("Lemon Monster", "Lemon Monster"),
 "entity.netheritesupremo.lemon_fish": ("Peixe-Limão", "Lemon Fish"),
 "entity.netheritesupremo.lime_fish": ("Peixe-Lima", "Lime Fish"),
 "entity.netheritesupremo.omnidens": ("Omnidens", "Omnidens"),
 "entity.netheritesupremo.submarine": ("Submarino", "Submarine"),
 "item.netheritesupremo.lime_monster_spawn_egg": ("Ovo de Geração do Lime Monster", "Lime Monster Spawn Egg"),
 "item.netheritesupremo.lemon_monster_spawn_egg": ("Ovo de Geração do Lemon Monster", "Lemon Monster Spawn Egg"),
 "item.netheritesupremo.lemon_fish_spawn_egg": ("Ovo de Geração do Peixe-Limão", "Lemon Fish Spawn Egg"),
 "item.netheritesupremo.lime_fish_spawn_egg": ("Ovo de Geração do Peixe-Lima", "Lime Fish Spawn Egg"),
 "item.netheritesupremo.omnidens_spawn_egg": ("Ovo de Geração do Omnidens", "Omnidens Spawn Egg"),
 "message.netheritesupremo.cave_primordial": ("Você entrou no Oceano Primordial", "You entered the Primordial Ocean"),
 "message.netheritesupremo.submarine_fuel": ("Combustível do submarino: %s%%", "Submarine fuel: %s%%"),
 "message.netheritesupremo.submarine_empty": ("O submarino está sem combustível! Use um balde de petróleo.", "The submarine is out of fuel! Use a petroleum bucket."),
 "subtitles.netheritesupremo.lemonling.ambient": ("Limãozinho faz barulho", "Lemonling chatters"),
 "subtitles.netheritesupremo.lemonling.hurt": ("Limãozinho se machuca", "Lemonling hurts"),
 "subtitles.netheritesupremo.lemonling.death": ("Limãozinho morre", "Lemonling dies"),
 "entity.netheritesupremo.lemon_creature": ("Limãozinho (Lemonling)", "Lemonling"),
}
lang("pt_br.json", {k: v[0] for k, v in rows.items() if k != "entity.netheritesupremo.lemon_creature"})
lang("en_us.json", {k: v[1] for k, v in rows.items() if k != "entity.netheritesupremo.lemon_creature"})
# renomeia o display do limaozinho (chave ja existente)
for f, i in (("pt_br.json", 0), ("en_us.json", 1)):
    p = A + "lang/" + f; j = json.load(open(p, encoding="utf-8")); j["entity.netheritesupremo.lemon_creature"] = rows["entity.netheritesupremo.lemon_creature"][i]
    wj(p, j)
print("ok")
