import * as THREE from 'three';
import { ArmorTier } from '../types/game';

export interface ArmoredDogRig {
  root: THREE.Group;
  bodyGroup: THREE.Group;
  headPivot: THREE.Group;
  headPivots: THREE.Group[];
  tailPivot: THREE.Group;
  flLegPivot: THREE.Group;
  frLegPivot: THREE.Group;
  blLegPivot: THREE.Group;
  brLegPivot: THREE.Group;
  armorMat: THREE.MeshStandardMaterial;
  trimMat: THREE.MeshStandardMaterial;
  baseArmorEmissive: string;
  baseArmorEmissiveIntensity: number;
  isCerberous: boolean;
  isMarida?: boolean;
  leftWingPivot?: THREE.Group;
  rightWingPivot?: THREE.Group;
}

export function createArmoredDogRig(
  shadowTexture: THREE.Texture,
  isCerberous = false,
  equippedArmor: ArmorTier | null = null
): ArmoredDogRig {
  const root = new THREE.Group();

  // Contact shadow disc grounded at y=0.02
  const shadowMat = new THREE.MeshBasicMaterial({
    map: shadowTexture,
    transparent: true,
    depthWrite: false,
    opacity: isCerberous ? 0.62 : 0.5,
  });
  const shadowPlane = new THREE.Mesh(
    new THREE.PlaneGeometry(isCerberous ? 1.25 : 0.95, isCerberous ? 1.45 : 1.15),
    shadowMat
  );
  shadowPlane.rotation.x = -Math.PI / 2;
  shadowPlane.position.y = 0.02;
  root.add(shadowPlane);

  const bodyGroup = new THREE.Group();
  if (isCerberous) {
    bodyGroup.scale.setScalar(1.16);
  }
  root.add(bodyGroup);

  const isWood = equippedArmor?.id === 'wood';
  const hasHeroArmor = equippedArmor !== null;
  const armorColor = equippedArmor ? equippedArmor.primaryHex : isCerberous ? '#1f1622' : '#64748b';
  const trimColor = equippedArmor ? equippedArmor.trimHex : isCerberous ? '#f97316' : '#fbbf24';
  const baseArmorEmissive = equippedArmor
    ? equippedArmor.emissiveHex !== '#000000'
      ? equippedArmor.emissiveHex
      : isCerberous
        ? '#7f1d1d'
        : '#000000'
    : isCerberous
      ? '#9a3412'
      : '#0c4a6e';
  const baseArmorEmissiveIntensity = equippedArmor
    ? equippedArmor.isImortalArmor
      ? 0.72
      : equippedArmor.isShadowArmor
        ? 0.5
        : equippedArmor.isNaniteArmor
          ? 0.55
          : equippedArmor.isGodArmor
            ? 0.65
            : equippedArmor.isFinalArmor
              ? 0.45
              : isWood
                ? 0.06
                : equippedArmor.emissiveHex !== '#000000'
                  ? 0.32
                  : isCerberous
                    ? 0.25
                    : 0
    : isCerberous
      ? 0.35
      : 0.2;
  const trimEmissive = equippedArmor
    ? equippedArmor.emissiveHex !== '#000000'
      ? equippedArmor.emissiveHex
      : isCerberous
        ? '#ea580c'
        : '#000000'
    : isCerberous
      ? '#ea580c'
      : '#b45309';
  const visorHex =
    equippedArmor?.id === 'imortal'
      ? '#e0f2fe'
      : equippedArmor?.id === 'shadow'
        ? '#c084fc'
        : equippedArmor?.id === 'nanite'
          ? '#2dd4bf'
          : equippedArmor?.id === 'god'
            ? '#ffffff'
            : equippedArmor?.id === 'athenite'
              ? '#fbbf24'
              : equippedArmor?.id === 'dragon_scale'
                ? '#fb923c'
                : equippedArmor?.id === 'diamond'
                  ? '#7dd3fc'
                  : isCerberous
                    ? '#fef08a'
                    : '#38bdf8';

  const furMat = new THREE.MeshStandardMaterial({
    color: isCerberous ? '#450a0a' : '#5c4033',
    emissive: isCerberous ? '#7f1d1d' : '#000000',
    emissiveIntensity: isCerberous ? 0.28 : 0,
    roughness: isCerberous ? 0.65 : 0.78,
    metalness: 0.12,
  });
  const underbellyMat = new THREE.MeshStandardMaterial({
    color: isCerberous ? '#991b1b' : '#8b6a4f',
    emissive: isCerberous ? '#ea580c' : '#000000',
    emissiveIntensity: isCerberous ? 0.25 : 0,
    roughness: 0.76,
    metalness: 0.06,
  });
  const armorMat = new THREE.MeshStandardMaterial({
    color: armorColor,
    emissive: baseArmorEmissive,
    emissiveIntensity: baseArmorEmissiveIntensity,
    roughness: isWood ? 0.78 : 0.26,
    metalness: isWood ? 0.08 : 0.84,
  });
  const trimMat = new THREE.MeshStandardMaterial({
    color: trimColor,
    emissive: trimEmissive,
    emissiveIntensity: equippedArmor ? (equippedArmor.isGodArmor ? 0.55 : 0.28) : isCerberous ? 0.85 : 0.25,
    roughness: isWood ? 0.7 : 0.22,
    metalness: isWood ? 0.14 : 0.88,
  });
  const visorMat = new THREE.MeshStandardMaterial({
    color: visorHex,
    emissive: visorHex,
    emissiveIntensity:
      isCerberous ||
      equippedArmor?.isImortalArmor ||
      equippedArmor?.isGodArmor ||
      equippedArmor?.isNaniteArmor ||
      equippedArmor?.isShadowArmor
        ? 1.35
        : 0.95,
    roughness: 0.15,
    metalness: 0.5,
  });

  // 1. Torso & Underbelly
  const torso = new THREE.Mesh(
    new THREE.BoxGeometry(isCerberous ? 0.40 : 0.32, isCerberous ? 0.32 : 0.28, 0.68),
    furMat
  );
  torso.position.set(0, 0.44, 0);
  torso.castShadow = true;
  bodyGroup.add(torso);

  const belly = new THREE.Mesh(new THREE.BoxGeometry(0.28, 0.09, 0.58), underbellyMat);
  belly.position.set(0, 0.3, 0);
  bodyGroup.add(belly);

  // 2. Saddle Barding, Flank Pauldrons & Dorsal Crest
  const saddle = new THREE.Mesh(
    new THREE.BoxGeometry(isCerberous ? 0.44 : 0.37, 0.22, 0.50),
    armorMat
  );
  saddle.position.set(0, 0.49, 0.02);
  saddle.castShadow = true;
  bodyGroup.add(saddle);

  if (hasHeroArmor) {
    const flankW = isCerberous ? 0.08 : 0.07;
    const flankOffsetX = isCerberous ? 0.23 : 0.195;
    for (const side of [-1, 1]) {
      const shoulderPlate = new THREE.Mesh(new THREE.BoxGeometry(flankW, 0.18, 0.2), trimMat);
      shoulderPlate.position.set(side * flankOffsetX, 0.44, -0.17);
      shoulderPlate.castShadow = true;
      bodyGroup.add(shoulderPlate);

      const hipPlate = new THREE.Mesh(new THREE.BoxGeometry(flankW, 0.16, 0.18), trimMat);
      hipPlate.position.set(side * flankOffsetX, 0.44, 0.19);
      hipPlate.castShadow = true;
      bodyGroup.add(hipPlate);
    }
  }

  const spineTrim = new THREE.Mesh(new THREE.BoxGeometry(0.12, 0.07, 0.46), trimMat);
  spineTrim.position.set(0, 0.61, 0.02);
  bodyGroup.add(spineTrim);

  if (isCerberous) {
    const spikeGeo = new THREE.ConeGeometry(0.055, 0.19, 5);
    for (let i = -1; i <= 1; i++) {
      const flameSpike = new THREE.Mesh(spikeGeo, trimMat);
      flameSpike.position.set(0, 0.70, i * 0.18);
      flameSpike.rotation.x = -0.22;
      bodyGroup.add(flameSpike);
    }
  }

  // 3. Chest Guard & Collar
  const chestArmor = new THREE.Mesh(
    new THREE.BoxGeometry(isCerberous ? 0.42 : 0.34, 0.26, 0.16),
    armorMat
  );
  chestArmor.position.set(0, 0.44, -0.31);
  chestArmor.castShadow = true;
  bodyGroup.add(chestArmor);

  const collar = new THREE.Mesh(
    new THREE.CylinderGeometry(isCerberous ? 0.22 : 0.17, isCerberous ? 0.24 : 0.19, 0.09, 10),
    trimMat
  );
  collar.position.set(0, 0.54, -0.32);
  collar.rotation.x = 0.42;
  bodyGroup.add(collar);

  const collarGem = new THREE.Mesh(new THREE.OctahedronGeometry(0.055, 0), visorMat);
  collarGem.position.set(0, 0.47, -0.40);
  bodyGroup.add(collarGem);

  // 4. Articulated Head(s) — 1 head for Base Dog, 3 heads for Cerberous
  const hasArmorHorns =
    equippedArmor?.id === 'dragon_scale' ||
    equippedArmor?.id === 'athenite' ||
    equippedArmor?.id === 'god' ||
    equippedArmor?.id === 'imortal';
  const buildHead = (offsetX: number, offsetY: number, offsetZ: number, yawAngle: number): THREE.Group => {
    const pivot = new THREE.Group();
    pivot.position.set(offsetX, offsetY, offsetZ);
    pivot.rotation.y = yawAngle;
    bodyGroup.add(pivot);

    if (isCerberous) {
      const neck = new THREE.Mesh(new THREE.CylinderGeometry(0.085, 0.11, 0.22, 8), furMat);
      neck.position.set(0, -0.05, 0.08);
      neck.rotation.x = 0.55;
      pivot.add(neck);
    }

    const headScale = isCerberous ? 0.86 : 1.0;
    const headHolder = new THREE.Group();
    headHolder.scale.setScalar(headScale);
    pivot.add(headHolder);

    const skull = new THREE.Mesh(new THREE.BoxGeometry(0.26, 0.24, 0.26), furMat);
    skull.position.set(0, 0.04, -0.06);
    skull.castShadow = true;
    headHolder.add(skull);

    const helmPlate = new THREE.Mesh(new THREE.BoxGeometry(0.29, 0.13, 0.29), armorMat);
    helmPlate.position.set(0, 0.13, -0.05);
    helmPlate.castShadow = true;
    headHolder.add(helmPlate);

    const helmCrest = new THREE.Mesh(new THREE.BoxGeometry(0.07, 0.08, 0.24), trimMat);
    helmCrest.position.set(0, 0.21, -0.04);
    headHolder.add(helmCrest);

    if (hasArmorHorns) {
      const hornGeo = new THREE.ConeGeometry(0.038, 0.18, 6);
      for (const side of [-1, 1]) {
        const horn = new THREE.Mesh(hornGeo, trimMat);
        horn.position.set(side * 0.11, 0.26, -0.02);
        horn.rotation.z = -side * 0.28;
        horn.rotation.x = -0.18;
        headHolder.add(horn);
      }
    }

    const snout = new THREE.Mesh(new THREE.BoxGeometry(0.16, 0.13, 0.2), underbellyMat);
    snout.position.set(0, -0.01, -0.24);
    snout.castShadow = true;
    headHolder.add(snout);

    const nose = new THREE.Mesh(
      new THREE.BoxGeometry(0.07, 0.05, 0.04),
      new THREE.MeshStandardMaterial({
        color: isCerberous ? '#f97316' : '#0f172a',
        emissive: isCerberous ? '#ea580c' : '#000000',
        emissiveIntensity: isCerberous ? 0.8 : 0,
        roughness: 0.3,
        metalness: 0.2,
      })
    );
    nose.position.set(0, 0.03, -0.35);
    headHolder.add(nose);

    const earGeo = new THREE.ConeGeometry(0.055, 0.16, 4);
    for (const side of [-1, 1]) {
      const ear = new THREE.Mesh(earGeo, isCerberous || hasHeroArmor ? trimMat : furMat);
      ear.position.set(side * 0.1, 0.22, 0.01);
      ear.rotation.z = -side * 0.18;
      headHolder.add(ear);

      const eye = new THREE.Mesh(new THREE.SphereGeometry(0.03, 8, 8), visorMat);
      eye.position.set(side * 0.08, 0.07, -0.19);
      headHolder.add(eye);
    }

    return pivot;
  };

  const headPivots: THREE.Group[] = isCerberous
    ? [
        buildHead(-0.22, 0.62, -0.36, 0.28),
        buildHead(0, 0.68, -0.42, 0),
        buildHead(0.22, 0.62, -0.36, -0.28),
      ]
    : [buildHead(0, 0.6, -0.34, 0)];

  const headPivot = isCerberous ? headPivots[1] : headPivots[0];

  if (equippedArmor?.isGodArmor || equippedArmor?.isImortalArmor) {
    const isImortal = Boolean(equippedArmor?.isImortalArmor);
    const haloMat = new THREE.MeshStandardMaterial({
      color: isImortal ? '#e0f2fe' : '#fef08a',
      emissive: isImortal ? '#38bdf8' : '#fbbf24',
      emissiveIntensity: isImortal ? 1.35 : 1.15,
      roughness: 0.15,
      metalness: 0.9,
    });
    const halo = new THREE.Mesh(new THREE.TorusGeometry(0.18, 0.022, 10, 24), haloMat);
    halo.rotation.x = Math.PI / 2;
    halo.position.set(0, isCerberous ? 1.04 : 0.96, isCerberous ? -0.42 : -0.36);
    bodyGroup.add(halo);
  }

  if (equippedArmor?.isNaniteArmor) {
    const nodeGeo = new THREE.OctahedronGeometry(0.044, 0);
    const nodeOffsets: Array<[number, number, number]> = [
      [-0.25, 0.72, -0.05],
      [0.25, 0.72, -0.05],
      [0, 0.78, 0.2],
    ];
    for (const [nx, ny, nz] of nodeOffsets) {
      const node = new THREE.Mesh(nodeGeo, visorMat);
      node.position.set(nx, ny, nz);
      bodyGroup.add(node);
    }
  }

  if (equippedArmor?.isShadowArmor) {
    for (const side of [-1, 1]) {
      const scarfTail = new THREE.Mesh(new THREE.BoxGeometry(0.05, 0.28, 0.025), visorMat);
      scarfTail.position.set(side * 0.1, 0.62, -0.14);
      scarfTail.rotation.x = 0.85;
      scarfTail.rotation.z = side * 0.28;
      bodyGroup.add(scarfTail);
    }
  }

  // 5. Four Articulated Armored Legs
  const makeLeg = (x: number, z: number) => {
    const pivot = new THREE.Group();
    pivot.position.set(x, 0.32, z);

    const upper = new THREE.Mesh(new THREE.CylinderGeometry(0.055, 0.045, 0.3, 8), furMat);
    upper.position.y = -0.15;
    upper.castShadow = true;
    pivot.add(upper);

    const greave = new THREE.Mesh(new THREE.BoxGeometry(0.095, 0.17, 0.095), armorMat);
    greave.position.y = -0.19;
    greave.castShadow = true;
    pivot.add(greave);

    const paw = new THREE.Mesh(new THREE.BoxGeometry(0.09, 0.05, 0.12), trimMat);
    paw.position.set(0, -0.295, -0.02);
    pivot.add(paw);

    bodyGroup.add(pivot);
    return pivot;
  };

  const legX = isCerberous ? 0.18 : 0.14;
  const flLegPivot = makeLeg(-legX, -0.23);
  const frLegPivot = makeLeg(legX, -0.23);
  const blLegPivot = makeLeg(-legX, 0.23);
  const brLegPivot = makeLeg(legX, 0.23);

  // 6. Articulated Armored Tail
  const tailPivot = new THREE.Group();
  tailPivot.position.set(0, 0.54, 0.32);
  const tail = new THREE.Mesh(new THREE.CylinderGeometry(0.032, 0.045, 0.3, 6), furMat);
  tail.position.set(0, 0.11, 0.09);
  tail.rotation.x = 0.72;
  tailPivot.add(tail);
  const tailTip = new THREE.Mesh(new THREE.ConeGeometry(0.05, 0.12, 6), trimMat);
  tailTip.position.set(0, 0.22, 0.19);
  tailTip.rotation.x = 0.72;
  tailPivot.add(tailTip);
  bodyGroup.add(tailPivot);

  return {
    root,
    bodyGroup,
    headPivot,
    headPivots,
    tailPivot,
    flLegPivot,
    frLegPivot,
    blLegPivot,
    brLegPivot,
    armorMat,
    trimMat,
    baseArmorEmissive,
    baseArmorEmissiveIntensity,
    isCerberous,
    isMarida: false,
  };
}

function createHydraWingGeo(side: -1 | 1): THREE.ShapeGeometry {
  const shape = new THREE.Shape();
  shape.moveTo(0, 0.04);
  shape.lineTo(side * 0.48, 0.2);
  shape.lineTo(side * 0.88, 0.05);
  shape.lineTo(side * 0.62, -0.18);
  shape.lineTo(side * 0.3, -0.1);
  shape.lineTo(0, -0.24);
  shape.closePath();
  const geo = new THREE.ShapeGeometry(shape);
  geo.rotateX(-Math.PI * 0.45);
  return geo;
}

export function createMaridaCompanionRig(
  shadowTexture: THREE.Texture,
  equippedArmor: ArmorTier | null = null
): ArmoredDogRig {
  const root = new THREE.Group();

  const shadowMat = new THREE.MeshBasicMaterial({
    map: shadowTexture,
    transparent: true,
    depthWrite: false,
    opacity: 0.64,
  });
  const shadowPlane = new THREE.Mesh(new THREE.PlaneGeometry(1.4, 1.55), shadowMat);
  shadowPlane.rotation.x = -Math.PI / 2;
  shadowPlane.position.y = 0.02;
  root.add(shadowPlane);

  const bodyGroup = new THREE.Group();
  bodyGroup.scale.setScalar(0.62);
  root.add(bodyGroup);

  const isWood = equippedArmor?.id === 'wood';
  const bodyHex = equippedArmor ? equippedArmor.primaryHex : '#1e3a8a';
  const trimHex = equippedArmor ? equippedArmor.trimHex : '#38bdf8';
  const baseArmorEmissive = equippedArmor
    ? equippedArmor.emissiveHex !== '#000000'
      ? equippedArmor.emissiveHex
      : '#1d4ed8'
    : '#1d4ed8';
  const baseArmorEmissiveIntensity = equippedArmor
    ? equippedArmor.isImortalArmor
      ? 0.72
      : equippedArmor.isShadowArmor
        ? 0.5
        : equippedArmor.isNaniteArmor
          ? 0.55
          : equippedArmor.isGodArmor
            ? 0.65
            : equippedArmor.isFinalArmor
              ? 0.45
              : isWood
                ? 0.1
                : 0.3
    : 0.28;

  const armorMat = new THREE.MeshStandardMaterial({
    color: bodyHex,
    emissive: baseArmorEmissive,
    emissiveIntensity: baseArmorEmissiveIntensity,
    roughness: isWood ? 0.72 : 0.34,
    metalness: isWood ? 0.12 : 0.6,
  });
  const bellyMat = new THREE.MeshStandardMaterial({
    color: '#67e8f9',
    emissive: '#0284c7',
    emissiveIntensity: 0.38,
    roughness: 0.38,
    metalness: 0.25,
  });
  const trimMat = new THREE.MeshStandardMaterial({
    color: trimHex,
    emissive: equippedArmor?.emissiveHex !== '#000000' && equippedArmor ? equippedArmor.emissiveHex : '#38bdf8',
    emissiveIntensity: 0.95,
    roughness: 0.18,
    metalness: 0.85,
  });
  const wingMembraneMat = new THREE.MeshStandardMaterial({
    color: '#1e1b4b',
    emissive: '#6366f1',
    emissiveIntensity: 0.38,
    roughness: 0.58,
    metalness: 0.2,
    side: THREE.DoubleSide,
  });
  const eyeHex =
    equippedArmor?.id === 'shadow'
      ? '#c084fc'
      : equippedArmor?.id === 'nanite'
        ? '#2dd4bf'
        : equippedArmor?.id === 'god'
          ? '#fef08a'
          : '#e0f2fe';
  const eyeMat = new THREE.MeshStandardMaterial({
    color: eyeHex,
    emissive: trimHex,
    emissiveIntensity: 1.55,
    roughness: 0.1,
    metalness: 0.25,
  });

  // 1. Torso & Dorsal Spires
  const torsoGroup = new THREE.Group();
  torsoGroup.position.set(0, 0.84, 0.04);
  torsoGroup.rotation.x = -0.24;
  bodyGroup.add(torsoGroup);

  const chest = new THREE.Mesh(new THREE.CylinderGeometry(0.28, 0.24, 0.94, 12), armorMat);
  chest.rotation.x = Math.PI / 2;
  chest.castShadow = true;
  torsoGroup.add(chest);

  const belly = new THREE.Mesh(new THREE.BoxGeometry(0.36, 0.14, 0.82), bellyMat);
  belly.position.set(0, -0.19, 0);
  torsoGroup.add(belly);

  const spineGeo = new THREE.ConeGeometry(0.06, 0.26, 5);
  for (let i = -1; i <= 1; i++) {
    const spike = new THREE.Mesh(spineGeo, trimMat);
    spike.position.set(0, 0.32, i * 0.26);
    spike.rotation.x = -0.25;
    torsoGroup.add(spike);
  }

  // 2. Four Articulated Hydra Limbs
  const makeLimb = (x: number, y: number, z: number, radiusTop: number, radiusBottom: number) => {
    const pivot = new THREE.Group();
    pivot.position.set(x, y, z);
    const leg = new THREE.Mesh(new THREE.CylinderGeometry(radiusTop, radiusBottom, 0.66, 8), armorMat);
    leg.position.y = -0.32;
    leg.castShadow = true;
    pivot.add(leg);
    const claw = new THREE.Mesh(new THREE.ConeGeometry(0.05, 0.16, 6), trimMat);
    claw.position.set(0, -0.64, -0.05);
    claw.rotation.x = -Math.PI * 0.45;
    pivot.add(claw);
    bodyGroup.add(pivot);
    return pivot;
  };
  const flLegPivot = makeLimb(-0.32, 0.78, -0.22, 0.08, 0.06);
  const frLegPivot = makeLimb(0.32, 0.78, -0.22, 0.08, 0.06);
  const blLegPivot = makeLimb(-0.30, 0.68, 0.28, 0.10, 0.075);
  const brLegPivot = makeLimb(0.30, 0.68, 0.28, 0.10, 0.075);

  // 3. Three Sinuous Lightning Hydra Heads
  const buildHydraHead = (offsetX: number, offsetY: number, yawSpread: number, lengthBoost: number) => {
    const pivot = new THREE.Group();
    pivot.position.set(offsetX, offsetY, -0.28);
    pivot.rotation.y = yawSpread;
    bodyGroup.add(pivot);

    const neck = new THREE.Mesh(
      new THREE.CylinderGeometry(0.09, 0.12, 0.54 * lengthBoost, 10),
      armorMat
    );
    neck.position.set(0, 0.24 * lengthBoost, -0.08);
    neck.rotation.x = 0.36;
    neck.castShadow = true;
    pivot.add(neck);

    const headGroup = new THREE.Group();
    headGroup.position.set(0, 0.48 * lengthBoost, -0.20);
    pivot.add(headGroup);

    const skull = new THREE.Mesh(new THREE.BoxGeometry(0.26, 0.19, 0.32), armorMat);
    skull.castShadow = true;
    headGroup.add(skull);

    const snout = new THREE.Mesh(new THREE.ConeGeometry(0.115, 0.34, 6), armorMat);
    snout.position.set(0, 0.01, -0.28);
    snout.rotation.x = -Math.PI / 2;
    headGroup.add(snout);

    const lowerJaw = new THREE.Mesh(new THREE.BoxGeometry(0.16, 0.06, 0.26), bellyMat);
    lowerJaw.position.set(0, -0.08, -0.18);
    headGroup.add(lowerJaw);

    const eyeGeo = new THREE.SphereGeometry(0.036, 8, 8);
    for (const side of [-1, 1]) {
      const eye = new THREE.Mesh(eyeGeo, eyeMat);
      eye.position.set(side * 0.11, 0.045, -0.11);
      headGroup.add(eye);

      const horn = new THREE.Mesh(new THREE.ConeGeometry(0.044, 0.36, 6), trimMat);
      horn.position.set(side * 0.10, 0.14, 0.10);
      horn.rotation.set(-0.76, 0, -side * 0.28);
      headGroup.add(horn);
    }

    return pivot;
  };

  const headPivots: THREE.Group[] = [
    buildHydraHead(-0.28, 1.04, 0.34, 0.92),
    buildHydraHead(0, 1.14, 0, 1.1),
    buildHydraHead(0.28, 1.04, -0.34, 0.92),
  ];
  const headPivot = headPivots[1];

  // Optional Dog Armor Visual Flourishes on Marida
  if (equippedArmor?.isGodArmor || equippedArmor?.isImortalArmor) {
    const isImortal = Boolean(equippedArmor?.isImortalArmor);
    const haloMat = new THREE.MeshStandardMaterial({
      color: isImortal ? '#e0f2fe' : '#fef08a',
      emissive: isImortal ? '#38bdf8' : '#fbbf24',
      emissiveIntensity: isImortal ? 1.35 : 1.15,
      roughness: 0.15,
      metalness: 0.9,
    });
    const halo = new THREE.Mesh(new THREE.TorusGeometry(0.24, 0.026, 10, 24), haloMat);
    halo.rotation.x = Math.PI / 2;
    halo.position.set(0, 1.92, -0.46);
    bodyGroup.add(halo);
  }

  if (equippedArmor?.isNaniteArmor) {
    const nodeGeo = new THREE.OctahedronGeometry(0.06, 0);
    for (const [nx, ny, nz] of [
      [-0.36, 1.08, -0.05],
      [0.36, 1.08, -0.05],
      [0, 1.18, 0.24],
    ] as Array<[number, number, number]>) {
      const node = new THREE.Mesh(nodeGeo, eyeMat);
      node.position.set(nx, ny, nz);
      bodyGroup.add(node);
    }
  }

  if (equippedArmor?.isShadowArmor) {
    for (const side of [-1, 1]) {
      const scarf = new THREE.Mesh(new THREE.BoxGeometry(0.06, 0.34, 0.03), eyeMat);
      scarf.position.set(side * 0.16, 1.10, -0.10);
      scarf.rotation.x = 0.82;
      scarf.rotation.z = side * 0.28;
      bodyGroup.add(scarf);
    }
  }

  // 4. Lightning Storm Wings
  const strutGeo = new THREE.CylinderGeometry(0.036, 0.028, 0.98, 8);
  const leftWingPivot = new THREE.Group();
  leftWingPivot.position.set(-0.22, 1.08, 0.04);
  const leftStrut = new THREE.Mesh(strutGeo, trimMat);
  leftStrut.position.set(-0.44, 0.14, 0.02);
  leftStrut.rotation.z = 1.22;
  leftWingPivot.add(leftStrut);
  leftWingPivot.add(new THREE.Mesh(createHydraWingGeo(-1), wingMembraneMat));
  bodyGroup.add(leftWingPivot);

  const rightWingPivot = new THREE.Group();
  rightWingPivot.position.set(0.22, 1.08, 0.04);
  const rightStrut = new THREE.Mesh(strutGeo, trimMat);
  rightStrut.position.set(0.44, 0.14, 0.02);
  rightStrut.rotation.z = -1.22;
  rightWingPivot.add(rightStrut);
  rightWingPivot.add(new THREE.Mesh(createHydraWingGeo(1), wingMembraneMat));
  bodyGroup.add(rightWingPivot);

  // 5. Lightning Blade Tail
  const tailPivot = new THREE.Group();
  tailPivot.position.set(0, 0.74, 0.46);
  const tailMesh = new THREE.Mesh(new THREE.CylinderGeometry(0.11, 0.045, 0.78, 8), armorMat);
  tailMesh.position.set(0, -0.04, 0.36);
  tailMesh.rotation.x = Math.PI / 2 - 0.15;
  tailPivot.add(tailMesh);
  const tailTip = new THREE.Mesh(new THREE.ConeGeometry(0.08, 0.28, 4), trimMat);
  tailTip.position.set(0, -0.08, 0.76);
  tailTip.rotation.x = Math.PI / 2;
  tailPivot.add(tailTip);
  bodyGroup.add(tailPivot);

  return {
    root,
    bodyGroup,
    headPivot,
    headPivots,
    tailPivot,
    flLegPivot,
    frLegPivot,
    blLegPivot,
    brLegPivot,
    armorMat,
    trimMat,
    baseArmorEmissive,
    baseArmorEmissiveIntensity,
    isCerberous: false,
    isMarida: true,
    leftWingPivot,
    rightWingPivot,
  };
}

