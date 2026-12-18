package net.satisfy.foundation.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class WispParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private final Style style;
    private final float phase;
    private final float size;

    protected WispParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd, SpriteSet sprites, Style style) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.style = style;
        this.phase = this.random.nextFloat() * Mth.TWO_PI;
        this.size = 0.8F + this.random.nextFloat() * 0.4F;
        this.lifetime = style.lifetime + this.random.nextInt(style.lifetime / 2);
        this.hasPhysics = false;
        this.xd = xd;
        this.yd = style.rise * (0.8D + this.random.nextDouble() * 0.4D);
        this.zd = zd;
        this.setColor(style.red, style.green, style.blue);
        this.setSpriteFromAge(sprites);
        this.grow();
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
        float swing = this.age * 0.17F + this.phase;
        this.move(this.xd + Mth.sin(swing) * this.style.sway, this.yd, this.zd + Mth.cos(swing * 0.8F) * this.style.sway);
        this.xd *= 0.95D;
        this.zd *= 0.95D;
        this.grow();
        this.setSpriteFromAge(this.sprites);
    }

    private void grow() {
        float progress = Mth.clamp((float) this.age / this.lifetime, 0.0F, 1.0F);
        this.alpha = this.style.alpha * Mth.sin(progress * Mth.PI);
        this.quadSize = this.size * Mth.lerp(progress, this.style.startSize, this.style.endSize);
    }

    @Override
    protected int getLightColor(float partialTick) {
        return this.style.glowing ? LightTexture.FULL_BRIGHT : super.getLightColor(partialTick);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public enum Style {
        MUG_STEAM(34, 0.014D, 0.004F, 0.05F, 0.12F, 0.55F, 1.0F, 0.97F, 0.94F, false),
        COLD_MIST(28, -0.011D, 0.002F, 0.07F, 0.16F, 0.45F, 0.82F, 0.94F, 1.0F, false),
        FROST_SPARKLE(14, 0.003D, 0.0F, 0.06F, 0.04F, 1.0F, 1.0F, 1.0F, 1.0F, true);

        private final int lifetime;
        private final double rise;
        private final float sway;
        private final float startSize;
        private final float endSize;
        private final float alpha;
        private final float red;
        private final float green;
        private final float blue;
        private final boolean glowing;

        Style(int lifetime, double rise, float sway, float startSize, float endSize, float alpha, float red, float green, float blue, boolean glowing) {
            this.lifetime = lifetime;
            this.rise = rise;
            this.sway = sway;
            this.startSize = startSize;
            this.endSize = endSize;
            this.alpha = alpha;
            this.red = red;
            this.green = green;
            this.blue = blue;
            this.glowing = glowing;
        }
    }

    public record Provider(SpriteSet sprites, Style style) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            return new WispParticle(level, x, y, z, xd, yd, zd, this.sprites, this.style);
        }
    }
}
