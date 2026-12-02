package org.celestialworkshop.shatterpoint.client.popup;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.celestialworkshop.shatterpoint.Shatterpoint;
import org.celestialworkshop.shatterpoint.config.SPClientConfig;

import java.util.ArrayList;
import java.util.List;

public class DamagePopupManager {

    public static final Object2ObjectMap<ResourceLocation, Vec3i> POPUP_COLORS = new Object2ObjectArrayMap<>();
    public static final Object2ObjectMap<ResourceLocation, List<String>> POPUP_EXPRESSIONS = new Object2ObjectArrayMap<>();

    public static final ResourceLocation DEFAULT_DAMAGE_TYPE = Shatterpoint.id("default");
    public static final ResourceLocation CRITICAL_DAMAGE_TYPE = Shatterpoint.id("critical");
    public static final ResourceLocation HEALING_TYPE = Shatterpoint.id("heal");

    public static void populatePopupColorsConfig() {
        POPUP_COLORS.clear();
        for (String entry : SPClientConfig.DAMAGE_TYPE_POPUP_COLORS.get()) {
            try {
                String[] parts = entry.split("[=,]");
                POPUP_COLORS.put(ResourceLocation.parse(parts[0].trim()),
                    new Vec3i(
                        Mth.clamp(Integer.parseInt(parts[1].trim()), 0, 255),
                        Mth.clamp(Integer.parseInt(parts[2].trim()), 0, 255),
                        Mth.clamp(Integer.parseInt(parts[3].trim()), 0, 255)
                    )
                );
            } catch (Exception e) {
                Shatterpoint.LOGGER.warn("Invalid Damage Source Colors entry '{}'; expected 'namespace:damage_type=r,g,b'", entry);
            }
        }
    }

    public static void populatePopupExpressionsConfig() {
        POPUP_EXPRESSIONS.clear();
        for (String entry : SPClientConfig.DAMAGE_TYPE_POPUP_EXPRESSIONS.get()) {
            try {
                String[] parts = entry.split("=", 2);
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Missing '='");
                }
                List<String> expressions = new ArrayList<>();
                for (String raw : parts[1].split(",")) {
                    String word = raw.trim();
                    if (!word.isEmpty()) {
                        expressions.add(word);
                    }
                }
                POPUP_EXPRESSIONS.put(ResourceLocation.parse(parts[0].trim()), List.copyOf(expressions));
            } catch (Exception e) {
                Shatterpoint.LOGGER.warn("Invalid Damage Source Expressions entry '{}'; expected 'namespace:damage_type=word1,word2,word3'", entry);
            }
        }
    }
}
