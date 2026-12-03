package net.atired.remix.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.atired.remix.entities.MudBallEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

public class MudBallRenderer extends ThrownItemRenderer<MudBallEntity> {
    public MudBallRenderer(EntityRendererProvider.Context context, float scale, boolean fullBright) {
        super(context, scale, fullBright);
    }
    public MudBallRenderer(EntityRendererProvider.Context context) {
        super(context, 1, false);
    }
    @Override
    public void submit(ThrownItemRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
