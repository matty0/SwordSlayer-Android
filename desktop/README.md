# Sword Slayer — Desktop Edition (Windows / macOS / Linux)

A self-contained Electron + Vite + React + Three.js desktop project for **Sword Slayer** (made by hursty studio ju.).

## Requirements
- **Node.js 20+** and **npm**

## Quick Start (Run Desktop Window)
```bash
npm install
npm start
```

## Compile Native Desktop Installers / Executables
Run the build command for your target platform (output goes to `release/`):

- **Current OS:** `npm run dist`
- **Windows (.exe installer & portable):** `npm run dist:win`
- **macOS (.dmg & .zip):** `npm run dist:mac`
- **Linux (.AppImage & .deb):** `npm run dist:linux`

## Browser Dev Mode
```bash
npm run dev
```
