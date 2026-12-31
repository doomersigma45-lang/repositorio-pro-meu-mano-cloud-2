package com.netheritesupremo.cavebiome;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Peixe-limao (amarelo) e peixe-lima (verde): vivem nos rios de suco do Bioma de Limao. */
public class LemonFish extends AbstractSchoolingFish {
    public LemonFish(EntityType<? extends LemonFish> type, Level level) {
        super(type, level);
    }

    public boolean isGreen() {
        return this.getType() == CaveBiomes.LIME_FISH.get();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractFish.createAttributes();
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(this.isGreen() ? CaveBiomes.LIME_FISH_BUCKET.get() : CaveBiomes.LEMON_FISH_BUCKET.get());
    }

    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.COD_FLOP;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COD_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.COD_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COD_DEATH;
    }

    @Override
    public boolean isInWater() {
        return super.isInWater() || CaveFluids.inOwnWater(this);
    }
}
