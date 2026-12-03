package net.atired.remix.init;

import net.atired.remix.REMIX;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class RXParticleInit {
    public static final SimpleParticleType TAG_PARTICLE = FabricParticleTypes.simple();
    public static final SimpleParticleType SPARK_PARTICLE = FabricParticleTypes.simple();
    public static final SimpleParticleType RECOIL_PARTICLE = FabricParticleTypes.simple();
    public static final SimpleParticleType BASH_PARTICLE = FabricParticleTypes.simple();
    public static final SimpleParticleType SLASH_PARTICLE = FabricParticleTypes.simple();
    public static void initialize() {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, REMIX.id("tag"), TAG_PARTICLE);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, REMIX.id("recoil"), RECOIL_PARTICLE);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, REMIX.id("bash"), BASH_PARTICLE);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, REMIX.id("spark"), SPARK_PARTICLE);
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, REMIX.id("slash"), SLASH_PARTICLE);
    }
}
