package com.netheritesupremo.cavebiome;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Os blocos do Bioma de Limao sao comestiveis: clique direito de mao vazia (com fome) come o bloco. */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID)
public final class LemonEdibles {
    public static final TagKey<Block> EDIBLE = TagKey.create(Registries.BLOCK, new ResourceLocation(NetheriteSupremo.MODID, "lemon_edible"));

    private LemonEdibles() {
    }

    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !player.getMainHandItem().isEmpty() || player.isSecondaryUseActive()) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(EDIBLE) || !player.canEat(false)) {
            return;
        }
        if (!level.isClientSide) {
            int food = state.is(CaveBiomes.LEMON_ORE.get()) ? 4 : (state.is(CaveBiomes.LEMON_LEAVES.get()) || state.is(CaveBiomes.LEMON_SAPLING.get()) ? 1 : 2);
            player.getFoodData().eat(food, 0.3F);
            level.destroyBlock(pos, false);
            level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8F, 1.0F);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
