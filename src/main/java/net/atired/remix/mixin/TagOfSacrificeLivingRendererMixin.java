package net.atired.remix.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import net.atired.remix.REMIX;
import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.accessors.TaggedRenderStateAccessor;
import net.atired.remix.client.RXRenderLayers;
import net.atired.remix.client.shaders.DynamicRemixUniforms;
import net.atired.remix.init.RXItemInit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class TagOfSacrificeLivingRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends EntityRenderer<T, S> implements RenderLayerParent<S, M> {
    @Shadow @Final
    protected ItemModelResolver itemModelResolver;
    @Shadow
    public abstract Identifier getTextureLocation(final S state);
    protected TagOfSacrificeLivingRendererMixin(EntityRendererProvider.Context context) {
        super(context);
    }
    @Unique
    private static final Identifier RECOIL = REMIX.id("textures/entity/recoil_line.png");
    @Unique
    private static final Identifier MUDDY = REMIX.id("textures/entity/muddy.png");

    @Inject(method = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",at=@At("HEAD"))
    private void renderStuff(final S state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera, CallbackInfo ci){
        if(state instanceof TaggedRenderStateAccessor accessor && accessor.getStuckTags()>0){
            renderTags(poseStack,submitNodeCollector,state.lightCoords,accessor.getId(),state.ageInTicks,state.boundingBoxWidth*2,state.eyeHeight,accessor.getStuckTags(),accessor.getTimeToDeath(),accessor);
        }
        if(state instanceof TaggedRenderStateAccessor accessor && accessor.getBashedTime()>0){
            poseStack.pushPose();
            poseStack.translate(0,state.boundingBoxHeight/2,0);
            poseStack.mulPose(new Transformation(null,new Quaternionf().rotationZYX(state.ageInTicks/2.0f+accessor.getId(),state.ageInTicks/3.0f+accessor.getId(),state.ageInTicks/12.0f+accessor.getId()),null,null));
            poseStack.translate(0,-state.boundingBoxHeight/2,0);
        }
        if(state instanceof TaggedRenderStateAccessor accessor && accessor.getDirt()>0){
            poseStack.pushPose();
            float scaled = state.boundingBoxWidth*1.3f+0.1f;
            float dirty = accessor.getDirt()*1.2f;
            submitNodeCollector.submitCustomGeometry(poseStack,RXRenderLayers.entityDither_LitCull(MUDDY),(pose,vert)->{
                Vec3 vec1 = new Vec3(scaled,0,0).yRot(-state.ageInTicks/32.0f).scale(Mth.sin(state.ageInTicks/20)/7+1);
                for (int i = 0; i < 8; i++) {
                    Vec3 vec2 = new Vec3(scaled,0,0).yRot(((i+1))/8.0f*(float)Math.PI*2.0f-state.ageInTicks/32.0f).scale(Mth.sin((i+1)*3.14f/8f*6.0f+state.ageInTicks/20)/7+1);
                    vertex(pose,vert,vec1.x,0,vec1.z,i/2.0f,state.ageInTicks/90.0f,0,0,-1,state.lightCoords,dirty/2);
                    vertex(pose,vert,vec2.x,0,vec2.z,(i+1)/2.0f,state.ageInTicks/90.0f,0,0,-1,state.lightCoords,dirty/2);
                    vertex(pose,vert,vec2.x,-dirty*0.3f,vec2.z,(i+1)/2.0f,state.ageInTicks/90.0f-0.3f*dirty,0,0,-1,state.lightCoords,0);
                    vertex(pose,vert,vec1.x,-dirty*0.3f,vec1.z,i/2.0f,state.ageInTicks/90.0f-0.3f*dirty,0,0,-1,state.lightCoords,0);
                    vertex(pose,vert,vec1.x,0,vec1.z,i/2.0f,state.ageInTicks/90.0f,0,0,1,state.lightCoords,dirty/2);
                    vertex(pose,vert,vec2.x,0,vec2.z,(i+1)/2.0f,state.ageInTicks/90.0f,0,0,1,state.lightCoords,dirty/2);
                    vertex(pose,vert,vec2.x*(1+dirty/4),dirty+Mth.sin(((i+1))/4.0f*(float)Math.PI*4.0f+state.ageInTicks/12.0f)/5.5,vec2.z*(1+dirty/4),(i+1)/2.0f,dirty+Mth.sin(((i+1))/4.0f*(float)Math.PI*4.0f+state.ageInTicks/12.0f)/5.5f+state.ageInTicks/90.0f,0,0,1,state.lightCoords,0);
                    vertex(pose,vert,vec1.x*(1+dirty/4),dirty+Mth.sin((i)/4.0f*(float)Math.PI*4.0f+state.ageInTicks/12.0f)/5.5,vec1.z*(1+dirty/4),i/2.0f,dirty+Mth.sin((i)/4.0f*(float)Math.PI*4.0f+state.ageInTicks/12.0f)/5.5f+state.ageInTicks/90,0,0,1,state.lightCoords,0);


                    vertex(pose,vert,vec1.x,0,vec1.z,i/2.0f,state.ageInTicks/90.0f,0,0,-1,state.lightCoords,dirty/2);
                    vertex(pose,vert,vec2.x,0,vec2.z,(i+1)/2.0f,state.ageInTicks/90.0f,0,0,-1,state.lightCoords,dirty/2);
                    vertex(pose,vert,vec2.x*(1+dirty),dirty/8+Mth.sin(((i+1))/4.0f*(float)Math.PI*4.0f+state.ageInTicks/12.0f)/5.5/8,vec2.z*(1+dirty),(i+1)/2.0f,dirty+Mth.sin(((i+1))/4.0f*(float)Math.PI*4.0f+state.ageInTicks/12.0f)/5.5f+state.ageInTicks/90f,0,0,-1,state.lightCoords,0);
                    vertex(pose,vert,vec1.x*(1+dirty),dirty/8+Mth.sin((i)/4.0f*(float)Math.PI*4.0f+state.ageInTicks/12.0f)/5.5/8,vec1.z*(1+dirty),i/2.0f,dirty+Mth.sin((i)/4.0f*(float)Math.PI*4.0f+state.ageInTicks/12.0f)/5.5f+state.ageInTicks/90,0,0,-1,state.lightCoords,0);
                    vec1=vec2;
                }
            });
            poseStack.popPose();
        }
        if(state instanceof TaggedRenderStateAccessor accessor && accessor.getRecoilTime()>0){
            Vec3 dir = accessor.getDelta().scale(4);
            Vec3 rot = dir.multiply(1,0,1).normalize().yRot(-1.57f).scale(0.5).scale(Math.min(1,dir.length()*4)).scale(Math.pow(Math.max((accessor.getRecoilTime()-2)/30.0f,0.0),0.5f));
            poseStack.pushPose();
            poseStack.translate(0,state.boundingBoxHeight/2,0);
            submitNodeCollector.submitCustomGeometry(poseStack,RXRenderLayers.entityDitherCull(RECOIL),(pose,vert)->{
                vertex(pose,vert,-dir.x+rot.x,-dir.y,-dir.z+rot.z,0,0,0,0,-1,LightCoordsUtil.FULL_BRIGHT,1);
                vertex(pose,vert,-dir.x-rot.x,-dir.y,-dir.z-rot.z,1,0,0,0,-1,LightCoordsUtil.FULL_BRIGHT,1);
                vertex(pose,vert,-rot.x,0,-rot.z,1,1,0,0,-1,LightCoordsUtil.FULL_BRIGHT,0.6f);
                vertex(pose,vert,+rot.x,0,+rot.z,0,1,0,0,-1,LightCoordsUtil.FULL_BRIGHT,0.6f);
            });
            poseStack.popPose();
        }
    }
    @Inject(method = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",at=@At("HEAD"))
    private void renderStateStuff(final T entity, final S state, final float partialTicks, CallbackInfo ci){
        if(state instanceof TaggedRenderStateAccessor accessor && entity instanceof TaggedAccessor taggedAccessor){
            accessor.setStuckTags(taggedAccessor.getStuckTags());
            accessor.setTimeToDeath(taggedAccessor.getTimeToDeath());
            accessor.setBrace(taggedAccessor.getBrace());
            accessor.setBashedTime(taggedAccessor.getBashedTime());
            accessor.setId(entity.getId());
            accessor.setDelta(entity.getDeltaMovement());
            accessor.setDirt(taggedAccessor.getVisualDirt());
            accessor.setRecoilTime(taggedAccessor.getRecoilTime());
            accessor.extractItemGroupRenderState(entity,RXItemInit.TAG_OF_SACRIFICE.getDefaultInstance(),this.itemModelResolver);
        }
    }
    @Inject(method = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V"
            ,at=@At("TAIL"))
    private void renderStuffTail(final S state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera, CallbackInfo ci){
        float braced = 0.0f;
        if(state instanceof TaggedRenderStateAccessor accessor && accessor.getBashedTime()>0){
            poseStack.popPose();
        }
        if(state instanceof TaggedRenderStateAccessor accessor && accessor.getBrace()>0.01f){
            braced=accessor.getBrace();
            poseStack.pushPose();
            if (!state.hasPose(Pose.SLEEPING)) {
                poseStack.mulPose(new Transformation(null,Axis.YP.rotationDegrees(180.0F - state.bodyRot),null,null));
            }

            poseStack.scale(0.9375F, 0.9375F, 0.9375F);
            float scaled = 1f+braced*0.3f;
            poseStack.scale(-scaled, -scaled, scaled);
            float aged = (state.ageInTicks)/12.0f+accessor.getId()*400;

            poseStack.translate(  Mth.cos(aged+1)*Mth.sin(aged)/12.0f, Mth.sin(aged*1.57f*1.f)/24.0f-1.501F/Math.pow(scaled,0.5f),  Mth.sin(aged+1)*Mth.cos(1+aged)/12.0f);
//            if(RXRenderTypes.BRACE_SHADER_INSTANCE!=null){
//                RXRenderTypes.BRACE_SHADER_INSTANCE.safeGetUniform("Revealness").set(braced/3.0f);
//            }
            DynamicRemixUniforms.set(new Vector3f(braced,0,0),0);

            submitNodeCollector.submitModel(this.getModel(),state,poseStack, RXRenderLayers.entityBraceCull(getTextureLocation(state)),LightCoordsUtil.FULL_BRIGHT,OverlayTexture.NO_OVERLAY, ARGB.color((int)(255*braced),255,255,255),null,0x00000000);

            poseStack.popPose();
        }
    }
    private static void renderTags(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int packedLight,
            int id,
            float tickCount,
            float width,
            float eyeHeight,
            int tags,
            int timed,
            TaggedRenderStateAccessor a
    ) {
        RandomSource randomsource = RandomSource.create((long)id);
        if (tags > 0) {

            for (int j = 0; j < tags; j++) {
                poseStack.pushPose();
                float aged = (tickCount*(1+(j%4)/4.0f)+id+j*200)/40.0f;
                float f = randomsource.nextFloat()+ Mth.sin(aged)*0.5f+0.5f;
                f/=2;
                float f1 = randomsource.nextFloat()+Mth.cos(aged+0.9f)*0.5f+0.5f;
                f1/=2;
                float f2 = randomsource.nextFloat()+Mth.cos(aged)*0.5f+0.5f;
                f2/=2;
                float maxX = width;
                float maxY = eyeHeight;
                float sin = 1.0f;
                if(timed>=0){
                    sin-=Mth.sin((timed-20)/13.0f*(float)Math.PI)*3.0f;
                }
                float f3 = (Mth.lerp(f, 0, maxX)-maxX/2.0f)*1.4f*(Mth.sin(aged*5.0f+1.8f)*0.2f+1.2f)*sin;
                float f4 = Mth.lerp(f1, maxY/3, maxY*1.5f)*(Mth.cos(aged*5.0f+1.8f)*0.2f+1.2f);
                float f5 = (Mth.lerp(f2, 0, maxX)-maxX/2.0f)*1.4f*(Mth.cos(aged*5.0f+1.8f)*0.2f+1.2f)*sin ;
                poseStack.translate(f3, f4, f5);
                poseStack.scale(Math.clamp(sin,0,1.0f),Math.clamp(sin,0,1.0f),Math.clamp(sin,0,1.0f));
                Vec3 vec = new Vec3(f3,f4-maxY,f5);
                f = -1.0F * (f * 2.0F - 1.0F);
                f1 = -1.0F * (f1 * 2.0F - 1.0F);
                f2 = -1.0F * (f2 * 2.0F - 1.0F);
                renderStuckItem(poseStack,submitNodeCollector, packedLight, a, f, f1, f2, tickCount,timed*(float)Math.PI/4.0f,sin,vec);
                poseStack.popPose();
            }
        }

    }
    @Unique
    private static final Identifier PULL = REMIX.id("textures/entity/pullstring.png");

    private static void renderStuckItem(PoseStack poseStack,SubmitNodeCollector submitNodeCollector, int packedLight, TaggedRenderStateAccessor accessor, float x, float y, float z, float partialTick, float time, float sin, Vec3 old) {
        float f = Mth.sqrt(x * x + z * z);
        float yrot =((float)(Math.atan2((double)x, (double)z)));
        float xrot = -((float)(Math.atan2((double)y, (double)f)))-(float)Math.PI/2.0f;
        if(sin>0.5){
            poseStack.pushPose();
            sin=(float)Math.pow(sin,0.5f);
            sin-=0.5;
            sin*=0.125f;
            Vec3 dir = new Vec3(0.5*sin,0,0).yRot(yrot);
            float aged = -(partialTick)/30.0f;
            float length = (float)old.length()/2.0f;
            submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(PULL), (pose, consumer) -> {
                vertex(pose,consumer,-dir.x-old.x,-old.y,-dir.z-old.z,0,aged,0,0,1, LightCoordsUtil.FULL_BRIGHT,1.0f);
                vertex(pose,consumer,dir.x-old.x,-old.y,dir.z-old.z,1,aged,0,0,1, LightCoordsUtil.FULL_BRIGHT,1.0f);
                vertex(pose,consumer,dir.x,0,dir.z,1,aged+length,0,0,1,packedLight,1.0f);
                vertex(pose,consumer,-dir.x,0,-dir.z,0,aged+length,0,0,1,packedLight,1.0f);
            });
            poseStack.popPose();
        }
        poseStack.pushPose();

        poseStack.mulPose(new Transformation(null,new Quaternionf().rotationZYX(0,yrot,xrot).rotateY(time/1.0f),null,null));
        accessor.getItem().submit(poseStack, submitNodeCollector, packedLight, OverlayTexture.NO_OVERLAY, 0x00000000);

        //Minecraft.getInstance().getItemRenderer().renderStatic(RXItemInit.TAG_OF_SACRIFICE.toStack(), ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
    }
    @Unique
    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, double x, double y, double z, float u, float v, int normalX, int normalY, int normalZ, int packedLight, float alpha) {
        consumer.addVertex(pose, (float)x, (float)y, (float)z).setColor(1.0f,1.0f,1.0f,alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, (float)normalX, (float)normalZ, (float)normalY);
    }
}
