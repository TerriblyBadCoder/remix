package net.atired.remix.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.atired.remix.accessors.TaggedAccessor;
import net.fabricmc.loader.impl.lib.sat4j.core.Vec;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Entity.class)
public class DirtyEntityMixin {
    @ModifyReturnValue(method = "Lnet/minecraft/world/entity/Entity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;",at=@At("RETURN"))
    private Vec3 getDeltaed(Vec3 ret){
        return ret;
    }
    @ModifyVariable(method = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V",at=@At("HEAD"),ordinal=0)
    private Vec3 evil(Vec3 vec){

        return vec;
    }
}
