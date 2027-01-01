package com.netheritesupremo.ufo;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registro do sistema de OVNIs (1.97.0): nave, alienigenas, robo, Mothman e panqueca. */
public final class UfoContent {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NetheriteSupremo.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, NetheriteSupremo.MODID);

    public static final RegistryObject<EntityType<Ufo>> UFO = ENTITIES.register("ufo",
            () -> EntityType.Builder.<Ufo>of(Ufo::new, MobCategory.MISC).sized(6.0F, 2.5F).fireImmune()
                    .clientTrackingRange(24).updateInterval(2).build("ufo"));
    public static final RegistryObject<EntityType<EagleRiverAlien>> EAGLE_RIVER_ALIEN = ENTITIES.register("eagle_river_alien",
            () -> EntityType.Builder.<EagleRiverAlien>of(EagleRiverAlien::new, MobCategory.CREATURE).sized(0.55F, 1.25F)
                    .clientTrackingRange(10).build("eagle_river_alien"));
    public static final RegistryObject<EntityType<VoronezhAlien>> VORONEZH_ALIEN = ENTITIES.register("voronezh_alien",
            () -> EntityType.Builder.<VoronezhAlien>of(VoronezhAlien::new, MobCategory.MONSTER).sized(1.2F, 3.5F)
                    .clientTrackingRange(10).build("voronezh_alien"));
    public static final RegistryObject<EntityType<VoronezhRobot>> VORONEZH_ROBOT = ENTITIES.register("voronezh_robot",
            () -> EntityType.Builder.<VoronezhRobot>of(VoronezhRobot::new, MobCategory.MONSTER).sized(0.8F, 1.4F)
                    .clientTrackingRange(10).build("voronezh_robot"));
    public static final RegistryObject<EntityType<Mothman>> MOTHMAN = ENTITIES.register("mothman",
            () -> EntityType.Builder.<Mothman>of(Mothman::new, MobCategory.CREATURE).sized(0.7F, 2.0F)
                    .clientTrackingRange(10).build("mothman"));

    public static final RegistryObject<Item> PANCAKE = ITEMS.register("pancake",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationMod(0.7F).build())));
    public static final RegistryObject<Item> EAGLE_RIVER_ALIEN_EGG = ITEMS.register("eagle_river_alien_spawn_egg",
            () -> new ForgeSpawnEggItem(EAGLE_RIVER_ALIEN, 0xA4AAB6, 0xCEA88C, new Item.Properties()));
    public static final RegistryObject<Item> VORONEZH_ALIEN_EGG = ITEMS.register("voronezh_alien_spawn_egg",
            () -> new ForgeSpawnEggItem(VORONEZH_ALIEN, 0xB2B6BE, 0xFF3C28, new Item.Properties()));
    public static final RegistryObject<Item> VORONEZH_ROBOT_EGG = ITEMS.register("voronezh_robot_spawn_egg",
            () -> new ForgeSpawnEggItem(VORONEZH_ROBOT, 0x888C96, 0xFF5028, new Item.Properties()));
    public static final RegistryObject<Item> MOTHMAN_EGG = ITEMS.register("mothman_spawn_egg",
            () -> new ForgeSpawnEggItem(MOTHMAN, 0x2A262C, 0xFF1E18, new Item.Properties()));

    private UfoContent() {
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
    }
}
