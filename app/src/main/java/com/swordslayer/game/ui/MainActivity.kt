package com.swordslayer.game.ui

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.swordslayer.game.R
import com.swordslayer.game.game.engine.AppScreen
import com.swordslayer.game.game.engine.GameViewModel
import com.swordslayer.game.ui.screens.ArmorShopScreen
import com.swordslayer.game.ui.screens.ClassShopScreen
import com.swordslayer.game.ui.screens.DevModeDialog
import com.swordslayer.game.ui.screens.ForgeScreen
import com.swordslayer.game.ui.screens.GameViewportScreen
import com.swordslayer.game.ui.screens.LevelMapScreen
import com.swordslayer.game.ui.screens.MissionsDialog
import com.swordslayer.game.ui.screens.SaveSlotsDialog
import com.swordslayer.game.ui.theme.SwordSlayerTheme

class MainActivity : ComponentActivity() {
    private var bgmPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bgmPlayer = MediaPlayer.create(this, R.raw.the_sword_slayer)?.apply {
            isLooping = true
            setVolume(0.35f, 0.35f)
            start()
        }
        enableEdgeToEdge()
        setContent {
            SwordSlayerTheme {
                val vm: GameViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                var showSavesDialog by remember { mutableStateOf(false) }
                var showDevModeDialog by remember { mutableStateOf(false) }
                var showMissionsDialog by remember { mutableStateOf(false) }

                when (uiState.screen) {
                    AppScreen.LEVEL_MAP -> {
                        LevelMapScreen(
                            progress = uiState.progress,
                            quickSave = uiState.quickSave,
                            activeMission = uiState.activeMission,
                            missionNowMs = uiState.missionNowMs,
                            onSelectLevel = vm::startLevel,
                            onSelectMissionLevel = vm::selectMissionLevel,
                            onResumeQuickSave = { uiState.quickSave?.let(vm::loadSaveSlot) },
                            onOpenMissions = { showMissionsDialog = true },
                            onOpenSaves = { showSavesDialog = true },
                            onOpenDevMode = { showDevModeDialog = true },
                            onOpenForge = vm::openForge,
                            onOpenArmorShop = vm::openArmorShop,
                            onOpenClassShop = vm::openClassShop
                        )
                    }
                    AppScreen.PLAY_MAZE -> {
                        GameViewportScreen(
                            uiState = uiState,
                            onRenderTick = vm::onRenderTick,
                            onStepForward = vm::stepForward,
                            onTurnLeft = vm::turnLeft,
                            onTurnRight = vm::turnRight,
                            onTurnAround = vm::turnAround,
                            onSwordSwipe = vm::onSwordSwipe,
                            onMegaAttack = vm::onMegaAttack,
                            onMegaChargeChanged = vm::onMegaChargeChanged,
                            onDodgeTap = vm::onDodgeTap,
                            onShieldHoldChanged = vm::onShieldHoldChanged,
                            onRetryLevel = { vm.startLevel(uiState.activeLevel.number) },
                            onOpenForge = vm::openForge,
                            onReturnToMap = vm::openLevelMap,
                            onQuickSave = vm::quickSave,
                            onOpenSaves = { showSavesDialog = true },
                            onOpenMissions = { showMissionsDialog = true },
                            onClaimMission = vm::claimMissionReward,
                            onCallDog = vm::callDog
                        )
                    }
                    AppScreen.FORGE -> {
                        ForgeScreen(
                            progress = uiState.progress,
                            onUpgradeSword = vm::upgradeSword,
                            onUpgradeShield = vm::upgradeShield,
                            onPurchaseKcatana = vm::purchaseKcatana,
                            onUpgradeKcatana = vm::upgradeKcatana,
                            onToggleKcatana = vm::toggleKcatana,
                            onPurchaseGarlntlets = vm::purchaseGarlntlets,
                            onToggleGarlntlets = vm::toggleGarlntlets,
                            onEquipBossGem = vm::equipBossGem,
                            onOpenArmorShop = vm::openArmorShop,
                            onOpenDevMode = { showDevModeDialog = true },
                            onBack = vm::openLevelMap
                        )
                    }
                    AppScreen.ARMOR_SHOP -> {
                        ArmorShopScreen(
                            progress = uiState.progress,
                            onPurchaseArmor = vm::purchaseArmor,
                            onEquipArmor = vm::equipArmor,
                            onPurchaseDogArmor = vm::purchaseDogArmor,
                            onEquipDogArmor = vm::equipDogArmor,
                            onPurchaseDog = vm::purchaseArmoredDog,
                            onSelectDog = vm::selectDog,
                            onOpenClassShop = vm::openClassShop,
                            onBack = vm::openLevelMap
                        )
                    }
                    AppScreen.CLASS_SHOP -> {
                        ClassShopScreen(
                            progress = uiState.progress,
                            onPurchaseClass = vm::purchaseHeroClass,
                            onEquipClass = vm::equipHeroClass,
                            onOpenArmorShop = vm::openArmorShop,
                            onOpenForge = vm::openForge,
                            onBack = vm::openLevelMap
                        )
                    }
                }

                if (showSavesDialog) {
                    SaveSlotsDialog(
                        quickSave = uiState.quickSave,
                        slots = uiState.saveSlots,
                        onDismiss = { showSavesDialog = false },
                        onQuickSave = vm::quickSave,
                        onSaveToSlot = vm::saveToSlot,
                        onLoadSlot = vm::loadSaveSlot,
                        onDeleteSlot = vm::deleteSaveSlot
                    )
                }

                if (showDevModeDialog) {
                    DevModeDialog(
                        isDevModeActive = uiState.progress.devModeActive,
                        onDismiss = { showDevModeDialog = false },
                        onActivateDevMode = vm::activateDevMode,
                        onDeactivateDevMode = vm::deactivateDevMode
                    )
                }

                if (showMissionsDialog) {
                    MissionsDialog(
                        activeMission = uiState.activeMission,
                        completedCounts = uiState.missionCompletedCounts,
                        nowMs = uiState.missionNowMs,
                        onDismiss = { showMissionsDialog = false },
                        onStartMission = vm::startMission,
                        onEnterMissionLevel = vm::startLevel,
                        onClaimMission = vm::claimMissionReward,
                        onAbandonMission = vm::abandonMission
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        bgmPlayer?.let {
            if (!it.isPlaying) {
                it.start()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        bgmPlayer?.let {
            if (it.isPlaying) {
                it.pause()
            }
        }
    }

    override fun onDestroy() {
        bgmPlayer?.release()
        bgmPlayer = null
        super.onDestroy()
    }
}
