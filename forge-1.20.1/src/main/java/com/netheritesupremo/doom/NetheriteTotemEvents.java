package com.netheritesupremo.doom;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.coven.Coven;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Totem de Netherite: como o Totem da Imortalidade, na mao principal ou secundaria, mas devolve a vida toda, da +40 HP
 * (Absorcao X) e efeitos bem mais fortes (Forca, Velocidade, Regeneracao IV, etc.). Nao salva de /kill nem do void.
 */
@Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID)
public final class NetheriteTotemEvents {
    private NetheriteTotemEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        ItemStack totem = ItemStack.EMPTY;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (held.is(Coven.NETHERITE_TOTEM.get())) {
                totem = held;
                break;
            }
        }
        if (totem.isEmpty()) {
            return;
        }
        totem.shrink(1);
        event.setCanceled(true);
        player.setHealth(player.getMaxHealth());
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1200, 3));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 4));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600, 0));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1800, 9)); // +40 HP (4 por nivel)
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 2));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 3600, 0));
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 200, 0));
        player.setAbsorptionAmount(40.0F);
        player.getFoodData().setFoodLevel(20);
        player.invulnerableTime = 60;
        level.broadcastEntityEvent(player, (byte) 35);
    }
}
