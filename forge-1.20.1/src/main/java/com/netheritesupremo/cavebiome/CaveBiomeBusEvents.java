package com.netheritesupremo.cavebiome;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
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
        event.put(CaveBiomes.LIME_MONSTER.get(), LimeMonster.createAttributes().build());
        event.put(CaveBiomes.LEMON_MONSTER.get(), LimeMonster.createAttributes().build());
        event.put(CaveBiomes.LEMON_FISH.get(), LemonFish.createAttributes().build());
        event.put(CaveBiomes.LIME_FISH.get(), LemonFish.createAttributes().build());
        event.put(CaveBiomes.OMNIDENS.get(), Omnidens.createAttributes().build());
        event.put(CaveBiomes.SUBMARINE.get(), Submarine.createAttributes().build());
    }

    @SubscribeEvent
    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(CaveBiomes.OMNIDENS.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.OCEAN_FLOOR,
                Omnidens::checkSpawnRules, SpawnPlacementRegisterEvent.Operation.OR);
    }
}
