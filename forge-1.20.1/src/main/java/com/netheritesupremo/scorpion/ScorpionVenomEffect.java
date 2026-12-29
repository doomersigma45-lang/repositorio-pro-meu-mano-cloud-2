package com.netheritesupremo.scorpion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Veneno de Escorpiao: faz o dobro do dano do veneno normal (2 de dano a cada 25 ticks, por nivel), pode matar e, com
 * duracao infinita, so sai quando a vitima morre ou toma leite.
 */
public class ScorpionVenomEffect extends MobEffect {
    public ScorpionVenomEffect() {
        super(MobEffectCategory.HARMFUL, 0x4E9331);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true; // a duracao pode ser infinita, entao o intervalo usa o relogio da entidade
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.tickCount % 25 == 0) {
            entity.hurt(entity.damageSources().magic(), 2.0F * (amplifier + 1));
        }
    }
}
