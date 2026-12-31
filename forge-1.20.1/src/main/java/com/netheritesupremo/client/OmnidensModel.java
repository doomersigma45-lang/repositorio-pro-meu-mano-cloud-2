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
    private final ModelPart[] legL = new ModelPart[5];
    private final ModelPart[] legR = new ModelPart[5];
    private final ModelPart telson;

    public OmnidensModel(ModelPart root) {
        this.root = root;
        for (int i = 0; i < 5; i++) {
            this.legL[i] = root.getChild("legL" + i);
            this.legR[i] = root.getChild("legR" + i);
        }
        this.telson = root.getChild("abdomen").getChild("telson");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_shield = p.addOrReplaceChild("shield", CubeListBuilder.create().texOffs(4, 33).addBox(-3.0F, -3.0F, -10.0F, 6.0F, 3.0F, 2.0F).texOffs(20, 33).addBox(-5.0F, -3.0F, -8.0F, 10.0F, 3.0F, 2.0F).texOffs(0, 39).addBox(-6.5F, -3.0F, -6.0F, 13.0F, 3.0F, 2.0F).texOffs(0, 10).addBox(-7.5F, -3.0F, -4.0F, 15.0F, 3.0F, 5.0F).texOffs(0, 0).addBox(-5.5F, -4.5F, -7.0F, 11.0F, 1.5F, 8.0F).texOffs(40, 10).addBox(-1.0F, -6.0F, -6.0F, 2.0F, 1.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_spineL = v_shield.addOrReplaceChild("spineL", CubeListBuilder.create().texOffs(0, 18).addBox(-0.5F, -3.0F, 0.0F, 1.5F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(7.0F, 0.0F, 0.5F, 0.0F, -0.25F, 0.0F));
        PartDefinition v_spineR = v_shield.addOrReplaceChild("spineR", CubeListBuilder.create().texOffs(15, 18).addBox(-1.0F, -3.0F, 0.0F, 1.5F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(-7.0F, 0.0F, 0.5F, 0.0F, 0.25F, 0.0F));
        PartDefinition v_eyeL = v_shield.addOrReplaceChild("eyeL", CubeListBuilder.create().texOffs(47, 39).addBox(-0.8F, -1.2F, -0.8F, 1.6F, 1.2F, 1.6F),
                PartPose.offsetAndRotation(4.2F, -4.5F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_eyeR = v_shield.addOrReplaceChild("eyeR", CubeListBuilder.create().texOffs(54, 39).addBox(-0.8F, -1.2F, -0.8F, 1.6F, 1.2F, 1.6F),
                PartPose.offsetAndRotation(-4.2F, -4.5F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_eyeM = v_shield.addOrReplaceChild("eyeM", CubeListBuilder.create().texOffs(0, 44).addBox(-0.5F, -0.8F, -0.5F, 1.0F, 0.8F, 1.0F),
                PartPose.offsetAndRotation(0.0F, -6.0F, -7.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_abdomen = p.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(30, 18).addBox(-4.5F, -2.5F, 0.0F, 9.0F, 2.5F, 4.0F).texOffs(30, 39).addBox(-3.2F, -2.5F, 4.0F, 6.4F, 2.5F, 2.0F).texOffs(4, 44).addBox(4.5F, -2.0F, 0.3F, 1.5F, 1.0F, 1.0F).texOffs(9, 44).addBox(4.5F, -2.0F, 2.0F, 1.5F, 1.0F, 1.0F).texOffs(14, 44).addBox(-6.0F, -2.0F, 0.3F, 1.5F, 1.0F, 1.0F).texOffs(19, 44).addBox(-6.0F, -2.0F, 2.0F, 1.5F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 19.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_telson = v_abdomen.addOrReplaceChild("telson", CubeListBuilder.create().texOffs(0, 26).addBox(-0.9F, -0.9F, 0.0F, 1.8F, 1.8F, 5.0F).texOffs(14, 26).addBox(-0.5F, -0.5F, 5.0F, 1.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -1.2F, 6.0F, -0.12F, 0.0F, 0.0F));
        PartDefinition v_legL0 = p.addOrReplaceChild("legL0", CubeListBuilder.create().texOffs(26, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(4.0F, 19.5F, -6.0F, 0.0F, 0.0F, -0.55F));
        PartDefinition v_legR0 = p.addOrReplaceChild("legR0", CubeListBuilder.create().texOffs(30, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-4.0F, 19.5F, -6.0F, 0.0F, 0.0F, 0.55F));
        PartDefinition v_legL1 = p.addOrReplaceChild("legL1", CubeListBuilder.create().texOffs(34, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(3.7F, 19.5F, -3.4F, 0.0F, 0.0F, -0.55F));
        PartDefinition v_legR1 = p.addOrReplaceChild("legR1", CubeListBuilder.create().texOffs(38, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-3.7F, 19.5F, -3.4F, 0.0F, 0.0F, 0.55F));
        PartDefinition v_legL2 = p.addOrReplaceChild("legL2", CubeListBuilder.create().texOffs(42, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(3.4F, 19.5F, -0.7999999999999998F, 0.0F, 0.0F, -0.55F));
        PartDefinition v_legR2 = p.addOrReplaceChild("legR2", CubeListBuilder.create().texOffs(46, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-3.4F, 19.5F, -0.7999999999999998F, 0.0F, 0.0F, 0.55F));
        PartDefinition v_legL3 = p.addOrReplaceChild("legL3", CubeListBuilder.create().texOffs(50, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(3.1F, 19.5F, 1.8000000000000007F, 0.0F, 0.0F, -0.55F));
        PartDefinition v_legR3 = p.addOrReplaceChild("legR3", CubeListBuilder.create().texOffs(54, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-3.1F, 19.5F, 1.8000000000000007F, 0.0F, 0.0F, 0.55F));
        PartDefinition v_legL4 = p.addOrReplaceChild("legL4", CubeListBuilder.create().texOffs(58, 26).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(2.8F, 19.5F, 4.4F, 0.0F, 0.0F, -0.55F));
        PartDefinition v_legR4 = p.addOrReplaceChild("legR4", CubeListBuilder.create().texOffs(0, 33).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-2.8F, 19.5F, 4.4F, 0.0F, 0.0F, 0.55F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(Omnidens e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        for (int i = 0; i < 5; i++) {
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
