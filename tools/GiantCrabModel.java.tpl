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
//@@PARTS@@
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
