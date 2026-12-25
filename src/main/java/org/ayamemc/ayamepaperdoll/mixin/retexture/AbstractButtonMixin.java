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

package org.ayamemc.ayamepaperdoll.mixin.retexture;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
*///?} else if >=1.21.10 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
*///?} else if >=1.21.4 {
/*import net.minecraft.client.renderer.RenderType;
import java.util.function.Function;
*///?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.resources.Identifier;
import org.ayamemc.ayamepaperdoll.config.view.Retextured;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractButton.class)
public abstract class AbstractButtonMixin {
    //? if >=26.4 {
    @WrapOperation(method = "extractDefaultSprite", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIII)V")
    })
    public void drawTransparentTextFieldTexture(GuiGraphicsExtractor instance, GuiPipeline pipeline, Identifier location, int x, int y, int width, int height, int color, Operation<Void> original) {
        if (this instanceof Retextured retextured) {
            original.call(instance, pipeline, retextured.retexture(location), x, y, width, height, color);
        } else {
            original.call(instance, pipeline, location, x, y, width, height, color);
        }
    }
    //?} else if >=26.3 {
    /*@WrapOperation(method = "extractDefaultSprite", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V")
    })
    public void drawTransparentTextFieldTexture(GuiGraphicsExtractor instance, RenderPipeline pipeline, Identifier location, int x, int y, int width, int height, int color, Operation<Void> original) {
        if (this instanceof Retextured retextured) {
            original.call(instance, pipeline, retextured.retexture(location), x, y, width, height, color);
        } else {
            original.call(instance, pipeline, location, x, y, width, height, color);
        }
    }
    *///?} else if >=26.1 {
    /*@WrapOperation(method = "extractDefaultSprite", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V")
    })
    public void drawTransparentTextFieldTexture(GuiGraphicsExtractor instance, RenderPipeline pipeline, Identifier location, int x, int y, int width, int height, int color, Operation<Void> original) {
        if (this instanceof Retextured retextured) {
            original.call(instance, pipeline, retextured.retexture(location), x, y, width, height, color);
        } else {
            original.call(instance, pipeline, location, x, y, width, height, color);
        }
    }
    *///?} else if >=1.21.11 {
    /*@WrapOperation(method = "renderDefaultSprite", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V")
    })
    public void drawTransparentTextFieldTexture(GuiGraphics instance, RenderPipeline pipeline, Identifier location, int x, int y, int width, int height, int color, Operation<Void> original) {
        if (this instanceof Retextured retextured) {
            original.call(instance, pipeline, retextured.retexture(location), x, y, width, height, color);
        } else {
            original.call(instance, pipeline, location, x, y, width, height, color);
        }
    }
    *///?} else if >=1.21.10 {
    /*@WrapOperation(method = "renderWidget", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V")
    })
    public void drawTransparentTextFieldTexture(GuiGraphics instance, RenderPipeline pipeline, Identifier location, int x, int y, int width, int height, int color, Operation<Void> original) {
        if (this instanceof Retextured retextured) {
            original.call(instance, pipeline, retextured.retexture(location), x, y, width, height, color);
        } else {
            original.call(instance, pipeline, location, x, y, width, height, color);
        }
    }
    *///?} else if >=1.21.4 {
    /*@WrapOperation(method = "renderWidget", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/Identifier;IIIII)V")
    })
    public void drawTransparentTextFieldTexture(GuiGraphics instance, Function<Identifier, RenderType> function, Identifier location, int x, int y, int width, int height, int color, Operation<Void> original) {
        if (this instanceof Retextured retextured) {
            original.call(instance, function, retextured.retexture(location), x, y, width, height, color);
        } else {
            original.call(instance, function, location, x, y, width, height, color);
        }
    }
    *///?} else {
    /*@WrapOperation(method = "renderWidget", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/Identifier;IIII)V")
    })
    public void drawTransparentTextFieldTexture(GuiGraphics instance, Identifier location, int x, int y, int width, int height, Operation<Void> original) {
        if (this instanceof Retextured retextured) {
            original.call(instance, retextured.retexture(location), x, y, width, height);
        } else {
            original.call(instance, location, x, y, width, height);
        }
    }
    *///?}
}
