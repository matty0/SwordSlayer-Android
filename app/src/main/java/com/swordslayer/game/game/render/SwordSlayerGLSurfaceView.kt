package com.swordslayer.game.game.render

import android.annotation.SuppressLint
import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import kotlin.math.abs

class SwordSlayerGLSurfaceView(
    context: Context,
    isForgePreview: Boolean = false,
    onFrameTick: ((Float) -> Unit)? = null
) : GLSurfaceView(context) {

    val glRenderer: MazeGLRenderer

    var isCombatActive: Boolean = false
    var onSwordSwipe: ((Float) -> Unit)? = null
    var onDodgeTap: ((Int) -> Unit)? = null

    private var downX = 0f
    private var downY = 0f
    private var swipeConsumed = false

    init {
        setEGLContextClientVersion(3)
        glRenderer = MazeGLRenderer(isForgePreview = isForgePreview, onFrameTick = onFrameTick)
        setRenderer(glRenderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isCombatActive) return super.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                swipeConsumed = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!swipeConsumed) {
                    val dx = event.x - downX
                    val dy = event.y - downY
                    if (abs(dx) > 56f || abs(dy) > 56f) {
                        swipeConsumed = true
                        onSwordSwipe?.invoke(dx)
                    }
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!swipeConsumed) {
                    // Quick tap on left or right side of the viewport triggers lateral quick-dodge
                    val side = if (event.x < width * 0.5f) -1 else 1
                    onDodgeTap?.invoke(side)
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
