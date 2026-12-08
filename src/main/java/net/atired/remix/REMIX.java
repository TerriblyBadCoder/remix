package net.atired.remix;

import net.atired.remix.init.*;
import net.atired.remix.networking.*;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class REMIX implements ModInitializer {
	public static final String MOD_ID = "remix";

	@Override
	public void onInitialize() {
		RXItemInit.initialize();
		RXEntityInit.initialize();
		RXParticleInit.initialize();
		RXMobEffectInit.initialize();
		RXItemComponentInit.initialize();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RXCreativeMenu.CUSTOM_CREATIVE_TAB_KEY, RXCreativeMenu.CUSTOM_CREATIVE_TAB);
		PayloadTypeRegistry.clientboundPlay().register(TaggedPayload.TYPE, TaggedPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(BracePayload.TYPE, BracePayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(FlingPayload.TYPE, FlingPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(VelSyncPayload.TYPE, VelSyncPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(DirtyPayload.TYPE, DirtyPayload.STREAM_CODEC);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
