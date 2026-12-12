package com.swordslayer.game.data

import java.math.BigInteger

enum class ThemeType(
    val displayName: String,
    val skyColor: FloatArray,
    val fogColor: FloatArray,
    val wallColor: FloatArray,
    val wallAccentColor: FloatArray,
    val floorColor: FloatArray,
    val lightColor: FloatArray,
    val fogDensity: Float,
    val textureMode: Int
) {
    SWAMP(
        displayName = "Mirewood Swamp",
        skyColor = floatArrayOf(0.08f, 0.14f, 0.11f),
        fogColor = floatArrayOf(0.10f, 0.17f, 0.13f),
        wallColor = floatArrayOf(0.19f, 0.27f, 0.20f),
        wallAccentColor = floatArrayOf(0.12f, 0.34f, 0.22f),
        floorColor = floatArrayOf(0.14f, 0.18f, 0.12f),
        lightColor = floatArrayOf(0.68f, 0.90f, 0.72f),
        fogDensity = 0.085f,
        textureMode = 0
    ),
    CASTLE(
        displayName = "Ironkeep Castle",
        skyColor = floatArrayOf(0.09f, 0.10f, 0.14f),
        fogColor = floatArrayOf(0.11f, 0.12f, 0.17f),
        wallColor = floatArrayOf(0.28f, 0.30f, 0.36f),
        wallAccentColor = floatArrayOf(0.45f, 0.35f, 0.22f),
        floorColor = floatArrayOf(0.18f, 0.19f, 0.23f),
        lightColor = floatArrayOf(1.00f, 0.82f, 0.60f),
        fogDensity = 0.068f,
        textureMode = 1
    ),
    DESERT(
        displayName = "Sunscourge Dunes",
        skyColor = floatArrayOf(0.38f, 0.24f, 0.12f),
        fogColor = floatArrayOf(0.44f, 0.29f, 0.16f),
        wallColor = floatArrayOf(0.58f, 0.41f, 0.24f),
        wallAccentColor = floatArrayOf(0.75f, 0.54f, 0.28f),
        floorColor = floatArrayOf(0.52f, 0.39f, 0.22f),
        lightColor = floatArrayOf(1.00f, 0.90f, 0.70f),
        fogDensity = 0.055f,
        textureMode = 2
    ),
    CITY(
        displayName = "Ashen Citadel City",
        skyColor = floatArrayOf(0.08f, 0.11f, 0.16f),
        fogColor = floatArrayOf(0.11f, 0.15f, 0.22f),
        wallColor = floatArrayOf(0.22f, 0.26f, 0.34f),
        wallAccentColor = floatArrayOf(0.25f, 0.55f, 0.70f),
        floorColor = floatArrayOf(0.15f, 0.17f, 0.22f),
        lightColor = floatArrayOf(0.76f, 0.88f, 1.00f),
        fogDensity = 0.062f,
        textureMode = 3
    ),
    LABYRINTH(
        displayName = "Obsidian Labyrinth",
        skyColor = floatArrayOf(0.07f, 0.04f, 0.09f),
        fogColor = floatArrayOf(0.11f, 0.05f, 0.13f),
        wallColor = floatArrayOf(0.16f, 0.12f, 0.22f),
        wallAccentColor = floatArrayOf(0.72f, 0.20f, 0.32f),
        floorColor = floatArrayOf(0.10f, 0.08f, 0.14f),
        lightColor = floatArrayOf(0.95f, 0.65f, 0.85f),
        fogDensity = 0.075f,
        textureMode = 4
    )
}

enum class BossGem(
    val id: String,
    val displayName: String,
    val sourceBossLevel: Int,
    val perkTitle: String,
    val perkDescription: String,
    val colorRgb: FloatArray,
    val colorHex: Long,
    val lifestealRatio: Float = 0f,
    val bonusFireDamageRatio: Float = 0f,
    val critChance: Float = 0f,
    val swingCooldownMultiplier: Float = 1f
) {
    VENOM_FANG(
        id = "venom_fang",
        displayName = "Blighted Venom Fang",
        sourceBossLevel = 5,
        perkTitle = "Venom Strike",
        perkDescription = "Deals +25% venom bonus damage and 15% faster sword recovery.",
        colorRgb = floatArrayOf(0.18f, 0.92f, 0.42f),
        colorHex = 0xFF2EEB6B,
        bonusFireDamageRatio = 0.25f,
        swingCooldownMultiplier = 0.85f
    ),
    SOLAR_EMBER(
        id = "solar_ember",
        displayName = "Citadel Solar Ember",
        sourceBossLevel = 10,
        perkTitle = "Inferno Edge",
        perkDescription = "+30% bonus fire damage and 25% chance for 1.65x critical cleave.",
        colorRgb = floatArrayOf(1.00f, 0.42f, 0.12f),
        colorHex = 0xFFFF6B1F,
        bonusFireDamageRatio = 0.30f,
        critChance = 0.25f
    ),
    CHRONO_SHARD(
        id = "chrono_shard",
        displayName = "Labyrinth Chrono Shard",
        sourceBossLevel = 15,
        perkTitle = "Tempest Cadence",
        perkDescription = "35% faster sword recovery and +15% precision crit chance.",
        colorRgb = floatArrayOf(0.32f, 0.78f, 1.00f),
        colorHex = 0xFF52C7FF,
        critChance = 0.15f,
        swingCooldownMultiplier = 0.65f
    )
}

enum class ArmorTier(
    val id: String,
    val displayName: String,
    val priceGems: Long,
    val bonusHp: Int,
    val damageReduction: Float,
    val primaryRgb: FloatArray,
    val trimRgb: FloatArray,
    val emissiveRgb: FloatArray,
    val colorHex: Long,
    val isFinalArmor: Boolean = false,
    val isGodArmor: Boolean = false,
    val isNaniteArmor: Boolean = false,
    val isShadowArmor: Boolean = false,
    val isImortalArmor: Boolean = false
) {
    WOOD(
        id = "wood",
        displayName = "Wood Armor",
        priceGems = 40L,
        bonusHp = 50,
        damageReduction = 0.06f,
        primaryRgb = floatArrayOf(0.55f, 0.35f, 0.17f),
        trimRgb = floatArrayOf(0.78f, 0.61f, 0.43f),
        emissiveRgb = floatArrayOf(0f, 0f, 0f),
        colorHex = 0xFFC69C6D
    ),
    IRON(
        id = "iron",
        displayName = "Iron Armor",
        priceGems = 80L,
        bonusHp = 110,
        damageReduction = 0.12f,
        primaryRgb = floatArrayOf(0.58f, 0.64f, 0.72f),
        trimRgb = floatArrayOf(0.89f, 0.91f, 0.94f),
        emissiveRgb = floatArrayOf(0f, 0f, 0f),
        colorHex = 0xFFCBD5E1
    ),
    DIAMOND(
        id = "diamond",
        displayName = "Diamond Armor",
        priceGems = 150L,
        bonusHp = 190,
        damageReduction = 0.18f,
        primaryRgb = floatArrayOf(0.06f, 0.65f, 0.91f),
        trimRgb = floatArrayOf(0.49f, 0.83f, 0.99f),
        emissiveRgb = floatArrayOf(0.06f, 0.24f, 0.38f),
        colorHex = 0xFF38BDF8
    ),
    DRAGON_SCALE(
        id = "dragon_scale",
        displayName = "Dragon-Scale Armor",
        priceGems = 240L,
        bonusHp = 280,
        damageReduction = 0.24f,
        primaryRgb = floatArrayOf(0.60f, 0.11f, 0.11f),
        trimRgb = floatArrayOf(0.98f, 0.45f, 0.09f),
        emissiveRgb = floatArrayOf(0.28f, 0.07f, 0.02f),
        colorHex = 0xFFF97316
    ),
    ATHENITE(
        id = "athenite",
        displayName = "Athenite Armor",
        priceGems = 300L,
        bonusHp = 400,
        damageReduction = 0.50f,
        primaryRgb = floatArrayOf(0.58f, 0.20f, 0.92f),
        trimRgb = floatArrayOf(0.98f, 0.75f, 0.14f),
        emissiveRgb = floatArrayOf(0.26f, 0.10f, 0.44f),
        colorHex = 0xFFC084FC,
        isFinalArmor = true
    ),
    GOD(
        id = "god",
        displayName = "God Armor",
        priceGems = 500L,
        bonusHp = 500,
        damageReduction = 0.85f,
        primaryRgb = floatArrayOf(1.00f, 0.94f, 0.54f),
        trimRgb = floatArrayOf(0.96f, 0.62f, 0.04f),
        emissiveRgb = floatArrayOf(0.60f, 0.34f, 0.04f),
        colorHex = 0xFFFDE047,
        isGodArmor = true
    ),
    NANITE(
        id = "nanite",
        displayName = "Nanite Armor",
        priceGems = 499L,
        bonusHp = 750,
        damageReduction = 0.90f,
        primaryRgb = floatArrayOf(0.06f, 0.09f, 0.16f),
        trimRgb = floatArrayOf(0.18f, 0.83f, 0.75f),
        emissiveRgb = floatArrayOf(0.05f, 0.45f, 0.42f),
        colorHex = 0xFF2DD4BF,
        isNaniteArmor = true
    ),
    SHADOW(
        id = "shadow",
        displayName = "Shadow Armor",
        priceGems = 0L,
        bonusHp = 1000,
        damageReduction = 0.50f,
        primaryRgb = floatArrayOf(0.04f, 0.06f, 0.10f),
        trimRgb = floatArrayOf(0.66f, 0.33f, 0.97f),
        emissiveRgb = floatArrayOf(0.19f, 0.18f, 0.51f),
        colorHex = 0xFFA855F7,
        isShadowArmor = true
    ),
    IMORTAL(
        id = "imortal",
        displayName = "Imortal Armor",
        priceGems = 999_999_999_999L,
        bonusHp = 2500,
        damageReduction = 1.00f,
        primaryRgb = floatArrayOf(0.97f, 0.98f, 1.00f),
        trimRgb = floatArrayOf(0.22f, 0.74f, 0.97f),
        emissiveRgb = floatArrayOf(0.05f, 0.52f, 0.85f),
        colorHex = 0xFF38BDF8,
        isImortalArmor = true
    );

    val previousTier: ArmorTier?
        get() {
            if (isNaniteArmor || isShadowArmor || isImortalArmor) return null
            val list = values().filter { !it.isNaniteArmor && !it.isShadowArmor && !it.isImortalArmor }
            val idx = list.indexOf(this)
            return if (idx > 0) list[idx - 1] else null
        }

    fun dogPriceGems(): Long = if (isShadowArmor) PlayerProgress.DOG_SHADOW_ARMOR_COST else priceGems

    fun isUnlockedToBuy(ownedArmorIds: Set<String>): Boolean {
        if (isShadowArmor) return false
        if (isNaniteArmor || isImortalArmor) return true
        val list = values().filter { !it.isNaniteArmor && !it.isShadowArmor && !it.isImortalArmor }
        val idx = list.indexOf(this)
        return list.take(idx.coerceAtLeast(0)).all { ownedArmorIds.contains(it.id) }
    }

    fun isUnlockedToBuyForDog(ownedDogArmorIds: Set<String>): Boolean {
        if (isNaniteArmor || isShadowArmor || isImortalArmor) return true
        val list = values().filter { !it.isNaniteArmor && !it.isShadowArmor && !it.isImortalArmor }
        val idx = list.indexOf(this)
        return list.take(idx.coerceAtLeast(0)).all { ownedDogArmorIds.contains(it.id) }
    }

    companion object {
        val baseTiers: List<ArmorTier>
            get() = values().filter { !it.isGodArmor && !it.isNaniteArmor && !it.isShadowArmor && !it.isImortalArmor }

        fun hasAllBaseArmors(ownedArmorIds: Set<String>): Boolean =
            baseTiers.all { ownedArmorIds.contains(it.id) }
    }
}

enum class HeroClass(
    val id: String,
    val displayName: String,
    val title: String,
    val priceGems: Int,
    val armorTier: ArmorTier,
    val kcatanaLevel: Int,
    val colorHex: Long,
    val description: String
) {
    NINJA(
        id = "ninja",
        displayName = "Ninja",
        title = "Shinobi Shadow Master",
        priceGems = 99999,
        armorTier = ArmorTier.SHADOW,
        kcatanaLevel = 3,
        colorHex = 0xFFA855F7,
        description = "Unlocks & equips Shadow Armor (+1,000 Max HP, -50% Incoming DMG, 75% Shadow Form evade chance for Hero) and Kcatana Lv. 3 (Infinite Unblockable Damage)."
    )
}

enum class Direction(val dx: Int, val dz: Int, val yawRadians: Float, val label: String) {
    NORTH(0, -1, 0f, "N"),
    EAST(1, 0, (-Math.PI / 2.0).toFloat(), "E"),
    SOUTH(0, 1, Math.PI.toFloat(), "S"),
    WEST(-1, 0, (Math.PI / 2.0).toFloat(), "W");

    fun turnLeft(): Direction = values()[(ordinal + 3) % 4]
    fun turnRight(): Direction = values()[(ordinal + 1) % 4]
    fun turnAround(): Direction = values()[(ordinal + 2) % 4]
}

enum class CellType {
    WALL,
    FLOOR,
    START,
    ENEMY,
    BOSS,
    GEM,
    EXIT
}

data class GridPos(val x: Int, val z: Int)

enum class EnemyVisualKind {
    STANDARD,
    DRAGON,
    HYDRA,
    CERBEROUS,
    SHENDI
}

data class EnemyDefinition(
    val id: String,
    val name: String,
    val isBoss: Boolean,
    val maxHp: Int,
    val attackDamage: Int,
    val attackIntervalSec: Float,
    val windupSec: Float,
    val unblockableChance: Float,
    val gemReward: Long,
    val bodyScale: Float,
    val primaryColor: FloatArray,
    val weaponColor: FloatArray,
    val rewardGem: BossGem? = null,
    val hasShield: Boolean = false,
    val visualKind: EnemyVisualKind = EnemyVisualKind.STANDARD
)

data class LevelDefinition(
    val number: Int,
    val title: String,
    val theme: ThemeType,
    val gridWidth: Int,
    val gridHeight: Int,
    val cells: List<List<CellType>>,
    val startPos: GridPos,
    val startDirection: Direction,
    val exitPos: GridPos,
    val enemySpawns: Map<GridPos, EnemyDefinition>,
    val gemSpawns: Set<GridPos> = emptySet(),
    val clearBonusGems: Long,
    val entryCostGems: Int = 0,
    val isMissionLevel: Boolean = false,
    val missionId: String? = null
) {
    companion object {
        const val GEM_PICKUP_VALUE = 8
    }

    val isFinalBoss: Boolean get() = number == PlayerProgress.FINAL_BOSS_LEVEL_NUMBER
    val isGodChallenge: Boolean get() = number == PlayerProgress.GOD_CHALLENGE_LEVEL_NUMBER
    val isBossLevel: Boolean
        get() = if (isMissionLevel) enemySpawns.values.any { it.isBoss } else (number % 5 == 0 || isFinalBoss || isGodChallenge)
    val bossGemReward: BossGem?
        get() = if (isMissionLevel) null else BossGem.values().firstOrNull { it.sourceBossLevel == number }

    fun isWalkable(x: Int, z: Int): Boolean {
        if (x < 0 || z < 0 || z >= gridHeight || x >= gridWidth) return false
        return cells[z][x] != CellType.WALL
    }
}

data class PlayerProgress(
    val highestUnlockedLevel: Int = 1,
    val gems: Long = 22L,
    val swordLevel: Int = 1,
    val shieldLevel: Int = 1,
    val unlockedBossGemIds: Set<String> = emptySet(),
    val equippedBossGemId: String? = null,
    val ownedArmorIds: Set<String> = emptySet(),
    val equippedArmorId: String? = null,
    val ownedDogArmorIds: Set<String> = emptySet(),
    val equippedDogArmorId: String? = null,
    val ownsArmoredDog: Boolean = false,
    val armoredDogEquipped: Boolean = false,
    val ownsKcatana: Boolean = false,
    val kcatanaEquipped: Boolean = false,
    val kcatanaLevel: Int = 1,
    val ownsGarlntlets: Boolean = false,
    val garlntletsEquipped: Boolean = false,
    val ownsCerberous: Boolean = false,
    val ownsMarida: Boolean = false,
    val equippedDogId: String? = null,
    val ownedClassIds: Set<String> = emptySet(),
    val equippedClassId: String? = null,
    val devModeActive: Boolean = false
) {
    companion object {
        const val MAX_GEAR_LEVEL = 99
        const val CAMPAIGN_LEVEL_COUNT = 15
        const val FINAL_BOSS_LEVEL_NUMBER = 16
        const val FINAL_BOSS_ENTRY_COST = 600
        const val GOD_CHALLENGE_LEVEL_NUMBER = 17
        const val GOD_CHALLENGE_ENTRY_COST = 10000
        const val GOD_CHALLENGE_SHENDI_HP = 10000
        const val GOD_CHALLENGE_SHENDI_DAMAGE = 2500
        const val GOD_CHALLENGE_REWARD_GEMS = 999_999_999_999L
        const val DEV_MODE_GEMS = 9_999_999_999L
        const val DEV_MODE_EXIT_GEMS = 200L
        const val ARMORED_DOG_COST = 120
        const val BASE_DOG_HP = 1000
        const val BASE_DOG_DAMAGE = 150
        const val CERBEROUS_HP = 10000
        const val CERBEROUS_DAMAGE = 750
        const val MARIDA_COMPANION_HP = 12000
        const val MARIDA_COMPANION_DAMAGE = 1500
        const val FINAL_BOSS_MARIDA_HP = 3000
        const val FINAL_BOSS_MARIDA_DAMAGE = 500
        const val FINAL_BOSS_CERBEROUS_HP = 2500
        const val FINAL_BOSS_CERBEROUS_DAMAGE = 750
        const val KCATANA_COST = 25000
        const val MAX_KCATANA_LEVEL = 3
        const val KCATANA_LV1_DAMAGE = 10_000_000L
        const val KCATANA_LV2_DAMAGE = 500_000_000L
        const val KCATANA_LV2_COST = 50000
        const val KCATANA_LV3_COST = 75000
        const val GARLNTLETS_COST = 10_000_000_000_000L
        const val GARLNTLETS_ATTACK_SPEED_MULTIPLIER = 1.75f
        const val DEV_MODE_HP_STR = "99999999999999999999999"
        val DEV_MODE_HP: BigInteger = BigInteger(DEV_MODE_HP_STR)
        val DEV_MODE_EXIT_HP: BigInteger = BigInteger.valueOf(10000L)
        const val DEV_MODE_PASSWORD = "20/7/2016"
        const val DEV_MODE_DISABLE_PASSWORD = "5/1/1991"
        const val DOG_ID_BASE = "base"
        const val DOG_ID_CERBEROUS = "cerberous"
        const val DOG_ID_MARIDA = "marida"
        const val NANITE_REGEN_DELAY_SEC = 15f
        const val NANITE_REGEN_HEAL_HP = 100
        const val SHADOW_FORM_EVADE_CHANCE = 0.75f
        const val SHADOW_FORM_DURATION_SEC = 0.75f
        const val PET_ATTACK_SPEED_MULTIPLIER = 0.55f
        const val PET_ATTACK_INTERVAL_SEC = 2.2f / PET_ATTACK_SPEED_MULTIPLIER // 4.0s
        const val PET_INITIAL_ATTACK_DELAY_SEC = 1.6f / PET_ATTACK_SPEED_MULTIPLIER // ~2.91s
        const val NINJA_CLASS_COST = 99999
        const val DOG_SHADOW_ARMOR_COST = 99999L

        fun kcatanaDamageForLevel(level: Int): Long? = when {
            level >= MAX_KCATANA_LEVEL -> null
            level == 2 -> KCATANA_LV2_DAMAGE
            else -> KCATANA_LV1_DAMAGE
        }

        fun kcatanaDamageDisplayForLevel(level: Int): String = when {
            level >= MAX_KCATANA_LEVEL -> "∞ (Infinite · Unblockable)"
            level == 2 -> "500,000,000"
            else -> "10,000,000"
        }

        fun kcatanaUpgradeCostForLevel(level: Int): Int? = when {
            level <= 1 -> KCATANA_LV2_COST
            level == 2 -> KCATANA_LV3_COST
            else -> null
        }
    }

    val equippedBossGem: BossGem?
        get() = BossGem.values().firstOrNull { it.id == equippedBossGemId && unlockedBossGemIds.contains(it.id) }

    val equippedArmor: ArmorTier?
        get() = ArmorTier.values().firstOrNull { it.id == equippedArmorId && ownedArmorIds.contains(it.id) }

    val equippedDogArmor: ArmorTier?
        get() = ArmorTier.values().firstOrNull { it.id == equippedDogArmorId && ownedDogArmorIds.contains(it.id) }

    val equippedHeroClass: HeroClass?
        get() = HeroClass.values().firstOrNull { it.id == equippedClassId && ownedClassIds.contains(it.id) }

    val effectiveKcatanaLevel: Int
        get() = kcatanaLevel.coerceIn(1, MAX_KCATANA_LEVEL)

    val isGarlntletsActive: Boolean
        get() = ownsGarlntlets && garlntletsEquipped

    val isKcatanaActive: Boolean
        get() = !isGarlntletsActive && ownsKcatana && kcatanaEquipped

    val isKcatanaInfinite: Boolean
        get() = isKcatanaActive && effectiveKcatanaLevel >= MAX_KCATANA_LEVEL

    val isInfiniteUnblockable: Boolean
        get() = isGarlntletsActive || isKcatanaInfinite

    val attackSpeedMultiplier: Float
        get() = if (isGarlntletsActive) GARLNTLETS_ATTACK_SPEED_MULTIPLIER else 1f

    val kcatanaUpgradeCost: Int?
        get() = kcatanaUpgradeCostForLevel(effectiveKcatanaLevel)

    val kcatanaDamageDisplay: String
        get() = kcatanaDamageDisplayForLevel(effectiveKcatanaLevel)

    val activeDogId: String?
        get() = when {
            equippedDogId == DOG_ID_MARIDA && ownsMarida -> DOG_ID_MARIDA
            equippedDogId == DOG_ID_CERBEROUS && ownsCerberous -> DOG_ID_CERBEROUS
            equippedDogId == DOG_ID_BASE && ownsArmoredDog -> DOG_ID_BASE
            equippedDogId == null && armoredDogEquipped && ownsArmoredDog -> DOG_ID_BASE
            else -> null
        }

    val hasActiveDog: Boolean
        get() = activeDogId != null

    val activeDogName: String?
        get() = when (activeDogId) {
            DOG_ID_MARIDA -> "Marida"
            DOG_ID_CERBEROUS -> "Cerberous"
            DOG_ID_BASE -> "Rexy"
            else -> null
        }

    val activeDogMaxHp: Int
        get() {
            val baseHp = when (activeDogId) {
                DOG_ID_MARIDA -> MARIDA_COMPANION_HP
                DOG_ID_CERBEROUS -> CERBEROUS_HP
                DOG_ID_BASE -> BASE_DOG_HP
                else -> 0
            }
            return if (baseHp > 0) baseHp + (equippedDogArmor?.bonusHp ?: 0) else 0
        }

    val dogAttackDamage: Int
        get() = when (activeDogId) {
            DOG_ID_MARIDA -> MARIDA_COMPANION_DAMAGE
            DOG_ID_CERBEROUS -> CERBEROUS_DAMAGE
            DOG_ID_BASE -> BASE_DOG_DAMAGE
            else -> 0
        }

    val maxHp: Int
        get() = 300 + (shieldLevel - 1) * 28 + (equippedArmor?.bonusHp ?: 0)

    val maxHpBig: BigInteger
        get() = if (devModeActive) DEV_MODE_HP else BigInteger.valueOf(maxHp.toLong())

    val maxHpDisplay: String
        get() = maxHpBig.toString()

    val armorDamageReduction: Float
        get() = equippedArmor?.damageReduction ?: 0f

    val dogArmorDamageReduction: Float
        get() = equippedDogArmor?.damageReduction ?: 0f

    val baseAttackDamage: Int
        get() = 18 + (swordLevel - 1) * 8

    val attackDamageDisplay: String
        get() = when {
            isGarlntletsActive -> "∞ (Infinite · Unblockable)"
            isKcatanaActive -> kcatanaDamageDisplay
            else -> baseAttackDamage.toString()
        }

    val blockDamageReduction: Float
        get() = (0.48f + (shieldLevel - 1) * 0.06f).coerceAtMost(0.86f)

    val swordUpgradeCost: Int
        get() = 20 + (swordLevel - 1) * 18 + (swordLevel * swordLevel * 2)

    val shieldUpgradeCost: Int
        get() = 18 + (shieldLevel - 1) * 16 + (shieldLevel * shieldLevel * 2)

    val swordScaleBonus: Float
        get() = (1.0f + (swordLevel - 1) * 0.06f).coerceAtMost(2.1f)
}

data class ActiveRunSnapshot(
    val levelNumber: Int,
    val gridX: Int,
    val gridZ: Int,
    val facingOrdinal: Int,
    val playerHp: Int,
    val defeatedTiles: Set<String>,
    val collectedGemTiles: Set<String>,
    val stageGemsEarned: Long,
    val playerHpBig: String? = null,
    val dogHp: Int? = null
) {
    val playerHpDisplay: String
        get() = playerHpBig ?: playerHp.toString()
}

data class SaveSlotData(
    val slotId: String,
    val name: String,
    val savedAtMillis: Long,
    val progress: PlayerProgress,
    val activeRun: ActiveRunSnapshot? = null
)

enum class MissionObjectiveType {
    KILL_ENEMIES,
    COLLECT_GEMS,
    CLEAR_STAGES,
    KILL_BOSS,
    DEFEND_STRIKES
}

data class MissionDefinition(
    val id: String,
    val title: String,
    val description: String,
    val objectiveType: MissionObjectiveType,
    val targetCount: Int,
    val durationSec: Int,
    val rewardGems: Int,
    val customLevelNumber: Int
)

data class ActiveMissionState(
    val missionId: String,
    val progressCount: Int,
    val startedAtMs: Long,
    val expiresAtMs: Long,
    val completed: Boolean
)

object MissionRepository {
    val allMissions: List<MissionDefinition> = listOf(
        MissionDefinition(
            id = "slay_10_5m",
            title = "Slay 10 Enemies in 5 Minutes",
            description = "Enter Gauntlet Pit and defeat 10 enemies or bosses before the 5:00 timer expires.",
            objectiveType = MissionObjectiveType.KILL_ENEMIES,
            targetCount = 10,
            durationSec = 300,
            rewardGems = 5000,
            customLevelNumber = 101
        ),
        MissionDefinition(
            id = "slay_25_8m",
            title = "Dungeon Rampage",
            description = "Enter Bloodlust Colosseum and defeat 25 enemies within 8 minutes.",
            objectiveType = MissionObjectiveType.KILL_ENEMIES,
            targetCount = 25,
            durationSec = 480,
            rewardGems = 12500,
            customLevelNumber = 102
        ),
        MissionDefinition(
            id = "gem_hunter_4m",
            title = "Gem Hunter Sprint",
            description = "Enter Crystal Treasury and collect 12 gem pickups (including dog fetches) within 4 minutes.",
            objectiveType = MissionObjectiveType.COLLECT_GEMS,
            targetCount = 12,
            durationSec = 240,
            rewardGems = 4000,
            customLevelNumber = 103
        ),
        MissionDefinition(
            id = "stage_clear_10m",
            title = "Maze Conqueror",
            description = "Clear Sprint Trial Grounds (or any 3 stages) within 10 minutes.",
            objectiveType = MissionObjectiveType.CLEAR_STAGES,
            targetCount = 3,
            durationSec = 600,
            rewardGems = 10000,
            customLevelNumber = 104
        ),
        MissionDefinition(
            id = "boss_blitz_4m",
            title = "Boss Hunter Blitz",
            description = "Enter Apex Boss Arena (or any Stage Boss) and defeat the boss within 4 minutes.",
            objectiveType = MissionObjectiveType.KILL_BOSS,
            targetCount = 1,
            durationSec = 240,
            rewardGems = 15000,
            customLevelNumber = 105
        ),
        MissionDefinition(
            id = "slay_5_2m",
            title = "Swift Blades",
            description = "Enter Quickstep Vault and defeat 5 enemies within 2 minutes.",
            objectiveType = MissionObjectiveType.KILL_ENEMIES,
            targetCount = 5,
            durationSec = 120,
            rewardGems = 3500,
            customLevelNumber = 106
        ),
        MissionDefinition(
            id = "gem_vault_6m",
            title = "Obsidian Vault Heist",
            description = "Enter Obsidian Gem Vault and collect 20 gem pickups within 6 minutes.",
            objectiveType = MissionObjectiveType.COLLECT_GEMS,
            targetCount = 20,
            durationSec = 360,
            rewardGems = 8000,
            customLevelNumber = 107
        ),
        MissionDefinition(
            id = "boss_gauntlet_7m",
            title = "Twin Wyrm Sanctum",
            description = "Enter Twin Wyrm Sanctum and defeat 2 bosses within 7 minutes.",
            objectiveType = MissionObjectiveType.KILL_BOSS,
            targetCount = 2,
            durationSec = 420,
            rewardGems = 30000,
            customLevelNumber = 108
        ),
        MissionDefinition(
            id = "shield_master_4m",
            title = "Iron Bulwark Trial",
            description = "Block or Dodge 8 enemy attacks in Sentinel Bastion within 4 minutes.",
            objectiveType = MissionObjectiveType.DEFEND_STRIKES,
            targetCount = 8,
            durationSec = 240,
            rewardGems = 6500,
            customLevelNumber = 109
        ),
        MissionDefinition(
            id = "slay_40_12m",
            title = "Endless Legion Purge",
            description = "Enter Scorched Wargrounds and defeat 40 enemies within 12 minutes.",
            objectiveType = MissionObjectiveType.KILL_ENEMIES,
            targetCount = 40,
            durationSec = 720,
            rewardGems = 25000,
            customLevelNumber = 110
        )
    )

    fun findById(id: String): MissionDefinition? = allMissions.firstOrNull { it.id == id }

    fun formatTime(remainingMs: Long): String {
        val totalSec = ((remainingMs.coerceAtLeast(0L) + 999L) / 1000L).toInt()
        val mins = totalSec / 60
        val secs = totalSec % 60
        return "%02d:%02d".format(mins, secs)
    }
}


