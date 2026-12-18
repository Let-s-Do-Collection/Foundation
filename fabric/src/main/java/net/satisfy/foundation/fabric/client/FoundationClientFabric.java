package net.satisfy.foundation.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.satisfy.foundation.client.FoundationClient;
import net.satisfy.foundation.client.render.ToyBrickPreview;
import net.satisfy.foundation.fabric.client.mimic.FabricMimicModel;
import net.satisfy.foundation.particle.DriftingParticle;
import net.satisfy.foundation.particle.ColoredDripParticle;
import net.satisfy.foundation.particle.DyeSplashParticle;
import net.satisfy.foundation.particle.FeatherParticle;
import net.satisfy.foundation.particle.FireflyParticle;
import net.satisfy.foundation.particle.FlyParticle;
import net.satisfy.foundation.particle.SoupBubbleParticle;
import net.satisfy.foundation.particle.SoupCookingBubbleParticle;
import net.satisfy.foundation.particle.SoupSteamParticle;
import net.satisfy.foundation.particle.WaterDripParticle;
import net.satisfy.foundation.particle.WaterSplashParticle;
import net.satisfy.foundation.particle.WispParticle;
import net.satisfy.foundation.registry.FoundationParticles;

public class FoundationClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FoundationClient.preInitClient();
        registerParticles();
        FabricMimicModel.register();
        FoundationClient.registerBlockEntityRenderers();
        FoundationClient.onInitializeClient();
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            if (context.matrixStack() != null) {
                ToyBrickPreview.render(context.matrixStack(), context.camera());
            }
        });
    }

    /** Goes straight through Fabric API, architectury's ParticleProviderRegistry is a no-op on fabric. */
    private static void registerParticles() {
        ParticleFactoryRegistry registry = ParticleFactoryRegistry.getInstance();
        registry.register(FoundationParticles.SOUP_BUBBLE.get(), SoupBubbleParticle.Provider::new);
        registry.register(FoundationParticles.MUG_STEAM.get(), sprites -> new WispParticle.Provider(sprites, WispParticle.Style.MUG_STEAM));
        registry.register(FoundationParticles.COLD_MIST.get(), sprites -> new WispParticle.Provider(sprites, WispParticle.Style.COLD_MIST));
        registry.register(FoundationParticles.FROST_SPARKLE.get(), sprites -> new WispParticle.Provider(sprites, WispParticle.Style.FROST_SPARKLE));
        registry.register(FoundationParticles.SOUP_STEAM.get(), SoupSteamParticle.Provider::new);
        registry.register(FoundationParticles.COLORED_STEAM.get(), SoupSteamParticle.ColoredProvider::new);
        registry.register(FoundationParticles.SOUP_COOKING_BUBBLE.get(), SoupCookingBubbleParticle.Provider::new);
        registry.register(FoundationParticles.COLORED_SOUP_BUBBLE.get(), SoupBubbleParticle.ColoredProvider::new);
        registry.register(FoundationParticles.COLORED_SOUP_COOKING_BUBBLE.get(), SoupCookingBubbleParticle.ColoredProvider::new);
        registry.register(FoundationParticles.DYE_SPLASH.get(), DyeSplashParticle.Provider::new);
        registry.register(FoundationParticles.FEATHER.get(), FeatherParticle.Provider::new);
        registry.register(FoundationParticles.COLORED_DRIP.get(), ColoredDripParticle.Provider::new);
        registry.register(FoundationParticles.WATER_DRIP.get(), WaterDripParticle.Provider::new);
        registry.register(FoundationParticles.WATER_SPLASH.get(), WaterSplashParticle.Provider::new);
        registry.register(FoundationParticles.FIREFLY.get(), FireflyParticle.Provider::new);
        registry.register(FoundationParticles.FLY.get(), FlyParticle.Provider::new);
        registry.register(FoundationParticles.LEAF.get(), sprites -> new DriftingParticle.Provider(sprites, DriftingParticle.Style.LEAF, DriftingParticle.MotionProfile.LEAF));
        registry.register(FoundationParticles.NEEDLE.get(), sprites -> new DriftingParticle.Provider(sprites, DriftingParticle.Style.NEEDLE, DriftingParticle.MotionProfile.LEAF));
    }
}
