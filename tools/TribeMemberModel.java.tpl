package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.tribe.TribeMember;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/** Ajudante da Tribo: corpo pequeno e mascara de madeira grande (gerado por tools/gerar_tribo.py; IA). 128x64. */
public class TribeMemberModel extends HumanoidModel<TribeMember> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "tribe_member"), "main");

    public TribeMemberModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
//@@PARTS@@
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(TribeMember e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        this.rightArmPose = e.isArcher() && e.isAggressive() ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.ITEM;
        super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
    }
}
