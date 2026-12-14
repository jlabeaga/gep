import { HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { fakeJwt, fakeUser } from '../../../../testing/auth-testing';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { Login } from './login';

describe('Login', () => {
  let fixture: ComponentFixture<Login>;
  let element: HTMLElement;
  let http: HttpTestingController;

  beforeEach(async () => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Login);
    element = fixture.nativeElement;
    await fixture.whenStable();
  });

  function type(selector: string, value: string): void {
    const input = element.querySelector<HTMLInputElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function submit(): void {
    element.querySelector<HTMLButtonElement>('button[type="submit"]')!.click();
  }

  it('does not call the API while the form is invalid', async () => {
    submit();
    await fixture.whenStable();

    http.expectNone('/api/auth/login');
    expect(element.textContent).toContain('This field is required');
  });

  it('logs in and navigates to the return url', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    fixture.componentRef.setInput('returnUrl', '/account/password');

    type('input[type="email"]', 'ana@gep.example');
    type('input[formControlName="password"]', 'secret');
    submit();
    http
      .expectOne('/api/auth/login')
      .flush({ accessToken: fakeJwt(), expiresAt: '', user: fakeUser() });

    expect(navigate).toHaveBeenCalledWith('/account/password');
  });

  it('ignores external return urls', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    fixture.componentRef.setInput('returnUrl', '//evil.example');

    type('input[type="email"]', 'ana@gep.example');
    type('input[formControlName="password"]', 'secret');
    submit();
    http
      .expectOne('/api/auth/login')
      .flush({ accessToken: fakeJwt(), expiresAt: '', user: fakeUser() });

    expect(navigate).toHaveBeenCalledWith('/');
  });

  it('shows the error returned by the backend', async () => {
    type('input[type="email"]', 'ana@gep.example');
    type('input[formControlName="password"]', 'wrong');
    submit();
    http
      .expectOne('/api/auth/login')
      .flush(
        { status: 401, code: 'INVALID_CREDENTIALS' },
        { status: 401, statusText: 'Unauthorized' },
      );
    await fixture.whenStable();

    expect(element.querySelector('[role="alert"]')?.textContent).toContain(
      'Invalid email or password',
    );
  });
});
