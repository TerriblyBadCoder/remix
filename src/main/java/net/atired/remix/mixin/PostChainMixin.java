package net.atired.remix.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.UniformType;
import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(PostChain.class)
public class PostChainMixin {
    @WrapOperation(method = "Lnet/minecraft/client/renderer/PostChain;createPass(Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/client/renderer/PostChainConfig$Pass;Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/PostPass;",at= @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/pipeline/BindGroupLayout$Builder;withUniform(Ljava/lang/String;Lcom/mojang/renderpearl/api/pipeline/UniformType;)Lcom/mojang/renderpearl/api/pipeline/BindGroupLayout$Builder;",ordinal = 1))
    private static BindGroupLayout.Builder createRemixPass(BindGroupLayout.Builder instance, String name, UniformType type, Operation<BindGroupLayout.Builder> original){
        instance.withUniform("DynamicRemixUniforms",UniformType.UNIFORM_BUFFER);
        return original.call(instance,name,type);
    }
}
