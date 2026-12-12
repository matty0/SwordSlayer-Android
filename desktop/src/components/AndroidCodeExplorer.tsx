import React, { useMemo, useState } from 'react';
import { Check, Copy, Download, FileCode2, Folder } from 'lucide-react';
import {
  ANDROID_PROJECT_FILES,
  AndroidSourceFile,
  downloadAndroidProjectZip,
} from '../utils/androidProjectFiles';

const CATEGORIES: AndroidSourceFile['category'][] = [
  'Gradle & Manifest',
  'data',
  'game/engine',
  'game/combat',
  'game/render',
  'ui',
];

export const AndroidCodeExplorer: React.FC = () => {
  const [selectedCategory, setSelectedCategory] = useState<'ALL' | AndroidSourceFile['category']>('ALL');
  const [selectedPath, setSelectedPath] = useState<string>(
    ANDROID_PROJECT_FILES.find((f) => f.name === 'GameModels.kt')?.path ??
      ANDROID_PROJECT_FILES[0]?.path ??
      ''
  );
  const [copied, setCopied] = useState(false);

  const visibleFiles = useMemo(() => {
    if (selectedCategory === 'ALL') return ANDROID_PROJECT_FILES;
    return ANDROID_PROJECT_FILES.filter((f) => f.category === selectedCategory);
  }, [selectedCategory]);

  const activeFile = useMemo(
    () =>
      ANDROID_PROJECT_FILES.find((f) => f.path === selectedPath) ?? visibleFiles[0] ?? null,
    [selectedPath, visibleFiles]
  );

  const totalLines = useMemo(
    () => ANDROID_PROJECT_FILES.reduce((acc, f) => acc + f.lines, 0),
    []
  );

  const handleCopy = async () => {
    if (!activeFile) return;
    await navigator.clipboard.writeText(activeFile.content);
    setCopied(true);
    setTimeout(() => setCopied(false), 1600);
  };

  return (
    <div className="max-w-7xl mx-auto px-6 py-8">
      <div className="flex flex-wrap items-center justify-between gap-4 pb-6 border-b border-white/10">
        <div>
          <h1 className="text-2xl font-bold text-slate-100">
            Native Android Kotlin Project
          </h1>
          <p className="text-sm text-slate-400 mt-1 tabular-nums">
            {ANDROID_PROJECT_FILES.length} source &amp; Gradle files · {totalLines.toLocaleString()} lines · OpenGL ES 3.0 + Jetpack Compose + DataStore (minSdk 26)
          </p>
        </div>

        <button
          onClick={() => downloadAndroidProjectZip()}
          className="inline-flex items-center gap-2 px-4 py-2 text-sm font-semibold rounded-lg bg-amber-500 text-slate-950 hover:bg-amber-400 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
        >
          <Download className="w-4 h-4" />
          Download Android ZIP
        </button>
      </div>

      {/* Device Testing Instructions */}
      <div className="mt-5 p-4 rounded-xl bg-[#121621] border border-sky-500/30 text-xs text-slate-300 space-y-1.5">
        <div className="font-semibold text-sky-300 text-sm">
          Build &amp; Install on Your Android Device (minSdk 26+)
        </div>
        <p>
          1. Click <span className="text-amber-300 font-semibold">Download Android ZIP</span> and extract <code className="text-slate-100">SwordSlayer-Android-Kotlin.zip</code>.
        </p>
        <p>
          2. Open the folder in <span className="text-slate-100 font-semibold">Android Studio</span>, enable <span className="text-slate-100 font-semibold">USB Debugging</span> on your Android phone, and press <span className="text-slate-100 font-semibold">Run (Shift+F10)</span> — or build a debug APK with <code className="text-amber-300">gradle assembleDebug</code> and install via <code className="text-amber-300">adb install app/build/outputs/apk/debug/app-debug.apk</code>.
        </p>
      </div>

      {/* Package Filter Tabs */}
      <div className="flex flex-wrap items-center gap-1.5 mt-5 p-1 bg-[#121621] border border-white/10 rounded-lg w-fit">
        <button
          onClick={() => setSelectedCategory('ALL')}
          className={`px-3 py-1.5 text-xs font-medium rounded-md transition-colors cursor-pointer whitespace-nowrap ${
            selectedCategory === 'ALL'
              ? 'bg-amber-500 text-slate-950'
              : 'text-slate-300 hover:text-white'
          }`}
        >
          All Packages ({ANDROID_PROJECT_FILES.length})
        </button>
        {CATEGORIES.map((cat) => (
          <button
            key={cat}
            onClick={() => setSelectedCategory(cat)}
            className={`px-3 py-1.5 text-xs font-medium rounded-md transition-colors cursor-pointer whitespace-nowrap ${
              selectedCategory === cat
                ? 'bg-amber-500 text-slate-950'
                : 'text-slate-300 hover:text-white'
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 mt-6">
        {/* File Tree */}
        <aside className="lg:col-span-4 rounded-xl border border-white/10 bg-[#11151f] overflow-hidden">
          <div className="px-4 py-3 border-b border-white/10 text-xs font-semibold text-slate-300 flex items-center gap-2">
            <Folder className="w-4 h-4 text-amber-400" />
            android-project/
          </div>
          <div className="max-h-[620px] overflow-y-auto divide-y divide-white/5">
            {visibleFiles.map((file) => {
              const isSelected = activeFile?.path === file.path;
              return (
                <button
                  key={file.path}
                  onClick={() => setSelectedPath(file.path)}
                  className={`w-full text-left px-4 py-2.5 flex items-center justify-between gap-2 transition-colors cursor-pointer ${
                    isSelected ? 'bg-amber-500/15 text-amber-300' : 'hover:bg-white/5 text-slate-300'
                  }`}
                >
                  <div className="flex items-center gap-2.5 min-w-0">
                    <FileCode2 className="w-4 h-4 shrink-0 text-sky-400" />
                    <div className="min-w-0">
                      <div className="text-xs font-semibold truncate">{file.name}</div>
                      <div className="text-[11px] text-slate-500 truncate">{file.category}</div>
                    </div>
                  </div>
                  <span className="text-[11px] text-slate-500 tabular-nums shrink-0">
                    {file.lines}L
                  </span>
                </button>
              );
            })}
          </div>
        </aside>

        {/* Source Viewer */}
        <section className="lg:col-span-8 rounded-xl border border-white/10 bg-[#0d1018] overflow-hidden flex flex-col">
          {activeFile ? (
            <>
              <div className="px-4 py-3 border-b border-white/10 flex items-center justify-between gap-4 bg-[#121621]">
                <span className="font-mono text-xs text-slate-200 truncate">
                  {activeFile.path}
                </span>
                <button
                  onClick={handleCopy}
                  className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium rounded-md border border-white/10 text-slate-200 hover:bg-white/5 transition-colors cursor-pointer shrink-0"
                >
                  {copied ? (
                    <>
                      <Check className="w-3.5 h-3.5 text-emerald-400" />
                      Copied
                    </>
                  ) : (
                    <>
                      <Copy className="w-3.5 h-3.5" />
                      Copy File
                    </>
                  )}
                </button>
              </div>
              <pre className="p-4 text-xs leading-relaxed font-mono text-slate-200 overflow-auto max-h-[620px] tabular-nums">
                <code>{activeFile.content}</code>
              </pre>
            </>
          ) : (
            <div className="p-8 text-sm text-slate-400">Select a file to inspect source code.</div>
          )}
        </section>
      </div>
    </div>
  );
};
