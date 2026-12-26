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

//? if fabric {
package org.ayamemc.ayamepaperdoll.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import org.ayamemc.ayamepaperdoll.hud.ModRenderer;
//?} else if >=1.21.8 {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.SpecialGuiElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import org.ayamemc.ayamepaperdoll.hud.ModRenderer;
*///?} else if >=1.21.4 {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
*///?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
*///?}
import org.ayamemc.ayamepaperdoll.AyamePaperDoll;
import org.ayamemc.ayamepaperdoll.handler.EventHandler;

public class AyamePaperDollFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Run our Fabric setup.
        //? if >=26.1 {
        KeyMappingHelper.registerKeyMapping(AyamePaperDoll.SHOW_PAPERDOLL_KEY);
        KeyMappingHelper.registerKeyMapping(AyamePaperDoll.OPEN_CONFIG_GUI);
        //?} else {
        /*KeyBindingHelper.registerKeyBinding(AyamePaperDoll.SHOW_PAPERDOLL_KEY);
        KeyBindingHelper.registerKeyBinding(AyamePaperDoll.OPEN_CONFIG_GUI);
        *///?}

        AyamePaperDoll.init();

        ClientTickEvents.END_CLIENT_TICK.register((minecraft) ->
                EventHandler.keyPressed()
        );

        //? if >=1.21.8 {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                AyamePaperDoll.path("ayame_paperdoll_renderer_layer_after_misc_overlays"),
                EventHandler::renderPaperDoll
        );
        //?} else if >=1.21.4 {
        /*HudLayerRegistrationCallback.EVENT.register(layeredDrawer ->
                layeredDrawer.attachLayerAfter(
                        IdentifiedLayer.MISC_OVERLAYS,
                        AyamePaperDoll.path("ayame_paperdoll_renderer_layer_after_misc_overlays"),
                        EventHandler::renderPaperDoll)
        );
        *///?} else {
        /*HudRenderCallback.EVENT.register(EventHandler::renderPaperDoll);
        *///?}

        //? if >=26.2 {
        PictureInPictureRendererRegistry.register(context -> new ModRenderer(
                context.minecraft().getEntityRenderDispatcher()
        ));
        //?} else if >=26.1 {
        /*PictureInPictureRendererRegistry.register(context -> new ModRenderer(
                context.bufferSource(), context.minecraft().getEntityRenderDispatcher()
        ));
        *///?} else if >=1.21.8 {
        /*SpecialGuiElementRegistry.register(context -> new ModRenderer(
                context.vertexConsumers(), context.client().getEntityRenderDispatcher()
        ));
        *///?}
    }
}
//?}
