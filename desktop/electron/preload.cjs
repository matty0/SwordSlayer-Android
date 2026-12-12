const { contextBridge } = require('electron');

contextBridge.exposeInMainWorld('swordSlayerDesktop', {
  platform: process.platform,
  isDesktop: true,
});
