package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.crab.GiantCrab;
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

/** Modelo do Gigant Crab (gerado por tools/gerar_giant_crab.py; desenho feito por IA, inspirado na imagem enviada). 128x128. */
public class GiantCrabModel extends EntityModel<GiantCrab> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "giant_crab"), "main");

    private final ModelPart root;
    private final ModelPart[][] legs = new ModelPart[2][3]; // [lado R,L][i]
    private final ModelPart[] arms = new ModelPart[2];
    private final ModelPart[] jawU = new ModelPart[2];
    private final ModelPart[] jawD = new ModelPart[2];
    private final ModelPart[] eyes = new ModelPart[2];

    public GiantCrabModel(ModelPart root) {
        this.root = root;
        String[] sides = {"R", "L"};
        for (int s = 0; s < 2; s++) {
            for (int i = 0; i < 3; i++) {
                this.legs[s][i] = root.getChild("leg" + sides[s] + i);
            }
            this.arms[s] = root.getChild("arm" + sides[s]);
            ModelPart claw = this.arms[s].getChild("claw" + sides[s]);
            this.jawU[s] = claw.getChild("jawU" + sides[s]);
            this.jawD[s] = claw.getChild("jawD" + sides[s]);
            this.eyes[s] = root.getChild("eye" + sides[s]);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_body = p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -4.0F, -7.0F, 18.0F, 8.0F, 14.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_shell = p.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(40, 39).addBox(-8.0F, -6.0F, -6.0F, 16.0F, 2.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_eyeR = p.addOrReplaceChild("eyeR", CubeListBuilder.create().texOffs(116, 54).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F).texOffs(8, 67).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(-4.0F, 10.0F, -5.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_spikeR = p.addOrReplaceChild("spikeR", CubeListBuilder.create().texOffs(32, 67).addBox(-2.0F, -1.0F, -5.0F, 2.0F, 2.0F, 2.0F).texOffs(40, 67).addBox(-2.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F).texOffs(48, 67).addBox(-2.0F, -1.0F, 5.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_legR0 = p.addOrReplaceChild("legR0", CubeListBuilder.create().texOffs(56, 67).addBox(-8.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 14.0F, -4.0F, 0.0F, 0.0F, 0.4F));
        PartDefinition v_tipR0 = v_legR0.addOrReplaceChild("tipR0", CubeListBuilder.create().texOffs(120, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2F));
        PartDefinition v_legR1 = p.addOrReplaceChild("legR1", CubeListBuilder.create().texOffs(76, 67).addBox(-8.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.4F));
        PartDefinition v_tipR1 = v_legR1.addOrReplaceChild("tipR1", CubeListBuilder.create().texOffs(0, 39).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2F));
        PartDefinition v_legR2 = p.addOrReplaceChild("legR2", CubeListBuilder.create().texOffs(96, 67).addBox(-8.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-9.0F, 14.0F, 4.0F, 0.0F, 0.0F, 0.4F));
        PartDefinition v_tipR2 = v_legR2.addOrReplaceChild("tipR2", CubeListBuilder.create().texOffs(8, 39).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F),
                PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2F));
        PartDefinition v_armR = p.addOrReplaceChild("armR", CubeListBuilder.create().texOffs(68, 54).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(-9.0F, 12.0F, -6.0F, 0.0F, -0.15F, 0.0F));
        PartDefinition v_clawR = v_armR.addOrReplaceChild("clawR", CubeListBuilder.create().texOffs(64, 0).addBox(-5.0F, -5.0F, -11.0F, 10.0F, 9.0F, 11.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_jawUR = v_clawR.addOrReplaceChild("jawUR", CubeListBuilder.create().texOffs(0, 22).addBox(-4.5F, -4.0F, -12.5F, 9.0F, 4.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, -1.0F, -11.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_jawDR = v_clawR.addOrReplaceChild("jawDR", CubeListBuilder.create().texOffs(43, 22).addBox(-4.5F, 0.0F, -12.5F, 9.0F, 4.0F, 12.5F),
                PartPose.offsetAndRotation(0.0F, 1.0F, -11.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_eyeL = p.addOrReplaceChild("eyeL", CubeListBuilder.create().texOffs(0, 67).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F).texOffs(20, 67).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(4.0F, 10.0F, -5.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_spikeL = p.addOrReplaceChild("spikeL", CubeListBuilder.create().texOffs(116, 67).addBox(0.0F, -1.0F, -5.0F, 2.0F, 2.0F, 2.0F).texOffs(0, 75).addBox(0.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F).texOffs(8, 75).addBox(0.0F, -1.0F, 5.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_legL0 = p.addOrReplaceChild("legL0", CubeListBuilder.create().texOffs(16, 75).addBox(0.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 14.0F, -4.0F, 0.0F, 0.0F, -0.4F));
        PartDefinition v_tipL0 = v_legL0.addOrReplaceChild("tipL0", CubeListBuilder.create().texOffs(16, 39).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F),
                PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2F));
        PartDefinition v_legL1 = p.addOrReplaceChild("legL1", CubeListBuilder.create().texOffs(36, 75).addBox(0.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 14.0F, 0.0F, 0.0F, 0.0F, -0.4F));
        PartDefinition v_tipL1 = v_legL1.addOrReplaceChild("tipL1", CubeListBuilder.create().texOffs(24, 39).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F),
                PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2F));
        PartDefinition v_legL2 = p.addOrReplaceChild("legL2", CubeListBuilder.create().texOffs(56, 75).addBox(0.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(9.0F, 14.0F, 4.0F, 0.0F, 0.0F, -0.4F));
        PartDefinition v_tipL2 = v_legL2.addOrReplaceChild("tipL2", CubeListBuilder.create().texOffs(32, 39).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F),
                PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2F));
        PartDefinition v_armL = p.addOrReplaceChild("armL", CubeListBuilder.create().texOffs(92, 54).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 8.0F),
                PartPose.offsetAndRotation(9.0F, 12.0F, -6.0F, -1.1F, 0.15F, 0.0F));
        PartDefinition v_clawL = v_armL.addOrReplaceChild("clawL", CubeListBuilder.create().texOffs(86, 22).addBox(-4.0F, -4.0F, -9.0F, 8.0F, 7.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_jawUL = v_clawL.addOrReplaceChild("jawUL", CubeListBuilder.create().texOffs(0, 54).addBox(-3.5F, -3.0F, -10.0F, 7.0F, 3.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, -9.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_jawDL = v_clawL.addOrReplaceChild("jawDL", CubeListBuilder.create().texOffs(34, 54).addBox(-3.5F, 0.0F, -10.0F, 7.0F, 3.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, -9.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(GiantCrab e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        boolean angry = e.isAggressive();
        for (int s = 0; s < 2; s++) {
            float sx = s == 0 ? -1.0F : 1.0F;
            for (int i = 0; i < 3; i++) {
                float ph = limbSwing * 0.9F + i * 2.1F + (s == 0 ? 0.0F : (float) Math.PI);
                this.legs[s][i].yRot = Mth.cos(ph) * 0.5F * limbSwingAmount * sx;
                this.legs[s][i].zRot = -0.4F * sx + Math.max(0.0F, Mth.sin(ph)) * 0.3F * limbSwingAmount * -sx;
            }
            float open = angry ? (Mth.sin(age * 0.5F + s * 1.5F) * 0.5F + 0.5F) * 0.7F : 0.12F + Mth.sin(age * 0.07F + s) * 0.05F;
            this.jawU[s].xRot = -open;
            this.jawD[s].xRot = open * 0.6F;
            this.eyes[s].zRot = Mth.sin(age * 0.1F + s * 2.0F) * 0.08F;
        }
        this.arms[0].xRot = angry ? Mth.sin(age * 0.3F) * 0.15F : 0.0F;
        this.arms[1].xRot = -1.1F + (angry ? Mth.sin(age * 0.3F + 1.0F) * 0.15F : 0.0F);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
