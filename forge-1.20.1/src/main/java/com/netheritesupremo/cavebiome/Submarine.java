package com.netheritesupremo.cavebiome;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Submarino: vai ate 2 pessoas, anda pela agua na direcao que o piloto olha e gasta petroleo (balde = 5 min de motor). */
public class Submarine extends PathfinderMob {
    private static final EntityDataAccessor<Integer> FUEL = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> THRUST = SynchedEntityData.defineId(Submarine.class, EntityDataSerializers.BOOLEAN);
    public static final int MAX_FUEL = 24000;
    public static final int BUCKET_FUEL = 6000;
    public static final int MISSILE_FUEL = 500;
    private long nextMissile;
    private static final double MAX_SPEED = 0.62D;

    public Submarine(EntityType<? extends Submarine> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(FUEL, 0);
        this.entityData.define(THRUST, Boolean.FALSE);
    }

    public int getFuel() {
        return this.entityData.get(FUEL);
    }

    public void setFuel(int fuel) {
        this.entityData.set(FUEL, Mth.clamp(fuel, 0, MAX_FUEL));
    }

    public boolean isThrusting() {
        return this.entityData.get(THRUST);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fuel", this.getFuel());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setFuel(tag.getInt("Fuel"));
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean isInWater() {
        return super.isInWater() || CaveFluids.inOwnWater(this);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < 2;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof Player player ? player : null;
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.4D;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction func) {
        double back = this.getPassengers().indexOf(passenger) == 0 ? 0.1D : -0.8D;
        Vec3 off = new Vec3(0.0D, 0.0D, back).yRot(-this.getYRot() * ((float) Math.PI / 180F));
        super.positionRider(passenger, (e, x, y, z) -> func.accept(e, x + off.x, y, z + off.z));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(CaveFluids.PETROLEUM.bucket.get())) {
            if (!this.level().isClientSide) {
                this.setFuel(this.getFuel() + BUCKET_FUEL);
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                }
                this.level().playSound(null, this.blockPosition(), SoundEvents.BUCKET_EMPTY, SoundSource.NEUTRAL, 1.0F, 0.8F);
                player.displayClientMessage(Component.translatable("message.netheritesupremo.submarine_fuel", this.getFuel() * 100 / MAX_FUEL), true);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (player.isSecondaryUseActive()) {
            if (this.isVehicle()) {
                return InteractionResult.PASS;
            }
            if (!this.level().isClientSide) {
                this.spawnAtLocation(new ItemStack(CaveBiomes.SUBMARINE_ITEM.get()));
                this.discard();
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.getPassengers().size() < 2) {
            if (!this.level().isClientSide) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    /** Disparado pelo piloto (botao esquerdo do mouse): custa combustivel e tem pausa de 1,25 s. */
    public void fireMissile(Player pilot) {
        if (this.level().isClientSide) {
            return;
        }
        long now = this.level().getGameTime();
        if (now < this.nextMissile) {
            return;
        }
        if (this.getFuel() < MISSILE_FUEL) {
            pilot.displayClientMessage(Component.translatable("message.netheritesupremo.submarine_empty"), true);
            return;
        }
        this.nextMissile = now + 25L;
        this.setFuel(this.getFuel() - MISSILE_FUEL);
        Vec3 look = pilot.getLookAngle();
        SubmarineMissile missile = new SubmarineMissile(CaveBiomes.SUBMARINE_MISSILE.get(), this.level());
        missile.setOwner(pilot);
        Vec3 start = pilot.getEyePosition().add(look.scale(2.4D));
        missile.setPos(start.x, start.y, start.z);
        missile.shoot(look.x, look.y, look.z, 2.2F, 0.0F);
        this.level().addFreshEntity(missile);
        this.level().playSound(null, this.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.NEUTRAL, 1.0F, 0.8F);
    }

    @Override
    public void tick() {
        super.tick();
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
        this.yBodyRotO = this.yRotO;
        this.yHeadRotO = this.yRotO;
        if (this.level().isClientSide) {
            return;
        }
        LivingEntity rider = this.getControllingPassenger();
        boolean thrust = false;
        if (rider != null) {
            boolean input = rider.zza != 0.0F || rider.xxa != 0.0F;
            if (input && this.getFuel() > 0 && this.isInWater()) {
                this.setFuel(this.getFuel() - 1);
                thrust = true;
            } else if (input && this.getFuel() <= 0 && this.tickCount % 40 == 0 && rider instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("message.netheritesupremo.submarine_empty"), true);
            }
            for (Entity e : this.getPassengers()) {
                if (e instanceof LivingEntity living) {
                    living.setAirSupply(living.getMaxAirSupply());
                }
            }
            if (this.tickCount % 100 == 0 && this.isInWater()) {
                rider.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
            }
            if (this.tickCount % 20 == 0 && rider instanceof ServerPlayer sp && this.getFuel() > 0) {
                sp.displayClientMessage(Component.translatable("message.netheritesupremo.submarine_fuel", this.getFuel() * 100 / MAX_FUEL), true);
            }
        }
        if (thrust != this.isThrusting()) {
            this.entityData.set(THRUST, thrust);
        }
    }

    @Override
    public void travel(Vec3 input) {
        if (!this.isAlive()) {
            super.travel(input);
            return;
        }
        boolean inWater = this.isInWater();
        this.setNoGravity(inWater);
        LivingEntity rider = this.getControllingPassenger();
        if (rider != null && this.isVehicle()) {
            float diff = Mth.wrapDegrees(rider.getYRot() - this.getYRot());
            this.setYRot(this.getYRot() + Mth.clamp(diff, -5.0F, 5.0F));
            this.setXRot(0.0F);
            if (this.isControlledByLocalInstance()) {
                boolean fuel = this.getFuel() > 0;
                double fwd = fuel ? rider.zza : 0.0D;
                double side = fuel ? rider.xxa : 0.0D;
                Vec3 dm = this.getDeltaMovement();
                float yr = this.getYRot() * ((float) Math.PI / 180F);
                Vec3 left = new Vec3(Mth.cos(yr), 0.0D, Mth.sin(yr));
                if (inWater) {
                    Vec3 look = Vec3.directionFromRotation(rider.getXRot(), this.getYRot());
                    Vec3 target = look.scale(fwd * (fwd > 0.0D ? MAX_SPEED : MAX_SPEED * 0.5D)).add(left.scale(side * MAX_SPEED * 0.45D));
                    dm = dm.add(target.subtract(dm).scale(0.12D));
                } else {
                    Vec3 flat = Vec3.directionFromRotation(0.0F, this.getYRot()).scale(fwd * 0.1D);
                    dm = new Vec3(dm.x * 0.8D + flat.x, (dm.y - 0.05D) * 0.98D, dm.z * 0.8D + flat.z);
                }
                this.setDeltaMovement(dm);
                this.move(MoverType.SELF, this.getDeltaMovement());
            } else if (rider instanceof Player) {
                this.setDeltaMovement(Vec3.ZERO);
            }
            return;
        }
        if (inWater) {
            if (this.isControlledByLocalInstance()) {
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            }
        } else {
            super.travel(input);
        }
    }
}
