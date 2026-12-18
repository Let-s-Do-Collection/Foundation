package net.satisfy.foundation.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.satisfy.foundation.Foundation;
import net.satisfy.foundation.gift.CreeperPlushieBlock;
import net.satisfy.foundation.gift.GiftDecorationBlock;
import net.satisfy.foundation.gift.HotChocolateBlock;
import net.satisfy.foundation.gift.ToyBrickBlock;
import net.satisfy.foundation.gift.ToyBrickBoxBlock;
import net.satisfy.foundation.gift.WineCoolerBlock;

public final class FoundationBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Foundation.MOD_ID, Registries.BLOCK);

    public static final RegistrySupplier<Block> HOT_CHOCOLATE = BLOCKS.register("hot_chocolate", () -> new HotChocolateBlock(properties().sound(SoundType.DECORATED_POT)));
    public static final RegistrySupplier<Block> TOY_BRICK = BLOCKS.register("toy_brick", () -> new ToyBrickBlock(properties().sound(FoundationSounds.TOY_BRICK_SOUND_TYPE).dynamicShape()));
    public static final RegistrySupplier<Block> TOY_BRICK_BOX = BLOCKS.register("toy_brick_box", () -> new ToyBrickBoxBlock(properties().sound(SoundType.WOOD)));

    public static final RegistrySupplier<Block> MULLED_WINE = BLOCKS.register("mulled_wine", () -> new GiftDecorationBlock(properties().sound(SoundType.GLASS), Shapes.or(Block.box(6, 0, 6, 10, 10, 10), Block.box(7, 10, 7, 9, 14, 9))));
    public static final RegistrySupplier<Block> WINE_COOLER = BLOCKS.register("wine_cooler", () -> new WineCoolerBlock(properties().sound(SoundType.METAL)));

    public static final RegistrySupplier<Block> CREEPER_PLUSHIE = BLOCKS.register("creeper_plushie", () -> new CreeperPlushieBlock(properties().sound(SoundType.WOOL)));

    private FoundationBlocks() {
    }

    private static BlockBehaviour.Properties properties() {
        return BlockBehaviour.Properties.of().strength(0.2F).noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY);
    }

    public static void init() {
        BLOCKS.register();
    }
}
