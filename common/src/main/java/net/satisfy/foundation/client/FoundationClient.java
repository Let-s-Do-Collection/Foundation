package net.satisfy.foundation.client;

import net.satisfy.foundation.client.armor.ArmorSetTooltips;
import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import dev.architectury.registry.client.rendering.RenderTypeRegistry;
import net.minecraft.client.renderer.RenderType;
import net.satisfy.foundation.registry.FoundationBlocks;
import net.satisfy.foundation.client.render.CreeperPlushieRenderer;
import net.satisfy.foundation.client.render.SinkRenderer;
import net.satisfy.foundation.client.render.StackRenderer;
import net.satisfy.foundation.client.render.ToyBrickBoxRenderer;
import net.satisfy.foundation.client.render.ToyBrickRenderer;
import net.satisfy.foundation.client.render.WineCoolerRenderer;
import net.satisfy.foundation.registry.FoundationBlockEntities;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import net.satisfy.foundation.banner.CompletionistBannerRenderer;
import net.satisfy.foundation.gift.client.ToyBrickBoxInfoProvider;
import net.satisfy.foundation.gift.client.ToyBrickInfoProvider;
import net.satisfy.foundation.gift.client.WineCoolerInfoProvider;
import net.satisfy.foundation.overlay.BlockInfoOverlay;
import net.satisfy.foundation.overlay.TutorialLoader;
import net.satisfy.foundation.registry.FoundationEntities;
import net.satisfy.foundation.registry.FoundationItems;
import net.satisfy.foundation.seat.ChairRenderer;
import net.satisfy.foundation.rarity.FoundationRarities;
import net.satisfy.foundation.rarity.FoundationRarity;
import net.satisfy.foundation.tooltip.AttributeIcons;
import net.satisfy.foundation.tooltip.InfoTooltip;

/** Client side setup of the lib, called from the loader specific client entrypoints. */
public class FoundationClient {
    /** Model layers and entity renderers, needs to happen early. */
    public static void preInitClient() {
        EntityModelLayerRegistry.register(CompletionistBannerRenderer.LAYER_LOCATION, CompletionistBannerRenderer::createBodyLayer);
        EntityRendererRegistry.register(FoundationEntities.CHAIR, ChairRenderer::new);
    }

    public static void registerBlockEntityRenderers() {
        BlockEntityRendererRegistry.register(FoundationBlockEntities.SINK.get(), SinkRenderer::new);
        BlockEntityRendererRegistry.register(FoundationBlockEntities.STACK.get(), StackRenderer::new);
        BlockEntityRendererRegistry.register(FoundationBlockEntities.WINE_COOLER.get(), WineCoolerRenderer::new);
        BlockEntityRendererRegistry.register(FoundationBlockEntities.CREEPER_PLUSHIE.get(), CreeperPlushieRenderer::new);
        BlockEntityRendererRegistry.register(FoundationBlockEntities.TOY_BRICK.get(), ToyBrickRenderer::new);
        BlockEntityRendererRegistry.register(FoundationBlockEntities.TOY_BRICK_BOX.get(), ToyBrickBoxRenderer::new);
    }

    /** Overlay + tooltip hooks. */
    public static void onInitializeClient() {
        BlockInfoOverlay.init();
        BlockInfoOverlay.registerProvider(new WineCoolerInfoProvider());
        BlockInfoOverlay.registerProvider(new ToyBrickInfoProvider());
        BlockInfoOverlay.registerProvider(new ToyBrickBoxInfoProvider());
        TutorialLoader.init();
        ArmorSetTooltips.init();
        FurnitureColors.init();
        GiftColors.init();
        InfoTooltip.init();
        AttributeIcons.init();
        FoundationRarities.init();
        FoundationItems.WINTER_PRESENT.listen(item -> FoundationRarities.register(item, FoundationRarity.MYTHIC));
        FoundationItems.NEW_YEAR_PRESENT.listen(item -> FoundationRarities.register(item, FoundationRarity.CELESTIAL));
        FoundationItems.HOT_CHOCOLATE.listen(item -> {
            FoundationRarities.register(item, FoundationRarity.MYTHIC);
            InfoTooltip.of(item).line("tooltip.foundation.hot_chocolate").register();
        });
        FoundationItems.MULLED_WINE.listen(item -> {
            FoundationRarities.register(item, FoundationRarity.MYTHIC);
            InfoTooltip.of(item).line("tooltip.foundation.mulled_wine").line("tooltip.foundation.mulled_wine.vintage").register();
        });
        FoundationItems.WINE_COOLER.listen(item -> {
            FoundationRarities.register(item, FoundationRarity.MYTHIC);
            InfoTooltip.of(item).line("tooltip.foundation.wine_cooler").register();
        });
        FoundationItems.TOY_BRICK_BOX.listen(item -> {
            FoundationRarities.register(item, FoundationRarity.MYTHIC);
            InfoTooltip.of(item).line("tooltip.foundation.toy_brick_box").register();
        });
        FoundationItems.TOY_BRICK.listen(item -> {
            FoundationRarities.register(item, FoundationRarity.MYTHIC);
            InfoTooltip.of(item).line("tooltip.foundation.toy_brick").register();
        });
        FoundationItems.CREEPER_PLUSHIE.listen(item -> {
            FoundationRarities.register(item, FoundationRarity.MYTHIC);
            InfoTooltip.of(item).line("tooltip.foundation.creeper_plushie").register();
        });
        RenderTypeRegistry.register(RenderType.cutout(), FoundationBlocks.HOT_CHOCOLATE.get(), FoundationBlocks.MULLED_WINE.get(), FoundationBlocks.WINE_COOLER.get());
    }
}
