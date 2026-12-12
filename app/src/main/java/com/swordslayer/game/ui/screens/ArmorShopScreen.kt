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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pets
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.swordslayer.game.data.ArmorTier
import com.swordslayer.game.data.PlayerProgress
import com.swordslayer.game.game.combat.CombatSnapshot
import com.swordslayer.game.game.render.SwordSlayerGLSurfaceView
import kotlin.math.roundToInt

@Composable
fun ArmorShopScreen(
    progress: PlayerProgress,
    onPurchaseArmor: (ArmorTier) -> Unit,
    onEquipArmor: (ArmorTier?) -> Unit,
    onPurchaseDogArmor: (ArmorTier) -> Unit,
    onEquipDogArmor: (ArmorTier?) -> Unit,
    onPurchaseDog: () -> Unit,
    onSelectDog: (String?) -> Unit,
    onOpenClassShop: () -> Unit = {},
    onBack: () -> Unit
) {
    var armorTarget by remember { mutableStateOf("hero") }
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
        // Header Bar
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
                Text("ARMOR SHOP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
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

        // Live 3D Hero Armor Preview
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
            val equippedLabel = progress.equippedArmor?.displayName ?: "Base Skin (300 Max HP)"
            val dogArmorLabel = progress.equippedDogArmor?.displayName ?: "No Dog Armor"
            val dogSuffix = progress.activeDogName?.let { " · $it (${progress.activeDogMaxHp} HP · $dogArmorLabel)" } ?: ""
            Text(
                text = "Hero: $equippedLabel · Max HP: ${progress.maxHpDisplay}$dogSuffix",
                color = Color(0xFFCBD5E1),
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(Color(0xAA0B0D12), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        // Hero Armor vs Dog Armor Mode Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val heroSelected = armorTarget == "hero"
            OutlinedButton(
                onClick = { armorTarget = "hero" },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (heroSelected) Color(0xFFF59E0B) else Color(0xFF283244)),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = if (heroSelected) Color(0xFFF59E0B) else Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Hero Armor",
                    color = if (heroSelected) Color(0xFFFDE68A) else Color(0xFFCBD5E1),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            OutlinedButton(
                onClick = { armorTarget = "dog" },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (!heroSelected) Color(0xFF38BDF8) else Color(0xFF283244)),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Pets,
                    contentDescription = null,
                    tint = if (!heroSelected) Color(0xFF38BDF8) else Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Dog Armor",
                    color = if (!heroSelected) Color(0xFFBAE6FD) else Color(0xFFCBD5E1),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (armorTarget == "hero") {
            // Base Skin Card
            item {
                val isBaseEquipped = progress.equippedArmor == null
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBaseEquipped) Color(0xFF1A2232) else Color(0xFF131722)
                    ),
                    border = BorderStroke(1.dp, if (isBaseEquipped) Color(0xFF38BDF8) else Color(0xFF283244))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Base Skin", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(Modifier.height(3.dp))
                            Text("300 Base Max HP · Standard Explorer", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        }
                        if (isBaseEquipped) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Equipped", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onEquipArmor(null) },
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Equip", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // 5 Sequential Base Armor Tiers: Wood (40), Iron (80), Diamond (150), Dragon-Scale (240), Athenite (300)
            items(ArmorTier.baseTiers, key = { it.id }) { armor ->
                val isOwned = progress.ownedArmorIds.contains(armor.id)
                val isEquipped = progress.equippedArmorId == armor.id && isOwned
                val prereq = armor.previousTier
                val prereqMet = armor.isUnlockedToBuy(progress.ownedArmorIds)
                val canAfford = progress.gems >= armor.priceGems
                val tierColor = Color(armor.colorHex)
                val reductionPct = (armor.damageReduction * 100).roundToInt()

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isEquipped -> Color(0xFF1B2332)
                            !isOwned && !prereqMet -> Color(0xFF0E1118)
                            else -> Color(0xFF131722)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isEquipped -> tierColor
                            !isOwned && !prereqMet -> Color(0xFF1C2330)
                            else -> Color(0xFF283244)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = tierColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, tierColor.copy(alpha = 0.45f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (!isOwned && !prereqMet) Icons.Default.Lock else Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = if (!isOwned && !prereqMet) Color(0xFF64748B) else tierColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (armor.isFinalArmor) "${armor.displayName} (Final Shop)" else armor.displayName,
                                    color = tierColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "+${armor.bonusHp} Max HP · -$reductionPct% Incoming DMG (Hero)",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 12.sp
                                )
                                if (!isOwned && !prereqMet && prereq != null) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Locked · Buy ${prereq.displayName} first",
                                        color = Color(0xFFFBBF24),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        when {
                            isEquipped -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = tierColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Equipped", color = tierColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            isOwned -> {
                                OutlinedButton(
                                    onClick = { onEquipArmor(armor) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, tierColor)
                                ) {
                                    Text("Equip", color = tierColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            !prereqMet -> {
                                Button(
                                    onClick = {},
                                    enabled = false,
                                    colors = ButtonDefaults.buttonColors(
                                        disabledContainerColor = Color(0xFF1E293B),
                                        disabledContentColor = Color(0xFF64748B)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${armor.priceGems} Gems", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { onPurchaseArmor(armor) },
                                    enabled = canAfford,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("${armor.priceGems} Gems", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Divine Fusion: God Armor (Combine all 5 armors + 500 Gems -> +500 HP, -85% Incoming DMG)
            item {
                val god = ArmorTier.GOD
                val isOwned = progress.ownedArmorIds.contains(god.id)
                val isEquipped = progress.equippedArmorId == god.id && isOwned
                val ownedBaseCount = ArmorTier.baseTiers.count { progress.ownedArmorIds.contains(it.id) }
                val allBaseOwned = ArmorTier.hasAllBaseArmors(progress.ownedArmorIds)
                val canAfford = progress.gems >= god.priceGems
                val godColor = Color(god.colorHex)

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isEquipped -> Color(0xFF261F0F)
                            allBaseOwned || isOwned -> Color(0xFF1C170D)
                            else -> Color(0xFF10121A)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isEquipped -> godColor
                            allBaseOwned || isOwned -> Color(0x99F59E0B)
                            else -> Color(0xFF283244)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = godColor.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, godColor.copy(alpha = 0.55f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (!isOwned && !allBaseOwned) Icons.Default.Lock else Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (!isOwned && !allBaseOwned) Color(0xFF94A3B8) else godColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${god.displayName} (Divine Fusion)",
                                    color = godColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "+${god.bonusHp} Max HP · -85% Incoming DMG (Hero)",
                                    color = Color(0xFFFEF3C7),
                                    fontSize = 12.sp
                                )
                                if (!isOwned) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (allBaseOwned) {
                                            "All 5 armors owned · Combine for 500 Gems!"
                                        } else {
                                            "Combine all 5 armors ($ownedBaseCount/5) + 500 Gems"
                                        },
                                        color = Color(0xFFFBBF24),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        when {
                            isEquipped -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = godColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Equipped", color = godColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            isOwned -> {
                                OutlinedButton(
                                    onClick = { onEquipArmor(god) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, godColor)
                                ) {
                                    Text("Equip", color = godColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            !allBaseOwned -> {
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
                                    Text("$ownedBaseCount/5", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { onPurchaseArmor(god) },
                                    enabled = canAfford,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFACC15)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Combine (500)", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Nanite Armor (499 Gems -> +750 HP, -90% Incoming DMG, +100 HP repair 15s after hit)
            item {
                val nanite = ArmorTier.NANITE
                val isOwned = progress.ownedArmorIds.contains(nanite.id)
                val isEquipped = progress.equippedArmorId == nanite.id && isOwned
                val canAfford = progress.gems >= nanite.priceGems
                val naniteColor = Color(nanite.colorHex)

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEquipped) Color(0xFF0C2123) else Color(0xFF0E191E)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isEquipped) naniteColor else Color(0x732DD4BF)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = naniteColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, naniteColor.copy(alpha = 0.55f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = naniteColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${nanite.displayName} (Nano-Repair)",
                                    color = naniteColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "+${nanite.bonusHp} Max HP · -90% Incoming DMG (Hero)",
                                    color = Color(0xFFCCFBF1),
                                    fontSize = 12.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Special: Wait 15s after hit to restore +100 HP",
                                    color = Color(0xFF5EEAD4),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        when {
                            isEquipped -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = naniteColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Equipped", color = naniteColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            isOwned -> {
                                OutlinedButton(
                                    onClick = { onEquipArmor(nanite) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, naniteColor)
                                ) {
                                    Text("Equip", color = naniteColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { onPurchaseArmor(nanite) },
                                    enabled = canAfford,
                                    colors = ButtonDefaults.buttonColors(containerColor = naniteColor),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("${nanite.priceGems} Gems", color = Color(0xFF042F2E), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Ninja Class Exclusive: Shadow Armor (+1,000 HP, -50% Incoming DMG)
            item {
                val shadow = ArmorTier.SHADOW
                val isOwned = progress.ownedArmorIds.contains(shadow.id)
                val isEquipped = progress.equippedArmorId == shadow.id && isOwned
                val shadowColor = Color(shadow.colorHex)

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEquipped) Color(0xFF1A122B) else Color(0xFF111220)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isEquipped) shadowColor else Color(0x73A855F7)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = shadowColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, shadowColor.copy(alpha = 0.55f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isOwned) Icons.Default.AutoAwesome else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (isOwned) shadowColor else Color(0xFF94A3B8),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${shadow.displayName} (Ninja Class)",
                                    color = Color(0xFFE9D5FF),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "+${shadow.bonusHp} Max HP · -50% Incoming DMG (Hero)",
                                    color = Color(0xFFF3E8FF),
                                    fontSize = 12.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Special: 75% chance you turn into a shadow & can't be hit",
                                    color = Color(0xFFD8B4FE),
                                    fontSize = 11.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (isOwned) {
                                        "Unlocked via Ninja Class"
                                    } else {
                                        "Included with Ninja Class (99,999 Gems) in Class Shop"
                                    },
                                    color = Color(0xFFC084FC),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        when {
                            isEquipped -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = shadowColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Equipped", color = shadowColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            isOwned -> {
                                OutlinedButton(
                                    onClick = { onEquipArmor(shadow) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, shadowColor)
                                ) {
                                    Text("Equip", color = shadowColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = onOpenClassShop,
                                    colors = ButtonDefaults.buttonColors(containerColor = shadowColor),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Class Shop", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Imortal Armor (999,999,999,999 Gems -> +2,500 HP, -100% Incoming DMG)
            item {
                val imortal = ArmorTier.IMORTAL
                val isOwned = progress.ownedArmorIds.contains(imortal.id)
                val isEquipped = progress.equippedArmorId == imortal.id && isOwned
                val canAfford = progress.gems >= imortal.priceGems
                val imortalColor = Color(imortal.colorHex)

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEquipped) Color(0xFF0B1F2E) else Color(0xFF0C1522)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isEquipped) imortalColor else Color(0x8038BDF8)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = imortalColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, imortalColor.copy(alpha = 0.60f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = imortalColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${imortal.displayName} (Eternal Immunity)",
                                    color = Color(0xFFE0F2FE),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "+%,d Max HP · -100%% Incoming DMG (Hero)".format(imortal.bonusHp),
                                    color = Color(0xFFBAE6FD),
                                    fontSize = 12.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Special: Negates 100% of all enemy & boss damage (-0 DMG)",
                                    color = Color(0xFF7DD3FC),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        when {
                            isEquipped -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = imortalColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Equipped", color = imortalColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            isOwned -> {
                                OutlinedButton(
                                    onClick = { onEquipArmor(imortal) },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, imortalColor)
                                ) {
                                    Text("Equip", color = imortalColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { onPurchaseArmor(imortal) },
                                    enabled = canAfford,
                                    colors = ButtonDefaults.buttonColors(containerColor = imortalColor),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("%,d Gems".format(imortal.priceGems), color = Color(0xFF04121E), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
            } else {
                // No Dog Armor Card
                item {
                    val isBaseDogEquipped = progress.equippedDogArmor == null
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isBaseDogEquipped) Color(0xFF1A2232) else Color(0xFF131722)
                        ),
                        border = BorderStroke(1.dp, if (isBaseDogEquipped) Color(0xFF38BDF8) else Color(0xFF283244))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("No Dog Armor", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(Modifier.height(3.dp))
                                Text("Buy & equip companion armors separately below", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            }
                            if (isBaseDogEquipped) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Equipped", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onEquipDogArmor(null) },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Equip", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // 5 Sequential Base Dog Armor Tiers
                items(ArmorTier.baseTiers, key = { "dog-${it.id}" }) { armor ->
                    val isOwned = progress.ownedDogArmorIds.contains(armor.id)
                    val isEquipped = progress.equippedDogArmorId == armor.id && isOwned
                    val prereq = armor.previousTier
                    val prereqMet = armor.isUnlockedToBuyForDog(progress.ownedDogArmorIds)
                    val canAfford = progress.gems >= armor.priceGems
                    val tierColor = Color(armor.colorHex)
                    val reductionPct = (armor.damageReduction * 100).roundToInt()

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isEquipped -> Color(0xFF1B2332)
                                !isOwned && !prereqMet -> Color(0xFF0E1118)
                                else -> Color(0xFF131722)
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            when {
                                isEquipped -> tierColor
                                !isOwned && !prereqMet -> Color(0xFF1C2330)
                                else -> Color(0xFF283244)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = tierColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, tierColor.copy(alpha = 0.45f)),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (!isOwned && !prereqMet) Icons.Default.Lock else Icons.Default.Pets,
                                            contentDescription = null,
                                            tint = if (!isOwned && !prereqMet) Color(0xFF64748B) else tierColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Dog ${armor.displayName}",
                                        color = tierColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "+${armor.bonusHp} Dog Max HP · -$reductionPct% Companion DMG",
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 12.sp
                                    )
                                    if (!isOwned && !prereqMet && prereq != null) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Locked · Buy Dog ${prereq.displayName} first",
                                            color = Color(0xFFFBBF24),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.width(10.dp))

                            when {
                                isEquipped -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = tierColor, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Equipped", color = tierColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                isOwned -> {
                                    OutlinedButton(
                                        onClick = { onEquipDogArmor(armor) },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, tierColor)
                                    ) {
                                        Text("Equip", color = tierColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                !prereqMet -> {
                                    Button(
                                        onClick = {},
                                        enabled = false,
                                        colors = ButtonDefaults.buttonColors(
                                            disabledContainerColor = Color(0xFF1E293B),
                                            disabledContentColor = Color(0xFF64748B)
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${armor.priceGems} Gems", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { onPurchaseDogArmor(armor) },
                                        enabled = canAfford,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("${armor.priceGems} Gems", color = Color(0xFF04121E), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Special Dog Armors (God, Nanite, Shadow, Imortal)
                items(
                    listOf(ArmorTier.GOD, ArmorTier.NANITE, ArmorTier.SHADOW, ArmorTier.IMORTAL),
                    key = { "dog-special-${it.id}" }
                ) { armor ->
                    val isOwned = progress.ownedDogArmorIds.contains(armor.id)
                    val isEquipped = progress.equippedDogArmorId == armor.id && isOwned
                    val price = armor.dogPriceGems()
                    val prereqMet = armor.isUnlockedToBuyForDog(progress.ownedDogArmorIds)
                    val ownedDogBaseCount = ArmorTier.baseTiers.count { progress.ownedDogArmorIds.contains(it.id) }
                    val canAfford = progress.gems >= price
                    val tierColor = Color(armor.colorHex)
                    val reductionPct = (armor.damageReduction * 100).roundToInt()

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isEquipped) Color(0xFF152030) else Color(0xFF111622)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isEquipped) tierColor else tierColor.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = tierColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, tierColor.copy(alpha = 0.55f)),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (!isOwned && !prereqMet) Icons.Default.Lock else Icons.Default.Pets,
                                            contentDescription = null,
                                            tint = tierColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Dog ${armor.displayName}",
                                        color = tierColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "+%,d Dog Max HP · -%d%% Companion DMG".format(armor.bonusHp, reductionPct),
                                        color = Color(0xFFE2E8F0),
                                        fontSize = 12.sp
                                    )
                                    if (armor.isGodArmor && !isOwned && !prereqMet) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Combine all 5 Dog armors ($ownedDogBaseCount/5) + 500 Gems",
                                            color = Color(0xFFFBBF24),
                                            fontSize = 11.sp
                                        )
                                    } else if (armor.isShadowArmor) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Special: 75% chance companion avoids splash damage",
                                            color = Color(0xFFD8B4FE),
                                            fontSize = 11.sp
                                        )
                                    } else if (armor.isImortalArmor) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Special: Companion takes 0 damage from all attacks",
                                            color = Color(0xFF7DD3FC),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.width(10.dp))

                            when {
                                isEquipped -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = tierColor, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Equipped", color = tierColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                isOwned -> {
                                    OutlinedButton(
                                        onClick = { onEquipDogArmor(armor) },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, tierColor)
                                    ) {
                                        Text("Equip", color = tierColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                !prereqMet -> {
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
                                        Text("$ownedDogBaseCount/5", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                else -> {
                                    Button(
                                        onClick = { onPurchaseDogArmor(armor) },
                                        enabled = canAfford,
                                        colors = ButtonDefaults.buttonColors(containerColor = tierColor),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (armor.isGodArmor) "Combine (500)" else "%,d Gems".format(price),
                                            color = Color(0xFF04121E),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Companion 1: Armored War Dog (1,000 HP · 150 DMG)
            item {
                val ownsDog = progress.ownsArmoredDog
                val dogEquipped = progress.activeDogId == PlayerProgress.DOG_ID_BASE
                val canAffordDog = progress.gems >= PlayerProgress.ARMORED_DOG_COST
                val dogAccent = Color(0xFFF59E0B)

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (dogEquipped) Color(0xFF1E1A12) else Color(0xFF131722)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (dogEquipped) dogAccent else Color(0xFF283244)
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = dogAccent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, dogAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Pets,
                                        contentDescription = null,
                                        tint = dogAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Rexy · Armored War Dog",
                                    color = dogAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                val armorBonus = progress.equippedDogArmor?.bonusHp ?: 0
                                val dogArmorName = progress.equippedDogArmor?.displayName ?: "None"
                                Text(
                                    text = "${PlayerProgress.BASE_DOG_HP + armorBonus} HP · ${PlayerProgress.BASE_DOG_DAMAGE} DMG every ${"%.1f".format(PlayerProgress.PET_ATTACK_INTERVAL_SEC)}s (-45% ATK SPD) · Armor: $dogArmorName",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        if (ownsDog) {
                            OutlinedButton(
                                onClick = {
                                    onSelectDog(if (dogEquipped) null else PlayerProgress.DOG_ID_BASE)
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (dogEquipped) dogAccent else Color(0xFF475569))
                            ) {
                                Text(
                                    text = if (dogEquipped) "Active (Rest)" else "Summon",
                                    color = if (dogEquipped) dogAccent else Color(0xFFCBD5E1),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            Button(
                                onClick = onPurchaseDog,
                                enabled = canAffordDog,
                                colors = ButtonDefaults.buttonColors(containerColor = dogAccent),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${PlayerProgress.ARMORED_DOG_COST} Gems",
                                    color = Color(0xFF0F172A),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // Companion 2: Cerberous — 3-Headed Fire Dog (10,000 HP · 750 DMG)
            item {
                val ownsCerberous = progress.ownsCerberous
                val cerbEquipped = progress.activeDogId == PlayerProgress.DOG_ID_CERBEROUS
                val cerbAccent = Color(0xFFF97316)

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            cerbEquipped -> Color(0xFF2A1410)
                            ownsCerberous -> Color(0xFF1A1212)
                            else -> Color(0xFF0E1118)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        when {
                            cerbEquipped -> cerbAccent
                            ownsCerberous -> Color(0x99F97316)
                            else -> Color(0xFF1C2330)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = cerbAccent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, cerbAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (ownsCerberous) Icons.Default.AutoAwesome else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (ownsCerberous) cerbAccent else Color(0xFF64748B),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Cerberous (3-Headed Fire Dog)",
                                    color = cerbAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                val armorBonus = progress.equippedDogArmor?.bonusHp ?: 0
                                val dogArmorName = progress.equippedDogArmor?.displayName ?: "None"
                                Text(
                                    text = "${PlayerProgress.CERBEROUS_HP + armorBonus} HP · ${PlayerProgress.CERBEROUS_DAMAGE} DMG every ${"%.1f".format(PlayerProgress.PET_ATTACK_INTERVAL_SEC)}s (-45% ATK SPD) · Armor: $dogArmorName",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 12.sp
                                )
                                if (!ownsCerberous) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Locked · Defeat Marida & Cerberous in Final Boss",
                                        color = Color(0xFFFDBA74),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        if (ownsCerberous) {
                            OutlinedButton(
                                onClick = {
                                    onSelectDog(if (cerbEquipped) null else PlayerProgress.DOG_ID_CERBEROUS)
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (cerbEquipped) cerbAccent else Color(0xFF475569))
                            ) {
                                Text(
                                    text = if (cerbEquipped) "Active (Rest)" else "Summon",
                                    color = if (cerbEquipped) cerbAccent else Color(0xFFFED7AA),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        } else {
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
                                Text("Boss Reward", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Companion 3: Marida — 3-Headed Lightning Hydra (12,000 HP · 1,500 DMG)
            item {
                val ownsMarida = progress.ownsMarida
                val maridaEquipped = progress.activeDogId == PlayerProgress.DOG_ID_MARIDA
                val maridaAccent = Color(0xFF38BDF8)

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            maridaEquipped -> Color(0xFF0C2233)
                            ownsMarida -> Color(0xFF0E1826)
                            else -> Color(0xFF0E1118)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        when {
                            maridaEquipped -> maridaAccent
                            ownsMarida -> Color(0x9938BDF8)
                            else -> Color(0xFF1C2330)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = maridaAccent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, maridaAccent.copy(alpha = 0.45f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (ownsMarida) Icons.Default.AutoAwesome else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = if (ownsMarida) maridaAccent else Color(0xFF64748B),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Marida (3-Headed Lightning Hydra)",
                                    color = maridaAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                val armorBonus = progress.equippedDogArmor?.bonusHp ?: 0
                                val dogArmorName = progress.equippedDogArmor?.displayName ?: "None"
                                Text(
                                    text = "${PlayerProgress.MARIDA_COMPANION_HP + armorBonus} HP · ${PlayerProgress.MARIDA_COMPANION_DAMAGE} DMG every ${"%.1f".format(PlayerProgress.PET_ATTACK_INTERVAL_SEC)}s (-45% ATK SPD) · Armor: $dogArmorName",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 12.sp
                                )
                                if (!ownsMarida) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "Locked · Beat Shendi in God Challenge (Stage ${PlayerProgress.GOD_CHALLENGE_LEVEL_NUMBER})",
                                        color = Color(0xFF7DD3FC),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        if (ownsMarida) {
                            OutlinedButton(
                                onClick = {
                                    onSelectDog(if (maridaEquipped) null else PlayerProgress.DOG_ID_MARIDA)
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (maridaEquipped) maridaAccent else Color(0xFF475569))
                            ) {
                                Text(
                                    text = if (maridaEquipped) "Active (Rest)" else "Summon",
                                    color = if (maridaEquipped) maridaAccent else Color(0xFFBAE6FD),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        } else {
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
                                Text("Shendi Reward", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
