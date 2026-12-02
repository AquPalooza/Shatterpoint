package org.celestialworkshop.shatterpoint.client.popup;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import org.celestialworkshop.shatterpoint.registry.SPParticleTypes;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public record DamagePopupParticleData(float damage, ResourceLocation damageType) implements ParticleOptions {

    public static final Codec<DamagePopupParticleData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.FLOAT.fieldOf("damage").forGetter(DamagePopupParticleData::damage),
        ResourceLocation.CODEC.fieldOf("damageType").forGetter(DamagePopupParticleData::damageType)
    ).apply(instance, DamagePopupParticleData::new));

    @SuppressWarnings("deprecation")
    public static final Deserializer<DamagePopupParticleData> DESERIALIZER = new Deserializer<>() {

        @Override
        public @NotNull DamagePopupParticleData fromCommand(@NotNull ParticleType<DamagePopupParticleData> particleType, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float damage = reader.readFloat();
            reader.expect(' ');
            String damageType = reader.readString();
            return new DamagePopupParticleData(damage, ResourceLocation.tryParse(damageType));
        }

        @Override
        public @NotNull DamagePopupParticleData fromNetwork(@NotNull ParticleType<DamagePopupParticleData> particleType, FriendlyByteBuf buffer) {
            float damage = buffer.readFloat();
            ResourceLocation damageType = buffer.readBoolean() ? buffer.readResourceLocation() : null;
            return new DamagePopupParticleData(damage, damageType);
        }
    };

    @Override
    public @NotNull String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %s", ForgeRegistries.PARTICLE_TYPES.getKey(this.getType()), this.damage, this.damageType);
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.damage);
        buffer.writeBoolean(this.damageType != null);
        if (this.damageType != null) {
            buffer.writeResourceLocation(this.damageType);
        }
    }

    @Override
    public @NotNull ParticleType<?> getType() {
        return SPParticleTypes.DAMAGE_POPUP.get();
    }
}
