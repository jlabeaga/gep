import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { of } from 'rxjs';
import { provideNoAnimations } from '../../../testing/material-testing';
import {
  AUTOCOMPLETE_DEBOUNCE_MS,
  EntityAutocomplete,
  EntityLookup,
  EntityOption,
} from './entity-autocomplete';

const PEOPLE: EntityOption[] = [
  { id: 1, label: 'Ana Pérez', detail: 'Analyst' },
  { id: 2, label: 'Andrés Gil' },
  { id: 3, label: 'Marta López' },
];

const lookup: EntityLookup = {
  search: vi.fn((text: string) =>
    of(PEOPLE.filter((person) => person.label.toLowerCase().includes(text.toLowerCase()))),
  ),
  resolve: vi.fn((id: number) => of(PEOPLE.find((person) => person.id === id)!)),
};

/** The component is tested the way it's used: as a control inside a reactive form. */
@Component({
  imports: [ReactiveFormsModule, EntityAutocomplete],
  template: `<gep-entity-autocomplete [formControl]="control" [lookup]="lookup" label="Person" />`,
})
class Host {
  readonly control = new FormControl<number | null>(null, Validators.required);
  readonly lookup = lookup;
}

describe('EntityAutocomplete', () => {
  let fixture: ComponentFixture<Host>;
  let control: FormControl<number | null>;
  let input: HTMLInputElement;

  beforeEach(() => {
    vi.useFakeTimers();
    vi.clearAllMocks();
    TestBed.configureTestingModule({ providers: [provideNoAnimations()] });
    fixture = TestBed.createComponent(Host);
    control = fixture.componentInstance.control;
    TestBed.tick();
    input = fixture.nativeElement.querySelector('input');
  });

  afterEach(() => vi.useRealTimers());

  function type(text: string): void {
    input.focus();
    input.value = text;
    input.dispatchEvent(new Event('input'));
    vi.advanceTimersByTime(AUTOCOMPLETE_DEBOUNCE_MS);
    TestBed.tick();
  }

  const options = () => Array.from(document.querySelectorAll<HTMLElement>('mat-option'));

  it('shows the label of a value written by the form', async () => {
    control.setValue(3);
    TestBed.tick();
    // MatAutocompleteTrigger writes the displayed text in a microtask
    await vi.advanceTimersByTimeAsync(0);

    expect(lookup.resolve).toHaveBeenCalledWith(3);
    expect(input.value).toBe('Marta López');
  });

  it('searches after a short pause, from 2 characters', () => {
    type('a');
    expect(lookup.search).not.toHaveBeenCalled();

    type('an');

    expect(lookup.search).toHaveBeenCalledWith('an');
    expect(options().map((option) => option.textContent?.trim())).toEqual([
      'Ana Pérez Analyst',
      'Andrés Gil',
    ]);
  });

  it('sets the id of the selected option as the form value', () => {
    type('mar');
    options()[0].click();
    TestBed.tick();

    expect(control.value).toBe(3);
    expect(input.value).toBe('Marta López');
  });

  it('clears the form value when the user types again after selecting', () => {
    type('mar');
    options()[0].click();
    TestBed.tick();

    type('mart');

    expect(control.value).toBeNull();
  });

  it('becomes touched on blur and then shows the required error', () => {
    input.dispatchEvent(new Event('blur'));
    TestBed.tick();

    expect(control.touched).toBe(true);
    expect(fixture.nativeElement.textContent).toContain('Choose an option from the list');
  });

  it('follows the disabled state of the form control', () => {
    control.disable();
    TestBed.tick();

    expect(input.disabled).toBe(true);
  });
});
