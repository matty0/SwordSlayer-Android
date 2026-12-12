import * as THREE from 'three';
import { ThemeConfig } from '../types/game';

export function detectSoftwareWebGL(): boolean {
  if (typeof document === 'undefined') return false;
  const gl = document.createElement('canvas').getContext('webgl2');
  if (!gl) return true;
  const ext = gl.getExtension('WEBGL_debug_renderer_info');
  const param = ext ? ext.UNMASKED_RENDERER_WEBGL : gl.RENDERER;
  const gpu = String(gl.getParameter(param));
  gl.getExtension('WEBGL_lose_context')?.loseContext();
  return /SwiftShader|llvmpipe|softpipe|Software|Basic Render/i.test(gpu);
}

export function createThemeTexture(
  theme: ThemeConfig,
  maxAnisotropy: number,
  isFloor = false
): THREE.CanvasTexture {
  const size = 256;
  const canvas = document.createElement('canvas');
  canvas.width = size;
  canvas.height = size;
  const ctx = canvas.getContext('2d')!;

  const base = isFloor ? theme.floorHex : theme.wallHex;
  const accent = theme.accentHex;

  ctx.fillStyle = base;
  ctx.fillRect(0, 0, size, size);

  if (theme.id === 'SWAMP') {
    // Damp moss & organic bog stone patches
    for (let i = 0; i < 42; i++) {
      const x = (Math.sin(i * 12.9898) * 0.5 + 0.5) * size;
      const y = (Math.cos(i * 78.233) * 0.5 + 0.5) * size;
      const r = 10 + (i % 18);
      ctx.fillStyle = i % 2 === 0 ? accent : 'rgba(10, 20, 14, 0.35)';
      ctx.globalAlpha = 0.28;
      ctx.beginPath();
      ctx.arc(x, y, r, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.globalAlpha = 1;
  } else if (theme.id === 'CASTLE') {
    // Coursed ashlar masonry blocks
    const rows = 4;
    const cols = 4;
    const rowH = size / rows;
    const colW = size / cols;
    ctx.strokeStyle = 'rgba(10, 12, 18, 0.65)';
    ctx.lineWidth = 4;
    for (let r = 0; r < rows; r++) {
      const offset = (r % 2) * (colW * 0.5);
      for (let c = -1; c <= cols; c++) {
        const bx = c * colW + offset;
        const by = r * rowH;
        ctx.fillStyle = (r + c) % 2 === 0 ? 'rgba(255,255,255,0.04)' : 'rgba(0,0,0,0.08)';
        ctx.fillRect(bx + 2, by + 2, colW - 4, rowH - 4);
        ctx.strokeRect(bx, by, colW, rowH);
      }
    }
  } else if (theme.id === 'DESERT') {
    // Wind-carved sandstone strata
    for (let y = 0; y < size; y += 16) {
      ctx.fillStyle = (y / 16) % 2 === 0 ? accent : 'rgba(60, 32, 12, 0.22)';
      ctx.globalAlpha = 0.22;
      ctx.beginPath();
      ctx.moveTo(0, y);
      for (let x = 0; x <= size; x += 32) {
        ctx.lineTo(x, y + Math.sin(x * 0.05 + y) * 5);
      }
      ctx.lineTo(size, y + 14);
      ctx.lineTo(0, y + 14);
      ctx.closePath();
      ctx.fill();
    }
    ctx.globalAlpha = 1;
  } else if (theme.id === 'CITY') {
    // Riveted steel plates & trim
    ctx.strokeStyle = accent;
    ctx.lineWidth = 4;
    ctx.strokeRect(8, 8, size - 16, size - 16);
    ctx.strokeStyle = 'rgba(10, 15, 24, 0.7)';
    ctx.strokeRect(2, 2, size - 4, size - 4);
    ctx.fillStyle = accent;
    const rivets = [20, size - 20];
    for (const rx of rivets) {
      for (const ry of rivets) {
        ctx.beginPath();
        ctx.arc(rx, ry, 4, 0, Math.PI * 2);
        ctx.fill();
      }
    }
  } else {
    // Labyrinth: glowing obsidian rune seams
    ctx.strokeStyle = accent;
    ctx.lineWidth = 3;
    ctx.globalAlpha = 0.75;
    ctx.strokeRect(18, 18, size - 36, size - 36);
    ctx.beginPath();
    ctx.moveTo(size / 2, 18);
    ctx.lineTo(size / 2, size - 18);
    ctx.moveTo(18, size / 2);
    ctx.lineTo(size - 18, size / 2);
    ctx.stroke();
    ctx.globalAlpha = 1;
  }

  const texture = new THREE.CanvasTexture(canvas);
  texture.colorSpace = THREE.SRGBColorSpace;
  texture.wrapS = THREE.RepeatWrapping;
  texture.wrapT = THREE.RepeatWrapping;
  texture.anisotropy = maxAnisotropy;
  return texture;
}

export function createContactShadowTexture(): THREE.CanvasTexture {
  const size = 128;
  const canvas = document.createElement('canvas');
  canvas.width = size;
  canvas.height = size;
  const ctx = canvas.getContext('2d')!;
  const grad = ctx.createRadialGradient(size / 2, size / 2, 4, size / 2, size / 2, size / 2);
  grad.addColorStop(0, 'rgba(0, 0, 0, 0.58)');
  grad.addColorStop(0.55, 'rgba(0, 0, 0, 0.25)');
  grad.addColorStop(1, 'rgba(0, 0, 0, 0)');
  ctx.fillStyle = grad;
  ctx.fillRect(0, 0, size, size);
  const tex = new THREE.CanvasTexture(canvas);
  tex.colorSpace = THREE.SRGBColorSpace;
  return tex;
}
