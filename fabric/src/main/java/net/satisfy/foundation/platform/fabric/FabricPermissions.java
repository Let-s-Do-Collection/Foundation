package net.satisfy.foundation.platform.fabric;

import me.lucko.fabric.api.permissions.v0.Options;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.minecraft.server.level.ServerPlayer;

final class FabricPermissions {
    private FabricPermissions() {
    }

    static boolean check(ServerPlayer player, String node, boolean fallback) {
        return Permissions.check(player, node, fallback);
    }

    static int limit(ServerPlayer player, String node) {
        return Options.get(player, node, -1, FabricPermissions::parse);
    }

    private static Integer parse(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            return -1;
        }
    }
}
