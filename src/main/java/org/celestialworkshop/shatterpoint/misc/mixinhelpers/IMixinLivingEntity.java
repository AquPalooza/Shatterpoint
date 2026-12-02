package org.celestialworkshop.shatterpoint.misc.mixinhelpers;

import net.minecraft.world.entity.LivingEntity;

public interface IMixinLivingEntity {

    int shatterpoint$getHurtFlashTicks();

    void shatterpoint$setHurtFlashTicks(int ticks);

    static int getHurtFlashTicks(LivingEntity entity) {
        if (entity instanceof IMixinLivingEntity duck) {
            return duck.shatterpoint$getHurtFlashTicks();
        }
        return 0;
    }

    static void setHurtFlashTicks(LivingEntity entity, int ticks) {
        if (entity instanceof IMixinLivingEntity duck) {
            duck.shatterpoint$setHurtFlashTicks(ticks);
        }
    }
}
