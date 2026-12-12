package com.swordslayer.game.game.render

import android.opengl.Matrix

class MatrixMath {
    val model = FloatArray(16)
    val view = FloatArray(16)
    val projection = FloatArray(16)
    val vp = FloatArray(16)
    val mvp = FloatArray(16)
    private val stack = Array(16) { FloatArray(16) }
    private var stackDepth = 0

    init {
        Matrix.setIdentityM(model, 0)
        Matrix.setIdentityM(view, 0)
        Matrix.setIdentityM(projection, 0)
    }

    fun pushModel() {
        if (stackDepth < stack.size) {
            System.arraycopy(model, 0, stack[stackDepth], 0, 16)
            stackDepth++
        }
    }

    fun popModel() {
        if (stackDepth > 0) {
            stackDepth--
            System.arraycopy(stack[stackDepth], 0, model, 0, 16)
        }
    }

    fun resetModel() {
        Matrix.setIdentityM(model, 0)
    }

    fun translate(x: Float, y: Float, z: Float) {
        Matrix.translateM(model, 0, x, y, z)
    }

    fun rotateDeg(angleDeg: Float, x: Float, y: Float, z: Float) {
        if (angleDeg != 0f) {
            Matrix.rotateM(model, 0, angleDeg, x, y, z)
        }
    }

    fun rotateRad(angleRad: Float, x: Float, y: Float, z: Float) {
        if (angleRad != 0f) {
            Matrix.rotateM(model, 0, Math.toDegrees(angleRad.toDouble()).toFloat(), x, y, z)
        }
    }

    fun scale(x: Float, y: Float, z: Float) {
        Matrix.scaleM(model, 0, x, y, z)
    }

    fun updateViewProjection() {
        Matrix.multiplyMM(vp, 0, projection, 0, view, 0)
    }

    fun computeMvp(): FloatArray {
        Matrix.multiplyMM(mvp, 0, vp, 0, model, 0)
        return mvp
    }
}
