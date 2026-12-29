package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/** Mochila a jato nas costas: placa, dois tanques, conector e dois bocais. Textura 64x32 (IA). Origem = corpo do jogador. */
public class JetpackModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "jetpack"), "main");
    public static final ResourceLocation TEXTURE = new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/jetpack_model.png");

    private final ModelPart root;

    public JetpackModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        p.addOrReplaceChild("plate", CubeListBuilder.create().texOffs(0, 16).addBox(-4.0F, 1.0F, 2.0F, 8.0F, 6.0F, 1.0F), PartPose.ZERO);
        p.addOrReplaceChild("tankR", CubeListBuilder.create().texOffs(0, 0).addBox(-3.75F, 0.0F, 3.0F, 3.0F, 10.0F, 3.0F), PartPose.ZERO);
        p.addOrReplaceChild("tankL", CubeListBuilder.create().texOffs(12, 0).addBox(0.75F, 0.0F, 3.0F, 3.0F, 10.0F, 3.0F), PartPose.ZERO);
        p.addOrReplaceChild("link", CubeListBuilder.create().texOffs(24, 16).addBox(-0.75F, 2.0F, 3.5F, 1.5F, 2.0F, 2.0F), PartPose.ZERO);
        p.addOrReplaceChild("nozzleR", CubeListBuilder.create().texOffs(32, 0).addBox(-3.25F, 10.0F, 3.5F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
        p.addOrReplaceChild("nozzleL", CubeListBuilder.create().texOffs(40, 0).addBox(1.25F, 10.0F, 3.5F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    public void render(PoseStack pose, VertexConsumer vc, int light, int overlay) {
        this.root.render(pose, vc, light, overlay);
    }
}
