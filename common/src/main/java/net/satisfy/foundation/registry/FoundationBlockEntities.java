package net.satisfy.foundation.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.Foundation;
import net.satisfy.foundation.block.SinkBlock;
import net.satisfy.foundation.block.SinkBlockEntity;
import net.satisfy.foundation.block.StackBlockEntity;
import net.satisfy.foundation.block.StackableBlock;
import net.satisfy.foundation.block.StackableEatableBlock;
import net.satisfy.foundation.food.FoodBlock;
import net.satisfy.foundation.gift.CreeperPlushieBlock;
import net.satisfy.foundation.gift.CreeperPlushieBlockEntity;
import net.satisfy.foundation.gift.GiftBlock;
import net.satisfy.foundation.gift.GiftBlockEntity;
import net.satisfy.foundation.gift.ToyBrickBlock;
import net.satisfy.foundation.gift.ToyBrickBlockEntity;
import net.satisfy.foundation.gift.ToyBrickBoxBlock;
import net.satisfy.foundation.gift.ToyBrickBoxBlockEntity;
import net.satisfy.foundation.gift.WineCoolerBlock;
import net.satisfy.foundation.gift.WineCoolerBlockEntity;

import java.util.Set;

public final class FoundationBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Foundation.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<SinkBlockEntity>> SINK = BLOCK_ENTITY_TYPES.register("sink", () -> new BlockEntityType<>(SinkBlockEntity::new, Set.of(), null) {
        @Override
        public boolean isValid(BlockState state) {
            return state.getBlock() instanceof SinkBlock;
        }
    });

    public static final RegistrySupplier<BlockEntityType<StackBlockEntity>> STACK = BLOCK_ENTITY_TYPES.register("stack", () -> new BlockEntityType<>(StackBlockEntity::new, Set.of(), null) {
        @Override
        public boolean isValid(BlockState state) {
            return state.getBlock() instanceof StackableBlock || state.getBlock() instanceof StackableEatableBlock || state.getBlock() instanceof FoodBlock;
        }
    });

    public static final RegistrySupplier<BlockEntityType<GiftBlockEntity>> GIFT = BLOCK_ENTITY_TYPES.register("gift", () -> new BlockEntityType<>(GiftBlockEntity::new, Set.of(), null) {
        @Override
        public boolean isValid(BlockState state) {
            return state.getBlock() instanceof GiftBlock;
        }
    });

    public static final RegistrySupplier<BlockEntityType<ToyBrickBlockEntity>> TOY_BRICK = BLOCK_ENTITY_TYPES.register("toy_brick", () -> new BlockEntityType<>(ToyBrickBlockEntity::new, Set.of(), null) {
        @Override
        public boolean isValid(BlockState state) {
            return state.getBlock() instanceof ToyBrickBlock;
        }
    });

    public static final RegistrySupplier<BlockEntityType<ToyBrickBoxBlockEntity>> TOY_BRICK_BOX = BLOCK_ENTITY_TYPES.register("toy_brick_box", () -> new BlockEntityType<>(ToyBrickBoxBlockEntity::new, Set.of(), null) {
        @Override
        public boolean isValid(BlockState state) {
            return state.getBlock() instanceof ToyBrickBoxBlock;
        }
    });

    public static final RegistrySupplier<BlockEntityType<WineCoolerBlockEntity>> WINE_COOLER = BLOCK_ENTITY_TYPES.register("wine_cooler", () -> new BlockEntityType<>(WineCoolerBlockEntity::new, Set.of(), null) {
        @Override
        public boolean isValid(BlockState state) {
            return state.getBlock() instanceof WineCoolerBlock;
        }
    });

    public static final RegistrySupplier<BlockEntityType<CreeperPlushieBlockEntity>> CREEPER_PLUSHIE = BLOCK_ENTITY_TYPES.register("creeper_plushie", () -> new BlockEntityType<>(CreeperPlushieBlockEntity::new, Set.of(), null) {
        @Override
        public boolean isValid(BlockState state) {
            return state.getBlock() instanceof CreeperPlushieBlock;
        }
    });

    private FoundationBlockEntities() {
    }

    public static void init() {
        BLOCK_ENTITY_TYPES.register();
    }
}
