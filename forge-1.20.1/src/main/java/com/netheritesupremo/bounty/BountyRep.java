package com.netheritesupremo.bounty;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Amizade dos jogadores com os Bounty Hunters (1.98.0): guardada no jogador; 5 ou mais = amigo. */
public final class BountyRep {
    public static final String KEY = "NsBountyRep";
    public static final int FRIEND = 5;

    private BountyRep() {
    }

    public static int get(Player p) {
        return p.getPersistentData().getInt(KEY);
    }

    public static void set(Player p, int value) {
        p.getPersistentData().putInt(KEY, Mth.clamp(value, -50, 50));
    }

    public static void add(Player p, int delta) {
        int before = get(p);
        set(p, before + delta);
        int after = get(p);
        if (before < FRIEND && after >= FRIEND) {
            p.displayClientMessage(Component.translatable("bounty.friend.gained"), false);
        } else if (before >= FRIEND && after < FRIEND) {
            p.displayClientMessage(Component.translatable("bounty.friend.lost"), false);
        }
    }

    public static boolean isFriend(Entity e) {
        return e instanceof Player p && get(p) >= FRIEND;
    }

    public static void copy(Player from, Player to) {
        set(to, get(from));
    }

    /** Verdadeiro se o atirador e o alvo sao do mesmo lado (Bounty Hunters, nave e jogadores amigos). */
    public static boolean allied(Entity owner, Entity target) {
        if (owner instanceof BountyHunter || owner instanceof BountyShip) {
            return target instanceof BountyHunter || target instanceof BountyShip || isFriend(target);
        }
        return false;
    }
}
