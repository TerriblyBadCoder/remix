package net.atired.remix.accessors;

import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public interface TaggedRenderStateAccessor {
    float getBrace();
    void setBrace(float stuck);
    int getStuckTags();
    int getTimeToDeath();
    void setTimeToDeath(int ttd);
    int getId();
    void setId(int id);
    int getRecoilTime();

    void setRecoilTime(int recoilTime);
    float getDirt();

    void setDirt(float dirt);
    int getBashedTime();

    void setBashedTime(int bashed);
    Vec3 getDelta();

    void setDelta(Vec3 recoilTime);
    int extractItemGroupRenderState(Entity entity, ItemStack stack, ItemModelResolver itemModelResolver);

    void setStuckTags(int stuck);
    ItemStackRenderState getItem();

}
