import React, { useCallback, useEffect, useRef, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  ArrowUp,
  Dog,
  Download,
  Expand,
  Gem,
  Map as MapIcon,
  Monitor,
  RotateCcw,
  Save,
  Shield,
  Shrink,
  Sword,
  Target,
  Volume2,
  VolumeX,
} from 'lucide-react';
import {
  ARMOR_TIERS,
  ARMORED_DOG_COST,
  ActiveMissionState,
  ActiveRunSnapshot,
  ArmorTier,
  CAMPAIGN_LEVEL_COUNT,
  CombatUiState,
  DEV_MODE_EXIT_HP,
  DEV_MODE_GEMS,
  DEV_MODE_HP,
  DIRECTIONS,
  DirectionIndex,
  DogId,
  EnemyAiPhase,
  EnemyDefinition,
  FINAL_BOSS_ENTRY_COST,
  FINAL_BOSS_LEVEL_NUMBER,
  GARLNTLETS_COST,
  GEM_PICKUP_VALUE,
  GridPos,
  HERO_CLASSES,
  HeroClassDefinition,
  KCATANA_COST,
  LEVELS,
  LevelDefinition,
  MARIDA_COMPANION_DAMAGE,
  MARIDA_COMPANION_HP,
  MAX_GEAR_LEVEL,
  MAX_KCATANA_LEVEL,
  MISSIONS,
  MissionObjectiveType,
  NANITE_REGEN_DELAY_SEC,
  NANITE_REGEN_HEAL_HP,
  NEW_LEVEL_HEAL,
  PET_ATTACK_INTERVAL_SEC,
  PET_INITIAL_ATTACK_DELAY_SEC,
  PlayerProgress,
  SHADOW_FORM_DURATION_SEC,
  SHADOW_FORM_EVADE_CHANCE,
  SaveSlotData,
  clampHpString,
  computeHpPercent,
  findLevelByNumber,
  formatMissionTime,
  getActiveDogId,
  getDogArmorPrice,
  getEffectiveKcatanaLevel,
  getKcatanaUpgradeCost,
  getPlayerStats,
  healHpString,
  isArmorUnlockedToBuy,
  isDogArmorUnlockedToBuy,
  rollLevelShields,
  subtractHpString,
} from './types/game';
import { ThreeViewport } from './components/ThreeViewport';
import { LevelMapView } from './components/LevelMapView';
import { ForgeView } from './components/ForgeView';
import { ArmorShopView } from './components/ArmorShopView';
import { ClassShopView } from './components/ClassShopView';
import { SaveSlotsModal } from './components/SaveSlotsModal';
import { DevModeModal } from './components/DevModeModal';
import { MissionsModal } from './components/MissionsModal';
import { AreaMinimap } from './components/AreaMinimap';
import { AndroidCodeExplorer } from './components/AndroidCodeExplorer';
import { downloadAndroidProjectZip } from './utils/androidProjectFiles';
import { downloadDesktopProjectZip } from './utils/desktopProjectFiles';
import { soundEngine } from './utils/sound';

type ViewTab = 'play' | 'map' | 'forge' | 'armor' | 'class' | 'code';

const STORAGE_KEY = 'sword_slayer_progress_v1';
const QUICK_SAVE_KEY = 'sword_slayer_quicksave_v1';
const SAVE_SLOTS_KEY = 'sword_slayer_save_slots_v1';
const PRE_DEV_BACKUP_KEY = 'sword_slayer_pre_dev_backup_v1';
const ACTIVE_MISSION_KEY = 'sword_slayer_active_mission_v1';
const MISSION_COUNTS_KEY = 'sword_slayer_mission_counts_v1';

const DEFAULT_PROGRESS: PlayerProgress = {
  highestUnlockedLevel: 1,
  gems: 22,
  swordLevel: 1,
  shieldLevel: 1,
  unlockedBossGemIds: [],
  equippedBossGemId: null,
  ownedArmorIds: [],
  equippedArmorId: null,
  ownedDogArmorIds: [],
  equippedDogArmorId: null,
  ownsArmoredDog: false,
  armoredDogEquipped: false,
  ownsKcatana: false,
  kcatanaEquipped: false,
  kcatanaLevel: 1,
  ownsGarlntlets: false,
  garlntletsEquipped: false,
  ownsCerberous: false,
  ownsMarida: false,
  equippedDogId: null,
  ownedClassIds: [],
  equippedClassId: null,
  devModeActive: false,
};

function normalizeProgress(parsed: Partial<PlayerProgress> | null | undefined): PlayerProgress {
  if (!parsed) return DEFAULT_PROGRESS;
  const ownsArmoredDog = Boolean(parsed.ownsArmoredDog);
  const ownsCerberous = Boolean(parsed.ownsCerberous);
  const ownsMarida = Boolean(parsed.ownsMarida);
  const ownsKcatana = Boolean(parsed.ownsKcatana);
  const ownsGarlntlets = Boolean(parsed.ownsGarlntlets);
  const garlntletsEquipped = ownsGarlntlets && Boolean(parsed.garlntletsEquipped);
  const kcatanaEquipped = !garlntletsEquipped && ownsKcatana && Boolean(parsed.kcatanaEquipped);
  const kcatanaLevel = getEffectiveKcatanaLevel(parsed);
  const ownedClassIds = Array.isArray(parsed.ownedClassIds) ? parsed.ownedClassIds : [];
  const equippedClassId =
    parsed.equippedClassId && ownedClassIds.includes(parsed.equippedClassId)
      ? parsed.equippedClassId
      : null;
  let equippedDogId: DogId | null = null;
  if (parsed.equippedDogId === 'marida' && ownsMarida) {
    equippedDogId = 'marida';
  } else if (parsed.equippedDogId === 'cerberous' && ownsCerberous) {
    equippedDogId = 'cerberous';
  } else if (parsed.equippedDogId === 'base' && ownsArmoredDog) {
    equippedDogId = 'base';
  } else if (parsed.equippedDogId === undefined && parsed.armoredDogEquipped && ownsArmoredDog) {
    equippedDogId = 'base';
  }
  return {
    highestUnlockedLevel: Math.min(
      CAMPAIGN_LEVEL_COUNT,
      Math.max(1, parsed.highestUnlockedLevel ?? 1)
    ),
    gems: Math.max(0, parsed.gems ?? 22),
    swordLevel: Math.min(MAX_GEAR_LEVEL, Math.max(1, parsed.swordLevel ?? 1)),
    shieldLevel: Math.min(MAX_GEAR_LEVEL, Math.max(1, parsed.shieldLevel ?? 1)),
    unlockedBossGemIds: Array.isArray(parsed.unlockedBossGemIds) ? parsed.unlockedBossGemIds : [],
    equippedBossGemId: parsed.equippedBossGemId ?? null,
    ownedArmorIds: Array.isArray(parsed.ownedArmorIds) ? parsed.ownedArmorIds : [],
    equippedArmorId: parsed.equippedArmorId ?? null,
    ownedDogArmorIds: Array.isArray(parsed.ownedDogArmorIds) ? parsed.ownedDogArmorIds : [],
    equippedDogArmorId: parsed.equippedDogArmorId ?? null,
    ownsArmoredDog,
    armoredDogEquipped: equippedDogId !== null,
    ownsKcatana,
    kcatanaEquipped,
    kcatanaLevel,
    ownsGarlntlets,
    garlntletsEquipped,
    ownsCerberous,
    ownsMarida,
    equippedDogId,
    ownedClassIds,
    equippedClassId,
    devModeActive:
      parsed.devModeActive ??
      (parsed.gems === DEV_MODE_GEMS &&
        parsed.swordLevel === MAX_GEAR_LEVEL &&
        parsed.shieldLevel === MAX_GEAR_LEVEL &&
        (parsed.equippedArmorId === 'imortal' || parsed.equippedArmorId === 'god')),
  };
}

function loadQuickSave(): SaveSlotData | null {
  try {
    const raw = localStorage.getItem(QUICK_SAVE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as SaveSlotData;
    if (!parsed?.progress) return null;
    return {
      ...parsed,
      progress: normalizeProgress(parsed.progress),
    };
  } catch {
    return null;
  }
}

function loadSaveSlots(): (SaveSlotData | null)[] {
  try {
    const raw = localStorage.getItem(SAVE_SLOTS_KEY);
    if (!raw) return [null, null, null];
    const parsed = JSON.parse(raw) as (SaveSlotData | null)[];
    return [0, 1, 2].map((i) => {
      const slot = parsed?.[i];
      if (!slot?.progress) return null;
      return { ...slot, progress: normalizeProgress(slot.progress) };
    });
  } catch {
    return [null, null, null];
  }
}

function loadProgress(): PlayerProgress {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return DEFAULT_PROGRESS;
    const parsed = JSON.parse(raw) as Partial<PlayerProgress>;
    return normalizeProgress(parsed);
  } catch {
    return DEFAULT_PROGRESS;
  }
}

function loadActiveMission(): ActiveMissionState | null {
  try {
    const raw = localStorage.getItem(ACTIVE_MISSION_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as ActiveMissionState;
    if (!parsed?.missionId || !MISSIONS.some((m) => m.id === parsed.missionId)) return null;
    return {
      missionId: parsed.missionId,
      progressCount: Math.max(0, parsed.progressCount ?? 0),
      startedAtMs: parsed.startedAtMs ?? Date.now(),
      expiresAtMs: parsed.expiresAtMs ?? Date.now(),
      completed: Boolean(parsed.completed),
    };
  } catch {
    return null;
  }
}

function loadMissionCounts(): Record<string, number> {
  try {
    const raw = localStorage.getItem(MISSION_COUNTS_KEY);
    if (!raw) return {};
    const parsed = JSON.parse(raw) as Record<string, number>;
    return parsed && typeof parsed === 'object' ? parsed : {};
  } catch {
    return {};
  }
}

const INITIAL_COMBAT: CombatUiState = {
  active: false,
  tileKey: '',
  enemy: null,
  enemyHp: 0,
  enemyMaxHp: 1,
  bossPhase: 1,
  dogHp: 0,
  dogMaxHp: 0,
  isBlocking: false,
  dodgeSide: 0,
  dodgeProgress: 0,
  slashProgress: 0,
  slashDir: 1,
  cooldownRatio: 0,
  megaChargeProgress: 0,
  isMegaSlashing: false,
  dogBiteProgress: 0,
  aiPhase: 'IDLE',
  telegraphProgress: 0,
  enemyHitFlash: 0,
  playerHitFlash: 0,
  shadowFormProgress: 0,
  feedbackText: '',
  comboHitIndex: 1,
  comboHitsTotal: 1,
};

export default function App() {
  const isDesktopApp = window.swordSlayerDesktop?.isDesktop === true;
  const [activeTab, setActiveTab] = useState<ViewTab>('play');
  const [progress, setProgress] = useState<PlayerProgress>(loadProgress);
  const [level, setLevel] = useState<LevelDefinition>(() => rollLevelShields(LEVELS[0]));

  const [playerGridPos, setPlayerGridPos] = useState<GridPos>(level.startPos);
  const [facing, setFacing] = useState<DirectionIndex>(level.startDir);
  const [defeatedTiles, setDefeatedTiles] = useState<string[]>([]);
  const [collectedGemTiles, setCollectedGemTiles] = useState<string[]>([]);
  const [playerHp, setPlayerHp] = useState<string>(() => getPlayerStats(progress).maxHpDisplay);
  const [dogHp, setDogHp] = useState<number>(() => getPlayerStats(progress).dogMaxHp);
  const [stageCleared, setStageCleared] = useState(false);
  const [playerDefeated, setPlayerDefeated] = useState(false);
  const [stageGemsEarned, setStageGemsEarned] = useState(0);
  const [unlockedGemName, setUnlockedGemName] = useState<string | null>(null);
  const [cerberousUnlocked, setCerberousUnlocked] = useState(false);
  const [maridaUnlocked, setMaridaUnlocked] = useState(false);
  const [gemToast, setGemToast] = useState<string | null>(null);
  const [muted, setMuted] = useState(false);
  const [isFullscreen, setIsFullscreen] = useState(false);
  const [fullscreenError, setFullscreenError] = useState<string | null>(null);
  const [quickSave, setQuickSave] = useState<SaveSlotData | null>(loadQuickSave);
  const [saveSlots, setSaveSlots] = useState<(SaveSlotData | null)[]>(loadSaveSlots);
  const [saveModalOpen, setSaveModalOpen] = useState(false);
  const [devModeModalOpen, setDevModeModalOpen] = useState(false);
  const [missionsModalOpen, setMissionsModalOpen] = useState(false);
  const [activeMission, setActiveMission] = useState<ActiveMissionState | null>(loadActiveMission);
  const [missionCompletedCounts, setMissionCompletedCounts] = useState<Record<string, number>>(loadMissionCounts);
  const [missionNowMs, setMissionNowMs] = useState<number>(() => Date.now());
  const [dogFetchPos, setDogFetchPos] = useState<GridPos | null>(null);
  const [dogCallSeq, setDogCallSeq] = useState(0);
  const dogFetchTimerRef = useRef<number | null>(null);
  const [naniteCountdownSec, setNaniteCountdownSec] = useState(0);
  const naniteRegenTimerRef = useRef(0);
  const naniteLastSecRef = useRef(0);

  const [combatUi, setCombatUi] = useState<CombatUiState>(INITIAL_COMBAT);

  useEffect(() => {
    const syncFullscreenState = () => {
      setIsFullscreen(document.fullscreenElement !== null);
      setFullscreenError(null);
    };

    document.addEventListener('fullscreenchange', syncFullscreenState);
    syncFullscreenState();
    return () => document.removeEventListener('fullscreenchange', syncFullscreenState);
  }, []);

  const toggleFullscreen = async () => {
    setFullscreenError(null);
    try {
      if (document.fullscreenElement) {
        await document.exitFullscreen();
      } else {
        await document.documentElement.requestFullscreen();
      }
    } catch (error) {
      const reason = error instanceof Error ? error.message : String(error);
      setFullscreenError(`Could not change fullscreen mode: ${reason}`);
    }
  };

  // Mutable real-time combat simulation ref
  const combatSimRef = useRef({
    active: false,
    tileKey: '',
    enemy: null as EnemyDefinition | null,
    enemyHp: 0,
    bossPhase: 1 as 1 | 2,
    playerHp: '300',
    playerMaxHp: '300',
    dogHp: getPlayerStats(loadProgress()).dogMaxHp,
    dogMaxHp: getPlayerStats(loadProgress()).dogMaxHp,
    isBlocking: false,
    dodgeSide: 0 as -1 | 0 | 1,
    dodgeTimer: 0,
    dodgeDuration: 0.42,
    swordCooldown: 0,
    swordMaxCooldown: 0.48,
    slashTimer: 0,
    slashDuration: 0.24,
    slashDir: 1,
    isChargingMega: false,
    megaChargeTimer: 0,
    megaChargeDuration: 0.55,
    isMegaSlashing: false,
    dogAttackTimer: PET_ATTACK_INTERVAL_SEC,
    dogBiteTimer: 0,
    dogBiteDuration: 0.36,
    aiPhase: 'IDLE' as EnemyAiPhase,
    aiTimer: 0.75,
    windupDuration: 0.7,
    unblockable: false,
    strikeDealt: false,
    comboHitIndex: 1,
    comboHitsTotal: 1,
    enemyHitFlash: 0,
    playerHitFlash: 0,
    shadowFormTimer: 0,
    feedbackText: '',
  });

  const activeTabRef = useRef(activeTab);
  activeTabRef.current = activeTab;
  const progressRef = useRef(progress);
  progressRef.current = progress;
  const playerHpRef = useRef(playerHp);
  playerHpRef.current = playerHp;
  const stageClearedRef = useRef(stageCleared);
  stageClearedRef.current = stageCleared;
  const playerDefeatedRef = useRef(playerDefeated);
  playerDefeatedRef.current = playerDefeated;
  const levelRef = useRef(level);
  levelRef.current = level;
  const playerGridPosRef = useRef(playerGridPos);
  playerGridPosRef.current = playerGridPos;
  const facingRef = useRef(facing);
  facingRef.current = facing;
  const defeatedTilesRef = useRef(defeatedTiles);
  defeatedTilesRef.current = defeatedTiles;
  const collectedGemTilesRef = useRef(collectedGemTiles);
  collectedGemTilesRef.current = collectedGemTiles;
  const stageGemsEarnedRef = useRef(stageGemsEarned);
  stageGemsEarnedRef.current = stageGemsEarned;
  const activeMissionRef = useRef(activeMission);
  activeMissionRef.current = activeMission;
  const enemiesKilledRef = useRef(0);
  const combatEndedAtRef = useRef(0);
  const pointerStartedInCombatRef = useRef(false);

  useEffect(() => {
    let resetTimer = 0;
    const onPointerDownCapture = () => {
      window.clearTimeout(resetTimer);
      pointerStartedInCombatRef.current = combatSimRef.current.active;
    };
    const scheduleReset = () => {
      window.clearTimeout(resetTimer);
      resetTimer = window.setTimeout(() => {
        pointerStartedInCombatRef.current = false;
      }, 0);
    };
    window.addEventListener('pointerdown', onPointerDownCapture, true);
    window.addEventListener('pointerup', scheduleReset, true);
    window.addEventListener('pointercancel', scheduleReset, true);
    return () => {
      window.clearTimeout(resetTimer);
      window.removeEventListener('pointerdown', onPointerDownCapture, true);
      window.removeEventListener('pointerup', scheduleReset, true);
      window.removeEventListener('pointercancel', scheduleReset, true);
    };
  }, []);

  useEffect(() => {
    soundEngine.startMusic();
    return () => {
      soundEngine.stopMusic();
    };
  }, []);

  useEffect(() => {
    if (activeTab !== 'play') {
      const sim = combatSimRef.current;
      sim.isBlocking = false;
      sim.isChargingMega = false;
      sim.megaChargeTimer = 0;
    }
  }, [activeTab]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(progress));
    } catch {
      // Ignore storage errors in restricted iframes
    }
  }, [progress]);

  useEffect(() => {
    try {
      if (activeMission) {
        localStorage.setItem(ACTIVE_MISSION_KEY, JSON.stringify(activeMission));
      } else {
        localStorage.removeItem(ACTIVE_MISSION_KEY);
      }
    } catch {
      // Ignore storage errors
    }
  }, [activeMission]);

  useEffect(() => {
    try {
      localStorage.setItem(MISSION_COUNTS_KEY, JSON.stringify(missionCompletedCounts));
    } catch {
      // Ignore storage errors
    }
  }, [missionCompletedCounts]);

  useEffect(() => {
    if (!activeMission || activeMission.completed) return;
    setMissionNowMs(Date.now());
    const id = window.setInterval(() => {
      setMissionNowMs(Date.now());
    }, 1000);
    return () => window.clearInterval(id);
  }, [activeMission]);

  const advanceMissionProgress = useCallback((type: MissionObjectiveType, delta = 1) => {
    if (delta <= 0) return;
    setActiveMission((prev) => {
      if (!prev || prev.completed) return prev;
      const def = MISSIONS.find((m) => m.id === prev.missionId);
      if (!def || def.objectiveType !== type) return prev;
      if (Date.now() > prev.expiresAtMs) return prev;
      const nextCount = Math.min(def.targetCount, prev.progressCount + delta);
      const justCompleted = nextCount >= def.targetCount;
      if (justCompleted) {
        soundEngine.playVictory();
        setGemToast(`Mission Complete: ${def.title}! Claim +${def.rewardGems.toLocaleString()} Gems!`);
      }
      return {
        ...prev,
        progressCount: nextCount,
        completed: justCompleted,
      };
    });
  }, []);

  const handleClaimMission = useCallback(() => {
    const cur = activeMissionRef.current;
    if (!cur || !cur.completed) return;
    const def = MISSIONS.find((m) => m.id === cur.missionId);
    if (!def) {
      setActiveMission(null);
      return;
    }
    soundEngine.playVictory();
    setProgress((prev) => ({
      ...prev,
      gems: prev.gems + def.rewardGems,
    }));
    setMissionCompletedCounts((prev) => ({
      ...prev,
      [def.id]: (prev[def.id] ?? 0) + 1,
    }));
    setActiveMission(null);
    setGemToast(`Claimed +${def.rewardGems.toLocaleString()} Gems from "${def.title}"!`);
  }, []);

  const handleAbandonMission = useCallback(() => {
    setActiveMission(null);
  }, []);

  useEffect(() => {
    return () => {
      if (dogFetchTimerRef.current !== null) {
        window.clearTimeout(dogFetchTimerRef.current);
      }
    };
  }, []);

  const runDogGemFetch = useCallback(
    (
      centerPos: GridPos,
      targetLevel: LevelDefinition,
      alreadyCollected: string[],
      forceEnabled = false
    ) => {
      const stats = getPlayerStats(progressRef.current);
      if (!forceEnabled && !stats.activeDogId) return;
      const visited = new Set<string>();
      const queue: Array<{ x: number; z: number; dist: number }> = [
        { x: centerPos.x, z: centerPos.z, dist: 0 },
      ];
      visited.add(`${centerPos.x},${centerPos.z}`);
      const foundKeys: string[] = [];
      let firstPos: GridPos | null = null;

      while (queue.length > 0) {
        const cur = queue.shift()!;
        const key = `${cur.x},${cur.z}`;
        if (
          targetLevel.gemSpawns.includes(key) &&
          !alreadyCollected.includes(key) &&
          !foundKeys.includes(key)
        ) {
          foundKeys.push(key);
          if (!firstPos) firstPos = { x: cur.x, z: cur.z };
        }
        if (cur.dist >= 2) continue;
        for (const dir of DIRECTIONS) {
          const nx = cur.x + dir.dx;
          const nz = cur.z + dir.dz;
          const nKey = `${nx},${nz}`;
          if (
            nz >= 0 &&
            nz < targetLevel.gridHeight &&
            nx >= 0 &&
            nx < targetLevel.gridWidth &&
            targetLevel.cells[nz][nx] !== 'WALL' &&
            !visited.has(nKey)
          ) {
            visited.add(nKey);
            queue.push({ x: nx, z: nz, dist: cur.dist + 1 });
          }
        }
      }

      if (foundKeys.length > 0) {
        const gained = foundKeys.length * GEM_PICKUP_VALUE;
        soundEngine.playGemPickup();
        setCollectedGemTiles((prev) => Array.from(new Set([...prev, ...foundKeys])));
        setStageGemsEarned((prev) => prev + gained);
        setProgress((prev) => ({ ...prev, gems: prev.gems + gained }));
        setGemToast(`${stats.dogName ?? 'Armored War Dog'} collected +${gained} Gems!`);
        advanceMissionProgress('COLLECT_GEMS', foundKeys.length);
        if (firstPos) {
          setDogFetchPos(firstPos);
          if (dogFetchTimerRef.current !== null) {
            window.clearTimeout(dogFetchTimerRef.current);
          }
          dogFetchTimerRef.current = window.setTimeout(() => {
            setDogFetchPos(null);
            dogFetchTimerRef.current = null;
          }, 550);
        }
      }
    },
    [advanceMissionProgress]
  );

  const startLevel = useCallback(
    (num: number) => {
      const baseSpec = findLevelByNumber(num);
      const entryCost = baseSpec.entryCostGems ?? 0;
      if (entryCost > 0) {
        if (progressRef.current.gems < entryCost) {
          setGemToast(
            baseSpec.isGodChallenge
              ? `Need ${entryCost.toLocaleString()} Gems to enter the God Challenge!`
              : `Need ${entryCost.toLocaleString()} Gems to challenge the Final Boss!`
          );
          return;
        }
        setProgress((prev) => ({
          ...prev,
          gems: Math.max(0, prev.gems - entryCost),
        }));
      }

      const target = rollLevelShields(baseSpec);
      const stats = getPlayerStats(progressRef.current);
      const maxHpStr = stats.maxHpDisplay;
      const prevHpStr = playerHpRef.current;
      let isZeroOrDefeated = playerDefeatedRef.current;
      try {
        if (BigInt(prevHpStr) <= 0n) isZeroOrDefeated = true;
      } catch {
        isZeroOrDefeated = true;
      }
      const nextHp = isZeroOrDefeated ? maxHpStr : healHpString(prevHpStr, NEW_LEVEL_HEAL, maxHpStr);
      let healed = 0;
      if (!isZeroOrDefeated) {
        try {
          const diff = BigInt(nextHp) - BigInt(prevHpStr);
          healed = diff > 0n ? Number(diff) : 0;
        } catch {
          healed = 0;
        }
      }

      combatSimRef.current.active = false;
      combatSimRef.current.dogHp = stats.dogMaxHp;
      combatSimRef.current.dogMaxHp = stats.dogMaxHp;
      naniteRegenTimerRef.current = 0;
      naniteLastSecRef.current = 0;
      setNaniteCountdownSec(0);
      setLevel(target);
      setPlayerGridPos(target.startPos);
      setFacing(target.startDir);
      setDefeatedTiles([]);
      setCollectedGemTiles([]);
      setDogFetchPos(null);
      setPlayerHp(nextHp);
      setDogHp(stats.dogMaxHp);
      setStageCleared(false);
      setPlayerDefeated(false);
      setStageGemsEarned(0);
      setUnlockedGemName(null);
      setCerberousUnlocked(false);
      setMaridaUnlocked(false);
      setGemToast(
        entryCost > 0
          ? baseSpec.isGodChallenge
            ? `God Challenge Entered (-${entryCost.toLocaleString()} Gems)`
            : `Final Boss Arena Entered (-${entryCost.toLocaleString()} Gems)`
          : target.isMissionLevel
            ? `Mission Level: ${target.title}`
            : healed > 0
              ? `New Level · Healed +${healed} HP`
              : null
      );
      setCombatUi(INITIAL_COMBAT);
      setActiveTab('play');
      runDogGemFetch(target.startPos, target, []);
    },
    [runDogGemFetch]
  );

  const handleStartMission = useCallback(
    (missionId: string) => {
      const def = MISSIONS.find((m) => m.id === missionId);
      if (!def) return;
      const now = Date.now();
      setMissionNowMs(now);
      setActiveMission({
        missionId: def.id,
        progressCount: 0,
        startedAtMs: now,
        expiresAtMs: now + def.durationSec * 1000,
        completed: false,
      });
      setMissionsModalOpen(false);
      startLevel(def.customLevelNumber);
      setGemToast(`Mission Started: ${def.title} (+${def.rewardGems.toLocaleString()} Gems)`);
    },
    [startLevel]
  );

  const handleSelectMissionLevel = useCallback(
    (missionId: string, customLevelNumber: number) => {
      const cur = activeMissionRef.current;
      const stillRunningSame = Boolean(
        cur && cur.missionId === missionId && !cur.completed && Date.now() <= cur.expiresAtMs
      );
      if (stillRunningSame || cur?.completed) {
        startLevel(customLevelNumber);
      } else {
        handleStartMission(missionId);
      }
    },
    [startLevel, handleStartMission]
  );

  const beginEncounter = useCallback((tileKey: string, enemy: EnemyDefinition, curHp: string) => {
    const stats = getPlayerStats(progressRef.current);
    const sim = combatSimRef.current;
    sim.active = true;
    sim.tileKey = tileKey;
    sim.enemy = enemy;
    sim.enemyHp = enemy.maxHp;
    sim.bossPhase = 1;
    let effectiveCap = stats.maxHpDisplay;
    try {
      if (BigInt(curHp) > BigInt(stats.maxHpDisplay)) {
        effectiveCap = curHp;
      }
    } catch {
      effectiveCap = stats.maxHpDisplay;
    }
    sim.playerHp = clampHpString(curHp, '1', effectiveCap);
    sim.playerMaxHp = stats.maxHpDisplay;
    if (sim.dogMaxHp !== stats.dogMaxHp) {
      sim.dogMaxHp = stats.dogMaxHp;
      sim.dogHp = stats.dogMaxHp;
    }
    sim.isBlocking = false;
    sim.dodgeSide = 0;
    sim.dodgeTimer = 0;
    sim.swordCooldown = 0;
    sim.slashTimer = 0;
    sim.isChargingMega = false;
    sim.megaChargeTimer = 0;
    sim.isMegaSlashing = false;
    sim.dogAttackTimer = PET_INITIAL_ATTACK_DELAY_SEC;
    sim.dogBiteTimer = 0;
    sim.aiPhase = 'IDLE';
    sim.aiTimer = 0.75;
    sim.unblockable = false;
    sim.strikeDealt = false;
    sim.comboHitIndex = 1;
    sim.comboHitsTotal = enemy.isBoss || enemy.visualKind === 'cerberous' ? 3 : 2;
    sim.enemyHitFlash = 0;
    sim.playerHitFlash = 0;
    sim.shadowFormTimer = 0;
    sim.feedbackText = enemy.isBoss ? `Boss Encounter: ${enemy.name}` : `${enemy.name} engages!`;

    setDogHp(sim.dogHp);
    setCombatUi({
      ...INITIAL_COMBAT,
      active: true,
      tileKey,
      enemy,
      enemyHp: enemy.maxHp,
      enemyMaxHp: enemy.maxHp,
      dogHp: sim.dogHp,
      dogMaxHp: sim.dogMaxHp,
      comboHitIndex: sim.comboHitIndex,
      comboHitsTotal: sim.comboHitsTotal,
      feedbackText: sim.feedbackText,
    });
  }, []);

  const completeStage = useCallback(
    (bonusGems: number) => {
      const currentLevel = levelRef.current;
      const rewardGem = currentLevel.bossGemReward;
      const isNewGem =
        rewardGem && !progressRef.current.unlockedBossGemIds.includes(rewardGem.id);
      const isFinalBossClear = Boolean(currentLevel.isFinalBoss);
      const isGodChallengeClear = Boolean(currentLevel.isGodChallenge);

      soundEngine.playVictory();
      setStageCleared(true);
      if (bonusGems > 0) {
        setStageGemsEarned((prev) => prev + bonusGems);
      }
      if (isNewGem && rewardGem) {
        setUnlockedGemName(rewardGem.displayName);
      }
      if (isFinalBossClear) {
        setCerberousUnlocked(true);
      }
      if (isGodChallengeClear) {
        setMaridaUnlocked(true);
      }

      setProgress((prev) => {
        const nextLevel =
          currentLevel.isMissionLevel ||
          currentLevel.isGodChallenge ||
          currentLevel.number >= CAMPAIGN_LEVEL_COUNT
            ? prev.highestUnlockedLevel
            : Math.min(
                CAMPAIGN_LEVEL_COUNT,
                Math.max(prev.highestUnlockedLevel, currentLevel.number + 1)
              );
        const unlockedGems =
          rewardGem && !prev.unlockedBossGemIds.includes(rewardGem.id)
            ? [...prev.unlockedBossGemIds, rewardGem.id]
            : prev.unlockedBossGemIds;
        const nextProgress: PlayerProgress = {
          ...prev,
          highestUnlockedLevel: nextLevel,
          gems: prev.gems + bonusGems,
          unlockedBossGemIds: unlockedGems,
          equippedBossGemId:
            prev.equippedBossGemId ?? (isNewGem && rewardGem ? rewardGem.id : null),
          ownsCerberous: prev.ownsCerberous || isFinalBossClear,
          ownsMarida: prev.ownsMarida || isGodChallengeClear,
          equippedDogId: isGodChallengeClear
            ? 'marida'
            : isFinalBossClear
              ? 'cerberous'
              : prev.equippedDogId,
          armoredDogEquipped:
            isFinalBossClear || isGodChallengeClear ? true : prev.armoredDogEquipped,
        };
        if (isFinalBossClear || isGodChallengeClear) {
          const nextStats = getPlayerStats(nextProgress);
          combatSimRef.current.dogMaxHp = nextStats.dogMaxHp;
          combatSimRef.current.dogHp = nextStats.dogMaxHp;
          setDogHp(nextStats.dogMaxHp);
        }
        return nextProgress;
      });
      advanceMissionProgress('CLEAR_STAGES', 1);
    },
    [advanceMissionProgress]
  );

  const handleEnemyDefeated = useCallback(
    (defeatedEnemy: EnemyDefinition, defeatedKey: string) => {
      const sim = combatSimRef.current;
      sim.active = false;
      combatEndedAtRef.current = performance.now();
      soundEngine.playVictory();

      const nextDefeated = defeatedTilesRef.current.includes(defeatedKey)
        ? defeatedTilesRef.current
        : [...defeatedTilesRef.current, defeatedKey];
      defeatedTilesRef.current = nextDefeated;
      setDefeatedTiles(nextDefeated);

      const nextStageGems = stageGemsEarnedRef.current + defeatedEnemy.gemReward;
      stageGemsEarnedRef.current = nextStageGems;
      setStageGemsEarned(nextStageGems);

      const nextProgress: PlayerProgress = {
        ...progressRef.current,
        gems: progressRef.current.gems + defeatedEnemy.gemReward,
      };
      progressRef.current = nextProgress;
      setProgress(nextProgress);

      setCombatUi({ ...INITIAL_COMBAT });
      runDogGemFetch(
        playerGridPosRef.current,
        levelRef.current,
        collectedGemTilesRef.current
      );

      advanceMissionProgress('KILL_ENEMIES', 1);
      if (defeatedEnemy.isBoss) {
        advanceMissionProgress('KILL_BOSS', 1);
      }

      enemiesKilledRef.current += 1;
      if (enemiesKilledRef.current % 5 === 0) {
        const curLevel = levelRef.current;
        const enemyShields: Record<string, boolean> = {};
        for (const [key, enemy] of Object.entries(curLevel.enemySpawns)) {
          enemyShields[key] = Boolean(enemy.hasShield);
        }
        let safeHp = 300;
        try {
          const hpBig = BigInt(sim.playerHp);
          safeHp = hpBig > 2147483647n ? 2147483647 : Number(hpBig);
        } catch {
          safeHp = 300;
        }
        const autoQuickSave: SaveSlotData = {
          slotId: 'autosave',
          name: 'Quick Save',
          savedAt: Date.now(),
          progress: nextProgress,
          activeRun: {
            levelNumber: curLevel.number,
            playerGridPos: playerGridPosRef.current,
            facing: facingRef.current,
            playerHp: safeHp,
            playerHpBig: sim.playerHp,
            dogHp: sim.dogHp,
            defeatedTiles: nextDefeated,
            collectedGemTiles: collectedGemTilesRef.current,
            stageGemsEarned: nextStageGems,
            enemyShields,
          },
        };
        setQuickSave(autoQuickSave);
        try {
          localStorage.setItem(QUICK_SAVE_KEY, JSON.stringify(autoQuickSave));
        } catch {
          // Ignore storage errors
        }
        setGemToast(`Auto Quick Saved! (${enemiesKilledRef.current} enemies defeated)`);
      }

      if (levelRef.current.isGodChallenge) {
        completeStage(0);
      }
    },
    [runDogGemFetch, advanceMissionProgress, completeStage]
  );

  // Navigation Handlers
  const canMoveForward = (() => {
    const d = DIRECTIONS[facing];
    const nx = playerGridPos.x + d.dx;
    const nz = playerGridPos.z + d.dz;
    return (
      nz >= 0 &&
      nz < level.gridHeight &&
      nx >= 0 &&
      nx < level.gridWidth &&
      level.cells[nz][nx] !== 'WALL'
    );
  })();

  const canGoLeft = (() => {
    const leftDir = DIRECTIONS[((facing + 3) % 4) as DirectionIndex];
    const nx = playerGridPos.x + leftDir.dx;
    const nz = playerGridPos.z + leftDir.dz;
    return (
      nz >= 0 &&
      nz < level.gridHeight &&
      nx >= 0 &&
      nx < level.gridWidth &&
      level.cells[nz][nx] !== 'WALL'
    );
  })();

  const canGoRight = (() => {
    const rightDir = DIRECTIONS[((facing + 1) % 4) as DirectionIndex];
    const nx = playerGridPos.x + rightDir.dx;
    const nz = playerGridPos.z + rightDir.dz;
    return (
      nz >= 0 &&
      nz < level.gridHeight &&
      nx >= 0 &&
      nx < level.gridWidth &&
      level.cells[nz][nx] !== 'WALL'
    );
  })();

  const stepForward = useCallback(() => {
    if (combatSimRef.current.active || stageCleared || playerDefeated) return;
    const d = DIRECTIONS[facing];
    const nx = playerGridPos.x + d.dx;
    const nz = playerGridPos.z + d.dz;
    if (
      nz < 0 ||
      nz >= level.gridHeight ||
      nx < 0 ||
      nx >= level.gridWidth ||
      level.cells[nz][nx] === 'WALL'
    ) {
      return;
    }

    const nextPos = { x: nx, z: nz };
    setPlayerGridPos(nextPos);
    setGemToast(null);

    const key = `${nx},${nz}`;
    const enemy = level.enemySpawns[key];
    if (enemy && !defeatedTiles.includes(key)) {
      beginEncounter(key, enemy, playerHp);
      return;
    }
    let nextCollected = collectedGemTiles;
    if (level.gemSpawns.includes(key) && !collectedGemTiles.includes(key)) {
      soundEngine.playGemPickup();
      nextCollected = [...collectedGemTiles, key];
      setCollectedGemTiles(nextCollected);
      setStageGemsEarned((prev) => prev + GEM_PICKUP_VALUE);
      setProgress((prev) => ({ ...prev, gems: prev.gems + GEM_PICKUP_VALUE }));
      setGemToast(`+${GEM_PICKUP_VALUE} Gems collected!`);
      advanceMissionProgress('COLLECT_GEMS', 1);
    }
    runDogGemFetch(nextPos, level, nextCollected);
    if (nx === level.exitPos.x && nz === level.exitPos.z) {
      if (level.isFinalBoss || level.isGodChallenge) {
        const remainingFoes = Object.keys(level.enemySpawns).some(
          (enemyKey) => !defeatedTiles.includes(enemyKey)
        );
        if (remainingFoes) {
          setGemToast(
            level.isGodChallenge
              ? 'Defeat Shendi to claim the God Challenge victory!'
              : 'Defeat Cerberous & Marida before claiming Final Boss victory!'
          );
          return;
        }
      }
      completeStage(level.clearBonusGems);
    }
  }, [
    facing,
    playerGridPos,
    level,
    defeatedTiles,
    collectedGemTiles,
    playerHp,
    stageCleared,
    playerDefeated,
    beginEncounter,
    completeStage,
    runDogGemFetch,
    advanceMissionProgress,
  ]);

  const turnLeft = useCallback(() => {
    if (combatSimRef.current.active || stageCleared || playerDefeated) return;
    setGemToast(null);
    setFacing((f) => ((f + 3) % 4) as DirectionIndex);
  }, [stageCleared, playerDefeated]);

  const turnRight = useCallback(() => {
    if (combatSimRef.current.active || stageCleared || playerDefeated) return;
    setGemToast(null);
    setFacing((f) => ((f + 1) % 4) as DirectionIndex);
  }, [stageCleared, playerDefeated]);

  const turnAround = useCallback(() => {
    if (combatSimRef.current.active || stageCleared || playerDefeated) return;
    setGemToast(null);
    setFacing((f) => ((f + 2) % 4) as DirectionIndex);
  }, [stageCleared, playerDefeated]);

  const handleExplorationButtonClick = useCallback((action: () => void) => {
    if (
      pointerStartedInCombatRef.current ||
      performance.now() - combatEndedAtRef.current < 400
    ) {
      pointerStartedInCombatRef.current = false;
      return;
    }
    action();
  }, []);

  // Combat Gesture Handlers
  const triggerSlash = useCallback((deltaX = 1, isMega = false) => {
    const sim = combatSimRef.current;
    if (!sim.active || sim.swordCooldown > 0 || !sim.enemy) return;

    const stats = getPlayerStats(progressRef.current);
    const gem = stats.equippedGem;
    const speedMult = stats.attackSpeedMultiplier;
    sim.swordMaxCooldown = ((isMega ? 0.72 : 0.48) * (gem?.swingCooldownMultiplier ?? 1)) / speedMult;
    sim.swordCooldown = sim.swordMaxCooldown;
    sim.slashDuration = (isMega ? 0.34 : 0.24) / speedMult;
    sim.slashTimer = sim.slashDuration;
    sim.slashDir = deltaX >= 0 ? 1 : -1;
    sim.isChargingMega = false;
    sim.megaChargeTimer = 0;
    sim.isMegaSlashing = isMega;

    soundEngine.playSwing();

    let isCrit = false;
    const isInfiniteUnblockable = stats.infiniteUnblockable;
    const enemyGuardUp =
      !isInfiniteUnblockable && Boolean(sim.enemy.hasShield) && sim.aiPhase === 'IDLE';
    const enemyBlockedMega =
      !isInfiniteUnblockable &&
      isMega &&
      Boolean(sim.enemy.hasShield) &&
      sim.aiPhase !== 'STAGGERED' &&
      sim.aiPhase !== 'RECOVER';
    let finalDmgLabel = '';

    if (isInfiniteUnblockable) {
      if (gem && gem.critChance > 0 && Math.random() < gem.critChance) {
        isCrit = true;
      }
      sim.enemyHp = 0;
      finalDmgLabel = '∞';
    } else {
      let dmg =
        (stats.kcatanaEquipped ? stats.kcatanaDamage ?? 10000000 : stats.baseDamage) *
        (isMega ? 2.5 : 1);
      if (gem) {
        if (gem.bonusFireDamageRatio > 0) dmg *= 1 + gem.bonusFireDamageRatio;
        if (gem.critChance > 0 && Math.random() < gem.critChance) {
          dmg *= 1.65;
          isCrit = true;
        }
      }
      if (enemyBlockedMega) {
        dmg *= 0.4;
      } else if (enemyGuardUp) {
        dmg *= 0.55;
      } else if (
        !isMega &&
        (sim.aiPhase === 'STAGGERED' ||
          sim.aiPhase === 'RECOVER' ||
          (sim.enemy.hasShield &&
            (sim.aiPhase === 'WINDUP_BLOCKABLE' || sim.aiPhase === 'WINDUP_UNBLOCKABLE')))
      ) {
        dmg *= 1.25;
      }
      const finalDmgNum = Math.max(1, Math.round(dmg));
      sim.enemyHp = Math.max(0, sim.enemyHp - finalDmgNum);
      finalDmgLabel = finalDmgNum.toLocaleString();
    }

    sim.enemyHitFlash = 1;
    if (enemyBlockedMega || enemyGuardUp) {
      soundEngine.playBlock();
    } else {
      soundEngine.playHit(isMega || isCrit || isInfiniteUnblockable);
    }

    if (stats.garlntletsEquipped) {
      sim.feedbackText = isMega
        ? isCrit
          ? 'MEGA GARLNTLET CRIT! -∞'
          : 'MEGA GARLNTLET! -∞'
        : isCrit
          ? 'GARLNTLET CRIT! -∞'
          : 'GARLNTLET SMASH! -∞';
    } else if (isInfiniteUnblockable) {
      sim.feedbackText = isMega
        ? isCrit
          ? 'MEGA INFINITE CRIT! -∞'
          : 'MEGA INFINITE! -∞'
        : isCrit
          ? 'INFINITE CRIT! -∞'
          : 'INFINITE CLEAVE! -∞';
    } else if (enemyBlockedMega) {
      sim.feedbackText = `SHIELD BLOCKED MEGA! -${finalDmgLabel}`;
    } else if (isMega) {
      sim.feedbackText = isCrit ? `MEGA CRIT -${finalDmgLabel}!` : `MEGA HIT! -${finalDmgLabel}!`;
    } else if (enemyGuardUp) {
      sim.feedbackText = `SHIELDED! -${finalDmgLabel} (Strike on wind-up!)`;
    } else if (isCrit) {
      sim.feedbackText = `CRIT -${finalDmgLabel}!`;
    } else {
      sim.feedbackText = `-${finalDmgLabel}`;
    }

    if (sim.enemy.isBoss && sim.bossPhase === 1 && sim.enemyHp > 0 && sim.enemyHp <= sim.enemy.maxHp / 2) {
      sim.bossPhase = 2;
      sim.aiPhase = 'STAGGERED';
      sim.aiTimer = 0.65;
      sim.comboHitIndex = 1;
      sim.comboHitsTotal = 3;
      sim.feedbackText = `${sim.enemy.name} ENRAGED — PHASE 2!`;
    }

    if (sim.enemyHp <= 0) {
      handleEnemyDefeated(sim.enemy, sim.tileKey);
    }
  }, [handleEnemyDefeated]);

  const startAttackHold = useCallback(() => {
    const sim = combatSimRef.current;
    if (!sim.active) return;
    sim.isChargingMega = true;
    sim.megaChargeTimer = 0;
  }, []);

  const releaseAttackHold = useCallback(() => {
    const sim = combatSimRef.current;
    if (!sim.isChargingMega) return;
    const charged = sim.megaChargeTimer >= sim.megaChargeDuration;
    sim.isChargingMega = false;
    sim.megaChargeTimer = 0;
    if (sim.active) {
      triggerSlash(1, charged);
    }
  }, [triggerSlash]);

  const cancelAttackHold = useCallback(() => {
    const sim = combatSimRef.current;
    sim.isChargingMega = false;
    sim.megaChargeTimer = 0;
  }, []);

  const triggerDodge = useCallback((side: -1 | 1) => {
    const sim = combatSimRef.current;
    if (!sim.active || sim.dodgeTimer > 0) return;
    sim.dodgeSide = side;
    sim.dodgeTimer = sim.dodgeDuration;
    sim.isBlocking = false;
    soundEngine.playDodge();
  }, []);

  const setShieldBlocking = useCallback((holding: boolean) => {
    const sim = combatSimRef.current;
    if (!sim.active) return;
    sim.isBlocking = holding && sim.dodgeTimer <= 0;
  }, []);

  // Real-time 60fps Combat Loop
  useEffect(() => {
    let rafId = 0;
    let lastTs = performance.now();

    const loop = (now: number) => {
      const dt = Math.min((now - lastTs) / 1000, 0.05);
      lastTs = now;

      const sim = combatSimRef.current;
      if (sim.active && sim.enemy && activeTabRef.current === 'play') {
        if (sim.swordCooldown > 0) sim.swordCooldown = Math.max(0, sim.swordCooldown - dt);
        if (sim.slashTimer > 0) {
          sim.slashTimer = Math.max(0, sim.slashTimer - dt);
          if (sim.slashTimer <= 0) sim.isMegaSlashing = false;
        }
        if (sim.isChargingMega && sim.swordCooldown <= 0) {
          sim.megaChargeTimer = Math.min(sim.megaChargeDuration, sim.megaChargeTimer + dt);
          if (sim.megaChargeTimer >= sim.megaChargeDuration) {
            triggerSlash(1, true);
          }
        }
        if (sim.enemyHitFlash > 0) sim.enemyHitFlash = Math.max(0, sim.enemyHitFlash - dt * 3.5);
        if (sim.playerHitFlash > 0) sim.playerHitFlash = Math.max(0, sim.playerHitFlash - dt * 3);
        if (sim.shadowFormTimer > 0) sim.shadowFormTimer = Math.max(0, sim.shadowFormTimer - dt);

        if (sim.dodgeTimer > 0) {
          sim.dodgeTimer = Math.max(0, sim.dodgeTimer - dt);
          if (sim.dodgeTimer <= 0) sim.dodgeSide = 0;
        }

        const phaseSpeed = sim.bossPhase === 2 ? 1.32 : 1;
        const unblockableProb =
          sim.bossPhase === 2
            ? Math.min(0.55, sim.enemy.unblockableChance + 0.14)
            : sim.enemy.unblockableChance;
        sim.aiTimer -= dt;

        if (sim.aiPhase === 'IDLE' && sim.aiTimer <= 0) {
          sim.comboHitsTotal =
            sim.enemy.isBoss || sim.enemy.visualKind === 'cerberous' || sim.bossPhase === 2
              ? 3
              : 2;
          sim.comboHitIndex = 1;
          sim.unblockable = Math.random() < unblockableProb;
          sim.windupDuration = sim.enemy.windupSec / phaseSpeed;
          sim.aiTimer = sim.windupDuration;
          sim.aiPhase = sim.unblockable ? 'WINDUP_UNBLOCKABLE' : 'WINDUP_BLOCKABLE';
        } else if (
          (sim.aiPhase === 'WINDUP_BLOCKABLE' || sim.aiPhase === 'WINDUP_UNBLOCKABLE') &&
          sim.aiTimer <= 0
        ) {
          sim.aiPhase = 'STRIKE';
          sim.aiTimer = 0.22;
          sim.strikeDealt = false;
        } else if (sim.aiPhase === 'STRIKE') {
          if (!sim.strikeDealt) {
            sim.strikeDealt = true;
            const stats = getPlayerStats(progressRef.current);
            const baseDmg =
              sim.bossPhase === 2
                ? Math.round(sim.enemy.attackDamage * 1.25)
                : sim.enemy.attackDamage;
            const isImmuneArmor =
              stats.armorReduction >= 1 || Boolean(stats.equippedArmor?.isImortalArmor);
            const rawDmg = isImmuneArmor
              ? 0
              : Math.max(1, Math.round(baseDmg * (1 - stats.armorReduction)));
            const hasFollowUp = sim.comboHitIndex < sim.comboHitsTotal;
            const hitTag =
              sim.comboHitsTotal > 1 ? ` (${sim.comboHitIndex}/${sim.comboHitsTotal})` : '';

            let hitEvaded = false;
            if (sim.dodgeTimer > 0.08) {
              hitEvaded = true;
              sim.feedbackText = hasFollowUp
                ? `DODGED${hitTag} — Follow-up incoming!`
                : `DODGED!${hitTag}`;
              advanceMissionProgress('DEFEND_STRIKES', 1);
            } else if (
              stats.equippedArmor?.isShadowArmor &&
              Math.random() < SHADOW_FORM_EVADE_CHANCE
            ) {
              hitEvaded = true;
              sim.shadowFormTimer = SHADOW_FORM_DURATION_SEC;
              soundEngine.playDodge();
              advanceMissionProgress('DEFEND_STRIKES', 1);
              sim.feedbackText = hasFollowUp
                ? `SHADOW FORM! Evaded${hitTag} — Follow-up incoming!`
                : `SHADOW FORM! Untouchable!${hitTag}`;
            } else if (sim.isBlocking && !sim.unblockable) {
              const reduced = isImmuneArmor
                ? 0
                : Math.max(1, Math.round(rawDmg * (1 - stats.blockReduction)));
              if (reduced > 0) {
                sim.playerHp = subtractHpString(sim.playerHp, reduced);
                sim.playerHitFlash = 0.35;
              }
              soundEngine.playBlock();
              advanceMissionProgress('DEFEND_STRIKES', 1);
              if (
                reduced > 0 &&
                stats.equippedArmor?.isNaniteArmor &&
                BigInt(sim.playerHp) > 0n &&
                naniteRegenTimerRef.current <= 0
              ) {
                naniteRegenTimerRef.current = NANITE_REGEN_DELAY_SEC;
                naniteLastSecRef.current = NANITE_REGEN_DELAY_SEC;
                setNaniteCountdownSec(NANITE_REGEN_DELAY_SEC);
              }
              if (hasFollowUp) {
                sim.feedbackText = `BLOCKED${hitTag} (-${reduced}) — Pressing attack!`;
              } else {
                sim.feedbackText = `BLOCKED (-${reduced})`;
                if (!sim.enemy.isBoss) {
                  sim.aiPhase = 'STAGGERED';
                  sim.aiTimer = 0.85;
                }
              }
            } else if (isImmuneArmor) {
              hitEvaded = true;
              soundEngine.playBlock();
              sim.feedbackText = hasFollowUp
                ? `IMORTAL ARMOR! -0 DMG${hitTag} — Immune!`
                : `IMORTAL ARMOR! -0 DMG${hitTag}`;
            } else {
              sim.playerHp = subtractHpString(sim.playerHp, rawDmg);
              sim.playerHitFlash = 1;
              sim.feedbackText =
                sim.unblockable && sim.isBlocking
                  ? `GUARD BROKEN! -${rawDmg}${hitTag}`
                  : `HIT! -${rawDmg}${hitTag}`;
              soundEngine.playHit(true);
              if (stats.equippedArmor?.isNaniteArmor && BigInt(sim.playerHp) > 0n && naniteRegenTimerRef.current <= 0) {
                naniteRegenTimerRef.current = NANITE_REGEN_DELAY_SEC;
                naniteLastSecRef.current = NANITE_REGEN_DELAY_SEC;
                setNaniteCountdownSec(NANITE_REGEN_DELAY_SEC);
              }
            }
            setPlayerHp(sim.playerHp);
            const isDogImmuneArmor =
              stats.dogArmorReduction >= 1 || Boolean(stats.equippedDogArmor?.isImortalArmor);
            const dogShadowEvade =
              Boolean(stats.equippedDogArmor?.isShadowArmor) &&
              Math.random() < SHADOW_FORM_EVADE_CHANCE;
            const dogRawDmg =
              isDogImmuneArmor || dogShadowEvade
                ? 0
                : Math.max(1, Math.round(baseDmg * (1 - stats.dogArmorReduction)));
            if (stats.activeDogId && sim.dogHp > 0 && !hitEvaded && rawDmg > 0 && dogRawDmg > 0) {
              const dogSplash = Math.max(1, Math.round(dogRawDmg * 0.35));
              sim.dogHp = Math.max(0, sim.dogHp - dogSplash);
              setDogHp(sim.dogHp);
            }
            if (BigInt(sim.playerHp) <= 0n) {
              sim.active = false;
              naniteRegenTimerRef.current = 0;
              naniteLastSecRef.current = 0;
              setNaniteCountdownSec(0);
              setPlayerDefeated(true);
            }
          }
          if (sim.aiTimer <= 0 && sim.active && sim.aiPhase === 'STRIKE') {
            if (sim.comboHitIndex < sim.comboHitsTotal) {
              sim.comboHitIndex += 1;
              sim.unblockable = Math.random() < unblockableProb;
              sim.windupDuration = Math.max(0.28, (sim.enemy.windupSec * 0.56) / phaseSpeed);
              sim.aiTimer = sim.windupDuration;
              sim.aiPhase = sim.unblockable ? 'WINDUP_UNBLOCKABLE' : 'WINDUP_BLOCKABLE';
            } else {
              sim.aiPhase = 'RECOVER';
              sim.aiTimer = 0.45 / phaseSpeed;
            }
          }
        } else if (
          (sim.aiPhase === 'RECOVER' || sim.aiPhase === 'STAGGERED') &&
          sim.aiTimer <= 0
        ) {
          sim.aiPhase = 'IDLE';
          sim.aiTimer = (sim.enemy.attackIntervalSec / phaseSpeed) * 0.65;
        }

        if (sim.dogBiteTimer > 0) {
          sim.dogBiteTimer = Math.max(0, sim.dogBiteTimer - dt);
        }
        const loopStats = getPlayerStats(progressRef.current);
        if (loopStats.activeDogId && sim.dogHp > 0) {
          sim.dogAttackTimer -= dt;
          if (sim.dogAttackTimer <= 0) {
            sim.dogAttackTimer = PET_ATTACK_INTERVAL_SEC;
            sim.dogBiteTimer = sim.dogBiteDuration;
            const dogDmg = loopStats.dogAttackDamage;
            sim.enemyHp = Math.max(0, sim.enemyHp - dogDmg);
            sim.enemyHitFlash = 0.85;
            soundEngine.playHit(false);
            sim.feedbackText = `${loopStats.dogName ?? 'Armored War Dog'} ${
              loopStats.activeDogId === 'marida' ? 'strikes' : 'bites'
            }! -${dogDmg.toLocaleString()}`;

            if (
              sim.enemy.isBoss &&
              sim.bossPhase === 1 &&
              sim.enemyHp > 0 &&
              sim.enemyHp <= sim.enemy.maxHp / 2
            ) {
              sim.bossPhase = 2;
              sim.aiPhase = 'STAGGERED';
              sim.aiTimer = 0.65;
              sim.comboHitIndex = 1;
              sim.comboHitsTotal = 3;
              sim.feedbackText = `${sim.enemy.name} ENRAGED — PHASE 2!`;
            }

            if (sim.enemyHp <= 0) {
              handleEnemyDefeated(sim.enemy, sim.tileKey);
            }
          }
        } else {
          sim.dogBiteTimer = 0;
        }

        const telegraphProgress =
          sim.aiPhase === 'WINDUP_BLOCKABLE' || sim.aiPhase === 'WINDUP_UNBLOCKABLE'
            ? Math.min(1, Math.max(0, 1 - sim.aiTimer / Math.max(0.01, sim.windupDuration)))
            : sim.aiPhase === 'STRIKE'
              ? 1
              : 0;

        if (sim.active && sim.enemy) {
          setCombatUi({
            active: sim.active,
            tileKey: sim.tileKey,
            enemy: sim.enemy,
            enemyHp: sim.enemyHp,
            enemyMaxHp: sim.enemy.maxHp,
            bossPhase: sim.bossPhase,
            dogHp: sim.dogHp,
            dogMaxHp: sim.dogMaxHp,
            isBlocking: sim.isBlocking,
            dodgeSide: sim.dodgeSide,
            dodgeProgress: sim.dodgeTimer > 0 ? sim.dodgeTimer / sim.dodgeDuration : 0,
            slashProgress: sim.slashTimer > 0 ? 1 - sim.slashTimer / sim.slashDuration : 0,
            slashDir: sim.slashDir,
            cooldownRatio: sim.swordCooldown / Math.max(0.01, sim.swordMaxCooldown),
            megaChargeProgress: sim.isChargingMega
              ? Math.min(1, sim.megaChargeTimer / sim.megaChargeDuration)
              : 0,
            isMegaSlashing: sim.isMegaSlashing,
            dogBiteProgress:
              sim.dogBiteTimer > 0
                ? Math.min(1, Math.max(0, 1 - sim.dogBiteTimer / Math.max(0.01, sim.dogBiteDuration)))
                : 0,
            aiPhase: sim.aiPhase,
            telegraphProgress,
            enemyHitFlash: sim.enemyHitFlash,
            playerHitFlash: sim.playerHitFlash,
            shadowFormProgress:
              sim.shadowFormTimer > 0 ? Math.min(1, sim.shadowFormTimer / SHADOW_FORM_DURATION_SEC) : 0,
            feedbackText: sim.feedbackText,
            comboHitIndex: sim.comboHitIndex,
            comboHitsTotal: sim.comboHitsTotal,
          });
        }
      }

      // Nanite Armor special: 15s after getting hit, restore +100 HP (works in combat & exploration)
      const naniteStats = getPlayerStats(progressRef.current);
      if (!naniteStats.equippedArmor?.isNaniteArmor || playerDefeatedRef.current || stageClearedRef.current) {
        if (naniteRegenTimerRef.current > 0 || naniteLastSecRef.current > 0) {
          naniteRegenTimerRef.current = 0;
          naniteLastSecRef.current = 0;
          setNaniteCountdownSec(0);
        }
      } else if (naniteRegenTimerRef.current > 0) {
        naniteRegenTimerRef.current = Math.max(0, naniteRegenTimerRef.current - dt);
        const ceilSec = Math.ceil(naniteRegenTimerRef.current);
        if (naniteRegenTimerRef.current <= 0) {
          naniteLastSecRef.current = 0;
          setNaniteCountdownSec(0);
          const curHpStr = sim.active ? sim.playerHp : playerHpRef.current;
          const healedStr = healHpString(curHpStr, NANITE_REGEN_HEAL_HP, naniteStats.maxHpDisplay);
          if (sim.active) {
            sim.playerHp = healedStr;
            sim.feedbackText = `NANITE REPAIR! +${NANITE_REGEN_HEAL_HP} HP`;
          } else {
            setGemToast(`Nanite Armor repaired +${NANITE_REGEN_HEAL_HP} HP!`);
          }
          setPlayerHp(healedStr);
          if (
            naniteStats.equippedDogArmor?.isNaniteArmor &&
            naniteStats.activeDogId &&
            sim.dogHp > 0 &&
            sim.dogHp < naniteStats.dogMaxHp
          ) {
            const nextDogHp = Math.min(naniteStats.dogMaxHp, sim.dogHp + NANITE_REGEN_HEAL_HP);
            sim.dogHp = nextDogHp;
            setDogHp(nextDogHp);
          }
          soundEngine.playGemPickup();
        } else if (ceilSec !== naniteLastSecRef.current) {
          naniteLastSecRef.current = ceilSec;
          setNaniteCountdownSec(ceilSec);
        }
      }

      rafId = requestAnimationFrame(loop);
    };

    rafId = requestAnimationFrame(loop);
    return () => cancelAnimationFrame(rafId);
  }, [triggerSlash, handleEnemyDefeated, advanceMissionProgress]);

  // Keyboard Controls for Desktop Playtesting
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (activeTab !== 'play') return;
      if (combatSimRef.current.active) {
        if (e.code === 'Space') {
          e.preventDefault();
          if (!e.repeat) startAttackHold();
        } else if (e.key === 'Shift') {
          setShieldBlocking(true);
        } else if (e.key === 'q' || e.key === 'Q' || e.key === 'ArrowLeft' || e.key === 'a') {
          triggerDodge(-1);
        } else if (e.key === 'e' || e.key === 'E' || e.key === 'ArrowRight' || e.key === 'd') {
          triggerDodge(1);
        }
      } else {
        if (e.key === 'w' || e.key === 'W' || e.key === 'ArrowUp') {
          e.preventDefault();
          stepForward();
        } else if (e.key === 'a' || e.key === 'A' || e.key === 'ArrowLeft') {
          turnLeft();
        } else if (e.key === 'd' || e.key === 'D' || e.key === 'ArrowRight') {
          turnRight();
        } else if (e.key === 's' || e.key === 'S' || e.key === 'ArrowDown') {
          turnAround();
        }
      }
    };

    const onKeyUp = (e: KeyboardEvent) => {
      if (e.key === 'Shift') setShieldBlocking(false);
      if (e.code === 'Space') releaseAttackHold();
    };

    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
    };
  }, [
    activeTab,
    stepForward,
    turnLeft,
    turnRight,
    turnAround,
    startAttackHold,
    releaseAttackHold,
    triggerDodge,
    setShieldBlocking,
  ]);

  const handleUpgradeSword = () => {
    if (progress.swordLevel >= MAX_GEAR_LEVEL) return;
    const stats = getPlayerStats(progress);
    if (progress.gems < stats.swordUpgradeCost) return;
    setProgress((prev) => ({
      ...prev,
      gems: prev.gems - stats.swordUpgradeCost,
      swordLevel: Math.min(MAX_GEAR_LEVEL, prev.swordLevel + 1),
    }));
  };

  const handleUpgradeShield = () => {
    if (progress.shieldLevel >= MAX_GEAR_LEVEL) return;
    const stats = getPlayerStats(progress);
    if (progress.gems < stats.shieldUpgradeCost) return;
    setProgress((prev) => ({
      ...prev,
      gems: prev.gems - stats.shieldUpgradeCost,
      shieldLevel: Math.min(MAX_GEAR_LEVEL, prev.shieldLevel + 1),
    }));
  };

  const handlePurchaseKcatana = () => {
    setProgress((prev) => {
      if (prev.ownsKcatana) return { ...prev, kcatanaEquipped: true, garlntletsEquipped: false };
      if (prev.swordLevel < MAX_GEAR_LEVEL) return prev;
      if (prev.gems < KCATANA_COST) return prev;
      return {
        ...prev,
        gems: prev.gems - KCATANA_COST,
        ownsKcatana: true,
        kcatanaEquipped: true,
        garlntletsEquipped: false,
        kcatanaLevel: 1,
      };
    });
    setGemToast('Kcatana Lv.1 Forged & Equipped!');
  };

  const handleUpgradeKcatana = () => {
    setProgress((prev) => {
      if (!prev.ownsKcatana) return prev;
      const curLevel = getEffectiveKcatanaLevel(prev);
      if (curLevel >= MAX_KCATANA_LEVEL) return prev;
      const cost = getKcatanaUpgradeCost(curLevel);
      if (cost === null || prev.gems < cost) return prev;
      const nextLevel = curLevel + 1;
      setGemToast(
        nextLevel >= MAX_KCATANA_LEVEL
          ? 'Kcatana Upgraded to MAX Lv.3 (Infinite · Unblockable)!'
          : `Kcatana Upgraded to Lv.${nextLevel}!`
      );
      return {
        ...prev,
        gems: prev.gems - cost,
        kcatanaLevel: nextLevel,
      };
    });
  };

  const handleToggleKcatana = (equipped: boolean) => {
    setProgress((prev) => {
      if (!prev.ownsKcatana) return prev;
      return {
        ...prev,
        kcatanaEquipped: equipped,
        garlntletsEquipped: equipped ? false : prev.garlntletsEquipped,
      };
    });
  };

  const handlePurchaseGarlntlets = () => {
    let bought = false;
    setProgress((prev) => {
      if (prev.ownsGarlntlets) {
        bought = true;
        return { ...prev, garlntletsEquipped: true, kcatanaEquipped: false };
      }
      if (prev.gems < GARLNTLETS_COST) return prev;
      bought = true;
      return {
        ...prev,
        gems: prev.gems - GARLNTLETS_COST,
        ownsGarlntlets: true,
        garlntletsEquipped: true,
        kcatanaEquipped: false,
      };
    });
    if (bought) {
      soundEngine.playVictory();
      setGemToast('Garlntlets (Metal Gloves) Forged & Equipped! Infinite · Unblockable · +75% Speed!');
    }
  };

  const handleToggleGarlntlets = (equipped: boolean) => {
    setProgress((prev) => {
      if (!prev.ownsGarlntlets) return prev;
      return {
        ...prev,
        garlntletsEquipped: equipped,
        kcatanaEquipped: equipped ? false : prev.kcatanaEquipped,
      };
    });
  };

  const handleActivateDevMode = useCallback(() => {
    setProgress((prev) => {
      if (!prev.devModeActive) {
        try {
          localStorage.setItem(PRE_DEV_BACKUP_KEY, JSON.stringify(prev));
        } catch {
          // Ignore storage errors
        }
      }
      const next: PlayerProgress = {
        ...prev,
        swordLevel: MAX_GEAR_LEVEL,
        shieldLevel: MAX_GEAR_LEVEL,
        ownsKcatana: true,
        kcatanaEquipped: true,
        kcatanaLevel: MAX_KCATANA_LEVEL,
        ownsGarlntlets: true,
        garlntletsEquipped: false,
        ownsArmoredDog: true,
        ownsCerberous: true,
        ownsMarida: true,
        equippedDogId: 'cerberous',
        armoredDogEquipped: true,
        ownedArmorIds: ARMOR_TIERS.map((a) => a.id),
        equippedArmorId: 'imortal',
        ownedDogArmorIds: ARMOR_TIERS.map((a) => a.id),
        equippedDogArmorId: 'imortal',
        ownedClassIds: HERO_CLASSES.map((c) => c.id),
        gems: DEV_MODE_GEMS,
        devModeActive: true,
      };
      const nextDogMax = getPlayerStats(next).dogMaxHp;
      combatSimRef.current.dogMaxHp = nextDogMax;
      combatSimRef.current.dogHp = nextDogMax;
      setDogHp(nextDogMax);
      setPlayerHp(DEV_MODE_HP);
      return next;
    });
    setGemToast(
      'Dev Mode Activated! Lv.99 Gear · Kcatana Lv.3 · Garlntlets · Imortal Armor · Cerberous & Marida · 9,999,999,999 Gems · 99999999999999999999999 HP'
    );
  }, []);

  const handleDeactivateDevMode = useCallback(() => {
    try {
      localStorage.removeItem(PRE_DEV_BACKUP_KEY);
    } catch {
      // Ignore storage errors
    }
    const stageOne = rollLevelShields(LEVELS[0]);
    combatSimRef.current.active = false;
    naniteRegenTimerRef.current = 0;
    naniteLastSecRef.current = 0;
    setNaniteCountdownSec(0);
    setProgress((prev) => {
      const next: PlayerProgress = {
        ...prev,
        highestUnlockedLevel: 1,
        swordLevel: 1,
        shieldLevel: 1,
        ownsKcatana: false,
        kcatanaEquipped: false,
        kcatanaLevel: 1,
        ownsGarlntlets: false,
        garlntletsEquipped: false,
        ownsArmoredDog: false,
        ownsCerberous: false,
        ownsMarida: false,
        equippedDogId: null,
        armoredDogEquipped: false,
        ownedArmorIds: [],
        equippedArmorId: null,
        ownedDogArmorIds: [],
        equippedDogArmorId: null,
        ownedClassIds: [],
        equippedClassId: null,
        gems: 200,
        devModeActive: false,
      };
      const nextStats = getPlayerStats(next);
      combatSimRef.current.dogMaxHp = nextStats.dogMaxHp;
      combatSimRef.current.dogHp = nextStats.dogMaxHp;
      setDogHp(nextStats.dogMaxHp);
      return next;
    });
    setLevel(stageOne);
    setPlayerGridPos(stageOne.startPos);
    setFacing(stageOne.startDir);
    setDefeatedTiles([]);
    setCollectedGemTiles([]);
    setDogFetchPos(null);
    setPlayerHp(DEV_MODE_EXIT_HP);
    setStageCleared(false);
    setPlayerDefeated(false);
    setStageGemsEarned(0);
    setUnlockedGemName(null);
    setCerberousUnlocked(false);
    setMaridaUnlocked(false);
    setCombatUi(INITIAL_COMBAT);
    setActiveTab('play');
    setGemToast(
      'Dev Mode Deactivated! Returned to Stage 1 · Sword & Shield Lv.1 · Lost Rexy & Dev Gear · 200 Gems · 10,000 HP'
    );
  }, []);

  const handleEquipGem = (gemId: string | null) => {
    setProgress((prev) => ({ ...prev, equippedBossGemId: gemId }));
  };

  const handlePurchaseArmor = (armor: ArmorTier) => {
    setProgress((prev) => {
      const owned = prev.ownedArmorIds ?? [];
      let next: PlayerProgress | null = null;
      if (owned.includes(armor.id)) {
        next = { ...prev, equippedArmorId: armor.id };
      } else if (isArmorUnlockedToBuy(armor, owned) && prev.gems >= armor.priceGems) {
        next = {
          ...prev,
          gems: prev.gems - armor.priceGems,
          ownedArmorIds: [...owned, armor.id],
          equippedArmorId: armor.id,
        };
      }
      if (!next) return prev;
      if (!armor.isNaniteArmor) {
        naniteRegenTimerRef.current = 0;
        naniteLastSecRef.current = 0;
        setNaniteCountdownSec(0);
      }
      const oldMax = getPlayerStats(prev).maxHp;
      const nextStats = getPlayerStats(next);
      const hpDelta = Math.max(0, nextStats.maxHp - oldMax);
      setPlayerHp((hp) => {
        try {
          if (BigInt(hp) > BigInt(nextStats.maxHpDisplay)) return hp;
        } catch {
          // ignore
        }
        return hpDelta > 0
          ? healHpString(hp, hpDelta, nextStats.maxHpDisplay)
          : clampHpString(hp, '1', nextStats.maxHpDisplay);
      });
      return next;
    });
  };

  const handlePurchaseDogArmor = (armor: ArmorTier) => {
    setProgress((prev) => {
      const ownedDog = prev.ownedDogArmorIds ?? [];
      const price = getDogArmorPrice(armor);
      let next: PlayerProgress | null = null;
      if (ownedDog.includes(armor.id)) {
        next = { ...prev, equippedDogArmorId: armor.id };
      } else if (isDogArmorUnlockedToBuy(armor, ownedDog) && prev.gems >= price) {
        next = {
          ...prev,
          gems: prev.gems - price,
          ownedDogArmorIds: [...ownedDog, armor.id],
          equippedDogArmorId: armor.id,
        };
      }
      if (!next) return prev;
      const oldDogMax = getPlayerStats(prev).dogMaxHp;
      const nextDogMax = getPlayerStats(next).dogMaxHp;
      const delta = Math.max(0, nextDogMax - oldDogMax);
      combatSimRef.current.dogMaxHp = nextDogMax;
      setDogHp((hp) => {
        const updated =
          nextDogMax <= 0
            ? 0
            : Math.min(nextDogMax, hp <= 0 && !combatSimRef.current.active ? nextDogMax : hp + delta);
        combatSimRef.current.dogHp = updated;
        return updated;
      });
      return next;
    });
  };

  const handleEquipDogArmor = (armorId: string | null) => {
    setProgress((prev) => {
      if (armorId !== null && !(prev.ownedDogArmorIds ?? []).includes(armorId)) {
        return prev;
      }
      const next = { ...prev, equippedDogArmorId: armorId };
      const oldDogMax = getPlayerStats(prev).dogMaxHp;
      const nextDogMax = getPlayerStats(next).dogMaxHp;
      const delta = nextDogMax - oldDogMax;
      combatSimRef.current.dogMaxHp = nextDogMax;
      setDogHp((hp) => {
        const updated =
          nextDogMax <= 0 ? 0 : hp <= 0 ? 0 : Math.max(1, Math.min(nextDogMax, hp + delta));
        combatSimRef.current.dogHp = updated;
        return updated;
      });
      return next;
    });
  };

  const handlePurchaseDog = () => {
    setProgress((prev) => {
      if (prev.ownsArmoredDog) {
        const next: PlayerProgress = { ...prev, equippedDogId: 'base', armoredDogEquipped: true };
        const nextMax = getPlayerStats(next).dogMaxHp;
        combatSimRef.current.dogMaxHp = nextMax;
        combatSimRef.current.dogHp = nextMax;
        setDogHp(nextMax);
        return next;
      }
      if (prev.gems < ARMORED_DOG_COST) return prev;
      const next: PlayerProgress = {
        ...prev,
        gems: prev.gems - ARMORED_DOG_COST,
        ownsArmoredDog: true,
        equippedDogId: 'base',
        armoredDogEquipped: true,
      };
      const nextMax = getPlayerStats(next).dogMaxHp;
      combatSimRef.current.dogMaxHp = nextMax;
      combatSimRef.current.dogHp = nextMax;
      setDogHp(nextMax);
      return next;
    });
    setGemToast('Armored War Dog joined your party!');
  };

  const handleSelectDog = (dogId: DogId | null) => {
    setProgress((prev) => {
      if (dogId === 'base' && !prev.ownsArmoredDog) return prev;
      if (dogId === 'cerberous' && !prev.ownsCerberous) return prev;
      if (dogId === 'marida' && !prev.ownsMarida) return prev;
      const next: PlayerProgress = {
        ...prev,
        equippedDogId: dogId,
        armoredDogEquipped: dogId !== null,
      };
      const nextMax = getPlayerStats(next).dogMaxHp;
      combatSimRef.current.dogMaxHp = nextMax;
      combatSimRef.current.dogHp = nextMax;
      setDogHp(nextMax);
      return next;
    });
    if (dogId && !combatSimRef.current.active && !stageCleared && !playerDefeated) {
      runDogGemFetch(
        playerGridPosRef.current,
        levelRef.current,
        collectedGemTilesRef.current,
        true
      );
    }
  };

  const handleCallDog = useCallback(() => {
    if (dogFetchTimerRef.current !== null) {
      window.clearTimeout(dogFetchTimerRef.current);
      dogFetchTimerRef.current = null;
    }
    setDogFetchPos(null);

    const p = progressRef.current;
    let activeId = getActiveDogId(p);
    if (!activeId) {
      if (p.ownsMarida) activeId = 'marida';
      else if (p.ownsCerberous) activeId = 'cerberous';
      else if (p.ownsArmoredDog) activeId = 'base';
      if (activeId) {
        const nextProgress: PlayerProgress = {
          ...p,
          equippedDogId: activeId,
          armoredDogEquipped: true,
        };
        const nextMax = getPlayerStats(nextProgress).dogMaxHp;
        combatSimRef.current.dogMaxHp = nextMax;
        combatSimRef.current.dogHp = nextMax;
        setDogHp(nextMax);
        setProgress(nextProgress);
      }
    }

    if (!activeId) return;
    const calledName =
      activeId === 'marida' ? 'Marida' : activeId === 'cerberous' ? 'Cerberous' : 'Rexy';
    setDogCallSeq((seq) => seq + 1);
    soundEngine.playGemPickup();
    if (combatSimRef.current.active) {
      combatSimRef.current.feedbackText = `${calledName} rushed to your side!`;
    } else {
      setGemToast(`${calledName} rushed to your side!`);
    }
  }, []);

  const buildActiveRunSnapshot = useCallback((): ActiveRunSnapshot | null => {
    if (stageCleared || playerDefeated) return null;
    const enemyShields: Record<string, boolean> = {};
    for (const [key, enemy] of Object.entries(level.enemySpawns)) {
      enemyShields[key] = Boolean(enemy.hasShield);
    }
    let safeHp = 300;
    try {
      const hpBig = BigInt(playerHp);
      safeHp = hpBig > 2147483647n ? 2147483647 : Number(hpBig);
    } catch {
      safeHp = 300;
    }
    return {
      levelNumber: level.number,
      playerGridPos,
      facing,
      playerHp: safeHp,
      playerHpBig: playerHp,
      dogHp: combatSimRef.current.dogHp,
      defeatedTiles,
      collectedGemTiles,
      stageGemsEarned,
      enemyShields,
    };
  }, [
    stageCleared,
    playerDefeated,
    level,
    playerGridPos,
    facing,
    playerHp,
    defeatedTiles,
    collectedGemTiles,
    stageGemsEarned,
  ]);

  const handleQuickSave = useCallback(() => {
    const payload: SaveSlotData = {
      slotId: 'autosave',
      name: 'Quick Save',
      savedAt: Date.now(),
      progress: progressRef.current,
      activeRun: buildActiveRunSnapshot(),
    };
    setQuickSave(payload);
    try {
      localStorage.setItem(QUICK_SAVE_KEY, JSON.stringify(payload));
    } catch {
      // Ignore storage errors
    }
    setGemToast('Game Saved!');
  }, [buildActiveRunSnapshot]);

  const handleSaveToSlot = useCallback(
    (slotIndex: number) => {
      const payload: SaveSlotData = {
        slotId: `slot_${slotIndex + 1}`,
        name: `Save Slot ${slotIndex + 1}`,
        savedAt: Date.now(),
        progress: progressRef.current,
        activeRun: buildActiveRunSnapshot(),
      };
      setSaveSlots((prev) => {
        const next = [...prev];
        next[slotIndex] = payload;
        try {
          localStorage.setItem(SAVE_SLOTS_KEY, JSON.stringify(next));
        } catch {
          // Ignore storage errors
        }
        return next;
      });
      setGemToast(`Saved to Slot ${slotIndex + 1}!`);
    },
    [buildActiveRunSnapshot]
  );

  const handleLoadSlot = useCallback((slot: SaveSlotData) => {
    const restoredProgress = normalizeProgress(slot.progress);
    combatSimRef.current.active = false;
    setProgress(restoredProgress);
    setCombatUi(INITIAL_COMBAT);
    setStageCleared(false);
    setPlayerDefeated(false);
    setUnlockedGemName(null);

    if (slot.activeRun) {
      const baseLevel = findLevelByNumber(slot.activeRun!.levelNumber);
      const restoredSpawns: Record<string, EnemyDefinition> = {};
      for (const [k, enemy] of Object.entries(baseLevel.enemySpawns)) {
        const savedShield = slot.activeRun.enemyShields?.[k];
        restoredSpawns[k] =
          savedShield !== undefined && !enemy.isBoss
            ? { ...enemy, hasShield: savedShield, maxHp: savedShield ? 200 : 150 }
            : enemy;
      }
      const restoredLevel: LevelDefinition = { ...baseLevel, enemySpawns: restoredSpawns };
      const restoredStats = getPlayerStats(restoredProgress);
      const maxHpStr = restoredStats.maxHpDisplay;
      const savedHpStr = slot.activeRun.playerHpBig ?? String(slot.activeRun.playerHp);
      const restoredDogHp =
        slot.activeRun.dogHp !== undefined
          ? Math.max(0, Math.min(restoredStats.dogMaxHp, slot.activeRun.dogHp))
          : restoredStats.dogMaxHp;

      combatSimRef.current.dogMaxHp = restoredStats.dogMaxHp;
      combatSimRef.current.dogHp = restoredDogHp;
      setDogHp(restoredDogHp);
      setLevel(restoredLevel);
      setPlayerGridPos(slot.activeRun.playerGridPos);
      setFacing(slot.activeRun.facing);
      setPlayerHp(clampHpString(savedHpStr, '1', maxHpStr));
      setDefeatedTiles(slot.activeRun.defeatedTiles ?? []);
      setCollectedGemTiles(slot.activeRun.collectedGemTiles ?? []);
      setStageGemsEarned(slot.activeRun.stageGemsEarned ?? 0);
      setCerberousUnlocked(false);
      setMaridaUnlocked(false);
      setGemToast(
        `Loaded ${restoredLevel.isMissionLevel ? restoredLevel.title : `Stage ${restoredLevel.number}`} Checkpoint`
      );
      setActiveTab('play');
    } else {
      const restoredStats = getPlayerStats(restoredProgress);
      combatSimRef.current.dogMaxHp = restoredStats.dogMaxHp;
      combatSimRef.current.dogHp = restoredStats.dogMaxHp;
      setDogHp(restoredStats.dogMaxHp);
      setPlayerHp(restoredStats.maxHpDisplay);
      setCerberousUnlocked(false);
      setMaridaUnlocked(false);
      setGemToast('Save Loaded!');
      setActiveTab('map');
    }
    setSaveModalOpen(false);
  }, []);

  const handleDeleteSlot = useCallback((slotIndex: number) => {
    setSaveSlots((prev) => {
      const next = [...prev];
      next[slotIndex] = null;
      try {
        localStorage.setItem(SAVE_SLOTS_KEY, JSON.stringify(next));
      } catch {
        // Ignore storage errors
      }
      return next;
    });
  }, []);

  const handleExportSave = useCallback(() => {
    const payload: SaveSlotData = {
      slotId: 'export',
      name: 'Sword Slayer Export',
      savedAt: Date.now(),
      progress: progressRef.current,
      activeRun: buildActiveRunSnapshot(),
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `sword-slayer-save-${new Date().toISOString().slice(0, 10)}.json`;
    a.click();
    URL.revokeObjectURL(url);
  }, [buildActiveRunSnapshot]);

  const handleImportSave = useCallback(
    (jsonText: string): boolean => {
      try {
        const parsed = JSON.parse(jsonText) as Partial<SaveSlotData>;
        if (!parsed?.progress) return false;
        const normalized: SaveSlotData = {
          slotId: 'imported',
          name: 'Imported Save',
          savedAt: parsed.savedAt ?? Date.now(),
          progress: normalizeProgress(parsed.progress),
          activeRun: parsed.activeRun ?? null,
        };
        handleLoadSlot(normalized);
        return true;
      } catch {
        return false;
      }
    },
    [handleLoadSlot]
  );

  const handleResetProgress = useCallback(() => {
    combatSimRef.current.active = false;
    naniteRegenTimerRef.current = 0;
    naniteLastSecRef.current = 0;
    setNaniteCountdownSec(0);
    setProgress(DEFAULT_PROGRESS);
    setQuickSave(null);
    setSaveSlots([null, null, null]);
    setActiveMission(null);
    setMissionCompletedCounts({});
    try {
      localStorage.removeItem(STORAGE_KEY);
      localStorage.removeItem(QUICK_SAVE_KEY);
      localStorage.removeItem(SAVE_SLOTS_KEY);
      localStorage.removeItem(PRE_DEV_BACKUP_KEY);
      localStorage.removeItem(ACTIVE_MISSION_KEY);
      localStorage.removeItem(MISSION_COUNTS_KEY);
    } catch {
      // Ignore storage errors
    }
    const freshLevel = rollLevelShields(LEVELS[0]);
    const defaultStats = getPlayerStats(DEFAULT_PROGRESS);
    combatSimRef.current.dogMaxHp = defaultStats.dogMaxHp;
    combatSimRef.current.dogHp = defaultStats.dogMaxHp;
    setLevel(freshLevel);
    setPlayerGridPos(freshLevel.startPos);
    setFacing(freshLevel.startDir);
    setDefeatedTiles([]);
    setCollectedGemTiles([]);
    setPlayerHp(defaultStats.maxHpDisplay);
    setDogHp(defaultStats.dogMaxHp);
    setStageCleared(false);
    setPlayerDefeated(false);
    setStageGemsEarned(0);
    setUnlockedGemName(null);
    setCerberousUnlocked(false);
    setMaridaUnlocked(false);
    setCombatUi(INITIAL_COMBAT);
    setGemToast(null);
  }, []);

  const handleEquipArmor = (armorId: string | null) => {
    if (armorId !== 'nanite') {
      naniteRegenTimerRef.current = 0;
      naniteLastSecRef.current = 0;
      setNaniteCountdownSec(0);
    }
    setProgress((prev) => {
      const next = { ...prev, equippedArmorId: armorId };
      const nextMaxStr = getPlayerStats(next).maxHpDisplay;
      setPlayerHp((hp) => {
        try {
          if (BigInt(hp) > BigInt(nextMaxStr)) return hp;
        } catch {
          // ignore
        }
        return clampHpString(hp, '1', nextMaxStr);
      });
      return next;
    });
  };

  const applyClassLoadout = (prev: PlayerProgress, heroClass: HeroClassDefinition, deductPrice: boolean): PlayerProgress | null => {
    const ownedClasses = prev.ownedClassIds ?? [];
    const ownedArmors = prev.ownedArmorIds ?? [];
    if (deductPrice && !ownedClasses.includes(heroClass.id) && prev.gems < heroClass.priceGems) {
      return null;
    }
    const nextGems = deductPrice && !ownedClasses.includes(heroClass.id)
      ? prev.gems - heroClass.priceGems
      : prev.gems;
    const nextOwnedClasses = ownedClasses.includes(heroClass.id)
      ? ownedClasses
      : [...ownedClasses, heroClass.id];
    const nextOwnedArmors = ownedArmors.includes(heroClass.armorId)
      ? ownedArmors
      : [...ownedArmors, heroClass.armorId];
    return {
      ...prev,
      gems: nextGems,
      ownedClassIds: nextOwnedClasses,
      equippedClassId: heroClass.id,
      ownedArmorIds: nextOwnedArmors,
      equippedArmorId: heroClass.armorId,
      ownsKcatana: true,
      kcatanaEquipped: true,
      garlntletsEquipped: false,
      kcatanaLevel: Math.max(getEffectiveKcatanaLevel(prev), heroClass.kcatanaLevel),
    };
  };

  const syncStatsAfterClassChange = (prev: PlayerProgress, next: PlayerProgress) => {
    if (next.equippedArmorId !== 'nanite') {
      naniteRegenTimerRef.current = 0;
      naniteLastSecRef.current = 0;
      setNaniteCountdownSec(0);
    }
    const oldStats = getPlayerStats(prev);
    const nextStats = getPlayerStats(next);
    const hpDelta = Math.max(0, nextStats.maxHp - oldStats.maxHp);
    setPlayerHp((hp) => {
      try {
        if (BigInt(hp) > BigInt(nextStats.maxHpDisplay)) return hp;
      } catch {
        // ignore
      }
      if (hpDelta > 0) {
        return healHpString(hp, hpDelta, nextStats.maxHpDisplay);
      }
      return clampHpString(hp, '1', nextStats.maxHpDisplay);
    });
    const dogDelta = Math.max(0, nextStats.dogMaxHp - oldStats.dogMaxHp);
    combatSimRef.current.dogMaxHp = nextStats.dogMaxHp;
    setDogHp((hp) => {
      const updated =
        nextStats.dogMaxHp <= 0
          ? 0
          : hp <= 0 && !combatSimRef.current.active
            ? nextStats.dogMaxHp
            : Math.min(nextStats.dogMaxHp, hp + dogDelta);
      combatSimRef.current.dogHp = updated;
      return updated;
    });
  };

  const handlePurchaseClass = (heroClass: HeroClassDefinition) => {
    let unlockedNow = false;
    setProgress((prev) => {
      const wasOwned = (prev.ownedClassIds ?? []).includes(heroClass.id);
      const next = applyClassLoadout(prev, heroClass, true);
      if (!next) return prev;
      unlockedNow = !wasOwned;
      syncStatsAfterClassChange(prev, next);
      return next;
    });
    soundEngine.playVictory();
    setGemToast(
      unlockedNow
        ? `${heroClass.displayName} Class Unlocked! Shadow Armor (+1,000 HP, 50% DMG) & Kcatana Lv.3 Equipped!`
        : `${heroClass.displayName} Loadout Equipped!`
    );
  };

  const handleEquipClass = (heroClass: HeroClassDefinition) => {
    setProgress((prev) => {
      if (!(prev.ownedClassIds ?? []).includes(heroClass.id)) return prev;
      const next = applyClassLoadout(prev, heroClass, false);
      if (!next) return prev;
      syncStatsAfterClassChange(prev, next);
      return next;
    });
    soundEngine.playGemPickup();
    setGemToast(`${heroClass.displayName} Loadout Equipped (Shadow Armor & Kcatana Lv.3)!`);
  };

  const stats = getPlayerStats(progress);
  const hpPercent = computeHpPercent(playerHp, stats.maxHpDisplay);

  return (
    <div
      className={`${
        activeTab === 'play' ? 'h-[100dvh] overflow-hidden' : 'min-h-[100dvh]'
      } flex flex-col bg-[#0b0d12] text-slate-100`}
    >
      {/* 3-Zone Top Navigation Bar */}
      <header className="relative z-30 shrink-0 flex flex-wrap items-center justify-between gap-x-4 gap-y-2 px-3 sm:px-6 py-2.5 sm:py-3.5 border-b border-white/10 bg-[#0b0d12]">
        <button
          onClick={() => setActiveTab('play')}
          className="text-base sm:text-lg font-bold tracking-tight text-slate-100 whitespace-nowrap shrink-0 font-display cursor-pointer"
        >
          Sword Slayer
        </button>

        <nav className="order-3 w-full md:order-none md:w-auto md:flex-1 flex items-center gap-4 sm:gap-6 text-xs sm:text-sm font-medium text-slate-400 overflow-x-auto pt-1.5 pb-0.5 md:py-0 border-t border-white/5 md:border-t-0">
          <button
            onClick={() => setActiveTab('play')}
            className={`whitespace-nowrap shrink-0 py-1 md:py-0 transition-colors cursor-pointer ${
              activeTab === 'play' ? 'text-amber-400' : 'hover:text-slate-100'
            }`}
          >
            3D Playable Slice
          </button>
          <button
            onClick={() => setActiveTab('map')}
            className={`whitespace-nowrap shrink-0 py-1 md:py-0 transition-colors cursor-pointer ${
              activeTab === 'map' ? 'text-amber-400' : 'hover:text-slate-100'
            }`}
          >
            Level Map
          </button>
          <button
            onClick={() => setActiveTab('forge')}
            className={`whitespace-nowrap shrink-0 py-1 md:py-0 transition-colors cursor-pointer ${
              activeTab === 'forge' ? 'text-amber-400' : 'hover:text-slate-100'
            }`}
          >
            Forge
          </button>
          <button
            onClick={() => setActiveTab('armor')}
            className={`whitespace-nowrap shrink-0 py-1 md:py-0 transition-colors cursor-pointer ${
              activeTab === 'armor' ? 'text-amber-400' : 'hover:text-slate-100'
            }`}
          >
            Armor Shop
          </button>
          <button
            onClick={() => setActiveTab('class')}
            className={`whitespace-nowrap shrink-0 py-1 md:py-0 transition-colors cursor-pointer ${
              activeTab === 'class' ? 'text-amber-400' : 'hover:text-slate-100'
            }`}
          >
            Class Shop
          </button>
          {!isDesktopApp && (
            <button
              onClick={() => setActiveTab('code')}
              className={`whitespace-nowrap shrink-0 py-1 md:py-0 transition-colors cursor-pointer ${
                activeTab === 'code' ? 'text-amber-400' : 'hover:text-slate-100'
              }`}
            >
              Android Kotlin Code
            </button>
          )}
        </nav>

        <div className="shrink-0 flex items-center gap-2">
          <button
            onClick={() => {
              const next = !muted;
              soundEngine.muted = next;
              setMuted(next);
            }}
            aria-label={muted ? 'Unmute audio' : 'Mute audio'}
            title={muted ? 'Unmute Soundtrack & SFX' : 'Mute Soundtrack & SFX'}
            className="p-2 rounded-lg bg-[#151b26] border border-white/10 text-slate-300 hover:text-white hover:border-white/25 transition-colors cursor-pointer"
          >
            {muted ? <VolumeX className="w-4 h-4" /> : <Volume2 className="w-4 h-4" />}
          </button>
          <button
            onClick={toggleFullscreen}
            aria-label={isFullscreen ? 'Exit fullscreen' : 'Enter fullscreen'}
            title={isFullscreen ? 'Exit fullscreen' : 'Enter fullscreen'}
            className="p-2 rounded-lg bg-[#151b26] border border-white/10 text-slate-300 hover:text-white hover:border-white/25 transition-colors cursor-pointer"
          >
            {isFullscreen ? <Shrink className="w-4 h-4" /> : <Expand className="w-4 h-4" />}
          </button>
          {fullscreenError && (
            <span role="alert" className="text-xs text-red-300">
              {fullscreenError}
            </span>
          )}
          {!isDesktopApp && (
            <>
              <button
                onClick={() => downloadDesktopProjectZip()}
                title="Download Electron + Vite project ZIP compilable for Windows, macOS, and Linux"
                className="inline-flex items-center gap-1.5 sm:gap-2 px-2.5 sm:px-3.5 py-2 text-xs font-semibold text-slate-950 bg-sky-400 rounded-lg hover:bg-sky-300 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
              >
                <Monitor className="w-3.5 h-3.5" />
                <span>
                  <span className="hidden sm:inline">Download </span>Desktop ZIP
                </span>
              </button>
              <button
                onClick={() => downloadAndroidProjectZip()}
                className="inline-flex items-center gap-1.5 sm:gap-2 px-2.5 sm:px-3.5 py-2 text-xs font-semibold text-slate-950 bg-amber-500 rounded-lg hover:bg-amber-400 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
              >
                <Download className="w-3.5 h-3.5" />
                <span>
                  <span className="hidden sm:inline">Download </span>Android ZIP
                </span>
              </button>
            </>
          )}
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 min-h-0 flex flex-col">
        {activeTab === 'play' && (
          <div className="relative flex-1 min-h-0 w-full overflow-hidden">
            {/* Dedicated 3D WebGL Mount */}
            <div className="absolute inset-0">
              <ThreeViewport
                mode="play"
                level={level}
                playerGridPos={playerGridPos}
                facing={facing}
                defeatedTiles={defeatedTiles}
                collectedGemTiles={collectedGemTiles}
                progress={progress}
                combat={combatUi}
                dogFetchPos={dogFetchPos}
                dogCallSeq={dogCallSeq}
                onSwipeSlash={triggerSlash}
                onDodgeTap={triggerDodge}
              />
            </div>

            {/* Top HUD Overlay (No backdrop-blur over WebGL) */}
            <div className="relative z-10 pointer-events-none max-w-4xl mx-auto px-2.5 sm:px-4 pt-2.5 sm:pt-4">
              <div className="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-2 sm:gap-4">
                <div className="pointer-events-auto px-3 py-2 sm:px-3.5 sm:py-2.5 rounded-xl bg-[#0d111a]/92 border border-white/10">
                  <div className="text-xs font-semibold text-slate-100">
                    {level.isGodChallenge
                      ? 'God Challenge'
                      : level.isMissionLevel
                        ? 'Mission Level'
                        : `Stage ${level.number}`} · {level.title}
                  </div>
                  <div className="text-[11px] text-slate-400 mt-0.5 tabular-nums">
                    {level.theme.displayName} · Facing {DIRECTIONS[facing].label} · Grid ({playerGridPos.x},{' '}
                    {playerGridPos.z})
                  </div>
                  <div className="mt-1.5 sm:mt-2 min-w-0 sm:min-w-48 w-full sm:w-fit max-w-full">
                    <div className="flex justify-between gap-3 text-[11px] text-slate-300 tabular-nums mb-1 whitespace-nowrap">
                      <span>Hero HP</span>
                      <span>
                        {playerHp} / {stats.maxHpDisplay}
                      </span>
                    </div>
                    <div className="h-1.5 rounded-full bg-slate-800 overflow-hidden">
                      <div
                        className={`h-full transition-all ${
                          hpPercent > 35 ? 'bg-emerald-500' : 'bg-rose-500'
                        }`}
                        style={{ width: `${hpPercent}%` }}
                      />
                    </div>
                    {stats.equippedArmor?.isNaniteArmor && (
                      <div className="mt-1.5 flex items-center justify-between gap-2 text-[10px] font-semibold tabular-nums text-teal-300">
                        <span>Nanite Repair</span>
                        <span>
                          {naniteCountdownSec > 0
                            ? `${naniteCountdownSec}s → +${NANITE_REGEN_HEAL_HP} HP`
                            : `Ready (${NANITE_REGEN_DELAY_SEC}s after hit)`}
                        </span>
                      </div>
                    )}
                    {stats.equippedArmor?.isShadowArmor && (
                      <div className="mt-1.5 flex items-center justify-between gap-2 text-[10px] font-semibold tabular-nums text-purple-300">
                        <span>Shadow Form</span>
                        <span>
                          {(combatUi.shadowFormProgress ?? 0) > 0.02
                            ? 'ACTIVE — Untouchable!'
                            : 'Ready (75% evade)'}
                        </span>
                      </div>
                    )}
                  </div>
                  {stats.activeDogId && (
                    <div className="mt-2 min-w-48 w-fit max-w-full">
                      <div className="flex justify-between gap-3 text-[11px] text-amber-200 tabular-nums mb-1 whitespace-nowrap">
                        <span>{stats.dogName} HP</span>
                        <span>
                          {dogHp.toLocaleString()} / {stats.dogMaxHp.toLocaleString()}
                        </span>
                      </div>
                      <div className="h-1.5 rounded-full bg-slate-800 overflow-hidden">
                        <div
                          className={`h-full transition-all ${
                            stats.activeDogId === 'marida'
                              ? 'bg-sky-400'
                              : stats.activeDogId === 'cerberous'
                                ? 'bg-orange-500'
                                : 'bg-amber-400'
                          }`}
                          style={{
                            width: `${
                              stats.dogMaxHp > 0
                                ? Math.max(0, Math.min(100, (dogHp / stats.dogMaxHp) * 100))
                                : 0
                            }%`,
                          }}
                        />
                      </div>
                    </div>
                  )}
                </div>

                <div className="pointer-events-auto flex items-center gap-1.5 sm:gap-2 flex-wrap justify-start sm:justify-end">
                  {(() => {
                    const mDef = activeMission
                      ? MISSIONS.find((m) => m.id === activeMission.missionId) ?? null
                      : null;
                    const mRem = activeMission ? Math.max(0, activeMission.expiresAtMs - missionNowMs) : 0;
                    const mRunning = Boolean(activeMission && !activeMission.completed && mRem > 0);
                    return (
                      <button
                        onClick={() => {
                          if (activeMission?.completed) {
                            handleClaimMission();
                          } else {
                            setMissionsModalOpen(true);
                          }
                        }}
                        className={`inline-flex items-center gap-1.5 px-2.5 sm:px-3 py-1.5 sm:py-2 rounded-xl border text-xs font-semibold cursor-pointer tabular-nums ${
                          activeMission?.completed
                            ? 'bg-emerald-500/90 border-emerald-300 text-slate-950 font-bold'
                            : mRunning
                              ? 'bg-[#0d111a]/92 border-amber-400/60 text-amber-300 hover:border-amber-300'
                              : 'bg-[#0d111a]/92 border-fuchsia-400/45 text-fuchsia-300 hover:border-fuchsia-300'
                        }`}
                      >
                        <Target className="w-3.5 h-3.5" />
                        {activeMission?.completed && mDef
                          ? `Claim +${mDef.rewardGems.toLocaleString()}`
                          : mRunning && mDef
                            ? `${activeMission?.progressCount}/${mDef.targetCount} · ${formatMissionTime(mRem)}`
                            : 'Missions'}
                      </button>
                    );
                  })()}
                  <div className="px-2.5 sm:px-3 py-1.5 sm:py-2 rounded-xl bg-[#0d111a]/92 border border-white/10 flex items-center gap-1.5 text-xs font-semibold tabular-nums">
                    <Gem className="w-3.5 h-3.5 text-sky-400" />
                    <span>{progress.gems.toLocaleString()}</span>
                  </div>
                  <button
                    onClick={handleQuickSave}
                    disabled={combatUi.active}
                    title={combatUi.active ? 'Finish duel to quick save' : 'Quick Save current progress & maze position'}
                    className="inline-flex items-center gap-1.5 px-2.5 sm:px-3 py-1.5 sm:py-2 rounded-xl bg-[#0d111a]/92 border border-white/10 hover:border-sky-400/60 text-xs font-semibold text-slate-200 hover:text-white disabled:opacity-45 cursor-pointer disabled:cursor-not-allowed"
                  >
                    <Save className="w-3.5 h-3.5 text-sky-400" />
                    Save
                  </button>
                  <button
                    onClick={() => setSaveModalOpen(true)}
                    className="px-2.5 sm:px-3 py-1.5 sm:py-2 rounded-xl bg-[#0d111a]/92 border border-white/10 hover:border-white/30 text-xs font-semibold text-slate-200 hover:text-white cursor-pointer"
                  >
                    Slots
                  </button>
                  <button
                    onClick={() => {
                      const next = !muted;
                      soundEngine.muted = next;
                      setMuted(next);
                    }}
                    aria-label={muted ? 'Unmute audio' : 'Mute audio'}
                    className="p-1.5 sm:p-2 rounded-xl bg-[#0d111a]/92 border border-white/10 text-slate-300 hover:text-white cursor-pointer"
                  >
                    {muted ? <VolumeX className="w-4 h-4" /> : <Volume2 className="w-4 h-4" />}
                  </button>
                  <button
                    onClick={() => setActiveTab('map')}
                    title="Exit to Level Map"
                    className="inline-flex items-center gap-1 px-2.5 sm:px-3 py-1.5 sm:py-2 rounded-xl bg-[#0d111a]/92 border border-amber-400/40 hover:border-amber-300 text-xs font-semibold text-amber-300 hover:text-amber-200 cursor-pointer"
                  >
                    <MapIcon className="w-3.5 h-3.5" />
                    <span>Map</span>
                  </button>
                </div>
              </div>

              {/* Enemy / Boss Combat Bar & Telegraph Warning */}
              {combatUi.active && combatUi.enemy && (
                <div className="mt-3 max-w-md mx-auto">
                  <div className="px-4 py-2.5 rounded-xl bg-[#160e14]/94 border border-rose-500/40">
                    <div className="flex items-center justify-between text-xs font-semibold">
                      <span className="text-rose-200">
                        {combatUi.enemy.isBoss
                          ? `${combatUi.enemy.name} (Phase ${combatUi.bossPhase})`
                          : combatUi.enemy.hasShield
                            ? `${combatUi.enemy.name} · Shielded`
                            : combatUi.enemy.name}
                      </span>
                      <span className="text-slate-200 tabular-nums">
                        {combatUi.enemyHp.toLocaleString()} / {combatUi.enemyMaxHp.toLocaleString()}
                      </span>
                    </div>
                    <div className="h-2 rounded-full bg-rose-950 overflow-hidden mt-1.5">
                      <div
                        className="h-full bg-rose-500 transition-all"
                        style={{
                          width: `${Math.max(0, (combatUi.enemyHp / combatUi.enemyMaxHp) * 100)}%`,
                        }}
                      />
                    </div>
                  </div>

                  {combatUi.aiPhase === 'WINDUP_BLOCKABLE' && (
                    <div className="mt-2 px-3 py-1.5 rounded-lg bg-amber-500 text-slate-950 text-xs font-bold text-center">
                      {(combatUi.comboHitsTotal ?? 1) > 1
                        ? `INCOMING HIT ${combatUi.comboHitIndex ?? 1}/${combatUi.comboHitsTotal} — HOLD SHIELD OR DODGE`
                        : 'INCOMING STRIKE — HOLD SHIELD OR DODGE'}
                    </div>
                  )}
                  {combatUi.aiPhase === 'WINDUP_UNBLOCKABLE' && (
                    <div className="mt-2 px-3 py-1.5 rounded-lg bg-rose-600 text-white text-xs font-bold text-center">
                      {(combatUi.comboHitsTotal ?? 1) > 1
                        ? `UNBLOCKABLE HIT ${combatUi.comboHitIndex ?? 1}/${combatUi.comboHitsTotal} — DODGE LEFT OR RIGHT!`
                        : 'UNBLOCKABLE HEAVY — DODGE LEFT OR RIGHT!'}
                    </div>
                  )}
                  {combatUi.feedbackText &&
                    combatUi.aiPhase !== 'WINDUP_BLOCKABLE' &&
                    combatUi.aiPhase !== 'WINDUP_UNBLOCKABLE' && (
                      <div className="mt-2 text-xs font-bold text-amber-300 text-center">
                        {combatUi.feedbackText}
                      </div>
                    )}
                </div>
              )}

              {!combatUi.active && gemToast && (
                <div className="mt-3 max-w-xs mx-auto px-4 py-2 rounded-xl bg-sky-950/95 border border-sky-400/60 text-sky-100 text-xs font-bold text-center">
                  {gemToast}
                </div>
              )}
            </div>

            {/* Bottom Controls Dock */}
            {!stageCleared && !playerDefeated && (
              <div className="absolute bottom-3 sm:bottom-5 left-1/2 -translate-x-1/2 z-10 w-[min(520px,94vw)]">
                {combatUi.active ? (
                  <div
                    key="combat-controls-dock"
                    className="p-2.5 sm:p-3 rounded-xl bg-[#0d111a]/92 border border-white/10 space-y-2 sm:space-y-2.5"
                  >
                    <div className="flex flex-wrap items-center justify-center gap-2 text-[11px] text-slate-300 text-center">
                      <span>Drag/Swipe 3D view or press Space to Slash · Click Left/Right or Q/E to Dodge</span>
                      {stats.activeDogId && (
                        <span
                          className={`inline-flex items-center gap-1 px-2 py-0.5 rounded border font-semibold ${
                            stats.activeDogId === 'marida'
                              ? 'bg-sky-500/15 border-sky-400/45 text-sky-300'
                              : stats.activeDogId === 'cerberous'
                                ? 'bg-orange-500/15 border-orange-400/40 text-orange-300'
                                : 'bg-amber-500/15 border-amber-400/35 text-amber-300'
                          }`}
                        >
                          <Dog className="w-3 h-3" />
                          {stats.dogName} ({stats.dogAttackDamage.toLocaleString()} DMG ·{' '}
                          {dogHp.toLocaleString()}/{stats.dogMaxHp.toLocaleString()} HP)
                        </span>
                      )}
                    </div>
                    <div className="grid grid-cols-4 gap-1.5 sm:gap-2">
                      <button
                        onClick={() => triggerDodge(-1)}
                        className="py-2.5 px-2 sm:px-3 rounded-lg bg-[#161c29] border border-white/10 hover:border-sky-400 text-xs font-semibold text-slate-100 cursor-pointer"
                      >
                        Dodge L (Q)
                      </button>
                      <button
                        onPointerDown={() => setShieldBlocking(true)}
                        onPointerUp={() => setShieldBlocking(false)}
                        onPointerCancel={() => setShieldBlocking(false)}
                        onPointerLeave={() => setShieldBlocking(false)}
                        className={`col-span-2 py-2.5 px-2 sm:px-3 rounded-lg border text-xs font-bold flex items-center justify-center gap-1.5 sm:gap-2 cursor-pointer transition-colors select-none touch-none ${
                          combatUi.isBlocking
                            ? 'bg-sky-600 border-sky-300 text-white'
                            : 'bg-[#152236] border-sky-500/50 text-sky-100 hover:bg-sky-900/40'
                        }`}
                      >
                        <Shield className="w-4 h-4 shrink-0" />
                        {combatUi.isBlocking ? 'Shield Raised' : 'Hold Shield (Shift)'}
                      </button>
                      <button
                        onClick={() => triggerDodge(1)}
                        className="py-2.5 px-2 sm:px-3 rounded-lg bg-[#161c29] border border-white/10 hover:border-sky-400 text-xs font-semibold text-slate-100 cursor-pointer"
                      >
                        Dodge R (E)
                      </button>
                    </div>
                    <button
                      onPointerDown={(e) => {
                        e.preventDefault();
                        startAttackHold();
                      }}
                      onPointerUp={(e) => {
                        e.preventDefault();
                        releaseAttackHold();
                      }}
                      onPointerCancel={cancelAttackHold}
                      onPointerLeave={cancelAttackHold}
                      onClick={(e) => {
                        e.preventDefault();
                        e.stopPropagation();
                      }}
                      className="relative overflow-hidden w-full py-2.5 px-4 rounded-lg bg-amber-500 hover:bg-amber-400 text-slate-950 text-xs font-bold flex items-center justify-center gap-2 cursor-pointer select-none touch-none"
                    >
                      {combatUi.megaChargeProgress > 0 && (
                        <span
                          className="absolute inset-y-0 left-0 bg-yellow-200/75 pointer-events-none"
                          style={{ width: `${Math.round(combatUi.megaChargeProgress * 100)}%` }}
                        />
                      )}
                      <Sword className="w-4 h-4 relative z-10" />
                      <span className="relative z-10">
                        {combatUi.megaChargeProgress > 0
                          ? `Charging Mega Attack (${Math.round(combatUi.megaChargeProgress * 100)}%)`
                          : 'Attack (Tap = Slash · Hold = 2.5x Mega Attack)'}
                      </span>
                    </button>
                  </div>
                ) : (
                  <div
                    key="exploration-controls-dock"
                    className="p-3 rounded-xl bg-[#0d111a]/92 border border-white/10 space-y-2"
                  >
                    <div className="flex justify-center">
                      <button
                        onClick={() => handleExplorationButtonClick(stepForward)}
                        disabled={!canMoveForward}
                        className="w-48 py-2.5 px-4 rounded-lg bg-amber-500 hover:bg-amber-400 disabled:bg-slate-800 disabled:text-slate-500 text-slate-950 text-xs font-bold inline-flex items-center justify-center gap-2 cursor-pointer disabled:cursor-not-allowed"
                      >
                        <ArrowUp className="w-4 h-4" />
                        Forward (W)
                      </button>
                    </div>
                    <div className="grid grid-cols-3 gap-2">
                      <button
                        onClick={() => handleExplorationButtonClick(turnLeft)}
                        className={`py-2 px-3 rounded-lg border text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer ${
                          canGoLeft
                            ? 'bg-[#161c29] border-sky-400/60 text-sky-200 hover:border-sky-300'
                            : 'bg-[#121621] border-white/10 text-slate-300 hover:border-white/25'
                        }`}
                      >
                        <ArrowLeft className="w-3.5 h-3.5" />
                        {canGoLeft ? 'Left (Open)' : 'Turn L (A)'}
                      </button>
                      <button
                        onClick={() => handleExplorationButtonClick(turnAround)}
                        className="py-2 px-3 rounded-lg bg-[#121621] border border-white/10 hover:border-white/25 text-xs font-semibold text-slate-300 inline-flex items-center justify-center gap-1.5 cursor-pointer"
                      >
                        <RotateCcw className="w-3.5 h-3.5" />
                        Turn (S)
                      </button>
                      <button
                        onClick={() => handleExplorationButtonClick(turnRight)}
                        className={`py-2 px-3 rounded-lg border text-xs font-semibold inline-flex items-center justify-center gap-1.5 cursor-pointer ${
                          canGoRight
                            ? 'bg-[#161c29] border-sky-400/60 text-sky-200 hover:border-sky-300'
                            : 'bg-[#121621] border-white/10 text-slate-300 hover:border-white/25'
                        }`}
                      >
                        {canGoRight ? 'Right (Open)' : 'Turn R (D)'}
                        <ArrowRight className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                )}
              </div>
            )}

            {/* Bottom-Left Bone Button (Calls Rexy / Cerberous / Marida immediately) */}
            {!stageCleared &&
              !playerDefeated &&
              (stats.activeDogId ||
                progress.ownsArmoredDog ||
                progress.ownsCerberous ||
                progress.ownsMarida) && (
                <div
                  className={`absolute ${
                    combatUi.active ? 'bottom-48' : 'bottom-40'
                  } left-3 md:bottom-5 md:left-5 z-20`}
                >
                  <button
                    onClick={handleCallDog}
                    title={`Call ${
                      stats.dogName ??
                      (progress.ownsMarida
                        ? 'Marida'
                        : progress.ownsCerberous
                          ? 'Cerberous'
                          : 'Rexy')
                    } to you immediately`}
                    aria-label="Call companion"
                    className={`group flex flex-col items-center justify-center gap-1 px-3 py-2.5 rounded-2xl bg-[#0d111a]/92 border transition-all active:scale-95 cursor-pointer shadow-lg ${
                      stats.activeDogId === 'marida' ||
                      (!stats.activeDogId && progress.ownsMarida)
                        ? 'border-sky-400/65 hover:border-sky-300 text-sky-300'
                        : stats.activeDogId === 'cerberous' ||
                            (!stats.activeDogId && progress.ownsCerberous)
                          ? 'border-orange-400/60 hover:border-orange-300 text-orange-300'
                          : 'border-amber-400/60 hover:border-amber-300 text-amber-300'
                    }`}
                  >
                    <svg
                      viewBox="0 0 24 24"
                      fill="currentColor"
                      className="w-6 h-6 transition-transform group-hover:rotate-[-12deg]"
                      aria-hidden="true"
                    >
                      <path d="M18.6 3.2a2.6 2.6 0 0 0-3.1 3.85L7.05 15.5a2.6 2.6 0 1 0-1.55 4.9 2.6 2.6 0 0 0 3.55-3.55l8.45-8.45a2.6 2.6 0 1 0 1.1-5.2ZM5.4 17.6a1 1 0 0 1 0 .01Zm13.2-11.2h-.01Z" />
                      <circle cx="17" cy="4.8" r="2.3" />
                      <circle cx="19.2" cy="7" r="2.3" />
                      <circle cx="4.8" cy="17" r="2.3" />
                      <circle cx="7" cy="19.2" r="2.3" />
                      <path
                        d="M6.2 17.8 17.8 6.2"
                        stroke="currentColor"
                        strokeWidth="3.4"
                        strokeLinecap="round"
                      />
                    </svg>
                    <span className="text-[10px] font-bold tracking-wide text-slate-200 whitespace-nowrap">
                      Call{' '}
                      {stats.dogName ??
                        (progress.ownsMarida
                          ? 'Marida'
                          : progress.ownsCerberous
                            ? 'Cerberous'
                            : 'Rexy')}
                    </span>
                  </button>
                </div>
              )}

            {/* Bottom-Right Area Minimap */}
            {!stageCleared && !playerDefeated && (
              <div
                className={`absolute ${
                  combatUi.active ? 'bottom-48' : 'bottom-40'
                } right-3 md:bottom-5 md:right-5 z-10`}
              >
                <AreaMinimap
                  level={level}
                  playerGridPos={playerGridPos}
                  facing={facing}
                  defeatedTiles={defeatedTiles}
                  collectedGemTiles={collectedGemTiles}
                  hasArmoredDog={Boolean(stats.activeDogId)}
                  isCerberous={stats.activeDogId === 'cerberous'}
                  isMarida={stats.activeDogId === 'marida'}
                />
              </div>
            )}

            {/* Stage Clear / Defeat Modal */}
            {(stageCleared || playerDefeated) && (
              <div className="absolute inset-0 z-20 bg-black/75 flex items-center justify-center p-6">
                <div className="max-w-sm w-full p-6 rounded-2xl bg-[#131722] border border-white/15 text-center">
                  <h2 className="text-xl font-bold text-slate-100">
                    {stageCleared
                      ? level.isGodChallenge
                        ? 'GOD CHALLENGE VICTORY!'
                        : level.isFinalBoss
                          ? 'Final Boss Defeated!'
                          : level.isMissionLevel
                            ? `Mission Level Cleared: ${level.title}`
                            : `Stage ${level.number} Cleared`
                      : 'Defeated'}
                  </h2>
                  <p className="text-sm text-slate-400 mt-2 tabular-nums">
                    {stageCleared
                      ? `Earned +${stageGemsEarned.toLocaleString()} Gems${
                          unlockedGemName ? ` · Unlocked Boss Gem: ${unlockedGemName}` : ''
                        }${
                          cerberousUnlocked
                            ? ' · Cerberous (10,000 HP · 750 DMG) joined your team!'
                            : ''
                        }${
                          maridaUnlocked
                            ? ` · Marida (${MARIDA_COMPANION_HP.toLocaleString()} HP · ${MARIDA_COMPANION_DAMAGE.toLocaleString()} DMG) joined your team!`
                            : ''
                        }`
                      : 'Upgrade your Sword and Shield in the Forge or retry the maze.'}
                  </p>
                  <div className="mt-5 space-y-2.5">
                    {stageCleared ? (
                      <>
                        {activeMission?.completed && (() => {
                          const completedDef = MISSIONS.find((m) => m.id === activeMission.missionId);
                          return completedDef ? (
                            <button
                              onClick={handleClaimMission}
                              className="w-full py-2.5 px-4 rounded-lg bg-emerald-400 text-slate-950 font-bold text-sm hover:bg-emerald-300 cursor-pointer tabular-nums"
                            >
                              Claim +{completedDef.rewardGems.toLocaleString()} Mission Gems
                            </button>
                          ) : null;
                        })()}
                        {level.isGodChallenge && (
                          <button
                            onClick={() => startLevel(level.number)}
                            disabled={progress.gems < (level.entryCostGems ?? 0)}
                            className="w-full py-2.5 px-4 rounded-lg bg-amber-400 text-slate-950 font-bold text-sm hover:bg-amber-300 disabled:bg-slate-800 disabled:text-slate-500 cursor-pointer disabled:cursor-not-allowed tabular-nums"
                          >
                            Challenge Shendi Again ({(level.entryCostGems ?? 0).toLocaleString()} Gems)
                          </button>
                        )}
                        {level.isMissionLevel && (
                          <button
                            onClick={() => startLevel(level.number)}
                            className="w-full py-2.5 px-4 rounded-lg bg-fuchsia-400 text-slate-950 font-semibold text-sm hover:bg-fuchsia-300 cursor-pointer"
                          >
                            Replay Mission Level
                          </button>
                        )}
                        <button
                          onClick={() => setActiveTab('forge')}
                          className="w-full py-2.5 px-4 rounded-lg bg-amber-500 text-slate-950 font-semibold text-sm hover:bg-amber-400 cursor-pointer"
                        >
                          Enter Forge
                        </button>
                      </>
                    ) : (
                      <button
                        onClick={() => startLevel(level.number)}
                        disabled={
                          Boolean(level.entryCostGems) &&
                          progress.gems < (level.entryCostGems ?? 0)
                        }
                        className="w-full py-2.5 px-4 rounded-lg bg-amber-500 text-slate-950 font-semibold text-sm hover:bg-amber-400 disabled:bg-slate-800 disabled:text-slate-500 cursor-pointer disabled:cursor-not-allowed tabular-nums"
                      >
                        {level.entryCostGems
                          ? level.isGodChallenge
                            ? `Retry God Challenge (${level.entryCostGems.toLocaleString()} Gems)`
                            : `Retry Final Boss (${level.entryCostGems.toLocaleString()} Gems)`
                          : level.isMissionLevel
                            ? 'Retry Mission Level'
                            : 'Retry Stage'}
                      </button>
                    )}
                    <button
                      onClick={() => setActiveTab('map')}
                      className="w-full py-2.5 px-4 rounded-lg border border-white/15 text-slate-200 font-semibold text-sm hover:bg-white/5 cursor-pointer"
                    >
                      Return to Level Map
                    </button>
                  </div>
                </div>
              </div>
            )}
          </div>
        )}

        {activeTab === 'map' && (
          <LevelMapView
            progress={progress}
            quickSave={quickSave}
            activeMission={activeMission}
            missionNowMs={missionNowMs}
            onSelectLevel={startLevel}
            onSelectMissionLevel={handleSelectMissionLevel}
            onResumeQuickSave={() => quickSave && handleLoadSlot(quickSave)}
            onOpenMissions={() => setMissionsModalOpen(true)}
            onOpenSaves={() => setSaveModalOpen(true)}
            onOpenDevMode={() => setDevModeModalOpen(true)}
            onOpenForge={() => setActiveTab('forge')}
            onOpenArmorShop={() => setActiveTab('armor')}
            onOpenClassShop={() => setActiveTab('class')}
          />
        )}

        {activeTab === 'forge' && (
          <ForgeView
            progress={progress}
            onUpgradeSword={handleUpgradeSword}
            onUpgradeShield={handleUpgradeShield}
            onPurchaseKcatana={handlePurchaseKcatana}
            onUpgradeKcatana={handleUpgradeKcatana}
            onToggleKcatana={handleToggleKcatana}
            onPurchaseGarlntlets={handlePurchaseGarlntlets}
            onToggleGarlntlets={handleToggleGarlntlets}
            onEquipGem={handleEquipGem}
            onOpenArmorShop={() => setActiveTab('armor')}
            onOpenDevMode={() => setDevModeModalOpen(true)}
            onBackToMap={() => setActiveTab('map')}
          />
        )}

        {activeTab === 'armor' && (
          <ArmorShopView
            progress={progress}
            onPurchaseArmor={handlePurchaseArmor}
            onEquipArmor={handleEquipArmor}
            onPurchaseDogArmor={handlePurchaseDogArmor}
            onEquipDogArmor={handleEquipDogArmor}
            onPurchaseDog={handlePurchaseDog}
            onSelectDog={handleSelectDog}
            onOpenClassShop={() => setActiveTab('class')}
            onBackToMap={() => setActiveTab('map')}
          />
        )}

        {activeTab === 'class' && (
          <ClassShopView
            progress={progress}
            onPurchaseClass={handlePurchaseClass}
            onEquipClass={handleEquipClass}
            onOpenArmorShop={() => setActiveTab('armor')}
            onOpenForge={() => setActiveTab('forge')}
            onBackToMap={() => setActiveTab('map')}
          />
        )}

        {activeTab === 'code' && <AndroidCodeExplorer />}
      </main>

      <SaveSlotsModal
        open={saveModalOpen}
        quickSave={quickSave}
        slots={saveSlots}
        onClose={() => setSaveModalOpen(false)}
        onQuickSave={handleQuickSave}
        onSaveToSlot={handleSaveToSlot}
        onLoadSlot={handleLoadSlot}
        onDeleteSlot={handleDeleteSlot}
        onExportSave={handleExportSave}
        onImportSave={handleImportSave}
        onResetProgress={handleResetProgress}
      />

      <DevModeModal
        open={devModeModalOpen}
        isDevModeActive={Boolean(progress.devModeActive)}
        onClose={() => setDevModeModalOpen(false)}
        onActivateDevMode={handleActivateDevMode}
        onDeactivateDevMode={handleDeactivateDevMode}
      />

      <MissionsModal
        open={missionsModalOpen}
        activeMission={activeMission}
        completedCounts={missionCompletedCounts}
        nowMs={missionNowMs}
        onClose={() => setMissionsModalOpen(false)}
        onStartMission={handleStartMission}
        onEnterMissionLevel={startLevel}
        onClaimMission={handleClaimMission}
        onAbandonMission={handleAbandonMission}
      />
    </div>
  );
}
