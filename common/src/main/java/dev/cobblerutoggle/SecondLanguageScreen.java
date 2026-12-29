package dev.cobblerutoggle;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.Map;

/** The list of second languages, each with the name Charizard has there. A click chooses one and goes back. */
final class SecondLanguageScreen extends Screen {
    private static final String CHARIZARD = "cobblemon.species.charizard.name";

    private final SettingsScreen parent;
    /** The language of the game. */
    private final String game;
    private HeaderAndFooterLayout layout;
    private Languages list;

    SecondLanguageScreen(SettingsScreen parent, String game) {
        super(Component.translatable(CobbleRuToggle.MOD_ID + ".configuration.second"));
        this.parent = parent;
        this.game = game;
    }

    @Override
    protected void init() {
        layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);
        list = layout.addToContents(new Languages());
        layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, b -> onClose()).width(150).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
        if (list.getSelected() != null) {
            list.showSelected();
        }
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
        list.updateSize(width, layout);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    private final class Languages extends ObjectSelectionList<Choice> {
        Languages() {
            super(SecondLanguageScreen.this.minecraft, SecondLanguageScreen.this.width, layout.getContentHeight(), layout.getHeaderHeight(), 20);
            String now = SecondLanguage.of(game);
            for (Map.Entry<String, String> each : LangRepository.languagesWith(CHARIZARD).entrySet()) {
                String code = each.getKey();
                if (code.equals(game) || SecondLanguage.isEnglish(code) && SecondLanguage.isEnglish(game)) {
                    continue;
                }
                Choice choice = new Choice(code, each.getValue());
                addEntry(choice);
                if (code.equals(now)) {
                    setSelected(choice);
                }
            }
        }

        void showSelected() {
            centerScrollOn(getSelected());
        }

        @Override
        public int getRowWidth() {
            return Math.min(310, width - 24);
        }
    }

    private final class Choice extends ObjectSelectionList.Entry<Choice> {
        private final String code;
        private final Component title;
        private final String example;

        Choice(String code, String example) {
            this.code = code;
            this.title = SecondLanguage.fullTitle(code);
            this.example = example;
        }

        @Override
        public void render(GuiGraphics g, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            if (hovering) {
                g.fill(left - 2, top - 2, left + width - 2, top + height + 2, 0x20FFFFFF);
            }
            int y = top + (height - 8) / 2;
            g.drawString(font, title, left + 6, y, 0xFFFFFFFF);
            g.drawString(font, example, left + width - 10 - font.width(example), y, NameCard.ACCENT);
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            choose();
            return true;
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (CommonInputs.selected(key)) {
                choose();
                return true;
            }
            return false;
        }

        private void choose() {
            ToggleConfig.setSecond(code);
            onClose();
            parent.rebuild();
        }

        @Override
        public Component getNarration() {
            return Component.translatable("narrator.select", title);
        }
    }
}
