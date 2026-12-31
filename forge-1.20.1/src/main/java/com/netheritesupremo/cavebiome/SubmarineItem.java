package com.netheritesupremo.cavebiome;

import net.minecraft.core.Direction;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Coloca um submarino onde o jogador olha (agua ou chao). */
public class SubmarineItem extends Item {
    public SubmarineItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            Submarine sub = CaveBiomes.SUBMARINE.get().create(level);
            if (sub == null) {
                return InteractionResultHolder.fail(stack);
            }
            Direction face = hit.getDirection();
            Vec3 pos = hit.getLocation().add(face.getStepX() * 0.9D, face.getStepY() * 0.9D, face.getStepZ() * 0.9D);
            sub.moveTo(pos.x, pos.y, pos.z, player.getYRot(), 0.0F);
            if (!level.noCollision(sub)) {
                sub.discard();
                return InteractionResultHolder.fail(stack);
            }
            level.addFreshEntity(sub);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
