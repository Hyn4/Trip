package com.hyn4.trip.systems;

import com.hypixel.hytale.component.*;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.protocol.AnimationSlot;
import com.hypixel.hytale.protocol.ChangeVelocityType;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.protocol.MovementSettings;
import com.hypixel.hytale.protocol.MovementStates;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.entity.AnimationUtils;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
import com.hypixel.hytale.server.core.entity.movement.MovementStatesComponent;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageModule;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageSystems;
import com.hypixel.hytale.server.core.modules.physics.component.Velocity;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hyn4.trip.components.TripComponent;
import com.hyn4.trip.config.TripConfig;
import com.hyn4.trip.events.PlayerTripEvent;
import com.hyn4.trip.utils.TripFeedbackHelper;
import com.hyn4.trip.utils.TripPhysicsMath;
import com.hyn4.trip.utils.WorldSurfaceHelper;
import org.joml.Vector3d;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public class TripSystem extends EntityTickingSystem<EntityStore> {

    private static final double MIN_SPRINT_SPEED = 1.5;
    private static final double FORCED_FALLBACK_SPEED = 3.5;

    private static final Query<EntityStore> QUERY = Query.and(
            PlayerRef.getComponentType(),
            Player.getComponentType(),
            TransformComponent.getComponentType(),
            Velocity.getComponentType(),
            MovementStatesComponent.getComponentType(),
            MovementManager.getComponentType(),
            TripComponent.getComponentType()
    );

    private final Supplier<TripConfig> configSupplier;

    public TripSystem(@Nonnull Supplier<TripConfig> configSupplier) {
        this.configSupplier = configSupplier;
    }

    @Nullable
    @Override
    public SystemGroup<EntityStore> getGroup() {
        return DamageModule.get().getGatherDamageGroup();
    }

    @Override
    public boolean isParallel(int archetypeChunkSize, int taskCount) {
        // Chunk lookups in WorldSurfaceHelper must run on the world thread.
        return false;
    }

    @Nonnull
    @Override
    public Query<EntityStore> getQuery() {
        return QUERY;
    }

    @Override
    public void tick(float dt,
                     int index,
                     @Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
                     @Nonnull Store<EntityStore> store,
                     @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        if (!Float.isFinite(dt) || dt <= 0f) {
            return;
        }

        TripConfig config = configSupplier.get();
        if (config == null) {
            return;
        }

        PlayerRef playerRef = archetypeChunk.getComponent(index, PlayerRef.getComponentType());
        Player player = archetypeChunk.getComponent(index, Player.getComponentType());
        TransformComponent transform = archetypeChunk.getComponent(index, TransformComponent.getComponentType());
        Velocity velocity = archetypeChunk.getComponent(index, Velocity.getComponentType());
        MovementStatesComponent movementStatesComp = archetypeChunk.getComponent(index, MovementStatesComponent.getComponentType());
        MovementManager movementManager = archetypeChunk.getComponent(index, MovementManager.getComponentType());
        TripComponent trip = archetypeChunk.getComponent(index, TripComponent.getComponentType());

        if (playerRef == null || player == null || transform == null || velocity == null
                || movementStatesComp == null || movementManager == null || trip == null) {
            return;
        }

        World world = commandBuffer.getExternalData().getWorld();
        Ref<EntityStore> entityRef = archetypeChunk.getReferenceTo(index);
        MovementStates states = movementStatesComp.getMovementStates();
        Vector3d pos = transform.getPosition();

        double estVx = 0.0;
        double estVz = 0.0;
        double dy = 0.0;
        if (trip.hasLastPos()) {
            estVx = (pos.x - trip.getLastPosX()) / dt;
            estVz = (pos.z - trip.getLastPosZ()) / dt;
            dy = pos.y - trip.getLastPosY();
        }
        trip.updateLastPos(pos.x, pos.y, pos.z);

        if (trip.getCooldownRemaining() > 0f) {
            trip.setCooldownRemaining(Math.max(0f, trip.getCooldownRemaining() - dt));
        }

        if (trip.isTripped()) {
            tickTrippedState(dt, index, archetypeChunk, commandBuffer, world, entityRef,
                    playerRef, velocity, states, movementManager, trip, config, pos);
            return;
        }

        boolean forced = trip.consumeForcedTrip();
        if (!forced) {
            if (!canRandomlyTrip(config, trip, player, states, velocity, estVx, estVz)) {
                return;
            }
        }

        BlockType groundBlock = WorldSurfaceHelper.getGroundBlockUnderPlayer(world, pos);
        String blockId = groundBlock != null ? groundBlock.getId() : "Air";
        TripPhysicsMath.SurfaceCategory surfaceCategory = TripPhysicsMath.classifyBlockId(blockId);
        boolean steppingDown = dy < -0.05 && dy > -1.25;
        double surfaceMultiplier = TripPhysicsMath.computeSurfaceMultiplier(surfaceCategory, steppingDown, config);

        if (!forced) {
            double probability = TripPhysicsMath.computeTickTripProbability(
                    config.getBaseChancePerSecond(), surfaceMultiplier, dt);
            if (ThreadLocalRandom.current().nextDouble() >= probability) {
                return;
            }
        }

        Vector3d initialSlide = resolveInitialSlideVelocity(
                archetypeChunk, index, transform, velocity, estVx, estVz, forced, config.getMomentumMultiplier());

        PlayerTripEvent.TripReason reason = forced
                ? PlayerTripEvent.TripReason.COMMAND
                : PlayerTripEvent.TripReason.RANDOM_SPRINT;

        PlayerTripEvent event = new PlayerTripEvent(
                entityRef,
                reason,
                initialSlide,
                (float) config.getTripDurationSeconds(),
                config.getScrapeDamage(),
                blockId,
                surfaceMultiplier
        );
        PlayerTripEvent.dispatch(event);
        if (event.isCancelled()) {
            if (forced) {
                playerRef.sendMessage(Message.raw("[Trip] Tropeço cancelado por outro mod."));
            }
            return;
        }

        startTripState(index, archetypeChunk, commandBuffer, entityRef, playerRef, velocity,
                states, movementManager, trip, config, pos, groundBlock, event);
    }

    private boolean canRandomlyTrip(@Nonnull TripConfig config,
                                    @Nonnull TripComponent trip,
                                    @Nonnull Player player,
                                    @Nonnull MovementStates states,
                                    @Nonnull Velocity velocity,
                                    double estVx,
                                    double estVz) {
        if (!config.isEnabled() || !trip.isPersonalEnabled()) {
            return false;
        }
        if (config.isDisableInCreative() && player.getGameMode() == GameMode.Creative) {
            return false;
        }
        if (trip.getCooldownRemaining() > 0f) {
            return false;
        }
        if (!states.sprinting || !states.onGround) {
            return false;
        }
        if (states.flying || states.swimming || states.inFluid || states.climbing
                || states.mounting || states.sitting || states.sleeping || states.passenger) {
            return false;
        }

        Vector3d clientVel = velocity.getClientVelocity();
        double clientSpeed = TripPhysicsMath.horizontalSpeed(clientVel.x, clientVel.z);
        double estSpeed = TripPhysicsMath.horizontalSpeed(estVx, estVz);
        return Math.max(clientSpeed, estSpeed) > MIN_SPRINT_SPEED;
    }

    private Vector3d resolveInitialSlideVelocity(@Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
                                                 int index,
                                                 @Nonnull TransformComponent transform,
                                                 @Nonnull Velocity velocity,
                                                 double estVx,
                                                 double estVz,
                                                 boolean forced,
                                                 double momentumMultiplier) {
        Vector3d clientVel = velocity.getClientVelocity();
        double vx = clientVel.x;
        double vz = clientVel.z;

        if (TripPhysicsMath.horizontalSpeed(vx, vz) < 0.2) {
            vx = estVx;
            vz = estVz;
        }

        if (forced && TripPhysicsMath.horizontalSpeed(vx, vz) < 0.2) {
            HeadRotation headRotation = archetypeChunk.getComponent(index, HeadRotation.getComponentType());
            float yaw = headRotation != null ? headRotation.getRotation().yaw() : transform.getRotation().yaw();
            vx = -Math.sin(yaw) * FORCED_FALLBACK_SPEED;
            vz = -Math.cos(yaw) * FORCED_FALLBACK_SPEED;
        }

        return new Vector3d(vx * momentumMultiplier, 0.0, vz * momentumMultiplier);
    }

    private void startTripState(int index,
                                @Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
                                @Nonnull CommandBuffer<EntityStore> commandBuffer,
                                @Nonnull Ref<EntityStore> entityRef,
                                @Nonnull PlayerRef playerRef,
                                @Nonnull Velocity velocity,
                                @Nonnull MovementStates states,
                                @Nonnull MovementManager movementManager,
                                @Nonnull TripComponent trip,
                                @Nonnull TripConfig config,
                                @Nonnull Vector3d pos,
                                @Nullable BlockType groundBlock,
                                @Nonnull PlayerTripEvent event) {
        float duration = Math.max(0.1f, event.getDurationSeconds());
        Vector3d slide = event.getInitialSlideVelocity();
        trip.startTrip(duration, slide, event.getSurfaceBlockId());

        // Lock player movement and jumping while keeping look/camera controls free.
        MovementSettings settings = movementManager.getSettings();
        settings.baseSpeed = 0.0f;
        settings.jumpForce = 0.0f;
        settings.forwardWalkSpeedMultiplier = 0.0f;
        settings.backwardWalkSpeedMultiplier = 0.0f;
        settings.strafeWalkSpeedMultiplier = 0.0f;
        settings.forwardRunSpeedMultiplier = 0.0f;
        settings.backwardRunSpeedMultiplier = 0.0f;
        settings.strafeRunSpeedMultiplier = 0.0f;
        settings.forwardSprintSpeedMultiplier = 0.0f;
        settings.forwardCrouchSpeedMultiplier = 0.0f;
        settings.backwardCrouchSpeedMultiplier = 0.0f;
        settings.strafeCrouchSpeedMultiplier = 0.0f;
        settings.minFallSpeedToEngageRoll = Float.MAX_VALUE;
        movementManager.update(playerRef.getPacketHandler());

        // Preserve horizontal momentum with a subtle hop on impact.
        double targetY = states.onGround ? 1.8 : velocity.getClientVelocity().y();
        velocity.addInstruction(new Vector3d(slide.x, targetY, slide.z), null, ChangeVelocityType.Set);

        if (event.getScrapeDamage() > 0f) {
            applyTripDamage(index, archetypeChunk, commandBuffer, event.getScrapeDamage());
        }

        TripFeedbackHelper.applyTripCamera(playerRef, config);
        TripFeedbackHelper.playImpactEffects(entityRef, pos, groundBlock, config, 1.0f, commandBuffer);
    }

    private void tickTrippedState(float dt,
                                  int index,
                                  @Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
                                  @Nonnull CommandBuffer<EntityStore> commandBuffer,
                                  @Nonnull World world,
                                  @Nonnull Ref<EntityStore> entityRef,
                                  @Nonnull PlayerRef playerRef,
                                  @Nonnull Velocity velocity,
                                  @Nonnull MovementStates states,
                                  @Nonnull MovementManager movementManager,
                                  @Nonnull TripComponent trip,
                                  @Nonnull TripConfig config,
                                  @Nonnull Vector3d pos) {
        trip.setRemainingTripTime(trip.getRemainingTripTime() - dt);

        Vector3d slide = trip.getSlideVelocity();
        TripPhysicsMath.decaySlideVelocity(slide, config.getSlideFrictionPerSecond(), dt);

        double speed = TripPhysicsMath.horizontalSpeed(slide.x, slide.z);
        if (!trip.isWallImpactDealt()
                && config.getWallImpactDamage() > 0f
                && speed >= config.getWallImpactMinSpeed()
                && WorldSurfaceHelper.isSolidWallAhead(world, pos, slide.x, slide.z)) {
            trip.setWallImpactDealt(true);
            slide.x *= -0.15;
            slide.z *= -0.15;
            speed = TripPhysicsMath.horizontalSpeed(slide.x, slide.z);

            applyTripDamage(index, archetypeChunk, commandBuffer, config.getWallImpactDamage());
            TripFeedbackHelper.sendShake(playerRef, config.getCameraShakeIntensity() * 1.5f);
            BlockType groundBlock = WorldSurfaceHelper.getGroundBlockUnderPlayer(world, pos);
            TripFeedbackHelper.playImpactEffects(entityRef, pos, groundBlock, config, 1.5f, commandBuffer);
        }

        if (speed > 0.12) {
            double targetY = states.onGround ? Math.min(0.0, velocity.getClientVelocity().y()) : velocity.getClientVelocity().y();
            velocity.addInstruction(new Vector3d(slide.x, targetY, slide.z), null, ChangeVelocityType.Set);
        }

        if (trip.getRemainingTripTime() <= 0f) {
            trip.endTrip((float) config.getCooldownSeconds());
            movementManager.applyDefaultSettings();
            movementManager.update(playerRef.getPacketHandler());
            TripFeedbackHelper.resetTripCamera(entityRef, playerRef, commandBuffer);

            String customAnimation = config.getCustomAnimationId();
            if (customAnimation != null && !customAnimation.isBlank()) {
                AnimationUtils.stopAnimation(entityRef, AnimationSlot.Action, true, commandBuffer);
            }
        }
    }

    private void applyTripDamage(int index,
                                 @Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
                                 @Nonnull CommandBuffer<EntityStore> commandBuffer,
                                 float amount) {
        if (amount <= 0f) {
            return;
        }
        DamageCause cause = resolveDamageCause();
        if (cause == null) {
            return;
        }
        Damage damage = new Damage(Damage.NULL_SOURCE, cause, amount);
        DamageSystems.executeDamage(index, archetypeChunk, commandBuffer, damage);
    }

    @Nullable
    private static DamageCause resolveDamageCause() {
        var map = DamageCause.getAssetMap();
        DamageCause fall = map.getAsset("Fall");
        if (fall != null) {
            return fall;
        }
        DamageCause environment = map.getAsset("Environment");
        if (environment != null) {
            return environment;
        }
        return DamageCause.OUT_OF_WORLD;
    }
}
