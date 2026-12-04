import * as THREE from "three";
import tokens from "../../../../packages/design-tokens/tokens.json";

/** Draws only when requested; callers must dispose resources when replacing the view or unmounting. */
export function drawStations(host: HTMLDivElement): () => void {
  const canvas = document.createElement("canvas");
  const context = canvas.getContext("webgl2", { alpha: true, antialias: true });
  if (!context) throw new Error("WebGL unavailable");
  const renderer = new THREE.WebGLRenderer({ canvas, context, alpha: true, antialias: true });
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 1.5));
  const scene = new THREE.Scene();
  const camera = new THREE.PerspectiveCamera(35, 2, 0.1, 100);
  camera.position.set(0, 2, 8);
  camera.lookAt(0, 0, 0);
  const geometry = new THREE.BoxGeometry(1.7, 1.1, 0.15);
  const material = new THREE.MeshBasicMaterial({ color: tokens.palette.pandan });
  const left = new THREE.Mesh(geometry, material);
  left.position.x = -1.5;
  const right = new THREE.Mesh(geometry, material);
  right.position.x = 1.5;
  scene.add(left, right);
  const lineGeometry = new THREE.BufferGeometry().setFromPoints([new THREE.Vector3(-0.65, 0, 0), new THREE.Vector3(0.65, 0, 0)]);
  const lineMaterial = new THREE.LineBasicMaterial({ color: tokens.palette.tinta });
  scene.add(new THREE.Line(lineGeometry, lineMaterial));
  const draw = () => {
    const width = host.clientWidth || 640;
    renderer.setSize(width, 224);
    camera.aspect = width / 224;
    camera.updateProjectionMatrix();
    renderer.render(scene, camera);
  };
  try { draw(); } catch (error) { renderer.dispose(); geometry.dispose(); material.dispose(); lineGeometry.dispose(); lineMaterial.dispose(); throw error; }
  host.replaceChildren(renderer.domElement);
  const observer = new ResizeObserver(draw);
  observer.observe(host);
  return () => { observer.disconnect(); geometry.dispose(); material.dispose(); lineGeometry.dispose(); lineMaterial.dispose(); renderer.dispose(); renderer.forceContextLoss(); renderer.domElement.remove(); };
}
