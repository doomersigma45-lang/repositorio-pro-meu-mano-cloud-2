package com.netheritesupremo.scorpion;

import com.netheritesupremo.coven.Coven;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

/** Projetil de veneno do Escorpiao: 7 de dano magico e Veneno III. */
public class VenomBolt extends ThrowableItemProjectile {
    public VenomBolt(EntityType<? extends VenomBolt> type, Level level) {
        super(type, level);
    }

    public VenomBolt(Level level, LivingEntity owner) {
        super(Coven.VENOM_BOLT.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SLIME_BALL;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.level().addParticle(new DustParticleOptions(new Vector3f(0.4F, 0.8F, 0.1F), 1.2F), this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
        } else if (this.tickCount > 100) {
            this.discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        if (this.level().isClientSide) {
            return;
        }
        if (result instanceof EntityHitResult hit) {
            if (hit.getEntity() == this.getOwner()) {
                return;
            }
            if (hit.getEntity() instanceof LivingEntity living) {
                living.hurt(this.damageSources().indirectMagic(this, this.getOwner()), 7.0F);
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 2));
            }
        }
        this.discard();
    }
}
