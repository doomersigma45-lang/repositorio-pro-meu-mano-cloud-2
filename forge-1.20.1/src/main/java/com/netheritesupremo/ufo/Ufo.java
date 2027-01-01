package com.netheritesupremo.ufo;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * OVNI (1.97.0). Quatro formatos (disco, oval, organico, esfera vermelha). Tres comportamentos:
 * passar pelo ceu abduzindo mobs, abduzir o jogador (gaiola + modificacoes permanentes) e pousar soltando alienigenas.
 * Nao e salvo no mundo (some ao fechar o servidor); o jogador abduzido volta para casa ao logar.
 */
public class Ufo extends Mob {
    public static final int DISC = 0;
    public static final int OVAL = 1;
    public static final int ORGANIC = 2;
    public static final int SPHERE = 3;
    public static final String SHIP_TAG = "NsShip";

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(Ufo.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CAGE = SynchedEntityData.defineId(Ufo.class, EntityDataSerializers.BOOLEAN);

    private enum Mode { FLYBY, ABDUCT, LAND, LEAVE }

    private Mode mode = Mode.FLYBY;
    private Vec3 dir = new Vec3(1.0D, 0.0D, 0.0D);
    private Vec3 startPos = Vec3.ZERO;
    private double speed = 0.7D;
    private int stage;
    private int timer;
    private int life;
    private int leaveTimer;
    private int abductionsLeft;
    private double landY;
    private UUID mobTarget;
    private UUID playerTarget;

    public Ufo(EntityType<? extends Ufo> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0D).add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VARIANT, DISC);
        this.entityData.define(CAGE, Boolean.FALSE);
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int v) {
        this.entityData.set(VARIANT, Mth.clamp(v, 0, 3));
    }

    public boolean isCaging() {
        return this.entityData.get(CAGE);
    }

    // ------------------------------------------------------------------ comportamento de "objeto voador"
    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(3.0D, 1.0D, 3.0D).expandTowards(0.0D, -4.5D, 0.0D);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    protected void doPush(Entity entity) {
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
    public boolean hurt(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
            }
        };
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (this.level() instanceof ServerLevel sl) {
            this.releaseMob(sl);
        }
        super.remove(reason);
    }

    private void face(Vec3 d) {
        float yaw = (float) (Mth.atan2(d.z, d.x) * (180.0D / Math.PI)) - 90.0F;
        this.setYRot(yaw);
        this.yRotO = yaw;
        this.yBodyRot = yaw;
        this.yBodyRotO = yaw;
        this.yHeadRot = yaw;
        this.yHeadRotO = yaw;
    }

    // ------------------------------------------------------------------ inicializacao dos eventos
    public void initFlyby(Vec3 start, Vec3 direction, int variant) {
        this.mode = Mode.FLYBY;
        this.setVariant(variant);
        this.setPos(start.x, start.y, start.z);
        this.startPos = start;
        this.dir = new Vec3(direction.x, 0.0D, direction.z).normalize();
        this.speed = 0.7D;
        this.abductionsLeft = 1 + this.random.nextInt(3);
        this.face(this.dir);
    }

    public void initAbduct(ServerPlayer player, Vec3 start, int variant) {
        this.mode = Mode.ABDUCT;
        this.setVariant(variant);
        this.setPos(start.x, start.y, start.z);
        this.startPos = start;
        this.playerTarget = player.getUUID();
        this.stage = 0;
        this.face(new Vec3(player.getX() - start.x, 0.0D, player.getZ() - start.z));
    }

    public void initLanding(Vec3 start, double groundY, int variant) {
        this.mode = Mode.LAND;
        this.setVariant(variant);
        this.setPos(start.x, start.y, start.z);
        this.startPos = start;
        this.landY = groundY;
        this.stage = 0;
        this.setYRot(this.random.nextFloat() * 360.0F);
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    // ------------------------------------------------------------------ tick
    @Override
    public void tick() {
        super.tick();
        this.setDeltaMovement(Vec3.ZERO);
        if (this.level().isClientSide) {
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        this.life++;
        if (this.life > 20000) {
            this.discard();
            return;
        }
        switch (this.mode) {
            case FLYBY -> this.tickFlyby(level);
            case ABDUCT -> this.tickAbduct(level);
            case LAND -> this.tickLand(level);
            case LEAVE -> this.tickLeave(level);
            default -> {
            }
        }
        if (this.tickCount % 30 == 0 && !this.isRemoved()) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.NEUTRAL, 3.0F, 0.5F);
        }
    }

    private void moveBy(double x, double y, double z) {
        this.setPos(this.getX() + x, this.getY() + y, this.getZ() + z);
    }

    private void beam(ServerLevel level, double bottomY) {
        if (this.tickCount % 2 != 0) {
            return;
        }
        double height = this.getY() - bottomY;
        for (int i = 0; i < 6; i++) {
            double y = bottomY + this.random.nextDouble() * height;
            level.sendParticles(ParticleTypes.END_ROD, this.getX() + (this.random.nextDouble() - 0.5D) * 1.6D, y,
                    this.getZ() + (this.random.nextDouble() - 0.5D) * 1.6D, 1, 0.0D, 0.05D, 0.0D, 0.0D);
        }
    }

    private boolean valid(LivingEntity e) {
        if (e instanceof Player || e instanceof Ufo || !e.isAlive() || e.isPassenger() || e.isVehicle()) {
            return false;
        }
        if (e instanceof EnderDragon || e instanceof WitherBoss || e.getMaxHealth() > 120.0F || e.hasCustomName()) {
            return false;
        }
        if (e instanceof TamableAnimal t && t.isTame()) {
            return false;
        }
        if (e instanceof Mob m && (m.isPersistenceRequired() || m.isLeashed())) {
            return false;
        }
        return !e.getPersistentData().hasUUID(SHIP_TAG) && e.level().canSeeSky(e.blockPosition());
    }

    // ------------------------------------------------------------------ passagem (abduz mobs)
    private void tickFlyby(ServerLevel level) {
        if (this.mobTarget != null) {
            Entity t = level.getEntity(this.mobTarget);
            if (t == null || !t.isAlive()) {
                this.mobTarget = null;
                return;
            }
            double hx = t.getX() - this.getX();
            double hz = t.getZ() - this.getZ();
            double hd = Math.sqrt(hx * hx + hz * hz);
            if (hd > 0.7D) {
                double s = Math.min(0.9D, hd);
                this.moveBy(hx / hd * s, 0.0D, hz / hd * s);
                return;
            }
            this.beam(level, t.getY());
            t.setNoGravity(true);
            t.fallDistance = 0.0F;
            t.setDeltaMovement(Vec3.ZERO);
            t.setPos(t.getX() + (this.getX() - t.getX()) * 0.1D, t.getY() + 0.3D, t.getZ() + (this.getZ() - t.getZ()) * 0.1D);
            if (t.getY() >= this.getY() - 1.5D) {
                level.sendParticles(ParticleTypes.PORTAL, t.getX(), t.getY() + 0.5D, t.getZ(), 40, 0.4D, 0.6D, 0.4D, 0.4D);
                level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 2.0F, 0.6F);
                t.discard();
                this.mobTarget = null;
                this.abductionsLeft--;
            }
            return;
        }
        this.moveBy(this.dir.x * this.speed, 0.0D, this.dir.z * this.speed);
        if (this.abductionsLeft > 0 && this.tickCount % 10 == 0) {
            AABB box = new AABB(this.getX() - 26.0D, this.getY() - 90.0D, this.getZ() - 26.0D, this.getX() + 26.0D, this.getY() - 2.0D, this.getZ() + 26.0D);
            List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, box, this::valid);
            if (!list.isEmpty() && this.random.nextInt(3) == 0) {
                LivingEntity pick = list.get(this.random.nextInt(list.size()));
                this.mobTarget = pick.getUUID();
                if (pick instanceof Mob m) {
                    m.setNoAi(true);
                    m.getNavigation().stop();
                }
                level.playSound(null, pick.getX(), pick.getY(), pick.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 2.0F, 1.4F);
            }
        }
        double dx = this.getX() - this.startPos.x;
        double dz = this.getZ() - this.startPos.z;
        if (this.tickCount > 2800 || dx * dx + dz * dz > 260.0D * 260.0D) {
            this.discard();
        }
    }

    private void releaseMob(ServerLevel level) {
        if (this.mobTarget != null) {
            Entity t = level.getEntity(this.mobTarget);
            if (t != null) {
                t.setNoGravity(false);
                if (t instanceof Mob m) {
                    m.setNoAi(false);
                }
            }
            this.mobTarget = null;
        }
    }

    // ------------------------------------------------------------------ abducao do jogador
    private void tickAbduct(ServerLevel level) {
        ServerPlayer p = this.playerTarget == null ? null : level.getServer().getPlayerList().getPlayer(this.playerTarget);
        if (p == null || !p.isAlive() || p.level() != level) {
            if (p != null && this.stage >= 1) {
                UfoEvents.returnHome(p);
            }
            this.beginLeave(level);
            return;
        }
        switch (this.stage) {
            case 0 -> {
                Vec3 to = new Vec3(p.getX(), p.getY() + 22.0D, p.getZ()).subtract(this.position());
                double len = to.length();
                if (len < 1.2D) {
                    this.stage = 1;
                    this.timer = 0;
                    UfoEvents.markHome(p);
                    p.stopRiding();
                    p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 300, 0, false, false, false));
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 400, 4, false, false, false));
                    p.displayClientMessage(Component.translatable("ufo.abduct.start"), true);
                    level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 3.0F, 0.8F);
                } else {
                    double s = Math.min(0.9D, len);
                    this.moveBy(to.x / len * s, to.y / len * s, to.z / len * s);
                    this.face(new Vec3(to.x, 0.0D, to.z));
                }
                if (this.tickCount > 1200) {
                    this.beginLeave(level);
                }
            }
            case 1 -> {
                this.beam(level, p.getY());
                double targetY = this.getY() - 3.4D;
                double ny = Math.min(p.getY() + 0.35D, targetY);
                double nx = p.getX() + (this.getX() - p.getX()) * 0.12D;
                double nz = p.getZ() + (this.getZ() - p.getZ()) * 0.12D;
                p.connection.teleport(nx, ny, nz, p.getYRot(), p.getXRot());
                p.fallDistance = 0.0F;
                if (ny >= targetY - 0.05D) {
                    this.stage = 2;
                    this.timer = 0;
                    this.entityData.set(CAGE, Boolean.TRUE);
                    p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0, false, false, false));
                    p.displayClientMessage(Component.translatable("ufo.abduct.cage"), true);
                    level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 3.0F, 0.6F);
                }
            }
            case 2 -> {
                double cx = this.getX();
                double cy = this.getY() - 3.4D;
                double cz = this.getZ();
                if (p.distanceToSqr(cx, cy, cz) > 0.4D) {
                    p.connection.teleport(cx, cy, cz, p.getYRot(), p.getXRot());
                }
                p.fallDistance = 0.0F;
                this.timer++;
                if (this.timer % 25 == 0) {
                    if (p.getHealth() > 4.0F) {
                        p.setHealth(p.getHealth() - 1.0F);
                    }
                    level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 1.0F, 0.9F);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0D, p.getZ(), 20, 0.5D, 0.7D, 0.5D, 0.2D);
                    level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.NEUTRAL, 2.0F, 1.6F);
                }
                if (this.timer >= 200) {
                    UfoMods.Pack pack = UfoMods.rollAndApply(p);
                    UfoMods.announce(p, pack);
                    level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.NEUTRAL, 3.0F, 1.0F);
                    this.entityData.set(CAGE, Boolean.FALSE);
                    UfoEvents.returnHome(p);
                    this.beginLeave(level);
                }
            }
            default -> this.beginLeave(level);
        }
    }

    // ------------------------------------------------------------------ pouso
    private void tickLand(ServerLevel level) {
        switch (this.stage) {
            case 0 -> {
                double dy = this.landY - this.getY();
                if (Math.abs(dy) > 0.2D) {
                    this.moveBy(0.0D, Mth.clamp(dy, -0.55D, 0.55D), 0.0D);
                } else {
                    this.setPos(this.getX(), this.landY, this.getZ());
                    this.stage = 1;
                    this.timer = 0;
                    level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 3.0F, 0.7F);
                    level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.3D, this.getZ(), 40, 2.5D, 0.1D, 2.5D, 0.05D);
                }
            }
            case 1 -> {
                this.timer++;
                if (this.timer == 40) {
                    this.spawnOccupants(level);
                    this.stage = 2;
                    this.timer = 0;
                }
            }
            case 2 -> {
                this.timer++;
                boolean gone = this.timer > 1500 && this.countOccupants(level) == 0;
                if (this.timer > 7200 || gone) {
                    for (Mob m : this.occupants(level)) {
                        level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 1.0D, m.getZ(), 15, 0.3D, 0.6D, 0.3D, 0.02D);
                        m.discard();
                    }
                    this.beginLeave(level);
                }
            }
            default -> this.beginLeave(level);
        }
    }

    private boolean mine(Mob m) {
        return m.getPersistentData().hasUUID(SHIP_TAG) && m.getPersistentData().getUUID(SHIP_TAG).equals(this.getUUID());
    }

    private List<Mob> occupants(ServerLevel level) {
        return level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(110.0D), this::mine);
    }

    private int countOccupants(ServerLevel level) {
        return this.occupants(level).size();
    }

    private void spawnOccupants(ServerLevel level) {
        int v = this.getVariant();
        if (v == SPHERE) {
            this.spawnAround(level, UfoContent.VORONEZH_ALIEN.get());
            this.spawnAround(level, UfoContent.VORONEZH_ALIEN.get());
            int robots = 1 + this.random.nextInt(2);
            for (int i = 0; i < robots; i++) {
                this.spawnAround(level, UfoContent.VORONEZH_ROBOT.get());
            }
        } else {
            int mood = v == DISC ? 0 : (v == OVAL ? 1 : 2);
            int n = 2 + this.random.nextInt(2);
            for (int i = 0; i < n; i++) {
                EagleRiverAlien a = this.spawnAround(level, UfoContent.EAGLE_RIVER_ALIEN.get());
                if (a != null) {
                    a.setMood(mood);
                }
            }
        }
    }

    private <T extends Mob> T spawnAround(ServerLevel level, EntityType<T> type) {
        for (int i = 0; i < 8; i++) {
            double ang = this.random.nextDouble() * Math.PI * 2.0D;
            double r = 5.0D + this.random.nextDouble() * 2.5D;
            double x = this.getX() + Math.cos(ang) * r;
            double z = this.getZ() + Math.sin(ang) * r;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
            if (Math.abs(y - this.landY) > 3.0D) {
                continue;
            }
            BlockPos bp = new BlockPos(Mth.floor(x), y, Mth.floor(z));
            if (!level.getFluidState(bp.below()).isEmpty()) {
                continue;
            }
            T e = type.create(level);
            if (e == null) {
                return null;
            }
            e.moveTo(x, y, z, this.random.nextFloat() * 360.0F, 0.0F);
            e.getPersistentData().putUUID(SHIP_TAG, this.getUUID());
            level.addFreshEntity(e);
            level.sendParticles(ParticleTypes.POOF, x, y + 0.8D, z, 12, 0.3D, 0.5D, 0.3D, 0.02D);
            return e;
        }
        return null;
    }

    // ------------------------------------------------------------------ partida
    private void beginLeave(ServerLevel level) {
        if (this.mode != Mode.LEAVE) {
            this.mode = Mode.LEAVE;
            this.entityData.set(CAGE, Boolean.FALSE);
            this.releaseMob(level);
            this.leaveTimer = 0;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 3.0F, 0.5F);
        }
    }

    private void tickLeave(ServerLevel level) {
        this.leaveTimer++;
        this.moveBy(0.0D, 0.6D + this.leaveTimer * 0.03D, 0.0D);
        if (this.leaveTimer > 130 || this.getY() > level.getMaxBuildHeight() + 60) {
            this.discard();
        }
    }
}
