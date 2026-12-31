package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.CaveBiomes;
import com.netheritesupremo.cavebiome.CaveHorror;
import com.netheritesupremo.cavebiome.DiamondGolem;
import com.netheritesupremo.cavebiome.LemonCreature;
import com.netheritesupremo.cavebiome.LemonFish;
import com.netheritesupremo.cavebiome.LimeMonster;
import com.netheritesupremo.cavebiome.Omnidens;
import com.netheritesupremo.cavebiome.Submarine;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CaveBiomeRenderers {
    private CaveBiomeRenderers() {
    }

    @SubscribeEvent
    public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CaveHorrorModel.LAYER, CaveHorrorModel::createLayer);
        event.registerLayerDefinition(LemonCreatureModel.LAYER, LemonCreatureModel::createLayer);
        event.registerLayerDefinition(DiamondGolemModel.LAYER, DiamondGolemModel::createLayer);
        event.registerLayerDefinition(LimeMonsterModel.LAYER, LimeMonsterModel::createLayer);
        event.registerLayerDefinition(LemonFishModel.LAYER, LemonFishModel::createLayer);
        event.registerLayerDefinition(OmnidensModel.LAYER, OmnidensModel::createLayer);
        event.registerLayerDefinition(SubmarineModel.LAYER, SubmarineModel::createLayer);
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CaveBiomes.CAVE_DWELLER.get(), ctx -> new HorrorRenderer(ctx));
        event.registerEntityRenderer(CaveBiomes.FACELESS.get(), ctx -> new HorrorRenderer(ctx));
        event.registerEntityRenderer(CaveBiomes.LEMON_CREATURE.get(), ctx -> new MobRenderer<LemonCreature, LemonCreatureModel>(ctx,
                new LemonCreatureModel(ctx.bakeLayer(LemonCreatureModel.LAYER)), 0.4F) {
            @Override
            public ResourceLocation getTextureLocation(LemonCreature entity) {
                return new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/lemon_creature.png");
            }

            @Override
            protected void scale(LemonCreature entity, PoseStack pose, float partialTick) {
                pose.scale(1.1F, 1.1F, 1.1F);
            }
        });
        event.registerEntityRenderer(CaveBiomes.LIME_MONSTER.get(), ctx -> new LimeRenderer(ctx));
        event.registerEntityRenderer(CaveBiomes.LEMON_MONSTER.get(), ctx -> new LimeRenderer(ctx));
        event.registerEntityRenderer(CaveBiomes.LEMON_FISH.get(), ctx -> new FishRenderer(ctx));
        event.registerEntityRenderer(CaveBiomes.LIME_FISH.get(), ctx -> new FishRenderer(ctx));
        event.registerEntityRenderer(CaveBiomes.OMNIDENS.get(), ctx -> new MobRenderer<Omnidens, OmnidensModel>(ctx,
                new OmnidensModel(ctx.bakeLayer(OmnidensModel.LAYER)), 0.5F) {
            @Override
            public ResourceLocation getTextureLocation(Omnidens entity) {
                return new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/omnidens.png");
            }

            @Override
            protected void scale(Omnidens entity, PoseStack pose, float partialTick) {
                pose.scale(1.4F, 1.4F, 1.4F);
            }
        });
        event.registerEntityRenderer(CaveBiomes.SUBMARINE.get(), ctx -> new MobRenderer<Submarine, SubmarineModel>(ctx,
                new SubmarineModel(ctx.bakeLayer(SubmarineModel.LAYER)), 1.0F) {
            {
                this.addLayer(new SubmarineGlowLayer(this));
            }

            @Override
            public ResourceLocation getTextureLocation(Submarine entity) {
                return new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/submarine.png");
            }

            @Override
            protected void scale(Submarine entity, PoseStack pose, float partialTick) {
                pose.scale(1.5F, 1.5F, 1.5F);
            }
        });
        event.registerEntityRenderer(CaveBiomes.SUBMARINE_MISSILE.get(), ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(ctx, 1.5F, true));
        event.registerEntityRenderer(CaveBiomes.DIAMOND_GOLEM.get(), ctx -> new MobRenderer<DiamondGolem, DiamondGolemModel>(ctx,
                new DiamondGolemModel(ctx.bakeLayer(DiamondGolemModel.LAYER)), 1.2F) {
            @Override
            public ResourceLocation getTextureLocation(DiamondGolem entity) {
                return new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/diamond_golem.png");
            }

            @Override
            protected void scale(DiamondGolem entity, PoseStack pose, float partialTick) {
                pose.scale(1.5F, 1.5F, 1.5F);
            }
        });
    }

    /** Cave Dweller e Sem Rosto usam o mesmo modelo, com textura e escala diferentes. */
    static class HorrorRenderer extends HumanoidMobRenderer<CaveHorror, CaveHorrorModel> {
        HorrorRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx) {
            super(ctx, new CaveHorrorModel(ctx.bakeLayer(CaveHorrorModel.LAYER)), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(CaveHorror entity) {
            return new ResourceLocation(NetheriteSupremo.MODID, entity.isDweller() ? "textures/entity/cave_dweller.png" : "textures/entity/faceless.png");
        }

        @Override
        protected void scale(CaveHorror entity, PoseStack pose, float partialTick) {
            float s = entity.isDweller() ? 1.25F : 1.5F;
            pose.scale(s, s, s);
        }
    }

    /** Lime Monster (verde) e Lemon Monster (amarelo): mesmo modelo, 3 blocos de altura. */
    static class LimeRenderer extends HumanoidMobRenderer<LimeMonster, LimeMonsterModel> {
        LimeRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx) {
            super(ctx, new LimeMonsterModel(ctx.bakeLayer(LimeMonsterModel.LAYER)), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(LimeMonster entity) {
            return new ResourceLocation(NetheriteSupremo.MODID, entity.isHybrid() ? "textures/entity/lemon_monster.png" : "textures/entity/lime_monster.png");
        }

        @Override
        protected void scale(LimeMonster entity, PoseStack pose, float partialTick) {
            pose.scale(1.45F, 1.45F, 1.45F);
        }
    }

    /** Peixe-limao e peixe-lima (gira o corpo como o bacalhau). */
    static class FishRenderer extends MobRenderer<LemonFish, LemonFishModel> {
        FishRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx) {
            super(ctx, new LemonFishModel(ctx.bakeLayer(LemonFishModel.LAYER)), 0.25F);
        }

        @Override
        public ResourceLocation getTextureLocation(LemonFish entity) {
            return new ResourceLocation(NetheriteSupremo.MODID, entity.isGreen() ? "textures/entity/lime_fish.png" : "textures/entity/lemon_fish.png");
        }

        @Override
        protected void setupRotations(LemonFish entity, PoseStack pose, float age, float yaw, float partialTick) {
            super.setupRotations(entity, pose, age, yaw, partialTick);
            pose.mulPose(Axis.YP.rotationDegrees(4.3F * net.minecraft.util.Mth.sin(0.6F * age)));
            if (!entity.isInWater()) {
                pose.translate(0.1F, 0.1F, -0.1F);
                pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            }
        }
    }
}
