import React, { useEffect, useRef } from 'react';
import * as THREE from 'three';
import { RoomEnvironment } from 'three/addons/environments/RoomEnvironment.js';
import {
  CombatUiState,
  DIRECTIONS,
  DirectionIndex,
  GridPos,
  LevelDefinition,
  PlayerProgress,
  getActiveDogId,
  getPlayerStats,
} from '../types/game';
import {
  createContactShadowTexture,
  createThemeTexture,
  detectSoftwareWebGL,
} from '../three/proceduralMaterials';
import {
  StickFigureRig,
  createEnemyStickFigure,
  createHeroStickFigure,
} from '../three/stickFigureMesh';
import {
  ArmoredDogRig,
  createArmoredDogRig,
  createMaridaCompanionRig,
} from '../three/armoredDogMesh';

export const CELL_SIZE = 3.2;

interface ThreeViewportProps {
  mode: 'play' | 'forge';
  level: LevelDefinition;
  playerGridPos: GridPos;
  facing: DirectionIndex;
  defeatedTiles: string[];
  collectedGemTiles: string[];
  progress: PlayerProgress;
  combat: CombatUiState;
  dogFetchPos?: GridPos | null;
  dogCallSeq?: number;
  onSwipeSlash?: (deltaX: number) => void;
  onDodgeTap?: (side: -1 | 1) => void;
}

const _camPos = new THREE.Vector3();
const _lookAt = new THREE.Vector3();
const _flashColor = new THREE.Color();

export const ThreeViewport: React.FC<ThreeViewportProps> = ({
  mode,
  level,
  playerGridPos,
  facing,
  defeatedTiles,
  collectedGemTiles,
  progress,
  combat,
  dogFetchPos = null,
  dogCallSeq = 0,
  onSwipeSlash,
  onDodgeTap,
}) => {
  const mountRef = useRef<HTMLDivElement>(null);

  // Store latest reactive props in refs so WebGL scene never tears down on UI updates
  const stateRef = useRef({
    mode,
    level,
    playerGridPos,
    facing,
    defeatedTiles,
    collectedGemTiles,
    progress,
    combat,
    dogFetchPos,
    dogCallSeq,
    onSwipeSlash,
    onDodgeTap,
  });
  stateRef.current = {
    mode,
    level,
    playerGridPos,
    facing,
    defeatedTiles,
    collectedGemTiles,
    progress,
    combat,
    dogFetchPos,
    dogCallSeq,
    onSwipeSlash,
    onDodgeTap,
  };

  // Pointer gesture tracking for real-time combat swipe & dodge taps
  const pointerRef = useRef({ down: false, x: 0, y: 0, swiped: false });

  useEffect(() => {
    const container = mountRef.current;
    if (!container) return;

    const isSoftwareGl = detectSoftwareWebGL();
    const renderer = new THREE.WebGLRenderer({
      antialias: !isSoftwareGl,
      powerPreference: 'high-performance',
    });
    renderer.outputColorSpace = THREE.SRGBColorSpace;
    renderer.toneMapping = THREE.ACESFilmicToneMapping;
    renderer.toneMappingExposure = 1.08;
    renderer.setPixelRatio(isSoftwareGl ? 1 : Math.min(window.devicePixelRatio, 2));
    renderer.shadowMap.enabled = !isSoftwareGl;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;

    const width = container.clientWidth || 800;
    const height = container.clientHeight || 500;
    renderer.setSize(width, height);
    container.innerHTML = '';
    container.appendChild(renderer.domElement);

    const scene = new THREE.Scene();
    const camera = new THREE.PerspectiveCamera(58, width / height, 0.15, 110);

    const pmrem = new THREE.PMREMGenerator(renderer);
    const envTex = pmrem.fromScene(new RoomEnvironment(), 0.04).texture;
    scene.environment = envTex;
    pmrem.dispose();

    // 3-Point Lighting Rig
    const hemiLight = new THREE.HemisphereLight('#b8d4ff', '#1e2430', 0.65);
    scene.add(hemiLight);

    const keyLight = new THREE.DirectionalLight('#fff2dd', 1.45);
    keyLight.position.set(14, 24, 12);
    keyLight.castShadow = !isSoftwareGl;
    keyLight.shadow.mapSize.set(1024, 1024);
    keyLight.shadow.camera.left = -22;
    keyLight.shadow.camera.right = 22;
    keyLight.shadow.camera.top = 22;
    keyLight.shadow.camera.bottom = -22;
    keyLight.shadow.bias = -0.0005;
    keyLight.shadow.normalBias = 0.02;
    scene.add(keyLight);

    const rimLight = new THREE.DirectionalLight('#60a5fa', 0.45);
    rimLight.position.set(-10, 8, -14);
    scene.add(rimLight);

    const shadowTex = createContactShadowTexture();
    const worldGroup = new THREE.Group();
    scene.add(worldGroup);

    let heroRig: StickFigureRig | null = null;
    let dogRig: ArmoredDogRig | null = null;
    let enemyRigs: Record<string, StickFigureRig> = {};
    let gemMeshes: Record<string, THREE.Mesh> = {};
    let portalMesh: THREE.Mesh | null = null;
    let builtSignature = '';
    let builtGearSignature = '';

    // Smooth interpolated transform state
    let curX = stateRef.current.playerGridPos.x * CELL_SIZE;
    let curZ = stateRef.current.playerGridPos.z * CELL_SIZE;
    let curYaw: number = DIRECTIONS[stateRef.current.facing].yaw;
    let walkPhase = 0;
    let dogX = curX;
    let dogZ = curZ;
    let dogYaw = curYaw;
    let dogRunPhase = 0;
    let lastDogCallSeq = stateRef.current.dogCallSeq;
    let dogCallHopTimer = 0;

    const rebuildWorld = () => {
      const { mode: curMode, level: curLevel, progress: curProgress } = stateRef.current;

      // Clear previous world children cleanly
      while (worldGroup.children.length > 0) {
        const child = worldGroup.children.pop()!;
        worldGroup.remove(child);
      }
      enemyRigs = {};
      gemMeshes = {};
      portalMesh = null;
      dogRig = null;

      if (curMode === 'forge') {
        scene.background = new THREE.Color('#0d1018');
        scene.fog = new THREE.FogExp2('#0d1018', 0.03);

        // Forge Stone Pedestal
        const pedTex = createThemeTexture(
          curLevel.theme,
          renderer.capabilities.getMaxAnisotropy(),
          false
        );
        const pedMat = new THREE.MeshStandardMaterial({
          map: pedTex,
          roughness: 0.55,
          metalness: 0.35,
        });
        const pedestal = new THREE.Mesh(new THREE.CylinderGeometry(1.18, 1.36, 0.32, 24), pedMat);
        pedestal.position.y = -0.16;
        pedestal.receiveShadow = true;
        worldGroup.add(pedestal);

        const rimRing = new THREE.Mesh(
          new THREE.TorusGeometry(1.19, 0.035, 10, 32),
          new THREE.MeshStandardMaterial({ color: '#f59e0b', roughness: 0.25, metalness: 0.85 })
        );
        rimRing.rotation.x = Math.PI / 2;
        rimRing.position.y = 0.01;
        worldGroup.add(rimRing);

        heroRig = createHeroStickFigure(curProgress, shadowTex);
        heroRig.root.rotation.y = Math.PI;
        const activeDogId = getActiveDogId(curProgress);
        const equippedDogArmor = getPlayerStats(curProgress).equippedDogArmor;
        if (activeDogId) {
          heroRig.root.position.set(-0.22, 0, 0);
          dogRig =
            activeDogId === 'marida'
              ? createMaridaCompanionRig(shadowTex, equippedDogArmor)
              : createArmoredDogRig(shadowTex, activeDogId === 'cerberous', equippedDogArmor);
          dogRig.root.scale.setScalar(
            activeDogId === 'marida' ? 0.74 : activeDogId === 'cerberous' ? 0.78 : 0.84
          );
          dogRig.root.position.set(0.55, 0, 0.14);
          dogRig.root.rotation.y = Math.PI - 0.18;
          worldGroup.add(dogRig.root);
        }
        worldGroup.add(heroRig.root);
        return;
      }

      // Play Mode: Theme atmosphere + Tall Maze Walls
      scene.background = new THREE.Color(curLevel.theme.skyHex);
      scene.fog = new THREE.FogExp2(curLevel.theme.fogHex, curLevel.theme.fogDensity);
      keyLight.color.set(curLevel.theme.lightHex);

      const maxAniso = renderer.capabilities.getMaxAnisotropy();
      const wallTex = createThemeTexture(curLevel.theme, maxAniso, false);
      wallTex.repeat.set(1, 1.4);
      const floorTex = createThemeTexture(curLevel.theme, maxAniso, true);

      const wallMat = new THREE.MeshStandardMaterial({
        map: wallTex,
        roughness: 0.78,
        metalness: 0.12,
      });
      const floorMat = new THREE.MeshStandardMaterial({
        map: floorTex,
        roughness: 0.88,
        metalness: 0.06,
      });

      const wallHeight = 4.6; // Tall walls blocking line-of-sight over the maze
      const wallGeo = new THREE.BoxGeometry(CELL_SIZE, wallHeight, CELL_SIZE);
      const floorGeo = new THREE.BoxGeometry(CELL_SIZE, 0.3, CELL_SIZE);

      let wallCount = 0;
      let floorCount = 0;
      for (let z = 0; z < curLevel.gridHeight; z++) {
        for (let x = 0; x < curLevel.gridWidth; x++) {
          if (curLevel.cells[z][x] === 'WALL') wallCount++;
          else floorCount++;
        }
      }

      const wallInstanced = new THREE.InstancedMesh(wallGeo, wallMat, Math.max(1, wallCount));
      wallInstanced.castShadow = true;
      wallInstanced.receiveShadow = true;
      const floorInstanced = new THREE.InstancedMesh(floorGeo, floorMat, Math.max(1, floorCount));
      floorInstanced.receiveShadow = true;

      const dummy = new THREE.Object3D();
      let wi = 0;
      let fi = 0;
      for (let z = 0; z < curLevel.gridHeight; z++) {
        for (let x = 0; x < curLevel.gridWidth; x++) {
          const wx = x * CELL_SIZE;
          const wz = z * CELL_SIZE;
          if (curLevel.cells[z][x] === 'WALL') {
            dummy.position.set(wx, wallHeight * 0.5, wz);
            dummy.updateMatrix();
            wallInstanced.setMatrixAt(wi++, dummy.matrix);
          } else {
            dummy.position.set(wx, -0.15, wz);
            dummy.updateMatrix();
            floorInstanced.setMatrixAt(fi++, dummy.matrix);
          }
        }
      }
      wallInstanced.instanceMatrix.needsUpdate = true;
      floorInstanced.instanceMatrix.needsUpdate = true;
      wallInstanced.computeBoundingSphere();
      floorInstanced.computeBoundingSphere();
      worldGroup.add(floorInstanced, wallInstanced);

      // Exit Portal Archway
      const portalGeo = new THREE.OctahedronGeometry(0.55, 0);
      const portalMat = new THREE.MeshStandardMaterial({
        color: '#34d399',
        emissive: '#10b981',
        emissiveIntensity: 0.95,
        roughness: 0.15,
        metalness: 0.6,
      });
      portalMesh = new THREE.Mesh(portalGeo, portalMat);
      portalMesh.position.set(
        curLevel.exitPos.x * CELL_SIZE,
        1.45,
        curLevel.exitPos.z * CELL_SIZE
      );
      worldGroup.add(portalMesh);

      // Gem Pickups (each worth 8 gems, guarded by a shielded enemy)
      const gemGeo = new THREE.OctahedronGeometry(0.36, 0);
      const gemMat = new THREE.MeshStandardMaterial({
        color: '#38bdf8',
        emissive: '#0284c7',
        emissiveIntensity: 0.9,
        roughness: 0.12,
        metalness: 0.78,
      });
      curLevel.gemSpawns.forEach((key) => {
        const [gx, gz] = key.split(',').map(Number);
        const gemMesh = new THREE.Mesh(gemGeo, gemMat);
        gemMesh.position.set(gx * CELL_SIZE, 0.95, gz * CELL_SIZE);
        gemMesh.scale.set(0.85, 1.35, 0.85);
        gemMesh.castShadow = true;
        gemMeshes[key] = gemMesh;
        worldGroup.add(gemMesh);
      });

      // Hero & Enemies
      heroRig = createHeroStickFigure(curProgress, shadowTex);
      curX = stateRef.current.playerGridPos.x * CELL_SIZE;
      curZ = stateRef.current.playerGridPos.z * CELL_SIZE;
      curYaw = DIRECTIONS[stateRef.current.facing].yaw;
      heroRig.root.position.set(curX, 0, curZ);
      heroRig.root.rotation.y = curYaw;
      worldGroup.add(heroRig.root);

      const activeDogId = getActiveDogId(curProgress);
      const equippedDogArmor = getPlayerStats(curProgress).equippedDogArmor;
      if (activeDogId) {
        dogRig =
          activeDogId === 'marida'
            ? createMaridaCompanionRig(shadowTex, equippedDogArmor)
            : createArmoredDogRig(shadowTex, activeDogId === 'cerberous', equippedDogArmor);
        const rightX = Math.cos(curYaw);
        const rightZ = -Math.sin(curYaw);
        const forwardX = -Math.sin(curYaw);
        const forwardZ = -Math.cos(curYaw);
        dogX = curX + rightX * 0.62 - forwardX * 0.35;
        dogZ = curZ + rightZ * 0.62 - forwardZ * 0.35;
        dogYaw = curYaw;
        dogRig.root.position.set(dogX, 0, dogZ);
        dogRig.root.rotation.y = dogYaw;
        worldGroup.add(dogRig.root);
      }

      Object.entries(curLevel.enemySpawns).forEach(([key, enemyDef]) => {
        const [ex, ez] = key.split(',').map(Number);
        const rig = createEnemyStickFigure(enemyDef, shadowTex);
        rig.root.position.set(ex * CELL_SIZE, 0, ez * CELL_SIZE);
        enemyRigs[key] = rig;
        worldGroup.add(rig.root);
      });

      if (!isSoftwareGl) {
        renderer.compile(scene, camera);
      }
    };

    const clock = new THREE.Clock();
    let frameId = 0;
    let disposed = false;

    function afterDraw(cb: () => void) {
      const gl = renderer.getContext() as WebGL2RenderingContext;
      const sync = gl.fenceSync(gl.SYNC_GPU_COMMANDS_COMPLETE, 0);
      gl.flush();
      const poll = () => {
        if (disposed) return;
        const status = sync && gl.getSyncParameter(sync, gl.SYNC_STATUS);
        if (status === gl.UNSIGNALED) {
          frameId = window.setTimeout(poll, 5);
        } else {
          if (sync) gl.deleteSync(sync);
          frameId = window.setTimeout(cb, 80);
        }
      };
      frameId = window.setTimeout(poll, 5);
    }

    const tick = () => {
      if (disposed) return;
      const dt = Math.min(clock.getDelta(), 0.05);
      const elapsed = clock.getElapsedTime();
      const {
        mode: curMode,
        level: curLevel,
        playerGridPos: gridPos,
        facing: curFacing,
        defeatedTiles: defeated,
        collectedGemTiles: collectedGems,
        progress: curProgress,
        combat: curCombat,
        dogFetchPos: curDogFetchPos,
        dogCallSeq: curDogCallSeq,
      } = stateRef.current;

      const shieldSig = Object.values(curLevel.enemySpawns)
        .map((e) => (e.hasShield ? '1' : '0'))
        .join('');
      const sig = `${curMode}:${curLevel.number}:${shieldSig}`;
      const activeDogSig = getActiveDogId(curProgress) ?? 'nodog';
      const weaponSig = Boolean(curProgress.ownsGarlntlets && curProgress.garlntletsEquipped)
        ? 'garlntlets'
        : Boolean(curProgress.ownsKcatana && curProgress.kcatanaEquipped)
          ? 'kcatana'
          : 'base';
      const gearSig = `${curProgress.swordLevel}:${weaponSig}:${curProgress.shieldLevel}:${curProgress.equippedBossGemId ?? 'none'}:${curProgress.equippedArmorId ?? 'base'}:${curProgress.equippedDogArmorId ?? 'base'}:${activeDogSig}`;
      if (sig !== builtSignature || gearSig !== builtGearSignature) {
        builtSignature = sig;
        builtGearSignature = gearSig;
        rebuildWorld();
      }

      if (curMode === 'forge') {
        if (heroRig) {
          heroRig.root.rotation.y = Math.PI + elapsed * 0.65;
          heroRig.bodyGroup.position.y = Math.sin(elapsed * 2.2) * 0.025;
        }
        if (dogRig) {
          dogRig.tailPivot.rotation.y = Math.sin(elapsed * 8.5) * 0.35;
          dogRig.headPivots.forEach((hp, idx) => {
            hp.rotation.x = Math.sin(elapsed * 2.4 + idx * 0.9) * 0.08;
          });
          if (dogRig.leftWingPivot && dogRig.rightWingPivot) {
            const wingFlap = Math.sin(elapsed * 4.5) * 0.24;
            dogRig.leftWingPivot.rotation.z = wingFlap;
            dogRig.rightWingPivot.rotation.z = -wingFlap;
          }
          dogRig.bodyGroup.position.y = Math.sin(elapsed * 2.2 + 0.6) * (dogRig.isMarida ? 0.04 : 0.015);
        }
        _camPos.set(0, 1.55, 3.15);
        _lookAt.set(0, 1.0, 0);
        camera.position.copy(_camPos);
        camera.lookAt(_lookAt);
      } else {
        const targetX = gridPos.x * CELL_SIZE;
        const targetZ = gridPos.z * CELL_SIZE;
        let targetYaw = DIRECTIONS[curFacing].yaw;

        // Shortest angular delta for smooth 90-degree turning
        let yawDiff = targetYaw - curYaw;
        while (yawDiff > Math.PI) yawDiff -= Math.PI * 2;
        while (yawDiff < -Math.PI) yawDiff += Math.PI * 2;
        targetYaw = curYaw + yawDiff;

        const prevX = curX;
        const prevZ = curZ;
        curX = THREE.MathUtils.damp(curX, targetX, 12, dt);
        curZ = THREE.MathUtils.damp(curZ, targetZ, 12, dt);
        curYaw = THREE.MathUtils.damp(curYaw, targetYaw, 14, dt);

        const moveSpeed = Math.hypot(curX - prevX, curZ - prevZ) / Math.max(dt, 0.001);
        if (moveSpeed > 0.25) {
          walkPhase += dt * 12;
        }

        if (heroRig) {
          const dodgeArch =
            curCombat.active && curCombat.dodgeSide !== 0
              ? curCombat.dodgeSide * Math.sin(curCombat.dodgeProgress * Math.PI) * 0.92
              : 0;
          const forwardX = -Math.sin(curYaw);
          const forwardZ = -Math.cos(curYaw);
          const rightX = Math.cos(curYaw);
          const rightZ = -Math.sin(curYaw);

          heroRig.root.position.set(curX + rightX * dodgeArch, 0, curZ + rightZ * dodgeArch);
          heroRig.root.rotation.y = curYaw;
          heroRig.bodyGroup.rotation.z =
            curCombat.dodgeSide !== 0 ? -curCombat.dodgeSide * 0.28 : 0;

          const legAngle = moveSpeed > 0.25 ? Math.sin(walkPhase) * 0.55 : 0;
          heroRig.leftLegPivot.rotation.x = legAngle;
          heroRig.rightLegPivot.rotation.x = -legAngle;

          // Shield pose
          if (curCombat.isBlocking) {
            heroRig.leftArmPivot.rotation.x = THREE.MathUtils.damp(
              heroRig.leftArmPivot.rotation.x,
              -1.15,
              18,
              dt
            );
            heroRig.leftArmPivot.rotation.y = THREE.MathUtils.damp(
              heroRig.leftArmPivot.rotation.y,
              -0.48,
              18,
              dt
            );
          } else {
            heroRig.leftArmPivot.rotation.x = THREE.MathUtils.damp(
              heroRig.leftArmPivot.rotation.x,
              -legAngle * 0.6,
              14,
              dt
            );
            heroRig.leftArmPivot.rotation.y = THREE.MathUtils.damp(
              heroRig.leftArmPivot.rotation.y,
              0,
              14,
              dt
            );
          }

          // Sword slash / Garlntlets punch animation & Mega Attack charge pose
          if (curCombat.slashProgress > 0) {
            const swing = Math.sin(curCombat.slashProgress * Math.PI);
            const arcBoost = curCombat.isMegaSlashing ? 1.25 : 1;
            if (heroRig.isGarlntlets) {
              heroRig.rightArmPivot.rotation.x = -1.78 * swing * arcBoost;
              heroRig.rightArmPivot.rotation.y = curCombat.slashDir * 0.18 * swing;
              if (!curCombat.isBlocking) {
                heroRig.leftArmPivot.rotation.x = -0.78 * swing;
              }
            } else {
              heroRig.rightArmPivot.rotation.x = -1.45 * swing * arcBoost;
              heroRig.rightArmPivot.rotation.y =
                curCombat.slashDir * (-0.85 + curCombat.slashProgress * 1.9);
            }
            if (curCombat.isMegaSlashing) {
              heroRig.weaponMat.emissive.set('#fbbf24');
              heroRig.weaponMat.emissiveIntensity = 1.4;
            }
          } else if (curCombat.megaChargeProgress > 0) {
            heroRig.rightArmPivot.rotation.x = THREE.MathUtils.damp(
              heroRig.rightArmPivot.rotation.x,
              1.18 * curCombat.megaChargeProgress,
              16,
              dt
            );
            heroRig.rightArmPivot.rotation.y = THREE.MathUtils.damp(
              heroRig.rightArmPivot.rotation.y,
              -0.38 * curCombat.megaChargeProgress,
              16,
              dt
            );
            heroRig.weaponMat.emissive.set('#f59e0b');
            heroRig.weaponMat.emissiveIntensity = 0.4 + curCombat.megaChargeProgress * 1.2;
          } else {
            heroRig.rightArmPivot.rotation.x = THREE.MathUtils.damp(
              heroRig.rightArmPivot.rotation.x,
              legAngle * 0.6 - 0.28,
              14,
              dt
            );
            heroRig.rightArmPivot.rotation.y = THREE.MathUtils.damp(
              heroRig.rightArmPivot.rotation.y,
              0,
              14,
              dt
            );
            const isGarlntlets = Boolean(curProgress.ownsGarlntlets && curProgress.garlntletsEquipped);
            const isKcatana = !isGarlntlets && Boolean(curProgress.ownsKcatana && curProgress.kcatanaEquipped);
            const gemHex = isGarlntlets
              ? curProgress.equippedBossGemId
                ? (curProgress.equippedBossGemId === 'venom_fang'
                    ? '#2eeb6b'
                    : curProgress.equippedBossGemId === 'solar_ember'
                      ? '#ff6b1f'
                      : '#52c7ff')
                : '#38bdf8'
              : isKcatana
                ? '#a855f7'
                : curProgress.equippedBossGemId
                  ? (curProgress.equippedBossGemId === 'venom_fang'
                      ? '#2eeb6b'
                      : curProgress.equippedBossGemId === 'solar_ember'
                        ? '#ff6b1f'
                        : '#52c7ff')
                  : '#1e3a5f';
            heroRig.weaponMat.emissive.set(gemHex);
            heroRig.weaponMat.emissiveIntensity = isGarlntlets
              ? 1.05
              : isKcatana
                ? 0.95
                : curProgress.equippedBossGemId
                  ? 0.55
                  : 0.15;
          }

          // Player hit flash & Shadow Armor Shadow Form phase
          const shadowForm = curCombat.shadowFormProgress ?? 0;
          const activeArmor = getPlayerStats(curProgress).equippedArmor;
          if (shadowForm > 0.02) {
            heroRig.bodyMat.transparent = true;
            heroRig.bodyMat.opacity = 0.24;
            heroRig.bodyMat.color.set('#090514');
            heroRig.bodyMat.emissive.set('#7e22ce');
            heroRig.bodyMat.emissiveIntensity = 1.35 * shadowForm;
          } else if (curCombat.playerHitFlash > 0.05) {
            heroRig.bodyMat.transparent = false;
            heroRig.bodyMat.opacity = 1;
            heroRig.bodyMat.color.set(activeArmor ? activeArmor.primaryHex : '#e2e8f0');
            _flashColor.set('#ef4444');
            heroRig.bodyMat.emissive.copy(_flashColor);
            heroRig.bodyMat.emissiveIntensity = curCombat.playerHitFlash * 0.9;
          } else {
            heroRig.bodyMat.transparent = false;
            heroRig.bodyMat.opacity = 1;
            heroRig.bodyMat.color.set(activeArmor ? activeArmor.primaryHex : '#e2e8f0');
            heroRig.bodyMat.emissive.set(activeArmor ? activeArmor.emissiveHex : '#000000');
            heroRig.bodyMat.emissiveIntensity = activeArmor
              ? activeArmor.isImortalArmor
                ? 0.72
                : activeArmor.isShadowArmor
                  ? 0.5
                  : activeArmor.isNaniteArmor
                    ? 0.55
                    : activeArmor.isGodArmor
                      ? 0.65
                      : activeArmor.isFinalArmor
                        ? 0.45
                        : 0.28
              : 0;
          }

          // Over-shoulder maze camera (tall walls block overhead view)
          const camDist = curCombat.active ? 2.55 : 2.15;
          const camHeight = curCombat.active ? 2.1 : 2.3;
          _camPos.set(curX - forwardX * camDist, camHeight, curZ - forwardZ * camDist);
          _lookAt.set(
            curX + forwardX * 2.5,
            curCombat.active ? 1.32 : 1.42,
            curZ + forwardZ * 2.5
          );
          camera.position.lerp(_camPos, 1 - Math.exp(-14 * dt));
          camera.lookAt(_lookAt);

          // Update Armored Dog Companion
          if (dogRig) {
            const forwardX = -Math.sin(curYaw);
            const forwardZ = -Math.cos(curYaw);
            const rightX = Math.cos(curYaw);
            const rightZ = -Math.sin(curYaw);

            let desiredDogX = curX + rightX * 0.62 - forwardX * 0.34;
            let desiredDogZ = curZ + rightZ * 0.62 - forwardZ * 0.34;
            let desiredDogYaw = curYaw;
            let followLambda = 10;

            if (curDogFetchPos) {
              desiredDogX = curDogFetchPos.x * CELL_SIZE;
              desiredDogZ = curDogFetchPos.z * CELL_SIZE;
              const dx = desiredDogX - dogX;
              const dz = desiredDogZ - dogZ;
              if (Math.hypot(dx, dz) > 0.08) {
                desiredDogYaw = Math.atan2(-dx, -dz);
              }
              followLambda = 18;
            } else if (curCombat.active) {
              const biteArch =
                curCombat.dogBiteProgress > 0
                  ? Math.sin(curCombat.dogBiteProgress * Math.PI) * 0.85
                  : 0;
              desiredDogX = curX - rightX * 0.66 + forwardX * (0.28 + biteArch);
              desiredDogZ = curZ - rightZ * 0.66 + forwardZ * (0.28 + biteArch);
              followLambda = 18;
            }

            if (curDogCallSeq !== lastDogCallSeq) {
              lastDogCallSeq = curDogCallSeq;
              dogCallHopTimer = 0.45;
              dogX = desiredDogX;
              dogZ = desiredDogZ;
              dogYaw = desiredDogYaw;
            }
            if (dogCallHopTimer > 0) {
              dogCallHopTimer = Math.max(0, dogCallHopTimer - dt);
            }

            const prevDogX = dogX;
            const prevDogZ = dogZ;
            dogX = THREE.MathUtils.damp(dogX, desiredDogX, followLambda, dt);
            dogZ = THREE.MathUtils.damp(dogZ, desiredDogZ, followLambda, dt);

            let dYawDiff = desiredDogYaw - dogYaw;
            while (dYawDiff > Math.PI) dYawDiff -= Math.PI * 2;
            while (dYawDiff < -Math.PI) dYawDiff += Math.PI * 2;
            dogYaw = THREE.MathUtils.damp(dogYaw, dogYaw + dYawDiff, 14, dt);

            const dogSpeed = Math.hypot(dogX - prevDogX, dogZ - prevDogZ) / Math.max(dt, 0.001);
            if (dogSpeed > 0.2) {
              dogRunPhase += dt * 16;
            }

            dogRig.root.position.set(dogX, 0, dogZ);
            dogRig.root.rotation.y = dogYaw;

            const stride = dogSpeed > 0.2 ? Math.sin(dogRunPhase) * 0.65 : 0;
            dogRig.flLegPivot.rotation.x = stride;
            dogRig.brLegPivot.rotation.x = stride;
            dogRig.frLegPivot.rotation.x = -stride;
            dogRig.blLegPivot.rotation.x = -stride;
            const callHop =
              dogCallHopTimer > 0 ? Math.sin((dogCallHopTimer / 0.45) * Math.PI) * 0.26 : 0;
            const hoverBob = dogRig.isMarida ? 0.1 + Math.sin(elapsed * 3.4) * 0.045 : 0;
            dogRig.bodyGroup.position.y =
              (dogSpeed > 0.2 ? Math.abs(Math.sin(dogRunPhase)) * 0.05 : 0) + callHop + hoverBob;
            dogRig.tailPivot.rotation.y =
              Math.sin(elapsed * (curCombat.active || dogCallHopTimer > 0 ? 14 : 8.5)) * 0.42;
            if (dogRig.leftWingPivot && dogRig.rightWingPivot) {
              const flapRate = curCombat.active ? 7.5 : 4.6;
              const wingAngle = Math.sin(elapsed * flapRate) * (curCombat.active ? 0.34 : 0.24);
              dogRig.leftWingPivot.rotation.z = wingAngle;
              dogRig.rightWingPivot.rotation.z = -wingAngle;
            }

            if (curCombat.active && curCombat.dogBiteProgress > 0) {
              const lunge = Math.sin(curCombat.dogBiteProgress * Math.PI);
              dogRig.headPivots.forEach((hp) => {
                hp.rotation.x = -0.35 * lunge;
              });
              dogRig.armorMat.emissive.set(
                dogRig.isMarida ? '#38bdf8' : dogRig.isCerberous ? '#f97316' : '#fbbf24'
              );
              dogRig.armorMat.emissiveIntensity = Math.max(
                dogRig.baseArmorEmissiveIntensity,
                (dogRig.isMarida || dogRig.isCerberous ? 0.95 : 0.6) * lunge
              );
            } else {
              dogRig.headPivots.forEach((hp, idx) => {
                const sway =
                  dogRig!.isCerberous || dogRig!.isMarida
                    ? Math.sin(elapsed * 2.8 + idx * 1.1) * 0.08
                    : 0;
                hp.rotation.x = THREE.MathUtils.damp(hp.rotation.x, sway, 12, dt);
              });
              dogRig.armorMat.emissive.set(dogRig.baseArmorEmissive);
              dogRig.armorMat.emissiveIntensity = dogRig.baseArmorEmissiveIntensity;
            }
          }
        }

        // Update Enemies & Dragon Bosses
        Object.entries(enemyRigs).forEach(([key, rig]) => {
          const isDefeated = defeated.includes(key);
          rig.root.visible = !isDefeated;
          if (isDefeated) return;

          const [ex, ez] = key.split(',').map(Number);
          const basePosX = ex * CELL_SIZE;
          const basePosZ = ez * CELL_SIZE;
          const isCurrentDuel = curCombat.active && curCombat.tileKey === key;

          if (rig.isCerberous && rig.cerberousRig) {
            const cRig = rig.cerberousRig;
            cRig.tailPivot.rotation.y = Math.sin(elapsed * 9) * 0.34;
            const stride = isCurrentDuel ? Math.sin(elapsed * 10) * 0.28 : Math.sin(elapsed * 3.5) * 0.18;
            cRig.flLegPivot.rotation.x = stride;
            cRig.brLegPivot.rotation.x = stride;
            cRig.frLegPivot.rotation.x = -stride;
            cRig.blLegPivot.rotation.x = -stride;
            cRig.headPivots.forEach((hp, idx) => {
              if (
                isCurrentDuel &&
                (curCombat.aiPhase === 'WINDUP_BLOCKABLE' || curCombat.aiPhase === 'WINDUP_UNBLOCKABLE')
              ) {
                hp.rotation.x = 0.3 * curCombat.telegraphProgress;
              } else if (isCurrentDuel && curCombat.aiPhase === 'STRIKE') {
                hp.rotation.x = -0.45;
              } else {
                hp.rotation.x = Math.sin(elapsed * 3.0 + idx * 1.1) * 0.1;
              }
            });
          } else if (rig.isCelestial) {
            if (rig.haloPivot) {
              rig.haloPivot.rotation.z = elapsed * (isCurrentDuel && curCombat.bossPhase === 2 ? 2.6 : 1.4);
              rig.haloPivot.rotation.y = Math.sin(elapsed * 1.4) * 0.16;
            }
            const wingSpeed = isCurrentDuel && curCombat.bossPhase === 2 ? 6.5 : 3.8;
            const idleFlap = Math.sin(elapsed * wingSpeed) * 0.18;
            if (rig.leftWingPivot && rig.rightWingPivot) {
              if (
                isCurrentDuel &&
                (curCombat.aiPhase === 'WINDUP_BLOCKABLE' ||
                  curCombat.aiPhase === 'WINDUP_UNBLOCKABLE')
              ) {
                const flare = 0.46 * curCombat.telegraphProgress;
                rig.leftWingPivot.rotation.z = -flare;
                rig.rightWingPivot.rotation.z = flare;
              } else if (isCurrentDuel && curCombat.aiPhase === 'STRIKE') {
                rig.leftWingPivot.rotation.z = 0.28;
                rig.rightWingPivot.rotation.z = -0.28;
              } else {
                rig.leftWingPivot.rotation.z = -idleFlap;
                rig.rightWingPivot.rotation.z = idleFlap;
              }
            }
          } else if (rig.isDragon) {
            const wingSpeed = isCurrentDuel && curCombat.bossPhase === 2 ? 7.5 : 4.5;
            const idleFlap = Math.sin(elapsed * wingSpeed) * 0.28;
            if (rig.tailPivot) {
              rig.tailPivot.rotation.y = Math.sin(elapsed * 4.0) * 0.26;
            }
            if (rig.leftWingPivot && rig.rightWingPivot) {
              if (
                isCurrentDuel &&
                (curCombat.aiPhase === 'WINDUP_BLOCKABLE' ||
                  curCombat.aiPhase === 'WINDUP_UNBLOCKABLE')
              ) {
                const flare = 0.55 * curCombat.telegraphProgress;
                rig.leftWingPivot.rotation.z = -flare;
                rig.rightWingPivot.rotation.z = flare;
              } else if (isCurrentDuel && curCombat.aiPhase === 'STRIKE') {
                rig.leftWingPivot.rotation.z = 0.35;
                rig.rightWingPivot.rotation.z = -0.35;
              } else {
                rig.leftWingPivot.rotation.z = -idleFlap;
                rig.rightWingPivot.rotation.z = idleFlap;
              }
            }
            const necks = rig.extraNeckPivots ?? (rig.neckPivot ? [rig.neckPivot] : []);
            const jaws = rig.extraJawPivots ?? (rig.jawPivot ? [rig.jawPivot] : []);
            necks.forEach((np, idx) => {
              const jaw = jaws[idx];
              if (
                isCurrentDuel &&
                (curCombat.aiPhase === 'WINDUP_BLOCKABLE' ||
                  curCombat.aiPhase === 'WINDUP_UNBLOCKABLE')
              ) {
                np.rotation.x = THREE.MathUtils.damp(
                  np.rotation.x,
                  0.38 * curCombat.telegraphProgress,
                  14,
                  dt
                );
                if (jaw) jaw.rotation.x = THREE.MathUtils.damp(jaw.rotation.x, 0.55, 16, dt);
              } else if (isCurrentDuel && curCombat.aiPhase === 'STRIKE') {
                np.rotation.x = THREE.MathUtils.damp(np.rotation.x, -0.45, 22, dt);
                if (jaw) jaw.rotation.x = THREE.MathUtils.damp(jaw.rotation.x, 0.62, 20, dt);
              } else {
                const sway = rig.isHydra ? Math.sin(elapsed * 3.1 + idx * 1.4) * 0.1 : 0;
                np.rotation.x = THREE.MathUtils.damp(np.rotation.x, sway, 10, dt);
                if (jaw) jaw.rotation.x = THREE.MathUtils.damp(jaw.rotation.x, 0.12, 10, dt);
              }
            });
          }

          if (isCurrentDuel) {
            const forwardX = -Math.sin(curYaw);
            const forwardZ = -Math.cos(curYaw);
            const lunge =
              curCombat.aiPhase === 'STRIKE'
                ? -0.52
                : curCombat.aiPhase === 'STAGGERED'
                  ? 0.3
                  : 0;
            rig.root.position.set(
              basePosX + forwardX * (0.95 + lunge),
              0,
              basePosZ + forwardZ * (0.95 + lunge)
            );
            rig.root.rotation.y = curYaw + Math.PI;

            // Shielded enemy guard stance (raised in IDLE/RECOVER, open in WINDUP/STRIKE/STAGGERED)
            if (rig.shieldMesh && !rig.isDragon) {
              const guardUp =
                curCombat.aiPhase === 'IDLE' || curCombat.aiPhase === 'RECOVER';
              rig.leftArmPivot.rotation.x = THREE.MathUtils.damp(
                rig.leftArmPivot.rotation.x,
                guardUp ? -1.15 : -0.2,
                16,
                dt
              );
              rig.leftArmPivot.rotation.y = THREE.MathUtils.damp(
                rig.leftArmPivot.rotation.y,
                guardUp ? -0.45 : 0,
                16,
                dt
              );
            }

            // Telegraph wind-up arm/claw raise & color flash
            if (
              curCombat.aiPhase === 'WINDUP_BLOCKABLE' ||
              curCombat.aiPhase === 'WINDUP_UNBLOCKABLE'
            ) {
              rig.rightArmPivot.rotation.x = 2.15 * curCombat.telegraphProgress;
              const warnHex =
                curCombat.aiPhase === 'WINDUP_UNBLOCKABLE' ? '#ef4444' : '#f59e0b';
              rig.bodyMat.emissive.set(warnHex);
              rig.bodyMat.emissiveIntensity = 0.4 + curCombat.telegraphProgress * 0.75;
              rig.weaponMat.emissive.set(warnHex);
              rig.weaponMat.emissiveIntensity = 0.8;
            } else if (curCombat.aiPhase === 'STRIKE') {
              rig.rightArmPivot.rotation.x = -1.35;
              rig.bodyMat.emissiveIntensity = 0.15;
            } else if (curCombat.enemyHitFlash > 0.05) {
              rig.bodyMat.emissive.set('#ffffff');
              rig.bodyMat.emissiveIntensity = curCombat.enemyHitFlash * 0.9;
            } else {
              rig.rightArmPivot.rotation.x = THREE.MathUtils.damp(
                rig.rightArmPivot.rotation.x,
                -0.25,
                10,
                dt
              );
              rig.bodyMat.emissiveIntensity = curCombat.bossPhase === 2 ? 0.35 : 0;
              if (curCombat.bossPhase === 2) rig.bodyMat.emissive.set('#be123c');
            }
          } else {
            rig.root.position.set(basePosX, Math.sin(elapsed * 2.5) * 0.04, basePosZ);
            rig.root.rotation.y = elapsed * 0.5;
          }
        });

        if (portalMesh) {
          portalMesh.rotation.y = elapsed * 1.4;
          portalMesh.position.y = 1.4 + Math.sin(elapsed * 3) * 0.15;
        }

        Object.entries(gemMeshes).forEach(([key, gemMesh]) => {
          const isCollected = collectedGems.includes(key);
          gemMesh.visible = !isCollected;
          if (!isCollected) {
            gemMesh.rotation.y = elapsed * 1.8;
            gemMesh.position.y = 0.95 + Math.sin(elapsed * 3.4) * 0.14;
          }
        });
      }

      renderer.render(scene, camera);
      if (isSoftwareGl) afterDraw(tick);
      else frameId = requestAnimationFrame(tick);
    };

    tick();

    const ro = new ResizeObserver(() => {
      if (!container || disposed) return;
      const w = container.clientWidth;
      const h = container.clientHeight;
      if (w > 0 && h > 0) {
        camera.aspect = w / h;
        camera.updateProjectionMatrix();
        renderer.setSize(w, h);
      }
    });
    ro.observe(container);

    const handleContextLost = (e: Event) => {
      e.preventDefault();
    };
    renderer.domElement.addEventListener('webglcontextlost', handleContextLost);

    return () => {
      disposed = true;
      cancelAnimationFrame(frameId);
      clearTimeout(frameId);
      ro.disconnect();
      renderer.domElement.removeEventListener('webglcontextlost', handleContextLost);
      envTex.dispose();
      shadowTex.dispose();
      renderer.dispose();
    };
  }, []);

  const handlePointerDown = (e: React.PointerEvent<HTMLDivElement>) => {
    if (stateRef.current.mode !== 'play' || !stateRef.current.combat.active) return;
    pointerRef.current = { down: true, x: e.clientX, y: e.clientY, swiped: false };
  };

  const handlePointerMove = (e: React.PointerEvent<HTMLDivElement>) => {
    const p = pointerRef.current;
    if (!p.down || p.swiped || !stateRef.current.combat.active) return;
    const dx = e.clientX - p.x;
    const dy = e.clientY - p.y;
    if (Math.abs(dx) > 38 || Math.abs(dy) > 38) {
      p.swiped = true;
      stateRef.current.onSwipeSlash?.(dx);
    }
  };

  const handlePointerUp = (e: React.PointerEvent<HTMLDivElement>) => {
    const p = pointerRef.current;
    if (!p.down) return;
    p.down = false;
    if (!p.swiped && stateRef.current.combat.active && mountRef.current) {
      const rect = mountRef.current.getBoundingClientRect();
      const relX = e.clientX - rect.left;
      const side: -1 | 1 = relX < rect.width * 0.5 ? -1 : 1;
      stateRef.current.onDodgeTap?.(side);
    }
  };

  return (
    <div
      ref={mountRef}
      onPointerDown={handlePointerDown}
      onPointerMove={handlePointerMove}
      onPointerUp={handlePointerUp}
      className="w-full h-full select-none touch-none cursor-crosshair"
    />
  );
};
