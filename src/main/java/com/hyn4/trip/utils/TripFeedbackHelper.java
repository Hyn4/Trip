package com.hyn4.trip.utils;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.*;
import com.hypixel.hytale.protocol.packets.camera.CameraShakeEffect;
import com.hypixel.hytale.protocol.packets.camera.SetServerCamera;
import com.hypixel.hytale.server.core.asset.type.blockparticle.config.BlockParticleSet;
import com.hypixel.hytale.server.core.asset.type.blocksound.config.BlockSoundSet;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.particle.config.ParticleSystem;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.entity.AnimationUtils;
import com.hypixel.hytale.server.core.entity.entities.player.CameraManager;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hyn4.trip.config.TripConfig;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Map;

public final class TripFeedbackHelper {

    private static final BlockParticleEvent[] PARTICLE_PRIORITY = {
            BlockParticleEvent.HardLand,
            BlockParticleEvent.SoftLand,
            BlockParticleEvent.Sprint,
            BlockParticleEvent.Walk
    };

    private static final BlockSoundEvent[] SOUND_PRIORITY = {
            BlockSoundEvent.Land,
            BlockSoundEvent.Hit,
            BlockSoundEvent.Walk
    };

    private TripFeedbackHelper() {
    }

    public static void applyTripCamera(@Nonnull PlayerRef playerRef, @Nonnull TripConfig config) {
        ServerCameraSettings cam = new ServerCameraSettings();
        cam.isFirstPerson = true;
        cam.eyeOffset = true;
        cam.allowPitchControls = true;
        cam.displayReticle = true;
        cam.displayCursor = false;
        cam.positionLerpSpeed = 0.25f;
        cam.attachedToType = AttachedToType.LocalPlayer;
        cam.positionType = PositionType.AttachedToPlusOffset;
        cam.positionOffset = new Position(0.0, config.getCameraEyeDropOffset(), 0.0);
        cam.rotationType = RotationType.AttachedToPlusOffset;
        cam.canMoveType = CanMoveType.AttachedToLocalPlayer;
        cam.applyMovementType = ApplyMovementType.CharacterController;
        cam.applyLookType = ApplyLookType.LocalPlayerLookOrientation;
        cam.mouseInputType = MouseInputType.LookAtTarget;

        playerRef.getPacketHandler().writeNoCache(new SetServerCamera(ClientCameraView.Custom, true, cam));
        sendShake(playerRef, config.getCameraShakeIntensity());
    }

    public static void sendShake(@Nonnull PlayerRef playerRef, float intensity) {
        if (intensity <= 0f) {
            return;
        }
        playerRef.getPacketHandler().writeNoCache(new CameraShakeEffect(1, intensity, AccumulationMode.Sum));
    }

    public static void resetTripCamera(@Nonnull Ref<EntityStore> entityRef,
                                       @Nonnull PlayerRef playerRef,
                                       @Nonnull ComponentAccessor<EntityStore> accessor) {
        CameraManager cameraManager = accessor.getComponent(entityRef, CameraManager.getComponentType());
        if (cameraManager != null) {
            cameraManager.resetCamera(playerRef);
        } else {
            playerRef.getPacketHandler().writeNoCache(new SetServerCamera(ClientCameraView.Custom, false, null));
        }
    }

    public static void playImpactEffects(@Nonnull Ref<EntityStore> entityRef,
                                         @Nonnull Vector3dc pos,
                                         @Nullable BlockType groundBlock,
                                         @Nonnull TripConfig config,
                                         float shakeMultiplier,
                                         @Nonnull ComponentAccessor<EntityStore> accessor) {
        String particleId = resolveParticleSystemId(groundBlock, config);
        if (particleId != null) {
            ParticleUtil.spawnParticleEffect(particleId, pos, accessor);
        }

        int soundIndex = resolveSoundEventIndex(groundBlock, config);
        if (soundIndex > 0) {
            SoundUtil.playSoundEvent3d(soundIndex, SoundCategory.SFX, new Vector3d(pos), accessor);
        }

        String animationId = config.getCustomAnimationId();
        if (animationId != null && !animationId.isBlank() && shakeMultiplier <= 1.01f) {
            AnimationUtils.playAnimation(entityRef, AnimationSlot.Action, animationId, true, accessor);
        }
    }

    @Nullable
    private static String resolveParticleSystemId(@Nullable BlockType groundBlock, @Nonnull TripConfig config) {
        String custom = config.getCustomParticleSystemId();
        if (custom != null && !custom.isBlank()) {
            if (ParticleSystem.getAssetMap().getAsset(custom) != null) {
                return custom;
            }
        }
        if (groundBlock == null) {
            return null;
        }
        String particleSetId = groundBlock.getBlockParticleSetId();
        if (particleSetId == null || particleSetId.isBlank()) {
            return null;
        }
        BlockParticleSet particleSet = BlockParticleSet.getAssetMap().getAsset(particleSetId);
        if (particleSet == null) {
            return null;
        }
        Map<BlockParticleEvent, String> ids = particleSet.getParticleSystemIds();
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        for (BlockParticleEvent event : PARTICLE_PRIORITY) {
            String id = ids.get(event);
            if (id != null && !id.isBlank()) {
                return id;
            }
        }
        return null;
    }

    private static int resolveSoundEventIndex(@Nullable BlockType groundBlock, @Nonnull TripConfig config) {
        String custom = config.getCustomSoundEventId();
        if (custom != null && !custom.isBlank()) {
            int idx = SoundEvent.getAssetMap().getIndex(custom);
            if (idx != SoundEvent.EMPTY_ID && idx != Integer.MIN_VALUE) {
                return idx;
            }
        }
        if (groundBlock == null) {
            return SoundEvent.EMPTY_ID;
        }
        BlockSoundSet soundSet = BlockSoundSet.getAssetMap().getAsset(groundBlock.getBlockSoundSetIndex());
        if (soundSet == null) {
            return SoundEvent.EMPTY_ID;
        }
        Object2IntMap<BlockSoundEvent> indices = soundSet.getSoundEventIndices();
        if (indices == null || indices.isEmpty()) {
            return SoundEvent.EMPTY_ID;
        }
        for (BlockSoundEvent event : SOUND_PRIORITY) {
            int idx = indices.getOrDefault(event, SoundEvent.EMPTY_ID);
            if (idx != SoundEvent.EMPTY_ID && idx != Integer.MIN_VALUE && idx > 0) {
                return idx;
            }
        }
        return SoundEvent.EMPTY_ID;
    }
}
