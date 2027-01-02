package com.netheritesupremo.bounty;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registro dos Bounty Hunters (1.98.0): cacador, nave e laser. */
public final class BountyContent {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NetheriteSupremo.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, NetheriteSupremo.MODID);

    public static final RegistryObject<EntityType<BountyHunter>> HUNTER = ENTITIES.register("bounty_hunter",
            () -> EntityType.Builder.<BountyHunter>of(BountyHunter::new, MobCategory.MISC).sized(0.9F, 2.3F)
                    .clientTrackingRange(10).build("bounty_hunter"));
    public static final RegistryObject<EntityType<BountyShip>> SHIP = ENTITIES.register("bounty_ship",
            () -> EntityType.Builder.<BountyShip>of(BountyShip::new, MobCategory.MISC).sized(4.6F, 3.0F).fireImmune()
                    .clientTrackingRange(16).updateInterval(2).build("bounty_ship"));
    public static final RegistryObject<EntityType<BountyLaser>> LASER = ENTITIES.register("bounty_laser",
            () -> EntityType.Builder.<BountyLaser>of(BountyLaser::new, MobCategory.MISC).sized(0.25F, 0.25F).fireImmune()
                    .clientTrackingRange(8).updateInterval(1).build("bounty_laser"));

    public static final RegistryObject<Item> HUNTER_EGG = ITEMS.register("bounty_hunter_spawn_egg",
            () -> new ForgeSpawnEggItem(HUNTER, 0x6E7E94, 0x70DEFF, new Item.Properties()));
    public static final RegistryObject<Item> SHIP_EGG = ITEMS.register("bounty_ship_spawn_egg",
            () -> new ForgeSpawnEggItem(SHIP, 0xBAC2CE, 0x1A2C68, new Item.Properties()));

    private BountyContent() {
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
    }
}
