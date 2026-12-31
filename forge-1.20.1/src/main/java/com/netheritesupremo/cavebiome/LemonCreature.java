package com.netheritesupremo.cavebiome;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

/** Limaozinho (Lemonling): pequeno e pacifico, abre alcapoes e vive em casinhas do Bioma de Limao. */
public class LemonCreature extends PathfinderMob {
    private BlockPos home;
    private final List<BlockPos> opened = new ArrayList<>();

    public LemonCreature(EntityType<? extends LemonCreature> type, Level level) {
        super(type, level);
        this.xpReward = 2;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    /** Define a casa: o limaozinho passa a perambular so por perto. */
    public void setHome(BlockPos pos) {
        this.home = pos;
        this.restrictTo(pos, 14);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.home != null) {
            tag.putInt("HomeX", this.home.getX());
            tag.putInt("HomeY", this.home.getY());
            tag.putInt("HomeZ", this.home.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HomeX")) {
            this.setHome(new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ")));
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.tickCount % 4 == 0) {
            this.handleTrapdoors();
        }
    }

    /** Abre (deita) os alcapoes de madeira em pe que estao por perto e fecha de novo quando se afasta. */
    private void handleTrapdoors() {
        BlockPos base = this.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-2, 0, -2), base.offset(2, 1, 2))) {
            BlockState s = this.level().getBlockState(p);
            if (s.getBlock() instanceof TrapDoorBlock && s.is(BlockTags.WOODEN_TRAPDOORS) && s.getValue(TrapDoorBlock.OPEN)
                    && s.getValue(TrapDoorBlock.HALF) == Half.BOTTOM
                    && this.distanceToSqr(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D) < 2.6D * 2.6D) {
                this.level().setBlock(p, s.setValue(TrapDoorBlock.OPEN, Boolean.FALSE), 2);
                this.level().playSound(null, p, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.8F, 1.1F);
                this.opened.add(p.immutable());
            }
        }
        Iterator<BlockPos> it = this.opened.iterator();
        while (it.hasNext()) {
            BlockPos p = it.next();
            if (this.distanceToSqr(p.getX() + 0.5D, p.getY() + 0.5D, p.getZ() + 0.5D) > 3.4D * 3.4D) {
                BlockState s = this.level().getBlockState(p);
                if (s.getBlock() instanceof TrapDoorBlock && !s.getValue(TrapDoorBlock.OPEN)) {
                    this.level().setBlock(p, s.setValue(TrapDoorBlock.OPEN, Boolean.TRUE), 2);
                    this.level().playSound(null, p, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8F, 1.1F);
                }
                it.remove();
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return CaveSounds.LEMONLING_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return CaveSounds.LEMONLING_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return CaveSounds.LEMONLING_DEATH.get();
    }
}
