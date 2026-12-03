package org.celestialworkshop.shatterpoint.client.popup;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public class DamagePopupParticleType extends ParticleType<DamagePopupParticleData> {

    public DamagePopupParticleType(boolean overrideLimiter) {
        super(overrideLimiter);
    }

    @Override
    public @NotNull MapCodec<DamagePopupParticleData> codec() {
        return DamagePopupParticleData.CODEC;
    }

    @Override
    public @NotNull StreamCodec<? super RegistryFriendlyByteBuf, DamagePopupParticleData> streamCodec() {
        return DamagePopupParticleData.STREAM_CODEC;
    }
}
