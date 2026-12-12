package com.swordslayer.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swordslayer.game.data.ActiveMissionState
import com.swordslayer.game.data.LevelDefinition
import com.swordslayer.game.data.LevelRepository
import com.swordslayer.game.data.MissionRepository
import com.swordslayer.game.data.PlayerProgress
import com.swordslayer.game.data.SaveSlotData
import com.swordslayer.game.data.ThemeType

@Composable
fun LevelMapScreen(
    progress: PlayerProgress,
    quickSave: SaveSlotData? = null,
    activeMission: ActiveMissionState? = null,
    missionNowMs: Long = System.currentTimeMillis(),
    onSelectLevel: (Int) -> Unit,
    onSelectMissionLevel: (String, Int) -> Unit = { _, lvl -> onSelectLevel(lvl) },
    onResumeQuickSave: () -> Unit = {},
    onOpenMissions: () -> Unit = {},
    onOpenSaves: () -> Unit = {},
    onOpenDevMode: () -> Unit = {},
    onOpenForge: () -> Unit,
    onOpenArmorShop: () -> Unit,
    onOpenClassShop: () -> Unit = {}
) {
    val activeMissionDef = activeMission?.let { MissionRepository.findById(it.missionId) }
    val missionRemMs = if (activeMission != null) (activeMission.expiresAtMs - missionNowMs).coerceAtLeast(0L) else 0L
    val missionRunning = activeMission != null && !activeMission.completed && missionRemMs > 0L
    val campaignLevels = LevelRepository.allLevels.filter { !it.isFinalBoss && !it.isGodChallenge }
    val finalBossLevel = LevelRepository.allLevels.firstOrNull { it.isFinalBoss }
    val godChallengeLevel = LevelRepository.allLevels.firstOrNull { it.isGodChallenge }
    val groupedByTheme = campaignLevels.groupBy { it.theme }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
            .statusBarsPadding()
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SWORD SLAYER",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = Color(0xFFF8FAFC)
                )
                Text(
                    text = "Stage ${progress.highestUnlockedLevel} / 15 Unlocked",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF151B26),
                    border = BorderStroke(1.dp, Color(0xFF2B3548))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = "Gems",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "%,d".format(progress.gems),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenDevMode,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (progress.devModeActive) Color(0xFF34D399) else Color(0xFFF59E0B)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (progress.devModeActive) "Dev ON" else "Dev",
                        color = if (progress.devModeActive) Color(0xFF34D399) else Color(0xFFF59E0B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenMissions,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        when {
                            activeMission?.completed == true -> Color(0xFF34D399)
                            missionRunning -> Color(0xFFF59E0B)
                            else -> Color(0xFFE879F9)
                        }
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = when {
                            activeMission?.completed == true -> "Claim!"
                            missionRunning && activeMissionDef != null ->
                                "${activeMission?.progressCount}/${activeMissionDef.targetCount}"
                            else -> "Missions"
                        },
                        color = when {
                            activeMission?.completed == true -> Color(0xFF34D399)
                            missionRunning -> Color(0xFFFCD34D)
                            else -> Color(0xFFE879F9)
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenSaves,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF475569)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Saves", tint = Color(0xFFE2E8F0), modifier = Modifier.size(16.dp))
                }

                OutlinedButton(
                    onClick = onOpenClassShop,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFA855F7)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (progress.equippedClassId != null) "Class ON" else "Class",
                        color = Color(0xFFC084FC),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenArmorShop,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Armor", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onOpenForge,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Forge", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (quickSave?.activeRun != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF141C2C),
                border = BorderStroke(1.dp, Color(0xFF0284C7))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Saved Maze Checkpoint", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            if (quickSave.activeRun.levelNumber >= 100) {
                                "Mission Arena · HP ${quickSave.activeRun.playerHpDisplay}"
                            } else {
                                "Stage ${quickSave.activeRun.levelNumber} · HP ${quickSave.activeRun.playerHpDisplay}"
                            },
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp
                        )
                    }
                    Button(
                        onClick = onResumeQuickSave,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Resume", color = Color(0xFF082F49), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        // 15 Campaign Levels + Stage 16 Final Boss
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (finalBossLevel != null) {
                item(key = "final_boss_stage") {
                    val canAffordEntry = progress.gems >= finalBossLevel.entryCostGems.toLong()
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF161124)),
                        border = BorderStroke(1.5.dp, Color(0xFF38BDF8))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "FINAL BOSS ARENA · STAGE ${finalBossLevel.number}" +
                                    if (progress.ownsCerberous) " · CERBEROUS JOINED" else "",
                                color = Color(0xFF7DD3FC),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "${finalBossLevel.title}: Marida & Cerberous",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Face Marida (3,000 HP · 500 DMG) & sidekick Cerberous (2,500 HP · 750 DMG). " +
                                    if (progress.ownsCerberous) {
                                        "Cerberous unlocked in Armor Shop."
                                    } else {
                                        "Victory adds Cerberous (%,d HP · %,d DMG) to your team!".format(
                                            PlayerProgress.CERBEROUS_HP,
                                            PlayerProgress.CERBEROUS_DAMAGE
                                        )
                                    },
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = { onSelectLevel(finalBossLevel.number) },
                                enabled = canAffordEntry,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Challenge Final Boss (${finalBossLevel.entryCostGems} Gems)",
                                    color = Color(0xFF082F49),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            if (godChallengeLevel != null) {
                item(key = "god_challenge_stage") {
                    val canAffordEntry = progress.gems >= godChallengeLevel.entryCostGems.toLong()
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C160C)),
                        border = BorderStroke(1.5.dp, Color(0xFFFBBF24))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "GOD CHALLENGE · STAGE ${godChallengeLevel.number}" +
                                    if (progress.ownsMarida) " · MARIDA JOINED" else "",
                                color = Color(0xFFFCD34D),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "${godChallengeLevel.title}: Fight Shendi",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Boss Shendi (%,d HP · %,d DMG) · Entry %,d Gems · Win: +%,d Gems".format(
                                    PlayerProgress.GOD_CHALLENGE_SHENDI_HP,
                                    PlayerProgress.GOD_CHALLENGE_SHENDI_DAMAGE,
                                    godChallengeLevel.entryCostGems,
                                    PlayerProgress.GOD_CHALLENGE_REWARD_GEMS
                                ) + if (progress.ownsMarida) {
                                    " · Marida unlocked in Armor Shop."
                                } else {
                                    " & Marida joins (%,d HP · %,d DMG)!".format(
                                        PlayerProgress.MARIDA_COMPANION_HP,
                                        PlayerProgress.MARIDA_COMPANION_DAMAGE
                                    )
                                },
                                color = Color(0xFFCBD5E1),
                                fontSize = 12.sp
                            )
                            Button(
                                onClick = { onSelectLevel(godChallengeLevel.number) },
                                enabled = canAffordEntry,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Enter God Challenge (%,d Gems)".format(godChallengeLevel.entryCostGems),
                                    color = Color(0xFF1E1303),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            item(key = "header_mission_levels") {
                Text(
                    text = "CUSTOM MISSION LEVELS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = Color(0xFFE879F9),
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
            }

            items(LevelRepository.missionLevels, key = { it.number }) { mLevel ->
                val linkedMission = MissionRepository.allMissions.firstOrNull { it.id == mLevel.missionId }
                val isThisActive = linkedMission != null && activeMission?.missionId == linkedMission.id
                val isThisCompleted = isThisActive && activeMission?.completed == true
                val isThisRunning = isThisActive && missionRunning
                val borderColor = when {
                    isThisCompleted -> Color(0xFF34D399)
                    isThisRunning -> Color(0xFFF59E0B)
                    else -> Color(0xFFA855F7)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (linkedMission != null) {
                                onSelectMissionLevel(linkedMission.id, mLevel.number)
                            } else {
                                onSelectLevel(mLevel.number)
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151426)),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MISSION ARENA · ${mLevel.theme.displayName.uppercase()}",
                                color = Color(0xFFE879F9),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                            Text(
                                text = mLevel.title,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF8FAFC)
                            )
                            Text(
                                text = (linkedMission?.title ?: "Mission Challenge") +
                                    " · ${mLevel.enemySpawns.size} Foes · ${mLevel.gemSpawns.size} Gems" +
                                    (linkedMission?.let { " · +${it.rewardGems} Gems" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )
                            if (isThisRunning && linkedMission != null) {
                                Text(
                                    text = "Active: ${activeMission?.progressCount}/${linkedMission.targetCount} · ${MissionRepository.formatTime(missionRemMs)} left",
                                    color = Color(0xFFFCD34D),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Enter Mission Level",
                            tint = borderColor
                        )
                    }
                }
            }

            ThemeType.values().forEach { theme ->
                val stages = groupedByTheme[theme].orEmpty()
                item(key = "header_${theme.name}") {
                    Text(
                        text = theme.displayName.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = Color(
                            red = (theme.lightColor[0] * 0.9f).coerceIn(0.4f, 1f),
                            green = (theme.lightColor[1] * 0.9f).coerceIn(0.4f, 1f),
                            blue = (theme.lightColor[2] * 0.9f).coerceIn(0.4f, 1f)
                        ),
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                    )
                }

                items(stages, key = { it.number }) { level ->
                    val isUnlocked = level.number <= progress.highestUnlockedLevel
                    LevelNodeCard(
                        level = level,
                        isUnlocked = isUnlocked,
                        onClick = { if (isUnlocked) onSelectLevel(level.number) }
                    )
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun LevelNodeCard(
    level: LevelDefinition,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        !isUnlocked -> Color(0xFF1F2633)
        level.isBossLevel -> Color(0xFFEF4444)
        else -> Color(0xFF2D374B)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isUnlocked, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) Color(0xFF131722) else Color(0xFF0E1118)
        ),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        !isUnlocked -> Color(0xFF1A202C)
                        level.isBossLevel -> Color(0xFF3B1319)
                        else -> Color(0xFF1D2433)
                    },
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${level.number}",
                            fontWeight = FontWeight.Bold,
                            color = if (isUnlocked) Color.White else Color(0xFF64748B)
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = level.title,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isUnlocked) Color(0xFFF8FAFC) else Color(0xFF64748B)
                        )
                        if (level.isBossLevel) {
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Boss Fight",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = if (level.isBossLevel) {
                            "Boss Encounter · Reward: ${level.bossGemReward?.displayName ?: "Special Gem"}"
                        } else {
                            "${level.enemySpawns.size} Enemies · +${level.clearBonusGems} Clear Gems"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            Icon(
                imageVector = if (isUnlocked) Icons.Default.PlayArrow else Icons.Default.Lock,
                contentDescription = if (isUnlocked) "Enter Stage" else "Locked",
                tint = if (isUnlocked) Color(0xFFF59E0B) else Color(0xFF475569)
            )
        }
    }
}
