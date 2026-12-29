package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.entity.NetherFusion;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Modelo do Nether Fusion: robo-cavaleiro blindado, sem corpo de player (gerado por tools/gerar_fusion.py; IA). 128x128. */
public class NetherFusionModel extends EntityModel<NetherFusion> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "nether_fusion"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart foreR;
    private final ModelPart thighR;
    private final ModelPart thighL;
    private final ModelPart shinR;
    private final ModelPart shinL;

    public NetherFusionModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.armR = root.getChild("armR");
        this.armL = root.getChild("armL");
        this.foreR = this.armR.getChild("foreR");
        this.thighR = root.getChild("thighR");
        this.thighL = root.getChild("thighL");
        this.shinR = this.thighR.getChild("shinR");
        this.shinL = this.thighL.getChild("shinL");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_hips = p.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(0, 68).addBox(-5.0F, 0.0F, -4.0F, 10.0F, 5.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_thighR = p.addOrReplaceChild("thighR", CubeListBuilder.create().texOffs(36, 68).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F).texOffs(20, 91).addBox(-2.0F, 3.0F, -3.8F, 4.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_shinR = v_thighR.addOrReplaceChild("shinR", CubeListBuilder.create().texOffs(84, 68).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 6.0F, 5.0F).texOffs(0, 81).addBox(-3.0F, 4.0F, -5.0F, 6.0F, 2.0F, 8.0F).texOffs(30, 91).addBox(-1.5F, 1.0F, -3.4F, 3.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_pauldronR = p.addOrReplaceChild("pauldronR", CubeListBuilder.create().texOffs(40, 33).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 6.0F, 10.0F),
                PartPose.offsetAndRotation(-13.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.2F));
        PartDefinition v_armR = p.addOrReplaceChild("armR", CubeListBuilder.create().texOffs(80, 33).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                PartPose.offsetAndRotation(-14.0F, -2.0F, 0.0F, -0.5F, 0.0F, 0.0F));
        PartDefinition v_foreR = v_armR.addOrReplaceChild("foreR", CubeListBuilder.create().texOffs(104, 33).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F).texOffs(74, 81).addBox(-2.5F, 10.0F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition v_thighL = p.addOrReplaceChild("thighL", CubeListBuilder.create().texOffs(60, 68).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F).texOffs(38, 91).addBox(-2.0F, 3.0F, -3.8F, 4.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_shinL = v_thighL.addOrReplaceChild("shinL", CubeListBuilder.create().texOffs(104, 68).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 6.0F, 5.0F).texOffs(28, 81).addBox(-3.0F, 4.0F, -5.0F, 6.0F, 2.0F, 8.0F).texOffs(48, 91).addBox(-1.5F, 1.0F, -3.4F, 3.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_pauldronL = p.addOrReplaceChild("pauldronL", CubeListBuilder.create().texOffs(0, 52).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 6.0F, 10.0F),
                PartPose.offsetAndRotation(13.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.2F));
        PartDefinition v_armL = p.addOrReplaceChild("armL", CubeListBuilder.create().texOffs(40, 52).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                PartPose.offsetAndRotation(14.0F, -2.0F, 0.0F, -0.2F, 0.0F, 0.0F));
        PartDefinition v_foreL = v_armL.addOrReplaceChild("foreL", CubeListBuilder.create().texOffs(64, 52).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F).texOffs(94, 81).addBox(-2.5F, 10.0F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition v_sword = v_foreR.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(0, 0).addBox(-0.75F, -3.5F, -26.0F, 1.5F, 7.0F, 26.0F).texOffs(56, 81).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F).texOffs(0, 91).addBox(-4.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.8F, 0.0F, 0.0F));
        PartDefinition v_torso = p.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(55, 0).addBox(-9.0F, -14.0F, -5.0F, 18.0F, 14.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_pack = p.addOrReplaceChild("pack", CubeListBuilder.create().texOffs(88, 52).addBox(-6.0F, -13.0F, 5.0F, 12.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 33).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 9.0F, 10.0F).texOffs(114, 81).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(NetherFusion e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        float rad = (float) Math.PI / 180.0F;
        this.head.yRot = netHeadYaw * rad;
        this.head.xRot = headPitch * rad;
        float swing = 0.0F;
        if (e.swinging) {
            swing = Mth.sin(e.swingTime / 8.0F * (float) Math.PI) * 1.6F;
        }
        this.armR.xRot = -0.5F - swing + Mth.cos(age * 0.08F) * 0.05F;
        this.foreR.xRot = -0.6F;
        this.armL.xRot = -0.2F + Mth.cos(age * 0.08F + 1.5F) * 0.05F;
        if (e.onGround()) {
            this.thighR.xRot = Mth.cos(limbSwing * 0.5F) * 0.9F * limbSwingAmount;
            this.thighL.xRot = Mth.cos(limbSwing * 0.5F + (float) Math.PI) * 0.9F * limbSwingAmount;
            this.shinR.xRot = Math.max(0.0F, this.thighR.xRot) * 1.1F;
            this.shinL.xRot = Math.max(0.0F, this.thighL.xRot) * 1.1F;
        } else {
            this.thighR.xRot = 0.25F;
            this.thighL.xRot = 0.1F;
            this.shinR.xRot = 0.5F;
            this.shinL.xRot = 0.35F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
