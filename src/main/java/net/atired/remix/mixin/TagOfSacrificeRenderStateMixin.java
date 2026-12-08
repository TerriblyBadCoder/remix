package net.atired.remix.mixin;

import net.atired.remix.accessors.TaggedRenderStateAccessor;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class TagOfSacrificeRenderStateMixin implements TaggedRenderStateAccessor {

    @Unique
    private int stuckTags=0;
    @Unique
    private float brace=0;
    @Unique
    private int stuckTagsTimeBeforeKill =-1;
    @Override
    public int getStuckTags() {
        return stuckTags;
    }

    @Override
    public float getBrace() {
        return brace;
    }

    @Override
    public void setBrace(float brace) {
        this.brace = brace;
    }

    @Override
    public int getTimeToDeath() {
        return stuckTagsTimeBeforeKill;
    }

    @Override
    public void setTimeToDeath(int ttd) {
        this.stuckTagsTimeBeforeKill=ttd;
    }
    @Unique
    private int id=0;
    @Override
    public int getId() {
        return this.id;
    }

    @Override
    public void setId(int id) {
        this.id=id;
    }

    @Unique
    private int rec=0;
    @Override
    public int getRecoilTime() {
        return rec;
    }

    @Override
    public void setRecoilTime(int recoilTime) {
        this.rec=recoilTime;
    }

    @Unique
    private float dirt=0;
    @Override
    public float getDirt() {
        return this.dirt;
    }

    @Override
    public void setDirt(float dirt) {
        this.dirt=dirt;
    }

    @Unique
    private int bashed=0;
    @Override
    public int getBashedTime() {
        return bashed;
    }

    @Override
    public void setBashedTime(int bashed) {
        this.bashed=bashed;
    }

    @Unique
    private Vec3 dir=new Vec3(0,0,0);
    @Override
    public Vec3 getDelta() {
        return dir;
    }

    @Override
    public void setDelta(Vec3 recoilTime) {
        this.dir=recoilTime;
    }

    public final ItemStackRenderState item = new ItemStackRenderState();
    @Override
    public ItemStackRenderState getItem(){
        return item;
    };
    @Override
    public int extractItemGroupRenderState(final Entity entity, final ItemStack stack, final ItemModelResolver itemModelResolver) {
        itemModelResolver.updateForNonLiving(this.item, stack, ItemDisplayContext.GROUND, entity);
        return ItemClusterRenderState.getSeedForItemStack(stack);
    }
    @Override
    public void setStuckTags(int stuck) {
        this.stuckTags=stuck;
    }
}
