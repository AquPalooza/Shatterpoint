package org.celestialworkshop.shatterpoint.mixin.compat.astemirlib;

import com.astemir.astemirlib.re.client.model.render.renderer.AstemirEntityRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.celestialworkshop.shatterpoint.client.overlay.WhiteOverlayManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(AstemirEntityRenderer.class)
public abstract class AstemirEntityRendererMixin<T extends Entity> {

    @ModifyExpressionValue(
        method = "render(Lnet/minecraft/world/entity/Entity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(value = "INVOKE", target = "Lcom/astemir/astemirlib/re/client/model/render/component/OverlayComponent;pack(Ljava/lang/Object;F)I", remap = false)
    )
    private int shatterpoint$removeRedHurtOverlay(int original, @Local(argsOnly = true) T entity) {
        if (entity instanceof LivingEntity living && WhiteOverlayManager.shouldRemoveRedOverlay(living)) {
            return OverlayTexture.NO_OVERLAY;
        }
        return original;
    }
}
