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

public record DirtyPayload(int playerID) implements CustomPacketPayload {

    public static final Type<DirtyPayload> TYPE = new Type<>(REMIX.id("dirty"));
    public static final StreamCodec<ByteBuf, DirtyPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            DirtyPayload::playerID,
            DirtyPayload::new
    );
    public static void handleData(DirtyPayload pay, ClientPlayNetworking.Context context) {
        if (context.client().level!=null) {
            Level test = context.player().level();
            Entity entity =test.getEntity(pay.playerID);
            if(entity instanceof TaggedAccessor accessor){
                accessor.setDirt(Math.min(1,accessor.getDirt()+0.25f));
            }
        }
    }
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}