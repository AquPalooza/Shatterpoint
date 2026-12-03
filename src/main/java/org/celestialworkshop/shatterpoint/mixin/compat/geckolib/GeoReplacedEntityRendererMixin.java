package org.celestialworkshop.shatterpoint.mixin.compat.geckolib;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.celestialworkshop.shatterpoint.client.overlay.WhiteOverlayManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;

@Pseudo
@Mixin(value = GeoReplacedEntityRenderer.class, remap = false)
public abstract class GeoReplacedEntityRendererMixin<E extends Entity, T extends GeoAnimatable> {

    @Shadow
    protected E currentEntity;

    @ModifyReturnValue(method = "getPackedOverlay(Lsoftware/bernie/geckolib/animatable/GeoAnimatable;FF)I", at = @At("RETURN"))
    private int shatterpoint$removeRedHurtOverlay(int original, T animatable, float u, float partialTick) {
        if (this.currentEntity instanceof LivingEntity living && WhiteOverlayManager.shouldRemoveRedOverlay(living)) {
            return OverlayTexture.pack(OverlayTexture.u(u), OverlayTexture.WHITE_OVERLAY_V);
        }
        return original;
    }
}
