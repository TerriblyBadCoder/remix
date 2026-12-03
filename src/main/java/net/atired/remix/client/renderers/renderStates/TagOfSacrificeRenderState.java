package net.atired.remix.client.renderers.renderStates;

import net.atired.remix.entities.TagOfSacrificeEntity;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class TagOfSacrificeRenderState extends EntityRenderState {
    public TagOfSacrificeEntity entity;

    public final ItemStackRenderState item = new ItemStackRenderState();
    public int extractItemGroupRenderState(final Entity entity, final ItemStack stack, final ItemModelResolver itemModelResolver) {
        itemModelResolver.updateForNonLiving(this.item, stack, ItemDisplayContext.GROUND, entity);
        return ItemClusterRenderState.getSeedForItemStack(stack);
    }
}
