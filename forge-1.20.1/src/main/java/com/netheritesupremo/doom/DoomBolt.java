package com.netheritesupremo.doom;

import com.netheritesupremo.coven.Coven;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

/** Projetil verde do Dr. Doom: sem gravidade, o dano e magico e ignora armadura. */
public class DoomBolt extends ThrowableItemProjectile {
    public static final float DAMAGE = 1000.0F;

    public DoomBolt(EntityType<? extends DoomBolt> type, Level level) {
        super(type, level);
    }

    public DoomBolt(Level level, LivingEntity owner) {
        super(Coven.DOOM_BOLT.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.SLIME_BALL;
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.level().addParticle(new DustParticleOptions(new Vector3f(0.2F, 1.0F, 0.3F), 1.5F),
                    this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
        } else if (this.tickCount > 120) {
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
                living.hurt(this.damageSources().indirectMagic(this, this.getOwner()), DAMAGE);
            }
        }
        this.discard();
    }
}
