package org.celestialworkshop.shatterpoint.mixin.compat.astemirlib;

import com.astemir.astemirlib.re.client.model.AstemirModel;
import com.astemir.astemirlib.re.client.model.core.outliner.ModelBone;
import com.astemir.astemirlib.re.client.model.core.system.TransformSystem;
import com.astemir.astemirlib.re.client.model.core.texture.ModelTexture;
import com.astemir.astemirlib.re.client.model.render.pipeline.ModelRenderContext;
import com.astemir.astemirlib.re.client.model.render.renderer.layer.BaseRenderLayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import org.celestialworkshop.shatterpoint.client.overlay.WhiteOverlayManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = BaseRenderLayer.class, remap = false)
public abstract class BaseRenderLayerMixin<T> {

    @Shadow @Final private AstemirModel<T> model;
    @Shadow @Final private ModelBone[] maskBones;

    @Inject(method = "renderModel", at = @At("TAIL"))
    private void shatterpoint$renderWhiteOverlay(T target, TransformSystem<?> transformSystem, ModelRenderContext ctx, ModelTexture texture, RenderType renderType, byte flags, float partialTick, CallbackInfo ci) {
        if (target instanceof LivingEntity living && !living.isInvisible() && !living.isSpectator()) {
            float alpha = WhiteOverlayManager.getWhiteOverlayAlpha(living, partialTick);
            if (alpha <= 0.0F) return;

            int prevOverlay = ctx.getPackedOverlay();
            ctx.setPackedLight(LightTexture.FULL_BRIGHT);
            ctx.setPackedOverlay(WhiteOverlayManager.WHITE_OVERLAY);
            ctx.setColor(1.0F, 1.0F, 1.0F, alpha);
            ctx.setVertexConsumer(ctx.getBufferSource().getBuffer(RenderType.entityTranslucent(texture.path())));
            if (this.maskBones != null) {
                for (ModelBone bone : this.maskBones) {
                    bone.render(transformSystem, ctx);
                }
            } else {
                this.model.renderBones(transformSystem, ctx);
            }
            ctx.setPackedOverlay(prevOverlay);
        }
    }
}
