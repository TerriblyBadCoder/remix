package net.atired.remix.networking;

import io.netty.buffer.ByteBuf;
import net.atired.remix.REMIX;
import net.atired.remix.accessors.TaggedAccessor;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public record FlingPayload(int playerID,int targetID) implements CustomPacketPayload {

    public static final Type<FlingPayload> TYPE = new Type<>(REMIX.id("fling"));
    public static final StreamCodec<ByteBuf, FlingPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            FlingPayload::playerID,
            ByteBufCodecs.VAR_INT,
            FlingPayload::targetID,
            FlingPayload::new
    );
    public static void handleData(FlingPayload pay, ClientPlayNetworking.Context context) {
        if (context.client().level!=null) {
            Level test = context.player().level();
            Entity entity =test.getEntity(pay.playerID);
            if(entity instanceof TaggedAccessor accessor&&test.getEntity(pay.targetID) instanceof LivingEntity living){
                accessor.setLivingFlung(living);
                accessor.setDragAway(20);
            }
        }
    }
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}