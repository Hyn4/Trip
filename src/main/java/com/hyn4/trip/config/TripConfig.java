package com.hyn4.trip.config;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class TripConfig {

    public static final BuilderCodec<TripConfig> CODEC = BuilderCodec.builder(TripConfig.class, TripConfig::new)
            .append(new KeyedCodec<>("Enabled", Codec.BOOLEAN),
                    (cfg, v) -> cfg.enabled = v,
                    cfg -> cfg.enabled)
            .documentation("Enables or disables random tripping globally.")
            .add()
            .append(new KeyedCodec<>("DisableInCreative", Codec.BOOLEAN),
                    (cfg, v) -> cfg.disableInCreative = v,
                    cfg -> cfg.disableInCreative)
            .documentation("When true, players in Creative mode will not trip randomly.")
            .add()
            .append(new KeyedCodec<>("BaseChancePerSecond", Codec.DOUBLE),
                    (cfg, v) -> cfg.baseChancePerSecond = v,
                    cfg -> cfg.baseChancePerSecond)
            .documentation("Base probability per second of tripping while sprinting on normal ground (e.g. 0.015 = ~1.5%/s).")
            .add()
            .append(new KeyedCodec<>("CooldownSeconds", Codec.DOUBLE),
                    (cfg, v) -> cfg.cooldownSeconds = v,
                    cfg -> cfg.cooldownSeconds)
            .documentation("Minimum cooldown in seconds after recovering from a trip.")
            .add()
            .append(new KeyedCodec<>("TripDurationSeconds", Codec.DOUBLE),
                    (cfg, v) -> cfg.tripDurationSeconds = v,
                    cfg -> cfg.tripDurationSeconds)
            .documentation("How long the player stays incapacitated on the ground in seconds.")
            .add()
            .append(new KeyedCodec<>("MomentumMultiplier", Codec.DOUBLE),
                    (cfg, v) -> cfg.momentumMultiplier = v,
                    cfg -> cfg.momentumMultiplier)
            .documentation("Multiplier applied to horizontal sprint velocity when entering a trip.")
            .add()
            .append(new KeyedCodec<>("SlideFrictionPerSecond", Codec.DOUBLE),
                    (cfg, v) -> cfg.slideFrictionPerSecond = v,
                    cfg -> cfg.slideFrictionPerSecond)
            .documentation("Exponential deceleration rate applied to horizontal slide velocity while tripped.")
            .add()
            .append(new KeyedCodec<>("ScrapeDamage", Codec.FLOAT),
                    (cfg, v) -> cfg.scrapeDamage = v,
                    cfg -> cfg.scrapeDamage)
            .documentation("Light damage applied when hitting the ground during a trip (0 to disable).")
            .add()
            .append(new KeyedCodec<>("WallImpactDamage", Codec.FLOAT),
                    (cfg, v) -> cfg.wallImpactDamage = v,
                    cfg -> cfg.wallImpactDamage)
            .documentation("Extra damage applied if a sliding tripped player hits a solid wall at speed (0 to disable).")
            .add()
            .append(new KeyedCodec<>("WallImpactMinSpeed", Codec.DOUBLE),
                    (cfg, v) -> cfg.wallImpactMinSpeed = v,
                    cfg -> cfg.wallImpactMinSpeed)
            .documentation("Minimum horizontal speed required to trigger wall impact damage during a slide.")
            .add()
            .append(new KeyedCodec<>("IceMultiplier", Codec.DOUBLE),
                    (cfg, v) -> cfg.iceMultiplier = v,
                    cfg -> cfg.iceMultiplier)
            .documentation("Trip chance multiplier when sprinting on ice blocks.")
            .add()
            .append(new KeyedCodec<>("MudMultiplier", Codec.DOUBLE),
                    (cfg, v) -> cfg.mudMultiplier = v,
                    cfg -> cfg.mudMultiplier)
            .documentation("Trip chance multiplier when sprinting on mud, slime, or clay blocks.")
            .add()
            .append(new KeyedCodec<>("SnowMultiplier", Codec.DOUBLE),
                    (cfg, v) -> cfg.snowMultiplier = v,
                    cfg -> cfg.snowMultiplier)
            .documentation("Trip chance multiplier when sprinting on snow or frost blocks.")
            .add()
            .append(new KeyedCodec<>("StepDownMultiplier", Codec.DOUBLE),
                    (cfg, v) -> cfg.stepDownMultiplier = v,
                    cfg -> cfg.stepDownMultiplier)
            .documentation("Trip chance multiplier when stepping down a ledge or stair while sprinting.")
            .add()
            .append(new KeyedCodec<>("CameraEyeDropOffset", Codec.DOUBLE),
                    (cfg, v) -> cfg.cameraEyeDropOffset = v,
                    cfg -> cfg.cameraEyeDropOffset)
            .documentation("Vertical camera offset applied while tripped (negative lowers the camera).")
            .add()
            .append(new KeyedCodec<>("CameraShakeIntensity", Codec.FLOAT),
                    (cfg, v) -> cfg.cameraShakeIntensity = v,
                    cfg -> cfg.cameraShakeIntensity)
            .documentation("Camera shake intensity on trip impact.")
            .add()
            .append(new KeyedCodec<>("CustomSoundEventId", Codec.STRING),
                    (cfg, v) -> cfg.customSoundEventId = v,
                    cfg -> cfg.customSoundEventId)
            .documentation("Optional SoundEvent ID override. Leave empty to use the block's native BlockSoundSet.")
            .add()
            .append(new KeyedCodec<>("CustomParticleSystemId", Codec.STRING),
                    (cfg, v) -> cfg.customParticleSystemId = v,
                    cfg -> cfg.customParticleSystemId)
            .documentation("Optional ParticleSystem ID override. Leave empty to use the block's native BlockParticleSet.")
            .add()
            .append(new KeyedCodec<>("CustomAnimationId", Codec.STRING),
                    (cfg, v) -> cfg.customAnimationId = v,
                    cfg -> cfg.customAnimationId)
            .documentation("Optional custom animation ID played on the Action slot when tripping.")
            .add()
            .build();

    private boolean enabled = true;
    private boolean disableInCreative = false;
    private double baseChancePerSecond = 0.015;
    private double cooldownSeconds = 30.0;
    private double tripDurationSeconds = 1.75;
    private double momentumMultiplier = 1.15;
    private double slideFrictionPerSecond = 3.2;
    private float scrapeDamage = 5.0f;
    private float wallImpactDamage = 8.0f;
    private double wallImpactMinSpeed = 4.0;
    private double iceMultiplier = 2.5;
    private double mudMultiplier = 2.0;
    private double snowMultiplier = 1.6;
    private double stepDownMultiplier = 1.8;
    private double cameraEyeDropOffset = -0.85;
    private float cameraShakeIntensity = 0.08f;
    private String customSoundEventId = "";
    private String customParticleSystemId = "";
    private String customAnimationId = "";

    public TripConfig() {
    }

    public TripConfig sanitize() {
        baseChancePerSecond = sanitizeDouble(baseChancePerSecond, 0.015, 0.0, 1.0);
        cooldownSeconds = sanitizeDouble(cooldownSeconds, 30.0, 0.0, 3600.0);
        tripDurationSeconds = sanitizeDouble(tripDurationSeconds, 1.75, 0.1, 30.0);
        momentumMultiplier = sanitizeDouble(momentumMultiplier, 1.15, 0.0, 5.0);
        slideFrictionPerSecond = sanitizeDouble(slideFrictionPerSecond, 3.2, 0.0, 50.0);
        scrapeDamage = sanitizeFloat(scrapeDamage, 5.0f, 0.0f, 1000.0f);
        wallImpactDamage = sanitizeFloat(wallImpactDamage, 8.0f, 0.0f, 1000.0f);
        wallImpactMinSpeed = sanitizeDouble(wallImpactMinSpeed, 4.0, 0.0, 100.0);
        iceMultiplier = sanitizeDouble(iceMultiplier, 2.5, 0.0, 50.0);
        mudMultiplier = sanitizeDouble(mudMultiplier, 2.0, 0.0, 50.0);
        snowMultiplier = sanitizeDouble(snowMultiplier, 1.6, 0.0, 50.0);
        stepDownMultiplier = sanitizeDouble(stepDownMultiplier, 1.8, 0.0, 50.0);
        cameraEyeDropOffset = sanitizeDouble(cameraEyeDropOffset, -0.85, -2.0, 0.5);
        cameraShakeIntensity = sanitizeFloat(cameraShakeIntensity, 0.08f, 0.0f, 1.0f);
        if (customSoundEventId == null) customSoundEventId = "";
        if (customParticleSystemId == null) customParticleSystemId = "";
        if (customAnimationId == null) customAnimationId = "";
        return this;
    }

    private static double sanitizeDouble(double value, double fallback, double min, double max) {
        if (!Double.isFinite(value)) return fallback;
        return Math.max(min, Math.min(max, value));
    }

    private static float sanitizeFloat(float value, float fallback, float min, float max) {
        if (!Float.isFinite(value)) return fallback;
        return Math.max(min, Math.min(max, value));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isDisableInCreative() {
        return disableInCreative;
    }

    public double getBaseChancePerSecond() {
        return baseChancePerSecond;
    }

    public double getCooldownSeconds() {
        return cooldownSeconds;
    }

    public double getTripDurationSeconds() {
        return tripDurationSeconds;
    }

    public double getMomentumMultiplier() {
        return momentumMultiplier;
    }

    public double getSlideFrictionPerSecond() {
        return slideFrictionPerSecond;
    }

    public float getScrapeDamage() {
        return scrapeDamage;
    }

    public float getWallImpactDamage() {
        return wallImpactDamage;
    }

    public double getWallImpactMinSpeed() {
        return wallImpactMinSpeed;
    }

    public double getIceMultiplier() {
        return iceMultiplier;
    }

    public double getMudMultiplier() {
        return mudMultiplier;
    }

    public double getSnowMultiplier() {
        return snowMultiplier;
    }

    public double getStepDownMultiplier() {
        return stepDownMultiplier;
    }

    public double getCameraEyeDropOffset() {
        return cameraEyeDropOffset;
    }

    public float getCameraShakeIntensity() {
        return cameraShakeIntensity;
    }

    public String getCustomSoundEventId() {
        return customSoundEventId;
    }

    public String getCustomParticleSystemId() {
        return customParticleSystemId;
    }

    public String getCustomAnimationId() {
        return customAnimationId;
    }
}
