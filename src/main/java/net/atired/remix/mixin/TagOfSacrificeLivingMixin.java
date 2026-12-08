package net.atired.remix.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.entities.SwordBeamEntity;
import net.atired.remix.entities.TagOfSacrificeEntity;
import net.atired.remix.init.RXEntityInit;
import net.atired.remix.init.RXItemComponentInit;
import net.atired.remix.init.RXMobEffectInit;
import net.atired.remix.init.RXParticleInit;
import net.atired.remix.networking.FlingPayload;
import net.atired.remix.networking.TaggedPayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.impl.lib.sat4j.core.Vec;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.PoisonMobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(LivingEntity.class)
public abstract class TagOfSacrificeLivingMixin extends Entity implements TaggedAccessor {
    public TagOfSacrificeLivingMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow public abstract float getHealth();
    @Shadow
    protected int attackStrengthTicker;
    @Shadow
    protected int itemSwapTicker;

    @Shadow public abstract float getMaxHealth();
    @Shadow public abstract void tick();
    @Shadow public abstract boolean hasEffect(Holder<MobEffect> effect);
    @Shadow
    protected @Nullable Object2LongMap<Entity> recentKineticEnemies;
    @Unique
    private int stuckTags=0;
    @Unique
    private float brace=0;
    @Unique
    private float dirt=0;
    @Unique
    private int stuckTagsTimeBeforeKill =-1;
    @Unique
    private int dirtied =0;
    @Override
    public int getStuckTags() {
        return stuckTags;
    }

    @Override
    public float getBrace() {
        return brace;
    }

    @Override
    public void setBrace(float brace) {
        this.brace = brace;
    }

    @Override
    public float getDirt() {
        return dirt;
    }

    @Override
    public void setDirt(float dirt) {
        this.dirtied=Math.max(this.dirtied+5,90);
        this.dirt = dirt;
    }
    @Override
    public int getTimeToDeath() {
        return stuckTagsTimeBeforeKill;
    }

    @Override
    public void setStuckTags(int stuck) {
        this.stuckTags=stuck;
    }

    @Override
    public int getDragAway() {
        return dragAway;
    }

    @Override
    public void setDragAway(int dragAway) {
        this.dragAway = dragAway;
    }

    @Unique
    private float lerpedDirt=0;
    @Override
    public float getVisualDirt() {
        return this.lerpedDirt;
    }
    @Inject(method = "Lnet/minecraft/world/entity/LivingEntity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z",at=@At("HEAD"),cancellable = true)
    private void doNoHarm(final ServerLevel level, final DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir){
        LivingEntity living = (LivingEntity) (Entity)this;
        if(living!=null&&source.is(DamageTypes.SPEAR)&&source.getEntity() instanceof LivingEntity sourced){
            boolean mHand=sourced.getMainHandItem().has(RXItemComponentInit.IMBUEMENT_TYPE)&&sourced.getMainHandItem().is(ItemTags.SPEARS);
            boolean aHand=sourced.getUseItem().has(RXItemComponentInit.IMBUEMENT_TYPE)&&sourced.getUseItem().is(ItemTags.SPEARS);
            if( living.level() instanceof ServerLevel serverLevel&&source.getEntity() instanceof TaggedAccessor accessor&&(mHand||aHand)){
                if(getDragAway()>0){
                    cir.cancel();
                    cir.setReturnValue(false);
                }else{
                    accessor.setDragAway(20);
                    accessor.setLivingFlung(living);
                    FlingPayload payload = new FlingPayload(source.getEntity().getId(),getId());

                    for (ServerPlayer serverPlayer : PlayerLookup.tracking(serverLevel,getOnPos())){
                        ServerPlayNetworking.send(serverPlayer,payload);
                    }
                }

            }
        }
        if(living!=null&&this.hasEffect(RXMobEffectInit.BRACE)){
            if(this.hasEffect(RXMobEffectInit.BRACE)){
                if(living.getEffect(RXMobEffectInit.BRACE).getAmplifier()==0){
                    living.removeEffect(RXMobEffectInit.BRACE);
                }else{
                    MobEffectInstance instance = living.getEffect(RXMobEffectInit.BRACE);
                    living.forceAddEffect(new MobEffectInstance(RXMobEffectInit.BRACE,instance.getDuration(),instance.getAmplifier()-1),null);
                }
                if(this.level() instanceof ServerLevel serverLevel){
                    serverLevel.sendParticles(RXParticleInit.SPARK_PARTICLE,living.getX(),living.getY(0.5),living.getZ(),12,living.getBbWidth(),living.getBbHeight(),living.getBbWidth(),0.3);
                    serverLevel.sendParticles(RXParticleInit.SPARK_PARTICLE,living.getX(),living.getY(0.5),living.getZ(),24,living.getBbWidth(),living.getBbHeight(),living.getBbWidth(),0.8);
                }
                cir.cancel();
                cir.setReturnValue(false);
            }

        }
    }

    @Unique
    private int recoil =0;
    @Override
    public void setRecoilTime(int recoilTime) {
        this.recoil=recoilTime;
    }

    @Override
    public int getRecoilTime() {
        return this.recoil;
    }
    @Unique
    private int bashed =0;
    @Unique
    private int evilLower = 0;
    @Unique
    private int dragAway = 0;
    @Unique
    private LivingEntity livingEntity;
    @Override
    public void setBashedTime(int recoilTime) {
        this.bashed=recoilTime;
    }

    @Override
    public void setLivingFlung(LivingEntity living) {
        this.livingEntity=living;
    }

    @Override
    public LivingEntity getLivingFlung() {
        return this.livingEntity;
    }

    @Override
    public int getBashedTime() {
        return this.bashed;
    }
    @Inject(method = "Lnet/minecraft/world/entity/LivingEntity;rememberStabbedEntity(Lnet/minecraft/world/entity/Entity;)V",at=@At("HEAD"))
    private void stabbyStabStab(final Entity target,CallbackInfo ci){


    }
    @Inject(method = "Lnet/minecraft/world/entity/LivingEntity;swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z",at=@At("RETURN"))
    private void swung(final InteractionHand hand, final SwingAnimation animation, final boolean sendToSwingingEntity,CallbackInfoReturnable<Boolean> cir){
        if((cir.getReturnValue()||level().isClientSide())&& ((Object)this) instanceof Player player&&(this.evilLower<=0)){
            ItemStack stack = player.getItemInHand(hand);
            if(stack.is(ItemTags.SWORDS)&&stack.has(RXItemComponentInit.IMBUEMENT_TYPE)){
                if(level() instanceof ServerLevel serverLevel&&player.getAttackStrengthScale(0)==1){
                    SwordBeamEntity beamEntity = new SwordBeamEntity(RXEntityInit.SWORD_BEAM,serverLevel);
                    beamEntity.setPos(player.getEyePosition().add(0,-0.5,0));
                    beamEntity.setDeltaMovement(player.getViewVector(1));
                    beamEntity.setOwner(player);
                    serverLevel.addFreshEntity(beamEntity);
                }

                this.evilLower=20;
                this.attackStrengthTicker=0;
                this.itemSwapTicker=0;
            }
        }
    }
    @ModifyReturnValue(method = "getEffectiveGravity",at=@At("RETURN"))
    private double gravEvil(double original){
        if(getRecoilTime()>0) {
            original*=0.5f;
        }
        if(getBashedTime()>0){
            original*=1.5;
        }
        return original/(1.0f-this.dirt/ 4.2f);
    }
    @ModifyReturnValue(method = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/core/Holder;)D",at=@At("RETURN"))
    private double speed(double original,final Holder<Attribute> attribute){
        if(attribute.is(Attributes.MOVEMENT_SPEED))
            return original*(1.0f-this.dirt/ 1.8f);
        return original;
    }
    @Override
    public int getEvilLower() {
        return evilLower;
    }

    @Override
    public void lowerEvilLower() {
        evilLower-=1;
    }


    @Inject(method = "tick",at=@At("TAIL"))
    private void tickTock(CallbackInfo ci){
        this.lerpedDirt=Mth.lerp(0.12f,this.lerpedDirt,this.dirt);
        this.setDeltaMovement(this.getDeltaMovement().scale(1.0f - this.dirt / 12.05f));
        if(this.dirtied<=0){
            this.dirt*=0.7f;
        }else{
            this.dirtied-=1;
        }
        if(getDragAway()>0){
            setDragAway(getDragAway()-1);
            LivingEntity living = this.livingEntity;
            if(living!=null&&living.isAlive()&&living instanceof TaggedAccessor taggedAccessor){
                Vec3 tarPos = living.getPosition(1).add(0,living.getBbHeight()/2,0);
                Vec3 view = getViewVector(1);
                Vec3 dirFromMe = getEyePosition().subtract(tarPos);
                Vec3 dirFrom= getEyePosition().add(view.scale(dirFromMe.length())).subtract(tarPos).normalize();
                if(getDragAway()==0){
                    living.setDeltaMovement(dirFrom.scale(5).scale(Math.clamp(dirFromMe.normalize().scale(-1).distanceTo(view.scale(1))/1.2-0.33,0,0.5)));
                    if(living.getDeltaMovement().length()>1){
                        ((TaggedAccessor) living).setBashedTime(30);
                    }
                }
            }
            if(getDragAway()==0){
                this.livingEntity=null;
            }
        }
        if(getRecoilTime()>0){
            resetFallDistance();
            setRecoilTime(getRecoilTime()-1);
            setDeltaMovement(getDeltaMovement().scale(1.01));
        }
        if(getBashedTime()>0){
            setBashedTime(getBashedTime()-1);
            if(getBashedTime()<26&&onGround()){
                setBashedTime(0);
            }
        }
        if(this.hasEffect(RXMobEffectInit.BRACE)){
            if(this.level()!=null){
                Vec3 dir = new Vec3(0.35-Math.random()/6.0f,0,0).yRot((float)Math.random()*3.14f*4.0f);
                this.level().addParticle(RXParticleInit.SPARK_PARTICLE,
                        this.getX(Math.random()-0.5), this.getY(Math.random()/6.0f), this.getZ(Math.random()-0.5),
                        dir.x,0.2+Math.random()/5.0f,dir.z);
            }
            this.brace=Mth.lerp(0.3f,this.brace,1.0f);
        }else{
            this.brace*=0.7f;
        }
        if(this.stuckTagsTimeBeforeKill>0){
            this.stuckTagsTimeBeforeKill-=1;
            if(this.stuckTagsTimeBeforeKill==0){
                this.stuckTags=0;
                this.stuckTagsTimeBeforeKill=-1;
            }
            if(this.stuckTagsTimeBeforeKill==6){
                if(this.level() instanceof ServerLevel serverLevel){
                    this.hurt(damageSources().magic(),getHealth()*40.0f);
                    int tags = this.getStuckTags();
                    RandomSource randomsource = RandomSource.create((long)this.getId());
                    if (tags > 0) {
                        for (int j = 0; j < tags; j++) {
                            float maxY = this.getEyeHeight();
                            float maxX = this.getBbHeight();

                            float aged = (this.tickCount*(1+(j%4)/4.0f)+this.getId()+j*200)/40.0f;
                            float f = randomsource.nextFloat()+Mth.sin(aged)*0.5f+0.5f;
                            f/=2;
                            float f1 = randomsource.nextFloat()+Mth.cos(aged+0.9f)*0.5f+0.5f;
                            f1/=2;
                            float f2 = randomsource.nextFloat()+Mth.cos(aged)*0.5f+0.5f;
                            f2/=2;
                            float f3 = (Mth.lerp(f, 0, maxX)-maxX/2.0f);
                            float f4 = Mth.lerp(f1, maxY/3, maxY*1.5f);
                            float f5 = (Mth.lerp(f2, 0, maxX)-maxX/2.0f);
                            f = -1.0F * (f * 2.0F - 1.0F);
                            f1 = -1.0F * (f1 * 2.0F - 1.0F);
                            f2 = -1.0F * (f2 * 2.0F - 1.0F);
                            float f12 = Mth.sqrt(f * f + f2 * f2);

                            float yrot =((float)(Math.atan2((double)f, (double)f2)));
                            float xrot = ((float)(Math.atan2((double)f1, (double)f12)));
                            Vec3 dir = new Vec3(0,0,0.7).xRot(xrot).yRot(yrot);
                            TagOfSacrificeEntity entity = new TagOfSacrificeEntity(RXEntityInit.TAG_OF_SACRIFICE, serverLevel);
                            entity.setPos(getX()+f3,getY()+f4,getZ()+f5);
                            entity.setDeltaMovement(dir.scale(0.8+Math.random()/4.0f));
                            serverLevel.addFreshEntity(entity);
                        }
                    }
                }

            }
            if(this.stuckTagsTimeBeforeKill<=7&&this.stuckTagsTimeBeforeKill>4){
                {
                    int tags = this.getStuckTags();
                    RandomSource randomsource = RandomSource.create((long)this.getId());
                    if (tags > 0) {
                        for (int j = 0; j < tags; j++) {
                            float maxY = this.getEyeHeight();
                            float maxX = this.getBbHeight();

                            float aged = (this.tickCount*(1+(j%4)/4.0f)+this.getId()+j*200)/40.0f;
                            float f = randomsource.nextFloat()+Mth.sin(aged)*0.5f+0.5f;
                            f/=2;
                            float f1 = randomsource.nextFloat()+Mth.cos(aged+0.9f)*0.5f+0.5f;
                            f1/=2;
                            float f2 = randomsource.nextFloat()+Mth.cos(aged)*0.5f+0.5f;
                            f2/=2;
                            float f3 = (Mth.lerp(f, 0, maxX)-maxX/2.0f);
                            float f4 = Mth.lerp(f1, maxY/3, maxY*1.5f);
                            float f5 = (Mth.lerp(f2, 0, maxX)-maxX/2.0f);
                            f = -1.0F * (f * 2.0F - 1.0F);
                            f1 = -1.0F * (f1 * 2.0F - 1.0F);
                            f2 = -1.0F * (f2 * 2.0F - 1.0F);
                            float f12 = Mth.sqrt(f * f + f2 * f2);

                            float yrot =((float)(Math.atan2((double)f, (double)f2)));
                            float xrot = ((float)(Math.atan2((double)f1, (double)f12)));
                            Vec3 dir = new Vec3(0,0,0.7).xRot(xrot).yRot(yrot);
                            for (int i = 0; i < 5; i++) {
                                level().addParticle(RXParticleInit.TAG_PARTICLE, getX()+f3+(Math.random()-0.5f)/5.0f,getY()+f4+(Math.random()-0.5f)/5.0f,getZ()+f5+(Math.random()-0.5f)/5.0f,dir.x+(Math.random()-0.5f)/2.0f,dir.y+(Math.random()-0.5f)/2.0f,dir.z+(Math.random()-0.5f)/2.0f);
                            }
                        }
                    }
                }
            }
        }
        if(getHealth()<=getMaxHealth()*(1.0f-Math.pow(0.8f,1.0f+this.stuckTags*.5f))&&this.stuckTagsTimeBeforeKill==-1&&this.stuckTags>0){
            this.stuckTagsTimeBeforeKill=20;
        }

    }
}
