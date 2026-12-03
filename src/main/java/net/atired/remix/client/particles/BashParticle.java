package net.atired.remix.client.particles;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

public class BashParticle extends SingleQuadParticle {
    private SpriteSet spriteSet;
    private int delay = 0;
    private float yRot=0;
    protected BashParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprite) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed,sprite.first());
        this.lifetime=25;
        this.xd=xSpeed/8;
        this.yd=ySpeed/8;
        this.zd=zSpeed/8;
        Vec3 dir = new Vec3(xd,0,zd).normalize();
        this.yRot=(float)Mth.atan2(dir.x,dir.z);
        this.gravity=0.0f;
        this.friction=0.9f;
        this.quadSize*=4.2f+(float)Math.random()*1.0f;
        this.spriteSet=sprite;
        this.setSpriteFromAge(sprite);
        this.oRoll=this.roll;
    }

    @Override
    public void tick() {
        this.delay-=1;
        if(this.delay>0)
            return;
        this.setSpriteFromAge(spriteSet);
        this.quadSize*=1.02f;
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

    @Override
    public void extract(QuadParticleRenderState particleTypeRenderState, Camera camera, float partialTickTime) {
        Quaternionf rotation = new Quaternionf();
        rotation.rotateY(this.yRot);
        if (this.roll != 0.0F) {
            rotation.rotateZ(Mth.lerp(partialTickTime, this.oRoll, this.roll));
        }
        this.extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);
        rotation.rotateY(3.14f);
        this.extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);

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
            BashParticle flameparticle = new BashParticle(level, x, y, z, xSpeed, ySpeed, zSpeed,sprite);
            return flameparticle;
        }

        @Override
        public @Nullable Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random) {
            BashParticle flameparticle = new BashParticle(level, x, y, z, xAux, yAux, zAux,sprite);
            return flameparticle;
        }
    }
}
