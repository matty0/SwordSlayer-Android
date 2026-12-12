import * as THREE from 'three';
import { BossGem, EnemyDefinition, PlayerProgress, getPlayerStats } from '../types/game';
import { ArmoredDogRig, createArmoredDogRig } from './armoredDogMesh';

export interface StickFigureRig {
  root: THREE.Group;
  bodyGroup: THREE.Group;
  leftLegPivot: THREE.Group;
  rightLegPivot: THREE.Group;
  leftArmPivot: THREE.Group;
  rightArmPivot: THREE.Group;
  shieldMesh?: THREE.Mesh;
  swordGroup?: THREE.Group;
  bladeMesh?: THREE.Mesh;
  gemMesh?: THREE.Mesh;
  isGarlntlets?: boolean;
  garlntletMats?: THREE.MeshStandardMaterial[];
  isDragon?: boolean;
  isHydra?: boolean;
  isCerberous?: boolean;
  isCelestial?: boolean;
  cerberousRig?: ArmoredDogRig;
  haloPivot?: THREE.Group;
  leftWingPivot?: THREE.Group;
  rightWingPivot?: THREE.Group;
  neckPivot?: THREE.Group;
  jawPivot?: THREE.Group;
  extraNeckPivots?: THREE.Group[];
  extraJawPivots?: THREE.Group[];
  tailPivot?: THREE.Group;
  bodyMat: THREE.MeshStandardMaterial;
  weaponMat: THREE.MeshStandardMaterial;
}

function createKatanaBladeGeometry(): THREE.ExtrudeGeometry {
  const shape = new THREE.Shape();
  shape.moveTo(-0.024, 0);
  shape.lineTo(0.024, 0);
  shape.quadraticCurveTo(0.044, 0.56, 0.052, 0.98);
  shape.lineTo(0.012, 1.18);
  shape.quadraticCurveTo(-0.014, 0.62, -0.024, 0);
  shape.closePath();

  const geo = new THREE.ExtrudeGeometry(shape, {
    steps: 1,
    depth: 0.014,
    bevelEnabled: true,
    bevelThickness: 0.006,
    bevelSize: 0.006,
    bevelSegments: 2,
  });
  geo.translate(0, 0, -0.007);
  geo.computeVertexNormals();
  return geo;
}

function createSwordBladeGeometry(): THREE.ExtrudeGeometry {
  const shape = new THREE.Shape();
  shape.moveTo(-0.042, 0);
  shape.lineTo(0.042, 0);
  shape.lineTo(0.03, 0.68);
  shape.lineTo(0, 0.94);
  shape.lineTo(-0.03, 0.68);
  shape.closePath();

  const geo = new THREE.ExtrudeGeometry(shape, {
    steps: 1,
    depth: 0.018,
    bevelEnabled: true,
    bevelThickness: 0.008,
    bevelSize: 0.008,
    bevelSegments: 2,
  });
  geo.translate(0, 0, -0.009);
  geo.computeVertexNormals();
  return geo;
}

export function createHeroStickFigure(
  progress: PlayerProgress,
  shadowTexture: THREE.Texture
): StickFigureRig {
  const stats = getPlayerStats(progress);
  const gem: BossGem | null = stats.equippedGem;
  const armor = stats.equippedArmor;
  const root = new THREE.Group();

  // Contact shadow disc grounded at y=0.015
  const shadowMat = new THREE.MeshBasicMaterial({
    map: shadowTexture,
    transparent: true,
    depthWrite: false,
    opacity: 0.55,
  });
  const shadowPlane = new THREE.Mesh(new THREE.PlaneGeometry(1.15, 1.15), shadowMat);
  shadowPlane.rotation.x = -Math.PI / 2;
  shadowPlane.position.y = 0.02;
  root.add(shadowPlane);

  const bodyGroup = new THREE.Group();
  root.add(bodyGroup);

  const isWood = armor?.id === 'wood';
  const bodyMat = new THREE.MeshStandardMaterial({
    color: armor ? armor.primaryHex : '#e2e8f0',
    emissive: armor ? armor.emissiveHex : '#000000',
    emissiveIntensity: armor
      ? armor.isImortalArmor
        ? 0.72
        : armor.isShadowArmor
          ? 0.5
          : armor.isNaniteArmor
            ? 0.55
            : armor.isGodArmor
              ? 0.65
              : armor.isFinalArmor
                ? 0.45
                : 0.28
      : 0,
    roughness: isWood
      ? 0.78
      : armor?.isImortalArmor
        ? 0.12
        : armor?.isNaniteArmor
          ? 0.18
          : armor?.isShadowArmor
            ? 0.22
            : armor
              ? 0.28
              : 0.58,
    metalness: isWood
      ? 0.08
      : armor?.isImortalArmor
        ? 0.96
        : armor?.isNaniteArmor
          ? 0.92
          : armor?.isShadowArmor
            ? 0.88
            : armor
              ? 0.8
              : 0.22,
  });
  const jointMat = new THREE.MeshStandardMaterial({
    color: armor ? armor.trimHex : '#94a3b8',
    emissive: armor ? armor.emissiveHex : '#000000',
    emissiveIntensity: armor ? (armor.isImortalArmor ? 0.65 : armor.isShadowArmor ? 0.45 : 0.25) : 0,
    roughness: isWood ? 0.7 : 0.26,
    metalness: isWood ? 0.14 : 0.82,
  });

  // Torso
  const torso = new THREE.Mesh(new THREE.CylinderGeometry(0.085, 0.075, 0.66, 12), bodyMat);
  torso.position.y = 1.12;
  torso.castShadow = true;
  bodyGroup.add(torso);

  // Chest armor plate + shoulder pauldrons
  const chestPlate = new THREE.Mesh(
    new THREE.BoxGeometry(armor ? 0.32 : 0.24, armor ? 0.36 : 0.22, armor ? 0.22 : 0.16),
    armor ? bodyMat : jointMat
  );
  chestPlate.position.set(0, 1.24, 0);
  chestPlate.castShadow = true;
  bodyGroup.add(chestPlate);

  if (armor) {
    for (const side of [-1, 1]) {
      const pauldron = new THREE.Mesh(new THREE.BoxGeometry(0.16, 0.14, 0.2), jointMat);
      pauldron.position.set(side * 0.24, 1.43, 0);
      pauldron.castShadow = true;
      bodyGroup.add(pauldron);
    }
  }

  // Head + Helm / Crown + Glowing Visor
  const head = new THREE.Mesh(new THREE.SphereGeometry(0.155, 16, 12), bodyMat);
  head.position.y = 1.66;
  head.castShadow = true;
  bodyGroup.add(head);

  if (armor) {
    const helmCrest = new THREE.Mesh(new THREE.BoxGeometry(0.28, 0.11, 0.3), jointMat);
    helmCrest.position.set(0, 1.78, 0);
    helmCrest.castShadow = true;
    bodyGroup.add(helmCrest);

    if (
      armor.id === 'dragon_scale' ||
      armor.id === 'athenite' ||
      armor.id === 'god' ||
      armor.id === 'imortal'
    ) {
      const hornGeo = new THREE.ConeGeometry(0.045, 0.22, 6);
      for (const side of [-1, 1]) {
        const horn = new THREE.Mesh(hornGeo, jointMat);
        horn.position.set(side * 0.11, 1.9, 0.02);
        horn.rotation.z = -side * 0.28;
        bodyGroup.add(horn);
      }
    }

    if (armor.id === 'god') {
      const haloMat = new THREE.MeshStandardMaterial({
        color: '#fef08a',
        emissive: '#fbbf24',
        emissiveIntensity: 1.15,
        roughness: 0.15,
        metalness: 0.9,
      });
      const halo = new THREE.Mesh(new THREE.TorusGeometry(0.22, 0.024, 10, 28), haloMat);
      halo.rotation.x = Math.PI / 2;
      halo.position.set(0, 2.04, 0);
      bodyGroup.add(halo);
    }

    if (armor.isImortalArmor) {
      const imortalAuraMat = new THREE.MeshStandardMaterial({
        color: '#e0f2fe',
        emissive: '#38bdf8',
        emissiveIntensity: 1.4,
        roughness: 0.1,
        metalness: 0.95,
      });
      const halo = new THREE.Mesh(new THREE.TorusGeometry(0.25, 0.026, 10, 32), imortalAuraMat);
      halo.rotation.x = Math.PI / 2;
      halo.position.set(0, 2.06, 0);
      bodyGroup.add(halo);

      const chestCore = new THREE.Mesh(new THREE.OctahedronGeometry(0.085, 0), imortalAuraMat);
      chestCore.position.set(0, 1.26, -0.12);
      bodyGroup.add(chestCore);

      for (const side of [-1, 1]) {
        const wingBlade = new THREE.Mesh(new THREE.BoxGeometry(0.06, 0.48, 0.028), imortalAuraMat);
        wingBlade.position.set(side * 0.28, 1.48, 0.22);
        wingBlade.rotation.z = -side * 0.42;
        wingBlade.rotation.x = 0.18;
        bodyGroup.add(wingBlade);
      }
    }

    if (armor.isNaniteArmor) {
      const naniteCoreMat = new THREE.MeshStandardMaterial({
        color: '#2dd4bf',
        emissive: '#14b8a6',
        emissiveIntensity: 1.25,
        roughness: 0.15,
        metalness: 0.85,
      });
      const chestCore = new THREE.Mesh(new THREE.OctahedronGeometry(0.075, 0), naniteCoreMat);
      chestCore.position.set(0, 1.26, -0.11);
      bodyGroup.add(chestCore);

      const nodeGeo = new THREE.OctahedronGeometry(0.048, 0);
      const nodeCoords: Array<[number, number, number]> = [
        [-0.36, 1.62, 0.06],
        [0.36, 1.62, 0.06],
        [0, 1.94, 0.1],
      ];
      for (const [nx, ny, nz] of nodeCoords) {
        const node = new THREE.Mesh(nodeGeo, naniteCoreMat);
        node.position.set(nx, ny, nz);
        bodyGroup.add(node);
      }
    }

    if (armor.isShadowArmor) {
      const shadowAuraMat = new THREE.MeshStandardMaterial({
        color: '#c084fc',
        emissive: '#7e22ce',
        emissiveIntensity: 1.1,
        roughness: 0.25,
        metalness: 0.6,
      });
      const headband = new THREE.Mesh(new THREE.TorusGeometry(0.165, 0.024, 8, 22), shadowAuraMat);
      headband.rotation.x = Math.PI / 2;
      headband.position.set(0, 1.72, 0);
      bodyGroup.add(headband);

      for (const side of [-1, 1]) {
        const scarfTail = new THREE.Mesh(new THREE.BoxGeometry(0.055, 0.34, 0.025), shadowAuraMat);
        scarfTail.position.set(side * 0.07, 1.56, 0.22);
        scarfTail.rotation.x = 0.42;
        scarfTail.rotation.z = side * 0.22;
        bodyGroup.add(scarfTail);

        const shoulderFin = new THREE.Mesh(new THREE.ConeGeometry(0.04, 0.2, 4), shadowAuraMat);
        shoulderFin.position.set(side * 0.29, 1.54, 0.04);
        shoulderFin.rotation.z = -side * 0.45;
        bodyGroup.add(shoulderFin);
      }
    }
  }

  const visorHex =
    armor?.id === 'imortal'
      ? '#e0f2fe'
      : armor?.id === 'shadow'
        ? '#c084fc'
        : armor?.id === 'nanite'
          ? '#2dd4bf'
          : armor?.id === 'god'
            ? '#ffffff'
            : armor?.id === 'athenite'
              ? '#fbbf24'
              : armor?.id === 'dragon_scale'
                ? '#fb923c'
                : '#38bdf8';
  const visorMat = new THREE.MeshStandardMaterial({
    color: visorHex,
    emissive: visorHex,
    emissiveIntensity: 0.85,
    roughness: 0.2,
    metalness: 0.8,
  });
  const visor = new THREE.Mesh(new THREE.BoxGeometry(0.19, 0.055, 0.08), visorMat);
  visor.position.set(0, 1.67, -0.125);
  bodyGroup.add(visor);

  // Legs
  const legGeo = new THREE.CylinderGeometry(
    armor ? 0.062 : 0.052,
    armor ? 0.052 : 0.044,
    0.76,
    10
  );
  const leftLegPivot = new THREE.Group();
  leftLegPivot.position.set(-0.13, 0.78, 0);
  const leftLeg = new THREE.Mesh(legGeo, bodyMat);
  leftLeg.position.y = -0.38;
  leftLeg.castShadow = true;
  leftLegPivot.add(leftLeg);
  bodyGroup.add(leftLegPivot);

  const rightLegPivot = new THREE.Group();
  rightLegPivot.position.set(0.13, 0.78, 0);
  const rightLeg = new THREE.Mesh(legGeo, bodyMat);
  rightLeg.position.y = -0.38;
  rightLeg.castShadow = true;
  rightLegPivot.add(rightLeg);
  bodyGroup.add(rightLegPivot);

  // Left Arm + Kite Shield
  const armGeo = new THREE.CylinderGeometry(0.045, 0.04, 0.54, 10);
  const leftArmPivot = new THREE.Group();
  leftArmPivot.position.set(-0.23, 1.38, 0);
  const leftArm = new THREE.Mesh(armGeo, bodyMat);
  leftArm.position.y = -0.25;
  leftArm.castShadow = true;
  leftArmPivot.add(leftArm);

  const shieldMat = new THREE.MeshStandardMaterial({
    color: armor ? armor.trimHex : '#64748b',
    emissive: armor ? armor.emissiveHex : '#000000',
    emissiveIntensity: armor ? 0.22 : 0,
    roughness: isWood ? 0.72 : 0.26,
    metalness: isWood ? 0.12 : 0.8,
  });
  const shieldScale = Math.min(1.65, 1 + (progress.shieldLevel - 1) * 0.055);
  const shieldMesh = new THREE.Mesh(
    new THREE.BoxGeometry(0.09, 0.56 * shieldScale, 0.42 * shieldScale),
    shieldMat
  );
  shieldMesh.position.set(-0.08, -0.32, -0.14);
  shieldMesh.castShadow = true;
  leftArmPivot.add(shieldMesh);
  bodyGroup.add(leftArmPivot);

  // Right Arm + Sword or Dual Metal Gloves (Garlntlets)
  const rightArmPivot = new THREE.Group();
  rightArmPivot.position.set(0.23, 1.38, 0);
  const rightArm = new THREE.Mesh(armGeo, bodyMat);
  rightArm.position.y = -0.25;
  rightArm.castShadow = true;
  rightArmPivot.add(rightArm);

  const isGarlntlets = stats.garlntletsEquipped;
  let swordGroup: THREE.Group | undefined;
  let bladeMesh: THREE.Mesh | undefined;
  let gemMesh: THREE.Mesh | undefined;
  let weaponMat: THREE.MeshStandardMaterial;
  let garlntletMats: THREE.MeshStandardMaterial[] | undefined;

  if (isGarlntlets) {
    const coreHex = gem ? gem.colorHex : '#38bdf8';
    const steelMat = new THREE.MeshStandardMaterial({
      color: '#cbd5e1',
      emissive: '#0c4a6e',
      emissiveIntensity: 0.35,
      roughness: 0.14,
      metalness: 0.96,
    });
    const darkPlateMat = new THREE.MeshStandardMaterial({
      color: '#475569',
      emissive: '#0284c7',
      emissiveIntensity: 0.25,
      roughness: 0.22,
      metalness: 0.92,
    });
    const glowMat = new THREE.MeshStandardMaterial({
      color: coreHex,
      emissive: coreHex,
      emissiveIntensity: 1.05,
      roughness: 0.12,
      metalness: 0.75,
    });
    weaponMat = glowMat;
    garlntletMats = [glowMat, steelMat];

    const attachGauntlet = (armPivot: THREE.Group, side: -1 | 1) => {
      const gloveGroup = new THREE.Group();
      gloveGroup.position.set(0, -0.44, -0.02);

      // Armored Metal Forearm Cuff
      const cuff = new THREE.Mesh(
        new THREE.CylinderGeometry(0.088, 0.076, 0.22, 12),
        darkPlateMat
      );
      cuff.position.set(0, 0.08, 0);
      cuff.castShadow = true;
      gloveGroup.add(cuff);

      // Heavy Steel Fist Shell
      const fist = new THREE.Mesh(new THREE.BoxGeometry(0.18, 0.2, 0.2), steelMat);
      fist.position.set(0, -0.08, -0.02);
      fist.castShadow = true;
      gloveGroup.add(fist);

      // Knuckle Guard & 3 Metal Spikes
      const knucklePlate = new THREE.Mesh(
        new THREE.BoxGeometry(0.19, 0.085, 0.07),
        darkPlateMat
      );
      knucklePlate.position.set(0, -0.1, -0.11);
      gloveGroup.add(knucklePlate);

      const spikeGeo = new THREE.ConeGeometry(0.024, 0.08, 6);
      for (let s = -1; s <= 1; s++) {
        const spike = new THREE.Mesh(spikeGeo, steelMat);
        spike.position.set(s * 0.052, -0.1, -0.16);
        spike.rotation.x = -Math.PI / 2;
        gloveGroup.add(spike);
      }

      // Glowing Kinetic Core Orb on outer side of glove
      const coreOrb = new THREE.Mesh(new THREE.OctahedronGeometry(0.052, 0), glowMat);
      coreOrb.position.set(side * 0.095, -0.05, -0.02);
      gloveGroup.add(coreOrb);

      armPivot.add(gloveGroup);
    };

    attachGauntlet(leftArmPivot, -1);
    attachGauntlet(rightArmPivot, 1);
  } else {
    swordGroup = new THREE.Group();
    swordGroup.position.set(0, -0.49, -0.05);
    swordGroup.rotation.x = -Math.PI * 0.42;

    const isKcatana = stats.kcatanaEquipped;
    const hiltMat = new THREE.MeshStandardMaterial({
      color: isKcatana ? '#3b0764' : '#473326',
      roughness: 0.72,
      metalness: isKcatana ? 0.35 : 0.1,
    });
    const guardMat = new THREE.MeshStandardMaterial({
      color: isKcatana ? '#fbbf24' : '#d4a644',
      emissive: isKcatana ? '#9333ea' : '#000000',
      emissiveIntensity: isKcatana ? 0.45 : 0,
      roughness: 0.22,
      metalness: 0.9,
    });
    const hilt = new THREE.Mesh(
      new THREE.CylinderGeometry(0.025, 0.025, isKcatana ? 0.24 : 0.18, 8),
      hiltMat
    );
    hilt.position.y = isKcatana ? -0.09 : -0.06;
    swordGroup.add(hilt);

    const guard = isKcatana
      ? new THREE.Mesh(new THREE.CylinderGeometry(0.095, 0.095, 0.024, 16), guardMat)
      : new THREE.Mesh(new THREE.BoxGeometry(0.26, 0.045, 0.065), guardMat);
    guard.position.y = 0.04;
    swordGroup.add(guard);

    const weaponColor = isKcatana ? '#f0abfc' : gem ? gem.colorHex : '#dbeafe';
    const weaponEmissive = isKcatana ? '#a855f7' : gem ? gem.colorHex : '#1e3a5f';
    weaponMat = new THREE.MeshStandardMaterial({
      color: weaponColor,
      emissive: weaponEmissive,
      emissiveIntensity: isKcatana ? 0.95 : gem ? 0.55 : 0.15,
      roughness: 0.14,
      metalness: 0.95,
    });

    bladeMesh = new THREE.Mesh(
      isKcatana ? createKatanaBladeGeometry() : createSwordBladeGeometry(),
      weaponMat
    );
    bladeMesh.position.y = 0.06;
    const bladeLenScale = isKcatana ? Math.max(1.85, stats.swordScaleBonus) : stats.swordScaleBonus;
    bladeMesh.scale.set(isKcatana ? 1.15 : 1.05, bladeLenScale, isKcatana ? 1.15 : 1.05);
    bladeMesh.castShadow = true;
    swordGroup.add(bladeMesh);

    if (gem || isKcatana) {
      const orbColor = isKcatana ? '#38bdf8' : gem!.colorHex;
      const gemMat = new THREE.MeshStandardMaterial({
        color: orbColor,
        emissive: orbColor,
        emissiveIntensity: 1.25,
        roughness: 0.1,
        metalness: 0.4,
      });
      gemMesh = new THREE.Mesh(new THREE.OctahedronGeometry(0.055, 0), gemMat);
      gemMesh.position.set(0, 0.045, 0.045);
      swordGroup.add(gemMesh);
    }

    rightArmPivot.add(swordGroup);
  }
  bodyGroup.add(rightArmPivot);

  return {
    root,
    bodyGroup,
    leftLegPivot,
    rightLegPivot,
    leftArmPivot,
    rightArmPivot,
    shieldMesh,
    swordGroup,
    bladeMesh,
    gemMesh,
    isGarlntlets,
    garlntletMats,
    bodyMat,
    weaponMat,
  };
}

export function createEnemyStickFigure(
  enemy: EnemyDefinition,
  shadowTexture: THREE.Texture
): StickFigureRig {
  if (enemy.visualKind === 'cerberous') {
    const cerberousRig = createArmoredDogRig(shadowTexture, true);
    cerberousRig.bodyGroup.scale.setScalar(enemy.bodyScale * 1.15);
    const dummyLeftLeg = new THREE.Group();
    const dummyRightLeg = new THREE.Group();
    const dummyLeftArm = new THREE.Group();
    const dummyRightArm = new THREE.Group();
    return {
      root: cerberousRig.root,
      bodyGroup: cerberousRig.bodyGroup,
      leftLegPivot: dummyLeftLeg,
      rightLegPivot: dummyRightLeg,
      leftArmPivot: dummyLeftArm,
      rightArmPivot: dummyRightArm,
      isCerberous: true,
      cerberousRig,
      tailPivot: cerberousRig.tailPivot,
      neckPivot: cerberousRig.headPivot,
      bodyMat: cerberousRig.armorMat,
      weaponMat: cerberousRig.trimMat,
    };
  }
  if (enemy.visualKind === 'shendi') {
    return createShendiBossRig(enemy, shadowTexture);
  }
  if (enemy.visualKind === 'hydra') {
    return createHydraBossRig(enemy, shadowTexture);
  }
  if (enemy.isBoss) {
    return createDragonBossRig(enemy, shadowTexture);
  }

  const root = new THREE.Group();

  const shadowMat = new THREE.MeshBasicMaterial({
    map: shadowTexture,
    transparent: true,
    depthWrite: false,
    opacity: 0.55,
  });
  const shadowPlane = new THREE.Mesh(
    new THREE.PlaneGeometry(1.25 * enemy.bodyScale, 1.25 * enemy.bodyScale),
    shadowMat
  );
  shadowPlane.rotation.x = -Math.PI / 2;
  shadowPlane.position.y = 0.02;
  root.add(shadowPlane);

  const bodyGroup = new THREE.Group();
  bodyGroup.scale.setScalar(enemy.bodyScale);
  root.add(bodyGroup);

  const bodyMat = new THREE.MeshStandardMaterial({
    color: enemy.primaryHex,
    roughness: 0.45,
    metalness: 0.42,
  });
  const armorMat = new THREE.MeshStandardMaterial({
    color: '#1e2430',
    roughness: 0.35,
    metalness: 0.78,
  });

  const torso = new THREE.Mesh(new THREE.CylinderGeometry(0.095, 0.085, 0.7, 10), bodyMat);
  torso.position.y = 1.12;
  torso.castShadow = true;
  bodyGroup.add(torso);

  const pauldrons = new THREE.Mesh(new THREE.BoxGeometry(0.46, 0.14, 0.2), armorMat);
  pauldrons.position.y = 1.4;
  pauldrons.castShadow = true;
  bodyGroup.add(pauldrons);

  const head = new THREE.Mesh(new THREE.SphereGeometry(0.17, 14, 10), bodyMat);
  head.position.y = 1.68;
  head.castShadow = true;
  bodyGroup.add(head);

  const legGeo = new THREE.CylinderGeometry(0.058, 0.048, 0.76, 8);
  const leftLegPivot = new THREE.Group();
  leftLegPivot.position.set(-0.15, 0.78, 0);
  const leftLeg = new THREE.Mesh(legGeo, bodyMat);
  leftLeg.position.y = -0.38;
  leftLegPivot.add(leftLeg);
  bodyGroup.add(leftLegPivot);

  const rightLegPivot = new THREE.Group();
  rightLegPivot.position.set(0.15, 0.78, 0);
  const rightLeg = new THREE.Mesh(legGeo, bodyMat);
  rightLeg.position.y = -0.38;
  rightLegPivot.add(rightLeg);
  bodyGroup.add(rightLegPivot);

  const armGeo = new THREE.CylinderGeometry(0.05, 0.044, 0.56, 8);
  const leftArmPivot = new THREE.Group();
  leftArmPivot.position.set(-0.26, 1.4, 0);
  const leftArm = new THREE.Mesh(armGeo, bodyMat);
  leftArm.position.y = -0.26;
  leftArmPivot.add(leftArm);

  let shieldMesh: THREE.Mesh | undefined;
  if (enemy.hasShield) {
    const enemyShieldMat = new THREE.MeshStandardMaterial({
      color: '#94a3b8',
      roughness: 0.25,
      metalness: 0.85,
    });
    shieldMesh = new THREE.Mesh(new THREE.BoxGeometry(0.1, 0.6, 0.44), enemyShieldMat);
    shieldMesh.position.set(-0.08, -0.32, -0.14);
    shieldMesh.castShadow = true;
    leftArmPivot.add(shieldMesh);
  }
  bodyGroup.add(leftArmPivot);

  const rightArmPivot = new THREE.Group();
  rightArmPivot.position.set(0.26, 1.4, 0);
  const rightArm = new THREE.Mesh(armGeo, bodyMat);
  rightArm.position.y = -0.26;
  rightArmPivot.add(rightArm);

  const weaponMat = new THREE.MeshStandardMaterial({
    color: enemy.weaponHex,
    emissive: '#000000',
    emissiveIntensity: 0,
    roughness: 0.2,
    metalness: 0.9,
  });
  const bladeMesh = new THREE.Mesh(createSwordBladeGeometry(), weaponMat);
  bladeMesh.position.set(0, -0.52, -0.05);
  bladeMesh.rotation.x = -Math.PI * 0.4;
  bladeMesh.scale.set(1.25, 1.12, 1.25);
  bladeMesh.castShadow = true;
  rightArmPivot.add(bladeMesh);
  bodyGroup.add(rightArmPivot);

  return {
    root,
    bodyGroup,
    leftLegPivot,
    rightLegPivot,
    leftArmPivot,
    rightArmPivot,
    shieldMesh,
    bladeMesh,
    bodyMat,
    weaponMat,
  };
}

function createDragonWingGeometry(side: -1 | 1): THREE.BufferGeometry {
  const shape = new THREE.Shape();
  shape.moveTo(0, 0);
  shape.lineTo(side * 1.15, 0.36);
  shape.lineTo(side * 1.28, -0.36);
  shape.lineTo(side * 0.65, -0.22);
  shape.lineTo(side * 0.18, -0.44);
  shape.closePath();

  const geo = new THREE.ExtrudeGeometry(shape, {
    steps: 1,
    depth: 0.025,
    bevelEnabled: false,
  });
  geo.rotateX(Math.PI / 2);
  geo.computeVertexNormals();
  return geo;
}

function createDragonBossRig(
  enemy: EnemyDefinition,
  shadowTexture: THREE.Texture
): StickFigureRig {
  const root = new THREE.Group();
  const dragonScale = Math.max(1.06, enemy.bodyScale * 0.84);

  const shadowMat = new THREE.MeshBasicMaterial({
    map: shadowTexture,
    transparent: true,
    depthWrite: false,
    opacity: 0.62,
  });
  const shadowPlane = new THREE.Mesh(
    new THREE.PlaneGeometry(2.1 * dragonScale, 2.1 * dragonScale),
    shadowMat
  );
  shadowPlane.rotation.x = -Math.PI / 2;
  shadowPlane.position.y = 0.02;
  root.add(shadowPlane);

  const bodyGroup = new THREE.Group();
  bodyGroup.scale.setScalar(dragonScale);
  root.add(bodyGroup);

  const bodyMat = new THREE.MeshStandardMaterial({
    color: enemy.primaryHex,
    roughness: 0.48,
    metalness: 0.38,
  });
  const bellyMat = new THREE.MeshStandardMaterial({
    color: '#d8b46a',
    roughness: 0.65,
    metalness: 0.12,
  });
  const weaponMat = new THREE.MeshStandardMaterial({
    color: enemy.weaponHex,
    emissive: enemy.weaponHex,
    emissiveIntensity: 0.4,
    roughness: 0.22,
    metalness: 0.88,
  });
  const wingMembraneMat = new THREE.MeshStandardMaterial({
    color: '#2b1822',
    emissive: enemy.weaponHex,
    emissiveIntensity: 0.14,
    roughness: 0.72,
    metalness: 0.08,
    side: THREE.DoubleSide,
  });
  const eyeMat = new THREE.MeshStandardMaterial({
    color: '#fde047',
    emissive: '#f59e0b',
    emissiveIntensity: 1.4,
    roughness: 0.1,
    metalness: 0.3,
  });

  // 1. Dragon Torso + Armored Belly Keel + Dorsal Spine Ridge
  const torsoGroup = new THREE.Group();
  torsoGroup.position.set(0, 0.96, 0.08);
  torsoGroup.rotation.x = -0.35;
  bodyGroup.add(torsoGroup);

  const chestMesh = new THREE.Mesh(new THREE.CylinderGeometry(0.28, 0.24, 1.05, 10), bodyMat);
  chestMesh.rotation.x = Math.PI / 2;
  chestMesh.castShadow = true;
  torsoGroup.add(chestMesh);

  const bellyMesh = new THREE.Mesh(new THREE.BoxGeometry(0.38, 0.14, 0.92), bellyMat);
  bellyMesh.position.set(0, -0.2, 0);
  torsoGroup.add(bellyMesh);

  const spineGeo = new THREE.ConeGeometry(0.06, 0.24, 6);
  for (let i = -1; i <= 1; i++) {
    const spike = new THREE.Mesh(spineGeo, weaponMat);
    spike.position.set(0, 0.32, i * 0.28);
    spike.rotation.x = -0.25;
    torsoGroup.add(spike);
  }

  // 2. Hind Legs & Talons
  const hindGeo = new THREE.CylinderGeometry(0.11, 0.08, 0.72, 8);
  const leftLegPivot = new THREE.Group();
  leftLegPivot.position.set(-0.3, 0.74, 0.34);
  const leftLeg = new THREE.Mesh(hindGeo, bodyMat);
  leftLeg.position.y = -0.34;
  leftLeg.castShadow = true;
  leftLegPivot.add(leftLeg);
  bodyGroup.add(leftLegPivot);

  const rightLegPivot = new THREE.Group();
  rightLegPivot.position.set(0.3, 0.74, 0.34);
  const rightLeg = new THREE.Mesh(hindGeo, bodyMat);
  rightLeg.position.y = -0.34;
  rightLeg.castShadow = true;
  rightLegPivot.add(rightLeg);
  bodyGroup.add(rightLegPivot);

  // 3. Foreclaws (Right claw performs strike slash / wind-up raise)
  const foreGeo = new THREE.CylinderGeometry(0.075, 0.055, 0.62, 8);
  const clawTipGeo = new THREE.ConeGeometry(0.04, 0.22, 6);

  const leftArmPivot = new THREE.Group();
  leftArmPivot.position.set(-0.34, 0.98, -0.26);
  const leftArm = new THREE.Mesh(foreGeo, bodyMat);
  leftArm.position.y = -0.28;
  leftArmPivot.add(leftArm);
  const leftClaw = new THREE.Mesh(clawTipGeo, weaponMat);
  leftClaw.position.set(0, -0.62, -0.06);
  leftClaw.rotation.x = -Math.PI * 0.45;
  leftArmPivot.add(leftClaw);
  bodyGroup.add(leftArmPivot);

  const rightArmPivot = new THREE.Group();
  rightArmPivot.position.set(0.34, 0.98, -0.26);
  const rightArm = new THREE.Mesh(foreGeo, bodyMat);
  rightArm.position.y = -0.28;
  rightArmPivot.add(rightArm);
  const bladeMesh = new THREE.Mesh(clawTipGeo, weaponMat);
  bladeMesh.position.set(0, -0.62, -0.06);
  bladeMesh.rotation.x = -Math.PI * 0.45;
  bladeMesh.scale.set(1.2, 1.35, 1.2);
  rightArmPivot.add(bladeMesh);
  bodyGroup.add(rightArmPivot);

  // 4. Sinuous Neck + Sculpted Dragon Skull, Tapered Snout, Articulated Jaw, Eyes & Horns
  const neckPivot = new THREE.Group();
  neckPivot.position.set(0, 1.2, -0.32);
  bodyGroup.add(neckPivot);

  const neckMesh = new THREE.Mesh(new THREE.CylinderGeometry(0.12, 0.17, 0.62, 10), bodyMat);
  neckMesh.position.set(0, 0.28, -0.1);
  neckMesh.rotation.x = 0.42;
  neckMesh.castShadow = true;
  neckPivot.add(neckMesh);

  const headGroup = new THREE.Group();
  headGroup.position.set(0, 0.56, -0.24);
  neckPivot.add(headGroup);

  const skull = new THREE.Mesh(new THREE.BoxGeometry(0.32, 0.24, 0.38), bodyMat);
  skull.castShadow = true;
  headGroup.add(skull);

  const snout = new THREE.Mesh(new THREE.ConeGeometry(0.15, 0.42, 6), bodyMat);
  snout.position.set(0, 0.01, -0.34);
  snout.rotation.x = -Math.PI / 2;
  snout.castShadow = true;
  headGroup.add(snout);

  const jawPivot = new THREE.Group();
  jawPivot.position.set(0, -0.09, -0.1);
  const lowerJaw = new THREE.Mesh(new THREE.BoxGeometry(0.2, 0.08, 0.34), bellyMat);
  lowerJaw.position.set(0, 0, -0.16);
  jawPivot.add(lowerJaw);
  headGroup.add(jawPivot);

  const eyeGeo = new THREE.SphereGeometry(0.042, 8, 8);
  const leftEye = new THREE.Mesh(eyeGeo, eyeMat);
  leftEye.position.set(-0.14, 0.06, -0.14);
  const rightEye = new THREE.Mesh(eyeGeo, eyeMat);
  rightEye.position.set(0.14, 0.06, -0.14);
  headGroup.add(leftEye, rightEye);

  const hornGeo = new THREE.ConeGeometry(0.055, 0.46, 8);
  const leftHorn = new THREE.Mesh(hornGeo, weaponMat);
  leftHorn.position.set(-0.13, 0.18, 0.14);
  leftHorn.rotation.set(-0.82, 0, 0.28);
  const rightHorn = new THREE.Mesh(hornGeo, weaponMat);
  rightHorn.position.set(0.13, 0.18, 0.14);
  rightHorn.rotation.set(-0.82, 0, -0.28);
  headGroup.add(leftHorn, rightHorn);

  // 5. Left & Right Articulated Bat Wings
  const wingStrutGeo = new THREE.CylinderGeometry(0.04, 0.03, 1.15, 8);

  const leftWingPivot = new THREE.Group();
  leftWingPivot.position.set(-0.22, 1.24, 0.04);
  const leftStrut = new THREE.Mesh(wingStrutGeo, bodyMat);
  leftStrut.position.set(-0.52, 0.18, 0.02);
  leftStrut.rotation.z = 1.22;
  leftWingPivot.add(leftStrut);
  const leftMembrane = new THREE.Mesh(createDragonWingGeometry(-1), wingMembraneMat);
  leftMembrane.castShadow = true;
  leftWingPivot.add(leftMembrane);
  bodyGroup.add(leftWingPivot);

  const rightWingPivot = new THREE.Group();
  rightWingPivot.position.set(0.22, 1.24, 0.04);
  const rightStrut = new THREE.Mesh(wingStrutGeo, bodyMat);
  rightStrut.position.set(0.52, 0.18, 0.02);
  rightStrut.rotation.z = -1.22;
  rightWingPivot.add(rightStrut);
  const rightMembrane = new THREE.Mesh(createDragonWingGeometry(1), wingMembraneMat);
  rightMembrane.castShadow = true;
  rightWingPivot.add(rightMembrane);
  bodyGroup.add(rightWingPivot);

  // 6. Segmented Dragon Tail + Spade Tip
  const tailPivot = new THREE.Group();
  tailPivot.position.set(0, 0.82, 0.52);
  const tailMesh = new THREE.Mesh(new THREE.CylinderGeometry(0.12, 0.05, 0.85, 8), bodyMat);
  tailMesh.position.set(0, -0.06, 0.4);
  tailMesh.rotation.x = Math.PI / 2 - 0.15;
  tailPivot.add(tailMesh);
  const tailTip = new THREE.Mesh(createSwordBladeGeometry(), weaponMat);
  tailTip.position.set(0, -0.1, 0.78);
  tailTip.rotation.x = Math.PI / 2;
  tailTip.scale.set(1.2, 0.42, 1.2);
  tailPivot.add(tailTip);
  bodyGroup.add(tailPivot);

  return {
    root,
    bodyGroup,
    leftLegPivot,
    rightLegPivot,
    leftArmPivot,
    rightArmPivot,
    bladeMesh,
    isDragon: true,
    leftWingPivot,
    rightWingPivot,
    neckPivot,
    jawPivot,
    tailPivot,
    bodyMat,
    weaponMat,
  };
}

function createHydraBossRig(
  enemy: EnemyDefinition,
  shadowTexture: THREE.Texture
): StickFigureRig {
  const root = new THREE.Group();
  const hydraScale = Math.max(1.18, enemy.bodyScale * 0.85);

  const shadowMat = new THREE.MeshBasicMaterial({
    map: shadowTexture,
    transparent: true,
    depthWrite: false,
    opacity: 0.68,
  });
  const shadowPlane = new THREE.Mesh(
    new THREE.PlaneGeometry(2.4 * hydraScale, 2.4 * hydraScale),
    shadowMat
  );
  shadowPlane.rotation.x = -Math.PI / 2;
  shadowPlane.position.y = 0.02;
  root.add(shadowPlane);

  const bodyGroup = new THREE.Group();
  bodyGroup.scale.setScalar(hydraScale);
  root.add(bodyGroup);

  const bodyMat = new THREE.MeshStandardMaterial({
    color: '#1e3a8a',
    emissive: '#1d4ed8',
    emissiveIntensity: 0.25,
    roughness: 0.36,
    metalness: 0.55,
  });
  const bellyMat = new THREE.MeshStandardMaterial({
    color: '#67e8f9',
    emissive: '#0284c7',
    emissiveIntensity: 0.35,
    roughness: 0.4,
    metalness: 0.25,
  });
  const weaponMat = new THREE.MeshStandardMaterial({
    color: '#7dd3fc',
    emissive: '#38bdf8',
    emissiveIntensity: 1.05,
    roughness: 0.16,
    metalness: 0.85,
  });
  const wingMembraneMat = new THREE.MeshStandardMaterial({
    color: '#1e1b4b',
    emissive: '#6366f1',
    emissiveIntensity: 0.35,
    roughness: 0.6,
    metalness: 0.18,
    side: THREE.DoubleSide,
  });
  const eyeMat = new THREE.MeshStandardMaterial({
    color: '#e0f2fe',
    emissive: '#38bdf8',
    emissiveIntensity: 1.6,
    roughness: 0.1,
    metalness: 0.2,
  });

  // 1. Armored Hydra Torso & Lightning Dorsal Spires
  const torsoGroup = new THREE.Group();
  torsoGroup.position.set(0, 0.96, 0.08);
  torsoGroup.rotation.x = -0.32;
  bodyGroup.add(torsoGroup);

  const chestMesh = new THREE.Mesh(new THREE.CylinderGeometry(0.32, 0.27, 1.12, 12), bodyMat);
  chestMesh.rotation.x = Math.PI / 2;
  chestMesh.castShadow = true;
  torsoGroup.add(chestMesh);

  const bellyMesh = new THREE.Mesh(new THREE.BoxGeometry(0.42, 0.16, 0.96), bellyMat);
  bellyMesh.position.set(0, -0.22, 0);
  torsoGroup.add(bellyMesh);

  const spineGeo = new THREE.ConeGeometry(0.065, 0.30, 5);
  for (let i = -1; i <= 1; i++) {
    const spike = new THREE.Mesh(spineGeo, weaponMat);
    spike.position.set(0, 0.36, i * 0.30);
    spike.rotation.x = -0.28;
    torsoGroup.add(spike);
  }

  // 2. Hind Legs
  const hindGeo = new THREE.CylinderGeometry(0.12, 0.09, 0.74, 8);
  const leftLegPivot = new THREE.Group();
  leftLegPivot.position.set(-0.34, 0.74, 0.34);
  const leftLeg = new THREE.Mesh(hindGeo, bodyMat);
  leftLeg.position.y = -0.34;
  leftLegPivot.add(leftLeg);
  bodyGroup.add(leftLegPivot);

  const rightLegPivot = new THREE.Group();
  rightLegPivot.position.set(0.34, 0.74, 0.34);
  const rightLeg = new THREE.Mesh(hindGeo, bodyMat);
  rightLeg.position.y = -0.34;
  rightLegPivot.add(rightLeg);
  bodyGroup.add(rightLegPivot);

  // 3. Storm Foreclaws
  const foreGeo = new THREE.CylinderGeometry(0.08, 0.06, 0.62, 8);
  const clawTipGeo = new THREE.ConeGeometry(0.045, 0.24, 6);

  const leftArmPivot = new THREE.Group();
  leftArmPivot.position.set(-0.36, 0.98, -0.26);
  const leftArm = new THREE.Mesh(foreGeo, bodyMat);
  leftArm.position.y = -0.28;
  leftArmPivot.add(leftArm);
  const leftClaw = new THREE.Mesh(clawTipGeo, weaponMat);
  leftClaw.position.set(0, -0.62, -0.06);
  leftClaw.rotation.x = -Math.PI * 0.45;
  leftArmPivot.add(leftClaw);
  bodyGroup.add(leftArmPivot);

  const rightArmPivot = new THREE.Group();
  rightArmPivot.position.set(0.36, 0.98, -0.26);
  const rightArm = new THREE.Mesh(foreGeo, bodyMat);
  rightArm.position.y = -0.28;
  rightArmPivot.add(rightArm);
  const bladeMesh = new THREE.Mesh(clawTipGeo, weaponMat);
  bladeMesh.position.set(0, -0.62, -0.06);
  bladeMesh.rotation.x = -Math.PI * 0.45;
  bladeMesh.scale.set(1.25, 1.4, 1.25);
  rightArmPivot.add(bladeMesh);
  bodyGroup.add(rightArmPivot);

  // 4. Three Sinuous Lightning Hydra Necks + Horned Skulls + Articulated Jaws
  const buildHydraHead = (offsetX: number, offsetY: number, yawSpread: number, lengthBoost: number) => {
    const neckPivot = new THREE.Group();
    neckPivot.position.set(offsetX, offsetY, -0.32);
    neckPivot.rotation.y = yawSpread;
    bodyGroup.add(neckPivot);

    const neckMesh = new THREE.Mesh(
      new THREE.CylinderGeometry(0.10, 0.14, 0.62 * lengthBoost, 10),
      bodyMat
    );
    neckMesh.position.set(0, 0.28 * lengthBoost, -0.10);
    neckMesh.rotation.x = 0.38;
    neckMesh.castShadow = true;
    neckPivot.add(neckMesh);

    const headGroup = new THREE.Group();
    headGroup.position.set(0, 0.56 * lengthBoost, -0.24);
    neckPivot.add(headGroup);

    const skull = new THREE.Mesh(new THREE.BoxGeometry(0.28, 0.21, 0.34), bodyMat);
    skull.castShadow = true;
    headGroup.add(skull);

    const snout = new THREE.Mesh(new THREE.ConeGeometry(0.13, 0.38, 6), bodyMat);
    snout.position.set(0, 0.01, -0.31);
    snout.rotation.x = -Math.PI / 2;
    headGroup.add(snout);

    const jawPivot = new THREE.Group();
    jawPivot.position.set(0, -0.08, -0.09);
    const lowerJaw = new THREE.Mesh(new THREE.BoxGeometry(0.18, 0.07, 0.30), bellyMat);
    lowerJaw.position.set(0, 0, -0.14);
    jawPivot.add(lowerJaw);
    headGroup.add(jawPivot);

    const eyeGeo = new THREE.SphereGeometry(0.038, 8, 8);
    const leftEye = new THREE.Mesh(eyeGeo, eyeMat);
    leftEye.position.set(-0.12, 0.05, -0.12);
    const rightEye = new THREE.Mesh(eyeGeo, eyeMat);
    rightEye.position.set(0.12, 0.05, -0.12);
    headGroup.add(leftEye, rightEye);

    const hornGeo = new THREE.ConeGeometry(0.048, 0.42, 6);
    const leftHorn = new THREE.Mesh(hornGeo, weaponMat);
    leftHorn.position.set(-0.11, 0.16, 0.12);
    leftHorn.rotation.set(-0.78, 0, 0.30);
    const rightHorn = new THREE.Mesh(hornGeo, weaponMat);
    rightHorn.position.set(0.11, 0.16, 0.12);
    rightHorn.rotation.set(-0.78, 0, -0.30);
    headGroup.add(leftHorn, rightHorn);

    return { neckPivot, jawPivot };
  };

  const leftHead = buildHydraHead(-0.30, 1.18, 0.34, 0.94);
  const centerHead = buildHydraHead(0, 1.28, 0, 1.12);
  const rightHead = buildHydraHead(0.30, 1.18, -0.34, 0.94);

  // 5. Lightning Storm Wings
  const wingStrutGeo = new THREE.CylinderGeometry(0.04, 0.03, 1.2, 8);
  const leftWingPivot = new THREE.Group();
  leftWingPivot.position.set(-0.24, 1.24, 0.04);
  const leftStrut = new THREE.Mesh(wingStrutGeo, weaponMat);
  leftStrut.position.set(-0.54, 0.18, 0.02);
  leftStrut.rotation.z = 1.22;
  leftWingPivot.add(leftStrut);
  const leftMembrane = new THREE.Mesh(createDragonWingGeometry(-1), wingMembraneMat);
  leftWingPivot.add(leftMembrane);
  bodyGroup.add(leftWingPivot);

  const rightWingPivot = new THREE.Group();
  rightWingPivot.position.set(0.24, 1.24, 0.04);
  const rightStrut = new THREE.Mesh(wingStrutGeo, weaponMat);
  rightStrut.position.set(0.54, 0.18, 0.02);
  rightStrut.rotation.z = -1.22;
  rightWingPivot.add(rightStrut);
  const rightMembrane = new THREE.Mesh(createDragonWingGeometry(1), wingMembraneMat);
  rightWingPivot.add(rightMembrane);
  bodyGroup.add(rightWingPivot);

  // 6. Lightning Tail
  const tailPivot = new THREE.Group();
  tailPivot.position.set(0, 0.82, 0.54);
  const tailMesh = new THREE.Mesh(new THREE.CylinderGeometry(0.13, 0.05, 0.92, 8), bodyMat);
  tailMesh.position.set(0, -0.06, 0.42);
  tailMesh.rotation.x = Math.PI / 2 - 0.15;
  tailPivot.add(tailMesh);
  const tailTip = new THREE.Mesh(createSwordBladeGeometry(), weaponMat);
  tailTip.position.set(0, -0.1, 0.84);
  tailTip.rotation.x = Math.PI / 2;
  tailTip.scale.set(1.3, 0.46, 1.3);
  tailPivot.add(tailTip);
  bodyGroup.add(tailPivot);

  return {
    root,
    bodyGroup,
    leftLegPivot,
    rightLegPivot,
    leftArmPivot,
    rightArmPivot,
    bladeMesh,
    isDragon: true,
    isHydra: true,
    leftWingPivot,
    rightWingPivot,
    neckPivot: centerHead.neckPivot,
    jawPivot: centerHead.jawPivot,
    extraNeckPivots: [leftHead.neckPivot, centerHead.neckPivot, rightHead.neckPivot],
    extraJawPivots: [leftHead.jawPivot, centerHead.jawPivot, rightHead.jawPivot],
    tailPivot,
    bodyMat,
    weaponMat,
  };
}

function createShendiBossRig(
  enemy: EnemyDefinition,
  shadowTexture: THREE.Texture
): StickFigureRig {
  const root = new THREE.Group();
  const bossScale = Math.max(1.22, enemy.bodyScale * 0.86);

  const shadowMat = new THREE.MeshBasicMaterial({
    map: shadowTexture,
    transparent: true,
    depthWrite: false,
    opacity: 0.66,
  });
  const shadowPlane = new THREE.Mesh(
    new THREE.PlaneGeometry(2.1 * bossScale, 2.1 * bossScale),
    shadowMat
  );
  shadowPlane.rotation.x = -Math.PI / 2;
  shadowPlane.position.y = 0.02;
  root.add(shadowPlane);

  const bodyGroup = new THREE.Group();
  bodyGroup.scale.setScalar(bossScale);
  root.add(bodyGroup);

  const bodyMat = new THREE.MeshStandardMaterial({
    color: '#fffbeb',
    emissive: '#b45309',
    emissiveIntensity: 0.28,
    roughness: 0.24,
    metalness: 0.78,
  });
  const goldMat = new THREE.MeshStandardMaterial({
    color: '#fbbf24',
    emissive: '#d97706',
    emissiveIntensity: 0.45,
    roughness: 0.18,
    metalness: 0.92,
  });
  const weaponMat = new THREE.MeshStandardMaterial({
    color: '#fef08a',
    emissive: '#f59e0b',
    emissiveIntensity: 1.1,
    roughness: 0.14,
    metalness: 0.9,
  });
  const visorMat = new THREE.MeshStandardMaterial({
    color: '#e0f2fe',
    emissive: '#38bdf8',
    emissiveIntensity: 1.5,
    roughness: 0.1,
    metalness: 0.3,
  });

  // 1. Armored Celestial Torso, Chest Core & Tassets
  const torso = new THREE.Mesh(new THREE.CylinderGeometry(0.15, 0.11, 0.78, 12), bodyMat);
  torso.position.y = 1.18;
  torso.castShadow = true;
  bodyGroup.add(torso);

  const chestPlate = new THREE.Mesh(new THREE.BoxGeometry(0.46, 0.42, 0.28), goldMat);
  chestPlate.position.set(0, 1.32, 0);
  chestPlate.castShadow = true;
  bodyGroup.add(chestPlate);

  const chestOrb = new THREE.Mesh(new THREE.OctahedronGeometry(0.095, 0), visorMat);
  chestOrb.position.set(0, 1.33, -0.15);
  bodyGroup.add(chestOrb);

  const belt = new THREE.Mesh(new THREE.BoxGeometry(0.38, 0.12, 0.26), goldMat);
  belt.position.set(0, 0.88, 0);
  bodyGroup.add(belt);

  for (const side of [-1, 1]) {
    const tasset = new THREE.Mesh(new THREE.BoxGeometry(0.15, 0.34, 0.22), bodyMat);
    tasset.position.set(side * 0.2, 0.68, 0);
    tasset.rotation.z = side * 0.12;
    bodyGroup.add(tasset);

    const pauldron = new THREE.Mesh(new THREE.BoxGeometry(0.22, 0.18, 0.26), goldMat);
    pauldron.position.set(side * 0.32, 1.54, 0);
    pauldron.rotation.z = -side * 0.16;
    pauldron.castShadow = true;
    bodyGroup.add(pauldron);

    const pauldronSpike = new THREE.Mesh(new THREE.ConeGeometry(0.05, 0.24, 6), weaponMat);
    pauldronSpike.position.set(side * 0.38, 1.7, 0);
    pauldronSpike.rotation.z = -side * 0.26;
    bodyGroup.add(pauldronSpike);
  }

  // 2. Crowned Celestial Helm + Glowing Visor + Floating Solar Halo Ring
  const head = new THREE.Mesh(new THREE.SphereGeometry(0.19, 16, 12), bodyMat);
  head.position.y = 1.8;
  head.castShadow = true;
  bodyGroup.add(head);

  const helmCrest = new THREE.Mesh(new THREE.BoxGeometry(0.26, 0.14, 0.32), goldMat);
  helmCrest.position.set(0, 1.96, 0);
  bodyGroup.add(helmCrest);

  for (const side of [-1, 1]) {
    const crownHorn = new THREE.Mesh(new THREE.ConeGeometry(0.055, 0.34, 6), weaponMat);
    crownHorn.position.set(side * 0.13, 2.08, 0.02);
    crownHorn.rotation.z = -side * 0.28;
    bodyGroup.add(crownHorn);
  }

  const visor = new THREE.Mesh(new THREE.BoxGeometry(0.23, 0.065, 0.09), visorMat);
  visor.position.set(0, 1.81, -0.155);
  bodyGroup.add(visor);

  const haloPivot = new THREE.Group();
  haloPivot.position.set(0, 1.92, 0.22);
  const outerHalo = new THREE.Mesh(new THREE.TorusGeometry(0.56, 0.036, 10, 32), weaponMat);
  haloPivot.add(outerHalo);
  const innerHalo = new THREE.Mesh(new THREE.TorusGeometry(0.4, 0.024, 8, 28), goldMat);
  haloPivot.add(innerHalo);
  const starGeo = new THREE.OctahedronGeometry(0.068, 0);
  for (let i = 0; i < 6; i++) {
    const angle = (i / 6) * Math.PI * 2;
    const star = new THREE.Mesh(starGeo, visorMat);
    star.position.set(Math.cos(angle) * 0.56, Math.sin(angle) * 0.56, 0);
    haloPivot.add(star);
  }
  bodyGroup.add(haloPivot);

  // 3. Radiant Celestial Wing-Blades
  const buildWing = (side: -1 | 1) => {
    const pivot = new THREE.Group();
    pivot.position.set(side * 0.22, 1.44, 0.16);
    for (let i = 0; i < 3; i++) {
      const feather = new THREE.Mesh(new THREE.BoxGeometry(0.58 - i * 0.1, 0.11, 0.04), weaponMat);
      feather.position.set(side * (0.42 - i * 0.06), 0.16 - i * 0.18, 0.05);
      feather.rotation.z = side * (0.28 - i * 0.24);
      feather.castShadow = true;
      pivot.add(feather);
    }
    bodyGroup.add(pivot);
    return pivot;
  };
  const leftWingPivot = buildWing(-1);
  const rightWingPivot = buildWing(1);

  // 4. Greaves & Legs
  const legGeo = new THREE.CylinderGeometry(0.075, 0.06, 0.8, 10);
  const leftLegPivot = new THREE.Group();
  leftLegPivot.position.set(-0.16, 0.82, 0);
  const leftLeg = new THREE.Mesh(legGeo, bodyMat);
  leftLeg.position.y = -0.4;
  leftLeg.castShadow = true;
  leftLegPivot.add(leftLeg);
  bodyGroup.add(leftLegPivot);

  const rightLegPivot = new THREE.Group();
  rightLegPivot.position.set(0.16, 0.82, 0);
  const rightLeg = new THREE.Mesh(legGeo, bodyMat);
  rightLeg.position.y = -0.4;
  rightLeg.castShadow = true;
  rightLegPivot.add(rightLeg);
  bodyGroup.add(rightLegPivot);

  // 5. Left Arm + Celestial Orb Shield
  const armGeo = new THREE.CylinderGeometry(0.06, 0.052, 0.62, 10);
  const leftArmPivot = new THREE.Group();
  leftArmPivot.position.set(-0.32, 1.48, 0);
  const leftArm = new THREE.Mesh(armGeo, bodyMat);
  leftArm.position.y = -0.28;
  leftArmPivot.add(leftArm);
  const wardOrb = new THREE.Mesh(new THREE.OctahedronGeometry(0.14, 0), visorMat);
  wardOrb.position.set(-0.04, -0.64, -0.1);
  leftArmPivot.add(wardOrb);
  bodyGroup.add(leftArmPivot);

  // 6. Right Arm + Radiant Celestial Greatsword
  const rightArmPivot = new THREE.Group();
  rightArmPivot.position.set(0.32, 1.48, 0);
  const rightArm = new THREE.Mesh(armGeo, bodyMat);
  rightArm.position.y = -0.28;
  rightArmPivot.add(rightArm);

  const swordHilt = new THREE.Mesh(new THREE.CylinderGeometry(0.032, 0.032, 0.28, 8), goldMat);
  swordHilt.position.set(0, -0.56, -0.05);
  swordHilt.rotation.x = -Math.PI * 0.42;
  rightArmPivot.add(swordHilt);

  const swordGuard = new THREE.Mesh(new THREE.BoxGeometry(0.36, 0.06, 0.09), goldMat);
  swordGuard.position.set(0, -0.54, -0.16);
  swordGuard.rotation.x = -Math.PI * 0.42;
  rightArmPivot.add(swordGuard);

  const bladeMesh = new THREE.Mesh(createSwordBladeGeometry(), weaponMat);
  bladeMesh.position.set(0, -0.52, -0.18);
  bladeMesh.rotation.x = -Math.PI * 0.42;
  bladeMesh.scale.set(1.55, 1.65, 1.55);
  bladeMesh.castShadow = true;
  rightArmPivot.add(bladeMesh);
  bodyGroup.add(rightArmPivot);

  return {
    root,
    bodyGroup,
    leftLegPivot,
    rightLegPivot,
    leftArmPivot,
    rightArmPivot,
    bladeMesh,
    isCelestial: true,
    haloPivot,
    leftWingPivot,
    rightWingPivot,
    bodyMat,
    weaponMat,
  };
}

