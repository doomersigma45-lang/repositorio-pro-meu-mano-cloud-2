package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cthulhu.Cthulhu;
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
 * Modelo do Cthulhu pai (gerado por tools/gerar_cthulhu.py; desenho e textura feitos por IA, inspirados nas imagens
 * enviadas): peito e barriga menores e oito tentaculos no lugar das pernas. Escala 6.1x no renderizador = 16 blocos.
 * Textura 128x128.
 */
public class CthulhuModel extends EntityModel<Cthulhu> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "cthulhu"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart armR;
    private final ModelPart armL;
    private final ModelPart wingR;
    private final ModelPart wingL;
    private final ModelPart wingtipR;
    private final ModelPart wingtipL;
    private final ModelPart[] tents = new ModelPart[5];
    private final ModelPart[] legs = new ModelPart[8];
    private final ModelPart[] legTips = new ModelPart[8];

    public CthulhuModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.armR = root.getChild("armR");
        this.armL = root.getChild("armL");
        this.wingR = root.getChild("wingR");
        this.wingL = root.getChild("wingL");
        this.wingtipR = this.wingR.getChild("wingtipR");
        this.wingtipL = this.wingL.getChild("wingtipL");
        for (int i = 0; i < 5; i++) {
            this.tents[i] = this.head.getChild("tent" + i);
        }
        for (int i = 0; i < 8; i++) {
            this.legs[i] = root.getChild("leg" + i);
            this.legTips[i] = this.legs[i].getChild("legtip" + i);
        }
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_chest = p.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 20).addBox(-8.0F, -8.0F, -4.5F, 16.0F, 8.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_belly = p.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(90, 20).addBox(-5.5F, 0.0F, -3.5F, 11.0F, 8.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_head = p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F),
                PartPose.offsetAndRotation(0.0F, -8.0F, -6.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent0 = v_head.addOrReplaceChild("tent0", CubeListBuilder.create().texOffs(24, 67).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(-4.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent1 = v_head.addOrReplaceChild("tent1", CubeListBuilder.create().texOffs(29, 52).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent2 = v_head.addOrReplaceChild("tent2", CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 16.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent3 = v_head.addOrReplaceChild("tent3", CubeListBuilder.create().texOffs(37, 52).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tent4 = v_head.addOrReplaceChild("tent4", CubeListBuilder.create().texOffs(32, 67).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F),
                PartPose.offsetAndRotation(4.0F, -2.0F, -4.5F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_armR = p.addOrReplaceChild("armR", CubeListBuilder.create().texOffs(48, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                PartPose.offsetAndRotation(-11.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.3F));
        PartDefinition v_foreR = v_armR.addOrReplaceChild("foreR", CubeListBuilder.create().texOffs(50, 20).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition v_handR = v_foreR.addOrReplaceChild("handR", CubeListBuilder.create().texOffs(0, 79).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F).texOffs(60, 79).addBox(-2.5F, 3.0F, -2.5F, 1.4F, 5.0F, 1.4F).texOffs(48, 79).addBox(-0.7F, 3.0F, -2.5F, 1.4F, 6.0F, 1.4F).texOffs(66, 79).addBox(1.1F, 3.0F, -2.5F, 1.4F, 5.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_wingR = p.addOrReplaceChild("wingR", CubeListBuilder.create().texOffs(84, 79).addBox(-20.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F).texOffs(0, 37).addBox(-20.0F, 1.0F, -0.25F, 20.0F, 14.0F, 0.5F),
                PartPose.offsetAndRotation(-6.0F, -6.0F, 6.0F, 0.0F, 0.35F, 0.5F));
        PartDefinition v_wingtipR = v_wingR.addOrReplaceChild("wingtipR", CubeListBuilder.create().texOffs(0, 88).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F).texOffs(41, 37).addBox(-14.0F, 1.0F, -0.25F, 14.0F, 14.0F, 0.5F),
                PartPose.offsetAndRotation(-19.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2F));
        PartDefinition v_armL = p.addOrReplaceChild("armL", CubeListBuilder.create().texOffs(72, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 12.0F, 6.0F),
                PartPose.offsetAndRotation(11.0F, -6.0F, 0.0F, 0.0F, 0.0F, -0.3F));
        PartDefinition v_foreL = v_armL.addOrReplaceChild("foreL", CubeListBuilder.create().texOffs(70, 20).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.6F, 0.0F, 0.0F));
        PartDefinition v_handL = v_foreL.addOrReplaceChild("handL", CubeListBuilder.create().texOffs(24, 79).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F).texOffs(72, 79).addBox(-2.5F, 3.0F, -2.5F, 1.4F, 5.0F, 1.4F).texOffs(54, 79).addBox(-0.7F, 3.0F, -2.5F, 1.4F, 6.0F, 1.4F).texOffs(78, 79).addBox(1.1F, 3.0F, -2.5F, 1.4F, 5.0F, 1.4F),
                PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_wingL = p.addOrReplaceChild("wingL", CubeListBuilder.create().texOffs(32, 88).addBox(0.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F).texOffs(70, 37).addBox(0.0F, 1.0F, -0.25F, 20.0F, 14.0F, 0.5F),
                PartPose.offsetAndRotation(6.0F, -6.0F, 6.0F, 0.0F, -0.35F, -0.5F));
        PartDefinition v_wingtipL = v_wingL.addOrReplaceChild("wingtipL", CubeListBuilder.create().texOffs(76, 88).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F).texOffs(0, 52).addBox(0.0F, 1.0F, -0.25F, 14.0F, 14.0F, 0.5F),
                PartPose.offsetAndRotation(19.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2F));
        PartDefinition v_leg0 = p.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(45, 52).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(3.5F, 8.0F, 0.0F, 0.0F, 0.0F, -0.15F));
        PartDefinition v_legtip0 = v_leg0.addOrReplaceChild("legtip0", CubeListBuilder.create().texOffs(40, 67).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 7.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_leg1 = p.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(57, 52).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(2.4748737341529163F, 8.0F, 2.474873734152916F, 0.10606601717798211F, 0.0F, -0.10606601717798213F));
        PartDefinition v_legtip1 = v_leg1.addOrReplaceChild("legtip1", CubeListBuilder.create().texOffs(50, 67).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 7.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_leg2 = p.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(69, 52).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(2.143131898507868e-16F, 8.0F, 3.5F, 0.15F, 0.0F, -9.184850993605149e-18F));
        PartDefinition v_legtip2 = v_leg2.addOrReplaceChild("legtip2", CubeListBuilder.create().texOffs(60, 67).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 7.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_leg3 = p.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(81, 52).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-2.474873734152916F, 8.0F, 2.4748737341529163F, 0.10606601717798213F, 0.0F, 0.10606601717798211F));
        PartDefinition v_legtip3 = v_leg3.addOrReplaceChild("legtip3", CubeListBuilder.create().texOffs(70, 67).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 7.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_leg4 = p.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(93, 52).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-3.5F, 8.0F, 4.286263797015736e-16F, 1.8369701987210297e-17F, 0.0F, 0.15F));
        PartDefinition v_legtip4 = v_leg4.addOrReplaceChild("legtip4", CubeListBuilder.create().texOffs(80, 67).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 7.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_leg5 = p.addOrReplaceChild("leg5", CubeListBuilder.create().texOffs(105, 52).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-2.474873734152917F, 8.0F, -2.474873734152916F, -0.10606601717798211F, 0.0F, 0.10606601717798216F));
        PartDefinition v_legtip5 = v_leg5.addOrReplaceChild("legtip5", CubeListBuilder.create().texOffs(90, 67).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 7.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_leg6 = p.addOrReplaceChild("leg6", CubeListBuilder.create().texOffs(0, 67).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(-6.429395695523604e-16F, 8.0F, -3.5F, -0.15F, 0.0F, 2.7554552980815445e-17F));
        PartDefinition v_legtip6 = v_leg6.addOrReplaceChild("legtip6", CubeListBuilder.create().texOffs(100, 67).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 7.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_leg7 = p.addOrReplaceChild("leg7", CubeListBuilder.create().texOffs(12, 67).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                PartPose.offsetAndRotation(2.474873734152916F, 8.0F, -2.474873734152917F, -0.10606601717798216F, 0.0F, -0.1060660171779821F));
        PartDefinition v_legtip7 = v_leg7.addOrReplaceChild("legtip7", CubeListBuilder.create().texOffs(110, 67).addBox(-1.2F, 0.0F, -1.2F, 2.4F, 7.0F, 2.4F),
                PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(Cthulhu e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        boolean asleep = e.isDormant();
        float rad = (float) Math.PI / 180.0F;
        float breathe = Mth.sin(age * (asleep ? 0.04F : 0.09F));
        if (asleep) {
            this.head.xRot = 0.55F + breathe * 0.03F;
            this.head.yRot = 0.0F;
            this.armR.xRot = 0.3F;
            this.armL.xRot = 0.3F;
            this.armR.zRot = 0.15F;
            this.armL.zRot = -0.15F;
            this.wingR.zRot = -0.9F;
            this.wingtipR.zRot = -0.6F;
            this.wingtipL.zRot = 0.6F;
        } else {
            this.head.yRot = netHeadYaw * rad * 0.6F;
            this.head.xRot = headPitch * rad * 0.6F;
            float flap = Mth.sin(age * 0.2F);
            this.wingR.zRot = 0.5F + flap * 0.4F;
            this.wingtipR.zRot = 0.2F + flap * 0.25F;
            this.wingtipL.zRot = -(0.2F + flap * 0.25F);
            this.armR.xRot = Mth.cos(age * 0.07F) * 0.12F - 0.3F;
            this.armL.xRot = Mth.cos(age * 0.07F + 1.5F) * 0.12F - 0.3F;
            this.armR.zRot = 0.3F + breathe * 0.04F;
            this.armL.zRot = -0.3F - breathe * 0.04F;
        }
        this.wingL.zRot = -this.wingR.zRot;
        for (int i = 0; i < 5; i++) {
            this.tents[i].xRot = -0.1F + Mth.sin(age * 0.12F + i * 0.9F) * 0.15F;
            this.tents[i].zRot = Mth.cos(age * 0.1F + i * 1.3F) * 0.12F;
        }
        float amp = asleep ? 0.12F : 0.3F;
        float speed = asleep ? 0.05F : 0.14F;
        for (int i = 0; i < 8; i++) {
            float ph = i * 0.8F;
            this.legs[i].xRot = Mth.sin(age * speed + ph) * amp + (float) Math.sin(i * Math.PI / 4.0D) * 0.15F;
            this.legs[i].zRot = Mth.cos(age * speed + ph) * amp - (float) Math.cos(i * Math.PI / 4.0D) * 0.15F;
            this.legTips[i].xRot = Mth.sin(age * speed + ph + 1.2F) * amp * 1.5F;
            this.legTips[i].zRot = Mth.cos(age * speed + ph + 1.2F) * amp;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
