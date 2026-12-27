package net.satisfy.foundation.client.gui.recipebook;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.satisfy.foundation.Foundation;
import net.satisfy.foundation.recipe.book.StationRecipeBookMenu;

/**
 * Container screen with the green recipe book button, like the crafting table.
 * Extend it instead of {@link net.minecraft.client.gui.screens.inventory.AbstractContainerScreen}
 * and the book works without any further calls.
 */
public abstract class StationRecipeBookScreen<M extends AbstractContainerMenu & StationRecipeBookMenu> extends net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<M> {
    private static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
            ResourceLocation.withDefaultNamespace("recipe_book/button"),
            ResourceLocation.withDefaultNamespace("recipe_book/button_highlighted"));

    protected static final WidgetSprites BOOK_BUTTON_SPRITES = new WidgetSprites(
            Foundation.identifier("recipe_book/button"),
            Foundation.identifier("recipe_book/button_highlighted"));

    protected static final WidgetSprites OPEN_BOOK_BUTTON_SPRITES = new WidgetSprites(
            Foundation.identifier("recipe_book/button_open"),
            Foundation.identifier("recipe_book/button_open_highlighted"));

    protected final StationRecipeBook recipeBook = new StationRecipeBook();
    private ImageButton recipeBookButton;

    protected StationRecipeBookScreen(M menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        recipeBook.setStyle(recipeBookStyle());
        recipeBook.init(width, height, minecraft, menu);
        leftPos = recipeBook.updateScreenPosition(width, imageWidth);
        recipeBookButton = addRenderableWidget(new ImageButton(leftPos + recipeBookButtonX(), topPos + recipeBookButtonY(), 20, 18, recipeBookButtonSprites(), button -> {
            recipeBook.toggle();
            leftPos = recipeBook.updateScreenPosition(width, imageWidth);
            button.setPosition(leftPos + recipeBookButtonX(), topPos + recipeBookButtonY());
        }) {
            @Override
            public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
                WidgetSprites current = recipeBook.isOpen() ? openRecipeBookButtonSprites() : sprites;
                boolean highlighted = isHovered() || isFocused() && minecraft.getLastInputType().isKeyboard();
                int outset = highlighted && current == OPEN_BOOK_BUTTON_SPRITES ? 1 : 0;
                graphics.blitSprite(current.get(isActive(), highlighted), getX() - outset, getY() - outset, width + 2 * outset, height + 2 * outset);
            }
        });
    }

    /** Button position relative to the screen, vanilla crafting table spot by default. */
    protected int recipeBookButtonX() {
        return 5;
    }

    protected int recipeBookButtonY() {
        return imageHeight / 2 - 49;
    }

    protected WidgetSprites recipeBookButtonSprites() {
        return BUTTON_SPRITES;
    }

    protected WidgetSprites openRecipeBookButtonSprites() {
        WidgetSprites closed = recipeBookButtonSprites();
        return closed == BOOK_BUTTON_SPRITES ? OPEN_BOOK_BUTTON_SPRITES : closed;
    }

    protected RecipeBookStyle recipeBookStyle() {
        return RecipeBookStyle.VANILLA;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        recipeBook.tick();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        recipeBook.renderGhost(graphics, leftPos, topPos, partialTick);
        recipeBook.render(graphics, mouseX, mouseY, partialTick);
        recipeBook.renderTooltip(graphics, mouseX, mouseY);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (recipeBook.mouseClicked(mouseX, mouseY, button)) {
            setFocused(null);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return recipeBook.mouseScrolled(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return recipeBook.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return recipeBook.charTyped(codePoint, modifiers) || super.charTyped(codePoint, modifiers);
    }

    @Override
    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        return !recipeBook.isMouseOver(mouseX, mouseY) && super.isHovering(x, y, width, height, mouseX, mouseY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop, mouseButton) && !recipeBook.isMouseOver(mouseX, mouseY);
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
        super.slotClicked(slot, slotId, mouseButton, type);
        recipeBook.clearGhost();
    }
}
