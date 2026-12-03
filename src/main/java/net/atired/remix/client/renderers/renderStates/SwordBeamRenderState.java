package net.atired.remix.client.renderers.renderStates;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.phys.Vec3;

public class SwordBeamRenderState extends EntityRenderState {
    public Vec3 dir = new Vec3(0,0,0);
    public float rot = 0;
}
