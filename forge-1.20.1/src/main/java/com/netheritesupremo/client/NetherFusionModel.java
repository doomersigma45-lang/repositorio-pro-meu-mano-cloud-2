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

    public NetherFusionModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.armR = root.getChild("armR");
        this.armL = root.getChild("armL");
        this.foreR = this.armR.getChild("foreR");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_hips = p.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(0, 63).addBox(-5.0F, 0.0F, -4.0F, 10.0F, 6.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_legR = p.addOrReplaceChild("legR", CubeListBuilder.create().texOffs(36, 63).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F).texOffs(20, 77).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-4.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_pauldronR = p.addOrReplaceChild("pauldronR", CubeListBuilder.create().texOffs(40, 28).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 6.0F, 10.0F),
                PartPose.offsetAndRotation(-13.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.2F));
        PartDefinition v_armR = p.addOrReplaceChild("armR", CubeListBuilder.create().texOffs(80, 28).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                PartPose.offsetAndRotation(-14.0F, 4.0F, 0.0F, -0.5F, 0.0F, 0.0F));
        PartDefinition v_foreR = v_armR.addOrReplaceChild("foreR", CubeListBuilder.create().texOffs(104, 28).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F).texOffs(102, 63).addBox(-2.5F, 10.0F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition v_legL = p.addOrReplaceChild("legL", CubeListBuilder.create().texOffs(60, 63).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F).texOffs(36, 77).addBox(-2.0F, 5.0F, -2.0F, 4.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(4.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_pauldronL = p.addOrReplaceChild("pauldronL", CubeListBuilder.create().texOffs(0, 47).addBox(-5.0F, -3.0F, -5.0F, 10.0F, 6.0F, 10.0F),
                PartPose.offsetAndRotation(13.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.2F));
        PartDefinition v_armL = p.addOrReplaceChild("armL", CubeListBuilder.create().texOffs(40, 47).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F),
                PartPose.offsetAndRotation(14.0F, 4.0F, 0.0F, -0.2F, 0.0F, 0.0F));
        PartDefinition v_foreL = v_armL.addOrReplaceChild("foreL", CubeListBuilder.create().texOffs(64, 47).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F).texOffs(0, 77).addBox(-2.5F, 10.0F, -2.5F, 5.0F, 3.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition v_sword = v_foreR.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(0, 0).addBox(-0.75F, -3.0F, -22.0F, 1.5F, 6.0F, 22.0F).texOffs(84, 63).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F).texOffs(60, 77).addBox(-4.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, -0.9F, 0.0F, 0.0F));
        PartDefinition v_torso = p.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(47, 0).addBox(-9.0F, -14.0F, -5.0F, 18.0F, 14.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_pack = p.addOrReplaceChild("pack", CubeListBuilder.create().texOffs(88, 47).addBox(-6.0F, -13.0F, 5.0F, 12.0F, 12.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 28).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 9.0F, 10.0F).texOffs(52, 77).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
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
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
