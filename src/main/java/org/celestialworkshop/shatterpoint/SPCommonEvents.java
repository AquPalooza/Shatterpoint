package org.celestialworkshop.shatterpoint;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupManager;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupParticleData;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = Shatterpoint.MOD_ID)
public final class SPCommonEvents {

    public static final Set<Entity> PENDING_CRIT_TARGETS = Collections.newSetFromMap(new WeakHashMap<>());

    @SubscribeEvent
    public static void onCriticalHit(CriticalHitEvent event) {
        if (event.isVanillaCritical() && !event.getEntity().level().isClientSide) {
            PENDING_CRIT_TARGETS.add(event.getTarget());
        }
    }

//    @SubscribeEvent
//    public static void onLivingDamage(LivingDamageEvent.Post event) {
//        LivingEntity target = event.getEntity();
//        if (target.level() instanceof ServerLevel serverLevel) {
//            boolean wasCrit = PENDING_CRIT_TARGETS.remove(target);
//            if (event.getNewDamage() <= 0.0F || !(event.getSource().getEntity() instanceof Player)) return;
//
//            Vec3 pos = target.getEyePosition();
//            ResourceLocation damageType = wasCrit ? DamagePopupManager.CRITICAL_DAMAGE_TYPE : event.getSource().typeHolder().unwrapKey().map(ResourceKey::location).orElse(DamagePopupManager.DEFAULT_DAMAGE_TYPE);
//            serverLevel.sendParticles(new DamagePopupParticleData(event.getNewDamage(), damageType), pos.x(), pos.y(), pos.z(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
//        }
//    }
//
//    @SubscribeEvent
//    public static void onLivingHeal(LivingHealEvent event) {
//        LivingEntity entity = event.getEntity();
//        if (entity.level() instanceof ServerLevel serverLevel) {
//            if (event.getAmount() <= 0.0F || entity.getHealth() >= entity.getMaxHealth()) return;
//
//            Vec3 pos = entity.getEyePosition();
//            serverLevel.sendParticles(new DamagePopupParticleData(event.getAmount(), DamagePopupManager.HEALING_TYPE), pos.x(), pos.y(), pos.z(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
//        }
//    }
}
