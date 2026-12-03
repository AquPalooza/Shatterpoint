package org.celestialworkshop.shatterpoint;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupManager;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupParticle;
import org.celestialworkshop.shatterpoint.config.SPClientConfig;
import org.celestialworkshop.shatterpoint.registry.SPParticleTypes;

@EventBusSubscriber(modid = Shatterpoint.MOD_ID, value = Dist.CLIENT)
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
