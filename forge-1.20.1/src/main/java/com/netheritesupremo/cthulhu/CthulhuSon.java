package com.netheritesupremo.cthulhu;

import javax.annotation.Nullable;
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
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;

/**
 * Filho do Cthulhu: mais fraco que o pai (250.000 de vida, 10.000 de dano, 8 blocos de altura). So surge quando o pai e
 * derrotado e nasce selvagem e agressivo. Nao morre para quem o enfrenta: ao chegar a 0 de vida, quem o venceu vira o
 * dono, ele recupera toda a vida e passa a ser pet. Depois de domesticado voa, segue o dono, ataca quem o dono ataca e
 * pode ser montado (clique direito; agachado + clique direito manda sentar/levantar).
 */
public class CthulhuSon extends TamableAnimal {
    public static final double POOL_MAX = 250_000.0D;
    public static final float MELEE_DAMAGE = 10_000.0F;

    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.GREEN,
            BossEvent.BossBarOverlay.NOTCHED_10);
    private double pool = POOL_MAX;
    private int attackCooldown;
    private int boltCooldown = 80;

    public CthulhuSon(EntityType<? extends CthulhuSon> type, Level level) {
        super(type, level);
        this.xpReward = 5000;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1024.0D)
                .add(Attributes.ATTACK_DAMAGE, 2048.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 96.0D);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                e -> !this.isTame() && !((Player) e).isCreative() && !e.isSpectator()));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    /** A vida real e a reserva propria: o atributo do jogo para em 1024, entao o maximo e informado direto. */
    @Override
    public float getMaxHealth() {
        return (float) POOL_MAX;
    }

    public double getPool() {
        return this.pool;
    }

    private void updateHealthBar() {
        this.setHealth(Math.max(1.0F, (float) this.pool));
        this.bossEvent.setProgress((float) (this.pool / POOL_MAX));
        this.bossEvent.setVisible(!this.isTame());
    }

    // ------------------------------------------------------------------ dano e domesticacao
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        Entity attacker = source.getEntity();
        if (this.isTame() && attacker instanceof LivingEntity le && this.isOwnedBy(le)) {
            return true; // o dono nao machuca o pet
        }
        return source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypes.IN_WALL) || source.is(DamageTypeTags.IS_LIGHTNING) || super.isInvulnerableTo(source);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || Float.isNaN(amount)) {
            return;
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            super.actuallyHurt(source, 1.0E9F); // /kill e void matam
            return;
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
        if (this.pool > 0.0D) {
            this.updateHealthBar();
            return;
        }
        if (!this.isTame()) {
            // derrotado na luta: quem o venceu vira o dono
            Player winner = source.getEntity() instanceof Player p ? p : this.lastHurtByPlayer;
            if (winner != null) {
                this.tameBy(winner);
            } else {
                this.pool = 1.0D;
                this.updateHealthBar();
            }
            return;
        }
        this.pool = 0.0D;
        super.actuallyHurt(source, 1.0E9F);
    }

    private void tameBy(Player winner) {
        this.tame(winner);
        this.pool = POOL_MAX; // recupera toda a vida
        this.setTarget(null);
        this.setLastHurtByMob(null);
        this.lastHurtByPlayer = null;
        this.setOrderedToSit(false);
        this.updateHealthBar();
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 4.0D, this.getZ(), 30, 2.0D, 3.0D, 2.0D, 0.1D);
            level.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, this.getSoundSource(), 3.0F, 1.2F);
        }
        winner.displayClientMessage(Component.translatable("message.netheritesupremo.cthulhu_son_tamed"), false);
    }

    @Override
    public void heal(float amount) {
        super.heal(amount);
        if (this.isTame() && this.pool < POOL_MAX) {
            this.pool = Math.min(POOL_MAX, this.pool + amount);
        }
    }

    // ------------------------------------------------------------------ montaria
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isTame() && this.isOwnedBy(player)) {
            if (player.isSecondaryUseActive()) {
                if (!this.level().isClientSide) {
                    this.setOrderedToSit(!this.isOrderedToSit());
                    this.setInSittingPose(this.isOrderedToSit());
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (!this.level().isClientSide) {
                this.setOrderedToSit(false);
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof Player p && this.isTame() && this.isOwnedBy(p) ? p : null;
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getBbHeight() * 0.85D;
    }

    @Override
    public void travel(Vec3 input) {
        LivingEntity rider = this.getControllingPassenger();
        if (this.isAlive() && rider != null) {
            this.setYRot(rider.getYRot());
            this.yRotO = this.getYRot();
            this.setXRot(rider.getXRot() * 0.5F);
            this.setRot(this.getYRot(), this.getXRot());
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.yBodyRot;
            Vec3 look = rider.getLookAngle();
            Vec3 right = Vec3.directionFromRotation(0.0F, this.getYRot() + 90.0F);
            float forward = rider.zza;
            float strafe = rider.xxa;
            Vec3 motion = look.scale(forward * 1.0D).add(right.scale(-strafe * 0.6D));
            this.setDeltaMovement(motion);
            this.move(MoverType.SELF, this.getDeltaMovement());
        } else {
            super.travel(input);
        }
    }

    // ------------------------------------------------------------------ comportamento
    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(11.0D, 1.0D, 11.0D);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.swing(InteractionHand.MAIN_HAND);
        boolean hit = target.hurt(this.damageSources().mobAttack(this), MELEE_DAMAGE);
        if (hit && target instanceof LivingEntity living) {
            Vec3 away = living.position().subtract(this.position());
            Vec3 flat = new Vec3(away.x, 0.0D, away.z);
            flat = flat.lengthSqr() < 1.0E-4D ? this.getLookAngle() : flat.normalize();
            living.setDeltaMovement(flat.x * 2.5D, 0.8D, flat.z * 2.5D);
            living.hurtMarked = true;
        }
        return hit;
    }

    @Override
    public void tick() {
        boolean riding = this.getControllingPassenger() != null;
        this.noPhysics = !riding; // sem passageiro atravessa blocos (como o pai)
        if (!this.level().isClientSide && !riding && !this.isNoAi()) {
            this.steer();
        }
        super.tick();
        this.noPhysics = false;
        this.setNoGravity(true);
    }

    private void steer() {
        LivingEntity target = this.getTarget();
        LivingEntity owner = this.getOwner();
        if (this.isOrderedToSit()) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }
        Vec3 goal = null;
        double stop = 6.0D;
        if (target != null && target.isAlive()) {
            goal = new Vec3(target.getX(), target.getY() + 2.0D, target.getZ());
            this.getLookControl().setLookAt(target, 60.0F, 60.0F);
        } else if (this.isTame() && owner != null && owner.level() == this.level()) {
            goal = new Vec3(owner.getX(), owner.getY() + 4.0D, owner.getZ());
            stop = 10.0D;
            if (this.distanceToSqr(owner) > 80.0D * 80.0D) {
                this.teleportTo(owner.getX(), owner.getY() + 4.0D, owner.getZ());
                return;
            }
        }
        if (goal == null) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5D));
            return;
        }
        Vec3 delta = goal.subtract(this.position());
        double dist = delta.length();
        if (dist > stop) {
            double speed = dist > 40.0D ? 1.4D : 0.6D;
            this.setDeltaMovement(delta.normalize().scale(Math.min(speed, dist * 0.1D)));
        } else {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5D));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        this.bossEvent.setVisible(!this.isTame());
        if (this.isNoAi() || this.getControllingPassenger() != null) {
            return;
        }
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.boltCooldown > 0) {
            this.boltCooldown--;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.isOrderedToSit()) {
            return;
        }
        if (this.attackCooldown <= 0 && this.distanceTo(target) < 5.0F + target.getBbWidth()) {
            this.attackCooldown = 25;
            this.doHurtTarget(target);
        }
        if (this.boltCooldown <= 0 && this.distanceTo(target) < 40.0F) {
            this.boltCooldown = 100;
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(target.getX(), target.getY(), target.getZ());
                level.addFreshEntity(bolt);
            }
            target.hurt(this.damageSources().indirectMagic(this, this), 2000.0F);
        }
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !(target instanceof CthulhuSon) && super.canAttack(target);
    }

    // ------------------------------------------------------------------ barra de vida e NBT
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
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("SonPool", this.pool);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SonPool")) {
            this.pool = Math.min(POOL_MAX, tag.getDouble("SonPool"));
        }
        this.updateHealthBar();
    }
}
