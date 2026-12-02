package org.celestialworkshop.shatterpoint.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.celestialworkshop.shatterpoint.Shatterpoint;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupParticleType;

public class SPParticleTypes {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Shatterpoint.MOD_ID);

    public static final RegistryObject<DamagePopupParticleType> DAMAGE_POPUP = PARTICLE_TYPES.register("damage_popup", () -> new DamagePopupParticleType(true));
}
