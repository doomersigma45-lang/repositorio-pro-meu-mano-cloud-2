package com.netheritesupremo.doom;

import com.netheritesupremo.coven.Coven;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import org.joml.Vector3f;

/**
 * Dr. Doom: boss com 753.000 de vida e 5000 de dano (o dano e aplicado direto, pois o atributo para em 2048). Imune a
 * dano infinito (/kill, void, valores absurdos) e carrega um Totem de Netherite: na primeira morte revive com a vida
 * cheia. Habilidades: explosoes, projeteis verdes que ignoram armadura, raio que destroi construcoes, telecinese,
 * agarrar e arremessar.
 */
public class DrDoom extends Monster {
    public static final double POOL_MAX = 753_000.0D;
    private static final float INFINITE_DAMAGE = 1.0E7F;
    public static final float MELEE_DAMAGE = 5000.0F;
    private static final double BEAM_RANGE = 64.0D;

    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.GREEN,
            BossEvent.BossBarOverlay.NOTCHED_20);
    private double pool = POOL_MAX;
    private boolean totemUsed;
    private int cooldown = 80;
    @Nullable
    private LivingEntity held;
    private int holdTicks;
    private boolean telekinesis;
    private int beamCharge;
    private Vec3 beamDir = Vec3.ZERO;

    public DrDoom(EntityType<? extends DrDoom> type, Level level) {
        super(type, level);
        this.xpReward = 5000;
        this.setPersistenceRequired();
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Coven.NETHERITE_TOTEM.get()));
        this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, POOL_MAX)
                .add(Attributes.ATTACK_DAMAGE, 2048.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ARMOR, 30.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public double getPool() {
        return this.pool;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING) || super.isInvulnerableTo(source);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || Float.isNaN(amount) || Float.isInfinite(amount) || amount >= INFINITE_DAMAGE) {
            return; // dano infinito nao faz nada
        }
        amount = ForgeHooks.onLivingHurt(this, source, amount);
        if (amount <= 0.0F) {
            return;
        }
        amount = this.getDamageAfterArmorAbsorb(source, amount);
        amount = this.getDamageAfterMagicAbsorb(source, amount);
        if (amount <= 0.0F) {
            return;
        }
        this.getCombatTracker().recordDamage(source, amount);
        this.pool -= amount;
        if (this.pool <= 0.0D) {
            if (!this.totemUsed) {
                this.useTotem();
                return;
            }
            this.pool = 0.0D;
            super.actuallyHurt(source, 1.0E9F);
        } else {
            this.setHealth(Math.max(1.0F, (float) (this.pool / POOL_MAX) * this.getMaxHealth()));
        }
    }

    /** O Totem de Netherite dele: revive uma vez com a vida cheia e efeitos fortes. */
    private void useTotem() {
        this.totemUsed = true;
        this.pool = POOL_MAX;
        this.setHealth(this.getMaxHealth());
        this.removeAllEffects();
        this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 3));
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 3));
        this.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 9));
        this.setAbsorptionAmount(40.0F);
        this.invulnerableTime = 60;
        this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        this.level().broadcastEntityEvent(this, (byte) 35);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.swing(InteractionHand.MAIN_HAND);
        boolean hit = target.hurt(this.damageSources().mobAttack(this), MELEE_DAMAGE);
        if (hit && target instanceof LivingEntity living && this.random.nextInt(3) == 0) {
            this.throwAway(living);
        }
        return hit;
    }

    private void throwAway(LivingEntity victim) {
        Vec3 away = victim.position().subtract(this.position());
        Vec3 flat = new Vec3(away.x, 0.0D, away.z);
        flat = flat.lengthSqr() < 1.0E-4D ? this.getLookAngle() : flat.normalize();
        victim.setDeltaMovement(flat.x * 3.5D, 1.0D, flat.z * 3.5D);
        victim.hurtMarked = true;
        this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 2.0F, 0.5F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        this.bossEvent.setProgress((float) (this.pool / POOL_MAX));
        this.tickHold(level);
        this.tickBeam(level);
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.held != null || this.beamCharge > 0) {
            return;
        }
        if (--this.cooldown > 0) {
            return;
        }
        this.cooldown = 50 + this.random.nextInt(40);
        double dist = this.distanceTo(target);
        int roll = this.random.nextInt(100);
        if (dist < 4.5D && roll < 35) {
            this.startHold(target, false);
        } else if (roll < 30) {
            this.fireBolts(level, target);
        } else if (roll < 50) {
            this.explodeAround(level, target);
        } else if (roll < 70 && dist < 40.0D) {
            this.startHold(target, true);
        } else if (roll < 90) {
            this.beamCharge = 40;
            this.beamDir = target.getEyePosition().subtract(this.getEyePosition()).normalize();
            this.playSound(SoundEvents.BEACON_ACTIVATE, 3.0F, 0.6F);
        } else {
            this.fireBolts(level, target);
        }
    }

    private void fireBolts(ServerLevel level, LivingEntity target) {
        Vec3 dir = target.getEyePosition().subtract(this.getEyePosition()).normalize();
        for (int i = -2; i <= 2; i++) {
            Vec3 d = dir.yRot(i * 0.12F);
            DoomBolt bolt = new DoomBolt(level, this);
            bolt.setPos(this.getX(), this.getEyeY() - 0.2D, this.getZ());
            bolt.shoot(d.x, d.y, d.z, 1.6F, 0.0F);
            level.addFreshEntity(bolt);
        }
        this.playSound(SoundEvents.EVOKER_CAST_SPELL, 3.0F, 0.6F);
    }

    private void explodeAround(ServerLevel level, LivingEntity target) {
        for (int i = 0; i < 6; i++) {
            double x = target.getX() + (this.random.nextDouble() - 0.5D) * 14.0D;
            double z = target.getZ() + (this.random.nextDouble() - 0.5D) * 14.0D;
            level.explode(this, x, target.getY(), z, 3.5F, Level.ExplosionInteraction.MOB);
        }
    }

    private void startHold(LivingEntity target, boolean tele) {
        this.held = target;
        this.telekinesis = tele;
        this.holdTicks = tele ? 100 : 60;
        this.playSound(SoundEvents.ENDERMAN_STARE, 3.0F, 0.5F);
    }

    private void tickHold(ServerLevel level) {
        LivingEntity victim = this.held;
        if (victim == null) {
            return;
        }
        if (!victim.isAlive() || victim.level() != this.level() || --this.holdTicks <= 0) {
            this.held = null;
            if (victim.isAlive() && victim.level() == this.level()) {
                this.throwAway(victim);
            }
            this.cooldown = 40;
            return;
        }
        Vec3 look = this.getLookAngle();
        Vec3 point = this.telekinesis ? this.position().add(look.x * 5.0D, 4.5D, look.z * 5.0D)
                : this.position().add(look.x * 1.8D, 1.2D, look.z * 1.8D);
        victim.setDeltaMovement(point.subtract(victim.position()).scale(0.35D));
        victim.hurtMarked = true;
        victim.fallDistance = 0.0F;
        level.sendParticles(new DustParticleOptions(new Vector3f(0.2F, 1.0F, 0.3F), 1.6F), victim.getX(),
                victim.getY(0.5D), victim.getZ(), 10, 0.4D, 0.7D, 0.4D, 0.0D);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, victim.getX(), victim.getY(0.5D), victim.getZ(), 4, 0.5D, 0.8D, 0.5D, 0.0D);
        if (!this.telekinesis && this.holdTicks % 10 == 0) {
            victim.hurt(this.damageSources().mobAttack(this), 300.0F);
        }
    }

    private void tickBeam(ServerLevel level) {
        if (this.beamCharge <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        Vec3 eye = this.getEyePosition();
        level.sendParticles(new DustParticleOptions(new Vector3f(0.2F, 1.0F, 0.3F), 2.0F), eye.x + this.beamDir.x * 1.5D,
                eye.y + this.beamDir.y * 1.5D, eye.z + this.beamDir.z * 1.5D, 6, 0.3D, 0.3D, 0.3D, 0.0D);
        if (target != null && this.beamCharge > 10) {
            this.beamDir = target.getEyePosition().subtract(eye).normalize();
        }
        if (--this.beamCharge > 0) {
            return;
        }
        this.fireBeam(level, eye);
    }

    private void fireBeam(ServerLevel level, Vec3 start) {
        boolean grief = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        java.util.Set<Entity> hit = new java.util.HashSet<>();
        for (double d = 1.0D; d <= BEAM_RANGE; d += 1.5D) {
            Vec3 p = start.add(this.beamDir.scale(d));
            level.sendParticles(new DustParticleOptions(new Vector3f(0.2F, 1.0F, 0.3F), 3.0F), p.x, p.y, p.z, 5, 0.5D, 0.5D, 0.5D, 0.0D);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(2.5D), e -> e != this)) {
                if (hit.add(e)) {
                    e.hurt(this.damageSources().indirectMagic(this, this), 3000.0F);
                }
            }
            if (grief) {
                this.carve(level, BlockPos.containing(p));
            }
        }
        level.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, this.getSoundSource(), 4.0F, 0.5F);
    }

    private void carve(ServerLevel level, BlockPos center) {
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dy * dy + dz * dz > 9) {
                        continue;
                    }
                    BlockPos bp = center.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(bp);
                    if (!state.isAir() && state.getDestroySpeed(level, bp) >= 0.0F) {
                        level.setBlock(bp, air, 2 | 16);
                    }
                }
            }
        }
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

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("DoomPool", this.pool);
        tag.putBoolean("DoomTotemUsed", this.totemUsed);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.totemUsed = tag.getBoolean("DoomTotemUsed");
        if (this.totemUsed) {
            this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        }
        if (tag.contains("DoomPool")) {
            this.pool = Math.min(POOL_MAX, tag.getDouble("DoomPool"));
            this.setHealth(Math.max(1.0F, (float) (this.pool / POOL_MAX) * this.getMaxHealth()));
        }
    }
}
