import React, { useState } from 'react';
import { KeyRound, Terminal, X } from 'lucide-react';
import { DEV_MODE_DISABLE_PASSWORD, DEV_MODE_PASSWORD } from '../types/game';

interface DevModeModalProps {
  open: boolean;
  isDevModeActive: boolean;
  onClose: () => void;
  onActivateDevMode: () => void;
  onDeactivateDevMode: () => void;
}

export const DevModeModal: React.FC<DevModeModalProps> = ({
  open,
  isDevModeActive,
  onClose,
  onActivateDevMode,
  onDeactivateDevMode,
}) => {
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);

  if (!open) return null;

  const handleClose = () => {
    setError(null);
    setPassword('');
    onClose();
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const expected = isDevModeActive ? DEV_MODE_DISABLE_PASSWORD : DEV_MODE_PASSWORD;
    if (password.trim() === expected) {
      setError(null);
      setPassword('');
      if (isDevModeActive) {
        onDeactivateDevMode();
      } else {
        onActivateDevMode();
      }
      onClose();
    } else {
      setError('Incorrect password');
    }
  };

  return (
    <div className="fixed inset-0 z-50 bg-black/75 flex items-center justify-center p-4">
      <div className="w-full max-w-md rounded-2xl bg-[#111622] border border-amber-500/35 shadow-2xl overflow-hidden">
        <div className="flex items-center justify-between px-5 py-4 border-b border-white/10">
          <div className="flex items-center gap-2.5">
            <Terminal className="w-5 h-5 text-amber-400" />
            <h2 className="text-base font-bold text-slate-100">
              {isDevModeActive ? 'Deactivate Developer Mode' : 'Developer Mode'}
            </h2>
          </div>
          <button
            onClick={handleClose}
            aria-label="Close dev mode modal"
            className="p-2 rounded-lg text-slate-400 hover:text-white hover:bg-white/5 cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-5 space-y-4">
          {isDevModeActive ? (
            <p className="text-xs text-slate-300 leading-relaxed">
              Developer Mode is currently active. Enter the deactivation password to turn off Dev Mode, return to <span className="text-amber-300 font-semibold">Stage 1</span>, reset Sword and Shield to <span className="text-amber-300 font-semibold">Lv. 1</span>, remove <span className="text-fuchsia-300 font-semibold">Kcatana</span>, <span className="text-sky-300 font-semibold">Rexy</span>, <span className="text-orange-300 font-semibold">Cerberous</span>, and all hero &amp; dog armors, set Gems to <span className="text-sky-300 font-semibold">200</span>, and leave you with <span className="text-emerald-300 font-semibold">10,000 HP</span>.
            </p>
          ) : (
            <p className="text-xs text-slate-300 leading-relaxed">
              Enter the developer password to unlock <span className="text-amber-300 font-semibold">Sword Lv. 99</span>,{' '}
              <span className="text-fuchsia-300 font-semibold">Kcatana Lv. 3 (Infinite)</span>,{' '}
              <span className="text-sky-300 font-semibold">Shield Lv. 99</span>,{' '}
              <span className="text-cyan-300 font-semibold">Imortal Armor</span>,{' '}
              <span className="text-orange-300 font-semibold">Cerberous</span>,{' '}
              <span className="text-emerald-300 font-semibold">9,999,999,999 Gems</span>, and{' '}
              <span className="text-rose-300 font-semibold">99999999999999999999999 HP</span>.
            </p>
          )}

          <div>
            <label className="block text-xs font-medium text-slate-400 mb-1.5">
              Password
            </label>
            <div className="relative">
              <KeyRound className="w-4 h-4 text-slate-500 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
              <input
                type="password"
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value);
                  if (error) setError(null);
                }}
                placeholder={isDevModeActive ? 'Enter deactivation password' : 'Enter password'}
                autoFocus
                className="w-full pl-9 pr-3 py-2.5 rounded-lg bg-[#0b0e16] border border-white/15 focus:border-amber-400 outline-none text-sm text-slate-100 placeholder:text-slate-600"
              />
            </div>
            {error && <p className="text-xs text-rose-400 mt-1.5 font-medium">{error}</p>}
          </div>

          <div className="flex items-center justify-end gap-2 pt-1">
            <button
              type="button"
              onClick={handleClose}
              className="px-4 py-2 rounded-lg border border-white/15 text-xs font-semibold text-slate-300 hover:bg-white/5 cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="submit"
              className={`px-4 py-2 rounded-lg text-xs font-bold cursor-pointer ${
                isDevModeActive
                  ? 'bg-rose-500 hover:bg-rose-400 text-white'
                  : 'bg-amber-500 hover:bg-amber-400 text-slate-950'
              }`}
            >
              {isDevModeActive ? 'Deactivate Dev Mode' : 'Unlock Dev Mode'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
