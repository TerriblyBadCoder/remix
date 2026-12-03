package net.atired.remix.mixin;

import net.atired.remix.REMIX;
import net.atired.remix.init.RXItemComponentInit;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public class GUIMixin {
    @Shadow @Final
    public GuiRenderState guiRenderState;

    @Unique
    private static final Identifier SLATE_OVERLAY_LOCATION = REMIX.id("textures/item/slate_overlay.png");
    @Inject(method = "item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;III)V",at=@At("TAIL"))
    private void slateOverlay(final @Nullable LivingEntity owner, final @Nullable Level level, final ItemStack itemStack, final int x, final int y, final int seed, CallbackInfo ci){
        if(itemStack.has(RXItemComponentInit.IMBUEMENT_TYPE))
            ((GuiGraphicsExtractor)(Object)this).blit(SLATE_OVERLAY_LOCATION,x,y,x+16,y+16,0,1,0,1);
    }

}
