package com.swordslayer.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.window.Dialog
import com.swordslayer.game.data.ActiveMissionState
import com.swordslayer.game.data.LevelRepository
import com.swordslayer.game.data.MissionRepository

@Composable
fun MissionsDialog(
    activeMission: ActiveMissionState?,
    completedCounts: Map<String, Int>,
    nowMs: Long,
    onDismiss: () -> Unit,
    onStartMission: (String) -> Unit,
    onEnterMissionLevel: (Int) -> Unit,
    onClaimMission: () -> Unit,
    onAbandonMission: () -> Unit
) {
    val activeDef = activeMission?.let { MissionRepository.findById(it.missionId) }
    val remainingMs = if (activeMission != null) (activeMission.expiresAtMs - nowMs).coerceAtLeast(0L) else 0L
    val isExpired = activeMission != null && !activeMission.completed && remainingMs <= 0L
    val isRunning = activeMission != null && !activeMission.completed && !isExpired

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF111622),
            border = BorderStroke(1.dp, Color(0x66F59E0B)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TIMED GEM MISSIONS",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Complete challenges before time runs out to earn Gems",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (activeMission != null && activeDef != null) {
                    val frac = (activeMission.progressCount.toFloat() / activeDef.targetCount.toFloat()).coerceIn(0f, 1f)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            activeMission.completed -> Color(0x3310B981)
                            isExpired -> Color(0x33EF4444)
                            else -> Color(0xFF161E2E)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                activeMission.completed -> Color(0xFF34D399)
                                isExpired -> Color(0xFFFB7185)
                                else -> Color(0xFFF59E0B)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = when {
                                    activeMission.completed -> "MISSION COMPLETED!"
                                    isExpired -> "TIME EXPIRED"
                                    else -> "ACTIVE · ${MissionRepository.formatTime(remainingMs)} LEFT"
                                },
                                color = when {
                                    activeMission.completed -> Color(0xFF6EE7B7)
                                    isExpired -> Color(0xFFFDA4AF)
                                    else -> Color(0xFFFCD34D)
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(activeDef.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = "Progress: ${activeMission.progressCount}/${activeDef.targetCount} · Reward: +${activeDef.rewardGems} Gems",
                                color = Color(0xFFCBD5E1),
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { frac },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = when {
                                    activeMission.completed -> Color(0xFF34D399)
                                    isExpired -> Color(0xFFF43F5E)
                                    else -> Color(0xFFF59E0B)
                                },
                                trackColor = Color(0xFF0F172A)
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (activeMission.completed) {
                                    Button(
                                        onClick = onClaimMission,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF022C22), modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Claim +${activeDef.rewardGems}", color = Color(0xFF022C22), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                } else if (isExpired) {
                                    Button(
                                        onClick = {
                                            onStartMission(activeDef.id)
                                            onDismiss()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Retry", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = onAbandonMission,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color(0xFF334155))
                                    ) {
                                        Text("Dismiss", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            onEnterMissionLevel(activeDef.customLevelNumber)
                                            onDismiss()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Enter Level", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = onAbandonMission,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color(0xFF334155))
                                    ) {
                                        Text("Abandon", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MissionRepository.allMissions, key = { it.id }) { mission ->
                        val isThisActive = activeMission?.missionId == mission.id
                        val isThisCompleted = isThisActive && activeMission?.completed == true
                        val isThisRunning = isThisActive && isRunning
                        val doneCount = completedCounts[mission.id] ?: 0

                        val customLvl = LevelRepository.missionLevels.firstOrNull { it.number == mission.customLevelNumber }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF141925),
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isThisCompleted -> Color(0xFF34D399)
                                    isThisRunning -> Color(0xFFF59E0B)
                                    else -> Color(0xFF283244)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mission.title + if (doneCount > 0) " · x$doneCount" else "",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(mission.description, color = Color(0xFF94A3B8), fontSize = 11.sp)
                                    if (customLvl != null) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Arena: ${customLvl.title} (${customLvl.theme.displayName} · ${customLvl.enemySpawns.size} Foes · ${customLvl.gemSpawns.size} Gems)",
                                            color = Color(0xFFE879F9),
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = "Limit: ${MissionRepository.formatTime(mission.durationSec * 1000L)}",
                                            color = Color(0xFFFCD34D),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Diamond, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(12.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text(
                                                text = "+${mission.rewardGems} Gems",
                                                color = Color(0xFF7DD3FC),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.width(8.dp))

                                when {
                                    isThisCompleted -> {
                                        Button(
                                            onClick = onClaimMission,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("Claim", color = Color(0xFF022C22), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                    }
                                    isThisRunning -> {
                                        OutlinedButton(
                                            onClick = {
                                                onEnterMissionLevel(mission.customLevelNumber)
                                                onDismiss()
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "${activeMission?.progressCount}/${mission.targetCount} · Play",
                                                color = Color(0xFFFCD34D),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                    else -> {
                                        Button(
                                            onClick = {
                                                onStartMission(mission.id)
                                                onDismiss()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text(if (isRunning) "Switch" else "Play", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
