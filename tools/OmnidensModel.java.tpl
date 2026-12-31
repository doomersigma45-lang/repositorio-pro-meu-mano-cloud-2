package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.Omnidens;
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

/** Omnidens: caranguejo-ferradura (gerado por tools/gerar_oceano_modelos.py; IA). 64x64. */
public class OmnidensModel extends EntityModel<Omnidens> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "omnidens"), "main");

    private final ModelPart root;
    private final ModelPart[] legL = new ModelPart[3];
    private final ModelPart[] legR = new ModelPart[3];
    private final ModelPart telson;

    public OmnidensModel(ModelPart root) {
        this.root = root;
        for (int i = 0; i < 3; i++) {
            this.legL[i] = root.getChild("legL" + i);
            this.legR[i] = root.getChild("legR" + i);
        }
        this.telson = root.getChild("abdomen").getChild("telson");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
//@@PARTS@@
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(Omnidens e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        for (int i = 0; i < 3; i++) {
            float ph = i * 1.1F;
            this.legL[i].yRot = Mth.cos(limbSwing * 1.2F + ph) * 0.6F * limbSwingAmount;
            this.legR[i].yRot = Mth.cos(limbSwing * 1.2F + ph + (float) Math.PI) * 0.6F * limbSwingAmount;
        }
        this.telson.xRot = -0.15F + Mth.sin(age * 0.05F) * 0.04F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
