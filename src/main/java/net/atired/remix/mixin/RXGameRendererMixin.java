package net.atired.remix.mixin;

import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import net.atired.remix.REMIX;
import net.atired.remix.accessors.GameRendererPoolAccessor;
import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.client.REMIXClient;
import net.atired.remix.client.shaders.DynamicRemixUniforms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class RXGameRendererMixin implements GameRendererPoolAccessor {

    @Shadow @Final
    private CrossFrameResourcePool resourcePool;
    @Override
    public GraphicsResourceAllocator getPool() {
        return resourcePool;
    }
    @Inject(method = "Lnet/minecraft/client/renderer/GameRenderer;applyPostEffects()V",at=@At("TAIL"))
    private void processMixinDoohickey(CallbackInfo ci){
        if(Minecraft.getInstance().player instanceof TaggedAccessor accessor){
            REMIXClient.PROXY.lerpedDirt= Mth.lerp(0.03f,REMIXClient.PROXY.lerpedDirt,accessor.getDirt()>0.1?1f:0);
            DynamicRemixUniforms.set(new Vector3f(0,REMIXClient.PROXY.lerpedDirt,0),0);
        }
        PostChain postEffectProcessor = Minecraft.getInstance().getShaderManager().getPostChain(REMIX.id("dirtied"), LevelTargetBundle.MAIN_TARGETS);
        if (postEffectProcessor != null) {
            postEffectProcessor.process(Minecraft.getInstance().gameRenderer.mainRenderTarget(),this.resourcePool);
        }
    }
}
