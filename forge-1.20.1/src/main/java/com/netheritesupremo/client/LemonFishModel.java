package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.LemonFish;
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

/** Peixe-limao (amarelo) e peixe-lima (verde) (gerado por tools/gerar_oceano_modelos.py; IA). 32x32. */
public class LemonFishModel extends EntityModel<LemonFish> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "lemon_fish"), "main");

    private final ModelPart root;
    private final ModelPart tail;

    public LemonFishModel(ModelPart root) {
        this.root = root;
        this.tail = root.getChild("body").getChild("tail");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_body = p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -2.5F, -4.0F, 3.0F, 5.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 22.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_head = v_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 13).addBox(-1.25F, -2.0F, -3.0F, 2.5F, 4.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tail = v_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(22, 0).addBox(-0.5F, -2.5F, 0.0F, 1.0F, 5.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_topfin = v_body.addOrReplaceChild("topfin", CubeListBuilder.create().texOffs(11, 13).addBox(-0.5F, -2.0F, 0.0F, 1.0F, 2.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -2.5F, -1.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_finL = v_body.addOrReplaceChild("finL", CubeListBuilder.create().texOffs(0, 20).addBox(0.0F, 0.0F, -1.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(1.5F, 1.5F, -1.5F, 0.0F, 0.0F, -0.6F));
        PartDefinition v_finR = v_body.addOrReplaceChild("finR", CubeListBuilder.create().texOffs(10, 20).addBox(-3.0F, 0.0F, -1.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offsetAndRotation(-1.5F, 1.5F, -1.5F, 0.0F, 0.0F, 0.6F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(LemonFish e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        float k = e.isInWater() ? 1.0F : 1.7F;
        this.tail.yRot = -k * 0.45F * Mth.sin(0.6F * age);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
