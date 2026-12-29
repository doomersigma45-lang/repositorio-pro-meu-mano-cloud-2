package com.netheritesupremo.mob;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;

/**
 * Zumbi mais forte: grande, 150 HP, 10 de dano, corre e nada rapido, da grandes saltos, invoca zumbis, quebra
 * blocos, agarra o oponente (segura, machuca e arremessa). Quanto mais luta (bater ou apanhar), mais dano, mais
 * vida maxima e mais regeneracao ganha (ate 100 "lutas").
 */
public class StrongestZombie extends Zombie {
    public static final double MAX_HEALTH = 150.0D;
    public static final double DAMAGE = 10.0D;
    public static final String MINION_TAG = "netheritesupremo_sz_minion";

    public static final int MAX_FIGHT = 100;
    private static final UUID FIGHT_DAMAGE_ID = UUID.fromString("5d1c7f0e-3b52-4a77-9a40-0c6d1e2a9b11");
    private static final UUID FIGHT_HEALTH_ID = UUID.fromString("5d1c7f0e-3b52-4a77-9a40-0c6d1e2a9b12");

    private int fight;
    private int fightHealTimer;
    private int breakCooldown;
    private LivingEntity held;
    private int holdTicks;
    private int grabCooldown = 0;
    private int leapCooldown = 60;
    private int summonCooldown = 100;
    private int throwCooldown = 0;

    public StrongestZombie(EntityType<? extends StrongestZombie> type, Level level) {
        super(type, level);
        this.xpReward = 80;
        AttributeInstance swim = this.getAttribute(ForgeMod.SWIM_SPEED.get());
        if (swim != null) {
            swim.setBaseValue(3.0D);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH)
                .add(Attributes.ATTACK_DAMAGE, DAMAGE)
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected boolean isSunSensitive() {
        return false;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            this.addFight(1);
            if (target instanceof LivingEntity le && le.isAlive()) {
                if (this.held == null && this.grabCooldown <= 0) {
                    this.held = le;
                    this.holdTicks = 40;
                } else if (this.throwCooldown <= 0) {
                    this.throwCooldown = 60;
                    this.throwAway(le, 1.6D, 0.9D);
                }
            }
        }
        return hit;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide && source.getEntity() instanceof LivingEntity) {
            this.addFight(1);
        }
        return r;
    }

    public int getFight() {
        return this.fight;
    }

    private void addFight(int n) {
        int old = this.fight;
        this.fight = Math.min(MAX_FIGHT, this.fight + n);
        if (this.fight != old) {
            this.applyFightModifiers();
            this.heal(this.getMaxHealth() * 0.01F);
        }
    }

    private void applyFightModifiers() {
        AttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance hp = this.getAttribute(Attributes.MAX_HEALTH);
        if (dmg != null) {
            dmg.removeModifier(FIGHT_DAMAGE_ID);
            dmg.addTransientModifier(new AttributeModifier(FIGHT_DAMAGE_ID, "fight_damage", this.fight * 0.03D,
                    AttributeModifier.Operation.MULTIPLY_BASE));
        }
        if (hp != null) {
            hp.removeModifier(FIGHT_HEALTH_ID);
            hp.addTransientModifier(new AttributeModifier(FIGHT_HEALTH_ID, "fight_health", this.fight * 0.05D,
                    AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    private void throwAway(LivingEntity le, double horizontal, double up) {
        Vec3 dir = le.position().subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        dir = dir.lengthSqr() < 1.0E-4D ? this.getLookAngle().multiply(1.0D, 0.0D, 1.0D) : dir.normalize();
        le.setDeltaMovement(dir.x * horizontal, up, dir.z * horizontal);
        le.hurtMarked = true;
    }

    private void tickHold() {
        LivingEntity victim = this.held;
        if (victim == null) {
            return;
        }
        if (!victim.isAlive() || victim.level() != this.level() || --this.holdTicks <= 0) {
            this.held = null;
            this.grabCooldown = 100;
            if (victim.isAlive() && victim.level() == this.level()) {
                Vec3 look = this.getLookAngle();
                victim.setDeltaMovement(look.x * 2.2D, 0.7D, look.z * 2.2D);
                victim.hurtMarked = true;
                this.throwCooldown = 60;
            }
            return;
        }
        Vec3 look = this.getLookAngle();
        Vec3 point = this.position().add(look.x * 1.2D, 1.6D, look.z * 1.2D);
        victim.setDeltaMovement(point.subtract(victim.position()).scale(0.5D));
        victim.hurtMarked = true;
        victim.fallDistance = 0.0F;
        if (this.holdTicks % 10 == 0) {
            victim.hurt(this.damageSources().mobAttack(this), (float) (this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5D));
            this.addFight(1);
        }
    }

    private void breakBlocksAhead(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level) || !ForgeEventFactory.getMobGriefingEvent(level, this)) {
            return;
        }
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.01D) {
            return;
        }
        double fx = dx / len;
        double fz = dz / len;
        boolean up = target.getY() > this.getY() + 1.5D;
        int broken = 0;
        for (int step = 1; step <= 2; step++) {
            for (int dy = 0; dy <= (up ? 3 : 2); dy++) {
                BlockPos pos = BlockPos.containing(this.getX() + fx * step, this.getY() + dy, this.getZ() + fz * step);
                BlockState state = level.getBlockState(pos);
                float hard = state.getDestroySpeed(level, pos);
                if (!state.isAir() && state.getFluidState().isEmpty() && hard >= 0.0F && hard <= 30.0F && broken < 8) {
                    level.destroyBlock(pos, true, this);
                    broken++;
                }
            }
        }
        if (up) {
            for (int dx2 = -1; dx2 <= 1; dx2++) {
                for (int dz2 = -1; dz2 <= 1; dz2++) {
                    BlockPos pos = this.blockPosition().offset(dx2, 3, dz2);
                    BlockState state = level.getBlockState(pos);
                    float hard = state.getDestroySpeed(level, pos);
                    if (!state.isAir() && state.getFluidState().isEmpty() && hard >= 0.0F && hard <= 30.0F && broken < 14) {
                        level.destroyBlock(pos, true, this);
                        broken++;
                    }
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SzFight", this.fight);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.fight = Math.min(MAX_FIGHT, tag.getInt("SzFight"));
        this.applyFightModifiers();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (this.leapCooldown > 0) {
            this.leapCooldown--;
        }
        if (this.summonCooldown > 0) {
            this.summonCooldown--;
        }
        if (this.throwCooldown > 0) {
            this.throwCooldown--;
        }
        if (this.grabCooldown > 0) {
            this.grabCooldown--;
        }
        if (this.breakCooldown > 0) {
            this.breakCooldown--;
        }
        this.tickHold();
        if (this.fight > 0 && this.isAlive() && ++this.fightHealTimer >= 10) {
            this.fightHealTimer = 0;
            this.heal(this.getMaxHealth() * (0.006F + this.fight * 0.0006F));
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        if (this.breakCooldown <= 0 && (this.horizontalCollision || target.getY() > this.getY() + 1.5D)) {
            this.breakCooldown = 8;
            this.breakBlocksAhead(target);
        }
        if (this.isInWater()) { // nada muito rapido
            Vec3 m = this.getDeltaMovement();
            this.setDeltaMovement(m.x * 1.12D, m.y, m.z * 1.12D);
            if (target.getY() > this.getY() + 0.5D) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.04D, 0.0D));
            }
        }
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        if (this.leapCooldown <= 0 && this.onGround() && dist > 5.0D && dist < 18.0D && this.hasLineOfSight(target)) {
            this.leapCooldown = 80 + this.random.nextInt(40);
            this.setDeltaMovement(dx / dist * 1.1D, 0.9D, dz / dist * 1.1D);
            this.hasImpulse = true;
        }
        if (this.summonCooldown <= 0 && dist < 20.0D) {
            this.summonCooldown = 300;
            this.summonMinions(target);
        }
    }

    /** Tipo de zumbi que ele invoca (a versao parasita troca por zumbis infectados). */
    protected EntityType<? extends Zombie> minionType() {
        return EntityType.ZOMBIE;
    }

    protected void summonMinions(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        int alive = level.getEntitiesOfClass(Zombie.class, this.getBoundingBox().inflate(28.0D),
                z -> z.getTags().contains(MINION_TAG)).size();
        for (int i = 0; i < 4 && alive < 8; i++, alive++) {
            Zombie z = this.minionType().create(level);
            if (z == null) {
                return;
            }
            z.moveTo(this.getX() + this.random.nextInt(5) - 2, this.getY(), this.getZ() + this.random.nextInt(5) - 2,
                    this.random.nextFloat() * 360.0F, 0.0F);
            z.addTag(MINION_TAG);
            z.finalizeSpawn(level, level.getCurrentDifficultyAt(z.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            z.setTarget(target);
            level.addFreshEntity(z);
            level.sendParticles(ParticleTypes.SOUL, z.getX(), z.getY() + 1.0D, z.getZ(), 6, 0.3D, 0.5D, 0.3D, 0.02D);
        }
    }
}
