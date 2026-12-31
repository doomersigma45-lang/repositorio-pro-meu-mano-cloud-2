package com.netheritesupremo.cavebiome;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockState;

/** Muda de limoeiro: tambem pode ser plantada nas pedras de limao e em pedra comum. */
public class LemonSaplingBlock extends SaplingBlock {
    public LemonSaplingBlock(AbstractTreeGrower grower, Properties properties) {
        super(grower, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos) || state.is(CaveBiomes.LEMON_STONE.get()) || state.is(CaveBiomes.LIME_STONE.get())
                || state.is(BlockTags.BASE_STONE_OVERWORLD);
    }
}
