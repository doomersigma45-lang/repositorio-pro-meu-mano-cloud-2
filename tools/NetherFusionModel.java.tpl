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
//@@PARTS@@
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
