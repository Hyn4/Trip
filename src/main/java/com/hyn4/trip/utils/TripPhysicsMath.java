package com.hyn4.trip.utils;

import com.hyn4.trip.config.TripConfig;
import org.joml.Vector3d;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Locale;

public final class TripPhysicsMath {

    public static final double SLIDE_STOP_THRESHOLD = 0.08;

    private TripPhysicsMath() {
    }

    public enum SurfaceCategory {
        NORMAL,
        ICE,
        MUD,
        SNOW
    }

    @Nonnull
    public static SurfaceCategory classifyBlockId(@Nullable String blockId) {
        if (blockId == null || blockId.isBlank()) {
            return SurfaceCategory.NORMAL;
        }
        String normalized = blockId.toLowerCase(Locale.ROOT);
        if (normalized.contains("ice")) {
            return SurfaceCategory.ICE;
        }
        if (normalized.contains("mud") || normalized.contains("slime") || normalized.contains("clay")) {
            return SurfaceCategory.MUD;
        }
        if (normalized.contains("snow") || normalized.contains("frost")) {
            return SurfaceCategory.SNOW;
        }
        return SurfaceCategory.NORMAL;
    }

    public static double computeSurfaceMultiplier(@Nonnull SurfaceCategory category, boolean steppingDown, @Nonnull TripConfig config) {
        double multiplier = switch (category) {
            case ICE -> config.getIceMultiplier();
            case MUD -> config.getMudMultiplier();
            case SNOW -> config.getSnowMultiplier();
            case NORMAL -> 1.0;
        };
        if (steppingDown) {
            multiplier *= config.getStepDownMultiplier();
        }
        return Math.max(0.0, multiplier);
    }

    public static double computeTickTripProbability(double baseChancePerSecond, double surfaceMultiplier, double dt) {
        if (!Double.isFinite(baseChancePerSecond) || !Double.isFinite(surfaceMultiplier) || !Double.isFinite(dt)) {
            return 0.0;
        }
        if (dt <= 0.0) {
            return 0.0;
        }
        double rate = Math.max(0.0, baseChancePerSecond) * Math.max(0.0, surfaceMultiplier);
        if (rate <= 0.0) {
            return 0.0;
        }
        double probability = 1.0 - Math.exp(-rate * dt);
        return Math.max(0.0, Math.min(1.0, probability));
    }

    public static void decaySlideVelocity(@Nonnull Vector3d slideVelocity, double frictionPerSecond, double dt) {
        if (!Double.isFinite(dt) || dt <= 0.0) {
            return;
        }
        double friction = Double.isFinite(frictionPerSecond) ? Math.max(0.0, frictionPerSecond) : 0.0;
        double decay = Math.exp(-friction * dt);
        slideVelocity.x *= decay;
        slideVelocity.z *= decay;
        if (horizontalSpeed(slideVelocity.x, slideVelocity.z) < SLIDE_STOP_THRESHOLD) {
            slideVelocity.x = 0.0;
            slideVelocity.z = 0.0;
        }
    }

    public static double horizontalSpeed(double vx, double vz) {
        return Math.hypot(vx, vz);
    }
}
