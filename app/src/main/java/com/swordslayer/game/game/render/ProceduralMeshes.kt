package com.swordslayer.game.game.render

import android.opengl.GLES30
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MeshBuffer(
    vertices: FloatArray,
    indices: ShortArray
) {
    private val vaoId: Int
    private val vboId: Int
    private val eboId: Int
    private val indexCount: Int = indices.size

    init {
        val vaos = IntArray(1)
        val vbos = IntArray(2)
        GLES30.glGenVertexArrays(1, vaos, 0)
        GLES30.glGenBuffers(2, vbos, 0)
        vaoId = vaos[0]
        vboId = vbos[0]
        eboId = vbos[1]

        GLES30.glBindVertexArray(vaoId)

        val vBuf = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertices)
            .position(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vboId)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, vertices.size * 4, vBuf, GLES30.GL_STATIC_DRAW)

        val iBuf = ByteBuffer.allocateDirect(indices.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .put(indices)
            .position(0)
        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, eboId)
        GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, indices.size * 2, iBuf, GLES30.GL_STATIC_DRAW)

        val stride = 8 * 4 // pos(3) + normal(3) + uv(2)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, stride, 3 * 4)
        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 2, GLES30.GL_FLOAT, false, stride, 6 * 4)

        GLES30.glBindVertexArray(0)
    }

    fun draw() {
        GLES30.glBindVertexArray(vaoId)
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, indexCount, GLES30.GL_UNSIGNED_SHORT, 0)
        GLES30.glBindVertexArray(0)
    }

    fun release() {
        GLES30.glDeleteVertexArrays(1, intArrayOf(vaoId), 0)
        GLES30.glDeleteBuffers(2, intArrayOf(vboId, eboId), 0)
    }
}

class ProceduralMeshes {
    val cube: MeshBuffer = buildCube()
    val sphere: MeshBuffer = buildSphere(14, 10)
    val cylinder: MeshBuffer = buildCylinder(12, 1f, 1f)
    val cone: MeshBuffer = buildCylinder(12, 0.04f, 1f)
    val blade: MeshBuffer = buildBlade()

    fun release() {
        cube.release()
        sphere.release()
        cylinder.release()
        cone.release()
        blade.release()
    }

    private fun buildCube(): MeshBuffer {
        // 24 vertices (4 per face with clean normals)
        val v = floatArrayOf(
            // Front (+Z)
            -0.5f, -0.5f,  0.5f,  0f, 0f, 1f,  0f, 0f,
             0.5f, -0.5f,  0.5f,  0f, 0f, 1f,  1f, 0f,
             0.5f,  0.5f,  0.5f,  0f, 0f, 1f,  1f, 1f,
            -0.5f,  0.5f,  0.5f,  0f, 0f, 1f,  0f, 1f,
            // Back (-Z)
             0.5f, -0.5f, -0.5f,  0f, 0f, -1f, 0f, 0f,
            -0.5f, -0.5f, -0.5f,  0f, 0f, -1f, 1f, 0f,
            -0.5f,  0.5f, -0.5f,  0f, 0f, -1f, 1f, 1f,
             0.5f,  0.5f, -0.5f,  0f, 0f, -1f, 0f, 1f,
            // Top (+Y)
            -0.5f,  0.5f,  0.5f,  0f, 1f, 0f,  0f, 0f,
             0.5f,  0.5f,  0.5f,  0f, 1f, 0f,  1f, 0f,
             0.5f,  0.5f, -0.5f,  0f, 1f, 0f,  1f, 1f,
            -0.5f,  0.5f, -0.5f,  0f, 1f, 0f,  0f, 1f,
            // Bottom (-Y)
            -0.5f, -0.5f, -0.5f,  0f, -1f, 0f, 0f, 0f,
             0.5f, -0.5f, -0.5f,  0f, -1f, 0f, 1f, 0f,
             0.5f, -0.5f,  0.5f,  0f, -1f, 0f, 1f, 1f,
            -0.5f, -0.5f,  0.5f,  0f, -1f, 0f, 0f, 1f,
            // Right (+X)
             0.5f, -0.5f,  0.5f,  1f, 0f, 0f,  0f, 0f,
             0.5f, -0.5f, -0.5f,  1f, 0f, 0f,  1f, 0f,
             0.5f,  0.5f, -0.5f,  1f, 0f, 0f,  1f, 1f,
             0.5f,  0.5f,  0.5f,  1f, 0f, 0f,  0f, 1f,
            // Left (-X)
            -0.5f, -0.5f, -0.5f, -1f, 0f, 0f,  0f, 0f,
            -0.5f, -0.5f,  0.5f, -1f, 0f, 0f,  1f, 0f,
            -0.5f,  0.5f,  0.5f, -1f, 0f, 0f,  1f, 1f,
            -0.5f,  0.5f, -0.5f, -1f, 0f, 0f,  0f, 1f
        )
        val idx = shortArrayOf(
            0, 1, 2, 0, 2, 3,
            4, 5, 6, 4, 6, 7,
            8, 9, 10, 8, 10, 11,
            12, 13, 14, 12, 14, 15,
            16, 17, 18, 16, 18, 19,
            20, 21, 22, 20, 22, 23
        )
        return MeshBuffer(v, idx)
    }

    private fun buildSphere(slices: Int, stacks: Int): MeshBuffer {
        val verts = mutableListOf<Float>()
        val inds = mutableListOf<Short>()
        for (i in 0..stacks) {
            val v = i.toFloat() / stacks
            val phi = v * PI.toFloat()
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * (2.0 * PI).toFloat()
                val x = cos(theta) * sin(phi)
                val y = cos(phi)
                val z = sin(theta) * sin(phi)
                verts.addAll(listOf(x * 0.5f, y * 0.5f, z * 0.5f, x, y, z, u, v))
            }
        }
        val row = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (i * row + j).toShort()
                val b = ((i + 1) * row + j).toShort()
                val c = ((i + 1) * row + j + 1).toShort()
                val d = (i * row + j + 1).toShort()
                inds.addAll(listOf(a, b, d, b, c, d))
            }
        }
        return MeshBuffer(verts.toFloatArray(), inds.toShortArray())
    }

    private fun buildCylinder(slices: Int, topRadius: Float, bottomRadius: Float): MeshBuffer {
        val verts = mutableListOf<Float>()
        val inds = mutableListOf<Short>()
        for (i in 0..1) {
            val y = if (i == 0) -0.5f else 0.5f
            val r = if (i == 0) bottomRadius * 0.5f else topRadius * 0.5f
            for (j in 0..slices) {
                val u = j.toFloat() / slices
                val theta = u * (2.0 * PI).toFloat()
                val nx = cos(theta)
                val nz = sin(theta)
                verts.addAll(listOf(nx * r, y, nz * r, nx, 0f, nz, u, i.toFloat()))
            }
        }
        val row = slices + 1
        for (j in 0 until slices) {
            val a = j.toShort()
            val b = (row + j).toShort()
            val c = (row + j + 1).toShort()
            val d = (j + 1).toShort()
            inds.addAll(listOf(a, b, d, b, c, d))
        }
        return MeshBuffer(verts.toFloatArray(), inds.toShortArray())
    }

    private fun buildBlade(): MeshBuffer {
        // Tapered diamond-section sword blade extending from y=0 to y=1.0
        val v = floatArrayOf(
            // Base diamond
             0.00f, 0.0f,  0.04f,  0f, 0f,  1f, 0f, 0f,
             0.07f, 0.0f,  0.00f,  1f, 0f,  0f, 1f, 0f,
             0.00f, 0.0f, -0.04f,  0f, 0f, -1f, 0f, 0f,
            -0.07f, 0.0f,  0.00f, -1f, 0f,  0f, 1f, 0f,
            // Mid taper
             0.00f, 0.72f,  0.03f,  0f, 0f,  1f, 0f, 0.7f,
             0.05f, 0.72f,  0.00f,  1f, 0f,  0f, 1f, 0.7f,
             0.00f, 0.72f, -0.03f,  0f, 0f, -1f, 0f, 0.7f,
            -0.05f, 0.72f,  0.00f, -1f, 0f,  0f, 1f, 0.7f,
            // Tip
             0.00f, 1.00f,  0.00f,  0f, 1f,  0f, 0.5f, 1f
        )
        val idx = shortArrayOf(
            0, 1, 5, 0, 5, 4,
            1, 2, 6, 1, 6, 5,
            2, 3, 7, 2, 7, 6,
            3, 0, 4, 3, 4, 7,
            4, 5, 8,
            5, 6, 8,
            6, 7, 8,
            7, 4, 8
        )
        return MeshBuffer(v, idx)
    }
}
