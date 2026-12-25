/*
 *     Highly configurable PaperDoll mod. Forked from Extra Player Renderer.
 *     Copyright (C) 2024-2025  LucunJi(Original author), HappyRespawnanchor
 *
 *     This file is part of Ayame PaperDoll.
 *
 *     Ayame PaperDoll is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU Lesser General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Ayame PaperDoll is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU Lesser General Public License for more details.
 *
 *     You should have received a copy of the GNU Lesser General Public License
 *     along with Ayame PaperDoll.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.ayamemc.ayamepaperdoll.config;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
//? if >=26.2 {
import net.minecraft.client.gui.components.tabs.MenuTabBar;
//?}
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.narration.NarratableEntry;
//? if >=26.4 {
import net.minecraft.client.gui.navigation.ScreenRectangle;
//?}
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.10 {
import net.minecraft.client.input.KeyEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.ArrayUtils;
import org.ayamemc.ayamepaperdoll.AyamePaperDoll;
import org.ayamemc.ayamepaperdoll.config.model.ConfigOption;
import org.ayamemc.ayamepaperdoll.config.view.ListWidget;
import org.ayamemc.ayamepaperdoll.config.view.Tab;
import org.ayamemc.ayamepaperdoll.hud.PaperDollRenderer;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


public class ConfigScreen extends Screen {
    private static final int TAB_BUTTON_HEIGHT = 24;
    private static final int ENTRY_HEIGHT = 30;
    //? if <26.4 {
    /*private static final int LIST_WIDTH_OFFSET = -50;
    *///?}

    private final Screen lastScreen;

    private final PaperDollRenderer previewHud;
    private final TabManager tabManager;
    //? if <26.4 {
    /*private final List<ListWidget> listWidgets;
    *///?}
    private final List<? extends ConfigOption<?>> options;
    private Tab[] tabs;
    private TabNavigationBar tabNav;

    public ConfigScreen(Screen lastScreen, List<? extends ConfigOption<?>> options) {
        super(Component.nullToEmpty("Config Screen"));

        // 确保 lastScreen 是非 ConfigScreen 的实例
        while (lastScreen instanceof ConfigScreen configScreen) {
            lastScreen = configScreen.lastScreen;
        }

        this.lastScreen = lastScreen;
        this.previewHud = PaperDollRenderer.getInstance();
        this.tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);
        this.options = options;
        //? if <26.4 {
        /*this.listWidgets = new ArrayList<>();
        *///?}
    }

    @Override
    protected void init() {
        //? if >=26.4 {
        var builder = MenuTabBar.builder(this.tabManager, this.width);
        this.tabs = generateTabs(builder);
        this.tabNav = this.addRenderableWidget(builder.build());
        //?} else if >=26.2 {
        /*this.tabs = generateTabs();
        this.addRenderableWidget(this.tabNav = MenuTabBar
                .builder(this.tabManager, this.width)
                .addTabs(tabs).build());
        *///?} else {
        /*this.tabs = generateTabs();
        this.addRenderableWidget(this.tabNav = TabNavigationBar
                .builder(this.tabManager, this.width)
                .addTabs(tabs).build());
        *///?}

        int tabIdx = AyamePaperDoll.CONFIGS.lastConfigTabIdx.getValue();
        if (tabIdx < 0 || tabIdx >= tabs.length)
            AyamePaperDoll.CONFIGS.lastConfigTabIdx.setValue(tabIdx = 0); // will be saved when screen closes
        this.tabNav.selectTab(tabIdx, false);
        this.repositionElements();
    }

    //? if >=26.4 {
    private Tab[] generateTabs(MenuTabBar.Builder builder) {
    //?} else {
    /*private Tab[] generateTabs() {
    *///?}
        var tabs = new ArrayList<Tab>();
        var categoryLists = new HashMap<Identifier, ListWidget>();
        for (var option : options) {
            if (option.getCategory().equals(Configs.HIDDEN_CATEGORY)) continue;
            var configEntryOptional = ConfigWidgetRegistry.DEFAULT.getConfigEntry(option);
            if (configEntryOptional.isEmpty()) {
                AyamePaperDoll.LOGGER.error("Could not find widget for option {}", option.getId());
                continue;
            }

            var category = option.getCategory();
            if (!categoryLists.containsKey(category)) {
                //? if >=26.4 {
                var tab = new Tab();
                var list = new ListWidget(this.width, this.height - TAB_BUTTON_HEIGHT, TAB_BUTTON_HEIGHT, ENTRY_HEIGHT);
                tab.addChild(list);
                tabs.add(tab);
                categoryLists.put(category, list);
                builder.addTab(Component.translatable("config.%s.category.%s".formatted(category.getNamespace(), category.getPath())), tab);
                //?} else {
                /*var tab = new Tab(Component.translatable("config.%s.category.%s".formatted(category.getNamespace(), category.getPath())));
                var list = new ListWidget(this.width, this.height - TAB_BUTTON_HEIGHT, TAB_BUTTON_HEIGHT, ENTRY_HEIGHT);
                this.listWidgets.add(list);
                tab.addChild(list);
                tabs.add(tab);
                categoryLists.put(category, list);
                *///?}
            }
            categoryLists.get(category).addEntry(configEntryOptional.get());

            if (option.getId().equals(AyamePaperDoll.path("display_paperdoll"))) {
                categoryLists.get(category).addEntry(this.getPresetsConfigEntry());
            }
            if (option.getId().equals(AyamePaperDoll.path("display_paperdoll"))) {
                categoryLists.get(category).addEntry(this.getVisualConfigEditorLabelEntry());
            }
        }

        if (tabs.isEmpty()) {
            //? if >=26.4 {
            var tab = new Tab();
            tabs.add(tab);
            builder.addTab(Component.nullToEmpty(""), tab);
            //?} else {
            /*tabs.add(new Tab(Component.nullToEmpty("")));
            *///?}
        }
        return tabs.toArray(Tab[]::new);
    }

    @Override
    protected void repositionElements() {
        if (this.tabNav == null) return;

        //? if >=26.4 {
        this.tabNav.arrangeElements(this.width);
        tabManager.setTabArea(new ScreenRectangle(0, TAB_BUTTON_HEIGHT, this.width, this.height - TAB_BUTTON_HEIGHT));
        //?} else if >=26.2 {
        /*this.tabNav.arrangeElements(this.width);
        for (var listWidget : this.listWidgets) {
            listWidget.setSize(this.width, this.height - TAB_BUTTON_HEIGHT);
            listWidget.setRowWidth(this.width + LIST_WIDTH_OFFSET);
        }
        *///?} else if >=26.1 {
        /*this.tabNav.updateWidth(this.width);
        this.tabNav.arrangeElements();
        for (var listWidget : this.listWidgets) {
            listWidget.setSize(this.width, this.height - TAB_BUTTON_HEIGHT);
            listWidget.setRowWidth(this.width + LIST_WIDTH_OFFSET);
        }
        *///?} else {
        /*this.tabNav.setWidth(this.width);
        this.tabNav.arrangeElements();
        for (var listWidget : this.listWidgets) {
            listWidget.setSize(this.width, this.height - TAB_BUTTON_HEIGHT);
            listWidget.setRowWidth(this.width + LIST_WIDTH_OFFSET);
        }
        *///?}
    }

    @Override
    public void onClose() {
        // -1 will become 0 after validation
        AyamePaperDoll.CONFIGS.lastConfigTabIdx.setValue(ArrayUtils.indexOf(tabs, tabManager.getCurrentTab()));

        //? if >=26.2 {
        this.minecraft.gui.setScreen(lastScreen);
        //?} else {
        /*this.minecraft.setScreen(lastScreen);
        *///?}
        AyamePaperDoll.CONFIG_PERSISTENCE.save(AyamePaperDoll.CONFIGS.getOptions());
    }

    @Override
    //? if >=26.1 {
    protected void extractBlurredBackground(final GuiGraphicsExtractor graphics) {
        if (minecraft.level == null || !AyamePaperDoll.CONFIGS.disableConfigScreenBlur.getValue()) {
            super.extractBlurredBackground(graphics);
        }
    }
    //?} else if >=1.21.10 {
    /*protected void renderBlurredBackground(final GuiGraphics graphics) {
        if (minecraft.level == null || !AyamePaperDoll.CONFIGS.disableConfigScreenBlur.getValue()) {
            super.renderBlurredBackground(graphics);
        }
    }
    *///?} else if >=1.21.4 {
    /*protected void renderBlurredBackground() {
        if (minecraft.level == null || !AyamePaperDoll.CONFIGS.disableConfigScreenBlur.getValue()) {
            super.renderBlurredBackground();
        }
    }
    *///?} else {
    /*protected void renderBlurredBackground(float partialTick) {
        if (minecraft.level == null || !AyamePaperDoll.CONFIGS.disableConfigScreenBlur.getValue()) {
            super.renderBlurredBackground(partialTick);
        }
    }
    *///?}

    @Override
    //? if >=26.4 {
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        // only render when the screen is opened in game
        if (this.minecraft.level != null) {
            this.previewHud.extractPaperdoll(graphics);
        }
        super.extractRenderState(graphics);
    }
    //?} else if >=26.1 {
    /*public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        // only render when the screen is opened in game
        if (this.minecraft.level != null) {
            this.previewHud.extractPaperdoll(graphics, this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
            // put behind GUI
            graphics.pose().translate(0, 0);
        }
        super.extractRenderState(graphics, mouseX, mouseY, a);
    }
    *///?} else if >=1.21.10 {
    /*public void render(GuiGraphics graphics, int mouseX, int mouseY, float a) {
        // only render when the screen is opened in game
        if (this.minecraft.level != null) {
            this.previewHud.extractPaperdoll(graphics, this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
            // put behind GUI
            graphics.pose().translate(0, 0);
        }
        super.render(graphics, mouseX, mouseY, a);
    }
    *///?} else if >=1.21.4 {
    /*public void render(GuiGraphics graphics, int mouseX, int mouseY, float a) {
        // only render when the screen is opened in game
        if (this.minecraft.level != null) {
            this.previewHud.extractPaperdoll(graphics, this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
            // put behind GUI
            graphics.pose().translate(0, 0, 200);
        }
        super.render(graphics, mouseX, mouseY, a);
    }
    *///?} else {
    /*public void render(GuiGraphics graphics, int mouseX, int mouseY, float a) {
        // only render when the screen is opened in game
        if (this.minecraft.level != null) {
            this.previewHud.extractPaperdoll(graphics, this.minecraft.getTimer().getGameTimeDeltaPartialTick(true));
            // put behind GUI
            graphics.pose().translate(0, 0, 200);
        }
        super.render(graphics, mouseX, mouseY, a);
    }
    *///?}

    @Override
    public boolean isPauseScreen() {
        return AyamePaperDoll.CONFIGS.pauseGameOnConfigScreen.getValue();
    }

    @Override
    //? if >=1.21.10 {
    public boolean keyPressed(KeyEvent keyEvent) {
        if (AyamePaperDoll.OPEN_CONFIG_GUI.matches(keyEvent)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyEvent);
    }
    //?} else {
    /*public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (AyamePaperDoll.OPEN_CONFIG_GUI.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    *///?}

    private ListWidget.ListEntry getPresetsConfigEntry() {
        final int buttonWidth = 70, gap = 10, buttonHeight = 20, labelYOffset = 7;
        var presetLabel = new StringWidget(Component.translatable("config.%s.option.presets".formatted(AyamePaperDoll.MOD_ID)), this.minecraft.font);
        presetLabel.setTooltip(Tooltip.create(Component.translatable("config.%s.option.presets.desc".formatted(AyamePaperDoll.MOD_ID))));
        var topLeft = new ConfigWidgetRegistry.ConfigButton(buttonWidth, buttonHeight, getPresetText("top_left"), getPresetPressAction(AyamePaperDoll.CONFIGS.topLeft));
        var topRight = new ConfigWidgetRegistry.ConfigButton(buttonWidth, buttonHeight, getPresetText("top_right"), getPresetPressAction(AyamePaperDoll.CONFIGS.topRight));
        var bottomLeft = new ConfigWidgetRegistry.ConfigButton(buttonWidth, buttonHeight, getPresetText("bottom_left"), getPresetPressAction(AyamePaperDoll.CONFIGS.bottomLeft));
        var bottomRight = new ConfigWidgetRegistry.ConfigButton(buttonWidth, buttonHeight, getPresetText("bottom_right"), getPresetPressAction(AyamePaperDoll.CONFIGS.bottomRight));
        var children = List.of(presetLabel, topLeft, topRight, bottomLeft, bottomRight);
        return new ListWidget.ListEntry() {
            @Override
            public @NotNull List<? extends NarratableEntry> narratables() {
                return children;
            }

            @Override
            public @NotNull List<? extends GuiEventListener> children() {
                return children;
            }

            @Override
            //? if >=26.4 {
            public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
                presetLabel.setPosition(getContentX(), getContentY() + labelYOffset);
                topLeft.setPosition(getContentX() + getContentWidth() - buttonWidth * 4 - gap * 3, getContentY());
                topRight.setPosition(getContentX() + getContentWidth() - buttonWidth * 3 - gap * 2, getContentY());
                bottomLeft.setPosition(getContentX() + getContentWidth() - buttonWidth * 2 - gap, getContentY());
                bottomRight.setPosition(getContentX() + getContentWidth() - buttonWidth, getContentY());

                for (AbstractWidget child : children) child.extractRenderState(graphics);
            }
            //?} else if >=26.1 {
            /*public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
                presetLabel.setPosition(getContentX(), getContentY() + labelYOffset);
                topLeft.setPosition(getContentX() + getContentWidth() - buttonWidth * 4 - gap * 3, getContentY());
                topRight.setPosition(getContentX() + getContentWidth() - buttonWidth * 3 - gap * 2, getContentY());
                bottomLeft.setPosition(getContentX() + getContentWidth() - buttonWidth * 2 - gap, getContentY());
                bottomRight.setPosition(getContentX() + getContentWidth() - buttonWidth, getContentY());

                for (AbstractWidget child : children) child.extractRenderState(graphics, mouseX, mouseY, a);
            }
            *///?} else if >=1.21.10 {
            /*public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float a) {
                presetLabel.setPosition(getContentX(), getContentY() + labelYOffset);
                topLeft.setPosition(getContentX() + getContentWidth() - buttonWidth * 4 - gap * 3, getContentY());
                topRight.setPosition(getContentX() + getContentWidth() - buttonWidth * 3 - gap * 2, getContentY());
                bottomLeft.setPosition(getContentX() + getContentWidth() - buttonWidth * 2 - gap, getContentY());
                bottomRight.setPosition(getContentX() + getContentWidth() - buttonWidth, getContentY());

                for (AbstractWidget child : children) child.render(graphics, mouseX, mouseY, a);
            }
            *///?} else {
            /*public void render(GuiGraphics graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float a) {
                presetLabel.setPosition(x, y + labelYOffset);
                topLeft.setPosition(x + entryWidth - buttonWidth * 4 - gap * 3, y);
                topRight.setPosition(x + entryWidth - buttonWidth * 3 - gap * 2, y);
                bottomLeft.setPosition(x + entryWidth - buttonWidth * 2 - gap, y);
                bottomRight.setPosition(x + entryWidth - buttonWidth, y);

                for (AbstractWidget child : children) child.render(graphics, mouseX, mouseY, a);
            }
            *///?}
        };
    }

    private ListWidget.ListEntry getVisualConfigEditorLabelEntry() {
        final int buttonWidth = 140, buttonHeight = 20;

        var visualConfigEditorButton = new ConfigWidgetRegistry.ConfigButton(buttonWidth, buttonHeight, getButtonText("visual_config_editor"),
                //? if >=26.2 {
                (button) -> minecraft.gui.setScreen(new VisualConfigEditorScreen(this)));
                //?} else {
                /*(button) -> minecraft.setScreen(new VisualConfigEditorScreen(this)));
                *///?}
        if (minecraft.level == null) {
            visualConfigEditorButton.active = false;
            visualConfigEditorButton.setTooltip(Tooltip.create(Component.translatable("config.%s.option.visual_config_editor_not_available.desc".formatted(AyamePaperDoll.MOD_ID))));
        } else {
            visualConfigEditorButton.setTooltip(Tooltip.create(Component.translatable("config.%s.option.visual_config_editor.desc".formatted(AyamePaperDoll.MOD_ID))));
        }

        var children = List.of(visualConfigEditorButton);
        return new ListWidget.ListEntry() {
            @Override
            //? if >=26.4 {
            public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
                visualConfigEditorButton.setPosition((getContentX()+ getContentWidth() - buttonWidth) / 2, getContentY());

                for (AbstractWidget child : children) child.extractRenderState(graphics);
            }
            //?} else if >=26.1 {
            /*public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
                visualConfigEditorButton.setPosition((getContentX()+ getContentWidth() - buttonWidth) / 2, getContentY());

                for (AbstractWidget child : children) child.extractRenderState(graphics, mouseX, mouseY, a);
            }
            *///?} else if >=1.21.10 {
            /*public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float a) {
                visualConfigEditorButton.setPosition((getContentX()+ getContentWidth() - buttonWidth) / 2, getContentY());

                for (AbstractWidget child : children) child.render(graphics, mouseX, mouseY, a);
            }
            *///?} else {
            /*public void render(GuiGraphics graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean hovered, float a) {
                visualConfigEditorButton.setPosition((x + entryWidth - buttonWidth) / 2, y);

                for (AbstractWidget child : children) child.render(graphics, mouseX, mouseY, a);
            }
            *///?}

            @Override
            public @NotNull List<? extends NarratableEntry> narratables() {
                return children;
            }

            @Override
            public @NotNull List<? extends GuiEventListener> children() {
                return children;
            }
        };
    }

    private Component getPresetText(String text) {
        return Component.translatable("config.%s.presets.%s".formatted(AyamePaperDoll.MOD_ID, text));
    }

    @SuppressWarnings("SameParameterValue")
    private Component getButtonText(String text) {
        return Component.translatable("config.%s.button.%s".formatted(AyamePaperDoll.MOD_ID, text));
    }


    private Button.OnPress getPresetPressAction(Configs.Presets presets) {
        return ignored -> {
            presets.load();
            // clear everything and re-init, AVOID MEMORY LEAK
            int tabIdx = ArrayUtils.indexOf(tabs, tabManager.getCurrentTab());
            this.clearWidgets();
            //? if <26.4 {
            /*this.listWidgets.clear();
            *///?}
            this.init();
            this.tabNav.selectTab(tabIdx, false);
        };
    }
}
