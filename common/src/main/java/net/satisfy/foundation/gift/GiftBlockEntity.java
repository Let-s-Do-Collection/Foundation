package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.registry.FoundationBlockEntities;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class GiftBlockEntity extends BlockEntity {
    private final List<ItemStack> pieces = new ArrayList<>();

    public GiftBlockEntity(BlockPos pos, BlockState state) {
        super(FoundationBlockEntities.GIFT.get(), pos, state);
    }

    protected GiftBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void add(ItemStack stack) {
        this.pieces.add(stack);
        this.sync();
    }

    public List<ItemStack> copyStacks() {
        return this.pieces.stream().map(ItemStack::copy).toList();
    }

    protected void sync() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        ListTag list = new ListTag();
        for (ItemStack piece : this.pieces) {
            CompoundTag entry = new CompoundTag();
            entry.put("stack", piece.save(provider));
            list.add(entry);
        }
        tag.put("pieces", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.pieces.clear();
        for (Tag entry : tag.getList("pieces", Tag.TAG_COMPOUND)) {
            CompoundTag piece = (CompoundTag) entry;
            ItemStack stack = ItemStack.parseOptional(provider, piece.getCompound("stack"));
            if (!stack.isEmpty()) {
                this.pieces.add(stack);
            }
        }
        if (this.level != null && this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        return this.saveCustomOnly(provider);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
