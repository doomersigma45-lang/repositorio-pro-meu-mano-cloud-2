package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.CaveFluids;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Suco e agua primordial sao translucidos. */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CaveFluidClient {
    private CaveFluidClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (CaveFluids.Def d : new CaveFluids.Def[] {CaveFluids.LEMON_JUICE, CaveFluids.LIME_JUICE, CaveFluids.PRIMORDIAL_WATER}) {
                ItemBlockRenderTypes.setRenderLayer(d.source.get(), RenderType.translucent());
                ItemBlockRenderTypes.setRenderLayer(d.flowing.get(), RenderType.translucent());
            }
        });
    }
}
