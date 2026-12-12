import React from 'react';
import { ArrowLeft, Check, Gem, Hammer, Shield, Sparkles, Sword } from 'lucide-react';
import {
  ARMOR_TIERS,
  HERO_CLASSES,
  HeroClassDefinition,
  LEVELS,
  PlayerProgress,
  getKcatanaDamageLabel,
  getPlayerStats,
} from '../types/game';
import { ThreeViewport } from './ThreeViewport';

interface ClassShopViewProps {
  progress: PlayerProgress;
  onPurchaseClass: (heroClass: HeroClassDefinition) => void;
  onEquipClass: (heroClass: HeroClassDefinition) => void;
  onOpenArmorShop: () => void;
  onOpenForge: () => void;
  onBackToMap: () => void;
}

export const ClassShopView: React.FC<ClassShopViewProps> = ({
  progress,
  onPurchaseClass,
  onEquipClass,
  onOpenArmorShop,
  onOpenForge,
  onBackToMap,
}) => {
  const stats = getPlayerStats(progress);
  const ownedClassIds = progress.ownedClassIds ?? [];
  const shadowArmor = ARMOR_TIERS.find((a) => a.id === 'shadow') ?? null;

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
            <h1 className="text-2xl font-bold text-slate-100">Class Shop</h1>
            <p className="text-sm text-slate-400">
              Unlock elite Hero Classes with exclusive armor sets &amp; mythic weapons
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <button
            onClick={onOpenArmorShop}
            className="inline-flex items-center gap-2 px-3.5 py-2 text-xs font-semibold rounded-lg border border-sky-400/50 text-sky-300 hover:bg-sky-950/50 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Shield className="w-3.5 h-3.5" />
            Armor Shop
          </button>
          <button
            onClick={onOpenForge}
            className="inline-flex items-center gap-2 px-3.5 py-2 text-xs font-semibold rounded-lg bg-amber-500 text-slate-950 hover:bg-amber-400 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Hammer className="w-3.5 h-3.5" />
            Forge
          </button>
          <div className="flex items-center gap-2 text-sm text-slate-200 tabular-nums">
            <Gem className="w-4 h-4 text-sky-400" />
            <span className="font-bold text-base">{progress.gems.toLocaleString()}</span>
            <span className="text-slate-400">Gems</span>
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 mt-8 items-stretch">
        {/* Live 3D Hero Preview */}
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
              Class: {stats.equippedClass ? stats.equippedClass.displayName : 'None'} ·{' '}
              {stats.equippedArmor ? stats.equippedArmor.displayName : 'Base Skin'}
            </span>
            <span>
              {stats.garlntletsEquipped
                ? 'Garlntlets (Metal Gloves)'
                : stats.kcatanaEquipped
                  ? `Kcatana Lv.${stats.kcatanaLevel}`
                  : `Sword Lv.${progress.swordLevel}`}{' '}
              · Max HP {stats.maxHpDisplay}
            </span>
          </div>
        </div>

        {/* Hero Classes */}
        <div className="lg:col-span-7 space-y-4">
          {HERO_CLASSES.map((heroClass) => {
            const owned = ownedClassIds.includes(heroClass.id);
            const fullLoadoutActive =
              owned &&
              progress.equippedClassId === heroClass.id &&
              progress.equippedArmorId === heroClass.armorId &&
              stats.kcatanaEquipped &&
              stats.kcatanaLevel >= heroClass.kcatanaLevel;
            const canAfford = progress.gems >= heroClass.priceGems;
            const armorInfo = ARMOR_TIERS.find((a) => a.id === heroClass.armorId) ?? shadowArmor;
            const armorReductionPct = armorInfo ? Math.round(armorInfo.damageReduction * 100) : 50;

            return (
              <div
                key={heroClass.id}
                className={`p-6 rounded-2xl border transition-colors ${
                  fullLoadoutActive
                    ? 'bg-[#19122b] border-purple-400'
                    : owned
                      ? 'bg-[#141122] border-purple-500/50'
                      : 'bg-[#11131f] border-purple-500/40'
                }`}
              >
                <div className="flex flex-wrap items-start justify-between gap-4">
                  <div className="flex items-start gap-4">
                    <div className="w-12 h-12 rounded-xl border border-purple-400/60 bg-purple-500/15 flex items-center justify-center shrink-0">
                      <Sparkles className="w-6 h-6 text-purple-300" />
                    </div>
                    <div>
                      <div className="flex items-center gap-2">
                        <h2 className="text-xl font-bold text-purple-200">
                          {heroClass.displayName}
                        </h2>
                        <span className="text-xs font-semibold text-amber-300">
                          · {heroClass.title}
                        </span>
                      </div>
                      <p className="text-sm text-slate-300 mt-1">
                        {heroClass.description}
                      </p>
                    </div>
                  </div>

                  <div className="shrink-0">
                    {fullLoadoutActive ? (
                      <span className="inline-flex items-center gap-1.5 px-4 py-2.5 rounded-lg bg-purple-500/20 border border-purple-400/60 text-xs font-bold text-purple-200">
                        <Check className="w-4 h-4" />
                        Equipped
                      </span>
                    ) : owned ? (
                      <button
                        onClick={() => onEquipClass(heroClass)}
                        className="px-4 py-2.5 rounded-lg bg-purple-500 text-white text-xs font-bold hover:bg-purple-400 transition-colors cursor-pointer"
                      >
                        Equip Ninja Loadout
                      </button>
                    ) : (
                      <button
                        onClick={() => onPurchaseClass(heroClass)}
                        disabled={!canAfford}
                        className="inline-flex items-center gap-2 px-5 py-2.5 rounded-lg bg-purple-400 text-slate-950 text-xs font-bold hover:bg-purple-300 disabled:bg-slate-800 disabled:text-slate-500 transition-colors cursor-pointer disabled:cursor-not-allowed tabular-nums"
                      >
                        <Gem className="w-3.5 h-3.5" />
                        Buy Ninja ({heroClass.priceGems.toLocaleString()} Gems)
                      </button>
                    )}
                  </div>
                </div>

                {/* Included Class Rewards */}
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 mt-5">
                  <div className="p-4 rounded-xl bg-[#0d101b] border border-purple-400/35">
                    <div className="flex items-center gap-2 text-purple-300 text-xs font-bold">
                      <Shield className="w-4 h-4" />
                      <span>{armorInfo?.displayName ?? 'Shadow Armor'}</span>
                    </div>
                    <div className="text-xs text-slate-200 mt-1.5 tabular-nums font-semibold">
                      +{(armorInfo?.bonusHp ?? 1000).toLocaleString()} Max HP · -{armorReductionPct}% Incoming DMG · 75% Shadow Evade
                    </div>
                    <div className="text-[11px] text-slate-400 mt-1">
                      75% chance to turn into a shadow and evade hits · HP/DR shared with Rexy &amp; Cerberous.
                    </div>
                  </div>

                  <div className="p-4 rounded-xl bg-[#0d101b] border border-fuchsia-400/35">
                    <div className="flex items-center gap-2 text-fuchsia-300 text-xs font-bold">
                      <Sword className="w-4 h-4" />
                      <span>Kcatana Lv. {heroClass.kcatanaLevel}</span>
                    </div>
                    <div className="text-xs text-fuchsia-200 mt-1.5 font-mono font-bold">
                      {getKcatanaDamageLabel(heroClass.kcatanaLevel)}
                    </div>
                    <div className="text-[11px] text-slate-400 mt-1">
                      Instantly unlocked &amp; equipped at MAX Lv. 3 without Lv. 99 sword gate.
                    </div>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};
