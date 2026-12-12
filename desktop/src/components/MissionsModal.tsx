import React from 'react';
import { Check, Clock, Compass, Gem, Play, RotateCcw, Target, Trophy, X } from 'lucide-react';
import {
  ActiveMissionState,
  MISSION_LEVELS,
  MISSIONS,
  MissionDefinition,
  formatMissionTime,
} from '../types/game';

interface MissionsModalProps {
  open: boolean;
  activeMission: ActiveMissionState | null;
  completedCounts: Record<string, number>;
  nowMs: number;
  onClose: () => void;
  onStartMission: (missionId: string) => void;
  onEnterMissionLevel: (levelNumber: number) => void;
  onClaimMission: () => void;
  onAbandonMission: () => void;
}

export const MissionsModal: React.FC<MissionsModalProps> = ({
  open,
  activeMission,
  completedCounts,
  nowMs,
  onClose,
  onStartMission,
  onEnterMissionLevel,
  onClaimMission,
  onAbandonMission,
}) => {
  if (!open) return null;

  const activeDef: MissionDefinition | null = activeMission
    ? MISSIONS.find((m) => m.id === activeMission.missionId) ?? null
    : null;
  const activeRemainingMs = activeMission ? Math.max(0, activeMission.expiresAtMs - nowMs) : 0;
  const activeExpired = Boolean(activeMission && !activeMission.completed && activeRemainingMs <= 0);
  const activeRunning = Boolean(activeMission && !activeMission.completed && !activeExpired);

  return (
    <div className="fixed inset-0 z-50 bg-black/75 flex items-center justify-center p-4">
      <div className="w-full max-w-2xl max-h-[88vh] flex flex-col rounded-2xl bg-[#111622] border border-amber-500/35 shadow-2xl overflow-hidden">
        <div className="flex items-center justify-between px-5 py-4 border-b border-white/10 shrink-0">
          <div className="flex items-center gap-2.5">
            <Target className="w-5 h-5 text-amber-400" />
            <div>
              <h2 className="text-base font-bold text-slate-100">Timed Gem Missions</h2>
              <p className="text-xs text-slate-400">
                Enter custom mission levels and beat the timer to earn big Gem rewards
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            aria-label="Close missions modal"
            className="p-2 rounded-lg text-slate-400 hover:text-white hover:bg-white/5 cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-5 overflow-y-auto space-y-4">
          {/* Active Mission Status Banner */}
          {activeMission && activeDef && (
            <div
              className={`p-4 rounded-xl border ${
                activeMission.completed
                  ? 'bg-emerald-950/35 border-emerald-400/60'
                  : activeExpired
                    ? 'bg-rose-950/30 border-rose-500/50'
                    : 'bg-[#161e2e] border-amber-400/60'
              }`}
            >
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <div className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider">
                    {activeMission.completed ? (
                      <span className="text-emerald-300 flex items-center gap-1">
                        <Trophy className="w-3.5 h-3.5" /> Mission Completed!
                      </span>
                    ) : activeExpired ? (
                      <span className="text-rose-300 flex items-center gap-1">
                        <Clock className="w-3.5 h-3.5" /> Time Expired
                      </span>
                    ) : (
                      <span className="text-amber-300 flex items-center gap-1">
                        <Clock className="w-3.5 h-3.5" /> Active · {formatMissionTime(activeRemainingMs)} left
                      </span>
                    )}
                  </div>
                  <div className="text-sm font-bold text-slate-100 mt-1">{activeDef.title}</div>
                  <div className="text-xs text-slate-300 mt-0.5 tabular-nums">
                    Progress: {activeMission.progressCount} / {activeDef.targetCount} · Reward:{' '}
                    <span className="text-sky-300 font-semibold">
                      +{activeDef.rewardGems.toLocaleString()} Gems
                    </span>
                  </div>
                </div>

                <div className="flex items-center gap-2 shrink-0 flex-wrap">
                  {activeMission.completed ? (
                    <button
                      onClick={onClaimMission}
                      className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-emerald-400 hover:bg-emerald-300 text-slate-950 text-xs font-bold cursor-pointer tabular-nums"
                    >
                      <Check className="w-3.5 h-3.5" />
                      Claim +{activeDef.rewardGems.toLocaleString()} Gems
                    </button>
                  ) : activeExpired ? (
                    <>
                      <button
                        onClick={() => onStartMission(activeDef.id)}
                        className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-amber-500 hover:bg-amber-400 text-slate-950 text-xs font-bold cursor-pointer"
                      >
                        <RotateCcw className="w-3.5 h-3.5" />
                        Retry Level
                      </button>
                      <button
                        onClick={onAbandonMission}
                        className="px-3 py-2 rounded-lg border border-white/15 text-xs font-semibold text-slate-300 hover:bg-white/5 cursor-pointer"
                      >
                        Dismiss
                      </button>
                    </>
                  ) : (
                    <>
                      <button
                        onClick={() => {
                          onEnterMissionLevel(activeDef.customLevelNumber);
                          onClose();
                        }}
                        className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-amber-500 hover:bg-amber-400 text-slate-950 text-xs font-bold cursor-pointer"
                      >
                        <Play className="w-3.5 h-3.5" />
                        Enter Level
                      </button>
                      <button
                        onClick={onAbandonMission}
                        className="px-3 py-2 rounded-lg border border-white/15 text-xs font-semibold text-slate-300 hover:bg-white/5 cursor-pointer"
                      >
                        Abandon
                      </button>
                    </>
                  )}
                </div>
              </div>

              <div className="mt-3 h-2 rounded-full bg-slate-900 overflow-hidden">
                <div
                  className={`h-full transition-all ${
                    activeMission.completed
                      ? 'bg-emerald-400'
                      : activeExpired
                        ? 'bg-rose-500'
                        : 'bg-amber-400'
                  }`}
                  style={{
                    width: `${Math.min(
                      100,
                      Math.round((activeMission.progressCount / activeDef.targetCount) * 100)
                    )}%`,
                  }}
                />
              </div>
            </div>
          )}

          {/* Available Missions List */}
          <div className="space-y-3">
            {MISSIONS.map((mission) => {
              const isThisActive = activeMission?.missionId === mission.id;
              const isThisCompleted = Boolean(isThisActive && activeMission?.completed);
              const isThisExpired = Boolean(isThisActive && activeExpired);
              const isThisRunning = Boolean(isThisActive && activeRunning);
              const timesDone = completedCounts[mission.id] ?? 0;
              const customLevel = MISSION_LEVELS.find((l) => l.number === mission.customLevelNumber);
              const enemyCount = customLevel ? Object.keys(customLevel.enemySpawns).length : 0;
              const gemCount = customLevel ? customLevel.gemSpawns.length : 0;

              return (
                <div
                  key={mission.id}
                  className={`p-4 rounded-xl border flex flex-wrap items-center justify-between gap-4 transition-colors ${
                    isThisCompleted
                      ? 'bg-emerald-950/25 border-emerald-400/50'
                      : isThisRunning
                        ? 'bg-[#172033] border-amber-400/60'
                        : 'bg-[#141925] border-white/10'
                  }`}
                >
                  <div className="min-w-0 flex-1 space-y-1">
                    <div className="flex flex-wrap items-center gap-2">
                      <span className="text-sm font-bold text-slate-100">{mission.title}</span>
                      {timesDone > 0 && (
                        <span className="text-[11px] font-semibold text-emerald-300">
                          · Completed x{timesDone}
                        </span>
                      )}
                    </div>
                    <p className="text-xs text-slate-400">{mission.description}</p>
                    {customLevel && (
                      <div className="flex items-center gap-1.5 text-[11px] text-fuchsia-300 font-medium pt-0.5">
                        <Compass className="w-3.5 h-3.5 shrink-0" />
                        <span>
                          Custom Level: {customLevel.title} ({customLevel.theme.displayName} · {enemyCount} Foes ·{' '}
                          {gemCount} Gems)
                        </span>
                      </div>
                    )}
                    <div className="flex flex-wrap items-center gap-4 pt-1 text-xs tabular-nums">
                      <span className="inline-flex items-center gap-1 text-amber-300 font-semibold">
                        <Clock className="w-3.5 h-3.5" />
                        {formatMissionTime(mission.durationSec * 1000)} Limit
                      </span>
                      <span className="inline-flex items-center gap-1 text-sky-300 font-bold">
                        <Gem className="w-3.5 h-3.5" />+{mission.rewardGems.toLocaleString()} Gems
                      </span>
                    </div>
                  </div>

                  <div className="shrink-0 flex items-center gap-2">
                    {isThisCompleted ? (
                      <button
                        onClick={onClaimMission}
                        className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-emerald-400 hover:bg-emerald-300 text-slate-950 text-xs font-bold cursor-pointer tabular-nums"
                      >
                        <Check className="w-3.5 h-3.5" />
                        Claim
                      </button>
                    ) : isThisRunning ? (
                      <button
                        onClick={() => {
                          onEnterMissionLevel(mission.customLevelNumber);
                          onClose();
                        }}
                        className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-lg bg-amber-500/20 hover:bg-amber-500/30 border border-amber-400/50 text-amber-200 text-xs font-bold tabular-nums cursor-pointer"
                      >
                        <Play className="w-3.5 h-3.5" />
                        {activeMission?.progressCount}/{mission.targetCount} ·{' '}
                        {formatMissionTime(activeRemainingMs)}
                      </button>
                    ) : (
                      <button
                        onClick={() => onStartMission(mission.id)}
                        className="inline-flex items-center gap-1.5 px-4 py-2 rounded-lg bg-amber-500 hover:bg-amber-400 text-slate-950 text-xs font-bold cursor-pointer"
                      >
                        {isThisExpired ? (
                          <>
                            <RotateCcw className="w-3.5 h-3.5" />
                            Retry
                          </>
                        ) : (
                          <>
                            <Play className="w-3.5 h-3.5" />
                            {activeRunning ? 'Switch & Play' : 'Start & Play'}
                          </>
                        )}
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
};

