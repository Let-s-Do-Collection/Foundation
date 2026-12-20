package net.satisfy.foundation.neoforge;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;
import net.satisfy.foundation.Foundation;

public final class NeoForgePermissions {
    private static final Map<String, PermissionNode<Integer>> VALUES = new HashMap<>();

    static {
        for (String name : List.of("claims.max_count", "claims.max_chunks", "claims.max_loaded")) {
            VALUES.put(name, new PermissionNode<>(Foundation.MOD_ID, name, PermissionTypes.INTEGER, (player, id, context) -> -1));
        }
    }

    private NeoForgePermissions() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener((PermissionGatherEvent.Nodes event) -> event.addNodes(VALUES.values().toArray(new PermissionNode<?>[0])));
    }

    public static int value(ServerPlayer player, String name) {
        PermissionNode<Integer> node = VALUES.get(name);
        if (node == null) {
            return -1;
        }
        Integer value = PermissionAPI.getPermission(player, node);
        return value == null ? -1 : value;
    }
}
