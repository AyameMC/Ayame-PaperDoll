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

//? if >=26.3 {
import com.mojang.blaze3d.platform.InputConstants;
//?} else {
/*import org.lwjgl.glfw.GLFW;
*///?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.10 {
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import org.ayamemc.ayamepaperdoll.AyamePaperDoll;
import org.ayamemc.ayamepaperdoll.config.view.Canvas;
import org.ayamemc.ayamepaperdoll.hud.PaperDollRenderer;

import java.util.Locale;

import static org.ayamemc.ayamepaperdoll.AyamePaperDoll.CONFIGS;

public class VisualConfigEditorScreen extends Screen {
    private static final String KEY_PREFIX = "config.%s.editor.".formatted(AyamePaperDoll.MOD_ID);

    private static final int GUIDE_LINE = 0x48_FFFFFF;
    private static final int BORDER_MARGIN = 10;

    private static final int FRAME_IDLE = 0x78_FFFFFF;
    private static final int FRAME_HOVERED = 0xE6_FFFFFF;
    private static final int FRAME_MOVE = 0xFF_FFD866;
    private static final int FRAME_ROTATE = 0xFF_7DD3FC;

    private static final int FILL_HOVER = 0x18_FFFFFF;
    private static final int FILL_MOVE = 0x22_FFD866;
    private static final int FILL_ROTATE = 0x20_7DD3FC;

    private static final int HANDLE_IDLE = 0xFF_FFFFFF;
    private static final int HANDLE_ACTIVE = 0xFF_FFD866;
    private static final int HANDLE_OUTLINE = 0xA0_000000;

    private static final int BAR_BG = 0xD4_121318;
    private static final int BAR_BORDER = 0x66_FFFFFF;
    private static final int KEYCAP_BG = 0xFF_2A2D36;
    private static final int KEYCAP_BG_ACTIVE = 0xFF_42381E;
    private static final int KEYCAP_BG_ROTATE = 0xFF_1B3342;
    private static final int KEYCAP_BORDER = 0x99_A0A8B8;
    private static final int KEYCAP_TEXT = 0xFF_F2F4F8;
    private static final int LABEL_TEXT = 0xFF_C8CDD6;
    private static final int LABEL_ACTIVE = 0xFF_FFFFFF;
    private static final int DIVIDER_COLOR = 0x3A_FFFFFF;

    private static final double BOX_HALF_W = 0.6;
    private static final double BOX_TOP = 2.0;
    private static final double BOX_BOTTOM = 0.1;
    private static final double BOX_W_FACTOR = BOX_HALF_W * 2.0;
    private static final double BOX_H_FACTOR = BOX_TOP + BOX_BOTTOM;
    private static final double MIN_DRAG_SIZE = 0.03;
    private static final long SCROLL_HIGHLIGHT_MS = 450L;

    private enum DragMode {
        NONE, MOVE, RESIZE, ROTATE
    }

    private enum Corner {
        NONE(0, 0),
        TOP_LEFT(-1, -1),
        TOP_RIGHT(1, -1),
        BOTTOM_LEFT(-1, 1),
        BOTTOM_RIGHT(1, 1);

        final int signX;
        final int signY;

        Corner(int signX, int signY) {
            this.signX = signX;
            this.signY = signY;
        }
    }

    private record FrameBox(
            int x0, int y0, int x1, int y1,
            double rawLeft, double rawTop, double rawRight, double rawBottom
    ) {
        int width() {
            return x1 - x0;
        }

        int height() {
            return y1 - y0;
        }

        boolean contains(double mx, double my) {
            return mx >= x0 && mx <= x1 && my >= y0 && my <= y1;
        }
    }

    private record HintItem(String key, String action, int accent) {
    }

    private final Screen lastScreen;
    private final PaperDollRenderer paperDollRenderer = PaperDollRenderer.getInstance();

    private DragMode dragMode = DragMode.NONE;
    private Corner activeCorner = Corner.NONE;
    private double grabOffsetX;
    private double grabOffsetY;
    private double resizeAnchorX;
    private double resizeAnchorY;
    private double resizeCornerGrabDx;
    private double resizeCornerGrabDy;
    private long lastScrollTimeMs;
    private int lastHintBarLeft;
    private int lastHintBarRight;
    private int lastHintBarBottom;

    protected VisualConfigEditorScreen(Screen lastScreen) {
        super(Component.empty());
        this.lastScreen = lastScreen;
    }

    private static String tr(String suffix) {
        return Component.translatable(KEY_PREFIX + suffix).getString();
    }

    @Override
    //? if >=26.4 {
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX(), mouseY = graphics.mouseY();
    //?} else if >=26.1 {
    /*public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
    *///?} else {
    /*public void render(GuiGraphics graphics, int mouseX, int mouseY, float a) {
    *///?}
        //? if >=26.1 {
        graphics.horizontalLine(0, width, (height / 2) - 1, GUIDE_LINE);
        graphics.verticalLine((width / 2), -1, height, GUIDE_LINE);
        graphics.horizontalLine(0, width, (height - BORDER_MARGIN), GUIDE_LINE);
        graphics.horizontalLine(0, width, BORDER_MARGIN, GUIDE_LINE);
        graphics.verticalLine((width - BORDER_MARGIN), -1, height, GUIDE_LINE);
        graphics.verticalLine(BORDER_MARGIN, -1, height, GUIDE_LINE);
        //?} else {
        /*graphics.hLine(0, width, (height / 2) - 1, GUIDE_LINE);
        graphics.vLine((width / 2), -1, height, GUIDE_LINE);
        graphics.hLine(0, width, (height - BORDER_MARGIN), GUIDE_LINE);
        graphics.hLine(0, width, BORDER_MARGIN, GUIDE_LINE);
        graphics.vLine((width - BORDER_MARGIN), -1, height, GUIDE_LINE);
        graphics.vLine(BORDER_MARGIN, -1, height, GUIDE_LINE);
        *///?}

        //? if >=26.4 {
        paperDollRenderer.extractPaperdoll(graphics);
        //?} else {
        /*paperDollRenderer.extractPaperdoll(graphics, a);
        *///?}

        Canvas canvas = new Canvas(graphics, mouseX, mouseY);
        FrameBox box = computeFrame();
        Corner hoveredCorner = dragMode == DragMode.RESIZE ? activeCorner
                : (dragMode == DragMode.NONE ? hitCorner(box, mouseX, mouseY) : Corner.NONE);
        boolean hoveredBox = dragMode == DragMode.NONE && hoveredCorner == Corner.NONE && box.contains(mouseX, mouseY);

        paintHintBar(canvas, hoveredCorner, hoveredBox);
        paintFrame(canvas, box, hoveredCorner, hoveredBox);
    }

    private FrameBox computeFrame() {
        double sizePx = CONFIGS.size.getValue() * height;
        double feetX = CONFIGS.offsetX.getValue() * width;
        double feetY = CONFIGS.offsetY.getValue() * height;
        double rawLeft = feetX - BOX_HALF_W * sizePx;
        double rawRight = feetX + BOX_HALF_W * sizePx;
        double rawTop = feetY - BOX_TOP * sizePx;
        double rawBottom = feetY + BOX_BOTTOM * sizePx;

        int x0 = (int) Math.floor(rawLeft);
        int x1 = (int) Math.ceil(rawRight);
        int y0 = (int) Math.floor(rawTop);
        int y1 = (int) Math.ceil(rawBottom);

        // Clamp to screen bounds while ensuring a minimum grabbable area even if tiny/off-screen.
        int minSpan = 20;
        x0 = Math.clamp(x0, 2, Math.max(2, width - 2));
        x1 = Math.clamp(x1, 2, Math.max(2, width - 2));
        y0 = Math.clamp(y0, 2, Math.max(2, height - 2));
        y1 = Math.clamp(y1, 2, Math.max(2, height - 2));

        if (x1 - x0 < minSpan) {
            int cx = Math.clamp((int) Math.round(feetX), minSpan / 2 + 2, Math.max(minSpan / 2 + 2, width - minSpan / 2 - 2));
            x0 = Math.max(2, cx - minSpan / 2);
            x1 = Math.min(width - 2, x0 + minSpan);
        }
        if (y1 - y0 < minSpan) {
            int cy = Math.clamp((int) Math.round(feetY - 0.95 * sizePx), minSpan / 2 + 2, Math.max(minSpan / 2 + 2, height - minSpan / 2 - 2));
            y0 = Math.max(2, cy - minSpan / 2);
            y1 = Math.min(height - 2, y0 + minSpan);
        }
        return new FrameBox(x0, y0, x1, y1, rawLeft, rawTop, rawRight, rawBottom);
    }

    private Corner hitCorner(FrameBox box, double mx, double my) {
        int hit = Math.max(5, Math.min(8, Math.min(box.width(), box.height()) / 4));
        Corner best = Corner.NONE;
        double bestDistSq = Double.MAX_VALUE;
        Corner[] corners = {Corner.TOP_LEFT, Corner.TOP_RIGHT, Corner.BOTTOM_LEFT, Corner.BOTTOM_RIGHT};
        int[] xs = {box.x0(), box.x1(), box.x0(), box.x1()};
        int[] ys = {box.y0(), box.y0(), box.y1(), box.y1()};
        for (int i = 0; i < corners.length; i++) {
            double dx = mx - xs[i];
            double dy = my - ys[i];
            if (Math.abs(dx) <= hit && Math.abs(dy) <= hit) {
                double distSq = dx * dx + dy * dy;
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    best = corners[i];
                }
            }
        }
        return best;
    }

    /**
     * Renders a centered keycap-badge toolbar below the top margin line so each control is
     * scannable at a glance and highlights dynamically with the active/hovered interaction.
     */
    private void paintHintBar(Canvas canvas, Corner hoveredCorner, boolean hoveredBox) {
        boolean scrollActive = System.currentTimeMillis() - lastScrollTimeMs < SCROLL_HIGHLIGHT_MS;
        int moveAccent = (dragMode == DragMode.MOVE || hoveredBox) ? FRAME_MOVE : 0;
        int resizeAccent = (dragMode == DragMode.RESIZE || hoveredCorner != Corner.NONE) ? FRAME_MOVE : 0;
        int rotateAccent = dragMode == DragMode.ROTATE ? FRAME_ROTATE : 0;
        int scrollAccent = scrollActive ? FRAME_MOVE : 0;

        HintItem[] items = {
                new HintItem(tr("key.lmb_box"), tr("action.move"), moveAccent),
                new HintItem(tr("key.lmb_corner"), tr("action.resize"), resizeAccent),
                new HintItem(tr("key.rmb_box"), tr("action.rotate"), rotateAccent),
                new HintItem(tr("key.scroll"), tr("action.zoom"), scrollAccent),
                new HintItem("ESC", tr("action.back"), 0)
        };

        int itemGap = 10;
        int keyPadX = 4;
        int keyToLabel = 4;
        int barPadX = 8;
        int barH = 20;

        int[] itemWidths = new int[items.length];
        int totalW = barPadX * 2;
        for (int i = 0; i < items.length; i++) {
            int keyW = canvas.textWidth(items[i].key()) + keyPadX * 2;
            int labelW = canvas.textWidth(items[i].action());
            itemWidths[i] = keyW + keyToLabel + labelW;
            totalW += itemWidths[i];
            if (i > 0) totalW += itemGap;
        }

        int maxSingleRowW = Math.max(120, this.width - BORDER_MARGIN * 2 - 8);
        int barY = BORDER_MARGIN + 6;

        if (totalW <= maxSingleRowW) {
            int barX = (this.width - totalW) / 2;
            drawPanel(canvas, barX, barY, totalW, barH);
            drawHintRow(canvas, items, itemWidths, 0, items.length, barX + barPadX, barY, barH, keyPadX, keyToLabel, itemGap);
            lastHintBarLeft = barX;
            lastHintBarRight = barX + totalW;
            lastHintBarBottom = barY + barH;
        } else {
            // Wrap cleanly into two centered rows on narrow GUI scales.
            int split = 3;
            int row1W = rowWidth(itemWidths, 0, split, barPadX, itemGap);
            int row2W = rowWidth(itemWidths, split, items.length, barPadX, itemGap);
            int panelW = Math.min(maxSingleRowW, Math.max(row1W, row2W));
            int panelH = barH * 2 - 2;
            int barX = (this.width - panelW) / 2;
            drawPanel(canvas, barX, barY, panelW, panelH);
            drawHintRow(canvas, items, itemWidths, 0, split, barX + (panelW - row1W) / 2 + barPadX, barY, barH, keyPadX, keyToLabel, itemGap);
            drawHintRow(canvas, items, itemWidths, split, items.length, barX + (panelW - row2W) / 2 + barPadX, barY + barH - 2, barH, keyPadX, keyToLabel, itemGap);
            lastHintBarLeft = barX;
            lastHintBarRight = barX + panelW;
            lastHintBarBottom = barY + panelH;
        }
    }

    private static int rowWidth(int[] itemWidths, int from, int to, int barPadX, int itemGap) {
        int w = barPadX * 2;
        for (int i = from; i < to; i++) {
            w += itemWidths[i];
            if (i > from) w += itemGap;
        }
        return w;
    }

    private static void drawPanel(Canvas canvas, int x, int y, int w, int h) {
        canvas.rect(x, y, w, h, BAR_BG);
        canvas.rect(x, y, w, 1, BAR_BORDER);
        canvas.rect(x, y + h - 1, w, 1, BAR_BORDER);
        canvas.rect(x, y, 1, h, BAR_BORDER);
        canvas.rect(x + w - 1, y, 1, h, BAR_BORDER);
    }

    private static void drawHintRow(Canvas canvas, HintItem[] items, int[] itemWidths, int from, int to,
                                    int startX, int rowY, int rowH, int keyPadX, int keyToLabel, int itemGap) {
        int x = startX;
        int keyH = 12;
        int keyY = rowY + (rowH - keyH) / 2;
        int textY = keyY + 2;
        for (int i = from; i < to; i++) {
            if (i > from) {
                int divX = x - itemGap / 2;
                canvas.rect(divX, rowY + 5, 1, rowH - 10, DIVIDER_COLOR);
            }
            HintItem item = items[i];
            boolean active = item.accent() != 0;
            int keyW = canvas.textWidth(item.key()) + keyPadX * 2;

            int capBg = !active ? KEYCAP_BG : (item.accent() == FRAME_ROTATE ? KEYCAP_BG_ROTATE : KEYCAP_BG_ACTIVE);
            int capBorder = active ? item.accent() : KEYCAP_BORDER;
            int capText = active ? item.accent() : KEYCAP_TEXT;

            // Keycap badge with subtle 3D bottom lip
            canvas.rect(x, keyY, keyW, keyH, capBg);
            canvas.rect(x, keyY, keyW, 1, capBorder);
            canvas.rect(x, keyY + keyH - 1, keyW, 1, capBorder);
            canvas.rect(x, keyY, 1, keyH, capBorder);
            canvas.rect(x + keyW - 1, keyY, 1, keyH, capBorder);
            canvas.text(item.key(), x + keyPadX, textY, capText, true);

            canvas.text(item.action(), x + keyW + keyToLabel, textY, active ? LABEL_ACTIVE : LABEL_TEXT, true);
            x += itemWidths[i] + itemGap;
        }
    }

    /**
     * Frames the doll with interactive corner resize handles, hover feedback, and a placement pill.
     */
    private void paintFrame(Canvas canvas, FrameBox box, Corner hoveredCorner, boolean hoveredBox) {
        int x0 = box.x0(), y0 = box.y0(), x1 = box.x1(), y1 = box.y1();
        int w = box.width(), h = box.height();

        int fill = switch (dragMode) {
            case MOVE -> FILL_MOVE;
            case ROTATE -> FILL_ROTATE;
            default -> hoveredBox ? FILL_HOVER : 0;
        };
        if (fill != 0) {
            canvas.rect(x0 + 1, y0 + 1, w - 2, h - 2, fill);
        }

        int edge = switch (dragMode) {
            case MOVE, RESIZE -> FRAME_MOVE;
            case ROTATE -> FRAME_ROTATE;
            case NONE -> (hoveredBox || hoveredCorner != Corner.NONE) ? FRAME_HOVERED : FRAME_IDLE;
        };
        canvas.rect(x0, y0, w, 1, edge);
        canvas.rect(x0, y1 - 1, w, 1, edge);
        canvas.rect(x0, y0, 1, h, edge);
        canvas.rect(x1 - 1, y0, 1, h, edge);

        // Four interactive corner resize handles (L-bracket + grab knob)
        int arm = Math.max(4, Math.min(10, Math.min(w, h) / 4));
        drawCornerHandle(canvas, x0, y0, 1, 1, arm, hoveredCorner == Corner.TOP_LEFT);
        drawCornerHandle(canvas, x1 - 1, y0, -1, 1, arm, hoveredCorner == Corner.TOP_RIGHT);
        drawCornerHandle(canvas, x0, y1 - 1, 1, -1, arm, hoveredCorner == Corner.BOTTOM_LEFT);
        drawCornerHandle(canvas, x1 - 1, y1 - 1, -1, -1, arm, hoveredCorner == Corner.BOTTOM_RIGHT);

        // Placement (and rotation while rotating) readout pill
        String label = dragMode == DragMode.ROTATE
                ? Component.translatable(KEY_PREFIX + "placement_rotate",
                        format(CONFIGS.offsetX.getValue()),
                        format(CONFIGS.offsetY.getValue()),
                        format(CONFIGS.size.getValue()),
                        String.format(Locale.ROOT, "%.0f°", CONFIGS.rotationY.getValue())).getString()
                : Component.translatable("config.%s.screen.placement".formatted(AyamePaperDoll.MOD_ID),
                        format(CONFIGS.offsetX.getValue()),
                        format(CONFIGS.offsetY.getValue()),
                        format(CONFIGS.size.getValue())).getString();
        int labelW = canvas.textWidth(label) + 10;
        int labelH = 14;
        int labelX = Math.max(2, Math.min(x0, width - labelW - 2));
        int aboveY = y0 - labelH - 4;
        boolean collidesHint = aboveY < lastHintBarBottom + 4
                && labelX < lastHintBarRight + 4
                && labelX + labelW > lastHintBarLeft - 4;
        int labelY = (aboveY >= 2 && !collidesHint) ? aboveY : Math.min(y1 + 4, height - labelH - 2);
        drawPanel(canvas, labelX, labelY, labelW, labelH);
        canvas.text(label, labelX + 5, labelY + 3, 0xFFFFFFFF, true);
    }

    private static void drawCornerHandle(Canvas canvas, int cx, int cy, int dirX, int dirY, int arm, boolean active) {
        int color = active ? HANDLE_ACTIVE : HANDLE_IDLE;
        int hx = dirX > 0 ? cx - 1 : cx - arm + 2;
        int vy = dirY > 0 ? cy - 1 : cy - arm + 2;

        // Subtle dark halo behind brackets so handles stay visible over bright backgrounds
        canvas.rect(hx - 1, cy - 2, arm + 2, 4, HANDLE_OUTLINE);
        canvas.rect(cx - 2, vy - 1, 4, arm + 2, HANDLE_OUTLINE);

        // L-shaped bracket
        canvas.rect(hx, cy - 1, arm, 2, color);
        canvas.rect(cx - 1, vy, 2, arm, color);

        // Grab square at the corner vertex (expands on hover/drag to signal interactivity)
        int r = active ? 3 : 2;
        canvas.rect(cx - r - 1, cy - r - 1, r * 2 + 2, r * 2 + 2, HANDLE_OUTLINE);
        canvas.rect(cx - r, cy - r, r * 2, r * 2, color);
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    @Override
    public void onClose() {
        dragMode = DragMode.NONE;
        activeCorner = Corner.NONE;
        AyamePaperDoll.CONFIG_PERSISTENCE.save(CONFIGS.getOptions());
        // Preserve the existing ConfigScreen instance (search query & scroll position);
        // Minecraft re-invokes init() when re-opening it, which refreshes all widget values.
        //? if >=26.2 {
        this.minecraft.gui.setScreen(lastScreen);
        //?} else {
        /*this.minecraft.setScreen(lastScreen);
        *///?}
    }

    private static boolean isLeftButton(int button) {
        //? if >=26.3 {
        return button == InputConstants.MOUSE_BUTTON_LEFT;
        //?} else {
        /*return button == GLFW.GLFW_MOUSE_BUTTON_LEFT;
        *///?}
    }

    private static boolean isRightButton(int button) {
        //? if >=26.3 {
        return button == InputConstants.MOUSE_BUTTON_RIGHT;
        //?} else {
        /*return button == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
        *///?}
    }

    private boolean handleMousePressed(double mouseX, double mouseY, int button) {
        FrameBox box = computeFrame();
        if (isLeftButton(button)) {
            Corner corner = hitCorner(box, mouseX, mouseY);
            if (corner != Corner.NONE) {
                dragMode = DragMode.RESIZE;
                activeCorner = corner;
                // Anchor the opposite corner in unclamped pixel space so resizing feels 1:1 and never drifts.
                resizeAnchorX = corner.signX > 0 ? box.rawLeft() : box.rawRight();
                resizeAnchorY = corner.signY > 0 ? box.rawTop() : box.rawBottom();
                double grabbedX = corner.signX > 0 ? box.rawRight() : box.rawLeft();
                double grabbedY = corner.signY > 0 ? box.rawBottom() : box.rawTop();
                resizeCornerGrabDx = grabbedX - mouseX;
                resizeCornerGrabDy = grabbedY - mouseY;
                return true;
            }
            if (box.contains(mouseX, mouseY)) {
                dragMode = DragMode.MOVE;
                activeCorner = Corner.NONE;
                grabOffsetX = mouseX - CONFIGS.offsetX.getValue() * this.width;
                grabOffsetY = mouseY - CONFIGS.offsetY.getValue() * this.height;
                return true;
            }
            return false;
        }
        if (isRightButton(button) && box.contains(mouseX, mouseY)) {
            dragMode = DragMode.ROTATE;
            activeCorner = Corner.NONE;
            return true;
        }
        return false;
    }

    private boolean handleMouseDragged(double mouseX, double mouseY, double deltaX) {
        if (dragMode == DragMode.MOVE) {
            if (this.width > 0 && this.height > 0) {
                double newOffsetX = Math.clamp((mouseX - grabOffsetX) / this.width,
                        CONFIGS.offsetX.getMin(), CONFIGS.offsetX.getMax());
                double newOffsetY = Math.clamp((mouseY - grabOffsetY) / this.height,
                        CONFIGS.offsetY.getMin(), CONFIGS.offsetY.getMax());
                CONFIGS.offsetX.setValue(newOffsetX);
                CONFIGS.offsetY.setValue(newOffsetY);
            }
            return true;
        }
        if (dragMode == DragMode.RESIZE && activeCorner != Corner.NONE) {
            if (this.width > 0 && this.height > 0) {
                double targetX = mouseX + resizeCornerGrabDx;
                double targetY = mouseY + resizeCornerGrabDy;
                double dx = (targetX - resizeAnchorX) * activeCorner.signX;
                double dy = (targetY - resizeAnchorY) * activeCorner.signY;

                // Project cursor delta onto the doll frame's aspect diagonal for smooth 1:1 scaling.
                double denom = BOX_W_FACTOR * BOX_W_FACTOR + BOX_H_FACTOR * BOX_H_FACTOR;
                double newSizePx = (dx * BOX_W_FACTOR + dy * BOX_H_FACTOR) / denom;
                double minSize = Math.max(CONFIGS.size.getMin(), MIN_DRAG_SIZE);
                double newSize = Math.clamp(newSizePx / this.height, minSize, CONFIGS.size.getMax());
                double clampedSizePx = newSize * this.height;

                double newFeetX = activeCorner.signX > 0
                        ? resizeAnchorX + BOX_HALF_W * clampedSizePx
                        : resizeAnchorX - BOX_HALF_W * clampedSizePx;
                double newFeetY = activeCorner.signY > 0
                        ? resizeAnchorY + BOX_TOP * clampedSizePx
                        : resizeAnchorY - BOX_BOTTOM * clampedSizePx;

                CONFIGS.size.setValue(newSize);
                CONFIGS.offsetX.setValue(Math.clamp(newFeetX / this.width, CONFIGS.offsetX.getMin(), CONFIGS.offsetX.getMax()));
                CONFIGS.offsetY.setValue(Math.clamp(newFeetY / this.height, CONFIGS.offsetY.getMin(), CONFIGS.offsetY.getMax()));
            }
            return true;
        }
        if (dragMode == DragMode.ROTATE) {
            double newRotationY = Math.clamp(CONFIGS.rotationY.getValue() + deltaX,
                    CONFIGS.rotationY.getMin(), CONFIGS.rotationY.getMax());
            CONFIGS.rotationY.setValue(newRotationY);
            return true;
        }
        return false;
    }

    private void handleMouseReleased() {
        dragMode = DragMode.NONE;
        activeCorner = Corner.NONE;
    }

    //? if >=1.21.10 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (handleMousePressed(event.x(), event.y(), event.button())) return true;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (handleMouseDragged(event.x(), event.y(), deltaX)) return true;
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        handleMouseReleased();
        return super.mouseReleased(event);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (handleMousePressed(mouseX, mouseY, button)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (handleMouseDragged(mouseX, mouseY, deltaX)) return true;
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        handleMouseReleased();
        return super.mouseReleased(mouseX, mouseY, button);
    }
    *///?}

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0) {
            double newSize = Math.clamp(CONFIGS.size.getValue() + (scrollY / 80.0),
                    CONFIGS.size.getMin(), CONFIGS.size.getMax());
            CONFIGS.size.setValue(newSize);
            lastScrollTimeMs = System.currentTimeMillis();
            return true;
        }
        return false;
    }

    @Override
    //? if >=26.4 {
    public void extractBackground(GuiGraphicsExtractor graphics) {
    //?} else if >=26.1 {
    /*public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
    *///?} else {
    /*public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float a) {
    *///?}
    }
}
