package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.foundation.registry.FoundationBlockEntities;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ToyBrickBlockEntity extends BlockEntity {
    private static final int SHAPE_CACHE_LIMIT = 4096;
    private static final int STUD_INSET = 1;
    private static final int STUD_HEIGHT = 1;
    private static final Map<Long, VoxelShape> SHAPES = new ConcurrentHashMap<>();

    private final List<PlacedBrick> bricks = new ArrayList<>();
    private long occupied;

    public ToyBrickBlockEntity(BlockPos pos, BlockState state) {
        super(FoundationBlockEntities.TOY_BRICK.get(), pos, state);
    }

    public List<PlacedBrick> getBricks() {
        return this.bricks;
    }

    public boolean isEmpty() {
        return this.bricks.isEmpty();
    }

    public long occupiedMask() {
        return this.occupied;
    }

    @Nullable
    public PlacedBrick brickAt(int cellX, int cellY, int cellZ) {
        for (PlacedBrick brick : this.bricks) {
            if (brick.contains(cellX, cellY, cellZ)) {
                return brick;
            }
        }
        return null;
    }

    public void add(PlacedBrick brick) {
        this.bricks.add(brick);
        this.refresh();
        this.sync();
    }

    public boolean remove(int id) {
        if (!this.bricks.removeIf(brick -> brick.id() == id)) {
            return false;
        }
        this.refresh();
        this.sync();
        return true;
    }

    public List<ItemStack> copyStacks() {
        return this.bricks.stream().map(brick -> brick.stack().copy()).toList();
    }

    public VoxelShape getShape() {
        if (this.occupied == 0L) {
            return Shapes.empty();
        }
        if (SHAPES.size() >= SHAPE_CACHE_LIMIT) {
            SHAPES.clear();
        }
        return SHAPES.computeIfAbsent(this.occupied, ToyBrickBlockEntity::buildShape);
    }

    private static VoxelShape buildShape(long mask) {
        VoxelShape shape = Shapes.empty();
        int size = 16 / PlacedBrick.CELLS;
        for (int localY = 0; localY < PlacedBrick.CELLS; localY++) {
            for (int localZ = 0; localZ < PlacedBrick.CELLS; localZ++) {
                for (int localX = 0; localX < PlacedBrick.CELLS; localX++) {
                    if ((mask & 1L << PlacedBrick.index(localX, localY, localZ)) != 0L) {
                        shape = Shapes.joinUnoptimized(shape, Block.box(localX * size, localY * size, localZ * size, (localX + 1) * size, (localY + 1) * size, (localZ + 1) * size), BooleanOp.OR);
                        if (localY == PlacedBrick.CELLS - 1 || (mask & 1L << PlacedBrick.index(localX, localY + 1, localZ)) == 0L) {
                            shape = Shapes.joinUnoptimized(shape, Block.box(localX * size + STUD_INSET, (localY + 1) * size, localZ * size + STUD_INSET, (localX + 1) * size - STUD_INSET, (localY + 1) * size + STUD_HEIGHT, (localZ + 1) * size - STUD_INSET), BooleanOp.OR);
                        }
                    }
                }
            }
        }
        return shape.optimize();
    }

    private void refresh() {
        this.occupied = 0L;
        for (PlacedBrick brick : this.bricks) {
            this.occupied |= brick.mask(this.worldPosition);
        }
    }

    private void sync() {
        if (this.level != null && !this.level.isClientSide && !this.bricks.isEmpty()) {
            BlockState state = this.getBlockState();
            DyeColor color = this.bricks.get(this.bricks.size() - 1).color();
            if (state.hasProperty(ToyBrickBlock.COLOR) && state.getValue(ToyBrickBlock.COLOR) != color) {
                this.level.setBlock(this.worldPosition, state.setValue(ToyBrickBlock.COLOR, color), Block.UPDATE_CLIENTS);
            }
        }
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        ListTag list = new ListTag();
        for (PlacedBrick brick : this.bricks) {
            list.add(brick.save(provider));
        }
        tag.put("bricks", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.bricks.clear();
        for (Tag entry : tag.getList("bricks", Tag.TAG_COMPOUND)) {
            PlacedBrick brick = PlacedBrick.load((CompoundTag) entry, provider);
            if (brick != null) {
                this.bricks.add(brick);
            }
        }
        this.refresh();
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
