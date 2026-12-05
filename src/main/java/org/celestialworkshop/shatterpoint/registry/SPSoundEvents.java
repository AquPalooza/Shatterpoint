package org.celestialworkshop.shatterpoint.registry;

import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.celestialworkshop.shatterpoint.Shatterpoint;

public class SPSoundEvents {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Shatterpoint.MOD_ID);

    public static final RegistryObject<SoundEvent> PUNCH = SOUND_EVENTS.register("punch", () -> SoundEvent.createVariableRangeEvent(Shatterpoint.id("punch")));
}
