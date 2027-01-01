package com.netheritesupremo.ufo;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Alienigena de Eagle River (1.97.0): ser pequeno de traje prateado. 14 de vida, 2 de dano.
 * Humor 0 = troca (balde de agua por 4 panquecas), 1 = generoso (da itens), 2 = hostil (ataca).
 */
public class EagleRiverAlien extends PathfinderMob {
    private static final EntityDataAccessor<Integer> MOOD = SynchedEntityData.defineId(EagleRiverAlien.class, EntityDataSerializers.INT);
    private boolean gifted;
    private int tradeCooldown;

    public EagleRiverAlien(EntityType<? extends EagleRiverAlien> type, Level level) {
        super(type, level);
        this.xpReward = 3;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(MOOD, 0);
    }

    public int getMood() {
        return this.entityData.get(MOOD);
    }

    public void setMood(int mood) {
        this.entityData.set(MOOD, mood);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, e -> this.getMood() == 2));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.tradeCooldown > 0) {
            this.tradeCooldown--;
        }
        if (!this.level().isClientSide && this.getMood() == 1 && !this.gifted && this.tickCount % 20 == 0) {
            Player p = this.level().getNearestPlayer(this, 5.0D);
            if (p != null && !p.isSpectator()) {
                this.giveGift(p);
            }
        }
    }

    private void giveGift(Player player) {
        this.gifted = true;
        ItemStack[] pool = {
                new ItemStack(UfoContent.PANCAKE.get(), 4), new ItemStack(Items.GOLDEN_CARROT, 4), new ItemStack(Items.COOKED_BEEF, 5),
                new ItemStack(Items.EXPERIENCE_BOTTLE, 6), new ItemStack(Items.AMETHYST_SHARD, 4), new ItemStack(Items.IRON_INGOT, 5),
                new ItemStack(Items.GOLDEN_APPLE, 1), new ItemStack(Items.ENDER_PEARL, 2), new ItemStack(Items.GLOW_BERRIES, 8)};
        ItemStack gift = pool[this.random.nextInt(pool.length)];
        this.lookAt(player, 30.0F, 30.0F);
        if (!player.getInventory().add(gift)) {
            player.drop(gift, false);
        }
        this.playSound(SoundEvents.VILLAGER_YES, 1.0F, 1.8F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0D, this.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.0D);
        }
        player.displayClientMessage(Component.translatable("ufo.eagle.gift"), true);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.getMood() == 2) {
            return super.mobInteract(player, hand);
        }
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (stack.is(Items.WATER_BUCKET)) {
            if (this.tradeCooldown > 0) {
                return InteractionResult.CONSUME;
            }
            this.tradeCooldown = 40;
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            ItemStack out = new ItemStack(UfoContent.PANCAKE.get(), 4);
            if (!player.getInventory().add(out)) {
                player.drop(out, false);
            }
            this.playSound(SoundEvents.VILLAGER_TRADE, 1.0F, 1.6F);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0D, this.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.0D);
            }
            return InteractionResult.CONSUME;
        }
        if (!this.gifted) {
            this.giveGift(player);
        } else {
            player.displayClientMessage(Component.translatable("ufo.eagle.hint"), true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Mood", this.getMood());
        tag.putBoolean("Gifted", this.gifted);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setMood(tag.getInt("Mood"));
        this.gifted = tag.getBoolean("Gifted");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.5F;
    }
}
