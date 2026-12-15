import { HttpContext } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  ActivitiesService,
  CatalogItemRequest,
  CatalogItemResponse,
  DepartmentsService,
  SectorsService,
} from '../../core/api';
import { CatalogKind } from './catalog-kind';

/** The operations every catalog supports, whatever its generated service. */
export interface CatalogApi {
  list(): Observable<CatalogItemResponse[]>;
  create(request: CatalogItemRequest, context?: HttpContext): Observable<CatalogItemResponse>;
  update(
    id: number,
    request: CatalogItemRequest,
    context?: HttpContext,
  ): Observable<CatalogItemResponse>;
  remove(id: number): Observable<unknown>;
}

/**
 * Adapter over the three generated services (one per backend controller), so a single page and a
 * single dialog can manage any catalog.
 */
@Injectable({ providedIn: 'root' })
export class CatalogApis {
  private readonly departments = inject(DepartmentsService);
  private readonly sectors = inject(SectorsService);
  private readonly activities = inject(ActivitiesService);

  for(kind: CatalogKind): CatalogApi {
    switch (kind) {
      case 'departments':
        return {
          list: () => this.departments.listDepartments(),
          create: (catalogItemRequest, context) =>
            this.departments.createDepartment({ catalogItemRequest }, 'body', false, { context }),
          update: (id, catalogItemRequest, context) =>
            this.departments.updateDepartment({ id, catalogItemRequest }, 'body', false, {
              context,
            }),
          remove: (id) => this.departments.deleteDepartment({ id }),
        };
      case 'sectors':
        return {
          list: () => this.sectors.listSectors(),
          create: (catalogItemRequest, context) =>
            this.sectors.createSector({ catalogItemRequest }, 'body', false, { context }),
          update: (id, catalogItemRequest, context) =>
            this.sectors.updateSector({ id, catalogItemRequest }, 'body', false, { context }),
          remove: (id) => this.sectors.deleteSector({ id }),
        };
      case 'activities':
        return {
          list: () => this.activities.listActivities(),
          create: (catalogItemRequest, context) =>
            this.activities.createActivity({ catalogItemRequest }, 'body', false, { context }),
          update: (id, catalogItemRequest, context) =>
            this.activities.updateActivity({ id, catalogItemRequest }, 'body', false, { context }),
          remove: (id) => this.activities.deleteActivity({ id }),
        };
    }
  }
}
