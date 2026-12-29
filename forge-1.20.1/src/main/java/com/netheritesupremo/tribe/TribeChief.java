package com.netheritesupremo.tribe;

import com.netheritesupremo.coven.Coven;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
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
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Lider da Tribo (boss, 300 de vida e 6 de dano): solta uma saraivada de flechas envenenadas, invoca ajudantes
 * (arqueiros e guerreiros de espada de pedra) e usa o cajado para regenerar a vida deles. Dropa o Cajado da Tribo.
 */
public class TribeChief extends Monster {
    private static final String HELPER_TAG = "netheritesupremo_tribe_helper";

    private final ServerBossEvent bossEvent = new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.YELLOW,
            BossEvent.BossBarOverlay.PROGRESS);
    private int volleyCooldown = 80;
    private int summonCooldown = 60;
    private int healCooldown = 80;

    public TribeChief(EntityType<? extends TribeChief> type, Level level) {
        super(type, level);
        this.xpReward = 100;
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Coven.TRIBE_STAFF.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level)) {
            return;
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        if (this.isNoAi()) {
            return;
        }
        if (this.healCooldown > 0) {
            this.healCooldown--;
        } else {
            this.healCooldown = 80;
            for (TribeMember m : level.getEntitiesOfClass(TribeMember.class, this.getBoundingBox().inflate(24.0D), e -> e.isAlive()
                    && e.getHealth() < e.getMaxHealth())) {
                m.heal(m.getMaxHealth() * 0.2F); // o cajado regenera os ajudantes
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, m.getX(), m.getY(1.0D), m.getZ(), 8, 0.4D, 0.6D, 0.4D, 0.0D);
            }
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        if (this.volleyCooldown > 0) {
            this.volleyCooldown--;
        } else if (this.distanceTo(target) > 5.0F && this.distanceTo(target) < 32.0F && this.hasLineOfSight(target)) {
            this.volleyCooldown = 90;
            this.poisonVolley(level, target);
        }
        if (this.summonCooldown > 0) {
            this.summonCooldown--;
        } else {
            this.summonCooldown = 400;
            this.summonHelpers(level, target);
        }
    }

    private void poisonVolley(ServerLevel level, LivingEntity target) {
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        this.playSound(SoundEvents.SKELETON_SHOOT, 1.5F, 0.8F);
        for (int i = 0; i < 6; i++) {
            Arrow arrow = new Arrow(level, this);
            arrow.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1));
            arrow.setBaseDamage(2.0D);
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            double dx = target.getX() - this.getX();
            double dy = target.getY(0.33D) - arrow.getY();
            double dz = target.getZ() - this.getZ();
            arrow.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2D, dz, 1.8F, 12.0F);
            level.addFreshEntity(arrow);
        }
    }

    private void summonHelpers(ServerLevel level, LivingEntity target) {
        int alive = level.getEntitiesOfClass(TribeMember.class, this.getBoundingBox().inflate(48.0D), m -> m.getTags().contains(HELPER_TAG)).size();
        for (int i = 0; i < 4 && alive + i < 8; i++) {
            TribeMember m = Coven.TRIBE_MEMBER.get().create(level);
            if (m == null) {
                continue;
            }
            m.moveTo(this.getX() + (this.random.nextDouble() - 0.5D) * 6.0D, this.getY(), this.getZ() + (this.random.nextDouble() - 0.5D) * 6.0D,
                    this.random.nextFloat() * 360.0F, 0.0F);
            m.addTag(HELPER_TAG);
            m.setArcher(i % 2 == 0); // arqueiros e guerreiros
            m.setTarget(target);
            level.addFreshEntity(m);
        }
        this.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 2.0F, 0.8F);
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
}
