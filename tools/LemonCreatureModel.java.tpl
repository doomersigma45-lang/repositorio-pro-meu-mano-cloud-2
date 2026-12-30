package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.LemonCreature;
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

/** Limaozinho: ser pacifico em forma de limao (gerado por tools/gerar_cavernas.py; IA). 64x64. */
public class LemonCreatureModel extends EntityModel<LemonCreature> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "lemon_creature"), "main");

    private final ModelPart root;
    private final ModelPart legR;
    private final ModelPart legL;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart leaf;

    public LemonCreatureModel(ModelPart root) {
        this.root = root;
        this.legR = root.getChild("legR");
        this.legL = root.getChild("legL");
        this.armR = root.getChild("armR");
        this.armL = root.getChild("armL");
        this.leaf = root.getChild("body").getChild("leaf");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
//@@PARTS@@
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LemonCreature e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        this.legR.xRot = Mth.cos(limbSwing * 0.9F) * 1.2F * limbSwingAmount;
        this.legL.xRot = Mth.cos(limbSwing * 0.9F + (float) Math.PI) * 1.2F * limbSwingAmount;
        this.armR.zRot = 0.3F + Mth.cos(age * 0.12F) * 0.08F;
        this.armL.zRot = -0.3F - Mth.cos(age * 0.12F) * 0.08F;
        this.armR.xRot = Mth.cos(limbSwing * 0.9F + (float) Math.PI) * 0.8F * limbSwingAmount;
        this.armL.xRot = Mth.cos(limbSwing * 0.9F) * 0.8F * limbSwingAmount;
        this.leaf.zRot = Mth.sin(age * 0.1F) * 0.15F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
