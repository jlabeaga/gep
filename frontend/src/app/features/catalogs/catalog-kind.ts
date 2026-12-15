/** The code + name catalogs. The value is also the URL segment: /catalogs/departments. */
export const CATALOG_KINDS = ['departments', 'sectors', 'activities'] as const;

export type CatalogKind = (typeof CATALOG_KINDS)[number];

export function isCatalogKind(value: string | undefined): value is CatalogKind {
  return (CATALOG_KINDS as readonly (string | undefined)[]).includes(value);
}

export interface CatalogLabels {
  /** Page title, plural. */
  title: string;
  /** Name of one entry, used in dialogs and messages. */
  singular: string;
  icon: string;
}

export const CATALOG_LABELS: Record<CatalogKind, CatalogLabels> = {
  departments: {
    title: $localize`:@@catalog.departments:Departments`,
    singular: $localize`:@@catalog.department:Department`,
    icon: 'apartment',
  },
  sectors: {
    title: $localize`:@@catalog.sectors:Sectors`,
    singular: $localize`:@@catalog.sector:Sector`,
    icon: 'category',
  },
  activities: {
    title: $localize`:@@catalog.activities:Activities`,
    singular: $localize`:@@catalog.activity:Activity`,
    icon: 'event_note',
  },
};
