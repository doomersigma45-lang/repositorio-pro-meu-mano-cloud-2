package com.netheritesupremo.cyclops;

import com.netheritesupremo.registry.ModItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.phys.Vec3;

/**
 * Esqueleto Ciclope Gladiador: mesmo corpo e textura do ciclope, mas com 7 blocos, 706 de vida, ombreiras de ferro, machado de ferro,
 * escudo (bloqueia ataques de frente), peitoral de ferro e capacete de spectrite (a armadura conta, mas nao e desenhada).
 * Nao tem medo de nada (sol, luz e fogo) e tambem vira pedra apos 15 s no sol.
 */
public class CyclopsGladiator extends CyclopsSkeleton {
    public int blockAnim;
    private int blockCooldown;

    public CyclopsGladiator(EntityType<? extends CyclopsGladiator> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.SPECTRITE_HELMET.get()));
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setDropChance(slot, 0.0F);
        }
    }

    public static AttributeSupplier.Builder createGladiatorAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 706.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D) // +8 do machado de ferro = 18
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Override
    public boolean isScared() {
        return false;
    }

    @Override
    protected boolean canBurn() {
        return false;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.blockAnim > 0) {
            this.blockAnim--;
        }
        if (this.blockCooldown > 0) {
            this.blockCooldown--;
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && this.blockCooldown <= 0 && !source.is(DamageTypeTags.BYPASSES_SHIELD)
                && source.getDirectEntity() != null && source.getSourcePosition() != null) {
            Vec3 from = source.getSourcePosition();
            Vec3 dir = new Vec3(from.x - this.getX(), 0.0D, from.z - this.getZ());
            Vec3 look = this.getViewVector(1.0F);
            Vec3 flat = new Vec3(look.x, 0.0D, look.z);
            if (dir.lengthSqr() > 1.0E-4D && flat.lengthSqr() > 1.0E-4D && dir.normalize().dot(flat.normalize()) > 0.2D
                    && this.random.nextFloat() < 0.75F) {
                this.blockAnim = 12;
                this.blockCooldown = 6;
                this.level().broadcastEntityEvent(this, (byte) 29); // som de escudo
                this.level().broadcastEntityEvent(this, (byte) 5);
                if (source.getDirectEntity() instanceof LivingEntity attacker) {
                    attacker.knockback(0.6D, this.getX() - attacker.getX(), this.getZ() - attacker.getZ());
                }
                return false;
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 5) {
            this.blockAnim = 12;
        } else {
            super.handleEntityEvent(id);
        }
    }
}
