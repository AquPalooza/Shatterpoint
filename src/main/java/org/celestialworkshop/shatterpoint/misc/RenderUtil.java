package org.celestialworkshop.shatterpoint.misc;

import net.minecraft.util.Mth;

public class RenderUtil {

    public static float easeOut(float timeElapsed, float startValue, float endValue, float maxTime, float overshoot) {
        float t = timeElapsed / maxTime - 1.0F;
        return endValue * (t * t * ((overshoot + 1.0F) * t + overshoot) + 1.0F) + startValue;
    }

    public static int darkenColor(int argb, float darkness) {
        float factor = 1.0F - Mth.clamp(darkness, 0.0F, 1.0F);
        int a = (argb >> 24) & 0xFF;
        int r = Math.round(((argb >> 16) & 0xFF) * factor);
        int g = Math.round(((argb >> 8) & 0xFF) * factor);
        int b = Math.round((argb & 0xFF) * factor);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
