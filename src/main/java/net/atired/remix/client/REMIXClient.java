package net.atired.remix.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import net.atired.remix.REMIX;
import net.atired.remix.accessors.GameRendererPoolAccessor;
import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.client.particles.*;
import net.atired.remix.client.renderers.MudBallRenderer;
import net.atired.remix.client.renderers.SwordBeamRenderer;
import net.atired.remix.client.renderers.TagOfSacrificeRenderer;
import net.atired.remix.client.shaders.DynamicRemixUniforms;
import net.atired.remix.client.shaders.RXClientProxy;
import net.atired.remix.init.RXEntityInit;
import net.atired.remix.init.RXItemComponentInit;
import net.atired.remix.init.RXParticleInit;
import net.atired.remix.networking.BracePayload;
import net.atired.remix.networking.FlingPayload;
import net.atired.remix.networking.TaggedPayload;
import net.atired.remix.networking.VelSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Unique;

public class REMIXClient implements ClientModInitializer {
	public static RXClientProxy PROXY = new RXClientProxy();
	@Override
	public void onInitializeClient() {
		EntityRenderers.register(RXEntityInit.TAG_OF_SACRIFICE, TagOfSacrificeRenderer::new);
		EntityRenderers.register(RXEntityInit.SWORD_BEAM, SwordBeamRenderer::new);
		EntityRenderers.register(RXEntityInit.MUD_BALL, MudBallRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(TaggedPayload.TYPE, TaggedPayload::handleData);
		ClientPlayNetworking.registerGlobalReceiver(FlingPayload.TYPE, FlingPayload::handleData);
		ClientPlayNetworking.registerGlobalReceiver(BracePayload.TYPE, BracePayload::handleData);
		ClientPlayNetworking.registerGlobalReceiver(VelSyncPayload.TYPE, VelSyncPayload::handleData);

		ParticleProviderRegistry.getInstance().register(RXParticleInit.TAG_PARTICLE, TagParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(RXParticleInit.SPARK_PARTICLE, SparkParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(RXParticleInit.SLASH_PARTICLE, SlashParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(RXParticleInit.RECOIL_PARTICLE, RecoilParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(RXParticleInit.BASH_PARTICLE, BashParticle.Provider::new);

		ItemComponentTooltipProviderRegistry.addAfter(DataComponents.ENCHANTMENTS, RXItemComponentInit.IMBUEMENT_TYPE);
		LevelRenderEvents.START_MAIN.register((context)-> {

				});
		LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register((context)-> {

			if(Minecraft.getInstance().player instanceof TaggedAccessor accessor && !Minecraft.getInstance().gameRenderer.mainCamera().isDetached() && accessor.getRecoilTime()>0){
				LocalPlayer player = Minecraft.getInstance().player;
				Vec3 dir = player.getDeltaMovement().scale(4);
				PoseStack poseStack = context.poseStack();
				Vec3 rot = dir.multiply(1,0,1).normalize().yRot(-1.57f).scale(0.5).scale(Math.min(1,dir.length()*4)).scale(Math.pow(Math.max((accessor.getRecoilTime()-2)/30.0f,0.0),0.5f));
				poseStack.pushPose();
				poseStack.translate(0,-player.getBbHeight()/2,0);
				context.submitNodeCollector().submitCustomGeometry(poseStack, RXRenderLayers.entityDitherCull(RECOIL),(pose, vert)->{
					vertex(pose,vert,-dir.x+rot.x,-dir.y,-dir.z+rot.z,0,0,0,0,-1, LightCoordsUtil.FULL_BRIGHT,0.83f);
					vertex(pose,vert,-dir.x-rot.x,-dir.y,-dir.z-rot.z,1,0,0,0,-1,LightCoordsUtil.FULL_BRIGHT,0.83f);
					vertex(pose,vert,-rot.x,0,-rot.z,1,1,0,0,-1,LightCoordsUtil.FULL_BRIGHT,0);
					vertex(pose,vert,+rot.x,0,+rot.z,0,1,0,0,-1,LightCoordsUtil.FULL_BRIGHT,0);
				});
				poseStack.popPose();
			}
			if(Minecraft.getInstance().player instanceof TaggedAccessor accessor && !Minecraft.getInstance().gameRenderer.mainCamera().isDetached() && accessor.getLivingFlung()!=null){
				LocalPlayer player = Minecraft.getInstance().player;
				LivingEntity living = accessor.getLivingFlung();
				Vec3 tarPos = living.getPosition(1).add(0,living.getBbHeight()/2,0);
				Vec3 dirFromMe = player.getEyePosition().subtract(tarPos).scale(-1);
				Vec3 view = player.getViewVector(1).scale(dirFromMe.length());
				Vec3 dirFrom= player.getEyePosition().add(view.scale(dirFromMe.length())).subtract(tarPos).normalize();
				double scaled = Math.clamp(dirFromMe.normalize().distanceTo(view.normalize())-0.33,0,1);
				PoseStack poseStack = context.poseStack();
				double dist = dirFromMe.distanceTo(view);
				Vec3 rot = new Vec3(0,scaled,0);
				poseStack.pushPose();
				context.submitNodeCollector().submitCustomGeometry(poseStack, RXRenderLayers.entityDitherCull(POINT),(pose, vert)->{
					vertex(pose,vert,dirFromMe.x+rot.x,dirFromMe.y+rot.y,dirFromMe.z+rot.z,0.5f-(float)scaled/2.0f,0,0,0,-1, LightCoordsUtil.FULL_BRIGHT,1f);
					vertex(pose,vert,dirFromMe.x-rot.x,dirFromMe.y-rot.y,dirFromMe.z-rot.z,0.5f+(float)scaled/2.0f,0,0,0,-1,LightCoordsUtil.FULL_BRIGHT,1f);
					vertex(pose,vert,view.x-rot.x,view.y-rot.y,view.z-rot.z,0.5f+(float)scaled/2.0f,-(float)dist,0,0,-1,LightCoordsUtil.FULL_BRIGHT,0);
					vertex(pose,vert,view.x+rot.x,view.y+rot.y,view.z+rot.z,0.5f-(float)scaled/2.0f,-(float)dist,0,0,-1,LightCoordsUtil.FULL_BRIGHT,0);
				});
				poseStack.popPose();
			}
		});
	}
	private static final Identifier RECOIL = REMIX.id("textures/entity/recoil_line.png");
	private static final Identifier POINT = REMIX.id("textures/entity/pointer.png");

	private static void vertex(PoseStack.Pose pose, VertexConsumer consumer, double x, double y, double z, float u, float v, int normalX, int normalY, int normalZ, int packedLight, float alpha) {
		consumer.addVertex(pose, (float)x, (float)y, (float)z).setColor(1.0f,1.0f,1.0f,alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, (float)normalX, (float)normalZ, (float)normalY);
	}
}