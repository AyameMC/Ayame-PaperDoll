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

//? if neoforge {
/*package org.ayamemc.ayamepaperdoll.neoforge;

//? if >=1.21.8 {
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import org.ayamemc.ayamepaperdoll.hud.ModRenderState;
import org.ayamemc.ayamepaperdoll.hud.ModRenderer;
//?}
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
//? if >=26.4 {
import net.neoforged.neoforge.client.event.RenderHudEvent;
//?} else {
/^import net.neoforged.neoforge.client.event.RenderGuiEvent;
^///?}
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import org.ayamemc.ayamepaperdoll.AyamePaperDoll;
import org.ayamemc.ayamepaperdoll.config.ConfigScreen;
import org.ayamemc.ayamepaperdoll.handler.EventHandler;

@Mod(value = AyamePaperDoll.MOD_ID, dist = Dist.CLIENT)
public final class AyamePaperDollNeoForge {
    public AyamePaperDollNeoForge(IEventBus modBus) {
        // Run our NeoForge setup.
        AyamePaperDoll.init();

        modBus.addListener(AyamePaperDollNeoForge::registerKeyMapping);
        //? if >=1.21.8 {
        modBus.addListener(AyamePaperDollNeoForge::registerPip);
        //?}

        NeoForge.EVENT_BUS.addListener(AyamePaperDollNeoForge::renderPaperDoll);
        NeoForge.EVENT_BUS.addListener(AyamePaperDollNeoForge::onClientTick);

        ModLoadingContext.get().registerExtensionPoint(
                IConfigScreenFactory.class,
                () -> (modContainer, lastScreen) -> new ConfigScreen(lastScreen, AyamePaperDoll.CONFIGS.getOptions())
        );
    }

    //? if >=26.2 {
    @SubscribeEvent // on the mod event bus
    public static void registerPip(RegisterPictureInPictureRenderersEvent event) {
        event.register(
                ModRenderState.class,
                () -> new ModRenderer(Minecraft.getInstance().getEntityRenderDispatcher())
        );
    }
    //?} else if >=1.21.8 {
    /^@SubscribeEvent // on the mod event bus
    public static void registerPip(RegisterPictureInPictureRenderersEvent event) {
        event.register(
                ModRenderState.class,
                (ctx) -> new ModRenderer(ctx, Minecraft.getInstance().getEntityRenderDispatcher())
        );
    }
    ^///?}

    //? if >=26.4 {
    private static void renderPaperDoll(RenderHudEvent.Pre event) {
    //?} else if >=1.21.4 {
    /^private static void renderPaperDoll(RenderGuiEvent.Pre event) {
    ^///?} else {
    /^private static void renderPaperDoll(RenderGuiEvent.Post event) {
    ^///?}
        final var guiGraphics = event.getGuiGraphics();
        //? if >=26.4 {
        EventHandler.renderPaperDoll(guiGraphics);
        //?} else {
        /^EventHandler.renderPaperDoll(guiGraphics, event.getPartialTick());
        ^///?}
    }

    private static void registerKeyMapping(RegisterKeyMappingsEvent event) {
        event.register(AyamePaperDoll.SHOW_PAPERDOLL_KEY);
        event.register(AyamePaperDoll.OPEN_CONFIG_GUI);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        EventHandler.keyPressed();
    }
}
*///?}
