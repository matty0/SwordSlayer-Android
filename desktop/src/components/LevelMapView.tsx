import React from 'react';
import { Lock, Play, Save, Shield, ShieldAlert, Hammer, Gem, Terminal, Zap, Check, Target, Sparkles } from 'lucide-react';
import {
  ActiveMissionState,
  CAMPAIGN_LEVEL_COUNT,
  FINAL_BOSS_ENTRY_COST,
  GOD_CHALLENGE_ENTRY_COST,
  GOD_CHALLENGE_REWARD_GEMS,
  GOD_CHALLENGE_SHENDI_DAMAGE,
  GOD_CHALLENGE_SHENDI_HP,
  LEVELS,
  LevelDefinition,
  MARIDA_COMPANION_DAMAGE,
  MARIDA_COMPANION_HP,
  MISSION_LEVELS,
  MISSIONS,
  PlayerProgress,
  SaveSlotData,
  ThemeId,
  formatMissionTime,
} from '../types/game';

interface LevelMapViewProps {
  progress: PlayerProgress;
  quickSave: SaveSlotData | null;
  activeMission: ActiveMissionState | null;
  missionNowMs: number;
  onSelectLevel: (levelNumber: number) => void;
  onSelectMissionLevel: (missionId: string, levelNumber: number) => void;
  onResumeQuickSave: () => void;
  onOpenMissions: () => void;
  onOpenSaves: () => void;
  onOpenDevMode: () => void;
  onOpenForge: () => void;
  onOpenArmorShop: () => void;
  onOpenClassShop: () => void;
}

const THEME_ORDER: ThemeId[] = ['SWAMP', 'CASTLE', 'DESERT', 'CITY', 'LABYRINTH'];

export const LevelMapView: React.FC<LevelMapViewProps> = ({
  progress,
  quickSave,
  activeMission,
  missionNowMs,
  onSelectLevel,
  onSelectMissionLevel,
  onResumeQuickSave,
  onOpenMissions,
  onOpenSaves,
  onOpenDevMode,
  onOpenForge,
  onOpenArmorShop,
  onOpenClassShop,
}) => {
  const activeMissionDef = activeMission
    ? MISSIONS.find((m) => m.id === activeMission.missionId) ?? null
    : null;
  const missionRemainingMs = activeMission ? Math.max(0, activeMission.expiresAtMs - missionNowMs) : 0;
  const missionRunning = Boolean(activeMission && !activeMission.completed && missionRemainingMs > 0);
  const campaignLevels = LEVELS.filter((l) => l.number <= CAMPAIGN_LEVEL_COUNT);
  const finalBossLevel = LEVELS.find((l) => l.isFinalBoss) ?? null;
  const godChallengeLevel = LEVELS.find((l) => l.isGodChallenge) ?? null;
  const grouped = THEME_ORDER.map((themeId) => ({
    themeId,
    stages: campaignLevels.filter((l) => l.theme.id === themeId),
  }));

  return (
    <div className="max-w-5xl mx-auto px-6 py-8">
      <div className="flex flex-wrap items-center justify-between gap-4 pb-6 border-b border-white/10">
        <div>
          <h1 className="text-2xl md:text-3xl font-bold tracking-tight text-slate-100">
            Campaign Level Map
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            {progress.highestUnlockedLevel} of {CAMPAIGN_LEVEL_COUNT} stages unlocked · Replay any unlocked stage to farm Gems
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <div className="flex items-center gap-2 text-sm text-slate-200 tabular-nums mr-1">
            <Gem className="w-4 h-4 text-sky-400" />
            <span className="font-semibold">{progress.gems.toLocaleString()}</span>
            <span className="text-slate-400">Gems</span>
          </div>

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
            onClick={onOpenMissions}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-sm font-semibold rounded-lg border transition-colors whitespace-nowrap shrink-0 cursor-pointer tabular-nums ${
              activeMission?.completed
                ? 'border-emerald-400/70 bg-emerald-950/45 text-emerald-300 hover:bg-emerald-950/70'
                : missionRunning
                  ? 'border-amber-400/60 bg-amber-950/35 text-amber-300 hover:bg-amber-950/55'
                  : 'border-fuchsia-400/45 text-fuchsia-300 hover:bg-fuchsia-950/40'
            }`}
          >
            <Target className="w-4 h-4" />
            {activeMission?.completed
              ? 'Claim Mission!'
              : missionRunning && activeMissionDef
                ? `Mission ${activeMission?.progressCount}/${activeMissionDef.targetCount} · ${formatMissionTime(missionRemainingMs)}`
                : 'Missions'}
          </button>

          <button
            onClick={onOpenSaves}
            className="inline-flex items-center gap-2 px-3.5 py-2 text-sm font-semibold rounded-lg border border-white/15 text-slate-200 hover:bg-white/5 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Save className="w-4 h-4" />
            Saves
          </button>

          <button
            onClick={onOpenArmorShop}
            className="inline-flex items-center gap-2 px-4 py-2 text-sm font-semibold rounded-lg border border-sky-400/50 text-sky-300 hover:bg-sky-950/50 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Shield className="w-4 h-4" />
            Armor Shop
          </button>

          <button
            onClick={onOpenClassShop}
            className="inline-flex items-center gap-2 px-4 py-2 text-sm font-semibold rounded-lg border border-purple-400/55 text-purple-300 hover:bg-purple-950/50 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Sparkles className="w-4 h-4" />
            Class Shop
          </button>

          <button
            onClick={onOpenForge}
            className="inline-flex items-center gap-2 px-4 py-2 text-sm font-semibold rounded-lg bg-amber-500 text-slate-950 hover:bg-amber-400 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Hammer className="w-4 h-4" />
            Enter Forge
          </button>
        </div>
      </div>

      {quickSave?.activeRun && (
        <div className="mt-6 p-4 rounded-xl bg-[#141c2c] border border-sky-500/40 flex flex-wrap items-center justify-between gap-4">
          <div>
            <div className="text-sm font-semibold text-sky-300">
              Saved Maze Checkpoint Available
            </div>
            <div className="text-xs text-slate-300 mt-0.5 tabular-nums">
              Stage {quickSave.activeRun.levelNumber} · HP{' '}
              {quickSave.activeRun.playerHpBig ?? quickSave.activeRun.playerHp} ·{' '}
              {quickSave.progress.gems.toLocaleString()} Gems
            </div>
          </div>
          <button
            onClick={onResumeQuickSave}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-xs font-bold cursor-pointer"
          >
            <Play className="w-3.5 h-3.5" />
            Resume Saved Run
          </button>
        </div>
      )}

      {finalBossLevel && (
        <div className="mt-6 p-5 rounded-2xl bg-[#161124] border border-sky-400/50 flex flex-wrap items-center justify-between gap-4">
          <div className="space-y-1">
            <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-sky-300">
              <Zap className="w-4 h-4 text-sky-400" />
              Final Boss Arena · Stage {finalBossLevel.number}
              {progress.ownsCerberous && (
                <span className="inline-flex items-center gap-1 text-orange-300 normal-case tracking-normal ml-1">
                  <Check className="w-3.5 h-3.5" /> Cerberous Joined Team
                </span>
              )}
            </div>
            <h2 className="text-lg font-bold text-slate-100">
              {finalBossLevel.title}: Marida &amp; Cerberous
            </h2>
            <p className="text-xs text-slate-300 tabular-nums">
              Face <span className="text-sky-300 font-semibold">Marida</span> (3,000 HP · 500 DMG) &amp; sidekick{' '}
              <span className="text-orange-300 font-semibold">Cerberous</span> (2,500 HP · 750 DMG) ·{' '}
              {progress.ownsCerberous
                ? 'Cerberous unlocked in Armor & Companions'
                : 'Reward: Cerberous joins your team (10,000 HP · 750 DMG)'}
            </p>
          </div>

          <button
            onClick={() => onSelectLevel(finalBossLevel.number)}
            disabled={progress.gems < FINAL_BOSS_ENTRY_COST}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-sky-400 hover:bg-sky-300 disabled:bg-slate-800 disabled:text-slate-500 text-slate-950 text-xs font-bold cursor-pointer disabled:cursor-not-allowed tabular-nums shrink-0"
          >
            <Zap className="w-4 h-4" />
            Challenge Final Boss ({FINAL_BOSS_ENTRY_COST} Gems)
          </button>
        </div>
      )}

      {godChallengeLevel && (
        <div className="mt-4 p-5 rounded-2xl bg-[#1c160c] border border-amber-400/65 flex flex-wrap items-center justify-between gap-4">
          <div className="space-y-1">
            <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-amber-300">
              <Sparkles className="w-4 h-4 text-amber-400" />
              God Challenge · Stage {godChallengeLevel.number}
              {progress.ownsMarida && (
                <span className="inline-flex items-center gap-1 text-sky-300 normal-case tracking-normal ml-1">
                  <Check className="w-3.5 h-3.5" /> Marida Joined Team
                </span>
              )}
            </div>
            <h2 className="text-lg font-bold text-slate-100">
              {godChallengeLevel.title}: Fight Shendi
            </h2>
            <p className="text-xs text-slate-300 tabular-nums">
              Boss <span className="text-amber-300 font-semibold">Shendi</span> (
              {GOD_CHALLENGE_SHENDI_HP.toLocaleString()} HP · {GOD_CHALLENGE_SHENDI_DAMAGE.toLocaleString()} DMG) ·
              Entry <span className="text-sky-300 font-semibold">{GOD_CHALLENGE_ENTRY_COST.toLocaleString()} Gems</span> ·
              Win Reward:{' '}
              <span className="text-emerald-300 font-bold">
                +{GOD_CHALLENGE_REWARD_GEMS.toLocaleString()} Gems
              </span>
              {' · '}
              {progress.ownsMarida ? (
                <span className="text-sky-300 font-semibold">Marida unlocked in Armor Shop</span>
              ) : (
                <span className="text-sky-300 font-semibold">
                  Marida joins ({MARIDA_COMPANION_HP.toLocaleString()} HP · {MARIDA_COMPANION_DAMAGE.toLocaleString()} DMG)
                </span>
              )}
            </p>
          </div>

          <button
            onClick={() => onSelectLevel(godChallengeLevel.number)}
            disabled={progress.gems < GOD_CHALLENGE_ENTRY_COST}
            className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-amber-400 hover:bg-amber-300 disabled:bg-slate-800 disabled:text-slate-500 text-slate-950 text-xs font-bold cursor-pointer disabled:cursor-not-allowed tabular-nums shrink-0"
          >
            <Sparkles className="w-4 h-4" />
            Enter God Challenge ({GOD_CHALLENGE_ENTRY_COST.toLocaleString()} Gems)
          </button>
        </div>
      )}

      {/* Custom Mission Levels */}
      <section className="mt-8">
        <div className="flex items-center justify-between mb-3">
          <div className="flex items-center gap-2">
            <Target className="w-4 h-4 text-fuchsia-400" />
            <h2 className="text-sm font-semibold tracking-wide text-slate-200">
              Custom Mission Levels
            </h2>
          </div>
          <span className="text-xs text-slate-400">
            Tailored arenas for timed Gem missions
          </span>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {MISSION_LEVELS.map((mLevel) => {
            const linkedMission = MISSIONS.find((m) => m.id === mLevel.missionId);
            const enemyCount = Object.keys(mLevel.enemySpawns).length;
            const gemCount = mLevel.gemSpawns.length;
            const isThisActive = Boolean(linkedMission && activeMission?.missionId === linkedMission.id);
            const isThisCompleted = Boolean(isThisActive && activeMission?.completed);
            const isThisRunning = Boolean(isThisActive && missionRunning);

            return (
              <button
                key={mLevel.number}
                onClick={() =>
                  linkedMission
                    ? onSelectMissionLevel(linkedMission.id, mLevel.number)
                    : onSelectLevel(mLevel.number)
                }
                className={`text-left p-4 rounded-xl border transition-colors cursor-pointer ${
                  isThisCompleted
                    ? 'bg-emerald-950/25 border-emerald-400/60 hover:border-emerald-300'
                    : isThisRunning
                      ? 'bg-[#172033] border-amber-400/70 hover:border-amber-300'
                      : 'bg-[#141424] border-fuchsia-500/35 hover:border-fuchsia-400'
                }`}
              >
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <div className="text-xs text-fuchsia-300 font-semibold tabular-nums">
                      Mission Arena · {mLevel.theme.displayName}
                    </div>
                    <div className="text-base font-semibold text-slate-100 mt-0.5">
                      {mLevel.title}
                    </div>
                  </div>
                  <Play
                    className={`w-5 h-5 shrink-0 ${
                      isThisCompleted
                        ? 'text-emerald-400'
                        : isThisRunning
                          ? 'text-amber-400'
                          : 'text-fuchsia-400'
                    }`}
                  />
                </div>

                <div className="mt-2 text-xs text-slate-300">
                  {linkedMission?.title ?? 'Mission Challenge'}
                </div>

                <div className="mt-2 text-xs text-slate-400 tabular-nums">
                  {enemyCount} {mLevel.isBossLevel ? 'Foes (Boss)' : 'Enemies'} · {gemCount} Gems
                  {linkedMission ? ` · +${linkedMission.rewardGems.toLocaleString()} Mission Gems` : ''}
                </div>

                {isThisRunning && linkedMission && (
                  <div className="mt-2 text-xs font-bold text-amber-300 tabular-nums">
                    Active: {activeMission?.progressCount}/{linkedMission.targetCount} ·{' '}
                    {formatMissionTime(missionRemainingMs)} left
                  </div>
                )}
              </button>
            );
          })}
        </div>
      </section>

      <div className="mt-8 space-y-8">
        {grouped.map(({ themeId, stages }) => {
          const theme = stages[0].theme;
          return (
            <section key={themeId}>
              <div className="flex items-center justify-between mb-3">
                <h2 className="text-sm font-semibold tracking-wide text-slate-200">
                  {theme.displayName}
                </h2>
                <span className="text-xs text-slate-400 tabular-nums">
                  Stages {stages[0].number}–{stages[stages.length - 1].number}
                </span>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                {stages.map((level: LevelDefinition) => {
                  const unlocked = level.number <= progress.highestUnlockedLevel;
                  const enemyCount = Object.keys(level.enemySpawns).length;
                  return (
                    <button
                      key={level.number}
                      disabled={!unlocked}
                      onClick={() => unlocked && onSelectLevel(level.number)}
                      className={`text-left p-4 rounded-xl border transition-colors ${
                        unlocked
                          ? level.isBossLevel
                            ? 'bg-[#171219] border-rose-500/40 hover:border-rose-400 cursor-pointer'
                            : 'bg-[#121621] border-white/10 hover:border-amber-400/60 cursor-pointer'
                          : 'bg-[#0e1118] border-white/5 opacity-60 cursor-not-allowed'
                      }`}
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <div className="text-xs text-slate-400 tabular-nums">
                            Stage {level.number}
                            {level.isBossLevel ? ' · Boss Fight' : ''}
                          </div>
                          <div className="text-base font-semibold text-slate-100 mt-0.5">
                            {level.title}
                          </div>
                        </div>
                        {unlocked ? (
                          level.isBossLevel ? (
                            <ShieldAlert className="w-5 h-5 text-rose-400 shrink-0" />
                          ) : (
                            <Play className="w-5 h-5 text-amber-400 shrink-0" />
                          )
                        ) : (
                          <Lock className="w-4 h-4 text-slate-500 shrink-0" />
                        )}
                      </div>

                      <div className="mt-3 text-xs text-slate-400 tabular-nums">
                        {level.isBossLevel
                          ? `Unlocks ${level.bossGemReward?.displayName ?? 'Boss Gem'}`
                          : `${enemyCount} Enemies · +${level.clearBonusGems} Clear Gems`}
                      </div>
                    </button>
                  );
                })}
              </div>
            </section>
          );
        })}
      </div>
    </div>
  );
};
