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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.swordslayer.game.data.BossGem
import com.swordslayer.game.data.PlayerProgress
import com.swordslayer.game.game.combat.CombatSnapshot
import com.swordslayer.game.game.render.SwordSlayerGLSurfaceView
import kotlin.math.roundToInt

@Composable
fun ForgeScreen(
    progress: PlayerProgress,
    onUpgradeSword: () -> Unit,
    onUpgradeShield: () -> Unit,
    onPurchaseKcatana: () -> Unit = {},
    onUpgradeKcatana: () -> Unit = {},
    onToggleKcatana: (Boolean) -> Unit = {},
    onPurchaseGarlntlets: () -> Unit = {},
    onToggleGarlntlets: (Boolean) -> Unit = {},
    onEquipBossGem: (BossGem?) -> Unit,
    onOpenArmorShop: () -> Unit,
    onOpenDevMode: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val previewGlView = remember {
        SwordSlayerGLSurfaceView(context = context, isForgePreview = true)
    }

    LaunchedEffect(progress) {
        previewGlView.glRenderer.updateState(null, CombatSnapshot(), progress)
    }

    DisposableEffect(Unit) {
        previewGlView.onResume()
        onDispose { previewGlView.onPause() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D12))
            .statusBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text("THE FORGE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onOpenDevMode,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (progress.devModeActive) Color(0xFF34D399) else Color(0xFFF59E0B)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (progress.devModeActive) "Dev ON" else "Dev",
                        color = if (progress.devModeActive) Color(0xFF34D399) else Color(0xFFF59E0B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                OutlinedButton(
                    onClick = onOpenArmorShop,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Armor", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF151B26),
                    border = BorderStroke(1.dp, Color(0xFF2B3548))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = "Gems", tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("%,d".format(progress.gems), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live 3D Stick Figure Hero Pedestal Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .padding(horizontal = 16.dp)
        ) {
            AndroidView(
                factory = { previewGlView },
                modifier = Modifier.fillMaxSize()
            )
            val swordLabel = when {
                progress.isGarlntletsActive -> "Garlntlets (Metal Gloves · +75% Speed)"
                progress.isKcatanaActive -> "Kcatana Lv.${progress.effectiveKcatanaLevel}"
                else -> "Sword Lv.${progress.swordLevel}"
            }
            Text(
                text = "$swordLabel · Shield Lv.${progress.shieldLevel}" +
                    (progress.equippedBossGem?.let { " · ${it.displayName}" } ?: ""),
                color = Color(0xFFCBD5E1),
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color(0xAA0B0D12), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sword Upgrade Card
            item {
                val isSwordMaxed = progress.swordLevel >= PlayerProgress.MAX_GEAR_LEVEL
                val nextDmg = progress.baseAttackDamage + 8
                UpgradeCard(
                    title = "Forged Greatsword (Lv.${progress.swordLevel})",
                    currentStat = "Base Damage: ${progress.baseAttackDamage}",
                    nextStat = if (isSwordMaxed) "Maximum Sword Level Reached (Lv. 99) — Kcatana Unlocked!" else "Next Level: $nextDmg (+8 DMG + Blade Reach)",
                    cost = progress.swordUpgradeCost,
                    isMaxed = isSwordMaxed,
                    canAfford = progress.gems >= progress.swordUpgradeCost.toLong(),
                    onUpgrade = onUpgradeSword
                )
            }

            // Shield / Armour Upgrade Card
            item {
                val isShieldMaxed = progress.shieldLevel >= PlayerProgress.MAX_GEAR_LEVEL
                val curBlockPct = (progress.blockDamageReduction * 100).roundToInt()
                val nextBlockPct = ((progress.blockDamageReduction + 0.06f).coerceAtMost(0.86f) * 100).roundToInt()
                UpgradeCard(
                    title = "Aegis Shield & Armour (Lv.${progress.shieldLevel})",
                    currentStat = "Max HP: ${progress.maxHpDisplay} · Block: $curBlockPct%",
                    nextStat = if (isShieldMaxed) "Maximum Shield Level Reached (Lv. 99)" else "Next Level: ${progress.maxHp + 28} HP · $nextBlockPct% Block",
                    cost = progress.shieldUpgradeCost,
                    isMaxed = isShieldMaxed,
                    canAfford = progress.gems >= progress.shieldUpgradeCost.toLong(),
                    onUpgrade = onUpgradeShield
                )
            }

            // Mythic Weapon: Kcatana (Lv.1 -> Lv.2 -> Lv.3 Infinite & Unblockable)
            item {
                val isSwordMaxed = progress.swordLevel >= PlayerProgress.MAX_GEAR_LEVEL
                val ownsKcatana = progress.ownsKcatana
                val kcatanaEquipped = progress.isKcatanaActive
                val kcatanaLv = progress.effectiveKcatanaLevel
                val kcatanaMaxed = ownsKcatana && kcatanaLv >= PlayerProgress.MAX_KCATANA_LEVEL
                val upgradeCost = progress.kcatanaUpgradeCost
                val canAffordKcatana = progress.gems >= PlayerProgress.KCATANA_COST.toLong()
                val canAffordUpgrade = upgradeCost != null && progress.gems >= upgradeCost.toLong()
                val kcatanaAccent = Color(0xFFE879F9)

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            kcatanaEquipped -> Color(0xFF1F1333)
                            isSwordMaxed || ownsKcatana -> Color(0xFF161224)
                            else -> Color(0xFF0E1118)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        when {
                            kcatanaEquipped -> kcatanaAccent
                            isSwordMaxed || ownsKcatana -> Color(0x99A855F7)
                            else -> Color(0xFF283244)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (ownsKcatana) {
                                        "Kcatana · Lv.$kcatanaLv/${PlayerProgress.MAX_KCATANA_LEVEL}"
                                    } else {
                                        "Kcatana · Mythic Blade"
                                    },
                                    color = kcatanaAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = when {
                                        ownsKcatana && kcatanaMaxed ->
                                            "MAX Lv. 3: Infinite Damage — Unblockable by Shield Enemies!"
                                        ownsKcatana ->
                                            "Next: Lv.${kcatanaLv + 1} (${PlayerProgress.kcatanaDamageDisplayForLevel(kcatanaLv + 1)} DMG)"
                                        isSwordMaxed ->
                                            "Lv. 99 Base Sword reached! Cost: ${PlayerProgress.KCATANA_COST} Gems"
                                        else ->
                                            "Requires Forged Greatsword Lv. ${PlayerProgress.MAX_GEAR_LEVEL} (currently Lv. ${progress.swordLevel})"
                                    },
                                    color = Color(0xFFFBBF24),
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(Modifier.width(10.dp))

                            when {
                                ownsKcatana -> {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(
                                            onClick = { onToggleKcatana(!kcatanaEquipped) },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, if (kcatanaEquipped) kcatanaAccent else Color(0xFF475569)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = if (kcatanaEquipped) "Equipped" else "Equip",
                                                color = if (kcatanaEquipped) kcatanaAccent else Color(0xFFCBD5E1),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                        if (kcatanaMaxed) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFF3B0764),
                                                border = BorderStroke(1.dp, kcatanaAccent)
                                            ) {
                                                Text(
                                                    text = "MAX Lv.3",
                                                    color = Color(0xFFF5D0FE),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                )
                                            }
                                        } else {
                                            Button(
                                                onClick = onUpgradeKcatana,
                                                enabled = canAffordUpgrade,
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "Lv.${kcatanaLv + 1} ($upgradeCost)",
                                                    color = Color(0xFF0F172A),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }
                                !isSwordMaxed -> {
                                    Button(
                                        onClick = {},
                                        enabled = false,
                                        colors = ButtonDefaults.buttonColors(
                                            disabledContainerColor = Color(0xFF1E293B),
                                            disabledContentColor = Color(0xFF94A3B8)
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Lv.99 Req", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = onPurchaseKcatana,
                                        enabled = canAffordKcatana,
                                        colors = ButtonDefaults.buttonColors(containerColor = kcatanaAccent),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Buy Lv.1 (${PlayerProgress.KCATANA_COST})",
                                            color = Color(0xFF0F172A),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "DMG: ${if (ownsKcatana) progress.kcatanaDamageDisplay else PlayerProgress.kcatanaDamageDisplayForLevel(1)}",
                            color = Color(0xFFF5D0FE),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Mythic Weapon: Garlntlets (Metal Gloves)
            item {
                val ownsGarlntlets = progress.ownsGarlntlets
                val garlntletsEquipped = progress.isGarlntletsActive
                val canAffordGarlntlets = progress.gems >= PlayerProgress.GARLNTLETS_COST
                val garlntletsAccent = Color(0xFF38BDF8)

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            garlntletsEquipped -> Color(0xFF0E1B29)
                            ownsGarlntlets -> Color(0xFF101824)
                            else -> Color(0xFF121621)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (garlntletsEquipped) garlntletsAccent else Color(0x6638BDF8)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Garlntlets (Metal Gloves)",
                                    color = garlntletsAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "DMG: ∞ (Infinite · Unblockable) · +75% Attack Speed",
                                    color = Color(0xFFBAE6FD),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (ownsGarlntlets) {
                                        "Dual armored metal gloves on both fists!"
                                    } else {
                                        "Price: %,d Gems".format(PlayerProgress.GARLNTLETS_COST)
                                    },
                                    color = Color(0xFFFBBF24),
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(Modifier.width(10.dp))

                            if (ownsGarlntlets) {
                                OutlinedButton(
                                    onClick = { onToggleGarlntlets(!garlntletsEquipped) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (garlntletsEquipped) garlntletsAccent else Color(0xFF475569)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (garlntletsEquipped) "Equipped" else "Equip",
                                        color = if (garlntletsEquipped) garlntletsAccent else Color(0xFFCBD5E1),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            } else {
                                Button(
                                    onClick = onPurchaseGarlntlets,
                                    enabled = canAffordGarlntlets,
                                    colors = ButtonDefaults.buttonColors(containerColor = garlntletsAccent),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Buy (%,d)".format(PlayerProgress.GARLNTLETS_COST),
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Boss Gem Sockets
            item {
                Text(
                    text = "BOSS SPECIAL GEMS",
                    color = Color(0xFFF59E0B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            items(BossGem.values().toList(), key = { it.id }) { gem ->
                val isUnlocked = progress.unlockedBossGemIds.contains(gem.id)
                val isEquipped = progress.equippedBossGemId == gem.id && isUnlocked
                BossGemCard(
                    gem = gem,
                    isUnlocked = isUnlocked,
                    isEquipped = isEquipped,
                    onClick = { if (isUnlocked) onEquipBossGem(gem) }
                )
            }

            item {
                Text(
                    text = "made by hursty studio ju.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 20.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun UpgradeCard(
    title: String,
    currentStat: String,
    nextStat: String,
    cost: Int,
    isMaxed: Boolean,
    canAfford: Boolean,
    onUpgrade: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131722)),
        border = BorderStroke(1.dp, Color(0xFF283244))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(currentStat, color = Color(0xFFCBD5E1), fontSize = 12.sp)
                Text(nextStat, color = if (isMaxed) Color(0xFFFACC15) else Color(0xFF38BDF8), fontSize = 11.sp)
            }
            Spacer(Modifier.width(10.dp))
            Button(
                onClick = onUpgrade,
                enabled = !isMaxed && canAfford,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (isMaxed) "MAX (Lv.99)" else "$cost Gems",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun BossGemCard(
    gem: BossGem,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    onClick: () -> Unit
) {
    val gemColor = Color(gem.colorHex)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isUnlocked, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isEquipped) Color(0xFF1B2332) else Color(0xFF131722)
        ),
        border = BorderStroke(1.dp, if (isEquipped) gemColor else Color(0xFF263042))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${gem.displayName} · ${gem.perkTitle}",
                    color = if (isUnlocked) gemColor else Color(0xFF64748B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (isUnlocked) gem.perkDescription else "Defeat Level ${gem.sourceBossLevel} Boss to unlock.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = when {
                    !isUnlocked -> Icons.Default.Lock
                    isEquipped -> Icons.Default.CheckCircle
                    else -> Icons.Default.Diamond
                },
                contentDescription = null,
                tint = if (isUnlocked) gemColor else Color(0xFF475569)
            )
        }
    }
}
