package net.satisfy.foundation.claim;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

public class ClaimData extends SavedData {
    private static final String NAME = "foundation_claims";
    private final Map<String, Claim> claims = new LinkedHashMap<>();
    private final Map<UUID, Map<UUID, String>> friends = new HashMap<>();
    private final Map<UUID, Long> lastSeen = new HashMap<>();
    private final Map<UUID, Bonus> bonus = new HashMap<>();
    private final Map<String, LongOpenHashSet> forced = new HashMap<>();
    private final Set<UUID> bypass = new HashSet<>();
    private final Map<UUID, Granted> granted = new HashMap<>();
    private final Map<UUID, Claim.Access> location = new HashMap<>();
    private final Map<UUID, List<Blocked>> blocked = new HashMap<>();

    public record Bonus(int claims, int chunks, int loaded) {
        public static final Bonus NONE = new Bonus(0, 0, 0);
    }

    public record Granted(int claims, int chunks, int loaded) {
        public static final Granted NONE = new Granted(-1, -1, -1);
    }

    public record Blocked(long time, String machine, String dimension, int x, int y, int z) {
    }

    public static ClaimData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(ClaimData::new, ClaimData::load, null), NAME);
    }

    static ClaimData load(CompoundTag tag, HolderLookup.Provider registries) {
        ClaimData data = new ClaimData();
        ListTag list = tag.getList("claims", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            Claim claim = Claim.load(list.getCompound(i));
            if (!claim.id().isEmpty() && claim.width() > 0 && claim.height() > 0) {
                data.claims.put(claim.id(), claim);
            }
        }
        ListTag owners = tag.getList("friends", Tag.TAG_COMPOUND);
        for (int i = 0; i < owners.size(); i++) {
            CompoundTag entry = owners.getCompound(i);
            if (!entry.hasUUID("owner")) {
                continue;
            }
            Map<UUID, String> friendList = new LinkedHashMap<>();
            ListTag members = entry.getList("members", Tag.TAG_COMPOUND);
            for (int j = 0; j < members.size(); j++) {
                CompoundTag member = members.getCompound(j);
                if (member.hasUUID("id")) {
                    friendList.put(member.getUUID("id"), member.getString("name"));
                }
            }
            if (!friendList.isEmpty()) {
                data.friends.put(entry.getUUID("owner"), friendList);
            }
        }
        ListTag seen = tag.getList("lastSeen", Tag.TAG_COMPOUND);
        for (int i = 0; i < seen.size(); i++) {
            CompoundTag entry = seen.getCompound(i);
            if (entry.hasUUID("id")) {
                data.lastSeen.put(entry.getUUID("id"), entry.getLong("time"));
            }
        }
        ListTag bonuses = tag.getList("bonus", Tag.TAG_COMPOUND);
        for (int i = 0; i < bonuses.size(); i++) {
            CompoundTag entry = bonuses.getCompound(i);
            if (entry.hasUUID("id")) {
                data.bonus.put(entry.getUUID("id"), new Bonus(entry.getInt("claims"), entry.getInt("chunks"), entry.getInt("loaded")));
            }
        }
        ListTag forcedList = tag.getList("forced", Tag.TAG_COMPOUND);
        for (int i = 0; i < forcedList.size(); i++) {
            CompoundTag entry = forcedList.getCompound(i);
            data.forced.put(entry.getString("dimension"), new LongOpenHashSet(entry.getLongArray("chunks")));
        }
        for (UUID id : uuids(tag.getList("bypass", Tag.TAG_COMPOUND))) {
            data.bypass.add(id);
        }
        ListTag grantedList = tag.getList("granted", Tag.TAG_COMPOUND);
        for (int i = 0; i < grantedList.size(); i++) {
            CompoundTag entry = grantedList.getCompound(i);
            if (entry.hasUUID("id")) {
                data.granted.put(entry.getUUID("id"), new Granted(entry.getInt("claims"), entry.getInt("chunks"), entry.getInt("loaded")));
            }
        }
        ListTag locationList = tag.getList("location", Tag.TAG_COMPOUND);
        for (int i = 0; i < locationList.size(); i++) {
            CompoundTag entry = locationList.getCompound(i);
            int mode = entry.getInt("mode");
            if (entry.hasUUID("id") && mode >= 0 && mode < Claim.Access.values().length) {
                data.location.put(entry.getUUID("id"), Claim.Access.values()[mode]);
            }
        }
        ListTag blockedList = tag.getList("blocked", Tag.TAG_COMPOUND);
        for (int i = 0; i < blockedList.size(); i++) {
            CompoundTag entry = blockedList.getCompound(i);
            if (!entry.hasUUID("owner")) {
                continue;
            }
            List<Blocked> entries = new ArrayList<>();
            ListTag events = entry.getList("events", Tag.TAG_COMPOUND);
            for (int j = 0; j < events.size(); j++) {
                CompoundTag event = events.getCompound(j);
                entries.add(new Blocked(event.getLong("time"), event.getString("machine"), event.getString("dimension"), event.getInt("x"), event.getInt("y"), event.getInt("z")));
            }
            data.blocked.put(entry.getUUID("owner"), entries);
        }
        return data;
    }

    private static List<UUID> uuids(ListTag list) {
        List<UUID> out = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            if (entry.hasUUID("id")) {
                out.add(entry.getUUID("id"));
            }
        }
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        claims.values().forEach(claim -> list.add(claim.save()));
        tag.put("claims", list);
        ListTag owners = new ListTag();
        friends.forEach((owner, members) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("owner", owner);
            ListTag memberList = new ListTag();
            members.forEach((id, name) -> {
                CompoundTag member = new CompoundTag();
                member.putUUID("id", id);
                member.putString("name", name);
                memberList.add(member);
            });
            entry.put("members", memberList);
            owners.add(entry);
        });
        tag.put("friends", owners);
        ListTag seen = new ListTag();
        lastSeen.forEach((id, time) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("id", id);
            entry.putLong("time", time);
            seen.add(entry);
        });
        tag.put("lastSeen", seen);
        ListTag bonuses = new ListTag();
        bonus.forEach((id, value) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("id", id);
            entry.putInt("claims", value.claims());
            entry.putInt("chunks", value.chunks());
            entry.putInt("loaded", value.loaded());
            bonuses.add(entry);
        });
        tag.put("bonus", bonuses);
        ListTag forcedList = new ListTag();
        forced.forEach((dimension, chunks) -> {
            if (!chunks.isEmpty()) {
                CompoundTag entry = new CompoundTag();
                entry.putString("dimension", dimension);
                entry.putLongArray("chunks", chunks.toLongArray());
                forcedList.add(entry);
            }
        });
        tag.put("forced", forcedList);
        ListTag bypassList = new ListTag();
        bypass.forEach(id -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("id", id);
            bypassList.add(entry);
        });
        tag.put("bypass", bypassList);
        ListTag grantedList = new ListTag();
        granted.forEach((id, value) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("id", id);
            entry.putInt("claims", value.claims());
            entry.putInt("chunks", value.chunks());
            entry.putInt("loaded", value.loaded());
            grantedList.add(entry);
        });
        tag.put("granted", grantedList);
        ListTag locationList = new ListTag();
        location.forEach((id, mode) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("id", id);
            entry.putInt("mode", mode.ordinal());
            locationList.add(entry);
        });
        tag.put("location", locationList);
        ListTag blockedList = new ListTag();
        blocked.forEach((owner, entries) -> {
            if (entries.isEmpty()) {
                return;
            }
            CompoundTag entry = new CompoundTag();
            entry.putUUID("owner", owner);
            ListTag events = new ListTag();
            for (Blocked value : entries) {
                CompoundTag event = new CompoundTag();
                event.putLong("time", value.time());
                event.putString("machine", value.machine());
                event.putString("dimension", value.dimension());
                event.putInt("x", value.x());
                event.putInt("y", value.y());
                event.putInt("z", value.z());
                events.add(event);
            }
            entry.put("events", events);
            blockedList.add(entry);
        });
        tag.put("blocked", blockedList);
        return tag;
    }

    public List<Claim> all() {
        return new ArrayList<>(claims.values());
    }

    @Nullable
    public Claim get(String id) {
        return claims.get(id);
    }

    public void put(Claim claim) {
        claims.put(claim.id(), claim);
        setDirty();
    }

    public void remove(String id) {
        if (claims.remove(id) != null) {
            setDirty();
        }
    }

    public Map<UUID, String> friends(UUID owner) {
        return friends.getOrDefault(owner, Map.of());
    }

    public boolean isFriend(UUID owner, UUID player) {
        Map<UUID, String> list = friends.get(owner);
        return list != null && list.containsKey(player);
    }

    public void addFriend(UUID owner, UUID player, String name) {
        friends.computeIfAbsent(owner, key -> new LinkedHashMap<>()).put(player, name);
        setDirty();
    }

    public void removeFriend(UUID owner, UUID player) {
        Map<UUID, String> list = friends.get(owner);
        if (list != null && list.remove(player) != null) {
            if (list.isEmpty()) {
                friends.remove(owner);
            }
            setDirty();
        }
    }

    @Nullable
    public Claim at(String dimension, int x, int z) {
        for (Claim claim : claims.values()) {
            if (!claim.shared() && claim.dimension().equals(dimension) && claim.contains(x, z)) {
                return claim;
            }
        }
        return null;
    }

    public boolean any(String dimension) {
        for (Claim claim : claims.values()) {
            if (!claim.shared() && claim.dimension().equals(dimension)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public Long lastSeen(UUID player) {
        return lastSeen.get(player);
    }

    public void seen(UUID player, long time) {
        lastSeen.put(player, time);
        setDirty();
    }

    public Bonus bonus(UUID player) {
        return bonus.getOrDefault(player, Bonus.NONE);
    }

    public void setBonus(UUID player, Bonus value) {
        if (value.equals(Bonus.NONE)) {
            bonus.remove(player);
        } else {
            bonus.put(player, value);
        }
        setDirty();
    }

    public LongOpenHashSet forced(String dimension) {
        return forced.computeIfAbsent(dimension, key -> new LongOpenHashSet());
    }

    public boolean bypassing(UUID player) {
        return bypass.contains(player);
    }

    public boolean toggleBypass(UUID player) {
        boolean now = bypass.add(player) || !bypass.remove(player);
        setDirty();
        return now;
    }

    public Granted granted(UUID player) {
        return granted.getOrDefault(player, Granted.NONE);
    }

    public void setGranted(UUID player, Granted value) {
        if (granted(player).equals(value)) {
            return;
        }
        if (value.equals(Granted.NONE)) {
            granted.remove(player);
        } else {
            granted.put(player, value);
        }
        setDirty();
    }

    @Nullable
    public Claim.Access location(UUID player) {
        return location.get(player);
    }

    public void setLocation(UUID player, @Nullable Claim.Access mode) {
        if (mode == null) {
            location.remove(player);
        } else {
            location.put(player, mode);
        }
        setDirty();
    }

    public List<Blocked> blocked(UUID owner) {
        return blocked.getOrDefault(owner, List.of());
    }

    public void block(UUID owner, Blocked event, long maxAge, int maxEntries) {
        List<Blocked> entries = blocked.computeIfAbsent(owner, key -> new ArrayList<>());
        entries.removeIf(old -> old.time() < event.time() - maxAge);
        for (Blocked old : entries) {
            if (old.machine().equals(event.machine()) && old.dimension().equals(event.dimension()) && old.x() == event.x() && old.y() == event.y() && old.z() == event.z() && event.time() - old.time() < 60_000L) {
                return;
            }
        }
        entries.add(event);
        while (entries.size() > maxEntries) {
            entries.remove(0);
        }
        setDirty();
    }

    public void pruneBlocked(long cutoff) {
        boolean changed = false;
        for (List<Blocked> entries : blocked.values()) {
            changed |= entries.removeIf(old -> old.time() < cutoff);
        }
        if (blocked.values().removeIf(List::isEmpty) || changed) {
            setDirty();
        }
    }
}
