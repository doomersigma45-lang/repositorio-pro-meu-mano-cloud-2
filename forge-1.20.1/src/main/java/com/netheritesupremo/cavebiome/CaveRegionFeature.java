package com.netheritesupremo.cavebiome;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import java.util.Set;

/**
 * Transforma a pedra do subsolo nas regioes dos biomas de caverna (terror, limao, diamante) e abre grandes cavernas nelas.
 * Mexe so no proprio chunk, com base numa funcao deterministica da semente (CaveRegions).
 */
public class CaveRegionFeature extends Feature<NoneFeatureConfiguration> {
    /** Vegetacao e enfeites das cavernas do jogo (cavernas exuberantes, dripstone, geodos, sculk): somem das regioes. */
    private static final Set<Block> FOREIGN_AIR = Set.of(Blocks.GLOW_LICHEN, Blocks.SCULK_VEIN, Blocks.MOSS_CARPET, Blocks.HANGING_ROOTS,
            Blocks.SPORE_BLOSSOM, Blocks.CAVE_VINES, Blocks.CAVE_VINES_PLANT, Blocks.AZALEA, Blocks.FLOWERING_AZALEA,
            Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES, Blocks.BIG_DRIPLEAF, Blocks.BIG_DRIPLEAF_STEM,
            Blocks.SMALL_DRIPLEAF, Blocks.POINTED_DRIPSTONE, Blocks.AMETHYST_CLUSTER, Blocks.LARGE_AMETHYST_BUD,
            Blocks.MEDIUM_AMETHYST_BUD, Blocks.SMALL_AMETHYST_BUD, Blocks.SEAGRASS, Blocks.TALL_SEAGRASS, Blocks.KELP, Blocks.KELP_PLANT);
    /** Blocos solidos de cavernas do jogo: viram a pedra da regiao. */
    private static final Set<Block> FOREIGN_SOLID = Set.of(Blocks.DRIPSTONE_BLOCK, Blocks.MOSS_BLOCK, Blocks.CLAY, Blocks.ROOTED_DIRT,
            Blocks.CALCITE, Blocks.AMETHYST_BLOCK, Blocks.BUDDING_AMETHYST, Blocks.SMOOTH_BASALT, Blocks.SCULK, Blocks.SCULK_CATALYST,
            Blocks.SCULK_SHRIEKER, Blocks.SCULK_SENSOR);

    public CaveRegionFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        BlockPos origin = ctx.origin();
        return apply(ctx.level(), ctx.random(), origin.getX() & ~15, origin.getZ() & ~15, null);
    }

    /** Aplica a regiao ao chunk que comeca em (x0,z0). Com 'forced' != null, o chunk inteiro vira esse tipo (comando /cavebiome criar). */
    public static boolean apply(WorldGenLevel level, RandomSource rnd, int x0, int z0, CaveRegions.Kind forced) {
        long seed = level.getSeed();
        int minY = level.getMinBuildHeight();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockState caveAir = Blocks.CAVE_AIR.defaultBlockState();
        BlockState pwater = CaveFluids.PRIMORDIAL_WATER.block.get().defaultBlockState();
        BlockState lemonJuice = CaveFluids.LEMON_JUICE.block.get().defaultBlockState();
        BlockState limeJuice = CaveFluids.LIME_JUICE.block.get().defaultBlockState();
        boolean any = false;
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = x0 + dx;
                int z = z0 + dz;
                CaveRegions.Kind kind = forced != null ? forced : CaveRegions.kindAt(seed, x, z);
                if (kind == CaveRegions.Kind.NONE) {
                    continue;
                }
                any = true;
                int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                int top = Math.min(38, surface - 6);
                boolean river = kind == CaveRegions.Kind.LEMON && top >= CaveRegions.RIVER_TOP + 3 && CaveRegions.isRiver(seed, x, z);
                BlockState juice = CaveRegions.limeRiver(seed, x, z) ? limeJuice : lemonJuice;
                int limit = Math.min(64, surface - 3);
                for (int y = minY + 5; y <= Math.max(top, limit); y++) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.is(Blocks.BEDROCK)) {
                        continue;
                    }
                    if (clean(level, pos, state, kind, seed, rnd, x, y, z, caveAir, pwater)) {
                        continue;
                    }
                    if (y > top) {
                        continue;
                    }
                    if (river && y >= CaveRegions.RIVER_BOTTOM && y <= CaveRegions.RIVER_TOP) {
                        level.setBlock(pos, y <= CaveRegions.RIVER_WATER ? juice : caveAir, 2);
                        continue;
                    }
                    if (state.isAir()) {
                        if (kind == CaveRegions.Kind.PRIMORDIAL && y >= minY + 8 && y <= CaveRegions.OCEAN_WATER_Y) {
                            level.setBlock(pos, pwater, 2);
                        }
                        continue;
                    }
                    if (!state.getFluidState().isEmpty()) {
                        continue;
                    }
                    boolean open;
                    if (kind == CaveRegions.Kind.PRIMORDIAL) {
                        open = y >= minY + 8 && y <= 26 && y <= surface - 10 && CaveRegions.isOpenWide(seed, x, y, z);
                    } else {
                        open = y >= minY + 8 && y <= 30 && y <= surface - 10 && CaveRegions.isOpen(seed, x, y, z);
                    }
                    if (open) {
                        level.setBlock(pos, kind == CaveRegions.Kind.PRIMORDIAL && y <= CaveRegions.OCEAN_WATER_Y ? pwater : caveAir, 2);
                        continue;
                    }
                    if (!state.is(BlockTags.BASE_STONE_OVERWORLD)) {
                        continue;
                    }
                    level.setBlock(pos, stoneFor(kind, seed, rnd, x, y, z), 2);
                }
            }
        }
        if (any) {
            spawnResidents(level, rnd, x0, z0, seed, minY, forced);
            CaveRegions.Kind center = forced != null ? forced : CaveRegions.kindAt(seed, x0 + 8, z0 + 8);
            if (center == CaveRegions.Kind.LEMON) {
                CaveDecor.lemon(level, rnd, x0, z0, seed, forced);
            } else if (center == CaveRegions.Kind.PRIMORDIAL) {
                CaveDecor.primordial(level, rnd, x0, z0, seed, forced);
            }
        }
        return any;
    }

    /** Tira o que vem de outros biomas: agua e lava do jogo, vegetacao e blocos das cavernas vanilla. Verdadeiro se mexeu no bloco. */
    private static boolean clean(WorldGenLevel level, BlockPos pos, BlockState state, CaveRegions.Kind kind, long seed, RandomSource rnd,
            int x, int y, int z, BlockState caveAir, BlockState pwater) {
        FluidState fluid = state.getFluidState();
        if (!fluid.isEmpty()) {
            if (fluid.getType().isSame(Fluids.LAVA)) {
                level.setBlock(pos, stoneFor(kind, seed, rnd, x, y, z), 2);
                return true;
            }
            if (fluid.getType().isSame(Fluids.WATER)) {
                level.setBlock(pos, kind == CaveRegions.Kind.PRIMORDIAL && y <= CaveRegions.OCEAN_WATER_Y ? pwater : caveAir, 2);
                return true;
            }
            return false;
        }
        Block block = state.getBlock();
        if (FOREIGN_AIR.contains(block)) {
            level.setBlock(pos, caveAir, 2);
            return true;
        }
        if (FOREIGN_SOLID.contains(block)) {
            level.setBlock(pos, stoneFor(kind, seed, rnd, x, y, z), 2);
            return true;
        }
        return false;
    }

    private static BlockState stoneFor(CaveRegions.Kind kind, long seed, RandomSource rnd, int x, int y, int z) {
        return switch (kind) {
            case HORROR -> horror(rnd, y);
            case LEMON -> lemon(seed, rnd, x, y, z);
            case PRIMORDIAL -> primordial(rnd, y);
            default -> diamond(rnd, y);
        };
    }

    /** Ja deixa moradores na regiao ao gerar o chunk (limaozinhos, golems de diamante, monstros do terror). */
    private static void spawnResidents(WorldGenLevel level, RandomSource rnd, int x0, int z0, long seed, int minY, CaveRegions.Kind forced) {
        int attempts = 3;
        for (int i = 0; i < attempts; i++) {
            int x = x0 + rnd.nextInt(16);
            int z = z0 + rnd.nextInt(16);
            CaveRegions.Kind kind = forced != null ? forced : CaveRegions.kindAt(seed, x, z);
            float chance = switch (kind) {
                case LEMON -> 0.5F;
                case HORROR -> 0.18F;
                case DIAMOND -> 0.3F;
                default -> 0.0F;
            };
            if (chance <= 0.0F || rnd.nextFloat() >= chance) {
                continue;
            }
            int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            int top = Math.min(30, surface - 12);
            BlockPos spot = null;
            for (int y = top; y > minY + 8 && spot == null; y--) {
                BlockPos p = new BlockPos(x, y, z);
                if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir() && level.getBlockState(p.above(2)).isAir()
                        && level.getBlockState(p.below()).isSolid()) {
                    spot = p;
                }
            }
            if (spot == null) {
                continue;
            }
            float pick = rnd.nextFloat();
            net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type = switch (kind) {
                case LEMON -> pick < 0.62F ? CaveBiomes.LEMON_CREATURE.get() : (pick < 0.9F ? CaveBiomes.LIME_MONSTER.get() : CaveBiomes.LEMON_MONSTER.get());
                case DIAMOND -> CaveBiomes.DIAMOND_GOLEM.get();
                default -> rnd.nextInt(4) == 0 ? CaveBiomes.FACELESS.get() : CaveBiomes.CAVE_DWELLER.get();
            };
            net.minecraft.world.entity.Mob mob = type.create(level.getLevel());
            if (mob == null) {
                continue;
            }
            mob.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, rnd.nextFloat() * 360.0F, 0.0F);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION, null, null);
            level.addFreshEntity(mob);
        }
    }

    private static BlockState ore(Block normal, Block deep, int y) {
        return (y < 0 ? deep : normal).defaultBlockState();
    }

    private static BlockState horror(RandomSource rnd, int y) {
        float r = rnd.nextFloat();
        if (r < 0.0045F) {
            return ore(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, y);
        }
        if (r < 0.0065F) {
            return Blocks.ANCIENT_DEBRIS.defaultBlockState();
        }
        if (r < 0.0125F) {
            return ore(Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE, y);
        }
        if (r < 0.0225F) {
            return ore(Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, y);
        }
        if (r < 0.034F) {
            return ore(Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE, y);
        }
        if (r < 0.043F) {
            return ore(Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE, y);
        }
        if (r < 0.06F) {
            return ore(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, y);
        }
        return CaveBiomes.HORROR_STONE.get().defaultBlockState();
    }

    private static BlockState lemon(long seed, RandomSource rnd, int x, int y, int z) {
        float r = rnd.nextFloat();
        if (r < 0.02F) {
            return CaveBiomes.LEMON_ORE.get().defaultBlockState();
        }
        if (r < 0.045F) {
            return ore(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, y);
        }
        if (r < 0.07F) {
            return ore(Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE, y);
        }
        return CaveRegions.noise(seed + 9L, x * 0.12D, y * 0.12D, z * 0.12D) > 0.5D
                ? CaveBiomes.LEMON_STONE.get().defaultBlockState() : CaveBiomes.LIME_STONE.get().defaultBlockState();
    }

    private static BlockState primordial(RandomSource rnd, int y) {
        float r = rnd.nextFloat();
        if (r < 0.012F) {
            return ore(Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE, y);
        }
        if (r < 0.021F) {
            return ore(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, y);
        }
        if (r < 0.028F) {
            return ore(Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE, y);
        }
        if (r < 0.033F) {
            return ore(Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE, y);
        }
        if (r < 0.036F) {
            return ore(Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, y);
        }
        if (r < 0.0375F) {
            return ore(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, y);
        }
        return CaveBiomes.PRIMORDIAL_STONE.get().defaultBlockState();
    }

    private static BlockState diamond(RandomSource rnd, int y) {
        float r = rnd.nextFloat();
        if (r < 0.65F) {
            return ore(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE, y);
        }
        if (r < 0.95F) {
            return Blocks.DIAMOND_BLOCK.defaultBlockState();
        }
        return Blocks.STONE.defaultBlockState();
    }
}
