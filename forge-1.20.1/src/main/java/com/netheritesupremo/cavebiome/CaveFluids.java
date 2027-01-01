package com.netheritesupremo.cavebiome;

import com.netheritesupremo.NetheriteSupremo;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Fluidos da 1.94.0: suco de limao, suco de limao taiti, agua primordial e petroleo. */
public final class CaveFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, NetheriteSupremo.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, NetheriteSupremo.MODID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, NetheriteSupremo.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, NetheriteSupremo.MODID);

    /** Um fluido completo (tipo, fonte, fluxo, bloco e balde). */
    public static final class Def {
        public final RegistryObject<FluidType> type;
        public final RegistryObject<FlowingFluid> source;
        public final RegistryObject<FlowingFluid> flowing;
        public final RegistryObject<LiquidBlock> block;
        public final RegistryObject<Item> bucket;
        private ForgeFlowingFluid.Properties props;

        Def(String name, MapColor color, int light, int density, int viscosity, int tickRate, int slope, int decrease, boolean waterLike) {
            this.type = FLUID_TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.netheritesupremo." + name)
                    .density(density).viscosity(viscosity)
                    .canSwim(true).canDrown(true).canPushEntity(true)
                    .supportsBoating(waterLike).canExtinguish(waterLike)) {
                /** Quem respira debaixo d'agua (caranguejo, peixes, submarino) nao se afoga nos fluidos parecidos com agua. */
                @Override
                public boolean canDrown(net.minecraft.world.entity.LivingEntity entity) {
                    return !waterLike || !entity.canBreatheUnderwater();
                }

                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        @Override
                        public ResourceLocation getStillTexture() {
                            return new ResourceLocation(NetheriteSupremo.MODID, "block/" + name + "_still");
                        }

                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return new ResourceLocation(NetheriteSupremo.MODID, "block/" + name + "_flow");
                        }
                    });
                }
            });
            this.source = FLUIDS.register(name, () -> new ForgeFlowingFluid.Source(this.props));
            this.flowing = FLUIDS.register("flowing_" + name, () -> new ForgeFlowingFluid.Flowing(this.props));
            this.block = BLOCKS.register(name, () -> new LiquidBlock(this.source, BlockBehaviour.Properties.of().mapColor(color)
                    .replaceable().noCollission().strength(100.0F).pushReaction(PushReaction.DESTROY)
                    .noLootTable().liquid().lightLevel(state -> light)));
            this.bucket = ITEMS.register(name + "_bucket",
                    () -> new BucketItem(this.source, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
            this.props = new ForgeFlowingFluid.Properties(this.type, this.source, this.flowing)
                    .block(this.block).bucket(this.bucket).slopeFindDistance(slope).levelDecreasePerBlock(decrease).tickRate(tickRate);
        }
    }

    public static final Def LEMON_JUICE = new Def("lemon_juice", MapColor.COLOR_YELLOW, 4, 1000, 1000, 5, 4, 1, true);
    public static final Def LIME_JUICE = new Def("lime_juice", MapColor.COLOR_LIGHT_GREEN, 4, 1000, 1000, 5, 4, 1, true);
    public static final Def PRIMORDIAL_WATER = new Def("primordial_water", MapColor.COLOR_LIGHT_BLUE, 9, 1000, 1000, 5, 4, 1, true);
    public static final Def PETROLEUM = new Def("petroleum", MapColor.COLOR_BLACK, 0, 1200, 6000, 30, 2, 2, false);

    /** Verdadeiro se a entidade esta dentro de suco ou agua primordial (que contam como agua para os mobs aquaticos). */
    public static boolean inOwnWater(net.minecraft.world.entity.Entity e) {
        net.minecraft.world.level.material.FluidState fs = e.level().getFluidState(e.blockPosition());
        if (fs.isEmpty()) {
            return false;
        }
        net.minecraft.world.level.material.Fluid f = fs.getType();
        return f.isSame(LEMON_JUICE.source.get()) || f.isSame(LIME_JUICE.source.get()) || f.isSame(PRIMORDIAL_WATER.source.get());
    }

    private CaveFluids() {
    }

    public static void register(IEventBus bus) {
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
