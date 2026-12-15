import { HttpClient, HttpContext, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { storeSession } from '../../../testing/auth-testing';
import { AuthStore } from '../auth/auth.store';
import { NotificationService } from '../notifications/notification.service';
import { SKIP_ERROR_NOTIFICATION, SKIP_LOADING } from './http-context';
import { authInterceptor, errorInterceptor, loadingInterceptor } from './interceptors';
import { LoadingService } from './loading.service';

describe('HTTP interceptors', () => {
  let http: HttpClient;
  let backend: HttpTestingController;
  const notifications = { error: vi.fn(), success: vi.fn() };

  function setup(): void {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(
          withInterceptors([loadingInterceptor, authInterceptor, errorInterceptor]),
        ),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: NotificationService, useValue: notifications },
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
  }

  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });
  afterEach(() => backend.verify());

  describe('authInterceptor', () => {
    it('adds the bearer token to API calls of a logged in user', () => {
      storeSession();
      setup();

      http.get('/api/auth/me').subscribe();

      const request = backend.expectOne('/api/auth/me');
      expect(request.request.headers.get('Authorization')).toMatch(/^Bearer /);
      request.flush({});
    });

    it('does not add the header when anonymous or outside the API', () => {
      setup();

      http.get('/api/auth/me').subscribe();
      http.get('/assets/config.json').subscribe();

      expect(backend.expectOne('/api/auth/me').request.headers.has('Authorization')).toBe(false);
      expect(backend.expectOne('/assets/config.json').request.headers.has('Authorization')).toBe(
        false,
      );
    });
  });

  describe('loadingInterceptor', () => {
    it('is loading while a request is in flight', () => {
      setup();
      const loading = TestBed.inject(LoadingService);

      http.get('/api/x').subscribe();
      expect(loading.loading()).toBe(true);

      backend.expectOne('/api/x').flush({});
      expect(loading.loading()).toBe(false);
    });

    it('can be skipped per request', () => {
      setup();
      const loading = TestBed.inject(LoadingService);

      http.get('/api/x', { context: new HttpContext().set(SKIP_LOADING, true) }).subscribe();

      expect(loading.loading()).toBe(false);
      backend.expectOne('/api/x').flush({});
    });
  });

  describe('errorInterceptor', () => {
    it('shows the translated message of the error code', () => {
      setup();

      http.get('/api/x').subscribe({ error: () => undefined });
      backend
        .expectOne('/api/x')
        .flush(
          { status: 409, code: 'CONCURRENT_MODIFICATION' },
          { status: 409, statusText: 'Conflict' },
        );

      expect(notifications.error).toHaveBeenCalledWith(expect.stringContaining('modified'));
    });

    it('stays silent when the request opts out', () => {
      setup();

      http
        .get('/api/x', { context: new HttpContext().set(SKIP_ERROR_NOTIFICATION, true) })
        .subscribe({ error: () => undefined });
      backend.expectOne('/api/x').flush({}, { status: 500, statusText: 'Server Error' });

      expect(notifications.error).not.toHaveBeenCalled();
    });

    it('logs out and goes to the login page on 401 when the session expired', () => {
      storeSession();
      setup();
      const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

      http.get('/api/auth/me').subscribe({ error: () => undefined });
      backend.expectOne('/api/auth/me').flush({}, { status: 401, statusText: 'Unauthorized' });

      expect(TestBed.inject(AuthStore).isAuthenticated()).toBe(false);
      expect(navigate).toHaveBeenCalledWith(['/login'], expect.anything());
    });
  });
});
