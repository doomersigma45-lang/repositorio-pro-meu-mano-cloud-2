package com.netheritesupremo.cavebiome;

import com.netheritesupremo.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;

/** Decoracao das regioes: casas de lemonling, limoeiros, peixes dos rios, corais e petroleo do Oceano Primordial. */
final class CaveDecor {
    private CaveDecor() {
    }

    private static boolean kindOk(long seed, int x, int z, CaveRegions.Kind forced, CaveRegions.Kind kind) {
        return (forced != null ? forced : CaveRegions.kindAt(seed, x, z)) == kind;
    }

    private static void spawn(WorldGenLevel level, RandomSource rnd, EntityType<? extends Mob> type, double x, double y, double z) {
        Mob mob = type.create(level.getLevel());
        if (mob == null) {
            return;
        }
        mob.moveTo(x, y, z, rnd.nextFloat() * 360.0F, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(BlockPos.containing(x, y, z)), MobSpawnType.CHUNK_GENERATION, null, null);
        level.addFreshEntity(mob);
    }

    // ================================================================ limao
    static void lemon(WorldGenLevel level, RandomSource rnd, int x0, int z0, long seed, CaveRegions.Kind forced) {
        house(level, rnd, x0, z0, seed, forced);
        trees(level, rnd, x0, z0, seed, forced);
        fish(level, rnd, x0, z0, seed, forced);
    }

    private static void house(WorldGenLevel level, RandomSource rnd, int x0, int z0, long seed, CaveRegions.Kind forced) {
        if (rnd.nextInt(8) != 0) {
            return;
        }
        int cx = x0 + 6 + rnd.nextInt(5);
        int cz = z0 + 6 + rnd.nextInt(5);
        if (!kindOk(seed, cx, cz, forced, CaveRegions.Kind.LEMON)) {
            return;
        }
        for (int dx = -3; dx <= 3; dx += 3) {
            for (int dz = -3; dz <= 3; dz += 3) {
                if (CaveRegions.isRiver(seed, cx + dx, cz + dz)) {
                    return;
                }
            }
        }
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz);
        int top = Math.min(28, surface - 14);
        int y0 = Integer.MIN_VALUE;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = top; y > level.getMinBuildHeight() + 10; y--) {
            p.set(cx, y, cz);
            BlockState below = level.getBlockState(p.below());
            if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir() && below.isSolid() && below.getFluidState().isEmpty()) {
                y0 = y;
                break;
            }
        }
        if (y0 == Integer.MIN_VALUE) {
            return;
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = -1; dy <= 4; dy++) {
                    if (!level.getBlockState(p.set(cx + dx, y0 + dy, cz + dz)).getFluidState().isEmpty()) {
                        return;
                    }
                }
            }
        }
        BlockState lime = CaveBiomes.LIME_STONE.get().defaultBlockState();
        BlockState lemon = CaveBiomes.LEMON_STONE.get().defaultBlockState();
        BlockState air = Blocks.CAVE_AIR.defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 0; dy <= 4; dy++) {
                    p.set(cx + dx, y0 + dy, cz + dz);
                    if (!level.getBlockState(p).isAir()) {
                        level.setBlock(p, air, 2);
                    }
                }
                int ring = Math.max(Math.abs(dx), Math.abs(dz));
                level.setBlock(p.set(cx + dx, y0 - 1, cz + dz), ring <= 2 ? lemon : lime, 2);
                if (ring == 2) {
                    for (int dy = 0; dy <= 1; dy++) {
                        if (!(dx == 0 && dz == 2 && dy == 0)) {
                            level.setBlock(p.set(cx + dx, y0 + dy, cz + dz), lime, 2);
                        }
                    }
                }
                if ((Math.abs(dx) <= 3 && Math.abs(dz) <= 2) || (Math.abs(dx) <= 2 && Math.abs(dz) <= 3)) {
                    level.setBlock(p.set(cx + dx, y0 + 2, cz + dz), lemon, 2);
                }
                if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) {
                    level.setBlock(p.set(cx + dx, y0 + 3, cz + dz), lemon, 2);
                }
            }
        }
        level.setBlock(p.set(cx, y0, cz + 2), Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, Direction.NORTH)
                .setValue(TrapDoorBlock.OPEN, Boolean.TRUE).setValue(TrapDoorBlock.HALF, Half.BOTTOM), 2);
        BlockPos barrel = new BlockPos(cx - 1, y0, cz - 1);
        level.setBlock(barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), 2);
        BlockEntity be = level.getBlockEntity(barrel);
        if (be instanceof Container c) {
            for (int i = 0; i < 12; i++) {
                c.setItem(rnd.nextInt(c.getContainerSize()),
                        new ItemStack(rnd.nextBoolean() ? CaveBiomes.LEMON.get() : CaveBiomes.LIME.get(), 4 + rnd.nextInt(12)));
            }
        }
        int n = 2 + rnd.nextInt(2);
        for (int i = 0; i < n; i++) {
            LemonCreature c = CaveBiomes.LEMON_CREATURE.get().create(level.getLevel());
            if (c == null) {
                continue;
            }
            c.moveTo(cx + 0.5D + (rnd.nextFloat() - 0.5F) * 0.8F, y0, cz + 0.5D + (rnd.nextFloat() - 0.5F) * 0.8F, rnd.nextFloat() * 360.0F, 0.0F);
            c.finalizeSpawn(level, level.getCurrentDifficultyAt(new BlockPos(cx, y0, cz)), MobSpawnType.CHUNK_GENERATION, null, null);
            c.setHome(new BlockPos(cx, y0, cz));
            level.addFreshEntity(c);
        }
    }

    private static void trees(WorldGenLevel level, RandomSource rnd, int x0, int z0, long seed, CaveRegions.Kind forced) {
        BlockState leaves = CaveBiomes.LEMON_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, Boolean.TRUE);
        BlockState log = Blocks.OAK_LOG.defaultBlockState();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 3; i++) {
            if (rnd.nextInt(3) != 0) {
                continue;
            }
            int x = x0 + 3 + rnd.nextInt(10);
            int z = z0 + 3 + rnd.nextInt(10);
            if (!kindOk(seed, x, z, forced, CaveRegions.Kind.LEMON) || CaveRegions.isRiver(seed, x, z)) {
                continue;
            }
            int top = Math.min(28, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 14);
            int y0 = Integer.MIN_VALUE;
            for (int y = top; y > level.getMinBuildHeight() + 10 && y0 == Integer.MIN_VALUE; y--) {
                p.set(x, y, z);
                BlockState below = level.getBlockState(p.below());
                if (!level.getBlockState(p).isAir() || !below.isSolid() || !below.getFluidState().isEmpty()) {
                    continue;
                }
                boolean free = true;
                for (int k = 1; k <= 9 && free; k++) {
                    free = level.getBlockState(p.set(x, y + k, z)).isAir();
                }
                if (free) {
                    y0 = y;
                }
            }
            if (y0 == Integer.MIN_VALUE) {
                continue;
            }
            int h = 4 + rnd.nextInt(3);
            for (int k = 0; k < h; k++) {
                level.setBlock(p.set(x, y0 + k, z), log, 2);
            }
            for (int dy = h - 2; dy <= h + 1; dy++) {
                int r = dy >= h ? 1 : 2;
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if ((Math.abs(dx) == r && Math.abs(dz) == r && rnd.nextBoolean()) || (dx == 0 && dz == 0 && dy < h)) {
                            continue;
                        }
                        p.set(x + dx, y0 + dy, z + dz);
                        if (level.getBlockState(p).isAir()) {
                            level.setBlock(p, leaves, 2);
                        }
                    }
                }
            }
        }
    }

    private static void fish(WorldGenLevel level, RandomSource rnd, int x0, int z0, long seed, CaveRegions.Kind forced) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 3; i++) {
            int x = x0 + rnd.nextInt(16);
            int z = z0 + rnd.nextInt(16);
            if (!kindOk(seed, x, z, forced, CaveRegions.Kind.LEMON) || !CaveRegions.isRiver(seed, x, z)) {
                continue;
            }
            p.set(x, CaveRegions.RIVER_WATER - 1, z);
            BlockState s = level.getBlockState(p);
            EntityType<? extends Mob> type;
            if (s.is(CaveFluids.LEMON_JUICE.block.get())) {
                type = CaveBiomes.LEMON_FISH.get();
            } else if (s.is(CaveFluids.LIME_JUICE.block.get())) {
                type = CaveBiomes.LIME_FISH.get();
            } else {
                continue;
            }
            int n = 2 + rnd.nextInt(2);
            for (int k = 0; k < n; k++) {
                spawn(level, rnd, type, x + 0.5D, CaveRegions.RIVER_WATER - 1, z + 0.5D);
            }
        }
    }

    // ================================================================ oceano primordial
    private static int waterFloor(WorldGenLevel level, Block water, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = CaveRegions.OCEAN_WATER_Y; y > level.getMinBuildHeight() + 8; y--) {
            p.set(x, y, z);
            BlockState below = level.getBlockState(p.below());
            if (level.getBlockState(p).is(water) && below.isSolid() && below.getFluidState().isEmpty()) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    static void primordial(WorldGenLevel level, RandomSource rnd, int x0, int z0, long seed, CaveRegions.Kind forced) {
        Block water = CaveFluids.PRIMORDIAL_WATER.block.get();
        Block[] corals = {Blocks.TUBE_CORAL_BLOCK, Blocks.BRAIN_CORAL_BLOCK, Blocks.BUBBLE_CORAL_BLOCK, Blocks.FIRE_CORAL_BLOCK, Blocks.HORN_CORAL_BLOCK};
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        // corais
        for (int i = 0; i < 14; i++) {
            int x = x0 + 2 + rnd.nextInt(12);
            int z = z0 + 2 + rnd.nextInt(12);
            if (!kindOk(seed, x, z, forced, CaveRegions.Kind.PRIMORDIAL)) {
                continue;
            }
            int y = waterFloor(level, water, x, z);
            if (y == Integer.MIN_VALUE) {
                continue;
            }
            BlockState a = corals[rnd.nextInt(5)].defaultBlockState();
            BlockState b = corals[rnd.nextInt(5)].defaultBlockState();
            int r = 1 + rnd.nextInt(3);
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    int px = x + dx;
                    int pz = z + dz;
                    int h = r - (int) Math.round(Math.sqrt(dx * dx + dz * dz));
                    if (h <= 0 || px < x0 + 1 || px > x0 + 14 || pz < z0 + 1 || pz > z0 + 14) {
                        continue;
                    }
                    for (int dy = 0; dy < h; dy++) {
                        p.set(px, y + dy, pz);
                        BlockState below = level.getBlockState(p.below());
                        if (level.getBlockState(p).is(water) && below.isSolid() && rnd.nextInt(8) != 0) {
                            level.setBlock(p, rnd.nextBoolean() ? a : b, 2);
                        }
                    }
                }
            }
        }
        // petroleo (raro)
        if (rnd.nextInt(8) == 0) {
            int x = x0 + 3 + rnd.nextInt(10);
            int z = z0 + 3 + rnd.nextInt(10);
            if (kindOk(seed, x, z, forced, CaveRegions.Kind.PRIMORDIAL)) {
                int y = waterFloor(level, water, x, z);
                if (y != Integer.MIN_VALUE) {
                    PetroleumFeature.pool(level, rnd, x, y - 1, z, 1 + rnd.nextInt(2));
                }
            }
        }
        // moradores
        for (int i = 0; i < 3; i++) {
            if (rnd.nextInt(2) != 0) {
                continue;
            }
            int x = x0 + 2 + rnd.nextInt(12);
            int z = z0 + 2 + rnd.nextInt(12);
            if (!kindOk(seed, x, z, forced, CaveRegions.Kind.PRIMORDIAL)) {
                continue;
            }
            int y = waterFloor(level, water, x, z);
            if (y == Integer.MIN_VALUE) {
                continue;
            }
            float r = rnd.nextFloat();
            if (r < 0.38F) {
                spawn(level, rnd, ModEntities.TRILOBITE.get(), x + 0.5D, y, z + 0.5D);
            } else if (r < 0.66F) {
                spawn(level, rnd, CaveBiomes.OMNIDENS.get(), x + 0.5D, y, z + 0.5D);
            } else {
                int sy = y + 1 + rnd.nextInt(3);
                p.set(x, sy, z);
                if (!level.getBlockState(p).is(water)) {
                    continue;
                }
                spawn(level, rnd, r < 0.94F ? ModEntities.OPABINIA.get() : ModEntities.ANOMALOCARIS.get(), x + 0.5D, sy, z + 0.5D);
            }
        }
    }
}
