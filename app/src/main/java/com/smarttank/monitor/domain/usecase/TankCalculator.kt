package com.smarttank.monitor.domain.usecase

import com.smarttank.monitor.domain.model.PumpMode
import com.smarttank.monitor.domain.model.TankConfig
import com.smarttank.monitor.model.WaterStatus

object TankCalculator {

    /**
     * Calculates water percentage based on calibrated distance measurements:
     * waterPercentage = ((emptyDistanceCm - currentDistanceCm) / (emptyDistanceCm - fullDistanceCm)) * 100
     * Clamped to 0..100%
     */
    fun calculateWaterPercentage(
        emptyDistanceCm: Double,
        fullDistanceCm: Double,
        currentDistanceCm: Double
    ): Int {
        if (emptyDistanceCm <= fullDistanceCm) return 0
        val numerator = emptyDistanceCm - currentDistanceCm
        val denominator = emptyDistanceCm - fullDistanceCm
        val percentage = (numerator / denominator) * 100.0
        return percentage.coerceIn(0.0, 100.0).toInt()
    }

    /**
     * Calculates estimated volume in Litres based on percentage and total tank capacity.
     */
    fun calculateEstimatedVolumeLitres(
        waterPercentage: Int,
        totalCapacityLitres: Double
    ): Double {
        if (totalCapacityLitres <= 0) return 0.0
        val percentageFraction = waterPercentage.coerceIn(0, 100) / 100.0
        return (percentageFraction * totalCapacityLitres)
    }

    /**
     * Determines WaterStatus enum based on percentage thresholds.
     */
    fun determineWaterStatus(percentage: Int): WaterStatus {
        return when {
            percentage >= 95 -> WaterStatus.FULL
            percentage <= 15 -> WaterStatus.CRITICAL_LOW
            percentage <= 30 -> WaterStatus.LOW
            else -> WaterStatus.OPTIMAL
        }
    }

    /**
     * Hysteresis evaluation: Should pump start automatically?
     */
    fun shouldStartPumpAuto(
        currentPercentage: Int,
        lowThresholdPercent: Int,
        mode: PumpMode
    ): Boolean {
        if (mode != PumpMode.AUTOMATIC) return false
        return currentPercentage <= lowThresholdPercent
    }

    /**
     * Hysteresis evaluation: Should pump stop automatically?
     */
    fun shouldStopPumpAuto(
        currentPercentage: Int,
        highThresholdPercent: Int,
        mode: PumpMode
    ): Boolean {
        if (mode != PumpMode.AUTOMATIC) return false
        return currentPercentage >= highThresholdPercent
    }
}
