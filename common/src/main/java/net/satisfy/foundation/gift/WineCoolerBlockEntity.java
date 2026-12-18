package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.registry.FoundationBlockEntities;

import java.util.ArrayList;
import java.util.List;

public class WineCoolerBlockEntity extends GiftBlockEntity {
    private ItemStack bottle = ItemStack.EMPTY;
    private ItemStack ice = ItemStack.EMPTY;

    public WineCoolerBlockEntity(BlockPos pos, BlockState state) {
        super(FoundationBlockEntities.WINE_COOLER.get(), pos, state);
    }

    public ItemStack getBottle() {
        return this.bottle;
    }

    public ItemStack getIce() {
        return this.ice;
    }

    public boolean hasBottle() {
        return !this.bottle.isEmpty();
    }

    public boolean hasIce() {
        return !this.ice.isEmpty();
    }

    public boolean isEmpty() {
        return !this.hasBottle() && !this.hasIce();
    }

    public void setBottle(ItemStack bottle) {
        this.bottle = bottle;
        this.sync();
    }

    public void setIce(ItemStack ice) {
        this.ice = ice;
        this.sync();
    }

    public ItemStack takeBottle() {
        ItemStack taken = this.bottle;
        this.setBottle(ItemStack.EMPTY);
        return taken;
    }

    public ItemStack takeIce() {
        ItemStack taken = this.ice;
        this.setIce(ItemStack.EMPTY);
        return taken;
    }

    @Override
    public List<ItemStack> copyStacks() {
        List<ItemStack> stacks = new ArrayList<>(super.copyStacks());
        if (this.hasBottle()) {
            stacks.add(this.bottle.copy());
        }
        if (this.hasIce()) {
            stacks.add(this.ice.copy());
        }
        return stacks;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        if (this.hasBottle()) {
            tag.put("bottle", this.bottle.save(provider));
        }
        if (this.hasIce()) {
            tag.put("ice", this.ice.save(provider));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        this.bottle = ItemStack.parseOptional(provider, tag.getCompound("bottle"));
        this.ice = ItemStack.parseOptional(provider, tag.getCompound("ice"));
        super.loadAdditional(tag, provider);
    }
}
