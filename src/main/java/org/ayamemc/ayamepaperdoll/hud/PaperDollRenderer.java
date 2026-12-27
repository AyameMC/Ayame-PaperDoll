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

package org.ayamemc.ayamepaperdoll.hud;

import com.google.common.collect.ImmutableList;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.LightCoordsUtil;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
*///?}
//? if >=1.21.10 {
import net.minecraft.client.entity.ClientAvatarEntity;
//?}
//? if >=1.21.5 {
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.*;
//?}
//? if <1.21.8 {
/*import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL11C;
import java.util.function.Consumer;
*///?}
//? if >=1.21.4 && <1.21.8 {
/*import net.minecraft.world.entity.vehicle.AbstractBoat;
*///?} else if <1.21.4 {
/*import net.minecraft.world.entity.vehicle.Boat;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.ayamemc.ayamepaperdoll.config.Configs;
import org.ayamemc.ayamepaperdoll.config.Configs.ArmorDisplayMode;
import org.ayamemc.ayamepaperdoll.config.Configs.RotationMode;
import org.ayamemc.ayamepaperdoll.hud.DataBackup.DataBackupEntry;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.ayamemc.ayamepaperdoll.AyamePaperDoll.CONFIGS;

public class PaperDollRenderer {
    //? if <1.21.8 {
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
    // Non-living vehicles (brooms, seats, ...) only need their yaw kept in line with the locked body (#13/#28)
    private static final List<DataBackupEntry<Entity, ?>> VEHICLE_YAW_BACKUP_ENTRIES = ImmutableList.of(
            new DataBackupEntry<>(Entity::getYRot, Entity::setYRot),
            new DataBackupEntry<>(e -> e.yRotO, (e, yaw) -> e.yRotO = yaw)
    );
    //? if <1.21.8 {
    /*private static final List<DataBackupEntry<Player, ?>> PLAYER_CLOAK_BACKUP_ENTRIES = ImmutableList.of(
            new DataBackupEntry<>(p -> p.xCloakO, (p, v) -> p.xCloakO = v),
            new DataBackupEntry<>(p -> p.zCloakO, (p, v) -> p.zCloakO = v),
            new DataBackupEntry<>(p -> p.xCloak, (p, v) -> p.xCloak = v),
            new DataBackupEntry<>(p -> p.zCloak, (p, v) -> p.zCloak = v)
    );
    *///?}
    private static final PaperDollRenderer instance = new PaperDollRenderer();
    private final Minecraft minecraft = Minecraft.getInstance();

    private PaperDollRenderer() {
    }

    public static PaperDollRenderer getInstance() {
        return instance;
    }

    //? if <1.21.8 {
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

    private int smoothTargetEntityId = Integer.MIN_VALUE;
    private float smoothReferenceYaw;
    private long smoothLastTimeNanos;

    public static boolean shouldLockRotationYaw() {
        return CONFIGS.rotationMode.getValue() != RotationMode.UNLOCK;
    }

    private void updateSmoothReferenceYaw(LivingEntity targetEntity, float partialTicks) {
        final float bodyLerp = Mth.lerp(partialTicks, targetEntity.yBodyRotO, targetEntity.yBodyRot);
        final long now = System.nanoTime();
        if (CONFIGS.rotationMode.getValue() != RotationMode.SMOOTH_LOCK
                || targetEntity.getId() != smoothTargetEntityId
                || smoothLastTimeNanos == 0L) {
            smoothTargetEntityId = targetEntity.getId();
            smoothReferenceYaw = bodyLerp;
            smoothLastTimeNanos = now;
            return;
        }

        double dt = (now - smoothLastTimeNanos) * 1.0E-9;
        smoothLastTimeNanos = now;
        if (dt > 0.5) {
            smoothReferenceYaw = bodyLerp;
            return;
        }
        if (dt <= 0.0) return;

        float diff = Mth.wrapDegrees(bodyLerp - smoothReferenceYaw);
        // Pull reference along if lag exceeds 90 deg so rapid 180 deg spins glide back immediately
        if (diff > 90.0F) {
            smoothReferenceYaw = Mth.wrapDegrees(bodyLerp - 90.0F);
            diff = 90.0F;
        } else if (diff < -90.0F) {
            smoothReferenceYaw = Mth.wrapDegrees(bodyLerp + 90.0F);
            diff = -90.0F;
        }

        double speed = CONFIGS.smoothLockSpeed.getValue();
        float alpha = (float) (1.0 - Math.exp(-speed * dt));
        smoothReferenceYaw = Mth.wrapDegrees(smoothReferenceYaw + diff * alpha);
    }

    /**
     * Mimics the code in EntityPortraitWidget/InventoryScreen#extractEntityInInventoryFollowsMouse
     */
    //? if >=26.4 {
    public void extractPaperdoll(GuiGraphicsExtractor graphics) {
        if (!CONFIGS.displayPaperDoll.getValue()) return;
        extractPaperdollWithVisibility(graphics, 1.0F);
    }

    public void extractPaperdollWithVisibility(GuiGraphicsExtractor graphics, float visibility) {
    //?} else if >=26.1 {
    /*public void extractPaperdoll(GuiGraphicsExtractor graphics, float partialTicks) {
        if (!CONFIGS.displayPaperDoll.getValue()) return;
        extractPaperdollWithVisibility(graphics, partialTicks, 1.0F);
    }

    public void extractPaperdollWithVisibility(GuiGraphicsExtractor graphics, float partialTicks, float visibility) {
    *///?} else {
    /*public void extractPaperdoll(GuiGraphics graphics, float partialTicks) {
        if (!CONFIGS.displayPaperDoll.getValue()) return;
        extractPaperdollWithVisibility(graphics, partialTicks, 1.0F);
    }

    public void extractPaperdollWithVisibility(GuiGraphics graphics, float partialTicks, float visibility) {
    *///?}
        if (minecraft.level == null || minecraft.player == null || visibility <= 0.001F) return;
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
        final float origBodyYaw = Mth.rotLerp(partialTicks, targetEntity.yBodyRotO, targetEntity.yBodyRot);

        updateSmoothReferenceYaw(targetEntity, partialTicks);
        float bodyYawShift = transformEntity(targetEntity, partialTicks, forceStanding);

        DataBackup<Entity> vehicleYawBackup = null;
        //? if >=1.21.8 {
        EntityRenderState vehicleRenderState = null;
        Vector3f vehicleOffset = null;
        DataBackup<LivingEntity> vehicleBackup = null;
        //? if <1.21.10 {
        /*int vehicleLightCoords = LightTexture.FULL_BRIGHT;
        *///?}
        if (CONFIGS.renderVehicle.getValue() && poseOffsetMethod != Configs.PoseOffsetMethod.FORCE_STANDING && targetEntity.isPassenger()) {
            var vehicle = targetEntity.getVehicle();
            if (vehicle != null && !isVehicleBlacklisted(vehicle)) {
                // get the overall yaw before transforming
                var yawLerped = vehicle.getViewYRot(partialTicks);

                // FIXME: NEVERFIX - the rendered yaw of minecart is determined non-trivially in its MinecartEntityRenderer#render, so it cannot be fixed to 0 easily
                if (vehicle instanceof LivingEntity livingVehicle) {
                    vehicleBackup = new DataBackup<>(livingVehicle, LIVINGENTITY_BACKUP_ENTRIES);
                    vehicleBackup.save();
                    transformEntity(livingVehicle, partialTicks, false);
                } else if (shouldLockRotationYaw()) {
                    vehicleYawBackup = new DataBackup<>(vehicle, VEHICLE_YAW_BACKUP_ENTRIES);
                    vehicleYawBackup.save();
                    vehicle.setYRot(vehicle.getYRot() + bodyYawShift);
                    vehicle.yRotO += bodyYawShift;
                }

                vehicleRenderState = extractRenderState(vehicle, partialTicks, false);
                //? if <1.21.10 {
                /*vehicleLightCoords = getLight(vehicle, partialTicks);
                *///?}
                vehicleOffset = vehicle.getPosition(partialTicks).subtract(targetEntity.getPosition(partialTicks))
                        .yRot((float) Math.toRadians(yawLerped+180)).toVector3f();// undo the rotation
            }
        }

        var targetRenderState = extractRenderState(targetEntity, partialTicks, forceStanding);
        applyArmorDisplay(targetRenderState);
        if (shouldLockRotationYaw()) {
            fixLockedCapeState(targetEntity, targetRenderState, partialTicks, origBodyYaw);
        }

        extractPaperdoll(
                graphics,
                targetRenderState,
                new Vector3f(0, (float) getPoseOffsetY(targetEntity, partialTicks, poseOffsetMethod), 0),
                vehicleRenderState,
                //? if <1.21.10 {
                /*vehicleOffset,
                getLight(targetEntity, partialTicks),
                vehicleLightCoords,
                visibility
                *///?} else {
                vehicleOffset,
                visibility
                //?}
        );
        //?} else {
        /*boolean mirrored = CONFIGS.mirrored.getValue();
        EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        boolean renderHitbox = entityRenderDispatcher.shouldRenderHitBoxes();
        int scaledWidth = minecraft.getWindow().getGuiScaledWidth();
        int scaledHeight = minecraft.getWindow().getGuiScaledHeight();
        double sizePx = CONFIGS.size.getValue() * scaledHeight;
        double basePosX = CONFIGS.offsetX.getValue() * scaledWidth;
        double basePosY = CONFIGS.offsetY.getValue() * scaledHeight;
        double renderPosX = computeSlidePosX(basePosX, sizePx, scaledWidth, visibility);
        double renderPosY = computeSlidePosY(basePosY, sizePx, scaledHeight, visibility);
        double lightDegree = CONFIGS.lightDegree.getValue();

        DataBackup<LivingEntity> vehicleBackup = null;
        DataBackup<Player> cloakBackup = null;
        if (shouldLockRotationYaw() && targetEntity instanceof Player player) {
            cloakBackup = new DataBackup<>(player, PLAYER_CLOAK_BACKUP_ENTRIES);
            cloakBackup.save();
            rotatePlayerCloak(player, bodyYawShift);
        }

        Entity renderVehicle = null;
        Vector3f vehicleOffset = null;
        if (CONFIGS.renderVehicle.getValue() && poseOffsetMethod != Configs.PoseOffsetMethod.FORCE_STANDING && targetEntity.isPassenger()) {
            var vehicle = targetEntity.getVehicle();
            if (vehicle != null && !isVehicleBlacklisted(vehicle)) {
                var yawLerped = vehicle.getViewYRot(partialTicks);

                if (vehicle instanceof LivingEntity livingVehicle) {
                    vehicleBackup = new DataBackup<>(livingVehicle, LIVINGENTITY_BACKUP_ENTRIES);
                    vehicleBackup.save();
                    transformEntity(livingVehicle, partialTicks, false);
                } else if (shouldLockRotationYaw()) {
                    vehicleYawBackup = new DataBackup<>(vehicle, VEHICLE_YAW_BACKUP_ENTRIES);
                    vehicleYawBackup.save();
                    vehicle.setYRot(vehicle.getYRot() + bodyYawShift);
                    vehicle.yRotO += bodyYawShift;
                }

                renderVehicle = vehicle;
                vehicleOffset = vehicle.getPosition(partialTicks).subtract(targetEntity.getPosition(partialTicks))
                        .yRot((float) Math.toRadians(yawLerped)).toVector3f();
            }
        }

        Vector3f targetOffset = new Vector3f(0, (float) getPoseOffsetY(targetEntity, partialTicks, poseOffsetMethod), 0);

        // #32: flush any pending HUD batch (e.g. ImmediatelyFast) before switching cull face
        graphics.flush();
        if (mirrored) GL11.glCullFace(GL11C.GL_FRONT);
        entityRenderDispatcher.setRenderHitBoxes(false);
        entityRenderDispatcher.setRenderShadow(false);
        Lighting.setupForEntityInInventory();
        beginPaperDollNameTagSuppression();
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.scale(mirrored ? -1 : 1, 1, -1);
        // IDK what shit Mojang made but let's add 180 deg to restore the old behavior
        modelViewStack.rotateY((float) Math.toRadians(lightDegree + 180));
        applyLegacyModelViewMatrix();
        try {
            final Entity finalVehicle = renderVehicle;
            final Vector3f finalVehicleOffset = vehicleOffset;
            final LivingEntity finalTarget = targetEntity;
            // #42: submit vehicle and player into a single batch and call endBatch() only once
            // (before popping modelViewStack for #32 ImmediatelyFast compat) so boat waterMask
            // writes to depth after the rider instead of clipping the rider's lower body.
            renderLegacyBatch(graphics, bufferSource, multiBufferSource -> {
                if (finalVehicle != null) {
                    performRenderingLegacy(finalVehicle,
                            renderPosX,
                            renderPosY,
                            sizePx,
                            mirrored,
                            finalVehicleOffset,
                            lightDegree,
                            partialTicks, multiBufferSource, false);
                }
                performRenderingLegacy(finalTarget,
                        renderPosX,
                        renderPosY,
                        sizePx,
                        mirrored,
                        targetOffset,
                        lightDegree,
                        partialTicks, multiBufferSource, true);
            });
        } finally {
            modelViewStack.popMatrix();
            applyLegacyModelViewMatrix();
            endPaperDollNameTagSuppression();
            if (cloakBackup != null) cloakBackup.restore();
            if (mirrored) GL11.glCullFace(GL11C.GL_BACK);
            entityRenderDispatcher.setRenderShadow(true);
            entityRenderDispatcher.setRenderHitBoxes(renderHitbox);
            Lighting.setupFor3DItems();
        }
        *///?}

        if (vehicleBackup != null) vehicleBackup.restore();
        if (vehicleYawBackup != null) vehicleYawBackup.restore();

        backup.restore();
    }

    private static boolean shouldSlideVertically() {
        return CONFIGS.offsetY.getValue() >= 0.80;
    }

    private static float smoothstep(float visibility) {
        float t = Math.clamp(visibility, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static float easeOutCubic(float visibility) {
        float t = Math.clamp(visibility, 0.0F, 1.0F);
        float inv = 1.0F - t;
        return 1.0F - inv * inv * inv;
    }

    private static double computeSlidePosX(double basePosX, double sizePx, int scaledWidth, float visibility) {
        if (visibility >= 1.0F || shouldSlideVertically()) return basePosX;
        boolean onLeft = CONFIGS.offsetX.getValue() <= 0.5;
        //? if >=1.21.8 {
        float eased = easeOutCubic(visibility);
        double travel = Math.clamp(sizePx * 0.38, 10.0, 24.0);
        //?} else {
        /*float eased = smoothstep(visibility);
        double travel = (onLeft ? Math.max(0.0, basePosX) : Math.max(0.0, scaledWidth - basePosX)) + sizePx * 0.65;
        *///?}
        double delta = (1.0F - eased) * travel;
        return onLeft ? basePosX - delta : basePosX + delta;
    }

    private static double computeSlidePosY(double basePosY, double sizePx, int scaledHeight, float visibility) {
        if (visibility >= 1.0F || !shouldSlideVertically()) return basePosY;
        //? if >=1.21.8 {
        float eased = easeOutCubic(visibility);
        double travel = Math.clamp(sizePx * 0.38, 10.0, 24.0);
        //?} else {
        /*float eased = smoothstep(visibility);
        double travel = Math.max(0.0, scaledHeight - basePosY + sizePx * 1.55);
        *///?}
        double delta = (1.0F - eased) * travel;
        return basePosY + delta;
    }

    //? if >=1.21.5 {
    private static void applyArmorDisplay(EntityRenderState state) {
        ArmorDisplayMode mode = CONFIGS.armorDisplay.getValue();
        if (mode == ArmorDisplayMode.SHOW) return;
        if (state instanceof LivingEntityRenderState livingState) {
            livingState.headItem.clear();
            livingState.wornHeadType = null;
            livingState.wornHeadProfile = null;
        }
        if (state instanceof HumanoidRenderState humanoidState) {
            humanoidState.headEquipment = ItemStack.EMPTY;
            if (mode == ArmorDisplayMode.HIDE_ALL) {
                humanoidState.chestEquipment = ItemStack.EMPTY;
                humanoidState.legsEquipment = ItemStack.EMPTY;
                humanoidState.feetEquipment = ItemStack.EMPTY;
            }
        }
    }
    //?}

    //? if >=1.21.8 {
    private static void fixLockedCapeState(LivingEntity targetEntity, EntityRenderState renderState, float partialTicks, float origBodyYaw) {
        double dx, dz;
        float fallFlyingScale;
        //? if >=1.21.10 {
        if (!(targetEntity instanceof ClientAvatarEntity avatar) || !(renderState instanceof AvatarRenderState avatarState)) {
            return;
        }
        var avatarStateData = avatar.avatarState();
        dx = avatarStateData.getInterpolatedCloakX(partialTicks) - Mth.lerp(partialTicks, targetEntity.xo, targetEntity.getX());
        dz = avatarStateData.getInterpolatedCloakZ(partialTicks) - Mth.lerp(partialTicks, targetEntity.zo, targetEntity.getZ());
        fallFlyingScale = avatarState.fallFlyingScale();
        double sin = Mth.sin(origBodyYaw * Mth.DEG_TO_RAD);
        double cosNeg = -Mth.cos(origBodyYaw * Mth.DEG_TO_RAD);
        avatarState.capeLean = Math.clamp((float) (dx * sin + dz * cosNeg) * 100.0F * (1.0F - fallFlyingScale), 0.0F, 150.0F);
        avatarState.capeLean2 = Math.clamp((float) (dx * cosNeg - dz * sin) * 100.0F, -20.0F, 20.0F);
        //?} else {
        /*if (!(targetEntity instanceof Player player) || !(renderState instanceof PlayerRenderState playerState)) {
            return;
        }
        dx = Mth.lerp(partialTicks, player.xCloakO, player.xCloak) - Mth.lerp(partialTicks, player.xo, player.getX());
        dz = Mth.lerp(partialTicks, player.zCloakO, player.zCloak) - Mth.lerp(partialTicks, player.zo, player.getZ());
        fallFlyingScale = playerState.fallFlyingScale();
        double sin = Mth.sin(origBodyYaw * Mth.DEG_TO_RAD);
        double cosNeg = -Mth.cos(origBodyYaw * Mth.DEG_TO_RAD);
        playerState.capeLean = Math.clamp((float) (dx * sin + dz * cosNeg) * 100.0F * (1.0F - fallFlyingScale), 0.0F, 150.0F);
        playerState.capeLean2 = Math.clamp((float) (dx * cosNeg - dz * sin) * 100.0F, -20.0F, 20.0F);
        *///?}
    }
    //?} else {
    /*private static void rotatePlayerCloak(Player player, float bodyYawShift) {
        double rad = Math.toRadians(bodyYawShift);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);
        double dx = player.xCloak - player.getX();
        double dz = player.zCloak - player.getZ();
        player.xCloak = player.getX() + dx * cos - dz * sin;
        player.zCloak = player.getZ() + dx * sin + dz * cos;
        double dxO = player.xCloakO - player.xo;
        double dzO = player.zCloakO - player.zo;
        player.xCloakO = player.xo + dxO * cos - dzO * sin;
        player.zCloakO = player.zo + dxO * sin + dzO * cos;
    }
    *///?}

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

    private float transformEntity(LivingEntity targetEntity, float partialTicks, boolean forceStanding) {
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

        final float headLerp = Mth.lerp(partialTicks, targetEntity.yHeadRotO, targetEntity.yHeadRot);
        final float bodyLerp = Mth.lerp(partialTicks, targetEntity.yBodyRotO, targetEntity.yBodyRot);
        final double headYaw = CONFIGS.headYaw.getValue(), headYawRange = CONFIGS.headYawRange.getValue();
        final double bodyYaw = CONFIGS.bodyYaw.getValue(), bodyYawRange = CONFIGS.bodyYawRange.getValue();
        final double pitch = CONFIGS.pitch.getValue(), pitchRange = CONFIGS.pitchRange.getValue();
        final float diff = Mth.wrapDegrees(headLerp - bodyLerp);
        final float pitchClamp = (float) (Math.clamp(Mth.lerp(partialTicks, targetEntity.xRotO, targetEntity.getXRot()), -pitchRange, pitchRange) + pitch);
        final RotationMode rotationMode = CONFIGS.rotationMode.getValue();

        final float bodyYawShift;
        if (rotationMode == RotationMode.LOCK) {
            // #30: clamp head/body yaw using relative head-to-body offset so rotation works regardless of compass facing
            final float headDelta = (float) Math.clamp(diff, -headYawRange, headYawRange);
            final float headClamp = (float) (headYaw + headDelta);
            final float bodyClamp = (float) (bodyYaw + Math.clamp(headDelta - diff, -bodyYawRange, bodyYawRange));
            targetEntity.yHeadRot = targetEntity.yHeadRotO = 180 - headClamp;
            targetEntity.yBodyRot = targetEntity.yBodyRotO = 180 - bodyClamp;
            bodyYawShift = Mth.wrapDegrees(180 - bodyClamp - bodyLerp);
        } else if (rotationMode == RotationMode.SMOOTH_LOCK) {
            // Smoothly follow turning relative to virtual referenceYaw, easing back to face forward
            final float bodyDelta = Math.clamp(Mth.wrapDegrees(bodyLerp - smoothReferenceYaw), -90.0F, 90.0F);
            final float headDelta = Math.clamp(bodyDelta + diff, -120.0F, 120.0F);
            final float headClamp = (float) (headYaw + headDelta);
            final float bodyClamp = (float) (bodyYaw + bodyDelta);
            targetEntity.yHeadRot = targetEntity.yHeadRotO = 180 - headClamp;
            targetEntity.yBodyRot = targetEntity.yBodyRotO = 180 - bodyClamp;
            bodyYawShift = Mth.wrapDegrees(180 - bodyClamp - bodyLerp);
        } else {
            bodyYawShift = 0;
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
        return bodyYawShift;
    }

    //? if >=1.21.8 {
    //? if >=26.1 {
    private void extractPaperdoll(GuiGraphicsExtractor graphics, EntityRenderState target, Vector3f offset,
                                  @Nullable EntityRenderState vehicle, @Nullable Vector3f offset2, float visibility) {
    //?} else if >=1.21.10 {
    /*private void extractPaperdoll(GuiGraphics graphics, EntityRenderState target, Vector3f offset,
                                  @Nullable EntityRenderState vehicle, @Nullable Vector3f offset2, float visibility) {
    *///?} else {
    /*private void extractPaperdoll(GuiGraphics graphics, EntityRenderState target, Vector3f offset,
                                  @Nullable EntityRenderState vehicle, @Nullable Vector3f offset2,
                                  int lightCoords, int vehicleLightCoords, float visibility) {
    *///?}
        var scaledWidth = minecraft.getWindow().getGuiScaledWidth();
        var scaledHeight = minecraft.getWindow().getGuiScaledHeight();

        var size = CONFIGS.size.getValue() * scaledHeight;
        var posX = computeSlidePosX(CONFIGS.offsetX.getValue() * scaledWidth, size, scaledWidth, visibility);
        var posY = computeSlidePosY(CONFIGS.offsetY.getValue() * scaledHeight, size, scaledHeight, visibility);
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
            RotationMode mode = CONFIGS.rotationMode.getValue();
            if (mode == RotationMode.LOCK) {
                boat.yRot = 0;
            } else if (mode == RotationMode.SMOOTH_LOCK) {
                boat.yRot = Mth.wrapDegrees(boat.yRot - 180.0F);
            }
        }

        // different renderState, offset, pose; same rotation, pos, size
        ModRenderState renderState = new ModRenderState(
                target,
                offset,
                pose1,
                vehicle,
                offset2,
                pose,
                new Quaternionf(configRot).conjugate(),
                (float) posX,
                (float) posY,
                scaledWidth,
                scaledHeight,
                (float) size,
                (float) Math.toRadians(lightDegree),
                smoothstep(visibility),
                //? if <1.21.10 {
                /*CONFIGS.mirrored.getValue(),
                lightCoords,
                vehicleLightCoords
                *///?} else {
                CONFIGS.mirrored.getValue()
                //?}
        );
        //? if >=26.1 {
        graphics.guiRenderState.addPicturesInPictureState(renderState);
        //?} else {
        /*graphics.guiRenderState.submitPicturesInPictureState(renderState);
        *///?}
    }

    private EntityRenderState extractRenderState(Entity targetEntity, float partialTicks, boolean forceStanding) {
        EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        EntityRenderer<? super Entity, ?> entityRenderer = entityRenderDispatcher.getRenderer(targetEntity);
        EntityRenderState state = entityRenderer.createRenderState(targetEntity, partialTicks);
        //? if >=1.21.10 {
        state.lightCoords = getLight(targetEntity, partialTicks);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        //?}

        // disable fire effect and text rendered on entity (including Tweakeroo FreeCam nameTag)
        state.nameTag = null;
        //? if >=26.1 {
        state.scoreText = null;
        state.displayFireAnimation = false;
        sanitizeRenderState(state, forceStanding);
        //?} else if <1.21.11 {
        /*state.displayFireAnimation = false;
        state.hitboxesRenderState = null;
        *///?}

        return state;
    }
    //?} else {
    /*private void performRenderingLegacy(Entity targetEntity, double posX, double posY, double size, boolean mirror,
                                        Vector3f offset, double lightDegree, float partialTicks, MultiBufferSource multiBufferSource, boolean isTarget) {
        EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();

        PoseStack poseStack = createLegacyPoseStack();
        poseStack.mulPose(Axis.YP.rotationDegrees(-(float) lightDegree - 180));
        // Shift the doll forward along eye Z (negated by modelViewStack's Z flip) so laid-down
        // or deeply rotated poses stay strictly in front of the z=0 GUI/preview background plane.
        double zOffset = Math.min(4000.0, Math.max(250.0, size * 3.0));
        poseStack.translate((mirror ? -1 : 1) * posX, posY, -zOffset);
        poseStack.scale((float) size, (float) size, (float) size);
        Quaternionf zRot = new Quaternionf().rotateZ((float) Math.PI);

        Quaternionf xyzRot = new Quaternionf().rotateXYZ(
                (float) Math.toRadians(CONFIGS.rotationX.getValue()),
                (float) Math.toRadians(CONFIGS.rotationY.getValue()),
                (float) Math.toRadians(CONFIGS.rotationZ.getValue()));

        zRot.mul(xyzRot);
        poseStack.mulPose(zRot);

        if (isLegacyBoat(targetEntity)) {
            poseStack.mulPose(new Quaternionf().rotateY((float) Math.toRadians(180)));
        }

        xyzRot.conjugate();
        entityRenderDispatcher.overrideCameraOrientation(xyzRot);

        dispatchLegacyEntityRender(entityRenderDispatcher, targetEntity, offset, partialTicks, poseStack, multiBufferSource, isTarget);
    }
    *///?}

    private String cachedVehicleBlacklistRaw;
    private List<String> cachedVehicleBlacklistEntries = List.of();

    private boolean isVehicleBlacklisted(Entity vehicle) {
        String raw = CONFIGS.vehicleBlacklist.getValue();
        if (raw == null || raw.isBlank()) return false;
        if (!raw.equals(cachedVehicleBlacklistRaw)) {
            List<String> parsed = new ArrayList<>();
            for (String token : raw.split("[,;\\s]+")) {
                String trimmed = token.trim().toLowerCase(Locale.ROOT);
                if (!trimmed.isEmpty()) parsed.add(trimmed);
            }
            cachedVehicleBlacklistEntries = parsed;
            cachedVehicleBlacklistRaw = raw;
        }
        if (cachedVehicleBlacklistEntries.isEmpty()) return false;
        String id = EntityType.getKey(vehicle.getType()).toString().toLowerCase(Locale.ROOT);
        for (String pattern : cachedVehicleBlacklistEntries) {
            if (pattern.endsWith("*")) {
                if (id.startsWith(pattern.substring(0, pattern.length() - 1))) return true;
            } else if (id.equals(pattern)) {
                return true;
            }
        }
        return false;
    }

    //? if >=1.21.4 && <1.21.8 {
    /*public interface LockedPaperDoll {
    }

    public static class PaperDollPoseStack extends PoseStack implements LockedPaperDoll {
    }

    private static boolean isLegacyBoat(Entity entity) {
        return entity instanceof AbstractBoat;
    }
    *///?} else if <1.21.4 {
    /*private static boolean isLegacyBoat(Entity entity) {
        return entity instanceof Boat;
    }
    *///?}

    //? if =1.21.5 {
    /*private static void applyLegacyModelViewMatrix() {
    }

    private static PoseStack createLegacyPoseStack() {
        return new PaperDollPoseStack();
    }

    private static void renderLegacyBatch(GuiGraphics guiGraphics, MultiBufferSource.BufferSource bufferSource, Consumer<MultiBufferSource> renderAction) {
        guiGraphics.drawSpecial(renderAction);
    }

    private static void dispatchLegacyEntityRender(EntityRenderDispatcher dispatcher, Entity targetEntity, Vector3f offset, float partialTicks, PoseStack poseStack, MultiBufferSource multiBufferSource, boolean isTarget) {
        if (isTarget && CONFIGS.armorDisplay.getValue() != ArmorDisplayMode.SHOW) {
            EntityRenderer<? super Entity, ?> renderer = dispatcher.getRenderer(targetEntity);
            EntityRenderState state = renderer.createRenderState(targetEntity, partialTicks);
            applyArmorDisplay(state);
            dispatcher.render(state, offset.x, offset.y, offset.z, poseStack, multiBufferSource, getLight(targetEntity, partialTicks));
            return;
        }
        dispatcher.render(targetEntity, offset.x, offset.y, offset.z, partialTicks, poseStack, multiBufferSource, getLight(targetEntity, partialTicks));
    }
    *///?} else if =1.21.4 {
    /*private static void applyLegacyModelViewMatrix() {
    }

    private static PoseStack createLegacyPoseStack() {
        return new PaperDollPoseStack();
    }

    private static void renderLegacyBatch(GuiGraphics guiGraphics, MultiBufferSource.BufferSource bufferSource, Consumer<MultiBufferSource> renderAction) {
        guiGraphics.drawSpecial(renderAction);
    }

    private static void dispatchLegacyEntityRender(EntityRenderDispatcher dispatcher, Entity targetEntity, Vector3f offset, float partialTicks, PoseStack poseStack, MultiBufferSource multiBufferSource, boolean isTarget) {
        renderWithLegacyArmorMask(targetEntity, isTarget, () ->
                dispatcher.render(targetEntity, offset.x, offset.y, offset.z, partialTicks, poseStack, multiBufferSource, getLight(targetEntity, partialTicks)));
    }
    *///?} else if <1.21.4 {
    /*private static void applyLegacyModelViewMatrix() {
        RenderSystem.applyModelViewMatrix();
    }

    private static PoseStack createLegacyPoseStack() {
        return new PoseStack();
    }

    @SuppressWarnings("deprecation")
    private static void renderLegacyBatch(GuiGraphics guiGraphics, MultiBufferSource.BufferSource bufferSource, Consumer<MultiBufferSource> renderAction) {
        RenderSystem.runAsFancy(() -> {
            renderAction.accept(bufferSource);
            bufferSource.endBatch();
        });
    }

    private static void dispatchLegacyEntityRender(EntityRenderDispatcher dispatcher, Entity targetEntity, Vector3f offset, float partialTicks, PoseStack poseStack, MultiBufferSource multiBufferSource, boolean isTarget) {
        RotationMode mode = CONFIGS.rotationMode.getValue();
        final float rotationYaw = mode == RotationMode.UNLOCK
                ? targetEntity.getYRot()
                : mode == RotationMode.SMOOTH_LOCK
                ? Mth.wrapDegrees(targetEntity.getYRot() - 180.0F)
                : 0.0F;
        renderWithLegacyArmorMask(targetEntity, isTarget, () ->
                dispatcher.render(targetEntity, offset.x, offset.y, offset.z, rotationYaw, partialTicks, poseStack, multiBufferSource, getLight(targetEntity, partialTicks)));
    }
    *///?}

    //? if <1.21.5 {
    /*private static void renderWithLegacyArmorMask(Entity targetEntity, boolean isTarget, Runnable renderAction) {
        ArmorDisplayMode armorMode = CONFIGS.armorDisplay.getValue();
        if (!isTarget || armorMode == ArmorDisplayMode.SHOW || !(targetEntity instanceof Player player)) {
            renderAction.run();
            return;
        }
        var armor = player.getInventory().armor;
        ItemStack[] saved = new ItemStack[]{armor.get(0), armor.get(1), armor.get(2), armor.get(3)};
        armor.set(3, ItemStack.EMPTY);
        if (armorMode == ArmorDisplayMode.HIDE_ALL) {
            armor.set(0, ItemStack.EMPTY);
            armor.set(1, ItemStack.EMPTY);
            armor.set(2, ItemStack.EMPTY);
        }
        try {
            renderAction.run();
        } finally {
            for (int i = 0; i < 4; i++) {
                armor.set(i, saved[i]);
            }
        }
    }
    *///?}

    //? if >=26.3 {
    private static void sanitizeRenderState(EntityRenderState state, boolean forceStanding) {
        if (state instanceof BoatRenderState boatState) {
            boatState.isUnderWater = true;
        }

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
}
