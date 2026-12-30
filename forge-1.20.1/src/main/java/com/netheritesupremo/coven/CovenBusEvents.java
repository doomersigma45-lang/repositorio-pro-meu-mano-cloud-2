package com.netheritesupremo.coven;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Atributos e regras de spawn das criaturas do covil e dos novos parasitas. */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CovenBusEvents {
    private CovenBusEvents() {
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(Coven.SHADOW_PERSON.get(), CovenMob.createAttributes(CovenMob.Kind.SHADOW_PERSON).build());
        event.put(Coven.GHOST.get(), CovenMob.createAttributes(CovenMob.Kind.GHOST).build());
        event.put(Coven.DEMON.get(), CovenMob.createAttributes(CovenMob.Kind.DEMON).build());
        event.put(Coven.CAMBION.get(), CovenMob.createAttributes(CovenMob.Kind.CAMBION).build());
        event.put(Coven.DR_DOOM.get(), com.netheritesupremo.doom.DrDoom.createAttributes().build());
        event.put(Coven.CTHULHU.get(), com.netheritesupremo.cthulhu.Cthulhu.createAttributes().build());
        event.put(Coven.CTHULHU_SON.get(), com.netheritesupremo.cthulhu.CthulhuSon.createAttributes().build());
        event.put(Coven.GIANT_CRAB.get(), com.netheritesupremo.crab.GiantCrab.createAttributes().build());
        event.put(Coven.TRIBE_CHIEF.get(), com.netheritesupremo.tribe.TribeChief.createAttributes().build());
        event.put(Coven.TRIBE_MEMBER.get(), com.netheritesupremo.tribe.TribeMember.createAttributes().build());
        event.put(Coven.CYCLOPS_SKELETON.get(), com.netheritesupremo.cyclops.CyclopsSkeleton.createAttributes().build());
        event.put(Coven.CYCLOPS_GLADIATOR.get(), com.netheritesupremo.cyclops.CyclopsGladiator.createGladiatorAttributes().build());
        event.put(Coven.SCORPION.get(), com.netheritesupremo.scorpion.Scorpion.createBossAttributes().build());
        event.put(Coven.SCORPION_BABY.get(), com.netheritesupremo.scorpion.Scorpion.createBabyAttributes().build());
        event.put(Coven.NETHER_FUSION.get(), com.netheritesupremo.entity.NetherFusion.createFusionAttributes().build());
        event.put(Coven.SNAKE.get(), CovenMob.createAttributes(CovenMob.Kind.SNAKE).build());
        event.put(Coven.BLACK_DOG.get(), CovenDog.createBlackDogAttributes().build());
        event.put(Coven.RAVEN.get(), CovenBird.createBirdAttributes().build());
        event.put(Coven.OWL.get(), CovenBird.createBirdAttributes().build());
        event.put(Coven.TOAD.get(), CovenToad.createToadAttributes().build());
        event.put(Coven.PARASITE_HEAD.get(), com.netheritesupremo.parasite.ParasiteHead.createAttributes().build());
        event.put(Coven.PARASITE_GNAT.get(), com.netheritesupremo.parasite.ParasiteGnat.createAttributes().build());
        event.put(Coven.PARASITE_BOMBER.get(), com.netheritesupremo.parasite.ParasiteBomber.createAttributes().build());
        event.put(Coven.PARASITE_BLAZE.get(), com.netheritesupremo.parasite.ParasiteBlaze.createAttributes().build());
        event.put(Coven.PARASITE_ROOTER.get(), com.netheritesupremo.parasite.ParasiteRooter.createAttributes().build());
    }

    @SubscribeEvent
    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(Coven.CTHULHU.get(), SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                (type, level, reason, pos, random) -> level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)
                        && level.getFluidState(pos.above()).is(net.minecraft.tags.FluidTags.WATER) && random.nextInt(3) == 0,
                SpawnPlacementRegisterEvent.Operation.OR);
        event.register(Coven.GIANT_CRAB.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> random.nextInt(6) == 0
                        && level.getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) > 0
                        && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)
                        && (level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER) || level.getBlockState(pos).isAir())
                        && (level.getFluidState(pos.above()).is(net.minecraft.tags.FluidTags.WATER) || level.getBlockState(pos.above()).isAir()),
                SpawnPlacementRegisterEvent.Operation.OR);
        night(event, Coven.CYCLOPS_SKELETON.get());
        night(event, Coven.CYCLOPS_GLADIATOR.get());
        event.register(Coven.SCORPION.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> random.nextInt(8) == 0 && Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.OR);
        event.register(Coven.TRIBE_CHIEF.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> random.nextInt(10) == 0 && Monster.checkAnyLightMonsterSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.OR);
        night(event, Coven.SHADOW_PERSON.get());
        night(event, Coven.GHOST.get());
        event.register(Coven.BLACK_DOG.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Monster.isDarkEnoughToSpawn(level, pos, random)
                        && Mob.checkMobSpawnRules(type, level, reason, pos, random),
                SpawnPlacementRegisterEvent.Operation.OR);
        anyLight(event, Coven.CAMBION.get());
        anyLight(event, Coven.SNAKE.get());
        calm(event, Coven.RAVEN.get());
        calm(event, Coven.OWL.get());
        calm(event, Coven.TOAD.get());
    }

    private static <T extends Monster> void night(SpawnPlacementRegisterEvent event, net.minecraft.world.entity.EntityType<T> type) {
        event.register(type, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.OR);
    }

    private static <T extends Monster> void anyLight(SpawnPlacementRegisterEvent event, net.minecraft.world.entity.EntityType<T> type) {
        event.register(type, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.OR);
    }

    private static <T extends Mob> void calm(SpawnPlacementRegisterEvent event, net.minecraft.world.entity.EntityType<T> type) {
        event.register(type, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.OR);
    }
}
