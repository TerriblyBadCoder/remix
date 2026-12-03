package net.atired.remix.mixin;

import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.init.RXItemComponentInit;
import net.atired.remix.init.RXItemInit;
import net.atired.remix.init.RXParticleInit;
import net.atired.remix.networking.VelSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.impl.lib.sat4j.core.Vec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public class CrossbowItemMixin {
    @Inject(method = "performShooting(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;FFLnet/minecraft/world/entity/LivingEntity;)V",at=@At("HEAD"))
    private void usage(final Level level, final LivingEntity shooter, final InteractionHand hand, final ItemStack weapon, final float power, final float uncertainty, final @Nullable LivingEntity targetOverride, CallbackInfo cir){
        if(weapon.has(RXItemComponentInit.IMBUEMENT_TYPE)){
            if(shooter instanceof TaggedAccessor accessor){
                accessor.setRecoilTime(30);
            }
            Vec3 view = shooter.getViewVector(1).scale(0.1);
            level.addParticle(RXParticleInit.RECOIL_PARTICLE,shooter.getX(),shooter.getEyeY(),shooter.getZ(),view.x,view.y,view.z);
            shooter.addDeltaMovement(shooter.getViewVector(1).multiply(1,0.25,1).normalize().scale(-1).multiply(1,0.8,1));
            shooter.addDeltaMovement(new Vec3(0,0.2,0));
            if(shooter instanceof ServerPlayer serverPlayer){
                Vec3 dir = serverPlayer.getDeltaMovement();
                ServerPlayNetworking.send(serverPlayer, new VelSyncPayload(serverPlayer.getId(),dir.x,dir.y,dir.z));
            }
        }
    }
}
