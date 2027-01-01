package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Registra as camadas dos modelos de parasitas (lidos dos JSON). */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ParasiteModelEvents {
    private ParasiteModelEvents() {
    }

    @SubscribeEvent
    public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (String name : ParasiteModel.names()) {
            event.registerLayerDefinition(ParasiteModel.layer(name), () -> ParasiteModel.createLayer(name));
        }
    }
}
