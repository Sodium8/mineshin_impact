package com.sodium.casinomania.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ElegantSparkParticle extends TextureSheetParticle {
    private static final float[] COLORS = {
        0.9F, 0.9F, 0.9F,      // Bright white
        0.7F, 0.7F, 0.7F,      // Light gray
        0.5F, 0.5F, 0.5F,      // Medium gray
        0.3F, 0.3F, 0.3F       // Dark gray
    };

    protected ElegantSparkParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        
        // Elegant fade out
        this.lifetime = 25 + this.random.nextInt(20);
        this.gravity = -0.008F; // Subtle upward drift
        this.hasPhysics = false;
        this.quadSize = 0.12F + this.random.nextFloat() * 0.08F; // Refined size
        this.setAlpha(1.0F);
        
        // Color variation - more subtle
        int colorIndex = this.random.nextInt(COLORS.length / 3) * 3;
        float colorVariance = 0.05F;
        this.rCol = COLORS[colorIndex] + (this.random.nextFloat() - 0.5F) * colorVariance;
        this.gCol = COLORS[colorIndex + 1] + (this.random.nextFloat() - 0.5F) * colorVariance;
        this.bCol = COLORS[colorIndex + 2] + (this.random.nextFloat() - 0.5F) * colorVariance;
        
        // Smooth fade
        this.alpha = 1.0F;
    }

    @Override
    public void tick() {
        super.tick();
        
        // Elegant fade curve
        float ageProgress = (float) this.age / (float) this.lifetime;
        this.alpha = 1.0F - (ageProgress * ageProgress); // Quadratic fade
        this.quadSize *= 0.98F; // Gentle shrink
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            ElegantSparkParticle particle = new ElegantSparkParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}