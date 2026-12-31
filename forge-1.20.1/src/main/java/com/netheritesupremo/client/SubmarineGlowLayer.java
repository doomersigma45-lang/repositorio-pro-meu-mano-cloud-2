package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.cavebiome.Submarine;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Lanternas do submarino: brilham no escuro (textura so com as lampadas). */
public class SubmarineGlowLayer extends RenderLayer<Submarine, SubmarineModel> {
    private static final ResourceLocation GLOW = new ResourceLocation(NetheriteSupremo.MODID, "textures/entity/submarine_glow.png");

    public SubmarineGlowLayer(RenderLayerParent<Submarine, SubmarineModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, Submarine entity, float limbSwing, float limbSwingAmount,
            float partialTick, float age, float netHeadYaw, float headPitch) {
        this.getParentModel().renderToBuffer(pose, buffer.getBuffer(RenderType.eyes(GLOW)), 15728640, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
