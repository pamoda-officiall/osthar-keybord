package com.osthar.keyboard.ime

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import com.osthar.keyboard.R
import com.osthar.keyboard.perf.KeyObjectPool
import com.osthar.keyboard.perf.KeyObjectPool.KeyRenderNode
import com.osthar.keyboard.perf.KeyboardCache.KeySpec
import com.osthar.keyboard.prefs.OstharPrefs
import com.osthar.keyboard.theme.KeyboardThemes
import com.osthar.keyboard.theme.ThemePalette
import kotlin.math.hypot

/**
 * Hardware-accelerated, fixed-height custom Canvas keyboard view.
 * - Zero layout re-measures while typing.
 * - Reuses KeyRenderNode & TouchSample from KeyObjectPool (zero GC churn on keypress).
 * - Key press feedback responds in <16ms (60/120fps) with 0.95x spring scale.
 * - Supports Glide/Swipe trail, Long-Press extra character popups, and Fast Backspace repeat.
 */
class OstharKeyboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    interface KeyboardListener {
        fun onKeyTap(node: KeyRenderNode)
        fun onVariantSelected(text: String)
        fun onGlideCompleted(samples: List<KeyObjectPool.TouchSample>)
        fun onKeyFeedback()
    }

    var listener: KeyboardListener? = null

    private val density = resources.displayMetrics.density
    private val activeNodes = ArrayList<KeyRenderNode>(56)
    private var rowSpecs: List<List<KeySpec>> = emptyList()

    private var palette: ThemePalette = KeyboardThemes.resolve("white_green", "buttons")
    private var animatedBgColor: Int = palette.backgroundColor
    private var animatedKeyColor: Int = palette.keyBgColor
    private var animatedTextColor: Int = palette.keyTextColor

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * density
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }
    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.RIGHT
        textSize = 9.5f * density
    }
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 5f * density
        color = Color.parseColor("#CC10B981")
    }
    private val trailPath = Path()
    private val keyRectScratch = RectF()
    private var gradientShader: LinearGradient? = null

    private var activePointerId = MotionEvent.INVALID_POINTER_ID
    private var downNode: KeyRenderNode? = null
    private var downX = 0f
    private var downY = 0f
    private var isGliding = false
    private val glideSamples = ArrayList<KeyObjectPool.TouchSample>(64)

    private var variantPopup: PopupWindow? = null
    private var isLongPressTriggered = false

    private val handler = Handler(Looper.getMainLooper())
    private val longPressRunnable = Runnable {
        val node = downNode ?: return@Runnable
        if (node.isBackspace) {
            isLongPressTriggered = true
            startBackspaceRepeat()
        } else if (node.longPressChars.isNotEmpty() && !isGliding) {
            isLongPressTriggered = true
            showLongPressPopup(node)
        }
    }

    private val backspaceRepeatRunnable = object : Runnable {
        override fun run() {
            val node = downNode
            if (node != null && node.isBackspace && isLongPressTriggered) {
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                listener?.onKeyTap(node)
                handler.postDelayed(this, 45L)
            }
        }
    }

    init {
        setLayerType(LAYER_TYPE_HARDWARE, null)
        isClickable = true
        isFocusable = false
    }

    fun setFixedKeyboardHeightDp(heightDp: Int) {
        val px = (heightDp * density).toInt()
        if (layoutParams != null && layoutParams.height != px) {
            layoutParams.height = px
            requestLayout()
        }
    }

    fun setKeyRows(rows: List<List<KeySpec>>) {
        rowSpecs = rows
        rebuildRenderNodes()
        invalidate()
    }

    fun applyTheme(newPalette: ThemePalette, animate: Boolean) {
        val oldPalette = palette
        palette = newPalette
        gradientShader = null

        if (!animate || OstharPrefs.reduceAnimation) {
            animatedBgColor = newPalette.backgroundColor
            animatedKeyColor = newPalette.keyBgColor
            animatedTextColor = newPalette.keyTextColor
            invalidate()
            return
        }

        val evaluator = ArgbEvaluator()
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 300L
            addUpdateListener { anim ->
                val f = anim.animatedFraction
                animatedBgColor = evaluator.evaluate(f, oldPalette.backgroundColor, newPalette.backgroundColor) as Int
                animatedKeyColor = evaluator.evaluate(f, oldPalette.keyBgColor, newPalette.keyBgColor) as Int
                animatedTextColor = evaluator.evaluate(f, oldPalette.keyTextColor, newPalette.keyTextColor) as Int
                invalidate()
            }
            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        gradientShader = null
        rebuildRenderNodes()
    }

    private fun rebuildRenderNodes() {
        for (node in activeNodes) {
            KeyObjectPool.releaseKey(node)
        }
        activeNodes.clear()

        if (width <= 0 || height <= 0 || rowSpecs.isEmpty()) return

        val hPad = 4f * density
        val vPad = 6f * density
        val keyGap = 4f * density
        val rowGap = 6f * density

        val totalRows = rowSpecs.size
        val usableHeight = height - vPad * 2f - rowGap * (totalRows - 1)
        val rowHeight = usableHeight / totalRows

        var curY = vPad
        for (row in rowSpecs) {
            val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat().coerceAtLeast(1f)
            val usableWidth = width - hPad * 2f - keyGap * (row.size - 1)
            var curX = hPad

            for (spec in row) {
                val keyW = usableWidth * (spec.weight / totalWeight)
                val node = KeyObjectPool.acquireKey().apply {
                    code = spec.code
                    label = spec.label
                    secondaryLabel = spec.secondary
                    longPressChars = spec.longPress
                    weight = spec.weight
                    isSpecial = spec.isSpecial
                    isEnter = spec.isEnter
                    isSpace = spec.isSpace
                    isBackspace = spec.isBackspace
                    isShift = spec.isShift
                    bounds.set(curX, curY, curX + keyW, curY + rowHeight)
                    pressScale = 1f
                    isPressed = false
                }
                activeNodes.add(node)
                curX += keyW + keyGap
            }
            curY += rowHeight + rowGap
        }
    }

    override fun onDraw(canvas: Canvas) {
        // 1. Background (solid or gradient)
        if (palette.hasGradientBg) {
            if (gradientShader == null) {
                gradientShader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    palette.backgroundColor, palette.backgroundGradientEnd,
                    Shader.TileMode.CLAMP
                )
            }
            bgPaint.shader = gradientShader
        } else {
            bgPaint.shader = null
            bgPaint.color = animatedBgColor
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val cornerR = palette.cornerRadiusDp * density
        val elevOffset = palette.keyElevationDp * density
        textPaint.typeface = palette.getTypeface()

        // 2. Keys
        for (i in 0 until activeNodes.size) {
            val node = activeNodes[i]
            keyRectScratch.set(node.bounds)

            if (node.isPressed && node.pressScale < 1f) {
                val cx = keyRectScratch.centerX()
                val cy = keyRectScratch.centerY()
                val hw = keyRectScratch.width() * 0.5f * node.pressScale
                val hh = keyRectScratch.height() * 0.5f * node.pressScale
                keyRectScratch.set(cx - hw, cy - hh, cx + hw, cy + hh)
            }

            // Key drop shadow / 3D bevel
            if (elevOffset > 0f && palette.keyShadowColor != Color.TRANSPARENT) {
                shadowPaint.color = palette.keyShadowColor
                keyRectScratch.offset(0f, elevOffset)
                canvas.drawRoundRect(keyRectScratch, cornerR, cornerR, shadowPaint)
                keyRectScratch.offset(0f, -elevOffset)
            }

            // Key surface color
            keyPaint.color = when {
                node.isPressed -> palette.keyPressedColor
                node.isEnter -> palette.enterKeyBgColor
                node.isSpecial -> palette.specialKeyBgColor
                else -> animatedKeyColor
            }
            canvas.drawRoundRect(keyRectScratch, cornerR, cornerR, keyPaint)

            if (palette.keyBorderColor != Color.TRANSPARENT) {
                borderPaint.color = palette.keyBorderColor
                canvas.drawRoundRect(keyRectScratch, cornerR, cornerR, borderPaint)
            }

            // Secondary hint top-right
            if (node.secondaryLabel.isNotEmpty() && !node.isSpace) {
                subTextPaint.color = palette.secondaryTextColor
                canvas.drawText(
                    node.secondaryLabel,
                    keyRectScratch.right - 5f * density,
                    keyRectScratch.top + 12f * density,
                    subTextPaint
                )
            }

            // Primary label
            textPaint.color = if (node.isEnter) palette.enterIconColor else animatedTextColor
            textPaint.textSize = when {
                node.isSpace -> 13f * density
                node.label.length > 2 -> 13.5f * density
                else -> 18f * density
            }
            val textY = keyRectScratch.centerY() - (textPaint.descent() + textPaint.ascent()) * 0.5f
            canvas.drawText(node.label, keyRectScratch.centerX(), textY, textPaint)
        }

        // 3. Glide / Swipe trail
        if (isGliding && !trailPath.isEmpty) {
            canvas.drawPath(trailPath, trailPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                activePointerId = event.getPointerId(0)
                downX = event.x
                downY = event.y
                isGliding = false
                isLongPressTriggered = false
                clearGlideSamples()

                val hit = findKeyAt(downX, downY)
                downNode = hit
                if (hit != null) {
                    hit.isPressed = true
                    hit.pressScale = if (OstharPrefs.reduceAnimation) 1f else 0.95f
                    listener?.onKeyFeedback()
                    invalidate()

                    if (!hit.isSpecial && !hit.isSpace) {
                        glideSamples.add(KeyObjectPool.acquireSample(downX, downY, event.eventTime))
                        trailPath.reset()
                        trailPath.moveTo(downX, downY)
                    }
                    handler.postDelayed(longPressRunnable, if (hit.isBackspace) 320L else 380L)
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val idx = event.findPointerIndex(activePointerId)
                if (idx < 0) return true
                val x = event.getX(idx)
                val y = event.getY(idx)
                val node = downNode

                if (node != null && !node.isSpecial && !node.isSpace && !isLongPressTriggered) {
                    val dist = hypot(x - downX, y - downY)
                    if (dist > 28f * density) {
                        if (!isGliding) {
                            isGliding = true
                            handler.removeCallbacks(longPressRunnable)
                            node.isPressed = false
                            node.pressScale = 1f
                        }
                        glideSamples.add(KeyObjectPool.acquireSample(x, y, event.eventTime))
                        trailPath.lineTo(x, y)
                        invalidate()
                    }
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                handler.removeCallbacks(longPressRunnable)
                handler.removeCallbacks(backspaceRepeatRunnable)
                dismissPopup()

                val node = downNode
                if (node != null) {
                    node.isPressed = false
                    node.pressScale = 1f
                }

                if (event.actionMasked == MotionEvent.ACTION_UP) {
                    if (isGliding && glideSamples.size >= 4) {
                        listener?.onGlideCompleted(glideSamples.toList())
                    } else if (!isLongPressTriggered && node != null) {
                        listener?.onKeyTap(node)
                    }
                }

                downNode = null
                isGliding = false
                trailPath.reset()
                clearGlideSamples()
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun startBackspaceRepeat() {
        handler.post(backspaceRepeatRunnable)
    }

    private fun showLongPressPopup(node: KeyRenderNode) {
        val ctx = context
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundResource(R.drawable.bg_popup_variants)
            val pad = (6 * density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        for (variant in node.longPressChars) {
            val tv = TextView(ctx).apply {
                text = variant
                textSize = 19f
                gravity = Gravity.CENTER
                setTextColor(palette.keyTextColor)
                val w = (40 * density).toInt()
                val h = (44 * density).toInt()
                layoutParams = LinearLayout.LayoutParams(w, h)
                setOnClickListener {
                    listener?.onVariantSelected(variant)
                    dismissPopup()
                }
            }
            row.addView(tv)
        }
        variantPopup?.dismiss()
        variantPopup = PopupWindow(
            row,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            elevation = 8 * density
            val loc = IntArray(2)
            getLocationInWindow(loc)
            val popupX = (loc[0] + node.bounds.centerX() - 60 * density).toInt().coerceAtLeast(8)
            val popupY = (loc[1] + node.bounds.top - 56 * density).toInt()
            showAtLocation(this@OstharKeyboardView, Gravity.NO_GRAVITY, popupX, popupY)
        }
    }

    private fun dismissPopup() {
        variantPopup?.dismiss()
        variantPopup = null
    }

    private fun findKeyAt(x: Float, y: Float): KeyRenderNode? {
        for (i in 0 until activeNodes.size) {
            if (activeNodes[i].bounds.contains(x, y)) {
                return activeNodes[i]
            }
        }
        return null
    }

    private fun clearGlideSamples() {
        for (s in glideSamples) {
            KeyObjectPool.releaseSample(s)
        }
        glideSamples.clear()
    }
}
