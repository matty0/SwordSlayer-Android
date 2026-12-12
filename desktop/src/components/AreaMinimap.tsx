import React, { useState } from 'react';
import { Compass, Minimize2 } from 'lucide-react';
import { DIRECTIONS, DirectionIndex, GridPos, LevelDefinition } from '../types/game';

interface AreaMinimapProps {
  level: LevelDefinition;
  playerGridPos: GridPos;
  facing: DirectionIndex;
  defeatedTiles: string[];
  collectedGemTiles: string[];
  hasArmoredDog?: boolean;
  isCerberous?: boolean;
  isMarida?: boolean;
}

export const AreaMinimap: React.FC<AreaMinimapProps> = ({
  level,
  playerGridPos,
  facing,
  defeatedTiles,
  collectedGemTiles,
  hasArmoredDog = false,
  isCerberous = false,
  isMarida = false,
}) => {
  const [collapsed, setCollapsed] = useState(false);

  const cellSize = 14;
  const widthPx = level.gridWidth * cellSize;
  const heightPx = level.gridHeight * cellSize;
  const fitScale = Math.min(1, 180 / widthPx, 132 / heightPx);
  const displayWidth = Math.round(widthPx * fitScale);
  const displayHeight = Math.round(heightPx * fitScale);

  // Player center in SVG coordinates
  const px = playerGridPos.x * cellSize + cellSize / 2;
  const py = playerGridPos.z * cellSize + cellSize / 2;

  // Facing rotation in degrees for SVG arrow pointing UP (North = 0)
  const facingDeg = facing * 90;

  return (
    <div className="pointer-events-auto rounded-xl bg-[#0d111a]/92 border border-white/15 shadow-xl select-none">
      {/* Header */}
      <div className="flex items-center justify-between gap-3 px-3 py-2 border-b border-white/10">
        <div className="flex items-center gap-1.5 text-xs font-semibold text-slate-100 whitespace-nowrap">
          <Compass className="w-3.5 h-3.5 text-sky-400" />
          <span>Area Map</span>
          <span className="text-slate-500">·</span>
          <span className="text-amber-300 tabular-nums">{DIRECTIONS[facing].label}</span>
        </div>
        <button
          onClick={() => setCollapsed((prev) => !prev)}
          aria-label={collapsed ? 'Expand area map' : 'Collapse area map'}
          className="text-[11px] font-medium text-slate-400 hover:text-white cursor-pointer whitespace-nowrap"
        >
          {collapsed ? 'Show' : <Minimize2 className="w-3.5 h-3.5" />}
        </button>
      </div>

      {!collapsed && (
        <div className="p-2.5">
          <div className="rounded-lg overflow-hidden bg-[#07090f] border border-white/10 p-1.5 flex items-center justify-center">
            <svg
              width={displayWidth}
              height={displayHeight}
              viewBox={`0 0 ${widthPx} ${heightPx}`}
              className="block"
              role="img"
              aria-label={`Area map for ${level.isMissionLevel ? `Mission ${level.title}` : `Stage ${level.number}`}`}
            >
              {/* Maze Tiles */}
              {level.cells.map((row, z) =>
                row.map((cell, x) => {
                  const isWall = cell === 'WALL';
                  return (
                    <rect
                      key={`${x},${z}`}
                      x={x * cellSize}
                      y={z * cellSize}
                      width={cellSize}
                      height={cellSize}
                      fill={isWall ? '#131926' : '#263147'}
                      stroke={isWall ? '#0c1018' : '#1b2436'}
                      strokeWidth={0.6}
                    />
                  );
                })
              )}

              {/* Exit Gate */}
              <g
                transform={`translate(${level.exitPos.x * cellSize + cellSize / 2}, ${
                  level.exitPos.z * cellSize + cellSize / 2
                })`}
              >
                <rect
                  x={-4.2}
                  y={-4.2}
                  width={8.4}
                  height={8.4}
                  rx={1.5}
                  fill="#065f46"
                  stroke="#34d399"
                  strokeWidth={1.3}
                />
                <circle r={1.8} fill="#fef08a" />
              </g>

              {/* Uncollected Gems */}
              {level.gemSpawns.map((key) => {
                if (collectedGemTiles.includes(key)) return null;
                const [gx, gz] = key.split(',').map(Number);
                const cx = gx * cellSize + cellSize / 2;
                const cy = gz * cellSize + cellSize / 2;
                return (
                  <polygon
                    key={`gem-${key}`}
                    points={`${cx},${cy - 3.6} ${cx + 3.2},${cy} ${cx},${cy + 3.6} ${cx - 3.2},${cy}`}
                    fill="#38bdf8"
                    stroke="#e0f2fe"
                    strokeWidth={0.7}
                  />
                );
              })}

              {/* Undefeated Enemies */}
              {Object.entries(level.enemySpawns).map(([key, enemy]) => {
                if (defeatedTiles.includes(key)) return null;
                const [ex, ez] = key.split(',').map(Number);
                const cx = ex * cellSize + cellSize / 2;
                const cy = ez * cellSize + cellSize / 2;
                if (enemy.isBoss) {
                  const isHydra = enemy.visualKind === 'hydra';
                  const isShendi = enemy.visualKind === 'shendi';
                  return (
                    <g key={`enemy-${key}`}>
                      <circle
                        cx={cx}
                        cy={cy}
                        r={4.8}
                        fill={isShendi ? '#78350f' : isHydra ? '#1e3a8a' : '#7f1d1d'}
                        stroke={isShendi ? '#fbbf24' : isHydra ? '#38bdf8' : '#ef4444'}
                        strokeWidth={1.2}
                      />
                      <circle
                        cx={cx}
                        cy={cy}
                        r={2}
                        fill={isShendi ? '#fef08a' : isHydra ? '#bae6fd' : '#fca5a5'}
                      />
                    </g>
                  );
                }
                if (enemy.visualKind === 'cerberous') {
                  return (
                    <circle
                      key={`enemy-${key}`}
                      cx={cx}
                      cy={cy}
                      r={4}
                      fill="#7c2d12"
                      stroke="#fb923c"
                      strokeWidth={1.1}
                    />
                  );
                }
                if (enemy.hasShield) {
                  return (
                    <rect
                      key={`enemy-${key}`}
                      x={cx - 3.2}
                      y={cy - 3.2}
                      width={6.4}
                      height={6.4}
                      rx={1.2}
                      fill="#f59e0b"
                      stroke="#fef3c7"
                      strokeWidth={0.8}
                    />
                  );
                }
                return (
                  <circle
                    key={`enemy-${key}`}
                    cx={cx}
                    cy={cy}
                    r={3.1}
                    fill="#fb7185"
                    stroke="#ffe4e6"
                    strokeWidth={0.7}
                  />
                );
              })}

              {/* Player FOV Cone & Directional Arrow */}
              <g transform={`translate(${px}, ${py}) rotate(${facingDeg})`}>
                <polygon
                  points="0,0 -7,-12 7,-12"
                  fill="#38bdf8"
                  fillOpacity={0.22}
                />
                {hasArmoredDog && (
                  <circle
                    cx={4.2}
                    cy={3.4}
                    r={2.2}
                    fill={isMarida ? '#38bdf8' : isCerberous ? '#f97316' : '#fbbf24'}
                    stroke="#0f172a"
                    strokeWidth={0.7}
                  />
                )}
                <polygon
                  points="0,-5.2 4.1,4.2 0,2.2 -4.1,4.2"
                  fill="#ffffff"
                  stroke="#38bdf8"
                  strokeWidth={1.1}
                  strokeLinejoin="round"
                />
              </g>
            </svg>
          </div>

          {/* Compact Legend */}
          <div className="mt-2 flex items-center justify-between gap-2 text-[10px] text-slate-300 tabular-nums px-0.5">
            <span className="inline-flex items-center gap-1">
              <span className="w-2 h-2 bg-white border border-sky-400 rotate-45 inline-block" />
              You
            </span>
            {hasArmoredDog && (
              <span className="inline-flex items-center gap-1">
                <span
                  className={`w-2 h-2 rounded-full inline-block ${
                    isMarida ? 'bg-sky-400' : isCerberous ? 'bg-orange-500' : 'bg-amber-400'
                  }`}
                />
                {isMarida ? 'Hydra' : isCerberous ? 'Cerb' : 'Dog'}
              </span>
            )}
            <span className="inline-flex items-center gap-1">
              <span className="w-2 h-2 rounded-full bg-rose-400 inline-block" />
              Foe
            </span>
            <span className="inline-flex items-center gap-1">
              <span className="w-2 h-2 bg-sky-400 rotate-45 inline-block" />
              Gem
            </span>
            <span className="inline-flex items-center gap-1">
              <span className="w-2 h-2 bg-emerald-400 inline-block" />
              Exit
            </span>
          </div>
        </div>
      )}
    </div>
  );
};
