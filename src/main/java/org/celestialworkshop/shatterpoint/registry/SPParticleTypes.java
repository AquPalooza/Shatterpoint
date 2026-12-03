package org.celestialworkshop.shatterpoint.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.celestialworkshop.shatterpoint.Shatterpoint;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupParticleType;

public class SPParticleTypes {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, Shatterpoint.MOD_ID);

    public static final DeferredHolder<ParticleType<?>, DamagePopupParticleType> DAMAGE_POPUP = PARTICLE_TYPES.register("damage_popup", () -> new DamagePopupParticleType(true));
}
