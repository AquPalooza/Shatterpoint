package org.celestialworkshop.shatterpoint.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.celestialworkshop.shatterpoint.SPCommonEvents;
import org.celestialworkshop.shatterpoint.client.overlay.WhiteOverlayManager;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupManager;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupParticleData;
import org.celestialworkshop.shatterpoint.config.SPClientConfig;
import org.celestialworkshop.shatterpoint.misc.mixinhelpers.IMixinLivingEntity;
import org.celestialworkshop.shatterpoint.registry.SPSoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements IMixinLivingEntity {

    public LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow
    protected abstract float getSoundVolume();

    @Shadow
    public abstract float getVoicePitch();

    @Shadow
    @Nullable
    protected abstract SoundEvent getHurtSound(DamageSource damageSource);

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

    @Inject(method = "actuallyHurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/CombatTracker;recordDamage(Lnet/minecraft/world/damagesource/DamageSource;F)V", shift = At.Shift.AFTER))
    private void actuallyHurt(DamageSource damageSource, float damageAmount, CallbackInfo ci, @Local(ordinal = 1) float finalizedDamageAmount) {

        LivingEntity target = (LivingEntity) (Object) this;

        if (target.level() instanceof ServerLevel serverLevel) {
            boolean wasCrit = SPCommonEvents.PENDING_CRIT_TARGETS.remove(target);
            if (damageSource.getEntity() instanceof Player) {

                Vec3 pos = target.getEyePosition();
                ResourceLocation damageType = wasCrit ? DamagePopupManager.CRITICAL_DAMAGE_TYPE : damageSource.typeHolder().unwrapKey().map(ResourceKey::location).orElse(DamagePopupManager.DEFAULT_DAMAGE_TYPE);
                serverLevel.sendParticles(new DamagePopupParticleData(finalizedDamageAmount, damageType), pos.x(), pos.y(), pos.z(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Inject(method = "heal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V", shift = At.Shift.AFTER))
    private void heal(float healAmount, CallbackInfo ci) {

        LivingEntity entity = (LivingEntity) (Object) this;

        if (entity.level() instanceof ServerLevel serverLevel) {
            if (healAmount > 0.0F && entity.getHealth() < entity.getMaxHealth()) {
                Vec3 pos = entity.getEyePosition();
                serverLevel.sendParticles(new DamagePopupParticleData(healAmount, DamagePopupManager.HEALING_TYPE), pos.x(), pos.y(), pos.z(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }

        }
    }

    @Inject(method = "playHurtSound", at = @At("HEAD"), cancellable = true)
    private void playHurtSound(DamageSource source, CallbackInfo ci) {
        if (SPClientConfig.ENABLE_PUNCH_SOUND.get()) {
            this.playSound(SPSoundEvents.PUNCH.get(), this.getSoundVolume(), this.getVoicePitch());
        }

        if (!SPClientConfig.ENABLE_GENERIC_HURT_SOUND.get() && this.getHurtSound(source) == SoundEvents.GENERIC_HURT) {
            ci.cancel();
        }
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
