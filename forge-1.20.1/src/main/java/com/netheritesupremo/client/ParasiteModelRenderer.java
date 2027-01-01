package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.parasite.ParasiteBurster;
import com.netheritesupremo.registry.ModEntities;
import java.util.function.Supplier;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Renderer dos parasitas com modelo proprio (1.96.0): textura por fase e olhos brilhantes. */
public class ParasiteModelRenderer<T extends Mob> extends MobRenderer<T, ParasiteModel<T>> {
    private final ResourceLocation[] tex = new ResourceLocation[3];
    private final float size;

    public ParasiteModelRenderer(EntityRendererProvider.Context ctx, String name) {
        super(ctx, new ParasiteModel<T>(ctx.bakeLayer(ParasiteModel.layer(name)), ParasiteModel.spec(name)),
                ParasiteModel.spec(name).shadow * ParasiteModel.spec(name).scale);
        this.size = ParasiteModel.spec(name).scale;
        this.tex[0] = new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/pm_" + name + ".png");
        this.tex[1] = new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/pm_" + name + "_2.png");
        this.tex[2] = new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/pm_" + name + "_3.png");
        final ResourceLocation glow = new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/pm_" + name + "_glow.png");
        this.addLayer(new EyesLayer<T, ParasiteModel<T>>(this) {
            @Override
            public RenderType renderType() {
                return RenderType.eyes(glow);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.tex[Math.max(0, Math.min(2, ParasiteRenderers.phase(entity) - 1))];
    }

    @Override
    protected void scale(T entity, PoseStack pose, float partialTick) {
        pose.scale(this.size, this.size, this.size);
        int phase = ParasiteRenderers.phase(entity);
        if (phase >= 2) {
            float pulse = Mth.sin((entity.tickCount + partialTick) * 0.18F + entity.getId()) * (phase >= 3 ? 0.03F : 0.015F);
            pose.scale(1.0F + pulse, 1.0F - pulse * 0.5F, 1.0F + pulse);
        }
        float swell = 0.0F;
        if (entity instanceof Creeper creeper) {
            swell = creeper.getSwelling(partialTick);
        } else if (entity instanceof ParasiteBurster burster) {
            swell = burster.getSwelling(partialTick);
        }
        if (swell > 0.0F) {
            float g = 1.0F + Mth.sin(swell * 100.0F) * swell * 0.01F;
            float f = Mth.clamp(swell, 0.0F, 1.0F);
            f *= f;
            f *= f;
            pose.scale((1.0F + f * 0.4F) * g, (1.0F + f * 0.1F) / g, (1.0F + f * 0.4F) * g);
        }
    }

    private static <E extends Mob> void model(EntityRenderersEvent.RegisterRenderers event, Supplier<EntityType<E>> type, String name) {
        event.registerEntityRenderer(type.get(), ctx -> new ParasiteModelRenderer<E>(ctx, name));
    }

    /** Liga os renderers de todos os parasitas que usam modelo proprio. */
    public static void registerAll(EntityRenderersEvent.RegisterRenderers event) {
        model(event, ModEntities.PARASITE_WORM, "worm");
        model(event, ModEntities.PARASITE_COW, "cow");
        model(event, ModEntities.PARASITE_PIG, "pig");
        model(event, ModEntities.PARASITE_CHICKEN, "chicken");
        model(event, ModEntities.PARASITE_ZOMBIE, "zombie");
        model(event, ModEntities.PARASITE_SKELETON, "skeleton");
        model(event, ModEntities.PARASITE_CREEPER, "creeper");
        model(event, ModEntities.PARASITE_SPIDER, "spider");
        model(event, ModEntities.PARASITE_ENDERMAN, "enderman");
        model(event, ModEntities.PARASITE_WARDEN, "warden");
        model(event, ModEntities.PARASITE_CHIMERA, "chimera");
        model(event, ModEntities.PARASITE_AMALGAM, "amalgam");
        model(event, ModEntities.PARASITE_ABOMINATION, "abomination");
        model(event, ModEntities.PARASITE_SQUID, "squid");
        model(event, ModEntities.PARASITE_GLOW_SQUID, "glow_squid");
        model(event, ModEntities.PARASITE_WITCH, "witch");
        model(event, ModEntities.PARASITE_SILVERFISH, "silverfish");
        model(event, ModEntities.PARASITE_BURSTER, "burster");
        model(event, ModEntities.PARASITE_VILLAGER, "villager");
        model(event, ModEntities.PARASITE_WANDERING_TRADER, "wandering_trader");
        model(event, ModEntities.PARASITE_SHEEP, "sheep");
        model(event, ModEntities.PARASITE_WOLF, "wolf");
        model(event, ModEntities.PARASITE_STRONGEST_ZOMBIE, "strongest_zombie");
        model(event, ModEntities.PARASITE_WITHER, "wither");
        model(event, ModEntities.PARASITE_IRON_GOLEM, "iron_golem");
        model(event, ModEntities.PARASITE_NETHERITE_GOLEM, "netherite_golem");
    }
}
