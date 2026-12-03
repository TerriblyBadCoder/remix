package net.atired.remix.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.client.shaders.DynamicRemixUniforms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSystem.class)
public class RenderSystemMixin {

    @Inject(method = "bindDefaultUniforms",at = @At("TAIL"))
    private static void mixinUniforms(RenderPass pass, CallbackInfo ci){

        GpuBuffer gpuBufferSlice = DynamicRemixUniforms.BUFFER;

        pass.setUniform("DynamicRemixUniforms", gpuBufferSlice);
    }
}
