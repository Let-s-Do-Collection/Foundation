package net.satisfy.foundation.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.satisfy.foundation.Foundation;
import org.jetbrains.annotations.NotNull;

public final class FoundationSounds {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Foundation.MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> TOY_BRICK_ATTACH = register("block.toy_brick.attach");
    public static final RegistrySupplier<SoundEvent> TOY_BRICK_DETACH = register("block.toy_brick.detach");
    public static final RegistrySupplier<SoundEvent> TOY_BRICK_BOX_RATTLE = register("block.toy_brick_box.rattle");
    public static final RegistrySupplier<SoundEvent> TOY_BRICK_BOX_INSERT = register("block.toy_brick_box.insert");
    public static final RegistrySupplier<SoundEvent> TOY_BRICK_BOX_OPEN = register("block.toy_brick_box.open");

    public static final SoundType TOY_BRICK_SOUND_TYPE = new SoundType(1.0F, 1.0F, SoundEvents.BAMBOO_WOOD_BREAK, SoundEvents.BAMBOO_WOOD_STEP, SoundEvents.BAMBOO_WOOD_PLACE, SoundEvents.BAMBOO_WOOD_HIT, SoundEvents.BAMBOO_WOOD_FALL) {
        @Override
        public @NotNull SoundEvent getBreakSound() {
            return TOY_BRICK_DETACH.get();
        }

        @Override
        public @NotNull SoundEvent getPlaceSound() {
            return TOY_BRICK_ATTACH.get();
        }
    };

    private FoundationSounds() {
    }

    private static RegistrySupplier<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Foundation.identifier(name)));
    }

    public static void init() {
        SOUNDS.register();
    }
}
