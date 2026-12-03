package net.atired.remix;

import net.atired.remix.init.*;
import net.atired.remix.networking.BracePayload;
import net.atired.remix.networking.FlingPayload;
import net.atired.remix.networking.TaggedPayload;
import net.atired.remix.networking.VelSyncPayload;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class REMIX implements ModInitializer {
	public static final String MOD_ID = "remix";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		RXItemInit.initialize();
		RXEntityInit.initialize();
		RXParticleInit.initialize();
		RXMobEffectInit.initialize();
		RXItemComponentInit.initialize();
		PayloadTypeRegistry.clientboundPlay().register(TaggedPayload.TYPE, TaggedPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(BracePayload.TYPE, BracePayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(FlingPayload.TYPE, FlingPayload.STREAM_CODEC);
		PayloadTypeRegistry.clientboundPlay().register(VelSyncPayload.TYPE, VelSyncPayload.STREAM_CODEC);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
