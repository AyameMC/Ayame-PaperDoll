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

package org.ayamemc.ayamepaperdoll.hud;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
//? if >=26.1 {
import com.mojang.math.Axis;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fStack;
//?} else {
/*import com.mojang.blaze3d.ProjectionType;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.renderer.CachedOrthoProjectionMatrixBuffer;
import net.minecraft.client.renderer.state.CameraRenderState;
import org.ayamemc.ayamepaperdoll.AyamePaperDoll;
import static org.ayamemc.ayamepaperdoll.AyamePaperDoll.CONFIGS;
*///?}
//? if >=26.3 {
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
//?} else if >=26.1 {
/*import com.mojang.blaze3d.textures.FilterMode;
*///?}
import net.minecraft.client.Minecraft;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.RenderPassLayouts;
//?} else if >=26.1 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
//? if >=26.2 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeStorage;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;
//? if =26.3 {
/*import java.util.Optional;
import java.util.OptionalDouble;
*///?}

public class ModRenderer extends PictureInPictureRenderer<ModRenderState> {
    private final EntityRenderDispatcher entityRenderDispatcher;
    //? if >=26.2 {
    private final SubmitNodeStorage submitNodeStorage = new SubmitNodeStorage();
    //?}
    //? if >=26.1 {
    private int width, height, guiScale;
    //?} else {
    /*private final CachedOrthoProjectionMatrixBuffer projectionMatrixBuffer = new CachedOrthoProjectionMatrixBuffer(
            "PIP - " + this.getClass().getSimpleName(), -1000.0F, 1000.0F, true
    );
    *///?}

    //? if >=26.2 {
    public ModRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this.entityRenderDispatcher = entityRenderDispatcher;
    }
    //?} else {
    /*public ModRenderer(MultiBufferSource.BufferSource bufferSource, EntityRenderDispatcher entityRenderDispatcher) {
        super(bufferSource);
        this.entityRenderDispatcher = entityRenderDispatcher;
    }
    *///?}

    @Override
    public @NotNull Class<ModRenderState> getRenderStateClass() {
        return ModRenderState.class;
    }

    @Override
    //? if >=26.2 {
    protected void renderToTexture(ModRenderState renderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        Quaternionf quaternionf = renderState.overrideCameraAngle();
        CameraRenderState camerarenderstate = new CameraRenderState();

        if (quaternionf != null) {
            camerarenderstate.orientation = quaternionf.conjugate(new Quaternionf()).rotateY((float) Math.PI);
        }
        if (renderState.vehicleRenderState() != null) {
            poseStack.pushPose();
            Vector3f vector3f = renderState.translation2();
            assert vector3f != null;
            rotatePose(poseStack, renderState.rotation2());
            this.entityRenderDispatcher.submit(renderState.vehicleRenderState(), camerarenderstate, vector3f.x, vector3f.y, vector3f.z, poseStack, submitNodeCollector);
            poseStack.popPose();
        }
        Vector3f vector3f = renderState.translation();
        rotatePose(poseStack, renderState.rotation());
        this.entityRenderDispatcher.submit(renderState.renderState(), camerarenderstate, vector3f.x, vector3f.y, vector3f.z, poseStack, submitNodeCollector);
    }
    //?} else if >=26.1 {
    /*protected void renderToTexture(ModRenderState renderState, PoseStack poseStack) {
        Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        Quaternionf quaternionf = renderState.overrideCameraAngle();
        FeatureRenderDispatcher featurerenderdispatcher = Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();
        CameraRenderState camerarenderstate = new CameraRenderState();

        if (quaternionf != null) {
            camerarenderstate.orientation = quaternionf.conjugate(new Quaternionf()).rotateY((float) Math.PI);
        }
        if (renderState.vehicleRenderState() != null) {
            poseStack.pushPose();
            Vector3f vector3f = renderState.translation2();
            assert vector3f != null;
            poseStack.mulPose(renderState.rotation2());
            this.entityRenderDispatcher.submit(renderState.vehicleRenderState(), camerarenderstate, vector3f.x, vector3f.y, vector3f.z, poseStack, featurerenderdispatcher.getSubmitNodeStorage());
            poseStack.popPose();
        }
        Vector3f vector3f = renderState.translation();
        poseStack.mulPose(renderState.rotation());
        this.entityRenderDispatcher.submit(renderState.renderState(), camerarenderstate, vector3f.x, vector3f.y, vector3f.z, poseStack, featurerenderdispatcher.getSubmitNodeStorage());
        featurerenderdispatcher.renderAllFeatures();
    }
    *///?} else {
    /*protected void renderToTexture(ModRenderState renderState, PoseStack poseStack) {
        Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        Vector3f vector3f = renderState.translation();
        poseStack.mulPose(renderState.rotation());
        Quaternionf quaternionf = renderState.overrideCameraAngle();
        FeatureRenderDispatcher featurerenderdispatcher = Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();
        CameraRenderState camerarenderstate = new CameraRenderState();

        if (quaternionf != null) {
            camerarenderstate.orientation = quaternionf.conjugate(new Quaternionf()).rotateY((float) Math.PI);
        }

        this.entityRenderDispatcher.submit(renderState.renderState(), camerarenderstate, vector3f.x, vector3f.y, vector3f.z, poseStack, featurerenderdispatcher.getSubmitNodeStorage());
        featurerenderdispatcher.renderAllFeatures();
    }
    *///?}

    //? if >=26.3 {
    private static void rotatePose(PoseStack poseStack, Quaternionf rotation) {
        poseStack.rotate(rotation);
    }
    //?} else if =26.2 {
    /*private static void rotatePose(PoseStack poseStack, Quaternionf rotation) {
        poseStack.mulPose(rotation);
    }
    *///?}

    @Override
    protected @NotNull String getTextureLabel() {
        return "ayame-paperdoll";
    }

    @Override
    //? if >=26.3 {
    public void prepare(ModRenderState renderState, GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, int guiScale) {
        int width = renderState.x1() - renderState.x0();
        int height = renderState.y1() - renderState.y0();
        boolean needsAResize = this.width != width || this.height != height || this.guiScale != guiScale;
        if (needsAResize) {
            this.width = width;
            this.height = height;
            this.guiScale = guiScale;
        }
        this.prepareTexturesAndProjection(needsAResize, width * guiScale, height * guiScale);

        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.rotateY(renderState.lightDegree());
        PoseStack posestack = new PoseStack();
        posestack.rotate(Axis.YP.rotation(-renderState.lightDegree()));
        posestack.scale(guiScale, guiScale, guiScale);
        float offsetX = renderState.mirror() ? width - renderState.offsetX() : renderState.offsetX();
        posestack.translate(offsetX, renderState.offsetY(), 0.0F);
        float f = renderState.scale();
        posestack.scale(f, f, -f);
        this.renderToTexture(renderState, posestack, this.submitNodeStorage);

        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        boolean temp = gameRenderer.useUiLightmap;
        gameRenderer.useUiLightmap = false;

        try (
            FeatureRenderDispatcher.PreparedFrame frame = featureRenderDispatcher.prepareFrame(this.submitNodeStorage);
            RenderPass renderPass = createPipRenderPass();
        ) {
            RenderSystem.bindDefaultUniforms(renderPass);
            FeatureRenderDispatcher.renderAllFeatures(renderPass, frame);
        }

        gameRenderer.useUiLightmap = temp;
        modelViewStack.popMatrix();
        blitTexture(renderState, guiRenderState);
    }
    //?} else if =26.2 {
    /*public void prepare(ModRenderState renderState, GuiRenderState guiRenderState, FeatureRenderDispatcher featureRenderDispatcher, int guiScale) {
        int width = renderState.x1() - renderState.x0();
        int height = renderState.y1() - renderState.y0();
        boolean needsAResize = this.width != width || this.height != height || this.guiScale != guiScale;
        if (needsAResize) {
            this.width = width;
            this.height = height;
            this.guiScale = guiScale;
        }
        this.prepareTexturesAndProjection(needsAResize, width * guiScale, height * guiScale);

        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        boolean cachedUseUiLightmap = gameRenderer.useUiLightmap;
        gameRenderer.useUiLightmap = false;
        RenderSystem.outputColorTextureOverride = this.textureView;
        RenderSystem.outputDepthTextureOverride = this.depthTextureView;
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.rotateY(renderState.lightDegree());
        PoseStack posestack = new PoseStack();
        posestack.mulPose(Axis.YP.rotation(-renderState.lightDegree()));
        posestack.scale(guiScale, guiScale, guiScale);
        float offsetX = renderState.mirror() ? width - renderState.offsetX() : renderState.offsetX();
        posestack.translate(offsetX, renderState.offsetY(), 0.0F);
        float f = renderState.scale();
        posestack.scale(f, f, -f);
        this.renderToTexture(renderState, posestack, this.submitNodeStorage);
        featureRenderDispatcher.renderAllFeatures(this.submitNodeStorage);
        RenderSystem.outputColorTextureOverride = null;
        RenderSystem.outputDepthTextureOverride = null;
        gameRenderer.useUiLightmap = cachedUseUiLightmap;
        modelViewStack.popMatrix();
        blitTexture(renderState, guiRenderState);
    }
    *///?} else if >=26.1 {
    /*public void prepare(ModRenderState renderState, GuiRenderState guiRenderState, int guiScale) {
        int width = renderState.x1() - renderState.x0();
        int height = renderState.y1() - renderState.y0();
        boolean needsAResize = this.width != width || this.height != height || this.guiScale != guiScale;
        if (needsAResize) {
            this.width = width;
            this.height = height;
            this.guiScale = guiScale;
        }
        this.prepareTexturesAndProjection(needsAResize, width * guiScale, height * guiScale);

        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        boolean cachedUseUiLightmap = gameRenderer.useUiLightmap;
        gameRenderer.useUiLightmap = false;
        RenderSystem.outputColorTextureOverride = this.textureView;
        RenderSystem.outputDepthTextureOverride = this.depthTextureView;
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.rotateY(renderState.lightDegree());
        PoseStack posestack = new PoseStack();
        posestack.mulPose(Axis.YP.rotation(-renderState.lightDegree()));
        posestack.scale(guiScale, guiScale, guiScale);
        float offsetX = renderState.mirror() ? width - renderState.offsetX() : renderState.offsetX();
        posestack.translate(offsetX, renderState.offsetY(), 0.0F);
        float f = renderState.scale();
        posestack.scale(f, f, -f);
        this.renderToTexture(renderState, posestack);
        this.bufferSource.endBatch();
        RenderSystem.outputColorTextureOverride = null;
        RenderSystem.outputDepthTextureOverride = null;
        gameRenderer.useUiLightmap = cachedUseUiLightmap;
        modelViewStack.popMatrix();
        blitTexture(renderState, guiRenderState);
    }
    *///?} else {
    /*public void prepare(ModRenderState renderState, GuiRenderState guiRenderState, int guiScale) {
        AyamePaperDoll.renderingMirroredPaperDoll = CONFIGS.mirrored.getValue();
        RenderSystem.setProjectionMatrix(
                this.projectionMatrixBuffer.getBuffer(Minecraft.getInstance().getWindow().getGuiScaledWidth(),
                        Minecraft.getInstance().getWindow().getGuiScaledHeight()),
                ProjectionType.ORTHOGRAPHIC);

        PoseStack posestack = renderState.boat() ? new PaperDollRenderer.PaperDollPoseStack() : new PoseStack();
        posestack.translate(renderState.x0(), renderState.y0(), 0.0F);
        posestack.scale(CONFIGS.mirrored.getValue() ? -1.0f : 1.0f, 1.0f, -1.0f);
        float f = renderState.scale();
        posestack.scale(f, f, f);
        this.renderToTexture(renderState, posestack);
        this.bufferSource.endBatch();
        AyamePaperDoll.renderingMirroredPaperDoll = false;
    }
    *///?}

    //? if >=26.4 {
    private RenderPass createPipRenderPass() {
        return RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "Picture in picture", RenderPassLayouts.COLOR_DEPTH, this.textureView, this.depthTextureView
        );
    }
    //?} else if =26.3 {
    /*private RenderPass createPipRenderPass() {
        return RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> "Picture in picture", this.textureView, Optional.empty(), this.depthTextureView, OptionalDouble.empty()
        );
    }
    *///?}

    //? if >=26.1 {
    @Override
    protected void blitTexture(final ModRenderState renderState, final GuiRenderState guiRenderState) {
        float u0, u1;
        if (renderState.mirror()) {
            u0 = 1.0f;
            u1 = 0.0f;
        } else {
            u0 = 0.0f;
            u1 = 1.0f;
        }
        guiRenderState.addBlitToCurrentLayer(
                new BlitRenderState(
                        getBlitPipeline(),
                        TextureSetup.singleTexture(this.textureView, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST)),
                        renderState.pose(),
                        renderState.x0(),
                        renderState.y0(),
                        renderState.x1(),
                        renderState.y1(),
                        u0,
                        u1,
                        1.0F,
                        0.0F,
                        -1,
                        renderState.scissorArea(),
                        null
                )
        );
    }
    //?}

    //? if >=26.4 {
    private static GuiPipeline getBlitPipeline() {
        return GuiPipeline.TEXTURED_PREMULTIPLIED_ALPHA;
    }
    //?} else if =26.3 {
    /*private static com.mojang.renderpearl.api.pipeline.RenderPipeline getBlitPipeline() {
        return RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA;
    }
    *///?} else if >=26.1 {
    /*private static com.mojang.blaze3d.pipeline.RenderPipeline getBlitPipeline() {
        return RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA;
    }
    *///?}
}
