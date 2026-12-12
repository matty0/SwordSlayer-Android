package com.swordslayer.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.swordslayer.game.data.CellType
import com.swordslayer.game.data.EnemyVisualKind
import com.swordslayer.game.data.MissionRepository
import com.swordslayer.game.data.PlayerProgress
import com.swordslayer.game.game.combat.EnemyAiPhase
import com.swordslayer.game.game.engine.GameUiState
import com.swordslayer.game.game.render.SwordSlayerGLSurfaceView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

@Composable
fun GameViewportScreen(
    uiState: GameUiState,
    onRenderTick: (Float) -> Unit,
    onStepForward: () -> Unit,
    onTurnLeft: () -> Unit,
    onTurnRight: () -> Unit,
    onTurnAround: () -> Unit,
    onSwordSwipe: (Float) -> Unit,
    onMegaAttack: () -> Unit,
    onMegaChargeChanged: (Float) -> Unit,
    onDodgeTap: (Int) -> Unit,
    onShieldHoldChanged: (Boolean) -> Unit,
    onRetryLevel: () -> Unit,
    onOpenForge: () -> Unit,
    onReturnToMap: () -> Unit,
    onQuickSave: () -> Unit = {},
    onOpenSaves: () -> Unit = {},
    onOpenMissions: () -> Unit = {},
    onClaimMission: () -> Unit = {},
    onCallDog: () -> Unit = {}
) {
    val context = LocalContext.current
    val glView = remember {
        SwordSlayerGLSurfaceView(
            context = context,
            isForgePreview = false,
            onFrameTick = onRenderTick
        )
    }

    LaunchedEffect(uiState.world, uiState.combat, uiState.progress) {
        glView.isCombatActive = uiState.combat.active
        glView.onSwordSwipe = onSwordSwipe
        glView.onDodgeTap = onDodgeTap
        glView.glRenderer.updateState(uiState.world, uiState.combat, uiState.progress)
    }

    DisposableEffect(Unit) {
        glView.onResume()
        onDispose { glView.onPause() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // OpenGL ES 3.0 3D Maze & Combat Viewport
        AndroidView(
            factory = { glView },
            modifier = Modifier.fillMaxSize()
        )

        // Top HUD Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC0D111A),
                    border = BorderStroke(1.dp, Color(0xFF283244))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = when {
                                uiState.activeLevel.isGodChallenge -> "God Challenge · ${uiState.activeLevel.title}"
                                uiState.activeLevel.isMissionLevel -> "Mission · ${uiState.activeLevel.title}"
                                else -> "Stage ${uiState.activeLevel.number} · ${uiState.activeLevel.title}"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "${uiState.activeLevel.theme.displayName} · Facing ${uiState.world.facing.label}",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onReturnToMap,
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color(0xCC0D111A), RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Exit Stage", tint = Color(0xFFE2E8F0))
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val activeM = uiState.activeMission
                val mDef = activeM?.let { MissionRepository.findById(it.missionId) }
                val mRem = if (activeM != null) (activeM.expiresAtMs - uiState.missionNowMs).coerceAtLeast(0L) else 0L
                val mRunning = activeM != null && !activeM.completed && mRem > 0L
                OutlinedButton(
                    onClick = {
                        if (activeM?.completed == true) onClaimMission() else onOpenMissions()
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        when {
                            activeM?.completed == true -> Color(0xFF34D399)
                            mRunning -> Color(0xFFF59E0B)
                            else -> Color(0xFFE879F9)
                        }
                    ),
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp),
                    modifier = Modifier.height(38.dp)
                ) {
                    Text(
                        text = when {
                            activeM?.completed == true && mDef != null -> "Claim +${mDef.rewardGems}"
                            mRunning && mDef != null -> "${activeM?.progressCount}/${mDef.targetCount} · ${MissionRepository.formatTime(mRem)}"
                            else -> "Missions"
                        },
                        color = when {
                            activeM?.completed == true -> Color(0xFF34D399)
                            mRunning -> Color(0xFFFCD34D)
                            else -> Color(0xFFE879F9)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC0D111A),
                    border = BorderStroke(1.dp, Color(0xFF283244))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = "Gems", tint = Color(0xFF38BDF8), modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("%,d".format(uiState.progress.gems), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                IconButton(
                    onClick = onQuickSave,
                    enabled = !uiState.combat.active,
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color(0xCC0D111A), RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        Icons.Default.Save,
                        contentDescription = "Quick Save",
                        tint = if (uiState.combat.active) Color(0xFF475569) else Color(0xFF38BDF8)
                    )
                }

                OutlinedButton(
                    onClick = onOpenSaves,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF283244)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.height(38.dp)
                ) {
                    Text("Slots", color = Color(0xFFE2E8F0), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Hero HP Bar
            val hpFraction = if (uiState.combat.active) uiState.combat.playerHpFraction else uiState.playerHpFraction
            val currentHpText = if (uiState.combat.active) uiState.combat.playerHpDisplay else uiState.playerHpDisplay
            val maxHpText = if (uiState.combat.active) uiState.combat.playerMaxHpDisplay else uiState.progress.maxHpDisplay
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xCC0D111A)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("HERO HP", color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("$currentHpText / $maxHpText", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { hpFraction },
                        modifier = Modifier.fillMaxWidth().height(7.dp),
                        color = if (hpFraction > 0.35f) Color(0xFF22C55E) else Color(0xFFEF4444),
                        trackColor = Color(0xFF1E293B)
                    )
                    if (uiState.progress.equippedArmor?.isNaniteArmor == true) {
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("NANITE REPAIR", color = Color(0xFF2DD4BF), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (uiState.naniteCountdownSec > 0) {
                                    "${uiState.naniteCountdownSec}s → +${PlayerProgress.NANITE_REGEN_HEAL_HP} HP"
                                } else {
                                    "Ready (15s after hit)"
                                },
                                color = Color(0xFF5EEAD4),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (uiState.progress.equippedArmor?.isShadowArmor == true) {
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("SHADOW FORM", color = Color(0xFFC084FC), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (uiState.combat.shadowFormProgress > 0.02f) {
                                    "ACTIVE — Untouchable!"
                                } else {
                                    "Ready (75% evade)"
                                },
                                color = Color(0xFFE9D5FF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (uiState.progress.hasActiveDog) {
                        val maxDogHp = uiState.progress.activeDogMaxHp.coerceAtLeast(1)
                        val curDogHp = if (uiState.combat.active) uiState.combat.dogHp else uiState.dogHp
                        val dogFrac = (curDogHp.toFloat() / maxDogHp.toFloat()).coerceIn(0f, 1f)
                        val isMarida = uiState.progress.activeDogId == PlayerProgress.DOG_ID_MARIDA
                        val isCerb = uiState.progress.activeDogId == PlayerProgress.DOG_ID_CERBEROUS
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = (uiState.progress.activeDogName ?: "COMPANION").uppercase() + " HP",
                                color = when {
                                    isMarida -> Color(0xFF7DD3FC)
                                    isCerb -> Color(0xFFFDBA74)
                                    else -> Color(0xFFFDE68A)
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$curDogHp / $maxDogHp",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { dogFrac },
                            modifier = Modifier.fillMaxWidth().height(5.dp),
                            color = when {
                                isMarida -> Color(0xFF38BDF8)
                                isCerb -> Color(0xFFF97316)
                                else -> Color(0xFFF59E0B)
                            },
                            trackColor = Color(0xFF1E293B)
                        )
                    }
                }
            }

            // Enemy / Boss Combat Bar & Telegraph Banner
            if (uiState.combat.active && uiState.combat.enemy != null) {
                val enemy = uiState.combat.enemy
                val enemyFrac = (uiState.combat.enemyHp.toFloat() / uiState.combat.enemyMaxHp.toFloat()).coerceIn(0f, 1f)
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xD91A1016),
                    border = BorderStroke(1.dp, if (enemy.isBoss) Color(0xFFEF4444) else Color(0xFF475569))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = when {
                                    enemy.isBoss -> "${enemy.name} (Phase ${uiState.combat.bossPhase})"
                                    enemy.hasShield -> "${enemy.name} · Shielded"
                                    else -> enemy.name
                                },
                                color = Color(0xFFFCA5A5),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text("%,d / %,d".format(uiState.combat.enemyHp, uiState.combat.enemyMaxHp), color = Color.White, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { enemyFrac },
                            modifier = Modifier.fillMaxWidth().height(7.dp),
                            color = Color(0xFFEF4444),
                            trackColor = Color(0xFF2D161E)
                        )
                    }
                }

                // Clear Visual Telegraph Alert
                val hitIdx = uiState.combat.comboHitIndex
                val hitTot = uiState.combat.comboHitsTotal
                val telegraphBanner = when (uiState.combat.enemyAiPhase) {
                    EnemyAiPhase.WINDUP_BLOCKABLE -> (
                        if (hitTot > 1) "INCOMING HIT $hitIdx/$hitTot — HOLD SHIELD OR DODGE"
                        else "INCOMING STRIKE — HOLD SHIELD OR DODGE"
                    ) to Color(0xFFF59E0B)
                    EnemyAiPhase.WINDUP_UNBLOCKABLE -> (
                        if (hitTot > 1) "UNBLOCKABLE HIT $hitIdx/$hitTot — TAP LEFT OR RIGHT TO DODGE!"
                        else "UNBLOCKABLE HEAVY — TAP LEFT OR RIGHT TO DODGE!"
                    ) to Color(0xFFEF4444)
                    else -> null
                }
                if (telegraphBanner != null) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = telegraphBanner.second.copy(alpha = 0.90f)
                    ) {
                        Text(
                            text = telegraphBanner.first,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp, horizontal = 10.dp)
                        )
                    }
                } else if (uiState.combat.lastFeedbackText.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = uiState.combat.lastFeedbackText,
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else if (!uiState.gemPickupMessage.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xE60C4A6E),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8))
                ) {
                    Text(
                        text = uiState.gemPickupMessage,
                        color = Color(0xFFE0F2FE),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 10.dp)
                    )
                }
            }
        }

        // Bottom-Left Companion Call Button (Calls Rexy / Cerberous / Marida immediately)
        if (!uiState.levelCleared && !uiState.playerDefeated &&
            (uiState.progress.hasActiveDog || uiState.progress.ownsArmoredDog || uiState.progress.ownsCerberous || uiState.progress.ownsMarida)
        ) {
            val isMarida = uiState.progress.activeDogId == PlayerProgress.DOG_ID_MARIDA ||
                (!uiState.progress.hasActiveDog && uiState.progress.ownsMarida)
            val isCerb = !isMarida && (uiState.progress.activeDogId == PlayerProgress.DOG_ID_CERBEROUS ||
                (!uiState.progress.hasActiveDog && uiState.progress.ownsCerberous))
            val dogLabel = uiState.progress.activeDogName ?: when {
                isMarida -> "Marida"
                isCerb -> "Cerberous"
                else -> "Rexy"
            }
            val boneTint = when {
                isMarida -> Color(0xFF38BDF8)
                isCerb -> Color(0xFFF97316)
                else -> Color(0xFFFBBF24)
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, bottom = if (uiState.combat.active) 132.dp else 156.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xE60D111A),
                    border = BorderStroke(1.2.dp, boneTint.copy(alpha = 0.7f)),
                    modifier = Modifier.clickable(onClick = onCallDog)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Canvas(modifier = Modifier.size(24.dp)) {
                            val w = size.width
                            val h = size.height
                            drawLine(
                                color = boneTint,
                                start = Offset(w * 0.25f, h * 0.75f),
                                end = Offset(w * 0.75f, h * 0.25f),
                                strokeWidth = w * 0.16f
                            )
                            val knobR = w * 0.11f
                            drawCircle(color = boneTint, radius = knobR, center = Offset(w * 0.70f, h * 0.20f))
                            drawCircle(color = boneTint, radius = knobR, center = Offset(w * 0.80f, h * 0.30f))
                            drawCircle(color = boneTint, radius = knobR, center = Offset(w * 0.20f, h * 0.70f))
                            drawCircle(color = boneTint, radius = knobR, center = Offset(w * 0.30f, h * 0.80f))
                        }
                        Text(
                            text = "Call $dogLabel",
                            color = Color(0xFFE2E8F0),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Bottom-Right Area Minimap (positioned above bottom controls dock)
        if (!uiState.levelCleared && !uiState.playerDefeated) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 16.dp, bottom = if (uiState.combat.active) 132.dp else 156.dp)
            ) {
                AreaMinimapOverlay(uiState = uiState)
            }
        }

        // Bottom Controls Overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            if (uiState.combat.active) {
                CombatControlsHud(
                    isBlocking = uiState.combat.isBlocking,
                    swordCooldownRatio = uiState.combat.swordCooldownRatio,
                    activeDogName = uiState.progress.activeDogName,
                    dogDamage = uiState.progress.dogAttackDamage,
                    dogHp = uiState.combat.dogHp,
                    dogMaxHp = uiState.progress.activeDogMaxHp,
                    onSwordTap = { onSwordSwipe(1f) },
                    onMegaAttack = onMegaAttack,
                    onMegaChargeChanged = onMegaChargeChanged,
                    onShieldHoldChanged = onShieldHoldChanged
                )
            } else if (!uiState.levelCleared && !uiState.playerDefeated) {
                ExplorationControlsHud(
                    canForward = uiState.world.paths.canForward,
                    canLeft = uiState.world.paths.canLeft,
                    canRight = uiState.world.paths.canRight,
                    onStepForward = onStepForward,
                    onTurnLeft = onTurnLeft,
                    onTurnRight = onTurnRight,
                    onTurnAround = onTurnAround
                )
            }
        }

        // Stage Clear Overlay
        if (uiState.levelCleared) {
            val clearTitle = when {
                uiState.activeLevel.isGodChallenge -> "GOD CHALLENGE VICTORY!"
                uiState.activeLevel.isFinalBoss -> "FINAL BOSS DEFEATED!"
                uiState.activeLevel.isMissionLevel -> "MISSION ARENA CLEARED!"
                else -> "STAGE ${uiState.activeLevel.number} CLEARED"
            }
            val cerbMsg = if (uiState.cerberousUnlockedThisRun) {
                "\nCerberous (${PlayerProgress.CERBEROUS_HP} HP · ${PlayerProgress.CERBEROUS_DAMAGE} DMG) joined your team!"
            } else {
                ""
            }
            val maridaMsg = if (uiState.maridaUnlockedThisRun) {
                "\nMarida (${PlayerProgress.MARIDA_COMPANION_HP} HP · ${PlayerProgress.MARIDA_COMPANION_DAMAGE} DMG) joined your team!"
            } else {
                ""
            }
            val completedMissionDef = if (uiState.activeMission?.completed == true) {
                MissionRepository.findById(uiState.activeMission.missionId)
            } else {
                null
            }
            val canRechallengeGod = !uiState.activeLevel.isGodChallenge ||
                uiState.progress.gems >= uiState.activeLevel.entryCostGems.toLong()
            StageResultOverlay(
                title = clearTitle,
                subtitle = "Earned +%,d Gems".format(uiState.stageGemsEarned) +
                    (uiState.unlockedGemThisRun?.let { "\nUnlocked Boss Gem: ${it.displayName}!" } ?: "") +
                    cerbMsg +
                    maridaMsg,
                primaryLabel = when {
                    uiState.activeLevel.isGodChallenge ->
                        "Challenge Shendi Again (%,d Gems)".format(uiState.activeLevel.entryCostGems)
                    uiState.activeLevel.isMissionLevel -> "Replay Mission Level"
                    else -> "Enter Forge"
                },
                secondaryLabel = "Level Map",
                primaryEnabled = if (uiState.activeLevel.isGodChallenge) canRechallengeGod else true,
                claimMissionLabel = completedMissionDef?.let { "Claim +%,d Mission Gems".format(it.rewardGems) },
                onClaimMission = onClaimMission,
                extraLabel = if (uiState.activeLevel.isMissionLevel || uiState.activeLevel.isGodChallenge) "Enter Forge" else null,
                onExtra = if (uiState.activeLevel.isMissionLevel || uiState.activeLevel.isGodChallenge) onOpenForge else null,
                onPrimary = if (uiState.activeLevel.isMissionLevel || uiState.activeLevel.isGodChallenge) onRetryLevel else onOpenForge,
                onSecondary = onReturnToMap
            )
        }

        // Defeat Overlay
        if (uiState.playerDefeated) {
            val entryCost = uiState.activeLevel.entryCostGems
            val canRetry = entryCost <= 0 || uiState.progress.gems >= entryCost.toLong()
            StageResultOverlay(
                title = "DEFEATED",
                subtitle = "Upgrade your Sword and Shield in the Forge or retry the maze.",
                primaryLabel = when {
                    entryCost > 0 ->
                        if (uiState.activeLevel.isGodChallenge) {
                            "Retry God Challenge (%,d Gems)".format(entryCost)
                        } else {
                            "Retry Final Boss (%,d Gems)".format(entryCost)
                        }
                    uiState.activeLevel.isMissionLevel -> "Retry Mission Level"
                    else -> "Retry Stage"
                },
                secondaryLabel = "Level Map",
                primaryEnabled = canRetry,
                onPrimary = onRetryLevel,
                onSecondary = onReturnToMap
            )
        }
    }
}

@Composable
private fun ExplorationControlsHud(
    canForward: Boolean,
    canLeft: Boolean,
    canRight: Boolean,
    onStepForward: () -> Unit,
    onTurnLeft: () -> Unit,
    onTurnRight: () -> Unit,
    onTurnAround: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xD90D111A),
        border = BorderStroke(1.dp, Color(0xFF283244))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onStepForward,
                enabled = canForward,
                modifier = Modifier.fillMaxWidth(0.55f).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.ArrowUpward, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Forward", fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onTurnLeft,
                    modifier = Modifier.weight(1f).height(44.dp),
                    border = BorderStroke(1.dp, if (canLeft) Color(0xFF38BDF8) else Color(0xFF334155)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (canLeft) "Left (Open)" else "Turn L", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onTurnAround,
                    modifier = Modifier.weight(0.75f).height(44.dp),
                    border = BorderStroke(1.dp, Color(0xFF334155)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Turn Around", modifier = Modifier.size(16.dp))
                }

                OutlinedButton(
                    onClick = onTurnRight,
                    modifier = Modifier.weight(1f).height(44.dp),
                    border = BorderStroke(1.dp, if (canRight) Color(0xFF38BDF8) else Color(0xFF334155)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (canRight) "Right (Open)" else "Turn R", fontSize = 12.sp)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun CombatControlsHud(
    isBlocking: Boolean,
    swordCooldownRatio: Float,
    activeDogName: String?,
    dogDamage: Int,
    dogHp: Int,
    dogMaxHp: Int,
    onSwordTap: () -> Unit,
    onMegaAttack: () -> Unit,
    onMegaChargeChanged: (Float) -> Unit,
    onShieldHoldChanged: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    var chargeProgress by remember { mutableFloatStateOf(0f) }
    var isHoldingAttack by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = if (activeDogName != null) {
                "TAP ATTACK OR SWIPE  ·  ${activeDogName.uppercase()} ($dogDamage DMG · $dogHp/$dogMaxHp HP)"
            } else {
                "TAP ATTACK OR SWIPE TO SLASH  ·  HOLD ATTACK FOR 2.5x MEGA HIT"
            },
            color = Color(0xFFCBD5E1),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        if (swordCooldownRatio > 0f) {
            LinearProgressIndicator(
                progress = { 1f - swordCooldownRatio },
                modifier = Modifier.fillMaxWidth(0.55f).height(4.dp),
                color = Color(0xFFF59E0B),
                trackColor = Color(0xFF1E293B)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Holdable Shield Button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isBlocking) Color(0xFF0284C7) else Color(0xE6151C28),
                border = BorderStroke(1.5.dp, if (isBlocking) Color(0xFF7DD3FC) else Color(0xFF38BDF8)),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                onShieldHoldChanged(true)
                                tryAwaitRelease()
                                onShieldHoldChanged(false)
                            }
                        )
                    }
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Shield, contentDescription = "Hold Shield", tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isBlocking) "BLOCKING" else "HOLD SHIELD",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            // Tap / Hold Attack Button (Hold 0.55s for 2.5x Mega Attack)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isHoldingAttack) Color(0xFFD97706) else Color(0xFFF59E0B),
                border = BorderStroke(1.5.dp, if (chargeProgress > 0.7f) Color(0xFFFEF08A) else Color(0xFFFBBF24)),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isHoldingAttack = true
                                var firedMega = false
                                val job = scope.launch {
                                    val durationMs = 550L
                                    val stepMs = 16L
                                    var elapsed = 0L
                                    while (elapsed < durationMs) {
                                        delay(stepMs)
                                        elapsed += stepMs
                                        val p = (elapsed.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                                        chargeProgress = p
                                        onMegaChargeChanged(p)
                                    }
                                    firedMega = true
                                    chargeProgress = 0f
                                    onMegaChargeChanged(0f)
                                    onMegaAttack()
                                }
                                tryAwaitRelease()
                                job.cancel()
                                isHoldingAttack = false
                                chargeProgress = 0f
                                onMegaChargeChanged(0f)
                                if (!firedMega) {
                                    onSwordTap()
                                }
                            }
                        )
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isHoldingAttack) "CHARGING MEGA..." else "ATTACK (HOLD 2.5x)",
                        color = Color(0xFF0B0D12),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StageResultOverlay(
    title: String,
    subtitle: String,
    primaryLabel: String,
    secondaryLabel: String,
    primaryEnabled: Boolean = true,
    claimMissionLabel: String? = null,
    onClaimMission: (() -> Unit)? = null,
    extraLabel: String? = null,
    onExtra: (() -> Unit)? = null,
    onPrimary: () -> Unit,
    onSecondary: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB307090D)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF131722),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(Modifier.height(10.dp))
                Text(subtitle, color = Color(0xFF94A3B8), textAlign = TextAlign.Center, fontSize = 14.sp)
                Spacer(Modifier.height(20.dp))
                if (claimMissionLabel != null && onClaimMission != null) {
                    Button(
                        onClick = onClaimMission,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(claimMissionLabel, color = Color(0xFF022C22), fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Button(
                    onClick = onPrimary,
                    enabled = primaryEnabled,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(primaryLabel, fontWeight = FontWeight.Bold)
                }
                if (extraLabel != null && onExtra != null) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onExtra,
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(extraLabel, color = Color(0xFFF59E0B), fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSecondary,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(secondaryLabel)
                }
            }
        }
    }
}

@Composable
private fun AreaMinimapOverlay(uiState: GameUiState) {
    var collapsed by remember { mutableStateOf(false) }
    val level = uiState.activeLevel
    val world = uiState.world

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xD90D111A),
        border = BorderStroke(1.dp, Color(0xFF283244))
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier
                    .clickable { collapsed = !collapsed }
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Area Map · ${world.facing.label}",
                    color = Color(0xFFE2E8F0),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                )
                Text(
                    text = if (collapsed) "Show" else "Hide",
                    color = Color(0xFF38BDF8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (!collapsed) {
                Spacer(Modifier.height(6.dp))
                Canvas(
                    modifier = Modifier
                        .size(width = 116.dp, height = 96.dp)
                        .background(Color(0xFF07090F), RoundedCornerShape(8.dp))
                        .padding(4.dp)
                ) {
                    val cellSize = min(
                        size.width / level.gridWidth.toFloat(),
                        size.height / level.gridHeight.toFloat()
                    )
                    val offsetX = (size.width - cellSize * level.gridWidth) * 0.5f
                    val offsetY = (size.height - cellSize * level.gridHeight) * 0.5f

                    for (z in 0 until level.gridHeight) {
                        for (x in 0 until level.gridWidth) {
                            val isWall = level.cells[z][x] == CellType.WALL
                            drawRect(
                                color = if (isWall) Color(0xFF131926) else Color(0xFF263147),
                                topLeft = Offset(offsetX + x * cellSize, offsetY + z * cellSize),
                                size = Size(cellSize - 0.6f, cellSize - 0.6f)
                            )
                        }
                    }

                    // Exit tile
                    val exX = offsetX + (level.exitPos.x + 0.5f) * cellSize
                    val exY = offsetY + (level.exitPos.z + 0.5f) * cellSize
                    drawRoundRect(
                        color = Color(0xFF065F46),
                        topLeft = Offset(exX - cellSize * 0.30f, exY - cellSize * 0.30f),
                        size = Size(cellSize * 0.60f, cellSize * 0.60f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    drawRoundRect(
                        color = Color(0xFF34D399),
                        topLeft = Offset(exX - cellSize * 0.30f, exY - cellSize * 0.30f),
                        size = Size(cellSize * 0.60f, cellSize * 0.60f),
                        cornerRadius = CornerRadius(2f, 2f),
                        style = Stroke(width = 1.5f)
                    )

                    // Uncollected Gems
                    level.gemSpawns.forEach { gPos ->
                        if (!world.collectedGems.contains(gPos)) {
                            val gx = offsetX + (gPos.x + 0.5f) * cellSize
                            val gy = offsetY + (gPos.z + 0.5f) * cellSize
                            val r = cellSize * 0.25f
                            val gemPath = Path().apply {
                                moveTo(gx, gy - r)
                                lineTo(gx + r, gy)
                                lineTo(gx, gy + r)
                                lineTo(gx - r, gy)
                                close()
                            }
                            drawPath(gemPath, color = Color(0xFF38BDF8))
                        }
                    }

                    // Undefeated Enemies
                    level.enemySpawns.forEach { (ePos, enemy) ->
                        if (!world.defeatedEnemies.contains(ePos)) {
                            val cx = offsetX + (ePos.x + 0.5f) * cellSize
                            val cy = offsetY + (ePos.z + 0.5f) * cellSize
                            when {
                                enemy.visualKind == EnemyVisualKind.SHENDI -> {
                                    drawCircle(color = Color(0xFFFBBF24), radius = cellSize * 0.36f, center = Offset(cx, cy))
                                    drawCircle(color = Color(0xFFFEF08A), radius = cellSize * 0.16f, center = Offset(cx, cy))
                                }
                                enemy.visualKind == EnemyVisualKind.HYDRA -> {
                                    drawCircle(color = Color(0xFF38BDF8), radius = cellSize * 0.36f, center = Offset(cx, cy))
                                    drawCircle(color = Color(0xFFBAE6FD), radius = cellSize * 0.16f, center = Offset(cx, cy))
                                }
                                enemy.visualKind == EnemyVisualKind.CERBEROUS -> {
                                    drawCircle(color = Color(0xFFF97316), radius = cellSize * 0.30f, center = Offset(cx, cy))
                                }
                                enemy.isBoss -> {
                                    drawCircle(color = Color(0xFFEF4444), radius = cellSize * 0.34f, center = Offset(cx, cy))
                                    drawCircle(color = Color(0xFFFCA5A5), radius = cellSize * 0.14f, center = Offset(cx, cy))
                                }
                                enemy.hasShield -> {
                                    drawRoundRect(
                                        color = Color(0xFFF59E0B),
                                        topLeft = Offset(cx - cellSize * 0.24f, cy - cellSize * 0.24f),
                                        size = Size(cellSize * 0.48f, cellSize * 0.48f),
                                        cornerRadius = CornerRadius(2f, 2f)
                                    )
                                }
                                else -> {
                                    drawCircle(color = Color(0xFFFB7185), radius = cellSize * 0.23f, center = Offset(cx, cy))
                                }
                            }
                        }
                    }

                    // Player Position & Facing Arrow
                    val px = offsetX + (world.gridPos.x + 0.5f) * cellSize
                    val py = offsetY + (world.gridPos.z + 0.5f) * cellSize
                    val deg = world.facing.ordinal * 90f
                    rotate(degrees = deg, pivot = Offset(px, py)) {
                        val arrowR = cellSize * 0.38f
                        val fovPath = Path().apply {
                            moveTo(px, py)
                            lineTo(px - cellSize * 0.48f, py - cellSize * 0.85f)
                            lineTo(px + cellSize * 0.48f, py - cellSize * 0.85f)
                            close()
                        }
                        drawPath(fovPath, color = Color(0x3838BDF8))

                        val arrowPath = Path().apply {
                            moveTo(px, py - arrowR)
                            lineTo(px + arrowR * 0.78f, py + arrowR * 0.80f)
                            lineTo(px, py + arrowR * 0.38f)
                            lineTo(px - arrowR * 0.78f, py + arrowR * 0.80f)
                            close()
                        }
                        drawPath(arrowPath, color = Color.White)
                    }

                    // Companion Dot (Base Dog = Amber, Cerberous = Fire Orange, Marida = Electric Sky)
                    if (uiState.progress.hasActiveDog) {
                        val dotColor = when (uiState.progress.activeDogId) {
                            PlayerProgress.DOG_ID_MARIDA -> Color(0xFF38BDF8)
                            PlayerProgress.DOG_ID_CERBEROUS -> Color(0xFFF97316)
                            else -> Color(0xFFF59E0B)
                        }
                        drawCircle(
                            color = dotColor,
                            radius = cellSize * 0.20f,
                            center = Offset(px + cellSize * 0.30f, py + cellSize * 0.24f)
                        )
                    }
                }
            }
        }
    }
}

