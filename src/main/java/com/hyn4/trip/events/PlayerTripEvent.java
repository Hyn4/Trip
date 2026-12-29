package com.hyn4.trip.events;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.event.ICancellable;
import com.hypixel.hytale.event.IEvent;
import com.hypixel.hytale.event.IEventDispatcher;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

import javax.annotation.Nonnull;

public class PlayerTripEvent implements IEvent<Void>, ICancellable {

    public enum TripReason {
        RANDOM_SPRINT,
        COMMAND
    }

    private final Ref<EntityStore> playerRef;
    private final TripReason reason;
    private final Vector3d initialSlideVelocity;
    private float durationSeconds;
    private float scrapeDamage;
    private final String surfaceBlockId;
    private final double surfaceMultiplier;
    private boolean cancelled;

    public PlayerTripEvent(@Nonnull Ref<EntityStore> playerRef,
                           @Nonnull TripReason reason,
                           @Nonnull Vector3d initialSlideVelocity,
                           float durationSeconds,
                           float scrapeDamage,
                           @Nonnull String surfaceBlockId,
                           double surfaceMultiplier) {
        this.playerRef = playerRef;
        this.reason = reason;
        this.initialSlideVelocity = new Vector3d(initialSlideVelocity);
        this.durationSeconds = durationSeconds;
        this.scrapeDamage = scrapeDamage;
        this.surfaceBlockId = surfaceBlockId;
        this.surfaceMultiplier = surfaceMultiplier;
    }

    @Nonnull
    public static PlayerTripEvent dispatch(@Nonnull PlayerTripEvent event) {
        IEventDispatcher<PlayerTripEvent, PlayerTripEvent> dispatcher =
                HytaleServer.get().getEventBus().dispatchFor(PlayerTripEvent.class);
        if (dispatcher.hasListener()) {
            dispatcher.dispatch(event);
        }
        return event;
    }

    @Nonnull
    public Ref<EntityStore> getPlayerRef() {
        return playerRef;
    }

    @Nonnull
    public TripReason getReason() {
        return reason;
    }

    @Nonnull
    public Vector3d getInitialSlideVelocity() {
        return initialSlideVelocity;
    }

    public float getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(float durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public float getScrapeDamage() {
        return scrapeDamage;
    }

    public void setScrapeDamage(float scrapeDamage) {
        this.scrapeDamage = scrapeDamage;
    }

    @Nonnull
    public String getSurfaceBlockId() {
        return surfaceBlockId;
    }

    public double getSurfaceMultiplier() {
        return surfaceMultiplier;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
