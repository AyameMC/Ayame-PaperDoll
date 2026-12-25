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

package org.ayamemc.ayamepaperdoll.handler;

//? if <26.4 {
/*import net.minecraft.client.DeltaTracker;
*///?}
import net.minecraft.client.Minecraft;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.ayamemc.ayamepaperdoll.AyamePaperDoll;
import org.ayamemc.ayamepaperdoll.config.ConfigScreen;
import org.ayamemc.ayamepaperdoll.config.VisualConfigEditorScreen;
import org.ayamemc.ayamepaperdoll.hud.PaperDollRenderer;
import org.ayamemc.ayamepaperdoll.mixininterface.EntityMixinInterface;

import static org.ayamemc.ayamepaperdoll.AyamePaperDoll.CONFIGS;

public class EventHandler {
    private static final Minecraft minecraft = Minecraft.getInstance();
    private static final PaperDollRenderer paperDollRenderer = PaperDollRenderer.getInstance();
    public static Screen lastScreen;

    @SuppressWarnings("DataFlowIssue")
    //? if >=26.4 {
    public static void renderPaperDoll(GuiGraphicsExtractor graphics) {
    //?} else if >=26.1 {
    /*public static void renderPaperDoll(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
    *///?} else {
    /*public static void renderPaperDoll(GuiGraphics graphics, DeltaTracker deltaTracker) {
    *///?}
        final Player player = minecraft.player;
        final Pose playerPose = player.getPose();
        //? if >=26.2 {
        final var gui = minecraft.gui;
        if (
                !gui.hud.isHidden() &&
                        !(CONFIGS.hideUnderDebug.getValue() && minecraft.debugEntries.isOverlayVisible()) &&
                        (gui.screen() == null || !CONFIGS.hideOnScreenOpen.getValue()) &&
                        !(gui.screen() instanceof ConfigScreen) &&
                        !(gui.screen() instanceof VisualConfigEditorScreen) &&
                        (!(CONFIGS.visibleDuringActivity.getValue()) ||
                                (CONFIGS.visibleDuringActivity.getValue() && hasActivity(player, playerPose)))
        ) {
        //?} else if >=1.21.11 {
        /*if (
                !minecraft.options.hideGui &&
                        !(CONFIGS.hideUnderDebug.getValue() && minecraft.debugEntries.isOverlayVisible()) &&
                        (minecraft.screen == null || !CONFIGS.hideOnScreenOpen.getValue()) &&
                        !(minecraft.screen instanceof ConfigScreen) &&
                        !(minecraft.screen instanceof VisualConfigEditorScreen) &&
                        (!(CONFIGS.visibleDuringActivity.getValue()) ||
                                (CONFIGS.visibleDuringActivity.getValue() && hasActivity(player, playerPose)))
        ) {
        *///?} else if >=1.21.10 {
        /*if (
                !minecraft.options.hideGui &&
                        !(CONFIGS.hideUnderDebug.getValue() && minecraft.debugEntries.isF3Visible()) &&
                        (minecraft.screen == null || !CONFIGS.hideOnScreenOpen.getValue()) &&
                        !(minecraft.screen instanceof ConfigScreen) &&
                        !(minecraft.screen instanceof VisualConfigEditorScreen) &&
                        (!(CONFIGS.visibleDuringActivity.getValue()) ||
                                (CONFIGS.visibleDuringActivity.getValue() && hasActivity(player, playerPose)))
        ) {
        *///?} else {
        /*if (
                !minecraft.options.hideGui &&
                        !(CONFIGS.hideUnderDebug.getValue() && minecraft.getDebugOverlay().showDebugScreen()) &&
                        (minecraft.screen == null || !CONFIGS.hideOnScreenOpen.getValue()) &&
                        !(minecraft.screen instanceof ConfigScreen) &&
                        !(minecraft.screen instanceof VisualConfigEditorScreen) &&
                        (!(CONFIGS.visibleDuringActivity.getValue()) ||
                                (CONFIGS.visibleDuringActivity.getValue() && hasActivity(player, playerPose)))
        ) {
        *///?}
            //? if >=26.4 {
            paperDollRenderer.extractPaperdoll(graphics);
            //?} else {
            /*paperDollRenderer.extractPaperdoll(graphics, deltaTracker.getGameTimeDeltaPartialTick(true));
            *///?}
        }
    }

    private static long lastInactiveTime = 0;
    private static boolean previousState = false;

    public static boolean hasActivity(Player player, Pose playerPose) {
        boolean currentState = playerPose == Pose.SWIMMING ||
                playerPose == Pose.CROUCHING ||
                player.getAbilities().flying ||
                player.isSprinting() ||
                playerPose == Pose.FALL_FLYING ||
                ((EntityMixinInterface) player).ayame_paperdoll$isSitting();

        if (currentState) {
            // 状态为 true 时立即返回 true，并重置时间戳
            previousState = true;
            lastInactiveTime = 0;
        } else {
            // 如果状态从 true 变为 false，记录当前时间戳
            if (previousState && lastInactiveTime == 0) {
                lastInactiveTime = System.currentTimeMillis();
            }

            // 检查是否超过 1 秒延迟
            if (lastInactiveTime > 0 && System.currentTimeMillis() - lastInactiveTime >= 500) {
                previousState = false;
                lastInactiveTime = 0; // 重置时间戳
            }
        }

        return previousState;
    }


    public static void keyPressed() {
        while (AyamePaperDoll.SHOW_PAPERDOLL_KEY.consumeClick()) {
            CONFIGS.displayPaperDoll.setValue(!CONFIGS.displayPaperDoll.getValue());
        }
        while (AyamePaperDoll.OPEN_CONFIG_GUI.consumeClick()) {
            //? if >=26.2 {
            minecraft.gui.setScreen(new ConfigScreen(lastScreen, AyamePaperDoll.CONFIGS.getOptions()));
            //?} else {
            /*minecraft.setScreen(new ConfigScreen(lastScreen, AyamePaperDoll.CONFIGS.getOptions()));
            *///?}
        }
    }
}
