package net.atired.remix.init;

import net.atired.remix.REMIX;
import net.atired.remix.mobeffects.BraceEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public class RXMobEffectInit {
    public static final Holder<MobEffect> BRACE =
            Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, REMIX.id("brace"), new BraceEffect());
    public static void initialize() {
    }
}
