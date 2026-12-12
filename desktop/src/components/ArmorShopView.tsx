import React, { useState } from 'react';
import { ArrowLeft, Check, Cpu, Crown, Dog, Flame, Gem, Lock, Shield, Sparkles, Zap } from 'lucide-react';
import {
  ARMORED_DOG_COST,
  ARMOR_TIERS,
  ArmorTier,
  BASE_ARMOR_TIERS,
  BASE_DOG_DAMAGE,
  BASE_DOG_HP,
  CERBEROUS_DAMAGE,
  CERBEROUS_HP,
  DogId,
  LEVELS,
  MARIDA_COMPANION_DAMAGE,
  MARIDA_COMPANION_HP,
  NANITE_REGEN_DELAY_SEC,
  NANITE_REGEN_HEAL_HP,
  PET_ATTACK_INTERVAL_SEC,
  PlayerProgress,
  SHADOW_FORM_EVADE_CHANCE,
  getArmorPrerequisite,
  getDogArmorPrice,
  getPlayerStats,
  hasAllBaseArmors,
  isArmorUnlockedToBuy,
  isDogArmorUnlockedToBuy,
} from '../types/game';
import { ThreeViewport } from './ThreeViewport';

interface ArmorShopViewProps {
  progress: PlayerProgress;
  onPurchaseArmor: (armor: ArmorTier) => void;
  onEquipArmor: (armorId: string | null) => void;
  onPurchaseDogArmor: (armor: ArmorTier) => void;
  onEquipDogArmor: (armorId: string | null) => void;
  onPurchaseDog: () => void;
  onSelectDog: (dogId: DogId | null) => void;
  onOpenClassShop?: () => void;
  onBackToMap: () => void;
}

export const ArmorShopView: React.FC<ArmorShopViewProps> = ({
  progress,
  onPurchaseArmor,
  onEquipArmor,
  onPurchaseDogArmor,
  onEquipDogArmor,
  onPurchaseDog,
  onSelectDog,
  onOpenClassShop,
  onBackToMap,
}) => {
  const [armorTarget, setArmorTarget] = useState<'hero' | 'dog'>('hero');
  const stats = getPlayerStats(progress);
  const ownedIds = progress.ownedArmorIds ?? [];
  const ownedDogIds = progress.ownedDogArmorIds ?? [];
  const ownedBaseCount = BASE_ARMOR_TIERS.filter((a) => ownedIds.includes(a.id)).length;
  const ownedDogBaseCount = BASE_ARMOR_TIERS.filter((a) => ownedDogIds.includes(a.id)).length;
  const allBaseOwned = hasAllBaseArmors(ownedIds);
  const allDogBaseOwned = hasAllBaseArmors(ownedDogIds);
  const godArmor = ARMOR_TIERS.find((a) => a.isGodArmor) ?? null;
  const naniteArmor = ARMOR_TIERS.find((a) => a.isNaniteArmor) ?? null;
  const shadowArmor = ARMOR_TIERS.find((a) => a.isShadowArmor) ?? null;
  const imortalArmor = ARMOR_TIERS.find((a) => a.isImortalArmor) ?? null;

  return (
    <div className="max-w-6xl mx-auto px-6 py-8">
      <div className="flex flex-wrap items-center justify-between gap-4 pb-6 border-b border-white/10">
        <div className="flex items-center gap-4">
          <button
            onClick={onBackToMap}
            className="inline-flex items-center gap-2 px-3 py-2 text-sm font-medium text-slate-200 rounded-lg border border-white/10 hover:bg-white/5 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <ArrowLeft className="w-4 h-4" />
            Level Map
          </button>
          <div>
            <h1 className="text-2xl font-bold text-slate-100">Armor &amp; Companions</h1>
            <p className="text-sm text-slate-400">
              Buy Hero Armor and Dog Armor separately — forge base tiers in order (Wood → Iron → Diamond → Dragon-Scale → Athenite), combine 5 for God Armor, or unlock special armors.
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2 text-sm text-slate-200 tabular-nums">
          <Gem className="w-4 h-4 text-sky-400" />
          <span className="font-bold text-base">{progress.gems.toLocaleString()}</span>
          <span className="text-slate-400">Gems Available</span>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 mt-8 items-stretch">
        {/* Live 3D Hero Armor Preview */}
        <div className="lg:col-span-5 flex flex-col rounded-xl border border-white/10 bg-[#0d1018] overflow-hidden min-h-[380px]">
          <div className="flex-1 relative min-h-[320px]">
            <ThreeViewport
              mode="forge"
              level={LEVELS[0]}
              playerGridPos={LEVELS[0].startPos}
              facing={0}
              defeatedTiles={[]}
              collectedGemTiles={[]}
              progress={progress}
              combat={{
                active: false,
                tileKey: '',
                enemy: null,
                enemyHp: 0,
                enemyMaxHp: 1,
                bossPhase: 1,
                dogHp: stats.dogMaxHp,
                dogMaxHp: stats.dogMaxHp,
                isBlocking: false,
                dodgeSide: 0,
                dodgeProgress: 0,
                slashProgress: 0,
                slashDir: 1,
                cooldownRatio: 0,
                megaChargeProgress: 0,
                isMegaSlashing: false,
                aiPhase: 'IDLE',
                telegraphProgress: 0,
                enemyHitFlash: 0,
                playerHitFlash: 0,
                dogBiteProgress: 0,
                feedbackText: '',
              }}
            />
          </div>
          <div className="px-4 py-3 border-t border-white/10 flex flex-wrap items-center justify-between gap-2 text-xs text-slate-300 tabular-nums">
            <span>
              Hero: {stats.equippedArmor ? stats.equippedArmor.displayName : 'Base Skin'} ({Math.round(stats.armorReduction * 100)}% DR)
              {stats.dogName
                ? ` · ${stats.dogName}: ${stats.equippedDogArmor ? stats.equippedDogArmor.displayName : 'No Dog Armor'} (${Math.round(stats.dogArmorReduction * 100)}% DR)`
                : ''}
            </span>
            <span>
              Hero Max HP: {stats.maxHpDisplay}
              {stats.dogName ? ` · ${stats.dogName} HP: ${stats.dogMaxHp.toLocaleString()}` : ''}
            </span>
          </div>
        </div>

        {/* Armor Inventory & Tiers */}
        <div className="lg:col-span-7 space-y-3">

          {/* Armored War Dog Companion */}
          {(() => {
            const ownsDog = Boolean(progress.ownsArmoredDog);
            const dogEquipped = stats.activeDogId === 'base';
            const canAffordDog = progress.gems >= ARMORED_DOG_COST;

            return (
              <div
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  dogEquipped
                    ? 'bg-[#172133] border-sky-400'
                    : 'bg-[#121621] border-white/10'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-lg bg-sky-500/15 border border-sky-400/50 flex items-center justify-center shrink-0">
                    <Dog className="w-5 h-5 text-sky-300" />
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="text-sm font-semibold text-sky-300">
                        Rexy (Armored War Dog)
                      </span>
                      <span className="text-[11px] font-semibold text-amber-300">
                        · Battle Companion
                      </span>
                    </div>
                    <div className="text-xs text-slate-300 mt-0.5 tabular-nums">
                      {(BASE_DOG_HP + (stats.equippedDogArmor?.bonusHp ?? 0)).toLocaleString()} HP · {BASE_DOG_DAMAGE} DMG every {PET_ATTACK_INTERVAL_SEC.toFixed(1)}s (-45% ATK SPD) · Armor: {stats.equippedDogArmor ? stats.equippedDogArmor.displayName : 'None'}
                    </div>
                  </div>
                </div>

                <div className="shrink-0">
                  {ownsDog ? (
                    <button
                      onClick={() => onSelectDog(dogEquipped ? null : 'base')}
                      className={`px-3.5 py-2 rounded-lg border text-xs font-semibold cursor-pointer transition-colors ${
                        dogEquipped
                          ? 'border-sky-400 bg-sky-500/20 text-sky-300 hover:bg-sky-500/30'
                          : 'border-white/15 text-slate-200 hover:bg-white/5'
                      }`}
                    >
                      {dogEquipped ? 'Equipped (Rest)' : 'Equip'}
                    </button>
                  ) : (
                    <button
                      onClick={onPurchaseDog}
                      disabled={!canAffordDog}
                      className="px-4 py-2 rounded-lg bg-sky-500 text-slate-950 text-xs font-bold hover:bg-sky-400 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                    >
                      Buy ({ARMORED_DOG_COST} Gems)
                    </button>
                  )}
                </div>
              </div>
            );
          })()}

          {/* Cerberous (3-Headed Fire Dog) Companion */}
          {(() => {
            const ownsCerberous = Boolean(progress.ownsCerberous);
            const cerbEquipped = stats.activeDogId === 'cerberous';

            return (
              <div
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  cerbEquipped
                    ? 'bg-[#2a1410] border-orange-400'
                    : ownsCerberous
                      ? 'bg-[#1a1212] border-orange-500/40'
                      : 'bg-[#0e1118] border-white/5 opacity-80'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-lg bg-orange-500/15 border border-orange-400/50 flex items-center justify-center shrink-0">
                    {ownsCerberous ? (
                      <Flame className="w-5 h-5 text-orange-400" />
                    ) : (
                      <Lock className="w-4 h-4 text-slate-400" />
                    )}
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="text-sm font-semibold text-orange-300">
                        Cerberous
                      </span>
                      <span className="text-[11px] font-semibold text-amber-300">
                        · 3-Headed Fire Dog
                      </span>
                    </div>
                    <div className="text-xs text-slate-300 mt-0.5 tabular-nums">
                      {(CERBEROUS_HP + (stats.equippedDogArmor?.bonusHp ?? 0)).toLocaleString()} HP · {CERBEROUS_DAMAGE.toLocaleString()} DMG every {PET_ATTACK_INTERVAL_SEC.toFixed(1)}s (-45% ATK SPD) · Armor: {stats.equippedDogArmor ? stats.equippedDogArmor.displayName : 'None'}
                    </div>
                    {!ownsCerberous && (
                      <div className="text-[11px] text-orange-300/90 mt-0.5">
                        Locked · Defeat Marida &amp; Cerberous in the Final Boss (Stage 16)
                      </div>
                    )}
                  </div>
                </div>

                <div className="shrink-0">
                  {ownsCerberous ? (
                    <button
                      onClick={() => onSelectDog(cerbEquipped ? null : 'cerberous')}
                      className={`px-3.5 py-2 rounded-lg border text-xs font-semibold cursor-pointer transition-colors ${
                        cerbEquipped
                          ? 'border-orange-400 bg-orange-500/20 text-orange-200 hover:bg-orange-500/30'
                          : 'border-orange-400/50 text-orange-200 hover:bg-orange-500/10'
                      }`}
                    >
                      {cerbEquipped ? 'Equipped (Rest)' : 'Equip'}
                    </button>
                  ) : (
                    <button
                      disabled
                      className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-slate-800/90 text-slate-400 text-xs font-semibold cursor-not-allowed"
                    >
                      <Lock className="w-3.5 h-3.5" />
                      Boss Reward
                    </button>
                  )}
                </div>
              </div>
            );
          })()}

          {/* Marida (3-Headed Lightning Hydra) Companion */}
          {(() => {
            const ownsMarida = Boolean(progress.ownsMarida);
            const maridaEquipped = stats.activeDogId === 'marida';

            return (
              <div
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  maridaEquipped
                    ? 'bg-[#0e1f33] border-sky-400'
                    : ownsMarida
                      ? 'bg-[#101827] border-sky-500/40'
                      : 'bg-[#0e1118] border-white/5 opacity-80'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-lg bg-sky-500/15 border border-sky-400/50 flex items-center justify-center shrink-0">
                    {ownsMarida ? (
                      <Zap className="w-5 h-5 text-sky-300" />
                    ) : (
                      <Lock className="w-4 h-4 text-slate-400" />
                    )}
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="text-sm font-semibold text-sky-300">
                        Marida
                      </span>
                      <span className="text-[11px] font-semibold text-cyan-300">
                        · 3-Headed Lightning Hydra
                      </span>
                    </div>
                    <div className="text-xs text-slate-300 mt-0.5 tabular-nums">
                      {(MARIDA_COMPANION_HP + (stats.equippedDogArmor?.bonusHp ?? 0)).toLocaleString()} HP · {MARIDA_COMPANION_DAMAGE.toLocaleString()} DMG every {PET_ATTACK_INTERVAL_SEC.toFixed(1)}s (-45% ATK SPD) · Armor: {stats.equippedDogArmor ? stats.equippedDogArmor.displayName : 'None'}
                    </div>
                    {!ownsMarida && (
                      <div className="text-[11px] text-sky-300/90 mt-0.5">
                        Locked · Beat Shendi in the God Challenge (Stage 17)
                      </div>
                    )}
                  </div>
                </div>

                <div className="shrink-0">
                  {ownsMarida ? (
                    <button
                      onClick={() => onSelectDog(maridaEquipped ? null : 'marida')}
                      className={`px-3.5 py-2 rounded-lg border text-xs font-semibold cursor-pointer transition-colors ${
                        maridaEquipped
                          ? 'border-sky-400 bg-sky-500/20 text-sky-200 hover:bg-sky-500/30'
                          : 'border-sky-400/50 text-sky-200 hover:bg-sky-500/10'
                      }`}
                    >
                      {maridaEquipped ? 'Equipped (Rest)' : 'Equip'}
                    </button>
                  ) : (
                    <button
                      disabled
                      className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-slate-800/90 text-slate-400 text-xs font-semibold cursor-not-allowed"
                    >
                      <Lock className="w-3.5 h-3.5" />
                      Shendi Reward
                    </button>
                  )}
                </div>
              </div>
            );
          })()}

          {/* Hero Armor vs Dog Armor Mode Toggle */}
          <div className="grid grid-cols-2 gap-2 pt-1">
            <button
              onClick={() => setArmorTarget('hero')}
              className={`px-4 py-2.5 rounded-xl border text-left transition-colors cursor-pointer ${
                armorTarget === 'hero'
                  ? 'bg-amber-500/15 border-amber-400 text-amber-200'
                  : 'bg-[#121621] border-white/10 text-slate-300 hover:bg-white/5'
              }`}
            >
              <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider">
                <Shield className="w-3.5 h-3.5" />
                Hero Armor
              </div>
              <div className="text-[11px] text-slate-400 mt-0.5 truncate">
                Equipped: {stats.equippedArmor ? stats.equippedArmor.displayName : 'Base Skin'}
              </div>
            </button>
            <button
              onClick={() => setArmorTarget('dog')}
              className={`px-4 py-2.5 rounded-xl border text-left transition-colors cursor-pointer ${
                armorTarget === 'dog'
                  ? 'bg-sky-500/15 border-sky-400 text-sky-200'
                  : 'bg-[#121621] border-white/10 text-slate-300 hover:bg-white/5'
              }`}
            >
              <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider">
                <Dog className="w-3.5 h-3.5" />
                Dog Armor (Separate)
              </div>
              <div className="text-[11px] text-slate-400 mt-0.5 truncate">
                Equipped: {stats.equippedDogArmor ? stats.equippedDogArmor.displayName : 'No Dog Armor'}
              </div>
            </button>
          </div>

          {armorTarget === 'hero' ? (
            <>
              {/* Hero Base Skin Card */}
              <div
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  !stats.equippedArmor
                    ? 'bg-[#1a2232] border-sky-400'
                    : 'bg-[#121621] border-white/10'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-lg bg-slate-800 border border-white/10 flex items-center justify-center shrink-0">
                    <Shield className="w-5 h-5 text-slate-300" />
                  </div>
                  <div>
                    <div className="text-sm font-semibold text-slate-100">Base Skin</div>
                    <div className="text-xs text-slate-400 mt-0.5 tabular-nums">
                      300 Base Max HP · Standard Explorer Outfit
                    </div>
                  </div>
                </div>

                {!stats.equippedArmor ? (
                  <span className="inline-flex items-center gap-1 text-xs font-semibold text-sky-400 shrink-0">
                    <Check className="w-4 h-4" /> Equipped
                  </span>
                ) : (
                  <button
                    onClick={() => onEquipArmor(null)}
                    className="px-3.5 py-2 rounded-lg border border-white/15 text-xs font-semibold text-slate-200 hover:bg-white/5 transition-colors cursor-pointer shrink-0"
                  >
                    Equip
                  </button>
                )}
              </div>

              {/* 5 Sequential Base Armor Shop Tiers (Hero) */}
              {BASE_ARMOR_TIERS.map((armor) => {
            const owned = ownedIds.includes(armor.id);
            const equipped = owned && progress.equippedArmorId === armor.id;
            const prereq = getArmorPrerequisite(armor);
            const prereqMet = isArmorUnlockedToBuy(armor, ownedIds);
            const canAfford = progress.gems >= armor.priceGems;
            const reductionPct = Math.round(armor.damageReduction * 100);

            return (
              <div
                key={armor.id}
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  equipped
                    ? 'bg-[#1a2130]'
                    : !owned && !prereqMet
                      ? 'bg-[#0e1118] border-white/5 opacity-75'
                      : 'bg-[#121621] border-white/10'
                }`}
                style={equipped ? { borderColor: armor.trimHex } : undefined}
              >
                <div className="flex items-center gap-3.5">
                  <div
                    className="w-10 h-10 rounded-lg border flex items-center justify-center shrink-0"
                    style={{
                      backgroundColor: `${armor.primaryHex}33`,
                      borderColor: `${armor.trimHex}80`,
                    }}
                  >
                    {!owned && !prereqMet ? (
                      <Lock className="w-4 h-4 text-slate-400" />
                    ) : (
                      <Shield className="w-5 h-5" style={{ color: armor.trimHex }} />
                    )}
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="text-sm font-semibold" style={{ color: armor.trimHex }}>
                        {armor.displayName}
                      </span>
                      {armor.isFinalArmor && (
                        <span className="text-[11px] font-semibold text-amber-300">
                          · Final Shop Armor
                        </span>
                      )}
                    </div>
                    <div className="text-xs text-slate-300 mt-0.5 tabular-nums">
                      +{armor.bonusHp} Max HP · -{reductionPct}% Incoming DMG (Hero)
                    </div>
                    {!owned && !prereqMet && prereq && (
                      <div className="text-[11px] text-amber-400/90 mt-0.5">
                        Locked · Buy {prereq.displayName} first
                      </div>
                    )}
                  </div>
                </div>

                <div className="shrink-0">
                  {equipped ? (
                    <span
                      className="inline-flex items-center gap-1 text-xs font-semibold"
                      style={{ color: armor.trimHex }}
                    >
                      <Check className="w-4 h-4" /> Equipped
                    </span>
                  ) : owned ? (
                    <button
                      onClick={() => onEquipArmor(armor.id)}
                      className="px-3.5 py-2 rounded-lg border text-xs font-semibold hover:bg-white/5 transition-colors cursor-pointer"
                      style={{ borderColor: armor.trimHex, color: armor.trimHex }}
                    >
                      Equip
                    </button>
                  ) : !prereqMet ? (
                    <button
                      disabled
                      className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-slate-800/90 text-slate-400 text-xs font-semibold cursor-not-allowed tabular-nums"
                    >
                      <Lock className="w-3.5 h-3.5" />
                      {armor.priceGems} Gems
                    </button>
                  ) : (
                    <button
                      onClick={() => onPurchaseArmor(armor)}
                      disabled={!canAfford}
                      className="px-4 py-2 rounded-lg bg-amber-500 text-slate-950 text-xs font-bold hover:bg-amber-400 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                    >
                      Buy ({armor.priceGems} Gems)
                    </button>
                  )}
                </div>
              </div>
            );
          })}

          {/* Divine Fusion: God Armor (Combine all 5 armors + 500 Gems -> +500 HP, -85% Incoming Damage) */}
          {godArmor && (() => {
            const owned = ownedIds.includes(godArmor.id);
            const equipped = owned && progress.equippedArmorId === godArmor.id;
            const canAfford = progress.gems >= godArmor.priceGems;

            return (
              <div
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  equipped
                    ? 'bg-[#261f0f] border-yellow-300'
                    : allBaseOwned || owned
                      ? 'bg-[#1c170d] border-amber-400/60'
                      : 'bg-[#10121a] border-white/10 opacity-85'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-lg border border-yellow-300/60 bg-amber-500/20 flex items-center justify-center shrink-0">
                    {!owned && !allBaseOwned ? (
                      <Lock className="w-4 h-4 text-amber-300/70" />
                    ) : (
                      <Crown className="w-5 h-5 text-yellow-300" />
                    )}
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="text-sm font-bold text-yellow-200">
                        {godArmor.displayName}
                      </span>
                      <span className="text-[11px] font-semibold text-amber-300">
                        · Divine Fusion
                      </span>
                    </div>
                    <div className="text-xs text-amber-100/90 mt-0.5 tabular-nums">
                      +{godArmor.bonusHp} Max HP · -85% Incoming DMG (Hero)
                    </div>
                    {!owned && (
                      <div className="text-[11px] text-amber-300/90 mt-0.5 tabular-nums">
                        {allBaseOwned
                          ? 'All 5 armors owned — ready to combine for 500 Gems!'
                          : `Combine all 5 armors (${ownedBaseCount}/5 owned) + 500 Gems`}
                      </div>
                    )}
                  </div>
                </div>

                <div className="shrink-0">
                  {equipped ? (
                    <span className="inline-flex items-center gap-1 text-xs font-semibold text-yellow-300">
                      <Check className="w-4 h-4" /> Equipped
                    </span>
                  ) : owned ? (
                    <button
                      onClick={() => onEquipArmor(godArmor.id)}
                      className="px-3.5 py-2 rounded-lg border border-yellow-300 text-xs font-semibold text-yellow-200 hover:bg-yellow-500/10 transition-colors cursor-pointer"
                    >
                      Equip
                    </button>
                  ) : !allBaseOwned ? (
                    <button
                      disabled
                      className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-slate-800/90 text-slate-400 text-xs font-semibold cursor-not-allowed tabular-nums"
                    >
                      <Lock className="w-3.5 h-3.5" />
                      {ownedBaseCount}/5 Armors
                    </button>
                  ) : (
                    <button
                      onClick={() => onPurchaseArmor(godArmor)}
                      disabled={!canAfford}
                      className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-yellow-400 text-slate-950 text-xs font-bold hover:bg-yellow-300 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                    >
                      <Sparkles className="w-3.5 h-3.5" />
                      Combine ({godArmor.priceGems} Gems)
                    </button>
                  )}
                </div>
              </div>
            );
          })()}

          {/* Nanite Armor (499 Gems -> +750 HP, -90% Incoming Damage, +100 HP repair 15s after hit) */}
          {naniteArmor && (() => {
            const owned = ownedIds.includes(naniteArmor.id);
            const equipped = owned && progress.equippedArmorId === naniteArmor.id;
            const canAfford = progress.gems >= naniteArmor.priceGems;

            return (
              <div
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  equipped
                    ? 'bg-[#0c2123] border-teal-300'
                    : 'bg-[#0e191e] border-teal-500/45'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-lg border border-teal-400/60 bg-teal-500/15 flex items-center justify-center shrink-0">
                    <Cpu className="w-5 h-5 text-teal-300" />
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="text-sm font-bold text-teal-300">
                        {naniteArmor.displayName}
                      </span>
                      <span className="text-[11px] font-semibold text-emerald-300">
                        · Nano-Repair Tech
                      </span>
                    </div>
                    <div className="text-xs text-teal-100/90 mt-0.5 tabular-nums">
                      +{naniteArmor.bonusHp} Max HP · -90% Incoming DMG (Hero)
                    </div>
                    <div className="text-[11px] text-teal-300/90 mt-0.5 tabular-nums">
                      Special Ability: When hit, waits {NANITE_REGEN_DELAY_SEC}s then restores +{NANITE_REGEN_HEAL_HP} HP
                    </div>
                  </div>
                </div>

                <div className="shrink-0">
                  {equipped ? (
                    <span className="inline-flex items-center gap-1 text-xs font-semibold text-teal-300">
                      <Check className="w-4 h-4" /> Equipped
                    </span>
                  ) : owned ? (
                    <button
                      onClick={() => onEquipArmor(naniteArmor.id)}
                      className="px-3.5 py-2 rounded-lg border border-teal-300 text-xs font-semibold text-teal-200 hover:bg-teal-500/10 transition-colors cursor-pointer"
                    >
                      Equip
                    </button>
                  ) : (
                    <button
                      onClick={() => onPurchaseArmor(naniteArmor)}
                      disabled={!canAfford}
                      className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-teal-400 text-slate-950 text-xs font-bold hover:bg-teal-300 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                    >
                      <Cpu className="w-3.5 h-3.5" />
                      Buy ({naniteArmor.priceGems} Gems)
                    </button>
                  )}
                </div>
              </div>
            );
          })()}

          {/* Shadow Armor (Ninja Class Exclusive -> +1,000 HP, -50% Incoming Damage) */}
          {shadowArmor && (() => {
            const owned = ownedIds.includes(shadowArmor.id);
            const equipped = owned && progress.equippedArmorId === shadowArmor.id;

            return (
              <div
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  equipped
                    ? 'bg-[#19122b] border-purple-400'
                    : owned
                      ? 'bg-[#141122] border-purple-500/45'
                      : 'bg-[#0e1118] border-white/10 opacity-85'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-lg border border-purple-400/60 bg-purple-500/15 flex items-center justify-center shrink-0">
                    {owned ? (
                      <Sparkles className="w-5 h-5 text-purple-300" />
                    ) : (
                      <Lock className="w-4 h-4 text-slate-400" />
                    )}
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="text-sm font-bold text-purple-300">
                        {shadowArmor.displayName}
                      </span>
                      <span className="text-[11px] font-semibold text-amber-300">
                        · Ninja Class Exclusive
                      </span>
                    </div>
                    <div className="text-xs text-purple-100/90 mt-0.5 tabular-nums">
                      +{shadowArmor.bonusHp.toLocaleString()} Max HP · -50% Incoming DMG (Hero)
                    </div>
                    <div className="text-[11px] text-purple-300 mt-0.5 tabular-nums">
                      Special Ability: {Math.round(SHADOW_FORM_EVADE_CHANCE * 100)}% chance you turn into a shadow &amp; can&apos;t be hit
                    </div>
                    {!owned && (
                      <div className="text-[11px] text-purple-300/80 mt-0.5">
                        Unlock via Ninja Class in the Class Shop (99,999 Gems)
                      </div>
                    )}
                  </div>
                </div>

                <div className="shrink-0">
                  {equipped ? (
                    <span className="inline-flex items-center gap-1 text-xs font-semibold text-purple-300">
                      <Check className="w-4 h-4" /> Equipped
                    </span>
                  ) : owned ? (
                    <button
                      onClick={() => onEquipArmor(shadowArmor.id)}
                      className="px-3.5 py-2 rounded-lg border border-purple-400 text-xs font-semibold text-purple-200 hover:bg-purple-500/10 transition-colors cursor-pointer"
                    >
                      Equip
                    </button>
                  ) : onOpenClassShop ? (
                    <button
                      onClick={onOpenClassShop}
                      className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-purple-500/20 border border-purple-400/60 text-purple-200 text-xs font-semibold hover:bg-purple-500/30 transition-colors cursor-pointer"
                    >
                      Class Shop
                    </button>
                  ) : (
                    <button
                      disabled
                      className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-slate-800/90 text-slate-400 text-xs font-semibold cursor-not-allowed"
                    >
                      <Lock className="w-3.5 h-3.5" />
                      Ninja Class
                    </button>
                  )}
                </div>
              </div>
            );
          })()}

          {/* Imortal Armor (999,999,999,999 Gems -> +2,500 HP, -100% Incoming Damage) */}
          {imortalArmor && (() => {
            const owned = ownedIds.includes(imortalArmor.id);
            const equipped = owned && progress.equippedArmorId === imortalArmor.id;
            const canAfford = progress.gems >= imortalArmor.priceGems;

            return (
              <div
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  equipped
                    ? 'bg-[#0b1f2e] border-sky-300'
                    : 'bg-[#0c1522] border-sky-400/50'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-lg border border-sky-300/70 bg-sky-400/15 flex items-center justify-center shrink-0">
                    <Crown className="w-5 h-5 text-sky-300" />
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="text-sm font-bold text-sky-200">
                        {imortalArmor.displayName}
                      </span>
                      <span className="text-[11px] font-semibold text-cyan-300">
                        · Eternal Immunity
                      </span>
                    </div>
                    <div className="text-xs text-sky-100/90 mt-0.5 tabular-nums">
                      +{imortalArmor.bonusHp.toLocaleString()} Max HP · -100% Incoming DMG (Hero)
                    </div>
                    <div className="text-[11px] text-cyan-300/90 mt-0.5 tabular-nums">
                      Special Ability: Negates 100% of all enemy &amp; boss damage (-0 DMG taken)
                    </div>
                  </div>
                </div>

                <div className="shrink-0">
                  {equipped ? (
                    <span className="inline-flex items-center gap-1 text-xs font-semibold text-sky-300">
                      <Check className="w-4 h-4" /> Equipped
                    </span>
                  ) : owned ? (
                    <button
                      onClick={() => onEquipArmor(imortalArmor.id)}
                      className="px-3.5 py-2 rounded-lg border border-sky-300 text-xs font-semibold text-sky-200 hover:bg-sky-500/10 transition-colors cursor-pointer"
                    >
                      Equip
                    </button>
                  ) : (
                    <button
                      onClick={() => onPurchaseArmor(imortalArmor)}
                      disabled={!canAfford}
                      className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-sky-300 text-slate-950 text-xs font-bold hover:bg-sky-200 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                    >
                      <Crown className="w-3.5 h-3.5" />
                      Buy ({imortalArmor.priceGems.toLocaleString()} Gems)
                    </button>
                  )}
                </div>
              </div>
            );
          })()}
            </>
          ) : (
            <>
              {/* Dog Unarmored Standard Fur Card */}
              <div
                className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                  !stats.equippedDogArmor
                    ? 'bg-[#1a2232] border-sky-400'
                    : 'bg-[#121621] border-white/10'
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-lg bg-slate-800 border border-white/10 flex items-center justify-center shrink-0">
                    <Dog className="w-5 h-5 text-slate-300" />
                  </div>
                  <div>
                    <div className="text-sm font-semibold text-slate-100">No Dog Armor</div>
                    <div className="text-xs text-slate-400 mt-0.5 tabular-nums">
                      Standard Companion Plating · Buy &amp; equip dog armors separately below
                    </div>
                  </div>
                </div>

                {!stats.equippedDogArmor ? (
                  <span className="inline-flex items-center gap-1 text-xs font-semibold text-sky-400 shrink-0">
                    <Check className="w-4 h-4" /> Equipped
                  </span>
                ) : (
                  <button
                    onClick={() => onEquipDogArmor(null)}
                    className="px-3.5 py-2 rounded-lg border border-white/15 text-xs font-semibold text-slate-200 hover:bg-white/5 transition-colors cursor-pointer shrink-0"
                  >
                    Equip
                  </button>
                )}
              </div>

              {!stats.activeDogId && (
                <div className="px-4 py-2.5 rounded-xl border border-amber-400/30 bg-amber-500/10 text-xs text-amber-200">
                  Tip: Buy or summon Rexy, Cerberous, or Marida above to deploy your armored companion in battle and see its armor in 3D preview.
                </div>
              )}

              {/* 5 Sequential Base Armor Tiers for Dog */}
              {BASE_ARMOR_TIERS.map((armor) => {
                const owned = ownedDogIds.includes(armor.id);
                const equipped = owned && progress.equippedDogArmorId === armor.id;
                const prereq = getArmorPrerequisite(armor);
                const prereqMet = isDogArmorUnlockedToBuy(armor, ownedDogIds);
                const canAfford = progress.gems >= armor.priceGems;
                const reductionPct = Math.round(armor.damageReduction * 100);

                return (
                  <div
                    key={`dog-${armor.id}`}
                    className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                      equipped
                        ? 'bg-[#1a2130]'
                        : !owned && !prereqMet
                          ? 'bg-[#0e1118] border-white/5 opacity-75'
                          : 'bg-[#121621] border-white/10'
                    }`}
                    style={equipped ? { borderColor: armor.trimHex } : undefined}
                  >
                    <div className="flex items-center gap-3.5">
                      <div
                        className="w-10 h-10 rounded-lg border flex items-center justify-center shrink-0"
                        style={{
                          backgroundColor: `${armor.primaryHex}33`,
                          borderColor: `${armor.trimHex}80`,
                        }}
                      >
                        {!owned && !prereqMet ? (
                          <Lock className="w-4 h-4 text-slate-400" />
                        ) : (
                          <Dog className="w-5 h-5" style={{ color: armor.trimHex }} />
                        )}
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-semibold" style={{ color: armor.trimHex }}>
                            Dog {armor.displayName}
                          </span>
                        </div>
                        <div className="text-xs text-slate-300 mt-0.5 tabular-nums">
                          +{armor.bonusHp} Dog Max HP · -{reductionPct}% Companion DMG
                        </div>
                        {!owned && !prereqMet && prereq && (
                          <div className="text-[11px] text-amber-400/90 mt-0.5">
                            Locked · Buy Dog {prereq.displayName} first
                          </div>
                        )}
                      </div>
                    </div>

                    <div className="shrink-0">
                      {equipped ? (
                        <span
                          className="inline-flex items-center gap-1 text-xs font-semibold"
                          style={{ color: armor.trimHex }}
                        >
                          <Check className="w-4 h-4" /> Equipped
                        </span>
                      ) : owned ? (
                        <button
                          onClick={() => onEquipDogArmor(armor.id)}
                          className="px-3.5 py-2 rounded-lg border text-xs font-semibold hover:bg-white/5 transition-colors cursor-pointer"
                          style={{ borderColor: armor.trimHex, color: armor.trimHex }}
                        >
                          Equip
                        </button>
                      ) : !prereqMet ? (
                        <button
                          disabled
                          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-slate-800/90 text-slate-400 text-xs font-semibold cursor-not-allowed tabular-nums"
                        >
                          <Lock className="w-3.5 h-3.5" />
                          {armor.priceGems} Gems
                        </button>
                      ) : (
                        <button
                          onClick={() => onPurchaseDogArmor(armor)}
                          disabled={!canAfford}
                          className="px-4 py-2 rounded-lg bg-sky-500 text-slate-950 text-xs font-bold hover:bg-sky-400 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                        >
                          Buy ({armor.priceGems} Gems)
                        </button>
                      )}
                    </div>
                  </div>
                );
              })}

              {/* Dog God Armor Fusion */}
              {godArmor && (() => {
                const owned = ownedDogIds.includes(godArmor.id);
                const equipped = owned && progress.equippedDogArmorId === godArmor.id;
                const canAfford = progress.gems >= godArmor.priceGems;

                return (
                  <div
                    className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                      equipped
                        ? 'bg-[#261f0f] border-yellow-300'
                        : allDogBaseOwned || owned
                          ? 'bg-[#1c170d] border-amber-400/60'
                          : 'bg-[#10121a] border-white/10 opacity-85'
                    }`}
                  >
                    <div className="flex items-center gap-3.5">
                      <div className="w-10 h-10 rounded-lg border border-yellow-300/60 bg-amber-500/20 flex items-center justify-center shrink-0">
                        {!owned && !allDogBaseOwned ? (
                          <Lock className="w-4 h-4 text-amber-300/70" />
                        ) : (
                          <Crown className="w-5 h-5 text-yellow-300" />
                        )}
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-bold text-yellow-200">
                            Dog {godArmor.displayName}
                          </span>
                          <span className="text-[11px] font-semibold text-amber-300">
                            · Divine Fusion
                          </span>
                        </div>
                        <div className="text-xs text-amber-100/90 mt-0.5 tabular-nums">
                          +{godArmor.bonusHp} Dog Max HP · -85% Companion DMG
                        </div>
                        {!owned && (
                          <div className="text-[11px] text-amber-300/90 mt-0.5 tabular-nums">
                            {allDogBaseOwned
                              ? 'All 5 Dog armors owned — combine for 500 Gems!'
                              : `Combine all 5 Dog armors (${ownedDogBaseCount}/5 owned) + 500 Gems`}
                          </div>
                        )}
                      </div>
                    </div>

                    <div className="shrink-0">
                      {equipped ? (
                        <span className="inline-flex items-center gap-1 text-xs font-semibold text-yellow-300">
                          <Check className="w-4 h-4" /> Equipped
                        </span>
                      ) : owned ? (
                        <button
                          onClick={() => onEquipDogArmor(godArmor.id)}
                          className="px-3.5 py-2 rounded-lg border border-yellow-300 text-xs font-semibold text-yellow-200 hover:bg-yellow-500/10 transition-colors cursor-pointer"
                        >
                          Equip
                        </button>
                      ) : !allDogBaseOwned ? (
                        <button
                          disabled
                          className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-slate-800/90 text-slate-400 text-xs font-semibold cursor-not-allowed tabular-nums"
                        >
                          <Lock className="w-3.5 h-3.5" />
                          {ownedDogBaseCount}/5 Dog Armors
                        </button>
                      ) : (
                        <button
                          onClick={() => onPurchaseDogArmor(godArmor)}
                          disabled={!canAfford}
                          className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-yellow-400 text-slate-950 text-xs font-bold hover:bg-yellow-300 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                        >
                          <Sparkles className="w-3.5 h-3.5" />
                          Combine ({godArmor.priceGems} Gems)
                        </button>
                      )}
                    </div>
                  </div>
                );
              })()}

              {/* Dog Nanite Armor */}
              {naniteArmor && (() => {
                const owned = ownedDogIds.includes(naniteArmor.id);
                const equipped = owned && progress.equippedDogArmorId === naniteArmor.id;
                const canAfford = progress.gems >= naniteArmor.priceGems;

                return (
                  <div
                    className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                      equipped
                        ? 'bg-[#0c2123] border-teal-300'
                        : 'bg-[#0e191e] border-teal-500/45'
                    }`}
                  >
                    <div className="flex items-center gap-3.5">
                      <div className="w-10 h-10 rounded-lg border border-teal-400/60 bg-teal-500/15 flex items-center justify-center shrink-0">
                        <Cpu className="w-5 h-5 text-teal-300" />
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-bold text-teal-300">
                            Dog {naniteArmor.displayName}
                          </span>
                          <span className="text-[11px] font-semibold text-emerald-300">
                            · Nano-Plating
                          </span>
                        </div>
                        <div className="text-xs text-teal-100/90 mt-0.5 tabular-nums">
                          +{naniteArmor.bonusHp} Dog Max HP · -90% Companion DMG
                        </div>
                      </div>
                    </div>

                    <div className="shrink-0">
                      {equipped ? (
                        <span className="inline-flex items-center gap-1 text-xs font-semibold text-teal-300">
                          <Check className="w-4 h-4" /> Equipped
                        </span>
                      ) : owned ? (
                        <button
                          onClick={() => onEquipDogArmor(naniteArmor.id)}
                          className="px-3.5 py-2 rounded-lg border border-teal-300 text-xs font-semibold text-teal-200 hover:bg-teal-500/10 transition-colors cursor-pointer"
                        >
                          Equip
                        </button>
                      ) : (
                        <button
                          onClick={() => onPurchaseDogArmor(naniteArmor)}
                          disabled={!canAfford}
                          className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-teal-400 text-slate-950 text-xs font-bold hover:bg-teal-300 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                        >
                          <Cpu className="w-3.5 h-3.5" />
                          Buy ({naniteArmor.priceGems} Gems)
                        </button>
                      )}
                    </div>
                  </div>
                );
              })()}

              {/* Dog Shadow Armor */}
              {shadowArmor && (() => {
                const owned = ownedDogIds.includes(shadowArmor.id);
                const equipped = owned && progress.equippedDogArmorId === shadowArmor.id;
                const price = getDogArmorPrice(shadowArmor);
                const canAfford = progress.gems >= price;

                return (
                  <div
                    className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                      equipped
                        ? 'bg-[#19122b] border-purple-400'
                        : 'bg-[#141122] border-purple-500/45'
                    }`}
                  >
                    <div className="flex items-center gap-3.5">
                      <div className="w-10 h-10 rounded-lg border border-purple-400/60 bg-purple-500/15 flex items-center justify-center shrink-0">
                        <Sparkles className="w-5 h-5 text-purple-300" />
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-bold text-purple-300">
                            Dog {shadowArmor.displayName}
                          </span>
                          <span className="text-[11px] font-semibold text-amber-300">
                            · Shadow Companion
                          </span>
                        </div>
                        <div className="text-xs text-purple-100/90 mt-0.5 tabular-nums">
                          +{shadowArmor.bonusHp.toLocaleString()} Dog Max HP · -50% Companion DMG
                        </div>
                        <div className="text-[11px] text-purple-300 mt-0.5 tabular-nums">
                          Special Ability: {Math.round(SHADOW_FORM_EVADE_CHANCE * 100)}% chance companion avoids splash damage
                        </div>
                      </div>
                    </div>

                    <div className="shrink-0">
                      {equipped ? (
                        <span className="inline-flex items-center gap-1 text-xs font-semibold text-purple-300">
                          <Check className="w-4 h-4" /> Equipped
                        </span>
                      ) : owned ? (
                        <button
                          onClick={() => onEquipDogArmor(shadowArmor.id)}
                          className="px-3.5 py-2 rounded-lg border border-purple-400 text-xs font-semibold text-purple-200 hover:bg-purple-500/10 transition-colors cursor-pointer"
                        >
                          Equip
                        </button>
                      ) : (
                        <button
                          onClick={() => onPurchaseDogArmor(shadowArmor)}
                          disabled={!canAfford}
                          className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-purple-400 text-slate-950 text-xs font-bold hover:bg-purple-300 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                        >
                          <Sparkles className="w-3.5 h-3.5" />
                          Buy ({price.toLocaleString()} Gems)
                        </button>
                      )}
                    </div>
                  </div>
                );
              })()}

              {/* Dog Imortal Armor */}
              {imortalArmor && (() => {
                const owned = ownedDogIds.includes(imortalArmor.id);
                const equipped = owned && progress.equippedDogArmorId === imortalArmor.id;
                const canAfford = progress.gems >= imortalArmor.priceGems;

                return (
                  <div
                    className={`p-4 rounded-xl border flex items-center justify-between gap-4 transition-colors ${
                      equipped
                        ? 'bg-[#0b1f2e] border-sky-300'
                        : 'bg-[#0c1522] border-sky-400/50'
                    }`}
                  >
                    <div className="flex items-center gap-3.5">
                      <div className="w-10 h-10 rounded-lg border border-sky-300/70 bg-sky-400/15 flex items-center justify-center shrink-0">
                        <Crown className="w-5 h-5 text-sky-300" />
                      </div>
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-bold text-sky-200">
                            Dog {imortalArmor.displayName}
                          </span>
                          <span className="text-[11px] font-semibold text-cyan-300">
                            · Eternal Companion
                          </span>
                        </div>
                        <div className="text-xs text-sky-100/90 mt-0.5 tabular-nums">
                          +{imortalArmor.bonusHp.toLocaleString()} Dog Max HP · -100% Companion DMG
                        </div>
                        <div className="text-[11px] text-cyan-300/90 mt-0.5 tabular-nums">
                          Special Ability: Companion takes 0 damage from all attacks
                        </div>
                      </div>
                    </div>

                    <div className="shrink-0">
                      {equipped ? (
                        <span className="inline-flex items-center gap-1 text-xs font-semibold text-sky-300">
                          <Check className="w-4 h-4" /> Equipped
                        </span>
                      ) : owned ? (
                        <button
                          onClick={() => onEquipDogArmor(imortalArmor.id)}
                          className="px-3.5 py-2 rounded-lg border border-sky-300 text-xs font-semibold text-sky-200 hover:bg-sky-500/10 transition-colors cursor-pointer"
                        >
                          Equip
                        </button>
                      ) : (
                        <button
                          onClick={() => onPurchaseDogArmor(imortalArmor)}
                          disabled={!canAfford}
                          className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-sky-300 text-slate-950 text-xs font-bold hover:bg-sky-200 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                        >
                          <Crown className="w-3.5 h-3.5" />
                          Buy ({imortalArmor.priceGems.toLocaleString()} Gems)
                        </button>
                      )}
                    </div>
                  </div>
                );
              })()}
            </>
          )}
        </div>
      </div>
    </div>
  );
};
