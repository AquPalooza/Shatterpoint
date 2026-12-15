package org.celestialworkshop.shatterpoint.config;

import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.common.ForgeConfigSpec;
import org.celestialworkshop.shatterpoint.client.overlay.WhiteOverlayMode;
import org.celestialworkshop.shatterpoint.client.popup.DamagePopupManager;

import java.util.List;

public class SPClientConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_RED_OVERLAY;
    public static final ForgeConfigSpec.BooleanValue ENABLE_WHITE_OVERLAY;
    public static final ForgeConfigSpec.EnumValue<WhiteOverlayMode> WHITE_OVERLAY_OVERLAY_MODE;
    public static final ForgeConfigSpec.DoubleValue WHITE_OVERLAY_TRANSPARENCY;
    public static final ForgeConfigSpec.IntValue WHITE_OVERLAY_DURATION;
    public static final ForgeConfigSpec.IntValue WHITE_OVERLAY_FLASH_COUNT;

    public static final ForgeConfigSpec.BooleanValue ENABLE_DAMAGE_POPUP;
    public static final ForgeConfigSpec.DoubleValue POPUP_SCALE;
    public static final ForgeConfigSpec.BooleanValue USE_DEFAULT_FONT;
    public static final ForgeConfigSpec.BooleanValue ENABLE_POPUP_OUTLINE;
    public static final ForgeConfigSpec.DoubleValue POPUP_OUTLINE_DARKNESS;

    public static final ForgeConfigSpec.BooleanValue ENABLE_COUNTER;
    public static final ForgeConfigSpec.DoubleValue COUNTER_SCALE;
    public static final ForgeConfigSpec.IntValue COUNTER_DURATION;
    public static final ForgeConfigSpec.DoubleValue COUNTER_VERTICAL_OFFSET;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DAMAGE_TYPE_POPUP_COLORS;

    public static final ForgeConfigSpec.BooleanValue ENABLE_EXPRESSION;
    public static final ForgeConfigSpec.DoubleValue EXPRESSION_SCALE;
    public static final ForgeConfigSpec.IntValue EXPRESSION_DURATION;
    public static final ForgeConfigSpec.DoubleValue EXPRESSION_VERTICAL_OFFSET;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DAMAGE_TYPE_POPUP_EXPRESSIONS;

    public static final ForgeConfigSpec.BooleanValue ENABLE_PUNCH_SOUND;
    public static final ForgeConfigSpec.BooleanValue ENABLE_GENERIC_HURT_SOUND;

    static {
        BUILDER.push("Entity Damage Overlay");
        {
            ENABLE_RED_OVERLAY = BUILDER.comment("Enable the vanilla red hurt overlay on damaged entities.").define("Enable Red Overlay", false);
            ENABLE_WHITE_OVERLAY = BUILDER.comment("Enable the white hurt overlay flash on damaged entities.").define("Enable White Overlay", true);
            WHITE_OVERLAY_OVERLAY_MODE  = BUILDER.comment("How the white overlay should display.").defineEnum("White Overlay Mode", WhiteOverlayMode.WHITE_FLASH);
            WHITE_OVERLAY_TRANSPARENCY = BUILDER.comment("Alpha intensity of the white hurt overlay flash (0.0 = disabled, 1.0 = full white overlay).").defineInRange("White Overlay Transparency", 0.5, 0.0, 1.0);
            WHITE_OVERLAY_DURATION = BUILDER.comment("Total duration of the white hurt overlay flash in ticks.").defineInRange("White Overlay Duration", 7, 1, 200);
            WHITE_OVERLAY_FLASH_COUNT = BUILDER.comment("Number of times the white hurt overlay flickers during the whole flash duration (Only applicable to the WHITE FLASH overlay mode).").defineInRange("White Overlay Flash Count", 3, 1, 20);
        }
        BUILDER.pop();

        BUILDER.push("Damage Popup Particle");
        {
            ENABLE_DAMAGE_POPUP = BUILDER.comment("Enable floating damage and healing popup indicators.").define("Enable Damage Popup", true);
            POPUP_SCALE = BUILDER.comment("Overall scale multiplier for the damage popup particle.").defineInRange("Popup Scale", 1.0, 0.1, 10.0);
            USE_DEFAULT_FONT = BUILDER.comment("Should the damage popup use the default Minecraft font?").define("Use Default Font", false);
            ENABLE_POPUP_OUTLINE = BUILDER.comment("Enable outlines around damage popup text.").define("Enable Text Outline", true);
            POPUP_OUTLINE_DARKNESS = BUILDER.comment("Darkness of the popup text outline (0.0 = same as source color, 1.0 = pure black).").defineInRange("Outline Darkness", 1.0, 0.0, 1.0);

            BUILDER.push("Damage Counter");
            {
                ENABLE_COUNTER = BUILDER.comment("Enable the damage/healing number counter.").define("Enable Counter", true);
                COUNTER_SCALE = BUILDER.comment("Scale multiplier for the damage counter.").defineInRange("Counter Scale", 1.0, 0.1, 10.0);
                COUNTER_DURATION = BUILDER.comment("Animation duration of the damage counter in ticks.").defineInRange("Counter Duration", 15, 1, 200);
                COUNTER_VERTICAL_OFFSET = BUILDER.comment("Vertical offset for the damage counter (positive moves up, negative moves down).").defineInRange("Counter Vertical Offset", 0.0, -100.0, 100.0);

                DAMAGE_TYPE_POPUP_COLORS = BUILDER
                    .comment("RGB colors assigned per damage type ID, formatted as \"namespace:damage_type=r,g,b\".")
                    .comment("Unregistered damage types will use the shatterpoint:default configuration. Use \"shatterpoint:critical\" for critical hits.")
                    .defineListAllowEmpty("Damage Source Colors", List.of(
                        DamagePopupManager.DEFAULT_DAMAGE_TYPE + "=255,255,255",
                        DamagePopupManager.CRITICAL_DAMAGE_TYPE + "=255,207,33",
                        DamagePopupManager.HEALING_TYPE + "=33,255,25",
                        DamageTypes.MOB_ATTACK.location() + "=255,92,92",
                        DamageTypes.PLAYER_ATTACK.location() + "=255,92,92",
                        DamageTypes.ARROW.location() + "=222,183,124",
                        DamageTypes.MAGIC.location() + "=255,33,244"
                    ), entry -> entry instanceof String);
            }
            BUILDER.pop();

            BUILDER.push("Damage Expression");
            {
                ENABLE_EXPRESSION = BUILDER.comment("Enable the onomatopoeia expression text.").define("Enable Expression", true);
                EXPRESSION_SCALE = BUILDER.comment("Scale multiplier for the expression text.").defineInRange("Expression Scale", 0.65, 0.1, 10.0);
                EXPRESSION_DURATION = BUILDER.comment("Animation duration of the expression text in ticks.").defineInRange("Expression Duration", 10, 1, 200);
                EXPRESSION_VERTICAL_OFFSET = BUILDER.comment("Vertical offset for the expression text (positive moves up, negative moves down).").defineInRange("Expression Vertical Offset", 1.0, -100.0, 100.0);

                DAMAGE_TYPE_POPUP_EXPRESSIONS = BUILDER
                    .comment("List of expression words assigned per damage type ID, formatted as \"namespace:damage_type=word1,word2,word3\".")
                    .comment("Unregistered damage types will use the shatterpoint:default configuration. Use \"shatterpoint:critical\" for critical hits.")
                    .defineListAllowEmpty("Damage Source Expressions", List.of(
                        DamagePopupManager.DEFAULT_DAMAGE_TYPE + "=",
                        DamagePopupManager.CRITICAL_DAMAGE_TYPE + "=CRIT!,CRUNCH!,KRRR!",
                        DamageTypes.MOB_ATTACK.location() + "=POW,BAM,OUCH",
                        DamageTypes.PLAYER_ATTACK.location() + "=POW,BAM,OUCH",
                        DamageTypes.ARROW.location() + "=POW,SHOT,OUCH"
                    ), entry -> entry instanceof String);
            }
            BUILDER.pop();
        }
        BUILDER.pop();

        BUILDER.push("Entity Hit Sound");
        {
            ENABLE_PUNCH_SOUND = BUILDER.comment("Play the punch impact sound when an entity takes damage.").define("Enable Punch Sound", true);
            ENABLE_GENERIC_HURT_SOUND = BUILDER.comment("Enables the vanilla generic hurt sound when the punch sound plays.").define("Enable Generic Hurt Sound", false);
        }
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
}
