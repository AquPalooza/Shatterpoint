package org.celestialworkshop.shatterpoint.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.celestialworkshop.shatterpoint.client.overlay.WhiteOverlayManager;
import org.celestialworkshop.shatterpoint.misc.mixinhelpers.IMixinLivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin implements IMixinLivingEntity {

    @Unique
    private int shatterpoint$hurtFlashTicks;

    @Override
    public int shatterpoint$getHurtFlashTicks() {
        return this.shatterpoint$hurtFlashTicks;
    }

    @Override
    public void shatterpoint$setHurtFlashTicks(int ticks) {
        this.shatterpoint$hurtFlashTicks = ticks;
    }

    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void handleDamageEvent(DamageSource damageSource, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) {
            WhiteOverlayManager.triggerHurtFlash(self);
        }
    }

    @Inject(method = "animateHurt", at = @At("TAIL"))
    private void animateHurt(float yaw, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide) {
            WhiteOverlayManager.triggerHurtFlash(self);
        }
    }

    @Inject(method = "baseTick", at = @At("TAIL"))
    private void baseTick(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide && this.shatterpoint$hurtFlashTicks > 0) {
            this.shatterpoint$hurtFlashTicks--;
        }
    }
}
