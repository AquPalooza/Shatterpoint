package org.celestialworkshop.shatterpoint.client.popup;

import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;

public class DamagePopupParticleType extends ParticleType<DamagePopupParticleData> {

    public DamagePopupParticleType(boolean overrideLimiter) {
        super(overrideLimiter, DamagePopupParticleData.DESERIALIZER);
    }

    @Override
    public Codec<DamagePopupParticleData> codec() {
        return DamagePopupParticleData.CODEC;
    }
}
