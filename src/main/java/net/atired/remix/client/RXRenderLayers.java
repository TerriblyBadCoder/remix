package net.atired.remix.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.atired.remix.REMIX;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.BiFunction;

public class RXRenderLayers {
    public static final RenderPipeline.Snippet ENTITY_SNIPPET_DITHER_LIT  = RenderPipeline.builder(new RenderPipeline.Snippet[]{RenderPipelines.MATRICES_FOG_SNIPPET})
            .withVertexShader(REMIX.id("core/dither_lit"))
            .withFragmentShader(REMIX.id("core/dither_lit"))
            .withBindGroupLayout( BindGroupLayout.builder().withUniform("DynamicRemixUniforms",UniformType.UNIFORM_BUFFER).build())
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withBindGroupLayout( BindGroupLayout.builder().withUniform("Sampler4", UniformType.COMBINED_IMAGE_SAMPLER).build())
            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)

            .buildSnippet();

    public static final RenderPipeline ENTITY_DITHER_LIT_CULL_PL = RenderPipelines.register(
            RenderPipeline.builder(new RenderPipeline.Snippet[]{ENTITY_SNIPPET_DITHER_LIT})
                    .withLocation(REMIX.id("pipeline/entity_dither_lit_cull"))
                    .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                    .withShaderDefine("PER_FACE_LIGHTING")
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
                    .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withCull(false).build());

    public static final BiFunction<Identifier,Integer, RenderType> ENTITY_DITHER_LIT_CULL= Util.memoize((texture,integer) -> {
        RenderSetup state = RenderSetup.builder(ENTITY_DITHER_LIT_CULL_PL)
                .setOitPipelines(RenderPipelines.OIT_ENTITY_CULL)
                .withTexture("Sampler0", texture)
                .useLightmap().useOverlay().affectsCrumbling().sortOnUpload().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).createRenderSetup();
        return RenderType.create("entity_dither_lit_cull", state);
    });
    public static RenderType entityDither_LitCull(Identifier location) {
        return ENTITY_DITHER_LIT_CULL.apply(location,1);
    }
    public static final RenderPipeline.Snippet ENTITY_SNIPPET_DITHER  = RenderPipeline.builder(new RenderPipeline.Snippet[]{RenderPipelines.MATRICES_FOG_SNIPPET})
            .withVertexShader(REMIX.id("core/dither"))
            .withFragmentShader(REMIX.id("core/dither"))
            .withBindGroupLayout( BindGroupLayout.builder().withUniform("DynamicRemixUniforms",UniformType.UNIFORM_BUFFER).build())
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withBindGroupLayout( BindGroupLayout.builder().withUniform("Sampler4", UniformType.COMBINED_IMAGE_SAMPLER).build())
            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)

            .buildSnippet();

    public static final RenderPipeline ENTITY_DITHER_CULL_PL = RenderPipelines.register(
            RenderPipeline.builder(new RenderPipeline.Snippet[]{ENTITY_SNIPPET_DITHER})
                    .withLocation(REMIX.id("pipeline/entity_dither_cull"))
                    .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                    .withShaderDefine("PER_FACE_LIGHTING")
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
                    .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withCull(false).build());

    private static final Identifier DITHER = REMIX.id("textures/entity/parry.png");
    public static final BiFunction<Identifier,Integer, RenderType> ENTITY_DITHER_CULL= Util.memoize((texture,integer) -> {
        RenderSetup state = RenderSetup.builder(ENTITY_DITHER_CULL_PL)
                .setOitPipelines(RenderPipelines.OIT_ENTITY_CULL)
                .withTexture("Sampler0", texture)
                .withTexture("Sampler4", DITHER)
                .useLightmap().useOverlay().affectsCrumbling().sortOnUpload().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).createRenderSetup();
        return RenderType.create("entity_dither_cull", state);
    });
    public static RenderType entityDitherCull(Identifier location) {
        return ENTITY_DITHER_CULL.apply(location,1);
    }
    public static final RenderPipeline.Snippet ENTITY_SNIPPET_BRACE  = RenderPipeline.builder(new RenderPipeline.Snippet[]{RenderPipelines.MATRICES_FOG_SNIPPET})
            .withVertexShader(REMIX.id("core/brace"))
            .withFragmentShader(REMIX.id("core/brace"))
            .withBindGroupLayout( BindGroupLayout.builder().withUniform("DynamicRemixUniforms",UniformType.UNIFORM_BUFFER).build())
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withBindGroupLayout( BindGroupLayout.builder().withUniform("Sampler4", UniformType.COMBINED_IMAGE_SAMPLER).build())
            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)

            .buildSnippet();

    public static final RenderPipeline ENTITY_BRACE_CULL_PL = RenderPipelines.register(
            RenderPipeline.builder(new RenderPipeline.Snippet[]{ENTITY_SNIPPET_BRACE})
                    .withLocation(REMIX.id("pipeline/entity_brace_cull"))
                    .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                    .withShaderDefine("PER_FACE_LIGHTING")
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
                    .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withCull(false).build());

    private static final Identifier BRACE = REMIX.id("textures/entity/parry.png");
    public static final BiFunction<Identifier,Integer, RenderType> ENTITY_BRACE_CULL= Util.memoize((texture,integer) -> {
        RenderSetup state = RenderSetup.builder(ENTITY_BRACE_CULL_PL)
                .setOitPipelines(RenderPipelines.OIT_ENTITY_CULL)
                .withTexture("Sampler0", texture)
                .withTexture("Sampler4", BRACE)
                .useLightmap().useOverlay().affectsCrumbling().sortOnUpload().setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE).createRenderSetup();
        return RenderType.create("entity_brace_cull", state);
    });
    public static RenderType entityBraceCull(Identifier location) {
        return ENTITY_BRACE_CULL.apply(location,1);
    }
    public static void initialize(){

    }
}
