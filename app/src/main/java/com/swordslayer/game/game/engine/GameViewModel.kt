package com.swordslayer.game.game.engine

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.swordslayer.game.data.ActiveMissionState
import com.swordslayer.game.data.ActiveRunSnapshot
import com.swordslayer.game.data.ArmorTier
import com.swordslayer.game.data.BossGem
import com.swordslayer.game.data.Direction
import com.swordslayer.game.data.GridPos
import com.swordslayer.game.data.HeroClass
import com.swordslayer.game.data.LevelDefinition
import com.swordslayer.game.data.LevelRepository
import com.swordslayer.game.data.MissionObjectiveType
import com.swordslayer.game.data.MissionRepository
import com.swordslayer.game.data.PlayerProgress
import com.swordslayer.game.data.PlayerProgressRepository
import com.swordslayer.game.data.SaveSlotData
import com.swordslayer.game.game.combat.CombatEngine
import com.swordslayer.game.game.combat.CombatSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigInteger

private val INT_MAX_BIG: BigInteger = BigInteger.valueOf(Int.MAX_VALUE.toLong())

enum class AppScreen {
    LEVEL_MAP,
    PLAY_MAZE,
    FORGE,
    ARMOR_SHOP,
    CLASS_SHOP
}

data class GameUiState(
    val screen: AppScreen = AppScreen.LEVEL_MAP,
    val progress: PlayerProgress = PlayerProgress(),
    val activeLevel: LevelDefinition = LevelRepository.getLevel(1),
    val world: MazeWorldSnapshot = MazeNavigator(LevelRepository.getLevel(1)).snapshot(),
    val combat: CombatSnapshot = CombatSnapshot(),
    val playerHp: Int = 300,
    val playerHpBig: BigInteger = BigInteger.valueOf(300L),
    val dogHp: Int = 0,
    val levelCleared: Boolean = false,
    val playerDefeated: Boolean = false,
    val stageGemsEarned: Long = 0L,
    val unlockedGemThisRun: BossGem? = null,
    val cerberousUnlockedThisRun: Boolean = false,
    val maridaUnlockedThisRun: Boolean = false,
    val gemPickupMessage: String? = null,
    val quickSave: SaveSlotData? = null,
    val saveSlots: List<SaveSlotData?> = listOf(null, null, null),
    val activeMission: ActiveMissionState? = null,
    val missionCompletedCounts: Map<String, Int> = emptyMap(),
    val missionNowMs: Long = System.currentTimeMillis(),
    val naniteCountdownSec: Int = 0
) {
    val playerHpDisplay: String
        get() = playerHpBig.toString()

    val playerHpFraction: Float
        get() {
            val maxBig = progress.maxHpBig
            if (maxBig <= BigInteger.ZERO) return 0f
            return (playerHpBig.multiply(BigInteger.valueOf(10000L)).divide(maxBig).toFloat() / 10000f)
                .coerceIn(0f, 1f)
        }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val progressRepo = PlayerProgressRepository(application.applicationContext)
    private var navigator = MazeNavigator(LevelRepository.getLevel(1))
    private val combatEngine = CombatEngine()
    private var hasStartedAnyLevel = false
    private var enemiesKilledCount = 0
    private var naniteRegenTimerSec = 0f

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            progressRepo.progressFlow.collect { progress ->
                _uiState.update { state ->
                    val prevMaxBig = state.progress.maxHpBig
                    val maxBig = progress.maxHpBig
                    val hpDeltaBig = maxBig.subtract(prevMaxBig).max(BigInteger.ZERO)
                    val effectiveCap = if (hasStartedAnyLevel && !progress.devModeActive) {
                        maxBig.max(PlayerProgress.DEV_MODE_EXIT_HP)
                    } else {
                        maxBig
                    }
                    val nextHpBig = when {
                        !hasStartedAnyLevel -> maxBig
                        state.playerHpBig <= BigInteger.ZERO -> BigInteger.ZERO
                        hpDeltaBig > BigInteger.ZERO -> state.playerHpBig.add(hpDeltaBig).min(effectiveCap)
                        else -> state.playerHpBig.min(effectiveCap)
                    }
                    val prevDogMax = state.progress.activeDogMaxHp
                    val nextDogMax = progress.activeDogMaxHp
                    val nextDogHp = when {
                        nextDogMax <= 0 -> 0
                        !hasStartedAnyLevel -> nextDogMax
                        prevDogMax <= 0 -> nextDogMax
                        else -> if (state.dogHp <= 0) 0 else (state.dogHp + (nextDogMax - prevDogMax)).coerceIn(0, nextDogMax)
                    }
                    combatEngine.setDogHp(nextDogHp, nextDogMax)
                    state.copy(
                        progress = progress,
                        playerHp = nextHpBig.coerceAtMost(INT_MAX_BIG).toInt(),
                        playerHpBig = nextHpBig,
                        dogHp = nextDogHp
                    )
                }
            }
        }
        viewModelScope.launch {
            progressRepo.quickSaveFlow.collect { quickSave ->
                _uiState.update { it.copy(quickSave = quickSave) }
            }
        }
        viewModelScope.launch {
            progressRepo.saveSlotsFlow.collect { slots ->
                _uiState.update { it.copy(saveSlots = slots) }
            }
        }
        viewModelScope.launch {
            progressRepo.activeMissionFlow.collect { mission ->
                _uiState.update { it.copy(activeMission = mission) }
            }
        }
        viewModelScope.launch {
            progressRepo.missionCountsFlow.collect { counts ->
                _uiState.update { it.copy(missionCompletedCounts = counts) }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val active = _uiState.value.activeMission
                if (active != null && !active.completed) {
                    _uiState.update { it.copy(missionNowMs = System.currentTimeMillis()) }
                }
            }
        }
        wireEngineCallbacks()
    }

    private fun wireEngineCallbacks() {
        navigator.onEnemyEncounter = { pos, enemy ->
            val current = _uiState.value
            val maxDogHp = current.progress.activeDogMaxHp
            val currentDogHp = if (!hasStartedAnyLevel) maxDogHp else current.dogHp.coerceIn(0, maxDogHp)
            combatEngine.startDuel(
                tilePos = pos,
                enemyDef = enemy,
                playerProgress = current.progress,
                currentPlayerHpBig = current.playerHpBig,
                currentDogHp = currentDogHp
            )
            _uiState.update { it.copy(combat = combatEngine.snapshot()) }
        }

        navigator.onGemCollected = { _, amount ->
            viewModelScope.launch {
                progressRepo.addGems(amount.toLong())
            }
            _uiState.update {
                it.copy(
                    world = navigator.snapshot(),
                    stageGemsEarned = it.stageGemsEarned + amount.toLong(),
                    gemPickupMessage = "+$amount Gems collected!"
                )
            }
            advanceMissionProgress(MissionObjectiveType.COLLECT_GEMS, 1)
        }

        navigator.onTileStepped = {
            triggerDogGemFetch()
        }

        navigator.onExitBlocked = { message ->
            _uiState.update { it.copy(gemPickupMessage = message) }
        }

        navigator.onExitReached = {
            val current = _uiState.value
            val level = current.activeLevel
            val totalBonus = level.clearBonusGems
            val gemUnlock = level.bossGemReward?.takeIf {
                !current.progress.unlockedBossGemIds.contains(it.id)
            }
            val isFinalBossClear = level.isFinalBoss
            val isGodChallengeClear = level.isGodChallenge
            viewModelScope.launch {
                progressRepo.recordLevelCleared(
                    clearedLevel = level.number,
                    gemsEarned = totalBonus,
                    unlockedGem = gemUnlock,
                    isMissionLevel = level.isMissionLevel
                )
            }
            val armorBonus = current.progress.equippedDogArmor?.bonusHp ?: 0
            val unlockedDogMax = when {
                isGodChallengeClear -> PlayerProgress.MARIDA_COMPANION_HP + armorBonus
                isFinalBossClear -> PlayerProgress.CERBEROUS_HP + armorBonus
                else -> current.dogHp
            }
            if (isFinalBossClear || isGodChallengeClear) {
                combatEngine.setDogHp(unlockedDogMax, unlockedDogMax)
            }
            _uiState.update {
                it.copy(
                    levelCleared = true,
                    stageGemsEarned = it.stageGemsEarned + totalBonus,
                    unlockedGemThisRun = gemUnlock ?: it.unlockedGemThisRun,
                    cerberousUnlockedThisRun = it.cerberousUnlockedThisRun || isFinalBossClear,
                    maridaUnlockedThisRun = it.maridaUnlockedThisRun || isGodChallengeClear,
                    dogHp = if (isFinalBossClear || isGodChallengeClear) unlockedDogMax else it.dogHp
                )
            }
            advanceMissionProgress(MissionObjectiveType.CLEAR_STAGES, 1)
        }

        combatEngine.onVictory = { pos, enemy ->
            navigator.markEnemyDefeated(pos)
            viewModelScope.launch {
                progressRepo.addGems(enemy.gemReward)
            }
            val current = _uiState.value
            val snapshot = combatEngine.snapshot()
            val hpBig = combatEngine.currentPlayerHpBig()
            val curDogHp = combatEngine.currentDogHp()
            val worldSnap = navigator.snapshot()
            val updatedGems = current.progress.gems + enemy.gemReward
            val updatedStageGems = current.stageGemsEarned + enemy.gemReward
            enemiesKilledCount += 1
            val shouldAutoQuickSave = enemiesKilledCount % 5 == 0
            if (shouldAutoQuickSave) {
                val updatedProgress = current.progress.copy(gems = updatedGems)
                val runSnap = ActiveRunSnapshot(
                    levelNumber = current.activeLevel.number,
                    gridX = worldSnap.gridPos.x,
                    gridZ = worldSnap.gridPos.z,
                    facingOrdinal = worldSnap.facing.ordinal,
                    playerHp = hpBig.coerceAtMost(INT_MAX_BIG).toInt(),
                    defeatedTiles = worldSnap.defeatedEnemies.map { "${it.x},${it.z}" }.toSet(),
                    collectedGemTiles = worldSnap.collectedGems.map { "${it.x},${it.z}" }.toSet(),
                    stageGemsEarned = updatedStageGems,
                    playerHpBig = hpBig.toString(),
                    dogHp = curDogHp
                )
                viewModelScope.launch {
                    progressRepo.saveQuick(updatedProgress, runSnap)
                }
            }
            _uiState.update {
                it.copy(
                    world = worldSnap,
                    combat = snapshot.copy(active = false),
                    playerHp = snapshot.playerHp,
                    playerHpBig = hpBig,
                    dogHp = curDogHp,
                    stageGemsEarned = updatedStageGems,
                    gemPickupMessage = if (shouldAutoQuickSave) {
                        "Auto Quick Saved! ($enemiesKilledCount enemies defeated)"
                    } else {
                        it.gemPickupMessage
                    }
                )
            }
            triggerDogGemFetch()
            advanceMissionProgress(MissionObjectiveType.KILL_ENEMIES, 1)
            if (enemy.isBoss) {
                advanceMissionProgress(MissionObjectiveType.KILL_BOSS, 1)
            }
            // God Challenge completes immediately upon defeating Shendi; otherwise check exit tile
            if (current.activeLevel.isGodChallenge) {
                navigator.onExitReached?.invoke()
            } else if (worldSnap.gridPos == current.activeLevel.exitPos) {
                if (!current.activeLevel.isFinalBoss || worldSnap.defeatedEnemies.size >= current.activeLevel.enemySpawns.size) {
                    navigator.onExitReached?.invoke()
                }
            }
        }

        combatEngine.onDefeat = {
            naniteRegenTimerSec = 0f
            _uiState.update {
                it.copy(
                    combat = combatEngine.snapshot(),
                    playerHp = 0,
                    playerHpBig = BigInteger.ZERO,
                    dogHp = combatEngine.currentDogHp(),
                    playerDefeated = true,
                    naniteCountdownSec = 0
                )
            }
        }

        combatEngine.onStrikeDefended = {
            advanceMissionProgress(MissionObjectiveType.DEFEND_STRIKES, 1)
        }

        combatEngine.onPlayerHitTaken = {
            val equipped = _uiState.value.progress.equippedArmor
            if (equipped?.isNaniteArmor == true && naniteRegenTimerSec <= 0f) {
                naniteRegenTimerSec = PlayerProgress.NANITE_REGEN_DELAY_SEC
                _uiState.update { it.copy(naniteCountdownSec = PlayerProgress.NANITE_REGEN_DELAY_SEC.toInt()) }
            }
        }
    }

    private fun triggerDogGemFetch(force: Boolean = false) {
        val state = _uiState.value
        if (!force && !state.progress.hasActiveDog) return
        val fetched = navigator.collectNearbyGemsForDog(maxSteps = 2)
        if (fetched.isNotEmpty()) {
            val gained = fetched.size * LevelDefinition.GEM_PICKUP_VALUE
            val dogName = state.progress.activeDogName ?: "Armored War Dog"
            viewModelScope.launch {
                progressRepo.addGems(gained.toLong())
            }
            _uiState.update {
                it.copy(
                    world = navigator.snapshot(),
                    stageGemsEarned = it.stageGemsEarned + gained.toLong(),
                    gemPickupMessage = "$dogName collected +$gained Gems!"
                )
            }
            advanceMissionProgress(MissionObjectiveType.COLLECT_GEMS, fetched.size)
        }
    }

    fun startLevel(levelNumber: Int) {
        val level = LevelRepository.getLevel(levelNumber)
        val prevState = _uiState.value
        if (level.entryCostGems > 0) {
            if (prevState.progress.gems < level.entryCostGems.toLong()) {
                val formattedCost = "%,d".format(level.entryCostGems)
                _uiState.update {
                    it.copy(
                        gemPickupMessage = if (level.isGodChallenge) {
                            "Need $formattedCost Gems to enter the God Challenge!"
                        } else {
                            "Need $formattedCost Gems to challenge the Final Boss!"
                        }
                    )
                }
                return
            }
            viewModelScope.launch {
                progressRepo.spendGems(level.entryCostGems)
            }
        }

        navigator = MazeNavigator(level)
        wireEngineCallbacks()
        combatEngine.stop()
        val maxHpBig = prevState.progress.maxHpBig
        val isFreshOrDead = !hasStartedAnyLevel || prevState.playerDefeated || prevState.playerHpBig <= BigInteger.ZERO
        val nextHpBig = when {
            isFreshOrDead -> maxHpBig
            prevState.playerHpBig >= maxHpBig -> prevState.playerHpBig
            else -> prevState.playerHpBig.add(BigInteger.valueOf(300L)).min(maxHpBig)
        }
        val healedBig = if (!isFreshOrDead) {
            nextHpBig.subtract(prevState.playerHpBig).max(BigInteger.ZERO)
        } else {
            BigInteger.ZERO
        }
        val maxDogHp = prevState.progress.activeDogMaxHp
        combatEngine.setDogHp(maxDogHp, maxDogHp)
        naniteRegenTimerSec = 0f
        hasStartedAnyLevel = true
        _uiState.update {
            it.copy(
                screen = AppScreen.PLAY_MAZE,
                activeLevel = level,
                world = navigator.snapshot(),
                combat = CombatSnapshot(),
                playerHp = nextHpBig.coerceAtMost(INT_MAX_BIG).toInt(),
                playerHpBig = nextHpBig,
                dogHp = maxDogHp,
                levelCleared = false,
                playerDefeated = false,
                stageGemsEarned = 0L,
                unlockedGemThisRun = null,
                cerberousUnlockedThisRun = false,
                maridaUnlockedThisRun = false,
                naniteCountdownSec = 0,
                gemPickupMessage = when {
                    level.entryCostGems > 0 -> {
                        val formattedCost = "%,d".format(level.entryCostGems)
                        if (level.isGodChallenge) {
                            "God Challenge Entered (-$formattedCost Gems)"
                        } else {
                            "Final Boss Arena Entered (-$formattedCost Gems)"
                        }
                    }
                    level.isMissionLevel -> "Mission Level: ${level.title}"
                    healedBig > BigInteger.ZERO -> "New Level · Healed +$healedBig HP"
                    else -> null
                }
            )
        }
        triggerDogGemFetch()
    }

    fun openForge() {
        combatEngine.stop()
        _uiState.update { it.copy(screen = AppScreen.FORGE) }
    }

    fun openArmorShop() {
        combatEngine.stop()
        _uiState.update { it.copy(screen = AppScreen.ARMOR_SHOP) }
    }

    fun openClassShop() {
        combatEngine.stop()
        _uiState.update { it.copy(screen = AppScreen.CLASS_SHOP) }
    }

    fun openLevelMap() {
        combatEngine.stop()
        _uiState.update { it.copy(screen = AppScreen.LEVEL_MAP) }
    }

    fun stepForward() {
        if (_uiState.value.combat.active || _uiState.value.levelCleared || _uiState.value.playerDefeated) return
        if (_uiState.value.gemPickupMessage != null) {
            _uiState.update { it.copy(gemPickupMessage = null) }
        }
        navigator.stepForward()
    }

    fun turnLeft() {
        if (_uiState.value.combat.active || _uiState.value.levelCleared || _uiState.value.playerDefeated) return
        if (_uiState.value.gemPickupMessage != null) {
            _uiState.update { it.copy(gemPickupMessage = null) }
        }
        navigator.turnLeft()
    }

    fun turnRight() {
        if (_uiState.value.combat.active || _uiState.value.levelCleared || _uiState.value.playerDefeated) return
        if (_uiState.value.gemPickupMessage != null) {
            _uiState.update { it.copy(gemPickupMessage = null) }
        }
        navigator.turnRight()
    }

    fun turnAround() {
        if (_uiState.value.combat.active || _uiState.value.levelCleared || _uiState.value.playerDefeated) return
        if (_uiState.value.gemPickupMessage != null) {
            _uiState.update { it.copy(gemPickupMessage = null) }
        }
        navigator.turnAround()
    }

    fun onSwordSwipe(deltaX: Float) {
        combatEngine.triggerSwordSwipe(deltaX)
    }

    fun onMegaAttack() {
        combatEngine.triggerMegaAttack(1f)
    }

    fun onMegaChargeChanged(progress: Float) {
        combatEngine.setMegaChargeProgress(progress)
    }

    fun onDodgeTap(side: Int) {
        combatEngine.triggerDodge(side)
    }

    fun onShieldHoldChanged(holding: Boolean) {
        combatEngine.setBlocking(holding)
    }

    fun onRenderTick(dt: Float) {
        val state = _uiState.value
        if (state.screen != AppScreen.PLAY_MAZE) return

        if (state.combat.active) {
            val hp = combatEngine.update(dt)
            val hpBig = combatEngine.currentPlayerHpBig()
            val snap = combatEngine.snapshot()
            _uiState.update {
                it.copy(
                    combat = snap,
                    playerHp = hp,
                    playerHpBig = hpBig,
                    dogHp = snap.dogHp
                )
            }
        } else if (!state.levelCleared && !state.playerDefeated) {
            navigator.update(dt)
            _uiState.update { it.copy(world = navigator.snapshot()) }
        }

        // Nanite Armor special: wait 15s after taking a hit, then restore +100 HP
        val latest = _uiState.value
        val isNaniteEquipped = latest.progress.equippedArmor?.isNaniteArmor == true
        if (!isNaniteEquipped || latest.levelCleared || latest.playerDefeated) {
            if (naniteRegenTimerSec > 0f || latest.naniteCountdownSec > 0) {
                naniteRegenTimerSec = 0f
                _uiState.update { it.copy(naniteCountdownSec = 0) }
            }
        } else if (naniteRegenTimerSec > 0f) {
            naniteRegenTimerSec = (naniteRegenTimerSec - dt).coerceAtLeast(0f)
            if (naniteRegenTimerSec <= 0f) {
                val healAmt = PlayerProgress.NANITE_REGEN_HEAL_HP
                if (latest.combat.active) {
                    combatEngine.applyNaniteRepair(healAmt)
                    val snap = combatEngine.snapshot()
                    _uiState.update {
                        it.copy(
                            combat = snap,
                            playerHp = snap.playerHp,
                            playerHpBig = combatEngine.currentPlayerHpBig(),
                            dogHp = snap.dogHp,
                            naniteCountdownSec = 0
                        )
                    }
                } else {
                    val maxBig = latest.progress.maxHpBig
                    val curBig = latest.playerHpBig
                    val nextBig = if (curBig < maxBig) curBig.add(BigInteger.valueOf(healAmt.toLong())).min(maxBig) else curBig
                    val nextDogMax = latest.progress.activeDogMaxHp
                    val nextDogHp = if (latest.progress.equippedDogArmor?.isNaniteArmor == true && nextDogMax > 0 && latest.dogHp > 0) {
                        (latest.dogHp + healAmt).coerceAtMost(nextDogMax)
                    } else {
                        latest.dogHp
                    }
                    combatEngine.setDogHp(nextDogHp, nextDogMax)
                    _uiState.update {
                        it.copy(
                            playerHp = nextBig.coerceAtMost(INT_MAX_BIG).toInt(),
                            playerHpBig = nextBig,
                            dogHp = nextDogHp,
                            naniteCountdownSec = 0,
                            gemPickupMessage = "Nanite Armor repaired +$healAmt HP!"
                        )
                    }
                }
            } else {
                val ceilSec = kotlin.math.ceil(naniteRegenTimerSec).toInt()
                if (ceilSec != latest.naniteCountdownSec) {
                    _uiState.update { it.copy(naniteCountdownSec = ceilSec) }
                }
            }
        }
    }

    fun upgradeSword() {
        val current = _uiState.value.progress
        if (current.swordLevel >= PlayerProgress.MAX_GEAR_LEVEL) return
        viewModelScope.launch { progressRepo.upgradeSword(current.swordUpgradeCost) }
    }

    fun upgradeShield() {
        val current = _uiState.value.progress
        if (current.shieldLevel >= PlayerProgress.MAX_GEAR_LEVEL) return
        viewModelScope.launch { progressRepo.upgradeShield(current.shieldUpgradeCost) }
    }

    fun purchaseKcatana() {
        viewModelScope.launch {
            val bought = progressRepo.purchaseKcatana()
            if (bought) {
                _uiState.update { it.copy(gemPickupMessage = "Kcatana Lv.1 Forged & Equipped!") }
            }
        }
    }

    fun upgradeKcatana() {
        viewModelScope.launch {
            val nextLevel = progressRepo.upgradeKcatana()
            if (nextLevel != null) {
                val msg = if (nextLevel >= PlayerProgress.MAX_KCATANA_LEVEL) {
                    "Kcatana Upgraded to MAX Lv.3 (Infinite · Unblockable)!"
                } else {
                    "Kcatana Upgraded to Lv.$nextLevel!"
                }
                _uiState.update { it.copy(gemPickupMessage = msg) }
            }
        }
    }

    fun toggleKcatana(equipped: Boolean) {
        viewModelScope.launch {
            progressRepo.setKcatanaEquipped(equipped)
        }
    }

    fun purchaseGarlntlets() {
        viewModelScope.launch {
            val bought = progressRepo.purchaseGarlntlets()
            if (bought) {
                _uiState.update {
                    it.copy(gemPickupMessage = "Garlntlets (Metal Gloves) Forged & Equipped! Infinite · Unblockable · +75% Speed!")
                }
            }
        }
    }

    fun toggleGarlntlets(equipped: Boolean) {
        viewModelScope.launch {
            progressRepo.setGarlntletsEquipped(equipped)
        }
    }

    fun activateDevMode() {
        val allArmorIds = ArmorTier.values().map { it.id }.toSet()
        val devProgress = _uiState.value.progress.copy(
            swordLevel = PlayerProgress.MAX_GEAR_LEVEL,
            shieldLevel = PlayerProgress.MAX_GEAR_LEVEL,
            ownsKcatana = true,
            kcatanaEquipped = true,
            kcatanaLevel = PlayerProgress.MAX_KCATANA_LEVEL,
            ownsGarlntlets = true,
            garlntletsEquipped = false,
            ownsArmoredDog = true,
            ownsCerberous = true,
            ownsMarida = true,
            equippedDogId = PlayerProgress.DOG_ID_CERBEROUS,
            armoredDogEquipped = true,
            ownedArmorIds = allArmorIds,
            equippedArmorId = ArmorTier.IMORTAL.id,
            ownedDogArmorIds = allArmorIds,
            equippedDogArmorId = ArmorTier.IMORTAL.id,
            ownedClassIds = HeroClass.values().map { it.id }.toSet(),
            gems = PlayerProgress.DEV_MODE_GEMS,
            devModeActive = true
        )
        val devDogMax = devProgress.activeDogMaxHp
        combatEngine.setDogHp(devDogMax, devDogMax)
        viewModelScope.launch {
            progressRepo.activateDevMode()
        }
        _uiState.update {
            it.copy(
                progress = devProgress,
                playerHp = Int.MAX_VALUE,
                playerHpBig = PlayerProgress.DEV_MODE_HP,
                dogHp = devDogMax,
                gemPickupMessage = "Dev Mode Activated! Lv.99 Gear · Kcatana Lv.3 · Garlntlets · Imortal Armor · Cerberous & Marida · 9,999,999,999 Gems · 99999999999999999999999 HP"
            )
        }
    }

    fun deactivateDevMode() {
        val stageOne = LevelRepository.getLevel(1)
        navigator = MazeNavigator(stageOne)
        wireEngineCallbacks()
        combatEngine.stop()
        naniteRegenTimerSec = 0f
        hasStartedAnyLevel = true
        viewModelScope.launch {
            val restored = progressRepo.deactivateDevMode()
            val nextDogMax = restored.activeDogMaxHp
            combatEngine.setDogHp(nextDogMax, nextDogMax)
            val exitHpBig = PlayerProgress.DEV_MODE_EXIT_HP
            _uiState.update {
                it.copy(
                    screen = AppScreen.PLAY_MAZE,
                    progress = restored,
                    activeLevel = stageOne,
                    world = navigator.snapshot(),
                    combat = CombatSnapshot(),
                    playerHp = exitHpBig.coerceAtMost(INT_MAX_BIG).toInt(),
                    playerHpBig = exitHpBig,
                    dogHp = nextDogMax,
                    levelCleared = false,
                    playerDefeated = false,
                    stageGemsEarned = 0L,
                    unlockedGemThisRun = null,
                    cerberousUnlockedThisRun = false,
                    maridaUnlockedThisRun = false,
                    naniteCountdownSec = 0,
                    gemPickupMessage = "Dev Mode Deactivated! Stage 1 · Sword & Shield Lv.1 · Lost Rexy & Dev Gear · 200 Gems · 10,000 HP"
                )
            }
        }
    }

    fun equipBossGem(gem: BossGem?) {
        viewModelScope.launch {
            val current = _uiState.value.progress.equippedBossGemId
            val nextId = if (gem != null && current == gem.id) null else gem?.id
            progressRepo.equipBossGem(nextId)
        }
    }

    fun purchaseArmor(armor: ArmorTier) {
        if (!armor.isNaniteArmor) {
            naniteRegenTimerSec = 0f
            _uiState.update { it.copy(naniteCountdownSec = 0) }
        }
        viewModelScope.launch {
            progressRepo.purchaseArmor(armor)
        }
    }

    fun equipArmor(armor: ArmorTier?) {
        if (armor?.isNaniteArmor != true) {
            naniteRegenTimerSec = 0f
            _uiState.update { it.copy(naniteCountdownSec = 0) }
        }
        viewModelScope.launch {
            progressRepo.equipArmor(armor?.id)
        }
    }

    fun purchaseDogArmor(armor: ArmorTier) {
        viewModelScope.launch {
            val prevDogMax = _uiState.value.progress.activeDogMaxHp
            val bought = progressRepo.purchaseDogArmor(armor)
            if (bought) {
                val baseHp = when (_uiState.value.progress.activeDogId) {
                    PlayerProgress.DOG_ID_MARIDA -> PlayerProgress.MARIDA_COMPANION_HP
                    PlayerProgress.DOG_ID_CERBEROUS -> PlayerProgress.CERBEROUS_HP
                    PlayerProgress.DOG_ID_BASE -> PlayerProgress.BASE_DOG_HP
                    else -> 0
                }
                val nextMax = if (baseHp > 0) baseHp + armor.bonusHp else 0
                val delta = (nextMax - prevDogMax).coerceAtLeast(0)
                val updatedHp = if (nextMax <= 0) 0 else (_uiState.value.dogHp + delta).coerceIn(0, nextMax)
                combatEngine.setDogHp(updatedHp, nextMax)
                _uiState.update { it.copy(dogHp = updatedHp) }
            }
        }
    }

    fun equipDogArmor(armor: ArmorTier?) {
        viewModelScope.launch {
            val prevDogMax = _uiState.value.progress.activeDogMaxHp
            progressRepo.equipDogArmor(armor?.id)
            val baseHp = when (_uiState.value.progress.activeDogId) {
                PlayerProgress.DOG_ID_MARIDA -> PlayerProgress.MARIDA_COMPANION_HP
                PlayerProgress.DOG_ID_CERBEROUS -> PlayerProgress.CERBEROUS_HP
                PlayerProgress.DOG_ID_BASE -> PlayerProgress.BASE_DOG_HP
                else -> 0
            }
            val nextMax = if (baseHp > 0) baseHp + (armor?.bonusHp ?: 0) else 0
            val delta = nextMax - prevDogMax
            val updatedHp = when {
                nextMax <= 0 -> 0
                _uiState.value.dogHp <= 0 -> 0
                else -> (_uiState.value.dogHp + delta).coerceIn(1, nextMax)
            }
            combatEngine.setDogHp(updatedHp, nextMax)
            _uiState.update { it.copy(dogHp = updatedHp) }
        }
    }

    fun purchaseHeroClass(heroClass: HeroClass) {
        if (!heroClass.armorTier.isNaniteArmor) {
            naniteRegenTimerSec = 0f
            _uiState.update { it.copy(naniteCountdownSec = 0) }
        }
        viewModelScope.launch {
            val bought = progressRepo.purchaseHeroClass(heroClass)
            if (bought) {
                _uiState.update {
                    it.copy(
                        gemPickupMessage = "${heroClass.displayName} Class Equipped! ${heroClass.armorTier.displayName} (+${heroClass.armorTier.bonusHp} HP) & Kcatana Lv.${heroClass.kcatanaLevel} Ready!"
                    )
                }
            }
        }
    }

    fun equipHeroClass(heroClass: HeroClass) {
        if (!heroClass.armorTier.isNaniteArmor) {
            naniteRegenTimerSec = 0f
            _uiState.update { it.copy(naniteCountdownSec = 0) }
        }
        viewModelScope.launch {
            progressRepo.equipHeroClass(heroClass)
            _uiState.update {
                it.copy(
                    gemPickupMessage = "${heroClass.displayName} Loadout Equipped (${heroClass.armorTier.displayName} & Kcatana Lv.${heroClass.kcatanaLevel})!"
                )
            }
        }
    }

    fun purchaseArmoredDog() {
        viewModelScope.launch {
            val bought = progressRepo.purchaseArmoredDog()
            if (bought) {
                val armorBonus = _uiState.value.progress.equippedDogArmor?.bonusHp ?: 0
                val nextMax = PlayerProgress.BASE_DOG_HP + armorBonus
                combatEngine.setDogHp(nextMax, nextMax)
                _uiState.update {
                    it.copy(
                        dogHp = nextMax,
                        gemPickupMessage = "Armored War Dog joined your party!"
                    )
                }
            }
        }
    }

    fun selectDog(dogId: String?) {
        viewModelScope.launch {
            progressRepo.selectDog(dogId)
        }
        val armorBonus = _uiState.value.progress.equippedDogArmor?.bonusHp ?: 0
        val nextMax = when (dogId) {
            PlayerProgress.DOG_ID_MARIDA -> PlayerProgress.MARIDA_COMPANION_HP + armorBonus
            PlayerProgress.DOG_ID_CERBEROUS -> PlayerProgress.CERBEROUS_HP + armorBonus
            PlayerProgress.DOG_ID_BASE -> PlayerProgress.BASE_DOG_HP + armorBonus
            else -> 0
        }
        combatEngine.setDogHp(nextMax, nextMax)
        _uiState.update { it.copy(dogHp = nextMax) }
        val state = _uiState.value
        if (dogId != null && state.screen == AppScreen.PLAY_MAZE && !state.combat.active && !state.levelCleared && !state.playerDefeated) {
            triggerDogGemFetch(force = true)
        }
    }

    fun callDog() {
        val state = _uiState.value
        val p = state.progress
        var activeId = p.activeDogId
        var nextProgress = p
        if (activeId == null) {
            activeId = when {
                p.ownsMarida -> PlayerProgress.DOG_ID_MARIDA
                p.ownsCerberous -> PlayerProgress.DOG_ID_CERBEROUS
                p.ownsArmoredDog -> PlayerProgress.DOG_ID_BASE
                else -> null
            }
            if (activeId != null) {
                val targetId = activeId
                viewModelScope.launch { progressRepo.selectDog(targetId) }
                nextProgress = p.copy(equippedDogId = targetId, armoredDogEquipped = true)
                val nextMax = nextProgress.activeDogMaxHp
                combatEngine.setDogHp(nextMax, nextMax)
            }
        }
        if (activeId == null) return
        val calledName = when (activeId) {
            PlayerProgress.DOG_ID_MARIDA -> "Marida"
            PlayerProgress.DOG_ID_CERBEROUS -> "Cerberous"
            else -> "Rexy"
        }
        navigator.callDogNow()
        val msg = "$calledName rushed to your side!"
        if (state.combat.active) {
            combatEngine.setFeedbackMessage(msg)
        }
        _uiState.update {
            it.copy(
                progress = nextProgress,
                world = navigator.snapshot(),
                combat = if (state.combat.active) combatEngine.snapshot() else it.combat,
                dogHp = if (nextProgress !== p) nextProgress.activeDogMaxHp else it.dogHp,
                gemPickupMessage = if (state.combat.active) it.gemPickupMessage else msg
            )
        }
    }

    private fun buildActiveRunSnapshot(): ActiveRunSnapshot? {
        val state = _uiState.value
        if (!hasStartedAnyLevel || state.levelCleared || state.playerDefeated) return null
        val world = navigator.snapshot()
        return ActiveRunSnapshot(
            levelNumber = state.activeLevel.number,
            gridX = world.gridPos.x,
            gridZ = world.gridPos.z,
            facingOrdinal = world.facing.ordinal,
            playerHp = state.playerHpBig.coerceAtMost(INT_MAX_BIG).toInt(),
            defeatedTiles = world.defeatedEnemies.map { "${it.x},${it.z}" }.toSet(),
            collectedGemTiles = world.collectedGems.map { "${it.x},${it.z}" }.toSet(),
            stageGemsEarned = state.stageGemsEarned,
            playerHpBig = state.playerHpDisplay,
            dogHp = state.dogHp
        )
    }

    fun quickSave() {
        val state = _uiState.value
        val activeRun = buildActiveRunSnapshot()
        viewModelScope.launch {
            progressRepo.saveQuick(state.progress, activeRun)
        }
        _uiState.update { it.copy(gemPickupMessage = "Game Saved!") }
    }

    fun saveToSlot(slotIndex: Int) {
        val state = _uiState.value
        val activeRun = buildActiveRunSnapshot()
        viewModelScope.launch {
            progressRepo.saveToSlot(slotIndex, state.progress, activeRun)
        }
        _uiState.update { it.copy(gemPickupMessage = "Saved to Slot ${slotIndex + 1}!") }
    }

    fun loadSaveSlot(slot: SaveSlotData) {
        combatEngine.stop()
        viewModelScope.launch {
            progressRepo.applyLoadedProgress(slot.progress)
        }
        val run = slot.activeRun
        if (run != null) {
            val level = LevelRepository.getLevel(run.levelNumber)
            navigator = MazeNavigator(level)
            wireEngineCallbacks()
            val defeated = run.defeatedTiles.mapNotNull { parseGridKey(it) }.toSet()
            val collected = run.collectedGemTiles.mapNotNull { parseGridKey(it) }.toSet()
            val dir = Direction.values().getOrElse(run.facingOrdinal) { Direction.NORTH }
            navigator.restoreState(GridPos(run.gridX, run.gridZ), dir, defeated, collected)
            val parsedHpBig = run.playerHpBig?.toBigIntegerOrNull() ?: BigInteger.valueOf(run.playerHp.toLong())
            val restoredHpBig = parsedHpBig.coerceIn(BigInteger.ONE, slot.progress.maxHpBig)
            val maxDogHp = slot.progress.activeDogMaxHp
            val restoredDogHp = (run.dogHp ?: maxDogHp).coerceIn(0, maxDogHp)
            combatEngine.setDogHp(restoredDogHp, maxDogHp)
            hasStartedAnyLevel = true
            _uiState.update {
                it.copy(
                    screen = AppScreen.PLAY_MAZE,
                    progress = slot.progress,
                    activeLevel = level,
                    world = navigator.snapshot(),
                    combat = CombatSnapshot(),
                    playerHp = restoredHpBig.coerceAtMost(INT_MAX_BIG).toInt(),
                    playerHpBig = restoredHpBig,
                    dogHp = restoredDogHp,
                    levelCleared = false,
                    playerDefeated = false,
                    stageGemsEarned = run.stageGemsEarned,
                    unlockedGemThisRun = null,
                    cerberousUnlockedThisRun = false,
                    maridaUnlockedThisRun = false,
                    gemPickupMessage = if (level.isMissionLevel) {
                        "Loaded ${level.title} Checkpoint"
                    } else {
                        "Loaded Stage ${level.number} Checkpoint"
                    }
                )
            }
        } else {
            hasStartedAnyLevel = false
            val maxDogHp = slot.progress.activeDogMaxHp
            combatEngine.setDogHp(maxDogHp, maxDogHp)
            _uiState.update {
                it.copy(
                    screen = AppScreen.LEVEL_MAP,
                    progress = slot.progress,
                    combat = CombatSnapshot(),
                    playerHp = slot.progress.maxHpBig.coerceAtMost(INT_MAX_BIG).toInt(),
                    playerHpBig = slot.progress.maxHpBig,
                    dogHp = maxDogHp,
                    levelCleared = false,
                    playerDefeated = false,
                    cerberousUnlockedThisRun = false,
                    maridaUnlockedThisRun = false,
                    gemPickupMessage = "Save Loaded!"
                )
            }
        }
    }

    fun deleteSaveSlot(slotIndex: Int) {
        viewModelScope.launch {
            progressRepo.deleteSlot(slotIndex)
        }
    }

    fun startMission(missionId: String) {
        val def = MissionRepository.findById(missionId) ?: return
        val now = System.currentTimeMillis()
        val nextMission = ActiveMissionState(
            missionId = def.id,
            progressCount = 0,
            startedAtMs = now,
            expiresAtMs = now + def.durationSec * 1000L,
            completed = false
        )
        viewModelScope.launch {
            progressRepo.saveActiveMission(nextMission)
        }
        startLevel(def.customLevelNumber)
        _uiState.update {
            it.copy(
                activeMission = nextMission,
                missionNowMs = now,
                gemPickupMessage = "Mission Started: ${def.title} (+${def.rewardGems} Gems)"
            )
        }
    }

    fun selectMissionLevel(missionId: String, customLevelNumber: Int) {
        val cur = _uiState.value.activeMission
        val stillRunningSame = cur != null &&
            cur.missionId == missionId &&
            !cur.completed &&
            System.currentTimeMillis() <= cur.expiresAtMs
        if (stillRunningSame || cur?.completed == true) {
            startLevel(customLevelNumber)
        } else {
            startMission(missionId)
        }
    }

    fun claimMissionReward() {
        val cur = _uiState.value.activeMission ?: return
        if (!cur.completed) return
        val def = MissionRepository.findById(cur.missionId) ?: return
        val nextCounts = _uiState.value.missionCompletedCounts.toMutableMap()
        nextCounts[def.id] = (nextCounts[def.id] ?: 0) + 1
        viewModelScope.launch {
            progressRepo.addGems(def.rewardGems.toLong())
            progressRepo.saveActiveMission(null)
            progressRepo.saveMissionCompletions(nextCounts)
        }
        _uiState.update {
            it.copy(
                activeMission = null,
                missionCompletedCounts = nextCounts,
                gemPickupMessage = "Claimed +${def.rewardGems} Gems from \"${def.title}\"!"
            )
        }
    }

    fun abandonMission() {
        viewModelScope.launch {
            progressRepo.saveActiveMission(null)
        }
        _uiState.update { it.copy(activeMission = null) }
    }

    private fun advanceMissionProgress(type: MissionObjectiveType, delta: Int) {
        if (delta <= 0) return
        val cur = _uiState.value.activeMission ?: return
        if (cur.completed) return
        val def = MissionRepository.findById(cur.missionId) ?: return
        if (def.objectiveType != type) return
        if (System.currentTimeMillis() > cur.expiresAtMs) return
        val nextCount = (cur.progressCount + delta).coerceAtMost(def.targetCount)
        val justCompleted = nextCount >= def.targetCount
        val updated = cur.copy(progressCount = nextCount, completed = justCompleted)
        viewModelScope.launch {
            progressRepo.saveActiveMission(updated)
        }
        _uiState.update { state ->
            state.copy(
                activeMission = updated,
                gemPickupMessage = if (justCompleted) {
                    "Mission Complete: ${def.title}! Claim +${def.rewardGems} Gems!"
                } else {
                    state.gemPickupMessage
                }
            )
        }
    }

    private fun parseGridKey(key: String): GridPos? {
        val parts = key.split(",")
        if (parts.size != 2) return null
        val x = parts[0].toIntOrNull() ?: return null
        val z = parts[1].toIntOrNull() ?: return null
        return GridPos(x, z)
    }
}
