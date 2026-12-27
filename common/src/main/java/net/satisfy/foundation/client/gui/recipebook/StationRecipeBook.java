package net.satisfy.foundation.client.gui.recipebook;

import dev.architectury.networking.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.satisfy.foundation.recipe.RecipeUnlockManager;
import net.satisfy.foundation.recipe.RecipeUnlockSync;
import net.satisfy.foundation.recipe.book.PlaceRecipePacket;
import net.satisfy.foundation.recipe.book.RecipePlacer;
import net.satisfy.foundation.recipe.book.StationRecipeBookMenu;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Vanilla styled recipe book panel for station menus implementing {@link StationRecipeBookMenu}.
 * Looks like the vanilla recipe book unless another {@link RecipeBookStyle} is set. {@link StationRecipeBookScreen} wires it up,
 * custom screens can forward the calls themselves.
 */
public class StationRecipeBook {
    public static final int WIDTH = 147;
    public static final int HEIGHT = 166;
    private static final Component SEARCH_HINT = Component.translatable("gui.recipebook.search_hint");
    private static final Component ONLY_CRAFTABLE = Component.translatable("gui.recipebook.toggleRecipes.craftable");
    private static final Component INGREDIENTS = Component.translatable("gui.foundation.recipe_book.ingredients");
    private static final Component NO_RECIPES = Component.translatable("gui.foundation.recipe_book.no_recipes");
    private static final Component ALL_RECIPES = Component.translatable("gui.recipebook.toggleRecipes.all");
    private static final int COLUMNS = 5;
    private static final int ROWS = 4;
    private static final int BUTTON_SIZE = 25;
    private static final int GRID_CENTER_X = 73;
    private static final int GRID_CENTER_Y = 76;
    private static final int GRID_TEXT_WIDTH = 115;

    // static so it stays open/filtered between screens, like vanilla does per session
    private static boolean open;
    private static boolean onlyCraftable;

    private Minecraft minecraft;
    private AbstractContainerMenu menu;
    private StationRecipeBookMenu book;
    private EditBox searchBox;
    private RecipeBookStyle style = RecipeBookStyle.VANILLA;
    private int x;
    private int y;
    private int page;
    private int tab;
    private boolean widthTooNarrow;
    private final List<Entry> entries = new ArrayList<>();
    private int lastInventoryChange = -1;
    private int lastMenuState = -1;
    private RecipeHolder<?> ghost;
    private float ghostTime;
    private int ghostLeft;
    private int ghostTop;

    /** placeable: items are there, craftable: placeable and the station extras are met. */
    private record Entry(RecipeHolder<?> recipe, ItemStack result, boolean placeable, boolean craftable) {
    }

    public void setStyle(RecipeBookStyle style) {
        this.style = style;
    }

    public <M extends AbstractContainerMenu & StationRecipeBookMenu> void init(int screenWidth, int screenHeight, Minecraft minecraft, M menu) {
        this.minecraft = minecraft;
        this.menu = menu;
        this.book = menu;
        this.widthTooNarrow = screenWidth < 379;
        this.x = (screenWidth - 147) / 2 - (widthTooNarrow ? 0 : 86);
        this.y = (screenHeight - 166) / 2;
        String search = searchBox != null ? searchBox.getValue() : "";
        RecipeBookStyle.Area searchText = style.searchText();
        this.searchBox = new EditBox(minecraft.font, x + searchText.x(), y + searchText.y(), searchText.width(), searchText.height(), SEARCH_HINT);
        this.searchBox.setBordered(!style.paper());
        this.searchBox.setMaxLength(50);
        this.searchBox.setVisible(true);
        this.searchBox.setTextColor(style.searchColor());
        this.searchBox.setHint(SEARCH_HINT.copy().withColor(style.searchHintColor()));
        this.searchBox.setValue(search);
        refresh();
    }

    public boolean isOpen() {
        return open;
    }

    public void toggle() {
        open = !open;
        if (!open) {
            searchBox.setFocused(false);
        }
    }

    /** New leftPos of the container screen, shifted right while the book is open. */
    public int updateScreenPosition(int screenWidth, int imageWidth) {
        return open && !widthTooNarrow ? 177 + style.screenGap() + (screenWidth - imageWidth - 200) / 2 : (screenWidth - imageWidth) / 2;
    }

    /** Call every tick, rebuilds the list when the inventory or the inputs changed. */
    public void tick() {
        int inventoryChange = minecraft.player.getInventory().getTimesChanged();
        if (inventoryChange != lastInventoryChange || menu.getStateId() != lastMenuState) {
            refresh();
        }
    }

    private void refresh() {
        lastInventoryChange = minecraft.player.getInventory().getTimesChanged();
        lastMenuState = menu.getStateId();
        entries.clear();
        String query = searchBox.getValue().toLowerCase(Locale.ROOT);
        for (RecipeHolder<?> recipe : recipes()) {
            if (book.recipeBookRequiresUnlock() && !RecipeUnlockManager.isUnlocked(RecipeUnlockSync.clientUnlocked(), recipe)) {
                continue;
            }
            ItemStack result = recipe.value().getResultItem(minecraft.level.registryAccess());
            if (!query.isEmpty() && !matches(recipe, result, query)) {
                continue;
            }
            boolean placeable = RecipePlacer.canCraft(minecraft.player.getInventory(), menu, book.recipeBookPlacementSlots(recipe), book.recipeBookPlacementIngredients(recipe));
            boolean craftable = placeable && book.recipeBookExtrasMet(recipe);
            if (onlyCraftable && !craftable) {
                continue;
            }
            entries.add(new Entry(recipe, result, placeable, craftable));
        }
        entries.sort(Comparator.comparing((Entry entry) -> !entry.craftable).thenComparing(entry -> entry.result.getHoverName().getString()));
        page = Mth.clamp(page, 0, pageCount() - 1);
    }

    private boolean matches(RecipeHolder<?> recipe, ItemStack result, String query) {
        return nameContains(result, query)
                || anyContains(book.recipeBookPlacementIngredients(recipe), query)
                || anyContains(book.recipeBookExtraGhosts(recipe).values(), query);
    }

    private static boolean anyContains(Collection<Ingredient> ingredients, String query) {
        for (Ingredient ingredient : ingredients) {
            for (ItemStack stack : ingredient.getItems()) {
                if (nameContains(stack, query)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean nameContains(ItemStack stack, String query) {
        return stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(query);
    }

    private List<RecipeHolder<?>> recipes() {
        return recipesOf(book.recipeBookTypes().get(tab));
    }

    private List<RecipeHolder<?>> recipesOf(RecipeType<?> type) {
        return minecraft.level.getRecipeManager().getRecipes().stream().filter(recipe -> recipe.value().getType() == type).toList();
    }

    private int[] slotsFor(RecipeHolder<?> recipe) {
        return book.recipeBookInputSlots(recipe.value().getType());
    }

    /** Tab icon: result of the first recipe of that type. */
    private ItemStack tabIcon(RecipeType<?> type) {
        List<RecipeHolder<?>> recipes = recipesOf(type);
        return recipes.isEmpty() ? ItemStack.EMPTY : recipes.get(0).value().getResultItem(minecraft.level.registryAccess());
    }

    private boolean hasTabs() {
        return book.recipeBookTypes().size() > 1;
    }

    private int tabY(int index) {
        return y + style.tabTop() + 27 * index;
    }

    private int pageCount() {
        return Math.max(1, Mth.positiveCeilDiv(entries.size(), COLUMNS * ROWS));
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!open) {
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 100);
        if (hasTabs()) {
            List<RecipeType<?>> types = book.recipeBookTypes();
            for (int i = 0; i < types.size(); i++) {
                if (i != tab || !style.paper()) {
                    renderTab(graphics, types.get(i), i, mouseX, mouseY);
                }
            }
        }
        style.renderPanel(graphics, x, y);
        if (hasTabs() && style.paper()) {
            renderTab(graphics, book.recipeBookTypes().get(tab), tab, mouseX, mouseY);
        }
        searchBox.render(style.paper() ? new PaperTextGraphics(minecraft, graphics, style.pageColor()) : graphics, mouseX, mouseY, partialTick);

        renderButton(graphics, onlyCraftable ? "filter_enabled" : "filter_disabled", style.filter(), mouseX, mouseY);

        if (entries.isEmpty()) {
            renderEmptyText(graphics);
        }
        int start = page * COLUMNS * ROWS;
        int hovered = style.paper() ? hoveredButton(mouseX, mouseY) : -1;
        for (int i = 0; i < COLUMNS * ROWS && start + i < entries.size(); i++) {
            Entry entry = entries.get(start + i);
            boolean highlighted = start + i == hovered;
            int bx = buttonX(i);
            int by = buttonY(i);
            graphics.blitSprite(style.sprite((entry.craftable ? "slot_craftable" : "slot_uncraftable") + (highlighted ? "_highlighted" : "")), bx, by, BUTTON_SIZE, BUTTON_SIZE);
            graphics.renderFakeItem(entry.result, bx + 4, by + 4);
            if (!entry.craftable) {
                style.renderUncraftableFade(graphics, bx + 4, by + 4, highlighted);
            }
            graphics.renderItemDecorations(minecraft.font, entry.result, bx + 4, by + 4);
        }

        if (pageCount() > 1) {
            Component text = Component.literal((page + 1) + "/" + pageCount());
            int textWidth = minecraft.font.width(text);
            graphics.drawString(minecraft.font, text, x + GRID_CENTER_X - textWidth / 2, y + style.pageTextY(), style.pageColor(), false);
            renderPageButton(graphics, "page_backward", style.pageBackward(), page > 0, mouseX, mouseY);
            renderPageButton(graphics, "page_forward", style.pageForward(), page < pageCount() - 1, mouseX, mouseY);
        }
        graphics.pose().popPose();
    }

    private void renderTab(GuiGraphics graphics, RecipeType<?> type, int index, int mouseX, int mouseY) {
        boolean selected = index == tab;
        String sprite = selected ? "tab_selected" : style.paper() && isOverTab(mouseX, mouseY, index) ? "tab_highlighted" : "tab";
        style.renderSprite(graphics, sprite, style.tab(selected), x, tabY(index));
        graphics.renderFakeItem(tabIcon(type), x + style.tabIconX(selected), tabY(index) + style.tabIconY());
    }

    private boolean isOverTab(double mouseX, double mouseY, int index) {
        return style.tab(index == tab).contains(mouseX, mouseY, x, tabY(index));
    }

    private void renderEmptyText(GuiGraphics graphics) {
        List<FormattedCharSequence> lines = minecraft.font.split(NO_RECIPES, GRID_TEXT_WIDTH);
        int lineY = y + GRID_CENTER_Y - lines.size() * minecraft.font.lineHeight / 2;
        for (FormattedCharSequence line : lines) {
            graphics.drawString(minecraft.font, line, x + GRID_CENTER_X - minecraft.font.width(line) / 2, lineY, style.searchHintColor(), false);
            lineY += minecraft.font.lineHeight;
        }
    }

    private void renderPageButton(GuiGraphics graphics, String sprite, RecipeBookStyle.Area area, boolean active, int mouseX, int mouseY) {
        if (active) {
            renderButton(graphics, sprite, area, mouseX, mouseY);
        } else if (style.paper()) {
            style.renderSprite(graphics, sprite + "_disabled", area, x, y);
        }
    }

    private void renderButton(GuiGraphics graphics, String sprite, RecipeBookStyle.Area area, int mouseX, int mouseY) {
        style.renderSprite(graphics, area.contains(mouseX, mouseY, x, y) ? sprite + "_highlighted" : sprite, area, x, y);
    }

    public void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (renderGhostTooltip(graphics, mouseX, mouseY)) {
            return;
        }
        if (!open) {
            return;
        }
        if (style.filter().contains(mouseX, mouseY, x, y)) {
            graphics.renderTooltip(minecraft.font, onlyCraftable ? ONLY_CRAFTABLE : ALL_RECIPES, mouseX, mouseY);
            return;
        }
        if (hasTabs()) {
            List<RecipeType<?>> types = book.recipeBookTypes();
            for (int i = 0; i < types.size(); i++) {
                Component name = book.recipeBookTabName(types.get(i));
                if (name != null && isOverTab(mouseX, mouseY, i)) {
                    graphics.renderTooltip(minecraft.font, name, mouseX, mouseY);
                    return;
                }
            }
        }
        int hovered = hoveredButton(mouseX, mouseY);
        if (hovered >= 0) {
            Entry entry = entries.get(hovered);
            List<Component> lines = new ArrayList<>(Screen.getTooltipFromItem(minecraft, entry.result));
            lines.add(INGREDIENTS.copy().withStyle(ChatFormatting.GRAY));
            for (Map.Entry<String, Integer> ingredient : countIngredients(entry.recipe).entrySet()) {
                lines.add(Component.literal(" " + ingredient.getValue() + "× " + ingredient.getKey()).withStyle(ChatFormatting.DARK_GRAY));
            }
            book.appendRecipeBookTooltip(entry.recipe, lines);
            graphics.renderComponentTooltip(minecraft.font, lines, mouseX, mouseY);
        }
    }

    /** Ingredient name -> count, the name cycles through the options like the ghost does. */
    private Map<String, Integer> countIngredients(RecipeHolder<?> recipe) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Ingredient ingredient : book.recipeBookPlacementIngredients(recipe)) {
            ItemStack[] items = ingredient.getItems();
            if (items.length == 0) {
                continue;
            }
            ItemStack shown = items[(int) (minecraft.level.getGameTime() / 20 % items.length)];
            counts.merge(shown.getHoverName().getString(), 1, Integer::sum);
        }
        return counts;
    }

    /** Draws the missing ingredients of the last clicked recipe into the input slots. */
    public void renderGhost(GuiGraphics graphics, int leftPos, int topPos, float partialTick) {
        if (ghost == null) {
            return;
        }
        ghostLeft = leftPos;
        ghostTop = topPos;
        if (!Screen.hasControlDown()) {
            ghostTime += partialTick;
        }
        List<Ingredient> ingredients = book.recipeBookPlacementIngredients(ghost);
        int[] slots = book.recipeBookPlacementSlots(ghost);
        for (int i = 0; i < ingredients.size() && i < slots.length; i++) {
            renderGhostSlot(graphics, leftPos, topPos, slots[i], ingredients.get(i));
        }
        book.recipeBookExtraGhosts(ghost).forEach((slot, ingredient) -> renderGhostSlot(graphics, leftPos, topPos, slot, ingredient));
        int resultSlot = book.recipeBookResultSlot(ghost.value().getType());
        if (resultSlot >= 0) {
            ItemStack result = ghost.value().getResultItem(minecraft.level.registryAccess());
            renderGhostSlot(graphics, leftPos, topPos, resultSlot, Ingredient.of(result));
            Slot slot = menu.getSlot(resultSlot);
            if (!slot.hasItem()) {
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 250);
                graphics.renderItemDecorations(minecraft.font, result, leftPos + slot.x, topPos + slot.y);
                graphics.pose().popPose();
            }
        }
    }

    /** Tooltip of the ghost item under the mouse, same item the slot shows right now. */
    private boolean renderGhostTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (ghost == null) {
            return false;
        }
        Map<Integer, Ingredient> slots = new LinkedHashMap<>();
        List<Ingredient> ingredients = book.recipeBookPlacementIngredients(ghost);
        int[] placement = book.recipeBookPlacementSlots(ghost);
        for (int i = 0; i < ingredients.size() && i < placement.length; i++) {
            slots.put(placement[i], ingredients.get(i));
        }
        slots.putAll(book.recipeBookExtraGhosts(ghost));
        int resultSlot = book.recipeBookResultSlot(ghost.value().getType());
        if (resultSlot >= 0) {
            slots.put(resultSlot, Ingredient.of(ghost.value().getResultItem(minecraft.level.registryAccess())));
        }
        for (Map.Entry<Integer, Ingredient> entry : slots.entrySet()) {
            ItemStack[] items = entry.getValue().getItems();
            Slot slot = menu.getSlot(entry.getKey());
            if (items.length == 0 || slot.hasItem()) {
                continue;
            }
            if (isOver(mouseX, mouseY, ghostLeft + slot.x, ghostTop + slot.y, 16, 16)) {
                ItemStack stack = items[Mth.floor(ghostTime / 30.0F) % items.length];
                graphics.renderTooltip(minecraft.font, stack, mouseX, mouseY);
                return true;
            }
        }
        return false;
    }

    private void renderGhostSlot(GuiGraphics graphics, int leftPos, int topPos, int slotIndex, Ingredient ingredient) {
        ItemStack[] items = ingredient.getItems();
        Slot slot = menu.getSlot(slotIndex);
        if (items.length == 0 || slot.hasItem()) {
            return;
        }
        ItemStack stack = items[Mth.floor(ghostTime / 30.0F) % items.length];
        int sx = leftPos + slot.x;
        int sy = topPos + slot.y;
        graphics.fill(sx, sy, sx + 16, sy + 16, 0x30FF0000);
        graphics.renderFakeItem(stack, sx, sy);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        graphics.fill(sx, sy, sx + 16, sy + 16, 0x30FFFFFF);
        graphics.pose().popPose();
    }

    /** Recipe shown as ghost right now, null if none. */
    public @Nullable RecipeHolder<?> getGhost() {
        return ghost;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!open || minecraft.player.isSpectator()) {
            return false;
        }
        if (searchBox.mouseClicked(mouseX, mouseY, button) || style.searchField().contains(mouseX, mouseY, x, y)) {
            searchBox.setFocused(true);
            return true;
        }
        searchBox.setFocused(false);
        if (hasTabs()) {
            for (int i = 0; i < book.recipeBookTypes().size(); i++) {
                if (isOverTab(mouseX, mouseY, i)) {
                    if (tab != i) {
                        tab = i;
                        page = 0;
                        ghost = null;
                        refresh();
                        playClick();
                    }
                    return true;
                }
            }
        }
        if (style.filter().contains(mouseX, mouseY, x, y)) {
            onlyCraftable = !onlyCraftable;
            page = 0;
            refresh();
            playClick();
            return true;
        }
        if (pageCount() > 1 && page > 0 && style.pageBackward().contains(mouseX, mouseY, x, y)) {
            page--;
            playClick();
            return true;
        }
        if (pageCount() > 1 && page < pageCount() - 1 && style.pageForward().contains(mouseX, mouseY, x, y)) {
            page++;
            playClick();
            return true;
        }
        int hovered = hoveredButton(mouseX, mouseY);
        if (hovered >= 0) {
            Entry entry = entries.get(hovered);
            playClick();
            if (entry.placeable) {
                ghost = null;
                NetworkManager.sendToServer(new PlaceRecipePacket(menu.containerId, entry.recipe.id(), Screen.hasShiftDown()));
            } else if (inputsEmpty(slotsFor(entry.recipe))) {
                ghost = entry.recipe;
            }
            return true;
        }
        return isMouseOver(mouseX, mouseY);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (!isMouseOver(mouseX, mouseY)) {
            return false;
        }
        page = Mth.clamp(page - (int) Math.signum(scrollY), 0, pageCount() - 1);
        return true;
    }

    private void playClick() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!open || !searchBox.isFocused()) {
            return false;
        }
        if (keyCode == 256) {
            return false;
        }
        String before = searchBox.getValue();
        searchBox.keyPressed(keyCode, scanCode, modifiers);
        if (!before.equals(searchBox.getValue())) {
            page = 0;
            refresh();
        }
        // swallow everything else so inventory keys don't close the screen while typing
        return true;
    }

    public boolean charTyped(char codePoint, int modifiers) {
        if (!open || !searchBox.isFocused()) {
            return false;
        }
        if (searchBox.charTyped(codePoint, modifiers)) {
            page = 0;
            refresh();
        }
        return true;
    }

    public boolean isMouseOver(double mouseX, double mouseY) {
        if (open && hasTabs() && isOver(mouseX, mouseY, x - 32, tabY(0), 35, 27 * book.recipeBookTypes().size())) {
            return true;
        }
        return open && style.bounds().contains(mouseX, mouseY, x, y);
    }

    /** Drops the ghost, call when the player clicks a slot. */
    public void clearGhost() {
        ghost = null;
    }

    private boolean inputsEmpty(int[] slots) {
        for (int index : slots) {
            if (menu.getSlot(index).hasItem()) {
                return false;
            }
        }
        return true;
    }

    private int hoveredButton(double mouseX, double mouseY) {
        int start = page * COLUMNS * ROWS;
        for (int i = 0; i < COLUMNS * ROWS && start + i < entries.size(); i++) {
            if (isOver(mouseX, mouseY, buttonX(i), buttonY(i), BUTTON_SIZE, BUTTON_SIZE)) {
                return start + i;
            }
        }
        return -1;
    }

    private int buttonX(int index) {
        return x + 11 + BUTTON_SIZE * (index % COLUMNS);
    }

    private int buttonY(int index) {
        return y + 31 + BUTTON_SIZE * (index / COLUMNS);
    }

    private static boolean isOver(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
