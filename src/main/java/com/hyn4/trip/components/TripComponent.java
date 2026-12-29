package com.hyn4.trip.components;

import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

import javax.annotation.Nonnull;

public class TripComponent implements Component<EntityStore> {

    private static ComponentType<EntityStore, TripComponent> TYPE;

    public static void setComponentType(ComponentType<EntityStore, TripComponent> type) {
        TYPE = type;
    }

    public static ComponentType<EntityStore, TripComponent> getComponentType() {
        return TYPE;
    }

    private boolean personalEnabled = true;
    private boolean tripped = false;
    private boolean pendingForcedTrip = false;
    private float remainingTripTime = 0f;
    private float cooldownRemaining = 0f;
    private final Vector3d slideVelocity = new Vector3d();
    private boolean wallImpactDealt = false;
    private double lastPosX;
    private double lastPosY;
    private double lastPosZ;
    private boolean hasLastPos = false;
    private String lastSurfaceId = "None";
    private int totalTrips = 0;

    public TripComponent() {
    }

    public TripComponent(@Nonnull TripComponent other) {
        this.personalEnabled = other.personalEnabled;
        this.tripped = other.tripped;
        this.pendingForcedTrip = other.pendingForcedTrip;
        this.remainingTripTime = other.remainingTripTime;
        this.cooldownRemaining = other.cooldownRemaining;
        this.slideVelocity.set(other.slideVelocity);
        this.wallImpactDealt = other.wallImpactDealt;
        this.lastPosX = other.lastPosX;
        this.lastPosY = other.lastPosY;
        this.lastPosZ = other.lastPosZ;
        this.hasLastPos = other.hasLastPos;
        this.lastSurfaceId = other.lastSurfaceId;
        this.totalTrips = other.totalTrips;
    }

    public void requestForcedTrip() {
        this.pendingForcedTrip = true;
    }

    public boolean consumeForcedTrip() {
        if (!pendingForcedTrip) {
            return false;
        }
        pendingForcedTrip = false;
        return true;
    }

    public void startTrip(float durationSeconds, @Nonnull Vector3d initialSlideVelocity, @Nonnull String surfaceId) {
        this.tripped = true;
        this.remainingTripTime = durationSeconds;
        this.slideVelocity.set(initialSlideVelocity.x, 0.0, initialSlideVelocity.z);
        this.wallImpactDealt = false;
        this.lastSurfaceId = surfaceId;
        this.totalTrips++;
    }

    public void endTrip(float cooldownSeconds) {
        this.tripped = false;
        this.remainingTripTime = 0f;
        this.slideVelocity.set(0.0, 0.0, 0.0);
        this.wallImpactDealt = false;
        this.cooldownRemaining = Math.max(0f, cooldownSeconds);
    }

    public boolean isPersonalEnabled() {
        return personalEnabled;
    }

    public void setPersonalEnabled(boolean personalEnabled) {
        this.personalEnabled = personalEnabled;
    }

    public boolean isTripped() {
        return tripped;
    }

    public void setTripped(boolean tripped) {
        this.tripped = tripped;
    }

    public boolean isPendingForcedTrip() {
        return pendingForcedTrip;
    }

    public float getRemainingTripTime() {
        return remainingTripTime;
    }

    public void setRemainingTripTime(float remainingTripTime) {
        this.remainingTripTime = remainingTripTime;
    }

    public float getCooldownRemaining() {
        return cooldownRemaining;
    }

    public void setCooldownRemaining(float cooldownRemaining) {
        this.cooldownRemaining = cooldownRemaining;
    }

    @Nonnull
    public Vector3d getSlideVelocity() {
        return slideVelocity;
    }

    public boolean isWallImpactDealt() {
        return wallImpactDealt;
    }

    public void setWallImpactDealt(boolean wallImpactDealt) {
        this.wallImpactDealt = wallImpactDealt;
    }

    public double getLastPosX() {
        return lastPosX;
    }

    public double getLastPosY() {
        return lastPosY;
    }

    public double getLastPosZ() {
        return lastPosZ;
    }

    public boolean hasLastPos() {
        return hasLastPos;
    }

    public void updateLastPos(double x, double y, double z) {
        this.lastPosX = x;
        this.lastPosY = y;
        this.lastPosZ = z;
        this.hasLastPos = true;
    }

    @Nonnull
    public String getLastSurfaceId() {
        return lastSurfaceId;
    }

    public void setLastSurfaceId(@Nonnull String lastSurfaceId) {
        this.lastSurfaceId = lastSurfaceId;
    }

    public int getTotalTrips() {
        return totalTrips;
    }

    @Nonnull
    @Override
    public Component<EntityStore> clone() {
        return new TripComponent(this);
    }
}
