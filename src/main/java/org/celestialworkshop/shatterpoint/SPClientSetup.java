package org.celestialworkshop.shatterpoint;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupManager;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupParticle;
import org.celestialworkshop.shatterpoint.config.SPClientConfig;
import org.celestialworkshop.shatterpoint.registry.SPParticleTypes;

@Mod.EventBusSubscriber(modid = Shatterpoint.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SPClientSetup {

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpecial(SPParticleTypes.DAMAGE_POPUP.get(), new DamagePopupParticle.Provider());
    }

    @SubscribeEvent
    public static void onModConfig(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPClientConfig.SPEC) {
            DamagePopupManager.populatePopupColorsConfig();
            DamagePopupManager.populatePopupExpressionsConfig();
        }
    }
}
