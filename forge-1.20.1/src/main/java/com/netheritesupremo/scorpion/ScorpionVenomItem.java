package com.netheritesupremo.scorpion;

import com.netheritesupremo.skeleton.ModEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Frasco de Veneno de Escorpiao: botao direito em um alvo aplica o veneno (infinito, so sai com leite ou morte). */
public class ScorpionVenomItem extends Item {
    public ScorpionVenomItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!player.level().isClientSide) {
            target.addEffect(new MobEffectInstance(ModEffects.SCORPION_VENOM.get(), MobEffectInstance.INFINITE_DURATION, 0));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
}
