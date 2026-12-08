package net.atired.remix.init;

import net.atired.remix.REMIX;
import net.atired.remix.items.ImbuementSlateItem;
import net.atired.remix.items.MudBallItem;
import net.atired.remix.items.TagOfSacrificeItem;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import java.util.List;
import java.util.function.Function;

public class RXItemInit {
    public static ResourceKey<Item> create(String name) {
        return ResourceKey.create(Registries.ITEM, REMIX.id(name));
    }
    public static final Item TAG_OF_SACRIFICE = register(
            create("tag_of_sacrifice"),
            TagOfSacrificeItem::new,
            new Item.Properties()
    );
    public static final FoodProperties APPLE_BREAD_FOOD = (new FoodProperties.Builder()).nutrition(4).saturationModifier(0.7F).build();
    public static final Item APPLE_BREAD = register(
            create("apple_bread"),
            Item::new,
            new Item.Properties().food(APPLE_BREAD_FOOD)
    );
    public static final FoodProperties GOLD_CHIP_FOOD = (new FoodProperties.Builder()).nutrition(1).saturationModifier(0.1F)
            //.effect(new MobEffectInstance(MobEffects.REGENERATION, 50, 1), 1.0F)
            //.effect(()->{return new MobEffectInstance(RXMobEffectInit.BRACE, 15, 0);}, 1.0F)
            .alwaysEdible()
            .build();
    public static final Consumable GOLD_CHIP_CONSUME = Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
            new MobEffectInstance(RXMobEffectInit.BRACE, 35, 0),
            new MobEffectInstance(MobEffects.REGENERATION, 50, 1)
            ))).build();

    public static final Item GOLD_CHIP_COOKIE = register(
            create("gold_chip_cookie"),
            Item::new,
            new Item.Properties().food(GOLD_CHIP_FOOD,GOLD_CHIP_CONSUME)
    );
    public static final Item MUD_BALL = register(
            create("mud_ball"),
            MudBallItem::new,
            new Item.Properties().stacksTo(16)
    );
    public static Identifier FLING = REMIX.id("fling");
    public static final Item SLATE_FLING = register(
            create("slate_fling"),
            (a)->{return new ImbuementSlateItem(a,FLING, DataComponents.KINETIC_WEAPON);},
            new Item.Properties()
    );
    public static Identifier BASH = REMIX.id("bash");

    public static final Item SLATE_BASH = register(
            create("slate_bash"),
            (a)->{return new ImbuementSlateItem(a,BASH,DataComponents.BLOCKS_ATTACKS);},
            new Item.Properties()
    );
    public static Identifier BEAM = REMIX.id("beam");
    public static final Item SLATE_BEAM = register(
            create("slate_beam"),
            (a)->{return new ImbuementSlateItem(a,BEAM, ItemTags.SWORDS);},
            new Item.Properties()
    );
    public static Identifier RECOIL = REMIX.id("recoil");

    public static final Item SLATE_RECOIL = register(
            create("slate_recoil"),
            (a)->{return new ImbuementSlateItem(a,RECOIL, DataComponents.CHARGED_PROJECTILES);},
            new Item.Properties()
    );

    public static Item register(ResourceKey<Item> itemKey, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
        Item item = itemFactory.apply(settings.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }
    public static void initialize() {
    }
}
