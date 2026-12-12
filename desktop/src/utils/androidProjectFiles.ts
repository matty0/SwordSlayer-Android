import JSZip from 'jszip';
import soundtrackUrl from '../Assets/The Sword Slayer.mp3';

export interface AndroidSourceFile {
  path: string;
  name: string;
  category: 'Gradle & Manifest' | 'data' | 'game/engine' | 'game/combat' | 'game/render' | 'ui';
  content: string;
  lines: number;
}

const rawModules = import.meta.glob(['../../android-project/**/*', '!../../android-project/**/*.mp3'], {
  query: '?raw',
  import: 'default',
  eager: true,
}) as Record<string, string>;

function classifyCategory(relPath: string): AndroidSourceFile['category'] {
  if (relPath.includes('/data/')) return 'data';
  if (relPath.includes('/game/engine/')) return 'game/engine';
  if (relPath.includes('/game/combat/')) return 'game/combat';
  if (relPath.includes('/game/render/')) return 'game/render';
  if (relPath.includes('/ui/')) return 'ui';
  return 'Gradle & Manifest';
}

export const ANDROID_PROJECT_FILES: AndroidSourceFile[] = Object.entries(rawModules)
  .map(([fullPath, content]) => {
    const cleanPath = fullPath.replace(/^.*android-project\//, '');
    const parts = cleanPath.split('/');
    return {
      path: cleanPath,
      name: parts[parts.length - 1],
      category: classifyCategory(cleanPath),
      content,
      lines: content.split('\n').length,
    };
  })
  .sort((a, b) => a.path.localeCompare(b.path));

export async function downloadAndroidProjectZip() {
  const zip = new JSZip();
  const root = zip.folder('SwordSlayer-Android');
  if (!root) return;

  for (const file of ANDROID_PROJECT_FILES) {
    root.file(file.path, file.content);
  }

  try {
    const response = await fetch(soundtrackUrl);
    if (response.ok) {
      const audioBlob = await response.blob();
      root.file('app/src/main/res/raw/the_sword_slayer.mp3', audioBlob);
    }
  } catch {
    // Ignore audio fetch errors during ZIP export
  }

  const blob = await zip.generateAsync({ type: 'blob' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = 'SwordSlayer-Android-Kotlin.zip';
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
}
