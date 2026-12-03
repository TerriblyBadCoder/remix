package net.atired.remix.entities;

import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.init.RXItemInit;
import net.atired.remix.networking.TaggedPayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class TagOfSacrificeEntity extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Vector3fc> DATA_IMPACT= SynchedEntityData.defineId(TagOfSacrificeEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> DATA_DIR= SynchedEntityData.defineId(TagOfSacrificeEntity.class, EntityDataSerializers.INT);
    public Vec3 storedDir = new Vec3(0,0,0);
    public TagOfSacrificeEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        if(this.getDir()<-1&&level() instanceof ServerLevel serverLevel){
            this.setDir(this.getDir()-1);
            if(this.getDir()==-3){
                return;
            }
        }

        if(this.storedDir.length()>=0.01){
            this.setDeltaMovement(0,0,0);
        }
        super.tick();
    }

    @Override
    protected double getDefaultGravity() {
        if(getDir()>-1){
            return 0;
        }
        return super.getDefaultGravity();
    }

    public void playerTouch(Player entity) {
        if (!this.level().isClientSide() && this.getDir()>-1 && this.tryPickup(entity)) {
            entity.take(this, 1);
            this.discard();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_IMPACT,new Vector3f());
        builder.define(DATA_DIR,-1);
    }
    public void setDir(int vector3f){
        this.entityData.set(DATA_DIR,vector3f);
    }
    public int getDir(){
        return this.entityData.get(DATA_DIR);
    }
    public void setImpact(Vector3fc vector3f){
        this.entityData.set(DATA_IMPACT,vector3f);
    }
    public Vector3fc getImpact(){
        return this.entityData.get(DATA_IMPACT);
    }

    protected boolean tryPickup(Player player) {
        return player.getInventory().add(RXItemInit.TAG_OF_SACRIFICE.getDefaultInstance());
    }
    @Override
    protected void onHitBlock(BlockHitResult result) {
        if(getDir()<=-2){
            discard();
            return;
        }
        if(!level().isClientSide()&&getDir()==-1){
            setPos(result.getLocation().subtract(getDeltaMovement().normalize().scale(0.5)));
            this.setImpact(result.getLocation().subtract(getPosition(1)).toVector3f());
            this.setDir(result.getDirection().getAxis().isVertical()?1:(result.getDirection().getStepX()!=0?0:2));
        }

        if(this.storedDir.length()<0.01){
            this.storedDir=getDeltaMovement();
            setDeltaMovement(0,0,0);
        }
        super.onHitBlock(result);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if(this.tickCount<2){
            return;
        }
        if(getDir()==-1&&level() instanceof ServerLevel serverLevel){
            LivingEntity owned = null;
            if(getOwner() instanceof LivingEntity){owned=(LivingEntity) getOwner();}
            result.getEntity().hurt(damageSources().mobProjectile(this,owned),1);
        }

        if(result.getEntity() instanceof TaggedAccessor accessor&&getDir()==-1){
            if(level() instanceof ServerLevel serverLevel){
                setDir(-2);
                TaggedPayload payload = new TaggedPayload(result.getEntity().getId());
                for (ServerPlayer player : PlayerLookup.tracking(this)) {
                    ServerPlayNetworking.send(player, payload);
                }
                //PacketDistributor.sendToPlayersTrackingEntity(this,new TaggedPayload(result.getEntity().getId()));
                accessor.setStuckTags(accessor.getStuckTags()+1);
                discard();
            }
        }
        super.onHitEntity(result);
    }

    @Override
    protected Item getDefaultItem() {
        return RXItemInit.TAG_OF_SACRIFICE;
    }
}
