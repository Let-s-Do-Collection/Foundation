package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public record PlacedBrick(int id, ItemStack stack, boolean alongX, int x, int y, int z) {
    public static final int CELLS = 4;
    public static final float CELL = 1.0F / CELLS;
    public static final int LENGTH = 2;

    public DyeColor color() {
        return this.stack.getOrDefault(DataComponents.BASE_COLOR, DyeColor.RED);
    }

    public int sizeX() {
        return LENGTH;
    }

    public int sizeZ() {
        return LENGTH;
    }

    public boolean contains(int cellX, int cellY, int cellZ) {
        return cellY == this.y && cellX >= this.x && cellX < this.x + this.sizeX() && cellZ >= this.z && cellZ < this.z + this.sizeZ();
    }

    public BlockPos owner() {
        return blockOf(this.x, this.y, this.z);
    }

    public List<BlockPos> blocks() {
        List<BlockPos> blocks = new ArrayList<>();
        for (int cellX = this.x; cellX < this.x + this.sizeX(); cellX++) {
            for (int cellZ = this.z; cellZ < this.z + this.sizeZ(); cellZ++) {
                BlockPos pos = blockOf(cellX, this.y, cellZ);
                if (!blocks.contains(pos)) {
                    blocks.add(pos);
                }
            }
        }
        return blocks;
    }

    public long mask(BlockPos pos) {
        long mask = 0L;
        for (int cellX = this.x; cellX < this.x + this.sizeX(); cellX++) {
            for (int cellZ = this.z; cellZ < this.z + this.sizeZ(); cellZ++) {
                if (blockOf(cellX, this.y, cellZ).equals(pos)) {
                    mask |= 1L << index(cellX - pos.getX() * CELLS, this.y - pos.getY() * CELLS, cellZ - pos.getZ() * CELLS);
                }
            }
        }
        return mask;
    }

    public AABB bounds() {
        return new AABB(this.x * CELL, this.y * CELL, this.z * CELL, (this.x + this.sizeX()) * CELL, (this.y + 1) * CELL, (this.z + this.sizeZ()) * CELL);
    }

    public CompoundTag save(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("id", this.id);
        tag.put("stack", this.stack.save(provider));
        tag.putBoolean("along_x", this.alongX);
        tag.putInt("x", this.x);
        tag.putInt("y", this.y);
        tag.putInt("z", this.z);
        return tag;
    }

    @Nullable
    public static PlacedBrick load(CompoundTag tag, HolderLookup.Provider provider) {
        ItemStack stack = ItemStack.parseOptional(provider, tag.getCompound("stack"));
        return stack.isEmpty() ? null : new PlacedBrick(tag.getInt("id"), stack, tag.getBoolean("along_x"), tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
    }

    public static BlockPos blockOf(int cellX, int cellY, int cellZ) {
        return new BlockPos(Math.floorDiv(cellX, CELLS), Math.floorDiv(cellY, CELLS), Math.floorDiv(cellZ, CELLS));
    }

    public static int index(int localX, int localY, int localZ) {
        return localX + localZ * CELLS + localY * CELLS * CELLS;
    }
}
