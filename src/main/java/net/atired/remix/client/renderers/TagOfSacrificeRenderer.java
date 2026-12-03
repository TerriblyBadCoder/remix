package net.atired.remix.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Transformation;
import net.atired.remix.REMIX;
import net.atired.remix.client.renderers.renderStates.TagOfSacrificeRenderState;
import net.atired.remix.entities.TagOfSacrificeEntity;
import net.atired.remix.init.RXItemInit;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class TagOfSacrificeRenderer extends EntityRenderer<TagOfSacrificeEntity, TagOfSacrificeRenderState> {
    private final ItemModelResolver itemRenderer;
    private static final Identifier IMPACT = REMIX.id("textures/entity/dot.png");
    public TagOfSacrificeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemModelResolver();
    }


    @Override
    public void submit(TagOfSacrificeRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        TagOfSacrificeEntity entity = state.entity;
        if (entity.tickCount >= 2) {
            poseStack.pushPose();
            Vec3 dir = (entity.storedDir.length()>=0.01? entity.storedDir:entity.getDeltaMovement()).normalize();

            float yaw = (float) Mth.atan2(dir.x,dir.z);
            float pitch = (float)Math.asin(dir.y);
            Vec3 okay = entity.storedDir.normalize();
            poseStack.translate(okay.x()/2,okay.y()/2, okay.z()/2);
            poseStack.mulPose(new Transformation(null,new Quaternionf().rotationZYX(0,yaw,-pitch-3.14f/2.0f).rotateY(Mth.sin(entity.getId())*10),null,null));
            state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
            poseStack.popPose();
        }
        if(entity.getDir()>-1) {
            int dir2 = entity.getDir();
            poseStack.pushPose();
            Vector3fc vector3f = entity.getImpact();
            poseStack.translate(vector3f.x(), vector3f.y(), vector3f.z());
            if (dir2 == 2) {
                poseStack.mulPose(new Transformation(null,new Quaternionf().rotationY(3.14f / 2.0f),null,null));
            }
            if (dir2 == 1) {
                poseStack.mulPose(new Transformation(null,new Quaternionf().rotationZ(3.14f / 2.0f),null,null));
            }
            int packedLight = state.lightCoords;
            poseStack.mulPose(new Transformation(null,new Quaternionf().rotationX(Mth.cos(entity.getId() * 2) * 10),null,null));
            submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucent(IMPACT), (pose, consumer) -> {
                vertex(pose,consumer,0.01,0.33,-0.33,0,0,0,0,-1,packedLight,1.0f);
                vertex(pose,consumer,0.01,0.33,0.33,1,0,0,0,-1,packedLight,1.0f);
                vertex(pose,consumer,0.01,-0.33,0.33,1,1,0,0,-1,packedLight,1.0f);
                vertex(pose,consumer,0.01,-0.33,-0.33,0,1,0,0,-1,packedLight,1.0f);
                vertex(pose,consumer,-0.01,0.33,-0.33,0,0,0,0,-1,packedLight,1.0f);
                vertex(pose,consumer,-0.01,0.33,0.33,1,0,0,0,-1,packedLight,1.0f);
                vertex(pose,consumer,-0.01,-0.33,0.33,1,1,0,0,-1,packedLight,1.0f);
                vertex(pose,consumer,-0.01,-0.33,-0.33,0,1,0,0,-1,packedLight,1.0f);
            });
            poseStack.popPose();
        }
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
    @Override
    public void extractRenderState(TagOfSacrificeEntity entity, TagOfSacrificeRenderState state, float partialTicks) {
        state.entity=entity;

        state.extractItemGroupRenderState(entity, RXItemInit.TAG_OF_SACRIFICE.getDefaultInstance(),itemRenderer);
        super.extractRenderState(entity, state, partialTicks);
    }

    public void vertex(PoseStack.Pose pose, VertexConsumer consumer, double x, double y, double z, float u, float v, int normalX, int normalY, int normalZ, int packedLight, float alpha) {
        consumer.addVertex(pose, (float)x, (float)y, (float)z).setColor(1.0f,1.0f,1.0f,alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, (float)normalX, (float)normalZ, (float)normalY);
    }
    @Override
    public TagOfSacrificeRenderState createRenderState() {
        return new TagOfSacrificeRenderState();
    }
}
