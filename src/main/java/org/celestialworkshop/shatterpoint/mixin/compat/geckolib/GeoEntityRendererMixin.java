package org.celestialworkshop.shatterpoint.mixin.compat.geckolib;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.celestialworkshop.shatterpoint.client.overlay.WhiteOverlayManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@Pseudo
@Mixin(value = GeoEntityRenderer.class, remap = false)
public abstract class GeoEntityRendererMixin<T extends Entity & GeoAnimatable> {

    @ModifyReturnValue(method = "getPackedOverlay(Lnet/minecraft/world/entity/Entity;FF)I", at = @At("RETURN"))
    private int shatterpoint$getPackedOverlay(int original, T animatable, float u, float partialTick) {
        if (animatable instanceof LivingEntity living && WhiteOverlayManager.shouldRemoveRedOverlay(living)) {
            return OverlayTexture.pack(OverlayTexture.u(u), OverlayTexture.WHITE_OVERLAY_V);
        }
        return original;
    }
}
