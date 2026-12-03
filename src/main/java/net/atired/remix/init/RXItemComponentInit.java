package net.atired.remix.init;

import net.atired.remix.REMIX;
import net.atired.remix.items.components.SlateComponent;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

public class RXItemComponentInit {
    public static final DataComponentType<SlateComponent> IMBUEMENT_TYPE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            REMIX.id("imbuement"),
            DataComponentType.<SlateComponent>builder().persistent(SlateComponent.CODEC).networkSynchronized(SlateComponent.STREAM_CODEC).build()
    );
    public static void initialize() {
    }
}
