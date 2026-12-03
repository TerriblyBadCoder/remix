package net.atired.remix.entities;

import net.atired.remix.init.RXParticleInit;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SwordBeamEntity extends Projectile {
    public float rot = 0;
    public float scaled = 2.0f;
    private static final EntityDataAccessor<Float> IMPACT= SynchedEntityData.defineId(SwordBeamEntity.class, EntityDataSerializers.FLOAT);
    public SwordBeamEntity(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        entityData.define(IMPACT,0f);
    }
    public float getImpact(){
        return this.entityData.get(IMPACT);
    }
    public void setImpact(float impact){
        this.entityData.set(IMPACT,impact);
    }
    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        if(hitResult.getEntity() instanceof LivingEntity living && level() instanceof ServerLevel serverLevel){
            hitThing(living);
        }
        super.onHitEntity(hitResult);
    }
    private void hitThing(LivingEntity living){
        living.hurt(damageSources().mobProjectile(this,getOwner() instanceof LivingEntity ? (LivingEntity) getOwner() : null),.33f);
        living.hurtDuration=0;
        living.hurtTime=0;
        living.damageCooldownTime=0;
        living.setDeltaMovement(new Vec3(0,0.1,0).add(getDeltaMovement().multiply(1,0.4,1)));
        setDeltaMovement(getDeltaMovement().scale(0.92));
    }
    @Override
    public void tick() {
        if(getDeltaMovement().length()<0.2&&level() instanceof ServerLevel serverLevel){
            discard();
            return;
        }
        if(this.tickCount%2==1&&this.tickCount>3&&getDeltaMovement().length()>0.5){
            Vec3 dir = getDeltaMovement().normalize().zRot((float)Math.random()*0.4f-0.2f).xRot((float)Math.random()*0.4f-0.2f).yRot((float)Math.random()*0.4f-0.2f);
            level().addParticle(RXParticleInit.SLASH_PARTICLE,getX(),getY(0.5),getZ(),dir.x,dir.y,dir.z);
        }
        if(getOwner()!=null){
            setDeltaMovement(getOwner().getViewVector(1).scale(getDeltaMovement().length()));
            //EVIL FUCKED UP MODE
            // Vec3 view = getOwner().getViewVector(1);
//            Vec3 offDir = getOwner().getEyePosition().add(view.scale(getOwner().getEyePosition().distanceTo(getPosition(1).add(0,0.5,0))));
//            offDir=offDir.subtract(getPosition(1)).normalize().scale(getDeltaMovement().length());
//            setDeltaMovement(offDir);
        }
        if(level() instanceof ServerLevel serverLevel&&this.tickCount>3){
            for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class,getBoundingBox().inflate(0.2))){
                if(living!=getOwner()){
                    hitThing(living);
                }
            }
        }
        this.rot+=(float)getDeltaMovement().length()*4.9f;
        this.setPos(getPosition(1).add(getDeltaMovement()));
        setDeltaMovement(getDeltaMovement().scale(0.97));
        super.tick();
    }
}
