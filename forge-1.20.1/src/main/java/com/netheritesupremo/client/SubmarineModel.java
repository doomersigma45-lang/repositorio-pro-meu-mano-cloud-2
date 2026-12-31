package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.Submarine;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Submarino amarelo com cupula de vidro e helice (gerado por tools/gerar_oceano_modelos.py; IA). 128x128. */
public class SubmarineModel extends EntityModel<Submarine> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "submarine"), "main");

    private final ModelPart root;
    private final ModelPart prop;

    public SubmarineModel(ModelPart root) {
        super(RenderType::entityTranslucentCull);
        this.root = root;
        this.prop = root.getChild("prop");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        PartDefinition v_hull = p.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -14.0F, -15.0F, 18.0F, 14.0F, 30.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_nose = p.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(54, 44).addBox(-6.0F, -11.0F, -20.0F, 12.0F, 10.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_tail = p.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 62).addBox(-5.0F, -11.0F, 15.0F, 10.0F, 8.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_dome = p.addOrReplaceChild("dome", CubeListBuilder.create().texOffs(0, 44).addBox(-6.0F, -6.0F, -12.0F, 12.0F, 6.0F, 12.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_fin = p.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(88, 44).addBox(-1.0F, -8.0F, 0.0F, 2.0F, 8.0F, 7.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, 11.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_finL = p.addOrReplaceChild("finL", CubeListBuilder.create().texOffs(32, 62).addBox(9.0F, -1.0F, -3.0F, 7.0F, 2.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 19.0F, 9.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_finR = p.addOrReplaceChild("finR", CubeListBuilder.create().texOffs(62, 62).addBox(-16.0F, -1.0F, -3.0F, 7.0F, 2.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 19.0F, 9.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_lamp = p.addOrReplaceChild("lamp", CubeListBuilder.create().texOffs(104, 62).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 18.0F, -20.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_hub = p.addOrReplaceChild("hub", CubeListBuilder.create().texOffs(92, 62).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, 21.0F, 0.0F, 0.0F, 0.0F));
        PartDefinition v_prop = p.addOrReplaceChild("prop", CubeListBuilder.create().texOffs(48, 44).addBox(-1.0F, -8.0F, 0.0F, 2.0F, 16.0F, 1.0F).texOffs(0, 76).addBox(-8.0F, -1.0F, 0.0F, 16.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 17.0F, 24.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(Submarine e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        this.prop.zRot = e.isThrusting() ? age * 1.1F : age * 0.06F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
        this.root.render(pose, vc, light, overlay, r, g, b, a);
    }
}
