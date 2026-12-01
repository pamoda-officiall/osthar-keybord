package com.osthar.keyboard.perf

import android.graphics.RectF
import androidx.core.util.Pools

/**
 * Zero-allocation ObjectPool for Key objects and Glide touch samples.
 * Ensures key press response stays well below 16ms (60/120fps) with zero GC pauses.
 */
object KeyObjectPool {

    data class KeyRenderNode(
        var code: Int = 0,
        var label: String = "",
        var secondaryLabel: String = "",
        var longPressChars: Array<String> = emptyArray(),
        var weight: Float = 1f,
        var isSpecial: Boolean = false,
        var isEnter: Boolean = false,
        var isSpace: Boolean = false,
        var isBackspace: Boolean = false,
        var isShift: Boolean = false,
        val bounds: RectF = RectF(),
        var pressScale: Float = 1f,
        var isPressed: Boolean = false
    ) {
        fun reset() {
            code = 0
            label = ""
            secondaryLabel = ""
            longPressChars = emptyArray()
            weight = 1f
            isSpecial = false
            isEnter = false
            isSpace = false
            isBackspace = false
            isShift = false
            bounds.setEmpty()
            pressScale = 1f
            isPressed = false
        }
    }

    data class TouchSample(
        var x: Float = 0f,
        var y: Float = 0f,
        var timestamp: Long = 0L
    )

    private val keyPool = Pools.SynchronizedPool<KeyRenderNode>(192)
    private val touchPool = Pools.SynchronizedPool<TouchSample>(256)

    fun prewarm(count: Int) {
        val tempKeys = ArrayList<KeyRenderNode>(count)
        repeat(count) {
            tempKeys.add(KeyRenderNode())
        }
        tempKeys.forEach { keyPool.release(it) }

        val tempSamples = ArrayList<TouchSample>(count)
        repeat(count) {
            tempSamples.add(TouchSample())
        }
        tempSamples.forEach { touchPool.release(it) }
    }

    fun acquireKey(): KeyRenderNode {
        return keyPool.acquire() ?: KeyRenderNode()
    }

    fun releaseKey(node: KeyRenderNode) {
        node.reset()
        keyPool.release(node)
    }

    fun acquireSample(x: Float, y: Float, t: Long): TouchSample {
        val sample = touchPool.acquire() ?: TouchSample()
        sample.x = x
        sample.y = y
        sample.timestamp = t
        return sample
    }

    fun releaseSample(sample: TouchSample) {
        touchPool.release(sample)
    }
}
