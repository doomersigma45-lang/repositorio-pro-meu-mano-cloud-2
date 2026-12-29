package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.tribe.TribeMember;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/** Ajudante da Tribo: corpo pequeno e mascara de madeira grande (gerado por tools/gerar_tribo.py; IA). 128x64. */
public class TribeMemberModel extends HumanoidModel<TribeMember> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "tribe_member"), "main");

    public TribeMemberModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(28, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F).texOffs(0, 0).addBox(-6.0F, -11.0F, -5.0F, 12.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_hat = p.addOrReplaceChild("hat", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_body = p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(52, 0).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 8.0F, 4.0F).texOffs(0, 14).addBox(-3.5F, 6.0F, -2.5F, 7.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_right_arm = p.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(72, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-4.5F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_left_arm = p.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(84, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(4.5F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_right_leg = p.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(96, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(-1.5F, 16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_left_leg = p.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(108, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offsetAndRotation(1.5F, 16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_fe0 = v_head.addOrReplaceChild("fe0", CubeListBuilder.create().texOffs(24, 14).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition v_fe1 = v_head.addOrReplaceChild("fe1", CubeListBuilder.create().texOffs(30, 14).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_fe2 = v_head.addOrReplaceChild("fe2", CubeListBuilder.create().texOffs(36, 14).addBox(-1.0F, -7.0F, 0.0F, 2.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, 0.0F, 0.0F, 0.5F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(TribeMember e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        this.rightArmPose = e.isArcher() && e.isAggressive() ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.ITEM;
        super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
    }
}
