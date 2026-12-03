package net.atired.remix.networking;

import io.netty.buffer.ByteBuf;
import net.atired.remix.REMIX;
import net.atired.remix.accessors.TaggedAccessor;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public record TaggedPayload(int playerID) implements CustomPacketPayload {

    public static final Type<TaggedPayload> TYPE = new Type<>(REMIX.id("tagged"));
    public static final StreamCodec<ByteBuf, TaggedPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            TaggedPayload::playerID,
            TaggedPayload::new
    );
    public static void handleData(TaggedPayload pay, ClientPlayNetworking.Context context) {
        if (context.client().level!=null) {
            Level test = context.player().level();
            Entity entity =test.getEntity(pay.playerID);
            if(entity instanceof TaggedAccessor accessor){
                accessor.setStuckTags(accessor.getStuckTags()+1);
            }
        }
    }
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}