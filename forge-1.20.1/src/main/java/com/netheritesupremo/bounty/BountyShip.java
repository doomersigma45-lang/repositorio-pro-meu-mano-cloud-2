package com.netheritesupremo.bounty;

import com.netheritesupremo.cavebiome.CaveBiomes;
import com.netheritesupremo.cavebiome.SubmarineMissile;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Nave dos Bounty Hunters (1.98.0): 4000 de vida, lasers (700) e misseis do submarino. Sozinha (NPC) defende a tripulacao,
 * puxa por cordas quem esta em perigo ou carregando mobs, abduz mobs e arvores e leva tudo para o planeta. Derrotada,
 * fica desativada e o jogador pode assumir o controle; pilotada, e o unico jeito de chegar ao planeta (subir acima da atmosfera).
 */
public class BountyShip extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DISABLED = SynchedEntityData.defineId(BountyShip.class, EntityDataSerializers.BOOLEAN);
    private static final DustParticleOptions ROPE = new DustParticleOptions(new Vector3f(0.82F, 0.86F, 0.95F), 1.1F);
    public static final int ARRIVE = 0;
    public static final int PATROL = 1;
    public static final int LEAVE = 2;
    private static final double MAX_SPEED = 0.62D;
    private static final int LEAVE_AFTER = 9600;

    private UUID owner;
    private int state = PATROL;
    private int life;
    private Vec3 anchor;
    private int crewToSpawn;
    private ListTag crew = new ListTag();
    private ListTag cargo = new ListTag();
    private int saplings;
    private int trees;
    private final Map<UUID, Integer> pulls = new LinkedHashMap<>();
    private final Map<UUID, Vec3> origins = new HashMap<>();
    private List<BlockPos> treeBlocks;
    private BlockPos treeTop;
    private int treeTimer;
    private long nextLaser;
    private long nextMissile;
    private long nextAbduct;
    private long nextTree;
    private UUID threat;
    private int emptyTicks;
    private int leaveTimer;
    private double leaveY;
    private final List<UUID> pendingRiders = new ArrayList<>();
    private int riderTimeout;
    private String homeDim = "minecraft:overworld";
    private double homeX;
    private double homeZ;
    private boolean hasHome;

    public BountyShip(EntityType<? extends BountyShip> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4000.0D)
                .add(Attributes.ARMOR, 20.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DISABLED, Boolean.FALSE);
    }

    public boolean isDisabled() {
        return this.entityData.get(DISABLED);
    }

    /** Nave livre (sem dono e ainda nao derrotada): a que age sozinha. */
    public boolean isNpc() {
        return this.owner == null && !this.isDisabled();
    }

    public void setOwner(UUID uuid) {
        this.owner = uuid;
    }

    // ------------------------------------------------------------------ inicio dos eventos
    public void initArrival(Vec3 groundAnchor, Vec3 start, int crewCount) {
        this.anchor = groundAnchor;
        this.state = ARRIVE;
        this.crewToSpawn = crewCount;
        this.setPos(start.x, start.y, start.z);
    }

    public void addCargo(CompoundTag mob, int saplingCount) {
        if (mob != null) {
            this.cargo.add(mob);
        }
        this.saplings += saplingCount;
    }

    public void rememberHome(ServerLevel level) {
        this.homeDim = level.dimension().location().toString();
        this.homeX = this.getX();
        this.homeZ = this.getZ();
        this.hasHome = true;
    }

    public String homeDimension() {
        return this.homeDim;
    }

    public boolean hasHome() {
        return this.hasHome;
    }

    public double homeX() {
        return this.homeX;
    }

    public double homeZ() {
        return this.homeZ;
    }

    public void setPendingRiders(List<ServerPlayer> players) {
        this.pendingRiders.clear();
        for (ServerPlayer p : players) {
            this.pendingRiders.add(p.getUUID());
        }
        this.riderTimeout = 200;
    }

    // ------------------------------------------------------------------ comportamento de veiculo voador
    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(3.5D, 1.5D, 3.5D);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < 3;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof Player player ? player : null;
    }

    @Override
    public double getPassengersRidingOffset() {
        return 1.35D;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction func) {
        int i = this.getPassengers().indexOf(passenger);
        double back = i == 0 ? 0.6D : (i == 1 ? -0.6D : -1.5D);
        Vec3 off = new Vec3(0.0D, 0.0D, back).yRot(-this.getYRot() * ((float) Math.PI / 180F));
        super.positionRider(passenger, (e, x, y, z) -> func.accept(e, x + off.x, y, z + off.z));
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide && passenger instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120, 0, false, false, false));
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FALL) || source.is(DamageTypes.DROWN)
                || source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.FLY_INTO_WALL) || source.is(DamageTypes.FALLING_BLOCK)) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker != null && attacker.getVehicle() == this) {
            return false;
        }
        if (this.isDisabled()) {
            return false;
        }
        if (this.owner != null) {
            return attacker != null && this.owner.equals(attacker.getUUID()) ? false : super.hurt(source, amount);
        }
        if (this.level().isClientSide) {
            return super.hurt(source, amount);
        }
        if (attacker instanceof Player p) {
            BountyRep.add(p, -6);
        }
        if (this.getHealth() - amount <= 0.0F) {
            this.defeat();
            return true;
        }
        return super.hurt(source, amount);
    }

    /** Derrotada: fica desativada no lugar (cai no chao) e pode ser assumida pelo jogador. */
    private void defeat() {
        this.entityData.set(DISABLED, Boolean.TRUE);
        this.setHealth(this.getMaxHealth() * 0.1F);
        this.releasePulls();
        if (this.level() instanceof ServerLevel sl) {
            this.releaseCrew(sl, true);
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.5D, this.getZ(), 40, 1.5D, 0.8D, 1.5D, 0.05D);
            sl.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.6F);
            for (Player p : sl.players()) {
                if (p.distanceToSqr(this) < 80.0D * 80.0D) {
                    p.displayClientMessage(Component.translatable("bounty.ship.defeated"), false);
                }
            }
        }
    }

    @Override
    protected net.minecraft.world.InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (this.isDisabled()) {
            this.owner = player.getUUID();
            this.entityData.set(DISABLED, Boolean.FALSE);
            this.setHealth(this.getMaxHealth() * 0.5F);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 2.0F, 1.2F);
            player.displayClientMessage(Component.translatable("bounty.ship.claimed"), false);
            return InteractionResult.CONSUME;
        }
        if (this.owner == null) {
            player.displayClientMessage(Component.translatable("bounty.ship.locked"), true);
            return InteractionResult.CONSUME;
        }
        boolean mine = this.owner.equals(player.getUUID());
        if ((mine || this.getControllingPassenger() != null) && this.getPassengers().size() < 3) {
            player.startRiding(this);
            if (mine && this.getPassengers().size() == 1) {
                player.displayClientMessage(Component.translatable("bounty.ship.hint"), false);
            }
            return InteractionResult.CONSUME;
        }
        player.displayClientMessage(Component.translatable("bounty.ship.locked"), true);
        return InteractionResult.CONSUME;
    }

    // ------------------------------------------------------------------ movimento
    @Override
    public void travel(Vec3 input) {
        if (!this.isAlive()) {
            super.travel(input);
            return;
        }
        LivingEntity rider = this.getControllingPassenger();
        if (rider != null && this.isVehicle() && !this.isDisabled()) {
            float diff = Mth.wrapDegrees(rider.getYRot() - this.getYRot());
            this.setYRot(this.getYRot() + Mth.clamp(diff, -6.0F, 6.0F));
            this.setXRot(rider.getXRot() * 0.2F);
            if (this.isControlledByLocalInstance()) {
                double fwd = rider.zza;
                double side = rider.xxa;
                float yr = this.getYRot() * ((float) Math.PI / 180F);
                Vec3 left = new Vec3(Mth.cos(yr), 0.0D, Mth.sin(yr));
                Vec3 look = Vec3.directionFromRotation(rider.getXRot(), this.getYRot());
                Vec3 target = look.scale(fwd * (fwd > 0.0D ? 0.9D : 0.45D)).add(left.scale(side * 0.4D));
                Vec3 dm = this.getDeltaMovement();
                dm = dm.add(target.subtract(dm).scale(0.1D));
                this.setDeltaMovement(dm);
                this.move(MoverType.SELF, dm);
            } else if (rider instanceof Player) {
                this.setDeltaMovement(Vec3.ZERO);
            }
            return;
        }
        if (this.isControlledByLocalInstance()) {
            Vec3 dm = this.getDeltaMovement();
            if (this.isDisabled()) {
                dm = new Vec3(dm.x * 0.8D, (dm.y - 0.04D) * 0.98D, dm.z * 0.8D);
                if (this.onGround()) {
                    dm = new Vec3(dm.x, 0.0D, dm.z);
                }
            }
            this.move(MoverType.SELF, dm);
            this.setDeltaMovement(dm.scale(this.isDisabled() ? 1.0D : 0.92D));
        }
    }

    private void steerTo(Vec3 target, double maxSpeed) {
        Vec3 d = target.subtract(this.position());
        double dist = d.length();
        Vec3 want = dist < 0.4D ? Vec3.ZERO : d.scale(Math.min(maxSpeed, dist * 0.07D) / dist);
        Vec3 dm = this.getDeltaMovement();
        Vec3 nd = dm.add(want.subtract(dm).scale(0.12D));
        if (this.horizontalCollision) {
            nd = nd.add(0.0D, 0.35D, 0.0D);
        }
        this.setDeltaMovement(nd);
    }

    private void faceDir(double dx, double dz) {
        if (dx * dx + dz * dz < 1.0E-4D) {
            return;
        }
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        this.setYRot(Mth.rotLerp(0.08F, this.getYRot(), yaw));
    }

    private double groundAhead(ServerLevel level, double x, double z) {
        double best = this.getY() - 14.0D;
        Vec3 v = this.getDeltaMovement();
        double[][] pts = {{x, z}, {this.getX(), this.getZ()}, {this.getX() + v.x * 14.0D, this.getZ() + v.z * 14.0D}};
        boolean any = false;
        double h = -1.0D;
        for (double[] p : pts) {
            int bx = Mth.floor(p[0]);
            int bz = Mth.floor(p[1]);
            if (level.hasChunk(bx >> 4, bz >> 4)) {
                h = Math.max(h, level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz));
                any = true;
            }
        }
        return any ? h : best;
    }

    // ------------------------------------------------------------------ tick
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
        ServerLevel level = (ServerLevel) this.level();
        this.tickRiders(level);
        if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth() && !this.isDisabled() && this.owner != null) {
            this.heal(4.0F);
        }
        if (this.isDisabled()) {
            if (this.tickCount % 6 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 2.6D, this.getZ(), 3, 0.5D, 0.2D, 0.5D, 0.02D);
            }
            return;
        }
        LivingEntity rider = this.getControllingPassenger();
        if (rider instanceof ServerPlayer sp) {
            this.tickPilot(level, sp);
            return;
        }
        if (this.owner != null) {
            return;
        }
        this.tickNpc(level);
    }

    private void tickRiders(ServerLevel level) {
        if (this.pendingRiders.isEmpty()) {
            return;
        }
        Iterator<UUID> it = this.pendingRiders.iterator();
        while (it.hasNext()) {
            ServerPlayer sp = level.getServer().getPlayerList().getPlayer(it.next());
            if (sp != null && sp.level() == level && this.getPassengers().size() < 3) {
                sp.startRiding(this, true);
                it.remove();
            }
        }
        if (--this.riderTimeout <= 0) {
            this.pendingRiders.clear();
        }
    }

    private void tickPilot(ServerLevel level, ServerPlayer pilot) {
        for (Entity e : this.getPassengers()) {
            if (e instanceof LivingEntity living) {
                living.setAirSupply(living.getMaxAirSupply());
            }
        }
        double limit = level.getMaxBuildHeight() - 20;
        if (this.getY() >= limit) {
            BountyPlanet.travel(level, this);
            return;
        }
        if (this.tickCount % 40 == 0 && this.getY() > limit - 40.0D) {
            pilot.displayClientMessage(Component.translatable("bounty.ship.altitude", (int) limit), true);
        }
    }

    // ------------------------------------------------------------------ armas
    private void playZap() {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.NEUTRAL, 2.0F, 2.0F);
    }

    /** Disparado pelo piloto (botao esquerdo): laser de 700. */
    public void fireLaser(Entity shooter) {
        long now = this.level().getGameTime();
        if (now < this.nextLaser || this.level().isClientSide) {
            return;
        }
        this.nextLaser = now + 8L;
        Vec3 look = shooter.getLookAngle();
        this.spawnLaser(shooter, look);
    }

    private void spawnLaser(Entity owner, Vec3 dir) {
        BountyLaser laser = new BountyLaser(BountyContent.LASER.get(), this.level());
        laser.setOwner(owner);
        Vec3 from = this.position().add(0.0D, 1.2D, 0.0D).add(dir.scale(3.6D));
        laser.setPos(from.x, from.y, from.z);
        laser.shoot(dir.x, dir.y, dir.z, 3.2F, 0.0F);
        this.level().addFreshEntity(laser);
        this.playZap();
    }

    /** Disparado pelo piloto (botao direito) ou pela IA: missil do submarino (100 de dano). */
    public void fireMissile(Entity shooter) {
        long now = this.level().getGameTime();
        if (now < this.nextMissile || this.level().isClientSide) {
            return;
        }
        this.nextMissile = now + 25L;
        Vec3 look = shooter == this ? this.getViewVector(1.0F) : shooter.getLookAngle();
        this.spawnMissile(shooter, look);
    }

    private void spawnMissile(Entity owner, Vec3 dir) {
        SubmarineMissile missile = new SubmarineMissile(CaveBiomes.SUBMARINE_MISSILE.get(), this.level());
        missile.setOwner(owner);
        Vec3 from = this.position().add(0.0D, 1.2D, 0.0D).add(dir.scale(3.6D));
        missile.setPos(from.x, from.y, from.z);
        missile.shoot(dir.x, dir.y, dir.z, 2.2F, 0.0F);
        this.level().addFreshEntity(missile);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.NEUTRAL, 1.5F, 0.8F);
    }

    // ------------------------------------------------------------------ nave sozinha (NPC)
    private List<BountyHunter> nearbyHunters(ServerLevel level) {
        return level.getEntitiesOfClass(BountyHunter.class, this.getBoundingBox().inflate(48.0D, 80.0D, 48.0D), LivingEntity::isAlive);
    }

    private void tickNpc(ServerLevel level) {
        this.life++;
        if (this.anchor == null) {
            this.anchor = this.position();
        }
        List<BountyHunter> hunters = this.nearbyHunters(level);
        if (this.state == ARRIVE) {
            double gy = this.groundAhead(level, this.anchor.x, this.anchor.z);
            Vec3 goal = new Vec3(this.anchor.x, gy + 12.0D, this.anchor.z);
            this.steerTo(goal, 1.0D);
            this.faceDir(goal.x - this.getX(), goal.z - this.getZ());
            if (this.position().distanceTo(goal) < 3.0D) {
                this.state = PATROL;
                this.spawnCrew(level);
            }
            return;
        }
        if (this.state == LEAVE) {
            this.tickLeave(level);
            return;
        }
        this.emptyTicks = hunters.isEmpty() && this.crew.isEmpty() ? this.emptyTicks + 1 : 0;
        this.tickPulls(level);
        Vec3 focus = this.anchor;
        if (this.treeTop != null) {
            focus = Vec3.atCenterOf(this.treeTop);
        } else if (!hunters.isEmpty()) {
            double sx = 0.0D;
            double sz = 0.0D;
            for (BountyHunter h : hunters) {
                sx += h.getX();
                sz += h.getZ();
            }
            focus = new Vec3(sx / hunters.size(), 0.0D, sz / hunters.size());
        }
        boolean working = !this.pulls.isEmpty() || this.treeBlocks != null;
        double gy = this.groundAhead(level, focus.x, focus.z);
        Vec3 goal = new Vec3(focus.x, gy + (working ? 9.0D : 12.0D), focus.z);
        this.steerTo(goal, MAX_SPEED);
        Entity thr = this.threat == null ? null : level.getEntity(this.threat);
        if (thr instanceof LivingEntity target && target.isAlive()) {
            this.faceDir(target.getX() - this.getX(), target.getZ() - this.getZ());
            this.combat(level, target);
        } else {
            Vec3 v = this.getDeltaMovement();
            this.faceDir(v.x, v.z);
        }
        if (this.treeBlocks != null) {
            this.tickTree(level);
        }
        if (this.tickCount % 10 == 0) {
            this.think(level, hunters);
        }
    }

    private void combat(ServerLevel level, LivingEntity target) {
        long now = level.getGameTime();
        Vec3 to = target.getBoundingBox().getCenter();
        Vec3 from = this.position().add(0.0D, 1.2D, 0.0D);
        double dist = from.distanceTo(to);
        if (dist > 70.0D) {
            return;
        }
        Vec3 dir = to.subtract(from).normalize();
        if (now >= this.nextLaser && dist < 48.0D) {
            this.nextLaser = now + 25L;
            this.spawnLaser(this, dir);
        }
        if (now >= this.nextMissile && dist > 10.0D) {
            this.nextMissile = now + 100L;
            this.spawnMissile(this, dir);
        }
    }

    private void think(ServerLevel level, List<BountyHunter> hunters) {
        long now = level.getGameTime();
        this.threat = this.findThreat(level, hunters);
        this.releaseCrewIfSafe(level, now);
        for (BountyHunter h : hunters) {
            if (this.pulls.size() >= 4) {
                break;
            }
            if (this.pulls.containsKey(h.getUUID()) || h.beingPulled || this.getY() < h.getY()) {
                continue;
            }
            double dx = h.getX() - this.getX();
            double dz = h.getZ() - this.getZ();
            double hd = Math.sqrt(dx * dx + dz * dz);
            if (hd > 34.0D || this.getY() - h.getY() > 45.0D) {
                continue;
            }
            if (h.getHealth() < h.getMaxHealth() * 0.4F) {
                this.startPull(h, 0);
            } else if (h.hasCargo() && h.getTarget() == null && hd <= 22.0D) {
                this.startPull(h, 1);
            }
        }
        if (this.threat == null && this.pulls.size() < 3 && now >= this.nextAbduct && this.cargo.size() < 10) {
            AABB box = new AABB(this.getX() - 28.0D, this.getY() - 40.0D, this.getZ() - 28.0D, this.getX() + 28.0D, this.getY() + 2.0D, this.getZ() + 28.0D);
            List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, box, e -> BountyHunter.capturable(e) && !this.pulls.containsKey(e.getUUID()));
            LivingEntity best = null;
            double bd = Double.MAX_VALUE;
            for (LivingEntity e : list) {
                double d = this.distanceToSqr(e);
                if (d < bd) {
                    bd = d;
                    best = e;
                }
            }
            if (best != null) {
                this.nextAbduct = now + 400L;
                this.startPull(best, 3);
            }
        }
        if (this.treeBlocks == null && this.pulls.isEmpty() && this.threat == null && now >= this.nextTree) {
            this.nextTree = now + 1200L;
            this.tryStartTree(level);
        }
        boolean timeUp = this.life > LEAVE_AFTER;
        boolean full = this.cargo.size() >= 8 && this.threat == null;
        boolean alone = this.emptyTicks > 600;
        if ((timeUp || full || alone) && this.pulls.isEmpty() && this.treeBlocks == null) {
            this.beginLeave(level, hunters);
        }
    }

    private LivingEntity findThreat(ServerLevel level, List<BountyHunter> hunters) {
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        List<LivingEntity> cands = new ArrayList<>();
        for (BountyHunter h : hunters) {
            LivingEntity t = h.getTarget();
            if (t != null) {
                cands.add(t);
            }
        }
        for (Player p : level.players()) {
            if (BountyRep.isFriend(p) && p.distanceToSqr(this) < 48.0D * 48.0D) {
                LivingEntity a = p.getLastHurtByMob();
                if (a != null && p.tickCount - p.getLastHurtByMobTimestamp() < 200) {
                    cands.add(a);
                }
            }
        }
        LivingEntity hb = this.getLastHurtByMob();
        if (hb != null && this.tickCount - this.getLastHurtByMobTimestamp() < 300) {
            cands.add(hb);
        }
        for (LivingEntity c : cands) {
            if (!c.isAlive() || c instanceof BountyHunter || c instanceof BountyShip || (BountyRep.isFriend(c) && c != hb)) {
                continue;
            }
            double d = this.distanceToSqr(c);
            if (d < 70.0D * 70.0D && d < bd) {
                bd = d;
                best = c;
            }
        }
        return best == null ? null : best;
    }

    // ------------------------------------------------------------------ cordas
    private void rope(ServerLevel level, Vec3 a, Vec3 b) {
        double len = a.distanceTo(b);
        int n = Math.max(1, (int) (len / 0.7D));
        Vec3 step = b.subtract(a).scale(1.0D / n);
        for (int i = 0; i <= n; i++) {
            level.sendParticles(ROPE, a.x + step.x * i, a.y + step.y * i, a.z + step.z * i, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private void startPull(Entity e, int kind) {
        this.pulls.put(e.getUUID(), kind);
        this.origins.put(e.getUUID(), e.position());
        if (e instanceof BountyHunter h) {
            h.beingPulled = true;
            h.setTarget(null);
            h.getNavigation().stop();
        } else if (e instanceof Mob m) {
            m.setNoAi(true);
            m.getNavigation().stop();
        }
        this.level().playSound(null, e.getX(), e.getY(), e.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 1.5F, 1.6F);
    }

    private void restore(Entity t) {
        t.setNoGravity(false);
        if (t instanceof BountyHunter h) {
            h.beingPulled = false;
        } else if (t instanceof Mob m) {
            m.setNoAi(false);
        }
    }

    private void releasePulls() {
        if (this.level() instanceof ServerLevel level) {
            for (UUID id : this.pulls.keySet()) {
                Entity t = level.getEntity(id);
                if (t != null) {
                    this.restore(t);
                }
            }
        }
        this.pulls.clear();
        this.origins.clear();
    }

    private void tickPulls(ServerLevel level) {
        Iterator<Map.Entry<UUID, Integer>> it = this.pulls.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Integer> en = it.next();
            Entity t = level.getEntity(en.getKey());
            if (t == null || !t.isAlive()) {
                this.origins.remove(en.getKey());
                it.remove();
                continue;
            }
            int kind = en.getValue();
            t.setNoGravity(true);
            t.fallDistance = 0.0F;
            t.setDeltaMovement(Vec3.ZERO);
            Vec3 belly = this.position().add(0.0D, 0.3D, 0.0D);
            t.setPos(t.getX() + (belly.x - t.getX()) * 0.08D, t.getY() + 0.4D, t.getZ() + (belly.z - t.getZ()) * 0.08D);
            if (this.tickCount % 2 == 0) {
                this.rope(level, belly, t.position().add(0.0D, t.getBbHeight() * 0.6D, 0.0D));
            }
            if (t.getY() >= this.getY() - 0.4D) {
                this.absorb(level, t, kind);
                this.origins.remove(en.getKey());
                it.remove();
            }
        }
    }

    private void absorb(ServerLevel level, Entity t, int kind) {
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, t.getX(), t.getY(), t.getZ(), 12, 0.4D, 0.4D, 0.4D, 0.1D);
        if (kind == 3) {
            CompoundTag d = new CompoundTag();
            if (t.save(d)) {
                this.cargo.add(d);
            }
            t.discard();
            return;
        }
        BountyHunter h = (BountyHunter) t;
        if (kind == 1) {
            h.takeCargoInto(this);
            Vec3 o = this.origins.get(h.getUUID());
            this.restore(h);
            if (o != null) {
                h.moveTo(o.x, o.y, o.z, h.getYRot(), 0.0F);
            }
            return;
        }
        CompoundTag d = new CompoundTag();
        this.restore(h);
        if (h.save(d)) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("k", kind);
            entry.putLong("t", level.getGameTime() + 240L);
            entry.put("d", d);
            this.crew.add(entry);
            h.discard();
        }
    }

    // ------------------------------------------------------------------ tripulacao
    private void spawnCrew(ServerLevel level) {
        for (int i = 0; i < this.crewToSpawn; i++) {
            BountyHunter h = BountyContent.HUNTER.get().create(level);
            if (h == null) {
                continue;
            }
            this.placeBelow(level, h);
            level.addFreshEntity(h);
        }
        this.crewToSpawn = 0;
    }

    private void placeBelow(ServerLevel level, Entity e) {
        double x = this.getX() + (this.random.nextDouble() - 0.5D) * 10.0D;
        double z = this.getZ() + (this.random.nextDouble() - 0.5D) * 10.0D;
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        double y = level.hasChunk(bx >> 4, bz >> 4) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) : this.getY() - 12.0D;
        e.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
        this.rope(level, this.position().add(0.0D, 0.3D, 0.0D), new Vec3(x, y + 1.0D, z));
    }

    private void releaseCrewIfSafe(ServerLevel level, long now) {
        if (this.threat == null) {
            this.releaseCrewTimed(level, now);
        }
    }

    private void releaseCrewTimed(ServerLevel level, long now) {
        for (int i = this.crew.size() - 1; i >= 0; i--) {
            CompoundTag c = this.crew.getCompound(i);
            if (c.getInt("k") == 0 && now >= c.getLong("t")) {
                this.spawnFromNbt(level, c.getCompound("d"), true);
                this.crew.remove(i);
            }
        }
    }

    private void releaseCrew(ServerLevel level, boolean all) {
        for (int i = this.crew.size() - 1; i >= 0; i--) {
            CompoundTag c = this.crew.getCompound(i);
            if (all || c.getInt("k") == 0) {
                this.spawnFromNbt(level, c.getCompound("d"), true);
                this.crew.remove(i);
            }
        }
    }

    private void spawnFromNbt(ServerLevel level, CompoundTag d, boolean heal) {
        d.remove("NoAI");
        d.remove("NoGravity");
        Entity e = EntityType.create(d, level).orElse(null);
        if (e == null) {
            return;
        }
        e.setUUID(UUID.randomUUID());
        this.placeBelow(level, e);
        if (heal && e instanceof LivingEntity living) {
            living.setHealth(Math.max(living.getHealth(), living.getMaxHealth() * 0.7F));
        }
        level.addFreshEntity(e);
    }

    // ------------------------------------------------------------------ arvores
    private void tryStartTree(ServerLevel level) {
        for (int i = 0; i < 24; i++) {
            int x = Mth.floor(this.getX() + (this.random.nextDouble() - 0.5D) * 44.0D);
            int z = Mth.floor(this.getZ() + (this.random.nextDouble() - 0.5D) * 44.0D);
            if (!level.hasChunk(x >> 4, z >> 4)) {
                continue;
            }
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            BlockPos p = new BlockPos(x, y, z);
            if (!level.getBlockState(p).is(BlockTags.LOGS)) {
                continue;
            }
            List<BlockPos> tree = collectTree(level, p);
            if (tree != null) {
                this.treeBlocks = tree;
                this.treeTop = p;
                this.treeTimer = 0;
                this.level().playSound(null, x, y, z, SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 2.0F, 1.3F);
                return;
            }
        }
    }

    private void tickTree(ServerLevel level) {
        this.treeTimer++;
        if (this.treeTimer % 2 == 0) {
            this.rope(level, this.position().add(0.0D, 0.3D, 0.0D), Vec3.atCenterOf(this.treeTop));
        }
        if (this.treeTimer < 80) {
            return;
        }
        for (BlockPos p : this.treeBlocks) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.treeTop.getX() + 0.5D, this.treeTop.getY() + 2.0D, this.treeTop.getZ() + 0.5D, 40, 1.5D, 2.0D, 1.5D, 0.2D);
        this.level().playSound(null, this.treeTop, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 2.0F, 0.7F);
        this.trees++;
        this.treeBlocks = null;
        this.treeTop = null;
    }

    /** Uma arvore natural: troncos ligados (ate 80), base em terra e folhas nao colocadas por jogadores. */
    private static List<BlockPos> collectTree(ServerLevel level, BlockPos start) {
        Set<BlockPos> logs = new HashSet<>();
        Deque<BlockPos> q = new ArrayDeque<>();
        logs.add(start);
        q.add(start);
        while (!q.isEmpty() && logs.size() <= 80) {
            BlockPos c = q.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        BlockPos n = c.offset(dx, dy, dz);
                        if (!logs.contains(n) && level.getBlockState(n).is(BlockTags.LOGS)) {
                            logs.add(n);
                            q.add(n);
                        }
                    }
                }
            }
        }
        if (logs.size() > 80) {
            return null;
        }
        int minY = Integer.MAX_VALUE;
        for (BlockPos p : logs) {
            minY = Math.min(minY, p.getY());
        }
        boolean rooted = false;
        for (BlockPos p : logs) {
            if (p.getY() == minY && level.getBlockState(p.below()).is(BlockTags.DIRT)) {
                rooted = true;
            }
        }
        if (!rooted) {
            return null;
        }
        Set<BlockPos> leaves = new HashSet<>();
        Map<BlockPos, Integer> dist = new HashMap<>();
        Deque<BlockPos> lq = new ArrayDeque<>();
        for (BlockPos p : logs) {
            dist.put(p, 0);
            lq.add(p);
        }
        while (!lq.isEmpty()) {
            BlockPos c = lq.poll();
            int d = dist.get(c);
            if (d >= 6) {
                continue;
            }
            for (Direction dir : Direction.values()) {
                BlockPos n = c.relative(dir);
                if (leaves.contains(n) || logs.contains(n)) {
                    continue;
                }
                BlockState st = level.getBlockState(n);
                if (st.getBlock() instanceof LeavesBlock && !st.getValue(LeavesBlock.PERSISTENT)) {
                    leaves.add(n);
                    dist.put(n, d + 1);
                    lq.add(n);
                    if (leaves.size() > 700) {
                        return null;
                    }
                }
            }
        }
        if (leaves.size() < 3) {
            return null;
        }
        List<BlockPos> all = new ArrayList<>(logs);
        all.addAll(leaves);
        return all;
    }

    // ------------------------------------------------------------------ partida para o planeta
    private void beginLeave(ServerLevel level, List<BountyHunter> hunters) {
        this.state = LEAVE;
        this.leaveTimer = 0;
        this.leaveY = Math.min(this.getY() + 70.0D, level.getMaxBuildHeight() - 10.0D);
        for (BountyHunter h : hunters) {
            if (h.distanceToSqr(this) < 60.0D * 60.0D && !this.pulls.containsKey(h.getUUID())) {
                if (h.hasCargo()) {
                    h.takeCargoInto(this);
                }
                this.startPull(h, 2);
            }
        }
    }

    private void tickLeave(ServerLevel level) {
        this.leaveTimer++;
        this.tickPulls(level);
        if (!this.pulls.isEmpty() && this.leaveTimer < 400) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8D));
            return;
        }
        if (!this.pulls.isEmpty()) {
            this.releasePulls();
        }
        this.steerTo(new Vec3(this.getX(), this.leaveY, this.getZ()), 0.8D);
        if (this.getY() >= this.leaveY - 2.0D || this.leaveTimer > 900) {
            this.finishTrip(level);
        }
    }

    private void finishTrip(ServerLevel level) {
        ListTag hunters = new ListTag();
        for (Tag t : this.crew) {
            if (t instanceof CompoundTag c) {
                hunters.add(c.getCompound("d"));
            }
        }
        BountyPlanet.deliver(level.getServer(), this.cargo, hunters, this.saplings, this.trees);
        level.sendParticles(ParticleTypes.FLASH, this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        this.crew = new ListTag();
        this.cargo = new ListTag();
        this.discard();
    }

    // ------------------------------------------------------------------ persistencia
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.owner != null) {
            tag.putUUID("Owner", this.owner);
        }
        tag.putBoolean("Disabled", this.isDisabled());
        tag.putInt("State", this.state);
        tag.putInt("Life", this.life);
        tag.putInt("CrewToSpawn", this.crewToSpawn);
        if (this.anchor != null) {
            tag.putDouble("AnchorX", this.anchor.x);
            tag.putDouble("AnchorY", this.anchor.y);
            tag.putDouble("AnchorZ", this.anchor.z);
        }
        tag.put("Crew", this.crew);
        tag.put("Cargo", this.cargo);
        tag.putInt("Saplings", this.saplings);
        tag.putInt("Trees", this.trees);
        tag.putBoolean("HasHome", this.hasHome);
        tag.putString("HomeDim", this.homeDim);
        tag.putDouble("HomeX", this.homeX);
        tag.putDouble("HomeZ", this.homeZ);
        ListTag riders = new ListTag();
        for (UUID u : this.pendingRiders) {
            riders.add(NbtUtils.createUUID(u));
        }
        tag.put("Riders", riders);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        this.entityData.set(DISABLED, tag.getBoolean("Disabled"));
        this.state = tag.contains("State") ? tag.getInt("State") : PATROL;
        this.life = tag.getInt("Life");
        this.crewToSpawn = tag.getInt("CrewToSpawn");
        this.anchor = tag.contains("AnchorX") ? new Vec3(tag.getDouble("AnchorX"), tag.getDouble("AnchorY"), tag.getDouble("AnchorZ")) : null;
        this.crew = tag.getList("Crew", 10);
        this.cargo = tag.getList("Cargo", 10);
        this.saplings = tag.getInt("Saplings");
        this.trees = tag.getInt("Trees");
        this.hasHome = tag.getBoolean("HasHome");
        if (tag.contains("HomeDim")) {
            this.homeDim = tag.getString("HomeDim");
        }
        this.homeX = tag.getDouble("HomeX");
        this.homeZ = tag.getDouble("HomeZ");
        this.pendingRiders.clear();
        for (Tag t : tag.getList("Riders", 11)) {
            this.pendingRiders.add(NbtUtils.loadUUID(t));
        }
        if (!this.pendingRiders.isEmpty()) {
            this.riderTimeout = 200;
        }
    }

    @Override
    public void die(DamageSource source) {
        if (this.level() instanceof ServerLevel sl && !this.level().isClientSide) {
            this.releasePulls();
            this.releaseCrew(sl, true);
            for (Tag t : this.cargo) {
                if (t instanceof CompoundTag c) {
                    this.spawnFromNbt(sl, c, false);
                }
            }
            this.cargo = new ListTag();
        }
        super.die(source);
    }
}
