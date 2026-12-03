package net.atired.remix.entities;

import net.atired.remix.accessors.TaggedAccessor;
import net.atired.remix.init.RXEntityInit;
import net.atired.remix.init.RXItemInit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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
        if(hitResult.getEntity() instanceof TaggedAccessor accessor){
            System.out.println("ok");
            accessor.setDirt(1);
        }
        super.onHitEntity(hitResult);
    }

    @Override
    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
    }

    @Override
    protected Item getDefaultItem() {
        return RXItemInit.MUD_BALL;
    }
}
