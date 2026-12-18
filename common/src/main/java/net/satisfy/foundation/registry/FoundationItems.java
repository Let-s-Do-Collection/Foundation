package net.satisfy.foundation.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.satisfy.foundation.Foundation;
import net.satisfy.foundation.gift.GiftBlockItem;
import net.satisfy.foundation.gift.GiftSeal;
import net.satisfy.foundation.gift.PlushieItem;
import net.satisfy.foundation.gift.PresentItem;
import net.satisfy.foundation.gift.ToyBrickItem;

public final class FoundationItems {
    private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Foundation.MOD_ID, Registries.DATA_COMPONENT_TYPE);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Foundation.MOD_ID, Registries.ITEM);

    public static final RegistrySupplier<DataComponentType<GiftSeal>> GIFT_SEAL = DATA_COMPONENTS.register("gift_seal", () -> DataComponentType.<GiftSeal>builder().persistent(GiftSeal.CODEC).networkSynchronized(GiftSeal.STREAM_CODEC).build());

    public static final RegistrySupplier<Item> WINTER_PRESENT = ITEMS.register("winter_present", () -> new PresentItem(new Item.Properties().stacksTo(1)));
    public static final RegistrySupplier<Item> NEW_YEAR_PRESENT = ITEMS.register("new_year_present", () -> new PresentItem(new Item.Properties().stacksTo(1)));
    public static final RegistrySupplier<Item> CREEPER_PLUSHIE = ITEMS.register("creeper_plushie", () -> new PlushieItem(FoundationBlocks.CREEPER_PLUSHIE.get(), new Item.Properties().stacksTo(1), SoundEvents.CREEPER_HURT));
    public static final RegistrySupplier<Item> HOT_CHOCOLATE = ITEMS.register("hot_chocolate", () -> new GiftBlockItem(FoundationBlocks.HOT_CHOCOLATE.get(), new Item.Properties().stacksTo(1)));
    public static final RegistrySupplier<Item> TOY_BRICK_BOX = ITEMS.register("toy_brick_box", () -> new GiftBlockItem(FoundationBlocks.TOY_BRICK_BOX.get(), new Item.Properties().stacksTo(1)));
    public static final RegistrySupplier<Item> TOY_BRICK = ITEMS.register("toy_brick", () -> new ToyBrickItem(new Item.Properties().stacksTo(16)));
    public static final RegistrySupplier<Item> MULLED_WINE = ITEMS.register("mulled_wine", () -> new GiftBlockItem(FoundationBlocks.MULLED_WINE.get(), new Item.Properties().stacksTo(1)));
    public static final RegistrySupplier<Item> WINE_COOLER = ITEMS.register("wine_cooler", () -> new GiftBlockItem(FoundationBlocks.WINE_COOLER.get(), new Item.Properties().stacksTo(1)));

    private FoundationItems() {
    }

    public static void init() {
        DATA_COMPONENTS.register();
        ITEMS.register();
    }
}
