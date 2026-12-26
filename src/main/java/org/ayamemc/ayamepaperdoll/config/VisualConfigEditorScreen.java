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
//? if <26.3 {
/*import org.lwjgl.glfw.GLFW;
*///?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.10 {
import net.minecraft.client.input.KeyEvent;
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

    private static final int LINE_COLOR = 0x66_FFFFFF;
    private static final int BORDER_MARGIN = 10;
    private static final int FRAME = 0x73_FFFFFF;
    private static final int FRAME_HOVERED = 0xD9_FFFFFF;
    private static final int CORNER = 0xFF_FFFFFF;
    private static final int CORNER_ACTIVE = 0xFF_FFFF55;
    private static final int BAR_BG = 0xB4_000000;

    private static final double BOX_HALF_W = 0.6;
    private static final double BOX_TOP = 2.0;
    private static final double BOX_BOTTOM = 0.1;
    private static final double BOX_W_FACTOR = BOX_HALF_W * 2.0;
    private static final double BOX_H_FACTOR = BOX_TOP + BOX_BOTTOM;
    private static final double MIN_DRAG_SIZE = 0.03;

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
        graphics.horizontalLine(0, width, (height / 2) - 1, LINE_COLOR);
        graphics.verticalLine((width / 2), -1, height, LINE_COLOR);
        graphics.horizontalLine(0, width, (height - BORDER_MARGIN), LINE_COLOR);
        graphics.horizontalLine(0, width, BORDER_MARGIN, LINE_COLOR);
        graphics.verticalLine((width - BORDER_MARGIN), -1, height, LINE_COLOR);
        graphics.verticalLine(BORDER_MARGIN, -1, height, LINE_COLOR);
        //?} else {
        /*graphics.hLine(0, width, (height / 2) - 1, LINE_COLOR);
        graphics.vLine((width / 2), -1, height, LINE_COLOR);
        graphics.hLine(0, width, (height - BORDER_MARGIN), LINE_COLOR);
        graphics.hLine(0, width, BORDER_MARGIN, LINE_COLOR);
        graphics.vLine((width - BORDER_MARGIN), -1, height, LINE_COLOR);
        graphics.vLine(BORDER_MARGIN, -1, height, LINE_COLOR);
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
        boolean hoveredBox = dragMode != DragMode.NONE || hoveredCorner != Corner.NONE || box.contains(mouseX, mouseY);

        paintHintBar(canvas);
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
     * Clean Minecraft-styled control strip positioned below the top margin line so each key
     * stands out in vanilla yellow without overlapping the guide lines.
     */
    private void paintHintBar(Canvas canvas) {
        String[] parts = {
                "§e" + tr("key.lmb_box") + "§r " + tr("action.move"),
                "§e" + tr("key.lmb_corner") + "§r " + tr("action.resize"),
                "§e" + tr("key.rmb_box") + "§r " + tr("action.rotate"),
                "§e" + tr("key.scroll") + "§r " + tr("action.zoom"),
                "§eR§r " + tr("action.reset"),
                "§eESC§r " + tr("action.back")
        };
        String sep = "  §8|§r  ";
        String singleLine = String.join(sep, parts);
        int padX = 8;
        int maxW = Math.max(120, this.width - BORDER_MARGIN * 2 - 8);
        int barY = BORDER_MARGIN + 4;

        int singleW = canvas.textWidth(singleLine) + padX * 2;
        if (singleW <= maxW) {
            int barX = (this.width - singleW) / 2;
            int barH = 14;
            drawBox(canvas, barX, barY, singleW, barH);
            canvas.text(singleLine, barX + padX, barY + 3, 0xFFFFFFFF, true);
            lastHintBarLeft = barX;
            lastHintBarRight = barX + singleW;
            lastHintBarBottom = barY + barH;
        } else {
            String row1 = parts[0] + sep + parts[1] + sep + parts[2];
            String row2 = parts[3] + sep + parts[4] + sep + parts[5];
            int w1 = canvas.textWidth(row1);
            int w2 = canvas.textWidth(row2);
            int barW = Math.min(maxW, Math.max(w1, w2) + padX * 2);
            int barH = 26;
            int barX = (this.width - barW) / 2;
            drawBox(canvas, barX, barY, barW, barH);
            canvas.text(row1, barX + (barW - w1) / 2, barY + 3, 0xFFFFFFFF, true);
            canvas.text(row2, barX + (barW - w2) / 2, barY + 15, 0xFFFFFFFF, true);
            lastHintBarLeft = barX;
            lastHintBarRight = barX + barW;
            lastHintBarBottom = barY + barH;
        }
    }

    private static void drawBox(Canvas canvas, int x, int y, int w, int h) {
        canvas.rect(x, y, w, h, BAR_BG);
        canvas.rect(x, y, w, 1, FRAME);
        canvas.rect(x, y + h - 1, w, 1, FRAME);
        canvas.rect(x, y, 1, h, FRAME);
        canvas.rect(x + w - 1, y, 1, h, FRAME);
    }

    /**
     * Frames the doll with classic viewfinder corners (interactive for resizing) and a placement label.
     */
    private void paintFrame(Canvas canvas, FrameBox box, Corner hoveredCorner, boolean hoveredBox) {
        int x0 = box.x0(), y0 = box.y0(), x1 = box.x1(), y1 = box.y1();
        int w = box.width(), h = box.height();

        int edge = hoveredBox ? FRAME_HOVERED : FRAME;
        canvas.rect(x0, y0, w, 1, edge);
        canvas.rect(x0, y1 - 1, w, 1, edge);
        canvas.rect(x0, y0, 1, h, edge);
        canvas.rect(x1 - 1, y0, 1, h, edge);

        int arm = Math.max(4, Math.min(10, Math.min(w, h) / 4));
        int tl = hoveredCorner == Corner.TOP_LEFT ? CORNER_ACTIVE : CORNER;
        int tr = hoveredCorner == Corner.TOP_RIGHT ? CORNER_ACTIVE : CORNER;
        int bl = hoveredCorner == Corner.BOTTOM_LEFT ? CORNER_ACTIVE : CORNER;
        int br = hoveredCorner == Corner.BOTTOM_RIGHT ? CORNER_ACTIVE : CORNER;

        canvas.rect(x0 - 1, y0 - 1, arm, 2, tl);
        canvas.rect(x0 - 1, y0 - 1, 2, arm, tl);
        canvas.rect(x1 - arm + 1, y0 - 1, arm, 2, tr);
        canvas.rect(x1 - 1, y0 - 1, 2, arm, tr);
        canvas.rect(x0 - 1, y1 - 1, arm, 2, bl);
        canvas.rect(x0 - 1, y1 - arm + 1, 2, arm, bl);
        canvas.rect(x1 - arm + 1, y1 - 1, arm, 2, br);
        canvas.rect(x1 - 1, y1 - arm + 1, 2, arm, br);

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
        int labelW = canvas.textWidth(label) + 8;
        int labelH = 12;
        int labelX = Math.max(2, Math.min(x0, width - labelW - 2));
        int aboveY = y0 - labelH - 2;
        boolean collidesHint = aboveY < lastHintBarBottom + 3
                && labelX < lastHintBarRight + 3
                && labelX + labelW > lastHintBarLeft - 3;
        int labelY = (aboveY >= 2 && !collidesHint) ? aboveY : Math.min(y1 + 3, height - labelH - 2);
        canvas.rect(labelX, labelY, labelW, labelH, BAR_BG);
        canvas.text(label, labelX + 4, labelY + 2, 0xFFFFFFFF, true);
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
    public boolean keyPressed(KeyEvent keyEvent) {
        if (keyEvent.key() == InputConstants.KEY_R) {
            CONFIGS.resetPlacement();
            return true;
        }
        return super.keyPressed(keyEvent);
    }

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
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == InputConstants.KEY_R) {
            CONFIGS.resetPlacement();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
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
