package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.skeleton.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import com.netheritesupremo.parasite.ParasitePlayer;
import com.netheritesupremo.registry.ModEntities;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EndermiteRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.SpiderRenderer;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.ZombieVillagerRenderer;
import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.client.renderer.entity.WitherBossRenderer;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Renderers dos infectados: modelos de vanilla com textura de carne/osso e espinhos (jogador usa skin propria). */
public final class ParasiteRenderers {
    private static final ResourceLocation SPIKES = tex("parasite_spikes");

    private ParasiteRenderers() {
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/" + name + ".png");
    }

    /** Texturas das fases 1, 2 e 3. */
    private static ResourceLocation[] phases(String name) {
        return new ResourceLocation[] {tex(name), tex(name + "_2"), tex(name + "_3")};
    }

    /** Fase lida do efeito escondido que o servidor mantem no parasita (1 se nao houver). */
    static int phase(LivingEntity entity) {
        MobEffectInstance e = entity.getEffect(ModEffects.PARASITE_PHASE.get());
        return e == null ? 1 : Math.min(3, e.getAmplifier() + 2);
    }

    /**
     * Deformacao das fases: fase 2 magro e torto, fase 3 esticado, curvado e assimetrico. Cada criatura tem seu proprio
     * jeito torto (sorteado pelo id) e, na fase 3, o corpo pulsa como se algo se mexesse por dentro.
     */
    static void deform(PoseStack pose, int phase, LivingEntity e, float pt) {
        if (phase < 2) {
            pose.scale(0.93F, 1.03F, 0.93F);
            return;
        }
        int id = e.getId();
        float a = (Math.floorMod(id * 37, 11) - 5) / 5.0F;
        float b = (Math.floorMod(id * 53, 9) - 4) / 4.0F;
        float side = a >= 0.0F ? 1.0F : -1.0F;
        float pulse = net.minecraft.util.Mth.sin((e.tickCount + pt) * 0.18F + id) * (phase >= 3 ? 0.04F : 0.015F);
        if (phase == 2) {
            pose.scale(0.8F + 0.05F * a + pulse, 1.12F + 0.05F * b - pulse * 0.5F, 0.8F - 0.04F * a + pulse);
            pose.mulPose(Axis.ZP.rotationDegrees(6.0F * side + 3.0F * a));
            pose.mulPose(Axis.XP.rotationDegrees(5.0F));
        } else {
            pose.scale(0.66F + 0.08F * a + pulse, 1.28F + 0.08F * b - pulse, 0.64F - 0.06F * a + pulse);
            pose.mulPose(Axis.ZP.rotationDegrees(12.0F * side + 5.0F * a));
            pose.mulPose(Axis.XP.rotationDegrees(12.0F + 4.0F * b));
        }
    }

    private static <T extends LivingEntity, M extends EntityModel<T>> void spikes(LivingEntityRenderer<T, M> renderer,
            EntityRendererProvider.Context ctx, ModelLayerLocation layer) {
        renderer.addLayer(new ParasiteSpikesLayer<T, M>(renderer, ctx, layer, SPIKES));
        // tumores de carne (alem dos ossos expostos), desde a fase 1
        if (layer == ParasiteSpikesModel.HUMANOID) {
            renderer.addLayer(new ParasiteSpikesLayer<T, M>(renderer, ctx, ParasiteSpikesModel.TUMORS, SPIKES, 1));
        } else if (layer == ParasiteSpikesModel.CREEPER) {
            renderer.addLayer(new ParasiteSpikesLayer<T, M>(renderer, ctx, ParasiteSpikesModel.TUMORS_CREEPER, SPIKES, 1));
        } else if (layer == ParasiteSpikesModel.ENDER) {
            renderer.addLayer(new ParasiteSpikesLayer<T, M>(renderer, ctx, ParasiteSpikesModel.TUMORS_ENDER, SPIKES, 1));
        }
    }

    /** Aldeao parasita: modelo do Aldeao Zumbi, sem a roupa de profissao, com garras e olhos brilhantes. */
    private static ZombieVillagerRenderer villagerRenderer(EntityRendererProvider.Context ctx, ResourceLocation texture, float size) {
        ZombieVillagerRenderer r = new ZombieVillagerRenderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(ZombieVillager entity) {
                return texture;
            }

            @Override
            protected void scale(ZombieVillager entity, PoseStack pose, float partialTick) {
                super.scale(entity, pose, partialTick);
                pose.scale(size, size, size);
                deform(pose, phase(entity), entity, partialTick);
            }

            { // sem a roupa de profissao do Aldeao Zumbi
                this.layers.removeIf(l -> l instanceof VillagerProfessionLayer<?, ?>);
            }
        };
        r.addLayer(new ParasiteClawsLayer<ZombieVillager, ZombieVillagerModel<ZombieVillager>>(r, ctx));
        r.addLayer(new ParasiteMawLayer<ZombieVillager, ZombieVillagerModel<ZombieVillager>>(r, ctx));
        spikes(r, ctx, ParasiteSpikesModel.HUMANOID);
        r.addLayer(new EyesLayer<ZombieVillager, ZombieVillagerModel<ZombieVillager>>(r) {
            @Override
            public RenderType renderType() {
                return RenderType.eyes(ParasiteTextures.VILLAGER_EYES);
            }
        });
        return r;
    }

    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        // 1.96.0: modelos proprios (JSON) para quase todos os parasitas
        ParasiteModelRenderer.registerAll(event);
        event.registerEntityRenderer(ModEntities.PARASITE_CRAWLER.get(), ctx -> new ParasiteBeastRenderer<com.netheritesupremo.parasite.ParasiteCrawler>(ctx,
                new ParasiteBeastModels.Crawler<com.netheritesupremo.parasite.ParasiteCrawler>(ctx.bakeLayer(ParasiteBeastModels.CRAWLER)), 0.9F, ParasiteTextures.HYBRID_CRAWLER, 1.0F));
        event.registerEntityRenderer(ModEntities.PARASITE_HOUND.get(), ctx -> new ParasiteBeastRenderer<com.netheritesupremo.parasite.ParasiteHound>(ctx,
                new ParasiteBeastModels.Hound<com.netheritesupremo.parasite.ParasiteHound>(ctx.bakeLayer(ParasiteBeastModels.HOUND)), 0.5F, ParasiteTextures.HYBRID_HOUND, 1.0F) {
            @Override
            protected void scale(com.netheritesupremo.parasite.ParasiteHound hound, PoseStack pose, float partialTick) {
                super.scale(hound, pose, partialTick);
                float f = hound.getSwelling(partialTick); // infla antes de explodir, como o creeper
                float g = 1.0F + net.minecraft.util.Mth.sin(f * 100.0F) * f * 0.01F;
                f = net.minecraft.util.Mth.clamp(f, 0.0F, 1.0F);
                f *= f;
                f *= f;
                pose.scale((1.0F + f * 0.4F) * g, (1.0F + f * 0.1F) / g, (1.0F + f * 0.4F) * g);
            }
        });
        event.registerEntityRenderer(ModEntities.PARASITE_BROOD_MOTHER.get(), ctx -> new ParasiteBeastRenderer<com.netheritesupremo.parasite.ParasiteBroodMother>(ctx,
                new ParasiteBeastModels.Mother<com.netheritesupremo.parasite.ParasiteBroodMother>(ctx.bakeLayer(ParasiteBeastModels.MOTHER)), 1.6F, ParasiteTextures.HYBRID_MOTHER, 1.4F));
        event.<com.netheritesupremo.mob.Hunter>registerEntityRenderer(ModEntities.PARASITE_HUNTER.get(), ctx -> {
            PlayerRobotRenderer<com.netheritesupremo.mob.Hunter> r = new PlayerRobotRenderer<com.netheritesupremo.mob.Hunter>(ctx,
                    ParasiteTextures.HUNTER, 1.0F) {
                @Override
                protected void scale(com.netheritesupremo.mob.Hunter mob, PoseStack pose, float partialTick) {
                    super.scale(mob, pose, partialTick);
                    deform(pose, phase(mob), mob, partialTick);
                }
            };
            spikes(r, ctx, ParasiteSpikesModel.HUMANOID);
            return r;
        });
        event.registerEntityRenderer(ModEntities.PARASITE_METEOR.get(),
                ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<com.netheritesupremo.parasite.ParasiteMeteor>(ctx, 4.0F, true));
        event.registerEntityRenderer(ModEntities.PARASITE_TOTEM.get(),
                ctx -> new AirborneRenderer(ctx, AirborneRenderer.TOTEM_LAYER, tex("parasite_totem"), 0.9F));
        event.registerEntityRenderer(ModEntities.PARASITE_BLOOM.get(),
                ctx -> new AirborneRenderer(ctx, AirborneRenderer.BLOOM_LAYER, tex("parasite_bloom"), 0.8F));
        event.registerEntityRenderer(ModEntities.PARASITE_PLAYER.get(), ctx -> {
            PlayerRobotRenderer<ParasitePlayer> r = new PlayerRobotRenderer<ParasitePlayer>(ctx, tex("parasite_player"), 1.0F);
            // armadura visivel (a do equipamento por fase)
            r.addLayer(new HumanoidArmorLayer<ParasitePlayer, PlayerModel<ParasitePlayer>, HumanoidModel<ParasitePlayer>>(r,
                    new HumanoidModel<ParasitePlayer>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                    new HumanoidModel<ParasitePlayer>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), ctx.getModelManager()));
            return r;
        });
    }
}
