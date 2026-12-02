package org.celestialworkshop.shatterpoint.misc;

public class RenderUtil {

    public static float easeOut(float timeElapsed, float startValue, float endValue, float maxTime, float overshoot) {
        float t = timeElapsed / maxTime - 1.0F;
        return endValue * (t * t * ((overshoot + 1.0F) * t + overshoot) + 1.0F) + startValue;
    }
}
