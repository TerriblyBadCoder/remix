package net.atired.remix.items.components;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Bees;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;

import java.util.List;
import java.util.function.Consumer;

public record SlateComponent(Identifier identifier) implements TooltipProvider {
    public static final Codec<SlateComponent> CODEC = Identifier.CODEC.xmap(SlateComponent::new, SlateComponent::identifier);
    public static final StreamCodec<RegistryFriendlyByteBuf, SlateComponent> STREAM_CODEC =
            StreamCodec.composite(Identifier.STREAM_CODEC, SlateComponent::identifier,SlateComponent::new);

    public SlateComponent(Identifier identifier) {
        this.identifier = identifier;
    }
    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        consumer.accept(Component.literal("Imbued with: ").withColor(0x607885).append(Component.translatable("slate."+this.identifier.getNamespace()+"."+this.identifier.getPath()).withColor(TextColor.GRAY)));
    }
}
