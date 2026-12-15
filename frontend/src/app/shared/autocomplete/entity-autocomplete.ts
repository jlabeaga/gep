import {
  ChangeDetectionStrategy,
  Component,
  effect,
  inject,
  input,
  signal,
  untracked,
} from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { ControlValueAccessor, FormControl, NgControl, ReactiveFormsModule } from '@angular/forms';
import { ErrorStateMatcher } from '@angular/material/core';
import {
  MatAutocompleteModule,
  MatAutocompleteSelectedEvent,
} from '@angular/material/autocomplete';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import {
  Observable,
  catchError,
  debounceTime,
  distinctUntilChanged,
  filter,
  of,
  switchMap,
} from 'rxjs';

/** One suggestion: the value stored in the form (`id`) and what the user reads. */
export interface EntityOption {
  id: number;
  label: string;
  detail?: string;
}

/** How to find entities by text and how to show the one already selected. */
export interface EntityLookup {
  search(text: string): Observable<EntityOption[]>;
  resolve(id: number): Observable<EntityOption>;
}

export const MIN_SEARCH_LENGTH = 2;
export const AUTOCOMPLETE_DEBOUNCE_MS = 250;

/**
 * Reusable autocomplete that works as a form control: `<gep-entity-autocomplete formControlName=
 * "employeeId" [lookup]="employees" label="Employee" />`. The form only sees the selected id
 * (number | null); the text the user types is internal.
 *
 * It implements ControlValueAccessor, the bridge between a form control and a component:
 * - writeValue: the form sets a value (an id) → show its label;
 * - registerOnChange: we call it when the user picks an option (or clears it);
 * - registerOnTouched: we call it on blur, so `touched` errors appear as in native inputs;
 * - setDisabledState: the form disables or enables the control.
 *
 * Instead of NG_VALUE_ACCESSOR it injects its own NgControl and registers itself. That gives access
 * to the control's validity, to show validation errors inside its mat-form-field.
 */
@Component({
  selector: 'gep-entity-autocomplete',
  imports: [ReactiveFormsModule, MatFormFieldModule, MatInputModule, MatAutocompleteModule],
  template: `
    <mat-form-field class="entity-autocomplete">
      <mat-label>{{ label() }}</mat-label>
      <input
        matInput
        [formControl]="text"
        [matAutocomplete]="auto"
        [errorStateMatcher]="errorStateMatcher"
        (blur)="onTouched()"
        autocomplete="off"
      />
      <mat-autocomplete
        #auto="matAutocomplete"
        [displayWith]="displayWith"
        (optionSelected)="select($event)"
      >
        @for (option of options(); track option.id) {
          <mat-option [value]="option">
            {{ option.label }}
            @if (option.detail) {
              <small class="entity-autocomplete__detail">{{ option.detail }}</small>
            }
          </mat-option>
        }
      </mat-autocomplete>
      <mat-hint i18n="@@autocomplete.hint">Type at least 2 characters</mat-hint>
      @if (ngControl?.hasError('required')) {
        <mat-error i18n="@@validation.selectOption">Choose an option from the list</mat-error>
      }
    </mat-form-field>
  `,
  styles: `
    .entity-autocomplete {
      width: 100%;
    }
    .entity-autocomplete__detail {
      margin-inline-start: 8px;
      color: var(--mat-sys-on-surface-variant);
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EntityAutocomplete implements ControlValueAccessor {
  readonly label = input.required<string>();
  readonly lookup = input.required<EntityLookup>();

  protected readonly ngControl = inject(NgControl, { self: true, optional: true });

  /** Internal control: a string while typing, an EntityOption once one is selected. */
  protected readonly text = new FormControl<string | EntityOption>('', { nonNullable: true });

  /** The inner input shows the outer control's errors (required...) once it's touched. */
  protected readonly errorStateMatcher: ErrorStateMatcher = {
    isErrorState: () => !!this.ngControl?.invalid && !!this.ngControl?.touched,
  };

  protected readonly options = toSignal(
    this.text.valueChanges.pipe(
      filter((value): value is string => typeof value === 'string'),
      debounceTime(AUTOCOMPLETE_DEBOUNCE_MS),
      distinctUntilChanged(),
      switchMap((value) =>
        value.trim().length < MIN_SEARCH_LENGTH
          ? of([])
          : this.lookup()
              .search(value.trim())
              .pipe(catchError(() => of([]))),
      ),
    ),
    { initialValue: [] as EntityOption[] },
  );

  /** Id written by the form, waiting to be shown (the lookup input may not be set yet). */
  private readonly writtenId = signal<number | null>(null);

  private onChange: (id: number | null) => void = () => undefined;
  protected onTouched: () => void = () => undefined;

  constructor() {
    if (this.ngControl) {
      this.ngControl.valueAccessor = this;
    }

    // Typing after a selection invalidates it: the form value goes back to null
    this.text.valueChanges
      .pipe(
        filter((value) => typeof value === 'string'),
        takeUntilDestroyed(),
      )
      .subscribe(() => this.onChange(null));

    // Show the label of an id written by the form (e.g. when editing existing data)
    effect(() => {
      const id = this.writtenId();
      const lookup = this.lookup();
      untracked(() => {
        if (id === null) {
          this.text.setValue('', { emitEvent: false });
        } else {
          lookup
            .resolve(id)
            .subscribe((option) => this.text.setValue(option, { emitEvent: false }));
        }
      });
    });
  }

  protected readonly displayWith = (value: EntityOption | string | null): string =>
    typeof value === 'string' ? value : (value?.label ?? '');

  protected select(event: MatAutocompleteSelectedEvent): void {
    this.onChange((event.option.value as EntityOption).id);
  }

  writeValue(id: number | null): void {
    this.writtenId.set(id ?? null);
  }

  registerOnChange(fn: (id: number | null) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(disabled: boolean): void {
    if (disabled) {
      this.text.disable({ emitEvent: false });
    } else {
      this.text.enable({ emitEvent: false });
    }
  }
}
