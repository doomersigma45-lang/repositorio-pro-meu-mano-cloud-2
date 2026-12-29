package com.netheritesupremo.entity;

import com.netheritesupremo.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Nether Fusion: fusao dos Cavaleiros de Netherite com os Netherbots (sem corpo de player). Voa, solta lasers e tem o
 * totem do Netherbot (revive uma vez, mais forte), e empunha uma espada: invoca Cavaleiros de Netherite para ajuda-lo.
 * Dropa blocos de ferro, de netherite e de redstone.
 */
public class NetherFusion extends Netherbot {
    private static final String MINION_TAG = "netheritesupremo_fusion_knight";
    private int knightCooldown = 200;

    private final PathNavigation airNav;
    private final MoveControl airMove;
    private final PathNavigation groundNav;
    private final MoveControl groundMove;
    private boolean airborne;
    private int airLock;

    public NetherFusion(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 800;
        this.airNav = this.navigation;
        this.airMove = this.moveControl;
        this.groundNav = new GroundPathNavigation(this, level);
        this.groundMove = new MoveControl(this);
        this.setMaxUpStep(1.6F);
        this.setAir(false);
    }

    /** Anda quase o tempo todo; so voa para alcancar o oponente distante ou no alto. */
    private void setAir(boolean air) {
        this.airborne = air;
        this.navigation = air ? this.airNav : this.groundNav;
        this.moveControl = air ? this.airMove : this.groundMove;
        this.setNoGravity(air);
        if (!air) {
            this.navigation.stop();
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SummonBombRobotsGoal(this));
        this.goalSelector.addGoal(2, new LaserGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public static AttributeSupplier.Builder createFusionAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D)
                .add(Attributes.ATTACK_DAMAGE, 50.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FLYING_SPEED, 0.8D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    public float getLaserDamage() {
        return super.getLaserDamage() * 1.4F;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level) || this.isNoAi()) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (this.airLock > 0) {
            this.airLock--;
        }
        boolean hasTarget = target != null && target.isAlive();
        if (!this.airborne && hasTarget && (this.distanceTo(target) > 16.0F || target.getY() - this.getY() > 3.5D)) {
            this.setAir(true);
            this.airLock = 60;
        } else if (this.airborne && this.airLock <= 0 && (!hasTarget
                || (this.distanceTo(target) < 9.0F && target.getY() - this.getY() < 2.5D))) {
            this.setAir(false);
        }
        if (!hasTarget) {
            return;
        }
        if (this.knightCooldown > 0) {
            this.knightCooldown--;
            return;
        }
        this.knightCooldown = 500;
        int alive = level.getEntitiesOfClass(NetheriteKnight.class, this.getBoundingBox().inflate(48.0D), k -> k.getTags().contains(MINION_TAG)).size();
        for (int i = 0; i < 2 && alive + i < 4; i++) {
            NetheriteKnight knight = ModEntities.NETHERITE_KNIGHT.get().create(level);
            if (knight != null) {
                knight.moveTo(this.getX() + (this.random.nextDouble() - 0.5D) * 6.0D, this.getY(), this.getZ() + (this.random.nextDouble() - 0.5D) * 6.0D,
                        this.random.nextFloat() * 360.0F, 0.0F);
                knight.addTag(MINION_TAG);
                knight.setTarget(target);
                level.addFreshEntity(knight);
            }
        }
    }
}
