package com.netheritesupremo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonChargePlayerPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Segunda forma do Ender Dragon: com metade da vida (ou menos) ele recupera parte da vida, passa a dar 2,5x mais dano,
 * investe contra o jogador e solta varias bolas de fogo do dragao.
 */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID)
public final class DragonSecondForm {
    public static final String TAG = "NsDragonSecondForm";

    private DragonSecondForm() {
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof EnderDragon dragon) || dragon.level().isClientSide || !(dragon.level() instanceof ServerLevel level)) {
            return;
        }
        CompoundTag data = dragon.getPersistentData();
        if (!data.getBoolean(TAG)) {
            if (dragon.getHealth() > 0.0F && dragon.getHealth() <= dragon.getMaxHealth() * 0.5F) {
                data.putBoolean(TAG, true);
                dragon.heal(dragon.getMaxHealth() * 0.25F);
                level.playSound(null, dragon.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 10.0F, 0.6F);
                for (ServerPlayer p : level.players()) {
                    p.displayClientMessage(Component.translatable("message.netheritesupremo.dragon_second_form"), false);
                }
            }
            return;
        }
        if (dragon.getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.DYING) {
            return;
        }
        ServerPlayer target = null;
        double best = 120.0D * 120.0D;
        for (ServerPlayer p : level.players()) {
            double d = p.distanceToSqr(dragon);
            if (d < best && !p.isCreative() && !p.isSpectator()) {
                best = d;
                target = p;
            }
        }
        if (target == null) {
            return;
        }
        if (dragon.tickCount % 220 == 0) { // avanca no jogador
            dragon.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
            DragonChargePlayerPhase phase = dragon.getPhaseManager().getPhase(EnderDragonPhase.CHARGING_PLAYER);
            phase.setTarget(target.position());
        }
        if (dragon.tickCount % 60 == 0 && best < 90.0D * 90.0D) { // varios projeteis
            for (int i = 0; i < 5; i++) {
                double dx = target.getX() - dragon.head.getX() + (dragon.getRandom().nextDouble() - 0.5D) * 8.0D;
                double dy = target.getY(0.5D) - dragon.head.getY(0.5D);
                double dz = target.getZ() - dragon.head.getZ() + (dragon.getRandom().nextDouble() - 0.5D) * 8.0D;
                DragonFireball fb = new DragonFireball(level, dragon, dx, dy, dz);
                fb.moveTo(dragon.head.getX(), dragon.head.getY(0.5D), dragon.head.getZ(), 0.0F, 0.0F);
                level.addFreshEntity(fb);
            }
            level.playSound(null, dragon.blockPosition(), SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.HOSTILE, 8.0F, 1.0F);
        }
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof EnderDragon dragon && dragon.getPersistentData().getBoolean(TAG)) {
            event.setAmount(event.getAmount() * 2.5F);
        }
    }
}
