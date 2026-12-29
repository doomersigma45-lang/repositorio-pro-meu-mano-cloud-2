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
//@@PARTS@@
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
