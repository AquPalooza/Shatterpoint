package org.celestialworkshop.shatterpoint;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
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

    public Shatterpoint(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        SPParticleTypes.PARTICLE_TYPES.register(modEventBus);
        SPSoundEvents.SOUND_EVENTS.register(modEventBus);

        context.registerConfig(ModConfig.Type.CLIENT, SPClientConfig.SPEC, "shatterpoint/shatterpoint-client.toml");

        if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("geckolib")) {
            GeckoLibCompat.register();
        }
    }

    public static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
