package org.celestialworkshop.shatterpoint.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.celestialworkshop.shatterpoint.Shatterpoint;

public class SPSoundEvents {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, Shatterpoint.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> PUNCH = SOUND_EVENTS.register("punch", () -> SoundEvent.createVariableRangeEvent(Shatterpoint.id("punch")));
}
