package net.atired.remix.mixin;

import net.atired.remix.accessors.TaggedAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity {

    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick",at=@At("HEAD"))
    private void tickTock(CallbackInfo ci) {

        if (this instanceof TaggedAccessor accessor && accessor.getEvilLower()>0) {
            this.attackStrengthTicker -= 1;
            accessor.lowerEvilLower();
            this.itemSwapTicker -= 1;
        }
    }
}
