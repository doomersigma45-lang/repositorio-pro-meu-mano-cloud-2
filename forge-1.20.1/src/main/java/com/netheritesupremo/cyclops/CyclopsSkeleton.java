package com.netheritesupremo.cyclops;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Esqueleto Ciclope (boss, 5 blocos de altura, 450 de vida, 12 de dano). Solta um laser pelo olho, agarra e "come" o
 * oponente (morde e se cura) e tem medo de sol, fogo e luz: foge para o escuro e queima ao sol. Dropa o Olho de Ciclope.
 */
public class CyclopsSkeleton extends Monster {
    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.WHITE,
            BossEvent.BossBarOverlay.PROGRESS);
    private static final EntityDataAccessor<Boolean> STONE = SynchedEntityData.defineId(CyclopsSkeleton.class, EntityDataSerializers.BOOLEAN);
    private static final UUID STONE_HEALTH_ID = UUID.fromString("7c1e9b44-3a52-4f0e-9d7e-2b8a6c1d5e11");
    private int sunTicks;
    private int laserCooldown = 80;
    private int laserCharge;
    private Vec3 laserDir = Vec3.ZERO;
    @Nullable
    private LivingEntity held;
    private int holdTicks;
    private int eatCooldown;

    public CyclopsSkeleton(EntityType<? extends CyclopsSkeleton> type, Level level) {
        super(type, level);
        this.xpReward = 250;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 450.0D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.FOLLOW_RANGE, 36.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FleeLightGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STONE, false);
    }

    /** Versao de pedra (apos 15 s no sol): +400 de vida e imune a flechas. E o mesmo mob. */
    public boolean isStone() {
        return this.entityData.get(STONE);
    }

    /** Se queima ao sol (o gladiador nao queima). */
    protected boolean canBurn() {
        return true;
    }

    protected boolean inSun() {
        return this.level().isDay() && this.level().canSeeSky(this.blockPosition()) && !this.level().isRaining();
    }

    private void turnToStone(ServerLevel level) {
        this.entityData.set(STONE, true);
        AttributeInstance hp = this.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null && hp.getModifier(STONE_HEALTH_ID) == null) {
            hp.addPermanentModifier(new AttributeModifier(STONE_HEALTH_ID, "cyclops stone", 400.0D, AttributeModifier.Operation.ADDITION));
        }
        this.heal(400.0F);
        this.clearFire();
        this.sunTicks = 0;
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, this.getX(), this.getY(2.0D), this.getZ(), 60, 0.8D, 2.0D, 0.8D, 0.02D);
        this.playSound(SoundEvents.STONE_BREAK, 3.0F, 0.5F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isStone() && source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow) {
            this.playSound(SoundEvents.STONE_HIT, 1.0F, 1.0F);
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("CyclopsStone", this.isStone());
        tag.putInt("CyclopsSunTicks", this.sunTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(STONE, tag.getBoolean("CyclopsStone"));
        this.sunTicks = tag.getInt("CyclopsSunTicks");
    }

    /** Sol, luz forte ou fogo assustam o ciclope. */
    public boolean isScared() {
        if (this.isStone()) {
            return false;
        }
        BlockPos pos = this.blockPosition();
        boolean sun = this.level().isDay() && this.level().canSeeSky(pos) && !this.level().isRaining();
        boolean light = this.level().getBrightness(LightLayer.BLOCK, pos) >= 9;
        return sun || light || this.isOnFire();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        if (!this.isStone()) {
            if (this.inSun()) {
                if (this.canBurn() && this.tickCount % 40 == 0) {
                    this.setSecondsOnFire(6); // queima ao sol
                }
                if (++this.sunTicks >= 300) { // 15 segundos no sol -> versao de pedra
                    this.turnToStone(level);
                }
            } else if (this.sunTicks > 0) {
                this.sunTicks--;
            }
        }
        if (this.eatCooldown > 0) {
            this.eatCooldown--;
        }
        this.tickHold();
        LivingEntity target = this.getTarget();
        if (this.isNoAi() || target == null || !target.isAlive() || this.held != null) {
            return;
        }
        if (this.beamTicks > 0) {
            this.tickBeam(level, target);
            return;
        }
        if (this.beamCooldown > 0) {
            this.beamCooldown--;
        } else if (this.laserCharge <= 0 && !this.isScared() && this.distanceTo(target) < 30.0F && this.hasLineOfSight(target)) {
            this.beamTicks = 80;
            this.beamDir = null;
            this.playSound(SoundEvents.BEACON_POWER_SELECT, 4.0F, 0.4F);
            return;
        }
        if (this.laserCharge > 0) {
            this.getLookControl().setLookAt(target, 60.0F, 60.0F);
            Vec3 eye = this.getEyePosition();
            level.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.1F), 2.0F), eye.x, eye.y, eye.z, 4, 0.2D, 0.2D, 0.2D, 0.0D);
            if (--this.laserCharge == 0) {
                this.fireLaser(level, target);
            }
            return;
        }
        if (this.laserCooldown > 0) {
            this.laserCooldown--;
        } else if (!this.isScared() && this.distanceTo(target) > 5.0F && this.distanceTo(target) < 28.0F && this.hasLineOfSight(target)) {
            this.laserCooldown = 100;
            this.laserCharge = 30;
            this.playSound(SoundEvents.BEACON_POWER_SELECT, 3.0F, 0.6F);
        }
    }

    private int beamTicks;
    private int beamCooldown = 160;
    private Vec3 beamDir;

    /** Feixe continuo pelo olho: segue o alvo devagar, fere quem atravessa e QUEBRA blocos no caminho. */
    private void tickBeam(ServerLevel level, LivingEntity target) {
        this.beamTicks--;
        Vec3 eye = this.getEyePosition();
        Vec3 want = target.getEyePosition().subtract(eye).normalize();
        this.beamDir = this.beamDir == null ? want : this.beamDir.scale(0.88D).add(want.scale(0.12D)).normalize();
        Vec3 aim = eye.add(this.beamDir.scale(12.0D));
        this.getLookControl().setLookAt(aim.x, aim.y, aim.z, 60.0F, 60.0F);
        this.getNavigation().stop();
        if (this.beamTicks > 50) {
            level.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.1F), 2.5F), eye.x, eye.y, eye.z, 6, 0.3D, 0.3D, 0.3D, 0.0D);
            return;
        }
        if (this.beamTicks == 50) {
            this.playSound(SoundEvents.BEACON_ACTIVATE, 4.0F, 0.5F);
        }
        boolean grief = level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
        boolean damageTick = this.beamTicks % 5 == 0;
        int broken = 0;
        java.util.Set<Entity> hit = new java.util.HashSet<>();
        for (double d = 1.0D; d <= 32.0D; d += 0.5D) {
            Vec3 pt = eye.add(this.beamDir.scale(d));
            if (((int) (d * 2.0D)) % 2 == 0) {
                level.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.05F, 0.05F), 2.2F), pt.x, pt.y, pt.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
            }
            if (damageTick) {
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pt, pt).inflate(0.8D), e -> e != this)) {
                    if (hit.add(e)) {
                        e.hurt(this.damageSources().indirectMagic(this, this), 9.0F);
                        e.setSecondsOnFire(3);
                    }
                }
            }
            if (grief && broken < 60) {
                BlockPos bp = BlockPos.containing(pt);
                int[][] offs = {{0, 0, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
                for (int[] o : offs) {
                    BlockPos q = bp.offset(o[0], o[1], o[2]);
                    net.minecraft.world.level.block.state.BlockState st = level.getBlockState(q);
                    if (!st.isAir() && st.getFluidState().isEmpty() && st.getDestroySpeed(level, q) >= 0.0F) {
                        level.destroyBlock(q, false);
                        broken++;
                    }
                }
            }
        }
        if (this.beamTicks <= 0) {
            this.beamDir = null;
            this.beamCooldown = 260;
        }
    }

    private void fireLaser(ServerLevel level, LivingEntity target) {
        Vec3 eye = this.getEyePosition();
        Vec3 dir = target.getEyePosition().subtract(eye).normalize();
        double len = Math.min(30.0D, this.distanceTo(target) + 3.0D);
        this.playSound(SoundEvents.GUARDIAN_ATTACK, 3.0F, 0.5F);
        java.util.Set<Entity> hit = new java.util.HashSet<>();
        for (double d = 1.0D; d <= len; d += 0.75D) {
            Vec3 p = eye.add(dir.scale(d));
            level.sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.1F, 0.1F), 1.6F), p.x, p.y, p.z, 2, 0.05D, 0.05D, 0.05D, 0.0D);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(0.9D), e -> e != this)) {
                if (hit.add(e)) {
                    e.hurt(this.damageSources().indirectMagic(this, this), 10.0F);
                    e.setSecondsOnFire(4);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && this.held == null && this.eatCooldown <= 0 && target instanceof LivingEntity living && living.isAlive()) {
            this.held = living; // tenta comer o oponente
            this.holdTicks = 60;
        }
        return hit;
    }

    private void tickHold() {
        LivingEntity victim = this.held;
        if (victim == null) {
            return;
        }
        if (!victim.isAlive() || victim.level() != this.level() || --this.holdTicks <= 0) {
            this.held = null;
            this.eatCooldown = 160;
            if (victim.isAlive() && victim.level() == this.level()) {
                Vec3 look = this.getLookAngle();
                victim.setDeltaMovement(look.x * 1.5D, 0.5D, look.z * 1.5D);
                victim.hurtMarked = true;
            }
            return;
        }
        Vec3 look = this.getLookAngle();
        Vec3 mouth = new Vec3(this.getX() + look.x * 1.2D, this.getY() + 3.6D, this.getZ() + look.z * 1.2D);
        victim.setDeltaMovement(mouth.subtract(victim.position().add(0.0D, victim.getBbHeight() * 0.5D, 0.0D)).scale(0.4D));
        victim.hurtMarked = true;
        victim.fallDistance = 0.0F;
        if (this.holdTicks % 20 == 0) {
            victim.hurt(this.damageSources().mobAttack(this), 6.0F);
            this.heal(8.0F);
            this.playSound(SoundEvents.PLAYER_BURP, 1.5F, 0.5F);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossEvent.setName(this.getDisplayName());
    }

    /** Foge para um lugar escuro e coberto quando esta com medo. */
    static class FleeLightGoal extends Goal {
        private final CyclopsSkeleton mob;
        private int recheck;

        FleeLightGoal(CyclopsSkeleton mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.recheck > 0) {
                this.recheck--;
                return false;
            }
            this.recheck = 10;
            return this.mob.isScared();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.mob.getNavigation().isDone() && this.mob.isScared();
        }

        @Override
        public void start() {
            Level level = this.mob.level();
            for (int i = 0; i < 12; i++) {
                BlockPos p = this.mob.blockPosition().offset(this.mob.getRandom().nextInt(25) - 12, this.mob.getRandom().nextInt(7) - 3,
                        this.mob.getRandom().nextInt(25) - 12);
                if (level.getBrightness(LightLayer.BLOCK, p) <= 3 && !level.canSeeSky(p)
                        && this.mob.getNavigation().moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, 1.5D)) {
                    return;
                }
            }
        }
    }
}
