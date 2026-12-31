package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.Submarine;
import com.netheritesupremo.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Botao esquerdo do mouse no submarino = missil. */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SubmarineControls {
    private SubmarineControls() {
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.getVehicle() instanceof Submarine sub && sub.getControllingPassenger() == player) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.MissilePacket());
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }
}
