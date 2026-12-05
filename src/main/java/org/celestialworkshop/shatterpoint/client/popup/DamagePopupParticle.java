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

        this.lifetime = 15;
        this.gravity = 0.0F;

        this.damage = damage;

        Vec3i defaultColor = DamagePopupManager.POPUP_COLORS.getOrDefault(DamagePopupManager.DEFAULT_DAMAGE_TYPE, new Vec3i(255, 255, 255));
        Vec3i color = DamagePopupManager.POPUP_COLORS.getOrDefault(damageType, defaultColor);
        this.damageNumberColor = new Color(color.getX(), color.getY(), color.getZ()).getRGB();

        List<String> defaultExpressions = DamagePopupManager.POPUP_EXPRESSIONS.getOrDefault(DamagePopupManager.DEFAULT_DAMAGE_TYPE, List.of());
        List<String> expressionsList = DamagePopupManager.POPUP_EXPRESSIONS.getOrDefault(damageType, defaultExpressions);
        this.damageExpression = expressionsList.isEmpty() ? null : expressionsList.get(rand.nextInt(expressionsList.size()));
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

        Matrix4f matrix = new Matrix4f();
        matrix.translate(pvX, pvY, pvZ);
        matrix.rotate(renderInfo.rotation());

        float scale = RenderUtil.easeOut(this.age + partialTicks, 0.0F, 0.001F, this.lifetime, 200.0F * this.quadSize);
        scale = (scale / 2F) * SPClientConfig.POPUP_SCALE.get().floatValue();
        matrix.scale(scale, -scale, scale);

        boolean useDefaultFont = SPClientConfig.USE_DEFAULT_FONT.get();
        Style minecraftTen = Style.EMPTY.withFont(Shatterpoint.id("minecraft_ten"));

        // Number
        String format = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(this.damage);
        MutableComponent number = Component.literal(format);
        if (!useDefaultFont) {
            number.withStyle(minecraftTen);
        }
        font.drawInBatch8xOutline(number.getVisualOrderText(), -font.width(number) / 2.0F, 0.0F, this.damageNumberColor, Color.BLACK.getRGB(), matrix, bufferSource, LightTexture.FULL_BRIGHT);

        // Expression
        if (this.damageExpression != null) {
            Matrix4f exprMatrix = new Matrix4f(matrix);
            if (!useDefaultFont) {
                exprMatrix.translate(0.0F, -4.0F, 0.0F);
            }
            exprMatrix.scale(0.65F, 0.65F, 0.65F);

            MutableComponent expr = Component.literal(this.damageExpression);
            if (!useDefaultFont) {
                expr.withStyle(minecraftTen);
            }
            font.drawInBatch8xOutline(expr.getVisualOrderText(), -font.width(expr) / 2.0F, -font.lineHeight, Color.WHITE.getRGB(), Color.BLACK.getRGB(), exprMatrix, bufferSource, LightTexture.FULL_BRIGHT);
        }

        bufferSource.endBatch();

    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    public static class Provider implements ParticleProvider<DamagePopupParticleData> {

        @Override
        public Particle createParticle(@NotNull DamagePopupParticleData data, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            if (!SPClientConfig.ENABLE_DAMAGE_POPUP.get()) return null;
            return new DamagePopupParticle(level, x, y, z, data.damage(), data.damageType());
        }
    }
}
