package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.DiamondGolem;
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

/** Golem de Diamante (gerado por tools/gerar_cavernas.py; IA). 128x128. */
public class DiamondGolemModel extends EntityModel<DiamondGolem> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "diamond_golem"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart legR;
    private final ModelPart legL;

    public DiamondGolemModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.armR = root.getChild("armR");
        this.armL = root.getChild("armL");
        this.legR = root.getChild("legR");
        this.legL = root.getChild("legL");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 28).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F).texOffs(102, 28).addBox(-1.0F, -4.0F, -6.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_torso = p.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(48, 0).addBox(-9.0F, -15.0F, -5.0F, 18.0F, 15.0F, 10.0F).texOffs(80, 28).addBox(-5.0F, -11.0F, -6.0F, 10.0F, 8.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_armR = p.addOrReplaceChild("armR", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 22.0F, 6.0F),
                PartPose.offsetAndRotation(-12.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_armL = p.addOrReplaceChild("armL", CubeListBuilder.create().texOffs(24, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 22.0F, 6.0F),
                PartPose.offsetAndRotation(12.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_legR = p.addOrReplaceChild("legR", CubeListBuilder.create().texOffs(32, 28).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F),
                PartPose.offsetAndRotation(-4.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_legL = p.addOrReplaceChild("legL", CubeListBuilder.create().texOffs(56, 28).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F),
                PartPose.offsetAndRotation(4.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(DiamondGolem e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        float rad = (float) Math.PI / 180.0F;
        this.head.yRot = netHeadYaw * rad;
        this.head.xRot = headPitch * rad;
        this.legR.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.legL.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        if (e.attackAnim > 0) {
            float t = 1.0F - e.attackAnim / 10.0F;
            float x = -2.0F + 1.5F * t;
            this.armR.xRot = x;
            this.armL.xRot = x;
        } else {
            this.armR.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.2F * limbSwingAmount;
            this.armL.xRot = Mth.cos(limbSwing * 0.6662F) * 1.2F * limbSwingAmount;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
