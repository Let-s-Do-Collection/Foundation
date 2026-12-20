package net.satisfy.foundation.neoforge.core.mixin.create;

import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DeployerFakePlayer.class)
public interface DeployerFakePlayerAccessor {
    @Accessor("owner")
    UUID foundation$owner();
}
