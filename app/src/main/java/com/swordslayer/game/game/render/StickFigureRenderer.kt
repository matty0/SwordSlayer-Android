package com.swordslayer.game.game.render

import android.opengl.GLES30
import com.swordslayer.game.data.ArmorTier
import com.swordslayer.game.data.BossGem
import com.swordslayer.game.data.EnemyDefinition
import com.swordslayer.game.data.PlayerProgress
import com.swordslayer.game.game.combat.CombatSnapshot
import com.swordslayer.game.game.combat.EnemyAiPhase
import kotlin.math.sin

class StickFigureRenderer(
    private val shader: ShaderProgram,
    private val meshes: ProceduralMeshes,
    private val mat: MatrixMath
) {

    fun drawHero(
        worldX: Float,
        worldZ: Float,
        yawRadians: Float,
        walkPhase: Float,
        progress: PlayerProgress,
        combat: CombatSnapshot,
        isPreviewSpin: Boolean = false,
        timeSec: Float = 0f
    ) {
        val dodgeOffset = if (combat.active && combat.dodgeSide != 0) {
            val arch = sin(combat.dodgeProgress * Math.PI.toFloat())
            combat.dodgeSide * arch * 0.95f
        } else 0f

        val legSwing = sin(walkPhase) * 28f
        val armSwing = sin(walkPhase) * 20f
        val armor = progress.equippedArmor
        val isShadowForm = combat.shadowFormProgress > 0.02f
        val isHitFlash = !isShadowForm && combat.playerHitFlash > 0.05f
        val bodyTint = when {
            isShadowForm -> floatArrayOf(0.08f, 0.03f, 0.16f)
            isHitFlash -> floatArrayOf(1f, 0.25f, 0.25f)
            armor != null -> armor.primaryRgb
            else -> floatArrayOf(0.88f, 0.91f, 0.96f)
        }
        val trimTint = when {
            isShadowForm -> floatArrayOf(0.66f, 0.33f, 0.97f)
            isHitFlash -> floatArrayOf(1f, 0.3f, 0.3f)
            else -> armor?.trimRgb ?: floatArrayOf(0.58f, 0.64f, 0.72f)
        }
        val armorEmissive = when {
            isShadowForm -> floatArrayOf(
                0.62f * combat.shadowFormProgress,
                0.18f * combat.shadowFormProgress,
                0.95f * combat.shadowFormProgress
            )
            isHitFlash -> floatArrayOf(0.35f, 0f, 0f)
            else -> armor?.emissiveRgb ?: floatArrayOf(0f, 0f, 0f)
        }
        val armorMetallic = if (armor == com.swordslayer.game.data.ArmorTier.WOOD) 0.12f else if (armor != null) 0.78f else 0.20f

        mat.pushModel()
        mat.translate(worldX, if (isShadowForm) 0.08f * combat.shadowFormProgress else 0f, worldZ)
        mat.rotateRad(yawRadians, 0f, 1f, 0f)
        if (dodgeOffset != 0f) {
            mat.translate(dodgeOffset, 0f, 0f)
            mat.rotateDeg(-combat.dodgeSide * 18f, 0f, 0f, 1f)
        }
        if (isPreviewSpin) {
            mat.rotateDeg(timeSec * 36f, 0f, 1f, 0f)
        }

        // Torso & Chestplate
        drawLimb(0f, 1.12f, 0f, 0.14f, 0.68f, 0.14f, bodyTint, metallic = armorMetallic, emissive = armorEmissive)
        if (armor != null) {
            mat.pushModel()
            mat.translate(0f, 1.22f, 0f)
            mat.scale(0.32f, 0.40f, 0.22f)
            submitMesh(meshes.cube, armor.primaryRgb, metallic = armorMetallic, emissive = armorEmissive)
            mat.popModel()

            // Shoulder Pauldrons
            for (side in listOf(-1f, 1f)) {
                mat.pushModel()
                mat.translate(side * 0.24f, 1.44f, 0f)
                mat.scale(0.16f, 0.14f, 0.20f)
                submitMesh(meshes.cube, trimTint, metallic = armorMetallic, emissive = armorEmissive)
                mat.popModel()
            }
        }

        // Head + Helm / Crest
        drawJoint(0f, 1.66f, 0f, 0.30f, bodyTint, metallic = armorMetallic, emissive = armorEmissive)
        if (armor != null) {
            mat.pushModel()
            mat.translate(0f, 1.78f, 0f)
            mat.scale(0.28f, 0.12f, 0.30f)
            submitMesh(meshes.cube, trimTint, metallic = armorMetallic, emissive = armorEmissive)
            mat.popModel()
            if (armor == com.swordslayer.game.data.ArmorTier.DRAGON_SCALE ||
                armor == com.swordslayer.game.data.ArmorTier.ATHENITE ||
                armor == com.swordslayer.game.data.ArmorTier.GOD
            ) {
                for (side in listOf(-1f, 1f)) {
                    mat.pushModel()
                    mat.translate(side * 0.11f, 1.92f, 0.02f)
                    mat.rotateDeg(-side * 16f, 0f, 0f, 1f)
                    mat.scale(0.06f, 0.22f, 0.06f)
                    submitMesh(meshes.cone, trimTint, metallic = 0.85f, emissive = armorEmissive)
                    mat.popModel()
                }
            }
            if (armor == com.swordslayer.game.data.ArmorTier.GOD) {
                val haloEmissive = floatArrayOf(1.0f, 0.78f, 0.15f)
                for (i in 0 until 8) {
                    val ang = i * 45f
                    mat.pushModel()
                    mat.translate(0f, 2.04f, 0f)
                    mat.rotateDeg(ang, 0f, 1f, 0f)
                    mat.translate(0.18f, 0f, 0f)
                    mat.scale(0.05f, 0.04f, 0.14f)
                    submitMesh(meshes.cube, floatArrayOf(1f, 0.94f, 0.55f), metallic = 0.9f, emissive = haloEmissive)
                    mat.popModel()
                }
            }
            if (armor == com.swordslayer.game.data.ArmorTier.NANITE) {
                val nanoGlow = floatArrayOf(0.18f, 0.83f, 0.75f)
                drawJoint(0f, 1.26f, -0.12f, 0.10f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
                drawJoint(-0.36f, 1.62f, 0.06f, 0.07f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
                drawJoint(0.36f, 1.62f, 0.06f, 0.07f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
                drawJoint(0f, 1.94f, 0.10f, 0.07f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
            }
            if (armor == com.swordslayer.game.data.ArmorTier.SHADOW) {
                val shadowGlow = floatArrayOf(0.75f, 0.52f, 0.99f)
                val shadowEmissive = floatArrayOf(0.49f, 0.13f, 0.81f)
                for (side in listOf(-1f, 1f)) {
                    mat.pushModel()
                    mat.translate(side * 0.07f, 1.56f, 0.22f)
                    mat.rotateDeg(24f, 1f, 0f, 0f)
                    mat.rotateDeg(side * 12f, 0f, 0f, 1f)
                    mat.scale(0.055f, 0.34f, 0.025f)
                    submitMesh(meshes.cube, shadowGlow, metallic = 0.65f, emissive = shadowEmissive)
                    mat.popModel()

                    mat.pushModel()
                    mat.translate(side * 0.29f, 1.54f, 0.04f)
                    mat.rotateDeg(-side * 25f, 0f, 0f, 1f)
                    mat.scale(0.06f, 0.20f, 0.06f)
                    submitMesh(meshes.cone, shadowGlow, metallic = 0.78f, emissive = shadowEmissive)
                    mat.popModel()
                }
            }
            if (armor == com.swordslayer.game.data.ArmorTier.IMORTAL) {
                val imortalGlow = floatArrayOf(0.88f, 0.96f, 1.0f)
                val imortalEmissive = floatArrayOf(0.22f, 0.74f, 0.97f)
                for (i in 0 until 8) {
                    val ang = i * 45f
                    mat.pushModel()
                    mat.translate(0f, 2.06f, 0f)
                    mat.rotateDeg(ang, 0f, 1f, 0f)
                    mat.translate(0.20f, 0f, 0f)
                    mat.scale(0.05f, 0.04f, 0.14f)
                    submitMesh(meshes.cube, imortalGlow, metallic = 0.95f, emissive = imortalEmissive)
                    mat.popModel()
                }
                drawJoint(0f, 1.26f, -0.12f, 0.11f, imortalGlow, metallic = 0.9f, emissive = imortalEmissive)
                for (side in listOf(-1f, 1f)) {
                    mat.pushModel()
                    mat.translate(side * 0.28f, 1.48f, 0.22f)
                    mat.rotateDeg(12f, 1f, 0f, 0f)
                    mat.rotateDeg(-side * 24f, 0f, 0f, 1f)
                    mat.scale(0.06f, 0.46f, 0.03f)
                    submitMesh(meshes.cube, imortalGlow, metallic = 0.9f, emissive = imortalEmissive)
                    mat.popModel()
                }
            }
        }

        // Visor stripe for facing clarity
        val visorColor = when (armor) {
            com.swordslayer.game.data.ArmorTier.IMORTAL -> floatArrayOf(0.88f, 0.96f, 1.0f)
            com.swordslayer.game.data.ArmorTier.SHADOW -> floatArrayOf(0.75f, 0.52f, 0.99f)
            com.swordslayer.game.data.ArmorTier.NANITE -> floatArrayOf(0.18f, 0.83f, 0.75f)
            com.swordslayer.game.data.ArmorTier.GOD -> floatArrayOf(1.0f, 1.0f, 1.0f)
            com.swordslayer.game.data.ArmorTier.ATHENITE -> floatArrayOf(0.98f, 0.78f, 0.22f)
            com.swordslayer.game.data.ArmorTier.DRAGON_SCALE -> floatArrayOf(1.0f, 0.42f, 0.15f)
            else -> floatArrayOf(0.25f, 0.78f, 1.0f)
        }
        mat.pushModel()
        mat.translate(0f, 1.68f, -0.13f)
        mat.scale(0.18f, 0.05f, 0.06f)
        submitMesh(meshes.cube, visorColor, emissive = floatArrayOf(visorColor[0] * 0.45f, visorColor[1] * 0.45f, visorColor[2] * 0.45f))
        mat.popModel()

        // Left & Right Legs
        drawArticulatedLimb(-0.14f, 0.78f, 0f, legSwing, 0f, if (armor != null) 0.12f else 0.10f, 0.76f, bodyTint, armorEmissive)
        drawArticulatedLimb(0.14f, 0.78f, 0f, -legSwing, 0f, if (armor != null) 0.12f else 0.10f, 0.76f, bodyTint, armorEmissive)

        val isGarlntlets = progress.isGarlntletsActive

        // Left Arm + Shield (raises in front when blocking) + optional Left Garlntlet
        mat.pushModel()
        mat.translate(-0.24f, 1.40f, 0f)
        if (combat.isBlocking) {
            mat.rotateDeg(-68f, 1f, 0f, 0f)
            mat.rotateDeg(-28f, 0f, 1f, 0f)
        } else if (isGarlntlets && combat.playerSlashProgress > 0f) {
            val swing = sin(combat.playerSlashProgress * Math.PI.toFloat())
            mat.rotateDeg(-45f * swing, 1f, 0f, 0f)
        } else {
            mat.rotateDeg(armSwing, 1f, 0f, 0f)
        }
        drawLimb(0f, -0.26f, 0f, 0.09f, 0.54f, 0.09f, bodyTint, metallic = armorMetallic, emissive = armorEmissive)
        if (isGarlntlets) {
            drawHeroGarlntlet(
                side = -1f,
                progress = progress,
                isPunching = combat.playerSlashProgress > 0f,
                megaCharge = combat.megaChargeProgress,
                isMegaPunch = combat.isMegaSlashing
            )
        }
        // Shield attached to forearm
        mat.pushModel()
        mat.translate(-0.08f, -0.34f, -0.14f)
        val shieldScale = (1f + (progress.shieldLevel - 1) * 0.055f).coerceAtMost(1.65f)
        mat.scale(0.10f, 0.56f * shieldScale, 0.44f * shieldScale)
        val shieldColor = when {
            combat.isBlocking -> floatArrayOf(0.32f, 0.72f, 0.96f)
            armor != null -> trimTint
            else -> floatArrayOf(0.46f, 0.52f, 0.62f)
        }
        submitMesh(meshes.cube, shieldColor, metallic = 0.75f, emissive = armorEmissive)
        mat.popModel()
        mat.popModel()

        // Right Arm + Sword or Right Garlntlet (real-time punch/slash + Mega charge wind-up + Boss Gem glow)
        mat.pushModel()
        mat.translate(0.24f, 1.40f, 0f)
        if (combat.playerSlashProgress > 0f) {
            val swing = sin(combat.playerSlashProgress * Math.PI.toFloat())
            val arcBoost = if (combat.isMegaSlashing) 1.25f else 1.0f
            if (isGarlntlets) {
                mat.rotateDeg(-98f * swing * arcBoost, 1f, 0f, 0f)
                mat.rotateDeg(combat.slashDirection * 12f * swing, 0f, 1f, 0f)
            } else {
                mat.rotateDeg(-85f * swing * arcBoost, 1f, 0f, 0f)
                mat.rotateDeg(combat.slashDirection * (-55f + 125f * combat.playerSlashProgress), 0f, 1f, 0f)
            }
        } else if (combat.megaChargeProgress > 0f) {
            mat.rotateDeg(68f * combat.megaChargeProgress, 1f, 0f, 0f)
            mat.rotateDeg(-22f * combat.megaChargeProgress, 0f, 1f, 0f)
        } else {
            mat.rotateDeg(-armSwing - 18f, 1f, 0f, 0f)
        }
        drawLimb(0f, -0.26f, 0f, 0.09f, 0.54f, 0.09f, bodyTint, metallic = armorMetallic, emissive = armorEmissive)

        if (isGarlntlets) {
            drawHeroGarlntlet(
                side = 1f,
                progress = progress,
                isPunching = combat.playerSlashProgress > 0f,
                megaCharge = combat.megaChargeProgress,
                isMegaPunch = combat.isMegaSlashing
            )
        } else {
            // Sword mounted to right hand
            drawHeroSword(
                progress = progress,
                isSlashing = combat.playerSlashProgress > 0f,
                megaCharge = combat.megaChargeProgress,
                isMegaSlash = combat.isMegaSlashing
            )
        }
        mat.popModel()

        mat.popModel()
    }

    private fun drawHeroGarlntlet(
        side: Float,
        progress: PlayerProgress,
        isPunching: Boolean,
        megaCharge: Float = 0f,
        isMegaPunch: Boolean = false
    ) {
        val gem: BossGem? = progress.equippedBossGem
        val coreRgb = gem?.colorRgb ?: floatArrayOf(0.22f, 0.74f, 0.97f)
        val coreEmissive = when {
            isMegaPunch || megaCharge > 0.1f -> {
                val g = if (isMegaPunch) 1.0f else megaCharge
                floatArrayOf(1.0f * g, 0.68f * g, 0.12f * g)
            }
            isPunching -> floatArrayOf(coreRgb[0] * 1.1f, coreRgb[1] * 1.1f, coreRgb[2] * 1.1f)
            else -> floatArrayOf(coreRgb[0] * 0.75f, coreRgb[1] * 0.75f, coreRgb[2] * 0.75f)
        }
        val steelRgb = floatArrayOf(0.80f, 0.84f, 0.88f)
        val darkPlateRgb = floatArrayOf(0.28f, 0.33f, 0.41f)
        val metalEmissive = floatArrayOf(0.05f, 0.14f, 0.22f)

        mat.pushModel()
        mat.translate(0f, -0.44f, -0.02f)

        // Armored Forearm Cuff
        drawLimb(0f, 0.08f, 0f, 0.16f, 0.22f, 0.16f, darkPlateRgb, metallic = 0.92f, emissive = metalEmissive)

        // Heavy Metal Fist
        drawLimb(0f, -0.08f, -0.02f, 0.18f, 0.20f, 0.20f, steelRgb, metallic = 0.96f, emissive = metalEmissive)

        // Knuckle Guard + 3 Metal Spikes
        drawLimb(0f, -0.10f, -0.11f, 0.19f, 0.085f, 0.07f, darkPlateRgb, metallic = 0.94f, emissive = metalEmissive)
        for (s in -1..1) {
            mat.pushModel()
            mat.translate(s * 0.052f, -0.10f, -0.16f)
            mat.rotateDeg(-90f, 1f, 0f, 0f)
            mat.scale(0.045f, 0.08f, 0.045f)
            submitMesh(meshes.cone, steelRgb, metallic = 0.96f, emissive = metalEmissive)
            mat.popModel()
        }

        // Glowing Kinetic Core Orb
        drawJoint(side * 0.095f, -0.05f, -0.02f, 0.09f, coreRgb, metallic = 0.65f, emissive = coreEmissive)
        mat.popModel()
    }

    private fun drawHeroSword(
        progress: PlayerProgress,
        isSlashing: Boolean,
        megaCharge: Float = 0f,
        isMegaSlash: Boolean = false
    ) {
        val isKcatana = progress.isKcatanaActive
        val gem: BossGem? = progress.equippedBossGem
        val gemRgb = if (isKcatana) floatArrayOf(0.85f, 0.45f, 1.0f) else (gem?.colorRgb ?: floatArrayOf(0.75f, 0.85f, 0.95f))
        val emissiveBoost = if (isKcatana) 0.85f else if (isMegaSlash) 0.90f else if (isSlashing) 0.48f else 0.20f
        val emissive = when {
            isMegaSlash || megaCharge > 0.1f -> {
                val g = if (isMegaSlash) 1.0f else megaCharge
                floatArrayOf(1.0f * g, 0.68f * g, 0.12f * g)
            }
            isKcatana -> floatArrayOf(0.65f, 0.28f, 0.95f)
            gem != null -> floatArrayOf(gemRgb[0] * emissiveBoost, gemRgb[1] * emissiveBoost, gemRgb[2] * emissiveBoost)
            else -> floatArrayOf(0.05f, 0.08f, 0.14f)
        }

        mat.pushModel()
        mat.translate(0f, -0.50f, -0.06f)
        mat.rotateDeg(-72f, 1f, 0f, 0f)

        // Hilt + Crossguard (Katana tsuba when Kcatana equipped)
        drawLimb(
            0f,
            if (isKcatana) -0.09f else -0.06f,
            0f,
            0.05f,
            if (isKcatana) 0.24f else 0.18f,
            0.05f,
            if (isKcatana) floatArrayOf(0.20f, 0.06f, 0.34f) else floatArrayOf(0.25f, 0.18f, 0.14f),
            metallic = 0.35f
        )
        if (isKcatana) {
            drawLimb(0f, 0.04f, 0f, 0.20f, 0.03f, 0.20f, floatArrayOf(0.98f, 0.78f, 0.18f), metallic = 0.92f, emissive = floatArrayOf(0.35f, 0.12f, 0.55f))
        } else {
            drawLimb(0f, 0.04f, 0f, 0.28f, 0.05f, 0.07f, floatArrayOf(0.82f, 0.68f, 0.32f), metallic = 0.85f)
        }

        // Gem / Core Orb socket on guard
        if (gem != null || isKcatana) {
            val orbColor = if (isKcatana) floatArrayOf(0.22f, 0.82f, 1.0f) else gemRgb
            drawJoint(0f, 0.05f, 0.05f, 0.09f, orbColor, metallic = 0.4f, emissive = emissive)
        }

        // Tapered Blade scaled by Sword Upgrade Level (extra long cosmic edge for Kcatana)
        mat.pushModel()
        mat.translate(0f, 0.06f, 0f)
        val scaleLen = (if (isKcatana) maxOf(1.85f, progress.swordScaleBonus) else progress.swordScaleBonus) * 0.95f
        mat.scale(if (isKcatana) 1.15f else 1.1f, scaleLen, if (isKcatana) 1.15f else 1.1f)
        val bladeColor = when {
            isKcatana -> floatArrayOf(0.94f, 0.70f, 1.0f)
            gem != null -> floatArrayOf(0.7f + gemRgb[0] * 0.3f, 0.7f + gemRgb[1] * 0.3f, 0.7f + gemRgb[2] * 0.3f)
            else -> floatArrayOf(0.84f, 0.88f, 0.94f)
        }
        submitMesh(meshes.blade, bladeColor, metallic = 0.95f, emissive = emissive)
        mat.popModel()

        mat.popModel()
    }

    fun drawArmoredDog(
        worldX: Float,
        worldZ: Float,
        yawRadians: Float,
        walkPhase: Float,
        biteProgress: Float = 0f,
        isPreviewSpin: Boolean = false,
        timeSec: Float = 0f,
        isCerberous: Boolean = false,
        scaleOverride: Float = 1.0f,
        extraEmissive: FloatArray? = null,
        equippedArmor: ArmorTier? = null
    ) {
        val isWood = equippedArmor == ArmorTier.WOOD
        val hasHeroArmor = equippedArmor != null
        val furColor = if (isCerberous) floatArrayOf(0.32f, 0.05f, 0.05f) else floatArrayOf(0.55f, 0.36f, 0.21f)
        val steelColor = equippedArmor?.primaryRgb ?: if (isCerberous) floatArrayOf(0.16f, 0.12f, 0.18f) else floatArrayOf(0.58f, 0.65f, 0.74f)
        val goldTrim = equippedArmor?.trimRgb ?: if (isCerberous) floatArrayOf(0.98f, 0.45f, 0.09f) else floatArrayOf(0.96f, 0.75f, 0.24f)
        val armorMetallic = if (isWood) 0.12f else if (hasHeroArmor) 0.84f else 0.82f
        val trimMetallic = if (isWood) 0.16f else 0.85f
        val coreGlow = when (equippedArmor) {
            ArmorTier.SHADOW -> floatArrayOf(0.75f, 0.52f, 0.99f)
            ArmorTier.NANITE -> floatArrayOf(0.18f, 0.83f, 0.75f)
            ArmorTier.GOD -> floatArrayOf(1.0f, 1.0f, 1.0f)
            ArmorTier.ATHENITE -> floatArrayOf(0.98f, 0.78f, 0.22f)
            ArmorTier.DRAGON_SCALE -> floatArrayOf(1.0f, 0.42f, 0.15f)
            ArmorTier.DIAMOND -> floatArrayOf(0.49f, 0.83f, 0.99f)
            else -> if (isCerberous) floatArrayOf(1.0f, 0.42f, 0.05f) else floatArrayOf(0.22f, 0.80f, 1.0f)
        }
        val eyeGlow = when (equippedArmor) {
            ArmorTier.IMORTAL -> floatArrayOf(0.88f, 0.96f, 1.0f)
            ArmorTier.SHADOW -> floatArrayOf(0.75f, 0.52f, 0.99f)
            ArmorTier.NANITE -> floatArrayOf(0.18f, 0.83f, 0.75f)
            ArmorTier.GOD -> floatArrayOf(1.0f, 1.0f, 1.0f)
            ArmorTier.ATHENITE -> floatArrayOf(0.98f, 0.78f, 0.22f)
            ArmorTier.DRAGON_SCALE -> floatArrayOf(1.0f, 0.42f, 0.15f)
            else -> if (isCerberous) floatArrayOf(1.0f, 0.92f, 0.35f) else floatArrayOf(0.99f, 0.88f, 0.28f)
        }
        val furEmissive = extraEmissive ?: if (isCerberous) floatArrayOf(0.35f, 0.08f, 0.02f) else floatArrayOf(0f, 0f, 0f)
        val baseEmissive = extraEmissive
            ?: equippedArmor?.emissiveRgb?.let {
                if (it[0] == 0f && it[1] == 0f && it[2] == 0f && isCerberous) floatArrayOf(0.28f, 0.06f, 0.02f) else it
            }
            ?: if (isCerberous) floatArrayOf(0.35f, 0.08f, 0.02f) else floatArrayOf(0f, 0f, 0f)
        val trimEmissive = equippedArmor?.emissiveRgb?.let {
            if (it[0] == 0f && it[1] == 0f && it[2] == 0f && isCerberous) floatArrayOf(0.65f, 0.24f, 0.02f) else it
        } ?: if (isCerberous) floatArrayOf(0.75f, 0.28f, 0.02f) else floatArrayOf(0.18f, 0.12f, 0.02f)

        val lungeZ = if (biteProgress > 0f) -0.58f * sin(biteProgress * Math.PI.toFloat()) else 0f
        val jawSnap = if (biteProgress > 0f) 24f * sin(biteProgress * Math.PI.toFloat()) else 0f
        val stride = sin(walkPhase) * 26f + (if (biteProgress > 0f) 18f * sin(biteProgress * Math.PI.toFloat()) else 0f)
        val wag = sin(timeSec * 10f) * 24f

        mat.pushModel()
        mat.translate(worldX, 0f, worldZ)
        mat.rotateRad(yawRadians, 0f, 1f, 0f)
        mat.translate(0f, 0f, lungeZ)
        val totalScale = scaleOverride * (if (isCerberous) 1.15f else 1.0f)
        mat.scale(totalScale, totalScale, totalScale)
        if (isPreviewSpin) {
            mat.rotateDeg(timeSec * 36f, 0f, 1f, 0f)
        }

        // Body & Saddle Barding
        mat.pushModel()
        mat.translate(0f, 0.42f, 0f)
        mat.scale(if (isCerberous) 0.40f else 0.32f, if (isCerberous) 0.32f else 0.28f, 0.68f)
        submitMesh(meshes.cube, furColor, metallic = 0.18f, emissive = furEmissive)
        mat.popModel()

        mat.pushModel()
        mat.translate(0f, 0.48f, -0.02f)
        mat.scale(if (isCerberous) 0.44f else 0.36f, 0.22f, 0.50f)
        submitMesh(meshes.cube, steelColor, metallic = armorMetallic, emissive = baseEmissive)
        mat.popModel()

        // Side Armor Pauldrons when hero armor is equipped
        if (hasHeroArmor) {
            val flankW = if (isCerberous) 0.08f else 0.07f
            val flankX = if (isCerberous) 0.23f else 0.195f
            for (side in listOf(-1f, 1f)) {
                mat.pushModel()
                mat.translate(side * flankX, 0.44f, -0.17f)
                mat.scale(flankW, 0.18f, 0.20f)
                submitMesh(meshes.cube, goldTrim, metallic = trimMetallic, emissive = trimEmissive)
                mat.popModel()

                mat.pushModel()
                mat.translate(side * flankX, 0.44f, 0.19f)
                mat.scale(flankW, 0.16f, 0.18f)
                submitMesh(meshes.cube, goldTrim, metallic = trimMetallic, emissive = trimEmissive)
                mat.popModel()
            }
        }

        // Spine Trim & Chest Plate
        mat.pushModel()
        mat.translate(0f, 0.61f, -0.02f)
        mat.scale(0.09f, 0.05f, 0.48f)
        submitMesh(meshes.cube, goldTrim, metallic = trimMetallic, emissive = trimEmissive)
        mat.popModel()

        if (isCerberous) {
            for (i in -1..1) {
                mat.pushModel()
                mat.translate(0f, 0.70f, i * 0.18f)
                mat.scale(0.08f, 0.20f, 0.08f)
                submitMesh(meshes.cone, goldTrim, metallic = 0.7f, emissive = trimEmissive)
                mat.popModel()
            }
        }

        mat.pushModel()
        mat.translate(0f, 0.44f, -0.34f)
        mat.scale(if (isCerberous) 0.36f else 0.28f, 0.26f, 0.10f)
        submitMesh(meshes.cube, goldTrim, metallic = trimMetallic, emissive = trimEmissive)
        mat.popModel()

        // Core Gem on Chest
        drawJoint(0f, 0.46f, -0.40f, 0.09f, coreGlow, metallic = 0.4f, emissive = coreGlow)

        // Head(s) — 3 heads for Cerberous, 1 for Base Dog
        val hasArmorHorns = equippedArmor == ArmorTier.DRAGON_SCALE ||
            equippedArmor == ArmorTier.ATHENITE ||
            equippedArmor == ArmorTier.GOD ||
            equippedArmor == ArmorTier.IMORTAL
        val headConfigs = if (isCerberous) {
            listOf(
                Triple(-0.22f, 0.62f, 16f),
                Triple(0f, 0.68f, 0f),
                Triple(0.22f, 0.62f, -16f)
            )
        } else {
            listOf(Triple(0f, 0.62f, 0f))
        }

        headConfigs.forEachIndexed { idx, (hx, hy, hyaw) ->
            val hz = if (isCerberous && idx != 1) -0.36f else -0.38f
            mat.pushModel()
            mat.translate(hx, hy, hz)
            mat.rotateDeg(hyaw, 0f, 1f, 0f)
            mat.rotateDeg(-jawSnap * 0.4f, 1f, 0f, 0f)
            if (isCerberous) {
                mat.scale(0.84f, 0.84f, 0.84f)
            }

            // Cranium
            mat.pushModel()
            mat.scale(0.24f, 0.22f, 0.26f)
            submitMesh(meshes.cube, furColor, metallic = 0.18f, emissive = furEmissive)
            mat.popModel()

            // Armored Helm Cap
            mat.pushModel()
            mat.translate(0f, 0.09f, 0f)
            mat.scale(0.27f, 0.10f, 0.29f)
            submitMesh(meshes.cube, steelColor, metallic = armorMetallic, emissive = baseEmissive)
            mat.popModel()

            if (hasArmorHorns) {
                for (side in listOf(-1f, 1f)) {
                    mat.pushModel()
                    mat.translate(side * 0.10f, 0.21f, -0.02f)
                    mat.rotateDeg(-side * 16f, 0f, 0f, 1f)
                    mat.scale(0.055f, 0.18f, 0.055f)
                    submitMesh(meshes.cone, goldTrim, metallic = trimMetallic, emissive = trimEmissive)
                    mat.popModel()
                }
            }

            // Snout
            mat.pushModel()
            mat.translate(0f, -0.03f, -0.20f)
            mat.scale(0.14f, 0.12f, 0.18f)
            submitMesh(meshes.cube, furColor, metallic = 0.18f, emissive = furEmissive)
            mat.popModel()

            // Visor Eyes
            drawJoint(-0.07f, 0.04f, -0.13f, 0.05f, eyeGlow, emissive = eyeGlow)
            drawJoint(0.07f, 0.04f, -0.13f, 0.05f, eyeGlow, emissive = eyeGlow)

            // Pointed Ears
            for (side in listOf(-1f, 1f)) {
                mat.pushModel()
                mat.translate(side * 0.09f, 0.16f, 0.05f)
                mat.rotateDeg(-side * 12f, 0f, 0f, 1f)
                mat.scale(0.06f, 0.15f, 0.06f)
                submitMesh(meshes.cone, if (isCerberous || hasHeroArmor) goldTrim else furColor, metallic = trimMetallic, emissive = trimEmissive)
                mat.popModel()
            }
            mat.popModel()
        }

        if (equippedArmor == ArmorTier.GOD || equippedArmor == ArmorTier.IMORTAL) {
            val haloEmissive = if (equippedArmor == ArmorTier.IMORTAL) {
                floatArrayOf(0.22f, 0.74f, 0.97f)
            } else {
                floatArrayOf(1.0f, 0.78f, 0.15f)
            }
            val haloColor = if (equippedArmor == ArmorTier.IMORTAL) {
                floatArrayOf(0.88f, 0.96f, 1.0f)
            } else {
                floatArrayOf(1f, 0.94f, 0.55f)
            }
            val haloY = if (isCerberous) 1.02f else 0.94f
            val haloZ = if (isCerberous) -0.40f else -0.36f
            for (i in 0 until 8) {
                val ang = i * 45f
                mat.pushModel()
                mat.translate(0f, haloY, haloZ)
                mat.rotateDeg(ang, 0f, 1f, 0f)
                mat.translate(0.15f, 0f, 0f)
                mat.scale(0.045f, 0.035f, 0.12f)
                submitMesh(meshes.cube, haloColor, metallic = 0.9f, emissive = haloEmissive)
                mat.popModel()
            }
        }
        if (equippedArmor == ArmorTier.NANITE) {
            val nanoGlow = floatArrayOf(0.18f, 0.83f, 0.75f)
            drawJoint(-0.25f, 0.72f, -0.05f, 0.06f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
            drawJoint(0.25f, 0.72f, -0.05f, 0.06f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
            drawJoint(0f, 0.78f, 0.20f, 0.06f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
        }
        if (equippedArmor == ArmorTier.SHADOW) {
            val shadowGlow = floatArrayOf(0.75f, 0.52f, 0.99f)
            val shadowEmissive = floatArrayOf(0.49f, 0.13f, 0.81f)
            for (side in listOf(-1f, 1f)) {
                mat.pushModel()
                mat.translate(side * 0.10f, 0.62f, -0.14f)
                mat.rotateDeg(48f, 1f, 0f, 0f)
                mat.rotateDeg(side * 16f, 0f, 0f, 1f)
                mat.scale(0.05f, 0.28f, 0.025f)
                submitMesh(meshes.cube, shadowGlow, metallic = 0.6f, emissive = shadowEmissive)
                mat.popModel()
            }
        }

        // 4 Articulated Armored Legs
        val legX = if (isCerberous) 0.18f else 0.14f
        drawArticulatedLimb(-legX, 0.34f, -0.22f, stride, 0f, 0.09f, 0.34f, steelColor, baseEmissive)
        drawArticulatedLimb(legX, 0.34f, -0.22f, -stride, 0f, 0.09f, 0.34f, steelColor, baseEmissive)
        drawArticulatedLimb(-legX, 0.34f, 0.22f, -stride, 0f, 0.09f, 0.34f, steelColor, baseEmissive)
        drawArticulatedLimb(legX, 0.34f, 0.22f, stride, 0f, 0.09f, 0.34f, steelColor, baseEmissive)

        // Wagging Tail
        mat.pushModel()
        mat.translate(0f, 0.50f, 0.34f)
        mat.rotateDeg(wag, 0f, 1f, 0f)
        mat.rotateDeg(32f, 1f, 0f, 0f)
        drawLimb(0f, 0.12f, 0.06f, 0.06f, 0.28f, 0.06f, goldTrim, metallic = trimMetallic, emissive = trimEmissive)
        mat.popModel()

        mat.popModel()
    }

    fun drawMaridaCompanion(
        worldX: Float,
        worldZ: Float,
        yawRadians: Float,
        walkPhase: Float,
        biteProgress: Float = 0f,
        isPreviewSpin: Boolean = false,
        timeSec: Float = 0f,
        scaleOverride: Float = 1.0f,
        equippedArmor: ArmorTier? = null
    ) {
        val isWood = equippedArmor == ArmorTier.WOOD
        val bodyColor = equippedArmor?.primaryRgb ?: floatArrayOf(0.12f, 0.23f, 0.54f)
        val trimColor = equippedArmor?.trimRgb ?: floatArrayOf(0.22f, 0.74f, 0.97f)
        val bellyColor = floatArrayOf(0.40f, 0.90f, 0.98f)
        val wingMembraneColor = floatArrayOf(0.12f, 0.11f, 0.30f)
        val armorMetallic = if (isWood) 0.12f else 0.62f
        val trimMetallic = if (isWood) 0.18f else 0.85f
        val eyeGlow = when (equippedArmor) {
            ArmorTier.IMORTAL -> floatArrayOf(0.88f, 0.96f, 1.0f)
            ArmorTier.SHADOW -> floatArrayOf(0.75f, 0.52f, 0.99f)
            ArmorTier.NANITE -> floatArrayOf(0.18f, 0.83f, 0.75f)
            ArmorTier.GOD -> floatArrayOf(1.0f, 0.94f, 0.55f)
            else -> floatArrayOf(0.35f, 0.90f, 1.0f)
        }
        val lungeFlash = if (biteProgress > 0f) sin(biteProgress * Math.PI.toFloat()) else 0f
        val baseEmissive = if (lungeFlash > 0.05f) {
            floatArrayOf(0.22f * lungeFlash, 0.74f * lungeFlash, 0.97f * lungeFlash)
        } else {
            equippedArmor?.emissiveRgb?.let {
                if (it[0] == 0f && it[1] == 0f && it[2] == 0f) floatArrayOf(0.10f, 0.24f, 0.68f) else it
            } ?: floatArrayOf(0.10f, 0.24f, 0.68f)
        }
        val trimEmissive = if (lungeFlash > 0.05f) {
            floatArrayOf(0.35f, 0.85f, 1.0f)
        } else {
            equippedArmor?.emissiveRgb?.let {
                if (it[0] == 0f && it[1] == 0f && it[2] == 0f) floatArrayOf(0.22f, 0.74f, 0.97f) else it
            } ?: floatArrayOf(0.22f, 0.74f, 0.97f)
        }

        val hoverBob = sin(timeSec * 3.4f) * 0.045f
        val lungeZ = if (biteProgress > 0f) -0.58f * lungeFlash else 0f
        val jawSnap = if (biteProgress > 0f) 26f * lungeFlash else 0f
        val stride = sin(walkPhase) * 20f + (if (biteProgress > 0f) 14f * lungeFlash else 0f)
        val wingFlap = if (biteProgress > 0f) 32f * lungeFlash else sin(timeSec * 5.2f) * 18f
        val totalScale = 0.58f * scaleOverride

        mat.pushModel()
        mat.translate(worldX, hoverBob, worldZ)
        mat.rotateRad(yawRadians, 0f, 1f, 0f)
        mat.translate(0f, 0f, lungeZ)
        mat.scale(totalScale, totalScale, totalScale)
        if (isPreviewSpin) {
            mat.rotateDeg(timeSec * 36f, 0f, 1f, 0f)
        }

        // Hydra Torso + Belly + Dorsal Spines
        mat.pushModel()
        mat.translate(0f, 0.86f, 0.04f)
        mat.rotateDeg(-18f, 1f, 0f, 0f)
        mat.pushModel()
        mat.scale(0.52f, 0.48f, 0.96f)
        submitMesh(meshes.cube, bodyColor, metallic = armorMetallic, emissive = baseEmissive)
        mat.popModel()
        mat.pushModel()
        mat.translate(0f, -0.20f, -0.02f)
        mat.scale(0.38f, 0.13f, 0.86f)
        submitMesh(meshes.cube, bellyColor, metallic = 0.25f, emissive = floatArrayOf(0.05f, 0.35f, 0.60f))
        mat.popModel()
        for (i in -1..1) {
            mat.pushModel()
            mat.translate(0f, 0.31f, i * 0.26f)
            mat.scale(0.09f, 0.24f, 0.10f)
            submitMesh(meshes.cone, trimColor, metallic = trimMetallic, emissive = trimEmissive)
            mat.popModel()
        }
        mat.popModel()

        // 4 Articulated Hydra Limbs
        drawArticulatedLimb(-0.30f, 0.72f, -0.22f, stride, -8f, 0.12f, 0.64f, bodyColor, baseEmissive)
        drawArticulatedLimb(0.30f, 0.72f, -0.22f, -stride, 8f, 0.12f, 0.64f, bodyColor, baseEmissive)
        drawArticulatedLimb(-0.28f, 0.64f, 0.26f, -stride, -6f, 0.14f, 0.60f, bodyColor, baseEmissive)
        drawArticulatedLimb(0.28f, 0.64f, 0.26f, stride, 6f, 0.14f, 0.60f, bodyColor, baseEmissive)

        // Three Sinuous Lightning Hydra Heads
        val headSpecs = listOf(
            Triple(-0.28f, 1.06f, 20f),
            Triple(0f, 1.16f, 0f),
            Triple(0.28f, 1.06f, -20f)
        )
        headSpecs.forEachIndexed { idx, (nx, ny, nyaw) ->
            mat.pushModel()
            mat.translate(nx, ny, -0.30f)
            mat.rotateDeg(nyaw, 0f, 1f, 0f)
            val neckPitch = sin(timeSec * 3.1f + idx * 1.4f) * 6f - jawSnap * 0.35f
            mat.rotateDeg(neckPitch, 1f, 0f, 0f)
            val lenScale = if (idx == 1) 1.08f else 0.90f
            mat.scale(0.86f, lenScale, 0.86f)

            // Neck column
            mat.pushModel()
            mat.translate(0f, 0.24f, -0.09f)
            mat.rotateDeg(24f, 1f, 0f, 0f)
            mat.scale(0.20f, 0.56f, 0.22f)
            submitMesh(meshes.cylinder, bodyColor, metallic = armorMetallic, emissive = baseEmissive)
            mat.popModel()

            // Head & Snout
            mat.pushModel()
            mat.translate(0f, 0.50f, -0.22f)
            mat.pushModel()
            mat.scale(0.32f, 0.24f, 0.38f)
            submitMesh(meshes.cube, bodyColor, metallic = armorMetallic, emissive = baseEmissive)
            mat.popModel()
            mat.pushModel()
            mat.translate(0f, 0.02f, -0.30f)
            mat.rotateDeg(-90f, 1f, 0f, 0f)
            mat.scale(0.22f, 0.36f, 0.18f)
            submitMesh(meshes.cone, bodyColor, metallic = armorMetallic, emissive = baseEmissive)
            mat.popModel()
            mat.pushModel()
            mat.translate(0f, -0.09f, -0.15f)
            mat.rotateDeg(8f + jawSnap, 1f, 0f, 0f)
            mat.translate(0f, 0f, -0.12f)
            mat.scale(0.18f, 0.08f, 0.30f)
            submitMesh(meshes.cube, bellyColor, metallic = 0.25f, emissive = baseEmissive)
            mat.popModel()

            drawJoint(-0.13f, 0.06f, -0.14f, 0.07f, eyeGlow, emissive = eyeGlow)
            drawJoint(0.13f, 0.06f, -0.14f, 0.07f, eyeGlow, emissive = eyeGlow)
            for (side in listOf(-1f, 1f)) {
                mat.pushModel()
                mat.translate(side * 0.12f, 0.18f, 0.08f)
                mat.rotateDeg(-46f, 1f, 0f, 0f)
                mat.rotateDeg(-side * 18f, 0f, 0f, 1f)
                mat.scale(0.085f, 0.40f, 0.085f)
                submitMesh(meshes.cone, trimColor, metallic = trimMetallic, emissive = trimEmissive)
                mat.popModel()
            }
            mat.popModel()
            mat.popModel()
        }

        // Optional Dog Armor Visual Flourishes on Marida
        if (equippedArmor == ArmorTier.GOD || equippedArmor == ArmorTier.IMORTAL) {
            val haloEmissive = if (equippedArmor == ArmorTier.IMORTAL) {
                floatArrayOf(0.22f, 0.74f, 0.97f)
            } else {
                floatArrayOf(1.0f, 0.78f, 0.15f)
            }
            val haloColor = if (equippedArmor == ArmorTier.IMORTAL) {
                floatArrayOf(0.88f, 0.96f, 1.0f)
            } else {
                floatArrayOf(1f, 0.94f, 0.55f)
            }
            for (i in 0 until 8) {
                val ang = i * 45f
                mat.pushModel()
                mat.translate(0f, 1.94f, -0.44f)
                mat.rotateDeg(ang, 0f, 1f, 0f)
                mat.translate(0.20f, 0f, 0f)
                mat.scale(0.05f, 0.04f, 0.14f)
                submitMesh(meshes.cube, haloColor, metallic = 0.9f, emissive = haloEmissive)
                mat.popModel()
            }
        }
        if (equippedArmor == ArmorTier.NANITE) {
            val nanoGlow = floatArrayOf(0.18f, 0.83f, 0.75f)
            drawJoint(-0.34f, 1.08f, -0.05f, 0.07f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
            drawJoint(0.34f, 1.08f, -0.05f, 0.07f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
            drawJoint(0f, 1.18f, 0.24f, 0.07f, nanoGlow, metallic = 0.85f, emissive = nanoGlow)
        }
        if (equippedArmor == ArmorTier.SHADOW) {
            val shadowGlow = floatArrayOf(0.75f, 0.52f, 0.99f)
            val shadowEmissive = floatArrayOf(0.49f, 0.13f, 0.81f)
            for (side in listOf(-1f, 1f)) {
                mat.pushModel()
                mat.translate(side * 0.14f, 1.08f, -0.10f)
                mat.rotateDeg(48f, 1f, 0f, 0f)
                mat.rotateDeg(side * 16f, 0f, 0f, 1f)
                mat.scale(0.06f, 0.34f, 0.03f)
                submitMesh(meshes.cube, shadowGlow, metallic = 0.6f, emissive = shadowEmissive)
                mat.popModel()
            }
        }

        // Left & Right Lightning Storm Wings
        for (side in listOf(-1f, 1f)) {
            mat.pushModel()
            mat.translate(side * 0.22f, 1.08f, 0.04f)
            mat.rotateDeg(side * (24f + wingFlap), 0f, 0f, 1f)
            mat.rotateDeg(-side * 16f, 0f, 1f, 0f)
            mat.pushModel()
            mat.translate(side * 0.44f, 0.20f, 0.02f)
            mat.rotateDeg(-side * 66f, 0f, 0f, 1f)
            mat.scale(0.07f, 0.92f, 0.07f)
            submitMesh(meshes.cylinder, trimColor, metallic = trimMetallic, emissive = trimEmissive)
            mat.popModel()
            mat.pushModel()
            mat.translate(side * 0.48f, 0.02f, 0.14f)
            mat.scale(0.90f, 0.04f, 0.60f)
            submitMesh(meshes.cube, wingMembraneColor, metallic = 0.2f, emissive = floatArrayOf(0.24f, 0.25f, 0.72f))
            mat.popModel()
            mat.popModel()
        }

        // Segmented Lightning Blade Tail
        val tailSway = sin(timeSec * 4.5f) * 18f
        mat.pushModel()
        mat.translate(0f, 0.74f, 0.46f)
        mat.rotateDeg(tailSway, 0f, 1f, 0f)
        mat.rotateDeg(-12f, 1f, 0f, 0f)
        mat.pushModel()
        mat.translate(0f, 0f, 0.32f)
        mat.rotateDeg(90f, 1f, 0f, 0f)
        mat.scale(0.18f, 0.66f, 0.18f)
        submitMesh(meshes.cylinder, bodyColor, metallic = armorMetallic, emissive = baseEmissive)
        mat.popModel()
        mat.pushModel()
        mat.translate(0f, 0.04f, 0.70f)
        mat.rotateDeg(90f, 1f, 0f, 0f)
        mat.scale(0.95f, 0.36f, 0.95f)
        submitMesh(meshes.blade, trimColor, metallic = trimMetallic, emissive = trimEmissive)
        mat.popModel()
        mat.popModel()

        mat.popModel()
    }

    fun drawEnemy(
        worldX: Float,
        worldZ: Float,
        yawRadians: Float,
        enemy: EnemyDefinition,
        aiPhase: EnemyAiPhase,
        telegraphProgress: Float,
        hitFlash: Float,
        bossPhase: Int,
        timeSec: Float
    ) {
        val isWindupBlockable = aiPhase == EnemyAiPhase.WINDUP_BLOCKABLE
        val isWindupUnblockable = aiPhase == EnemyAiPhase.WINDUP_UNBLOCKABLE
        val isStrike = aiPhase == EnemyAiPhase.STRIKE
        val isStaggered = aiPhase == EnemyAiPhase.STAGGERED

        val emissive = when {
            hitFlash > 0.1f -> floatArrayOf(0.85f * hitFlash, 0.85f * hitFlash, 0.85f * hitFlash)
            isWindupUnblockable -> floatArrayOf(0.90f * telegraphProgress, 0.12f, 0.08f)
            isWindupBlockable -> floatArrayOf(0.85f * telegraphProgress, 0.58f * telegraphProgress, 0.05f)
            bossPhase == 2 -> floatArrayOf(0.32f, 0.06f, 0.18f)
            else -> floatArrayOf(0f, 0f, 0f)
        }

        if (enemy.visualKind == com.swordslayer.game.data.EnemyVisualKind.CERBEROUS) {
            val biteProg = if (isStrike) 0.5f else if (isWindupBlockable || isWindupUnblockable) 0.2f * telegraphProgress else 0f
            drawArmoredDog(
                worldX = worldX,
                worldZ = worldZ,
                yawRadians = yawRadians,
                walkPhase = timeSec * 4.5f,
                biteProgress = biteProg,
                isPreviewSpin = false,
                timeSec = timeSec,
                isCerberous = true,
                scaleOverride = enemy.bodyScale,
                extraEmissive = if (hitFlash > 0.1f || isWindupBlockable || isWindupUnblockable) emissive else floatArrayOf(0.40f, 0.10f, 0.02f)
            )
            return
        }

        if (enemy.visualKind == com.swordslayer.game.data.EnemyVisualKind.SHENDI) {
            drawShendiBoss(
                worldX = worldX,
                worldZ = worldZ,
                yawRadians = yawRadians,
                enemy = enemy,
                aiPhase = aiPhase,
                telegraphProgress = telegraphProgress,
                bossPhase = bossPhase,
                emissive = emissive,
                timeSec = timeSec
            )
            return
        }

        if (enemy.visualKind == com.swordslayer.game.data.EnemyVisualKind.HYDRA) {
            drawDragonBoss(
                worldX = worldX,
                worldZ = worldZ,
                yawRadians = yawRadians,
                enemy = enemy,
                aiPhase = aiPhase,
                telegraphProgress = telegraphProgress,
                bossPhase = bossPhase,
                emissive = emissive,
                timeSec = timeSec,
                isThreeHeadedHydra = true
            )
            return
        }

        if (enemy.isBoss) {
            drawDragonBoss(
                worldX = worldX,
                worldZ = worldZ,
                yawRadians = yawRadians,
                enemy = enemy,
                aiPhase = aiPhase,
                telegraphProgress = telegraphProgress,
                bossPhase = bossPhase,
                emissive = emissive,
                timeSec = timeSec,
                isThreeHeadedHydra = false
            )
            return
        }

        val idleBob = sin(timeSec * 3.2f) * 0.04f
        val lungeZ = when {
            isStrike -> -0.52f
            isStaggered -> 0.28f
            else -> 0f
        }

        mat.pushModel()
        mat.translate(worldX, idleBob, worldZ)
        mat.rotateRad(yawRadians, 0f, 1f, 0f)
        mat.translate(0f, 0f, lungeZ)
        mat.scale(enemy.bodyScale, enemy.bodyScale, enemy.bodyScale)
        if (isStaggered) mat.rotateDeg(18f, 1f, 0f, 0f)

        // Torso & Head
        drawLimb(0f, 1.12f, 0f, 0.17f, 0.72f, 0.16f, enemy.primaryColor, metallic = 0.45f, emissive = emissive)
        drawJoint(0f, 1.68f, 0f, 0.34f, enemy.primaryColor, metallic = 0.35f, emissive = emissive)

        // Legs
        drawArticulatedLimb(-0.16f, 0.78f, 0f, 8f, 0f, 0.11f, 0.76f, enemy.primaryColor, emissive)
        drawArticulatedLimb(0.16f, 0.78f, 0f, -8f, 0f, 0.11f, 0.76f, enemy.primaryColor, emissive)

        // Left Arm + Optional Enemy Shield (raised when guarding)
        val enemyGuardUp = enemy.hasShield && (aiPhase == EnemyAiPhase.IDLE || aiPhase == EnemyAiPhase.RECOVER)
        mat.pushModel()
        mat.translate(-0.27f, 1.42f, 0f)
        if (enemyGuardUp) {
            mat.rotateDeg(-66f, 1f, 0f, 0f)
            mat.rotateDeg(-26f, 0f, 1f, 0f)
        } else {
            mat.rotateDeg(-14f, 1f, 0f, 0f)
        }
        drawLimb(0f, -0.28f, 0f, 0.10f, 0.56f, 0.10f, enemy.primaryColor, metallic = 0.4f, emissive = emissive)
        if (enemy.hasShield) {
            mat.pushModel()
            mat.translate(-0.08f, -0.34f, -0.14f)
            mat.scale(0.11f, 0.62f, 0.48f)
            val enemyShieldColor = if (enemyGuardUp) floatArrayOf(0.75f, 0.80f, 0.88f) else floatArrayOf(0.45f, 0.50f, 0.58f)
            submitMesh(meshes.cube, enemyShieldColor, metallic = 0.82f, emissive = emissive)
            mat.popModel()
        }
        mat.popModel()

        // Right Arm + Weapon with dramatic wind-up raise & strike smash
        mat.pushModel()
        mat.translate(0.27f, 1.42f, 0f)
        val armAngle = when {
            isWindupBlockable || isWindupUnblockable -> 130f * telegraphProgress
            isStrike -> -78f
            else -> -18f
        }
        mat.rotateDeg(armAngle, 1f, 0f, 0f)
        drawLimb(0f, -0.28f, 0f, 0.10f, 0.56f, 0.10f, enemy.primaryColor, metallic = 0.4f, emissive = emissive)

        // Enemy weapon blade
        mat.pushModel()
        mat.translate(0f, -0.52f, -0.05f)
        mat.rotateDeg(-72f, 1f, 0f, 0f)
        mat.scale(1.25f, 1.05f, 1.25f)
        submitMesh(meshes.blade, enemy.weaponColor, metallic = 0.9f, emissive = emissive)
        mat.popModel()

        mat.popModel()
        mat.popModel()
    }

    private fun drawDragonBoss(
        worldX: Float,
        worldZ: Float,
        yawRadians: Float,
        enemy: EnemyDefinition,
        aiPhase: EnemyAiPhase,
        telegraphProgress: Float,
        bossPhase: Int,
        emissive: FloatArray,
        timeSec: Float,
        isThreeHeadedHydra: Boolean = false
    ) {
        val isWindup = aiPhase == EnemyAiPhase.WINDUP_BLOCKABLE || aiPhase == EnemyAiPhase.WINDUP_UNBLOCKABLE
        val isStrike = aiPhase == EnemyAiPhase.STRIKE
        val isStaggered = aiPhase == EnemyAiPhase.STAGGERED

        val hoverBob = sin(timeSec * 3.0f) * 0.06f
        val lungeZ = when {
            isStrike -> -0.58f
            isStaggered -> 0.30f
            else -> 0f
        }
        val scale = (enemy.bodyScale * 0.85f).coerceAtLeast(1.05f)
        val wingFlap = when {
            isWindup -> 36f * telegraphProgress
            isStrike -> -28f
            else -> sin(timeSec * (if (bossPhase == 2) 7.5f else 4.8f)) * 18f
        }
        val bellyColor = if (isThreeHeadedHydra) floatArrayOf(0.40f, 0.90f, 0.98f) else floatArrayOf(0.84f, 0.70f, 0.42f)
        val wingMembraneColor = floatArrayOf(
            (enemy.primaryColor[0] * 0.55f).coerceIn(0.08f, 1f),
            (enemy.primaryColor[1] * 0.45f).coerceIn(0.05f, 1f),
            (enemy.primaryColor[2] * 0.45f).coerceIn(0.08f, 1f)
        )

        mat.pushModel()
        mat.translate(worldX, hoverBob, worldZ)
        mat.rotateRad(yawRadians, 0f, 1f, 0f)
        mat.translate(0f, 0f, lungeZ)
        mat.scale(scale, scale, scale)
        if (isStaggered) mat.rotateDeg(16f, 1f, 0f, 0f)

        // Dragon / Hydra Torso (pitched forward) + Armored Belly Plates
        mat.pushModel()
        mat.translate(0f, 0.96f, 0.06f)
        mat.rotateDeg(-22f, 1f, 0f, 0f)
        mat.pushModel()
        mat.scale(0.58f, 0.54f, 1.08f)
        submitMesh(meshes.cube, enemy.primaryColor, metallic = 0.45f, emissive = emissive)
        mat.popModel()
        mat.pushModel()
        mat.translate(0f, -0.22f, -0.02f)
        mat.scale(0.42f, 0.14f, 0.96f)
        submitMesh(meshes.cube, bellyColor, metallic = 0.25f, emissive = emissive)
        mat.popModel()
        // Dorsal Spine Ridge
        for (i in -1..1) {
            mat.pushModel()
            mat.translate(0f, 0.34f, i * 0.30f)
            mat.scale(0.10f, 0.26f, 0.12f)
            submitMesh(meshes.cone, enemy.weaponColor, metallic = 0.7f, emissive = emissive)
            mat.popModel()
        }
        mat.popModel()

        // Hind Legs & Talons
        drawArticulatedLimb(-0.34f, 0.72f, 0.32f, 14f, -8f, 0.18f, 0.72f, enemy.primaryColor, emissive)
        drawArticulatedLimb(0.34f, 0.72f, 0.32f, 14f, 8f, 0.18f, 0.72f, enemy.primaryColor, emissive)

        // Forelimbs / Claws (Right claw raises & slashes on windup/strike)
        drawArticulatedLimb(-0.36f, 0.94f, -0.26f, -18f, -10f, 0.13f, 0.62f, enemy.primaryColor, emissive)
        val clawAngle = when {
            isWindup -> 115f * telegraphProgress
            isStrike -> -82f
            else -> -22f
        }
        drawArticulatedLimb(0.36f, 0.94f, -0.26f, clawAngle, 10f, 0.14f, 0.64f, enemy.primaryColor, emissive)

        // Sinuous Neck(s) + Sculpted Head, Snout, Jaw, Eyes & Swept Horns (3 heads for Marida)
        val headSpecs = if (isThreeHeadedHydra) {
            listOf(
                Triple(-0.30f, 1.18f, 20f),
                Triple(0f, 1.28f, 0f),
                Triple(0.30f, 1.18f, -20f)
            )
        } else {
            listOf(Triple(0f, 1.24f, 0f))
        }

        headSpecs.forEachIndexed { idx, (nx, ny, nyaw) ->
            mat.pushModel()
            mat.translate(nx, ny, -0.34f)
            mat.rotateDeg(nyaw, 0f, 1f, 0f)
            val neckPitch = when {
                isWindup -> 24f * telegraphProgress
                isStrike -> -32f
                isThreeHeadedHydra -> sin(timeSec * 3.1f + idx * 1.4f) * 6f
                else -> 0f
            }
            mat.rotateDeg(neckPitch, 1f, 0f, 0f)
            val lenScale = if (isThreeHeadedHydra && idx == 1) 1.10f else if (isThreeHeadedHydra) 0.92f else 1.0f
            mat.scale(if (isThreeHeadedHydra) 0.88f else 1.0f, lenScale, if (isThreeHeadedHydra) 0.88f else 1.0f)

            // Neck column
            mat.pushModel()
            mat.translate(0f, 0.26f, -0.10f)
            mat.rotateDeg(26f, 1f, 0f, 0f)
            mat.scale(0.24f, 0.62f, 0.26f)
            submitMesh(meshes.cylinder, enemy.primaryColor, metallic = 0.4f, emissive = emissive)
            mat.popModel()

            // Head & Snout
            mat.pushModel()
            mat.translate(0f, 0.56f, -0.26f)
            mat.pushModel()
            mat.scale(0.36f, 0.28f, 0.42f)
            submitMesh(meshes.cube, enemy.primaryColor, metallic = 0.45f, emissive = emissive)
            mat.popModel()
            // Tapered Upper Snout
            mat.pushModel()
            mat.translate(0f, 0.02f, -0.34f)
            mat.rotateDeg(-90f, 1f, 0f, 0f)
            mat.scale(0.26f, 0.40f, 0.20f)
            submitMesh(meshes.cone, enemy.primaryColor, metallic = 0.45f, emissive = emissive)
            mat.popModel()
            // Articulated Lower Jaw (opens wide when roaring / winding up)
            mat.pushModel()
            mat.translate(0f, -0.10f, -0.16f)
            mat.rotateDeg(if (isWindup || isStrike) 34f else 8f, 1f, 0f, 0f)
            mat.translate(0f, 0f, -0.14f)
            mat.scale(0.20f, 0.09f, 0.34f)
            submitMesh(meshes.cube, bellyColor, metallic = 0.3f, emissive = emissive)
            mat.popModel()
            // Glowing Eyes (Electric cyan for Marida, solar gold for dragons)
            val eyeGlow = if (isThreeHeadedHydra) floatArrayOf(0.35f, 0.90f, 1.0f) else floatArrayOf(1.0f, 0.72f, 0.15f)
            drawJoint(-0.15f, 0.08f, -0.16f, 0.08f, eyeGlow, emissive = eyeGlow)
            drawJoint(0.15f, 0.08f, -0.16f, 0.08f, eyeGlow, emissive = eyeGlow)
            // Twin Swept-Back Horns
            for (side in listOf(-1f, 1f)) {
                mat.pushModel()
                mat.translate(side * 0.14f, 0.20f, 0.10f)
                mat.rotateDeg(-48f, 1f, 0f, 0f)
                mat.rotateDeg(-side * 18f, 0f, 0f, 1f)
                mat.scale(0.10f, 0.48f, 0.10f)
                submitMesh(meshes.cone, enemy.weaponColor, metallic = 0.85f, emissive = emissive)
                mat.popModel()
            }
            mat.popModel()
            mat.popModel()
        }

        // Left & Right Dragon Wings
        for (side in listOf(-1f, 1f)) {
            mat.pushModel()
            mat.translate(side * 0.26f, 1.24f, 0.06f)
            mat.rotateDeg(side * (24f + wingFlap), 0f, 0f, 1f)
            mat.rotateDeg(-side * 16f, 0f, 1f, 0f)
            // Wing bone strut
            mat.pushModel()
            mat.translate(side * 0.52f, 0.24f, 0.04f)
            mat.rotateDeg(-side * 66f, 0f, 0f, 1f)
            mat.scale(0.08f, 1.05f, 0.08f)
            submitMesh(meshes.cylinder, enemy.primaryColor, metallic = 0.45f, emissive = emissive)
            mat.popModel()
            // Wing membrane
            mat.pushModel()
            mat.translate(side * 0.56f, 0.02f, 0.16f)
            mat.scale(1.02f, 0.04f, 0.68f)
            submitMesh(meshes.cube, wingMembraneColor, metallic = 0.2f, emissive = emissive)
            mat.popModel()
            mat.popModel()
        }

        // Segmented Swaying Tail + Tail Spade
        val tailSway = sin(timeSec * 4.2f) * 18f
        mat.pushModel()
        mat.translate(0f, 0.82f, 0.56f)
        mat.rotateDeg(tailSway, 0f, 1f, 0f)
        mat.rotateDeg(-12f, 1f, 0f, 0f)
        mat.pushModel()
        mat.translate(0f, 0f, 0.36f)
        mat.rotateDeg(90f, 1f, 0f, 0f)
        mat.scale(0.20f, 0.72f, 0.20f)
        submitMesh(meshes.cylinder, enemy.primaryColor, metallic = 0.4f, emissive = emissive)
        mat.popModel()
        // Tail blade tip
        mat.pushModel()
        mat.translate(0f, 0.04f, 0.78f)
        mat.rotateDeg(90f, 1f, 0f, 0f)
        mat.scale(1.1f, 0.42f, 1.1f)
        submitMesh(meshes.blade, enemy.weaponColor, metallic = 0.85f, emissive = emissive)
        mat.popModel()
        mat.popModel()

        mat.popModel()
    }

    private fun drawShendiBoss(
        worldX: Float,
        worldZ: Float,
        yawRadians: Float,
        enemy: EnemyDefinition,
        aiPhase: EnemyAiPhase,
        telegraphProgress: Float,
        bossPhase: Int,
        emissive: FloatArray,
        timeSec: Float
    ) {
        val isWindup = aiPhase == EnemyAiPhase.WINDUP_BLOCKABLE || aiPhase == EnemyAiPhase.WINDUP_UNBLOCKABLE
        val isStrike = aiPhase == EnemyAiPhase.STRIKE
        val isStaggered = aiPhase == EnemyAiPhase.STAGGERED

        val hoverBob = sin(timeSec * 3.0f) * 0.06f
        val lungeZ = when {
            isStrike -> -0.58f
            isStaggered -> 0.30f
            else -> 0f
        }
        val scale = (enemy.bodyScale * 0.86f).coerceAtLeast(1.18f)
        val alabaster = floatArrayOf(1.00f, 0.98f, 0.92f)
        val gold = floatArrayOf(0.98f, 0.75f, 0.14f)
        val radiantGold = floatArrayOf(1.00f, 0.94f, 0.54f)
        val solarEmissive = floatArrayOf(
            (emissive[0] + 0.52f).coerceAtMost(1f),
            (emissive[1] + 0.36f).coerceAtMost(1f),
            (emissive[2] + 0.08f).coerceAtMost(1f)
        )
        val bodyEmissive = floatArrayOf(
            (emissive[0] + if (bossPhase == 2) 0.35f else 0.18f).coerceAtMost(1f),
            (emissive[1] + 0.10f).coerceAtMost(1f),
            (emissive[2] + 0.02f).coerceAtMost(1f)
        )
        val eyeGlow = floatArrayOf(0.35f, 0.88f, 1.00f)

        val wingFlap = when {
            isWindup -> 28f * telegraphProgress
            isStrike -> -18f
            else -> sin(timeSec * (if (bossPhase == 2) 6.5f else 3.8f)) * 12f
        }
        val haloSpinDeg = timeSec * (if (bossPhase == 2) 150f else 80f)

        mat.pushModel()
        mat.translate(worldX, hoverBob, worldZ)
        mat.rotateRad(yawRadians, 0f, 1f, 0f)
        mat.translate(0f, 0f, lungeZ)
        mat.scale(scale, scale, scale)
        if (isStaggered) mat.rotateDeg(16f, 1f, 0f, 0f)

        // Armored Torso, Chestplate, Chest Core & Tassets
        drawLimb(0f, 1.18f, 0f, 0.24f, 0.78f, 0.22f, alabaster, metallic = 0.78f, emissive = bodyEmissive)
        mat.pushModel()
        mat.translate(0f, 1.32f, 0f)
        mat.scale(0.46f, 0.42f, 0.28f)
        submitMesh(meshes.cube, gold, metallic = 0.90f, emissive = bodyEmissive)
        mat.popModel()
        drawJoint(0f, 1.33f, -0.15f, 0.14f, eyeGlow, metallic = 0.4f, emissive = eyeGlow)

        for (side in listOf(-1f, 1f)) {
            mat.pushModel()
            mat.translate(side * 0.20f, 0.68f, 0f)
            mat.rotateDeg(side * 7f, 0f, 0f, 1f)
            mat.scale(0.15f, 0.34f, 0.22f)
            submitMesh(meshes.cube, alabaster, metallic = 0.78f, emissive = bodyEmissive)
            mat.popModel()

            mat.pushModel()
            mat.translate(side * 0.32f, 1.54f, 0f)
            mat.rotateDeg(-side * 9f, 0f, 0f, 1f)
            mat.scale(0.22f, 0.18f, 0.26f)
            submitMesh(meshes.cube, gold, metallic = 0.90f, emissive = bodyEmissive)
            mat.popModel()

            mat.pushModel()
            mat.translate(side * 0.38f, 1.70f, 0f)
            mat.rotateDeg(-side * 15f, 0f, 0f, 1f)
            mat.scale(0.09f, 0.24f, 0.09f)
            submitMesh(meshes.cone, radiantGold, metallic = 0.90f, emissive = solarEmissive)
            mat.popModel()
        }

        // Crowned Celestial Helm, Visor & Spinning Solar Halo
        drawJoint(0f, 1.80f, 0f, 0.36f, alabaster, metallic = 0.78f, emissive = bodyEmissive)
        mat.pushModel()
        mat.translate(0f, 1.96f, 0f)
        mat.scale(0.26f, 0.14f, 0.32f)
        submitMesh(meshes.cube, gold, metallic = 0.90f, emissive = bodyEmissive)
        mat.popModel()
        for (side in listOf(-1f, 1f)) {
            mat.pushModel()
            mat.translate(side * 0.13f, 2.08f, 0.02f)
            mat.rotateDeg(-side * 16f, 0f, 0f, 1f)
            mat.scale(0.09f, 0.32f, 0.09f)
            submitMesh(meshes.cone, radiantGold, metallic = 0.90f, emissive = solarEmissive)
            mat.popModel()
        }
        mat.pushModel()
        mat.translate(0f, 1.81f, -0.15f)
        mat.scale(0.23f, 0.065f, 0.09f)
        submitMesh(meshes.cube, eyeGlow, metallic = 0.4f, emissive = eyeGlow)
        mat.popModel()

        // Spinning Floating Halo behind Head
        mat.pushModel()
        mat.translate(0f, 1.92f, 0.22f)
        mat.rotateDeg(haloSpinDeg, 0f, 0f, 1f)
        for (i in 0 until 10) {
            val ang = i * 36f
            mat.pushModel()
            mat.rotateDeg(ang, 0f, 0f, 1f)
            mat.translate(0.54f, 0f, 0f)
            mat.scale(0.08f, 0.16f, 0.06f)
            submitMesh(meshes.cube, radiantGold, metallic = 0.92f, emissive = solarEmissive)
            mat.popModel()
        }
        mat.popModel()

        // Celestial Wing-Blades
        for (side in listOf(-1f, 1f)) {
            mat.pushModel()
            mat.translate(side * 0.22f, 1.44f, 0.16f)
            mat.rotateDeg(side * wingFlap, 0f, 0f, 1f)
            for (i in 0 until 3) {
                mat.pushModel()
                mat.translate(side * (0.42f - i * 0.06f), 0.16f - i * 0.18f, 0.05f)
                mat.rotateDeg(side * (16f - i * 14f), 0f, 0f, 1f)
                mat.scale(0.58f - i * 0.10f, 0.11f, 0.04f)
                submitMesh(meshes.cube, radiantGold, metallic = 0.90f, emissive = solarEmissive)
                mat.popModel()
            }
            mat.popModel()
        }

        // Legs
        drawArticulatedLimb(-0.16f, 0.82f, 0f, 8f, 0f, 0.14f, 0.80f, alabaster, bodyEmissive)
        drawArticulatedLimb(0.16f, 0.82f, 0f, -8f, 0f, 0.14f, 0.80f, alabaster, bodyEmissive)

        // Left Arm + Celestial Orb
        mat.pushModel()
        mat.translate(-0.32f, 1.48f, 0f)
        mat.rotateDeg(-18f, 1f, 0f, 0f)
        drawLimb(0f, -0.28f, 0f, 0.11f, 0.62f, 0.11f, alabaster, metallic = 0.78f, emissive = bodyEmissive)
        drawJoint(-0.04f, -0.64f, -0.10f, 0.22f, eyeGlow, metallic = 0.4f, emissive = eyeGlow)
        mat.popModel()

        // Right Arm + Radiant Celestial Greatsword
        mat.pushModel()
        mat.translate(0.32f, 1.48f, 0f)
        val armAngle = when {
            isWindup -> 130f * telegraphProgress
            isStrike -> -78f
            else -> -18f
        }
        mat.rotateDeg(armAngle, 1f, 0f, 0f)
        drawLimb(0f, -0.28f, 0f, 0.11f, 0.62f, 0.11f, alabaster, metallic = 0.78f, emissive = bodyEmissive)
        mat.pushModel()
        mat.translate(0f, -0.54f, -0.12f)
        mat.rotateDeg(-72f, 1f, 0f, 0f)
        drawLimb(0f, 0.02f, 0f, 0.36f, 0.06f, 0.09f, gold, metallic = 0.90f, emissive = bodyEmissive)
        mat.scale(1.50f, 1.55f, 1.50f)
        submitMesh(meshes.blade, radiantGold, metallic = 0.92f, emissive = solarEmissive)
        mat.popModel()
        mat.popModel()

        mat.popModel()
    }

    private fun drawArticulatedLimb(
        px: Float, py: Float, pz: Float,
        rotXDeg: Float, rotZDeg: Float,
        thickness: Float, length: Float,
        color: FloatArray,
        emissive: FloatArray = floatArrayOf(0f, 0f, 0f)
    ) {
        mat.pushModel()
        mat.translate(px, py, pz)
        mat.rotateDeg(rotXDeg, 1f, 0f, 0f)
        mat.rotateDeg(rotZDeg, 0f, 0f, 1f)
        drawLimb(0f, -length * 0.5f, 0f, thickness, length, thickness, color, metallic = 0.25f, emissive = emissive)
        mat.popModel()
    }

    private fun drawLimb(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        color: FloatArray,
        metallic: Float = 0.2f,
        emissive: FloatArray = floatArrayOf(0f, 0f, 0f)
    ) {
        mat.pushModel()
        mat.translate(x, y, z)
        mat.scale(sx, sy, sz)
        submitMesh(meshes.cylinder, color, metallic, emissive)
        mat.popModel()
    }

    private fun drawJoint(
        x: Float, y: Float, z: Float,
        diameter: Float,
        color: FloatArray,
        metallic: Float = 0.2f,
        emissive: FloatArray = floatArrayOf(0f, 0f, 0f)
    ) {
        mat.pushModel()
        mat.translate(x, y, z)
        mat.scale(diameter, diameter, diameter)
        submitMesh(meshes.sphere, color, metallic, emissive)
        mat.popModel()
    }

    private fun submitMesh(
        mesh: MeshBuffer,
        color: FloatArray,
        metallic: Float = 0.3f,
        emissive: FloatArray = floatArrayOf(0f, 0f, 0f)
    ) {
        GLES30.glUniformMatrix4fv(shader.uMvpLoc, 1, false, mat.computeMvp(), 0)
        GLES30.glUniformMatrix4fv(shader.uModelLoc, 1, false, mat.model, 0)
        GLES30.glUniform3fv(shader.uBaseColorLoc, 1, color, 0)
        GLES30.glUniform3fv(shader.uAccentColorLoc, 1, color, 0)
        GLES30.glUniform3fv(shader.uEmissiveColorLoc, 1, emissive, 0)
        GLES30.glUniform1f(shader.uMetallicLoc, metallic)
        GLES30.glUniform1i(shader.uTextureModeLoc, -1)
        mesh.draw()
    }
}
