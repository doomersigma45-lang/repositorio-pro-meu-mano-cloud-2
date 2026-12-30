package com.netheritesupremo.cavebiome;

import java.util.UUID;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

/**
 * Golem de Diamante (350 de vida, 40-45 de dano): vigia o Bioma de Diamante. Fica parado/andando ate alguem quebrar
 * diamante perto (ou bater nele); ai ataca ferozmente quem fez isso.
 */
public class DiamondGolem extends Monster {
    public int attackAnim;
    private UUID angryAt;
    private long angryUntil;

    public DiamondGolem(EntityType<? extends DiamondGolem> type, Level level) {
        super(type, level);
        this.xpReward = 120;
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 350.0D)
                .add(Attributes.ATTACK_DAMAGE, 42.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** Chamado quando um jogador quebra diamante perto. */
    public void anger(Player player) {
        this.angryAt = player.getUUID();
        this.angryUntil = this.level().getGameTime() + 2400L;
        this.setTarget(player);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.attackAnim > 0) {
            this.attackAnim--;
        }
        if (!this.level().isClientSide && this.angryAt != null) {
            if (this.level().getGameTime() > this.angryUntil) {
                this.angryAt = null;
            } else if (this.getTarget() == null || !this.getTarget().isAlive()) {
                Player p = this.level().getPlayerByUUID(this.angryAt);
                if (p != null && p.isAlive() && !p.isCreative() && !p.isSpectator()) {
                    this.setTarget(p);
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        this.attackAnim = 10;
        this.level().broadcastEntityEvent(this, (byte) 4);
        float dmg = 40.0F + this.random.nextInt(6);
        boolean hit = target.hurt(this.damageSources().mobAttack(this), dmg);
        if (hit && target instanceof LivingEntity) {
            target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.5D, 0.0D));
            this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.8F);
        }
        return hit;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 4) {
            this.attackAnim = 10;
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 0.9F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }
}
