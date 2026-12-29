package com.netheritesupremo.scorpion;

import com.netheritesupremo.coven.Coven;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Escorpiao gigante (boss, 240 de vida e 7 de dano) e seus filhotes (mesma classe, tipo SCORPION_BABY). O boss joga o
 * alvo para longe, cospe projeteis venenosos e solta filhotes para defende-lo. Dropa o Veneno de Escorpiao.
 */
public class Scorpion extends Monster {
    private static final String BABY_TAG = "netheritesupremo_scorpion_baby";

    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.GREEN,
            BossEvent.BossBarOverlay.PROGRESS);
    private int spitCooldown = 60;
    private int babyCooldown = 200;

    public Scorpion(EntityType<? extends Scorpion> type, Level level) {
        super(type, level);
        this.xpReward = this.isBoss() ? 120 : 3;
    }

    public boolean isBoss() {
        return this.getType() == Coven.SCORPION.get();
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 240.0D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    public static AttributeSupplier.Builder createBabyAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && this.isBoss() && target instanceof LivingEntity living) {
            Vec3 away = living.position().subtract(this.position());
            Vec3 flat = new Vec3(away.x, 0.0D, away.z);
            flat = flat.lengthSqr() < 1.0E-4D ? this.getLookAngle() : flat.normalize();
            living.setDeltaMovement(flat.x * 3.5D, 1.1D, flat.z * 3.5D); // joga o jogador para longe
            living.hurtMarked = true;
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1));
        }
        return hit;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level) || !this.isBoss()) {
            return;
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.isNoAi()) {
            return;
        }
        double dist = this.distanceTo(target);
        if (this.spitCooldown > 0) {
            this.spitCooldown--;
        } else if (dist > 4.0D && dist < 26.0D && this.hasLineOfSight(target)) {
            this.spitCooldown = 60;
            VenomBolt bolt = new VenomBolt(level, this);
            bolt.setPos(this.getX(), this.getY() + 1.8D, this.getZ());
            double dx = target.getX() - bolt.getX();
            double dy = target.getY(0.5D) - bolt.getY();
            double dz = target.getZ() - bolt.getZ();
            bolt.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.15D, dz, 1.5F, 3.0F);
            level.addFreshEntity(bolt);
            this.playSound(SoundEvents.LLAMA_SPIT, 2.0F, 0.6F);
        }
        if (this.babyCooldown > 0) {
            this.babyCooldown--;
        } else if (dist < 32.0D) {
            this.babyCooldown = 300;
            int alive = level.getEntitiesOfClass(Scorpion.class, this.getBoundingBox().inflate(40.0D), s -> s.getTags().contains(BABY_TAG)).size();
            for (int i = 0; i < 3 && alive + i < 8; i++) {
                Scorpion baby = Coven.SCORPION_BABY.get().create(level);
                if (baby != null) {
                    baby.moveTo(this.getX() + (this.random.nextDouble() - 0.5D) * 4.0D, this.getY(),
                            this.getZ() + (this.random.nextDouble() - 0.5D) * 4.0D, this.random.nextFloat() * 360.0F, 0.0F);
                    baby.addTag(BABY_TAG);
                    baby.setTarget(target);
                    level.addFreshEntity(baby);
                }
            }
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (this.isBoss()) {
            this.bossEvent.addPlayer(player);
        }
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
}
