package net.atired.remix.accessors;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface TaggedAccessor {
    float getBrace();
    void setBrace(float stuck);
    float getDirt();
    void setDirt(float stuck);
    float getVisualDirt();
    int getStuckTags();
    int getTimeToDeath();
    void setStuckTags(int stuck);
    int getRecoilTime();
    int getEvilLower();
    void lowerEvilLower();

    void setRecoilTime(int recoilTime);
    int getBashedTime();
    int getDragAway();
    void setDragAway(int dragAway);
    void setBashedTime(int bashed);
    void setLivingFlung(LivingEntity living);
    LivingEntity getLivingFlung();
}
