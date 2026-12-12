package com.swordslayer.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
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
import com.swordslayer.game.data.HeroClass
import com.swordslayer.game.data.PlayerProgress
import com.swordslayer.game.game.combat.CombatSnapshot
import com.swordslayer.game.game.render.SwordSlayerGLSurfaceView
import kotlin.math.roundToInt

@Composable
fun ClassShopScreen(
    progress: PlayerProgress,
    onPurchaseClass: (HeroClass) -> Unit,
    onEquipClass: (HeroClass) -> Unit,
    onOpenArmorShop: () -> Unit,
    onOpenForge: () -> Unit,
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
                Text("CLASS SHOP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

        // Live 3D Hero Class Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
                .padding(horizontal = 16.dp)
        ) {
            AndroidView(
                factory = { previewGlView },
                modifier = Modifier.fillMaxSize()
            )
            val classLabel = progress.equippedHeroClass?.displayName ?: "No Class"
            val armorLabel = progress.equippedArmor?.displayName ?: "Base Skin"
            val weaponLabel = when {
                progress.isGarlntletsActive -> "Garlntlets (Metal Gloves)"
                progress.isKcatanaActive -> "Kcatana Lv.${progress.effectiveKcatanaLevel}"
                else -> "Sword Lv.${progress.swordLevel}"
            }
            Text(
                text = "Class: $classLabel · $armorLabel · $weaponLabel · Max HP: ${progress.maxHpDisplay}",
                color = Color(0xFFCBD5E1),
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color(0xAA0B0D12), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(HeroClass.values(), key = { it.id }) { heroClass ->
                val isOwned = progress.ownedClassIds.contains(heroClass.id)
                val fullLoadoutActive = isOwned &&
                    progress.equippedClassId == heroClass.id &&
                    progress.equippedArmorId == heroClass.armorTier.id &&
                    progress.isKcatanaActive &&
                    progress.effectiveKcatanaLevel >= heroClass.kcatanaLevel
                val canAfford = progress.gems >= heroClass.priceGems.toLong()
                val accent = Color(heroClass.colorHex)
                val reductionPct = (heroClass.armorTier.damageReduction * 100).roundToInt()

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (fullLoadoutActive) Color(0xFF19122B) else Color(0xFF121222)
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (fullLoadoutActive) accent else Color(0x88A855F7)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accent.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${heroClass.displayName} · ${heroClass.title}",
                                        color = Color(0xFFE9D5FF),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = heroClass.description,
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        // Included Gear Summary
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF0D101B),
                                border = BorderStroke(1.dp, Color(0x55A855F7))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = heroClass.armorTier.displayName,
                                        color = accent,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "+${heroClass.armorTier.bonusHp} HP · -$reductionPct% DMG · 75% Shadow Evade",
                                        color = Color(0xFFF1F5F9),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF0D101B),
                                border = BorderStroke(1.dp, Color(0x55E879F9))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Kcatana Lv.${heroClass.kcatanaLevel}",
                                        color = Color(0xFFF0ABFC),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "Infinite · Unblockable",
                                        color = Color(0xFFF1F5F9),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            when {
                                fullLoadoutActive -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Equipped", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                                isOwned -> {
                                    Button(
                                        onClick = { onEquipClass(heroClass) },
                                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Equip Ninja Loadout", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { onPurchaseClass(heroClass) },
                                        enabled = canAfford,
                                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "Buy Ninja (${heroClass.priceGems} Gems)",
                                            color = Color(0xFF0F172A),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onOpenForge,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open Forge & Sword Upgrades", color = Color(0xFFF59E0B), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
