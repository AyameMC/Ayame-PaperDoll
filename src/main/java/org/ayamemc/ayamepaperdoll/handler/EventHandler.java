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

    private static final double FADE_IN_DURATION_SECONDS = 0.20;
    private static final double FADE_OUT_DURATION_SECONDS = 0.32;
    private static float slideProgress = 0.0F;
    private static long slideLastTimeNanos = 0L;
    private static boolean slideInitialized = false;

    private static double getTransitionDurationSeconds(boolean appearing) {
        //? if >=1.21.8 {
        return appearing ? FADE_IN_DURATION_SECONDS : FADE_OUT_DURATION_SECONDS;
        //?} else {
        /*double sizeExtra = Math.clamp((CONFIGS.size.getValue() - 0.1) / 0.9, 0.0, 1.0) * 0.08;
        return (appearing ? FADE_IN_DURATION_SECONDS : FADE_OUT_DURATION_SECONDS) + sizeExtra;
        *///?}
    }

    @SuppressWarnings("DataFlowIssue")
    //? if >=26.4 {
    public static void renderPaperDoll(GuiGraphicsExtractor graphics) {
    //?} else if >=26.1 {
    /*public static void renderPaperDoll(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
    *///?} else {
    /*public static void renderPaperDoll(GuiGraphics graphics, DeltaTracker deltaTracker) {
    *///?}
        final Player player = minecraft.player;
        if (player == null) {
            slideProgress = 0.0F;
            slideInitialized = false;
            return;
        }
        final Pose playerPose = player.getPose();

        //? if >=26.2 {
        final var gui = minecraft.gui;
        final Screen currentScreen = gui.screen();
        final boolean hudHidden = gui.hud.isHidden();
        final boolean debugVisible = minecraft.debugEntries.isOverlayVisible();
        //?} else if >=1.21.11 {
        /*final Screen currentScreen = minecraft.screen;
        final boolean hudHidden = minecraft.options.hideGui;
        final boolean debugVisible = minecraft.debugEntries.isOverlayVisible();
        *///?} else if >=1.21.10 {
        /*final Screen currentScreen = minecraft.screen;
        final boolean hudHidden = minecraft.options.hideGui;
        final boolean debugVisible = minecraft.debugEntries.isF3Visible();
        *///?} else {
        /*final Screen currentScreen = minecraft.screen;
        final boolean hudHidden = minecraft.options.hideGui;
        final boolean debugVisible = minecraft.getDebugOverlay().showDebugScreen();
        *///?}

        final boolean inOwnScreen = currentScreen instanceof ConfigScreen || currentScreen instanceof VisualConfigEditorScreen;
        final boolean hardHidden = hudHidden
                || (CONFIGS.hideUnderDebug.getValue() && debugVisible)
                || (currentScreen != null && CONFIGS.hideOnScreenOpen.getValue());

        final boolean softVisible = CONFIGS.displayPaperDoll.getValue()
                && (!CONFIGS.hideInThirdPerson.getValue() || minecraft.options.getCameraType().isFirstPerson())
                && (!CONFIGS.visibleDuringActivity.getValue() || hasActivity(player, playerPose))
                && (!CONFIGS.autoHide.getValue() || recentlyActive());

        final long now = System.nanoTime();
        if (inOwnScreen) {
            // Returning from config/visual editor snaps cleanly instead of replaying an entrance slide
            slideProgress = softVisible ? 1.0F : 0.0F;
            slideLastTimeNanos = now;
            slideInitialized = true;
            return;
        }
        if (hardHidden) {
            slideProgress = 0.0F;
            slideLastTimeNanos = now;
            slideInitialized = true;
            return;
        }

        if (!slideInitialized || !CONFIGS.visibilityAnimation.getValue()) {
            slideProgress = softVisible ? 1.0F : 0.0F;
            slideLastTimeNanos = now;
            slideInitialized = true;
        } else {
            double dt = (now - slideLastTimeNanos) * 1.0E-9;
            slideLastTimeNanos = now;
            if (dt > 0.5) {
                slideProgress = softVisible ? 1.0F : 0.0F;
            } else if (dt > 0.0) {
                float step = (float) (dt / getTransitionDurationSeconds(softVisible));
                slideProgress = softVisible
                        ? Math.min(1.0F, slideProgress + step)
                        : Math.max(0.0F, slideProgress - step);
            }
        }

        if (slideProgress > 0.001F) {
            //? if >=26.4 {
            paperDollRenderer.extractPaperdollWithVisibility(graphics, slideProgress);
            //?} else {
            /*paperDollRenderer.extractPaperdollWithVisibility(graphics, deltaTracker.getGameTimeDeltaPartialTick(true), slideProgress);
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


    // Bedrock-style auto hide: when the player last moved or acted, in milliseconds
    private static long lastActionTime = 0;
    private static double lastX, lastY, lastZ;

    public static boolean recentlyActive() {
        return System.currentTimeMillis() - lastActionTime < CONFIGS.autoHideDelay.getValue() * 1000;
    }

    private static void trackActivity() {
        final Player player = minecraft.player;
        if (player == null) return;
        double dx = player.getX() - lastX, dy = player.getY() - lastY, dz = player.getZ() - lastZ;
        boolean moved = dx * dx + dy * dy + dz * dz > 1.0E-4;
        lastX = player.getX();
        lastY = player.getY();
        lastZ = player.getZ();
        boolean acting = moved ||
                minecraft.options.keyAttack.isDown() ||
                minecraft.options.keyUse.isDown() ||
                player.isUsingItem() ||
                player.hurtTime > 0 ||
                player.isShiftKeyDown() ||
                player.isSprinting() ||
                player.isFallFlying() ||
                player.isSwimming() ||
                player.getAbilities().flying ||
                !player.onGround() ||
                ((EntityMixinInterface) player).ayame_paperdoll$isSitting();
        if (acting) lastActionTime = System.currentTimeMillis();
    }

    public static void keyPressed() {
        trackActivity();
        while (AyamePaperDoll.SHOW_PAPERDOLL_KEY.consumeClick()) {
            CONFIGS.displayPaperDoll.setValue(!CONFIGS.displayPaperDoll.getValue());
            lastActionTime = System.currentTimeMillis();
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
