import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { MAT_ICON_DEFAULT_OPTIONS } from '@angular/material/icon';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { provideApi } from './core/api';
import { authInterceptor, errorInterceptor, loadingInterceptor } from './core/http/interceptors';

/**
 * Application-wide providers (the standalone replacement of the old AppModule).
 */
export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    // withComponentInputBinding: route params, query params and resolved data are bound to
    // component inputs with the same name, e.g. `id = input<string>()` receives `/employees/:id`.
    provideRouter(routes, withComponentInputBinding()),
    // Order matters: requests pass loading → auth → error; responses come back in reverse.
    provideHttpClient(withInterceptors([loadingInterceptor, authInterceptor, errorInterceptor])),
    // Base path of the generated OpenAPI client: '' means same origin (proxied to the backend
    // by proxy.conf.json in development and by nginx in the container).
    provideApi(''),
    // <mat-icon> uses the Material Symbols font loaded in index.html
    { provide: MAT_ICON_DEFAULT_OPTIONS, useValue: { fontSet: 'material-symbols-outlined' } },
  ],
};
