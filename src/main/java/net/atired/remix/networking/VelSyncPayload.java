package net.atired.remix.networking;

import io.netty.buffer.ByteBuf;
import net.atired.remix.REMIX;
import net.atired.remix.init.RXMobEffectInit;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public record VelSyncPayload(int playerID,double x, double y, double z) implements CustomPacketPayload {

    public static final Type<VelSyncPayload> TYPE = new Type<>(REMIX.id("velsync"));
    public static final StreamCodec<ByteBuf, VelSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            VelSyncPayload::playerID,
            ByteBufCodecs.DOUBLE,
            VelSyncPayload::x,
            ByteBufCodecs.DOUBLE,
            VelSyncPayload::y,
            ByteBufCodecs.DOUBLE,
            VelSyncPayload::z,
            VelSyncPayload::new
    );
    public static void handleData(VelSyncPayload pay, ClientPlayNetworking.Context context) {
        if (context.client().level!=null) {
            Level test = context.player().level();
            Entity entity =test.getEntity(pay.playerID);
            if(entity instanceof LivingEntity living){
                living.setDeltaMovement(pay.x,pay.y,pay.z);
            }
        }
    }
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}