import { HttpTestingController } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpTesting } from '../../../../testing/http-testing';
import { ClientList } from './client-list';

const CLIENTS = [
  {
    id: 1,
    name: 'Banco Atlántico S.A.',
    taxId: 'A58102344',
    sectorId: 1,
    sectorName: 'Banking',
    version: 0,
  },
  {
    id: 2,
    name: 'Clínicas Vitalia S.L.',
    taxId: 'B66120981',
    sectorId: 2,
    sectorName: 'Healthcare',
    version: 0,
  },
  {
    id: 3,
    name: 'Hospital San Rafael',
    taxId: 'Q2826004J',
    sectorId: 2,
    sectorName: 'Healthcare',
    version: 0,
  },
];

describe('ClientList', () => {
  let fixture: ComponentFixture<ClientList>;
  let element: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({ providers: [provideHttpTesting()] });
    fixture = TestBed.createComponent(ClientList);
    element = fixture.nativeElement;
    TestBed.tick();
    TestBed.inject(HttpTestingController).expectOne('/api/clients').flush(CLIENTS);
    await fixture.whenStable();
  });

  async function search(text: string): Promise<void> {
    const input = element.querySelector<HTMLInputElement>('.search input')!;
    input.value = text;
    input.dispatchEvent(new Event('input'));
    await fixture.whenStable();
  }

  const rows = () => element.querySelectorAll('tr[mat-row]');

  it('lists the clients with their sector', () => {
    expect(rows()).toHaveLength(3);
    expect(rows()[0].textContent).toContain('Banking');
  });

  it('filters by name ignoring case and accents', async () => {
    await search('CLINICAS');

    expect(rows()).toHaveLength(1);
    expect(rows()[0].textContent).toContain('Vitalia');
  });

  it('filters by sector and tax id too', async () => {
    await search('health');
    expect(rows()).toHaveLength(2);

    await search('q2826');
    expect(rows()).toHaveLength(1);
  });

  it('says so when nothing matches', async () => {
    await search('nothing like this');

    expect(rows()).toHaveLength(0);
    expect(element.textContent).toContain('No client matches the search');
  });
});
