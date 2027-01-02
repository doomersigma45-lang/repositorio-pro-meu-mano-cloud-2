package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.bounty.BountyShip;
import com.netheritesupremo.ufo.EagleRiverAlien;
import com.netheritesupremo.ufo.Mothman;
import com.netheritesupremo.ufo.Ufo;
import com.netheritesupremo.ufo.UfoContent;
import com.netheritesupremo.ufo.VoronezhAlien;
import com.netheritesupremo.ufo.VoronezhRobot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Renderers do sistema de OVNIs (1.97.0): usam os modelos JSON (pasta parasite_models) com uma textura e brilho. */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class UfoRenderers {
    private UfoRenderers() {
    }

    /** Renderer generico de um modelo JSON, textura unica + camada de brilho. */
    public static class CreatureRenderer<T extends Mob> extends MobRenderer<T, ParasiteModel<T>> {
        private final ResourceLocation tex;
        private final float size;

        public CreatureRenderer(EntityRendererProvider.Context ctx, String name) {
            super(ctx, new ParasiteModel<T>(ctx.bakeLayer(ParasiteModel.layer(name)), ParasiteModel.spec(name)),
                    ParasiteModel.spec(name).shadow * ParasiteModel.spec(name).scale);
            this.size = ParasiteModel.spec(name).scale;
            this.tex = new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/pm_" + name + ".png");
            final ResourceLocation glow = new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/pm_" + name + "_glow.png");
            this.addLayer(new EyesLayer<T, ParasiteModel<T>>(this) {
                @Override
                public RenderType renderType() {
                    return RenderType.eyes(glow);
                }
            });
        }

        @Override
        public void render(T entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
            if (entity instanceof BountyShip && net.minecraft.client.Minecraft.getInstance().options.getCameraType().isFirstPerson()
                    && entity.hasPassenger(net.minecraft.client.Minecraft.getInstance().player)) {
                return;
            }
            super.render(entity, yaw, partialTick, pose, buffer, light);
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return this.tex;
        }

        @Override
        protected void scale(T entity, PoseStack pose, float partialTick) {
            float s = this.size;
            if (entity instanceof Mothman m) {
                s *= m.isTall() ? 0.97F : 0.87F;
            }
            pose.scale(s, s, s);
            if (entity instanceof Ufo) {
                pose.translate(0.0D, Mth.sin((entity.tickCount + partialTick) * 0.08F) * 0.12D, 0.0D);
            }
        }
    }

    /** A nave escolhe o modelo pelo formato (disco, oval, organica, esfera). */
    public static class UfoRenderer extends EntityRenderer<Ufo> {
        private static final String[] NAMES = {"ufo_disc", "ufo_oval", "ufo_organic", "ufo_sphere"};
        private final List<CreatureRenderer<Ufo>> inner = new ArrayList<>();

        public UfoRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            for (String n : NAMES) {
                this.inner.add(new CreatureRenderer<Ufo>(ctx, n));
            }
        }

        private CreatureRenderer<Ufo> pick(Ufo ufo) {
            return this.inner.get(Mth.clamp(ufo.getVariant(), 0, NAMES.length - 1));
        }

        @Override
        public void render(Ufo ufo, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
            this.pick(ufo).render(ufo, yaw, partialTick, pose, buffer, light);
        }

        @Override
        public ResourceLocation getTextureLocation(Ufo ufo) {
            return this.pick(ufo).getTextureLocation(ufo);
        }
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(UfoContent.UFO.get(), UfoRenderer::new);
        event.registerEntityRenderer(UfoContent.EAGLE_RIVER_ALIEN.get(), ctx -> new CreatureRenderer<EagleRiverAlien>(ctx, "eagle_river_alien"));
        event.registerEntityRenderer(UfoContent.VORONEZH_ALIEN.get(), ctx -> new CreatureRenderer<VoronezhAlien>(ctx, "voronezh_alien"));
        event.registerEntityRenderer(UfoContent.VORONEZH_ROBOT.get(), ctx -> new CreatureRenderer<VoronezhRobot>(ctx, "voronezh_robot"));
        event.registerEntityRenderer(UfoContent.MOTHMAN.get(), ctx -> new CreatureRenderer<Mothman>(ctx, "mothman"));
    }
}
