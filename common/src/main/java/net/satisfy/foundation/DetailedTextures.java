package net.satisfy.foundation;

import net.satisfy.foundation.platform.PlatformHelper;

public final class DetailedTextures {
    private DetailedTextures() {
    }

    public static boolean enabled() {
        return PlatformHelper.enableDetailedTextures();
    }
}
