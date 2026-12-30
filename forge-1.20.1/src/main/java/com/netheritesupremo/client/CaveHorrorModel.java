package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.CaveHorror;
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

/** Criaturas de terror das cavernas (Cave Dweller e Sem Rosto): magras, bracos longos (gerado por tools/gerar_cavernas.py; IA). 64x64. */
public class CaveHorrorModel extends HumanoidModel<CaveHorror> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "cave_horror"), "main");

    public CaveHorrorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(16, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_hat = p.addOrReplaceChild("hat", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_body = p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 24).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 12.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_right_arm = p.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_left_arm = p.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 22.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_right_leg = p.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(18, 24).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 12.0F, 2.4F),
                PartPose.offsetAndRotation(-1.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_left_leg = p.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(28, 24).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 12.0F, 2.4F),
                PartPose.offsetAndRotation(1.5F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(CaveHorror e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
        if (e.isAggressive()) {
            AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, true, this.attackTime, age);
        }
    }
}
