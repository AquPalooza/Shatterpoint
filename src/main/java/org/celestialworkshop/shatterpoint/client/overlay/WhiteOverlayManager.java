package org.celestialworkshop.shatterpoint.client.overlay;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import org.celestialworkshop.shatterpoint.config.SPClientConfig;
import org.celestialworkshop.shatterpoint.misc.mixinhelpers.IMixinLivingEntity;

public class WhiteOverlayManager {

    public static final int WHITE_OVERLAY = OverlayTexture.pack(OverlayTexture.u(1.0F), OverlayTexture.WHITE_OVERLAY_V);

    public static void triggerHurtFlash(LivingEntity entity) {
        int duration = SPClientConfig.WHITE_OVERLAY_DURATION.get();
        if (!SPClientConfig.ENABLE_WHITE_OVERLAY.get() || entity.deathTime > 0 || duration <= 0) return;

        IMixinLivingEntity.setHurtFlashTicks(entity, duration);
    }

    public static boolean shouldRemoveRedOverlay(LivingEntity entity) {
        return !SPClientConfig.ENABLE_RED_OVERLAY.get() && entity.hurtTime > 0 && entity.deathTime <= 0;
    }

    public static float getWhiteOverlayAlpha(LivingEntity entity, float partialTick) {
        int ticks = IMixinLivingEntity.getHurtFlashTicks(entity);
        int duration = SPClientConfig.WHITE_OVERLAY_DURATION.get();
        float transparency = SPClientConfig.WHITE_OVERLAY_TRANSPARENCY.get().floatValue();
        float progress = 1.0F - Math.max(0.0F, ticks - partialTick) / duration;

        if (!SPClientConfig.ENABLE_WHITE_OVERLAY.get() || entity.deathTime > 0 || ticks <= 0 || duration <= 0 || transparency <= 0.0F || progress >= 1.0F) {
            return 0.0F;
        }

        if (SPClientConfig.WHITE_OVERLAY_OVERLAY_MODE.get() == WhiteOverlayMode.WHITE_FADE_OUT) {
            return transparency * (1.0F - progress);
        }

        return (int) (progress * SPClientConfig.WHITE_OVERLAY_FLASH_COUNT.get() * 2.0F) % 2 == 0 ? transparency : 0.0F;
    }

    public static <T extends LivingEntity, M extends EntityModel<T>> void renderVanillaOverlay(LivingEntityRenderer<T, M> renderer, T entity, float partialTicks, PoseStack poseStack,MultiBufferSource bufferSource) {
        if (entity.isInvisible() || entity.isSpectator()) return;

        float alpha = getWhiteOverlayAlpha(entity, partialTicks);
        if (alpha <= 0.0F) return;

        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityTranslucent(renderer.getTextureLocation(entity)));
        renderer.getModel().renderToBuffer(poseStack, vertexConsumer, LightTexture.FULL_BRIGHT, WHITE_OVERLAY, FastColor.ARGB32.colorFromFloat(alpha, 1.0F, 1.0F, 1.0F));
    }
}
