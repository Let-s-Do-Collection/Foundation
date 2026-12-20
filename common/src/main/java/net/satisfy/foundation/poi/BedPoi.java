package net.satisfy.foundation.poi;

import com.google.common.collect.ImmutableSet;
import dev.architectury.event.events.common.LifecycleEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.satisfy.foundation.mixin.PoiTypeAccessor;
import net.satisfy.foundation.mixin.PoiTypesAccessor;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class BedPoi {
    private BedPoi() {
    }

    public static void init() {
        LifecycleEvent.SERVER_BEFORE_START.register(server -> registerAllBeds());
    }

    public static synchronized void registerAllBeds() {
        Holder<PoiType> home = BuiltInRegistries.POINT_OF_INTEREST_TYPE.getHolderOrThrow(PoiTypes.HOME);
        Map<BlockState, Holder<PoiType>> byState = PoiTypesAccessor.foundation$getTypeByState();
        Set<BlockState> added = new HashSet<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof BedBlock)) {
                continue;
            }
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                if (state.getValue(BedBlock.PART) == BedPart.HEAD && !byState.containsKey(state)) {
                    byState.put(state, home);
                    added.add(state);
                }
            }
        }
        if (added.isEmpty()) {
            return;
        }
        PoiType type = home.value();
        ((PoiTypeAccessor) (Object) type).foundation$setMatchingStates(ImmutableSet.<BlockState>builder().addAll(type.matchingStates()).addAll(added).build());
    }
}
