package net.satisfy.foundation.neoforge.compat.create;

import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import net.satisfy.foundation.neoforge.core.mixin.create.DeployerFakePlayerAccessor;
import org.jetbrains.annotations.Nullable;

public final class CreateCompat {
    private CreateCompat() {
    }

    @Nullable
    public static UUID owner(Player player) {
        if (player instanceof DeployerFakePlayer deployer) {
            UUID owner = ((DeployerFakePlayerAccessor) deployer).foundation$owner();
            return owner == null || owner.equals(DeployerFakePlayer.fallbackID) ? null : owner;
        }
        return null;
    }
}
