package com.netheritesupremo.cavebiome;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CaveBiomeBusEvents {
    private CaveBiomeBusEvents() {
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(CaveBiomes.CAVE_DWELLER.get(), CaveHorror.createDwellerAttributes().build());
        event.put(CaveBiomes.FACELESS.get(), CaveHorror.createFacelessAttributes().build());
        event.put(CaveBiomes.LEMON_CREATURE.get(), LemonCreature.createAttributes().build());
        event.put(CaveBiomes.DIAMOND_GOLEM.get(), DiamondGolem.createAttributes().build());
    }
}
