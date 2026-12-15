import { EnvironmentProviders, Provider } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideApi } from '../app/core/api';

/**
 * HttpClient backed by HttpTestingController, with the generated API client configured as in the
 * app (relative URLs such as `/api/auth/login`).
 */
export function provideHttpTesting(): (Provider | EnvironmentProviders)[] {
  return [provideHttpClient(), provideHttpClientTesting(), provideApi('')];
}
