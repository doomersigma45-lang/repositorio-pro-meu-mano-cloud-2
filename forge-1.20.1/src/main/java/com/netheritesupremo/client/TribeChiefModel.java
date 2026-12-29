package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.tribe.TribeChief;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/** Lider da Tribo: corpo robusto, mascara de sol dourada e cocar de penas (gerado por tools/gerar_tribo.py; IA). 128x128. */
public class TribeChiefModel extends HumanoidModel<TribeChief> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "tribe_chief"), "main");

    public TribeChiefModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 19).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F).texOffs(40, 0).addBox(-8.0F, -12.0F, -6.0F, 16.0F, 16.0F, 2.0F).texOffs(10, 48).addBox(-2.0F, -17.0F, -6.0F, 4.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_hat = p.addOrReplaceChild("hat", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_body = p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(76, 0).addBox(-6.0F, 0.0F, -3.0F, 12.0F, 12.0F, 6.0F).texOffs(72, 19).addBox(-6.5F, 9.0F, -3.5F, 13.0F, 5.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_bone0 = v_body.addOrReplaceChild("bone0", CubeListBuilder.create().texOffs(70, 48).addBox(-5.5F, 1.5F, -3.7F, 1.5F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_bone1 = v_body.addOrReplaceChild("bone1", CubeListBuilder.create().texOffs(75, 48).addBox(-3.0F, 0.5F, -3.7F, 1.5F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_bone2 = v_body.addOrReplaceChild("bone2", CubeListBuilder.create().texOffs(80, 48).addBox(-0.5F, 0.5F, -3.7F, 1.5F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_bone3 = v_body.addOrReplaceChild("bone3", CubeListBuilder.create().texOffs(85, 48).addBox(2.0F, 1.5F, -3.7F, 1.5F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_right_arm = p.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 14.0F, 5.0F).texOffs(21, 36).addBox(-3.0F, 1.0F, -3.0F, 6.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(-8.5F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_left_arm = p.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(20, 0).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 14.0F, 5.0F).texOffs(45, 36).addBox(-3.0F, 1.0F, -3.0F, 6.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(8.5F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_right_leg = p.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 19).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F).texOffs(69, 36).addBox(-3.0F, 8.0F, -3.0F, 6.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(-3.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_left_leg = p.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(20, 19).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F).texOffs(93, 36).addBox(-3.0F, 8.0F, -3.0F, 6.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(3.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_rayTR = v_head.addOrReplaceChild("rayTR", CubeListBuilder.create().texOffs(117, 36).addBox(-1.5F, -6.0F, 0.0F, 3.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, -10.0F, -6.0F, 0.0F, 0.0F, 0.785F));
        PartDefinition v_rayTL = v_head.addOrReplaceChild("rayTL", CubeListBuilder.create().texOffs(0, 48).addBox(-1.5F, -6.0F, 0.0F, 3.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, -10.0F, -6.0F, 0.0F, 0.0F, -0.785F));
        PartDefinition v_rayR = v_head.addOrReplaceChild("rayR", CubeListBuilder.create().texOffs(42, 48).addBox(0.0F, -1.5F, 0.0F, 5.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(8.0F, -4.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_rayL = v_head.addOrReplaceChild("rayL", CubeListBuilder.create().texOffs(56, 48).addBox(-5.0F, -1.5F, 0.0F, 5.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(-8.0F, -4.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_rayBR = v_head.addOrReplaceChild("rayBR", CubeListBuilder.create().texOffs(22, 48).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 2.0F, -6.0F, 0.0F, 0.0F, -0.785F));
        PartDefinition v_rayBL = v_head.addOrReplaceChild("rayBL", CubeListBuilder.create().texOffs(32, 48).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 2.0F, -6.0F, 0.0F, 0.0F, 0.785F));
        PartDefinition v_fe0 = v_head.addOrReplaceChild("fe0", CubeListBuilder.create().texOffs(112, 19).addBox(-1.2F, -11.0F, 0.0F, 2.4F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 2.0F, 0.0F, 0.0F, -0.9F));
        PartDefinition v_fe1 = v_head.addOrReplaceChild("fe1", CubeListBuilder.create().texOffs(119, 19).addBox(-1.2F, -11.0F, 0.0F, 2.4F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 2.0F, 0.0F, 0.0F, -0.45F));
        PartDefinition v_fe2 = v_head.addOrReplaceChild("fe2", CubeListBuilder.create().texOffs(0, 36).addBox(-1.2F, -11.0F, 0.0F, 2.4F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 2.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_fe3 = v_head.addOrReplaceChild("fe3", CubeListBuilder.create().texOffs(7, 36).addBox(-1.2F, -11.0F, 0.0F, 2.4F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 2.0F, 0.0F, 0.0F, 0.45F));
        PartDefinition v_fe4 = v_head.addOrReplaceChild("fe4", CubeListBuilder.create().texOffs(14, 36).addBox(-1.2F, -11.0F, 0.0F, 2.4F, 11.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, 2.0F, 0.0F, 0.0F, 0.9F));
        return LayerDefinition.create(mesh, 128, 128);
    }
}
