import { Injectable, computed, signal } from '@angular/core';

/**
 * Counts in-flight HTTP requests. A counter (not a boolean) handles parallel requests:
 * the progress bar stays visible until the last one finishes.
 */
@Injectable({ providedIn: 'root' })
export class LoadingService {
  private readonly pending = signal(0);

  readonly loading = computed(() => this.pending() > 0);

  start(): void {
    this.pending.update((count) => count + 1);
  }

  stop(): void {
    this.pending.update((count) => Math.max(0, count - 1));
  }
}
