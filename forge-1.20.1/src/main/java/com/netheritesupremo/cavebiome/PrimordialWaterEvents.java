package com.netheritesupremo.cavebiome;

import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Agua primordial (1.97.0): no Forge 1.20.1 "estar na agua" depende do tipo de fluido, entao a agua primordial nao tinha som nem bolhas.
 * Aqui: so o JOGADOR sofre com o oxigenio (as bolhas da barra + afogamento); os outros mobs respiram normalmente la.
 * Tambem toca splash/nado/ambiente submerso e solta bolhas (sons e particulas vanilla).
 */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID)
public final class PrimordialWaterEvents {
    private static final String IN_TAG = "NsPrimBody";
    private static final String EYE_TAG = "NsPrimEye";

    private PrimordialWaterEvents() {
    }

    /** Mobs (tudo que nao e jogador) nao perdem ar na agua primordial: o ar e reposto antes do calculo de afogamento. */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e instanceof Player) && !e.level().isClientSide && e.getAirSupply() < e.getMaxAirSupply()
                && e.getEyeInFluidType() == CaveFluids.PRIMORDIAL_WATER.type.get()) {
            e.setAirSupply(e.getMaxAirSupply());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)) {
            return;
        }
        ServerLevel level = p.serverLevel();
        boolean body = level.getFluidState(BlockPos.containing(p.getX(), p.getY() + 0.4D, p.getZ())).getType()
                .isSame(CaveFluids.PRIMORDIAL_WATER.source.get());
        boolean eyes = p.getEyeInFluidType() == CaveFluids.PRIMORDIAL_WATER.type.get();
        CompoundTag d = p.getPersistentData();
        boolean wasBody = d.getBoolean(IN_TAG);
        boolean wasEyes = d.getBoolean(EYE_TAG);
        if (!body && !wasBody && !eyes && !wasEyes) {
            return;
        }
        if (body != wasBody) {
            d.putBoolean(IN_TAG, body);
            if (body) {
                level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_SPLASH, SoundSource.PLAYERS, 0.8F, 0.9F + p.getRandom().nextFloat() * 0.2F);
                level.sendParticles(ParticleTypes.SPLASH, p.getX(), p.getY() + 0.6D, p.getZ(), 24, 0.35D, 0.1D, 0.35D, 0.2D);
            }
        }
        if (eyes != wasEyes) {
            d.putBoolean(EYE_TAG, eyes);
            p.playNotifySound(eyes ? SoundEvents.AMBIENT_UNDERWATER_ENTER : SoundEvents.AMBIENT_UNDERWATER_EXIT, SoundSource.AMBIENT, 1.0F, 1.0F);
        }
        if (!body) {
            return;
        }
        boolean moving = p.getDeltaMovement().horizontalDistanceSqr() > 0.0009D || Math.abs(p.getDeltaMovement().y) > 0.03D;
        if (moving && p.tickCount % 24 == 0) {
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_SWIM, SoundSource.PLAYERS, 0.45F, 0.9F + p.getRandom().nextFloat() * 0.2F);
        }
        if (eyes) {
            if (moving && p.tickCount % 3 == 0) {
                level.sendParticles(ParticleTypes.BUBBLE, p.getX(), p.getEyeY() - 0.2D, p.getZ(), 2, 0.25D, 0.2D, 0.25D, 0.02D);
            }
            if (p.getRandom().nextInt(120) == 0) {
                p.playNotifySound(SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS, SoundSource.AMBIENT, 0.8F, 1.0F);
            }
        }
    }
}
