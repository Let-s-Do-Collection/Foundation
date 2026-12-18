package net.satisfy.foundation.gift;

import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.satisfy.foundation.registry.FoundationItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public enum Season {
    WINTER("winter", FoundationItems.WINTER_PRESENT, List.of(FoundationItems.TOY_BRICK_BOX, FoundationItems.HOT_CHOCOLATE), List.of(FoundationItems.TOY_BRICK)),
    NEW_YEAR("new_year", FoundationItems.NEW_YEAR_PRESENT, List.of(FoundationItems.MULLED_WINE, FoundationItems.WINE_COOLER), List.of()),
    SNOW_DAY("snow_day", FoundationItems.WINTER_PRESENT, List.of(FoundationItems.HOT_CHOCOLATE, FoundationItems.CREEPER_PLUSHIE), List.of());

    private final String id;
    private final RegistrySupplier<Item> present;
    private final List<RegistrySupplier<Item>> contents;
    private final List<RegistrySupplier<Item>> extras;

    Season(String id, RegistrySupplier<Item> present, List<RegistrySupplier<Item>> contents, List<RegistrySupplier<Item>> extras) {
        this.id = id;
        this.present = present;
        this.contents = contents;
        this.extras = extras;
    }

    @Nullable
    public static Season byName(String name) {
        for (Season season : values()) {
            if (season.id.equals(name)) {
                return season;
            }
        }
        return null;
    }

    public boolean includes(Item item) {
        return this.present.get() == item || this.contents.stream().anyMatch(content -> content.get() == item) || this.extras.stream().anyMatch(extra -> extra.get() == item);
    }

    public ItemStack createPresent(GiftSeal seal) {
        return sealed(this.present.get(), seal);
    }

    public List<ItemStack> unpack(GiftSeal seal) {
        return this.contents.stream().map(content -> fullStack(sealed(content.get(), seal))).toList();
    }

    private static ItemStack fullStack(ItemStack stack) {
        stack.setCount(stack.getMaxStackSize());
        return stack;
    }

    private static ItemStack sealed(Item item, GiftSeal seal) {
        ItemStack stack = new ItemStack(item);
        stack.set(FoundationItems.GIFT_SEAL.get(), seal);
        return stack;
    }
}
