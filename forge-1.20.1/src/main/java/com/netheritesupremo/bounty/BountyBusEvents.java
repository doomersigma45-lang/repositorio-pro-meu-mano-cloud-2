package com.netheritesupremo.bounty;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BountyBusEvents {
    private BountyBusEvents() {
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(BountyContent.HUNTER.get(), BountyHunter.createAttributes().build());
        event.put(BountyContent.SHIP.get(), BountyShip.createAttributes().build());
    }
}
