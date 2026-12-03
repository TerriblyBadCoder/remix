package net.atired.remix.init;

import net.atired.remix.REMIX;
import net.atired.remix.entities.MudBallEntity;
import net.atired.remix.entities.SwordBeamEntity;
import net.atired.remix.entities.TagOfSacrificeEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class RXEntityInit {
    public static final EntityType<TagOfSacrificeEntity> TAG_OF_SACRIFICE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            REMIX.id("tag_of_sacrifice"),
            EntityType.Builder.of(TagOfSacrificeEntity::new, MobCategory.CREATURE).sized(0.75f, 0.75f).build(create("tag_of_sacrifice"))
    );
    public static final EntityType<MudBallEntity> MUD_BALL = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            REMIX.id("mud_ball"),
            EntityType.Builder.<MudBallEntity>of(MudBallEntity::new, MobCategory.CREATURE).sized(0.75f, 0.75f).build(create("mud_ball"))
    );
    public static final EntityType<SwordBeamEntity> SWORD_BEAM = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            REMIX.id("sword_beam"),
            EntityType.Builder.of(SwordBeamEntity::new, MobCategory.CREATURE).sized(1.75f, 1.45f).build(create("sword_beam"))
    );
    private static ResourceKey<EntityType<?>> create(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, REMIX.id(name));
    }
    public static void initialize() {
    }
}
