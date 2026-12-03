package net.atired.remix.mixin;

import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.init.RXItemComponentInit;
import net.atired.remix.init.RXParticleInit;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class ItemMixin {
    @Inject(method = "Lnet/minecraft/world/item/Item;releaseUsing(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Z",at=@At("HEAD"))
    private void start(final ItemStack itemStack, final Level level, final LivingEntity entity, final int remainingTime, CallbackInfoReturnable<Boolean> cir){
        ItemStack stack = itemStack;
        if(stack.has(DataComponents.BLOCKS_ATTACKS)&&stack.has(RXItemComponentInit.IMBUEMENT_TYPE)&&entity instanceof Player player){
            player.getCooldowns().addCooldown(stack,80);
            Vec3 dir = player.getViewVector(1).multiply(1,0.01,1).normalize();
            level.addParticle(RXParticleInit.BASH_PARTICLE,player.getX()+dir.x,player.getY(0.5),player.getZ()+dir.z,dir.x,dir.y,dir.z);
            player.playSound(SoundEvents.SHIELD_BLOCK.value(),1.5f,0.7f);
            for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(3).move(dir.scale(1.2)), LivingEntity::isAlive)){
                if(living!=player){
                    if(living instanceof TaggedAccessor accessor){
                        accessor.setBashedTime(40);
                    }
                    if(level instanceof ServerLevel serverLevel){
                        living.hurt(player.damageSources().flyIntoWall(),3);
                    }
                    living.setDeltaMovement(dir.scale(3).add(0,0.8,0));
                }
            }
        }
    }
//    @Inject(method = "Lnet/minecraft/world/item/Item;use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",at=@At("HEAD"))
//    private void justUse(final Level level, final Player player, final InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir){
//
//    }
}
