package net.satisfy.foundation.gift;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class RedeemedGifts extends SavedData {
    private static final String DATA_NAME = "foundation_redeemed_gifts";

    private final Map<UUID, Set<String>> events = new HashMap<>();

    public static RedeemedGifts get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new Factory<>(RedeemedGifts::new, RedeemedGifts::load, DataFixTypes.SAVED_DATA_MAP_DATA), DATA_NAME);
    }

    private static RedeemedGifts load(CompoundTag tag, HolderLookup.Provider provider) {
        RedeemedGifts data = new RedeemedGifts();
        CompoundTag players = tag.getCompound("players");
        for (String player : players.getAllKeys()) {
            Set<String> redeemed = new HashSet<>();
            for (Tag event : players.getList(player, Tag.TAG_STRING)) {
                redeemed.add(event.getAsString());
            }
            data.events.put(UUID.fromString(player), redeemed);
        }
        return data;
    }

    public boolean redeem(UUID player, String event) {
        boolean added = this.events.computeIfAbsent(player, id -> new HashSet<>()).add(event);
        if (added) {
            this.setDirty();
        }
        return added;
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        CompoundTag players = new CompoundTag();
        this.events.forEach((player, redeemed) -> {
            ListTag list = new ListTag();
            redeemed.forEach(event -> list.add(StringTag.valueOf(event)));
            players.put(player.toString(), list);
        });
        tag.put("players", players);
        return tag;
    }
}
