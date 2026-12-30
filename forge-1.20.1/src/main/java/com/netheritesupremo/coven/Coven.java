package com.netheritesupremo.coven;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.parasite.BiomePurifierBlock;
import com.netheritesupremo.parasite.ParasiteBlaze;
import com.netheritesupremo.parasite.ParasiteBomb;
import com.netheritesupremo.parasite.ParasiteBomber;
import com.netheritesupremo.parasite.ParasiteGnat;
import com.netheritesupremo.parasite.ParasiteHead;
import com.netheritesupremo.parasite.ParasiteRooter;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Registros do lote "covil" (criaturas, maldicoes, bola de cristal, vassoura, protecao magica; inspirados no Bewitchment)
 * e dos novos parasitas (inspirados no Scape and Run: Parasites). Codigo, modelos e texturas proprios.
 */
public final class Coven {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NetheriteSupremo.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, NetheriteSupremo.MODID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, NetheriteSupremo.MODID);
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, NetheriteSupremo.MODID);
    public static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, NetheriteSupremo.MODID);

    // ------------------------------------------------------------------ criaturas do covil
    public static final RegistryObject<EntityType<CovenMob>> SHADOW_PERSON = mob("shadow_person", CovenMob.Kind.SHADOW_PERSON, 0.6F, 1.95F, 0x050507, 0xF0F0F0);
    public static final RegistryObject<EntityType<CovenMob>> GHOST = mob("ghost", CovenMob.Kind.GHOST, 0.6F, 1.9F, 0xB8C8E0, 0xFFFFFF);
    public static final RegistryObject<EntityType<CovenMob>> DEMON = mob("demon", CovenMob.Kind.DEMON, 0.9F, 2.9F, 0x500000, 0xFF3010);
    public static final RegistryObject<EntityType<CovenMob>> CAMBION = mob("cambion", CovenMob.Kind.CAMBION, 0.6F, 1.95F, 0x2A1030, 0xFF6020);
    public static final RegistryObject<EntityType<CovenMob>> SNAKE = mob("snake", CovenMob.Kind.SNAKE, 0.6F, 0.3F, 0x4A7A20, 0xD8D040);

    public static final RegistryObject<EntityType<CovenDog>> BLACK_DOG = ENTITIES.register("black_dog",
            () -> EntityType.Builder.<CovenDog>of(CovenDog::new, MobCategory.MONSTER).sized(0.6F, 0.85F).clientTrackingRange(10).build("black_dog"));
    public static final RegistryObject<EntityType<CovenBird>> RAVEN = ENTITIES.register("raven",
            () -> EntityType.Builder.<CovenBird>of(CovenBird::new, MobCategory.CREATURE).sized(0.5F, 0.9F).clientTrackingRange(8).build("raven"));
    public static final RegistryObject<EntityType<CovenBird>> OWL = ENTITIES.register("owl",
            () -> EntityType.Builder.<CovenBird>of(CovenBird::new, MobCategory.CREATURE).sized(0.6F, 1.0F).clientTrackingRange(8).build("owl"));
    public static final RegistryObject<EntityType<CovenToad>> TOAD = ENTITIES.register("toad",
            () -> EntityType.Builder.<CovenToad>of(CovenToad::new, MobCategory.CREATURE).sized(0.5F, 0.5F).clientTrackingRange(8).build("toad"));
    public static final RegistryObject<EntityType<Broom>> BROOM = ENTITIES.register("broom",
            () -> EntityType.Builder.<Broom>of(Broom::new, MobCategory.MISC).sized(1.2F, 0.3F).clientTrackingRange(10).build("broom"));

    // ------------------------------------------------------------------ novos parasitas
    public static final RegistryObject<EntityType<ParasiteHead>> PARASITE_HEAD = ENTITIES.register("parasite_head",
            () -> EntityType.Builder.<ParasiteHead>of(ParasiteHead::new, MobCategory.MONSTER).sized(0.6F, 0.6F).clientTrackingRange(8).build("parasite_head"));
    public static final RegistryObject<EntityType<ParasiteGnat>> PARASITE_GNAT = ENTITIES.register("parasite_gnat",
            () -> EntityType.Builder.<ParasiteGnat>of(ParasiteGnat::new, MobCategory.MONSTER).sized(0.4F, 0.4F).clientTrackingRange(8).build("parasite_gnat"));
    public static final RegistryObject<EntityType<ParasiteBomber>> PARASITE_BOMBER = ENTITIES.register("parasite_bomber",
            () -> EntityType.Builder.<ParasiteBomber>of(ParasiteBomber::new, MobCategory.MONSTER).sized(1.2F, 0.6F).clientTrackingRange(10).build("parasite_bomber"));
    public static final RegistryObject<EntityType<ParasiteBlaze>> PARASITE_BLAZE = ENTITIES.register("parasite_blaze",
            () -> EntityType.Builder.<ParasiteBlaze>of(ParasiteBlaze::new, MobCategory.MONSTER).sized(0.6F, 1.8F).fireImmune().clientTrackingRange(10).build("parasite_blaze"));
    public static final RegistryObject<EntityType<ParasiteRooter>> PARASITE_ROOTER = ENTITIES.register("parasite_rooter",
            () -> EntityType.Builder.<ParasiteRooter>of(ParasiteRooter::new, MobCategory.MONSTER).sized(0.9F, 2.6F).clientTrackingRange(10).build("parasite_rooter"));
    public static final RegistryObject<EntityType<com.netheritesupremo.doom.DrDoom>> DR_DOOM = ENTITIES.register("dr_doom",
            () -> EntityType.Builder.<com.netheritesupremo.doom.DrDoom>of(com.netheritesupremo.doom.DrDoom::new, MobCategory.MONSTER)
                    .sized(0.8F, 2.5F).fireImmune().clientTrackingRange(16).build("dr_doom"));
    public static final RegistryObject<EntityType<com.netheritesupremo.cthulhu.Cthulhu>> CTHULHU = ENTITIES.register("cthulhu",
            () -> EntityType.Builder.<com.netheritesupremo.cthulhu.Cthulhu>of(com.netheritesupremo.cthulhu.Cthulhu::new, MobCategory.WATER_CREATURE)
                    .sized(8.0F, 16.0F).fireImmune().clientTrackingRange(32).updateInterval(2).build("cthulhu"));
    public static final RegistryObject<EntityType<com.netheritesupremo.cthulhu.CthulhuSon>> CTHULHU_SON = ENTITIES.register("cthulhu_son",
            () -> EntityType.Builder.<com.netheritesupremo.cthulhu.CthulhuSon>of(com.netheritesupremo.cthulhu.CthulhuSon::new, MobCategory.CREATURE)
                    .sized(4.0F, 8.0F).fireImmune().clientTrackingRange(24).updateInterval(2).build("cthulhu_son"));
    public static final RegistryObject<EntityType<com.netheritesupremo.crab.GiantCrab>> GIANT_CRAB = ENTITIES.register("giant_crab",
            () -> EntityType.Builder.<com.netheritesupremo.crab.GiantCrab>of(com.netheritesupremo.crab.GiantCrab::new, MobCategory.MONSTER)
                    .sized(3.4F, 2.4F).clientTrackingRange(10).build("giant_crab"));
    public static final RegistryObject<EntityType<com.netheritesupremo.doom.DoomBolt>> DOOM_BOLT = ENTITIES.register("doom_bolt",
            () -> EntityType.Builder.<com.netheritesupremo.doom.DoomBolt>of(com.netheritesupremo.doom.DoomBolt::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F).clientTrackingRange(6).updateInterval(2).build("doom_bolt"));
    public static final RegistryObject<EntityType<ParasiteBomb>> PARASITE_BOMB = ENTITIES.register("parasite_bomb",
            () -> EntityType.Builder.<ParasiteBomb>of(ParasiteBomb::new, MobCategory.MISC).sized(0.3F, 0.3F).clientTrackingRange(4).updateInterval(10).build("parasite_bomb"));

    public static final RegistryObject<EntityType<com.netheritesupremo.tribe.TribeChief>> TRIBE_CHIEF = ENTITIES.register("tribe_chief",
            () -> EntityType.Builder.<com.netheritesupremo.tribe.TribeChief>of(com.netheritesupremo.tribe.TribeChief::new, MobCategory.MONSTER)
                    .sized(1.2F, 3.0F).clientTrackingRange(10).build("tribe_chief"));
    public static final RegistryObject<EntityType<com.netheritesupremo.tribe.TribeMember>> TRIBE_MEMBER = ENTITIES.register("tribe_member",
            () -> EntityType.Builder.<com.netheritesupremo.tribe.TribeMember>of(com.netheritesupremo.tribe.TribeMember::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.7F).clientTrackingRange(8).build("tribe_member"));
    public static final RegistryObject<EntityType<com.netheritesupremo.cyclops.CyclopsSkeleton>> CYCLOPS_SKELETON = ENTITIES.register("cyclops_skeleton",
            () -> EntityType.Builder.<com.netheritesupremo.cyclops.CyclopsSkeleton>of(com.netheritesupremo.cyclops.CyclopsSkeleton::new, MobCategory.MONSTER)
                    .sized(1.5F, 5.0F).clientTrackingRange(12).build("cyclops_skeleton"));
    public static final RegistryObject<EntityType<com.netheritesupremo.cyclops.CyclopsGladiator>> CYCLOPS_GLADIATOR = ENTITIES.register("cyclops_gladiator",
            () -> EntityType.Builder.<com.netheritesupremo.cyclops.CyclopsGladiator>of(com.netheritesupremo.cyclops.CyclopsGladiator::new, MobCategory.MONSTER)
                    .sized(2.1F, 7.0F).clientTrackingRange(14).build("cyclops_gladiator"));
    public static final RegistryObject<EntityType<com.netheritesupremo.scorpion.Scorpion>> SCORPION = ENTITIES.register("scorpion",
            () -> EntityType.Builder.<com.netheritesupremo.scorpion.Scorpion>of(com.netheritesupremo.scorpion.Scorpion::new, MobCategory.MONSTER)
                    .sized(3.2F, 2.0F).clientTrackingRange(10).build("scorpion"));
    public static final RegistryObject<EntityType<com.netheritesupremo.scorpion.Scorpion>> SCORPION_BABY = ENTITIES.register("scorpion_baby",
            () -> EntityType.Builder.<com.netheritesupremo.scorpion.Scorpion>of(com.netheritesupremo.scorpion.Scorpion::new, MobCategory.MONSTER)
                    .sized(1.0F, 0.7F).clientTrackingRange(8).build("scorpion_baby"));
    public static final RegistryObject<EntityType<com.netheritesupremo.scorpion.VenomBolt>> VENOM_BOLT = ENTITIES.register("venom_bolt",
            () -> EntityType.Builder.<com.netheritesupremo.scorpion.VenomBolt>of(com.netheritesupremo.scorpion.VenomBolt::new, MobCategory.MISC)
                    .sized(0.4F, 0.4F).clientTrackingRange(6).updateInterval(2).build("venom_bolt"));
    public static final RegistryObject<EntityType<com.netheritesupremo.entity.NetherFusion>> NETHER_FUSION = ENTITIES.register("nether_fusion",
            () -> EntityType.Builder.<com.netheritesupremo.entity.NetherFusion>of(com.netheritesupremo.entity.NetherFusion::new, MobCategory.MONSTER)
                    .sized(1.9F, 4.3F).fireImmune().clientTrackingRange(12).updateInterval(2).build("nether_fusion"));

    // ------------------------------------------------------------------ itens e blocos
    public static final RegistryObject<Item> NETHERITE_TOTEM = ITEMS.register("netherite_totem",
            () -> new Item(new Item.Properties().stacksTo(1).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final RegistryObject<Item> DR_DOOM_EGG = ITEMS.register("dr_doom_spawn_egg",
            () -> new ForgeSpawnEggItem(DR_DOOM, 0x2A3A1A, 0x20C040, new Item.Properties()));
    public static final RegistryObject<Item> CTHULHU_EGG = ITEMS.register("cthulhu_spawn_egg",
            () -> new ForgeSpawnEggItem(CTHULHU, 0x1E3F26, 0xFF2A20, new Item.Properties()));
    public static final RegistryObject<Item> CTHULHU_SON_EGG = ITEMS.register("cthulhu_son_spawn_egg",
            () -> new ForgeSpawnEggItem(CTHULHU_SON, 0x2E5A38, 0xE8C020, new Item.Properties()));
    public static final RegistryObject<Item> GIANT_CRAB_EGG = ITEMS.register("giant_crab_spawn_egg",
            () -> new ForgeSpawnEggItem(GIANT_CRAB, 0xD22814, 0xF0EEE6, new Item.Properties()));
    public static final RegistryObject<Item> CRAB_CLAW = ITEMS.register("crab_claw",
            () -> new com.netheritesupremo.item.CrabClawItem(new Item.Properties().stacksTo(1).durability(1000)
                    .rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final RegistryObject<Item> TRIBE_CHIEF_EGG = ITEMS.register("tribe_chief_spawn_egg",
            () -> new ForgeSpawnEggItem(TRIBE_CHIEF, 0x96643C, 0xDC2828, new Item.Properties()));
    public static final RegistryObject<Item> CYCLOPS_SKELETON_EGG = ITEMS.register("cyclops_skeleton_spawn_egg",
            () -> new ForgeSpawnEggItem(CYCLOPS_SKELETON, 0xCDCDBE, 0xDC1E14, new Item.Properties()));
    public static final RegistryObject<Item> CYCLOPS_GLADIATOR_EGG = ITEMS.register("cyclops_gladiator_spawn_egg",
            () -> new ForgeSpawnEggItem(CYCLOPS_GLADIATOR, 0xCDCDBE, 0x8C8C96, new Item.Properties()));
    public static final RegistryObject<Item> SCORPION_EGG = ITEMS.register("scorpion_spawn_egg",
            () -> new ForgeSpawnEggItem(SCORPION, 0x4A3A22, 0x8228C8, new Item.Properties()));
    public static final RegistryObject<Item> NETHER_FUSION_EGG = ITEMS.register("nether_fusion_spawn_egg",
            () -> new ForgeSpawnEggItem(NETHER_FUSION, 0x2B2B2F, 0xE03020, new Item.Properties()));
    public static final RegistryObject<Item> TRIBE_STAFF = ITEMS.register("tribe_staff",
            () -> new com.netheritesupremo.tribe.TribeStaffItem(new Item.Properties().stacksTo(1).durability(250)
                    .rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final RegistryObject<Item> CYCLOPS_EYE = ITEMS.register("cyclops_eye",
            () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(20).saturationMod(1.0F).alwaysEat().build()).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> SCORPION_VENOM = ITEMS.register("scorpion_venom",
            () -> new com.netheritesupremo.scorpion.ScorpionVenomItem(new Item.Properties().stacksTo(16)
                    .rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> JETPACK = ITEMS.register("jetpack",
            () -> new net.minecraft.world.item.ArmorItem(com.netheritesupremo.jetpack.JetpackMaterial.INSTANCE,
                    net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> BROOM_ITEM = ITEMS.register("broom", () -> new BroomItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Block> CRYSTAL_BALL = BLOCKS.register("crystal_ball",
            () -> new CrystalBallBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(1.0F)
                    .sound(SoundType.GLASS).noOcclusion().lightLevel(s -> 6)));
    public static final RegistryObject<Item> CRYSTAL_BALL_ITEM = ITEMS.register("crystal_ball",
            () -> new BlockItem(CRYSTAL_BALL.get(), new Item.Properties()));

    public static final RegistryObject<Block> BIOME_PURIFIER = BLOCKS.register("biome_purifier",
            () -> new BiomePurifierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(3.0F)
                    .sound(SoundType.AMETHYST).lightLevel(s -> 12)));
    public static final RegistryObject<Item> BIOME_PURIFIER_ITEM = ITEMS.register("biome_purifier",
            () -> new BlockItem(BIOME_PURIFIER.get(), new Item.Properties()));

    // ------------------------------------------------------------------ efeitos e encantamento
    public static final RegistryObject<MobEffect> CURSE_SOLAR_HATRED = EFFECTS.register("curse_solar_hatred", () -> new CurseEffect(CurseEffect.Type.SOLAR_HATRED, 0xE0B020));
    public static final RegistryObject<MobEffect> CURSE_HYDROPHOBIA = EFFECTS.register("curse_hydrophobia", () -> new CurseEffect(CurseEffect.Type.HYDROPHOBIA, 0x2060C0));
    public static final RegistryObject<MobEffect> CURSE_OVERHEATING = EFFECTS.register("curse_overheating", () -> new CurseEffect(CurseEffect.Type.OVERHEATING, 0xD04010));
    public static final RegistryObject<MobEffect> CURSE_LIGHTNING_ROD = EFFECTS.register("curse_lightning_rod", () -> new CurseEffect(CurseEffect.Type.LIGHTNING_ROD, 0xB0C8FF));
    public static final RegistryObject<MobEffect> CURSE_DARKNESS = EFFECTS.register("curse_darkness", () -> new CurseEffect(CurseEffect.Type.DARKNESS, 0x181020));
    public static final RegistryObject<MobEffect> CURSE_MISFORTUNE = EFFECTS.register("curse_misfortune", () -> new CurseEffect(CurseEffect.Type.MISFORTUNE, 0x507030));
    public static final RegistryObject<MobEffect> CURSE_PARANOIA = EFFECTS.register("curse_paranoia", () -> new CurseEffect(CurseEffect.Type.PARANOIA, 0x806090));

    public static final RegistryObject<Enchantment> MAGIC_PROTECTION = ENCHANTMENTS.register("magic_protection", MagicProtectionEnchantment::new);

    // ------------------------------------------------------------------ ovos
    public static final RegistryObject<Item> SHADOW_PERSON_EGG = egg("shadow_person", SHADOW_PERSON);
    public static final RegistryObject<Item> GHOST_EGG = egg("ghost", GHOST);
    public static final RegistryObject<Item> DEMON_EGG = egg("demon", DEMON);
    public static final RegistryObject<Item> CAMBION_EGG = egg("cambion", CAMBION);
    public static final RegistryObject<Item> SNAKE_EGG = egg("snake", SNAKE);
    public static final RegistryObject<Item> BLACK_DOG_EGG = ITEMS.register("black_dog_spawn_egg",
            () -> new ForgeSpawnEggItem(BLACK_DOG, 0x0A0A0E, 0xC02020, new Item.Properties()));
    public static final RegistryObject<Item> RAVEN_EGG = ITEMS.register("raven_spawn_egg",
            () -> new ForgeSpawnEggItem(RAVEN, 0x08080C, 0x606880, new Item.Properties()));
    public static final RegistryObject<Item> OWL_EGG = ITEMS.register("owl_spawn_egg",
            () -> new ForgeSpawnEggItem(OWL, 0x6A4A2A, 0xEAD8B0, new Item.Properties()));
    public static final RegistryObject<Item> TOAD_EGG = ITEMS.register("toad_spawn_egg",
            () -> new ForgeSpawnEggItem(TOAD, 0x5A5230, 0xA08840, new Item.Properties()));
    public static final RegistryObject<Item> PARASITE_HEAD_EGG = ITEMS.register("parasite_head_spawn_egg",
            () -> new ForgeSpawnEggItem(PARASITE_HEAD, 0xC8B8A8, 0xB01818, new Item.Properties()));
    public static final RegistryObject<Item> PARASITE_GNAT_EGG = ITEMS.register("parasite_gnat_spawn_egg",
            () -> new ForgeSpawnEggItem(PARASITE_GNAT, 0x201818, 0xC02020, new Item.Properties()));
    public static final RegistryObject<Item> PARASITE_BOMBER_EGG = ITEMS.register("parasite_bomber_spawn_egg",
            () -> new ForgeSpawnEggItem(PARASITE_BOMBER, 0x502028, 0xE0C060, new Item.Properties()));
    public static final RegistryObject<Item> PARASITE_BLAZE_EGG = ITEMS.register("parasite_blaze_spawn_egg",
            () -> new ForgeSpawnEggItem(PARASITE_BLAZE, 0x601010, 0xFFC040, new Item.Properties()));
    public static final RegistryObject<Item> PARASITE_ROOTER_EGG = ITEMS.register("parasite_rooter_spawn_egg",
            () -> new ForgeSpawnEggItem(PARASITE_ROOTER, 0x3A1A22, 0xC03040, new Item.Properties()));

    private static RegistryObject<EntityType<CovenMob>> mob(String id, CovenMob.Kind kind, float w, float h, int c1, int c2) {
        return ENTITIES.register(id, () -> {
            EntityType.Builder<CovenMob> b = EntityType.Builder.<CovenMob>of((t, l) -> new CovenMob(t, l, kind), MobCategory.MONSTER)
                    .sized(w, h).clientTrackingRange(10);
            if (kind.fireImmune) {
                b.fireImmune();
            }
            return b.build(id);
        });
    }

    private static RegistryObject<Item> egg(String id, RegistryObject<EntityType<CovenMob>> type) {
        int c1 = switch (id) {
            case "shadow_person" -> 0x050507;
            case "ghost" -> 0xB8C8E0;
            case "demon" -> 0x500000;
            case "cambion" -> 0x2A1030;
            default -> 0x4A7A20;
        };
        int c2 = switch (id) {
            case "shadow_person" -> 0xF0F0F0;
            case "ghost" -> 0xFFFFFF;
            case "demon" -> 0xFF3010;
            case "cambion" -> 0xFF6020;
            default -> 0xD8D040;
        };
        return ITEMS.register(id + "_spawn_egg", () -> new ForgeSpawnEggItem(type, c1, c2, new Item.Properties()));
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        ITEMS.register(bus);
        BLOCKS.register(bus);
        EFFECTS.register(bus);
        ENCHANTMENTS.register(bus);
    }

    private Coven() {
    }
}
