package com.netheritesupremo.client;

import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.LimeMonster;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Lime Monster / Lemon Monster: esqueletico, 3 blocos de altura, bracos retorcidos (gerado por tools/gerar_oceano_modelos.py; IA). 64x64. */
public class LimeMonsterModel extends HumanoidModel<LimeMonster> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(NetheriteSupremo.MODID, "lime_monster"), "main");

    public LimeMonsterModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
//@@PARTS@@
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LimeMonster e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        super.setupAnim(e, limbSwing, limbSwingAmount, age, netHeadYaw, headPitch);
        if (e.isAggressive()) {
            AnimationUtils.animateZombieArms(this.leftArm, this.rightArm, true, this.attackTime, age);
        } else {
            this.rightArm.zRot += 0.08F + Mth.cos(age * 0.07F) * 0.05F;
            this.leftArm.zRot -= 0.08F + Mth.cos(age * 0.07F + 1.3F) * 0.05F;
            this.rightArm.xRot += Mth.sin(age * 0.05F) * 0.06F;
        }
        this.head.zRot = Mth.sin(age * 0.04F) * 0.05F;
    }
}
