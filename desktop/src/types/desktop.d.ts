export {};

declare global {
  interface Window {
    swordSlayerDesktop?: {
      platform: string;
      isDesktop: boolean;
    };
  }
}
