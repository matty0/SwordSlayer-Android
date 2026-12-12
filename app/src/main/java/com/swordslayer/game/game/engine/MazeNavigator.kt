package com.swordslayer.game.game.engine

import com.swordslayer.game.data.Direction
import com.swordslayer.game.data.EnemyDefinition
import com.swordslayer.game.data.GridPos
import com.swordslayer.game.data.LevelDefinition
import kotlin.math.PI

data class NavigationPaths(
    val canForward: Boolean,
    val canLeft: Boolean,
    val canRight: Boolean
)

data class MazeWorldSnapshot(
    val level: LevelDefinition,
    val gridPos: GridPos,
    val facing: Direction,
    val worldX: Float,
    val worldZ: Float,
    val yawRadians: Float,
    val isTransitioning: Boolean,
    val walkCyclePhase: Float,
    val defeatedEnemies: Set<GridPos>,
    val collectedGems: Set<GridPos>,
    val paths: NavigationPaths,
    val dogFetchPos: GridPos? = null,
    val dogCallSeq: Int = 0
)

class MazeNavigator(private var level: LevelDefinition) {

    companion object {
        const val CELL_SIZE = 3.2f
        const val MOVE_DURATION = 0.32f
        const val TURN_DURATION = 0.24f
    }

    private var currentPos: GridPos = level.startPos
    private var currentDir: Direction = level.startDirection
    private val defeatedEnemies = mutableSetOf<GridPos>()
    private val collectedGems = mutableSetOf<GridPos>()

    private var startX = currentPos.x * CELL_SIZE
    private var startZ = currentPos.z * CELL_SIZE
    private var targetX = startX
    private var targetZ = startZ
    private var currentWorldX = startX
    private var currentWorldZ = startZ

    private var startYaw = currentDir.yawRadians
    private var targetYaw = currentDir.yawRadians
    private var currentYaw = currentDir.yawRadians

    private var animElapsed = 0f
    private var animDuration = 0f
    private var isMoving = false
    private var walkCyclePhase = 0f
    private var dogFetchPos: GridPos? = null
    private var dogFetchTimer = 0f
    private var dogCallSeq = 0

    var onEnemyEncounter: ((GridPos, EnemyDefinition) -> Unit)? = null
    var onGemCollected: ((GridPos, Int) -> Unit)? = null
    var onTileStepped: ((GridPos) -> Unit)? = null
    var onExitReached: (() -> Unit)? = null
    var onExitBlocked: ((String) -> Unit)? = null

    fun loadLevel(newLevel: LevelDefinition) {
        level = newLevel
        currentPos = newLevel.startPos
        currentDir = newLevel.startDirection
        defeatedEnemies.clear()
        collectedGems.clear()
        startX = currentPos.x * CELL_SIZE
        startZ = currentPos.z * CELL_SIZE
        targetX = startX
        targetZ = startZ
        currentWorldX = startX
        currentWorldZ = startZ
        startYaw = currentDir.yawRadians
        targetYaw = currentDir.yawRadians
        currentYaw = currentDir.yawRadians
        isMoving = false
        animElapsed = 0f
        animDuration = 0f
        walkCyclePhase = 0f
        dogFetchPos = null
        dogFetchTimer = 0f
    }

    fun restoreState(
        pos: GridPos,
        dir: Direction,
        defeated: Set<GridPos>,
        collected: Set<GridPos>
    ) {
        currentPos = pos
        currentDir = dir
        defeatedEnemies.clear()
        defeatedEnemies.addAll(defeated)
        collectedGems.clear()
        collectedGems.addAll(collected)
        startX = currentPos.x * CELL_SIZE
        startZ = currentPos.z * CELL_SIZE
        targetX = startX
        targetZ = startZ
        currentWorldX = startX
        currentWorldZ = startZ
        startYaw = currentDir.yawRadians
        targetYaw = currentDir.yawRadians
        currentYaw = currentDir.yawRadians
        isMoving = false
        animElapsed = 0f
        animDuration = 0f
        walkCyclePhase = 0f
        dogFetchPos = null
        dogFetchTimer = 0f
    }

    fun stepForward(): Boolean {
        if (isMoving) return false
        val next = GridPos(currentPos.x + currentDir.dx, currentPos.z + currentDir.dz)
        if (!level.isWalkable(next.x, next.z)) return false

        currentPos = next
        startX = currentWorldX
        startZ = currentWorldZ
        targetX = next.x * CELL_SIZE
        targetZ = next.z * CELL_SIZE
        startYaw = currentYaw
        targetYaw = currentYaw
        animElapsed = 0f
        animDuration = MOVE_DURATION
        isMoving = true
        return true
    }

    fun turnLeft(): Boolean {
        if (isMoving) return false
        currentDir = currentDir.turnLeft()
        startTurnAnimation(deltaYaw = (PI / 2.0).toFloat())
        return true
    }

    fun turnRight(): Boolean {
        if (isMoving) return false
        currentDir = currentDir.turnRight()
        startTurnAnimation(deltaYaw = (-PI / 2.0).toFloat())
        return true
    }

    fun turnAround(): Boolean {
        if (isMoving) return false
        currentDir = currentDir.turnAround()
        startTurnAnimation(deltaYaw = PI.toFloat())
        return true
    }

    private fun startTurnAnimation(deltaYaw: Float) {
        startX = currentWorldX
        startZ = currentWorldZ
        targetX = currentWorldX
        targetZ = currentWorldZ
        startYaw = currentYaw
        targetYaw = currentYaw + deltaYaw
        animElapsed = 0f
        animDuration = TURN_DURATION
        isMoving = true
    }

    fun markEnemyDefeated(pos: GridPos) {
        defeatedEnemies.add(pos)
    }

    fun update(dt: Float) {
        if (dogFetchTimer > 0f) {
            dogFetchTimer -= dt
            if (dogFetchTimer <= 0f) {
                dogFetchTimer = 0f
                dogFetchPos = null
            }
        }
        if (!isMoving) return
        animElapsed += dt
        val rawT = (animElapsed / animDuration).coerceIn(0f, 1f)
        val smoothT = rawT * rawT * (3f - 2f * rawT)

        currentWorldX = startX + (targetX - startX) * smoothT
        currentWorldZ = startZ + (targetZ - startZ) * smoothT
        currentYaw = startYaw + (targetYaw - startYaw) * smoothT

        val isTranslating = (targetX != startX || targetZ != startZ)
        if (isTranslating) {
            walkCyclePhase += dt * 11f
        }

        if (rawT >= 1f) {
            isMoving = false
            currentWorldX = targetX
            currentWorldZ = targetZ
            currentYaw = normalizeAngle(currentDir.yawRadians)
            checkTileTriggers()
        }
    }

    fun collectNearbyGemsForDog(maxSteps: Int = 2): List<GridPos> {
        val visited = mutableSetOf(currentPos)
        val queue = ArrayDeque<Pair<GridPos, Int>>()
        queue.add(currentPos to 0)
        val found = mutableListOf<GridPos>()

        while (queue.isNotEmpty()) {
            val (pos, dist) = queue.removeFirst()
            if (level.gemSpawns.contains(pos) && !collectedGems.contains(pos)) {
                collectedGems.add(pos)
                found.add(pos)
            }
            if (dist >= maxSteps) continue
            for (dir in Direction.values()) {
                val next = GridPos(pos.x + dir.dx, pos.z + dir.dz)
                if (level.isWalkable(next.x, next.z) && visited.add(next)) {
                    queue.add(next to (dist + 1))
                }
            }
        }

        if (found.isNotEmpty()) {
            dogFetchPos = found.first()
            dogFetchTimer = 0.55f
        }
        return found
    }

    fun callDogNow() {
        dogFetchPos = null
        dogFetchTimer = 0f
        dogCallSeq += 1
    }

    private fun checkTileTriggers() {
        val enemy = level.enemySpawns[currentPos]
        if (enemy != null && !defeatedEnemies.contains(currentPos)) {
            onEnemyEncounter?.invoke(currentPos, enemy)
            return
        }
        if (level.gemSpawns.contains(currentPos) && !collectedGems.contains(currentPos)) {
            collectedGems.add(currentPos)
            onGemCollected?.invoke(currentPos, LevelDefinition.GEM_PICKUP_VALUE)
        }
        onTileStepped?.invoke(currentPos)
        if (currentPos == level.exitPos) {
            if ((level.isFinalBoss || level.isGodChallenge) && defeatedEnemies.size < level.enemySpawns.size) {
                onExitBlocked?.invoke(
                    if (level.isGodChallenge) {
                        "Defeat Shendi to claim the God Challenge victory!"
                    } else {
                        "Defeat Cerberous & Marida before claiming Final Boss victory!"
                    }
                )
                return
            }
            onExitReached?.invoke()
        }
    }

    fun availablePaths(): NavigationPaths {
        val forwardPos = GridPos(currentPos.x + currentDir.dx, currentPos.z + currentDir.dz)
        val leftDir = currentDir.turnLeft()
        val leftPos = GridPos(currentPos.x + leftDir.dx, currentPos.z + leftDir.dz)
        val rightDir = currentDir.turnRight()
        val rightPos = GridPos(currentPos.x + rightDir.dx, currentPos.z + rightDir.dz)
        return NavigationPaths(
            canForward = level.isWalkable(forwardPos.x, forwardPos.z),
            canLeft = level.isWalkable(leftPos.x, leftPos.z),
            canRight = level.isWalkable(rightPos.x, rightPos.z)
        )
    }

    fun snapshot(): MazeWorldSnapshot = MazeWorldSnapshot(
        level = level,
        gridPos = currentPos,
        facing = currentDir,
        worldX = currentWorldX,
        worldZ = currentWorldZ,
        yawRadians = currentYaw,
        isTransitioning = isMoving,
        walkCyclePhase = walkCyclePhase,
        defeatedEnemies = defeatedEnemies.toSet(),
        collectedGems = collectedGems.toSet(),
        paths = availablePaths(),
        dogFetchPos = dogFetchPos,
        dogCallSeq = dogCallSeq
    )

    private fun normalizeAngle(angle: Float): Float {
        var a = angle
        while (a > PI) a -= (2.0 * PI).toFloat()
        while (a < -PI) a += (2.0 * PI).toFloat()
        return a
    }
}
