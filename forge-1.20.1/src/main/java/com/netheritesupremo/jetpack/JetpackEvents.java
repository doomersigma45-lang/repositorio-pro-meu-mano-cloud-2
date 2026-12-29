package com.netheritesupremo.jetpack;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.coven.Coven;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Jetpack: voo igual ao do criativo (um pouco mais lento) com particulas de fogo. */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID)
public final class JetpackEvents {
    private static final String TAG = "NSJetpack";
    private static final float FLY_SPEED = 0.04F; // criativo = 0.05

    private JetpackEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }
        Player player = event.player;
        boolean wearing = player.getItemBySlot(EquipmentSlot.CHEST).is(Coven.JETPACK.get());
        boolean tagged = player.getPersistentData().getBoolean(TAG);
        if (player.isCreative() || player.isSpectator()) {
            if (tagged) {
                player.getPersistentData().remove(TAG);
            }
            return;
        }
        if (wearing) {
            if (!player.getAbilities().mayfly || player.getAbilities().getFlyingSpeed() != FLY_SPEED) {
                player.getAbilities().mayfly = true;
                player.getAbilities().setFlyingSpeed(FLY_SPEED);
                player.onUpdateAbilities();
            }
            player.getPersistentData().putBoolean(TAG, true);
            if (player.getAbilities().flying && player.level() instanceof ServerLevel level) {
                double yaw = Math.toRadians(player.yBodyRot);
                double bx = player.getX() + Math.sin(yaw) * 0.4D;
                double bz = player.getZ() - Math.cos(yaw) * 0.4D;
                double sx = Math.cos(yaw) * 0.17D;
                double sz = Math.sin(yaw) * 0.17D;
                double by = player.getY(0.5D);
                for (int side = -1; side <= 1; side += 2) {
                    level.sendParticles(ParticleTypes.FLAME, bx + sx * side, by, bz + sz * side, 0, 0.0D, -1.0D, 0.0D, 0.12D);
                    level.sendParticles(ParticleTypes.FLAME, bx + sx * side, by, bz + sz * side, 0, 0.02D, -1.0D, 0.0D, 0.18D);
                }
                if (player.tickCount % 2 == 0) {
                    level.sendParticles(ParticleTypes.SMOKE, bx, by - 0.1D, bz, 1, 0.1D, 0.1D, 0.1D, 0.0D);
                }
                if (player.tickCount % 40 == 0) {
                    player.getItemBySlot(EquipmentSlot.CHEST).hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.CHEST));
                }
            }
        } else if (tagged) {
            player.getPersistentData().remove(TAG);
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.getAbilities().setFlyingSpeed(0.05F);
            player.onUpdateAbilities();
        }
    }
}
