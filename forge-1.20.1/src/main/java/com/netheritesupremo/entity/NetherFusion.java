package com.netheritesupremo.entity;

import com.netheritesupremo.registry.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Nether Fusion: fusao dos Cavaleiros de Netherite com os Netherbots (sem corpo de player). Voa, solta lasers e tem o
 * totem do Netherbot (revive uma vez, mais forte), e empunha uma espada: invoca Cavaleiros de Netherite para ajuda-lo.
 * Dropa blocos de ferro, de netherite e de redstone.
 */
public class NetherFusion extends Netherbot {
    private static final String MINION_TAG = "netheritesupremo_fusion_knight";
    private int knightCooldown = 200;

    public NetherFusion(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 800;
    }

    public static AttributeSupplier.Builder createFusionAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D)
                .add(Attributes.ATTACK_DAMAGE, 50.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FLYING_SPEED, 0.8D)
                .add(Attributes.ARMOR, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    public float getLaserDamage() {
        return super.getLaserDamage() * 1.4F;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel level) || this.isNoAi()) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        if (this.knightCooldown > 0) {
            this.knightCooldown--;
            return;
        }
        this.knightCooldown = 500;
        int alive = level.getEntitiesOfClass(NetheriteKnight.class, this.getBoundingBox().inflate(48.0D), k -> k.getTags().contains(MINION_TAG)).size();
        for (int i = 0; i < 2 && alive + i < 4; i++) {
            NetheriteKnight knight = ModEntities.NETHERITE_KNIGHT.get().create(level);
            if (knight != null) {
                knight.moveTo(this.getX() + (this.random.nextDouble() - 0.5D) * 6.0D, this.getY(), this.getZ() + (this.random.nextDouble() - 0.5D) * 6.0D,
                        this.random.nextFloat() * 360.0F, 0.0F);
                knight.addTag(MINION_TAG);
                knight.setTarget(target);
                level.addFreshEntity(knight);
            }
        }
    }
}
