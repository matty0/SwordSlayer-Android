package com.swordslayer.game.game.render

import android.opengl.GLES30

class ShaderProgram {

    val programId: Int

    val uMvpLoc: Int
    val uModelLoc: Int
    val uCameraPosLoc: Int
    val uBaseColorLoc: Int
    val uAccentColorLoc: Int
    val uEmissiveColorLoc: Int
    val uLightColorLoc: Int
    val uFogColorLoc: Int
    val uFogDensityLoc: Int
    val uTextureModeLoc: Int
    val uTimeLoc: Int
    val uMetallicLoc: Int

    init {
        val vertexShader = compileShader(GLES30.GL_VERTEX_SHADER, VERTEX_SHADER_SRC)
        val fragmentShader = compileShader(GLES30.GL_FRAGMENT_SHADER, FRAGMENT_SHADER_SRC)
        programId = GLES30.glCreateProgram().also { prog ->
            GLES30.glAttachShader(prog, vertexShader)
            GLES30.glAttachShader(prog, fragmentShader)
            GLES30.glLinkProgram(prog)
            val status = IntArray(1)
            GLES30.glGetProgramiv(prog, GLES30.GL_LINK_STATUS, status, 0)
            if (status[0] == 0) {
                val log = GLES30.glGetProgramInfoLog(prog)
                GLES30.glDeleteProgram(prog)
                throw IllegalStateException("OpenGL shader link failed: $log")
            }
        }
        GLES30.glDeleteShader(vertexShader)
        GLES30.glDeleteShader(fragmentShader)

        uMvpLoc = GLES30.glGetUniformLocation(programId, "uMvp")
        uModelLoc = GLES30.glGetUniformLocation(programId, "uModel")
        uCameraPosLoc = GLES30.glGetUniformLocation(programId, "uCameraPos")
        uBaseColorLoc = GLES30.glGetUniformLocation(programId, "uBaseColor")
        uAccentColorLoc = GLES30.glGetUniformLocation(programId, "uAccentColor")
        uEmissiveColorLoc = GLES30.glGetUniformLocation(programId, "uEmissiveColor")
        uLightColorLoc = GLES30.glGetUniformLocation(programId, "uLightColor")
        uFogColorLoc = GLES30.glGetUniformLocation(programId, "uFogColor")
        uFogDensityLoc = GLES30.glGetUniformLocation(programId, "uFogDensity")
        uTextureModeLoc = GLES30.glGetUniformLocation(programId, "uTextureMode")
        uTimeLoc = GLES30.glGetUniformLocation(programId, "uTime")
        uMetallicLoc = GLES30.glGetUniformLocation(programId, "uMetallic")
    }

    fun use() {
        GLES30.glUseProgram(programId)
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, source)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetShaderInfoLog(shader)
            GLES30.glDeleteShader(shader)
            throw IllegalStateException("OpenGL shader compile failed: $log")
        }
        return shader
    }

    companion object {
        private const val VERTEX_SHADER_SRC = """#version 300 es
precision highp float;

layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec2 aUv;

uniform mat4 uMvp;
uniform mat4 uModel;

out vec3 vWorldPos;
out vec3 vNormal;
out vec2 vUv;

void main() {
    vec4 worldPos = uModel * vec4(aPosition, 1.0);
    vWorldPos = worldPos.xyz;
    vNormal = normalize(mat3(uModel) * aNormal);
    vUv = aUv;
    gl_Position = uMvp * vec4(aPosition, 1.0);
}
"""

        private const val FRAGMENT_SHADER_SRC = """#version 300 es
precision highp float;

in vec3 vWorldPos;
in vec3 vNormal;
in vec2 vUv;

uniform vec3 uCameraPos;
uniform vec3 uBaseColor;
uniform vec3 uAccentColor;
uniform vec3 uEmissiveColor;
uniform vec3 uLightColor;
uniform vec3 uFogColor;
uniform float uFogDensity;
uniform int uTextureMode;
uniform float uTime;
uniform float uMetallic;

out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float proceduralPattern(vec3 worldPos, vec2 uv, int mode) {
    if (mode < 0) return 0.0; // Solid actor/weapon material
    if (mode == 0) {
        // Swamp: organic moss & damp stone veins
        float n = sin(worldPos.x * 2.7 + worldPos.z * 2.1) * cos(worldPos.y * 3.4);
        return smoothstep(0.15, 0.75, n * 0.5 + 0.5) * 0.45;
    } else if (mode == 1) {
        // Castle: coursed ashlar stone blocks
        vec2 grid = vec2(worldPos.x + worldPos.z, worldPos.y * 1.4);
        float row = floor(grid.y * 1.6);
        grid.x += mod(row, 2.0) * 0.5;
        vec2 cell = fract(grid * 1.6);
        float mortar = step(0.06, cell.x) * step(0.06, cell.y);
        return (1.0 - mortar) * 0.35 + hash21(floor(grid * 1.6)) * 0.14;
    } else if (mode == 2) {
        // Desert: wind-carved sandstone strata
        float strata = sin(worldPos.y * 9.0 + sin(worldPos.x * 1.5 + worldPos.z * 1.5) * 1.2);
        return (strata * 0.5 + 0.5) * 0.28;
    } else if (mode == 3) {
        // City: architectural iron trim & riveted panels
        vec2 p = fract(vec2(worldPos.x + worldPos.z, worldPos.y) * 1.25);
        float border = step(0.08, p.x) * step(0.08, p.y) * step(p.x, 0.92) * step(p.y, 0.92);
        return (1.0 - border) * 0.48;
    } else {
        // Labyrinth: glowing obsidian rune seams
        vec2 p = fract(vec2(worldPos.x + worldPos.z, worldPos.y) * 1.1);
        float seam = 1.0 - smoothstep(0.0, 0.06, abs(p.x - 0.5)) * smoothstep(0.0, 0.06, abs(p.y - 0.5));
        float pulse = 0.65 + 0.35 * sin(uTime * 2.4 + worldPos.x + worldPos.z);
        return (1.0 - seam) * 0.35 * pulse;
    }
}

void main() {
    vec3 N = normalize(vNormal);
    vec3 L = normalize(vec3(0.45, 0.85, 0.35));
    vec3 V = normalize(uCameraPos - vWorldPos);
    vec3 H = normalize(L + V);

    float pat = proceduralPattern(vWorldPos, vUv, uTextureMode);
    vec3 albedo = mix(uBaseColor, uAccentColor, pat);

    // Hemisphere fill + key directional diffuse + specular highlight
    float hemi = N.y * 0.5 + 0.5;
    vec3 ambient = mix(uFogColor * 0.45, uLightColor * 0.42, hemi);
    float diff = max(dot(N, L), 0.0);
    float specPower = mix(18.0, 72.0, uMetallic);
    float spec = pow(max(dot(N, H), 0.0), specPower) * mix(0.22, 0.95, uMetallic);

    vec3 lit = albedo * (ambient + uLightColor * diff * 0.85) + uLightColor * spec + uEmissiveColor;

    // Distance exponential fog
    float dist = length(uCameraPos - vWorldPos);
    float fogFactor = 1.0 - exp(-pow(dist * uFogDensity, 1.6));
    vec3 finalColor = mix(lit, uFogColor, clamp(fogFactor, 0.0, 1.0));

    fragColor = vec4(finalColor, 1.0);
}
"""
    }
}
