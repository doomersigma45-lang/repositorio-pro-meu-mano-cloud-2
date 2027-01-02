package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.bounty.BountyShip;
import com.netheritesupremo.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Pilotando a nave dos Bounty Hunters: botao esquerdo = laser, botao direito = missil. */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class BountyControls {
    private BountyControls() {
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !(player.getVehicle() instanceof BountyShip ship) || ship.getControllingPassenger() != player) {
            return;
        }
        if (event.isAttack()) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.ShipFirePacket(false));
        } else if (event.isUseItem()) {
            ModNetwork.CHANNEL.sendToServer(new ModNetwork.ShipFirePacket(true));
        } else {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
    }
}
