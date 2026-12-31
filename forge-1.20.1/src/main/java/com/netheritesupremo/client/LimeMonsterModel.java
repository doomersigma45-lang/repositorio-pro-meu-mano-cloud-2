package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.LimeMonster;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Lime Monster / Lemon Monster: esqueletico, 3 blocos de altura, bracos retorcidos (gerado por tools/gerar_oceano_modelos.py; IA). 64x64. */
public class LimeMonsterModel extends HumanoidModel<LimeMonster> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "lime_monster"), "main");

    public LimeMonsterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 9.0F, 9.0F).texOffs(48, 39).addBox(-0.5F, -11.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_hat = p.addOrReplaceChild("hat", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_body = p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(36, 0).addBox(-3.5F, 0.0F, -2.0F, 7.0F, 12.0F, 4.0F).texOffs(48, 18).addBox(-2.5F, 1.0F, -2.4F, 5.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_right_arm = p.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(32, 18).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.1F));
        PartDefinition v_rfore = v_right_arm.addOrReplaceChild("rfore", CubeListBuilder.create().texOffs(16, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F).texOffs(0, 39).addBox(-1.5F, 3.0F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.7F, 0.6F, -0.3F));
        PartDefinition v_rhand = v_rfore.addOrReplaceChild("rhand", CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F).texOffs(12, 39).addBox(-1.5F, 4.0F, -1.5F, 1.0F, 3.0F, 1.0F).texOffs(16, 39).addBox(0.0F, 4.0F, -1.5F, 1.0F, 3.0F, 1.0F).texOffs(20, 39).addBox(-0.5F, 4.0F, 0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.6F, -0.9F, 0.5F));
        PartDefinition v_left_arm = p.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 18).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.1F));
        PartDefinition v_lfore = v_left_arm.addOrReplaceChild("lfore", CubeListBuilder.create().texOffs(24, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F).texOffs(24, 39).addBox(-1.5F, 3.0F, -1.5F, 3.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.4F, -0.7F, 0.4F));
        PartDefinition v_lhand = v_lfore.addOrReplaceChild("lhand", CubeListBuilder.create().texOffs(12, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F).texOffs(36, 39).addBox(-1.5F, 4.0F, -1.5F, 1.0F, 3.0F, 1.0F).texOffs(40, 39).addBox(0.0F, 4.0F, -1.5F, 1.0F, 3.0F, 1.0F).texOffs(44, 39).addBox(-0.5F, 4.0F, 0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.9F, 0.7F, -0.3F));
        PartDefinition v_right_leg = p.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_left_leg = p.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(8, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_rfoot = v_right_leg.addOrReplaceChild("rfoot", CubeListBuilder.create().texOffs(24, 32).addBox(-1.5F, 0.0F, -3.5F, 3.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_lfoot = v_left_leg.addOrReplaceChild("lfoot", CubeListBuilder.create().texOffs(40, 32).addBox(-1.5F, 0.0F, -3.5F, 3.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LimeMonster e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
        if (e.isAggressive()) {
            AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, true, this.attackTime, age);
        } else {
            this.rightArm.zRot += 0.08F + Mth.cos(age * 0.07F) * 0.05F;
            this.leftArm.zRot -= 0.08F + Mth.cos(age * 0.07F + 1.3F) * 0.05F;
            this.rightArm.xRot += Mth.sin(age * 0.05F) * 0.06F;
        }
        this.head.zRot = Mth.sin(age * 0.04F) * 0.05F;
    }
}
