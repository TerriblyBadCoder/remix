package net.atired.remix.init;

import net.atired.remix.REMIX;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class RXCreativeMenu {
    public static final ResourceKey<CreativeModeTab> CUSTOM_CREATIVE_TAB_KEY = ResourceKey.create(
            BuiltInRegistries.CREATIVE_MODE_TAB.key(), REMIX.id("creative_tab")
    );
    public static final CreativeModeTab CUSTOM_CREATIVE_TAB = FabricCreativeModeTab.builder()
            .icon(() -> new ItemStack(RXItemInit.TAG_OF_SACRIFICE))
            .title(Component.translatable("main.remix"))
            .displayItems((params, output) -> {
                output.accept(RXItemInit.TAG_OF_SACRIFICE);
                output.accept(RXItemInit.MUD_BALL);
                output.accept(RXItemInit.GOLD_CHIP_COOKIE);
                output.accept(RXItemInit.APPLE_BREAD);
                output.accept(RXItemInit.SLATE_BASH);
                output.accept(RXItemInit.SLATE_BEAM);
                output.accept(RXItemInit.SLATE_FLING);
                output.accept(RXItemInit.SLATE_RECOIL);
            })
            .build();
}
