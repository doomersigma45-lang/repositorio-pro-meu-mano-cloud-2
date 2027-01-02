package com.netheritesupremo.network;

import com.netheritesupremo.CoreEvents;
import com.netheritesupremo.NetheriteSupremo;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(NetheriteSupremo.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, PhasePacket.class, PhasePacket::encode, PhasePacket::decode, PhasePacket::handle);
        CHANNEL.registerMessage(1, PortalPacket.class, PortalPacket::encode, PortalPacket::decode, PortalPacket::handle);
        CHANNEL.registerMessage(2, MissilePacket.class, MissilePacket::encode, MissilePacket::decode, MissilePacket::handle);
        CHANNEL.registerMessage(3, ShipFirePacket.class, ShipFirePacket::encode, ShipFirePacket::decode, ShipFirePacket::handle);
    }

    /** Cliente -> servidor: botao esquerdo do mouse enquanto pilota o submarino (dispara um missil). */
    public record MissilePacket() {
        static void encode(MissilePacket p, FriendlyByteBuf buf) {
        }

        static MissilePacket decode(FriendlyByteBuf buf) {
            return new MissilePacket();
        }

        static void handle(MissilePacket p, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null && player.getVehicle() instanceof com.netheritesupremo.cavebiome.Submarine sub
                        && sub.getControllingPassenger() == player) {
                    sub.fireMissile(player);
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** Cliente -> servidor: piloto da nave dos Bounty Hunters (botao esquerdo = laser, direito = missil). */
    public record ShipFirePacket(boolean missile) {
        static void encode(ShipFirePacket p, FriendlyByteBuf buf) {
            buf.writeBoolean(p.missile);
        }

        static ShipFirePacket decode(FriendlyByteBuf buf) {
            return new ShipFirePacket(buf.readBoolean());
        }

        static void handle(ShipFirePacket p, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null && player.getVehicle() instanceof com.netheritesupremo.bounty.BountyShip ship
                        && ship.getControllingPassenger() == player && !ship.isDisabled()) {
                    if (p.missile) {
                        ship.fireMissile(player);
                    } else {
                        ship.fireLaser(player);
                    }
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** Cliente -> servidor: tecla K (liga/desliga atravessar paredes). */
    public record PhasePacket(boolean enabled) {
        static void encode(PhasePacket p, FriendlyByteBuf buf) {
            buf.writeBoolean(p.enabled);
        }

        static PhasePacket decode(FriendlyByteBuf buf) {
            return new PhasePacket(buf.readBoolean());
        }

        static void handle(PhasePacket p, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    player.getPersistentData().putBoolean(CoreEvents.TOGGLE, p.enabled && CoreEvents.holdsCore(player));
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** Cliente -> servidor: tecla R. action 0 = abrir portal; 1 / -1 = proxima / anterior dimensao (scroll). */
    public record PortalPacket(int action) {
        static void encode(PortalPacket p, FriendlyByteBuf buf) {
            buf.writeInt(p.action);
        }

        static PortalPacket decode(FriendlyByteBuf buf) {
            return new PortalPacket(buf.readInt());
        }

        static void handle(PortalPacket p, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null || !com.netheritesupremo.DragonEyePortals.canUse(player)) {
                    return;
                }
                if (p.action == 0) {
                    com.netheritesupremo.DragonEyePortals.open(player);
                } else {
                    com.netheritesupremo.DragonEyePortals.cycle(player, p.action);
                }
            });
            context.setPacketHandled(true);
        }
    }
}
