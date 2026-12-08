package net.atired.remix.items;

import net.atired.remix.init.RXItemComponentInit;
import net.atired.remix.items.components.SlateComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

public class ImbuementSlateItem extends Item {
    public final Identifier identifier;
    public TagKey<Item> item= null;
    public DataComponentType typed=null;
    public ImbuementSlateItem(Properties properties,Identifier in,TagKey<Item> type) {
        super(properties);
        this.identifier=in;
        this.item=type;
    }
    public ImbuementSlateItem(Properties properties, Identifier in, DataComponentType type) {
        super(properties);
        this.identifier=in;
        this.typed=type;
    }

    public ImbuementSlateItem(Properties properties,Identifier in) {
        super(properties);
        this.identifier=in;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        builder.accept(Component.translatable("slate."+this.identifier.getNamespace()+"."+this.identifier.getPath()).withColor(TextColor.GRAY));
        builder.accept(Component.literal("    ").append(Component.literal("Applied on stack click").withColor(0x607885)));
        builder.accept(Component.literal("Applies to: ").withColor(TextColor.GRAY));
        builder.accept(Component.literal("    ").append(Component.translatable("slate."+this.identifier.getNamespace()+".i_"+this.identifier.getPath()).withColor(0x839caa)));
        super.appendHoverText(itemStack, context, display, builder, tooltipFlag);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack itemStack) {
        return super.getTooltipImage(itemStack);
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction clickAction, Player player, SlotAccess carriedItem) {
        return super.overrideOtherStackedOnMe(self, other, slot, clickAction, player, carriedItem);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction clickAction, Player player) {
        if(!slot.getItem().has(RXItemComponentInit.IMBUEMENT_TYPE)&&((item!=null&&slot.getItem().is(item))||(typed!=null&&slot.getItem().has(typed)))){
            slot.getItem().set(RXItemComponentInit.IMBUEMENT_TYPE,new SlateComponent(this.identifier));
            System.out.println("TRUUUU");
            self.setCount(self.getCount()-1);
            return true;
        }
        return super.overrideStackedOnOther(self, slot, clickAction, player);
    }

    @Override
    public void inventoryTick(ItemStack itemStack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        super.inventoryTick(itemStack, level, owner, slot);
    }

}
