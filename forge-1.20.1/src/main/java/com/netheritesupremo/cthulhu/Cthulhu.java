package com.netheritesupremo.cthulhu;

import com.netheritesupremo.parasite.ParasiteEnderman;
import com.netheritesupremo.parasite.ParasitePlayer;
import com.netheritesupremo.skeleton.ModEffects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import org.joml.Vector3f;

/**
 * Cthulhu: o boss com mais vida e mais dano do mod (1.000.000 de vida e 50.000 de dano; o jogo limita os atributos a
 * 1024/2048, entao a vida e uma reserva propria e o dano e aplicado direto). Tem 16 blocos de altura, voa, atravessa
 * blocos, quebra qualquer bloco (inclusive bedrock, se mobGriefing estiver ligado), solta raios, usa telecinese e dispara
 * um feixe com explosao de 240x122 blocos ({@link CthulhuBlast}). Fica adormecido nos oceanos de Plutao ate ser
 * acordado por uma explosao ou pelo ritual de um Jogador Parasita com um Enderman Parasita.
 */
public class Cthulhu extends Monster {
    public static final double POOL_MAX = 1_000_000.0D;
    public static final float MELEE_DAMAGE = 50_000.0F;
    private static final float INFINITE_DAMAGE = 1.0E9F;
    private static final double BEAM_RANGE = 160.0D;
    private static final EntityDataAccessor<Boolean> DORMANT = SynchedEntityData.defineId(Cthulhu.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.NOTCHED_20);
    private double pool = POOL_MAX;
    private int cooldown = 100;
    private int attackCooldown = 0;
    private int blastCooldown = 300;
    @Nullable
    private LivingEntity held;
    private int holdTicks;
    private int beamCharge;
    private Vec3 beamDir = Vec3.ZERO;

    public Cthulhu(EntityType<? extends Cthulhu> type, Level level) {
        super(type, level);
        this.xpReward = 50000;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1024.0D)
                .add(Attributes.ATTACK_DAMAGE, 2048.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DORMANT, false);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    public boolean isDormant() {
        return this.entityData.get(DORMANT);
    }

    public void setDormant(boolean dormant) {
        this.entityData.set(DORMANT, dormant);
        this.bossEvent.setVisible(!dormant);
    }

    /** A vida real e a reserva propria: o atributo do jogo para em 1024, entao o maximo e informado direto. */
    @Override
    public float getMaxHealth() {
        return (float) POOL_MAX;
    }

    public double getPool() {
        return this.pool;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
            @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        if (reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION) {
            this.setDormant(true); // nasce dormindo no fundo do oceano
        }
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    /** Acorda (explosao ou ritual). */
    public void wake() {
        if (!this.isDormant() || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        this.setDormant(false);
        this.cooldown = 80;
        this.blastCooldown = 200;
        for (int i = 0; i < 6; i++) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(this.getX() + (this.random.nextDouble() - 0.5D) * 40.0D, this.getY(),
                        this.getZ() + (this.random.nextDouble() - 0.5D) * 40.0D);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
        }
        level.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, this.getSoundSource(), 12.0F, 0.4F);
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(160.0D))) {
            p.displayClientMessage(Component.translatable("message.netheritesupremo.cthulhu_awake"), false);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (this.isDormant()) {
            return true;
        }
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.IS_EXPLOSION)
                || source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypeTags.IS_LIGHTNING) || super.isInvulnerableTo(source);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || Float.isNaN(amount) || Float.isInfinite(amount) || amount >= INFINITE_DAMAGE) {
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
        if (this.pool <= 0.0D) {
            this.pool = 0.0D;
            super.actuallyHurt(source, 1.0E9F);
        } else {
            this.setHealth(Math.max(1.0F, (float) this.pool));
        }
    }

    /** Quando o pai e derrotado surge o filho (selvagem, para ser vencido e domesticado). */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel level && !this.isDormant()) {
            CthulhuSon son = com.netheritesupremo.coven.Coven.CTHULHU_SON.get().create(level);
            if (son != null) {
                son.moveTo(this.getX(), this.getY() + 2.0D, this.getZ(), this.getYRot(), 0.0F);
                son.setTarget(this.lastHurtByPlayer);
                level.addFreshEntity(son);
                for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(160.0D))) {
                    p.displayClientMessage(Component.translatable("message.netheritesupremo.cthulhu_son_appears"), false);
                }
            }
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(22.0D, 2.0D, 22.0D); // as asas passam bem da caixa de colisao
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.swing(InteractionHand.MAIN_HAND);
        boolean hit = target.hurt(this.damageSources().mobAttack(this), MELEE_DAMAGE);
        if (hit && target instanceof LivingEntity living) {
            Vec3 away = living.position().subtract(this.position());
            Vec3 flat = new Vec3(away.x, 0.0D, away.z);
            flat = flat.lengthSqr() < 1.0E-4D ? this.getLookAngle() : flat.normalize();
            living.setDeltaMovement(flat.x * 4.0D, 1.2D, flat.z * 4.0D);
            living.hurtMarked = true;
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 6.0F, 0.3F);
        }
        return hit;
    }

    @Override
    public void tick() {
        boolean dormant = this.isDormant();
        this.noPhysics = !dormant; // atravessa blocos
        if (!dormant && !this.level().isClientSide) {
            this.steer();
        }
        super.tick();
        this.noPhysics = false;
        this.setNoGravity(!dormant);
    }

    /** Voo: aproxima-se do alvo (ou fica parado se nao tem alvo). Roda antes do movimento do tick. */
    private void steer() {
        if (this.isNoAi()) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.beamCharge > 0 || this.held != null) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5D));
            if (target != null && target.isAlive()) {
                this.getLookControl().setLookAt(target, 60.0F, 60.0F);
            }
            return;
        }
        Vec3 goal = new Vec3(target.getX(), target.getY() + 3.0D, target.getZ());
        Vec3 delta = goal.subtract(this.position());
        double dist = delta.length();
        if (dist > 9.0D) {
            double speed = dist > 60.0D ? 1.6D : 0.7D;
            this.setDeltaMovement(delta.normalize().scale(Math.min(speed, dist * 0.1)));
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }
        this.getLookControl().setLookAt(target, 60.0F, 60.0F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.isDormant()) {
            this.setTarget(null);
            if (this.tickCount % 20 == 0) {
                this.checkRitual(level);
            }
            return;
        }
        this.bossEvent.setProgress((float) (this.pool / POOL_MAX));
        if (this.isNoAi()) {
            return;
        }
        if (this.tickCount % 2 == 0 && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            this.breakAround(level);
        }
        this.tickHold(level);
        this.tickBeam(level);
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.blastCooldown > 0) {
            this.blastCooldown--;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        if (this.attackCooldown <= 0 && this.beamCharge <= 0 && this.distanceTo(target) < 9.0F + target.getBbWidth()) {
            this.attackCooldown = 25;
            this.doHurtTarget(target);
        }
        if (this.held != null || this.beamCharge > 0 || --this.cooldown > 0) {
            return;
        }
        this.cooldown = 60 + this.random.nextInt(50);
        int roll = this.random.nextInt(100);
        if (roll < 35) {
            this.lightningStorm(level);
        } else if (roll < 60) {
            this.startHold(target);
        } else if (this.blastCooldown <= 0) {
            this.beamCharge = 80;
            this.beamDir = target.getEyePosition().subtract(this.getEyePosition()).normalize();
            this.playSound(SoundEvents.BEACON_ACTIVATE, 10.0F, 0.4F);
        } else {
            this.lightningStorm(level);
        }
    }

    /** Ritual: um Jogador Parasita e um Enderman Parasita por perto acordam o Cthulhu. */
    private void checkRitual(ServerLevel level) {
        AABB box = this.getBoundingBox().inflate(48.0D);
        java.util.List<ParasiteEnderman> enders = level.getEntitiesOfClass(ParasiteEnderman.class, box);
        java.util.List<LivingEntity> players = level.getEntitiesOfClass(LivingEntity.class, box, e -> e instanceof ParasitePlayer
                || (e instanceof Player p && (p.hasEffect(ModEffects.INFESTATION.get()) || p.hasEffect(ModEffects.PARASITIZED.get()))));
        if (!enders.isEmpty() && !players.isEmpty()) {
            enders.get(0).discard(); // sacrificio
            if (players.get(0) instanceof ParasitePlayer pp) {
                pp.discard();
            }
            level.sendParticles(ParticleTypes.SOUL, this.getX(), this.getY() + 8.0D, this.getZ(), 80, 4.0D, 8.0D, 4.0D, 0.05D);
            this.wake();
        }
    }

    /** Quebra qualquer bloco dentro do corpo dele (bedrock inclusive). */
    private void breakAround(ServerLevel level) {
        AABB box = this.getBoundingBox().inflate(1.0D, 0.5D, 1.0D);
        BlockState air = Blocks.AIR.defaultBlockState();
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && state.getFluidState().isEmpty()) {
                level.setBlock(pos, air, 2 | 16 | 32);
            }
        }
    }

    private void lightningStorm(ServerLevel level) {
        for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(100.0D), e -> e.isAlive() && !e.isSpectator()
                && !e.isCreative())) {
            for (int i = 0; i < 3; i++) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                if (bolt != null) {
                    bolt.moveTo(p.getX() + (i == 0 ? 0.0D : (this.random.nextDouble() - 0.5D) * 8.0D), p.getY(),
                            p.getZ() + (i == 0 ? 0.0D : (this.random.nextDouble() - 0.5D) * 8.0D));
                    level.addFreshEntity(bolt);
                }
            }
            p.hurt(this.damageSources().indirectMagic(this, this), 8000.0F);
        }
        this.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 10.0F, 0.5F);
    }

    private void startHold(LivingEntity target) {
        this.held = target;
        this.holdTicks = 100;
        this.playSound(SoundEvents.ENDERMAN_STARE, 10.0F, 0.3F);
    }

    private void tickHold(ServerLevel level) {
        LivingEntity victim = this.held;
        if (victim == null) {
            return;
        }
        if (!victim.isAlive() || victim.level() != this.level() || --this.holdTicks <= 0) {
            this.held = null;
            if (victim.isAlive() && victim.level() == this.level()) {
                Vec3 look = this.getLookAngle();
                victim.setDeltaMovement(look.x * 4.0D, -1.5D, look.z * 4.0D);
                victim.hurtMarked = true;
            }
            this.cooldown = 40;
            return;
        }
        Vec3 look = this.getLookAngle();
        Vec3 point = this.position().add(look.x * 14.0D, 16.0D, look.z * 14.0D);
        victim.setDeltaMovement(point.subtract(victim.position()).scale(0.3D));
        victim.hurtMarked = true;
        victim.fallDistance = 0.0F;
        level.sendParticles(new DustParticleOptions(new Vector3f(0.3F, 0.1F, 0.6F), 1.8F), victim.getX(), victim.getY(0.5D),
                victim.getZ(), 12, 0.5D, 0.8D, 0.5D, 0.0D);
        if (this.holdTicks % 20 == 0) {
            victim.hurt(this.damageSources().indirectMagic(this, this), 2000.0F);
        }
    }

    private void tickBeam(ServerLevel level) {
        if (this.beamCharge <= 0) {
            return;
        }
        LivingEntity target = this.getTarget();
        Vec3 eye = this.getEyePosition();
        level.sendParticles(new DustParticleOptions(new Vector3f(0.6F, 0.1F, 1.0F), 3.0F), eye.x + this.beamDir.x * 3.0D,
                eye.y + this.beamDir.y * 3.0D, eye.z + this.beamDir.z * 3.0D, 10, 1.0D, 1.0D, 1.0D, 0.0D);
        if (target != null && this.beamCharge > 15) {
            this.beamDir = target.getEyePosition().subtract(eye).normalize();
        }
        if (--this.beamCharge > 0) {
            return;
        }
        this.fireBeam(level, eye);
    }

    private void fireBeam(ServerLevel level, Vec3 start) {
        Vec3 end = start.add(this.beamDir.scale(BEAM_RANGE));
        HitResult hr = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 impact = hr.getType() == HitResult.Type.MISS ? end : hr.getLocation();
        double len = impact.subtract(start).length();
        java.util.Set<Entity> hit = new java.util.HashSet<>();
        for (double d = 2.0D; d <= len; d += 2.0D) {
            Vec3 p = start.add(this.beamDir.scale(d));
            level.sendParticles(new DustParticleOptions(new Vector3f(0.6F, 0.1F, 1.0F), 4.0F), p.x, p.y, p.z, 4, 1.0D, 1.0D, 1.0D, 0.0D);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(4.0D), e -> e != this)) {
                if (hit.add(e)) {
                    e.hurt(this.damageSources().indirectMagic(this, this), 40000.0F);
                }
            }
        }
        this.blastCooldown = 900;
        CthulhuBlast.start(level, BlockPos.containing(impact), this);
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
        tag.putDouble("CthulhuPool", this.pool);
        tag.putBoolean("Dormant", this.isDormant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDormant(tag.getBoolean("Dormant"));
        if (tag.contains("CthulhuPool")) {
            this.pool = Math.min(POOL_MAX, tag.getDouble("CthulhuPool"));
            this.setHealth(Math.max(1.0F, (float) this.pool));
        }
    }
}
