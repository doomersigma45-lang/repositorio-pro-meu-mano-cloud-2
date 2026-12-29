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
//@@PARTS@@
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
