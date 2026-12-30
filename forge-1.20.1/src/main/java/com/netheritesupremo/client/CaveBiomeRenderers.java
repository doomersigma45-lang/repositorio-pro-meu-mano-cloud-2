package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.CaveBiomes;
import com.netheritesupremo.cavebiome.CaveHorror;
import com.netheritesupremo.cavebiome.DiamondGolem;
import com.netheritesupremo.cavebiome.LemonCreature;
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
}
