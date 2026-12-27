/*
 *     Highly configurable PaperDoll mod. Forked from Extra Player Renderer.
 *     Copyright (C) 2024-2026  LucunJi(Original author), HappyRespawnanchor, Kartonek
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

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.10 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.ayamemc.ayamepaperdoll.AyamePaperDoll;
import org.ayamemc.ayamepaperdoll.config.model.ConfigOption;
import org.ayamemc.ayamepaperdoll.config.model.SimpleNumericOption;
import org.ayamemc.ayamepaperdoll.config.model.SimpleOption;
import org.ayamemc.ayamepaperdoll.config.view.Canvas;
import org.ayamemc.ayamepaperdoll.config.view.Painter;
import org.ayamemc.ayamepaperdoll.config.view.Retextured;
import org.ayamemc.ayamepaperdoll.hud.PaperDollRenderer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.Predicate;

import static org.ayamemc.ayamepaperdoll.AyamePaperDoll.CONFIGS;

/**
 * Split-pane settings screen: a live preview of the paper doll on the left with drag-to-rotate,
 * corner presets, and the visual editor under it; and a searchable, scrolling list of grouped
 * settings on the right. Each row highlights on hover, supports full-row tooltips, marks modified
 * entries with a subtle accent bar and reset button, and greys out inactive rows with reasons.
 */
public class ConfigScreen extends Screen {
    private static final String KEY = "config.%s.screen.".formatted(AyamePaperDoll.MOD_ID);
    private static final int HEADER = 24;
    private static final int FOOTER = 30;
    private static final int ROW = 22;
    private static final int SECTION = 20;
    private static final int SCROLL_STEP = 22;
    private static final int NUMBER_BOX = 40;
    private static final int LINE = 0xFF5A5A5A;
    private static final int LINE_SOFT = 0x885A5A5A;
    private static final int LINE_HOVER = 0xFF909090;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GREY = 0xFFA0A0A0;
    private static final int DIM = 0xFF707070;
    private static final int GOLD = 0xFFFFD866;
    private static final int VALID = 0xFFE0E0E0;
    private static final int INVALID = 0xFFFF5555;
    private static final int ROW_HOVER = 0x1CFFFFFF;
    private static final int SECTION_BG = 0x40000000;
    private static final long RESET_ARM_TIMEOUT_NANOS = 4_000_000_000L;

    private final Screen lastScreen;
    private final List<? extends ConfigOption<?>> options;
    private final PaperDollRenderer previewHud = PaperDollRenderer.getInstance();

    private final List<Row> rows = new ArrayList<>();
    private final List<AbstractWidget> rowWidgets = new ArrayList<>();
    private String search = "";
    private boolean searchFocused;
    private boolean forceSearchFocus;
    private boolean rebuild;
    private int scroll;
    private int contentHeight;
    private boolean draggingBar;
    private boolean draggingPreview;
    private double grabOffset;

    private EditBox searchBox;
    private Button clearSearchButton;
    private Button resetLocationButton;
    private Button resetAllButton;
    private boolean armedResetAll;
    private long armedResetUntilNanos;
    private int listX;
    private int listWidth;
    private int listTop;
    private int listBottom;

    public ConfigScreen(Screen lastScreen, List<? extends ConfigOption<?>> options) {
        super(text("title"));

        while (lastScreen instanceof ConfigScreen configScreen) {
            lastScreen = configScreen.lastScreen;
        }

        this.lastScreen = lastScreen;
        this.options = options;
    }

    private static MutableComponent text(String key) {
        return Component.translatable(KEY + key);
    }

    private static final class Row {
        final String label;
        final String search;
        final int height;
        final boolean section;
        boolean labelled = true;
        BooleanSupplier enabled = () -> true;
        Tooltip enabledTooltip;
        Tooltip disabledTooltip;
        Boolean lastEnabled;
        BooleanSupplier changed = () -> false;
        Runnable refresh = () -> {
        };
        final List<AbstractWidget> widgets = new ArrayList<>();
        final List<Integer> offsets = new ArrayList<>();
        LabelArea labelArea;
        Button resetButton;
        int y;

        Row(String label, String search, int height, boolean section) {
            this.label = label;
            this.search = search;
            this.height = height;
            this.section = section;
        }

        Row when(BooleanSupplier condition, String why) {
            enabled = condition;
            disabledTooltip = Tooltip.create(text("why." + why));
            return this;
        }

        void add(AbstractWidget widget, int offset) {
            widgets.add(widget);
            offsets.add(offset);
        }
    }

    @Override
    protected void init() {
        listWidth = Math.max(214, Math.min(320, this.width / 2));
        listX = this.width - listWidth;
        listTop = HEADER + 24;
        listBottom = this.height - FOOTER;

        addPainter(this::paintBase);
        addPainter(this::paintPreview);
        addLeftButtons();

        int searchFullW = listWidth - 10;
        int searchClearW = 16;
        searchBox = new TextBox(listX + 5, HEADER + 4, search.isEmpty() ? searchFullW : searchFullW - searchClearW - 2, 16);
        searchBox.setHint(text("search").withStyle(ChatFormatting.DARK_GRAY));
        searchBox.setMaxLength(32);
        searchBox.setValue(search);
        searchBox.setResponder(value -> {
            if (value.equals(search)) return;
            search = value;
            scroll = 0;
            rebuild = true;
        });
        addRenderableWidget(searchBox);

        clearSearchButton = button(listX + listWidth - 5 - searchClearW, HEADER + 4, searchClearW, 16, Component.literal("×"), () -> {
            search = "";
            scroll = 0;
            forceSearchFocus = true;
            rebuild = true;
        });
        clearSearchButton.setTooltip(Tooltip.create(text("clear_search")));
        setWidgetVisible(clearSearchButton, !search.isEmpty());
        addRenderableWidget(clearSearchButton);

        if (searchFocused) {
            setFocused(searchBox);
            searchBox.setFocused(true);
        }

        int footerPad = 5;
        int footerGap = 6;
        int footerAvail = listWidth - footerPad * 2 - footerGap;
        int resetW = footerAvail / 2;
        int doneW = footerAvail - resetW;
        armedResetAll = false;
        resetAllButton = button(listX + footerPad, this.height - 25, resetW, text("reset_all"), this::handleResetAllClick);
        resetAllButton.setTooltip(Tooltip.create(text("reset_all.message")));
        addRenderableWidget(resetAllButton);
        addRenderableWidget(button(listX + footerPad + resetW + footerGap, this.height - 25, doneW, text("done"), this::onClose));

        addPainter(this::beginList);
        rows.clear();
        rowWidgets.clear();
        buildRows();
        placeRows();
        addPainter(this::endList);
        refresh();
    }

    private void addPainter(Consumer<Canvas> action) {
        //? if >=26.4 {
        renderables.add(new Painter(action));
        //?} else {
        /*addRenderableOnly(new Painter(action));
        *///?}
    }

    private void addLeftButtons() {
        int buttonWidth = Math.min(220, listX - 16);
        int x = (listX - buttonWidth) / 2;
        int moveY = this.height - FOOTER - 36;
        int half = (buttonWidth - 2) / 2;
        String[] keys = {"top_left", "top_right", "bottom_left", "bottom_right"};
        Configs.Presets[] presets = {CONFIGS.topLeft, CONFIGS.topRight, CONFIGS.bottomLeft, CONFIGS.bottomRight};
        Tooltip presetTip = Tooltip.create(Component.translatable("config.%s.option.presets.desc".formatted(AyamePaperDoll.MOD_ID)));
        for (int i = 0; i < presets.length; i++) {
            Configs.Presets preset = presets[i];
            Button button = button(x + (i % 2) * (half + 2), moveY - 46 + (i / 2) * 22, half,
                    Component.translatable("config.%s.presets.%s".formatted(AyamePaperDoll.MOD_ID, keys[i])), () -> {
                        preset.load();
                        refresh();
                    });
            button.setTooltip(presetTip);
            addRenderableWidget(button);
        }
        Button adjust = button(x, moveY, half, text("adjust_location"), this::openEditor);
        boolean inWorld = this.minecraft.level != null;
        adjust.active = inWorld;
        adjust.setTooltip(Tooltip.create(Component.translatable("config.%s.option.%s.desc".formatted(AyamePaperDoll.MOD_ID,
                inWorld ? "visual_config_editor" : "visual_config_editor_not_available"))));
        addRenderableWidget(adjust);

        resetLocationButton = button(x + half + 2, moveY, buttonWidth - half - 2, text("reset_location"), () -> {
            CONFIGS.resetPlacement();
            refresh();
        });
        resetLocationButton.setTooltip(Tooltip.create(text("reset_location.desc")));
        resetLocationButton.active = CONFIGS.isPlacementModified();
        addRenderableWidget(resetLocationButton);
    }

    private int[] previewBox() {
        return new int[]{8, HEADER + 16, listX - 8, this.height - FOOTER - 36 - 46 - 6};
    }

    private boolean inPreviewBox(double mouseX, double mouseY) {
        int[] box = previewBox();
        return mouseX >= box[0] && mouseX < box[2] && mouseY >= box[1] && mouseY < box[3];
    }

    private static Button button(int x, int y, int width, Component message, Runnable action) {
        return button(x, y, width, 20, message, action);
    }

    private static Button button(int x, int y, int width, int height, Component message, Runnable action) {
        var button = new ConfigWidgetRegistry.ConfigButton(width, height, message, pressed -> action.run());
        button.setX(x);
        button.setY(y);
        return button;
    }

    private void openEditor() {
        save();
        open(new VisualConfigEditorScreen(this));
    }

    private void handleResetAllClick() {
        if (!armedResetAll) {
            armedResetAll = true;
            armedResetUntilNanos = System.nanoTime() + RESET_ARM_TIMEOUT_NANOS;
            updateResetAllButton();
            return;
        }
        for (var option : options) {
            if (!option.getCategory().equals(Configs.HIDDEN_CATEGORY)) resetOption(option);
        }
        save();
        disarmResetAll();
        refresh();
    }

    private void disarmResetAll() {
        if (!armedResetAll) return;
        armedResetAll = false;
        updateResetAllButton();
    }

    private void updateResetAllButton() {
        if (resetAllButton == null) return;
        boolean hasModified = countModified() > 0;
        if (!hasModified) armedResetAll = false;
        resetAllButton.active = hasModified;
        resetAllButton.setMessage(armedResetAll
                ? text("reset_all.confirm").withStyle(ChatFormatting.RED)
                : text("reset_all"));
    }

    private boolean isOverResetAllButton(double mouseX, double mouseY) {
        return resetAllButton != null
                && mouseX >= resetAllButton.getX()
                && mouseX < resetAllButton.getX() + resetAllButton.getWidth()
                && mouseY >= resetAllButton.getY()
                && mouseY < resetAllButton.getY() + resetAllButton.getHeight();
    }

    private static <T> void resetOption(ConfigOption<T> option) {
        option.setValue(option.getDefaultValue());
    }

    private void buildRows() {
        BooleanSupplier locked = () -> CONFIGS.rotationMode.getValue() == Configs.RotationMode.LOCK;
        BooleanSupplier smoothLocked = () -> CONFIGS.rotationMode.getValue() == Configs.RotationMode.SMOOTH_LOCK;
        BooleanSupplier notUnlocked = () -> CONFIGS.rotationMode.getValue() != Configs.RotationMode.UNLOCK;
        BooleanSupplier manual = () -> CONFIGS.poseOffsetMethod.getValue() == Configs.PoseOffsetMethod.MANUAL;

        List<Row> all = new ArrayList<>();
        all.add(section("general"));
        all.add(toggle(CONFIGS.displayPaperDoll));
        all.add(cycle(CONFIGS.rotationMode));
        all.add(textField(CONFIGS.playerName));
        all.add(toggle(CONFIGS.spectatorAutoSwitch));

        all.add(section("position"));
        all.add(decimal(CONFIGS.offsetX, 0.01, ConfigScreen::plain));
        all.add(decimal(CONFIGS.offsetY, 0.01, ConfigScreen::plain));
        all.add(decimal(CONFIGS.size, 0.01, ConfigScreen::plain));
        all.add(toggle(CONFIGS.mirrored));

        all.add(section("model_rotation"));
        all.add(decimal(CONFIGS.rotationX, 0.5, ConfigScreen::degrees));
        all.add(decimal(CONFIGS.rotationY, 0.5, ConfigScreen::degrees));
        all.add(decimal(CONFIGS.rotationZ, 0.5, ConfigScreen::degrees));

        all.add(section("head_and_body"));
        all.add(decimal(CONFIGS.pitch, 0.5, ConfigScreen::degrees));
        all.add(decimal(CONFIGS.pitchRange, 0.5, ConfigScreen::degrees));
        all.add(decimal(CONFIGS.headYaw, 0.5, ConfigScreen::degrees).when(notUnlocked, "not_unlocked"));
        all.add(decimal(CONFIGS.headYawRange, 0.5, ConfigScreen::degrees).when(locked, "locked"));
        all.add(decimal(CONFIGS.bodyYaw, 0.5, ConfigScreen::degrees).when(notUnlocked, "not_unlocked"));
        all.add(decimal(CONFIGS.bodyYawRange, 0.5, ConfigScreen::degrees).when(locked, "locked"));
        all.add(decimal(CONFIGS.smoothLockSpeed, 0.5, ConfigScreen::speed).when(smoothLocked, "smooth_lock"));

        all.add(section("postures"));
        all.add(cycle(CONFIGS.poseOffsetMethod));
        all.add(decimal(CONFIGS.sneakOffsetY, 0.01, ConfigScreen::plain).when(manual, "manual"));
        all.add(decimal(CONFIGS.swimCrawlOffsetY, 0.01, ConfigScreen::plain).when(manual, "manual"));
        all.add(decimal(CONFIGS.elytraOffsetY, 0.01, ConfigScreen::plain).when(manual, "manual"));

        all.add(section("lighting"));
        all.add(toggle(CONFIGS.useWorldLight));
        all.add(integer(CONFIGS.worldLightMin).when(CONFIGS.useWorldLight::getValue, "world_light"));
        all.add(decimal(CONFIGS.lightDegree, 0.5, ConfigScreen::degrees));

        all.add(section("details"));
        all.add(toggle(CONFIGS.hurtFlash));
        all.add(toggle(CONFIGS.swingHands));
        all.add(cycle(CONFIGS.armorDisplay));
        all.add(toggle(CONFIGS.renderVehicle)
                .when(() -> CONFIGS.poseOffsetMethod.getValue() != Configs.PoseOffsetMethod.FORCE_STANDING, "standing"));
        all.add(textField(CONFIGS.vehicleBlacklist, 1024)
                .when(() -> CONFIGS.renderVehicle.getValue()
                        && CONFIGS.poseOffsetMethod.getValue() != Configs.PoseOffsetMethod.FORCE_STANDING, "render_vehicle"));

        all.add(section("when_to_show"));
        all.add(toggle(CONFIGS.visibleDuringActivity));
        all.add(toggle(CONFIGS.hideUnderDebug));
        all.add(toggle(CONFIGS.hideOnScreenOpen));
        all.add(toggle(CONFIGS.hideInThirdPerson));
        all.add(toggle(CONFIGS.autoHide));
        all.add(decimal(CONFIGS.autoHideDelay, 0.5, ConfigScreen::seconds).when(CONFIGS.autoHide::getValue, "auto_hide"));
        all.add(toggle(CONFIGS.visibilityAnimation));

        all.add(section("this_screen"));
        all.add(toggle(CONFIGS.pauseGameOnConfigScreen));
        all.add(toggle(CONFIGS.disableConfigScreenBlur));

        filter(all);
        for (Row row : rows) {
            if (row.labelArea != null) {
                addRenderableWidget(row.labelArea);
                rowWidgets.add(row.labelArea);
            }
            for (AbstractWidget widget : row.widgets) {
                addRenderableWidget(widget);
                rowWidgets.add(widget);
            }
            if (row.resetButton != null) {
                addRenderableWidget(row.resetButton);
                rowWidgets.add(row.resetButton);
            }
        }
    }

    private void filter(List<Row> all) {
        String query = search.trim().toLowerCase(Locale.ROOT);
        int y = 2;
        Row pendingSection = null;
        boolean sectionHit = false;
        for (Row row : all) {
            if (row.section) {
                pendingSection = row;
                sectionHit = !query.isEmpty() && row.search.contains(query);
                if (query.isEmpty()) {
                    row.y = y;
                    y += row.height;
                    rows.add(row);
                    pendingSection = null;
                }
                continue;
            }
            if (!query.isEmpty() && !sectionHit && !row.search.contains(query)) continue;
            if (pendingSection != null) {
                pendingSection.y = y;
                y += pendingSection.height;
                rows.add(pendingSection);
                pendingSection = null;
            }
            row.y = y;
            y += row.height;
            rows.add(row);
        }
        contentHeight = y + 4;
    }

    private int rowX() {
        return listX + 6;
    }

    private int rowWidth() {
        return listWidth - 19;
    }

    private int controlWidth() {
        return Math.min(124, rowWidth() / 2);
    }

    private int controlX() {
        return rowX() + rowWidth() - controlWidth() - 17;
    }

    private Row section(String key) {
        String title = text("section." + key).getString();
        return new Row(title, title.toLowerCase(Locale.ROOT), SECTION, true);
    }

    private Row row(ConfigOption<?> option, String extraSearch) {
        String label = option.getName().getString();
        String desc = option.getDescription().getString();
        Row row = new Row(label, (label + " " + desc + " " + extraSearch).toLowerCase(Locale.ROOT), ROW, false);
        Component tip = Component.empty()
                .append(option.getName().copy().withStyle(ChatFormatting.YELLOW))
                .append("\n")
                .append(option.getDescription());
        row.enabledTooltip = Tooltip.create(tip);
        int labelWidth = Math.max(10, controlX() - rowX() - 4);
        row.labelArea = new LabelArea(rowX(), 0, labelWidth, ROW);
        return row;
    }

    private void withReset(Row row, BooleanSupplier changed, Runnable reset) {
        row.changed = changed;
        Button button = button(rowX() + rowWidth() - 15, 0, 15, Component.empty(), () -> {
            reset.run();
            refresh();
        });
        button.setTooltip(Tooltip.create(text("reset_one")));
        row.resetButton = button;
    }

    private Row toggle(SimpleOption<Boolean> option) {
        Row row = row(option, "");
        Button button = button(controlX(), 0, controlWidth(), onOff(option.getValue()), () -> {
            option.setValue(!option.getValue());
            refresh();
        });
        row.add(button, 0);
        row.refresh = () -> button.setMessage(onOff(option.getValue()));
        withReset(row, () -> !option.isValueDefault(), () -> option.setValue(option.getDefaultValue()));
        return row;
    }

    private static Component onOff(boolean value) {
        String key = "config.%s.%s".formatted(AyamePaperDoll.MOD_ID, value ? "on" : "off");
        return Component.translatable(key).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private <E extends Enum<E>> Row cycle(SimpleOption<E> option) {
        E[] values = option.getType().getEnumConstants();
        Component[] names = new Component[values.length];
        StringBuilder searchable = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            names[i] = Component.translatable("config.%s.enum.%s.%s".formatted(
                    AyamePaperDoll.MOD_ID, option.getType().getSimpleName(), values[i].name()));
            searchable.append(names[i].getString()).append(' ');
        }
        Row row = row(option, searchable.toString());
        Button button = button(controlX(), 0, controlWidth(), names[option.getValue().ordinal()], () -> {
            option.setValue(values[(option.getValue().ordinal() + 1) % values.length]);
            refresh();
        });
        row.add(button, 0);
        row.refresh = () -> button.setMessage(names[option.getValue().ordinal()]);
        withReset(row, () -> !option.isValueDefault(), () -> option.setValue(option.getDefaultValue()));
        return row;
    }

    private Row textField(SimpleOption<String> option) {
        return textField(option, 64);
    }

    private Row textField(SimpleOption<String> option, int maxLength) {
        Row row = row(option, "");
        TextBox box = new TextBox(controlX(), 0, controlWidth(), 20);
        box.setMaxLength(maxLength);
        box.setValue(option.getValue());
        box.setResponder(option::setValue);
        row.add(box, 0);
        row.refresh = () -> {
            if (!box.isFocused() && !box.getValue().equals(option.getValue())) box.setValue(option.getValue());
        };
        withReset(row, () -> !option.isValueDefault(), () -> option.setValue(option.getDefaultValue()));
        return row;
    }

    private Row decimal(SimpleNumericOption<Double> option, double step, DoubleFunction<String> format) {
        return number(option, option.getMin(), option.getMax(), step, false, option::getValue, option::setValue, format);
    }

    private Row integer(SimpleNumericOption<Integer> option) {
        return number(option, option.getMin(), option.getMax(), 1, true,
                option::getValue, value -> option.setValue((int) Math.round(value)), value -> String.valueOf((int) value));
    }

    /** A slider with a box next to it to type an exact value in (#10). */
    private Row number(ConfigOption<?> option, double min, double max, double step, boolean whole,
                       DoubleSupplier get, DoubleConsumer set, DoubleFunction<String> format) {
        Row row = row(option, "");
        int sliderWidth = controlWidth() - NUMBER_BOX - 2;
        ValueSlider slider = new ValueSlider(controlX(), sliderWidth, 20, min, max, step, get, set, format);
        NumberBox box = new NumberBox(controlX() + sliderWidth + 2, NUMBER_BOX);
        box.listen(typed -> {
            try {
                double value = whole ? Integer.parseInt(typed.trim()) : Double.parseDouble(typed.trim());
                if (value < min || value > max) return false;
                set.accept(value);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }, () -> box.show(exact(get.getAsDouble())));
        box.show(exact(get.getAsDouble()));
        row.add(slider, 0);
        row.add(box, 0);
        row.refresh = () -> {
            slider.sync();
            if (!box.isFocused()) box.show(exact(get.getAsDouble()));
        };
        double fallback = ((Number) option.getDefaultValue()).doubleValue();
        withReset(row, () -> Math.abs(get.getAsDouble() - fallback) > 1e-6, () -> set.accept(fallback));
        return row;
    }

    private static String exact(double value) {
        return new BigDecimal(value).setScale(4, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private static String plain(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static String seconds(double value) {
        return String.format(Locale.ROOT, "%.1f s", value);
    }

    private static String degrees(double value) {
        return String.format(Locale.ROOT, "%.1f°", value);
    }

    private static String speed(double value) {
        return String.format(Locale.ROOT, "%.1f/s", value);
    }

    private int maxScroll() {
        return Math.max(0, contentHeight - (listBottom - listTop));
    }

    private int countModified() {
        int count = 0;
        for (var option : options) {
            if (!option.getCategory().equals(Configs.HIDDEN_CATEGORY) && !option.isValueDefault()) {
                count++;
            }
        }
        return count;
    }

    private void placeRows() {
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        for (Row row : rows) {
            int y = listTop + row.y - scroll;
            boolean inView = y + row.height > listTop && y < listBottom;
            if (row.labelArea != null) {
                int top = Math.max(listTop, y);
                int bottom = Math.min(listBottom, y + row.height);
                row.labelArea.setY(top);
                row.labelArea.setHeight(Math.max(0, bottom - top));
                setWidgetVisible(row.labelArea, bottom > top);
            }
            for (int i = 0; i < row.widgets.size(); i++) {
                AbstractWidget widget = row.widgets.get(i);
                widget.setY(y + row.offsets.get(i));
                setWidgetVisible(widget, inView && widget.getY() + widget.getHeight() > listTop && widget.getY() < listBottom);
            }
            if (row.resetButton != null) {
                row.resetButton.setY(y);
                setWidgetVisible(row.resetButton, inView && row.enabled.getAsBoolean() && row.changed.getAsBoolean());
            }
        }
    }

    private void refresh() {
        for (Row row : rows) {
            row.refresh.run();
            boolean enabled = row.enabled.getAsBoolean();
            if (row.lastEnabled == null || row.lastEnabled != enabled) {
                row.lastEnabled = enabled;
                Tooltip tip = enabled ? row.enabledTooltip : row.disabledTooltip;
                if (row.labelArea != null) {
                    row.labelArea.active = enabled;
                    row.labelArea.setTooltip(tip);
                }
                for (AbstractWidget widget : row.widgets) {
                    widget.active = enabled;
                    widget.setTooltip(tip);
                }
            }
        }
        if (resetLocationButton != null) {
            resetLocationButton.active = CONFIGS.isPlacementModified();
        }
        updateResetAllButton();
        placeRows();
    }

    @Override
    public void tick() {
        super.tick();
        if (armedResetAll && System.nanoTime() > armedResetUntilNanos) {
            disarmResetAll();
        }
        if (rebuild) {
            rebuild = false;
            searchFocused = forceSearchFocus || searchBox.isFocused();
            forceSearchFocus = false;
            rebuildWidgets();
        }
        refresh();
    }

    private boolean overList(double mouseX) {
        return mouseX >= listX && mouseX < listX + listWidth;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!overList(mouseX) || scrollY == 0) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        scroll -= (int) Math.round(scrollY * SCROLL_STEP);
        placeRows();
        return true;
    }

    private int barX() {
        return listX + listWidth - 7;
    }

    private int knobHeight() {
        int height = listBottom - listTop;
        return Math.max(16, height * height / Math.max(1, contentHeight));
    }

    private int knobY() {
        int travel = listBottom - listTop - knobHeight();
        return listTop + (maxScroll() == 0 ? 0 : travel * scroll / maxScroll());
    }

    private boolean overBar(double mouseX, double mouseY) {
        return maxScroll() > 0 && mouseX >= barX() && mouseX < listX + listWidth && mouseY >= listTop && mouseY < listBottom;
    }

    private boolean grabBar(double mouseX, double mouseY) {
        if (!overBar(mouseX, mouseY)) return false;
        int knob = knobY();
        draggingBar = true;
        setFocused(null);
        grabOffset = mouseY >= knob && mouseY < knob + knobHeight() ? mouseY - knob : knobHeight() / 2.0;
        dragBar(mouseY);
        return true;
    }

    private void dragBar(double mouseY) {
        double travel = listBottom - listTop - knobHeight();
        if (travel <= 0.0) return;
        scroll = (int) Math.round((mouseY - listTop - grabOffset) / travel * maxScroll());
        placeRows();
    }

    private boolean startPreviewDrag(double mouseX, double mouseY, int button) {
        if ((button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT)
                && inPreviewBox(mouseX, mouseY)
                && this.minecraft.level != null
                && CONFIGS.displayPaperDoll.getValue()) {
            draggingPreview = true;
            setFocused(null);
            return true;
        }
        return false;
    }

    private void dragPreview(double deltaX, double deltaY) {
        double rotY = Math.clamp(CONFIGS.rotationY.getValue() + deltaX * 0.8,
                CONFIGS.rotationY.getMin(), CONFIGS.rotationY.getMax());
        double rotX = Math.clamp(CONFIGS.rotationX.getValue() - deltaY * 0.5,
                CONFIGS.rotationX.getMin(), CONFIGS.rotationX.getMax());
        CONFIGS.rotationY.setValue(Math.round(rotY * 10.0) / 10.0);
        CONFIGS.rotationX.setValue(Math.round(rotX * 10.0) / 10.0);
        refresh();
    }

    private boolean dispatchClickAvoidingClippedRows(double mouseX, double mouseY, BooleanSupplier superCall) {
        // Prevent half-scrolled list widgets outside [listTop, listBottom) from stealing clicks on the search bar or footer.
        if (!overList(mouseX) || (mouseY >= listTop && mouseY < listBottom)) {
            return superCall.getAsBoolean();
        }
        boolean[] prev = new boolean[rowWidgets.size()];
        for (int i = 0; i < rowWidgets.size(); i++) {
            prev[i] = isWidgetVisible(rowWidgets.get(i));
            setWidgetVisible(rowWidgets.get(i), false);
        }
        try {
            return superCall.getAsBoolean();
        } finally {
            for (int i = 0; i < rowWidgets.size(); i++) {
                setWidgetVisible(rowWidgets.get(i), prev[i]);
            }
        }
    }

    //? if >=1.21.10 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (armedResetAll && !isOverResetAllButton(event.x(), event.y())) disarmResetAll();
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && grabBar(event.x(), event.y())) return true;
        if (startPreviewDrag(event.x(), event.y(), event.button())) return true;
        return dispatchClickAvoidingClippedRows(event.x(), event.y(), () -> super.mouseClicked(event, doubleClick));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (draggingBar) {
            dragBar(event.y());
            return true;
        }
        if (draggingPreview) {
            dragPreview(deltaX, deltaY);
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingBar = false;
        draggingPreview = false;
        return super.mouseReleased(event);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (armedResetAll && !isOverResetAllButton(mouseX, mouseY)) disarmResetAll();
        if (button == InputConstants.MOUSE_BUTTON_LEFT && grabBar(mouseX, mouseY)) return true;
        if (startPreviewDrag(mouseX, mouseY, button)) return true;
        return dispatchClickAvoidingClippedRows(mouseX, mouseY, () -> super.mouseClicked(mouseX, mouseY, button));
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingBar) {
            dragBar(mouseY);
            return true;
        }
        if (draggingPreview) {
            dragPreview(deltaX, deltaY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingBar = false;
        draggingPreview = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }
    *///?}

    private void paintPreview(Canvas canvas) {
        int[] box = previewBox();
        int w = box[2] - box[0], h = box[3] - box[1];
        canvas.text(text("preview").getString(), box[0], HEADER + 5, WHITE, true);
        String placement = Component.translatable(KEY + "placement", plain(CONFIGS.offsetX.getValue()),
                plain(CONFIGS.offsetY.getValue()), plain(CONFIGS.size.getValue())).getString();
        placement = canvas.trim(placement, listX - 16);
        int pillW = canvas.textWidth(placement) + 10;
        int pillX = (listX - pillW) / 2;
        int pillY = this.height - FOOTER - 14;
        canvas.rect(pillX, pillY, pillW, 12, 0x77000000);
        canvas.text(placement, pillX + 5, pillY + 2, GREY, true);
        if (w < 20 || h < 30) return;

        boolean hovered = draggingPreview || inPreviewBox(canvas.mouseX(), canvas.mouseY());
        int border = hovered ? LINE_HOVER : LINE;
        canvas.rect(box[0], box[1], w, h, hovered ? 0x73000000 : 0x66000000);
        canvas.rect(box[0], box[1], w, 1, border);
        canvas.rect(box[0], box[3] - 1, w, 1, border);
        canvas.rect(box[0], box[1], 1, h, border);
        canvas.rect(box[2] - 1, box[1], 1, h, border);

        // Subtle viewfinder corner accents matching VisualConfigEditorScreen
        int arm = 6;
        int corner = hovered ? WHITE : 0xB0FFFFFF;
        canvas.rect(box[0], box[1], arm, 1, corner);
        canvas.rect(box[0], box[1], 1, arm, corner);
        canvas.rect(box[2] - arm, box[1], arm, 1, corner);
        canvas.rect(box[2] - 1, box[1], 1, arm, corner);
        canvas.rect(box[0], box[3] - 1, arm, 1, corner);
        canvas.rect(box[0], box[3] - arm, 1, arm, corner);
        canvas.rect(box[2] - arm, box[3] - 1, arm, 1, corner);
        canvas.rect(box[2] - 1, box[3] - arm, 1, arm, corner);

        String note = this.minecraft.level == null ? text("note.no_world").getString()
                : !CONFIGS.displayPaperDoll.getValue() ? text("note.hidden").getString() : "";
        if (!note.isEmpty()) {
            note = canvas.trim(note, w - 8);
            canvas.text(note, box[0] + (w - canvas.textWidth(note)) / 2, box[1] + h / 2 - 4, GOLD, true);
            return;
        }

        double sizePx = Math.min((h - 18) / 2.1, (w - 14) / 1.3);
        double offsetX = CONFIGS.offsetX.getValue(), offsetY = CONFIGS.offsetY.getValue(), size = CONFIGS.size.getValue();
        CONFIGS.offsetX.setValue((box[0] + w / 2.0) / this.width);
        CONFIGS.offsetY.setValue((box[3] - 12) / (double) this.height);
        CONFIGS.size.setValue(sizePx / this.height);
        try {
            paintDoll(canvas, sizePx);
        } finally {
            CONFIGS.offsetX.setValue(offsetX);
            CONFIGS.offsetY.setValue(offsetY);
            CONFIGS.size.setValue(size);
        }

        String hint = canvas.trim(text("preview_hint").getString(), w - 10);
        canvas.text(hint, box[0] + (w - canvas.textWidth(hint)) / 2, box[3] - 10, hovered ? GREY : DIM, false);
    }

    private void paintDoll(Canvas canvas, double sizePx) {
        //? if >=26.4 {
        previewHud.extractPaperdoll(canvas.graphics());
        //?} else if >=1.21.4 {
        /*previewHud.extractPaperdoll(canvas.graphics(), this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true));
        *///?} else {
        /*previewHud.extractPaperdoll(canvas.graphics(), this.minecraft.getTimer().getGameTimeDeltaPartialTick(true));
        *///?}
        //? if <1.21.8 {
        /*float postZ = (float) Math.min(8000.0, Math.max(600.0, sizePx * 6.0));
        canvas.graphics().pose().translate(0, 0, postZ);
        *///?}
    }

    private void paintBase(Canvas canvas) {
        canvas.rect(listX, HEADER, listWidth, listBottom - HEADER, 0xAD000000);
        canvas.rect(listX, HEADER, 1, listBottom - HEADER, LINE_SOFT);
        canvas.rect(0, 0, this.width, HEADER, 0xC7000000);
        canvas.rect(0, this.height - FOOTER, this.width, FOOTER, 0xC7000000);
        canvas.rect(0, HEADER - 1, this.width, 1, LINE);
        canvas.rect(0, this.height - FOOTER, this.width, 1, LINE);
        String title = this.title.getString();
        canvas.text(title, (this.width - canvas.textWidth(title)) / 2, 8, WHITE, true);

        int modified = countModified();
        String status = modified > 0
                ? Component.translatable(KEY + "modified_count", modified).getString()
                : text("all_default").getString();
        status = canvas.trim(status, listX - 16);
        canvas.text(status, (listX - canvas.textWidth(status)) / 2, this.height - 19, modified > 0 ? GOLD : GREY, true);
    }

    private void beginList(Canvas canvas) {
        canvas.clip(listX, listTop, listX + listWidth, listBottom);
        int mx = canvas.mouseX(), my = canvas.mouseY();
        boolean mouseInViewport = mx >= listX && mx < barX() && my >= listTop && my < listBottom;
        for (Row row : rows) {
            int y = listTop + row.y - scroll;
            if (y + row.height <= listTop || y >= listBottom) continue;
            if (row.section) {
                canvas.rect(listX + 2, y + 2, listWidth - 10, row.height - 4, SECTION_BG);
                int textW = canvas.textWidth(row.label);
                int textX = rowX() + (rowWidth() - textW) / 2;
                int midY = y + row.height / 2;
                if (textX - 6 > rowX()) {
                    canvas.rect(rowX(), midY, textX - rowX() - 6, 1, LINE_SOFT);
                    int rightStart = textX + textW + 6;
                    canvas.rect(rightStart, midY, rowX() + rowWidth() - rightStart, 1, LINE_SOFT);
                }
                canvas.text(row.label, textX, y + 6, GOLD, true);
            } else if (row.labelled || !row.widgets.isEmpty()) {
                boolean enabled = row.enabled.getAsBoolean();
                if (mouseInViewport && my >= y && my < y + row.height) {
                    canvas.rect(listX + 2, y, listWidth - 10, row.height - 1, ROW_HOVER);
                }
                if (enabled && row.changed.getAsBoolean()) {
                    canvas.rect(listX + 2, y + 2, 2, row.height - 5, GOLD);
                }
                String label = canvas.trim(row.label, (row.labelled ? controlX() : rowX() + rowWidth()) - rowX() - 6);
                canvas.text(label, rowX() + 2, y + 6, enabled ? WHITE : DIM, true);
            }
        }
    }

    private void endList(Canvas canvas) {
        for (Row row : rows) {
            if (row.resetButton != null && isWidgetVisible(row.resetButton)) {
                resetIcon(canvas, row.resetButton.getX() + 3, row.resetButton.getY() + 6);
            }
        }
        canvas.endClip();
        if (rows.isEmpty()) {
            String none = text("no_results").getString();
            canvas.text(none, listX + (listWidth - canvas.textWidth(none)) / 2, listTop + 20, GREY, true);
        }
        if (scroll > 0) {
            for (int i = 0; i < 4; i++) canvas.rect(listX + 1, listTop + i, listWidth - 8, 1, (0x80 - i * 0x1E) << 24);
        }
        if (scroll < maxScroll()) {
            for (int i = 0; i < 4; i++) canvas.rect(listX + 1, listBottom - 1 - i, listWidth - 8, 1, (0x80 - i * 0x1E) << 24);
        }
        if (maxScroll() > 0) {
            int barX = barX();
            boolean barHot = draggingBar || overBar(canvas.mouseX(), canvas.mouseY());
            canvas.rect(barX, listTop, 6, listBottom - listTop, 0x66000000);
            canvas.rect(barX, knobY(), 6, knobHeight(), barHot ? 0xFFA0A0A0 : 0xFF707070);
            canvas.rect(barX, knobY(), 5, knobHeight() - 1, barHot ? 0xFFE6E6E6 : 0xFFB8B8B8);
        }
        if (armedResetAll && resetAllButton != null) {
            int bx = resetAllButton.getX();
            int by = resetAllButton.getY();
            int bw = resetAllButton.getWidth();
            int bh = resetAllButton.getHeight();
            canvas.rect(bx + 1, by + 1, bw - 2, bh - 2, 0x24FF3333);
            canvas.rect(bx, by, bw, 1, INVALID);
            canvas.rect(bx, by + bh - 1, bw, 1, INVALID);
            canvas.rect(bx, by, 1, bh, INVALID);
            canvas.rect(bx + bw - 1, by, 1, bh, INVALID);
        }
    }

    private static void resetIcon(Canvas canvas, int x, int y) {
        canvas.rect(x + 2, y, 5, 1, WHITE);
        canvas.rect(x + 1, y + 1, 1, 1, WHITE);
        canvas.rect(x + 7, y + 1, 1, 1, WHITE);
        canvas.rect(x, y + 2, 1, 4, WHITE);
        canvas.rect(x + 8, y + 2, 1, 2, WHITE);
        canvas.rect(x + 7, y + 4, 3, 1, WHITE);
        canvas.rect(x + 8, y + 5, 1, 1, WHITE);
        canvas.rect(x + 1, y + 6, 1, 1, WHITE);
        canvas.rect(x + 2, y + 7, 5, 1, WHITE);
    }

    private boolean keepWorldVisible() {
        return this.minecraft.level != null && CONFIGS.disableConfigScreenBlur.getValue();
    }

    //? if >=26.4 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        if (!keepWorldVisible()) super.extractBackground(graphics);
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (!keepWorldVisible()) super.extractBackground(graphics, mouseX, mouseY, delta);
    }
    *///?} else {
    /*@Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (!keepWorldVisible()) super.renderBackground(graphics, mouseX, mouseY, delta);
    }
    *///?}

    @Override
    public boolean isPauseScreen() {
        return CONFIGS.pauseGameOnConfigScreen.getValue();
    }

    private boolean typing() {
        return getFocused() instanceof EditBox;
    }

    //? if >=1.21.10 {
    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (AyamePaperDoll.OPEN_CONFIG_GUI.matches(keyEvent) && !typing()) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyEvent);
    }
    //?} else {
    /*@Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (AyamePaperDoll.OPEN_CONFIG_GUI.matches(keyCode, scanCode) && !typing()) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    *///?}

    private static void save() {
        AyamePaperDoll.CONFIG_PERSISTENCE.save(CONFIGS.getOptions());
    }

    //? if >=26.4 {
    private static boolean isWidgetVisible(AbstractWidget widget) {
        return widget.isVisible();
    }

    private static void setWidgetVisible(AbstractWidget widget, boolean visible) {
        widget.setVisible(visible);
    }
    //?} else {
    /*private static boolean isWidgetVisible(AbstractWidget widget) {
        return widget.visible;
    }

    private static void setWidgetVisible(AbstractWidget widget, boolean visible) {
        widget.visible = visible;
    }
    *///?}

    private static void open(Screen screen) {
        //? if >=26.2 {
        Minecraft.getInstance().gui.setScreen(screen);
        //?} else {
        /*Minecraft.getInstance().setScreen(screen);
        *///?}
    }

    @Override
    public void onClose() {
        open(lastScreen);
        save();
    }

    /**
     * Invisible hover region over each option's text label so tooltips appear across the whole row,
     * not only when hovering the control on the right. Never captures clicks or focus.
     */
    private static final class LabelArea extends AbstractWidget {
        LabelArea(int x, int y, int width, int height) {
            super(x, y, width, height, Component.empty());
        }

        //? if >=26.4 {
        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        }
        //?} else if >=26.1 {
        /*@Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        }
        *///?} else {
        /*@Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        }
        *///?}

        //? if >=1.21.10 {
        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            return false;
        }
        //?} else {
        /*@Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return false;
        }
        *///?}

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }

    private static class TextBox extends EditBox implements Retextured {
        TextBox(int x, int y, int width, int height) {
            super(Minecraft.getInstance().font, x, y, width, height, Component.empty());
        }

        @Override
        public Identifier retexture(Identifier oldTexture) {
            return AyamePaperDoll.path(oldTexture.getPath());
        }
    }

    /**
     * Box next to a slider to type an exact value in (#10). Values that don't parse or are out of range
     * turn red and aren't applied; leaving the box shows the option's value again.
     */
    private static final class NumberBox extends TextBox {
        private Predicate<String> apply = text -> false;
        private Runnable onUnfocus = () -> {
        };
        private boolean showing;

        NumberBox(int x, int width) {
            super(x, 0, width, 20);
            setMaxLength(12);
            setResponder(text -> {
                if (showing) return;
                setTextColor(apply.test(text) ? VALID : INVALID);
            });
        }

        void listen(Predicate<String> apply, Runnable onUnfocus) {
            this.apply = apply;
            this.onUnfocus = onUnfocus;
        }

        void show(String text) {
            if (!text.equals(getValue())) {
                showing = true;
                setValue(text);
                showing = false;
            }
            setTextColor(VALID);
        }

        @Override
        public void setFocused(boolean focused) {
            super.setFocused(focused);
            if (!focused) onUnfocus.run();
        }
    }

    private static final class ValueSlider extends AbstractSliderButton implements Retextured {
        private final double min;
        private final double max;
        private final double step;
        private final DoubleSupplier get;
        private final DoubleConsumer set;
        private final DoubleFunction<String> format;

        ValueSlider(int x, int width, int height, double min, double max, double step, DoubleSupplier get,
                    DoubleConsumer set, DoubleFunction<String> format) {
            super(x, 0, width, height, Component.empty(), (Math.max(min, Math.min(max, get.getAsDouble())) - min) / (max - min));
            this.min = min;
            this.max = max;
            this.step = step;
            this.get = get;
            this.set = set;
            this.format = format;
            updateMessage();
        }

        void sync() {
            this.value = (Math.max(min, Math.min(max, get.getAsDouble())) - min) / (max - min);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(format.apply(get.getAsDouble())));
        }

        @Override
        protected void applyValue() {
            double raw = min + this.value * (max - min);
            double snapped = Math.round(raw / step) * step;
            set.accept(Math.max(min, Math.min(max, Math.round(snapped * 10000.0) / 10000.0)));
        }

        @Override
        public Identifier retexture(Identifier oldTexture) {
            return AyamePaperDoll.path(oldTexture.getPath());
        }
    }
}
