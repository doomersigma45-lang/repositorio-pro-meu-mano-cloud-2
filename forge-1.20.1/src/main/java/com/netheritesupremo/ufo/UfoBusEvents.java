package com.netheritesupremo.ufo;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class UfoBusEvents {
    private UfoBusEvents() {
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(UfoContent.UFO.get(), Ufo.createAttributes().build());
        event.put(UfoContent.EAGLE_RIVER_ALIEN.get(), EagleRiverAlien.createAttributes().build());
        event.put(UfoContent.VORONEZH_ALIEN.get(), VoronezhAlien.createAttributes().build());
        event.put(UfoContent.VORONEZH_ROBOT.get(), VoronezhRobot.createAttributes().build());
        event.put(UfoContent.MOTHMAN.get(), Mothman.createAttributes().build());
    }

    @SubscribeEvent
    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(UfoContent.MOTHMAN.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mothman::checkSpawn, SpawnPlacementRegisterEvent.Operation.OR);
    }
}
