package net.atired.remix.entities;

import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.init.RXEntityInit;
import net.atired.remix.init.RXItemInit;
import net.atired.remix.networking.DirtyPayload;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class MudBallEntity extends ThrowableItemProjectile {
    public MudBallEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }


    public MudBallEntity(final Level level, final LivingEntity mob, final ItemStack itemStack) {
        super(RXEntityInit.MUD_BALL, mob, level, itemStack);
    }

    public MudBallEntity(final Level level, final double x, final double y, final double z, final ItemStack itemStack) {
        super(RXEntityInit.MUD_BALL, x, y, z, level, itemStack);
    }
    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        if(level() instanceof ServerLevel serverLevel){
            DirtyPayload payload= new DirtyPayload(hitResult.getEntity().getId());
            for (ServerPlayer serverPlayer : PlayerLookup.tracking(serverLevel,getOnPos())){
                ServerPlayNetworking.send(serverPlayer,payload);
            }
            if(hitResult.getEntity() instanceof TaggedAccessor accessor){
                accessor.setDirt(Math.min(1,accessor.getDirt()+0.25f));
            }
            this.level().broadcastEntityEvent(this, (byte)3);
            discard();
        }
        super.onHitEntity(hitResult);
    }
    public void handleEntityEvent(final @EntityEvent.Value byte id) {
        if (id == 3) {
            ParticleOptions particle = new BlockParticleOption(ParticleTypes.BLOCK_CRUMBLE, Blocks.MUD.defaultBlockState());

            for(int i = 0; i < 8; ++i) {
                this.level().addParticle(particle, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
            }
        }

    }
    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        if (!this.level().isClientSide()) {
            this.level().broadcastEntityEvent(this, (byte)3);
            this.discard();
        }
        super.onHitBlock(hitResult);
    }

    @Override
    protected Item getDefaultItem() {
        return RXItemInit.MUD_BALL;
    }
}
