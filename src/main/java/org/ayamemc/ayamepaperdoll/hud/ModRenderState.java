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

//? if >=1.21.8 {
package org.ayamemc.ayamepaperdoll.hud;

import net.minecraft.client.gui.navigation.ScreenRectangle;
//? if >=26.1 {
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
//?} else {
/*import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
*///?}
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record ModRenderState(
        EntityRenderState renderState,
        Vector3f translation,
        Quaternionf rotation,
        @Nullable EntityRenderState vehicleRenderState,
        @Nullable Vector3f translation2,
        Quaternionf rotation2,
        @Nullable Quaternionf overrideCameraAngle,
        int x0,
        int y0,
        int x1,
        int y1,
        float offsetX,
        float offsetY,
        float scale,
        float lightDegree,
        float alpha,
        boolean mirror,
        //? if <1.21.10 {
        /*int lightCoords,
        int vehicleLightCoords,
        *///?}
        @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds
) implements PictureInPictureRenderState {
    public ModRenderState(
            EntityRenderState renderState,
            Vector3f translation,
            Quaternionf rotation,
            @Nullable EntityRenderState vehicleRenderState,
            @Nullable Vector3f translation2,
            Quaternionf rotation2,
            @Nullable Quaternionf overrideCameraAngle,
            float offsetX,
            float offsetY,
            int width,
            int height,
            float scale,
            float lightDegree,
            float alpha,
            //? if <1.21.10 {
            /*boolean mirror,
            int lightCoords,
            int vehicleLightCoords
            *///?} else {
            boolean mirror
            //?}
    ) {
        this(
                renderState,
                translation,
                rotation,
                vehicleRenderState,
                translation2,
                rotation2,
                overrideCameraAngle,
                0, 0, width, height, offsetX, offsetY,
                scale,
                lightDegree,
                alpha,
                mirror,
                //? if <1.21.10 {
                /*lightCoords,
                vehicleLightCoords,
                *///?}
                null,
                PictureInPictureRenderState.getBounds(0, 0, width, height, null)
        );
    }
}
//?}
