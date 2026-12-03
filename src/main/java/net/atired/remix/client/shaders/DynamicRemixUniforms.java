package net.atired.remix.client.shaders;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.frontend.shaders.PipelineBuilder;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Vector3fc;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;

public class DynamicRemixUniforms {

    public static final int SIZE = new Std140SizeCalculator().putFloat().putFloat().putVec3().get();
    private static final int DEFAULT_CAPACITY = 2;

    public static final GpuBuffer BUFFER = RenderSystem.getDevice().createBuffer(() -> "Dynamic Remix Transforms UBO", 136, SIZE);
    public static void set(Vector3fc cameraPos, float powuh){
        MemoryStack stack = MemoryStack.stackPush();

        try{
            ByteBuffer byteBuffer = Std140Builder.onStack(stack,SIZE).putFloat(powuh).putVec3(cameraPos).get();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(BUFFER.slice(),byteBuffer);
        } catch (Throwable var17) {
            if (stack != null) {
                try {
                    stack.close();
                } catch (Throwable var16) {
                    var17.addSuppressed(var16);
                }
            }

            throw var17;
        }
        if (stack != null) {
            stack.close();
        }
    }
}
