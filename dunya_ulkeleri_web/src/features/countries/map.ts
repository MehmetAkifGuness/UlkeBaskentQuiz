import type { Country } from '../../core/types.ts';
import type { Scope } from '../../core/scope.ts';

interface Geometry { type: string; coordinates: number[][][] | number[][][][] }
interface Feature { properties: Record<string, string>; geometry: Geometry }
interface Shape { country: Country; path: Path2D }
let geometryPromise: Promise<{ features: Feature[] }> | null = null;

export class WorldMap {
  private canvas: HTMLCanvasElement;
  private context: CanvasRenderingContext2D;
  private shapes: Shape[] = [];
  private points: Country[] = [];
  private scale = 1;
  private x = 0;
  private y = 0;
  private width = 1000;
  private height = 500;
  private selected = '';
  private colors: Record<string, string> = {};
  private drag: { x: number; y: number; moved: boolean } | null = null;

  constructor(root: HTMLElement, countries: Country[], scope: Scope, select: (country: Country) => void) {
    this.canvas = document.createElement('canvas');
    this.canvas.setAttribute('aria-label', 'Etkileşimli dünya haritası. Ülke seçim listesi haritanın altında bulunur.');
    this.canvas.dataset.testid = 'world-map';
    this.canvas.tabIndex = 0;
    root.append(this.canvas);
    this.context = this.canvas.getContext('2d')!;
    const observer = new ResizeObserver(() => {
      this.width = Math.max(280, root.clientWidth);
      this.height = Math.max(260, Math.min(540, this.width * 0.56));
      const ratio = window.devicePixelRatio || 1;
      this.canvas.width = this.width * ratio;
      this.canvas.height = this.height * ratio;
      this.canvas.style.width = '100%';
      this.canvas.style.height = this.height + 'px';
      this.draw();
    });
    observer.observe(root);
    scope.add(() => observer.disconnect());
    geometryPromise ??= fetch(import.meta.env.BASE_URL + 'assets/maps/world_map_simplified.json')
      .then(async response => { if (!response.ok) throw new Error('Harita yüklenemedi.'); return await response.json(); })
      .catch(error => { geometryPromise = null; throw error; });
    void geometryPromise.then(data => {
      if (!scope.active) return;
      for (const feature of data.features) {
        const country = countries.find(item => item.alpha2 === feature.properties['ISO3166-1-Alpha-2']);
        if (!country) continue;
        const polygons = feature.geometry.type === 'Polygon' ? [feature.geometry.coordinates as number[][][]] : feature.geometry.coordinates as number[][][][];
        const path = new Path2D();
        for (const polygon of polygons) {
          for (const ring of polygon) {
            let previous: number | null = null;
            for (const [index, point] of ring.entries()) {
              const px = (point[0] + 180) / 360 * 1000;
              const py = (90 - point[1]) / 180 * 500;
              if (index === 0 || (previous !== null && Math.abs(px - previous) > 500)) path.moveTo(px, py);
              else path.lineTo(px, py);
              previous = px;
            }
            path.closePath();
          }
        }
        this.shapes.push({ country, path });
      }
      this.points = countries.filter(country => !this.shapes.some(shape => shape.country.alpha2 === country.alpha2));
      this.draw();
    }).catch(() => { if (scope.active) root.dataset.error = 'Harita yüklenemedi. Ülke listesini kullanabilirsin.'; });
    this.canvas.onpointerdown = event => {
      this.drag = { x: event.clientX, y: event.clientY, moved: false };
      this.canvas.setPointerCapture(event.pointerId);
    };
    this.canvas.onpointermove = event => {
      if (!this.drag) return;
      const dx = event.clientX - this.drag.x;
      const dy = event.clientY - this.drag.y;
      if (Math.abs(dx) + Math.abs(dy) > 3) this.drag.moved = true;
      this.x += dx; this.y += dy;
      this.drag.x = event.clientX; this.drag.y = event.clientY;
      this.draw();
    };
    this.canvas.onpointerup = event => {
      const drag = this.drag; this.drag = null;
      if (!drag || drag.moved) return;
      const rect = this.canvas.getBoundingClientRect();
      const x = (event.clientX - rect.left - this.x) / this.scale / this.width * 1000;
      const y = (event.clientY - rect.top - this.y) / this.scale / this.height * 500;
      this.context.save();
      this.context.setTransform(1, 0, 0, 1, 0, 0);
      const shape = this.shapes.find(item => this.context.isPointInPath(item.path, x, y));
      this.context.restore();
      const point = this.points.find(country => Math.hypot((country.longitude + 180) / 360 * 1000 - x, (90 - country.latitude) / 180 * 500 - y) < 10 / (this.scale * this.width / 1000));
      if (point) select(point); else if (shape) select(shape.country);
    };
    this.canvas.onwheel = event => { event.preventDefault(); this.zoom(event.deltaY < 0 ? 1.15 : 1 / 1.15); };
    this.canvas.onkeydown = event => {
      const shifts: Record<string, [number, number]> = { ArrowLeft: [30, 0], ArrowRight: [-30, 0], ArrowUp: [0, 30], ArrowDown: [0, -30] };
      if (event.key in shifts) { event.preventDefault(); const [dx, dy] = shifts[event.key]; this.x += dx; this.y += dy; this.draw(); }
      if (event.key === '+') this.zoom(1.2);
      if (event.key === '-') this.zoom(1 / 1.2);
    };
  }
  zoom(factor: number) {
    const next = Math.min(9, Math.max(1, this.scale * factor));
    this.x = this.width / 2 - (this.width / 2 - this.x) * next / this.scale;
    this.y = this.height / 2 - (this.height / 2 - this.y) * next / this.scale;
    this.scale = next;
    if (next === 1) { this.x = 0; this.y = 0; }
    this.draw();
  }
  highlight(alpha2: string) { this.selected = alpha2; this.draw(); }
  paint(colors: Record<string, string>) { this.colors = colors; this.draw(); }
  private draw() {
    const ctx = this.context;
    const ratio = window.devicePixelRatio || 1;
    ctx.setTransform(ratio, 0, 0, ratio, 0, 0);
    ctx.clearRect(0, 0, this.width, this.height);
    ctx.fillStyle = '#091b2b'; ctx.fillRect(0, 0, this.width, this.height);
    ctx.translate(this.x, this.y);
    ctx.scale(this.scale * this.width / 1000, this.scale * this.height / 500);
    ctx.lineWidth = 0.65 / this.scale;
    for (const shape of this.shapes) {
      const color = this.colors[shape.country.alpha2];
      ctx.fillStyle = shape.country.alpha2 === this.selected ? '#38bdf8' : color && /^#[0-9a-fA-F]{6}$/.test(color) ? color : '#284850';
      ctx.strokeStyle = '#73939a';
      ctx.fill(shape.path); ctx.stroke(shape.path);
    }
    for (const country of this.points) {
      ctx.beginPath();
      ctx.arc((country.longitude + 180) / 360 * 1000, (90 - country.latitude) / 180 * 500, 3 / (this.scale * this.width / 1000), 0, Math.PI * 2);
      ctx.fillStyle = this.colors[country.alpha2] || (country.alpha2 === this.selected ? '#38bdf8' : '#b0c7b6');
      ctx.fill();
    }
  }
}
