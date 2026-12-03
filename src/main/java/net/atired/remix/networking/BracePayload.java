package net.atired.remix.networking;

import io.netty.buffer.ByteBuf;
import net.atired.remix.REMIX;
import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.init.RXMobEffectInit;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public record BracePayload(int playerID,int level,int duration) implements CustomPacketPayload {

    public static final Type<BracePayload> TYPE = new Type<>(REMIX.id("brace"));
    public static final StreamCodec<ByteBuf, BracePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            BracePayload::playerID,
            ByteBufCodecs.VAR_INT,
            BracePayload::level,
            ByteBufCodecs.VAR_INT,
            BracePayload::duration,
            BracePayload::new
    );
    public static void handleData(BracePayload pay, ClientPlayNetworking.Context context) {
        if (context.client().level!=null) {
            Level test = context.player().level();
            Entity entity =test.getEntity(pay.playerID);
            if(entity instanceof LivingEntity living){
                living.addEffect(new MobEffectInstance(RXMobEffectInit.BRACE,pay.duration,pay.level));
            }
        }
    }
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}