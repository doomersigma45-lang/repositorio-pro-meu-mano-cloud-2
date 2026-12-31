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
        PartDefinition v_shield = p.addOrReplaceChild("shield", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -3.0F, -7.0F, 12.0F, 3.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_shieldL = v_shield.addOrReplaceChild("shieldL", CubeListBuilder.create().texOffs(40, 0).addBox(0.0F, -2.5F, -4.0F, 3.0F, 2.5F, 7.0F),
                PartPose.offsetAndRotation(6.0F, 0.0F, -3.0F, 0.0F, 0.0F, 0.35F));
        PartDefinition v_shieldR = v_shield.addOrReplaceChild("shieldR", CubeListBuilder.create().texOffs(0, 11).addBox(-3.0F, -2.5F, -4.0F, 3.0F, 2.5F, 7.0F),
                PartPose.offsetAndRotation(-6.0F, 0.0F, -3.0F, 0.0F, 0.0F, -0.35F));
        PartDefinition v_eyeL = v_shield.addOrReplaceChild("eyeL", CubeListBuilder.create().texOffs(54, 21).addBox(-0.7F, -1.0F, -0.7F, 1.4F, 1.0F, 1.4F),
                PartPose.offsetAndRotation(2.2F, -3.0F, -2.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_eyeR = v_shield.addOrReplaceChild("eyeR", CubeListBuilder.create().texOffs(0, 30).addBox(-0.7F, -1.0F, -0.7F, 1.4F, 1.0F, 1.4F),
                PartPose.offsetAndRotation(-2.2F, -3.0F, -2.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_abdomen = p.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 21).addBox(-4.5F, -2.5F, 0.0F, 9.0F, 2.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 20.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_telson = v_abdomen.addOrReplaceChild("telson", CubeListBuilder.create().texOffs(20, 11).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, -1.2F, 6.0F, -0.15F, 0.0F, 0.0F));
        PartDefinition v_legL0 = p.addOrReplaceChild("legL0", CubeListBuilder.create().texOffs(30, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(3.5F, 20.0F, -4.0F, 0.0F, 0.0F, -0.6F));
        PartDefinition v_legR0 = p.addOrReplaceChild("legR0", CubeListBuilder.create().texOffs(34, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-3.5F, 20.0F, -4.0F, 0.0F, 0.0F, 0.6F));
        PartDefinition v_legL1 = p.addOrReplaceChild("legL1", CubeListBuilder.create().texOffs(38, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(3.5F, 20.0F, -0.7999999999999998F, 0.0F, 0.0F, -0.6F));
        PartDefinition v_legR1 = p.addOrReplaceChild("legR1", CubeListBuilder.create().texOffs(42, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-3.5F, 20.0F, -0.7999999999999998F, 0.0F, 0.0F, 0.6F));
        PartDefinition v_legL2 = p.addOrReplaceChild("legL2", CubeListBuilder.create().texOffs(46, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(3.5F, 20.0F, 2.4000000000000004F, 0.0F, 0.0F, -0.6F));
        PartDefinition v_legR2 = p.addOrReplaceChild("legR2", CubeListBuilder.create().texOffs(50, 21).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-3.5F, 20.0F, 2.4000000000000004F, 0.0F, 0.0F, 0.6F));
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
