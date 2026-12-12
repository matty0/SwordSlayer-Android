export type ThemeId = 'SWAMP' | 'CASTLE' | 'DESERT' | 'CITY' | 'LABYRINTH';

export interface ThemeConfig {
  id: ThemeId;
  displayName: string;
  skyHex: string;
  fogHex: string;
  wallHex: string;
  accentHex: string;
  floorHex: string;
  lightHex: string;
  fogDensity: number;
}

export const THEMES: Record<ThemeId, ThemeConfig> = {
  SWAMP: {
    id: 'SWAMP',
    displayName: 'Mirewood Swamp',
    skyHex: '#13221b',
    fogHex: '#172b21',
    wallHex: '#304533',
    accentHex: '#205739',
    floorHex: '#222d1e',
    lightHex: '#aee6b8',
    fogDensity: 0.068,
  },
  CASTLE: {
    id: 'CASTLE',
    displayName: 'Ironkeep Castle',
    skyHex: '#151822',
    fogHex: '#1b1f2b',
    wallHex: '#474c5c',
    accentHex: '#735938',
    floorHex: '#2c2f3a',
    lightHex: '#ffd199',
    fogDensity: 0.056,
  },
  DESERT: {
    id: 'DESERT',
    displayName: 'Sunscourge Dunes',
    skyHex: '#59371d',
    fogHex: '#6e4726',
    wallHex: '#94683d',
    accentHex: '#bf8a47',
    floorHex: '#846338',
    lightHex: '#ffe5b3',
    fogDensity: 0.045,
  },
  CITY: {
    id: 'CITY',
    displayName: 'Ashen Citadel City',
    skyHex: '#131a26',
    fogHex: '#1a2333',
    wallHex: '#384257',
    accentHex: '#3f8cb3',
    floorHex: '#252a38',
    lightHex: '#c2e0ff',
    fogDensity: 0.052,
  },
  LABYRINTH: {
    id: 'LABYRINTH',
    displayName: 'Obsidian Labyrinth',
    skyHex: '#120a17',
    fogHex: '#1a0c21',
    wallHex: '#291e38',
    accentHex: '#b83352',
    floorHex: '#191424',
    lightHex: '#f2a6d9',
    fogDensity: 0.062,
  },
};

export interface BossGem {
  id: 'venom_fang' | 'solar_ember' | 'chrono_shard';
  displayName: string;
  sourceBossLevel: number;
  perkTitle: string;
  perkDescription: string;
  colorHex: string;
  lifestealRatio: number;
  bonusFireDamageRatio: number;
  critChance: number;
  swingCooldownMultiplier: number;
}

export const BOSS_GEMS: BossGem[] = [
  {
    id: 'venom_fang',
    displayName: 'Blighted Venom Fang',
    sourceBossLevel: 5,
    perkTitle: 'Venom Strike',
    perkDescription: 'Deals +25% venom bonus damage and 15% faster sword recovery.',
    colorHex: '#2eeb6b',
    lifestealRatio: 0,
    bonusFireDamageRatio: 0.25,
    critChance: 0,
    swingCooldownMultiplier: 0.85,
  },
  {
    id: 'solar_ember',
    displayName: 'Citadel Solar Ember',
    sourceBossLevel: 10,
    perkTitle: 'Inferno Edge',
    perkDescription: '+30% bonus fire damage and 25% chance for 1.65x critical cleave.',
    colorHex: '#ff6b1f',
    lifestealRatio: 0,
    bonusFireDamageRatio: 0.3,
    critChance: 0.25,
    swingCooldownMultiplier: 1,
  },
  {
    id: 'chrono_shard',
    displayName: 'Labyrinth Chrono Shard',
    sourceBossLevel: 15,
    perkTitle: 'Tempest Cadence',
    perkDescription: '35% faster sword recovery and +15% precision crit chance.',
    colorHex: '#52c7ff',
    lifestealRatio: 0,
    bonusFireDamageRatio: 0,
    critChance: 0.15,
    swingCooldownMultiplier: 0.65,
  },
];

export type ArmorId =
  | 'wood'
  | 'iron'
  | 'diamond'
  | 'dragon_scale'
  | 'athenite'
  | 'god'
  | 'nanite'
  | 'shadow'
  | 'imortal';

export interface ArmorTier {
  id: ArmorId;
  displayName: string;
  priceGems: number;
  bonusHp: number;
  damageReduction: number;
  primaryHex: string;
  trimHex: string;
  emissiveHex: string;
  isFinalArmor?: boolean;
  isGodArmor?: boolean;
  isNaniteArmor?: boolean;
  isShadowArmor?: boolean;
  isImortalArmor?: boolean;
}

export const NANITE_REGEN_DELAY_SEC = 15;
export const NANITE_REGEN_HEAL_HP = 100;
export const SHADOW_FORM_EVADE_CHANCE = 0.75;
export const SHADOW_FORM_DURATION_SEC = 0.75;
export const IMORTAL_ARMOR_COST = 999999999999;
export const IMORTAL_ARMOR_BONUS_HP = 2500;

export const ARMOR_TIERS: ArmorTier[] = [
  {
    id: 'wood',
    displayName: 'Wood Armor',
    priceGems: 40,
    bonusHp: 50,
    damageReduction: 0.06,
    primaryHex: '#8c592b',
    trimHex: '#c69c6d',
    emissiveHex: '#000000',
  },
  {
    id: 'iron',
    displayName: 'Iron Armor',
    priceGems: 80,
    bonusHp: 110,
    damageReduction: 0.12,
    primaryHex: '#94a3b8',
    trimHex: '#e2e8f0',
    emissiveHex: '#000000',
  },
  {
    id: 'diamond',
    displayName: 'Diamond Armor',
    priceGems: 150,
    bonusHp: 190,
    damageReduction: 0.18,
    primaryHex: '#0ea5e9',
    trimHex: '#7dd3fc',
    emissiveHex: '#0c4a6e',
  },
  {
    id: 'dragon_scale',
    displayName: 'Dragon-Scale Armor',
    priceGems: 240,
    bonusHp: 280,
    damageReduction: 0.24,
    primaryHex: '#991b1b',
    trimHex: '#f97316',
    emissiveHex: '#431407',
  },
  {
    id: 'athenite',
    displayName: 'Athenite Armor',
    priceGems: 300,
    bonusHp: 400,
    damageReduction: 0.5,
    primaryHex: '#9333ea',
    trimHex: '#fbbf24',
    emissiveHex: '#3b0764',
    isFinalArmor: true,
  },
  {
    id: 'god',
    displayName: 'God Armor',
    priceGems: 500,
    bonusHp: 500,
    damageReduction: 0.85,
    primaryHex: '#fef08a',
    trimHex: '#f59e0b',
    emissiveHex: '#b45309',
    isGodArmor: true,
  },
  {
    id: 'nanite',
    displayName: 'Nanite Armor',
    priceGems: 499,
    bonusHp: 750,
    damageReduction: 0.9,
    primaryHex: '#0f172a',
    trimHex: '#2dd4bf',
    emissiveHex: '#0d9488',
    isNaniteArmor: true,
  },
  {
    id: 'shadow',
    displayName: 'Shadow Armor',
    priceGems: 0,
    bonusHp: 1000,
    damageReduction: 0.5,
    primaryHex: '#0b0f19',
    trimHex: '#a855f7',
    emissiveHex: '#312e81',
    isShadowArmor: true,
  },
  {
    id: 'imortal',
    displayName: 'Imortal Armor',
    priceGems: IMORTAL_ARMOR_COST,
    bonusHp: IMORTAL_ARMOR_BONUS_HP,
    damageReduction: 1,
    primaryHex: '#f8fafc',
    trimHex: '#38bdf8',
    emissiveHex: '#0284c7',
    isImortalArmor: true,
  },
];

export const BASE_ARMOR_TIERS = ARMOR_TIERS.filter(
  (a) => !a.isGodArmor && !a.isNaniteArmor && !a.isShadowArmor && !a.isImortalArmor
);

export function hasAllBaseArmors(ownedArmorIds: string[]): boolean {
  return BASE_ARMOR_TIERS.every((a) => ownedArmorIds.includes(a.id));
}

export function getArmorPrerequisite(armor: ArmorTier): ArmorTier | null {
  if (armor.isNaniteArmor || armor.isShadowArmor || armor.isImortalArmor) return null;
  const baseList = ARMOR_TIERS.filter(
    (a) => !a.isNaniteArmor && !a.isShadowArmor && !a.isImortalArmor
  );
  const index = baseList.findIndex((a) => a.id === armor.id);
  return index > 0 ? baseList[index - 1] : null;
}

export const DOG_SHADOW_ARMOR_COST = 99999;

export function getDogArmorPrice(armor: ArmorTier): number {
  return armor.isShadowArmor ? DOG_SHADOW_ARMOR_COST : armor.priceGems;
}

export function isArmorUnlockedToBuy(armor: ArmorTier, ownedArmorIds: string[]): boolean {
  if (armor.isShadowArmor) return false;
  if (armor.isNaniteArmor || armor.isImortalArmor) return true;
  const baseList = ARMOR_TIERS.filter(
    (a) => !a.isNaniteArmor && !a.isShadowArmor && !a.isImortalArmor
  );
  const index = baseList.findIndex((a) => a.id === armor.id);
  if (index <= 0) return index === 0;
  return baseList.slice(0, index).every((prev) => ownedArmorIds.includes(prev.id));
}

export function isDogArmorUnlockedToBuy(armor: ArmorTier, ownedDogArmorIds: string[]): boolean {
  if (armor.isNaniteArmor || armor.isShadowArmor || armor.isImortalArmor) return true;
  const baseList = ARMOR_TIERS.filter(
    (a) => !a.isNaniteArmor && !a.isShadowArmor && !a.isImortalArmor
  );
  const index = baseList.findIndex((a) => a.id === armor.id);
  if (index <= 0) return index === 0;
  return baseList.slice(0, index).every((prev) => ownedDogArmorIds.includes(prev.id));
}

export type HeroClassId = 'ninja';

export interface HeroClassDefinition {
  id: HeroClassId;
  displayName: string;
  title: string;
  priceGems: number;
  armorId: ArmorId;
  kcatanaLevel: number;
  accentHex: string;
  description: string;
}

export const NINJA_CLASS_COST = 99999;

export const HERO_CLASSES: HeroClassDefinition[] = [
  {
    id: 'ninja',
    displayName: 'Ninja',
    title: 'Shinobi Shadow Master',
    priceGems: NINJA_CLASS_COST,
    armorId: 'shadow',
    kcatanaLevel: 3,
    accentHex: '#a855f7',
    description:
      'Grants Shadow Armor (+1,000 Max HP, -50% Incoming DMG, 75% Shadow Form evade chance for Hero) and Kcatana Lv. 3 (Infinite Unblockable Damage).',
  },
];

export type DirectionIndex = 0 | 1 | 2 | 3; // 0=N, 1=E, 2=S, 3=W

export const DIRECTIONS = [
  { dx: 0, dz: -1, yaw: 0, label: 'N' },
  { dx: 1, dz: 0, yaw: -Math.PI / 2, label: 'E' },
  { dx: 0, dz: 1, yaw: Math.PI, label: 'S' },
  { dx: -1, dz: 0, yaw: Math.PI / 2, label: 'W' },
] as const;

export type CellType = 'WALL' | 'FLOOR' | 'START' | 'ENEMY' | 'BOSS' | 'GEM' | 'EXIT';

export const GEM_PICKUP_VALUE = 8;

export interface GridPos {
  x: number;
  z: number;
}

export type EnemyVisualKind = 'standard' | 'dragon' | 'hydra' | 'cerberous' | 'shendi';

export interface EnemyDefinition {
  id: string;
  name: string;
  isBoss: boolean;
  maxHp: number;
  attackDamage: number;
  attackIntervalSec: number;
  windupSec: number;
  unblockableChance: number;
  gemReward: number;
  bodyScale: number;
  primaryHex: string;
  weaponHex: string;
  rewardGem?: BossGem;
  hasShield?: boolean;
  isGemGuard?: boolean;
  visualKind?: EnemyVisualKind;
}

export interface LevelDefinition {
  number: number;
  title: string;
  theme: ThemeConfig;
  gridWidth: number;
  gridHeight: number;
  cells: CellType[][];
  startPos: GridPos;
  startDir: DirectionIndex;
  exitPos: GridPos;
  enemySpawns: Record<string, EnemyDefinition>; // key: "x,z"
  gemSpawns: string[]; // keys: "x,z"
  clearBonusGems: number;
  isBossLevel: boolean;
  isFinalBoss?: boolean;
  isGodChallenge?: boolean;
  isMissionLevel?: boolean;
  missionId?: string;
  entryCostGems?: number;
  bossGemReward?: BossGem;
}

export type DogId = 'base' | 'cerberous' | 'marida';

export interface PlayerProgress {
  highestUnlockedLevel: number;
  gems: number;
  swordLevel: number;
  shieldLevel: number;
  unlockedBossGemIds: string[];
  equippedBossGemId: string | null;
  ownedArmorIds: string[];
  equippedArmorId: string | null;
  ownedDogArmorIds?: string[];
  equippedDogArmorId?: string | null;
  ownsArmoredDog?: boolean;
  armoredDogEquipped?: boolean;
  ownsKcatana?: boolean;
  kcatanaEquipped?: boolean;
  kcatanaLevel?: number;
  ownsGarlntlets?: boolean;
  garlntletsEquipped?: boolean;
  ownsCerberous?: boolean;
  ownsMarida?: boolean;
  equippedDogId?: DogId | null;
  ownedClassIds?: string[];
  equippedClassId?: string | null;
  devModeActive?: boolean;
}

export const ARMORED_DOG_COST = 120;
export const BASE_DOG_HP = 1000;
export const BASE_DOG_DAMAGE = 150;
export const CERBEROUS_HP = 10000;
export const CERBEROUS_DAMAGE = 750;
export const MARIDA_COMPANION_HP = 12000;
export const MARIDA_COMPANION_DAMAGE = 1500;
export const PET_ATTACK_SPEED_MULTIPLIER = 0.55; // -45% attack speed
export const PET_ATTACK_INTERVAL_SEC = 2.2 / PET_ATTACK_SPEED_MULTIPLIER; // 4.0s between bites
export const PET_INITIAL_ATTACK_DELAY_SEC = Number((1.6 / PET_ATTACK_SPEED_MULTIPLIER).toFixed(2)); // ~2.91s
export const FINAL_BOSS_MARIDA_HP = 3000;
export const FINAL_BOSS_MARIDA_DAMAGE = 500;
export const FINAL_BOSS_CERBEROUS_HP = 2500;
export const FINAL_BOSS_CERBEROUS_DAMAGE = 750;
export const DEV_MODE_EXIT_HP = '10000';

export const KCATANA_COST = 25000;
export const MAX_KCATANA_LEVEL = 3;
export const KCATANA_LV1_DAMAGE = 10000000;
export const KCATANA_LV2_DAMAGE = 500000000;
export const KCATANA_LV2_COST = 50000;
export const KCATANA_LV3_COST = 75000;
export const GARLNTLETS_COST = 10_000_000_000_000;
export const GARLNTLETS_ATTACK_SPEED_MULTIPLIER = 1.75;

export function getEffectiveKcatanaLevel(p: Pick<PlayerProgress, 'kcatanaLevel'>): number {
  return Math.min(MAX_KCATANA_LEVEL, Math.max(1, Math.floor(p.kcatanaLevel ?? 1)));
}

export function getKcatanaDamage(level: number): number | null {
  if (level >= MAX_KCATANA_LEVEL) return null; // Infinite
  return level === 2 ? KCATANA_LV2_DAMAGE : KCATANA_LV1_DAMAGE;
}

export function getKcatanaDamageLabel(level: number): string {
  if (level >= MAX_KCATANA_LEVEL) return '∞ (Infinite · Unblockable)';
  return level === 2 ? KCATANA_LV2_DAMAGE.toLocaleString() : KCATANA_LV1_DAMAGE.toLocaleString();
}

export function getKcatanaUpgradeCost(level: number): number | null {
  if (level <= 1) return KCATANA_LV2_COST;
  if (level === 2) return KCATANA_LV3_COST;
  return null;
}

export const FINAL_BOSS_ENTRY_COST = 600;
export const CAMPAIGN_LEVEL_COUNT = 15;
export const FINAL_BOSS_LEVEL_NUMBER = 16;
export const GOD_CHALLENGE_LEVEL_NUMBER = 17;
export const GOD_CHALLENGE_ENTRY_COST = 10000;
export const GOD_CHALLENGE_SHENDI_HP = 10000;
export const GOD_CHALLENGE_SHENDI_DAMAGE = 2500;
export const GOD_CHALLENGE_REWARD_GEMS = 999999999999;

export const NEW_LEVEL_HEAL = 300;
export const MAX_GEAR_LEVEL = 99;
export const DEV_MODE_GEMS = 9999999999;
export const DEV_MODE_HP = '99999999999999999999999';
export const DEV_MODE_PASSWORD = '20/7/2016';
export const DEV_MODE_DISABLE_PASSWORD = '5/1/1991';

export function subtractHpString(current: string, dmg: number): string {
  try {
    const next = BigInt(current) - BigInt(Math.max(0, Math.round(dmg)));
    return (next > 0n ? next : 0n).toString();
  } catch {
    return '0';
  }
}

export function healHpString(current: string, heal: number, maxStr: string): string {
  try {
    const cur = BigInt(current);
    const max = BigInt(maxStr);
    if (cur >= max) return cur.toString();
    const next = cur + BigInt(Math.max(0, Math.round(heal)));
    return (next < max ? next : max).toString();
  } catch {
    return maxStr;
  }
}

export function clampHpString(current: string, minStr: string, maxStr: string): string {
  try {
    const cur = BigInt(current);
    const min = BigInt(minStr);
    const max = BigInt(maxStr);
    if (cur < min) return min.toString();
    if (cur > max) return max.toString();
    return cur.toString();
  } catch {
    return maxStr;
  }
}

export function computeHpPercent(current: string, maxStr: string): number {
  try {
    const cur = BigInt(current);
    const max = BigInt(maxStr);
    if (max <= 0n || cur <= 0n) return 0;
    if (cur >= max) return 100;
    return Math.min(100, Math.max(0, Number((cur * 10000n) / max) / 100));
  } catch {
    return 100;
  }
}

export function getActiveDogId(p: PlayerProgress): DogId | null {
  if (p.equippedDogId === 'marida' && p.ownsMarida) return 'marida';
  if (p.equippedDogId === 'cerberous' && p.ownsCerberous) return 'cerberous';
  if (p.equippedDogId === 'base' && p.ownsArmoredDog) return 'base';
  if (p.equippedDogId === undefined && p.armoredDogEquipped && p.ownsArmoredDog) return 'base';
  return null;
}

export function getPlayerStats(p: PlayerProgress) {
  const equippedArmor =
    ARMOR_TIERS.find(
      (a) => a.id === p.equippedArmorId && (p.ownedArmorIds ?? []).includes(a.id)
    ) ?? null;
  const maxHp = 300 + (p.shieldLevel - 1) * 28 + (equippedArmor?.bonusHp ?? 0);
  const maxHpDisplay = p.devModeActive ? DEV_MODE_HP : String(maxHp);
  const armorReduction = equippedArmor?.damageReduction ?? 0;
  const baseDamage = 18 + (p.swordLevel - 1) * 8;
  const garlntletsEquipped = Boolean(p.ownsGarlntlets && p.garlntletsEquipped);
  const kcatanaEquipped = !garlntletsEquipped && Boolean(p.ownsKcatana && p.kcatanaEquipped);
  const kcatanaLevel = getEffectiveKcatanaLevel(p);
  const kcatanaInfinite = kcatanaEquipped && kcatanaLevel >= MAX_KCATANA_LEVEL;
  const infiniteUnblockable = garlntletsEquipped || kcatanaInfinite;
  const attackSpeedMultiplier = garlntletsEquipped ? GARLNTLETS_ATTACK_SPEED_MULTIPLIER : 1;
  const kcatanaDamage = getKcatanaDamage(kcatanaLevel);
  const kcatanaUpgradeCost = getKcatanaUpgradeCost(kcatanaLevel);
  const damageDisplay = garlntletsEquipped
    ? '∞ (Infinite · Unblockable)'
    : kcatanaEquipped
      ? getKcatanaDamageLabel(kcatanaLevel)
      : String(baseDamage);
  const blockReduction = Math.min(0.86, 0.48 + (p.shieldLevel - 1) * 0.06);
  const swordUpgradeCost = 20 + (p.swordLevel - 1) * 18 + p.swordLevel * p.swordLevel * 2;
  const shieldUpgradeCost = 18 + (p.shieldLevel - 1) * 16 + p.shieldLevel * p.shieldLevel * 2;
  const equippedGem =
    BOSS_GEMS.find((g) => g.id === p.equippedBossGemId && p.unlockedBossGemIds.includes(g.id)) ??
    null;

  const equippedDogArmor =
    ARMOR_TIERS.find(
      (a) => a.id === p.equippedDogArmorId && (p.ownedDogArmorIds ?? []).includes(a.id)
    ) ?? null;
  const dogArmorReduction = equippedDogArmor?.damageReduction ?? 0;

  const activeDogId = getActiveDogId(p);
  const dogName =
    activeDogId === 'marida'
      ? 'Marida'
      : activeDogId === 'cerberous'
        ? 'Cerberous'
        : activeDogId === 'base'
          ? 'Rexy'
          : null;
  const baseDogMaxHp =
    activeDogId === 'marida'
      ? MARIDA_COMPANION_HP
      : activeDogId === 'cerberous'
        ? CERBEROUS_HP
        : activeDogId === 'base'
          ? BASE_DOG_HP
          : 0;
  const dogMaxHp = baseDogMaxHp > 0 ? baseDogMaxHp + (equippedDogArmor?.bonusHp ?? 0) : 0;
  const dogAttackDamage =
    activeDogId === 'marida'
      ? MARIDA_COMPANION_DAMAGE
      : activeDogId === 'cerberous'
        ? CERBEROUS_DAMAGE
        : activeDogId === 'base'
          ? BASE_DOG_DAMAGE
          : 0;

  const equippedClass =
    HERO_CLASSES.find(
      (c) => c.id === p.equippedClassId && (p.ownedClassIds ?? []).includes(c.id)
    ) ?? null;

  return {
    maxHp,
    maxHpDisplay,
    armorReduction,
    equippedArmor,
    equippedDogArmor,
    dogArmorReduction,
    equippedClass,
    baseDamage,
    garlntletsEquipped,
    attackSpeedMultiplier,
    infiniteUnblockable,
    kcatanaEquipped,
    kcatanaLevel,
    kcatanaInfinite,
    kcatanaDamage,
    kcatanaUpgradeCost,
    damageDisplay,
    blockReduction,
    swordUpgradeCost,
    shieldUpgradeCost,
    swordScaleBonus: Math.min(2.1, 1 + (p.swordLevel - 1) * 0.06),
    activeDogId,
    dogName,
    dogMaxHp,
    dogAttackDamage,
    equippedGem,
  };
}

interface RawSpec {
  number: number;
  title: string;
  theme: ThemeId;
  startDir: DirectionIndex;
  clearBonusGems: number;
  ascii: string[];
  bossName?: string;
  bossGem?: BossGem;
  isFinalBoss?: boolean;
  isGodChallenge?: boolean;
  isMissionLevel?: boolean;
  missionId?: string;
  enemyDifficultyLevel?: number;
  entryCostGems?: number;
}

const RAW_LEVELS: RawSpec[] = [
  {
    number: 1,
    title: 'Bog Gate',
    theme: 'SWAMP',
    startDir: 0,
    clearBonusGems: 15,
    ascii: [
      '#######',
      '#..E.X#',
      '####.##',
      '#GHE..#',
      '###.###',
      '#..S..#',
      '#######',
    ],
  },
  {
    number: 2,
    title: 'Mossy Causeway',
    theme: 'SWAMP',
    startDir: 0,
    clearBonusGems: 20,
    ascii: [
      '#######',
      '#X.E#G#',
      '#.###H#',
      '#E....#',
      '#.#.###',
      '#S....#',
      '#######',
    ],
  },
  {
    number: 3,
    title: 'Fetid Fen',
    theme: 'SWAMP',
    startDir: 1,
    clearBonusGems: 24,
    ascii: [
      '#########',
      '#S.E#..X#',
      '#.#.#.###',
      '#...E...#',
      '###.#.#.#',
      '#GH...#.#',
      '#########',
    ],
  },
  {
    number: 4,
    title: 'Outer Bailey',
    theme: 'CASTLE',
    startDir: 0,
    clearBonusGems: 28,
    ascii: [
      '#########',
      '#X..#E#G#',
      '###.#.#H#',
      '#E....#.#',
      '#.###.#E#',
      '#..S....#',
      '#########',
    ],
  },
  {
    number: 5,
    title: "Warden's Keep",
    theme: 'CASTLE',
    startDir: 0,
    clearBonusGems: 55,
    ascii: [
      '#######',
      '#..X..#',
      '###B#.#',
      '#GH.E.#',
      '###.###',
      '#..S..#',
      '#######',
    ],
    bossName: 'Blighted Iron Warden',
    bossGem: BOSS_GEMS[0],
  },
  {
    number: 6,
    title: 'Armory Halls',
    theme: 'CASTLE',
    startDir: 0,
    clearBonusGems: 34,
    ascii: [
      '#########',
      '#GHE...X#',
      '###.#.#.#',
      '#E..#E..#',
      '#.###.#.#',
      '#S......#',
      '#########',
    ],
  },
  {
    number: 7,
    title: 'Sandstone Gate',
    theme: 'DESERT',
    startDir: 0,
    clearBonusGems: 38,
    ascii: [
      '#########',
      '#X.#..E.#',
      '#..#.##.#',
      '#E....#G#',
      '#.#.###H#',
      '#S...E..#',
      '#########',
    ],
  },
  {
    number: 8,
    title: 'Sunken Obelisk',
    theme: 'DESERT',
    startDir: 1,
    clearBonusGems: 42,
    ascii: [
      '#########',
      '#S.E..#X#',
      '#.###.#.#',
      '#...E...#',
      '#.#####H#',
      '#..E..#G#',
      '#########',
    ],
  },
  {
    number: 9,
    title: 'Mirage Vault',
    theme: 'DESERT',
    startDir: 0,
    clearBonusGems: 48,
    ascii: [
      '###########',
      '#X..#..E#G#',
      '###.#.###H#',
      '#E..E...#.#',
      '#.#####.#E#',
      '#...S.....#',
      '###########',
    ],
  },
  {
    number: 10,
    title: 'Citadel Plaza',
    theme: 'CITY',
    startDir: 0,
    clearBonusGems: 85,
    ascii: [
      '#########',
      '#...X...#',
      '####B##.#',
      '#GH.E.E.#',
      '###.#.###',
      '#...S...#',
      '#########',
    ],
    bossName: 'Solar Citadel Warlord',
    bossGem: BOSS_GEMS[1],
  },
  {
    number: 11,
    title: 'Clockwork Arcade',
    theme: 'CITY',
    startDir: 0,
    clearBonusGems: 56,
    ascii: [
      '###########',
      '#..E..#..X#',
      '#.#.#.#.###',
      '#E..#E....#',
      '###.###.#H#',
      '#S....E.#G#',
      '###########',
    ],
  },
  {
    number: 12,
    title: 'Iron Viaduct',
    theme: 'CITY',
    startDir: 1,
    clearBonusGems: 62,
    ascii: [
      '###########',
      '#S..#E...X#',
      '#.#.#.###.#',
      '#..E....#.#',
      '###.###.#H#',
      '#...E...#G#',
      '###########',
    ],
  },
  {
    number: 13,
    title: 'Shadow Cloister',
    theme: 'LABYRINTH',
    startDir: 0,
    clearBonusGems: 70,
    ascii: [
      '###########',
      '#X.E..#..E#',
      '#.#.###.#.#',
      '#...E...#.#',
      '###.#.###H#',
      '#S..#..E#G#',
      '###########',
    ],
  },
  {
    number: 14,
    title: 'Rift Corridors',
    theme: 'LABYRINTH',
    startDir: 0,
    clearBonusGems: 78,
    ascii: [
      '###########',
      '#..E.#.E.X#',
      '#.##.#.##.#',
      '#E...E....#',
      '#.###.###H#',
      '#..S....#G#',
      '###########',
    ],
  },
  {
    number: 15,
    title: 'Heart of Obsidian',
    theme: 'LABYRINTH',
    startDir: 0,
    clearBonusGems: 150,
    ascii: [
      '#########',
      '#...X...#',
      '###.B.#.#',
      '#GH...#E#',
      '###.###.#',
      '#...S...#',
      '#########',
    ],
    bossName: 'Chrono Obsidian Sovereign',
    bossGem: BOSS_GEMS[2],
  },
  {
    number: FINAL_BOSS_LEVEL_NUMBER,
    title: 'Storm Hydra Sanctum',
    theme: 'LABYRINTH',
    startDir: 0,
    clearBonusGems: 300,
    isFinalBoss: true,
    entryCostGems: FINAL_BOSS_ENTRY_COST,
    ascii: [
      '#######',
      '#..X..#',
      '#..B..#',
      '#..C..#',
      '#.....#',
      '#..S..#',
      '#######',
    ],
    bossName: 'Marida, Lightning Hydra',
  },
  {
    number: GOD_CHALLENGE_LEVEL_NUMBER,
    title: 'Celestial Sanctum',
    theme: 'CASTLE',
    startDir: 0,
    clearBonusGems: 0,
    isGodChallenge: true,
    entryCostGems: GOD_CHALLENGE_ENTRY_COST,
    ascii: [
      '#######',
      '#..X..#',
      '#..B..#',
      '#.....#',
      '#.....#',
      '#..S..#',
      '#######',
    ],
    bossName: 'Shendi',
  },
];

const RAW_MISSION_LEVELS: RawSpec[] = [
  {
    number: 101,
    title: 'Gauntlet Pit',
    theme: 'CASTLE',
    startDir: 1,
    clearBonusGems: 30,
    isMissionLevel: true,
    missionId: 'slay_10_5m',
    enemyDifficultyLevel: 2,
    ascii: [
      '###########',
      '#S.E.E.E.X#',
      '#.#.#.#.#.#',
      '#E..E.E..E#',
      '#.#.###.#.#',
      '#G.E.H.E.G#',
      '#.###.###.#',
      '#..E...E..#',
      '###########',
    ],
  },
  {
    number: 102,
    title: 'Bloodlust Colosseum',
    theme: 'DESERT',
    startDir: 1,
    clearBonusGems: 50,
    isMissionLevel: true,
    missionId: 'slay_25_8m',
    enemyDifficultyLevel: 5,
    ascii: [
      '###############',
      '#S.E.E.E.E.E.X#',
      '#.#.#.#.#.#.#.#',
      '#E.E.E.E.E.E.E#',
      '#.#.###.#.###.#',
      '#E.E.H.E.H.E.E#',
      '#.#.###.#.###.#',
      '#E.E.E.E.E.E.E#',
      '#.#.#.#.#.#.#.#',
      '#G.E.E.H.E.E.G#',
      '###############',
    ],
  },
  {
    number: 103,
    title: 'Crystal Treasury',
    theme: 'CITY',
    startDir: 1,
    clearBonusGems: 30,
    isMissionLevel: true,
    missionId: 'gem_hunter_4m',
    enemyDifficultyLevel: 3,
    ascii: [
      '#############',
      '#S.G.E.G.G.X#',
      '#.#.#.#.#.#.#',
      '#G.G#H.E#G.G#',
      '#.#.#.#.#.#.#',
      '#G.E.G.G.E.G#',
      '#.#.###.#.#.#',
      '#G.G.H.G.G.G#',
      '#############',
    ],
  },
  {
    number: 104,
    title: 'Sprint Trial Grounds',
    theme: 'SWAMP',
    startDir: 1,
    clearBonusGems: 35,
    isMissionLevel: true,
    missionId: 'stage_clear_10m',
    enemyDifficultyLevel: 4,
    ascii: [
      '#########',
      '#S.E.G.X#',
      '#.#.###.#',
      '#..E.H..#',
      '###.#.###',
      '#G..E..G#',
      '#########',
    ],
  },
  {
    number: 105,
    title: 'Apex Boss Arena',
    theme: 'LABYRINTH',
    startDir: 0,
    clearBonusGems: 75,
    isMissionLevel: true,
    missionId: 'boss_blitz_4m',
    enemyDifficultyLevel: 8,
    bossName: 'Apex Obsidian Sovereign',
    ascii: [
      '#########',
      '#...X...#',
      '####B####',
      '#G..E..G#',
      '#.#...#.#',
      '#H..S..H#',
      '#########',
    ],
  },
  {
    number: 106,
    title: 'Quickstep Vault',
    theme: 'CASTLE',
    startDir: 1,
    clearBonusGems: 25,
    isMissionLevel: true,
    missionId: 'slay_5_2m',
    enemyDifficultyLevel: 2,
    ascii: [
      '###########',
      '#S.E.E.E.X#',
      '#.#.###.#.#',
      '#E..G.H..E#',
      '###########',
    ],
  },
  {
    number: 107,
    title: 'Obsidian Gem Vault',
    theme: 'LABYRINTH',
    startDir: 1,
    clearBonusGems: 45,
    isMissionLevel: true,
    missionId: 'gem_vault_6m',
    enemyDifficultyLevel: 4,
    ascii: [
      '###############',
      '#S.G.G.E.G.G.X#',
      '#.#.#.#.#.#.#.#',
      '#G.G#G.H.G#G.G#',
      '#.#.#.#.#.#.#.#',
      '#G.E.G.G.G.E.G#',
      '#.#.###.###.#.#',
      '#G.G.H.G.G.G.G#',
      '###############',
    ],
  },
  {
    number: 108,
    title: 'Twin Wyrm Sanctum',
    theme: 'LABYRINTH',
    startDir: 0,
    clearBonusGems: 120,
    isMissionLevel: true,
    missionId: 'boss_gauntlet_7m',
    enemyDifficultyLevel: 10,
    bossName: 'Obsidian Wyrm',
    ascii: [
      '#########',
      '#...X...#',
      '###.B.###',
      '#G..E..G#',
      '###.B.###',
      '#H..S..H#',
      '#########',
    ],
  },
  {
    number: 109,
    title: 'Sentinel Bastion',
    theme: 'CITY',
    startDir: 1,
    clearBonusGems: 40,
    isMissionLevel: true,
    missionId: 'shield_master_4m',
    enemyDifficultyLevel: 3,
    ascii: [
      '###########',
      '#S.H.E.H.X#',
      '#.#.###.#.#',
      '#E..G.G..E#',
      '#.#.###.#.#',
      '#G.H.E.H.G#',
      '###########',
    ],
  },
  {
    number: 110,
    title: 'Scorched Wargrounds',
    theme: 'DESERT',
    startDir: 1,
    clearBonusGems: 90,
    isMissionLevel: true,
    missionId: 'slay_40_12m',
    enemyDifficultyLevel: 6,
    ascii: [
      '###############',
      '#S.E.E.E.E.E.X#',
      '#.#.#.#.#.#.#.#',
      '#E.E.E.E.E.E.E#',
      '#.#.#.#.#.#.#.#',
      '#E.H.E.G.E.H.E#',
      '#.#.#.#.#.#.#.#',
      '#E.E.E.E.E.E.E#',
      '#.#.#.#.#.#.#.#',
      '#G.E.E.H.E.E.G#',
      '###############',
    ],
  },
];

function buildEnemy(
  level: number,
  themeId: ThemeId,
  index: number,
  forceShield = false
): EnemyDefinition {
  const names: Record<ThemeId, string[]> = {
    SWAMP: ['Bog Stalker', 'Mire Husk', 'Sludge Raider'],
    CASTLE: ['Iron Sentry', 'Halberd Guard', 'Keep Knight'],
    DESERT: ['Dune Dervish', 'Sand Jackal', 'Sun Nomad'],
    CITY: ['Citadel Enforcer', 'Clockwork Duelist', 'Vanguard'],
    LABYRINTH: ['Void Shade', 'Obsidian Reaver', 'Rift Sentinel'],
  };
  const colors: Record<ThemeId, string> = {
    SWAMP: '#73c76b',
    CASTLE: '#adb7c7',
    DESERT: '#eba647',
    CITY: '#61bfeb',
    LABYRINTH: '#d64d8f',
  };

  const hasShield = forceShield || Math.random() < 0.1;

  return {
    id: `enemy_${level}_${index}`,
    name: names[themeId][index % 3],
    isBoss: false,
    maxHp: hasShield ? 200 : 150,
    attackDamage: 10 + level * 2,
    attackIntervalSec: Math.max(1.25, 2.25 - level * 0.055),
    windupSec: Math.max(0.52, 0.85 - level * 0.018),
    unblockableChance: Math.min(0.42, 0.18 + level * 0.015),
    gemReward: 20,
    bodyScale: 1,
    primaryHex: colors[themeId],
    weaponHex: '#d9d9e6',
    isGemGuard: forceShield,
    hasShield,
  };
}

export function rollLevelShields(level: LevelDefinition): LevelDefinition {
  const nextSpawns: Record<string, EnemyDefinition> = {};
  for (const [key, enemy] of Object.entries(level.enemySpawns)) {
    if (enemy.isBoss) {
      nextSpawns[key] = enemy;
    } else {
      const hasShield = Boolean(enemy.isGemGuard) || Math.random() < 0.1;
      nextSpawns[key] = { ...enemy, hasShield, maxHp: hasShield ? 200 : 150 };
    }
  }
  return { ...level, enemySpawns: nextSpawns };
}

function buildCerberousSidekick(): EnemyDefinition {
  return {
    id: 'sidekick_cerberous',
    name: 'Cerberous',
    isBoss: false,
    maxHp: FINAL_BOSS_CERBEROUS_HP,
    attackDamage: FINAL_BOSS_CERBEROUS_DAMAGE,
    attackIntervalSec: 1.55,
    windupSec: 0.68,
    unblockableChance: 0.28,
    gemReward: 250,
    bodyScale: 1.25,
    primaryHex: '#991b1b',
    weaponHex: '#f97316',
    visualKind: 'cerberous',
  };
}

function buildBoss(
  level: number,
  themeId: ThemeId,
  bossName: string,
  gem?: BossGem,
  isFinalBoss = false,
  isGodChallenge = false,
  isMissionLevel = false,
  bossIdx = 0
): EnemyDefinition {
  if (isGodChallenge) {
    return {
      id: 'boss_17_shendi',
      name: bossName,
      isBoss: true,
      maxHp: GOD_CHALLENGE_SHENDI_HP,
      attackDamage: GOD_CHALLENGE_SHENDI_DAMAGE,
      attackIntervalSec: 1.28,
      windupSec: 0.6,
      unblockableChance: 0.4,
      gemReward: GOD_CHALLENGE_REWARD_GEMS,
      bodyScale: 1.55,
      primaryHex: '#fef08a',
      weaponHex: '#f59e0b',
      visualKind: 'shendi',
    };
  }
  if (isFinalBoss) {
    return {
      id: 'boss_16_marida',
      name: bossName,
      isBoss: true,
      maxHp: FINAL_BOSS_MARIDA_HP,
      attackDamage: FINAL_BOSS_MARIDA_DAMAGE,
      attackIntervalSec: 1.35,
      windupSec: 0.62,
      unblockableChance: 0.36,
      gemReward: 500,
      bodyScale: 1.5,
      primaryHex: '#1e3a8a',
      weaponHex: '#38bdf8',
      visualKind: 'hydra',
    };
  }
  const hp = 1000;
  const dmg = isMissionLevel ? 34 : level === 5 ? 24 : level === 10 ? 34 : 46;
  return {
    id: bossIdx > 0 ? `boss_${level}_${bossIdx}` : `boss_${level}`,
    name: bossName,
    isBoss: true,
    maxHp: hp,
    attackDamage: dmg,
    attackIntervalSec: level === 15 || isMissionLevel ? 1.35 : 1.55,
    windupSec: level === 15 || isMissionLevel ? 0.58 : 0.68,
    unblockableChance: 0.38,
    gemReward: isMissionLevel ? 120 : 45 + level * 5,
    bodyScale: 1.38,
    primaryHex: THEMES[themeId].accentHex,
    weaponHex: gem?.colorHex ?? '#ff4d4d',
    rewardGem: gem,
    visualKind: 'dragon',
  };
}

function buildLevelFromSpec(spec: RawSpec): LevelDefinition {
  const height = spec.ascii.length;
  const width = spec.ascii[0].length;
  let startPos: GridPos = { x: 1, z: 1 };
  let exitPos: GridPos = { x: width - 2, z: 1 };
  const enemySpawns: Record<string, EnemyDefinition> = {};
  const gemSpawns: string[] = [];
  let enemyIdx = 0;
  let bossIdx = 0;
  const enemyScaleLevel = spec.enemyDifficultyLevel ?? spec.number;
  let hasBoss = false;

  const cells: CellType[][] = spec.ascii.map((row, z) =>
    row.split('').map((ch, x) => {
      if (ch === '#') return 'WALL';
      if (ch === 'S') {
        startPos = { x, z };
        return 'START';
      }
      if (ch === 'X') {
        exitPos = { x, z };
        return 'EXIT';
      }
      if (ch === 'G') {
        gemSpawns.push(`${x},${z}`);
        return 'GEM';
      }
      if (ch === 'E') {
        enemyIdx++;
        enemySpawns[`${x},${z}`] = buildEnemy(enemyScaleLevel, spec.theme, enemyIdx);
        return 'ENEMY';
      }
      if (ch === 'H') {
        enemyIdx++;
        enemySpawns[`${x},${z}`] = buildEnemy(enemyScaleLevel, spec.theme, enemyIdx, true);
        return 'ENEMY';
      }
      if (ch === 'C') {
        enemySpawns[`${x},${z}`] = buildCerberousSidekick();
        return 'ENEMY';
      }
      if (ch === 'B') {
        hasBoss = true;
        bossIdx++;
        enemySpawns[`${x},${z}`] = buildBoss(
          spec.number,
          spec.theme,
          spec.bossName ?? 'Labyrinth Lord',
          spec.bossGem,
          Boolean(spec.isFinalBoss),
          Boolean(spec.isGodChallenge),
          Boolean(spec.isMissionLevel),
          bossIdx - 1
        );
        return 'BOSS';
      }
      return 'FLOOR';
    })
  );

  return {
    number: spec.number,
    title: spec.title,
    theme: THEMES[spec.theme],
    gridWidth: width,
    gridHeight: height,
    cells,
    startPos,
    startDir: spec.startDir,
    exitPos,
    enemySpawns,
    gemSpawns,
    clearBonusGems: spec.clearBonusGems,
    isBossLevel: spec.isMissionLevel
      ? hasBoss
      : spec.number % 5 === 0 || Boolean(spec.isFinalBoss) || Boolean(spec.isGodChallenge),
    isFinalBoss: Boolean(spec.isFinalBoss),
    isGodChallenge: Boolean(spec.isGodChallenge),
    isMissionLevel: Boolean(spec.isMissionLevel),
    missionId: spec.missionId,
    entryCostGems: spec.entryCostGems ?? 0,
    bossGemReward: spec.bossGem,
  };
}

export const LEVELS: LevelDefinition[] = RAW_LEVELS.map(buildLevelFromSpec);
export const MISSION_LEVELS: LevelDefinition[] = RAW_MISSION_LEVELS.map(buildLevelFromSpec);

export function findLevelByNumber(num: number): LevelDefinition {
  return (
    LEVELS.find((l) => l.number === num) ??
    MISSION_LEVELS.find((l) => l.number === num) ??
    LEVELS[0]
  );
}

export type EnemyAiPhase =
  | 'IDLE'
  | 'WINDUP_BLOCKABLE'
  | 'WINDUP_UNBLOCKABLE'
  | 'STRIKE'
  | 'RECOVER'
  | 'STAGGERED';

export interface CombatUiState {
  active: boolean;
  tileKey: string;
  enemy: EnemyDefinition | null;
  enemyHp: number;
  enemyMaxHp: number;
  bossPhase: 1 | 2;
  dogHp: number;
  dogMaxHp: number;
  isBlocking: boolean;
  dodgeSide: -1 | 0 | 1;
  dodgeProgress: number;
  slashProgress: number;
  slashDir: number;
  cooldownRatio: number;
  megaChargeProgress: number;
  isMegaSlashing: boolean;
  aiPhase: EnemyAiPhase;
  telegraphProgress: number;
  enemyHitFlash: number;
  playerHitFlash: number;
  shadowFormProgress?: number;
  dogBiteProgress: number;
  feedbackText: string;
  comboHitIndex?: number;
  comboHitsTotal?: number;
}

export interface ActiveRunSnapshot {
  levelNumber: number;
  playerGridPos: GridPos;
  facing: DirectionIndex;
  playerHp: number;
  playerHpBig?: string;
  dogHp?: number;
  defeatedTiles: string[];
  collectedGemTiles: string[];
  stageGemsEarned: number;
  enemyShields: Record<string, boolean>;
}

export interface SaveSlotData {
  slotId: string;
  name: string;
  savedAt: number;
  progress: PlayerProgress;
  activeRun: ActiveRunSnapshot | null;
}

export type MissionObjectiveType =
  | 'KILL_ENEMIES'
  | 'COLLECT_GEMS'
  | 'CLEAR_STAGES'
  | 'KILL_BOSS'
  | 'DEFEND_STRIKES';

export interface MissionDefinition {
  id: string;
  title: string;
  description: string;
  objectiveType: MissionObjectiveType;
  targetCount: number;
  durationSec: number;
  rewardGems: number;
  customLevelNumber: number;
}

export interface ActiveMissionState {
  missionId: string;
  progressCount: number;
  startedAtMs: number;
  expiresAtMs: number;
  completed: boolean;
}

export const MISSIONS: MissionDefinition[] = [
  {
    id: 'slay_10_5m',
    title: 'Slay 10 Enemies in 5 Minutes',
    description: 'Enter Gauntlet Pit and defeat 10 enemies or bosses before the 5:00 timer expires.',
    objectiveType: 'KILL_ENEMIES',
    targetCount: 10,
    durationSec: 300,
    rewardGems: 5000,
    customLevelNumber: 101,
  },
  {
    id: 'slay_25_8m',
    title: 'Dungeon Rampage',
    description: 'Enter Bloodlust Colosseum and defeat 25 enemies within 8 minutes.',
    objectiveType: 'KILL_ENEMIES',
    targetCount: 25,
    durationSec: 480,
    rewardGems: 12500,
    customLevelNumber: 102,
  },
  {
    id: 'gem_hunter_4m',
    title: 'Gem Hunter Sprint',
    description: 'Enter Crystal Treasury and collect 12 gem pickups (including dog fetches) within 4 minutes.',
    objectiveType: 'COLLECT_GEMS',
    targetCount: 12,
    durationSec: 240,
    rewardGems: 4000,
    customLevelNumber: 103,
  },
  {
    id: 'stage_clear_10m',
    title: 'Maze Conqueror',
    description: 'Clear Sprint Trial Grounds (or any 3 stages) within 10 minutes.',
    objectiveType: 'CLEAR_STAGES',
    targetCount: 3,
    durationSec: 600,
    rewardGems: 10000,
    customLevelNumber: 104,
  },
  {
    id: 'boss_blitz_4m',
    title: 'Boss Hunter Blitz',
    description: 'Enter Apex Boss Arena (or any Stage Boss) and defeat the boss within 4 minutes.',
    objectiveType: 'KILL_BOSS',
    targetCount: 1,
    durationSec: 240,
    rewardGems: 15000,
    customLevelNumber: 105,
  },
  {
    id: 'slay_5_2m',
    title: 'Swift Blades',
    description: 'Enter Quickstep Vault and defeat 5 enemies within 2 minutes.',
    objectiveType: 'KILL_ENEMIES',
    targetCount: 5,
    durationSec: 120,
    rewardGems: 3500,
    customLevelNumber: 106,
  },
  {
    id: 'gem_vault_6m',
    title: 'Obsidian Vault Heist',
    description: 'Enter Obsidian Gem Vault and collect 20 gem pickups within 6 minutes.',
    objectiveType: 'COLLECT_GEMS',
    targetCount: 20,
    durationSec: 360,
    rewardGems: 8000,
    customLevelNumber: 107,
  },
  {
    id: 'boss_gauntlet_7m',
    title: 'Twin Wyrm Sanctum',
    description: 'Enter Twin Wyrm Sanctum and defeat 2 bosses within 7 minutes.',
    objectiveType: 'KILL_BOSS',
    targetCount: 2,
    durationSec: 420,
    rewardGems: 30000,
    customLevelNumber: 108,
  },
  {
    id: 'shield_master_4m',
    title: 'Iron Bulwark Trial',
    description: 'Block or Dodge 8 enemy attacks in Sentinel Bastion within 4 minutes.',
    objectiveType: 'DEFEND_STRIKES',
    targetCount: 8,
    durationSec: 240,
    rewardGems: 6500,
    customLevelNumber: 109,
  },
  {
    id: 'slay_40_12m',
    title: 'Endless Legion Purge',
    description: 'Enter Scorched Wargrounds and defeat 40 enemies within 12 minutes.',
    objectiveType: 'KILL_ENEMIES',
    targetCount: 40,
    durationSec: 720,
    rewardGems: 25000,
    customLevelNumber: 110,
  },
];

export function formatMissionTime(remainingMs: number): string {
  const totalSec = Math.max(0, Math.ceil(remainingMs / 1000));
  const mins = Math.floor(totalSec / 60);
  const secs = totalSec % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}


