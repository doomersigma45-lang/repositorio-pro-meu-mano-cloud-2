package com.netheritesupremo.bounty;

import com.netheritesupremo.ufo.Ufo;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.TamableAnimal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Bounty Hunter (1.98.0): alienigena cinza-azulado, 400 de vida, 40 de dano corpo a corpo, pistola laser de 700 por tiro
 * (alterna tiro e feixe). Neutro, vive em bando, abre portas, captura mobs em caixas tecnologicas e leva para a nave.
 */
public class BountyHunter extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> CARRYING = SynchedEntityData.defineId(BountyHunter.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions BOX = new DustParticleOptions(new Vector3f(0.3F, 0.8F, 1.0F), 1.0F);

    private CompoundTag carried;
    private int saplings;
    private int captureCooldown;
    private int mode;
    private int shots;
    public boolean beingPulled;

    public BountyHunter(EntityType<? extends BountyHunter> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        if (this.getNavigation() instanceof GroundPathNavigation nav) {
            nav.setCanOpenDoors(true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 400.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 40.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CARRYING, Boolean.FALSE);
    }

    public boolean isCarrying() {
        return this.entityData.get(CARRYING);
    }

    public boolean hasCargo() {
        return this.isCarrying() || this.saplings > 0;
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.beingPulled;
    }

    // ------------------------------------------------------------------ IA
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new LaserGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, false));
        this.goalSelector.addGoal(3, new DeliverGoal(this));
        this.goalSelector.addGoal(4, new CaptureGoal(this));
        this.goalSelector.addGoal(5, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(6, new PackGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(BountyHunter.class));
        this.targetSelector.addGoal(2, new DefendFriendGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            return;
        }
        if (this.captureCooldown > 0) {
            this.captureCooldown--;
        }
        if (!this.beingPulled && this.isNoGravity()) {
            this.setNoGravity(false);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean r = super.hurt(source, amount);
        if (r && !this.level().isClientSide && source.getEntity() instanceof Player p) {
            BountyRep.add(p, -4);
        }
        return r;
    }

    // ------------------------------------------------------------------ armas
    private Vec3 muzzle() {
        return this.position().add(0.0D, 1.55D, 0.0D).add(this.getViewVector(1.0F).scale(1.2D));
    }

    private void fireShot(LivingEntity target) {
        Vec3 from = this.muzzle();
        Vec3 dir = target.getBoundingBox().getCenter().subtract(from).normalize();
        BountyLaser laser = new BountyLaser(BountyContent.LASER.get(), this.level());
        laser.setOwner(this);
        laser.setPos(from.x, from.y, from.z);
        laser.shoot(dir.x, dir.y, dir.z, 3.0F, 0.4F);
        this.level().addFreshEntity(laser);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0F, 1.8F);
    }

    private void fireBeam(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel sl)) {
            return;
        }
        Vec3 from = this.muzzle();
        Vec3 dir = target.getBoundingBox().getCenter().subtract(from).normalize();
        BountyLaser.beam(sl, this, from, dir, 28.0D, BountyLaser.BEAM_DAMAGE);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, 0.8F, 1.6F);
    }

    /** Laser: so atira a mais de 3 blocos (de perto o Bounty Hunter usa o corpo a corpo de 40). */
    private static final class LaserGoal extends Goal {
        private final BountyHunter h;
        private int cooldown;
        private int beamLeft;

        LaserGoal(BountyHunter h) {
            this.h = h;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = this.h.getTarget();
            if (t == null || !t.isAlive() || this.h.beingPulled) {
                return false;
            }
            double d = this.h.distanceToSqr(t);
            return d > 9.0D && d < 34.0D * 34.0D && this.h.getSensing().hasLineOfSight(t);
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse() || (this.beamLeft > 0 && this.h.getTarget() != null);
        }

        @Override
        public void start() {
            this.cooldown = 12;
        }

        @Override
        public void stop() {
            this.h.setAggressive(false);
            this.beamLeft = 0;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = this.h.getTarget();
            if (t == null) {
                return;
            }
            this.h.getLookControl().setLookAt(t, 30.0F, 30.0F);
            this.h.setAggressive(true);
            if (this.beamLeft > 0) {
                this.beamLeft--;
                if (this.beamLeft % 10 == 0) {
                    this.h.fireBeam(t);
                }
                if (this.beamLeft == 0) {
                    this.h.mode = 0;
                    this.cooldown = 40;
                }
                return;
            }
            if (--this.cooldown > 0) {
                return;
            }
            if (this.h.mode == 0) {
                this.h.fireShot(t);
                this.cooldown = 30;
                if (++this.h.shots >= 2) {
                    this.h.shots = 0;
                    this.h.mode = 1;
                }
            } else {
                this.beamLeft = 60;
            }
        }
    }

    // ------------------------------------------------------------------ captura
    public static boolean capturable(LivingEntity e) {
        if (e instanceof Player || e instanceof BountyHunter || e instanceof BountyShip || e instanceof Ufo) {
            return false;
        }
        if (!e.isAlive() || e.isPassenger() || e.isVehicle() || e.hasCustomName() || e.getMaxHealth() > 100.0F) {
            return false;
        }
        if (e instanceof EnderDragon || e instanceof WitherBoss) {
            return false;
        }
        if (e instanceof TamableAnimal t && t.isTame()) {
            return false;
        }
        if (e instanceof Mob m && (m.isLeashed() || m.isNoAi())) {
            return false;
        }
        return e instanceof Animal || e instanceof AbstractVillager || e instanceof Monster;
    }

    private void capture(LivingEntity prey) {
        CompoundTag tag = new CompoundTag();
        if (!prey.save(tag)) {
            return;
        }
        if (prey.getLastHurtByMob() instanceof Player p && prey.tickCount - prey.getLastHurtByMobTimestamp() < 400) {
            BountyRep.add(p, 2);
            p.displayClientMessage(Component.translatable("bounty.helped"), true);
        }
        this.carried = tag;
        this.entityData.set(CARRYING, Boolean.TRUE);
        this.setPersistenceRequired();
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, prey.getX(), prey.getY() + prey.getBbHeight() * 0.5D, prey.getZ(), 25, 0.4D, 0.5D, 0.4D, 0.2D);
        }
        this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.0F, 1.7F);
        prey.discard();
    }

    /** A nave puxa o cacador e fica com a carga (mob na caixa e mudas). */
    public void takeCargoInto(BountyShip ship) {
        ship.addCargo(this.carried, this.saplings);
        this.carried = null;
        this.saplings = 0;
        this.entityData.set(CARRYING, Boolean.FALSE);
    }

    private void releaseCarried() {
        if (this.carried != null && this.level() instanceof ServerLevel sl) {
            Entity e = EntityType.create(this.carried, sl).orElse(null);
            if (e != null) {
                e.setUUID(java.util.UUID.randomUUID());
                e.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                sl.addFreshEntity(e);
            }
        }
        this.carried = null;
        this.entityData.set(CARRYING, Boolean.FALSE);
    }

    private static final class CaptureGoal extends Goal {
        private final BountyHunter h;
        private LivingEntity prey;
        private int work;

        CaptureGoal(BountyHunter h) {
            this.h = h;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.h.isCarrying() || this.h.beingPulled || this.h.getTarget() != null || this.h.captureCooldown > 0
                    || this.h.level().dimension() == BountyPlanet.KEY) {
                return false;
            }
            AABB box = this.h.getBoundingBox().inflate(14.0D, 4.0D, 14.0D);
            List<LivingEntity> list = this.h.level().getEntitiesOfClass(LivingEntity.class, box, BountyHunter::capturable);
            LivingEntity best = null;
            double bd = Double.MAX_VALUE;
            for (LivingEntity e : list) {
                double d = this.h.distanceToSqr(e);
                if (d < bd) {
                    bd = d;
                    best = e;
                }
            }
            if (best == null) {
                this.h.captureCooldown = 60;
                return false;
            }
            this.prey = best;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.prey != null && this.prey.isAlive() && !this.h.isCarrying() && !this.h.beingPulled
                    && this.h.getTarget() == null && this.h.distanceToSqr(this.prey) < 26.0D * 26.0D;
        }

        @Override
        public void start() {
            this.work = 0;
        }

        @Override
        public void stop() {
            this.prey = null;
            this.h.captureCooldown = 100;
        }

        @Override
        public void tick() {
            if (this.prey == null) {
                return;
            }
            this.h.getLookControl().setLookAt(this.prey, 30.0F, 30.0F);
            if (this.h.distanceToSqr(this.prey) > 2.8D * 2.8D) {
                this.h.getNavigation().moveTo(this.prey, 1.15D);
                this.work = 0;
                return;
            }
            this.h.getNavigation().stop();
            this.work++;
            if (this.h.level() instanceof ServerLevel sl && this.work % 3 == 0) {
                double r = 1.2D - this.work * 0.03D;
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0D + this.work * 0.3D;
                    sl.sendParticles(BOX, this.prey.getX() + Math.cos(a) * r, this.prey.getY() + this.work * 0.04D, this.prey.getZ() + Math.sin(a) * r, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
            }
            if (this.work >= 30) {
                LivingEntity p = this.prey;
                this.prey = null;
                this.h.capture(p);
            }
        }
    }

    /** Quem carrega mob ou muda anda ate a nave mais proxima (que o puxa por cordas). */
    private static final class DeliverGoal extends Goal {
        private final BountyHunter h;
        private BountyShip ship;

        DeliverGoal(BountyHunter h) {
            this.h = h;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!this.h.hasCargo() || this.h.beingPulled || this.h.getTarget() != null) {
                return false;
            }
            List<BountyShip> ships = this.h.level().getEntitiesOfClass(BountyShip.class, this.h.getBoundingBox().inflate(70.0D, 90.0D, 70.0D), BountyShip::isNpc);
            BountyShip best = null;
            double bd = Double.MAX_VALUE;
            for (BountyShip s : ships) {
                double d = this.h.distanceToSqr(s);
                if (d < bd) {
                    bd = d;
                    best = s;
                }
            }
            this.ship = best;
            return best != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.ship != null && this.ship.isAlive() && this.h.hasCargo() && !this.h.beingPulled && this.h.getTarget() == null;
        }

        @Override
        public void tick() {
            double dx = this.ship.getX() - this.h.getX();
            double dz = this.ship.getZ() - this.h.getZ();
            if (dx * dx + dz * dz > 10.0D * 10.0D) {
                BlockPos g = this.h.level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.ship.blockPosition());
                this.h.getNavigation().moveTo(g.getX() + 0.5D, g.getY(), g.getZ() + 0.5D, 1.2D);
            } else {
                this.h.getNavigation().stop();
            }
        }
    }

    /** Bando: quem esta longe dos outros volta para perto. */
    private static final class PackGoal extends Goal {
        private final BountyHunter h;
        private BountyHunter mate;

        PackGoal(BountyHunter h) {
            this.h = h;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.h.getTarget() != null || this.h.beingPulled || this.h.getRandom().nextInt(20) != 0) {
                return false;
            }
            List<BountyHunter> list = this.h.level().getEntitiesOfClass(BountyHunter.class, this.h.getBoundingBox().inflate(40.0D, 10.0D, 40.0D), o -> o != this.h && o.isAlive());
            BountyHunter best = null;
            double bd = Double.MAX_VALUE;
            for (BountyHunter o : list) {
                double d = this.h.distanceToSqr(o);
                if (d < bd) {
                    bd = d;
                    best = o;
                }
            }
            if (best == null || bd < 9.0D * 9.0D) {
                return false;
            }
            this.mate = best;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.mate != null && this.mate.isAlive() && this.h.getTarget() == null && this.h.distanceToSqr(this.mate) > 5.0D * 5.0D && !this.h.getNavigation().isDone();
        }

        @Override
        public void start() {
            this.h.getNavigation().moveTo(this.mate, 1.0D);
        }
    }

    /** Defende jogadores amigos: ataca quem feriu o amigo (ou o que o amigo esta atacando). */
    private static final class DefendFriendGoal extends TargetGoal {
        DefendFriendGoal(BountyHunter h) {
            super(h, false);
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            for (Player p : this.mob.level().players()) {
                if (!BountyRep.isFriend(p) || p.distanceToSqr(this.mob) > 24.0D * 24.0D || !p.isAlive()) {
                    continue;
                }
                LivingEntity a = p.getLastHurtByMob();
                if (a != null && a.isAlive() && p.tickCount - p.getLastHurtByMobTimestamp() < 200 && this.valid(a)) {
                    this.targetMob = a;
                    return true;
                }
                LivingEntity b = p.getLastHurtMob();
                if (b instanceof Monster && b.isAlive() && p.tickCount - p.getLastHurtMobTimestamp() < 100 && this.valid(b)) {
                    this.targetMob = b;
                    return true;
                }
            }
            return false;
        }

        private boolean valid(LivingEntity e) {
            return !(e instanceof BountyHunter) && !(e instanceof BountyShip) && !BountyRep.isFriend(e);
        }

        @Override
        public void start() {
            this.mob.setTarget(this.targetMob);
            super.start();
        }
    }

    // ------------------------------------------------------------------ jogador
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ItemTags.SAPLINGS)) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            this.saplings++;
            this.setPersistenceRequired();
            BountyRep.add(player, 1);
            this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.2F);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.5D, this.getZ(), 8, 0.3D, 0.4D, 0.3D, 0.0D);
            }
            player.displayClientMessage(Component.translatable("bounty.sapling"), true);
            return InteractionResult.CONSUME;
        }
        player.displayClientMessage(Component.translatable(BountyRep.isFriend(player) ? "bounty.status.friend" : "bounty.status.neutral", BountyRep.get(player)), true);
        return InteractionResult.CONSUME;
    }

    // ------------------------------------------------------------------ persistencia, sons, drops
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.carried != null) {
            tag.put("Carried", this.carried);
        }
        tag.putInt("Saplings", this.saplings);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.carried = tag.contains("Carried") ? tag.getCompound("Carried") : null;
        this.saplings = tag.getInt("Saplings");
        this.entityData.set(CARRYING, this.carried != null);
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide) {
            this.releaseCarried();
            for (int i = 0; i < this.saplings; i++) {
                this.spawnAtLocation(Items.OAK_SAPLING);
            }
        }
        super.die(source);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        this.spawnAtLocation(new ItemStack(Items.IRON_INGOT, 1 + this.random.nextInt(3)));
        if (this.random.nextInt(3) == 0) {
            this.spawnAtLocation(new ItemStack(Items.DIAMOND, 1 + this.random.nextInt(2)));
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.IRON_GOLEM_STEP, 0.8F, 0.9F);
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
    public boolean removeWhenFarAway(double distance) {
        return !this.hasCargo() && super.removeWhenFarAway(distance);
    }
}
