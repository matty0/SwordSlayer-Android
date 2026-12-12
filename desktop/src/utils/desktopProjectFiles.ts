import JSZip from 'jszip';
import soundtrackUrl from '../Assets/The Sword Slayer.mp3';

const rawModules = import.meta.glob(
  [
    '../../src/**/*',
    '../../electron/**/*',
    '../../index.html',
    '../../package.json',
    '../../package-lock.json',
    '../../README.md',
    '../../tsconfig.json',
    '../../vite.config.ts',
    '!../../src/**/*.mp3',
  ],
  {
    query: '?raw',
    import: 'default',
    eager: true,
  }
) as Record<string, string>;

const desktopProjectFiles = Object.entries(rawModules)
  .map(([filePath, content]) => ({
    path: filePath.replace(/^\.\.\/\.\.\//, ''),
    content,
  }))
  .sort((a, b) => a.path.localeCompare(b.path));

export async function downloadDesktopProjectZip() {
  const zip = new JSZip();
  const root = zip.folder('SwordSlayer-Desktop');
  if (!root) {
    throw new Error('Could not create the desktop project ZIP folder');
  }

  for (const file of desktopProjectFiles) {
    root.file(file.path, file.content);
  }

  const response = await fetch(soundtrackUrl);
  if (!response.ok) {
    throw new Error(`Could not load the desktop soundtrack: ${response.status}`);
  }
  root.file('src/Assets/The Sword Slayer.mp3', await response.blob());

  const blob = await zip.generateAsync({ type: 'blob' });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = 'SwordSlayer-Desktop-Electron.zip';
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  URL.revokeObjectURL(url);
}
