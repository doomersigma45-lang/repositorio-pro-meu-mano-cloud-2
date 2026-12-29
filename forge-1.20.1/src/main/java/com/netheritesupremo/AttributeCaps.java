package com.netheritesupremo;

import java.lang.reflect.Field;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * O jogo limita a vida maxima a 1024. Para os bosses (Cthulhu 1.000.000, Filho 250.000) terem vida real, sobe o teto do
 * atributo de vida. Acha o campo pelo valor (1024.0), sem depender do nome (que muda entre mapeamentos).
 */
public final class AttributeCaps {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    public static final double NEW_MAX_HEALTH = 10_000_000.0D;

    private AttributeCaps() {
    }

    public static void raiseMaxHealth() {
        try {
            RangedAttribute attr = (RangedAttribute) Attributes.MAX_HEALTH;
            for (Field f : RangedAttribute.class.getDeclaredFields()) {
                if (f.getType() == double.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    if (f.getDouble(attr) == 1024.0D) {
                        f.setDouble(attr, NEW_MAX_HEALTH);
                        return;
                    }
                }
            }
            LOGGER.warn("Nao achei o teto de vida para subir; Cthulhu ficara limitado a 1024");
        } catch (Throwable t) {
            LOGGER.warn("Nao foi possivel subir o teto de vida: {}", t.toString());
        }
    }
}
