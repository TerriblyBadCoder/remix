package net.atired.remix.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.atired.remix.REMIX;
import net.atired.remix.client.RXRenderLayers;
import net.atired.remix.client.renderers.renderStates.SwordBeamRenderState;
import net.atired.remix.entities.SwordBeamEntity;
import net.fabricmc.loader.impl.lib.sat4j.core.Vec;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SwordBeamRenderer extends EntityRenderer<SwordBeamEntity, SwordBeamRenderState> {
    private static final Identifier BEAM = REMIX.id("textures/entity/sword_beam.png");
    public SwordBeamRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void submit(SwordBeamRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        super.submit(state, poseStack, submitNodeCollector, camera);
        poseStack.pushPose();
        poseStack.translate(0,0.5,0);
        Vec3 dir = state.dir.normalize();
        Vec3 off = dir.normalize().yRot(3.14f/2.0f);
        float mul = (float)Math.pow(Math.clamp((state.dir.length()-0.2)*4.0,0,1),2);
        float atan2 = (float)Mth.atan2(off.x,off.z);
        float asin = (float)Math.asin(off.y);
        submitNodeCollector.submitCustomGeometry(poseStack, RXRenderLayers.entityDitherCull(BEAM),(pose,consumer)->{
            Vec3 dirOff1=dir.scale(-1);
            Vec3 off2 = new Vec3(0,0,1/(mul*0.5+0.5)).xRot(state.rot/12.0f).zRot(asin).yRot(atan2);
            Vec3 off1;
            for (int i = 0; i < 6; i++) {
                Vec3 dirOff2= dir.scale(mul*i/3.0f-mul);
                off1=new Vec3(0,0,1/(mul*0.5+0.5)).xRot(mul*i/3.0f+state.rot/12.0f).zRot(asin).yRot(atan2);
                vertex(pose,consumer,dirOff2.x-off1.x,dirOff2.y-off1.y,dirOff2.z-off1.z,0,1.0f-(i+1)/6.0f,0,0,-1, LightCoordsUtil.FULL_BRIGHT,(i+1)/6.0f);
                vertex(pose,consumer,dirOff2.x+off1.x,dirOff2.y+off1.y,dirOff2.z+off1.z,1,1.0f-(i+1)/6.0f,0,0,-1, LightCoordsUtil.FULL_BRIGHT,(i+1)/6.0f);
                vertex(pose,consumer,dirOff1.x+off2.x,dirOff1.y+off2.y,dirOff1.z+off2.z,1,1.0f-(i)/6.0f,0,0,-1, LightCoordsUtil.FULL_BRIGHT,i/6.0f);
                vertex(pose,consumer,dirOff1.x-off2.x,dirOff1.y-off2.y,dirOff1.z-off2.z,0,1.0f-(i)/6.0f,0,0,-1, LightCoordsUtil.FULL_BRIGHT,i/6.0f);
                dirOff1=dirOff2;
                off2=off1;
            }
        });
        poseStack.popPose();
    }
    public static void vertex(PoseStack.Pose pose, VertexConsumer consumer, double x, double y, double z, float u, float v, int normalX, int normalY, int normalZ, int packedLight, float alpha) {
        consumer.addVertex(pose, (float)x, (float)y, (float)z).setColor(1.0f,1.0f,1.0f,alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, (float)normalX, (float)normalZ, (float)normalY);
    }
    @Override
    public void extractRenderState(SwordBeamEntity entity, SwordBeamRenderState state, float partialTicks) {
        state.dir=entity.getDeltaMovement();
        state.rot=entity.rot;
        super.extractRenderState(entity, state, partialTicks);
    }

    @Override
    public SwordBeamRenderState createRenderState() {
        return new SwordBeamRenderState();
    }
}
