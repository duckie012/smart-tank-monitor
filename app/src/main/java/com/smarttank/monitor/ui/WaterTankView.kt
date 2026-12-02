package com.smarttank.monitor.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import com.smarttank.monitor.model.WaterStatus

class WaterTankView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var targetLevelPercentage: Float = 75f
    private var animatedLevelPercentage: Float = 75f
    private var waterStatus: WaterStatus = WaterStatus.OPTIMAL

    private val tankPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f
        color = Color.parseColor("#37474F")
    }

    private val tankBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#ECEFF1")
    }

    private val fluidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.parseColor("#B0BEC5")
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#263238")
        textSize = 64f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#546E7A")
        textSize = 36f
        textAlign = Paint.Align.CENTER
    }

    private val tankBounds = RectF()
    private val clipPath = Path()
    private var levelAnimator: ValueAnimator? = null

    fun setWaterLevel(percentage: Int, status: WaterStatus) {
        val newTarget = percentage.coerceIn(0, 100).toFloat()
        waterStatus = status
        updateFluidColor()

        if (newTarget != targetLevelPercentage) {
            targetLevelPercentage = newTarget
            animateLevel()
        } else {
            invalidate()
        }
    }

    private fun updateFluidColor() {
        fluidPaint.color = when (waterStatus) {
            WaterStatus.FULL -> Color.parseColor("#0288D1")
            WaterStatus.OPTIMAL -> Color.parseColor("#29B6F6")
            WaterStatus.LOW -> Color.parseColor("#FFA726")
            WaterStatus.CRITICAL_LOW -> Color.parseColor("#EF5350")
        }
    }

    private fun animateLevel() {
        levelAnimator?.cancel()
        levelAnimator = ValueAnimator.ofFloat(animatedLevelPercentage, targetLevelPercentage).apply {
            duration = 600
            interpolator = DecelerateInterpolator()
            addUpdateListener { animation ->
                animatedLevelPercentage = animation.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val strokeOffset = tankPaint.strokeWidth / 2f

        tankBounds.set(
            strokeOffset + paddingLeft,
            strokeOffset + paddingTop,
            w.toFloat() - strokeOffset - paddingRight,
            h.toFloat() - strokeOffset - paddingBottom
        )

        clipPath.reset()
        clipPath.addRoundRect(tankBounds, 32f, 32f, Path.Direction.CW)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.save()
        canvas.clipPath(clipPath)

        // Background
        canvas.drawRect(tankBounds, tankBackgroundPaint)

        // Fluid fill height based on animatedLevelPercentage
        val fillHeight = tankBounds.height() * (animatedLevelPercentage / 100f)
        val fluidTop = tankBounds.bottom - fillHeight
        canvas.drawRect(
            tankBounds.left,
            fluidTop,
            tankBounds.right,
            tankBounds.bottom,
            fluidPaint
        )

        // Calibration Grid Lines (25%, 50%, 75%)
        for (step in 1..3) {
            val y = tankBounds.bottom - (tankBounds.height() * (step * 0.25f))
            canvas.drawLine(tankBounds.left + 20f, y, tankBounds.right - 20f, y, gridLinePaint)
        }

        canvas.restore()

        // Tank Border Outline
        canvas.drawRoundRect(tankBounds, 32f, 32f, tankPaint)

        // Percentage Text Overlay
        val textY = tankBounds.centerY()
        canvas.drawText("${animatedLevelPercentage.toInt()}%", tankBounds.centerX(), textY, textPaint)
        canvas.drawText(waterStatus.name.replace("_", " "), tankBounds.centerX(), textY + 50f, subTextPaint)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        levelAnimator?.cancel()
    }
}
