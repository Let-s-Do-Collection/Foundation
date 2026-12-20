package net.satisfy.foundation.claim;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import net.satisfy.foundation.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

public final class ClaimAccess {
    private ClaimAccess() {
    }

    static boolean allowed(Player player, Claim claim, Claim.Rule rule) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return true;
        }
        ClaimData data = ClaimData.get(server);
        UUID machineOwner = PlatformHelper.fakePlayerOwner(player);
        if (machineOwner != null) {
            return claim.has(Claim.MACHINES) || trusted(player) || ClaimOwners.isMember(server, claim.owner(), machineOwner) || permits(data, claim, rule, machineOwner, null);
        }
        if (PlatformHelper.isFakePlayer(player)) {
            if (claim.has(Claim.MACHINES) || trusted(player)) {
                return true;
            }
            Claim home = data.at(player.level().dimension().location().toString(), player.getBlockX(), player.getBlockZ());
            return home != null && home.owner().equals(claim.owner());
        }
        if (player.hasPermissions(2) && data.bypassing(player.getUUID())) {
            return true;
        }
        return permits(data, claim, rule, player.getUUID(), player);
    }

    private static boolean trusted(Player machine) {
        String name = machine.getGameProfile().getName();
        for (String entry : PlatformHelper.claimTrustedMachines()) {
            if (entry.strip().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    static boolean permits(ClaimData data, Claim claim, Claim.Rule rule, UUID id, @Nullable Player player) {
        if (id.equals(claim.owner())) {
            return true;
        }
        if (player != null && ClaimOwners.isMember(player.getServer(), claim.owner(), id)) {
            return true;
        }
        Claim.Access access = claim.access(rule);
        if (access == Claim.Access.EVERYONE) {
            return true;
        }
        if (player != null && sameTeam(player, claim)) {
            return true;
        }
        return access == Claim.Access.FRIENDS && data.isFriend(claim.owner(), id);
    }

    private static boolean sameTeam(Player player, Claim claim) {
        MinecraftServer server = player.getServer();
        if (!PlatformHelper.claimAllowTeam() || player.getTeam() == null || server == null || claim.server()) {
            return false;
        }
        ServerPlayer online = server.getPlayerList().getPlayer(claim.owner());
        String ownerName = online != null ? online.getGameProfile().getName() : claim.ownerName();
        PlayerTeam ownerTeam = player.level().getScoreboard().getPlayersTeam(ownerName);
        return ownerTeam != null && ownerTeam == player.getTeam();
    }

    static List<Claim> visible(ClaimData data, ServerPlayer viewer) {
        List<Claim> out = new ArrayList<>();
        boolean admin = viewer.hasPermissions(2);
        for (Claim claim : data.all()) {
            if (admin || claim.shared() || permits(data, claim, Claim.Rule.VISIBILITY, viewer.getUUID(), viewer)) {
                out.add(claim);
            }
        }
        return out;
    }

    public static boolean showsLocation(ClaimData data, ServerPlayer subject, ServerPlayer viewer) {
        Claim.Access mode = data.location(subject.getUUID());
        if (mode == null || mode == Claim.Access.EVERYONE) {
            return true;
        }
        boolean team = subject.getTeam() != null && subject.getTeam() == viewer.getTeam();
        return team || mode == Claim.Access.FRIENDS && data.isFriend(subject.getUUID(), viewer.getUUID());
    }

    public static boolean claimable(String dimension) {
        List<String> allowed = PlatformHelper.claimDimensionWhitelist();
        if (!allowed.isEmpty() && !matches(allowed, dimension)) {
            return false;
        }
        return !matches(PlatformHelper.claimDimensionBlacklist(), dimension);
    }

    static boolean matches(List<String> patterns, String dimension) {
        for (String raw : patterns) {
            String pattern = raw.strip();
            if (pattern.equals(dimension) || pattern.endsWith(":*") && dimension.startsWith(pattern.substring(0, pattern.length() - 1))) {
                return true;
            }
        }
        return false;
    }
}
