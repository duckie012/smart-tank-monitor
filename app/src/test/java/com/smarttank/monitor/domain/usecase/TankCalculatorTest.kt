package com.smarttank.monitor.domain.usecase

import com.smarttank.monitor.domain.model.PumpMode
import com.smarttank.monitor.domain.model.TankConfig
import com.smarttank.monitor.model.WaterStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TankCalculatorTest {

    private val emptyDist = 200.0
    private val fullDist = 20.0

    @Test
    fun `calculateWaterPercentage when empty distance returns 0 percent`() {
        val result = TankCalculator.calculateWaterPercentage(emptyDist, fullDist, 200.0)
        assertEquals(0, result)
    }

    @Test
    fun `calculateWaterPercentage when full distance returns 100 percent`() {
        val result = TankCalculator.calculateWaterPercentage(emptyDist, fullDist, 20.0)
        assertEquals(100, result)
    }

    @Test
    fun `calculateWaterPercentage at midpoint returns 50 percent`() {
        val result = TankCalculator.calculateWaterPercentage(emptyDist, fullDist, 110.0)
        assertEquals(50, result)
    }

    @Test
    fun `calculateWaterPercentage below empty bounds clamps to 0 percent`() {
        val result = TankCalculator.calculateWaterPercentage(emptyDist, fullDist, 250.0)
        assertEquals(0, result)
    }

    @Test
    fun `calculateWaterPercentage above full bounds clamps to 100 percent`() {
        val result = TankCalculator.calculateWaterPercentage(emptyDist, fullDist, 10.0)
        assertEquals(100, result)
    }

    @Test
    fun `calculateWaterPercentage with invalid calibration returns 0`() {
        val result = TankCalculator.calculateWaterPercentage(20.0, 200.0, 50.0)
        assertEquals(0, result)
    }

    @Test
    fun `calculateEstimatedVolumeLitres calculates correct volume`() {
        val volume50 = TankCalculator.calculateEstimatedVolumeLitres(50, 1000.0)
        assertEquals(500.0, volume50, 0.001)

        val volume100 = TankCalculator.calculateEstimatedVolumeLitres(100, 1000.0)
        assertEquals(1000.0, volume100, 0.001)

        val volume0 = TankCalculator.calculateEstimatedVolumeLitres(0, 1000.0)
        assertEquals(0.0, volume0, 0.001)
    }

    @Test
    fun `determineWaterStatus returns correct status for levels`() {
        assertEquals(WaterStatus.CRITICAL_LOW, TankCalculator.determineWaterStatus(10))
        assertEquals(WaterStatus.LOW, TankCalculator.determineWaterStatus(25))
        assertEquals(WaterStatus.OPTIMAL, TankCalculator.determineWaterStatus(50))
        assertEquals(WaterStatus.FULL, TankCalculator.determineWaterStatus(95))
    }

    @Test
    fun `shouldStartPumpAuto triggers only when in AUTOMATIC mode and level at or below low threshold`() {
        assertTrue(TankCalculator.shouldStartPumpAuto(30, 30, PumpMode.AUTOMATIC))
        assertTrue(TankCalculator.shouldStartPumpAuto(25, 30, PumpMode.AUTOMATIC))
        assertFalse(TankCalculator.shouldStartPumpAuto(35, 30, PumpMode.AUTOMATIC))
        assertFalse(TankCalculator.shouldStartPumpAuto(20, 30, PumpMode.MANUAL))
    }

    @Test
    fun `shouldStopPumpAuto triggers only when in AUTOMATIC mode and level at or above high threshold`() {
        assertTrue(TankCalculator.shouldStopPumpAuto(95, 95, PumpMode.AUTOMATIC))
        assertTrue(TankCalculator.shouldStopPumpAuto(98, 95, PumpMode.AUTOMATIC))
        assertFalse(TankCalculator.shouldStopPumpAuto(90, 95, PumpMode.AUTOMATIC))
        assertFalse(TankCalculator.shouldStopPumpAuto(100, 95, PumpMode.MANUAL))
    }

    @Test
    fun `TankConfig validation rejects invalid parameters`() {
        val validConfig = TankConfig()
        assertTrue(validConfig.isValid)

        val invalidDistConfig = TankConfig(emptyDistanceCm = 20.0, fullDistanceCm = 200.0)
        assertFalse(invalidDistConfig.isValid)

        val invalidThresholdConfig = TankConfig(lowWaterThresholdPercent = 95, highWaterThresholdPercent = 30)
        assertFalse(invalidThresholdConfig.isValid)
    }
}
