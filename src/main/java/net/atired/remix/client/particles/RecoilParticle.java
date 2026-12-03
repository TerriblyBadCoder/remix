package net.atired.remix.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

public class RecoilParticle extends SingleQuadParticle {
    private SpriteSet spriteSet;
    private int delay = 0;
    protected RecoilParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprite) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed,sprite.first());
        this.lifetime=25;
        this.xd=xSpeed;
        this.yd=ySpeed;
        this.zd=zSpeed;
        this.gravity=0.0f;
        this.friction=0.9f;
        this.quadSize*=2.2f+(float)Math.random()*1.0f;
        this.spriteSet=sprite;
        this.setSpriteFromAge(sprite);
        this.roll=(float)(Math.random()*6.28f*4.0f);
        this.oRoll=this.roll;
    }

    @Override
    public void tick() {
        this.delay-=1;
        if(this.delay>0)
            return;
        this.oRoll=roll;
        this.roll+=(1.0f-(float)this.age/this.lifetime)/1.5f;
        this.setSpriteFromAge(spriteSet);
        alpha=Math.min((1.0f-(float)((float)this.age/(float)this.lifetime))*2.0f,1.0f);
        super.tick();
    }

    @Override
    protected int getLightCoords(float partialTick) {
        float f = 1.0f-((float)this.age + partialTick) / (float)this.lifetime;
        int i = super.getLightCoords(partialTick);
        int j = i & 255;
        int k = i >> 16 & 255;
        j = (int)(f * 15.0F * 16.0F);
        if (j > 240) {
            j = 240;
        }

        return j | k << 16;
    }

    //    @Override
//    public int getLightColor(float partialTick) {

//    }
    @Override
    protected Layer getLayer() {
        return Layer.TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public Provider(SpriteSet sprites) {
            this.sprite = sprites;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            RecoilParticle flameparticle = new RecoilParticle(level, x, y, z, xSpeed, ySpeed, zSpeed,sprite);
            return flameparticle;
        }

        @Override
        public @Nullable Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random) {
            RecoilParticle flameparticle = new RecoilParticle(level, x, y, z, xAux, yAux, zAux,sprite);
            return flameparticle;
        }
    }
}
