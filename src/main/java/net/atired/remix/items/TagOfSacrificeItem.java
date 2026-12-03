package net.atired.remix.items;

import net.atired.remix.entities.TagOfSacrificeEntity;
import net.atired.remix.init.RXEntityInit;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

public class TagOfSacrificeItem extends Item implements ProjectileItem {
    public TagOfSacrificeItem(Properties properties) {
        super(properties);
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack itemStack, Direction direction) {
        TagOfSacrificeEntity tagOfSacrifice = new TagOfSacrificeEntity(RXEntityInit.TAG_OF_SACRIFICE, level);
        tagOfSacrifice.setPos(position.x(),position.y(),position.z());
        return null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        level.playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide()) {
            TagOfSacrificeEntity tagOfSacrifice = new TagOfSacrificeEntity(RXEntityInit.TAG_OF_SACRIFICE, level);
            tagOfSacrifice.setPos(player.getEyePosition().add(player.getViewVector(1).scale(0.1)));
            tagOfSacrifice.setItem(itemstack);
            tagOfSacrifice.setOwner(player);
            tagOfSacrifice.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(tagOfSacrifice);
        }
        player.getCooldowns().addCooldown(itemstack,9);
        player.awardStat(Stats.ITEM_USED.get(this));
        itemstack.consume(1, player);
        return InteractionResult.SUCCESS;
    }


}
