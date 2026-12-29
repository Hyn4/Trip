package com.hyn4.trip.utils;

import com.hyn4.trip.config.TripConfig;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TripPhysicsMathTest {

    @Test
    void classifyBlockIdRecognizesExpectedSurfaces() {
        assertEquals(TripPhysicsMath.SurfaceCategory.NORMAL, TripPhysicsMath.classifyBlockId(null));
        assertEquals(TripPhysicsMath.SurfaceCategory.NORMAL, TripPhysicsMath.classifyBlockId(""));
        assertEquals(TripPhysicsMath.SurfaceCategory.NORMAL, TripPhysicsMath.classifyBlockId("Soil_Grass"));
        assertEquals(TripPhysicsMath.SurfaceCategory.ICE, TripPhysicsMath.classifyBlockId("Ice_Block"));
        assertEquals(TripPhysicsMath.SurfaceCategory.ICE, TripPhysicsMath.classifyBlockId("Packed_ice_Slab"));
        assertEquals(TripPhysicsMath.SurfaceCategory.MUD, TripPhysicsMath.classifyBlockId("Soil_Mud"));
        assertEquals(TripPhysicsMath.SurfaceCategory.MUD, TripPhysicsMath.classifyBlockId("Clay_Wet"));
        assertEquals(TripPhysicsMath.SurfaceCategory.MUD, TripPhysicsMath.classifyBlockId("Slime_Pool"));
        assertEquals(TripPhysicsMath.SurfaceCategory.SNOW, TripPhysicsMath.classifyBlockId("Snow_Powder"));
        assertEquals(TripPhysicsMath.SurfaceCategory.SNOW, TripPhysicsMath.classifyBlockId("Frost_Dirt"));
    }

    @Test
    void computeSurfaceMultiplierCombinesSurfaceAndStepDown() {
        TripConfig config = new TripConfig();

        assertEquals(1.0, TripPhysicsMath.computeSurfaceMultiplier(
                TripPhysicsMath.SurfaceCategory.NORMAL, false, config), 1e-6);
        assertEquals(config.getIceMultiplier(), TripPhysicsMath.computeSurfaceMultiplier(
                TripPhysicsMath.SurfaceCategory.ICE, false, config), 1e-6);
        assertEquals(config.getMudMultiplier() * config.getStepDownMultiplier(),
                TripPhysicsMath.computeSurfaceMultiplier(TripPhysicsMath.SurfaceCategory.MUD, true, config), 1e-6);
        assertEquals(config.getSnowMultiplier() * config.getStepDownMultiplier(),
                TripPhysicsMath.computeSurfaceMultiplier(TripPhysicsMath.SurfaceCategory.SNOW, true, config), 1e-6);
    }

    @Test
    void computeTickTripProbabilityIsTickRateInvariant() {
        double rate = 0.02;
        double mult = 2.0;

        double oneSecond = TripPhysicsMath.computeTickTripProbability(rate, mult, 1.0);
        double singleTick = TripPhysicsMath.computeTickTripProbability(rate, mult, 1.0 / 30.0);
        double combined = 1.0 - Math.pow(1.0 - singleTick, 30);

        assertEquals(oneSecond, combined, 1e-9);
        assertEquals(0.0, TripPhysicsMath.computeTickTripProbability(rate, mult, 0.0));
        assertEquals(0.0, TripPhysicsMath.computeTickTripProbability(rate, mult, -0.5));
        assertEquals(0.0, TripPhysicsMath.computeTickTripProbability(0.0, mult, 1.0));
        assertEquals(0.0, TripPhysicsMath.computeTickTripProbability(Double.NaN, mult, 1.0));
    }

    @Test
    void decaySlideVelocityReducesAndStopsBelowThreshold() {
        Vector3d v = new Vector3d(5.0, 0.0, 0.0);
        TripPhysicsMath.decaySlideVelocity(v, 3.0, 0.25);

        assertTrue(v.x < 5.0 && v.x > 0.0);
        assertEquals(0.0, v.z);

        TripPhysicsMath.decaySlideVelocity(v, 10.0, 2.0);
        assertEquals(0.0, v.x);
        assertEquals(0.0, v.z);
    }
}
