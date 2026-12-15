package org.celestialworkshop.shatterpoint.client.popup;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.celestialworkshop.shatterpoint.Shatterpoint;
import org.celestialworkshop.shatterpoint.config.SPClientConfig;
import org.celestialworkshop.shatterpoint.misc.RenderUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

public class DamagePopupParticle extends Particle {

    private final float damage;
    private final int damageNumberColor;
    private final @Nullable String damageExpression;

    private final double originX;
    private final double originY;
    private final double originZ;
    private final int counterDuration;
    private final int expressionDuration;
    private float quadSize = 1.0F;

    protected DamagePopupParticle(ClientLevel level, double x, double y, double z, float damage, ResourceLocation damageType) {
        super(level, x, y, z);
        RandomSource rand = level.random;
        this.setPos(
            this.x + rand.nextGaussian() * 0.5D,
            this.y + rand.nextGaussian() * 0.5D,
            this.z + rand.nextGaussian() * 0.5D
        );
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.originX = this.x;
        this.originY = this.y;
        this.originZ = this.z;

        this.gravity = 0.0F;

        this.damage = damage;

        Vec3i defaultColor = DamagePopupManager.POPUP_COLORS.getOrDefault(DamagePopupManager.DEFAULT_DAMAGE_TYPE, new Vec3i(255, 255, 255));
        Vec3i color = DamagePopupManager.POPUP_COLORS.getOrDefault(damageType, defaultColor);
        this.damageNumberColor = new Color(color.getX(), color.getY(), color.getZ()).getRGB();

        List<String> defaultExpressions = DamagePopupManager.POPUP_EXPRESSIONS.getOrDefault(DamagePopupManager.DEFAULT_DAMAGE_TYPE, List.of());
        List<String> expressionsList = DamagePopupManager.POPUP_EXPRESSIONS.getOrDefault(damageType, defaultExpressions);
        this.damageExpression = expressionsList.isEmpty() ? null : expressionsList.get(rand.nextInt(expressionsList.size()));

        this.counterDuration = SPClientConfig.COUNTER_DURATION.get();
        this.expressionDuration = SPClientConfig.EXPRESSION_DURATION.get();

        int effectiveCounterDuration = SPClientConfig.ENABLE_COUNTER.get() ? this.counterDuration : 0;
        int effectiveExpressionDuration = (SPClientConfig.ENABLE_EXPRESSION.get() && this.damageExpression != null) ? this.expressionDuration : 0;
        this.lifetime = Math.max(1, Math.max(effectiveCounterDuration, effectiveExpressionDuration));
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        double eyeY = player.getEyeY();
        this.setPos(
            (player.getX() + this.originX) * 0.5D,
            (eyeY + this.originY) * 0.5D,
            (player.getZ() + this.originZ) * 0.5D
        );

        double dx = this.x - player.getX();
        double dy = this.y - eyeY;
        double dz = this.z - player.getZ();
        this.quadSize = 1.0F + (float) Math.sqrt(dx * dx + dy * dy + dz * dz) * 0.25F;
    }

    @Override
    public void render(@NotNull VertexConsumer buffer, Camera renderInfo, float partialTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();

        Vec3 camPos = renderInfo.getPosition();
        float pvX = (float) (Mth.lerp(partialTicks, this.xo, this.x) - camPos.x());
        float pvY = (float) (Mth.lerp(partialTicks, this.yo, this.y) - camPos.y());
        float pvZ = (float) (Mth.lerp(partialTicks, this.zo, this.z) - camPos.z());

        float timeElapsed = this.age + partialTicks;
        float baseScale = SPClientConfig.POPUP_SCALE.get().floatValue();
        boolean useDefaultFont = SPClientConfig.USE_DEFAULT_FONT.get();
        boolean enableOutline = SPClientConfig.ENABLE_POPUP_OUTLINE.get();
        float outlineDarkness = SPClientConfig.POPUP_OUTLINE_DARKNESS.get().floatValue();
        Style minecraftTen = Style.EMPTY.withFont(Shatterpoint.id("minecraft_ten"));

        if (SPClientConfig.ENABLE_COUNTER.get() && timeElapsed < this.counterDuration) {
            this.renderCounter(pvX, pvY, pvZ, renderInfo, font, bufferSource, timeElapsed, baseScale, useDefaultFont, enableOutline, outlineDarkness, minecraftTen);
        }

        if (SPClientConfig.ENABLE_EXPRESSION.get() && this.damageExpression != null && timeElapsed < this.expressionDuration) {
            this.renderExpression(pvX, pvY, pvZ, renderInfo, font, bufferSource, timeElapsed, baseScale, useDefaultFont, enableOutline, outlineDarkness, minecraftTen);
        }

        bufferSource.endBatch();
    }

    private void renderCounter(float pvX, float pvY, float pvZ, Camera renderInfo, Font font, MultiBufferSource.BufferSource bufferSource, float timeElapsed, float baseScale, boolean useDefaultFont, boolean enableOutline, float outlineDarkness, Style minecraftTen) {
        Matrix4f matrix = new Matrix4f();
        matrix.translate(pvX, pvY, pvZ);
        matrix.rotate(renderInfo.rotation());

        float scale = RenderUtil.easeOut(timeElapsed, 0.0F, 0.001F, this.counterDuration, 200.0F * this.quadSize);
        scale = (scale / 2.0F) * baseScale * SPClientConfig.COUNTER_SCALE.get().floatValue();
        matrix.scale(scale, -scale, scale);
        matrix.translate(0.0F, 0.0F, -0.01F);

        String format = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(this.damage);
        MutableComponent number = Component.literal(format);
        if (!useDefaultFont) {
            number.withStyle(minecraftTen);
        }
        float yOffset = -SPClientConfig.COUNTER_VERTICAL_OFFSET.get().floatValue();
        renderPopupText(font, bufferSource, matrix, number, yOffset, this.damageNumberColor, enableOutline, outlineDarkness);
    }

    private void renderExpression(float pvX, float pvY, float pvZ, Camera renderInfo, Font font, MultiBufferSource.BufferSource bufferSource, float timeElapsed, float baseScale, boolean useDefaultFont, boolean enableOutline, float outlineDarkness, Style minecraftTen) {
        Matrix4f matrix = new Matrix4f();
        matrix.translate(pvX, pvY, pvZ);
        matrix.rotate(renderInfo.rotation());

        float scale = RenderUtil.easeOut(timeElapsed, 0.0F, 0.001F, this.expressionDuration, 150.0F * this.quadSize);
        scale = (scale / 2.0F) * baseScale * SPClientConfig.EXPRESSION_SCALE.get().floatValue();
        matrix.scale(scale, -scale, scale);

        float yOffset = -font.lineHeight - (useDefaultFont ? 0.0F : 4.0F) - SPClientConfig.EXPRESSION_VERTICAL_OFFSET.get().floatValue();
        MutableComponent expr = Component.literal(this.damageExpression);
        if (!useDefaultFont) {
            expr.withStyle(minecraftTen);
        }
        renderPopupText(font, bufferSource, matrix, expr, yOffset, Color.WHITE.getRGB(), enableOutline, outlineDarkness);
    }

    private static void renderPopupText(Font font, MultiBufferSource.BufferSource bufferSource, Matrix4f matrix, Component text, float y, int color, boolean enableOutline, float outlineDarkness) {
        float x = -font.width(text) / 2.0F;
        if (enableOutline) {
            font.drawInBatch8xOutline(text.getVisualOrderText(), x, y, color, RenderUtil.darkenColor(color, outlineDarkness), matrix, bufferSource, LightTexture.FULL_BRIGHT);
        } else {
            font.drawInBatch(text, x, y, color, false, matrix, bufferSource, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        }
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    public static class Provider implements ParticleProvider<DamagePopupParticleData> {

        @Override
        public Particle createParticle(@NotNull DamagePopupParticleData data, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            if (!SPClientConfig.ENABLE_DAMAGE_POPUP.get() || (!SPClientConfig.ENABLE_COUNTER.get() && !SPClientConfig.ENABLE_EXPRESSION.get())) {
                return null;
            }
            return new DamagePopupParticle(level, x, y, z, data.damage(), data.damageType());
        }
    }
}
