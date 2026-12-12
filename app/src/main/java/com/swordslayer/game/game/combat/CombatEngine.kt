package com.swordslayer.game.game.combat

import com.swordslayer.game.data.BossGem
import com.swordslayer.game.data.EnemyDefinition
import com.swordslayer.game.data.GridPos
import com.swordslayer.game.data.PlayerProgress
import java.math.BigInteger
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

enum class EnemyAiPhase {
    IDLE,
    WINDUP_BLOCKABLE,
    WINDUP_UNBLOCKABLE,
    STRIKE,
    RECOVER,
    STAGGERED
}

enum class CombatFeedbackType {
    HIT,
    CRIT,
    BLOCKED,
    DODGED,
    PLAYER_DAMAGED,
    HEAL_LIFESTEAL,
    BOSS_PHASE_TWO
}

data class CombatSnapshot(
    val active: Boolean = false,
    val tilePos: GridPos = GridPos(0, 0),
    val enemy: EnemyDefinition? = null,
    val enemyHp: Int = 0,
    val enemyMaxHp: Int = 1,
    val bossPhase: Int = 1,
    val dogHp: Int = 0,
    val dogMaxHp: Int = 0,
    val playerHp: Int = 300,
    val playerMaxHp: Int = 300,
    val playerHpDisplay: String = "300",
    val playerMaxHpDisplay: String = "300",
    val playerHpFraction: Float = 1f,
    val isBlocking: Boolean = false,
    val dodgeSide: Int = 0, // -1 left, 0 center, +1 right
    val dodgeProgress: Float = 0f,
    val playerSlashProgress: Float = 0f,
    val slashDirection: Float = 1f,
    val swordCooldownRatio: Float = 0f,
    val megaChargeProgress: Float = 0f,
    val isMegaSlashing: Boolean = false,
    val dogBiteProgress: Float = 0f,
    val enemyAiPhase: EnemyAiPhase = EnemyAiPhase.IDLE,
    val enemyTelegraphProgress: Float = 0f,
    val enemyHitFlash: Float = 0f,
    val playerHitFlash: Float = 0f,
    val shadowFormProgress: Float = 0f,
    val lastFeedbackText: String = "",
    val lastFeedbackType: CombatFeedbackType? = null,
    val comboHitIndex: Int = 1,
    val comboHitsTotal: Int = 1
)

class CombatEngine {

    private var isActive = false
    private var encounterTile = GridPos(0, 0)
    private var enemy: EnemyDefinition? = null
    private var progress: PlayerProgress = PlayerProgress()

    private var playerHp = 300
    private var playerMaxHp = 300
    private var playerHpBig: BigInteger = BigInteger.valueOf(300L)
    private var playerMaxHpBig: BigInteger = BigInteger.valueOf(300L)
    private var dogHp = 0
    private var dogMaxHp = 0
    private var enemyHp = 0
    private var bossPhase = 1

    private var isBlocking = false
    private var dodgeSide = 0
    private var dodgeTimer = 0f
    private val dodgeDuration = 0.42f

    private var swordCooldown = 0f
    private var swordMaxCooldown = 0.50f
    private var slashAnimTimer = 0f
    private val slashAnimDuration = 0.24f
    private var currentSlashDuration = 0.24f
    private var slashDirection = 1f
    private var megaChargeProgress = 0f
    private var isMegaSlashing = false
    private var dogAttackTimer = PlayerProgress.PET_INITIAL_ATTACK_DELAY_SEC
    private var dogBiteTimer = 0f
    private val dogBiteDuration = 0.36f

    private var aiPhase = EnemyAiPhase.IDLE
    private var aiTimer = 0f
    private var currentWindupDuration = 0.7f
    private var nextAttackIsUnblockable = false
    private var strikeHasDealtDamage = false
    private var comboHitIndex = 1
    private var comboHitsTotal = 1

    private var enemyHitFlash = 0f
    private var playerHitFlash = 0f
    private var shadowFormTimer = 0f
    private var feedbackText = ""
    private var feedbackType: CombatFeedbackType? = null

    var onVictory: ((GridPos, EnemyDefinition) -> Unit)? = null
    var onDefeat: (() -> Unit)? = null
    var onStrikeDefended: (() -> Unit)? = null
    var onPlayerHitTaken: (() -> Unit)? = null

    fun startDuel(
        tilePos: GridPos,
        enemyDef: EnemyDefinition,
        playerProgress: PlayerProgress,
        currentPlayerHpBig: BigInteger,
        currentDogHp: Int? = null
    ) {
        isActive = true
        encounterTile = tilePos
        enemy = enemyDef
        progress = playerProgress
        playerMaxHpBig = playerProgress.maxHpBig
        playerHpBig = currentPlayerHpBig.coerceAtLeast(BigInteger.ONE)
        val intMax = BigInteger.valueOf(Int.MAX_VALUE.toLong())
        playerMaxHp = playerMaxHpBig.coerceAtMost(intMax).toInt()
        playerHp = playerHpBig.coerceAtMost(intMax).toInt()
        dogMaxHp = playerProgress.activeDogMaxHp
        dogHp = (currentDogHp ?: dogMaxHp).coerceIn(0, dogMaxHp)
        enemyHp = enemyDef.maxHp
        bossPhase = 1

        isBlocking = false
        dodgeSide = 0
        dodgeTimer = 0f
        swordCooldown = 0f
        slashAnimTimer = 0f
        megaChargeProgress = 0f
        isMegaSlashing = false
        dogAttackTimer = PlayerProgress.PET_INITIAL_ATTACK_DELAY_SEC
        dogBiteTimer = 0f

        aiPhase = EnemyAiPhase.IDLE
        aiTimer = 0.75f
        nextAttackIsUnblockable = false
        strikeHasDealtDamage = false
        comboHitIndex = 1
        comboHitsTotal = if (enemyDef.isBoss || enemyDef.visualKind == com.swordslayer.game.data.EnemyVisualKind.CERBEROUS) 3 else 2
        enemyHitFlash = 0f
        playerHitFlash = 0f
        shadowFormTimer = 0f
        feedbackText = if (enemyDef.isBoss) "BOSS ENCOUNTER: ${enemyDef.name}" else "${enemyDef.name} engages!"
        feedbackType = null
    }

    fun stop() {
        isActive = false
    }

    fun setBlocking(blocking: Boolean) {
        if (!isActive) return
        isBlocking = blocking && dodgeTimer <= 0f
    }

    fun triggerDodge(side: Int) {
        if (!isActive || dodgeTimer > 0f) return
        dodgeSide = if (side < 0) -1 else 1
        dodgeTimer = dodgeDuration
        isBlocking = false
    }

    fun setMegaChargeProgress(progress: Float) {
        megaChargeProgress = if (isActive && swordCooldown <= 0f) progress.coerceIn(0f, 1f) else 0f
    }

    fun triggerMegaAttack(swipeDeltaX: Float = 1f) {
        triggerSwordSwipe(swipeDeltaX, isMega = true)
    }

    fun triggerSwordSwipe(swipeDeltaX: Float, isMega: Boolean = false) {
        if (!isActive) return
        if (swordCooldown > 0f) return
        val currentEnemy = enemy ?: return

        val gem = progress.equippedBossGem
        val gemCooldownMult = gem?.swingCooldownMultiplier ?: 1f
        val atkSpeedMult = progress.attackSpeedMultiplier
        swordMaxCooldown = ((if (isMega) 0.72f else 0.48f) * gemCooldownMult) / atkSpeedMult
        swordCooldown = swordMaxCooldown
        currentSlashDuration = (if (isMega) 0.34f else slashAnimDuration) / atkSpeedMult
        slashAnimTimer = currentSlashDuration
        slashDirection = if (swipeDeltaX >= 0f) 1f else -1f
        megaChargeProgress = 0f
        isMegaSlashing = isMega

        val isInfiniteUnblockable = progress.isInfiniteUnblockable
        val enemyBlockedMega = !isInfiniteUnblockable && isMega && currentEnemy.hasShield && Random.nextInt(5) == 0
        val enemyGuardUp = !isInfiniteUnblockable && !isMega && currentEnemy.hasShield &&
            (aiPhase == EnemyAiPhase.IDLE || aiPhase == EnemyAiPhase.RECOVER)
        var isCrit = false
        val finalDmgLabel: String

        if (isInfiniteUnblockable) {
            if (gem != null && gem.critChance > 0f && Random.nextFloat() < gem.critChance) {
                isCrit = true
            }
            enemyHp = 0
            finalDmgLabel = "∞"
        } else if (progress.isKcatanaActive) {
            val kcatanaBase = PlayerProgress.kcatanaDamageForLevel(progress.effectiveKcatanaLevel)
                ?: PlayerProgress.KCATANA_LV2_DAMAGE
            var dmgBig = BigInteger.valueOf(kcatanaBase)
            if (isMega) {
                dmgBig = dmgBig.multiply(BigInteger.valueOf(25L)).divide(BigInteger.TEN)
            }
            if (gem != null) {
                if (gem.bonusFireDamageRatio > 0f) {
                    val multPct = ((1f + gem.bonusFireDamageRatio) * 100f).roundToInt().toLong()
                    dmgBig = dmgBig.multiply(BigInteger.valueOf(multPct)).divide(BigInteger.valueOf(100L))
                }
                if (gem.critChance > 0f && Random.nextFloat() < gem.critChance) {
                    dmgBig = dmgBig.multiply(BigInteger.valueOf(165L)).divide(BigInteger.valueOf(100L))
                    isCrit = true
                }
            }
            if (enemyBlockedMega) {
                dmgBig = dmgBig.multiply(BigInteger.valueOf(40L)).divide(BigInteger.valueOf(100L))
            } else if (enemyGuardUp) {
                dmgBig = dmgBig.multiply(BigInteger.valueOf(55L)).divide(BigInteger.valueOf(100L))
            } else if (!isMega && (aiPhase == EnemyAiPhase.STAGGERED || aiPhase == EnemyAiPhase.RECOVER ||
                (currentEnemy.hasShield && (aiPhase == EnemyAiPhase.WINDUP_BLOCKABLE || aiPhase == EnemyAiPhase.WINDUP_UNBLOCKABLE)))
            ) {
                dmgBig = dmgBig.multiply(BigInteger.valueOf(125L)).divide(BigInteger.valueOf(100L))
            }
            val nextEnemyHpBig = BigInteger.valueOf(enemyHp.coerceAtLeast(0).toLong()).subtract(dmgBig).max(BigInteger.ZERO)
            enemyHp = nextEnemyHpBig.coerceAtMost(BigInteger.valueOf(Int.MAX_VALUE.toLong())).toInt()
            finalDmgLabel = java.text.NumberFormat.getIntegerInstance().format(dmgBig)
        } else {
            var damage = progress.baseAttackDamage.toFloat() * (if (isMega) 2.5f else 1.0f)
            if (gem != null) {
                if (gem.bonusFireDamageRatio > 0f) {
                    damage *= (1f + gem.bonusFireDamageRatio)
                }
                if (gem.critChance > 0f && Random.nextFloat() < gem.critChance) {
                    damage *= 1.65f
                    isCrit = true
                }
            }
            if (enemyBlockedMega) {
                damage *= 0.40f
            } else if (enemyGuardUp) {
                damage *= 0.55f
            } else if (!isMega && (aiPhase == EnemyAiPhase.STAGGERED || aiPhase == EnemyAiPhase.RECOVER ||
                (currentEnemy.hasShield && (aiPhase == EnemyAiPhase.WINDUP_BLOCKABLE || aiPhase == EnemyAiPhase.WINDUP_UNBLOCKABLE)))
            ) {
                damage *= 1.25f
            }
            val finalDmg = max(1, damage.roundToInt())
            enemyHp = max(0, enemyHp - finalDmg)
            finalDmgLabel = finalDmg.toString()
        }

        enemyHitFlash = 1f

        if (progress.isGarlntletsActive) {
            feedbackText = if (isMega) {
                if (isCrit) "MEGA GARLNTLET CRIT! -∞" else "MEGA GARLNTLET! -∞"
            } else {
                if (isCrit) "GARLNTLET CRIT! -∞" else "GARLNTLET SMASH! -∞"
            }
            feedbackType = CombatFeedbackType.CRIT
        } else if (isInfiniteUnblockable) {
            feedbackText = if (isMega) {
                if (isCrit) "MEGA INFINITE CRIT! -∞" else "MEGA INFINITE! -∞"
            } else {
                if (isCrit) "INFINITE CRIT! -∞" else "INFINITE CLEAVE! -∞"
            }
            feedbackType = CombatFeedbackType.CRIT
        } else if (enemyBlockedMega) {
            feedbackText = "SHIELD BLOCKED MEGA! -$finalDmgLabel"
            feedbackType = CombatFeedbackType.HIT
        } else if (isMega) {
            feedbackText = if (isCrit) "MEGA CRIT -$finalDmgLabel!" else "MEGA HIT! -$finalDmgLabel!"
            feedbackType = CombatFeedbackType.CRIT
        } else if (enemyGuardUp) {
            feedbackText = "SHIELDED! -$finalDmgLabel (Strike on wind-up!)"
            feedbackType = CombatFeedbackType.HIT
        } else if (isCrit) {
            feedbackText = "CRIT -$finalDmgLabel!"
            feedbackType = CombatFeedbackType.CRIT
        } else {
            feedbackText = "-$finalDmgLabel"
            feedbackType = CombatFeedbackType.HIT
        }

        // Boss Phase 2 transition at 50% HP
        if (currentEnemy.isBoss && bossPhase == 1 && enemyHp > 0 && enemyHp <= currentEnemy.maxHp / 2) {
            bossPhase = 2
            aiPhase = EnemyAiPhase.STAGGERED
            aiTimer = 0.65f
            comboHitIndex = 1
            comboHitsTotal = 3
            feedbackText = "${currentEnemy.name} ENRAGED — PHASE 2!"
            feedbackType = CombatFeedbackType.BOSS_PHASE_TWO
        }

        if (enemyHp <= 0) {
            isActive = false
            onVictory?.invoke(encounterTile, currentEnemy)
        }
    }

    fun update(dt: Float): Int {
        if (!isActive) return playerHp
        val currentEnemy = enemy ?: return playerHp

        if (swordCooldown > 0f) swordCooldown = max(0f, swordCooldown - dt)
        if (slashAnimTimer > 0f) {
            slashAnimTimer = max(0f, slashAnimTimer - dt)
            if (slashAnimTimer <= 0f) isMegaSlashing = false
        }
        if (enemyHitFlash > 0f) enemyHitFlash = max(0f, enemyHitFlash - dt * 3.5f)
        if (playerHitFlash > 0f) playerHitFlash = max(0f, playerHitFlash - dt * 3.0f)
        if (shadowFormTimer > 0f) shadowFormTimer = max(0f, shadowFormTimer - dt)

        if (dodgeTimer > 0f) {
            dodgeTimer = max(0f, dodgeTimer - dt)
            if (dodgeTimer <= 0f) dodgeSide = 0
        }

        val phaseSpeed = if (bossPhase == 2) 1.32f else 1.0f
        val unblockableProb = if (bossPhase == 2) {
            (currentEnemy.unblockableChance + 0.14f).coerceAtMost(0.55f)
        } else {
            currentEnemy.unblockableChance
        }
        aiTimer -= dt

        when (aiPhase) {
            EnemyAiPhase.IDLE -> {
                if (aiTimer <= 0f) {
                    comboHitsTotal = if (currentEnemy.isBoss ||
                        currentEnemy.visualKind == com.swordslayer.game.data.EnemyVisualKind.CERBEROUS ||
                        bossPhase == 2
                    ) 3 else 2
                    comboHitIndex = 1
                    nextAttackIsUnblockable = Random.nextFloat() < unblockableProb
                    currentWindupDuration = currentEnemy.windupSec / phaseSpeed
                    aiTimer = currentWindupDuration
                    aiPhase = if (nextAttackIsUnblockable) {
                        EnemyAiPhase.WINDUP_UNBLOCKABLE
                    } else {
                        EnemyAiPhase.WINDUP_BLOCKABLE
                    }
                }
            }
            EnemyAiPhase.WINDUP_BLOCKABLE, EnemyAiPhase.WINDUP_UNBLOCKABLE -> {
                if (aiTimer <= 0f) {
                    aiPhase = EnemyAiPhase.STRIKE
                    aiTimer = 0.22f
                    strikeHasDealtDamage = false
                }
            }
            EnemyAiPhase.STRIKE -> {
                if (!strikeHasDealtDamage) {
                    strikeHasDealtDamage = true
                    resolveEnemyStrike(currentEnemy)
                }
                if (aiTimer <= 0f && isActive && aiPhase == EnemyAiPhase.STRIKE) {
                    if (comboHitIndex < comboHitsTotal) {
                        comboHitIndex += 1
                        nextAttackIsUnblockable = Random.nextFloat() < unblockableProb
                        currentWindupDuration = ((currentEnemy.windupSec * 0.56f) / phaseSpeed).coerceAtLeast(0.28f)
                        aiTimer = currentWindupDuration
                        aiPhase = if (nextAttackIsUnblockable) {
                            EnemyAiPhase.WINDUP_UNBLOCKABLE
                        } else {
                            EnemyAiPhase.WINDUP_BLOCKABLE
                        }
                    } else {
                        aiPhase = EnemyAiPhase.RECOVER
                        aiTimer = 0.45f / phaseSpeed
                    }
                }
            }
            EnemyAiPhase.RECOVER, EnemyAiPhase.STAGGERED -> {
                if (aiTimer <= 0f) {
                    aiPhase = EnemyAiPhase.IDLE
                    aiTimer = (currentEnemy.attackIntervalSec / phaseSpeed) * 0.65f
                }
            }
        }

        if (dogBiteTimer > 0f) {
            dogBiteTimer = max(0f, dogBiteTimer - dt)
        }
        if (isActive && progress.hasActiveDog && dogHp > 0) {
            dogAttackTimer -= dt
            if (dogAttackTimer <= 0f) {
                dogAttackTimer = PlayerProgress.PET_ATTACK_INTERVAL_SEC
                dogBiteTimer = dogBiteDuration
                val dogDmg = progress.dogAttackDamage
                val dogName = progress.activeDogName ?: "Armored War Dog"
                enemyHp = max(0, enemyHp - dogDmg)
                enemyHitFlash = 0.85f
                val actionVerb = if (progress.activeDogId == PlayerProgress.DOG_ID_MARIDA) "strikes" else "bites"
                feedbackText = "$dogName $actionVerb! -$dogDmg"
                feedbackType = CombatFeedbackType.HIT

                if (currentEnemy.isBoss && bossPhase == 1 && enemyHp > 0 && enemyHp <= currentEnemy.maxHp / 2) {
                    bossPhase = 2
                    aiPhase = EnemyAiPhase.STAGGERED
                    aiTimer = 0.65f
                    comboHitIndex = 1
                    comboHitsTotal = 3
                    feedbackText = "${currentEnemy.name} ENRAGED — PHASE 2!"
                    feedbackType = CombatFeedbackType.BOSS_PHASE_TWO
                }

                if (enemyHp <= 0) {
                    isActive = false
                    onVictory?.invoke(encounterTile, currentEnemy)
                }
            }
        } else {
            dogBiteTimer = 0f
        }

        return playerHp
    }

    private fun resolveEnemyStrike(currentEnemy: EnemyDefinition) {
        val baseDmg = if (bossPhase == 2) (currentEnemy.attackDamage * 1.25f).roundToInt() else currentEnemy.attackDamage
        val isImmuneArmor = progress.armorDamageReduction >= 1f || progress.equippedArmor?.isImortalArmor == true
        val rawDmg = if (isImmuneArmor) {
            0
        } else {
            max(1, (baseDmg * (1f - progress.armorDamageReduction)).roundToInt())
        }
        val hasFollowUp = comboHitIndex < comboHitsTotal
        val hitTag = if (comboHitsTotal > 1) " ($comboHitIndex/$comboHitsTotal)" else ""

        // Quick-dodge grants invulnerability frames during the dash window
        if (dodgeTimer > 0.08f) {
            feedbackText = if (hasFollowUp) "DODGED$hitTag — Follow-up incoming!" else "DODGED!$hitTag"
            feedbackType = CombatFeedbackType.DODGED
            onStrikeDefended?.invoke()
            return
        }

        // Shadow Armor special ability: 75% chance to turn into a shadow and avoid all hits
        if (progress.equippedArmor?.isShadowArmor == true && Random.nextFloat() < PlayerProgress.SHADOW_FORM_EVADE_CHANCE) {
            shadowFormTimer = PlayerProgress.SHADOW_FORM_DURATION_SEC
            feedbackText = if (hasFollowUp) "SHADOW FORM! Evaded$hitTag — Follow-up incoming!" else "SHADOW FORM! Untouchable!$hitTag"
            feedbackType = CombatFeedbackType.DODGED
            onStrikeDefended?.invoke()
            return
        }

        val intMax = BigInteger.valueOf(Int.MAX_VALUE.toLong())
        // Shield block mitigates blockable strikes; non-final blocked hits chain into follow-ups
        if (isBlocking && !nextAttackIsUnblockable) {
            val reduced = if (isImmuneArmor) 0 else max(1, (rawDmg * (1f - progress.blockDamageReduction)).roundToInt())
            if (reduced > 0) {
                playerHpBig = playerHpBig.subtract(BigInteger.valueOf(reduced.toLong())).max(BigInteger.ZERO)
                playerHp = playerHpBig.coerceAtMost(intMax).toInt()
                playerHitFlash = 0.35f
            }
            feedbackType = CombatFeedbackType.BLOCKED
            onStrikeDefended?.invoke()
            if (reduced > 0 && playerHpBig > BigInteger.ZERO) {
                onPlayerHitTaken?.invoke()
            }
            if (hasFollowUp) {
                feedbackText = "BLOCKED$hitTag (-$reduced) — Pressing attack!"
            } else {
                feedbackText = "BLOCKED (-$reduced)"
                if (!currentEnemy.isBoss) {
                    aiPhase = EnemyAiPhase.STAGGERED
                    aiTimer = 0.85f
                }
            }
        } else if (isImmuneArmor) {
            feedbackText = if (hasFollowUp) "IMORTAL ARMOR! -0 DMG$hitTag — Immune!" else "IMORTAL ARMOR! -0 DMG$hitTag"
            feedbackType = CombatFeedbackType.BLOCKED
            return
        } else {
            playerHpBig = playerHpBig.subtract(BigInteger.valueOf(rawDmg.toLong())).max(BigInteger.ZERO)
            playerHp = playerHpBig.coerceAtMost(intMax).toInt()
            playerHitFlash = 1.0f
            feedbackText = if (nextAttackIsUnblockable && isBlocking) {
                "GUARD BROKEN! -$rawDmg$hitTag"
            } else {
                "HIT! -$rawDmg$hitTag"
            }
            feedbackType = CombatFeedbackType.PLAYER_DAMAGED
            if (playerHpBig > BigInteger.ZERO) {
                onPlayerHitTaken?.invoke()
            }
        }

        val isDogImmuneArmor =
            progress.dogArmorDamageReduction >= 1f || progress.equippedDogArmor?.isImortalArmor == true
        val dogShadowEvade =
            progress.equippedDogArmor?.isShadowArmor == true &&
                Random.nextFloat() < PlayerProgress.SHADOW_FORM_EVADE_CHANCE
        val dogRawDmg = if (isDogImmuneArmor || dogShadowEvade) {
            0
        } else {
            max(1, (baseDmg * (1f - progress.dogArmorDamageReduction)).roundToInt())
        }
        if (progress.hasActiveDog && dogHp > 0 && rawDmg > 0 && dogRawDmg > 0) {
            val dogSplash = max(1, (dogRawDmg * 0.35f).roundToInt())
            dogHp = max(0, dogHp - dogSplash)
        }

        if (playerHpBig <= BigInteger.ZERO) {
            isActive = false
            onDefeat?.invoke()
        }
    }

    fun currentPlayerHpBig(): BigInteger = playerHpBig

    fun currentDogHp(): Int = dogHp

    fun setDogHp(hp: Int, maxHp: Int) {
        dogMaxHp = maxHp.coerceAtLeast(0)
        dogHp = hp.coerceIn(0, dogMaxHp)
    }

    fun applyNaniteRepair(healAmount: Int) {
        if (!isActive || playerHpBig <= BigInteger.ZERO) return
        val intMax = BigInteger.valueOf(Int.MAX_VALUE.toLong())
        if (playerHpBig < playerMaxHpBig) {
            playerHpBig = playerHpBig.add(BigInteger.valueOf(healAmount.toLong())).min(playerMaxHpBig)
            playerHp = playerHpBig.coerceAtMost(intMax).toInt()
        }
        if (progress.equippedDogArmor?.isNaniteArmor == true && dogMaxHp > 0 && dogHp > 0) {
            dogHp = (dogHp + healAmount).coerceAtMost(dogMaxHp)
        }
        feedbackText = "NANITE REPAIR! +$healAmount HP"
        feedbackType = CombatFeedbackType.HEAL_LIFESTEAL
    }

    fun setFeedbackMessage(text: String) {
        feedbackText = text
    }

    fun snapshot(): CombatSnapshot {
        val telegraphProgress = when (aiPhase) {
            EnemyAiPhase.WINDUP_BLOCKABLE, EnemyAiPhase.WINDUP_UNBLOCKABLE -> {
                if (currentWindupDuration > 0f) (1f - (aiTimer / currentWindupDuration)).coerceIn(0f, 1f) else 1f
            }
            EnemyAiPhase.STRIKE -> 1f
            else -> 0f
        }
        val slashProgress = if (slashAnimTimer > 0f && currentSlashDuration > 0f) {
            (1f - slashAnimTimer / currentSlashDuration).coerceIn(0f, 1f)
        } else 0f
        val dodgeProgress = if (dodgeTimer > 0f) (dodgeTimer / dodgeDuration).coerceIn(0f, 1f) else 0f
        val cooldownRatio = if (swordMaxCooldown > 0f) (swordCooldown / swordMaxCooldown).coerceIn(0f, 1f) else 0f
        val dogBiteProg = if (dogBiteTimer > 0f) (1f - dogBiteTimer / dogBiteDuration).coerceIn(0f, 1f) else 0f
        val hpFraction = if (playerMaxHpBig > BigInteger.ZERO) {
            (playerHpBig.multiply(BigInteger.valueOf(10000L)).divide(playerMaxHpBig).toFloat() / 10000f).coerceIn(0f, 1f)
        } else {
            0f
        }

        return CombatSnapshot(
            active = isActive,
            tilePos = encounterTile,
            enemy = enemy,
            enemyHp = enemyHp,
            enemyMaxHp = enemy?.maxHp ?: 1,
            bossPhase = bossPhase,
            dogHp = dogHp,
            dogMaxHp = dogMaxHp,
            playerHp = playerHp,
            playerMaxHp = playerMaxHp,
            playerHpDisplay = playerHpBig.toString(),
            playerMaxHpDisplay = playerMaxHpBig.toString(),
            playerHpFraction = hpFraction,
            isBlocking = isBlocking,
            dodgeSide = dodgeSide,
            dodgeProgress = dodgeProgress,
            playerSlashProgress = slashProgress,
            slashDirection = slashDirection,
            swordCooldownRatio = cooldownRatio,
            megaChargeProgress = megaChargeProgress,
            isMegaSlashing = isMegaSlashing,
            dogBiteProgress = dogBiteProg,
            enemyAiPhase = aiPhase,
            enemyTelegraphProgress = telegraphProgress,
            enemyHitFlash = enemyHitFlash,
            playerHitFlash = playerHitFlash,
            shadowFormProgress = if (shadowFormTimer > 0f) (shadowFormTimer / PlayerProgress.SHADOW_FORM_DURATION_SEC).coerceIn(0f, 1f) else 0f,
            lastFeedbackText = feedbackText,
            lastFeedbackType = feedbackType,
            comboHitIndex = comboHitIndex,
            comboHitsTotal = comboHitsTotal
        )
    }
}
