package net.satisfy.foundation.client.gui.recipebook;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.foundation.Foundation;

public enum RecipeBookStyle {
    VANILLA(ResourceLocation.DEFAULT_NAMESPACE,
            new Area(0, 0, StationRecipeBook.WIDTH, StationRecipeBook.HEIGHT),
            new Area(25, 13, 81, 14), new Area(25, 13, 81, 14), new Area(110, 12, 26, 16),
            new Area(38, 137, 12, 17), new Area(93, 137, 12, 17),
            new Area(-30, 0, 35, 27), new Area(-32, 0, 35, 27),
            -21, -25, 5, 3, 141, 0, 0xFFFFFF, 0xFFFFFF, 0xFFFFFFFF),
    DETAILED(Foundation.MOD_ID,
            new Area(-5, -5, 150, 177),
            new Area(11, 11, 99, 18), new Area(17, 16, 88, 10), new Area(111, 11, 24, 18),
            new Area(35, 137, 16, 17), new Area(94, 137, 16, 17),
            new Area(-28, 1, 24, 26), new Area(-31, 1, 36, 26),
            -23, -23, 6, 7, 142, 3, 0x5E3A1E, 0x8A6A48, 0xFF5E3A1E);

    private static final ResourceLocation VANILLA_PANEL = ResourceLocation.withDefaultNamespace("textures/gui/recipe_book.png");
    private static final int DETAILED_PANEL_WIDTH = 150;
    private static final int DETAILED_PANEL_HEIGHT = 186;
    private static final int DETAILED_FADE = 0x58D6BA86;
    private static final int DETAILED_FADE_HIGHLIGHTED = 0x58E4CD9D;

    private final String namespace;
    private final Area bounds;
    private final Area searchField;
    private final Area searchText;
    private final Area filter;
    private final Area pageBackward;
    private final Area pageForward;
    private final Area tab;
    private final Area selectedTab;
    private final int tabIconX;
    private final int selectedTabIconX;
    private final int tabIconY;
    private final int tabTop;
    private final int pageTextY;
    private final int screenGap;
    private final int searchColor;
    private final int searchHintColor;
    private final int pageColor;

    RecipeBookStyle(String namespace, Area bounds, Area searchField, Area searchText, Area filter, Area pageBackward, Area pageForward, Area tab, Area selectedTab, int tabIconX, int selectedTabIconX, int tabIconY, int tabTop, int pageTextY, int screenGap, int searchColor, int searchHintColor, int pageColor) {
        this.namespace = namespace;
        this.bounds = bounds;
        this.searchField = searchField;
        this.searchText = searchText;
        this.filter = filter;
        this.pageBackward = pageBackward;
        this.pageForward = pageForward;
        this.tab = tab;
        this.selectedTab = selectedTab;
        this.tabIconX = tabIconX;
        this.selectedTabIconX = selectedTabIconX;
        this.tabIconY = tabIconY;
        this.tabTop = tabTop;
        this.pageTextY = pageTextY;
        this.screenGap = screenGap;
        this.searchColor = searchColor;
        this.searchHintColor = searchHintColor;
        this.pageColor = pageColor;
    }

    ResourceLocation sprite(String name) {
        return ResourceLocation.fromNamespaceAndPath(namespace, "recipe_book/" + name);
    }

    void renderSprite(GuiGraphics graphics, String name, Area area, int x, int y) {
        graphics.blitSprite(sprite(name), x + area.x(), y + area.y(), area.width(), area.height());
    }

    void renderPanel(GuiGraphics graphics, int x, int y) {
        if (this == VANILLA) {
            graphics.blit(VANILLA_PANEL, x, y, 1, 1, StationRecipeBook.WIDTH, StationRecipeBook.HEIGHT);
        } else {
            graphics.blitSprite(sprite("panel"), x + bounds.x(), y + bounds.y(), DETAILED_PANEL_WIDTH, DETAILED_PANEL_HEIGHT);
        }
    }

    void renderUncraftableFade(GuiGraphics graphics, int x, int y, boolean highlighted) {
        if (this == VANILLA) {
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        graphics.fill(x, y, x + 16, y + 16, highlighted ? DETAILED_FADE_HIGHLIGHTED : DETAILED_FADE);
        graphics.pose().popPose();
    }

    boolean paper() {
        return this == DETAILED;
    }

    Area bounds() {
        return bounds;
    }

    Area searchField() {
        return searchField;
    }

    Area searchText() {
        return searchText;
    }

    Area filter() {
        return filter;
    }

    Area pageBackward() {
        return pageBackward;
    }

    Area pageForward() {
        return pageForward;
    }

    Area tab(boolean selected) {
        return selected ? selectedTab : tab;
    }

    int tabIconX(boolean selected) {
        return selected ? selectedTabIconX : tabIconX;
    }

    int tabIconY() {
        return tabIconY;
    }

    int tabTop() {
        return tabTop;
    }

    int pageTextY() {
        return pageTextY;
    }

    int screenGap() {
        return screenGap;
    }

    int searchColor() {
        return searchColor;
    }

    int searchHintColor() {
        return searchHintColor;
    }

    int pageColor() {
        return pageColor;
    }

    record Area(int x, int y, int width, int height) {
        boolean contains(double mouseX, double mouseY, int originX, int originY) {
            return mouseX >= originX + x && mouseX < originX + x + width && mouseY >= originY + y && mouseY < originY + y + height;
        }
    }
}
