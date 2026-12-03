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

public class SlashParticle extends SingleQuadParticle {
    private SpriteSet spriteSet;
    private int delay = 0;
    private float yRot=0;
    private float xRot=0;
    protected SlashParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprite) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed,sprite.first());
        this.lifetime=15;
        this.xd=xSpeed/2;
        this.yd=ySpeed/2;
        this.zd=zSpeed/2;
        Vec3 dir = new Vec3(xd,yd,zd).normalize();
        this.yRot=(float)Mth.atan2(dir.x,dir.z);
        this.xRot=(float)Math.asin(dir.y);
        this.gravity=0.0f;
        this.friction=0.9f;
        this.quadSize*=0.05f;
        this.spriteSet=sprite;
        this.age=(int)(Math.random()*17);
        this.setSpriteFromAge(sprite);
        this.age=0;
        this.roll=(float) Math.random()*3.14f*4.0f;
        this.oRoll=this.roll;
    }

    @Override
    public void tick() {
        this.quadSize*=1.02f;
        if(this.age<9){
            this.quadSize*=1.5f;
        }
        alpha=Math.min((1.0f-(float)((float)this.age/(float)this.lifetime))*4.0f,1.0f);

        super.tick();
    }

    @Override
    protected int getLightCoords(float partialTick) {
        float f = 1.0f;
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
        Quaternionf rotation = new Quaternionf().rotationZYX(0,yRot,-this.xRot+1.57f-0.2f);
        this.extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);
        rotation = new Quaternionf().rotationZYX(0,3.14f+yRot,this.xRot-1.57f-0.2f);
        this.extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);
        rotation = new Quaternionf().rotationZYX(0,yRot,-this.xRot+1.57f+0.2f);
        this.extractRotatedQuad(particleTypeRenderState, camera, rotation, partialTickTime);
        rotation = new Quaternionf().rotationZYX(0,3.14f+yRot,this.xRot-1.57f+0.2f);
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
            SlashParticle flameparticle = new SlashParticle(level, x, y, z, xSpeed, ySpeed, zSpeed,sprite);
            return flameparticle;
        }

        @Override
        public @Nullable Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random) {
            SlashParticle flameparticle = new SlashParticle(level, x, y, z, xAux, yAux, zAux,sprite);
            return flameparticle;
        }
    }
}
