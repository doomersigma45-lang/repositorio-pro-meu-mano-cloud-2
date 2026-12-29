package com.netheritesupremo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.netheritesupremo.NetheriteSupremo;
import com.netheritesupremo.coven.Coven;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Desenha o Jetpack (tanques e bocais) nas costas do jogador que o veste no peitoral. */
public class JetpackLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final JetpackModel model;

    public JetpackLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet models) {
        super(parent);
        this.model = new JetpackModel(models.bakeLayer(JetpackModel.LAYER));
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player, float limbSwing,
            float limbSwingAmount, float partialTick, float age, float netHeadYaw, float headPitch) {
        if (!player.getItemBySlot(EquipmentSlot.CHEST).is(Coven.JETPACK.get())) {
            return;
        }
        pose.pushPose();
        this.getParentModel().body.translateAndRotate(pose);
        this.model.render(pose, buffer.getBuffer(RenderType.entityCutoutNoCull(JetpackModel.TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    @Mod.EventBusSubscriber(modid = NetheriteSupremo.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Events {
        private Events() {
        }

        @SubscribeEvent
        public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
            for (String skin : new String[] {"default", "slim"}) {
                Object found = event.getSkin(skin);
                if (found instanceof PlayerRenderer renderer) {
                    renderer.addLayer(new JetpackLayer(renderer, event.getEntityModels()));
                }
            }
        }
    }
}
