package com.netheritesupremo.tribe;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Cajado da Tribo: botao direito regenera a vida de voce, dos jogadores proximos e dos seus pets (recarga de 15 s). */
public class TribeStaffItem extends Item {
    public TribeStaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            for (LivingEntity t : sl.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10.0D), x -> x == player
                    || x instanceof Player || (x instanceof TamableAnimal pet && pet.isOwnedBy(player)))) {
                t.heal(20.0F);
                t.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, t.getX(), t.getY(1.0D), t.getZ(), 12, 0.5D, 0.8D, 0.5D, 0.0D);
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            player.getCooldowns().addCooldown(this, 300);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
