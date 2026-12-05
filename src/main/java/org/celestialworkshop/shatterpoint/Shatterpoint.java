package org.celestialworkshop.shatterpoint;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.celestialworkshop.shatterpoint.compat.geckolib.GeckoLibCompat;
import org.celestialworkshop.shatterpoint.config.SPClientConfig;
import org.celestialworkshop.shatterpoint.registry.SPParticleTypes;
import org.celestialworkshop.shatterpoint.registry.SPSoundEvents;
import org.slf4j.Logger;

@Mod(Shatterpoint.MOD_ID)
public final class Shatterpoint {

    public static final String MOD_ID = "shatterpoint";
    public static final String MOD_NAME = "Shatterpoint";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Shatterpoint(IEventBus modEventBus, ModContainer modContainer) {
        SPParticleTypes.PARTICLE_TYPES.register(modEventBus);
        SPSoundEvents.SOUND_EVENTS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.CLIENT, SPClientConfig.SPEC, "shatterpoint/shatterpoint-client.toml");

        if (FMLEnvironment.dist == Dist.CLIENT) {
            if (ModList.get().isLoaded("geckolib")) {
                GeckoLibCompat.register();
            }
        }
    }

    public static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
