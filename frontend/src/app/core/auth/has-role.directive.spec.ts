import { provideHttpClient } from '@angular/common/http';
import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { storeSession } from '../../../testing/auth-testing';
import { SecurityRole } from '../api';
import { AuthStore } from './auth.store';
import { HasRoleDirective } from './has-role.directive';

/** Directives are tested through a small host component that uses them. */
@Component({
  imports: [HasRoleDirective],
  template: `
    <p *gepHasRole="'EMPLOYEE'" id="employee">employee</p>
    <p *gepHasRole="'ADMIN'" id="admin">admin</p>
  `,
})
class Host {}

describe('HasRoleDirective', () => {
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideRouter([])] });
  });

  async function render(): Promise<HTMLElement> {
    const fixture = TestBed.createComponent(Host);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  it('renders only the elements allowed for the role', async () => {
    storeSession(SecurityRole.MANAGER);

    const element = await render();

    expect(element.querySelector('#employee')).not.toBeNull();
    expect(element.querySelector('#admin')).toBeNull();
  });

  it('reacts to logout without re-creating the component', async () => {
    storeSession(SecurityRole.ADMIN);
    const fixture = TestBed.createComponent(Host);
    await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('#admin')).not.toBeNull();

    TestBed.inject(AuthStore).logout(false);
    await fixture.whenStable();

    expect(fixture.nativeElement.querySelector('#admin')).toBeNull();
  });
});
