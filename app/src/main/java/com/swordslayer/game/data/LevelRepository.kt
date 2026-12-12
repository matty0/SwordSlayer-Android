package com.swordslayer.game.data

import kotlin.random.Random

object LevelRepository {

    private val rawMaps: List<RawLevelSpec> = listOf(
        // SWAMP (1-3)
        RawLevelSpec(
            number = 1,
            title = "Bog Gate",
            theme = ThemeType.SWAMP,
            startDir = Direction.NORTH,
            clearBonusGems = 15,
            ascii = listOf(
                "#######",
                "#..E.X#",
                "####.##",
                "#GHE..#",
                "###.###",
                "#..S..#",
                "#######"
            )
        ),
        RawLevelSpec(
            number = 2,
            title = "Mossy Causeway",
            theme = ThemeType.SWAMP,
            startDir = Direction.NORTH,
            clearBonusGems = 20,
            ascii = listOf(
                "#######",
                "#X.E#G#",
                "#.###H#",
                "#E....#",
                "#.#.###",
                "#S....#",
                "#######"
            )
        ),
        RawLevelSpec(
            number = 3,
            title = "Fetid Fen",
            theme = ThemeType.SWAMP,
            startDir = Direction.EAST,
            clearBonusGems = 24,
            ascii = listOf(
                "#########",
                "#S.E#..X#",
                "#.#.#.###",
                "#...E...#",
                "###.#.#.#",
                "#GH...#.#",
                "#########"
            )
        ),

        // CASTLE (4-6) - Level 5 is Boss #1 (Blighted Warden)
        RawLevelSpec(
            number = 4,
            title = "Outer Bailey",
            theme = ThemeType.CASTLE,
            startDir = Direction.NORTH,
            clearBonusGems = 28,
            ascii = listOf(
                "#########",
                "#X..#E#G#",
                "###.#.#H#",
                "#E....#.#",
                "#.###.#E#",
                "#..S....#",
                "#########"
            )
        ),
        RawLevelSpec(
            number = 5,
            title = "Warden's Keep",
            theme = ThemeType.CASTLE,
            startDir = Direction.NORTH,
            clearBonusGems = 55,
            ascii = listOf(
                "#######",
                "#..X..#",
                "###B#.#",
                "#GH.E.#",
                "###.###",
                "#..S..#",
                "#######"
            ),
            bossName = "Blighted Iron Warden",
            bossGem = BossGem.VENOM_FANG
        ),
        RawLevelSpec(
            number = 6,
            title = "Armory Halls",
            theme = ThemeType.CASTLE,
            startDir = Direction.NORTH,
            clearBonusGems = 34,
            ascii = listOf(
                "#########",
                "#GHE...X#",
                "###.#.#.#",
                "#E..#E..#",
                "#.###.#.#",
                "#S......#",
                "#########"
            )
        ),

        // DESERT (7-9)
        RawLevelSpec(
            number = 7,
            title = "Sandstone Gate",
            theme = ThemeType.DESERT,
            startDir = Direction.NORTH,
            clearBonusGems = 38,
            ascii = listOf(
                "#########",
                "#X.#..E.#",
                "#..#.##.#",
                "#E....#G#",
                "#.#.###H#",
                "#S...E..#",
                "#########"
            )
        ),
        RawLevelSpec(
            number = 8,
            title = "Sunken Obelisk",
            theme = ThemeType.DESERT,
            startDir = Direction.EAST,
            clearBonusGems = 42,
            ascii = listOf(
                "#########",
                "#S.E..#X#",
                "#.###.#.#",
                "#...E...#",
                "#.#####H#",
                "#..E..#G#",
                "#########"
            )
        ),
        RawLevelSpec(
            number = 9,
            title = "Mirage Vault",
            theme = ThemeType.DESERT,
            startDir = Direction.NORTH,
            clearBonusGems = 48,
            ascii = listOf(
                "###########",
                "#X..#..E#G#",
                "###.#.###H#",
                "#E..E...#.#",
                "#.#####.#E#",
                "#...S.....#",
                "###########"
            )
        ),

        // CITY (10-12) - Level 10 is Boss #2 (Solar Warlord)
        RawLevelSpec(
            number = 10,
            title = "Citadel Plaza",
            theme = ThemeType.CITY,
            startDir = Direction.NORTH,
            clearBonusGems = 85,
            ascii = listOf(
                "#########",
                "#...X...#",
                "####B##.#",
                "#GH.E.E.#",
                "###.#.###",
                "#...S...#",
                "#########"
            ),
            bossName = "Solar Citadel Warlord",
            bossGem = BossGem.SOLAR_EMBER
        ),
        RawLevelSpec(
            number = 11,
            title = "Clockwork Arcade",
            theme = ThemeType.CITY,
            startDir = Direction.NORTH,
            clearBonusGems = 56,
            ascii = listOf(
                "###########",
                "#..E..#..X#",
                "#.#.#.#.###",
                "#E..#E....#",
                "###.###.#H#",
                "#S....E.#G#",
                "###########"
            )
        ),
        RawLevelSpec(
            number = 12,
            title = "Iron Viaduct",
            theme = ThemeType.CITY,
            startDir = Direction.EAST,
            clearBonusGems = 62,
            ascii = listOf(
                "###########",
                "#S..#E...X#",
                "#.#.#.###.#",
                "#..E....#.#",
                "###.###.#H#",
                "#...E...#G#",
                "###########"
            )
        ),

        // LABYRINTH (13-15) - Level 15 is Boss #3 (Chrono Sovereign)
        RawLevelSpec(
            number = 13,
            title = "Shadow Cloister",
            theme = ThemeType.LABYRINTH,
            startDir = Direction.NORTH,
            clearBonusGems = 70,
            ascii = listOf(
                "###########",
                "#X.E..#..E#",
                "#.#.###.#.#",
                "#...E...#.#",
                "###.#.###H#",
                "#S..#..E#G#",
                "###########"
            )
        ),
        RawLevelSpec(
            number = 14,
            title = "Rift Corridors",
            theme = ThemeType.LABYRINTH,
            startDir = Direction.NORTH,
            clearBonusGems = 78,
            ascii = listOf(
                "###########",
                "#..E.#.E.X#",
                "#.##.#.##.#",
                "#E...E....#",
                "#.###.###H#",
                "#..S....#G#",
                "###########"
            )
        ),
        RawLevelSpec(
            number = 15,
            title = "Heart of Obsidian",
            theme = ThemeType.LABYRINTH,
            startDir = Direction.NORTH,
            clearBonusGems = 150,
            ascii = listOf(
                "#########",
                "#...X...#",
                "###.B.#.#",
                "#GH...#E#",
                "###.###.#",
                "#...S...#",
                "#########"
            ),
            bossName = "Chrono Obsidian Sovereign",
            bossGem = BossGem.CHRONO_SHARD
        ),

        // FINAL BOSS SANCTUM (16) - Entry cost 600 Gems
        RawLevelSpec(
            number = PlayerProgress.FINAL_BOSS_LEVEL_NUMBER,
            title = "Storm Hydra Sanctum",
            theme = ThemeType.LABYRINTH,
            startDir = Direction.NORTH,
            clearBonusGems = 300,
            entryCostGems = PlayerProgress.FINAL_BOSS_ENTRY_COST,
            isFinalBoss = true,
            ascii = listOf(
                "#######",
                "#..X..#",
                "#..B..#",
                "#..C..#",
                "#.....#",
                "#..S..#",
                "#######"
            ),
            bossName = "Marida, Lightning Hydra"
        ),

        // GOD CHALLENGE (17) - Entry cost 10,000 Gems, Fight Shendi
        RawLevelSpec(
            number = PlayerProgress.GOD_CHALLENGE_LEVEL_NUMBER,
            title = "Celestial Sanctum",
            theme = ThemeType.CASTLE,
            startDir = Direction.NORTH,
            clearBonusGems = 0,
            entryCostGems = PlayerProgress.GOD_CHALLENGE_ENTRY_COST,
            isGodChallenge = true,
            ascii = listOf(
                "#######",
                "#..X..#",
                "#..B..#",
                "#.....#",
                "#.....#",
                "#..S..#",
                "#######"
            ),
            bossName = "Shendi"
        )
    )

    private val rawMissionMaps: List<RawLevelSpec> = listOf(
        RawLevelSpec(
            number = 101,
            title = "Gauntlet Pit",
            theme = ThemeType.CASTLE,
            startDir = Direction.EAST,
            clearBonusGems = 30,
            isMissionLevel = true,
            missionId = "slay_10_5m",
            enemyDifficultyLevel = 2,
            ascii = listOf(
                "###########",
                "#S.E.E.E.X#",
                "#.#.#.#.#.#",
                "#E..E.E..E#",
                "#.#.###.#.#",
                "#G.E.H.E.G#",
                "#.###.###.#",
                "#..E...E..#",
                "###########"
            )
        ),
        RawLevelSpec(
            number = 102,
            title = "Bloodlust Colosseum",
            theme = ThemeType.DESERT,
            startDir = Direction.EAST,
            clearBonusGems = 50,
            isMissionLevel = true,
            missionId = "slay_25_8m",
            enemyDifficultyLevel = 5,
            ascii = listOf(
                "###############",
                "#S.E.E.E.E.E.X#",
                "#.#.#.#.#.#.#.#",
                "#E.E.E.E.E.E.E#",
                "#.#.###.#.###.#",
                "#E.E.H.E.H.E.E#",
                "#.#.###.#.###.#",
                "#E.E.E.E.E.E.E#",
                "#.#.#.#.#.#.#.#",
                "#G.E.E.H.E.E.G#",
                "###############"
            )
        ),
        RawLevelSpec(
            number = 103,
            title = "Crystal Treasury",
            theme = ThemeType.CITY,
            startDir = Direction.EAST,
            clearBonusGems = 30,
            isMissionLevel = true,
            missionId = "gem_hunter_4m",
            enemyDifficultyLevel = 3,
            ascii = listOf(
                "#############",
                "#S.G.E.G.G.X#",
                "#.#.#.#.#.#.#",
                "#G.G#H.E#G.G#",
                "#.#.#.#.#.#.#",
                "#G.E.G.G.E.G#",
                "#.#.###.#.#.#",
                "#G.G.H.G.G.G#",
                "#############"
            )
        ),
        RawLevelSpec(
            number = 104,
            title = "Sprint Trial Grounds",
            theme = ThemeType.SWAMP,
            startDir = Direction.EAST,
            clearBonusGems = 35,
            isMissionLevel = true,
            missionId = "stage_clear_10m",
            enemyDifficultyLevel = 4,
            ascii = listOf(
                "#########",
                "#S.E.G.X#",
                "#.#.###.#",
                "#..E.H..#",
                "###.#.###",
                "#G..E..G#",
                "#########"
            )
        ),
        RawLevelSpec(
            number = 105,
            title = "Apex Boss Arena",
            theme = ThemeType.LABYRINTH,
            startDir = Direction.NORTH,
            clearBonusGems = 75,
            isMissionLevel = true,
            missionId = "boss_blitz_4m",
            enemyDifficultyLevel = 8,
            bossName = "Apex Obsidian Sovereign",
            ascii = listOf(
                "#########",
                "#...X...#",
                "####B####",
                "#G..E..G#",
                "#.#...#.#",
                "#H..S..H#",
                "#########"
            )
        ),
        RawLevelSpec(
            number = 106,
            title = "Quickstep Vault",
            theme = ThemeType.CASTLE,
            startDir = Direction.EAST,
            clearBonusGems = 25,
            isMissionLevel = true,
            missionId = "slay_5_2m",
            enemyDifficultyLevel = 2,
            ascii = listOf(
                "###########",
                "#S.E.E.E.X#",
                "#.#.###.#.#",
                "#E..G.H..E#",
                "###########"
            )
        ),
        RawLevelSpec(
            number = 107,
            title = "Obsidian Gem Vault",
            theme = ThemeType.LABYRINTH,
            startDir = Direction.EAST,
            clearBonusGems = 45,
            isMissionLevel = true,
            missionId = "gem_vault_6m",
            enemyDifficultyLevel = 4,
            ascii = listOf(
                "###############",
                "#S.G.G.E.G.G.X#",
                "#.#.#.#.#.#.#.#",
                "#G.G#G.H.G#G.G#",
                "#.#.#.#.#.#.#.#",
                "#G.E.G.G.G.E.G#",
                "#.#.###.###.#.#",
                "#G.G.H.G.G.G.G#",
                "###############"
            )
        ),
        RawLevelSpec(
            number = 108,
            title = "Twin Wyrm Sanctum",
            theme = ThemeType.LABYRINTH,
            startDir = Direction.NORTH,
            clearBonusGems = 120,
            isMissionLevel = true,
            missionId = "boss_gauntlet_7m",
            enemyDifficultyLevel = 10,
            bossName = "Obsidian Wyrm",
            ascii = listOf(
                "#########",
                "#...X...#",
                "###.B.###",
                "#G..E..G#",
                "###.B.###",
                "#H..S..H#",
                "#########"
            )
        ),
        RawLevelSpec(
            number = 109,
            title = "Sentinel Bastion",
            theme = ThemeType.CITY,
            startDir = Direction.EAST,
            clearBonusGems = 40,
            isMissionLevel = true,
            missionId = "shield_master_4m",
            enemyDifficultyLevel = 3,
            ascii = listOf(
                "###########",
                "#S.H.E.H.X#",
                "#.#.###.#.#",
                "#E..G.G..E#",
                "#.#.###.#.#",
                "#G.H.E.H.G#",
                "###########"
            )
        ),
        RawLevelSpec(
            number = 110,
            title = "Scorched Wargrounds",
            theme = ThemeType.DESERT,
            startDir = Direction.EAST,
            clearBonusGems = 90,
            isMissionLevel = true,
            missionId = "slay_40_12m",
            enemyDifficultyLevel = 6,
            ascii = listOf(
                "###############",
                "#S.E.E.E.E.E.X#",
                "#.#.#.#.#.#.#.#",
                "#E.E.E.E.E.E.E#",
                "#.#.#.#.#.#.#.#",
                "#E.H.E.G.E.H.E#",
                "#.#.#.#.#.#.#.#",
                "#E.E.E.E.E.E.E#",
                "#.#.#.#.#.#.#.#",
                "#G.E.E.H.E.E.G#",
                "###############"
            )
        )
    )

    val allLevels: List<LevelDefinition> by lazy {
        rawMaps.map { parseLevel(it) }
    }

    val missionLevels: List<LevelDefinition> by lazy {
        rawMissionMaps.map { parseLevel(it) }
    }

    fun findLevelOrNull(number: Int): LevelDefinition? {
        val spec = rawMaps.firstOrNull { it.number == number }
            ?: rawMissionMaps.firstOrNull { it.number == number }
            ?: return null
        return parseLevel(spec)
    }

    fun getLevel(number: Int): LevelDefinition {
        return findLevelOrNull(number) ?: parseLevel(rawMaps.first())
    }

    private fun parseLevel(spec: RawLevelSpec): LevelDefinition {
        val height = spec.ascii.size
        val width = spec.ascii.first().length
        var startPos = GridPos(1, 1)
        var exitPos = GridPos(width - 2, 1)
        val enemies = mutableMapOf<GridPos, EnemyDefinition>()
        val gems = mutableSetOf<GridPos>()
        var enemyIdx = 0
        var bossIdx = 0
        val enemyScaleLevel = spec.enemyDifficultyLevel ?: spec.number

        val grid = spec.ascii.mapIndexed { z, row ->
            row.mapIndexed { x, ch ->
                val pos = GridPos(x, z)
                when (ch) {
                    '#' -> CellType.WALL
                    'S' -> {
                        startPos = pos
                        CellType.START
                    }
                    'X' -> {
                        exitPos = pos
                        CellType.EXIT
                    }
                    'G' -> {
                        gems.add(pos)
                        CellType.GEM
                    }
                    'E' -> {
                        enemyIdx++
                        enemies[pos] = buildEnemy(enemyScaleLevel, spec.theme, enemyIdx)
                        CellType.ENEMY
                    }
                    'H' -> {
                        enemyIdx++
                        enemies[pos] = buildEnemy(enemyScaleLevel, spec.theme, enemyIdx, forceShield = true)
                        CellType.ENEMY
                    }
                    'C' -> {
                        enemies[pos] = buildCerberousSidekick()
                        CellType.ENEMY
                    }
                    'B' -> {
                        bossIdx++
                        enemies[pos] = buildBoss(
                            level = spec.number,
                            theme = spec.theme,
                            bossName = spec.bossName ?: "Labyrinth Lord",
                            rewardGem = spec.bossGem,
                            isFinalBoss = spec.isFinalBoss,
                            isGodChallenge = spec.isGodChallenge,
                            isMissionLevel = spec.isMissionLevel,
                            bossIdx = bossIdx - 1
                        )
                        CellType.BOSS
                    }
                    else -> CellType.FLOOR
                }
            }
        }

        return LevelDefinition(
            number = spec.number,
            title = spec.title,
            theme = spec.theme,
            gridWidth = width,
            gridHeight = height,
            cells = grid,
            startPos = startPos,
            startDirection = spec.startDir,
            exitPos = exitPos,
            enemySpawns = enemies,
            gemSpawns = gems,
            clearBonusGems = spec.clearBonusGems.toLong(),
            entryCostGems = spec.entryCostGems,
            isMissionLevel = spec.isMissionLevel,
            missionId = spec.missionId
        )
    }

    private fun buildEnemy(
        level: Int,
        theme: ThemeType,
        index: Int,
        forceShield: Boolean = false
    ): EnemyDefinition {
        val names = when (theme) {
            ThemeType.SWAMP -> listOf("Bog Stalker", "Mire Husk", "Sludge Raider")
            ThemeType.CASTLE -> listOf("Iron Sentry", "Halberd Guard", "Keep Knight")
            ThemeType.DESERT -> listOf("Dune Dervish", "Sand Jackal", "Sun Nomad")
            ThemeType.CITY -> listOf("Citadel Enforcer", "Clockwork Duelist", "Vanguard")
            ThemeType.LABYRINTH -> listOf("Void Shade", "Obsidian Reaver", "Rift Sentinel")
        }
        val hasShield = forceShield || Random.nextInt(10) == 0
        val hp = if (hasShield) 200 else 150
        val dmg = 10 + level * 2
        val interval = (2.25f - level * 0.055f).coerceAtLeast(1.25f)
        val windup = (0.85f - level * 0.018f).coerceAtLeast(0.52f)
        val unblockableChance = (0.18f + level * 0.015f).coerceAtMost(0.42f)
        val gemReward = 20L

        val color = when (theme) {
            ThemeType.SWAMP -> floatArrayOf(0.45f, 0.78f, 0.42f)
            ThemeType.CASTLE -> floatArrayOf(0.68f, 0.72f, 0.78f)
            ThemeType.DESERT -> floatArrayOf(0.92f, 0.65f, 0.28f)
            ThemeType.CITY -> floatArrayOf(0.38f, 0.75f, 0.92f)
            ThemeType.LABYRINTH -> floatArrayOf(0.84f, 0.30f, 0.56f)
        }

        return EnemyDefinition(
            id = "enemy_${level}_$index",
            name = names[index % names.size],
            isBoss = false,
            maxHp = hp,
            attackDamage = dmg,
            attackIntervalSec = interval,
            windupSec = windup,
            unblockableChance = unblockableChance,
            gemReward = gemReward,
            bodyScale = 1.0f,
            primaryColor = color,
            weaponColor = floatArrayOf(0.85f, 0.85f, 0.90f),
            hasShield = hasShield
        )
    }

    private fun buildCerberousSidekick(): EnemyDefinition {
        return EnemyDefinition(
            id = "sidekick_cerberous",
            name = "Cerberous",
            isBoss = false,
            maxHp = PlayerProgress.FINAL_BOSS_CERBEROUS_HP,
            attackDamage = PlayerProgress.FINAL_BOSS_CERBEROUS_DAMAGE,
            attackIntervalSec = 1.55f,
            windupSec = 0.68f,
            unblockableChance = 0.28f,
            gemReward = 250L,
            bodyScale = 1.25f,
            primaryColor = floatArrayOf(0.60f, 0.11f, 0.11f),
            weaponColor = floatArrayOf(0.98f, 0.45f, 0.09f),
            visualKind = EnemyVisualKind.CERBEROUS
        )
    }

    private fun buildBoss(
        level: Int,
        theme: ThemeType,
        bossName: String,
        rewardGem: BossGem?,
        isFinalBoss: Boolean = false,
        isGodChallenge: Boolean = false,
        isMissionLevel: Boolean = false,
        bossIdx: Int = 0
    ): EnemyDefinition {
        if (isGodChallenge) {
            return EnemyDefinition(
                id = "boss_17_shendi",
                name = bossName,
                isBoss = true,
                maxHp = PlayerProgress.GOD_CHALLENGE_SHENDI_HP,
                attackDamage = PlayerProgress.GOD_CHALLENGE_SHENDI_DAMAGE,
                attackIntervalSec = 1.28f,
                windupSec = 0.60f,
                unblockableChance = 0.40f,
                gemReward = PlayerProgress.GOD_CHALLENGE_REWARD_GEMS,
                bodyScale = 1.55f,
                primaryColor = floatArrayOf(1.00f, 0.96f, 0.82f),
                weaponColor = floatArrayOf(0.96f, 0.75f, 0.14f),
                visualKind = EnemyVisualKind.SHENDI
            )
        }
        if (isFinalBoss) {
            return EnemyDefinition(
                id = "boss_16_marida",
                name = bossName,
                isBoss = true,
                maxHp = PlayerProgress.FINAL_BOSS_MARIDA_HP,
                attackDamage = PlayerProgress.FINAL_BOSS_MARIDA_DAMAGE,
                attackIntervalSec = 1.35f,
                windupSec = 0.62f,
                unblockableChance = 0.36f,
                gemReward = 500L,
                bodyScale = 1.5f,
                primaryColor = floatArrayOf(0.12f, 0.23f, 0.54f),
                weaponColor = floatArrayOf(0.22f, 0.74f, 0.97f),
                visualKind = EnemyVisualKind.HYDRA
            )
        }
        val hp = 1000
        val dmg = when {
            isMissionLevel -> 34
            level == 5 -> 24
            level == 10 -> 34
            else -> 46
        }
        val gemColor = rewardGem?.colorRgb ?: floatArrayOf(1f, 0.3f, 0.3f)
        return EnemyDefinition(
            id = if (bossIdx > 0) "boss_${level}_$bossIdx" else "boss_$level",
            name = bossName,
            isBoss = true,
            maxHp = hp,
            attackDamage = dmg,
            attackIntervalSec = if (level == 15 || isMissionLevel) 1.35f else 1.55f,
            windupSec = if (level == 15 || isMissionLevel) 0.58f else 0.68f,
            unblockableChance = 0.38f,
            gemReward = if (isMissionLevel) 120L else (45 + level * 5).toLong(),
            bodyScale = 1.38f,
            primaryColor = floatArrayOf(
                (theme.wallAccentColor[0] + 0.3f).coerceAtMost(1f),
                (theme.wallAccentColor[1] + 0.2f).coerceAtMost(1f),
                (theme.wallAccentColor[2] + 0.2f).coerceAtMost(1f)
            ),
            weaponColor = gemColor,
            rewardGem = rewardGem,
            visualKind = EnemyVisualKind.DRAGON
        )
    }

    private data class RawLevelSpec(
        val number: Int,
        val title: String,
        val theme: ThemeType,
        val startDir: Direction,
        val clearBonusGems: Int,
        val ascii: List<String>,
        val bossName: String? = null,
        val bossGem: BossGem? = null,
        val isFinalBoss: Boolean = false,
        val isGodChallenge: Boolean = false,
        val isMissionLevel: Boolean = false,
        val missionId: String? = null,
        val enemyDifficultyLevel: Int? = null,
        val entryCostGems: Int = 0
    )
}
