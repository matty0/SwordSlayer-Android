import React, { useRef, useState } from 'react';
import { Download, FolderOpen, RotateCcw, Save, Trash2, Upload, X } from 'lucide-react';
import { SaveSlotData } from '../types/game';

interface SaveSlotsModalProps {
  open: boolean;
  quickSave: SaveSlotData | null;
  slots: (SaveSlotData | null)[];
  onClose: () => void;
  onQuickSave: () => void;
  onSaveToSlot: (slotIndex: number) => void;
  onLoadSlot: (slot: SaveSlotData) => void;
  onDeleteSlot: (slotIndex: number) => void;
  onExportSave: () => void;
  onImportSave: (jsonText: string) => boolean;
  onResetProgress: () => void;
}

function formatSavedTime(ts: number): string {
  try {
    return new Date(ts).toLocaleString(undefined, {
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  } catch {
    return 'Saved';
  }
}

function summarizeSave(slot: SaveSlotData): string {
  const { progress, activeRun } = slot;
  const runText = activeRun
    ? `Stage ${activeRun.levelNumber} · HP ${activeRun.playerHpBig ?? activeRun.playerHp}`
    : `${progress.highestUnlockedLevel}/15 Unlocked`;
  return `${runText} · ${progress.gems.toLocaleString()} Gems · Sword Lv.${progress.swordLevel} · Shield Lv.${progress.shieldLevel}`;
}

export const SaveSlotsModal: React.FC<SaveSlotsModalProps> = ({
  open,
  quickSave,
  slots,
  onClose,
  onQuickSave,
  onSaveToSlot,
  onLoadSlot,
  onDeleteSlot,
  onExportSave,
  onImportSave,
  onResetProgress,
}) => {
  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [statusMsg, setStatusMsg] = useState<string | null>(null);
  const [confirmReset, setConfirmReset] = useState(false);

  if (!open) return null;

  const handleImportFile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const text = await file.text();
      const ok = onImportSave(text);
      setStatusMsg(ok ? 'Save file imported and loaded!' : 'Invalid save file format.');
    } catch {
      setStatusMsg('Could not read save file.');
    } finally {
      e.target.value = '';
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/75 flex items-center justify-center p-4">
      <div className="w-full max-w-xl rounded-2xl bg-[#111622] border border-white/15 shadow-2xl overflow-hidden">
        <div className="flex items-center justify-between px-5 py-4 border-b border-white/10">
          <div>
            <h2 className="text-lg font-bold text-slate-100">Save &amp; Load Game</h2>
            <p className="text-xs text-slate-400 mt-0.5">
              Saves your campaign progress, gems, gear, armor, and exact maze checkpoint
            </p>
          </div>
          <button
            onClick={onClose}
            aria-label="Close save menu"
            className="p-2 rounded-lg text-slate-400 hover:text-white hover:bg-white/5 cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-5 space-y-4 max-h-[75vh] overflow-y-auto">
          {statusMsg && (
            <div className="px-3.5 py-2 rounded-lg bg-sky-950/90 border border-sky-400/50 text-sky-200 text-xs font-medium">
              {statusMsg}
            </div>
          )}

          {/* Quick Save Row */}
          <div className="p-4 rounded-xl bg-[#161d2d] border border-sky-500/35 flex flex-wrap items-center justify-between gap-3">
            <div>
              <div className="text-sm font-semibold text-sky-300">Quick Save Checkpoint</div>
              <div className="text-xs text-slate-300 mt-0.5 tabular-nums">
                {quickSave
                  ? `${summarizeSave(quickSave)} · ${formatSavedTime(quickSave.savedAt)}`
                  : 'No quick save recorded yet'}
              </div>
            </div>
            <div className="flex items-center gap-2 shrink-0">
              <button
                onClick={() => {
                  onQuickSave();
                  setStatusMsg('Quick Save updated!');
                }}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-sky-500 hover:bg-sky-400 text-slate-950 text-xs font-bold cursor-pointer"
              >
                <Save className="w-3.5 h-3.5" />
                Save Now
              </button>
              {quickSave && (
                <button
                  onClick={() => {
                    onLoadSlot(quickSave);
                    setStatusMsg('Loaded Quick Save!');
                  }}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-sky-400/60 text-sky-200 hover:bg-sky-900/40 text-xs font-semibold cursor-pointer"
                >
                  <FolderOpen className="w-3.5 h-3.5" />
                  Load
                </button>
              )}
            </div>
          </div>

          {/* 3 Manual Save Slots */}
          <div className="space-y-2.5">
            {[0, 1, 2].map((idx) => {
              const slot = slots[idx] ?? null;
              return (
                <div
                  key={idx}
                  className="p-3.5 rounded-xl bg-[#141926] border border-white/10 flex flex-wrap items-center justify-between gap-3"
                >
                  <div>
                    <div className="text-sm font-semibold text-slate-100">Save Slot {idx + 1}</div>
                    <div className="text-xs text-slate-400 mt-0.5 tabular-nums">
                      {slot
                        ? `${summarizeSave(slot)} · ${formatSavedTime(slot.savedAt)}`
                        : 'Empty Slot'}
                    </div>
                  </div>
                  <div className="flex items-center gap-2 shrink-0">
                    <button
                      onClick={() => {
                        onSaveToSlot(idx);
                        setStatusMsg(`Saved to Slot ${idx + 1}!`);
                      }}
                      className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-amber-500 hover:bg-amber-400 text-slate-950 text-xs font-bold cursor-pointer"
                    >
                      <Save className="w-3.5 h-3.5" />
                      Save
                    </button>
                    {slot && (
                      <>
                        <button
                          onClick={() => {
                            onLoadSlot(slot);
                            setStatusMsg(`Loaded Slot ${idx + 1}!`);
                          }}
                          className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-white/15 text-slate-200 hover:bg-white/5 text-xs font-semibold cursor-pointer"
                        >
                          <FolderOpen className="w-3.5 h-3.5" />
                          Load
                        </button>
                        <button
                          onClick={() => {
                            onDeleteSlot(idx);
                            setStatusMsg(`Cleared Slot ${idx + 1}.`);
                          }}
                          aria-label={`Delete Save Slot ${idx + 1}`}
                          className="p-1.5 rounded-lg border border-white/10 text-slate-400 hover:text-rose-400 hover:border-rose-500/40 cursor-pointer"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </>
                    )}
                  </div>
                </div>
              );
            })}
          </div>

          {/* Export / Import / Reset Footer */}
          <div className="pt-3 border-t border-white/10 flex flex-wrap items-center justify-between gap-3">
            <div className="flex items-center gap-2">
              <button
                onClick={() => {
                  onExportSave();
                  setStatusMsg('Downloaded Sword Slayer save file (.json).');
                }}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-white/15 text-xs font-semibold text-slate-200 hover:bg-white/5 cursor-pointer"
              >
                <Download className="w-3.5 h-3.5" />
                Export Save
              </button>
              <button
                onClick={() => fileInputRef.current?.click()}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-white/15 text-xs font-semibold text-slate-200 hover:bg-white/5 cursor-pointer"
              >
                <Upload className="w-3.5 h-3.5" />
                Import Save
              </button>
              <input
                ref={fileInputRef}
                type="file"
                accept="application/json,.json"
                onChange={handleImportFile}
                className="hidden"
              />
            </div>

            {!confirmReset ? (
              <button
                onClick={() => setConfirmReset(true)}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg border border-rose-500/35 text-xs font-semibold text-rose-300 hover:bg-rose-950/50 cursor-pointer"
              >
                <RotateCcw className="w-3.5 h-3.5" />
                Reset Progress
              </button>
            ) : (
              <div className="flex items-center gap-2">
                <button
                  onClick={() => {
                    onResetProgress();
                    setConfirmReset(false);
                    setStatusMsg('Campaign progress reset to defaults.');
                  }}
                  className="px-3 py-1.5 rounded-lg bg-rose-600 hover:bg-rose-500 text-white text-xs font-bold cursor-pointer"
                >
                  Confirm Reset
                </button>
                <button
                  onClick={() => setConfirmReset(false)}
                  className="px-2.5 py-1.5 rounded-lg border border-white/15 text-xs text-slate-300 hover:bg-white/5 cursor-pointer"
                >
                  Cancel
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
