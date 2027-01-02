#!/usr/bin/env python3
"""Sobe um servidor Forge 1.20.1 com o mod (mundo novo), testa os mobs por RCON e resume o log.

Resultado em anotacoes do GitHub (::error / ::notice), que podem ser lidas pela API de check-runs.
"""
import os
import re
import signal
import socket
import struct
import shutil
import subprocess
import sys
import time

PROJECT = sys.argv[1] if len(sys.argv) > 1 else "forge-1.20.1"
RUN = os.path.join(PROJECT, "run")
LOG = os.path.join(RUN, "logs", "latest.log")
PORT, PASSWORD = 25575, "test"


def annotate(level, title, lines, limit=3500):
    text = "\n".join(lines)[:limit]
    text = text.replace("%", "%25").replace("\r", "").replace("\n", "%0A")
    print(f"::{level} title={title}::{text}", flush=True)


class Rcon:
    def __init__(self):
        self.sock = socket.create_connection(("127.0.0.1", PORT), timeout=20)
        self.n = 0
        self._send(3, PASSWORD)

    def _read(self, size):
        buf = b""
        while len(buf) < size:
            chunk = self.sock.recv(size - len(buf))
            if not chunk:
                raise ConnectionError("RCON fechou")
            buf += chunk
        return buf

    def _send(self, kind, body):
        self.n += 1
        data = struct.pack("<ii", self.n, kind) + body.encode() + b"\x00\x00"
        self.sock.sendall(struct.pack("<i", len(data)) + data)
        (size,) = struct.unpack("<i", self._read(4))
        payload = self._read(size)
        return payload[8:-2].decode(errors="replace")

    def cmd(self, text):
        return self._send(2, text)


def read_log():
    try:
        with open(LOG, encoding="utf-8", errors="replace") as f:
            return f.read()
    except FileNotFoundError:
        return ""


def problem_lines(log):
    keep = []
    for line in log.splitlines():
        if re.search(r"\[(ERROR|FATAL)\]|Exception|Caused by|\tat com\.netheritesupremo|Failed to|crash", line, re.I):
            keep.append(line.strip())
    return keep


def main():
    os.makedirs(RUN, exist_ok=True)
    with open(os.path.join(RUN, "eula.txt"), "w") as f:
        f.write("eula=true\n")
    with open(os.path.join(RUN, "server.properties"), "w") as f:
        f.write("online-mode=false\nenable-rcon=true\nrcon.port=%d\nrcon.password=%s\n"
                "level-name=world_teste\nspawn-protection=0\nview-distance=4\nsimulation-distance=4\n"
                "enable-command-block=true\n" % (PORT, PASSWORD))

    proc = subprocess.Popen(["./gradlew", "runServer", "--no-daemon"], cwd=PROJECT,
                            stdout=open("server_gradle.out", "w"), stderr=subprocess.STDOUT,
                            start_new_session=True)
    deadline = time.time() + 20 * 60
    started = False
    while time.time() < deadline:
        time.sleep(5)
        log = read_log()
        if re.search(r"Done \(\d", log):
            started = True
            break
        if proc.poll() is not None:
            break

    results = []
    if started:
        try:
            r = Rcon()
            # Sem jogador, so os chunks forcados ficam carregados: garante a area dos testes
            results.append("> forceload\n  " + r.cmd("forceload add -16 -16 112 112"))
            results.append(r.cmd("forceload add 190 190 400 270"))
            time.sleep(40)
            # ---- integracao com o mod Sistema Solar: dimensao de Plutao
            results.append("> forceload plutao\n  " + r.cmd("execute in sistemasolar:plutao run forceload add 0 0 40 40"))
            time.sleep(45)
            for t in [
                "execute in sistemasolar:plutao positioned 0 70 0 run locate biome sistemasolar:plutao_coracao_tombaugh",
                "execute in sistemasolar:plutao run fill 0 64 0 31 95 31 netheritesupremo:crystal_wood replace netheritesupremo:crystal_log",
                "execute in sistemasolar:plutao run fill 0 20 0 31 50 31 minecraft:ice replace minecraft:water",
                "execute in sistemasolar:plutao if entity @e[type=netheritesupremo:precursor_villager]",
                "execute in sistemasolar:plutao if entity @e[type=netheritesupremo:robot]",
            ]:
                results.append(f"> {t}\n  {r.cmd(t)}")
            # ---- cidades futuristas de Plutao (so la): template com e sem boss
            results.append("> forceload plutao (cidade)\n  " + r.cmd("execute in sistemasolar:plutao run forceload add 192 192 270 270"))
            results.append("> forceload plutao (cidade boss)\n  " + r.cmd("execute in sistemasolar:plutao run forceload add 392 192 470 270"))
            time.sleep(15)
            for t in [
                "execute in sistemasolar:plutao run place template netheritesupremo:pluto_city 200 100 200",
                "execute in sistemasolar:plutao run place template netheritesupremo:pluto_city_boss 400 100 200",
                "execute in sistemasolar:plutao run fill 200 100 200 230 130 230 minecraft:air replace minecraft:sea_lantern",
                "execute in sistemasolar:plutao run fill 200 100 200 230 130 230 minecraft:air replace minecraft:cyan_stained_glass",
                "execute in sistemasolar:plutao run fill 225 100 225 245 125 245 minecraft:air replace minecraft:chest",
                "execute in sistemasolar:plutao run data get block 222 106 222 LootTable",
            ]:
                results.append(f"> {t}\n  {r.cmd(t)}")
            loc = r.cmd("execute in sistemasolar:plutao positioned 0 70 0 run locate biome sistemasolar:plutao_coracao_tombaugh")
            m = re.search(r"\[(-?\d+), (?:-?\d+|~), (-?\d+)\]", loc)
            results.append("> locate tombaugh\n  " + loc)
            if m:
                bx, bz = int(m.group(1)), int(m.group(2))
                results.append("> forceload cidade natural\n  " + r.cmd(f"execute in sistemasolar:plutao run forceload add {bx-48} {bz-48} {bx+48} {bz+48}"))
                time.sleep(20)
                for t in [
                    f"execute in sistemasolar:plutao run place structure netheritesupremo:pluto_city {bx} 70 {bz}",
                    f"execute in sistemasolar:plutao run place structure netheritesupremo:pluto_city {bx+300} 70 {bz}",
                    "place structure netheritesupremo:pluto_city 100 70 100",
                ]:
                    results.append(f"> {t}\n  {r.cmd(t)}")
            for t in [
                "execute in sistemasolar:plutao if entity @e[type=netheritesupremo:precursor,x=430,y=106,z=230,distance=..60]",
                "execute in sistemasolar:plutao run data get entity @e[type=netheritesupremo:precursor,x=430,y=106,z=230,distance=..60,limit=1] Health",
                "execute in sistemasolar:plutao if entity @e[type=netheritesupremo:precursor,x=230,y=106,z=230,distance=..60]",
                "execute in sistemasolar:plutao if entity @e[type=netheritesupremo:precursor_villager,x=230,y=106,z=230,distance=..60]",
                "execute in sistemasolar:plutao if entity @e[type=netheritesupremo:robot,x=230,y=106,z=230,distance=..60]",
                "execute in sistemasolar:plutao run kill @e[type=netheritesupremo:precursor]",
            ]:
                results.append(f"> {t}\n  {r.cmd(t)}")
            # ---- satelite: estrutura e viagem pelo portal para Plutao
            results.append("> forceload plutao (chegada)\n  " + r.cmd("execute in sistemasolar:plutao run forceload add 80 70 112 110"))
            for t in [
                "place structure netheritesupremo:satellite_ocean 100 70 100",
                "place structure netheritesupremo:satellite_end 300 70 300",
                "setblock 96 110 90 netheritesupremo:satellite_portal",
                "summon minecraft:cow 96.5 110 90.5 {CustomName:'\"viajante\"'}",
            ]:
                results.append(f"> {t}\n  {r.cmd(t)}")
            time.sleep(3)
            for t in [
                "execute in sistemasolar:plutao if entity @e[type=minecraft:cow,name=viajante]",
                "execute in sistemasolar:plutao run data get entity @e[type=minecraft:cow,name=viajante,limit=1] Pos",
                "execute in minecraft:overworld if entity @e[type=minecraft:cow,name=viajante]",
                "execute in minecraft:overworld run data get entity @e[type=minecraft:cow,name=viajante,limit=1] Pos",
                "execute in sistemasolar:plutao run fill 85 60 80 110 100 100 minecraft:air replace netheritesupremo:satellite_portal",
            ]:
                results.append(f"> {t}\n  {r.cmd(t)}")
            # ---- laboratorio de robos: template nas duas dimensoes + estruturas naturais
            lab = []
            lab.append("> forceload lab\n  " + r.cmd("forceload add 300 300 360 360"))
            lab.append("> forceload lab nether\n  " + r.cmd("execute in minecraft:the_nether run forceload add 300 300 360 360"))
            time.sleep(10)
            for t in ["place template netheritesupremo:robot_lab 305 20 305",
                      "execute in minecraft:the_nether run place template netheritesupremo:robot_lab 305 40 305",
                      "execute if entity @e[type=netheritesupremo:netherite_bomb_robot,x=305,y=20,z=305,dx=47,dy=44,dz=47]",
                      "execute if entity @e[type=netheritesupremo:netherbot,x=305,y=20,z=305,dx=47,dy=44,dz=47]",
                      "execute if entity @e[type=netheritesupremo:netherite_robot_rainbow_boss,x=305,y=20,z=305,dx=47,dy=44,dz=47]",
                      "execute in minecraft:the_nether if entity @e[type=netheritesupremo:netherite_robot_rainbow_boss,x=305,y=40,z=305,dx=47,dy=44,dz=47]",
                      "data get block 319 22 319 LootTable",
                      "place structure netheritesupremo:robot_lab_overworld 330 70 330",
                      "execute in minecraft:the_nether run place structure netheritesupremo:robot_lab_nether 330 70 330",
                      "loot spawn 0 100 0 loot netheritesupremo:chests/robot_lab_hard"]:
                lab.append(f"> {t}\n  {r.cmd(t)}")
            annotate("notice", "robot_lab", lab)
            sp = []
            placed = 0
            for x in (30, 50, 70, 90):
                for z in (30, 50, 70):
                    for y in (-50, -30, -10):
                        out = r.cmd(f"place feature netheritesupremo:spectrite_ore {x} {y} {z}")
                        placed += 1 if "Placed" in out else 0
            sp.append(f"minerio: {placed} de 36 tentativas colocaram veio")
            # geracao natural: gera 3x3 chunks novos e conta os minerios (fill replace nao mexe fora dos chunks carregados)
            sp.append("> forceload natural\n  " + r.cmd("forceload add 6000 6000 6095 6095"))
            time.sleep(60)
            total = 0
            for cx in range(6000, 6096, 16):
                for cz in range(6000, 6096, 16):
                    out = r.cmd(f"fill {cx} -64 {cz} {cx + 15} 32 {cz + 15} minecraft:stone replace netheritesupremo:spectrite_ore")
                    import re as _re
                    m = _re.search(r"filled (\d+)", out)
                    total += int(m.group(1)) if m else 0
            sp.append(f"minerio natural: {total} blocos em 36 chunks gerados")
            dia = 0
            for cx in range(6000, 6096, 16):
                for cz in range(6000, 6096, 16):
                    for blk in ("minecraft:diamond_ore", "minecraft:deepslate_diamond_ore"):
                        out = r.cmd(f"fill {cx} -64 {cz} {cx + 15} 32 {cz + 15} minecraft:stone replace {blk}")
                        m = _re.search(r"filled (\d+)", out)
                        dia += int(m.group(1)) if m else 0
            sp.append(f"diamante vanilla (referencia): {dia} blocos nos mesmos 36 chunks")
            rate = []
            for ty in ("netheritesupremo:red_steve", "minecraft:sheep", "minecraft:cow", "minecraft:pig", "minecraft:chicken"):
                rate.append(f"{ty}: " + r.cmd(f"execute if entity @e[type={ty},x=6000,y=-64,z=6000,dx=96,dy=500,dz=96]"))
            sp.append("spawn natural em 36 chunks gerados -> " + " | ".join(rate))
            r.cmd("forceload remove 6000 6000 6095 6095")
            for t in ['summon minecraft:zombie 60 100 60 {CustomName:\'"spectro"\',PersistenceRequired:1b,ArmorItems:[{id:"netheritesupremo:spectrite_boots",Count:1b},{id:"netheritesupremo:spectrite_leggings",Count:1b},{id:"netheritesupremo:spectrite_chestplate",Count:1b},{id:"netheritesupremo:spectrite_helmet",Count:1b}]}',
                      "attribute @e[type=minecraft:zombie,name=spectro,limit=1] minecraft:generic.max_health get",
                      "attribute @e[type=minecraft:zombie,name=spectro,limit=1] minecraft:generic.armor get",
                      "setblock 44 100 44 netheritesupremo:spectrite_ore",
                      "loot spawn 0 100 0 loot netheritesupremo:blocks/spectrite_ore"]:
                sp.append(f"> {t}\n  {r.cmd(t)}")
            annotate("notice", "spectrite", sp)
            tests = [
                "execute in sistemasolar:plutao run summon netheritesupremo:aquatic_alien 96 70 90",
                "execute in sistemasolar:plutao run summon netheritesupremo:anomalocaris 96 40 92",
                "execute in sistemasolar:plutao run summon netheritesupremo:trilobite 98 40 92",
                "execute in sistemasolar:plutao run summon netheritesupremo:opabinia 100 40 92",
                "loot spawn 0 100 0 loot netheritesupremo:entities/anomalocaris",
                "loot spawn 0 100 0 loot netheritesupremo:entities/aquatic_alien",
                "place feature netheritesupremo:crystal_tree_pluto 94 100 94",
                "give @a netheritesupremo:supreme_gauntlet",
                "setblock 92 110 84 netheritesupremo:dimension_portal",
                "loot spawn 0 100 0 loot netheritesupremo:entities/samurai",
                "give @a netheritesupremo:ruby",
                "give @a netheritesupremo:dragon_eye",
                "setblock 84 110 84 netheritesupremo:crystal_log[axis=x]",
                "setblock 85 110 84 netheritesupremo:crystal_planks",
                "setblock 86 110 84 netheritesupremo:crystal_stairs[facing=north,half=top]",
                "setblock 87 110 84 netheritesupremo:crystal_fence_gate[open=true]",
                "setblock 88 110 84 netheritesupremo:crystal_leaves",
                "loot spawn 0 100 0 loot netheritesupremo:blocks/crystal_log",
                "loot spawn 0 100 0 loot netheritesupremo:blocks/crystal_leaves",
                "place feature netheritesupremo:crystal_tree 90 100 90",
                "summon netheritesupremo:precursor_villager 80 110 80",
                "item replace entity @e[type=netheritesupremo:precursor_villager,limit=1] armor.head with netheritesupremo:fusion_helmet",
                "item replace entity @e[type=netheritesupremo:precursor_villager,limit=1] armor.chest with netheritesupremo:fusion_chestplate",
                "item replace entity @e[type=netheritesupremo:precursor_villager,limit=1] armor.legs with netheritesupremo:fusion_leggings",
                "item replace entity @e[type=netheritesupremo:precursor_villager,limit=1] armor.feet with netheritesupremo:fusion_boots",
                "data get entity @e[type=netheritesupremo:precursor_villager,limit=1] ArmorItems[1]",
                "kill @e[type=netheritesupremo:precursor_villager,limit=1]",
                "summon netheritesupremo:thief 72 110 184",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] armor.head with netheritesupremo:ninja_helmet",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] armor.chest with netheritesupremo:ninja_chestplate",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] armor.legs with netheritesupremo:ninja_leggings",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] armor.feet with netheritesupremo:ninja_boots",
                "kill @e[type=netheritesupremo:thief,limit=1]",
                "summon netheritesupremo:thief 72 110 182",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] armor.head with netheritesupremo:obsidian_helmet",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] armor.chest with netheritesupremo:obsidian_chestplate",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] armor.legs with netheritesupremo:obsidian_leggings",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] armor.feet with netheritesupremo:obsidian_boots",
                "attribute @e[type=netheritesupremo:thief,limit=1] minecraft:generic.armor get",
                "damage @e[type=netheritesupremo:thief,limit=1] 20 minecraft:explosion",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] weapon.mainhand with netheritesupremo:obsidian_sword",
                "attribute @e[type=netheritesupremo:thief,limit=1] minecraft:generic.attack_damage get",
                "item replace entity @e[type=netheritesupremo:thief,limit=1] weapon.mainhand with netheritesupremo:obsidian_axe",
                "attribute @e[type=netheritesupremo:thief,limit=1] minecraft:generic.attack_damage get",
                "kill @e[type=netheritesupremo:thief,limit=1]",
                "summon netheritesupremo:precursor_villager 70 110 210",
                "attribute @e[type=netheritesupremo:precursor_villager,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:precursor_villager,limit=1] minecraft:generic.attack_damage get",
                "data get entity @e[type=netheritesupremo:precursor_villager,limit=1] Offers.Recipes[0]",
                "data get entity @e[type=netheritesupremo:precursor_villager,limit=1] Offers.Recipes[16]",
                "loot spawn 0 100 0 loot netheritesupremo:entities/precursor_villager",
                "summon netheritesupremo:thief 70 110 180",
                "attribute @e[type=netheritesupremo:thief,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:thief,limit=1] minecraft:generic.movement_speed get",
                "data get entity @e[type=netheritesupremo:thief,limit=1] HandItems[0]",
                "loot spawn 0 100 0 loot netheritesupremo:entities/thief",
                "summon netheritesupremo:samurai 70 110 150",
                "attribute @e[type=netheritesupremo:samurai,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:samurai,limit=1] minecraft:generic.attack_damage get",
                "data get entity @e[type=netheritesupremo:samurai,limit=1] ArmorItems[3]",
                "data get entity @e[type=netheritesupremo:samurai,limit=1] HandItems[0]",
                "loot spawn 0 100 0 loot netheritesupremo:entities/samurai",
                "summon netheritesupremo:ninja 74 110 150",
                "data get entity @e[type=netheritesupremo:ninja,limit=1,sort=nearest] ArmorItems[3]",
                "data get entity @e[type=netheritesupremo:ninja,limit=1,sort=nearest] HitDamage",
                "summon netheritesupremo:ninja 70 110 120",
                "attribute @e[type=netheritesupremo:ninja,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:ninja,limit=1] minecraft:generic.attack_damage get",
                "data get entity @e[type=netheritesupremo:ninja,limit=1] HandItems[0]",
                "loot spawn 0 100 0 loot netheritesupremo:entities/ninja",
                "locate biome minecraft:cherry_grove",
                "loot spawn 0 100 0 loot netheritesupremo:entities/giant_glow_squid",
                "summon netheritesupremo:shuriken 70 110 90",
                "summon netheritesupremo:netherbot 60 110 90",
                "summon minecraft:armor_stand 60 110 94 {Tags:[\"ktest\"]}",
                "recipe give @a netheritesupremo:katana",
                "summon netheritesupremo:giant_glow_squid 70 110 40",
                "attribute @e[type=netheritesupremo:giant_glow_squid,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:giant_glow_squid,limit=1] minecraft:generic.attack_damage get",
                "loot spawn 0 100 0 loot netheritesupremo:entities/giant_glow_squid",
                "summon netheritesupremo:giant_glow_squid_baby 70 110 44",
                "attribute @e[type=netheritesupremo:giant_glow_squid_baby,limit=1] minecraft:generic.max_health get",
                "setblock 74 110 40 netheritesupremo:giant_glow_squid_egg[age=2,waterlogged=true]",
                "data get block 74 110 40 Items",
                "kill @e[type=netheritesupremo:giant_glow_squid_baby,limit=1]",
                "loot spawn 0 100 0 loot netheritesupremo:entities/precursor",
                "give @a netheritesupremo:precursor_core",
                "give @a minecraft:enchanted_book{StoredEnchantments:[{id:\"netheritesupremo:multiplier_16x\",lvl:1s}]}",
                "loot spawn 0 100 0 loot netheritesupremo:entities/netherite_robot_rainbow_boss",
                "summon netheritesupremo:precursor 70 110 70",
                "attribute @e[type=netheritesupremo:precursor,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:precursor,limit=1] minecraft:generic.attack_damage get",
                "damage @e[type=netheritesupremo:precursor,limit=1] 20 minecraft:arrow",
                "damage @e[type=netheritesupremo:precursor,limit=1] 20 minecraft:explosion",
                "damage @e[type=netheritesupremo:precursor,limit=1] 20 minecraft:on_fire",
                "data get entity @e[type=netheritesupremo:precursor,limit=1] Health",
                "damage @e[type=netheritesupremo:precursor,limit=1] 99999 minecraft:generic",
                "data get entity @e[type=netheritesupremo:precursor,limit=1] Health",
                "data get entity @e[type=netheritesupremo:precursor,limit=1] Totems",
                "damage @e[type=netheritesupremo:precursor,limit=1] 99999 minecraft:generic",
                "damage @e[type=netheritesupremo:precursor,limit=1] 99999 minecraft:generic",
                "damage @e[type=netheritesupremo:precursor,limit=1] 99999 minecraft:generic",
                "damage @e[type=netheritesupremo:precursor,limit=1] 99999 minecraft:generic",
                "data get entity @e[type=netheritesupremo:precursor,limit=1] Totems",
                "damage @e[type=netheritesupremo:precursor,limit=1] 99999 minecraft:generic",
                "data get entity @e[type=netheritesupremo:precursor,limit=1] Health",
                "loot spawn 0 100 0 loot netheritesupremo:entities/precursor",
                "summon netheritesupremo:netherite_robot_rainbow_boss 60 110 100",
                "attribute @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] minecraft:generic.attack_damage get",
                "damage @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] 20 minecraft:arrow",
                "damage @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] 20 minecraft:explosion",
                "damage @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] 20 minecraft:lava",
                "damage @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] 20 minecraft:on_fire",
                "data get entity @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] Health",
                "damage @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] 5000 minecraft:generic",
                "data get entity @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] Health",
                "data get entity @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] Revived",
                "data get entity @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] ActiveEffects",
                "damage @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] 99999 minecraft:generic",
                "data get entity @e[type=netheritesupremo:netherite_robot_rainbow_boss,limit=1] Health",
                "loot spawn 0 100 0 loot netheritesupremo:entities/netherite_robot_rainbow_boss",
                "summon netheritesupremo:netherite_bomb_robot 80 100 80",
                "attribute @e[type=netheritesupremo:netherite_bomb_robot,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:netherite_bomb_robot,limit=1] minecraft:generic.attack_damage get",
                "damage @e[type=netheritesupremo:netherite_bomb_robot,limit=1] 10 minecraft:arrow",
                "damage @e[type=netheritesupremo:netherite_bomb_robot,limit=1] 10 minecraft:explosion",
                "damage @e[type=netheritesupremo:netherite_bomb_robot,limit=1] 10 minecraft:in_fire",
                "data get entity @e[type=netheritesupremo:netherite_bomb_robot,limit=1] Health",
                "summon netheritesupremo:netherbot 90 100 90",
                "attribute @e[type=netheritesupremo:netherbot,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:netherbot,limit=1] minecraft:generic.attack_damage get",
                "damage @e[type=netheritesupremo:netherbot,limit=1] 20 minecraft:arrow",
                "damage @e[type=netheritesupremo:netherbot,limit=1] 20 minecraft:explosion",
                "damage @e[type=netheritesupremo:netherbot,limit=1] 20 minecraft:lava",
                "data get entity @e[type=netheritesupremo:netherbot,limit=1] Health",
                "damage @e[type=netheritesupremo:netherbot,limit=1] 900 minecraft:generic",
                "data get entity @e[type=netheritesupremo:netherbot,limit=1] Health",
                "data get entity @e[type=netheritesupremo:netherbot,limit=1] Revived",
                "damage @e[type=netheritesupremo:netherbot,limit=1] 99999 minecraft:generic",
                "data get entity @e[type=netheritesupremo:netherbot,limit=1] Health",
                "loot spawn 0 100 0 loot netheritesupremo:entities/netherbot",
                "kill @e[type=netheritesupremo:netherite_bomb_robot]",
                "data get entity @e[type=netheritesupremo:netherite_bomb_robot,limit=1] Health",
                "summon netheritesupremo:robot 60 100 60",
                "attribute @e[type=netheritesupremo:robot,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:robot,limit=1] minecraft:generic.attack_damage get",
                "damage @e[type=netheritesupremo:robot,limit=1] 20 minecraft:arrow",
                "data get entity @e[type=netheritesupremo:robot,limit=1] Health",
                "damage @e[type=netheritesupremo:robot,limit=1] 20 minecraft:generic",
                "data get entity @e[type=netheritesupremo:robot,limit=1] Health",
                "data get entity @e[type=netheritesupremo:robot,limit=1] Variant",
                "loot spawn 0 100 0 loot netheritesupremo:entities/robot",
                "summon minecraft:wandering_trader 50 70 50",
                "data get entity @e[type=minecraft:wandering_trader,limit=1] Offers.Recipes[-1].sell",
                "place structure netheritesupremo:umbral_plains 200 70 200",
                "place structure netheritesupremo:umbral_nether 300 70 200",
                "data get entity @e[type=netheritesupremo:netherite_knight,limit=1] Health",
                "summon netheritesupremo:netherite_knight 0 100 0",
                "summon netheritesupremo:netherite_golem 90 100 90",
                "data get entity @e[type=netheritesupremo:netherite_knight,limit=1] ArmorItems",
                "data get entity @e[type=netheritesupremo:netherite_knight,limit=1] HandItems",
                "attribute @e[type=netheritesupremo:netherite_golem,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:netherite_knight,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:netherite_knight,limit=1] minecraft:generic.armor get",
                "attribute @e[type=netheritesupremo:netherite_golem,limit=1] minecraft:generic.attack_damage get",
                "loot spawn 0 100 0 loot netheritesupremo:entities/netherite_golem",
                "summon netheritesupremo:nether_spider 20 100 20",
                "attribute @e[type=netheritesupremo:nether_spider,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:nether_spider,limit=1] minecraft:generic.movement_speed get",
                "damage @e[type=netheritesupremo:nether_spider,limit=1] 20 minecraft:explosion",
                "damage @e[type=netheritesupremo:nether_spider,limit=1] 20 minecraft:in_fire",
                "data get entity @e[type=netheritesupremo:nether_spider,limit=1] Health",
                "summon netheritesupremo:nether_spider 20 100 25 {Baby:1b}",
                "data get entity @e[type=netheritesupremo:nether_spider,nbt={Baby:1b},limit=1] Baby",
                "summon netheritesupremo:netherite_knight 10 70 10 {Tame:1b}",
                "summon netheritesupremo:netherite_knight 12 70 10",
                "summon minecraft:iron_golem 13 70 10",
                "damage @e[type=netheritesupremo:netherite_knight,limit=1,sort=furthest] 1 minecraft:mob_attack by @e[type=netheritesupremo:thief,limit=1]",
                "summon netheritesupremo:umbral_merchant 40 70 40",
                "data get entity @e[type=netheritesupremo:umbral_merchant,limit=1] Offers.Recipes[0].sell",
                "data get entity @e[type=netheritesupremo:umbral_merchant,limit=1] Offers.Recipes[-1].sell",
                "summon netheritesupremo:golden_zombie 30 70 30",
                "attribute @e[type=netheritesupremo:golden_zombie,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:golden_zombie,limit=1] minecraft:generic.attack_damage get",
                "attribute @e[type=netheritesupremo:golden_zombie,limit=1] minecraft:generic.movement_speed get",
                "loot spawn 0 100 0 loot netheritesupremo:entities/golden_zombie",
                "loot spawn 0 100 0 loot netheritesupremo:entities/necromancer",
                "give @e[type=netheritesupremo:netherite_knight,limit=1] minecraft:diamond_pickaxe",
                "item replace entity @e[type=netheritesupremo:netherite_knight,limit=1] weapon.mainhand with minecraft:netherite_sword{Enchantments:[{id:\"netheritesupremo:multiplier_8x\",lvl:1s}]}",
                "data get entity @e[type=netheritesupremo:netherite_knight,limit=1] HandItems",
                "item replace entity @e[type=netheritesupremo:netherite_knight,limit=1] armor.head with minecraft:netherite_helmet{Enchantments:[{id:\"netheritesupremo:multiplier_2x\",lvl:1s}]}",
                "attribute @e[type=netheritesupremo:netherite_knight,limit=1] minecraft:generic.attack_damage get",
                "attribute @e[type=netheritesupremo:netherite_knight,limit=1] minecraft:generic.armor get",
                "summon netheritesupremo:necromancer 0 110 20",
                "attribute @e[type=netheritesupremo:necromancer,limit=1] minecraft:generic.max_health get",
                "attribute @e[type=netheritesupremo:necromancer,limit=1] minecraft:generic.attack_damage get",
                "effect give @e[type=netheritesupremo:netherite_golem,limit=1] minecraft:wither 30 2",
                "damage @e[type=netheritesupremo:netherite_golem,limit=1] 50 minecraft:explosion",
                "damage @e[type=netheritesupremo:netherite_golem,limit=1] 50 minecraft:arrow",
                "data get entity @e[type=netheritesupremo:netherite_golem,limit=1] Health",
                "data get entity @e[type=netheritesupremo:netherite_golem,limit=1] ActiveEffects",
                "damage @e[type=netheritesupremo:necromancer,limit=1] 1 minecraft:mob_attack by @e[type=netheritesupremo:netherite_knight,limit=1]",
            ]
            for t in tests:
                results.append(f"> {t}\n  {r.cmd(t)}")
            # Reproducao: aranha apaixonada perto de uma aranha comum e de outra aranha do nether apaixonada
            for t in ("summon netheritesupremo:nether_spider 60 70 60 {InLove:600}",
                      "summon minecraft:spider 63 70 60",
                      "summon netheritesupremo:nether_spider 70 70 60 {InLove:600}",
                      "summon netheritesupremo:nether_spider 73 70 60 {InLove:600}"):
                results.append(f"> {t}\n  {r.cmd(t)}")
            time.sleep(25)
            for t in ("execute if entity @e[type=netheritesupremo:nether_spider,nbt={Baby:1b}]",
                      "data get entity @e[type=netheritesupremo:nether_spider,nbt={Baby:1b},limit=1] BabyAge",
                      "execute as @e[type=netheritesupremo:nether_spider] run data get entity @s InLove"):
                results.append(f"> {t}\n  {r.cmd(t)}")
            time.sleep(15)  # deixa os mobs rodarem alguns segundos (IA, bolas de fogo, aura)
            for t in ("data get entity @e[type=netheritesupremo:necromancer,limit=1] Health",
                      "data get entity @e[type=netheritesupremo:netherite_golem,limit=1] Health",
                      "data get entity @e[type=netheritesupremo:netherite_knight,limit=1] Health",
                      "execute if entity @e[type=minecraft:skeleton,tag=netheritesupremo_minion]",
                      "kill @e[type=netheritesupremo:necromancer]",
                      "kill @e[type=netheritesupremo:nether_spider]",
                      "list", "kill @e[type=netheritesupremo:netherite_knight]",
                      "kill @e[type=netheritesupremo:netherite_golem]"):
                results.append(f"> {t}\n  {r.cmd(t)}")
            # ---- mods incorporados (Claude Content + Vila de Ferro)
            im = []
            for t in ["summon netheritesupremo:mossling 40 100 40", "summon netheritesupremo:lumileu 42 100 40",
                      "summon netheritesupremo:moss_colossus 44 100 40", "summon netheritesupremo:ash_reaper 46 100 40",
                      "summon netheritesupremo:cinder_stalker 48 100 40", "summon netheritesupremo:guerreiro_villager 50 100 40",
                      "summon netheritesupremo:chefe_villager 52 100 40",
                      "give @a netheritesupremo:cinder_helmet", "give @a netheritesupremo:root_altar",
                      "locate biome minecraft:forest"]:
                im.append(f"> {t}\n  {r.cmd(t)}")
            for e in ["mossling", "lumileu", "moss_colossus", "ash_reaper", "cinder_stalker", "guerreiro_villager", "chefe_villager"]:
                im.append(f"> existe {e}\n  {r.cmd('execute if entity @e[type=netheritesupremo:' + e + ']')}")
            r.cmd("kill @e[type=netheritesupremo:ash_reaper]"); r.cmd("kill @e[type=netheritesupremo:moss_colossus]")
            annotate("notice", "mods incorporados", im)
            # ---- Steve Vermelho + Terra Negra
            bl = []
            for t in ["fill 74 98 74 90 98 90 minecraft:stone", "fill 74 99 74 90 108 90 minecraft:air",
                      "summon netheritesupremo:red_steve 80 100 80 {CustomName:'\"steve\"',PersistenceRequired:1b}",
                      "attribute @e[type=netheritesupremo:red_steve,limit=1] minecraft:generic.max_health get",
                      "attribute @e[type=netheritesupremo:red_steve,limit=1] minecraft:generic.attack_damage get",
                      "execute in netheritesupremo:black_realm run forceload add 0 0 63 63",
                      "summon minecraft:pig 82 100 80 {CustomName:'\"assassino\"',PersistenceRequired:1b}"]:
                bl.append(f"> {t}\n  {r.cmd(t)}")
            time.sleep(40)
            for t in ["execute in netheritesupremo:black_realm run setblock 5 150 5 netheritesupremo:black_liquid",
                      "execute in netheritesupremo:black_realm run fill 0 0 0 15 100 15 minecraft:stone replace netheritesupremo:black_soil",
                      "execute in netheritesupremo:black_realm run fill 0 0 16 15 100 31 minecraft:stone replace netheritesupremo:black_liquid",
                      "execute in netheritesupremo:black_realm run fill 16 0 0 31 100 15 minecraft:stone replace minecraft:dark_oak_log",
                      "execute in netheritesupremo:black_realm run locate structure netheritesupremo:ruin_house",
                      "execute in netheritesupremo:black_realm run locate structure netheritesupremo:ruin_tower",
                      "execute in netheritesupremo:black_realm run locate structure netheritesupremo:ruin_hall",
                      "execute in netheritesupremo:black_realm if entity @e[x=0,y=-64,z=0,dx=64,dy=500,dz=64,type=!minecraft:item]",
                      "damage @e[type=netheritesupremo:red_steve,limit=1] 1000 minecraft:mob_attack by @e[type=minecraft:pig,name=assassino,limit=1]"]:
                bl.append(f"> {t}\n  {r.cmd(t)}")
            time.sleep(8)
            liq = 0
            for cx in range(0, 64, 16):
                for cz in range(0, 64, 16):
                    out = r.cmd(f"execute in netheritesupremo:black_realm run fill {cx} 0 {cz} {cx + 15} 100 {cz + 15} minecraft:stone replace netheritesupremo:black_liquid")
                    m = _re.search(r"filled (\d+)", out)
                    liq += int(m.group(1)) if m else 0
            bl.append(f"liquido negro: {liq} blocos em 16 chunks")
            for t in ["execute in netheritesupremo:black_realm if entity @e[type=minecraft:pig,name=assassino]",
                      "execute in minecraft:overworld if entity @e[type=minecraft:pig,name=assassino]",
                      "execute in netheritesupremo:black_realm run data get entity @e[type=minecraft:pig,name=assassino,limit=1] Pos",
                      "execute if entity @e[type=netheritesupremo:red_steve,name=steve]"]:
                bl.append(f"> {t}\n  {r.cmd(t)}")
            r.cmd("execute in netheritesupremo:black_realm run forceload remove 0 0 63 63")
            annotate("notice", "steve vermelho / terra negra", bl)
            # ---- Rei Esqueleto + invocador do necromante
            kg = []
            for t in ["summon netheritesupremo:skeleton_king 70 100 70 {CustomName:'\"rei\"'}",
                      "give @a netheritesupremo:necromancer_summoner"]:
                kg.append(f"> {t}\n  {r.cmd(t)}")
            time.sleep(3)
            for t in ["attribute @e[type=netheritesupremo:skeleton_king,limit=1] minecraft:generic.max_health get",
                      "attribute @e[type=netheritesupremo:skeleton_king,limit=1] minecraft:generic.attack_damage get",
                      "execute if entity @e[type=#forge:bosses,type=netheritesupremo:skeleton_king]",
                      "data modify entity @e[type=netheritesupremo:skeleton_king,limit=1] Health set value 3000f",
                      "recipe give @a netheritesupremo:necromancer_summoner"]:
                kg.append(f"> {t}\n  {r.cmd(t)}")
            time.sleep(3)
            kg.append("> fase 2 (necromantes)\n  " + r.cmd("execute if entity @e[type=netheritesupremo:necromancer]"))
            kg.append("> dano fase 2\n  " + r.cmd("attribute @e[type=netheritesupremo:skeleton_king,limit=1] minecraft:generic.attack_damage get"))
            r.cmd("kill @e[type=netheritesupremo:skeleton_king]"); r.cmd("kill @e[type=netheritesupremo:necromancer]")
            annotate("notice", "rei esqueleto", kg)
            # ---- nado rapido dos guerreiros/chefe
            sw = []
            for t in ["attribute @e[type=netheritesupremo:guerreiro_villager,limit=1] forge:swim_speed get",
                      "attribute @e[type=netheritesupremo:chefe_villager,limit=1] forge:swim_speed get"]:
                sw.append(f"> {t}\n  {r.cmd(t)}")
            annotate("notice", "nado", sw)
            # ---- Old Gun, esqueletos neutros, esqueleto villager
            sk = []
            def scmd(t):
                out = r.cmd(t)
                if not t.startswith(("summon", "fill", "kill", "time ", "weather")):
                    sk.append(f"> {t}\n  {out}")
                return out
            scmd("fill 96 98 96 110 98 110 minecraft:stone")
            scmd("fill 96 99 96 110 108 110 minecraft:air")
            scmd("time set 6000")
            scmd("weather clear")
            helm = 'ArmorItems:[{},{},{},{id:"minecraft:iron_helmet",Count:1b}]'
            scmd(f"summon minecraft:skeleton 98 100 98 {{PersistenceRequired:1b,Invulnerable:1b,{helm},CustomName:'\"esq\"'}}")
            scmd(f"summon minecraft:skeleton 98 100 100 {{PersistenceRequired:1b,Invulnerable:1b,{helm},CustomName:'\"esq2\"'}}")
            scmd(f"summon minecraft:skeleton 98 100 102 {{PersistenceRequired:1b,Invulnerable:1b,{helm},CustomName:'\"esq3\"'}}")
            scmd("summon minecraft:stray 100 100 98 {PersistenceRequired:1b,Invulnerable:1b,CustomName:'\"gelo\"'}")
            scmd("summon minecraft:wither_skeleton 100 100 100 {PersistenceRequired:1b,Invulnerable:1b,CustomName:'\"wither\"'}")
            scmd("summon netheritesupremo:skeleton_villager 102 100 98 {PersistenceRequired:1b,CustomName:'\"vila\"'}")
            scmd("summon minecraft:item 104 100 98 {Item:{id:\"netheritesupremo:old_gun\",Count:1b}}")
            time.sleep(4)
            for who in ("esq", "gelo", "wither"):
                scmd(f"data get entity @e[name={who},limit=1] HandItems[0].id")
            time.sleep(8)
            scmd("attribute @e[name=esq,limit=1] minecraft:generic.max_health get")
            scmd("data get entity @e[name=esq,limit=1] Health")
            scmd("attribute @e[name=esq,limit=1] minecraft:generic.attack_damage get")
            scmd("data get entity @e[name=esq,limit=1] ArmorItems[0].id")
            scmd("data get entity @e[name=esq,limit=1] ArmorItems[1].id")
            scmd("data get entity @e[name=esq,limit=1] ArmorItems[2].id")
            scmd("data get entity @e[name=esq,limit=1] ArmorItems[3].id")
            scmd("data get entity @e[name=esq,limit=1] ArmorItems[0].tag.Unbreakable")
            scmd("data get entity @e[name=esq,limit=1] Fire")
            scmd("data get entity @e[name=esq,limit=1] Tags")
            scmd("data get entity @e[type=netheritesupremo:skeleton_villager,limit=1] HandItems[0].id")
            scmd("data get entity @e[type=netheritesupremo:skeleton_villager,limit=1] Health")
            scmd("data get entity @e[type=netheritesupremo:skeleton_villager,limit=1] Offers.Recipes[0]")
            scmd("data get entity @e[type=netheritesupremo:skeleton_villager,limit=1] Offers.Recipes[1].buy")
            # dano da bala: cavalo com 1000 de vida, 6 tiros
            scmd("summon minecraft:horse 105 100 108 {NoAI:1b,PersistenceRequired:1b,Attributes:[{Name:\"generic.max_health\",Base:1000d}],Health:1000f,CustomName:'\"alvo\"'}")
            time.sleep(1)
            prev = 1000.0
            dmgs = []
            for _ in range(6):
                r.cmd("summon netheritesupremo:old_gun_bullet 105 100.6 103 {Motion:[0.0d,0.0d,2.0d]}")
                time.sleep(1.6)
                out = r.cmd("data get entity @e[name=alvo,limit=1] Health")
                m = _re.search(r"(-?[\d.]+)f?$", out.strip())
                hp = float(m.group(1)) if m else prev
                dmgs.append(round(prev - hp, 1)); prev = hp
            sk.append(f"dano da bala (6 tiros): {dmgs} min={min(dmgs)} max={max(dmgs)}")
            # obus do tanque: 750 de dano num alvo parado
            scmd("summon minecraft:horse 100 100 112 {NoAI:1b,PersistenceRequired:1b,Attributes:[{Name:\"generic.max_health\",Base:1000d}],Health:1000f,CustomName:'\"alvo2\"'}")
            time.sleep(1)
            scmd("summon netheritesupremo:tank_shell 100 100.9 104 {Motion:[0.0d,0.0d,1.5d]}")
            time.sleep(3)
            scmd("data get entity @e[name=alvo2,limit=1] Health")
            scmd("kill @e[name=alvo2]")
            # esqueletos defendem quando um deles e atacado (o villager leva um golpe de um porco)
            scmd("summon minecraft:pig 108 100 108 {PersistenceRequired:1b,CustomName:'\"agressor\"'}")
            time.sleep(1)
            scmd("data get entity @e[name=vila,limit=1] Health")
            scmd("damage @e[name=vila,limit=1] 4 minecraft:mob_attack by @e[type=minecraft:pig,name=agressor,limit=1]")
            scmd("data get entity @e[name=vila,limit=1] Health")
            time.sleep(12)
            scmd("execute if entity @e[type=minecraft:pig,name=agressor]")
            scmd("kill @e[x=96,y=98,z=96,dx=16,dy=12,dz=16,type=!minecraft:player]")
            # Rei de vila: calmo ate ser atacado
            scmd("summon netheritesupremo:skeleton_king 100 100 106 {VillageKing:1b,PersistenceRequired:1b,CustomName:'\"reivila\"'}")
            time.sleep(2)
            scmd("data get entity @e[name=reivila,limit=1] VillageKing")
            scmd("kill @e[name=reivila]")
            annotate("notice", "old gun / esqueletos", sk)
            # ---- guerra dos esqueletos (modo de teste: sem jogador, 2 ondas de 3)
            wr = []
            def wcmd(t):
                out = r.cmd(t)
                if not t.startswith(("summon", "fill", "kill", "forceload")):
                    wr.append(f"> {t}\n  {out}")
                return out
            wcmd("forceload add 90 90 170 170")
            time.sleep(25)
            wcmd("fill 90 99 90 170 99 170 minecraft:stone")
            wcmd("fill 90 100 90 170 103 170 minecraft:air")
            for (vx, vz) in ((128, 128), (132, 130), (130, 133)):
                wcmd(f"summon minecraft:villager {vx} 100 {vz} {{PersistenceRequired:1b}}")
            wcmd("skeletonwar reset")
            wcmd("skeletonwar test 130 100 130")
            time.sleep(8)
            wcmd("execute if entity @e[type=minecraft:skeleton_horse,x=130,y=100,z=130,distance=..80]")
            wcmd("execute as @e[type=minecraft:skeleton_horse,x=130,y=100,z=130,distance=..80] run data get entity @s Passengers[0].id")
            wcmd("data get entity @e[type=minecraft:skeleton_horse,x=130,y=100,z=130,sort=furthest,limit=1] Pos")
            wcmd("execute if entity @e[type=netheritesupremo:war_tank,x=130,y=100,z=130,distance=..90]")
            wcmd("attribute @e[type=netheritesupremo:war_tank,limit=1] minecraft:generic.max_health get")
            wcmd("data get entity @e[type=netheritesupremo:war_tank,limit=1] Passengers[0].id")
            wcmd("data get entity @e[type=netheritesupremo:war_tank,limit=1] Pos")
            wcmd("execute if entity @e[type=netheritesupremo:tank_shell,x=130,y=100,z=130,distance=..90]")
            time.sleep(3)
            wcmd("data get entity @e[type=minecraft:skeleton_horse,x=130,y=100,z=130,sort=furthest,limit=1] Pos")
            wcmd("data get entity @e[type=netheritesupremo:war_tank,limit=1] Pos")
            wcmd("execute if entity @e[type=minecraft:villager,x=130,y=100,z=130,distance=..50]")
            wcmd("execute if entity @e[type=minecraft:villager,x=130,y=100,z=130,distance=..50]")
            wcmd("execute if entity @e[tag=netheritesupremo_war_skeleton,x=130,y=100,z=130,distance=..80]")
            # os moradores morrem: o lugar tem que ser conquistado
            wcmd("kill @e[type=minecraft:villager,x=130,y=100,z=130,distance=..80]")
            for _ in range(12):
                time.sleep(3)
                state = r.cmd("skeletonwar status")
                if "CONQUERED" in state:
                    break
            wr.append("status apos matar moradores: " + state)
            # lugar conquistado: cavalos somem e aldeoes/saqueadores nao voltam
            wcmd("execute if entity @e[type=minecraft:skeleton_horse,x=130,y=100,z=130,distance=..90]")
            wcmd("execute if entity @e[type=netheritesupremo:war_tank,x=130,y=100,z=130,distance=..90]")
            wcmd("execute if entity @e[tag=netheritesupremo_tank_crew]")
            wcmd("summon minecraft:villager 128 100 128 {PersistenceRequired:1b}")
            wcmd("summon minecraft:pillager 131 100 131 {PersistenceRequired:1b}")
            wcmd("summon minecraft:iron_golem 133 100 128 {PersistenceRequired:1b}")
            time.sleep(6)
            wcmd("execute if entity @e[type=minecraft:villager,x=130,y=100,z=130,distance=..60]")
            wcmd("execute if entity @e[type=minecraft:pillager,x=130,y=100,z=130,distance=..60]")
            wcmd("execute if entity @e[type=minecraft:iron_golem,x=130,y=100,z=130,distance=..60]")
            # lugar conquistado: esqueletos passam a surgir sozinhos
            wcmd("kill @e[type=minecraft:skeleton,x=130,y=100,z=130,distance=..80]")
            wcmd("kill @e[type=minecraft:stray,x=130,y=100,z=130,distance=..80]")
            wcmd("kill @e[type=minecraft:wither_skeleton,x=130,y=100,z=130,distance=..80]")
            time.sleep(60)
            wcmd("execute if entity @e[type=minecraft:skeleton,x=130,y=100,z=130,distance=..80]")
            wcmd("execute if entity @e[type=netheritesupremo:skeleton_villager,x=130,y=100,z=130,distance=..80]")
            wcmd("execute if entity @e[type=minecraft:stray,x=130,y=100,z=130,distance=..80]")
            wcmd("skeletonwar status")
            wcmd("skeletonwar reset")
            wcmd("kill @e[x=90,y=99,z=90,dx=80,dy=12,dz=80,type=!minecraft:player]")
            # tanques isolados (um sem tripulante e um com): tem que andar ate o aldeao parado e mata-lo com o obus
            tk = []
            def tcmd(t):
                out = r.cmd(t)
                if not t.startswith(("summon", "kill")):
                    tk.append(f"> {t}\n  {out}")
                return out
            tcmd("summon minecraft:villager 100 100 140 {NoAI:1b,PersistenceRequired:1b,CustomName:'\"vilaA\"'}")
            tcmd("summon minecraft:villager 115 100 140 {NoAI:1b,PersistenceRequired:1b,CustomName:'\"vilaB\"'}")
            tcmd("summon netheritesupremo:war_tank 100 100 105 {PersistenceRequired:1b,CustomName:'\"tanqueA\"'}")
            tcmd("summon netheritesupremo:war_tank 115 100 105 {PersistenceRequired:1b,CustomName:'\"tanqueB\"',Passengers:[{id:\"minecraft:skeleton\",NoAI:1b,PersistenceRequired:1b}]}")
            for espera in (3, 4, 10):
                time.sleep(espera)
                tk.append(f"--- +{espera}s")
                tcmd("data get entity @e[name=tanqueA,limit=1] Pos")
                tcmd("data get entity @e[name=tanqueB,limit=1] Pos")
                tcmd("execute if entity @e[name=vilaA]")
                tcmd("execute if entity @e[name=vilaB]")
            tcmd("data get entity @e[name=tanqueB,limit=1] Passengers[0].id")
            tcmd("kill @e[type=netheritesupremo:war_tank]")
            tcmd("kill @e[name=vilaA]")
            tcmd("kill @e[name=vilaB]")
            tcmd("kill @e[type=minecraft:skeleton,x=100,y=99,z=100,dx=30,dy=12,dz=30]")
            annotate("notice", "tanque isolado", tk)

            wcmd("forceload remove 90 90 170 170")
            # declaracao real (procura vilas/outposts de verdade) e encerra logo
            wcmd("execute positioned 0 100 0 run skeletonwar declare")
            time.sleep(2)
            wcmd("skeletonwar status")
            wcmd("skeletonwar reset")
            annotate("notice", "guerra dos esqueletos", wr)
            # ---- vila de esqueletos (9 casas, 9 moradores, rei)
            vl = []
            def vcmd(t):
                out = r.cmd(t)
                vl.append(f"> {t}\n  {out}")
                return out
            VBOX = "x=500,y=-64,z=500,dx=500,dy=400,dz=500"
            vcmd("forceload add 700 700 820 840")
            time.sleep(60)
            vcmd("place structure netheritesupremo:skeleton_village 750 70 750")
            for espera in (1, 4, 10):
                time.sleep(espera)
                vl.append(f"--- depois de ~{espera}s")
                vcmd(f"execute if entity @e[type=netheritesupremo:skeleton_villager,{VBOX}]")
                vcmd(f"execute if entity @e[type=netheritesupremo:skeleton_king,{VBOX}]")
            vcmd("execute if entity @e[type=netheritesupremo:skeleton_villager]")
            vcmd("execute if entity @e[type=netheritesupremo:skeleton_king]")
            vcmd("data get entity @e[type=netheritesupremo:skeleton_king,limit=1] Pos")
            vcmd("data get entity @e[type=netheritesupremo:skeleton_king,limit=1] VillageKing")
            vcmd("data get entity @e[type=netheritesupremo:skeleton_king,limit=1] Health")
            # vila natural: acha com locate, carrega a area toda e confere se o rei nasceu la
            lo = vcmd("execute in minecraft:overworld positioned 0 70 0 run locate structure netheritesupremo:skeleton_village")
            ml = _re.search(r"\[(-?\d+), ~, (-?\d+)\]", lo)
            if ml:
                nx, nz = int(ml.group(1)), int(ml.group(2))
                if abs(nx - 750) > 200 or abs(nz - 750) > 200:
                    NBOX = f"x={nx - 70},y=-64,z={nz - 70},dx=140,dy=400,dz=140"
                    vcmd(f"forceload add {nx - 70} {nz - 70} {nx + 70} {nz + 70}")
                    time.sleep(50)
                    vcmd(f"execute if entity @e[type=netheritesupremo:skeleton_villager,{NBOX}]")
                    vcmd(f"execute if entity @e[type=netheritesupremo:skeleton_king,{NBOX}]")
                    vcmd(f"data get entity @e[type=netheritesupremo:skeleton_king,{NBOX},limit=1] Pos")
                    vcmd(f"data get entity @e[type=netheritesupremo:skeleton_king,{NBOX},limit=1] VillageKing")
                    vcmd(f"forceload remove {nx - 70} {nz - 70} {nx + 70} {nz + 70}")
            vcmd("kill @e[type=netheritesupremo:skeleton_king]")
            vcmd("kill @e[type=netheritesupremo:skeleton_villager]")
            vcmd("forceload remove 700 700 820 840")
            annotate("notice", "vila de esqueletos", vl)
            # ---- macas e bolo de netherite + adaptacao da armadura
            ad = []
            def acmd(t):
                out = r.cmd(t)
                if not t.startswith(("summon", "fill", "kill", "time ")):
                    ad.append(f"> {t}\n  {out}")
                return out
            acmd("fill 118 98 94 160 98 112 minecraft:stone")
            acmd("summon minecraft:item 120 100 96 {Item:{id:\"netheritesupremo:netherite_apple\",Count:1b}}")
            acmd("summon minecraft:item 121 100 96 {Item:{id:\"netheritesupremo:enchanted_netherite_apple\",Count:1b}}")
            acmd("summon minecraft:item 122 100 96 {Item:{id:\"netheritesupremo:netherite_cake\",Count:1b}}")
            acmd("setblock 124 99 96 netheritesupremo:netherite_cake[bites=3]")
            acmd("execute if block 124 99 96 netheritesupremo:netherite_cake[bites=3]")
            acmd("execute if entity @e[type=minecraft:item,x=118,y=99,z=94,dx=8,dy=4,dz=4,nbt={Item:{id:\"netheritesupremo:netherite_apple\"}}]")
            acmd("execute if entity @e[type=minecraft:item,x=118,y=99,z=94,dx=8,dy=4,dz=4,nbt={Item:{id:\"netheritesupremo:enchanted_netherite_apple\"}}]")
            acmd("execute if entity @e[type=minecraft:item,x=118,y=99,z=94,dx=8,dy=4,dz=4,nbt={Item:{id:\"netheritesupremo:netherite_cake\"}}]")
            arm = 'ArmorItems:[{id:"minecraft:netherite_boots",Count:1b},{id:"minecraft:netherite_leggings",Count:1b},{id:"minecraft:netherite_chestplate",Count:1b},{id:"minecraft:netherite_helmet",Count:1b}]'
            # A: perto de uma armadura MUITO superior; B: perto de uma armadura mais fraca; C: sozinha
            acmd(f"summon minecraft:armor_stand 130 99 100 {{NoGravity:1b,CustomName:'\"adaptA\"',{arm}}}")
            acmd(f"summon minecraft:armor_stand 150 99 100 {{NoGravity:1b,CustomName:'\"adaptB\"',{arm}}}")
            acmd(f"summon minecraft:armor_stand 140 99 108 {{NoGravity:1b,CustomName:'\"adaptC\"',{arm}}}")
            acmd("summon minecraft:zombie 134 99 100 {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,CustomName:'\"forte\"',Attributes:[{Name:\"generic.armor\",Base:300d},{Name:\"generic.armor_toughness\",Base:150d}],ActiveEffects:[{Id:11,Amplifier:3b,Duration:100000},{Id:5,Amplifier:3b,Duration:100000}]}")
            acmd("summon minecraft:zombie 154 99 100 {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,CustomName:'\"fraco\"',Attributes:[{Name:\"generic.armor\",Base:2d}]}")
            time.sleep(6)
            for who in ("adaptA", "adaptB", "adaptC"):
                acmd(f"attribute @e[name={who},limit=1] minecraft:generic.armor get")
                acmd(f"attribute @e[name={who},limit=1] minecraft:generic.armor_toughness get")
                acmd(f"data get entity @e[name={who},limit=1] ArmorItems[2].tag.NetheriteAdapt")
            acmd("attribute @e[name=forte,limit=1] minecraft:generic.armor get")
            # a adaptacao fica depois que a armadura superior morre
            acmd("kill @e[name=forte]")
            time.sleep(4)
            ad.append("--- depois da morte do portador da armadura superior")
            acmd("attribute @e[name=adaptA,limit=1] minecraft:generic.armor get")
            acmd("data get entity @e[name=adaptA,limit=1] ArmorItems[2].tag.NetheriteAdapt")
            # armadura encantada 2x: os valores e os efeitos escalam
            ench = 'tag:{Enchantments:[{id:"netheritesupremo:multiplier_2x",lvl:1s}]}'
            arm2 = f'ArmorItems:[{{id:"minecraft:netherite_boots",Count:1b,{ench}}},{{id:"minecraft:netherite_leggings",Count:1b,{ench}}},{{id:"minecraft:netherite_chestplate",Count:1b,{ench}}},{{id:"minecraft:netherite_helmet",Count:1b,{ench}}}]'
            acmd(f"summon minecraft:zombie 160 99 108 {{NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,CustomName:'\"adaptD\"',{arm2}}}")
            time.sleep(4)
            acmd("attribute @e[name=adaptD,limit=1] minecraft:generic.armor get")
            acmd("data get entity @e[name=adaptD,limit=1] ActiveEffects")
            acmd("kill @e[name=adaptD]")
            acmd("kill @e[name=fraco]")
            acmd("kill @e[type=minecraft:armor_stand,x=118,y=99,z=94,dx=50,dy=6,dz=20]")
            annotate("notice", "macas, bolo e adaptacao", ad)
            # ---- aliados alienigenas, soldados vs saqueadores/piglins, hibridos
            al = []
            for t in ["fill 18 99 18 34 99 34 minecraft:stone",
                      "fill 18 100 18 34 110 34 minecraft:air",
                      "summon netheritesupremo:precursor_soldier 24 100 24 {CustomName:'\"sold\"',PersistenceRequired:1b}",
                      "summon netheritesupremo:netherite_bomb_robot 26 100 24 {CustomName:'\"bomba\"',PersistenceRequired:1b}",
                      "summon netheritesupremo:robot 28 100 24 {PersistenceRequired:1b}",
                      "summon netheritesupremo:alien_ship 24 104 28 {CustomName:'\"nave\"',PersistenceRequired:1b}",
                      "summon minecraft:pillager 30 100 26 {PersistenceRequired:1b}",
                      "summon minecraft:piglin 20 100 26 {PersistenceRequired:1b}",
                      "summon netheritesupremo:precursor_villager 32 100 32 {PersistenceRequired:1b}",
                      "summon minecraft:villager 33 100 32 {PersistenceRequired:1b}"]:
                al.append(f"> {t}\n  {r.cmd(t)}")
            time.sleep(30)
            for t in ["data get entity @e[type=netheritesupremo:precursor_soldier,name=sold,limit=1] Health",
                      "data get entity @e[type=netheritesupremo:netherite_bomb_robot,name=bomba,limit=1] Health",
                      "data get entity @e[type=netheritesupremo:alien_ship,name=nave,limit=1] Health",
                      "execute if entity @e[type=minecraft:pillager,x=30,y=100,z=26,distance=..30]",
                      "execute if entity @e[type=minecraft:piglin,x=20,y=100,z=26,distance=..30]",
                      "execute if entity @e[type=netheritesupremo:hybrid_villager]",
                      "attribute @e[type=netheritesupremo:precursor_villager,limit=1] minecraft:generic.max_health get",
                      "attribute @e[type=netheritesupremo:precursor_soldier,limit=1] minecraft:generic.max_health get"]:
                al.append(f"> {t}\n  {r.cmd(t)}")
            r.cmd("kill @e[type=netheritesupremo:precursor_soldier]"); r.cmd("kill @e[type=netheritesupremo:alien_ship]"); r.cmd("kill @e[type=netheritesupremo:robot]"); r.cmd("kill @e[type=netheritesupremo:netherite_bomb_robot]")
            annotate("notice", "aliados", al)
            # ---- invasao alienigena (modo de teste: sem jogador, ondas rapidas)
            inv = []
            def icmd(t):
                inv.append(f"> {t}\n  {r.cmd(t)}")
            icmd("invasion reset")
            icmd("invasion test 40 40")
            time.sleep(10)
            for ty in ("precursor_soldier", "netherite_bomb_robot", "alien_ship", "netherbot"):
                icmd(f"execute if entity @e[type=netheritesupremo:{ty},tag=netheritesupremo_invader]")
            icmd("invasion status")
            time.sleep(28)
            icmd("execute if entity @e[type=netheritesupremo:precursor,tag=netheritesupremo_invader]")
            icmd("invasion status")
            icmd("invasion lose")
            icmd("execute if entity @e[tag=netheritesupremo_invader]")
            icmd("fill 30 55 30 50 110 50 minecraft:air replace minecraft:chest")
            icmd("invasion win")
            icmd("invasion status")
            icmd("invasion city 400 400")
            icmd("execute if entity @e[type=netheritesupremo:precursor_villager,x=400,y=64,z=400,distance=..70]")
            icmd("invasion reset")
            annotate("notice", "invasion", inv)
            # novos mobs: ganso, galinha de netherite, aranha colossal
            mob = []
            def mcmd(t):
                mob.append(f"> {t}\n  {r.cmd(t)}")
            r.cmd("forceload add 900 900")
            r.cmd("fill 895 59 895 920 59 920 minecraft:grass_block")
            r.cmd("fill 895 60 895 920 75 920 minecraft:air")
            for ty in ("goose", "netherite_chicken", "colossal_spider"):
                r.cmd(f"summon netheritesupremo:{ty} 905 60 905")
            time.sleep(2)
            for ty, at in (("goose", "max_health"), ("goose", "attack_damage"), ("netherite_chicken", "max_health"),
                           ("netherite_chicken", "attack_damage"), ("colossal_spider", "max_health"),
                           ("colossal_spider", "attack_damage")):
                mcmd(f"attribute @e[type=netheritesupremo:{ty},limit=1] minecraft:generic.{at} get")
            mcmd("execute if entity @e[type=netheritesupremo:colossal_spider,x=905,y=60,z=905,distance=..60]")
            r.cmd("fill 896 60 896 903 62 903 minecraft:cobweb")
            mcmd("fill 896 60 896 903 62 903 minecraft:air replace minecraft:cobweb")
            r.cmd("summon minecraft:chicken 910 60 910")
            r.cmd("kill @e[type=netheritesupremo:goose]")
            time.sleep(1)
            mcmd("execute if entity @e[type=minecraft:item,nbt={Item:{id:\"minecraft:feather\"}}]")
            r.cmd("kill @e[type=minecraft:item]")
            annotate("notice", "novos mobs", mob)
            # mosquito gigante e strongest zombie
            mq = []
            def qcmd(t):
                mq.append(f"> {t}\n  {r.cmd(t)}")
            r.cmd("summon netheritesupremo:giant_mosquito 905 61 905")
            r.cmd("summon netheritesupremo:strongest_zombie 912 60 905")
            r.cmd("summon minecraft:zombie 900 60 912")
            r.cmd("summon minecraft:sheep 906 61 905")
            time.sleep(1)
            for ty, at in (("giant_mosquito", "max_health"), ("giant_mosquito", "attack_damage"),
                           ("strongest_zombie", "max_health"), ("strongest_zombie", "attack_damage")):
                qcmd(f"attribute @e[type=netheritesupremo:{ty},limit=1] minecraft:generic.{at} get")
            r.cmd("summon minecraft:lightning_bolt 900 60 912")
            time.sleep(2)
            qcmd("execute if entity @e[type=netheritesupremo:strongest_zombie,x=900,y=60,z=912,distance=..4]")
            time.sleep(6)
            qcmd("data get entity @e[type=minecraft:sheep,limit=1] Health")
            qcmd("execute if entity @e[type=netheritesupremo:giant_mosquito]")
            r.cmd("kill @e[type=minecraft:item]")
            r.cmd("kill @e[type=netheritesupremo:strongest_zombie]")
            time.sleep(1)
            annotate("notice", "mosquito e zumbi forte", mq)
            # perseguidor, besouro colossal, fungus
            h3 = []
            def hcmd(t):
                h3.append(f"> {t}\n  {r.cmd(t)}")
            for ty in ("stalker", "colossal_beetle", "fungus"):
                r.cmd(f"summon netheritesupremo:{ty} 905 60 890")
            time.sleep(1)
            for ty, at in (("stalker", "max_health"), ("stalker", "attack_damage"), ("colossal_beetle", "max_health"),
                           ("colossal_beetle", "attack_damage"), ("fungus", "max_health"), ("fungus", "attack_damage")):
                hcmd(f"attribute @e[type=netheritesupremo:{ty},limit=1] minecraft:generic.{at} get")
            hcmd("damage @e[type=netheritesupremo:colossal_beetle,limit=1] 20 minecraft:generic")
            hcmd("data get entity @e[type=netheritesupremo:colossal_beetle,limit=1] Health")
            annotate("notice", "perseguidor besouro fungus", h3)
            # anomalocaris novo e guardiao ancestral
            g4 = []
            def gcmd(t):
                g4.append(f"> {t}\n  {r.cmd(t)}")
            r.cmd("summon netheritesupremo:ancient_guardian 905 60 870")
            r.cmd("summon netheritesupremo:stone_guardian 910 60 870")
            r.cmd("summon netheritesupremo:anomalocaris 905 60 860 {NoAI:1b}")
            time.sleep(1)
            for ty, at in (("anomalocaris", "max_health"), ("anomalocaris", "attack_damage"), ("ancient_guardian", "max_health"),
                           ("ancient_guardian", "attack_damage"), ("stone_guardian", "max_health")):
                gcmd(f"attribute @e[type=netheritesupremo:{ty},limit=1] minecraft:generic.{at} get")
            gcmd("damage @e[type=netheritesupremo:ancient_guardian,limit=1] 100 minecraft:arrow")
            gcmd("damage @e[type=netheritesupremo:ancient_guardian,limit=1] 1300 minecraft:generic")
            time.sleep(2)
            gcmd("data get entity @e[type=netheritesupremo:ancient_guardian,limit=1] Enraged")
            gcmd("data get entity @e[type=netheritesupremo:ancient_guardian,limit=1] Health")
            # guardiao ancestral verdadeiro e O Abismo
            r.cmd("summon netheritesupremo:ancestral_guardian 915 60 870")
            r.cmd("summon netheritesupremo:the_abyss 925 60 870")
            r.cmd("execute in netheritesupremo:black_realm run summon netheritesupremo:the_abyss 0 100 0")
            time.sleep(1)
            for ty, at in (("ancestral_guardian", "max_health"), ("ancestral_guardian", "attack_damage"), ("the_abyss", "max_health"),
                           ("the_abyss", "attack_damage"), ("abyss_spawn", "max_health")):
                gcmd(f"attribute @e[type=netheritesupremo:{ty},limit=1] minecraft:generic.{at} get")
            gcmd("execute if entity @e[type=netheritesupremo:the_abyss] run say abismo existe (esperado: so na terra negra)")
            gcmd("locate structure netheritesupremo:ancestral_temple")
            gcmd("execute in netheritesupremo:black_realm run locate structure netheritesupremo:abyss_sanctum")
            r.cmd("summon netheritesupremo:wood_stalker 935 60 870")
            time.sleep(1)
            for at in ("max_health", "attack_damage"):
                gcmd(f"attribute @e[type=netheritesupremo:wood_stalker,limit=1] minecraft:generic.{at} get")
            gcmd("data get entity @e[type=netheritesupremo:wood_stalker,limit=1] Tame")
            r.cmd("summon netheritesupremo:ancient_wood 945 60 870")
            r.cmd("summon netheritesupremo:fungus_stalker 955 60 870")
            time.sleep(1)
            for ty in ("ancient_wood", "fungus_stalker"):
                for at in ("max_health", "attack_damage"):
                    gcmd(f"attribute @e[type=netheritesupremo:{ty},limit=1] minecraft:generic.{at} get")
            gcmd("damage @e[type=netheritesupremo:ancient_wood,limit=1] 4700 minecraft:generic")
            time.sleep(1)
            gcmd("data get entity @e[type=netheritesupremo:ancient_wood,limit=1] Health")
            gcmd("data get entity @e[type=netheritesupremo:ancient_wood,limit=1] TotemUsed")
            r.cmd("summon netheritesupremo:hunter 965 60 870")
            time.sleep(1)
            for at in ("max_health", "attack_damage", "movement_speed"):
                gcmd(f"attribute @e[type=netheritesupremo:hunter,limit=1] minecraft:generic.{at} get")
            gcmd("data get entity @e[type=netheritesupremo:hunter,limit=1] HandItems[0].id")
            gcmd("locate structure netheritesupremo:hunter_cabin")
            r.cmd("summon netheritesupremo:headless_horseman 975 60 870")
            time.sleep(1)
            for at in ("max_health", "attack_damage"):
                gcmd(f"attribute @e[type=netheritesupremo:headless_horseman,limit=1] minecraft:generic.{at} get")
            gcmd("attribute @e[type=netheritesupremo:hunter,limit=1] minecraft:generic.movement_speed get")
            gcmd("execute if entity @e[type=netheritesupremo:horseman_steed] run say steed existe")
            gcmd("data get entity @e[type=netheritesupremo:headless_horseman,limit=1] HandItems[0].id")
            gcmd("kill @e[type=netheritesupremo:horseman_steed]")
            gcmd("damage @e[type=netheritesupremo:headless_horseman,limit=1] 2500 minecraft:generic")
            time.sleep(1)
            gcmd("execute if entity @e[type=netheritesupremo:headless_pup] run say filhote nasceu")
            gcmd("attribute @e[type=netheritesupremo:headless_pup,limit=1] minecraft:generic.max_health get")
            # parasitas (1.67.0)
            for i, ty in enumerate(("worm", "cow", "pig", "chicken", "zombie", "skeleton", "creeper", "spider", "player", "enderman")):
                r.cmd(f"summon netheritesupremo:parasite_{ty} {985 + i * 2} 60 870 {{NoAI:1b}}")
            time.sleep(1)
            for ty in ("worm", "cow", "pig", "chicken", "zombie", "skeleton", "creeper", "spider", "player", "enderman"):
                gcmd(f"attribute @e[type=netheritesupremo:parasite_{ty},limit=1] minecraft:generic.max_health get")
            # infestacao: vaca infestada que morre vira vaca parasita
            gcmd("kill @e[type=netheritesupremo:parasite_cow]")
            r.cmd("summon minecraft:cow 1010 60 870 {NoAI:1b,Tags:[\"parasite_test\"]}")
            time.sleep(1)
            gcmd("effect give @e[type=minecraft:cow,tag=parasite_test,limit=1] netheritesupremo:infestation 60 0")
            gcmd("damage @e[type=minecraft:cow,tag=parasite_test,limit=1] 100 minecraft:generic")
            time.sleep(1)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_cow] run say vaca virou parasita")
            # mob sem versao parasita ganha Parasitado; jogador nao recebe os efeitos
            r.cmd("summon minecraft:villager 1012 60 870 {NoAI:1b,Tags:[\"parasite_test2\"]}")
            time.sleep(1)
            gcmd("effect give @e[type=minecraft:villager,tag=parasite_test2,limit=1] netheritesupremo:parasitized 60 0")
            gcmd("execute if entity @e[type=minecraft:villager,tag=parasite_test2,nbt={ActiveEffects:[{Id:-1}]}] run say x")
            gcmd("data get entity @e[type=minecraft:villager,tag=parasite_test2,limit=1] ActiveEffects")
            gcmd("kill @e[type=netheritesupremo:parasite_worm]")
            # liquido vermelho infecta mob que encosta; porco infestado que morre vira porco parasita
            gcmd("setblock 1030 60 870 netheritesupremo:parasite_blood")
            r.cmd("summon minecraft:pig 1030 60 870 {Tags:[\"parasite_test3\"]}")
            time.sleep(2)
            gcmd("data get entity @e[type=minecraft:pig,tag=parasite_test3,limit=1] ActiveEffects")
            gcmd("damage @e[type=minecraft:pig,tag=parasite_test3,limit=1] 100 minecraft:generic")
            time.sleep(1)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_pig] run say porco virou parasita")
            # fases: passa 12 dias e o zumbi parasita deve estar na fase 3 (vida 40 -> 100)
            r.cmd("summon netheritesupremo:parasite_zombie 1040 60 870 {NoAI:1b,Tags:[\"parasite_test4\"]}")
            time.sleep(1)
            gcmd("time add 12d")
            time.sleep(2)
            gcmd("attribute @e[type=netheritesupremo:parasite_zombie,tag=parasite_test4,limit=1] minecraft:generic.max_health get")
            # jogador parasita: equipamento da fase 3 (espada de obsidiana) e fase atual
            r.cmd("summon netheritesupremo:parasite_player 1050 60 870 {NoAI:1b,Tags:[\"parasite_test5\"]}")
            time.sleep(2)
            gcmd("data get entity @e[type=netheritesupremo:parasite_player,tag=parasite_test5,limit=1] HandItems[0].id")
            gcmd("data get entity @e[type=netheritesupremo:parasite_player,tag=parasite_test5,limit=1] ArmorItems[2].id")
            gcmd("time set 1000")
            # 1.69.0: infectados do ar, vermes ao morrer, surto natural (mais de 10 infectados)
            r.cmd("summon netheritesupremo:parasite_totem 1060 60 870 {NoAI:1b}")
            r.cmd("summon netheritesupremo:parasite_bloom 1070 60 870 {NoAI:1b}")
            r.cmd("summon minecraft:cow 1065 60 870 {NoAI:1b,Tags:[\"parasite_test6\"]}")
            time.sleep(2)
            for ty in ("totem", "bloom"):
                gcmd(f"attribute @e[type=netheritesupremo:parasite_{ty},limit=1] minecraft:generic.max_health get")
            gcmd("execute if entity @e[type=minecraft:cow,tag=parasite_test6] run say vaca nao virou")
            gcmd("attribute @e[type=netheritesupremo:parasite_enderman,limit=1] minecraft:generic.max_health get")
            gcmd("kill @e[type=netheritesupremo:parasite_zombie]")
            time.sleep(1)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_worm] run say vermes sairam")
            for i in range(11):
                r.cmd(f"summon netheritesupremo:parasite_chicken {1080 + i} 60 870 {{NoAI:1b}}")
            time.sleep(7)
            gcmd("parasite status")
            # 1.70.0: warden, wither, golem de ferro e de netherite infectados
            for i, ty in enumerate(("warden", "wither", "iron_golem", "netherite_golem")):
                r.cmd(f"summon netheritesupremo:parasite_{ty} {1100 + i * 6} 60 870 {{NoAI:1b}}")
            time.sleep(2)
            for ty in ("warden", "wither", "iron_golem", "netherite_golem"):
                gcmd(f"attribute @e[type=netheritesupremo:parasite_{ty},limit=1] minecraft:generic.max_health get")
            r.cmd("summon minecraft:iron_golem 1130 60 870 {NoAI:1b,Tags:[\"parasite_test7\"]}")
            time.sleep(1)
            gcmd("effect give @e[type=minecraft:iron_golem,tag=parasite_test7,limit=1] netheritesupremo:infestation 60 0")
            gcmd("damage @e[type=minecraft:iron_golem,tag=parasite_test7,limit=1] 1000 minecraft:generic")
            time.sleep(1)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_iron_golem] run say golem virou parasita")
            # 1.71.0: ovelha, lobo e zumbi forte infectados + warden sem despawn
            for i, ty in enumerate(("sheep", "wolf", "strongest_zombie", "warden")):
                r.cmd(f"summon netheritesupremo:parasite_{ty} {1140 + i * 6} 60 870 {{NoAI:1b}}")
            time.sleep(2)
            for ty in ("sheep", "wolf", "strongest_zombie"):
                gcmd(f"attribute @e[type=netheritesupremo:parasite_{ty},limit=1] minecraft:generic.max_health get")
            r.cmd("summon netheritesupremo:parasite_warden 1180 60 870")
            r.cmd("summon minecraft:warden 1186 60 870")
            time.sleep(8)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_warden,x=1180,y=60,z=870,distance=..80] run say warden parasita ainda existe")
            r.cmd("summon netheritesupremo:strongest_zombie 1200 60 870 {NoAI:1b,Tags:[\"parasite_test8\"]}")
            time.sleep(1)
            gcmd("effect give @e[type=netheritesupremo:strongest_zombie,tag=parasite_test8,limit=1] netheritesupremo:infestation 60 0")
            gcmd("damage @e[type=netheritesupremo:strongest_zombie,tag=parasite_test8,limit=1] 1000 minecraft:generic")
            time.sleep(1)
            # 1.72.0: meteoro de sangue, ritual (lider + esqueletos/enderman) e golem feito por parasita
            r.cmd("forceload add 1210 850 1370 890")
            r.cmd("summon netheritesupremo:parasite_player 1240 60 870")
            for i in range(3):
                r.cmd(f"summon netheritesupremo:parasite_skeleton {1236 + i * 3} 60 874")
            r.cmd("summon netheritesupremo:parasite_enderman 1244 60 866")
            time.sleep(2)
            gcmd("execute positioned 1240 60 870 run parasite ritual")
            time.sleep(4)
            gcmd("execute positioned 1240 60 870 run parasite ritual")
            gcmd("execute positioned 1230 60 870 run parasite meteor")
            time.sleep(8)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_meteor] run say meteoro ainda caindo")
            # 1.73.0: aldeao e vendedor ambulante parasitas
            for i, ty in enumerate(("villager", "wandering_trader")):
                r.cmd(f"summon netheritesupremo:parasite_{ty} {1280 + i * 6} 60 870 {{NoAI:1b}}")
            time.sleep(2)
            for ty in ("villager", "wandering_trader"):
                gcmd(f"attribute @e[type=netheritesupremo:parasite_{ty},limit=1] minecraft:generic.max_health get")
            gcmd("data get entity @e[type=netheritesupremo:parasite_wandering_trader,limit=1] HandItems")
            r.cmd("summon minecraft:villager 1300 60 870 {NoAI:1b,Tags:[\"parasite_test9\"]}")
            time.sleep(1)
            gcmd("effect give @e[type=minecraft:villager,tag=parasite_test9,limit=1] netheritesupremo:infestation 60 0")
            gcmd("damage @e[type=minecraft:villager,tag=parasite_test9,limit=1] 1000 minecraft:generic")
            time.sleep(1)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_villager,x=1300,y=60,z=870,distance=..6] run say aldeao virou parasita")
            # 1.74.0: jogador parasita com totens/macas/pocoes (so confirma que nasce e guarda os dados)
            r.cmd("summon netheritesupremo:parasite_player 1320 60 870 {NoAI:1b}")
            time.sleep(3)
            gcmd("data get entity @e[type=netheritesupremo:parasite_player,x=1320,y=60,z=870,distance=..5,limit=1] Totems")
            gcmd("data get entity @e[type=netheritesupremo:parasite_player,x=1320,y=60,z=870,distance=..5,limit=1] PotionKit")
            # 1.75.0: hunter parasita, robo/precursor imunes
            r.cmd("summon netheritesupremo:parasite_hunter 1350 60 870 {NoAI:1b}")
            r.cmd("summon netheritesupremo:robot 1356 60 870 {NoAI:1b,Tags:[\"parasite_test10\"]}")
            time.sleep(2)
            gcmd("attribute @e[type=netheritesupremo:parasite_hunter,limit=1] minecraft:generic.max_health get")
            gcmd("effect give @e[type=netheritesupremo:robot,tag=parasite_test10,limit=1] netheritesupremo:infestation 30 0")
            gcmd("execute if entity @e[type=netheritesupremo:robot,tag=parasite_test10,nbt={ActiveEffects:[{}]}] run say robo recebeu efeito (deveria ser imune)")
            # 1.76.0: meteoro maior com parasitas e soros de fase
            r.cmd("forceload add 1380 850 1420 890")
            r.cmd("summon netheritesupremo:parasite_zombie 1400 60 870 {NoAI:1b}")
            time.sleep(1)
            gcmd("give @a netheritesupremo:parasite_accelerator_serum 1")
            gcmd("execute positioned 1400 60 870 run parasite meteor")
            time.sleep(10)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_worm,x=1420,y=60,z=890,distance=..40] run say meteoro soltou vermes")
            # 1.77.0: parasitas novos (rastejador, cao, matriarca)
            r.cmd("forceload add 1430 850 1480 890")
            for i, ty in enumerate(("crawler", "hound", "brood_mother")):
                r.cmd(f"summon netheritesupremo:parasite_{ty} {1440 + i * 8} 60 870 {{NoAI:1b}}")
            time.sleep(2)
            for ty in ("crawler", "hound", "brood_mother"):
                gcmd(f"attribute @e[type=netheritesupremo:parasite_{ty},limit=1] minecraft:generic.max_health get")
            # 1.78.0: arvore parasita (coracao, conversao de terra/agua, fases e crescimento)
            r.cmd("forceload add 1490 850 1530 890")
            time.sleep(1)
            r.cmd("fill 1490 56 855 1520 59 885 minecraft:dirt")
            r.cmd("fill 1490 60 855 1520 75 885 minecraft:air")
            r.cmd("fill 1503 59 863 1507 59 867 minecraft:water")
            r.cmd("setblock 1500 60 870 netheritesupremo:parasite_tree")
            time.sleep(25)
            gcmd("data get block 1500 60 870 Consumed")
            gcmd("execute if block 1500 61 870 netheritesupremo:parasite_log run say arvore fase 1 tem tronco")
            gcmd("data modify block 1500 60 870 Consumed set value 2600")
            time.sleep(8)
            gcmd("execute if block 1500 64 870 netheritesupremo:parasite_log run say arvore fase 3 cresceu")
            gcmd("execute if block 1500 59 870 netheritesupremo:parasite_dirt run say terra virou parasita")
            gcmd("execute if block 1505 59 865 netheritesupremo:parasite_blood run say agua virou sangue")
            gcmd("data get block 1500 60 870 Consumed")
            # 1.79.0: assimilados (quimera, abominacao, amalgama), arvore nasce do sangue + madeira
            r.cmd("forceload add 1540 850 1580 890")
            for i, ty in enumerate(("chimera", "abomination", "amalgam")):
                r.cmd(f"summon netheritesupremo:parasite_{ty} {1545 + i * 8} 60 870 {{NoAI:1b}}")
            time.sleep(2)
            for ty in ("chimera", "abomination", "amalgam"):
                gcmd(f"attribute @e[type=netheritesupremo:parasite_{ty},limit=1] minecraft:generic.max_health get")
            r.cmd("fill 1540 56 855 1560 59 885 minecraft:dirt")
            r.cmd("setblock 1555 60 875 minecraft:oak_log")
            r.cmd("setblock 1556 60 875 netheritesupremo:parasite_blood")
            time.sleep(40)
            gcmd("execute if block 1555 60 875 netheritesupremo:parasite_tree run say sangue encostou na madeira e nasceu arvore")
            # 1.80.0: guerreiro -> aldeao parasita; umbral e chefe -> vendedor parasita
            for i, ty in enumerate(("guerreiro_villager", "umbral_merchant", "chefe_villager")):
                r.cmd(f"summon netheritesupremo:{ty} {1545 + i * 3} 62 880 {{NoAI:1b,Tags:[\"asm{i}\"]}}")
            time.sleep(1)
            for i in range(3):
                gcmd(f"effect give @e[tag=asm{i},limit=1] netheritesupremo:infestation 60 0")
                gcmd(f"kill @e[tag=asm{i},limit=1]")
            time.sleep(2)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_villager,x=1545,y=62,z=880,distance=..6] run say guerreiro virou aldeao parasita")
            gcmd("execute if entity @e[type=netheritesupremo:parasite_wandering_trader,x=1551,y=62,z=880,distance=..6] run say umbral/chefe viraram vendedor parasita")
            # 1.81.0: estruturas de ritual e chuva de meteoros
            r.cmd("forceload add 1590 850 1655 890")
            time.sleep(1)
            for i in range(4):
                gcmd(f"execute positioned {1600 + i * 15} 62 870 run parasite structure {i}")
            time.sleep(3)
            gcmd("execute if block 1599 62 870 minecraft:hay_block run say efigie de palha montada")
            gcmd("execute if entity @e[type=minecraft:villager,x=1598,y=62,z=872,distance=..4] run say aldeao dentro do cercado")
            gcmd("execute if block 1615 63 870 minecraft:wither_skeleton_skull run say circulo de velas montado")
            gcmd("execute if block 1630 62 870 minecraft:bone_block run say totem de ossos montado")
            gcmd("execute if block 1645 62 870 minecraft:soul_campfire run say circulo de espantalhos montado")
            gcmd("execute positioned 1600 60 870 run parasite shower")
            time.sleep(5)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_meteor] run say meteoros da chuva em queda")
            # 1.82.0: lulas, estourador, traca mini boss, pillager imune, aranha com pulo
            r.cmd("forceload add 1660 850 1700 890")
            for i, ty in enumerate(("squid", "glow_squid", "burster", "silverfish")):
                r.cmd(f"summon netheritesupremo:parasite_{ty} {1665 + i * 6} 62 870 {{NoAI:1b}}")
            time.sleep(2)
            for ty in ("squid", "glow_squid", "burster", "silverfish"):
                gcmd(f"attribute @e[type=netheritesupremo:parasite_{ty},limit=1] minecraft:generic.max_health get")
            r.cmd("summon minecraft:pillager 1665 62 880 {NoAI:1b,Tags:[\"pil\"]}")
            r.cmd("summon minecraft:squid 1672 62 880 {NoAI:1b,Tags:[\"lula\"]}")
            r.cmd("summon minecraft:silverfish 1678 62 880 {NoAI:1b,Tags:[\"traca\"]}")
            time.sleep(1)
            gcmd("effect give @e[tag=pil,limit=1] netheritesupremo:infestation 30 0")
            gcmd("execute if entity @e[tag=pil,nbt={ActiveEffects:[{}]}] run say pillager recebeu efeito (deveria ser imune)")
            gcmd("effect give @e[tag=lula,limit=1] netheritesupremo:infestation 30 0")
            gcmd("kill @e[tag=lula,limit=1]")
            gcmd("kill @e[tag=traca,limit=1]")
            time.sleep(2)
            gcmd("execute if entity @e[type=netheritesupremo:parasite_squid,x=1672,y=62,z=880,distance=..5] run say lula virou lula parasita")
            # 1.83.0: bruxa parasita, sem filhotes, armas novas
            r.cmd("summon netheritesupremo:parasite_witch 1690 62 880 {NoAI:1b}")
            r.cmd("summon netheritesupremo:parasite_zombie 1692 62 870 {IsBaby:1b,NoAI:1b}")
            r.cmd("summon netheritesupremo:parasite_cow 1694 62 870 {Age:-24000,NoAI:1b}")
            time.sleep(2)
            gcmd("attribute @e[type=netheritesupremo:parasite_witch,limit=1] minecraft:generic.max_health get")
            gcmd("execute if entity @e[type=netheritesupremo:parasite_zombie,nbt={IsBaby:1b}] run say ERRO: zumbi parasita filhote")
            gcmd("execute if entity @e[type=netheritesupremo:parasite_cow,nbt={Age:-24000}] run say ERRO: vaca parasita filhote")
            gcmd("give @a netheritesupremo:uzi 1")
            gcmd("give @a netheritesupremo:ak 1")
            gcmd("give @a netheritesupremo:rpg 1")
            # 1.84.0: zumbis, esqueletos e jogador parasita usam as armas novas
            r.cmd('summon minecraft:skeleton 1696 62 880 {NoAI:1b,HandItems:[{id:"netheritesupremo:ak",Count:1b},{}],Tags:["skgun"]}')
            r.cmd('summon minecraft:zombie 1698 62 880 {NoAI:1b,HandItems:[{id:"netheritesupremo:rpg",Count:1b},{}],Tags:["zgun"]}')
            r.cmd("summon netheritesupremo:parasite_player 1694 62 884 {NoAI:1b}")
            time.sleep(2)
            gcmd("execute if entity @e[tag=skgun,nbt={HandItems:[{id:\"netheritesupremo:ak\"}]}] run say esqueleto segura AK")
            gcmd("execute if entity @e[tag=zgun,nbt={HandItems:[{id:\"netheritesupremo:rpg\"}]}] run say zumbi segura RPG")
            # 1.85.0: criaturas do covil + novos parasitas (summon sem IA, itens, blocos, efeitos)
            r.cmd("forceload add 1720 850 1760 890")
            time.sleep(2)
            for i, name in enumerate(["shadow_person", "ghost", "demon", "cambion", "snake", "black_dog",
                                      "raven", "owl", "toad", "parasite_head", "parasite_gnat", "parasite_bomber",
                                      "parasite_blaze", "parasite_rooter", "broom"]):
                r.cmd(f"summon netheritesupremo:{name} {1724 + i * 2} 62 872 {{NoAI:1b}}")
            time.sleep(2)
            for name in ["ghost", "demon", "black_dog", "owl", "toad", "parasite_head", "parasite_rooter", "broom"]:
                gcmd(f"execute unless entity @e[type=netheritesupremo:{name}] run say ERRO: {name} nao existe")
            gcmd("give @a netheritesupremo:broom 1")
            gcmd("give @a netheritesupremo:crystal_ball 1")
            gcmd("give @a netheritesupremo:biome_purifier 1")
            gcmd("give @a minecraft:diamond_chestplate{Enchantments:[{id:\"netheritesupremo:magic_protection\",lvl:4}]} 1")
            for eff in ["curse_solar_hatred", "curse_hydrophobia", "curse_overheating", "curse_lightning_rod", "curse_darkness",
                        "curse_misfortune", "curse_paranoia"]:
                gcmd(f"effect give @a netheritesupremo:{eff} 5 0")
            r.cmd("setblock 1730 62 876 netheritesupremo:crystal_ball")
            r.cmd("setblock 1740 62 876 netheritesupremo:biome_purifier")
            time.sleep(3)
            gcmd("execute if block 1730 62 876 netheritesupremo:crystal_ball run say bola de cristal colocada")
            gcmd("execute if block 1740 62 876 netheritesupremo:biome_purifier run say purificador colocado")
            r.cmd("summon minecraft:phantom 1750 70 880 {NoAI:1b,Tags:[\"infph\"]}")
            r.cmd("summon minecraft:blaze 1752 62 880 {NoAI:1b,Tags:[\"infbl\"]}")
            r.cmd("summon minecraft:bat 1754 62 880 {NoAI:1b,Tags:[\"infbat\"]}")
            time.sleep(2)
            # 1.86.0: Dr. Doom, Totem de Netherite
            r.cmd("summon netheritesupremo:dr_doom 1772 62 872 {NoAI:1b}")
            gcmd("give @a netheritesupremo:netherite_totem 1")
            time.sleep(2)
            gcmd("execute unless entity @e[type=netheritesupremo:dr_doom] run say ERRO: dr_doom nao existe")
            gcmd("data get entity @e[type=netheritesupremo:dr_doom,limit=1] DoomPool")
            # 1.87.0: Strongest Zombie escalavel (luta, quebra blocos, agarra)
            r.cmd("summon netheritesupremo:strongest_zombie 1780 62 872 {Tags:[\"szfight\"]}")
            time.sleep(2)
            gcmd("execute unless entity @e[type=netheritesupremo:strongest_zombie,tag=szfight] run say ERRO: strongest_zombie nao existe")
            gcmd("data get entity @e[type=netheritesupremo:strongest_zombie,tag=szfight,limit=1] SzFight")
            gcmd("attribute @e[type=netheritesupremo:strongest_zombie,tag=szfight,limit=1] minecraft:generic.max_health get")
            # 1.88.0: Cthulhu (dormindo, acorda com explosao) e Dr. Doom imune a /kill
            r.cmd("forceload add 1790 850 1830 890")
            time.sleep(2)
            r.cmd("summon netheritesupremo:cthulhu 1800 62 872 {NoAI:1b,Dormant:1b}")
            time.sleep(2)
            gcmd("execute unless entity @e[type=netheritesupremo:cthulhu] run say ERRO: cthulhu nao existe")
            gcmd("data get entity @e[type=netheritesupremo:cthulhu,limit=1] Dormant")
            gcmd("data get entity @e[type=netheritesupremo:cthulhu,limit=1] CthulhuPool")
            r.cmd("summon minecraft:tnt 1800 62 880 {Fuse:5}")
            time.sleep(3)
            gcmd("data get entity @e[type=netheritesupremo:cthulhu,limit=1] Dormant")
            r.cmd("kill @e[type=netheritesupremo:dr_doom]")
            time.sleep(1)
            gcmd("execute unless entity @e[type=netheritesupremo:dr_doom] run say ERRO: dr_doom morreu com /kill")
            gcmd("data get entity @e[type=netheritesupremo:dr_doom,limit=1] DoomTotemUsed")
            # 1.89.0: Filho do Cthulhu (selvagem nao morre; vira pet de quem vence)
            r.cmd("summon netheritesupremo:cthulhu_son 1810 62 872 {NoAI:1b,Tags:[\"son1\"]}")
            time.sleep(2)
            gcmd("execute unless entity @e[type=netheritesupremo:cthulhu_son,tag=son1] run say ERRO: cthulhu_son nao existe")
            r.cmd("damage @e[type=netheritesupremo:cthulhu_son,tag=son1,limit=1] 300000 minecraft:generic")
            time.sleep(1)
            gcmd("execute unless entity @e[type=netheritesupremo:cthulhu_son,tag=son1] run say ERRO: filho selvagem morreu sem ser domesticado")
            gcmd("data get entity @e[type=netheritesupremo:cthulhu_son,tag=son1,limit=1] SonPool")
            gcmd("data get entity @e[type=netheritesupremo:cthulhu_son,tag=son1,limit=1] Owner")
            # 1.90.0: Gigant Crab e Garra do Caranguejo
            r.cmd("summon netheritesupremo:giant_crab 1820 62 872 {NoAI:1b,Tags:[\"crab1\"]}")
            time.sleep(2)
            gcmd("execute unless entity @e[type=netheritesupremo:giant_crab,tag=crab1] run say ERRO: giant_crab nao existe")
            gcmd("attribute @e[type=netheritesupremo:giant_crab,tag=crab1,limit=1] minecraft:generic.max_health get")
            r.cmd("loot spawn 1820 70 880 loot netheritesupremo:entities/giant_crab")
            time.sleep(1)
            gcmd("execute unless entity @e[type=minecraft:item,nbt={Item:{id:\"netheritesupremo:crab_claw\"}}] run say ERRO: garra nao dropou")
            # 1.90.1: vida real do Cthulhu e do filho (nao 1024)
            gcmd("data get entity @e[type=netheritesupremo:cthulhu,limit=1] Health")
            gcmd("data get entity @e[type=netheritesupremo:cthulhu_son,tag=son1,limit=1] Health")
            r.cmd("forceload add 1790 850 1830 890")
            time.sleep(2)
            for n,t2 in [("tribe_chief","1800"),("cyclops_skeleton","1804"),("scorpion","1808"),("nether_fusion","1812")]:
                gcmd(f"summon netheritesupremo:{n} {t2} 62 872 {{NoAI:1b,Tags:[\"x191\"]}}")
            gcmd("summon netheritesupremo:tribe_member 1816 62 872 {NoAI:1b,Tags:[\"x191\"]}")
            gcmd("summon netheritesupremo:scorpion_baby 1820 62 872 {NoAI:1b,Tags:[\"x191\"]}")
            time.sleep(3)
            for n in ["tribe_chief","cyclops_skeleton","scorpion","nether_fusion","tribe_member","scorpion_baby"]:
                gcmd(f"execute unless entity @e[type=netheritesupremo:{n},tag=x191] run say ERRO: {n} nao surgiu")
            gcmd("kill @e[tag=x191]")
            # 1.92.0: biomas de caverna
            for n,t2 in [("cave_dweller","1800"),("faceless","1804"),("lemon_creature","1808"),("diamond_golem","1812")]:
                gcmd(f"summon netheritesupremo:{n} {t2} 62 876 {{NoAI:1b,Tags:[\"cv192\"]}}")
            time.sleep(3)
            for n in ["cave_dweller","faceless","lemon_creature","diamond_golem"]:
                gcmd(f"execute unless entity @e[type=netheritesupremo:{n},tag=cv192] run say ERRO: {n} nao surgiu")
            gcmd("kill @e[tag=cv192]")
            for b in ["horror_stone","lemon_stone","lime_stone","lemon_ore","lemon_leaves","lemon_sapling"]:
                gcmd(f"setblock 1800 70 880 netheritesupremo:{b}")
                gcmd(f"execute unless block 1800 70 880 netheritesupremo:{b} run say ERRO: bloco {b} nao existe")
            gcmd("setblock 1800 70 880 minecraft:air")
            gcmd("cavebiome terror")
            gcmd("cavebiome limao")
            gcmd("cavebiome diamante")
            # 1.92.2: a geracao natural das regioes realmente troca a pedra?
            cave_out = []
            for kn, cmdn, blk2 in [("terror", "terror", "horror_stone"), ("limao", "limao", "lemon_stone"), ("diamante", "diamante", "minecraft:diamond_block")]:
                reply = r.cmd(f"cavebiome {cmdn}")
                mm = re.search(r"x=(-?\d+) z=(-?\d+)", reply)
                cave_out.append(f"{kn}: {reply}")
                if not mm:
                    continue
                cx, cz = int(mm.group(1)), int(mm.group(2))
                r.cmd(f"forceload add {cx - 24} {cz - 24} {cx + 24} {cz + 24}")
                time.sleep(25)
                full = blk2 if ":" in blk2 else f"netheritesupremo:{blk2}"
                cnt = r.cmd(f"fill {cx - 8} -30 {cz - 8} {cx + 7} -15 {cz + 7} minecraft:glass replace {full}")
                cave_out.append(f"  contagem {full}: {cnt}")
                r.cmd(f"forceload remove {cx - 24} {cz - 24} {cx + 24} {cz + 24}")
            annotate("warning", "regioes de caverna", cave_out)
            # 1.93.0: ciclope gladiador
            gcmd('summon netheritesupremo:cyclops_gladiator 1800 62 884 {NoAI:1b,Tags:["gl193"]}')
            time.sleep(2)
            gcmd("execute unless entity @e[type=netheritesupremo:cyclops_gladiator,tag=gl193] run say ERRO: gladiador nao surgiu")
            gcmd("attribute @e[type=netheritesupremo:cyclops_gladiator,limit=1] minecraft:generic.max_health get")
            gcmd("data get entity @e[type=netheritesupremo:cyclops_gladiator,limit=1] HandItems[0].id")
            gcmd("data get entity @e[type=netheritesupremo:cyclops_gladiator,limit=1] ArmorItems[3].id")
            gcmd("kill @e[tag=gl193]")
            # 1.94.0: oceano primordial, limao, submarino
            for mob in ["lime_monster","lemon_monster","omnidens","lemon_fish","lime_fish","submarine"]:
                gcmd('summon netheritesupremo:%s 1810 62 876 {NoAI:1b,Tags:["cv194"]}' % mob)
            time.sleep(2)
            for mob in ["lime_monster","lemon_monster","omnidens","lemon_fish","lime_fish","submarine"]:
                gcmd("execute unless entity @e[type=netheritesupremo:%s,tag=cv194] run say ERRO: %s nao surgiu" % (mob, mob))
            gcmd("attribute @e[type=netheritesupremo:lime_monster,limit=1] minecraft:generic.max_health get")
            gcmd("attribute @e[type=netheritesupremo:lime_monster,limit=1] minecraft:generic.attack_damage get")
            gcmd("kill @e[tag=cv194]")
            for blk_id in ["primordial_stone","lemon_juice","lime_juice","primordial_water","petroleum"]:
                gcmd("setblock 1800 70 880 netheritesupremo:%s" % blk_id)
                gcmd("execute unless block 1800 70 880 netheritesupremo:%s run say ERRO: bloco %s" % (blk_id, blk_id))
            gcmd("setblock 1800 70 880 minecraft:air")
            # 1.95.0: agua primordial deve se comportar como agua (ar dos mobs aquaticos), missil e limpeza de regioes
            gcmd("forceload add 1800 890 1820 900")
            time.sleep(2)
            gcmd("fill 1802 60 892 1808 66 898 minecraft:glass hollow")
            gcmd("fill 1803 61 893 1807 64 897 netheritesupremo:primordial_water")
            gcmd('summon netheritesupremo:opabinia 1805 62 895 {Tags:["pw195"],NoAI:1b}')
            gcmd("fill 1812 60 892 1818 66 898 minecraft:glass hollow")
            gcmd("fill 1813 61 893 1817 64 897 minecraft:water")
            gcmd('summon netheritesupremo:opabinia 1815 62 895 {Tags:["vw195"],NoAI:1b}')
            gcmd('summon netheritesupremo:opabinia 1805 75 895 {Tags:["aw195"],NoAI:1b}')
            time.sleep(14)
            pw_out = []
            for tag in ["pw195", "vw195", "aw195"]:
                pw_out.append(tag + ": " + str(r.cmd("data get entity @e[tag=%s,limit=1] Air" % tag)))
            gcmd("kill @e[tag=pw195]")
            gcmd("kill @e[tag=vw195]")
            gcmd("kill @e[tag=aw195]")
            annotate("warning", "ar na agua primordial (pw=primordial, vw=vanilla, aw=no ar)", pw_out)
            gcmd('summon netheritesupremo:submarine_missile 1860 62 880 {Tags:["ms195"]}')
            time.sleep(1)
            gcmd("execute unless entity @e[type=netheritesupremo:submarine_missile] run say ERRO: missil")
            gcmd("kill @e[type=netheritesupremo:submarine_missile]")
            # 1.97.0: OVNIs, alienigenas, robo e Mothman
            u197 = []
            def ucmd(t):
                u197.append(f"> {t}\n  {r.cmd(t)}")
            r.cmd("forceload add 1860 860 1940 940")
            time.sleep(3)
            for ty in ("eagle_river_alien", "voronezh_alien", "voronezh_robot", "mothman"):
                ucmd('summon netheritesupremo:%s 1900 70 900 {Tags:["u197"],NoAI:1b}' % ty)
            time.sleep(1)
            for ty, at in (("eagle_river_alien", "max_health"), ("voronezh_alien", "max_health"), ("voronezh_alien", "attack_damage"),
                           ("voronezh_robot", "max_health"), ("mothman", "max_health"), ("mothman", "attack_damage")):
                ucmd(f"attribute @e[type=netheritesupremo:{ty},tag=u197,limit=1] minecraft:generic.{at} get")
            ucmd("kill @e[tag=u197]")
            ucmd("execute in minecraft:overworld positioned 1900 70 900 run ufo pouso esfera")
            time.sleep(10)
            ucmd("execute unless entity @e[type=netheritesupremo:ufo] run say ERRO: ufo nao existe")
            ucmd("execute if entity @e[type=netheritesupremo:voronezh_alien] run say OK: ocupantes do pouso")
            ucmd("kill @e[type=netheritesupremo:ufo]")
            ucmd("kill @e[type=netheritesupremo:voronezh_alien]")
            ucmd("kill @e[type=netheritesupremo:voronezh_robot]")
            ucmd("execute in minecraft:overworld positioned 1900 70 900 run ufo passagem")
            time.sleep(2)
            ucmd("execute unless entity @e[type=netheritesupremo:ufo] run say ERRO: passagem")
            ucmd("kill @e[type=netheritesupremo:ufo]")
            annotate("warning", "ufo 1.97.0", u197)
            # 1.98.0: Bounty Hunters, nave e planeta
            b198 = []
            def bcmd(t):
                b198.append(f"> {t}\n  {r.cmd(t)}")
            for ty in ("bounty_hunter", "bounty_ship"):
                bcmd('summon netheritesupremo:%s 1900 70 900 {Tags:["b198"],NoAI:1b}' % ty)
            time.sleep(1)
            for ty, at in (("bounty_hunter", "max_health"), ("bounty_hunter", "attack_damage"), ("bounty_ship", "max_health")):
                bcmd(f"attribute @e[type=netheritesupremo:{ty},tag=b198,limit=1] minecraft:generic.{at} get")
            bcmd("kill @e[tag=b198]")
            bcmd("bounty entrega")
            time.sleep(3)
            bcmd("execute in netheritesupremo:bounty_planet unless entity @e[type=minecraft:pig] run say ERRO: porco nao chegou ao planeta")
            bcmd("execute in netheritesupremo:bounty_planet run kill @e[type=minecraft:pig]")
            bcmd("execute in minecraft:overworld positioned 1900 70 900 run bounty chegada")
            time.sleep(25)
            bcmd("execute unless entity @e[type=netheritesupremo:bounty_ship] run say ERRO: nave nao existe")
            bcmd("execute if entity @e[type=netheritesupremo:bounty_hunter] run say OK: tripulacao chegou")
            bcmd("kill @e[type=netheritesupremo:bounty_hunter]")
            bcmd("kill @e[type=netheritesupremo:bounty_ship]")
            annotate("warning", "bounty 1.98.0", b198)
            annotate("notice", "anomalocaris e guardiao", g4)
            # escavador, automato, tartaruga ancestral
            t5 = []
            def tcmd(c):
                t5.append(f"> {c}\n  {r.cmd(c)}")
            for ty in ("digger", "automaton"):
                r.cmd(f"summon netheritesupremo:{ty} 905 60 850")
            r.cmd("summon netheritesupremo:ancient_turtle 905 60 840 {NoAI:1b}")
            time.sleep(1)
            for ty, at in (("digger", "max_health"), ("digger", "attack_damage"), ("automaton", "max_health"),
                           ("automaton", "attack_damage"), ("ancient_turtle", "max_health"), ("ancient_turtle", "attack_damage")):
                tcmd(f"attribute @e[type=netheritesupremo:{ty},limit=1] minecraft:generic.{at} get")
            annotate("notice", "escavador automato tartaruga", t5)
            time.sleep(3)
            try:
                r.cmd("stop")
            except Exception:
                pass
        except Exception as e:  # noqa: BLE001
            results.append(f"RCON falhou: {e!r}")

    # Espera o processo encerrar; se nao encerrar, mata o grupo
    try:
        proc.wait(timeout=90)
    except subprocess.TimeoutExpired:
        os.killpg(os.getpgid(proc.pid), signal.SIGTERM)
        time.sleep(5)

    log = read_log()
    problems = problem_lines(log)
    crash_dir = os.path.join(RUN, "crash-reports")
    crash_text = []
    if os.path.isdir(crash_dir):
        for name in sorted(os.listdir(crash_dir)):
            with open(os.path.join(crash_dir, name), encoding="utf-8", errors="replace") as f:
                crash_text.append(f"== {name}\n" + "".join(f.readlines()[:45]))

    results = [l for l in log.splitlines() if ("receita original da netherite" in l or "DIAG netherite_ingot" in l)] + results
    if results:
        annotate("notice", "Testes de mobs (RCON)", results)
    if not started:
        tail = log.splitlines()[-40:] or open("server_gradle.out", errors="replace").read().splitlines()[-40:]
        annotate("error", "Servidor NAO iniciou", ["Ultimas linhas do log:"] + tail)
    if crash_text:
        annotate("error", "Crash report", crash_text)
    if problems:
        annotate("error" if (not started or crash_text) else "warning", "Linhas de problema no log", problems[:70])
    print("\n".join(problems[:200]))
    print("started =", started)
    sys.exit(0 if started and not crash_text else 1)


if __name__ == "__main__":
    main()
