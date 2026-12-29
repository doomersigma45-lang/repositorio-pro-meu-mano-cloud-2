package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.scorpion.Scorpion;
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

/** Modelo do Escorpiao (gerado por tools/gerar_scorpion.py; desenho feito por IA). 128x128. */
public class ScorpionModel extends EntityModel<Scorpion> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "scorpion"), "main");

    private final ModelPart root;
    private final ModelPart t1;
    private final ModelPart t2;
    private final ModelPart t3;
    private final ModelPart[][] legs = new ModelPart[2][4];
    private final ModelPart[] jawU = new ModelPart[2];
    private final ModelPart[] jawD = new ModelPart[2];

    public ScorpionModel(ModelPart root) {
        this.root = root;
        this.t1 = root.getChild("t1");
        this.t2 = this.t1.getChild("t2");
        this.t3 = this.t2.getChild("t3");
        String[] sides = {"R", "L"};
        for (int s = 0; s < 2; s++) {
            for (int i = 0; i < 4; i++) {
                this.legs[s][i] = root.getChild("leg" + sides[s] + i);
            }
            ModelPart claw = root.getChild("arm" + sides[s]).getChild("claw" + sides[s]);
            this.jawU[s] = claw.getChild("jawU" + sides[s]);
            this.jawD[s] = claw.getChild("jawD" + sides[s]);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_abdomen = p.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -3.0F, -2.0F, 12.0F, 6.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_thorax = p.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(48, 0).addBox(-5.0F, -3.5F, -8.0F, 10.0F, 7.0F, 7.0F).texOffs(34, 39).addBox(-3.0F, -4.5F, -8.0F, 2.0F, 1.5F, 2.0F).texOffs(42, 39).addBox(1.0F, -4.5F, -8.0F, 2.0F, 1.5F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_t1 = p.addOrReplaceChild("t1", CubeListBuilder.create().texOffs(24, 18).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 9.0F, 0.6F, 0.0F, 0.0F));
        PartDefinition v_t2 = v_t1.addOrReplaceChild("t2", CubeListBuilder.create().texOffs(44, 18).addBox(-1.8F, -1.8F, 0.0F, 3.6F, 3.6F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.7F, 0.0F, 0.0F));
        PartDefinition v_t3 = v_t2.addOrReplaceChild("t3", CubeListBuilder.create().texOffs(24, 29).addBox(-1.6F, -1.6F, 0.0F, 3.2F, 3.2F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.7F, 0.0F, 0.0F));
        PartDefinition v_sting = v_t3.addOrReplaceChild("sting", CubeListBuilder.create().texOffs(22, 39).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F).texOffs(50, 39).addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.5F, 0.0F, 0.0F));
        PartDefinition v_armR = p.addOrReplaceChild("armR", CubeListBuilder.create().texOffs(64, 18).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 7.0F),
                PartPose.offsetAndRotation(-5.0F, 16.0F, -8.0F, 0.0F, 0.55F, 0.0F));
        PartDefinition v_clawR = v_armR.addOrReplaceChild("clawR", CubeListBuilder.create().texOffs(84, 18).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, -0.9F, 0.0F));
        PartDefinition v_jawUR = v_clawR.addOrReplaceChild("jawUR", CubeListBuilder.create().texOffs(41, 29).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 1.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_jawDR = v_clawR.addOrReplaceChild("jawDR", CubeListBuilder.create().texOffs(63, 29).addBox(-2.5F, 0.0F, -6.0F, 5.0F, 1.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_legR0 = p.addOrReplaceChild("legR0", CubeListBuilder.create().texOffs(58, 39).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 18.0F, -5.0F, 0.0F, 0.0F, 0.5F));
        PartDefinition v_tipR0 = v_legR0.addOrReplaceChild("tipR0", CubeListBuilder.create().texOffs(82, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.25F));
        PartDefinition v_legR1 = p.addOrReplaceChild("legR1", CubeListBuilder.create().texOffs(74, 39).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 18.0F, -1.0F, 0.0F, 0.0F, 0.5F));
        PartDefinition v_tipR1 = v_legR1.addOrReplaceChild("tipR1", CubeListBuilder.create().texOffs(90, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.25F));
        PartDefinition v_legR2 = p.addOrReplaceChild("legR2", CubeListBuilder.create().texOffs(90, 39).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 18.0F, 3.0F, 0.0F, 0.0F, 0.5F));
        PartDefinition v_tipR2 = v_legR2.addOrReplaceChild("tipR2", CubeListBuilder.create().texOffs(98, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.25F));
        PartDefinition v_legR3 = p.addOrReplaceChild("legR3", CubeListBuilder.create().texOffs(106, 39).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(-5.0F, 18.0F, 7.0F, 0.0F, 0.0F, 0.5F));
        PartDefinition v_tipR3 = v_legR3.addOrReplaceChild("tipR3", CubeListBuilder.create().texOffs(106, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.25F));
        PartDefinition v_armL = p.addOrReplaceChild("armL", CubeListBuilder.create().texOffs(108, 18).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 7.0F),
                PartPose.offsetAndRotation(5.0F, 16.0F, -8.0F, 0.0F, -0.55F, 0.0F));
        PartDefinition v_clawL = v_armL.addOrReplaceChild("clawL", CubeListBuilder.create().texOffs(0, 29).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, 0.9F, 0.0F));
        PartDefinition v_jawUL = v_clawL.addOrReplaceChild("jawUL", CubeListBuilder.create().texOffs(85, 29).addBox(-2.5F, -1.5F, -6.0F, 5.0F, 1.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_jawDL = v_clawL.addOrReplaceChild("jawDL", CubeListBuilder.create().texOffs(0, 39).addBox(-2.5F, 0.0F, -6.0F, 5.0F, 1.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 1.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_legL0 = p.addOrReplaceChild("legL0", CubeListBuilder.create().texOffs(0, 47).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 18.0F, -5.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition v_tipL0 = v_legL0.addOrReplaceChild("tipL0", CubeListBuilder.create().texOffs(114, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.25F));
        PartDefinition v_legL1 = p.addOrReplaceChild("legL1", CubeListBuilder.create().texOffs(16, 47).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 18.0F, -1.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition v_tipL1 = v_legL1.addOrReplaceChild("tipL1", CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.25F));
        PartDefinition v_legL2 = p.addOrReplaceChild("legL2", CubeListBuilder.create().texOffs(32, 47).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 18.0F, 3.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition v_tipL2 = v_legL2.addOrReplaceChild("tipL2", CubeListBuilder.create().texOffs(8, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.25F));
        PartDefinition v_legL3 = p.addOrReplaceChild("legL3", CubeListBuilder.create().texOffs(48, 47).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F),
                PartPose.offsetAndRotation(5.0F, 18.0F, 7.0F, 0.0F, 0.0F, -0.5F));
        PartDefinition v_tipL3 = v_legL3.addOrReplaceChild("tipL3", CubeListBuilder.create().texOffs(16, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.25F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(Scorpion e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        boolean angry = e.isAggressive();
        for (int s = 0; s < 2; s++) {
            float sx = s == 0 ? -1.0F : 1.0F;
            for (int i = 0; i < 4; i++) {
                float ph = limbSwing * 1.2F + i * 1.6F + (s == 0 ? 0.0F : (float) Math.PI);
                this.legs[s][i].yRot = Mth.cos(ph) * 0.45F * limbSwingAmount * sx;
            }
            float open = angry ? (Mth.sin(age * 0.5F + s) * 0.5F + 0.5F) * 0.6F : 0.1F;
            this.jawU[s].xRot = -open;
            this.jawD[s].xRot = open * 0.6F;
        }
        float sway = Mth.sin(age * 0.1F) * 0.06F;
        float strike = angry ? Mth.sin(age * 0.35F) * 0.25F : 0.0F;
        this.t1.xRot = 0.6F + sway + strike * 0.3F;
        this.t2.xRot = 0.7F + sway + strike * 0.5F;
        this.t3.xRot = 0.7F + sway - strike;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
