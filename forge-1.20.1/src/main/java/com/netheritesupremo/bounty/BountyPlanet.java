package com.netheritesupremo.bounty;

import com.netheritesupremo.NetheriteSupremo;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;

/**
 * Planeta dos Bounty Hunters (1.98.0): dimensao plana que comeca quase sem vida. A nave deles leva para la os mobs capturados,
 * os hunters e as arvores/mudas; cada entrega solta os mobs e planta arvores (o chao vira grama). So se chega de nave
 * (subir acima da atmosfera) e se volta do mesmo jeito.
 */
public final class BountyPlanet {
    public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION,
            new ResourceLocation(NetheriteSupremo.MODID, "bounty_planet"));
    private static final int MAX_PLANET_HUNTERS = 12;

    private BountyPlanet() {
    }

    /** Dados salvos do planeta. */
    public static final class Data extends SavedData {
        public boolean base;
        public int mobs;
        public int trees;
        public int hunters;

        public static Data load(CompoundTag tag) {
            Data d = new Data();
            d.base = tag.getBoolean("Base");
            d.mobs = tag.getInt("Mobs");
            d.trees = tag.getInt("Trees");
            d.hunters = tag.getInt("Hunters");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("Base", this.base);
            tag.putInt("Mobs", this.mobs);
            tag.putInt("Trees", this.trees);
            tag.putInt("Hunters", this.hunters);
            return tag;
        }
    }

    public static Data data(ServerLevel planet) {
        return planet.getDataStorage().computeIfAbsent(Data::load, Data::new, "ns_bounty_planet");
    }

    private static int surface(ServerLevel level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    /** Constroi a plataforma de pouso (uma vez) e devolve o ponto sobre ela. */
    public static BlockPos ensureBase(ServerLevel planet) {
        Data d = data(planet);
        int y = surface(planet, 0, 0);
        if (!d.base) {
            BlockState floor = Blocks.SMOOTH_STONE.defaultBlockState();
            BlockState edge = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
            for (int x = -6; x <= 6; x++) {
                for (int z = -6; z <= 6; z++) {
                    boolean rim = Math.abs(x) == 6 || Math.abs(z) == 6;
                    planet.setBlock(new BlockPos(x, y - 1, z), rim ? edge : floor, 2);
                }
            }
            for (int sx : new int[] {-6, 6}) {
                for (int sz : new int[] {-6, 6}) {
                    planet.setBlock(new BlockPos(sx, y - 1, sz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
                }
            }
            d.base = true;
            d.setDirty();
        }
        return new BlockPos(0, y, 0);
    }

    private static ITeleporter teleporter(Vec3 target) {
        return new ITeleporter() {
            @Override
            public PortalInfo getPortalInfo(Entity e, ServerLevel destWorld, Function<ServerLevel, PortalInfo> defaultPortalInfo) {
                return new PortalInfo(target, Vec3.ZERO, e.getYRot(), e.getXRot());
            }

            @Override
            public boolean playTeleportSound(ServerPlayer player, ServerLevel sourceWorld, ServerLevel destWorld) {
                return false;
            }
        };
    }

    /** Nave pilotada passou da atmosfera: leva nave e passageiros para o planeta (ou de volta para casa). */
    public static boolean travel(ServerLevel from, BountyShip ship) {
        MinecraftServer server = from.getServer();
        boolean toPlanet = from.dimension() != KEY;
        ServerLevel dest;
        Vec3 target;
        if (toPlanet) {
            dest = server.getLevel(KEY);
            if (dest == null) {
                return false;
            }
            ship.rememberHome(from);
            BlockPos base = ensureBase(dest);
            target = new Vec3(base.getX() + 0.5D, base.getY() + 3.0D, base.getZ() + 0.5D);
        } else {
            ResourceKey<Level> homeKey = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(ship.hasHome() ? ship.homeDimension() : "minecraft:overworld"));
            dest = server.getLevel(homeKey);
            if (dest == null) {
                dest = server.overworld();
            }
            double hx = ship.hasHome() ? ship.homeX() : dest.getSharedSpawnPos().getX();
            double hz = ship.hasHome() ? ship.homeZ() : dest.getSharedSpawnPos().getZ();
            int y = surface(dest, Mth.floor(hx), Mth.floor(hz));
            target = new Vec3(hx, y + 4.0D, hz);
        }
        dest.getChunk(Mth.floor(target.x) >> 4, Mth.floor(target.z) >> 4);
        java.util.List<ServerPlayer> players = new java.util.ArrayList<>();
        for (Entity e : ship.getPassengers()) {
            if (e instanceof ServerPlayer sp) {
                players.add(sp);
            }
        }
        ship.setPendingRiders(players);
        for (ServerPlayer p : players) {
            p.stopRiding();
        }
        Entity moved = ship.changeDimension(dest, teleporter(target));
        if (moved == null) {
            for (ServerPlayer p : players) {
                p.startRiding(ship, true);
            }
            return false;
        }
        for (ServerPlayer p : players) {
            p.changeDimension(dest, teleporter(target.add(0.0D, 0.5D, 0.0D)));
            p.fallDistance = 0.0F;
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0, false, false, false));
            if (toPlanet) {
                Data d = data(dest);
                p.displayClientMessage(Component.translatable("bounty.planet.arrive", d.mobs, d.trees, d.hunters), false);
            } else {
                p.displayClientMessage(Component.translatable("bounty.planet.back"), false);
            }
        }
        return true;
    }

    /** A nave chegou com a carga: solta os mobs e os hunters e planta as arvores. */
    public static void deliver(MinecraftServer server, ListTag mobs, ListTag hunters, int saplings, int trees) {
        ServerLevel planet = server.getLevel(KEY);
        if (planet == null) {
            return;
        }
        Data d = data(planet);
        ensureBase(planet);
        RandomSource r = planet.random;
        for (Tag t : mobs) {
            if (t instanceof CompoundTag c && spawn(planet, c.copy(), r)) {
                d.mobs++;
            }
        }
        for (Tag t : hunters) {
            if (d.hunters >= MAX_PLANET_HUNTERS) {
                break;
            }
            if (t instanceof CompoundTag c && spawn(planet, c.copy(), r)) {
                d.hunters++;
            }
        }
        int count = Math.max(0, saplings) + Math.max(0, trees);
        for (int i = 0; i < count; i++) {
            if (plantTree(planet, r)) {
                d.trees++;
            }
        }
        d.setDirty();
    }

    private static boolean spawn(ServerLevel planet, CompoundTag tag, RandomSource r) {
        tag.remove("NoAI");
        tag.remove("NoGravity");
        tag.remove("Leash");
        Entity e = EntityType.create(tag, planet).orElse(null);
        if (e == null) {
            return false;
        }
        double a = r.nextDouble() * Math.PI * 2.0D;
        double dist = 8.0D + r.nextDouble() * 40.0D;
        int x = Mth.floor(Math.cos(a) * dist);
        int z = Mth.floor(Math.sin(a) * dist);
        int y = surface(planet, x, z);
        e.setUUID(UUID.randomUUID());
        e.moveTo(x + 0.5D, y, z + 0.5D, r.nextFloat() * 360.0F, 0.0F);
        e.setDeltaMovement(Vec3.ZERO);
        if (e instanceof Mob m) {
            m.setPersistenceRequired();
        }
        planet.addFreshEntity(e);
        terraform(planet, x, z, 3);
        return true;
    }

    private static final java.util.List<ResourceKey<ConfiguredFeature<?, ?>>> TREES = java.util.List.of(
            TreeFeatures.OAK, TreeFeatures.BIRCH, TreeFeatures.SPRUCE, TreeFeatures.FANCY_OAK, TreeFeatures.ACACIA, TreeFeatures.DARK_OAK);

    private static boolean plantTree(ServerLevel planet, RandomSource r) {
        double a = r.nextDouble() * Math.PI * 2.0D;
        double dist = 10.0D + r.nextDouble() * 42.0D;
        int x = Mth.floor(Math.cos(a) * dist);
        int z = Mth.floor(Math.sin(a) * dist);
        int y = surface(planet, x, z);
        terraform(planet, x, z, 5);
        BlockPos pos = new BlockPos(x, y, z);
        ResourceKey<ConfiguredFeature<?, ?>> key = TREES.get(r.nextInt(TREES.size()));
        Holder<ConfiguredFeature<?, ?>> holder = planet.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(key).orElse(null);
        if (holder == null) {
            return false;
        }
        boolean ok = holder.value().place(planet, planet.getChunkSource().getGenerator(), r, pos);
        if (!ok) {
            planet.setBlock(pos, Blocks.OAK_SAPLING.defaultBlockState(), 2);
        }
        return true;
    }

    /** Transforma terra seca em grama ao redor (o planeta ganha vida). */
    private static void terraform(ServerLevel planet, int cx, int cz, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;
                int y = surface(planet, x, z) - 1;
                BlockPos p = new BlockPos(x, y, z);
                if (planet.getBlockState(p).is(Blocks.COARSE_DIRT) && planet.getBlockState(p.above()).isAir()) {
                    planet.setBlock(p, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                    if (planet.random.nextInt(4) == 0) {
                        planet.setBlock(p.above(), Blocks.GRASS.defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    /** Comando de operador: leva um jogador ao planeta (para testar). */
    public static boolean send(ServerPlayer p) {
        ServerLevel dest = p.server.getLevel(KEY);
        if (dest == null) {
            return false;
        }
        BlockPos base = ensureBase(dest);
        Vec3 t = new Vec3(base.getX() + 0.5D, base.getY() + 1.0D, base.getZ() + 0.5D);
        return p.changeDimension(dest, teleporter(t)) != null;
    }
}
