package com.netheritesupremo.cavebiome;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registros dos biomas de caverna: blocos, itens, mobs e a feature que gera as regioes. */
public final class CaveBiomes {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, NetheriteSupremo.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, NetheriteSupremo.MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NetheriteSupremo.MODID);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, NetheriteSupremo.MODID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> CAVE_REGIONS = FEATURES.register("cave_regions", CaveRegionFeature::new);

    // ---------------------------------------------------------------- blocos
    public static final RegistryObject<Block> HORROR_STONE = BLOCKS.register("horror_stone",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));
    public static final RegistryObject<Block> LEMON_STONE = BLOCKS.register("lemon_stone",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(1.8F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(state -> 11)));
    public static final RegistryObject<Block> LIME_STONE = BLOCKS.register("lime_stone",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(1.8F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(state -> 11)));
    public static final RegistryObject<Block> LEMON_ORE = BLOCKS.register("lemon_ore",
            () -> new DropExperienceBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(3.0F, 3.0F).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(state -> 13),
                    UniformInt.of(1, 3)));
    public static final RegistryObject<Block> LEMON_LEAVES = BLOCKS.register("lemon_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES)));
    public static final RegistryObject<Block> LEMON_SAPLING = BLOCKS.register("lemon_sapling",
            () -> new SaplingBlock(new LemonTreeGrower(), BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)));

    public static final RegistryObject<Item> HORROR_STONE_ITEM = ITEMS.register("horror_stone", () -> new BlockItem(HORROR_STONE.get(), new Item.Properties()));
    public static final RegistryObject<Item> LEMON_STONE_ITEM = ITEMS.register("lemon_stone", () -> new BlockItem(LEMON_STONE.get(), new Item.Properties()));
    public static final RegistryObject<Item> LIME_STONE_ITEM = ITEMS.register("lime_stone", () -> new BlockItem(LIME_STONE.get(), new Item.Properties()));
    public static final RegistryObject<Item> LEMON_ORE_ITEM = ITEMS.register("lemon_ore", () -> new BlockItem(LEMON_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> LEMON_LEAVES_ITEM = ITEMS.register("lemon_leaves", () -> new BlockItem(LEMON_LEAVES.get(), new Item.Properties()));
    public static final RegistryObject<Item> LEMON_SAPLING_ITEM = ITEMS.register("lemon_sapling", () -> new BlockItem(LEMON_SAPLING.get(), new Item.Properties()));
    public static final RegistryObject<Item> LEMON = ITEMS.register("lemon",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationMod(0.4F).build())));

    // ---------------------------------------------------------------- mobs
    public static final RegistryObject<EntityType<CaveHorror>> CAVE_DWELLER = ENTITIES.register("cave_dweller",
            () -> EntityType.Builder.<CaveHorror>of(CaveHorror::new, MobCategory.MONSTER).sized(0.7F, 2.5F).clientTrackingRange(10).build("cave_dweller"));
    public static final RegistryObject<EntityType<CaveHorror>> FACELESS = ENTITIES.register("faceless",
            () -> EntityType.Builder.<CaveHorror>of(CaveHorror::new, MobCategory.MONSTER).sized(0.9F, 3.0F).clientTrackingRange(10).build("faceless"));
    public static final RegistryObject<EntityType<LemonCreature>> LEMON_CREATURE = ENTITIES.register("lemon_creature",
            () -> EntityType.Builder.<LemonCreature>of(LemonCreature::new, MobCategory.CREATURE).sized(0.8F, 1.0F).clientTrackingRange(8).build("lemon_creature"));
    public static final RegistryObject<EntityType<DiamondGolem>> DIAMOND_GOLEM = ENTITIES.register("diamond_golem",
            () -> EntityType.Builder.<DiamondGolem>of(DiamondGolem::new, MobCategory.MONSTER).sized(1.6F, 3.2F).clientTrackingRange(10).build("diamond_golem"));

    public static final RegistryObject<Item> CAVE_DWELLER_EGG = ITEMS.register("cave_dweller_spawn_egg",
            () -> new ForgeSpawnEggItem(CAVE_DWELLER, 0xC4C0B6, 0x0A0606, new Item.Properties()));
    public static final RegistryObject<Item> FACELESS_EGG = ITEMS.register("faceless_spawn_egg",
            () -> new ForgeSpawnEggItem(FACELESS, 0x14141A, 0xEEEEEC, new Item.Properties()));
    public static final RegistryObject<Item> LEMON_CREATURE_EGG = ITEMS.register("lemon_creature_spawn_egg",
            () -> new ForgeSpawnEggItem(LEMON_CREATURE, 0xF8DE32, 0x46AA32, new Item.Properties()));
    public static final RegistryObject<Item> DIAMOND_GOLEM_EGG = ITEMS.register("diamond_golem_spawn_egg",
            () -> new ForgeSpawnEggItem(DIAMOND_GOLEM, 0x5CE2D6, 0xFF3232, new Item.Properties()));

    private CaveBiomes() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        FEATURES.register(bus);
    }
}
