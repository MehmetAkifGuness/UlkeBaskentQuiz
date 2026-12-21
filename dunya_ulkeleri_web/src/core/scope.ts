export class Scope {
  private cleanups: (() => void)[] = [];
  active = true;
  add(cleanup: () => void) { this.cleanups.push(cleanup); }
  interval(callback: () => void, ms: number) {
    const timer = window.setInterval(() => { if (this.active) callback(); }, ms);
    this.add(() => window.clearInterval(timer));
  }
  timeout(callback: () => void, ms: number) {
    const timer = window.setTimeout(() => { if (this.active) callback(); }, ms);
    this.add(() => window.clearTimeout(timer));
  }
  dispose() {
    this.active = false;
    this.cleanups.splice(0).forEach(cleanup => cleanup());
  }
}
