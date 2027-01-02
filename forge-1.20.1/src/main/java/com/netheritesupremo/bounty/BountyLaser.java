package com.netheritesupremo.bounty;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Tiro da pistola laser dos Bounty Hunters e da nave: 700 de dano. O feixe (modo continuo) e instantaneo ({@link #beam}). */
public class BountyLaser extends Projectile {
    public static final float DAMAGE = 700.0F;
    public static final float BEAM_DAMAGE = 100.0F;
    private static final DustParticleOptions BOLT = new DustParticleOptions(new Vector3f(0.25F, 0.85F, 1.0F), 1.5F);

    public BountyLaser(EntityType<? extends BountyLaser> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && !BountyRep.allied(this.getOwner(), entity);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount > 40) {
            this.discard();
            return;
        }
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS && !net.minecraftforge.event.ForgeEventFactory.onProjectileImpact(this, hit)) {
            this.onHit(hit);
        }
        if (this.isRemoved()) {
            return;
        }
        Vec3 v = this.getDeltaMovement();
        if (this.level() instanceof ServerLevel sl) {
            for (int i = 0; i < 4; i++) {
                sl.sendParticles(BOLT, this.getX() - v.x * i / 4.0D, this.getY() - v.y * i / 4.0D, this.getZ() - v.z * i / 4.0D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        this.setPos(this.getX() + v.x, this.getY() + v.y, this.getZ() + v.z);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide) {
            return;
        }
        result.getEntity().hurt(source(this, this.getOwner()), DAMAGE);
        this.impact();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            this.impact();
        }
    }

    private void impact() {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(), this.getZ(), 14, 0.3D, 0.3D, 0.3D, 0.2D);
            sl.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.6F, 1.8F);
        }
        this.discard();
    }

    static DamageSource source(Entity projectile, Entity owner) {
        if (owner instanceof Player) {
            return projectile.damageSources().thrown(projectile, owner);
        }
        return projectile.damageSources().mobProjectile(projectile, owner instanceof LivingEntity living ? living : null);
    }

    /** Feixe continuo: acerta tudo (vivo) na linha, ate 28 blocos ou o primeiro bloco solido. */
    public static void beam(ServerLevel level, Entity owner, Vec3 from, Vec3 dir, double range, float damage) {
        Vec3 to = from.add(dir.scale(range));
        BlockHitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        if (block.getType() != HitResult.Type.MISS) {
            to = block.getLocation();
        }
        final Vec3 end = to;
        AABB box = new AABB(from, end).inflate(1.0D);
        for (Entity e : level.getEntities(owner, box, t -> t instanceof LivingEntity && t.isAlive() && !BountyRep.allied(owner, t))) {
            if (e.getBoundingBox().inflate(0.3D).clip(from, end).isPresent()) {
                e.hurt(source(owner, owner), damage);
            }
        }
        double len = from.distanceTo(end);
        for (double d = 0.0D; d < len; d += 0.5D) {
            Vec3 p = from.add(dir.scale(d));
            level.sendParticles(BOLT, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 6, 0.2D, 0.2D, 0.2D, 0.1D);
    }
}
