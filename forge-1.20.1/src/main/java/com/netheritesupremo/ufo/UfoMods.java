package com.netheritesupremo.ufo;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.ForgeMod;

/**
 * Modificacoes permanentes feitas pelos alienigenas (1.97.0). Sao pacotes aleatorios (bons, ruins, neutros ou mistos),
 * guardados nos dados do jogador e reaplicados ao logar/renascer. /ufo limpar remove tudo.
 */
public final class UfoMods {
    public static final String TAG = "NsUfoMods";
    private static final int MAX_STACK = 3;

    public static final int GOOD = 1;
    public static final int BAD = -1;
    public static final int NEUTRAL = 0;
    public static final int MIXED = 2;

    public record Mod(Supplier<Attribute> attr, double amount, AttributeModifier.Operation op) {
    }

    public record Pack(String id, int quality, Mod... mods) {
    }

    private static Mod add(Supplier<Attribute> a, double v) {
        return new Mod(a, v, AttributeModifier.Operation.ADDITION);
    }

    private static Mod mul(Supplier<Attribute> a, double v) {
        return new Mod(a, v, AttributeModifier.Operation.MULTIPLY_BASE);
    }

    public static final List<Pack> PACKS = List.of(
            new Pack("reforco", MIXED, add(() -> Attributes.MAX_HEALTH, 40.0D), mul(() -> Attributes.MOVEMENT_SPEED, -0.15D)),
            new Pack("musculos", MIXED, add(() -> Attributes.ATTACK_DAMAGE, 4.0D), add(() -> Attributes.MAX_HEALTH, -8.0D)),
            new Pack("pernas", GOOD, mul(() -> Attributes.MOVEMENT_SPEED, 0.2D), add(() -> ForgeMod.STEP_HEIGHT_ADDITION.get(), 0.5D)),
            new Pack("carapaca", GOOD, add(() -> Attributes.ARMOR, 6.0D), add(() -> Attributes.ARMOR_TOUGHNESS, 2.0D)),
            new Pack("cobaia", BAD, add(() -> Attributes.MAX_HEALTH, -12.0D), add(() -> Attributes.ATTACK_DAMAGE, -1.0D)),
            new Pack("lentidao", BAD, mul(() -> Attributes.MOVEMENT_SPEED, -0.25D), mul(() -> Attributes.ATTACK_SPEED, -0.15D)),
            new Pack("ossos_ocos", MIXED, mul(() -> ForgeMod.ENTITY_GRAVITY.get(), -0.25D), add(() -> Attributes.MAX_HEALTH, -6.0D)),
            new Pack("guelras", NEUTRAL, mul(() -> ForgeMod.SWIM_SPEED.get(), 0.5D), mul(() -> Attributes.MOVEMENT_SPEED, -0.05D)),
            new Pack("bracos_longos", NEUTRAL, add(() -> ForgeMod.ENTITY_REACH.get(), 1.5D), add(() -> ForgeMod.BLOCK_REACH.get(), 1.5D), mul(() -> Attributes.ATTACK_SPEED, -0.1D)),
            new Pack("sorte", GOOD, add(() -> Attributes.LUCK, 2.0D), mul(() -> Attributes.MOVEMENT_SPEED, 0.05D)),
            new Pack("pele_grossa", MIXED, add(() -> Attributes.KNOCKBACK_RESISTANCE, 0.6D), mul(() -> Attributes.MOVEMENT_SPEED, -0.1D)),
            new Pack("rapido_fragil", MIXED, mul(() -> Attributes.MOVEMENT_SPEED, 0.3D), add(() -> Attributes.MAX_HEALTH, -10.0D)),
            new Pack("metabolismo", NEUTRAL, mul(() -> Attributes.ATTACK_SPEED, 0.3D), add(() -> Attributes.ATTACK_DAMAGE, -1.0D)));

    private UfoMods() {
    }

    private static UUID uuid(Attribute a, String suffix) {
        return UUID.nameUUIDFromBytes(("netheritesupremo_ufo_" + a.getDescriptionId() + "_" + suffix).getBytes(StandardCharsets.UTF_8));
    }

    /** Sorteia um pacote (no maximo 3 de cada), grava nos dados do jogador e aplica os atributos. */
    public static Pack rollAndApply(ServerPlayer p) {
        CompoundTag mods = p.getPersistentData().getCompound(TAG);
        Pack chosen = null;
        for (int i = 0; i < 8 && chosen == null; i++) {
            Pack c = PACKS.get(p.getRandom().nextInt(PACKS.size()));
            if (mods.getInt(c.id()) < MAX_STACK) {
                chosen = c;
            }
        }
        if (chosen == null) {
            chosen = PACKS.get(0);
        }
        mods.putInt(chosen.id(), Math.min(MAX_STACK, mods.getInt(chosen.id()) + 1));
        p.getPersistentData().put(TAG, mods);
        apply(p);
        return chosen;
    }

    /** Reaplica todos os pacotes guardados (login, renascer, apos sorteio). */
    public static void apply(ServerPlayer p) {
        CompoundTag mods = p.getPersistentData().getCompound(TAG);
        Map<Attribute, double[]> sums = new LinkedHashMap<>();
        List<Attribute> all = new ArrayList<>();
        for (Pack pk : PACKS) {
            int n = mods.getInt(pk.id());
            for (Mod m : pk.mods()) {
                Attribute a = m.attr().get();
                if (!all.contains(a)) {
                    all.add(a);
                }
                if (n > 0) {
                    double[] s = sums.computeIfAbsent(a, k -> new double[2]);
                    s[m.op() == AttributeModifier.Operation.ADDITION ? 0 : 1] += m.amount() * n;
                }
            }
        }
        for (Attribute a : all) {
            AttributeInstance inst = p.getAttribute(a);
            if (inst == null) {
                continue;
            }
            inst.removeModifier(uuid(a, "add"));
            inst.removeModifier(uuid(a, "mul"));
            double[] s = sums.get(a);
            if (s == null) {
                continue;
            }
            double add = s[0];
            if (a == Attributes.MAX_HEALTH) {
                add = Math.max(add, -16.0D); // nunca deixa a vida maxima abaixo de 4
            }
            if (add != 0.0D) {
                inst.addPermanentModifier(new AttributeModifier(uuid(a, "add"), "Modificacao alienigena", add, AttributeModifier.Operation.ADDITION));
            }
            if (s[1] != 0.0D) {
                inst.addPermanentModifier(new AttributeModifier(uuid(a, "mul"), "Modificacao alienigena", s[1], AttributeModifier.Operation.MULTIPLY_BASE));
            }
        }
        if (p.getHealth() > p.getMaxHealth()) {
            p.setHealth(p.getMaxHealth());
        }
    }

    /** Remove todas as modificacoes do jogador. */
    public static void clear(ServerPlayer p) {
        p.getPersistentData().remove(TAG);
        apply(p);
    }

    public static void copy(ServerPlayer from, ServerPlayer to) {
        CompoundTag old = from.getPersistentData();
        if (old.contains(TAG)) {
            to.getPersistentData().put(TAG, old.getCompound(TAG).copy());
        }
    }

    public static void announce(ServerPlayer p, Pack pk) {
        ChatFormatting color = switch (pk.quality()) {
            case GOOD -> ChatFormatting.GREEN;
            case BAD -> ChatFormatting.RED;
            case MIXED -> ChatFormatting.GOLD;
            default -> ChatFormatting.YELLOW;
        };
        String q = switch (pk.quality()) {
            case GOOD -> "ufo.quality.good";
            case BAD -> "ufo.quality.bad";
            case MIXED -> "ufo.quality.mixed";
            default -> "ufo.quality.neutral";
        };
        p.sendSystemMessage(Component.translatable("ufo.mod.header", Component.translatable("ufo.mod." + pk.id()).withStyle(color),
                Component.translatable(q).withStyle(color)));
        for (Mod m : pk.mods()) {
            boolean pct = m.op() == AttributeModifier.Operation.MULTIPLY_BASE;
            double v = pct ? m.amount() * 100.0D : m.amount();
            String num = (v > 0 ? "+" : "") + (Math.abs(v - Math.rint(v)) < 0.001D ? String.valueOf((long) Math.rint(v)) : String.format("%.1f", v)) + (pct ? "% " : " ");
            MutableComponent line = Component.literal("  " + num).withStyle(m.amount() >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED);
            line.append(Component.translatable(m.attr().get().getDescriptionId()).withStyle(ChatFormatting.GRAY));
            p.sendSystemMessage(line);
        }
    }
}
