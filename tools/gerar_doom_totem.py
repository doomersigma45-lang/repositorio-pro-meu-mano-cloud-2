#!/usr/bin/env python3
"""Assets do Totem de Netherite e do Dr. Doom (1.86.0). Rodar da raiz do repositorio.
Entradas (anexadas pelo usuario): totem of death 16x16 (para tracar em netherite) e a skin 64x64 do Dr. Doom."""
import json, os, shutil, sys
from PIL import Image

TOTEM_SRC, SKIN_SRC = sys.argv[1], sys.argv[2]
RES = "forge-1.20.1/src/main/resources"
A = f"{RES}/assets/netheritesupremo"
D = f"{RES}/data/netheritesupremo"

def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "w", encoding="utf-8").write(json.dumps(obj, indent=2, ensure_ascii=False) + "\n")

# totem: mesma silhueta e sombreamento do original, cores trocadas pela paleta da netherite (mais "bedrock" nas sombras)
src = Image.open(TOTEM_SRC).convert("RGBA")
out = Image.new("RGBA", src.size)
lo, hi = (38, 34, 38), (150, 132, 138)  # netherite escura -> clara
for y in range(src.height):
    for x in range(src.width):
        r, g, b, a = src.getpixel((x, y))
        if a == 0:
            continue
        if r > 150 and g < 40 and b < 40:  # olhos vermelhos ficam em brasa
            out.putpixel((x, y), (255, 120, 30, a))
            continue
        lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
        t = max(0.0, min(1.0, (lum - 0.25) / 0.6))
        out.putpixel((x, y), tuple(int(lo[i] + (hi[i] - lo[i]) * t) for i in range(3)) + (a,))
os.makedirs(f"{A}/textures/item", exist_ok=True)
out.save(f"{A}/textures/item/netherite_totem.png")
os.makedirs(f"{A}/textures/entity", exist_ok=True)
shutil.copy(SKIN_SRC, f"{A}/textures/entity/dr_doom.png")

wj(f"{A}/models/item/netherite_totem.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "netheritesupremo:item/netherite_totem"}})
wj(f"{A}/models/item/dr_doom_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})
wj(f"{D}/recipes/netherite_totem.json", {"type": "minecraft:crafting_shaped", "category": "equipment",
    "pattern": ["NBN", "BTB", "NBN"],
    "key": {"N": {"item": "minecraft:netherite_ingot"}, "B": {"item": "minecraft:bedrock"}, "T": {"item": "minecraft:totem_of_undying"}},
    "result": {"item": "netheritesupremo:netherite_totem"}})
def drop(item, lo_, hi_):
    e = {"type": "minecraft:item", "name": item}
    if (lo_, hi_) != (1, 1):
        e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo_, "max": hi_}}]
    return {"rolls": 1, "bonus_rolls": 0, "entries": [e]}
wj(f"{D}/loot_tables/entities/dr_doom.json", {"type": "minecraft:entity", "pools": [
    drop("netheritesupremo:netherite_totem", 1, 1), drop("minecraft:netherite_ingot", 8, 16), drop("minecraft:nether_star", 2, 3)]})

en = {"entity.netheritesupremo.dr_doom": "Dr. Doom", "item.netheritesupremo.dr_doom_spawn_egg": "Dr. Doom Spawn Egg",
      "entity.netheritesupremo.doom_bolt": "Doom Bolt", "item.netheritesupremo.netherite_totem": "Netherite Totem"}
pt = {"entity.netheritesupremo.dr_doom": "Dr. Doom", "item.netheritesupremo.dr_doom_spawn_egg": "Ovo de Geração de Dr. Doom",
      "entity.netheritesupremo.doom_bolt": "Projétil do Doom", "item.netheritesupremo.netherite_totem": "Totem de Netherite"}
for name, entries in (("en_us", en), ("pt_br", pt)):
    path = f"{A}/lang/{name}.json"
    d = json.load(open(path, encoding="utf-8"))
    for k, v in entries.items():
        d.setdefault(k, v)
    open(path, "w", encoding="utf-8").write(json.dumps(d, indent=2, ensure_ascii=False) + "\n")
print("ok")
