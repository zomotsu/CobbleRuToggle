package dev.cobblerutoggle;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Supplier;

/** The mod's settings: every row shows by an example what the names will look like. */
public final class SettingsScreen extends Screen {
    private static final String KEYS = CobbleRuToggle.MOD_ID + ".configuration.";
    private static final int ROW_WIDTH = 350;
    private static final int BUTTON_WIDTH = 114;
    private static final String CHARIZARD = "cobblemon.species.charizard.name";

    private final Screen parent;
    private HeaderAndFooterLayout layout;
    /** The language of the game. */
    private final String language;
    private Rows rows;
    private NameCard card;
    private double scroll;
    private boolean openingPage;

    public SettingsScreen(Screen parent) {
        super(Component.translatable(KEYS + "title"));
        this.parent = parent;
        String selected = TogglePackEvents.selectedLanguage();
        this.language = selected == null ? "en_us" : selected;
    }

    @Override
    protected void init() {
        // A new one each time: the layout would keep, and draw, the widgets of the previous init.
        layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);
        rows = layout.addToContents(new Rows());
        LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.translatable("controls.reset"), b -> resetAll()).width(150).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).width(150).build());
        layout.visitWidgets(this::addRenderableWidget);
        if (card == null) {
            card = new NameCard(this::example, List.of(
                    new NameCard.Line(Category.POKEMON, icon("cobblemon:poke_ball"), Component.empty()),
                    new NameCard.Line(Category.MOVES, icon("minecraft:fire_charge"), text("card.move")),
                    new NameCard.Line(Category.ABILITIES, icon("cobblemon:ability_capsule"), text("card.ability")),
                    new NameCard.Line(Category.ITEMS, icon("cobblemon:leftovers"), text("card.item")),
                    new NameCard.Line(Category.NATURES, icon("cobblemon:adamant_mint"), text("card.nature"))),
                    text("card"), text("card.hint"));
        }
        addRenderableWidget(card);
        repositionElements();
        rows.setScrollAmount(scroll);
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
        rows.updateSize(width, layout);
        // The card of names on the left, where no tooltip opens over it; a very small window has no room for it.
        int room = Math.clamp(width - ROW_WIDTH - 36, 150, 240);
        card.visible = width - room - 12 >= 290;
        if (card.visible) {
            card.setRectangle(room, layout.getContentHeight() - 12, 8, layout.getHeaderHeight() + 6);
            rows.updateSizeAndPosition(width - room - 12, layout.getContentHeight(), layout.getHeaderHeight());
            rows.setX(room + 12);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        if (!openingPage) {
            ToggleConfig.SPEC.save();
        }
        openingPage = false;
    }

    /**
     * Opens a page of the settings. Nothing is saved yet: the config is read again a moment after its file changes, and
     * that would undo a choice made on the page meanwhile.
     */
    private void open(Screen page) {
        openingPage = true;
        minecraft.setScreen(page);
    }

    private void resetAll() {
        setAll(Lang.NATIVE);
        ToggleConfig.setSecond(SecondLanguage.AUTO);
        ToggleConfig.setSearchBoth(true);
        rebuild();
    }

    private static void setAll(Lang lang) {
        for (Category category : Category.values()) {
            ToggleConfig.set(category, lang);
        }
    }

    /** Every button and example anew. */
    void rebuild() {
        scroll = rows.getScrollAmount();
        rebuildWidgets();
    }

    private static Component text(String key, Object... args) {
        return Component.translatable(KEYS + key, args);
    }

    /** The name as it will look with this choice. */
    private String example(String key, Lang lang) {
        String own = LangRepository.name(language, key);
        if (own == null) {
            own = LangRepository.name(LangRepository.ENGLISH, key);
        }
        if (own == null) {
            return "";
        }
        String second = LangRepository.name(SecondLanguage.of(language), key);
        return second == null || lang == Lang.NATIVE ? own : lang == Lang.EN ? second : NameMerger.both(own, second);
    }

    private static ItemStack icon(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }

    private final class Rows extends ContainerObjectSelectionList<Row> {
        Rows() {
            super(SettingsScreen.this.minecraft, SettingsScreen.this.width, layout.getContentHeight(), layout.getHeaderHeight(), 28);
            centerListVertically = false;
            addEntry(new Row(text("section.names")));
            addEntry(new Row(icon("minecraft:oak_sign"), text("second"), () -> text("second.hint", example(CHARIZARD, Lang.EN)), text("second.tooltip"),
                    Button.builder(Lang.EN.getTranslatedName(), b -> {
                        open(new SecondLanguageScreen(SettingsScreen.this, language));
                    }).size(BUTTON_WIDTH, 20).build()));
            addEntry(new Row(icon("minecraft:name_tag"), text("all"), () -> text("all.hint"), text("all.tooltip"), all(Lang.NATIVE), all(Lang.EN)));
            names(Category.POKEMON, "pokemon", "cobblemon:poke_ball", CHARIZARD);
            names(Category.MOVES, "moves", "minecraft:fire_charge", "cobblemon.move.flamethrower");
            names(Category.ABILITIES, "abilities", "cobblemon:ability_capsule", "cobblemon.ability.blaze");
            names(Category.ITEMS, "items", "cobblemon:leftovers", "item.cobblemon.leftovers");
            names(Category.NATURES, "natures", "cobblemon:adamant_mint", "cobblemon.nature.adamant");
            addEntry(new Row(text("section.more")));
            addEntry(new Row(icon("minecraft:spyglass"), text("search"),
                    () -> text(ToggleConfig.searchBoth() ? "search.on" : "search.off", example(CHARIZARD, Lang.NATIVE), example(CHARIZARD, Lang.EN)),
                    text("search.tooltip"),
                    CycleButton.onOffBuilder(ToggleConfig.searchBoth()).displayOnlyValue()
                            .create(0, 0, BUTTON_WIDTH, 20, text("search"), (b, on) -> ToggleConfig.setSearchBoth(on))));
            addEntry(new Row(icon("minecraft:compass"), Component.translatable("key." + CobbleRuToggle.MOD_ID + ".switch"),
                    () -> text("key.hint", QuickSwitch.KEY.getTranslatedKeyMessage(), Lang.EN.getTranslatedName()), text("key.tooltip"),
                    Button.builder(text("key.change"), b -> open(new KeyBindsScreen(SettingsScreen.this, minecraft.options)))
                            .size(BUTTON_WIDTH, 20).build()));
            addEntry(new Row(icon("minecraft:writable_book"), text("dictionary"),
                    () -> Component.literal(language + ".json"), text("dictionary.tooltip"),
                    Button.builder(text("dictionary.open"), b -> {
                        PlayerDictionary.createFolder();
                        Util.getPlatform().openPath(PlayerDictionary.folder());
                    }).size(BUTTON_WIDTH, 20).build()));
        }

        private AbstractWidget all(Lang lang) {
            return Button.builder(lang.getTranslatedName(), b -> {
                setAll(lang);
                rebuild();
            }).size(Math.max((BUTTON_WIDTH * 3 / 2 - 4) / 2, font.width(lang.getTranslatedName()) + 10), 20).build();
        }

        private void names(Category category, String name, String icon, String exampleKey) {
            addEntry(new Row(icon(icon), text(name), () -> Component.literal(example(exampleKey, ToggleConfig.get(category))), text(name + ".tooltip"),
                    CycleButton.builder(Lang::getTranslatedName).withValues(Lang.NATIVE, Lang.EN, Lang.BOTH).withInitialValue(ToggleConfig.get(category)).displayOnlyValue()
                            .create(0, 0, BUTTON_WIDTH, 20, text(name), (b, lang) -> ToggleConfig.set(category, lang))));
        }

        @Override
        public int getRowWidth() {
            return Math.min(ROW_WIDTH, width - 24);
        }

        @Override
        protected int getScrollbarPosition() {
            return getRowRight() + 4;
        }
    }

    /** An icon, a label with a line of explanation under it, and buttons on the right; or only a heading. */
    private final class Row extends ContainerObjectSelectionList.Entry<Row> {
        private final ItemStack icon;
        private final Component label;
        private final Supplier<Component> hint;
        private final List<AbstractWidget> buttons;
        private final Component about;
        private final Tooltip tooltip;

        Row(Component heading) {
            this(ItemStack.EMPTY, heading, () -> Component.empty(), null);
        }

        Row(ItemStack icon, Component label, Supplier<Component> hint, Component tooltip, AbstractWidget... buttons) {
            this.icon = icon;
            this.label = label;
            this.hint = hint;
            this.buttons = List.of(buttons);
            this.about = tooltip == null ? null : Component.empty().append(label.copy().withStyle(ChatFormatting.BOLD)).append("\n").append(tooltip);
            this.tooltip = tooltip == null ? null : Tooltip.create(tooltip);
        }

        @Override
        public void render(GuiGraphics g, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            if (buttons.isEmpty()) {
                int y = top + height - 11;
                g.drawString(font, label, left, y, NameCard.ACCENT);
                g.fill(left + font.width(label) + 6, y + 4, left + width - 4, y + 5, 0x50FFFFFF);
                return;
            }
            if (hovering || isFocused() && !minecraft.getLastInputType().isMouse()) {
                card.tell(about);
                g.fill(left - 2, top - 1, left + width - 2, top + height + 1, 0x20FFFFFF);
            }
            int x = left + width - 6;
            for (int i = buttons.size() - 1; i >= 0; i--) {
                AbstractWidget button = buttons.get(i);
                button.setTooltip(card.visible && card.fits() ? null : tooltip);
                x -= button.getWidth();
                button.setPosition(x, top + (height - 20) / 2);
                if (buttons.size() > 1) {
                    // These two do something at once; no other page opens.
                    button.render(g, mouseX, mouseY, partialTick);
                } else {
                    RowControls.render(g, button, NameCard.ACCENT, mouseX, mouseY, partialTick);
                }
                x -= 4;
            }
            g.renderItem(icon, left + 2, top + (height - 16) / 2);
            int room = x - left - 26;
            line(g, label, left + 24, top + 2, room, 0xFFFFFFFF);
            line(g, hint.get(), left + 24, top + 13, room, 0xFFA8A8A8);
        }

        private void line(GuiGraphics g, Component text, int x, int y, int room, int color) {
            Font f = font;
            if (f.width(text) <= room) {
                g.drawString(f, text, x, y, color);
            } else {
                g.drawString(f, f.plainSubstrByWidth(text.getString(), room - f.width("...")) + "...", x, y, color);
            }
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return buttons;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return buttons;
        }
    }
}
