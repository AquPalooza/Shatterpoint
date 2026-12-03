package org.celestialworkshop.shatterpoint.compat.geckolib;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.celestialworkshop.shatterpoint.client.overlay.WhiteOverlayManager;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.event.GeoRenderEvent;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class GeckoLibCompat {

    private GeckoLibCompat() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.register(GeckoLibCompat.class);
    }

    @SubscribeEvent
    public static void onCompileEntityRenderLayers(GeoRenderEvent.Entity.CompileRenderLayers event) {
        event.addLayer(new WhiteHurtOverlayGeoLayer<>(event.getRenderer()));
    }

    @SubscribeEvent
    public static void onCompileReplacedEntityRenderLayers(GeoRenderEvent.ReplacedEntity.CompileRenderLayers event) {
        event.addLayer(new WhiteHurtOverlayGeoLayer<>(event.getRenderer()));
    }

    public static class WhiteHurtOverlayGeoLayer<T extends GeoAnimatable> extends GeoRenderLayer<T> {

        public WhiteHurtOverlayGeoLayer(GeoRenderer<T> entityRendererIn) {
            super(entityRendererIn);
        }

        @Override
        public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
            LivingEntity living = this.resolveLivingEntity(animatable);
            if (living == null || living.isInvisible() || living.isSpectator()) return;

            float alpha = WhiteOverlayManager.getWhiteOverlayAlpha(living, partialTick);
            if (alpha <= 0.0F) return;

            RenderType overlayType = RenderType.entityTranslucent(this.getTextureResource(animatable));
            this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, overlayType, bufferSource.getBuffer(overlayType), partialTick, LightTexture.FULL_BRIGHT, WhiteOverlayManager.WHITE_OVERLAY, FastColor.ARGB32.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F));
        }

        private LivingEntity resolveLivingEntity(T animatable) {
            if (animatable instanceof LivingEntity living) {
                return living;
            }
            if (this.getRenderer() instanceof GeoReplacedEntityRenderer<?, ?> replaced && replaced.getCurrentEntity() instanceof LivingEntity living) {
                return living;
            }
            return null;
        }
    }
}
