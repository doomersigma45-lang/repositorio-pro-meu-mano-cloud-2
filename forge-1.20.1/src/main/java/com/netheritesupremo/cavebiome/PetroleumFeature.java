package com.netheritesupremo.cavebiome;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Poças de petroleo (muito raras): no fundo do oceano ou no chao de cavernas. */
public class PetroleumFeature extends Feature<NoneFeatureConfiguration> {
    public PetroleumFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rnd = ctx.random();
        int x = ctx.origin().getX();
        int z = ctx.origin().getZ();
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
        int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
        if (surface > floor + 3 && floor > 20) {
            return pool(level, rnd, x, floor - 1, z, 1 + rnd.nextInt(2));
        }
        int minY = level.getMinBuildHeight() + 8;
        int top = Math.min(40, surface - 8);
        if (top <= minY) {
            return false;
        }
        int y0 = minY + rnd.nextInt(top - minY);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = y0; y > minY; y--) {
            p.set(x, y, z);
            BlockState below = level.getBlockState(p.below());
            if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir() && below.isSolid() && below.getFluidState().isEmpty()) {
                return pool(level, rnd, x, y - 1, z, 1 + rnd.nextInt(2));
            }
        }
        return false;
    }

    /** Poça de petroleo cujo topo fica no bloco (cx, fy, cz): troca o piso solido por petroleo se em cima ha ar ou agua. */
    public static boolean pool(WorldGenLevel level, RandomSource rnd, int cx, int fy, int cz, int r) {
        BlockState oil = CaveFluids.PETROLEUM.block.get().defaultBlockState();
        int placed = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (dx * dx + dz * dz > r * r + 1 || (placed > 0 && rnd.nextInt(5) == 0)) {
                    continue;
                }
                p.set(cx + dx, fy, cz + dz);
                BlockState s = level.getBlockState(p);
                BlockState above = level.getBlockState(p.above());
                if (!s.isSolid() || !s.getFluidState().isEmpty() || !(above.isAir() || above.getFluidState().is(FluidTags.WATER))) {
                    continue;
                }
                boolean leak = false;
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    if (level.getBlockState(p.relative(d)).isAir()) {
                        leak = true;
                    }
                }
                if (!leak) {
                    level.setBlock(p, oil, 2);
                    placed++;
                }
            }
        }
        return placed > 0;
    }
}
