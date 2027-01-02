package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.bounty.BountyContent;
import com.netheritesupremo.bounty.BountyHunter;
import com.netheritesupremo.bounty.BountyShip;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Renderers dos Bounty Hunters (1.98.0): modelos JSON (pasta parasite_models); o laser e so rastro de particulas. */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BountyRenderers {
    private BountyRenderers() {
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(BountyContent.HUNTER.get(), ctx -> new UfoRenderers.CreatureRenderer<BountyHunter>(ctx, "bounty_hunter"));
        event.registerEntityRenderer(BountyContent.SHIP.get(), ctx -> new UfoRenderers.CreatureRenderer<BountyShip>(ctx, "bounty_ship"));
        event.registerEntityRenderer(BountyContent.LASER.get(), NoopRenderer::new);
    }
}
