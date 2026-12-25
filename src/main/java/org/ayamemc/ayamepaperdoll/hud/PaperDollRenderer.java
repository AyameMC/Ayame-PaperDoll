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

import com.google.common.collect.ImmutableList;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.LightCoordsUtil;
import org.ayamemc.ayamepaperdoll.mixininterface.GuiGraphicsExtractorInterface;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
*///?}
//? if >=1.21.10 && <26.1 {
/*import org.ayamemc.ayamepaperdoll.mixininterface.GuiGraphicsInterface;
*///?}
//? if >=1.21.10 {
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.*;
//?} else {
/*import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL11C;
*///?}
//? if =1.21.11 {
/*import net.minecraft.world.entity.vehicle.boat.Boat;
*///?} else if <1.21.11 {
/*import net.minecraft.world.entity.vehicle.Boat;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.ayamemc.ayamepaperdoll.config.Configs;
import org.ayamemc.ayamepaperdoll.config.Configs.RotationMode;
import org.ayamemc.ayamepaperdoll.hud.DataBackup.DataBackupEntry;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

import static org.ayamemc.ayamepaperdoll.AyamePaperDoll.CONFIGS;

public class PaperDollRenderer {
    //? if <1.21.10 {
    /*private static final ThreadLocal<Integer> NAME_TAG_SUPPRESSION_DEPTH = ThreadLocal.withInitial(() -> 0);
    *///?}
    private static final List<DataBackupEntry<LivingEntity, ?>> LIVINGENTITY_BACKUP_ENTRIES = ImmutableList.of(
            new DataBackupEntry<>(LivingEntity::getPose, LivingEntity::setPose),
            // required for player on client side
            new DataBackupEntry<>(Entity::isCrouching, (e, flag) -> {
                if (e instanceof LocalPlayer player) player.crouching = flag;
            }),
            //? if <26.3 {
            /*new DataBackupEntry<>(e -> e.swimAmount, (e, pitch) -> e.swimAmount = pitch),
            new DataBackupEntry<>(e -> e.swimAmountO, (e, pitch) -> e.swimAmountO = pitch),
            *///?}
            new DataBackupEntry<>(LivingEntity::isFallFlying, (e, flag) -> e.setSharedFlag(7, flag)),
            new DataBackupEntry<>(LivingEntity::getFallFlyingTicks, (e, ticks) -> e.fallFlyTicks = ticks),

            new DataBackupEntry<>(LivingEntity::getVehicle, (e, vehicle) -> e.vehicle = vehicle),

            new DataBackupEntry<>(e -> e.yBodyRotO, (e, yaw) -> e.yBodyRotO = yaw),
            new DataBackupEntry<>(e -> e.yBodyRot, (e, yaw) -> e.yBodyRot = yaw),
            new DataBackupEntry<>(e -> e.yHeadRotO, (e, yaw) -> e.yHeadRotO = yaw),
            new DataBackupEntry<>(e -> e.yHeadRot, (e, yaw) -> e.yHeadRot = yaw),
            new DataBackupEntry<>(e -> e.xRotO, (e, pitch) -> e.xRotO = pitch),
            //? if >=26.3 {
            new DataBackupEntry<>(LivingEntity::getXRot, LivingEntity::setXRot)
            //?} else {
            /*new DataBackupEntry<>(LivingEntity::getXRot, LivingEntity::setXRot),
            new DataBackupEntry<>(e -> e.attackAnim, (e, prog) -> e.attackAnim = prog),
            new DataBackupEntry<>(e -> e.oAttackAnim, (e, prog) -> e.oAttackAnim = prog),
            new DataBackupEntry<>(e -> e.hurtTime, (e, time) -> e.hurtTime = time),
            new DataBackupEntry<>(LivingEntity::getRemainingFireTicks, LivingEntity::setRemainingFireTicks),
            new DataBackupEntry<>(e -> e.getSharedFlag(0), (e, flag) -> e.setSharedFlag(0, flag)) // on fire
            *///?}
    );
    private static final PaperDollRenderer instance = new PaperDollRenderer();
    private final Minecraft minecraft = Minecraft.getInstance();

    private PaperDollRenderer() {
    }

    public static PaperDollRenderer getInstance() {
        return instance;
    }

    //? if <1.21.10 {
    /*public static boolean shouldSuppressPaperDollNameTag() {
        return NAME_TAG_SUPPRESSION_DEPTH.get() > 0;
    }

    private static void beginPaperDollNameTagSuppression() {
        NAME_TAG_SUPPRESSION_DEPTH.set(NAME_TAG_SUPPRESSION_DEPTH.get() + 1);
    }

    private static void endPaperDollNameTagSuppression() {
        int depth = NAME_TAG_SUPPRESSION_DEPTH.get() - 1;
        if (depth <= 0) {
            NAME_TAG_SUPPRESSION_DEPTH.remove();
        } else {
            NAME_TAG_SUPPRESSION_DEPTH.set(depth);
        }
    }
    *///?}

    @SuppressWarnings("resource")
    private static int getLight(Entity entity, float tickDelta) {
        if (CONFIGS.useWorldLight.getValue()) {
            Level world = entity.level();
            int blockLight = world.getBrightness(LightLayer.BLOCK, BlockPos.containing(entity.getEyePosition(tickDelta)));
            int skyLight = world.getBrightness(LightLayer.SKY, BlockPos.containing(entity.getEyePosition(tickDelta)));
            int min = CONFIGS.worldLightMin.getValue();
            blockLight = Math.clamp(blockLight, min, 15);
            skyLight = Math.clamp(skyLight, min, 15);
            //? if >=26.1 {
            return LightCoordsUtil.pack(blockLight, skyLight);
            //?} else {
            /*return LightTexture.pack(blockLight, skyLight);
            *///?}
        }
        //? if >=26.1 {
        return LightCoordsUtil.pack(15, 15);
        //?} else {
        /*return LightTexture.pack(15, 15);
        *///?}
    }

    private static float getFallFlyingLeaning(LivingEntity entity, float partialTicks) {
        float ticks = partialTicks + entity.getFallFlyingTicks();
        return Math.clamp(ticks * ticks / 100f, 0f, 1f);
    }

    public static boolean shouldLockRotationYaw() {
        final RotationMode rotationUnlock = CONFIGS.rotationMode.getValue();
        return (rotationUnlock == RotationMode.LOCK);
    }

    /**
     * Mimics the code in EntityPortraitWidget/InventoryScreen#extractEntityInInventoryFollowsMouse
     */
    //? if >=26.4 {
    public void extractPaperdoll(GuiGraphicsExtractor graphics) {
    //?} else if >=26.1 {
    /*public void extractPaperdoll(GuiGraphicsExtractor graphics, float partialTicks) {
    *///?} else {
    /*public void extractPaperdoll(GuiGraphics graphics, float partialTicks) {
    *///?}
        if (minecraft.level == null || minecraft.player == null || !CONFIGS.displayPaperDoll.getValue()) return;
        LivingEntity targetEntity = minecraft.level.players().stream().filter(p -> p.getName().getString().equals(CONFIGS.playerName.getValue())).findFirst().orElse(minecraft.player);
        if (CONFIGS.spectatorAutoSwitch.getValue() && minecraft.player.isSpectator()) {
            Entity cameraEntity = minecraft.getCameraEntity();
            if (cameraEntity instanceof LivingEntity livingEntity) {
                targetEntity = livingEntity;
            } else if (cameraEntity != null) {
                return;
            }
        }

        //? if >=26.4 {
        final float partialTicks = this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        //?}

        Configs.PoseOffsetMethod poseOffsetMethod = CONFIGS.poseOffsetMethod.getValue();

        var backup = new DataBackup<>(targetEntity, LIVINGENTITY_BACKUP_ENTRIES);
        backup.save();

        boolean forceStanding = poseOffsetMethod == Configs.PoseOffsetMethod.FORCE_STANDING;

        transformEntity(targetEntity, partialTicks, forceStanding);

        //? if >=26.1 {
        EntityRenderState vehicleRenderState = null;
        Vector3f vehicleOffset = null;
        DataBackup<LivingEntity> vehicleBackup = null;
        if (CONFIGS.renderVehicle.getValue() && poseOffsetMethod != Configs.PoseOffsetMethod.FORCE_STANDING && targetEntity.isPassenger()) {
            var vehicle = targetEntity.getVehicle();
            assert vehicle != null;

            // get the overall yaw before transforming
            var yawLerped = vehicle.getViewYRot(partialTicks);

            // FIXME: NEVERFIX - the rendered yaw of minecart is determined non-trivially in its MinecartEntityRenderer#render, so it cannot be fixed to 0 easily
            if (vehicle instanceof LivingEntity livingVehicle) {
                vehicleBackup = new DataBackup<>(livingVehicle, LIVINGENTITY_BACKUP_ENTRIES);
                vehicleBackup.save();
                transformEntity(livingVehicle, partialTicks, false);
            }

            vehicleRenderState = extractRenderState(vehicle, partialTicks, false);
            vehicleOffset = vehicle.getPosition(partialTicks).subtract(targetEntity.getPosition(partialTicks))
                    .yRot((float) Math.toRadians(yawLerped+180)).toVector3f();// undo the rotation
        }

        var targetRenderState = extractRenderState(targetEntity, partialTicks, forceStanding);

        extractPaperdoll(
                graphics,
                targetRenderState,
                new Vector3f(0, (float) getPoseOffsetY(targetEntity, partialTicks, poseOffsetMethod), 0),
                vehicleRenderState,
                vehicleOffset
        );
        //?} else if >=1.21.10 {
        /*int scaledWidth = minecraft.getWindow().getGuiScaledWidth();
        int scaledHeight = minecraft.getWindow().getGuiScaledHeight();
        DataBackup<LivingEntity> vehicleBackup = null;
        if (CONFIGS.renderVehicle.getValue() && poseOffsetMethod != Configs.PoseOffsetMethod.FORCE_STANDING && targetEntity.isPassenger()) {
            var vehicle = targetEntity.getVehicle();
            assert vehicle != null;

            var yawLerped = vehicle.getViewYRot(partialTicks);

            if (vehicle instanceof LivingEntity livingVehicle) {
                vehicleBackup = new DataBackup<>(livingVehicle, LIVINGENTITY_BACKUP_ENTRIES);
                vehicleBackup.save();
                transformEntity(livingVehicle, partialTicks, false);
            }

            performRendering(vehicle,
                    CONFIGS.offsetX.getValue() * scaledWidth,
                    CONFIGS.offsetY.getValue() * scaledHeight,
                    CONFIGS.size.getValue() * scaledHeight,
                    true,
                    vehicle.getPosition(partialTicks).subtract(targetEntity.getPosition(partialTicks))
                            .yRot((float) Math.toRadians(yawLerped + 180)).toVector3f(),
                    CONFIGS.lightDegree.getValue(),
                    partialTicks, graphics);
        }

        performRendering(targetEntity,
                CONFIGS.offsetX.getValue() * scaledWidth,
                CONFIGS.offsetY.getValue() * scaledHeight,
                CONFIGS.size.getValue() * scaledHeight,
                false,
                new Vector3f(0, (float) getPoseOffsetY(targetEntity, partialTicks, poseOffsetMethod), 0),
                CONFIGS.lightDegree.getValue(),
                partialTicks, graphics);
        *///?} else {
        /*boolean mirrored = CONFIGS.mirrored.getValue();
        EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        boolean renderHitbox = entityRenderDispatcher.shouldRenderHitBoxes();
        int scaledWidth = minecraft.getWindow().getGuiScaledWidth();
        int scaledHeight = minecraft.getWindow().getGuiScaledHeight();

        DataBackup<LivingEntity> vehicleBackup = null;
        if (mirrored) GL11.glCullFace(GL11C.GL_FRONT);
        entityRenderDispatcher.setRenderHitBoxes(false);
        entityRenderDispatcher.setRenderShadow(false);
        Lighting.setupForEntityInInventory();
        beginPaperDollNameTagSuppression();
        try {
            if (CONFIGS.renderVehicle.getValue() && poseOffsetMethod != Configs.PoseOffsetMethod.FORCE_STANDING && targetEntity.isPassenger()) {
                var vehicle = targetEntity.getVehicle();
                assert vehicle != null;

                var yawLerped = vehicle.getViewYRot(partialTicks);

                if (vehicle instanceof LivingEntity livingVehicle) {
                    vehicleBackup = new DataBackup<>(livingVehicle, LIVINGENTITY_BACKUP_ENTRIES);
                    vehicleBackup.save();
                    transformEntity(livingVehicle, partialTicks, false);
                }

                performRenderingLegacy(vehicle,
                        CONFIGS.offsetX.getValue() * scaledWidth,
                        CONFIGS.offsetY.getValue() * scaledHeight,
                        CONFIGS.size.getValue() * scaledHeight,
                        mirrored,
                        vehicle.getPosition(partialTicks).subtract(targetEntity.getPosition(partialTicks))
                                .yRot((float) Math.toRadians(yawLerped)).toVector3f(),
                        CONFIGS.lightDegree.getValue(),
                        partialTicks, graphics, bufferSource);
            }

            performRenderingLegacy(targetEntity,
                    CONFIGS.offsetX.getValue() * scaledWidth,
                    CONFIGS.offsetY.getValue() * scaledHeight,
                    CONFIGS.size.getValue() * scaledHeight,
                    mirrored,
                    new Vector3f(0, (float) getPoseOffsetY(targetEntity, partialTicks, poseOffsetMethod), 0),
                    CONFIGS.lightDegree.getValue(),
                    partialTicks, graphics, bufferSource);
            bufferSource.endBatch();
        } finally {
            endPaperDollNameTagSuppression();
            if (mirrored) GL11.glCullFace(GL11C.GL_BACK);
            entityRenderDispatcher.setRenderShadow(true);
            entityRenderDispatcher.setRenderHitBoxes(renderHitbox);
            Lighting.setupFor3DItems();
        }
        *///?}

        if (vehicleBackup != null) vehicleBackup.restore();

        backup.restore();
    }

    private double getPoseOffsetY(LivingEntity targetEntity, float partialTicks, Configs.PoseOffsetMethod poseOffsetMethod) {
        if (poseOffsetMethod == Configs.PoseOffsetMethod.AUTO) {
            final float defaultPlayerEyeHeight = Player.DEFAULT_EYE_HEIGHT;
            final float defaultPlayerSwimmingBBHeight = Player.SWIMMING_BB_HEIGHT;
            final float eyeHeightRatio = 0.85f;
            if (targetEntity.isFallFlying()) {
                return (defaultPlayerEyeHeight - targetEntity.getEyeHeight()) * getFallFlyingLeaning(targetEntity, partialTicks);
            } else if (targetEntity.isAutoSpinAttack()) {
                return defaultPlayerEyeHeight - defaultPlayerSwimmingBBHeight * eyeHeightRatio * 0.8;
            } else if (targetEntity.isVisuallySwimming()) {
                return targetEntity.getSwimAmount(partialTicks) <= 0 ? 0 : defaultPlayerEyeHeight - targetEntity.getEyeHeight();
            } else if (!targetEntity.isVisuallySwimming() && targetEntity.getSwimAmount(partialTicks) > 0) { // for swimming/crawling pose, only smooth the falling edge
                return (defaultPlayerEyeHeight - defaultPlayerSwimmingBBHeight * eyeHeightRatio * 0.85) * targetEntity.getSwimAmount(partialTicks);
            } else {
                return Player.DEFAULT_EYE_HEIGHT - targetEntity.getEyeHeight();
            }
        } else if (poseOffsetMethod == Configs.PoseOffsetMethod.MANUAL) {
            if (targetEntity.isFallFlying()) {
                return CONFIGS.elytraOffsetY.getValue() * getFallFlyingLeaning(targetEntity, partialTicks);
            } else if ((targetEntity.isVisuallySwimming()) && targetEntity.getSwimAmount(partialTicks) > 0 || targetEntity.isAutoSpinAttack()) { // require nonzero leaning to filter out glitch
                return CONFIGS.swimCrawlOffsetY.getValue();
            } else if (!targetEntity.isVisuallySwimming() && targetEntity.getSwimAmount(partialTicks) > 0) { // for swimming/crawling pose, only smooth the falling edge
                return CONFIGS.swimCrawlOffsetY.getValue() * targetEntity.getSwimAmount(partialTicks);
            } else if (targetEntity.isCrouching()) {
                return CONFIGS.sneakOffsetY.getValue();
            }
        }
        return 0;
    }

    private void transformEntity(LivingEntity targetEntity, float partialTicks, boolean forceStanding) {
        // synchronize values to remove glitch
        if (!targetEntity.isSwimming() && !targetEntity.isFallFlying() && !targetEntity.isVisuallyCrawling()) {
            targetEntity.setPose(targetEntity.isCrouching() ? Pose.CROUCHING : Pose.STANDING);
        }

        if (forceStanding) {
            if (targetEntity instanceof LocalPlayer player) {
                player.crouching = false;
            }
            targetEntity.vehicle = null;

            //? if <26.3 {
            /*targetEntity.swimAmount = 0;
            targetEntity.swimAmountO = 0;
            *///?}
            targetEntity.setSharedFlag(7, false);
            targetEntity.fallFlyTicks = 0;
        }

        // FIXME: NEVERFIX - glitch when the mouse moves too fast, caused by lerping a warped value, it is possibly wrapped in LivingEntity#tick or LivingEntity#turnHead
        final float headLerp = Mth.lerp(partialTicks, targetEntity.yHeadRotO, targetEntity.yHeadRot);
        final double headYaw = CONFIGS.headYaw.getValue(), headYawRange = CONFIGS.headYawRange.getValue();
        final double bodyYaw = CONFIGS.bodyYaw.getValue(), bodyYawRange = CONFIGS.bodyYawRange.getValue();
        final double pitch = CONFIGS.pitch.getValue(), pitchRange = CONFIGS.pitchRange.getValue();
        final float headClamp = (float) Math.clamp(Mth.wrapDegrees(headLerp), headYaw - headYawRange, headYaw + headYawRange);
        final float bodyLerp = Mth.lerp(partialTicks, targetEntity.yBodyRotO, targetEntity.yBodyRot);
        final float diff = headLerp - bodyLerp;
        final float bodyClamp = (float) Math.clamp(Mth.wrapDegrees(headClamp - diff), bodyYaw - bodyYawRange, bodyYaw + bodyYawRange);
        final float pitchClamp = (float) (Math.clamp(Mth.lerp(partialTicks, targetEntity.xRotO, targetEntity.getXRot()), -pitchRange, pitchRange) + pitch);
        final RotationMode rotationMode = CONFIGS.rotationMode.getValue();

        // 头部锁定
        if (rotationMode == RotationMode.LOCK) {
            targetEntity.yHeadRot = targetEntity.yHeadRotO = 180 - headClamp;
        }
        // 身体锁定
        if (rotationMode == RotationMode.LOCK) {
            targetEntity.yBodyRot = targetEntity.yBodyRotO = 180 - bodyClamp;
        }

        // 头部俯视角度
        targetEntity.setXRot(targetEntity.xRotO = pitchClamp);
        //? if <26.3 {
        /*if (!CONFIGS.swingHands.getValue()) {
            targetEntity.attackAnim = 0;
            targetEntity.oAttackAnim = 0;
        }
        if (!CONFIGS.hurtFlash.getValue()) {
            targetEntity.hurtTime = 0;
        }
        targetEntity.setRemainingFireTicks(0);
        targetEntity.setSharedFlag(0, false);
        *///?}
    }

    //? if >=26.1 {
    private void extractPaperdoll(GuiGraphicsExtractor graphics, EntityRenderState target, Vector3f offset,
                                  @Nullable EntityRenderState vehicle, @Nullable Vector3f offset2) {
        var scaledWidth = minecraft.getWindow().getGuiScaledWidth();
        var scaledHeight = minecraft.getWindow().getGuiScaledHeight();

        var posX = CONFIGS.offsetX.getValue() * scaledWidth;
        var posY = CONFIGS.offsetY.getValue() * scaledHeight;
        var size = CONFIGS.size.getValue() * scaledHeight;
        var lightDegree = CONFIGS.lightDegree.getValue();

        Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.PI);
        Quaternionf configRot = new Quaternionf().rotateXYZ(
                (float) Math.toRadians(CONFIGS.rotationX.getValue()),
                (float) Math.toRadians(CONFIGS.rotationY.getValue()),
                (float) Math.toRadians(CONFIGS.rotationZ.getValue()));

        pose.mul(configRot).rotateY((float) Math.PI);

        var pose1 = new Quaternionf(pose);
        if (target instanceof BoatRenderState) {
            pose1.rotateY((float) Math.toRadians(180));
        }
        if (vehicle instanceof BoatRenderState boat) {
            pose.rotateY((float) Math.toRadians(180));
            if (PaperDollRenderer.shouldLockRotationYaw()) {
                boat.yRot = 0;
            }
        }

        // different renderState, offset, pose; same rotation, pos, size
        ((GuiGraphicsExtractorInterface) graphics).ayame_paperDoll$addPicturesInPictureState(
                new ModRenderState(
                        target,
                        offset,
                        pose1,
                        vehicle,
                        offset2,
                        pose,
                        new Quaternionf(configRot).conjugate(),
                        (int) posX,
                        (int) posY,
                        scaledWidth,
                        scaledHeight,
                        (float) size,
                        (float) Math.toRadians(lightDegree),
                        CONFIGS.mirrored.getValue()
                )
        );
    }

    private EntityRenderState extractRenderState(Entity targetEntity, float partialTicks, boolean forceStanding) {
        EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        EntityRenderer<? super Entity, ?> entityRenderer = entityRenderDispatcher.getRenderer(targetEntity);
        EntityRenderState state = entityRenderer.createRenderState(targetEntity, partialTicks);
        state.lightCoords = getLight(targetEntity, partialTicks);
        state.shadowPieces.clear();
        state.outlineColor = 0;

        // disable fire effect and text rendered on entity
        state.scoreText = null;
        state.nameTag = null;
        state.displayFireAnimation = false;
        sanitizeRenderState(state, forceStanding);

        return state;
    }
    //?} else if >=1.21.10 {
    /*private void performRendering(Entity targetEntity, double posX, double posY, double size, boolean boat,
                                  Vector3f offset, double lightDegree, float partialTicks, GuiGraphics guiGraphics) {
        EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        EntityRenderer<? super Entity, ?> entityRenderer = entityRenderDispatcher.getRenderer(targetEntity);

        EntityRenderState state = entityRenderer.createRenderState(targetEntity, partialTicks);
        state.lightCoords = getLight(targetEntity, partialTicks);
        clearExtraRenderState(state);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        // 启用Tweakeroo FreeCam功能时候不显示自己的 nameTag
        state.nameTag = null;

        Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.PI);
        Quaternionf configRot = new Quaternionf().rotateXYZ(
                (float) Math.toRadians(CONFIGS.rotationX.getValue()),
                (float) Math.toRadians(CONFIGS.rotationY.getValue()),
                (float) Math.toRadians(CONFIGS.rotationZ.getValue()));

        pose.mul(configRot).rotateY((float) Math.toRadians(lightDegree + 180));

        if (targetEntity instanceof Boat) {
            pose.rotateY((float) Math.toRadians(180));
        }
        ((GuiGraphicsInterface) guiGraphics).submitModeRenderState(
                state,
                offset,
                pose,
                new Quaternionf(configRot).conjugate(),
                (int) posX,
                (int) posY,
                (float) size,
                boat
        );
    }
    *///?} else {
    /*@SuppressWarnings("deprecation")
    private void performRenderingLegacy(Entity targetEntity, double posX, double posY, double size, boolean mirror,
                                        Vector3f offset, double lightDegree, float partialTicks, GuiGraphics guiGraphics, MultiBufferSource.BufferSource bufferSource) {
        EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();

        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.scale(mirror ? -1 : 1, 1, -1);
        // IDK what shit Mojang made but let's add 180 deg to restore the old behavior
        modelViewStack.rotateY((float) Math.toRadians(lightDegree + 180));
        applyLegacyModelViewMatrix();

        PoseStack poseStack = createLegacyPoseStack();
        poseStack.mulPose(Axis.YP.rotationDegrees(-(float) lightDegree - 180));
        poseStack.translate((mirror ? -1 : 1) * posX, posY, 0);
        poseStack.scale((float) size, (float) size, (float) size);
        Quaternionf zRot = new Quaternionf().rotateZ((float) Math.PI);

        Quaternionf xyzRot = new Quaternionf().rotateXYZ(
                (float) Math.toRadians(CONFIGS.rotationX.getValue()),
                (float) Math.toRadians(CONFIGS.rotationY.getValue()),
                (float) Math.toRadians(CONFIGS.rotationZ.getValue()));

        zRot.mul(xyzRot);
        poseStack.mulPose(zRot);

        if (targetEntity instanceof Boat) {
            poseStack.mulPose(new Quaternionf().rotateY((float) Math.toRadians(180)));
        }

        xyzRot.conjugate();
        entityRenderDispatcher.overrideCameraOrientation(xyzRot);

        dispatchLegacyEntityRender(entityRenderDispatcher, targetEntity, offset, partialTicks, poseStack, guiGraphics, bufferSource);

        modelViewStack.popMatrix();
        applyLegacyModelViewMatrix();
    }
    *///?}

    //? if >=1.21.4 && <26.1 {
    /*public interface LockedPaperDoll {
    }

    public static class PaperDollPoseStack extends PoseStack implements LockedPaperDoll {
    }
    *///?}

    //? if >=1.21.4 && <1.21.10 {
    /*private static void applyLegacyModelViewMatrix() {
    }

    private static PoseStack createLegacyPoseStack() {
        return new PaperDollPoseStack();
    }

    private static void dispatchLegacyEntityRender(EntityRenderDispatcher dispatcher, Entity targetEntity, Vector3f offset, float partialTicks, PoseStack poseStack, GuiGraphics guiGraphics, MultiBufferSource.BufferSource bufferSource) {
        guiGraphics.drawSpecial(multiBufferSource ->
                dispatcher.render(targetEntity, offset.x, offset.y, offset.z, partialTicks, poseStack, bufferSource, getLight(targetEntity, partialTicks)));
    }
    *///?} else if <1.21.4 {
    /*private static void applyLegacyModelViewMatrix() {
        RenderSystem.applyModelViewMatrix();
    }

    private static PoseStack createLegacyPoseStack() {
        return new PoseStack();
    }

    @SuppressWarnings("deprecation")
    private static void dispatchLegacyEntityRender(EntityRenderDispatcher dispatcher, Entity targetEntity, Vector3f offset, float partialTicks, PoseStack poseStack, GuiGraphics guiGraphics, MultiBufferSource.BufferSource bufferSource) {
        final float rotationYaw = CONFIGS.rotationMode.getValue() == RotationMode.UNLOCK ? targetEntity.getYRot() : 0.0F;
        RenderSystem.runAsFancy(() ->
                dispatcher.render(targetEntity, offset.x, offset.y, offset.z, rotationYaw, partialTicks, poseStack, bufferSource, getLight(targetEntity, partialTicks)));
    }
    *///?}

    //? if >=26.3 {
    private static void sanitizeRenderState(EntityRenderState state, boolean forceStanding) {
        if (state instanceof LivingEntityRenderState livingState) {
            if (!CONFIGS.hurtFlash.getValue()) livingState.hasRedOverlay = false;
        }

        if (state instanceof ArmedEntityRenderState armedState) {
            if (!CONFIGS.swingHands.getValue()) {
                armedState.swingAnimation = 0;
                armedState.currentSwing = null;
            }
        }

        if (state instanceof HumanoidRenderState humanoidState) {
            if (forceStanding) {
                humanoidState.swimAmount = 0;
            }
        }
    }
    //?} else if >=26.1 {
    /*private static void sanitizeRenderState(EntityRenderState state, boolean forceStanding) {
    }
    *///?}

    //? if =1.21.10 {
    /*private static void clearExtraRenderState(EntityRenderState state) {
        state.hitboxesRenderState = null;
    }
    *///?} else if =1.21.11 {
    /*private static void clearExtraRenderState(EntityRenderState state) {
    }
    *///?}
}
