package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cthulhu.CthulhuSon;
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

/**
 * Modelo do Cthulhu (gerado por tools/gerar_cthulhu.py; desenho e textura feitos por IA, inspirados nas imagens enviadas).
 * Escala de 3.37x no renderizador deixa ele com 8 blocos de altura (o pai tem 16). Textura 128x128.
 */
public class CthulhuSonModel extends EntityModel<CthulhuSon> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "cthulhu_son"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart foreR;
    private final ModelPart foreL;
    private final ModelPart legR;
    private final ModelPart legL;
    private final ModelPart wingR;
    private final ModelPart wingL;
    private final ModelPart wingtipR;
    private final ModelPart wingtipL;
    private final ModelPart[] tents = new ModelPart[5];

    public CthulhuSonModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.armR = root.getChild("armR");
        this.armL = root.getChild("armL");
        this.foreR = this.armR.getChild("foreR");
        this.foreL = this.armL.getChild("foreL");
        this.legR = root.getChild("legR");
        this.legL = root.getChild("legL");
        this.wingR = root.getChild("wingR");
        this.wingL = root.getChild("wingL");
        this.wingtipR = this.wingR.getChild("wingtipR");
        this.wingtipL = this.wingL.getChild("wingtipL");
        for (int i = 0; i < 5; i++) {
            this.tents[i] = this.head.getChild("tent" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_body = p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -4.0F, -6.0F, 20.0F, 16.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(64, 0).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -4.0F, -7.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent0 = v_head.addOrReplaceChild("tent0", CubeListBuilder.create().texOffs(60, 78).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent1 = v_head.addOrReplaceChild("tent1", CubeListBuilder.create().texOffs(44, 78).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent2 = v_head.addOrReplaceChild("tent2", CubeListBuilder.create().texOffs(104, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 16.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent3 = v_head.addOrReplaceChild("tent3", CubeListBuilder.create().texOffs(52, 78).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent4 = v_head.addOrReplaceChild("tent4", CubeListBuilder.create().texOffs(68, 78).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_armR = p.addOrReplaceChild("armR", CubeListBuilder.create().texOffs(0, 28).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                PartPose.offsetAndRotation(-13.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.3F));
        PartDefinition v_foreR = v_armR.addOrReplaceChild("foreR", CubeListBuilder.create().texOffs(48, 28).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition v_handR = v_foreR.addOrReplaceChild("handR", CubeListBuilder.create().texOffs(76, 78).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F).texOffs(12, 93).addBox(-2.5F, 3.0F, -2.5F, 1.4F, 5.0F, 1.4F).texOffs(0, 93).addBox(-0.7F, 3.0F, -2.5F, 1.4F, 6.0F, 1.4F).texOffs(18, 93).addBox(1.1F, 3.0F, -2.5F, 1.4F, 5.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_wingR = p.addOrReplaceChild("wingR", CubeListBuilder.create().texOffs(0, 101).addBox(-20.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F).texOffs(28, 46).addBox(-20.0F, 1.0F, -0.25F, 20.0F, 14.0F, 0.5F),
                PartPose.offsetAndRotation(-6.0F, -3.0F, 6.0F, 0.0F, 0.35F, 0.5F));
        PartDefinition v_wingtipR = v_wingR.addOrReplaceChild("wingtipR", CubeListBuilder.create().texOffs(44, 101).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F).texOffs(69, 46).addBox(-14.0F, 1.0F, -0.25F, 14.0F, 14.0F, 0.5F),
                PartPose.offsetAndRotation(-19.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2F));
        PartDefinition v_armL = p.addOrReplaceChild("armL", CubeListBuilder.create().texOffs(24, 28).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                PartPose.offsetAndRotation(13.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.3F));
        PartDefinition v_foreL = v_armL.addOrReplaceChild("foreL", CubeListBuilder.create().texOffs(68, 28).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition v_handL = v_foreL.addOrReplaceChild("handL", CubeListBuilder.create().texOffs(100, 78).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F).texOffs(24, 93).addBox(-2.5F, 3.0F, -2.5F, 1.4F, 5.0F, 1.4F).texOffs(6, 93).addBox(-0.7F, 3.0F, -2.5F, 1.4F, 6.0F, 1.4F).texOffs(30, 93).addBox(1.1F, 3.0F, -2.5F, 1.4F, 5.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_wingL = p.addOrReplaceChild("wingL", CubeListBuilder.create().texOffs(76, 101).addBox(0.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F).texOffs(0, 63).addBox(0.0F, 1.0F, -0.25F, 20.0F, 14.0F, 0.5F),
                PartPose.offsetAndRotation(6.0F, -3.0F, 6.0F, 0.0F, -0.35F, -0.5F));
        PartDefinition v_wingtipL = v_wingL.addOrReplaceChild("wingtipL", CubeListBuilder.create().texOffs(0, 105).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F).texOffs(41, 63).addBox(0.0F, 1.0F, -0.25F, 14.0F, 14.0F, 0.5F),
                PartPose.offsetAndRotation(19.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2F));
        PartDefinition v_legR = p.addOrReplaceChild("legR", CubeListBuilder.create().texOffs(88, 28).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 10.0F, 7.0F).texOffs(70, 63).addBox(-4.5F, 10.0F, -9.0F, 9.0F, 2.0F, 13.0F).texOffs(36, 93).addBox(-4.5F, 10.0F, -12.0F, 2.4F, 2.0F, 3.0F).texOffs(47, 93).addBox(-1.2F, 10.0F, -12.0F, 2.4F, 2.0F, 3.0F).texOffs(58, 93).addBox(2.1F, 10.0F, -12.0F, 2.4F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(-6.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_legL = p.addOrReplaceChild("legL", CubeListBuilder.create().texOffs(0, 46).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 10.0F, 7.0F).texOffs(0, 78).addBox(-4.5F, 10.0F, -9.0F, 9.0F, 2.0F, 13.0F).texOffs(69, 93).addBox(-4.5F, 10.0F, -12.0F, 2.4F, 2.0F, 3.0F).texOffs(80, 93).addBox(-1.2F, 10.0F, -12.0F, 2.4F, 2.0F, 3.0F).texOffs(91, 93).addBox(2.1F, 10.0F, -12.0F, 2.4F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(6.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(CthulhuSon e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        boolean asleep = false;
        float rad = (float) Math.PI / 180.0F;
        float breathe = Mth.sin(age * (asleep ? 0.04F : 0.09F));
        if (asleep) {
            this.head.xRot = 0.55F + breathe * 0.03F;
            this.head.yRot = 0.0F;
            this.armR.xRot = 0.3F; this.armL.xRot = 0.3F;
            this.armR.zRot = 0.15F; this.armL.zRot = -0.15F;
            this.wingR.zRot = -0.9F;
            this.wingtipR.zRot = -0.6F; this.wingtipL.zRot = 0.6F;
        } else {
            this.head.yRot = netHeadYaw * rad * 0.6F;
            this.head.xRot = headPitch * rad * 0.6F;
            float flap = Mth.sin(age * 0.22F);
            this.wingR.zRot = 0.5F + flap * 0.4F;
            this.wingtipR.zRot = 0.2F + flap * 0.25F;
            this.wingtipL.zRot = -(0.2F + flap * 0.25F);
            this.armR.xRot = Mth.cos(age * 0.07F) * 0.12F - 0.3F;
            this.armL.xRot = Mth.cos(age * 0.07F + 1.5F) * 0.12F - 0.3F;
            this.armR.zRot = 0.3F + breathe * 0.04F;
            this.armL.zRot = -0.3F - breathe * 0.04F;
        }
        this.wingL.zRot = -this.wingR.zRot;
        float dangle = asleep ? 0.0F : 0.35F + breathe * 0.05F;
        float walk = Mth.cos(limbSwing * 0.5F) * 0.8F * limbSwingAmount;
        this.legR.xRot = walk + dangle;
        this.legL.xRot = -walk + dangle;
        for (int i = 0; i < 5; i++) {
            this.tents[i].xRot = -0.1F + Mth.sin(age * 0.12F + i * 0.9F) * 0.15F;
            this.tents[i].zRot = Mth.cos(age * 0.1F + i * 1.3F) * 0.12F;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
