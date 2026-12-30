"""Texturas 16x16, modelos, loot, tags e lang dos blocos/itens das cavernas (IA)."""
import json, random, os
from PIL import Image, ImageDraw
RS = "forge-1.20.1/src/main/resources/"
A = RS + "assets/netheritesupremo/"
D = RS + "data/netheritesupremo/"
rnd = random.Random(1912)
def wj(p, o):
    os.makedirs(os.path.dirname(p), exist_ok=True); open(p, "w", encoding="utf-8").write(json.dumps(o, indent=2, ensure_ascii=False))

def stone(base, var, spots=(), crack=None):
    im = Image.new("RGBA", (16, 16)); px = im.load()
    for y in range(16):
        for x in range(16):
            v = rnd.randint(-var, var); px[x, y] = tuple(max(0, min(255, c + v)) for c in base) + (255,)
    for col, n in spots:
        for _ in range(n):
            x, y = rnd.randrange(16), rnd.randrange(16); px[x, y] = col + (255,)
    if crack:
        x, y = 3, 0
        for _ in range(14):
            px[x % 16, y % 16] = crack + (255,); y += 1; x += rnd.choice((-1, 0, 1))
    return im

T = A + "textures/block/"
stone((40, 38, 48), 7, [((20, 18, 26), 22), ((70, 66, 84), 8)], (14, 12, 18)).save(T + "horror_stone.png")
stone((232, 210, 72), 12, [((250, 236, 120), 14), ((200, 176, 40), 14)]).save(T + "lemon_stone.png")
stone((132, 196, 62), 12, [((176, 226, 96), 14), ((96, 156, 40), 14)]).save(T + "lime_stone.png")
im = stone((232, 210, 72), 12, [((200, 176, 40), 14)]); d = ImageDraw.Draw(im)
for (x, y) in [(2, 3), (9, 2), (5, 9), (11, 10), (3, 13), (13, 5)]:
    d.ellipse([x, y, x + 2, y + 2], fill=(255, 240, 40, 255), outline=(150, 130, 10, 255)); im.putpixel((x + 1, y), (60, 170, 40, 255))
im.save(T + "lemon_ore.png")
# folhas (com buracos) e muda
lv = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = lv.load()
for y in range(16):
    for x in range(16):
        if rnd.random() < 0.85:
            v = rnd.randint(-14, 14); px[x, y] = (64 + v, 160 + v, 48 + v, 255)
for _ in range(10):
    px[rnd.randrange(16), rnd.randrange(16)] = (250, 230, 50, 255)
lv.save(T + "lemon_leaves.png")
sp = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(sp)
d.line([8, 15, 8, 7], fill=(110, 80, 40, 255)); d.line([9, 15, 9, 9], fill=(110, 80, 40, 255))
d.ellipse([3, 2, 12, 8], fill=(70, 170, 50, 255)); d.ellipse([5, 0, 14, 5], fill=(90, 190, 60, 255))
for (x, y) in [(5, 5), (10, 3), (8, 7)]:
    d.ellipse([x, y, x + 1, y + 1], fill=(252, 226, 40, 255))
sp.save(T + "lemon_sapling.png")
it = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(it)
d.ellipse([3, 4, 12, 12], fill=(250, 224, 50, 255), outline=(170, 140, 20, 255))
d.rectangle([1, 7, 3, 9], fill=(230, 200, 30, 255)); d.rectangle([12, 7, 14, 9], fill=(230, 200, 30, 255))
d.line([7, 4, 8, 2], fill=(110, 80, 40, 255)); d.polygon([(8, 2), (12, 1), (11, 4)], fill=(70, 170, 50, 255))
d.point((6, 6), fill=(255, 250, 170, 255))
it.save(A + "textures/item/lemon.png")

# modelos / blockstates
for n in ("horror_stone", "lemon_stone", "lime_stone", "lemon_ore"):
    wj(A + f"models/block/{n}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"netheritesupremo:block/{n}"}})
wj(A + "models/block/lemon_leaves.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "netheritesupremo:block/lemon_leaves"}, "render_type": "minecraft:cutout_mipped"})
wj(A + "models/block/lemon_sapling.json", {"parent": "minecraft:block/cross", "textures": {"cross": "netheritesupremo:block/lemon_sapling"}, "render_type": "minecraft:cutout"})
for n in ("horror_stone", "lemon_stone", "lime_stone", "lemon_ore", "lemon_leaves"):
    wj(A + f"blockstates/{n}.json", {"variants": {"": {"model": f"netheritesupremo:block/{n}"}}})
    wj(A + f"models/item/{n}.json", {"parent": f"netheritesupremo:block/{n}"})
wj(A + "blockstates/lemon_sapling.json", {"variants": {"stage=0": {"model": "netheritesupremo:block/lemon_sapling"}, "stage=1": {"model": "netheritesupremo:block/lemon_sapling"}}})
wj(A + "models/item/lemon_sapling.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "netheritesupremo:block/lemon_sapling"}})
wj(A + "models/item/lemon.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "netheritesupremo:item/lemon"}})
for n in ("cave_dweller", "faceless", "lemon_creature", "diamond_golem"):
    wj(A + f"models/item/{n}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})

# loot de blocos
def self_drop(n):
    wj(D + f"loot_tables/blocks/{n}.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:survives_explosion"}],
        "entries": [{"type": "minecraft:item", "name": f"netheritesupremo:{n}"}]}]})
for n in ("horror_stone", "lemon_stone", "lime_stone", "lemon_sapling"):
    self_drop(n)
silk = {"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}
wj(D + "loot_tables/blocks/lemon_ore.json", {"type": "minecraft:block", "pools": [
    {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": "netheritesupremo:lemon_ore", "conditions": [silk]},
        {"type": "minecraft:item", "name": "netheritesupremo:lemon", "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}},
            {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
            {"function": "minecraft:explosion_decay"}]}]}]},
    {"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:inverted", "term": silk}, {"condition": "minecraft:random_chance", "chance": 0.3}],
     "entries": [{"type": "minecraft:item", "name": "netheritesupremo:lemon_sapling"}]}]})
shears = {"condition": "minecraft:match_tool", "predicate": {"items": ["minecraft:shears"]}}
wj(D + "loot_tables/blocks/lemon_leaves.json", {"type": "minecraft:block", "pools": [
    {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": "netheritesupremo:lemon_leaves", "conditions": [{"condition": "minecraft:any_of", "terms": [shears, silk]}]},
        {"type": "minecraft:item", "name": "netheritesupremo:lemon_sapling", "conditions": [{"condition": "minecraft:survives_explosion"}, {"condition": "minecraft:random_chance", "chance": 0.06}]}]}]},
    {"rolls": 1, "bonus_rolls": 0, "conditions": [{"condition": "minecraft:inverted", "term": {"condition": "minecraft:any_of", "terms": [shears, silk]}}, {"condition": "minecraft:random_chance", "chance": 0.12}],
     "entries": [{"type": "minecraft:item", "name": "netheritesupremo:lemon"}]}]})

# loot de entidades
def item(name, lo, hi, chance=None):
    e = {"type": "minecraft:item", "name": name, "functions": [{"function": "minecraft:set_count", "count": {"min": lo, "max": hi}}]}
    pool = {"rolls": 1, "bonus_rolls": 0, "entries": [e]}
    if chance: pool["conditions"] = [{"condition": "minecraft:random_chance", "chance": chance}]
    return pool
def ent(n, pools): wj(D + f"loot_tables/entities/{n}.json", {"type": "minecraft:entity", "pools": pools})
ent("cave_dweller", [item("minecraft:bone", 1, 3), item("minecraft:ender_pearl", 1, 1, 0.3)])
ent("faceless", [item("minecraft:bone", 2, 4), item("minecraft:diamond", 1, 2), item("minecraft:netherite_scrap", 1, 1, 0.25)])
ent("lemon_creature", [item("netheritesupremo:lemon", 0, 2)])
ent("diamond_golem", [item("minecraft:diamond", 4, 8), item("minecraft:diamond_block", 1, 1, 0.25)])

# tags
def addtag(path, vals):
    j = json.load(open(path)); j["values"] += [v for v in vals if v not in j["values"]]; wj(path, j)
addtag(RS + "data/minecraft/tags/blocks/mineable/pickaxe.json", ["netheritesupremo:horror_stone", "netheritesupremo:lemon_stone", "netheritesupremo:lime_stone", "netheritesupremo:lemon_ore"])
addtag(RS + "data/minecraft/tags/blocks/leaves.json", ["netheritesupremo:lemon_leaves"])
addtag(RS + "data/minecraft/tags/blocks/saplings.json", ["netheritesupremo:lemon_sapling"])

# worldgen
wj(D + "worldgen/configured_feature/cave_regions.json", {"type": "netheritesupremo:cave_regions", "config": {}})
wj(D + "worldgen/placed_feature/cave_regions.json", {"feature": "netheritesupremo:cave_regions", "placement": []})
wj(D + "forge/biome_modifier/add_cave_regions.json", {"type": "forge:add_features", "biomes": "#minecraft:is_overworld", "features": "netheritesupremo:cave_regions", "step": "underground_decoration"})
tree = json.load(open(D + "worldgen/configured_feature/crystal_tree.json"))
tree["config"]["trunk_provider"]["state"] = {"Name": "minecraft:oak_log", "Properties": {"axis": "y"}}
tree["config"]["foliage_provider"]["state"]["Name"] = "netheritesupremo:lemon_leaves"
wj(D + "worldgen/configured_feature/lemon_tree.json", tree)

# lang
def lang(f, d):
    p = A + "lang/" + f; s = open(p, encoding="utf-8").read().rstrip(); s = s[:-1].rstrip() + ",\n" + ",\n".join(f"  {json.dumps(k)}: {json.dumps(v, ensure_ascii=False)}" for k, v in d.items()) + "\n}\n"
    open(p, "w", encoding="utf-8").write(s)
lang("pt_br.json", {"block.netheritesupremo.horror_stone": "Pedra do Terror", "block.netheritesupremo.lemon_stone": "Pedra de Limão", "block.netheritesupremo.lime_stone": "Pedra Verde de Limão",
 "block.netheritesupremo.lemon_ore": "Minério de Limão", "block.netheritesupremo.lemon_leaves": "Folhas de Limoeiro", "block.netheritesupremo.lemon_sapling": "Semente de Limoeiro",
 "item.netheritesupremo.lemon": "Limão", "entity.netheritesupremo.cave_dweller": "Cave Dweller", "entity.netheritesupremo.faceless": "Sem Rosto",
 "entity.netheritesupremo.lemon_creature": "Limãozinho", "entity.netheritesupremo.diamond_golem": "Golem de Diamante",
 "item.netheritesupremo.cave_dweller_spawn_egg": "Ovo de Geração do Cave Dweller", "item.netheritesupremo.faceless_spawn_egg": "Ovo de Geração do Sem Rosto",
 "item.netheritesupremo.lemon_creature_spawn_egg": "Ovo de Geração do Limãozinho", "item.netheritesupremo.diamond_golem_spawn_egg": "Ovo de Geração do Golem de Diamante",
 "message.netheritesupremo.cave_horror": "Você entrou no Bioma do Terror...", "message.netheritesupremo.cave_lemon": "Você entrou no Bioma de Limão",
 "message.netheritesupremo.cave_diamond": "Você entrou no Bioma de Diamante!"})
lang("en_us.json", {"block.netheritesupremo.horror_stone": "Horror Stone", "block.netheritesupremo.lemon_stone": "Lemon Stone", "block.netheritesupremo.lime_stone": "Lime Stone",
 "block.netheritesupremo.lemon_ore": "Lemon Ore", "block.netheritesupremo.lemon_leaves": "Lemon Leaves", "block.netheritesupremo.lemon_sapling": "Lemon Tree Seed",
 "item.netheritesupremo.lemon": "Lemon", "entity.netheritesupremo.cave_dweller": "Cave Dweller", "entity.netheritesupremo.faceless": "Faceless",
 "entity.netheritesupremo.lemon_creature": "Lemonling", "entity.netheritesupremo.diamond_golem": "Diamond Golem",
 "item.netheritesupremo.cave_dweller_spawn_egg": "Cave Dweller Spawn Egg", "item.netheritesupremo.faceless_spawn_egg": "Faceless Spawn Egg",
 "item.netheritesupremo.lemon_creature_spawn_egg": "Lemonling Spawn Egg", "item.netheritesupremo.diamond_golem_spawn_egg": "Diamond Golem Spawn Egg",
 "message.netheritesupremo.cave_horror": "You entered the Horror Biome...", "message.netheritesupremo.cave_lemon": "You entered the Lemon Biome",
 "message.netheritesupremo.cave_diamond": "You entered the Diamond Biome!"})
print("ok")
