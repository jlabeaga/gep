import { Signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { debounceTime, distinctUntilChanged } from 'rxjs';

/**
 * A signal that follows `source` but only after it has been stable for `ms` milliseconds.
 * Bridges signals and RxJS: signal → Observable (toObservable) → debounce → signal (toSignal).
 * Must be called in an injection context (a field initializer or a constructor).
 */
export function debouncedSignal<T>(source: Signal<T>, ms: number): Signal<T> {
  return toSignal(toObservable(source).pipe(debounceTime(ms), distinctUntilChanged()), {
    initialValue: source(),
  });
}
