package com.swordslayer.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.swordSlayerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sword_slayer_progress"
)

class PlayerProgressRepository(private val context: Context) {

    private object Keys {
        val HIGHEST_UNLOCKED_LEVEL = intPreferencesKey("highest_unlocked_level")
        val GEMS_LONG = longPreferencesKey("gems_long")
        val LEGACY_GEMS = intPreferencesKey("gems")
        val SWORD_LEVEL = intPreferencesKey("sword_level")
        val SHIELD_LEVEL = intPreferencesKey("shield_level")
        val UNLOCKED_BOSS_GEMS = stringSetPreferencesKey("unlocked_boss_gems")
        val EQUIPPED_BOSS_GEM = stringPreferencesKey("equipped_boss_gem")
        val OWNED_ARMORS = stringSetPreferencesKey("owned_armors")
        val EQUIPPED_ARMOR = stringPreferencesKey("equipped_armor")
        val OWNED_DOG_ARMORS = stringSetPreferencesKey("owned_dog_armors")
        val EQUIPPED_DOG_ARMOR = stringPreferencesKey("equipped_dog_armor")
        val OWNS_ARMORED_DOG = booleanPreferencesKey("owns_armored_dog")
        val ARMORED_DOG_EQUIPPED = booleanPreferencesKey("armored_dog_equipped")
        val OWNS_KCATANA = booleanPreferencesKey("owns_kcatana")
        val KCATANA_EQUIPPED = booleanPreferencesKey("kcatana_equipped")
        val KCATANA_LEVEL = intPreferencesKey("kcatana_level")
        val OWNS_GARLNTLETS = booleanPreferencesKey("owns_garlntlets")
        val GARLNTLETS_EQUIPPED = booleanPreferencesKey("garlntlets_equipped")
        val OWNS_CERBEROUS = booleanPreferencesKey("owns_cerberous")
        val OWNS_MARIDA = booleanPreferencesKey("owns_marida")
        val EQUIPPED_DOG_ID = stringPreferencesKey("equipped_dog_id")
        val OWNED_CLASSES = stringSetPreferencesKey("owned_classes")
        val EQUIPPED_CLASS = stringPreferencesKey("equipped_class")
        val DEV_MODE_ACTIVE = booleanPreferencesKey("dev_mode_active")
        val PRE_DEV_BACKUP = stringPreferencesKey("pre_dev_backup_json")
        val QUICK_SAVE = stringPreferencesKey("quick_save_json")
        val SAVE_SLOT_1 = stringPreferencesKey("save_slot_1_json")
        val SAVE_SLOT_2 = stringPreferencesKey("save_slot_2_json")
        val SAVE_SLOT_3 = stringPreferencesKey("save_slot_3_json")
        val ACTIVE_MISSION = stringPreferencesKey("active_mission_json")
        val MISSION_COUNTS = stringPreferencesKey("mission_counts_json")
    }

    private fun readGems(prefs: Preferences): Long =
        (prefs[Keys.GEMS_LONG] ?: prefs[Keys.LEGACY_GEMS]?.toLong() ?: 22L).coerceAtLeast(0L)

    private fun readProgress(prefs: Preferences): PlayerProgress {
        val gems = readGems(prefs)
        val sword = (prefs[Keys.SWORD_LEVEL] ?: 1).coerceIn(1, PlayerProgress.MAX_GEAR_LEVEL)
        val shield = (prefs[Keys.SHIELD_LEVEL] ?: 1).coerceIn(1, PlayerProgress.MAX_GEAR_LEVEL)
        val equippedArmor = prefs[Keys.EQUIPPED_ARMOR]
        val ownsDog = prefs[Keys.OWNS_ARMORED_DOG] ?: false
        val ownsCerberous = prefs[Keys.OWNS_CERBEROUS] ?: false
        val ownsMarida = prefs[Keys.OWNS_MARIDA] ?: false
        val rawDogId = prefs[Keys.EQUIPPED_DOG_ID]
        val legacyDogEquipped = prefs[Keys.ARMORED_DOG_EQUIPPED] ?: false
        val resolvedDogId = when {
            rawDogId == PlayerProgress.DOG_ID_MARIDA && ownsMarida -> PlayerProgress.DOG_ID_MARIDA
            rawDogId == PlayerProgress.DOG_ID_CERBEROUS && ownsCerberous -> PlayerProgress.DOG_ID_CERBEROUS
            rawDogId == PlayerProgress.DOG_ID_BASE && ownsDog -> PlayerProgress.DOG_ID_BASE
            rawDogId == null && legacyDogEquipped && ownsDog -> PlayerProgress.DOG_ID_BASE
            else -> null
        }
        val ownsGarlntlets = prefs[Keys.OWNS_GARLNTLETS] ?: false
        val garlntletsEquipped = ownsGarlntlets && (prefs[Keys.GARLNTLETS_EQUIPPED] ?: false)
        val ownsKcatana = prefs[Keys.OWNS_KCATANA] ?: false
        val kcatanaEquipped = !garlntletsEquipped && ownsKcatana && (prefs[Keys.KCATANA_EQUIPPED] ?: false)
        val kcatanaLevel = (prefs[Keys.KCATANA_LEVEL] ?: 1).coerceIn(1, PlayerProgress.MAX_KCATANA_LEVEL)
        val isDev = prefs[Keys.DEV_MODE_ACTIVE] ?: (
            gems == PlayerProgress.DEV_MODE_GEMS &&
                sword >= PlayerProgress.MAX_GEAR_LEVEL &&
                shield >= PlayerProgress.MAX_GEAR_LEVEL &&
                (equippedArmor == ArmorTier.IMORTAL.id || equippedArmor == ArmorTier.GOD.id)
            )
        val ownedClasses = prefs[Keys.OWNED_CLASSES] ?: emptySet()
        val rawEquippedClass = prefs[Keys.EQUIPPED_CLASS]
        val resolvedEquippedClass = rawEquippedClass?.takeIf { ownedClasses.contains(it) }
        return PlayerProgress(
            highestUnlockedLevel = (prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1).coerceIn(1, PlayerProgress.CAMPAIGN_LEVEL_COUNT),
            gems = gems,
            swordLevel = sword,
            shieldLevel = shield,
            unlockedBossGemIds = prefs[Keys.UNLOCKED_BOSS_GEMS] ?: emptySet(),
            equippedBossGemId = prefs[Keys.EQUIPPED_BOSS_GEM],
            ownedArmorIds = prefs[Keys.OWNED_ARMORS] ?: emptySet(),
            equippedArmorId = equippedArmor,
            ownedDogArmorIds = prefs[Keys.OWNED_DOG_ARMORS] ?: emptySet(),
            equippedDogArmorId = prefs[Keys.EQUIPPED_DOG_ARMOR],
            ownsArmoredDog = ownsDog,
            armoredDogEquipped = resolvedDogId != null,
            ownsKcatana = ownsKcatana,
            kcatanaEquipped = kcatanaEquipped,
            kcatanaLevel = kcatanaLevel,
            ownsGarlntlets = ownsGarlntlets,
            garlntletsEquipped = garlntletsEquipped,
            ownsCerberous = ownsCerberous,
            ownsMarida = ownsMarida,
            equippedDogId = resolvedDogId,
            ownedClassIds = ownedClasses,
            equippedClassId = resolvedEquippedClass,
            devModeActive = isDev
        )
    }

    private fun slotKey(slotIndex: Int) = when (slotIndex) {
        0 -> Keys.SAVE_SLOT_1
        1 -> Keys.SAVE_SLOT_2
        else -> Keys.SAVE_SLOT_3
    }

    val progressFlow: Flow<PlayerProgress> = context.swordSlayerDataStore.data.map { prefs ->
        readProgress(prefs)
    }

    val quickSaveFlow: Flow<SaveSlotData?> = context.swordSlayerDataStore.data.map { prefs ->
        prefs[Keys.QUICK_SAVE]?.let(::decodeSaveSlot)
    }

    val saveSlotsFlow: Flow<List<SaveSlotData?>> = context.swordSlayerDataStore.data.map { prefs ->
        listOf(
            prefs[Keys.SAVE_SLOT_1]?.let(::decodeSaveSlot),
            prefs[Keys.SAVE_SLOT_2]?.let(::decodeSaveSlot),
            prefs[Keys.SAVE_SLOT_3]?.let(::decodeSaveSlot)
        )
    }

    val activeMissionFlow: Flow<ActiveMissionState?> = context.swordSlayerDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_MISSION]?.let(::decodeActiveMission)
    }

    val missionCountsFlow: Flow<Map<String, Int>> = context.swordSlayerDataStore.data.map { prefs ->
        prefs[Keys.MISSION_COUNTS]?.let(::decodeMissionCounts) ?: emptyMap()
    }

    suspend fun saveActiveMission(mission: ActiveMissionState?) {
        context.swordSlayerDataStore.edit { prefs ->
            if (mission == null) {
                prefs.remove(Keys.ACTIVE_MISSION)
            } else {
                prefs[Keys.ACTIVE_MISSION] = encodeActiveMission(mission)
            }
        }
    }

    suspend fun saveMissionCompletions(counts: Map<String, Int>) {
        context.swordSlayerDataStore.edit { prefs ->
            val obj = JSONObject()
            counts.forEach { (k, v) -> obj.put(k, v) }
            prefs[Keys.MISSION_COUNTS] = obj.toString()
        }
    }

    suspend fun recordLevelCleared(
        clearedLevel: Int,
        gemsEarned: Long,
        unlockedGem: BossGem?,
        isMissionLevel: Boolean = false
    ) {
        context.swordSlayerDataStore.edit { prefs ->
            val currentHighest = prefs[Keys.HIGHEST_UNLOCKED_LEVEL] ?: 1
            if (!isMissionLevel && clearedLevel < PlayerProgress.CAMPAIGN_LEVEL_COUNT) {
                val nextUnlocked = (clearedLevel + 1).coerceAtMost(PlayerProgress.CAMPAIGN_LEVEL_COUNT)
                if (nextUnlocked > currentHighest) {
                    prefs[Keys.HIGHEST_UNLOCKED_LEVEL] = nextUnlocked
                }
            }
            val currentGems = readGems(prefs)
            prefs[Keys.GEMS_LONG] = currentGems + gemsEarned

            if (unlockedGem != null) {
                val existing = prefs[Keys.UNLOCKED_BOSS_GEMS] ?: emptySet()
                prefs[Keys.UNLOCKED_BOSS_GEMS] = existing + unlockedGem.id
                if (prefs[Keys.EQUIPPED_BOSS_GEM] == null) {
                    prefs[Keys.EQUIPPED_BOSS_GEM] = unlockedGem.id
                }
            }

            if (clearedLevel == PlayerProgress.FINAL_BOSS_LEVEL_NUMBER) {
                prefs[Keys.OWNS_CERBEROUS] = true
                prefs[Keys.EQUIPPED_DOG_ID] = PlayerProgress.DOG_ID_CERBEROUS
                prefs[Keys.ARMORED_DOG_EQUIPPED] = true
            }
            if (clearedLevel == PlayerProgress.GOD_CHALLENGE_LEVEL_NUMBER) {
                prefs[Keys.OWNS_MARIDA] = true
                prefs[Keys.EQUIPPED_DOG_ID] = PlayerProgress.DOG_ID_MARIDA
                prefs[Keys.ARMORED_DOG_EQUIPPED] = true
            }
        }
    }

    suspend fun addGems(amount: Long) {
        if (amount <= 0L) return
        context.swordSlayerDataStore.edit { prefs ->
            val current = readGems(prefs)
            prefs[Keys.GEMS_LONG] = current + amount
        }
    }

    suspend fun spendGems(amount: Int): Boolean {
        if (amount <= 0) return true
        var success = false
        context.swordSlayerDataStore.edit { prefs ->
            val current = readGems(prefs)
            if (current >= amount.toLong()) {
                prefs[Keys.GEMS_LONG] = current - amount.toLong()
                success = true
            }
        }
        return success
    }

    suspend fun upgradeSword(cost: Int): Boolean {
        var success = false
        context.swordSlayerDataStore.edit { prefs ->
            val currentGems = readGems(prefs)
            val currentLevel = prefs[Keys.SWORD_LEVEL] ?: 1
            if (currentLevel < PlayerProgress.MAX_GEAR_LEVEL && currentGems >= cost.toLong()) {
                prefs[Keys.GEMS_LONG] = currentGems - cost.toLong()
                prefs[Keys.SWORD_LEVEL] = (currentLevel + 1).coerceAtMost(PlayerProgress.MAX_GEAR_LEVEL)
                success = true
            }
        }
        return success
    }

    suspend fun upgradeShield(cost: Int): Boolean {
        var success = false
        context.swordSlayerDataStore.edit { prefs ->
            val currentGems = readGems(prefs)
            val currentLevel = prefs[Keys.SHIELD_LEVEL] ?: 1
            if (currentLevel < PlayerProgress.MAX_GEAR_LEVEL && currentGems >= cost.toLong()) {
                prefs[Keys.GEMS_LONG] = currentGems - cost.toLong()
                prefs[Keys.SHIELD_LEVEL] = (currentLevel + 1).coerceAtMost(PlayerProgress.MAX_GEAR_LEVEL)
                success = true
            }
        }
        return success
    }

    suspend fun equipBossGem(gemId: String?) {
        context.swordSlayerDataStore.edit { prefs ->
            if (gemId == null) {
                prefs.remove(Keys.EQUIPPED_BOSS_GEM)
            } else {
                val unlocked = prefs[Keys.UNLOCKED_BOSS_GEMS] ?: emptySet()
                if (unlocked.contains(gemId)) {
                    prefs[Keys.EQUIPPED_BOSS_GEM] = gemId
                }
            }
        }
    }

    suspend fun purchaseArmor(armor: ArmorTier): Boolean {
        var success = false
        context.swordSlayerDataStore.edit { prefs ->
            val owned = prefs[Keys.OWNED_ARMORS] ?: emptySet()
            if (owned.contains(armor.id)) {
                prefs[Keys.EQUIPPED_ARMOR] = armor.id
                success = true
                return@edit
            }
            if (!armor.isUnlockedToBuy(owned)) {
                return@edit
            }
            val currentGems = readGems(prefs)
            if (currentGems >= armor.priceGems.toLong()) {
                prefs[Keys.GEMS_LONG] = currentGems - armor.priceGems.toLong()
                prefs[Keys.OWNED_ARMORS] = owned + armor.id
                prefs[Keys.EQUIPPED_ARMOR] = armor.id
                success = true
            }
        }
        return success
    }

    suspend fun equipArmor(armorId: String?) {
        context.swordSlayerDataStore.edit { prefs ->
            if (armorId == null) {
                prefs.remove(Keys.EQUIPPED_ARMOR)
            } else {
                val owned = prefs[Keys.OWNED_ARMORS] ?: emptySet()
                if (owned.contains(armorId)) {
                    prefs[Keys.EQUIPPED_ARMOR] = armorId
                }
            }
        }
    }

    suspend fun purchaseDogArmor(armor: ArmorTier): Boolean {
        var success = false
        context.swordSlayerDataStore.edit { prefs ->
            val owned = prefs[Keys.OWNED_DOG_ARMORS] ?: emptySet()
            if (owned.contains(armor.id)) {
                prefs[Keys.EQUIPPED_DOG_ARMOR] = armor.id
                success = true
                return@edit
            }
            if (!armor.isUnlockedToBuyForDog(owned)) {
                return@edit
            }
            val price = armor.dogPriceGems()
            val currentGems = readGems(prefs)
            if (currentGems >= price) {
                prefs[Keys.GEMS_LONG] = currentGems - price
                prefs[Keys.OWNED_DOG_ARMORS] = owned + armor.id
                prefs[Keys.EQUIPPED_DOG_ARMOR] = armor.id
                success = true
            }
        }
        return success
    }

    suspend fun equipDogArmor(armorId: String?) {
        context.swordSlayerDataStore.edit { prefs ->
            if (armorId == null) {
                prefs.remove(Keys.EQUIPPED_DOG_ARMOR)
            } else {
                val owned = prefs[Keys.OWNED_DOG_ARMORS] ?: emptySet()
                if (owned.contains(armorId)) {
                    prefs[Keys.EQUIPPED_DOG_ARMOR] = armorId
                }
            }
        }
    }

    suspend fun purchaseHeroClass(heroClass: HeroClass): Boolean {
        var success = false
        context.swordSlayerDataStore.edit { prefs ->
            val ownedClasses = prefs[Keys.OWNED_CLASSES] ?: emptySet()
            val ownedArmors = prefs[Keys.OWNED_ARMORS] ?: emptySet()
            val curKcatanaLv = (prefs[Keys.KCATANA_LEVEL] ?: 1).coerceIn(1, PlayerProgress.MAX_KCATANA_LEVEL)
            if (ownedClasses.contains(heroClass.id)) {
                prefs[Keys.EQUIPPED_CLASS] = heroClass.id
                prefs[Keys.OWNED_ARMORS] = ownedArmors + heroClass.armorTier.id
                prefs[Keys.EQUIPPED_ARMOR] = heroClass.armorTier.id
                prefs[Keys.OWNS_KCATANA] = true
                prefs[Keys.KCATANA_EQUIPPED] = true
                prefs[Keys.GARLNTLETS_EQUIPPED] = false
                prefs[Keys.KCATANA_LEVEL] = maxOf(curKcatanaLv, heroClass.kcatanaLevel)
                success = true
                return@edit
            }
            val currentGems = readGems(prefs)
            if (currentGems >= heroClass.priceGems.toLong()) {
                prefs[Keys.GEMS_LONG] = currentGems - heroClass.priceGems.toLong()
                prefs[Keys.OWNED_CLASSES] = ownedClasses + heroClass.id
                prefs[Keys.EQUIPPED_CLASS] = heroClass.id
                prefs[Keys.OWNED_ARMORS] = ownedArmors + heroClass.armorTier.id
                prefs[Keys.EQUIPPED_ARMOR] = heroClass.armorTier.id
                prefs[Keys.OWNS_KCATANA] = true
                prefs[Keys.KCATANA_EQUIPPED] = true
                prefs[Keys.GARLNTLETS_EQUIPPED] = false
                prefs[Keys.KCATANA_LEVEL] = maxOf(curKcatanaLv, heroClass.kcatanaLevel)
                success = true
            }
        }
        return success
    }

    suspend fun equipHeroClass(heroClass: HeroClass) {
        context.swordSlayerDataStore.edit { prefs ->
            val ownedClasses = prefs[Keys.OWNED_CLASSES] ?: emptySet()
            if (!ownedClasses.contains(heroClass.id)) return@edit
            val ownedArmors = prefs[Keys.OWNED_ARMORS] ?: emptySet()
            val curKcatanaLv = (prefs[Keys.KCATANA_LEVEL] ?: 1).coerceIn(1, PlayerProgress.MAX_KCATANA_LEVEL)
            prefs[Keys.EQUIPPED_CLASS] = heroClass.id
            prefs[Keys.OWNED_ARMORS] = ownedArmors + heroClass.armorTier.id
            prefs[Keys.EQUIPPED_ARMOR] = heroClass.armorTier.id
            prefs[Keys.OWNS_KCATANA] = true
            prefs[Keys.KCATANA_EQUIPPED] = true
            prefs[Keys.GARLNTLETS_EQUIPPED] = false
            prefs[Keys.KCATANA_LEVEL] = maxOf(curKcatanaLv, heroClass.kcatanaLevel)
        }
    }

    suspend fun purchaseKcatana(): Boolean {
        var success = false
        context.swordSlayerDataStore.edit { prefs ->
            val alreadyOwned = prefs[Keys.OWNS_KCATANA] ?: false
            if (alreadyOwned) {
                prefs[Keys.KCATANA_EQUIPPED] = true
                prefs[Keys.GARLNTLETS_EQUIPPED] = false
                success = true
                return@edit
            }
            val swordLv = prefs[Keys.SWORD_LEVEL] ?: 1
            if (swordLv < PlayerProgress.MAX_GEAR_LEVEL) return@edit
            val currentGems = readGems(prefs)
            if (currentGems >= PlayerProgress.KCATANA_COST.toLong()) {
                prefs[Keys.GEMS_LONG] = currentGems - PlayerProgress.KCATANA_COST.toLong()
                prefs[Keys.OWNS_KCATANA] = true
                prefs[Keys.KCATANA_EQUIPPED] = true
                prefs[Keys.GARLNTLETS_EQUIPPED] = false
                prefs[Keys.KCATANA_LEVEL] = 1
                success = true
            }
        }
        return success
    }

    suspend fun upgradeKcatana(): Int? {
        var nextLevelResult: Int? = null
        context.swordSlayerDataStore.edit { prefs ->
            val owns = prefs[Keys.OWNS_KCATANA] ?: false
            if (!owns) return@edit
            val curLevel = (prefs[Keys.KCATANA_LEVEL] ?: 1).coerceIn(1, PlayerProgress.MAX_KCATANA_LEVEL)
            if (curLevel >= PlayerProgress.MAX_KCATANA_LEVEL) return@edit
            val cost = PlayerProgress.kcatanaUpgradeCostForLevel(curLevel) ?: return@edit
            val currentGems = readGems(prefs)
            if (currentGems >= cost.toLong()) {
                val nextLevel = curLevel + 1
                prefs[Keys.GEMS_LONG] = currentGems - cost.toLong()
                prefs[Keys.KCATANA_LEVEL] = nextLevel
                nextLevelResult = nextLevel
            }
        }
        return nextLevelResult
    }

    suspend fun setKcatanaEquipped(equipped: Boolean) {
        context.swordSlayerDataStore.edit { prefs ->
            val owns = prefs[Keys.OWNS_KCATANA] ?: false
            if (owns) {
                prefs[Keys.KCATANA_EQUIPPED] = equipped
                if (equipped) {
                    prefs[Keys.GARLNTLETS_EQUIPPED] = false
                }
            }
        }
    }

    suspend fun purchaseGarlntlets(): Boolean {
        var success = false
        context.swordSlayerDataStore.edit { prefs ->
            val alreadyOwned = prefs[Keys.OWNS_GARLNTLETS] ?: false
            if (alreadyOwned) {
                prefs[Keys.GARLNTLETS_EQUIPPED] = true
                prefs[Keys.KCATANA_EQUIPPED] = false
                success = true
                return@edit
            }
            val currentGems = readGems(prefs)
            if (currentGems >= PlayerProgress.GARLNTLETS_COST) {
                prefs[Keys.GEMS_LONG] = currentGems - PlayerProgress.GARLNTLETS_COST
                prefs[Keys.OWNS_GARLNTLETS] = true
                prefs[Keys.GARLNTLETS_EQUIPPED] = true
                prefs[Keys.KCATANA_EQUIPPED] = false
                success = true
            }
        }
        return success
    }

    suspend fun setGarlntletsEquipped(equipped: Boolean) {
        context.swordSlayerDataStore.edit { prefs ->
            val owns = prefs[Keys.OWNS_GARLNTLETS] ?: false
            if (owns) {
                prefs[Keys.GARLNTLETS_EQUIPPED] = equipped
                if (equipped) {
                    prefs[Keys.KCATANA_EQUIPPED] = false
                }
            }
        }
    }

    suspend fun purchaseArmoredDog(): Boolean {
        var success = false
        context.swordSlayerDataStore.edit { prefs ->
            val alreadyOwned = prefs[Keys.OWNS_ARMORED_DOG] ?: false
            if (alreadyOwned) {
                prefs[Keys.EQUIPPED_DOG_ID] = PlayerProgress.DOG_ID_BASE
                prefs[Keys.ARMORED_DOG_EQUIPPED] = true
                success = true
                return@edit
            }
            val currentGems = readGems(prefs)
            if (currentGems >= PlayerProgress.ARMORED_DOG_COST.toLong()) {
                prefs[Keys.GEMS_LONG] = currentGems - PlayerProgress.ARMORED_DOG_COST.toLong()
                prefs[Keys.OWNS_ARMORED_DOG] = true
                prefs[Keys.EQUIPPED_DOG_ID] = PlayerProgress.DOG_ID_BASE
                prefs[Keys.ARMORED_DOG_EQUIPPED] = true
                success = true
            }
        }
        return success
    }

    suspend fun selectDog(dogId: String?) {
        context.swordSlayerDataStore.edit { prefs ->
            when (dogId) {
                PlayerProgress.DOG_ID_MARIDA -> {
                    if (prefs[Keys.OWNS_MARIDA] == true) {
                        prefs[Keys.EQUIPPED_DOG_ID] = PlayerProgress.DOG_ID_MARIDA
                        prefs[Keys.ARMORED_DOG_EQUIPPED] = true
                    }
                }
                PlayerProgress.DOG_ID_CERBEROUS -> {
                    if (prefs[Keys.OWNS_CERBEROUS] == true) {
                        prefs[Keys.EQUIPPED_DOG_ID] = PlayerProgress.DOG_ID_CERBEROUS
                        prefs[Keys.ARMORED_DOG_EQUIPPED] = true
                    }
                }
                PlayerProgress.DOG_ID_BASE -> {
                    if (prefs[Keys.OWNS_ARMORED_DOG] == true) {
                        prefs[Keys.EQUIPPED_DOG_ID] = PlayerProgress.DOG_ID_BASE
                        prefs[Keys.ARMORED_DOG_EQUIPPED] = true
                    }
                }
                else -> {
                    prefs.remove(Keys.EQUIPPED_DOG_ID)
                    prefs[Keys.ARMORED_DOG_EQUIPPED] = false
                }
            }
        }
    }

    suspend fun saveQuick(progress: PlayerProgress, activeRun: ActiveRunSnapshot?) {
        val data = SaveSlotData(
            slotId = "quicksave",
            name = "Quick Save",
            savedAtMillis = System.currentTimeMillis(),
            progress = progress,
            activeRun = activeRun
        )
        context.swordSlayerDataStore.edit { prefs ->
            prefs[Keys.QUICK_SAVE] = encodeSaveSlot(data)
        }
    }

    suspend fun saveToSlot(slotIndex: Int, progress: PlayerProgress, activeRun: ActiveRunSnapshot?) {
        val idx = slotIndex.coerceIn(0, 2)
        val data = SaveSlotData(
            slotId = "slot_${idx + 1}",
            name = "Save Slot ${idx + 1}",
            savedAtMillis = System.currentTimeMillis(),
            progress = progress,
            activeRun = activeRun
        )
        context.swordSlayerDataStore.edit { prefs ->
            prefs[slotKey(idx)] = encodeSaveSlot(data)
        }
    }

    suspend fun deleteSlot(slotIndex: Int) {
        val idx = slotIndex.coerceIn(0, 2)
        context.swordSlayerDataStore.edit { prefs ->
            prefs.remove(slotKey(idx))
        }
    }

    suspend fun applyLoadedProgress(progress: PlayerProgress) {
        context.swordSlayerDataStore.edit { prefs ->
            prefs[Keys.HIGHEST_UNLOCKED_LEVEL] = progress.highestUnlockedLevel.coerceIn(1, PlayerProgress.CAMPAIGN_LEVEL_COUNT)
            prefs[Keys.GEMS_LONG] = progress.gems.coerceAtLeast(0L)
            prefs[Keys.SWORD_LEVEL] = progress.swordLevel.coerceIn(1, PlayerProgress.MAX_GEAR_LEVEL)
            prefs[Keys.SHIELD_LEVEL] = progress.shieldLevel.coerceIn(1, PlayerProgress.MAX_GEAR_LEVEL)
            prefs[Keys.UNLOCKED_BOSS_GEMS] = progress.unlockedBossGemIds
            if (progress.equippedBossGemId != null) {
                prefs[Keys.EQUIPPED_BOSS_GEM] = progress.equippedBossGemId
            } else {
                prefs.remove(Keys.EQUIPPED_BOSS_GEM)
            }
            prefs[Keys.OWNED_ARMORS] = progress.ownedArmorIds
            if (progress.equippedArmorId != null) {
                prefs[Keys.EQUIPPED_ARMOR] = progress.equippedArmorId
            } else {
                prefs.remove(Keys.EQUIPPED_ARMOR)
            }
            prefs[Keys.OWNED_DOG_ARMORS] = progress.ownedDogArmorIds
            if (progress.equippedDogArmorId != null) {
                prefs[Keys.EQUIPPED_DOG_ARMOR] = progress.equippedDogArmorId
            } else {
                prefs.remove(Keys.EQUIPPED_DOG_ARMOR)
            }
            prefs[Keys.OWNS_ARMORED_DOG] = progress.ownsArmoredDog
            prefs[Keys.OWNS_CERBEROUS] = progress.ownsCerberous
            prefs[Keys.OWNS_MARIDA] = progress.ownsMarida
            val resolvedDog = progress.activeDogId
            if (resolvedDog != null) {
                prefs[Keys.EQUIPPED_DOG_ID] = resolvedDog
                prefs[Keys.ARMORED_DOG_EQUIPPED] = true
            } else {
                prefs.remove(Keys.EQUIPPED_DOG_ID)
                prefs[Keys.ARMORED_DOG_EQUIPPED] = false
            }
            prefs[Keys.OWNS_KCATANA] = progress.ownsKcatana
            prefs[Keys.KCATANA_EQUIPPED] = progress.isKcatanaActive
            prefs[Keys.KCATANA_LEVEL] = progress.effectiveKcatanaLevel
            prefs[Keys.OWNS_GARLNTLETS] = progress.ownsGarlntlets
            prefs[Keys.GARLNTLETS_EQUIPPED] = progress.isGarlntletsActive
            prefs[Keys.OWNED_CLASSES] = progress.ownedClassIds
            if (progress.equippedClassId != null && progress.ownedClassIds.contains(progress.equippedClassId)) {
                prefs[Keys.EQUIPPED_CLASS] = progress.equippedClassId
            } else {
                prefs.remove(Keys.EQUIPPED_CLASS)
            }
            prefs[Keys.DEV_MODE_ACTIVE] = progress.devModeActive
        }
    }

    suspend fun activateDevMode() {
        context.swordSlayerDataStore.edit { prefs ->
            val alreadyDev = prefs[Keys.DEV_MODE_ACTIVE] ?: false
            if (!alreadyDev) {
                prefs[Keys.PRE_DEV_BACKUP] = encodeProgressJson(readProgress(prefs)).toString()
            }
            prefs[Keys.DEV_MODE_ACTIVE] = true
            prefs[Keys.SWORD_LEVEL] = PlayerProgress.MAX_GEAR_LEVEL
            prefs[Keys.SHIELD_LEVEL] = PlayerProgress.MAX_GEAR_LEVEL
            prefs[Keys.OWNS_KCATANA] = true
            prefs[Keys.KCATANA_EQUIPPED] = true
            prefs[Keys.KCATANA_LEVEL] = PlayerProgress.MAX_KCATANA_LEVEL
            prefs[Keys.OWNS_GARLNTLETS] = true
            prefs[Keys.GARLNTLETS_EQUIPPED] = false
            prefs[Keys.OWNS_ARMORED_DOG] = true
            prefs[Keys.OWNS_CERBEROUS] = true
            prefs[Keys.OWNS_MARIDA] = true
            prefs[Keys.EQUIPPED_DOG_ID] = PlayerProgress.DOG_ID_CERBEROUS
            prefs[Keys.ARMORED_DOG_EQUIPPED] = true
            val allArmorIds = ArmorTier.values().map { it.id }.toSet()
            prefs[Keys.OWNED_ARMORS] = allArmorIds
            prefs[Keys.EQUIPPED_ARMOR] = ArmorTier.IMORTAL.id
            prefs[Keys.OWNED_DOG_ARMORS] = allArmorIds
            prefs[Keys.EQUIPPED_DOG_ARMOR] = ArmorTier.IMORTAL.id
            prefs[Keys.OWNED_CLASSES] = HeroClass.values().map { it.id }.toSet()
            prefs[Keys.GEMS_LONG] = PlayerProgress.DEV_MODE_GEMS
        }
    }

    suspend fun deactivateDevMode(): PlayerProgress {
        var restored = PlayerProgress()
        context.swordSlayerDataStore.edit { prefs ->
            val current = readProgress(prefs)
            prefs.remove(Keys.PRE_DEV_BACKUP)
            prefs[Keys.DEV_MODE_ACTIVE] = false

            restored = current.copy(
                highestUnlockedLevel = 1,
                gems = PlayerProgress.DEV_MODE_EXIT_GEMS,
                swordLevel = 1,
                shieldLevel = 1,
                ownsKcatana = false,
                kcatanaEquipped = false,
                kcatanaLevel = 1,
                ownsGarlntlets = false,
                garlntletsEquipped = false,
                ownsArmoredDog = false,
                ownsCerberous = false,
                ownsMarida = false,
                equippedDogId = null,
                armoredDogEquipped = false,
                ownedArmorIds = emptySet(),
                equippedArmorId = null,
                ownedDogArmorIds = emptySet(),
                equippedDogArmorId = null,
                ownedClassIds = emptySet(),
                equippedClassId = null,
                devModeActive = false
            )

            prefs[Keys.HIGHEST_UNLOCKED_LEVEL] = 1
            prefs[Keys.GEMS_LONG] = PlayerProgress.DEV_MODE_EXIT_GEMS
            prefs[Keys.SWORD_LEVEL] = 1
            prefs[Keys.SHIELD_LEVEL] = 1
            prefs[Keys.OWNS_KCATANA] = false
            prefs[Keys.KCATANA_EQUIPPED] = false
            prefs[Keys.KCATANA_LEVEL] = 1
            prefs[Keys.OWNS_GARLNTLETS] = false
            prefs[Keys.GARLNTLETS_EQUIPPED] = false
            prefs[Keys.OWNS_ARMORED_DOG] = false
            prefs[Keys.OWNS_CERBEROUS] = false
            prefs[Keys.OWNS_MARIDA] = false
            prefs.remove(Keys.EQUIPPED_DOG_ID)
            prefs[Keys.ARMORED_DOG_EQUIPPED] = false
            prefs[Keys.OWNED_ARMORS] = emptySet()
            prefs.remove(Keys.EQUIPPED_ARMOR)
            prefs[Keys.OWNED_DOG_ARMORS] = emptySet()
            prefs.remove(Keys.EQUIPPED_DOG_ARMOR)
            prefs[Keys.OWNED_CLASSES] = emptySet()
            prefs.remove(Keys.EQUIPPED_CLASS)
        }
        return restored
    }

    private fun encodeProgressJson(progress: PlayerProgress): JSONObject {
        val p = JSONObject()
        p.put("highestUnlockedLevel", progress.highestUnlockedLevel)
        p.put("gems", progress.gems)
        p.put("swordLevel", progress.swordLevel)
        p.put("shieldLevel", progress.shieldLevel)
        p.put("unlockedBossGemIds", JSONArray(progress.unlockedBossGemIds.toList()))
        p.put("equippedBossGemId", progress.equippedBossGemId ?: JSONObject.NULL)
        p.put("ownedArmorIds", JSONArray(progress.ownedArmorIds.toList()))
        p.put("equippedArmorId", progress.equippedArmorId ?: JSONObject.NULL)
        p.put("ownedDogArmorIds", JSONArray(progress.ownedDogArmorIds.toList()))
        p.put("equippedDogArmorId", progress.equippedDogArmorId ?: JSONObject.NULL)
        p.put("ownsArmoredDog", progress.ownsArmoredDog)
        p.put("armoredDogEquipped", progress.hasActiveDog)
        p.put("ownsKcatana", progress.ownsKcatana)
        p.put("kcatanaEquipped", progress.isKcatanaActive)
        p.put("kcatanaLevel", progress.effectiveKcatanaLevel)
        p.put("ownsGarlntlets", progress.ownsGarlntlets)
        p.put("garlntletsEquipped", progress.isGarlntletsActive)
        p.put("ownsCerberous", progress.ownsCerberous)
        p.put("ownsMarida", progress.ownsMarida)
        p.put("equippedDogId", progress.activeDogId ?: JSONObject.NULL)
        p.put("ownedClassIds", JSONArray(progress.ownedClassIds.toList()))
        p.put("equippedClassId", progress.equippedClassId ?: JSONObject.NULL)
        p.put("devModeActive", progress.devModeActive)
        return p
    }

    private fun decodeProgressJson(pObj: JSONObject): PlayerProgress {
        val unlockedGems = mutableSetOf<String>()
        val unlockedArr = pObj.optJSONArray("unlockedBossGemIds")
        if (unlockedArr != null) {
            for (i in 0 until unlockedArr.length()) unlockedGems.add(unlockedArr.getString(i))
        }
        val ownedArmors = mutableSetOf<String>()
        val armorsArr = pObj.optJSONArray("ownedArmorIds")
        if (armorsArr != null) {
            for (i in 0 until armorsArr.length()) ownedArmors.add(armorsArr.getString(i))
        }
        val ownedDogArmors = mutableSetOf<String>()
        val dogArmorsArr = pObj.optJSONArray("ownedDogArmorIds")
        if (dogArmorsArr != null) {
            for (i in 0 until dogArmorsArr.length()) ownedDogArmors.add(dogArmorsArr.getString(i))
        }
        val ownedClasses = mutableSetOf<String>()
        val classesArr = pObj.optJSONArray("ownedClassIds")
        if (classesArr != null) {
            for (i in 0 until classesArr.length()) ownedClasses.add(classesArr.getString(i))
        }
        val gems = pObj.optLong("gems", 22L).coerceAtLeast(0L)
        val sword = pObj.optInt("swordLevel", 1).coerceIn(1, PlayerProgress.MAX_GEAR_LEVEL)
        val shield = pObj.optInt("shieldLevel", 1).coerceIn(1, PlayerProgress.MAX_GEAR_LEVEL)
        val equippedArmor = pObj.optString("equippedArmorId", "").takeIf { it.isNotEmpty() && it != "null" }
        val equippedDogArmor = pObj.optString("equippedDogArmorId", "").takeIf { it.isNotEmpty() && it != "null" }
        val rawEquippedClass = pObj.optString("equippedClassId", "").takeIf { it.isNotEmpty() && it != "null" }
        val resolvedEquippedClass = rawEquippedClass?.takeIf { ownedClasses.contains(it) }
        val ownsDog = pObj.optBoolean("ownsArmoredDog", false)
        val ownsCerberous = pObj.optBoolean("ownsCerberous", false)
        val ownsMarida = pObj.optBoolean("ownsMarida", false)
        val rawDogId = pObj.optString("equippedDogId", "").takeIf { it.isNotEmpty() && it != "null" }
        val legacyDogEquipped = pObj.optBoolean("armoredDogEquipped", false)
        val resolvedDogId = when {
            rawDogId == PlayerProgress.DOG_ID_MARIDA && ownsMarida -> PlayerProgress.DOG_ID_MARIDA
            rawDogId == PlayerProgress.DOG_ID_CERBEROUS && ownsCerberous -> PlayerProgress.DOG_ID_CERBEROUS
            rawDogId == PlayerProgress.DOG_ID_BASE && ownsDog -> PlayerProgress.DOG_ID_BASE
            rawDogId == null && legacyDogEquipped && ownsDog -> PlayerProgress.DOG_ID_BASE
            else -> null
        }
        val ownsGarlntlets = pObj.optBoolean("ownsGarlntlets", false)
        val garlntletsEquipped = ownsGarlntlets && pObj.optBoolean("garlntletsEquipped", false)
        val ownsKcatana = pObj.optBoolean("ownsKcatana", false)
        val kcatanaEquipped = !garlntletsEquipped && ownsKcatana && pObj.optBoolean("kcatanaEquipped", false)
        val kcatanaLevel = pObj.optInt("kcatanaLevel", 1).coerceIn(1, PlayerProgress.MAX_KCATANA_LEVEL)
        val isDev = if (pObj.has("devModeActive")) {
            pObj.optBoolean("devModeActive", false)
        } else {
            gems == PlayerProgress.DEV_MODE_GEMS &&
                sword >= PlayerProgress.MAX_GEAR_LEVEL &&
                shield >= PlayerProgress.MAX_GEAR_LEVEL &&
                (equippedArmor == ArmorTier.IMORTAL.id || equippedArmor == ArmorTier.GOD.id)
        }
        return PlayerProgress(
            highestUnlockedLevel = pObj.optInt("highestUnlockedLevel", 1).coerceIn(1, PlayerProgress.CAMPAIGN_LEVEL_COUNT),
            gems = gems,
            swordLevel = sword,
            shieldLevel = shield,
            unlockedBossGemIds = unlockedGems,
            equippedBossGemId = pObj.optString("equippedBossGemId", "").takeIf { it.isNotEmpty() && it != "null" },
            ownedArmorIds = ownedArmors,
            equippedArmorId = equippedArmor,
            ownedDogArmorIds = ownedDogArmors,
            equippedDogArmorId = equippedDogArmor,
            ownsArmoredDog = ownsDog,
            armoredDogEquipped = resolvedDogId != null,
            ownsKcatana = ownsKcatana,
            kcatanaEquipped = kcatanaEquipped,
            kcatanaLevel = kcatanaLevel,
            ownsGarlntlets = ownsGarlntlets,
            garlntletsEquipped = garlntletsEquipped,
            ownsCerberous = ownsCerberous,
            ownsMarida = ownsMarida,
            equippedDogId = resolvedDogId,
            ownedClassIds = ownedClasses,
            equippedClassId = resolvedEquippedClass,
            devModeActive = isDev
        )
    }

    private fun encodeSaveSlot(slot: SaveSlotData): String {
        val root = JSONObject()
        root.put("slotId", slot.slotId)
        root.put("name", slot.name)
        root.put("savedAtMillis", slot.savedAtMillis)
        root.put("progress", encodeProgressJson(slot.progress))

        if (slot.activeRun != null) {
            val r = JSONObject()
            r.put("levelNumber", slot.activeRun.levelNumber)
            r.put("gridX", slot.activeRun.gridX)
            r.put("gridZ", slot.activeRun.gridZ)
            r.put("facingOrdinal", slot.activeRun.facingOrdinal)
            r.put("playerHp", slot.activeRun.playerHp)
            r.put("playerHpBig", slot.activeRun.playerHpDisplay)
            if (slot.activeRun.dogHp != null) {
                r.put("dogHp", slot.activeRun.dogHp)
            }
            r.put("defeatedTiles", JSONArray(slot.activeRun.defeatedTiles.toList()))
            r.put("collectedGemTiles", JSONArray(slot.activeRun.collectedGemTiles.toList()))
            r.put("stageGemsEarned", slot.activeRun.stageGemsEarned)
            root.put("activeRun", r)
        }

        return root.toString()
    }

    private fun decodeSaveSlot(raw: String): SaveSlotData? {
        return try {
            val root = JSONObject(raw)
            val pObj = root.getJSONObject("progress")
            val progress = decodeProgressJson(pObj)

            val rObj = root.optJSONObject("activeRun")
            val activeRun = if (rObj != null) {
                val defeated = mutableSetOf<String>()
                val dArr = rObj.optJSONArray("defeatedTiles")
                if (dArr != null) {
                    for (i in 0 until dArr.length()) defeated.add(dArr.getString(i))
                }
                val collected = mutableSetOf<String>()
                val cArr = rObj.optJSONArray("collectedGemTiles")
                if (cArr != null) {
                    for (i in 0 until cArr.length()) collected.add(cArr.getString(i))
                }
                val rawLevelNum = rObj.optInt("levelNumber", 1)
                val resolvedLevelNum = LevelRepository.findLevelOrNull(rawLevelNum)?.number
                    ?: rawLevelNum.coerceIn(1, PlayerProgress.GOD_CHALLENGE_LEVEL_NUMBER)
                ActiveRunSnapshot(
                    levelNumber = resolvedLevelNum,
                    gridX = rObj.optInt("gridX", 1),
                    gridZ = rObj.optInt("gridZ", 1),
                    facingOrdinal = rObj.optInt("facingOrdinal", 0).coerceIn(0, 3),
                    playerHp = rObj.optInt("playerHp", progress.maxHp).coerceAtLeast(1),
                    defeatedTiles = defeated,
                    collectedGemTiles = collected,
                    stageGemsEarned = rObj.optLong("stageGemsEarned", 0L),
                    playerHpBig = rObj.optString("playerHpBig", "").takeIf { it.isNotEmpty() && it != "null" },
                    dogHp = if (rObj.has("dogHp")) rObj.optInt("dogHp", progress.activeDogMaxHp) else null
                )
            } else {
                null
            }

            SaveSlotData(
                slotId = root.optString("slotId", "slot"),
                name = root.optString("name", "Save Slot"),
                savedAtMillis = root.optLong("savedAtMillis", 0L),
                progress = progress,
                activeRun = activeRun
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun encodeActiveMission(mission: ActiveMissionState): String {
        val obj = JSONObject()
        obj.put("missionId", mission.missionId)
        obj.put("progressCount", mission.progressCount)
        obj.put("startedAtMs", mission.startedAtMs)
        obj.put("expiresAtMs", mission.expiresAtMs)
        obj.put("completed", mission.completed)
        return obj.toString()
    }

    private fun decodeActiveMission(raw: String): ActiveMissionState? {
        return try {
            val obj = JSONObject(raw)
            val id = obj.optString("missionId", "")
            if (MissionRepository.findById(id) == null) return null
            ActiveMissionState(
                missionId = id,
                progressCount = obj.optInt("progressCount", 0).coerceAtLeast(0),
                startedAtMs = obj.optLong("startedAtMs", 0L),
                expiresAtMs = obj.optLong("expiresAtMs", 0L),
                completed = obj.optBoolean("completed", false)
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeMissionCounts(raw: String): Map<String, Int> {
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.optInt(k, 0).coerceAtLeast(0)
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
