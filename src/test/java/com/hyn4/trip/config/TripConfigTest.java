package com.hyn4.trip.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TripConfigTest {

    @Test
    void defaultValuesMatchV1Design() {
        TripConfig config = new TripConfig().sanitize();

        assertTrue(config.isEnabled());
        assertFalse(config.isDisableInCreative());
        assertEquals(0.015, config.getBaseChancePerSecond(), 1e-6);
        assertEquals(30.0, config.getCooldownSeconds(), 1e-6);
        assertEquals(1.75, config.getTripDurationSeconds(), 1e-6);
        assertEquals(5.0f, config.getScrapeDamage(), 1e-6);
        assertEquals(8.0f, config.getWallImpactDamage(), 1e-6);
        assertEquals("", config.getCustomSoundEventId());
        assertEquals("", config.getCustomParticleSystemId());
        assertEquals("", config.getCustomAnimationId());
    }

    @Test
    void sanitizeClampsOutOfRangeValues() throws Exception {
        TripConfig config = new TripConfig();

        var chanceField = TripConfig.class.getDeclaredField("baseChancePerSecond");
        chanceField.setAccessible(true);
        chanceField.setDouble(config, 5.0);

        var durationField = TripConfig.class.getDeclaredField("tripDurationSeconds");
        durationField.setAccessible(true);
        durationField.setDouble(config, -2.0);

        var cooldownField = TripConfig.class.getDeclaredField("cooldownSeconds");
        cooldownField.setAccessible(true);
        cooldownField.setDouble(config, Double.NaN);

        var damageField = TripConfig.class.getDeclaredField("scrapeDamage");
        damageField.setAccessible(true);
        damageField.setFloat(config, -10.0f);

        config.sanitize();

        assertEquals(1.0, config.getBaseChancePerSecond(), 1e-6);
        assertEquals(0.1, config.getTripDurationSeconds(), 1e-6);
        assertEquals(30.0, config.getCooldownSeconds(), 1e-6);
        assertEquals(0.0f, config.getScrapeDamage(), 1e-6);
    }
}
