package org.celestialworkshop.shatterpoint.client.popup;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.celestialworkshop.shatterpoint.registry.SPParticleTypes;
import org.jetbrains.annotations.NotNull;

public record DamagePopupParticleData(float damage, ResourceLocation damageType) implements ParticleOptions {

    public static final MapCodec<DamagePopupParticleData> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.FLOAT.fieldOf("damage").forGetter(DamagePopupParticleData::damage),
        ResourceLocation.CODEC.fieldOf("damageType").forGetter(DamagePopupParticleData::damageType)
    ).apply(instance, DamagePopupParticleData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DamagePopupParticleData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.FLOAT, DamagePopupParticleData::damage,
        ResourceLocation.STREAM_CODEC, DamagePopupParticleData::damageType,
        DamagePopupParticleData::new
    );

    @Override
    public @NotNull ParticleType<?> getType() {
        return SPParticleTypes.DAMAGE_POPUP.get();
    }
}
