package com.netheritesupremo.ufo;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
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
import net.minecraft.world.level.block.state.BlockState;

/** Robo acompanhante dos alienigenas de Voronezh (1.97.0): caixa com bracos e pernas, segue os gigantes e ataca quem eles atacam. Hostil. */
public class VoronezhRobot extends Monster {
    public VoronezhRobot(EntityType<? extends VoronezhRobot> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, false));
        this.goalSelector.addGoal(3, new FollowAlienGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.6F, 1.7F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.8F;
    }

    /** Segue o alienigena gigante mais proximo e copia o alvo dele. */
    private static final class FollowAlienGoal extends Goal {
        private final VoronezhRobot robot;
        private VoronezhAlien leader;
        private int recalc;

        FollowAlienGoal(VoronezhRobot robot) {
            this.robot = robot;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            List<VoronezhAlien> list = this.robot.level().getEntitiesOfClass(VoronezhAlien.class, this.robot.getBoundingBox().inflate(24.0D, 8.0D, 24.0D));
            VoronezhAlien best = null;
            double bd = Double.MAX_VALUE;
            for (VoronezhAlien a : list) {
                double d = this.robot.distanceToSqr(a);
                if (a.isAlive() && d < bd) {
                    bd = d;
                    best = a;
                }
            }
            this.leader = best;
            if (best == null) {
                return false;
            }
            if (this.robot.getTarget() == null && best.getTarget() != null) {
                this.robot.setTarget(best.getTarget());
            }
            return this.robot.getTarget() == null && bd > 16.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return this.leader != null && this.leader.isAlive() && this.robot.getTarget() == null && this.robot.distanceToSqr(this.leader) > 9.0D;
        }

        @Override
        public void tick() {
            if (--this.recalc <= 0) {
                this.recalc = 10;
                this.robot.getNavigation().moveTo(this.leader, 1.15D);
            }
        }

        @Override
        public void stop() {
            this.robot.getNavigation().stop();
            this.leader = null;
        }
    }
}
