package com.switchcontrol.app.accessibility

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.switchcontrol.app.domain.model.AppSettings
import com.switchcontrol.app.domain.model.ScanTarget

/**
 * Draws the scanning highlight over the active app using an accessibility
 * overlay window (only possible because the user enabled the accessibility
 * service). The overlay is never focusable and never touchable, so it cannot
 * steal input from the app underneath.
 */
class HighlightOverlay(context: Context) {

    private val appContext = context.applicationContext
    private val windowManager: WindowManager? =
        appContext.getSystemService(WindowManager::class.java)

    private var view: HighlightView? = null
    private var settings = AppSettings()

    fun configure(newSettings: AppSettings) {
        settings = newSettings
        view?.configure(newSettings.highlightColorArgb.toInt(), newSettings.highlightThicknessDp)
    }

    fun show(target: ScanTarget) {
        val bounds = target.bounds
        if (bounds == null || bounds.isEmpty) {
            hide()
            return
        }
        val highlightView = ensureView() ?: return
        highlightView.update(bounds, target.label)
    }

    fun hide() {
        val current = view ?: return
        view = null
        runCatching { windowManager?.removeView(current) }
    }

    private fun ensureView(): HighlightView? {
        view?.let { return it }
        val manager = windowManager ?: return null
        val created = HighlightView(appContext)
        created.configure(settings.highlightColorArgb.toInt(), settings.highlightThicknessDp)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }
        return runCatching {
            manager.addView(created, params)
            view = created
            created
        }.getOrNull()
    }

    /** Simple custom view: a rounded highlight ring, a translucent fill and a label. */
    private class HighlightView(context: Context) : View(context) {

        private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = AndroidColor.WHITE
        }
        private val labelBackground = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

        private var bounds: Rect = Rect()
        private var label: String = ""
        private var accent: Int = 0xFF2563EB.toInt()
        private var thicknessPx: Float = 8f

        init {
            // The overlay is purely visual; screen readers should ignore it.
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            isClickable = false
            isFocusable = false
        }

        fun configure(colorArgb: Int, thicknessDp: Int) {
            accent = colorArgb
            thicknessPx = thicknessDp * resources.displayMetrics.density
            ringPaint.color = colorArgb
            ringPaint.strokeWidth = thicknessPx
            fillPaint.color = AndroidColor.argb(36, AndroidColor.red(colorArgb), AndroidColor.green(colorArgb), AndroidColor.blue(colorArgb))
            labelBackground.color = colorArgb
            invalidate()
        }

        fun update(newBounds: Rect, newLabel: String) {
            bounds = Rect(newBounds)
            label = newLabel
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            if (bounds.isEmpty) return
            val pad = thicknessPx
            val rect = RectF(
                bounds.left - pad,
                bounds.top - pad,
                bounds.right + pad,
                bounds.bottom + pad
            )
            val radius = 18f
            canvas.drawRoundRect(rect, radius, radius, fillPaint)
            canvas.drawRoundRect(rect, radius, radius, ringPaint)

            if (label.isNotBlank()) {
                val text = label.take(48)
                val textWidth = labelPaint.measureText(text)
                val padding = 18f
                val labelHeight = 58f
                val maxWidth = width - 32f
                val boxWidth = (textWidth + padding * 2).coerceAtMost(maxWidth)
                val left = rect.left.coerceIn(16f, (width - boxWidth - 16f).coerceAtLeast(16f))
                val above = rect.top - labelHeight - 12f
                val top = if (above >= 16f) above else rect.bottom + 12f
                val labelRect = RectF(left, top, left + boxWidth, top + labelHeight)
                canvas.drawRoundRect(labelRect, 14f, 14f, labelBackground)
                canvas.save()
                canvas.clipRect(labelRect)
                canvas.drawText(text, labelRect.left + padding, labelRect.centerY() - (labelPaint.descent() + labelPaint.ascent()) / 2, labelPaint)
                canvas.restore()
            }
        }
    }
}
