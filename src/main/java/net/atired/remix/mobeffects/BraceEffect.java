package net.atired.remix.mobeffects;

import net.atired.remix.init.RXMobEffectInit;
import net.atired.remix.init.RXParticleInit;
import net.atired.remix.networking.BracePayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class BraceEffect extends MobEffect {
    public BraceEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xffe0a8);
    }

    @Override
    public boolean applyEffectTick(ServerLevel serverLevel, LivingEntity mob, int amplification) {

        return super.applyEffectTick(serverLevel, mob, amplification);
    }

    @Override
    public void onEffectAdded(LivingEntity livingEntity, int amplifier) {
        if(livingEntity.level() instanceof ServerLevel serverLevel&&livingEntity.hasEffect(RXMobEffectInit.BRACE)){
            BracePayload payload = new BracePayload(livingEntity.getId(),amplifier,livingEntity.getEffect(RXMobEffectInit.BRACE).getDuration());
            for (ServerPlayer player : PlayerLookup.tracking(serverLevel,livingEntity.getOnPos())) {
                ServerPlayNetworking.send(player, payload);
            }
            //PacketDistributor.sendToPlayersTrackingEntity(livingEntity,new BracePayload(livingEntity.getId(),livingEntity.getEffect(RXMobEffectInit.BRACE).getDuration(),amplifier));
        }
        super.onEffectAdded(livingEntity, amplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
