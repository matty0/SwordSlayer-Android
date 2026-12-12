package com.swordslayer.game.game.render

import android.opengl.GLES30
import android.opengl.Matrix
import com.swordslayer.game.data.CellType
import com.swordslayer.game.data.PlayerProgress
import com.swordslayer.game.data.ThemeType
import com.swordslayer.game.game.combat.CombatSnapshot
import com.swordslayer.game.game.combat.EnemyAiPhase
import com.swordslayer.game.game.engine.MazeNavigator
import com.swordslayer.game.game.engine.MazeWorldSnapshot
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

class MazeGLRenderer(
    private val isForgePreview: Boolean = false,
    private val onFrameTick: ((Float) -> Unit)? = null
) : android.opengl.GLSurfaceView.Renderer {

    private lateinit var shader: ShaderProgram
    private lateinit var meshes: ProceduralMeshes
    private lateinit var stickRenderer: StickFigureRenderer
    private val mat = MatrixMath()

    @Volatile
    private var worldSnapshot: MazeWorldSnapshot? = null

    @Volatile
    private var combatSnapshot: CombatSnapshot = CombatSnapshot()

    @Volatile
    private var playerProgress: PlayerProgress = PlayerProgress()

    private var lastTimeNs = System.nanoTime()
    private var lastFrameDt = 0.016f
    private var totalTimeSec = 0f
    private var aspectRatio = 1f
    private var lastDogCallSeq = 0
    private var dogCallHopTimer = 0f

    fun updateState(
        world: MazeWorldSnapshot?,
        combat: CombatSnapshot,
        progress: PlayerProgress
    ) {
        worldSnapshot = world
        combatSnapshot = combat
        playerProgress = progress
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        shader = ShaderProgram()
        meshes = ProceduralMeshes()
        stickRenderer = StickFigureRenderer(shader, meshes, mat)
        lastTimeNs = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        aspectRatio = if (height > 0) width.toFloat() / height.toFloat() else 1f
        Matrix.perspectiveM(mat.projection, 0, 58f, aspectRatio, 0.15f, 95f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastTimeNs) / 1_000_000_000.0f).coerceIn(0.001f, 0.05f)
        lastTimeNs = now
        lastFrameDt = dt
        totalTimeSec += dt

        onFrameTick?.invoke(dt)

        if (isForgePreview) {
            renderForgePreview()
        } else {
            renderMazeScene()
        }
    }

    private fun renderForgePreview() {
        val sky = floatArrayOf(0.05f, 0.06f, 0.09f)
        GLES30.glClearColor(sky[0], sky[1], sky[2], 1f)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        shader.use()
        val camX = 0f
        val camY = 1.65f
        val camZ = 3.1f
        Matrix.setLookAtM(mat.view, 0, camX, camY, camZ, 0f, 1.05f, 0f, 0f, 1f, 0f)
        mat.updateViewProjection()

        GLES30.glUniform3f(shader.uCameraPosLoc, camX, camY, camZ)
        GLES30.glUniform3f(shader.uLightColorLoc, 1.0f, 0.88f, 0.72f)
        GLES30.glUniform3fv(shader.uFogColorLoc, 1, sky, 0)
        GLES30.glUniform1f(shader.uFogDensityLoc, 0.02f)
        GLES30.glUniform1f(shader.uTimeLoc, totalTimeSec)

        // Stone Forge Pedestal
        mat.resetModel()
        mat.translate(0f, -0.15f, 0f)
        mat.scale(1.8f, 0.30f, 1.8f)
        GLES30.glUniformMatrix4fv(shader.uMvpLoc, 1, false, mat.computeMvp(), 0)
        GLES30.glUniformMatrix4fv(shader.uModelLoc, 1, false, mat.model, 0)
        GLES30.glUniform3f(shader.uBaseColorLoc, 0.20f, 0.22f, 0.27f)
        GLES30.glUniform3f(shader.uAccentColorLoc, 0.35f, 0.26f, 0.18f)
        GLES30.glUniform3f(shader.uEmissiveColorLoc, 0f, 0f, 0f)
        GLES30.glUniform1f(shader.uMetallicLoc, 0.4f)
        GLES30.glUniform1i(shader.uTextureModeLoc, 1)
        meshes.cylinder.draw()

        mat.resetModel()
        stickRenderer.drawHero(
            worldX = 0f,
            worldZ = 0f,
            yawRadians = Math.PI.toFloat(),
            walkPhase = 0f,
            progress = playerProgress,
            combat = CombatSnapshot(),
            isPreviewSpin = true,
            timeSec = totalTimeSec
        )

        if (playerProgress.hasActiveDog) {
            val isMarida = playerProgress.activeDogId == PlayerProgress.DOG_ID_MARIDA
            val isCerberous = playerProgress.activeDogId == PlayerProgress.DOG_ID_CERBEROUS
            val orbitAngle = totalTimeSec * 0.628f
            val dogPx = -0.82f * cos(orbitAngle)
            val dogPz = -0.82f * sin(orbitAngle)
            mat.resetModel()
            if (isMarida) {
                stickRenderer.drawMaridaCompanion(
                    worldX = dogPx,
                    worldZ = dogPz,
                    yawRadians = Math.PI.toFloat(),
                    walkPhase = totalTimeSec * 3.5f,
                    biteProgress = 0f,
                    isPreviewSpin = true,
                    timeSec = totalTimeSec,
                    equippedArmor = playerProgress.equippedDogArmor
                )
            } else {
                stickRenderer.drawArmoredDog(
                    worldX = dogPx,
                    worldZ = dogPz,
                    yawRadians = Math.PI.toFloat(),
                    walkPhase = totalTimeSec * 3.5f,
                    biteProgress = 0f,
                    isPreviewSpin = true,
                    timeSec = totalTimeSec,
                    isCerberous = isCerberous,
                    equippedArmor = playerProgress.equippedDogArmor
                )
            }
        }
    }

    private fun renderMazeScene() {
        val world = worldSnapshot ?: return
        val theme = world.level.theme
        val sky = theme.skyColor
        GLES30.glClearColor(sky[0], sky[1], sky[2], 1f)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        shader.use()

        // Third-person over-shoulder camera anchored behind the hero inside tall-walled corridors
        val forwardX = -sin(world.yawRadians)
        val forwardZ = -cos(world.yawRadians)
        val camDist = if (combatSnapshot.active) 2.55f else 2.20f
        val camX = world.worldX - forwardX * camDist
        val camY = if (combatSnapshot.active) 2.15f else 2.35f
        val camZ = world.worldZ - forwardZ * camDist

        val lookTargetX = world.worldX + forwardX * 2.4f
        val lookTargetY = if (combatSnapshot.active) 1.35f else 1.45f
        val lookTargetZ = world.worldZ + forwardZ * 2.4f

        Matrix.setLookAtM(mat.view, 0, camX, camY, camZ, lookTargetX, lookTargetY, lookTargetZ, 0f, 1f, 0f)
        mat.updateViewProjection()

        GLES30.glUniform3f(shader.uCameraPosLoc, camX, camY, camZ)
        GLES30.glUniform3fv(shader.uLightColorLoc, 1, theme.lightColor, 0)
        GLES30.glUniform3fv(shader.uFogColorLoc, 1, theme.fogColor, 0)
        GLES30.glUniform1f(shader.uFogDensityLoc, theme.fogDensity)
        GLES30.glUniform1f(shader.uTimeLoc, totalTimeSec)

        drawMazeGeometry(world, theme)
        drawExitPortal(world)
        drawGemPickups(world)

        // Draw Hero stick figure
        mat.resetModel()
        stickRenderer.drawHero(
            worldX = world.worldX,
            worldZ = world.worldZ,
            yawRadians = world.yawRadians,
            walkPhase = world.walkCyclePhase,
            progress = playerProgress,
            combat = combatSnapshot,
            timeSec = totalTimeSec
        )

        // Draw Active Companion (Armored War Dog, 3-Headed Cerberous, or 3-Headed Lightning Hydra Marida)
        if (playerProgress.hasActiveDog) {
            if (world.dogCallSeq != lastDogCallSeq) {
                lastDogCallSeq = world.dogCallSeq
                dogCallHopTimer = 0.45f
            }
            if (dogCallHopTimer > 0f) {
                dogCallHopTimer = (dogCallHopTimer - lastFrameDt).coerceAtLeast(0f)
            }
            val isMarida = playerProgress.activeDogId == PlayerProgress.DOG_ID_MARIDA
            val isCerberous = playerProgress.activeDogId == PlayerProgress.DOG_ID_CERBEROUS
            val rightX = cos(world.yawRadians)
            val rightZ = -sin(world.yawRadians)
            val fetchTarget = world.dogFetchPos
            val hopOffset = if (dogCallHopTimer > 0f) {
                sin((dogCallHopTimer / 0.45f) * Math.PI.toFloat()) * 0.25f
            } else {
                0f
            }
            val dogX: Float
            val dogZ: Float
            val dogPhase: Float
            if (combatSnapshot.active) {
                dogX = world.worldX + rightX * 0.72f + forwardX * 0.55f
                dogZ = world.worldZ + rightZ * 0.72f + forwardZ * 0.55f
                dogPhase = totalTimeSec * 9f
            } else if (fetchTarget != null) {
                dogX = fetchTarget.x * MazeNavigator.CELL_SIZE
                dogZ = fetchTarget.z * MazeNavigator.CELL_SIZE
                dogPhase = totalTimeSec * 14f
            } else {
                dogX = world.worldX + rightX * 0.68f - forwardX * 0.24f
                dogZ = world.worldZ + rightZ * 0.68f - forwardZ * 0.24f
                dogPhase = if (world.isTransitioning || dogCallHopTimer > 0f) {
                    (world.walkCyclePhase + totalTimeSec * 4f) * 1.25f
                } else {
                    totalTimeSec * 3.2f
                }
            }
            mat.resetModel()
            mat.translate(0f, hopOffset, 0f)
            if (isMarida) {
                stickRenderer.drawMaridaCompanion(
                    worldX = dogX,
                    worldZ = dogZ,
                    yawRadians = world.yawRadians,
                    walkPhase = dogPhase,
                    biteProgress = combatSnapshot.dogBiteProgress,
                    timeSec = totalTimeSec,
                    equippedArmor = playerProgress.equippedDogArmor
                )
            } else {
                stickRenderer.drawArmoredDog(
                    worldX = dogX,
                    worldZ = dogZ,
                    yawRadians = world.yawRadians,
                    walkPhase = dogPhase,
                    biteProgress = combatSnapshot.dogBiteProgress,
                    timeSec = totalTimeSec,
                    isCerberous = isCerberous,
                    equippedArmor = playerProgress.equippedDogArmor
                )
            }
        }

        // Draw Enemies & Bosses in the maze
        for ((pos, enemyDef) in world.level.enemySpawns) {
            if (world.defeatedEnemies.contains(pos)) continue
            val isCurrentDuel = combatSnapshot.active && combatSnapshot.tilePos == pos
            val ex = pos.x * MazeNavigator.CELL_SIZE
            val ez = pos.z * MazeNavigator.CELL_SIZE
            // Enemies face back toward hero during duel or toward corridor center
            val enemyYaw = if (isCurrentDuel) {
                world.yawRadians + Math.PI.toFloat()
            } else {
                totalTimeSec * 0.4f
            }
            val duelZOffset = if (isCurrentDuel) forwardZ * 0.85f else 0f
            val duelXOffset = if (isCurrentDuel) forwardX * 0.85f else 0f

            mat.resetModel()
            stickRenderer.drawEnemy(
                worldX = ex + duelXOffset,
                worldZ = ez + duelZOffset,
                yawRadians = enemyYaw,
                enemy = enemyDef,
                aiPhase = if (isCurrentDuel) combatSnapshot.enemyAiPhase else EnemyAiPhase.IDLE,
                telegraphProgress = if (isCurrentDuel) combatSnapshot.enemyTelegraphProgress else 0f,
                hitFlash = if (isCurrentDuel) combatSnapshot.enemyHitFlash else 0f,
                bossPhase = if (isCurrentDuel) combatSnapshot.bossPhase else 1,
                timeSec = totalTimeSec
            )
        }
    }

    private fun drawMazeGeometry(world: MazeWorldSnapshot, theme: ThemeType) {
        val cell = MazeNavigator.CELL_SIZE
        val wallHeight = 4.4f // Tall walls blocking line-of-sight over the maze

        for (z in 0 until world.level.gridHeight) {
            for (x in 0 until world.level.gridWidth) {
                val wx = x * cell
                val wz = z * cell
                val type = world.level.cells[z][x]

                if (type == CellType.WALL) {
                    mat.resetModel()
                    mat.translate(wx, wallHeight * 0.5f, wz)
                    mat.scale(cell, wallHeight, cell)
                    submitEnvironmentCube(
                        baseColor = theme.wallColor,
                        accentColor = theme.wallAccentColor,
                        textureMode = theme.textureMode,
                        metallic = 0.15f
                    )
                } else {
                    // Floor slab
                    mat.resetModel()
                    mat.translate(wx, -0.15f, wz)
                    mat.scale(cell, 0.30f, cell)
                    submitEnvironmentCube(
                        baseColor = theme.floorColor,
                        accentColor = theme.wallAccentColor,
                        textureMode = theme.textureMode,
                        metallic = 0.08f
                    )
                }
            }
        }
    }

    private fun drawExitPortal(world: MazeWorldSnapshot) {
        val cell = MazeNavigator.CELL_SIZE
        val ex = world.level.exitPos.x * cell
        val ez = world.level.exitPos.z * cell
        val pulse = 0.65f + 0.35f * sin(totalTimeSec * 3.5f)
        val portalEmissive = floatArrayOf(0.25f * pulse, 0.85f * pulse, 0.72f * pulse)

        mat.resetModel()
        mat.translate(ex, 1.35f, ez)
        mat.rotateDeg(totalTimeSec * 42f, 0f, 1f, 0f)
        mat.scale(0.85f, 2.2f, 0.25f)
        GLES30.glUniformMatrix4fv(shader.uMvpLoc, 1, false, mat.computeMvp(), 0)
        GLES30.glUniformMatrix4fv(shader.uModelLoc, 1, false, mat.model, 0)
        GLES30.glUniform3f(shader.uBaseColorLoc, 0.25f, 0.95f, 0.80f)
        GLES30.glUniform3f(shader.uAccentColorLoc, 0.25f, 0.95f, 0.80f)
        GLES30.glUniform3fv(shader.uEmissiveColorLoc, 1, portalEmissive, 0)
        GLES30.glUniform1f(shader.uMetallicLoc, 0.6f)
        GLES30.glUniform1i(shader.uTextureModeLoc, -1)
        meshes.cube.draw()
    }

    private fun drawGemPickups(world: MazeWorldSnapshot) {
        val cell = MazeNavigator.CELL_SIZE
        val pulse = 0.72f + 0.28f * sin(totalTimeSec * 4.2f)
        val gemEmissive = floatArrayOf(0.18f * pulse, 0.72f * pulse, 1.0f * pulse)
        for (pos in world.level.gemSpawns) {
            if (world.collectedGems.contains(pos)) continue
            val gx = pos.x * cell
            val gz = pos.z * cell
            val bobY = 0.92f + 0.14f * sin(totalTimeSec * 3.1f)
            val rotDeg = totalTimeSec * 75f

            // Top crystal pyramid
            mat.resetModel()
            mat.translate(gx, bobY + 0.22f, gz)
            mat.rotateDeg(rotDeg, 0f, 1f, 0f)
            mat.scale(0.38f, 0.44f, 0.38f)
            GLES30.glUniformMatrix4fv(shader.uMvpLoc, 1, false, mat.computeMvp(), 0)
            GLES30.glUniformMatrix4fv(shader.uModelLoc, 1, false, mat.model, 0)
            GLES30.glUniform3f(shader.uBaseColorLoc, 0.22f, 0.80f, 1.0f)
            GLES30.glUniform3f(shader.uAccentColorLoc, 0.55f, 0.92f, 1.0f)
            GLES30.glUniform3fv(shader.uEmissiveColorLoc, 1, gemEmissive, 0)
            GLES30.glUniform1f(shader.uMetallicLoc, 0.75f)
            GLES30.glUniform1i(shader.uTextureModeLoc, -1)
            meshes.cone.draw()

            // Bottom crystal pyramid
            mat.resetModel()
            mat.translate(gx, bobY - 0.22f, gz)
            mat.rotateDeg(rotDeg, 0f, 1f, 0f)
            mat.rotateDeg(180f, 1f, 0f, 0f)
            mat.scale(0.38f, 0.44f, 0.38f)
            GLES30.glUniformMatrix4fv(shader.uMvpLoc, 1, false, mat.computeMvp(), 0)
            GLES30.glUniformMatrix4fv(shader.uModelLoc, 1, false, mat.model, 0)
            meshes.cone.draw()
        }
    }

    private fun submitEnvironmentCube(
        baseColor: FloatArray,
        accentColor: FloatArray,
        textureMode: Int,
        metallic: Float
    ) {
        GLES30.glUniformMatrix4fv(shader.uMvpLoc, 1, false, mat.computeMvp(), 0)
        GLES30.glUniformMatrix4fv(shader.uModelLoc, 1, false, mat.model, 0)
        GLES30.glUniform3fv(shader.uBaseColorLoc, 1, baseColor, 0)
        GLES30.glUniform3fv(shader.uAccentColorLoc, 1, accentColor, 0)
        GLES30.glUniform3f(shader.uEmissiveColorLoc, 0f, 0f, 0f)
        GLES30.glUniform1f(shader.uMetallicLoc, metallic)
        GLES30.glUniform1i(shader.uTextureModeLoc, textureMode)
        meshes.cube.draw()
    }
}
