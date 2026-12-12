import React from 'react';
import { ArrowLeft, Check, Gem, Lock, Shield, Sword, Terminal } from 'lucide-react';
import {
  BOSS_GEMS,
  BossGem,
  GARLNTLETS_COST,
  KCATANA_COST,
  LEVELS,
  MAX_GEAR_LEVEL,
  MAX_KCATANA_LEVEL,
  PlayerProgress,
  getKcatanaDamageLabel,
  getPlayerStats,
} from '../types/game';
import { ThreeViewport } from './ThreeViewport';

interface ForgeViewProps {
  progress: PlayerProgress;
  onUpgradeSword: () => void;
  onUpgradeShield: () => void;
  onPurchaseKcatana: () => void;
  onUpgradeKcatana: () => void;
  onToggleKcatana: (equipped: boolean) => void;
  onPurchaseGarlntlets: () => void;
  onToggleGarlntlets: (equipped: boolean) => void;
  onEquipGem: (gemId: string | null) => void;
  onOpenArmorShop: () => void;
  onOpenDevMode: () => void;
  onBackToMap: () => void;
}

export const ForgeView: React.FC<ForgeViewProps> = ({
  progress,
  onUpgradeSword,
  onUpgradeShield,
  onPurchaseKcatana,
  onUpgradeKcatana,
  onToggleKcatana,
  onPurchaseGarlntlets,
  onToggleGarlntlets,
  onEquipGem,
  onOpenArmorShop,
  onOpenDevMode,
  onBackToMap,
}) => {
  const stats = getPlayerStats(progress);
  const blockPct = Math.round(stats.blockReduction * 100);
  const nextBlockPct = Math.round(Math.min(0.86, stats.blockReduction + 0.06) * 100);
  const swordMaxed = progress.swordLevel >= MAX_GEAR_LEVEL;
  const shieldMaxed = progress.shieldLevel >= MAX_GEAR_LEVEL;
  const ownsKcatana = Boolean(progress.ownsKcatana);
  const kcatanaEquipped = Boolean(stats.kcatanaEquipped);
  const kcatanaLevel = stats.kcatanaLevel;
  const kcatanaMaxed = ownsKcatana && kcatanaLevel >= MAX_KCATANA_LEVEL;
  const kcatanaUpgradeCost = stats.kcatanaUpgradeCost;
  const canAffordKcatana = progress.gems >= KCATANA_COST;
  const canAffordKcatanaUpgrade = kcatanaUpgradeCost !== null && progress.gems >= kcatanaUpgradeCost;
  const ownsGarlntlets = Boolean(progress.ownsGarlntlets);
  const garlntletsEquipped = Boolean(stats.garlntletsEquipped);
  const canAffordGarlntlets = progress.gems >= GARLNTLETS_COST;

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
            <h1 className="text-2xl font-bold text-slate-100">The Forge</h1>
            <p className="text-sm text-slate-400">
              Upgrade weapons and socket Boss Gems with live 3D gear preview
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <button
            onClick={onOpenDevMode}
            className={`inline-flex items-center gap-1.5 px-3 py-2 text-xs font-semibold rounded-lg border transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              progress.devModeActive
                ? 'border-emerald-400/60 bg-emerald-950/40 text-emerald-300 hover:bg-emerald-950/60'
                : 'border-amber-400/40 text-amber-300 hover:bg-amber-950/40'
            }`}
          >
            <Terminal className="w-3.5 h-3.5" />
            {progress.devModeActive ? 'Dev Mode: ON' : 'Dev Mode'}
          </button>

          <button
            onClick={onOpenArmorShop}
            className="inline-flex items-center gap-2 px-3.5 py-2 text-xs font-semibold rounded-lg border border-sky-400/50 text-sky-300 hover:bg-sky-950/50 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Shield className="w-3.5 h-3.5" />
            Armor Shop
          </button>

          <div className="flex items-center gap-2 text-sm text-slate-200 tabular-nums">
            <Gem className="w-4 h-4 text-sky-400" />
            <span className="font-bold text-base">{progress.gems.toLocaleString()}</span>
            <span className="text-slate-400">Gems Available</span>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 mt-8 items-stretch">
        {/* Live 3D Hero Pedestal Preview */}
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
          <div className="px-4 py-3 border-t border-white/10 flex items-center justify-between text-xs text-slate-300 tabular-nums">
            <span>
              {garlntletsEquipped
                ? 'Garlntlets (Metal Gloves · +75% Speed)'
                : kcatanaEquipped
                  ? `Kcatana Lv.${kcatanaLevel}`
                  : `Sword Lv.${progress.swordLevel}`}{' '}
              · Shield Lv.{progress.shieldLevel}
            </span>
            <span>{stats.equippedGem ? stats.equippedGem.displayName : 'No Boss Gem Socketed'}</span>
          </div>
        </div>

        {/* Upgrades & Boss Gems */}
        <div className="lg:col-span-7 space-y-6">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            {/* Sword Upgrade */}
            <div className="p-5 rounded-xl bg-[#121621] border border-white/10 flex flex-col justify-between">
              <div>
                <div className="flex items-center gap-2 text-amber-400 font-semibold text-sm">
                  <Sword className="w-4 h-4" />
                  Forged Greatsword · Lv.{progress.swordLevel}
                </div>
                <div className="mt-3 text-sm text-slate-200 tabular-nums">
                  Base Sword Damage: <span className="font-bold">{stats.baseDamage}</span>
                </div>
                <div className="text-xs text-sky-400 mt-1 tabular-nums">
                  {swordMaxed
                    ? 'Maximum Level Reached (Lv. 99) — Kcatana Unlocked!'
                    : `Next Level: ${stats.baseDamage + 8} DMG + Extended Blade`}
                </div>
              </div>
              <button
                onClick={onUpgradeSword}
                disabled={swordMaxed || progress.gems < stats.swordUpgradeCost}
                className="mt-5 w-full py-2.5 px-4 text-sm font-semibold rounded-lg bg-amber-500 text-slate-950 hover:bg-amber-400 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
              >
                {swordMaxed ? 'MAX LEVEL (Lv. 99)' : `Upgrade (${stats.swordUpgradeCost} Gems)`}
              </button>
            </div>

            {/* Shield Upgrade */}
            <div className="p-5 rounded-xl bg-[#121621] border border-white/10 flex flex-col justify-between">
              <div>
                <div className="flex items-center gap-2 text-sky-400 font-semibold text-sm">
                  <Shield className="w-4 h-4" />
                  Aegis Shield &amp; Armour · Lv.{progress.shieldLevel}
                </div>
                <div className="mt-3 text-sm text-slate-200 tabular-nums">
                  Max HP: <span className="font-bold">{stats.maxHpDisplay}</span> · Block:{' '}
                  <span className="font-bold">{blockPct}%</span>
                </div>
                <div className="text-xs text-sky-400 mt-1 tabular-nums">
                  {shieldMaxed
                    ? 'Maximum Level Reached (Lv. 99)'
                    : `Next Level: ${stats.maxHp + 28} HP · ${nextBlockPct}% Block`}
                </div>
              </div>
              <button
                onClick={onUpgradeShield}
                disabled={shieldMaxed || progress.gems < stats.shieldUpgradeCost}
                className="mt-5 w-full py-2.5 px-4 text-sm font-semibold rounded-lg bg-amber-500 text-slate-950 hover:bg-amber-400 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
              >
                {shieldMaxed ? 'MAX LEVEL (Lv. 99)' : `Upgrade (${stats.shieldUpgradeCost} Gems)`}
              </button>
            </div>
          </div>

          {/* Mythic Weapon: Kcatana */}
          <div
            className={`p-5 rounded-xl border transition-colors ${
              kcatanaEquipped
                ? 'bg-[#1f1333] border-fuchsia-400'
                : swordMaxed || ownsKcatana
                  ? 'bg-[#161224] border-purple-400/50'
                  : 'bg-[#0e1118] border-white/10 opacity-85'
            }`}
          >
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div className="min-w-0 flex-1">
                <div className="flex items-center gap-2 text-fuchsia-300 font-bold text-sm">
                  {!ownsKcatana && !swordMaxed ? (
                    <Lock className="w-4 h-4 text-slate-400 shrink-0" />
                  ) : (
                    <Sword className="w-4 h-4 text-fuchsia-300 shrink-0" />
                  )}
                  <span>
                    Kcatana{ownsKcatana ? ` · Lv.${kcatanaLevel}/${MAX_KCATANA_LEVEL}` : ''}
                  </span>
                  <span className="text-xs font-semibold text-amber-300">· Mythic Blade</span>
                </div>
                <div className="mt-2 text-xs text-slate-200 tabular-nums">
                  <span className="text-slate-400">Damage: </span>
                  <span className="font-mono font-bold text-fuchsia-200">
                    {ownsKcatana ? getKcatanaDamageLabel(kcatanaLevel) : getKcatanaDamageLabel(1)}
                  </span>
                </div>
                <div className="mt-1.5 text-xs text-amber-300/90 tabular-nums">
                  {ownsKcatana
                    ? kcatanaMaxed
                      ? 'MAX Lv. 3: Infinite Damage — Unblockable by Shield Enemies!'
                      : `Next: Lv.${kcatanaLevel + 1} (${getKcatanaDamageLabel(kcatanaLevel + 1)} DMG)`
                    : swordMaxed
                      ? `Base Sword Lv. 99 reached! Purchase Lv. 1 for ${KCATANA_COST.toLocaleString()} Gems.`
                      : `Requires Forged Greatsword Lv. ${MAX_GEAR_LEVEL} (currently Lv. ${progress.swordLevel})`}
                </div>
              </div>

              <div className="shrink-0 flex flex-wrap items-center gap-2">
                {ownsKcatana ? (
                  <>
                    <button
                      onClick={() => onToggleKcatana(!kcatanaEquipped)}
                      className={`px-4 py-2.5 rounded-lg border text-xs font-bold cursor-pointer transition-colors ${
                        kcatanaEquipped
                          ? 'border-fuchsia-300 bg-fuchsia-500/25 text-fuchsia-100 hover:bg-fuchsia-500/35'
                          : 'border-white/20 text-slate-200 hover:bg-white/5'
                      }`}
                    >
                      {kcatanaEquipped ? 'Equipped (Unequip)' : 'Equip Kcatana'}
                    </button>
                    {kcatanaMaxed ? (
                      <span className="px-3 py-2.5 rounded-lg bg-fuchsia-950/70 border border-fuchsia-400/50 text-fuchsia-200 text-xs font-bold">
                        MAX (Lv. 3)
                      </span>
                    ) : (
                      <button
                        onClick={onUpgradeKcatana}
                        disabled={!canAffordKcatanaUpgrade}
                        className="px-4 py-2.5 rounded-lg bg-amber-500 text-slate-950 text-xs font-bold hover:bg-amber-400 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                      >
                        Upgrade Lv.{kcatanaLevel + 1} ({kcatanaUpgradeCost?.toLocaleString()} Gems)
                      </button>
                    )}
                  </>
                ) : !swordMaxed ? (
                  <button
                    disabled
                    className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-lg bg-slate-800/90 text-slate-400 text-xs font-semibold cursor-not-allowed tabular-nums"
                  >
                    <Lock className="w-3.5 h-3.5" />
                    Lv. 99 Sword Required
                  </button>
                ) : (
                  <button
                    onClick={onPurchaseKcatana}
                    disabled={!canAffordKcatana}
                    className="px-4 py-2.5 rounded-lg bg-fuchsia-400 text-slate-950 text-xs font-bold hover:bg-fuchsia-300 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                  >
                    Buy Lv.1 ({KCATANA_COST.toLocaleString()} Gems)
                  </button>
                )}
              </div>
            </div>
          </div>

          {/* Mythic Weapon: Garlntlets (Metal Gloves) */}
          <div
            className={`p-5 rounded-xl border transition-colors ${
              garlntletsEquipped
                ? 'bg-[#0e1b29] border-sky-400'
                : ownsGarlntlets
                  ? 'bg-[#101824] border-sky-400/50'
                  : 'bg-[#121621] border-sky-500/35'
            }`}
          >
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div className="min-w-0 flex-1">
                <div className="flex items-center gap-2 text-sky-300 font-bold text-sm">
                  <Shield className="w-4 h-4 text-sky-300 shrink-0" />
                  <span>Garlntlets (Metal Gloves)</span>
                  <span className="text-xs font-semibold text-amber-300">· Mythic Gauntlets</span>
                </div>
                <div className="mt-2 text-xs text-slate-200 tabular-nums space-y-0.5">
                  <div>
                    <span className="text-slate-400">Damage: </span>
                    <span className="font-mono font-bold text-sky-200">
                      ∞ (Infinite · Unblockable)
                    </span>
                  </div>
                  <div>
                    <span className="text-slate-400">Attack Speed: </span>
                    <span className="font-bold text-emerald-300">+75% Attack Speed</span>
                  </div>
                </div>
                <div className="mt-1.5 text-xs text-sky-200/90 tabular-nums">
                  {ownsGarlntlets
                    ? 'Dual armored metal gloves — Infinite unblockable punches at +75% speed!'
                    : `Price: ${GARLNTLETS_COST.toLocaleString()} Gems · Equips heavy metal gloves on both fists.`}
                </div>
              </div>

              <div className="shrink-0 flex flex-wrap items-center gap-2">
                {ownsGarlntlets ? (
                  <button
                    onClick={() => onToggleGarlntlets(!garlntletsEquipped)}
                    className={`px-4 py-2.5 rounded-lg border text-xs font-bold cursor-pointer transition-colors ${
                      garlntletsEquipped
                        ? 'border-sky-300 bg-sky-500/25 text-sky-100 hover:bg-sky-500/35'
                        : 'border-white/20 text-slate-200 hover:bg-white/5'
                    }`}
                  >
                    {garlntletsEquipped ? 'Equipped (Unequip)' : 'Equip Garlntlets'}
                  </button>
                ) : (
                  <button
                    onClick={onPurchaseGarlntlets}
                    disabled={!canAffordGarlntlets}
                    className="px-4 py-2.5 rounded-lg bg-sky-400 text-slate-950 text-xs font-bold hover:bg-sky-300 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                  >
                    Buy ({GARLNTLETS_COST.toLocaleString()} Gems)
                  </button>
                )}
              </div>
            </div>
          </div>

          {/* Boss Gem Sockets */}
          <div>
            <h2 className="text-sm font-semibold text-slate-200 mb-3">
              Boss Special Gems (Socket into Blade)
            </h2>
            <div className="space-y-3">
              {BOSS_GEMS.map((gem: BossGem) => {
                const unlocked = progress.unlockedBossGemIds.includes(gem.id);
                const equipped = unlocked && progress.equippedBossGemId === gem.id;
                return (
                  <button
                    key={gem.id}
                    disabled={!unlocked}
                    onClick={() => unlocked && onEquipGem(equipped ? null : gem.id)}
                    className={`w-full text-left p-4 rounded-xl border transition-colors flex items-center justify-between gap-4 ${
                      equipped
                        ? 'bg-[#1a2130] border-amber-400 cursor-pointer'
                        : unlocked
                          ? 'bg-[#121621] border-white/10 hover:border-white/30 cursor-pointer'
                          : 'bg-[#0e1118] border-white/5 opacity-60 cursor-not-allowed'
                    }`}
                  >
                    <div>
                      <div className="flex items-center gap-2">
                        <span
                          className="w-3 h-3 rounded-sm shrink-0"
                          style={{ backgroundColor: gem.colorHex }}
                        />
                        <span className="font-semibold text-sm text-slate-100">
                          {gem.displayName}
                        </span>
                        <span className="text-xs text-slate-400">· {gem.perkTitle}</span>
                      </div>
                      <p className="text-xs text-slate-400 mt-1">
                        {unlocked
                          ? gem.perkDescription
                          : `Defeat Stage ${gem.sourceBossLevel} Boss to unlock`}
                      </p>
                    </div>

                    <div className="text-xs font-semibold shrink-0">
                      {!unlocked ? (
                        <Lock className="w-4 h-4 text-slate-500" />
                      ) : equipped ? (
                        <span className="inline-flex items-center gap-1 text-amber-400">
                          <Check className="w-4 h-4" /> Equipped
                        </span>
                      ) : (
                        <span className="text-slate-300">Equip</span>
                      )}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      </div>

      <div className="mt-8 pt-4 border-t border-white/10 text-center text-xs text-slate-400">
        made by hursty studio ju.
      </div>
    </div>
  );
};
