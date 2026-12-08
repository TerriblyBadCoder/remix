package net.atired.remix.mixin;

import net.atired.remix.REMIX;
import net.atired.remix.accessors.TaggedAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class HUDMixin {

    @Unique
    private static final Identifier HEART_LEVEL_LOCATION = REMIX.id("textures/gui/heartlevel.png");
    @Inject(method = "extractHearts(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V",at=@At("TAIL"))
    private void tailedHeart(final GuiGraphicsExtractor graphics, final Player player, final int xLeft, final int yLineBase, final int healthRowHeight, final int heartOffsetIndex, final float maxHealth, final int currentHealth, final int oldHealth, final int absorption, final boolean blink, CallbackInfo callbackInfo){
        if(Minecraft.getInstance().player instanceof TaggedAccessor accessor){
            float valued = (float) (Minecraft.getInstance().player.getMaxHealth()*(1.0f-Math.pow(0.8f,1.0f+accessor.getStuckTags()*.5f)));
            int off = (int)(valued*maxHealth/20.0f*9.0f);
            int ok = ((int)(maxHealth)/2-1);
            graphics.blit(HEART_LEVEL_LOCATION,xLeft-4*ok+off,yLineBase-2,xLeft-4*ok+off+9,yLineBase-2+12,0,1,0,1);
        }
    }
}
