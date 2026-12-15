-- Sample projects, rates and assignments.

insert into project (code, name, client_id, start_date, end_date)
select p.code, p.name, c.id, p.start_date, p.end_date
from (values
    ('BANK-CORE',   'Core banking modernization',  'A58102344', date '2025-01-07', null::date),
    ('BANK-MOBILE', 'Mobile banking app',          'B83204172', date '2025-06-02', date '2026-12-31'),
    ('INS-CLAIMS',  'Claims management portal',    'A28475614', date '2024-09-02', null),
    ('HEALTH-EHR',  'Electronic health records',   'B66120981', date '2025-03-03', null),
    ('HOSP-SCHED',  'Surgery scheduling',          'Q2826004J', date '2026-01-12', date '2026-12-31'),
    ('RETAIL-ECOM', 'E-commerce replatforming',    'A73015463', date '2025-02-03', null),
    ('ENERGY-IOT',  'Smart meter analytics',       'A91827360', date '2025-10-06', null),
    ('TELCO-BSS',   'Billing system migration',    'A66291048', date '2024-05-06', date '2025-12-31')
) as p (code, name, tax_id, start_date, end_date)
join client c on c.tax_id = p.tax_id;

-- Each project applies a multiplier to a base price list. ENERGY-IOT has no QA rates on purpose:
-- timesheets of QA people on that project cannot be approved until an administrator adds them.
insert into project_rate (project_id, job_role, hourly_rate)
select p.id, r.job_role, round(r.base_rate * m.multiplier, 2)
from project p
join (values
    ('BANK-CORE', 1.10), ('BANK-MOBILE', 1.05), ('INS-CLAIMS', 1.00), ('HEALTH-EHR', 0.95),
    ('HOSP-SCHED', 0.90), ('RETAIL-ECOM', 1.00), ('ENERGY-IOT', 1.15), ('TELCO-BSS', 1.00)
) as m (code, multiplier) on m.code = p.code
cross join (values
    ('DEV_JUNIOR', 35.0), ('DEV_SENIOR', 55.0), ('QA_JUNIOR', 32.0), ('QA_SENIOR', 48.0),
    ('ANALYST', 60.0), ('SCRUM_MASTER', 62.0), ('TEAM_LEADER', 70.0), ('PM', 80.0)
) as r (job_role, base_rate)
where not (p.code = 'ENERGY-IOT' and r.job_role like 'QA_%');

insert into project_assignment (project_id, employee_id, start_date, end_date)
select p.id, e.id, a.start_date, a.end_date
from (values
    ('marta.lopez@gep.example',      'BANK-CORE',   date '2025-01-07', null::date),
    ('marta.lopez@gep.example',      'HEALTH-EHR',  date '2025-03-03', null),
    ('carlos.ruiz@gep.example',      'BANK-CORE',   date '2025-01-07', null),
    ('laura.gomez@gep.example',      'INS-CLAIMS',  date '2024-09-02', null),
    ('javier.martin@gep.example',    'BANK-CORE',   date '2025-01-07', null),
    ('lucia.sanchez@gep.example',    'BANK-MOBILE', date '2025-06-02', date '2026-12-31'),
    ('pablo.fernandez@gep.example',  'BANK-MOBILE', date '2025-06-02', date '2026-12-31'),
    ('elena.garcia@gep.example',     'INS-CLAIMS',  date '2024-09-02', null),
    ('diego.moreno@gep.example',     'RETAIL-ECOM', date '2025-02-03', null),
    ('sara.jimenez@gep.example',     'HEALTH-EHR',  date '2025-03-03', null),
    ('hugo.navarro@gep.example',     'RETAIL-ECOM', date '2025-02-03', null),
    ('carmen.romero@gep.example',    'BANK-CORE',   date '2025-01-07', null),
    ('alvaro.torres@gep.example',    'RETAIL-ECOM', date '2025-02-03', null),
    ('paula.diaz@gep.example',       'ENERGY-IOT',  date '2025-10-06', null),
    ('andres.vazquez@gep.example',   'INS-CLAIMS',  date '2024-09-02', null),
    ('irene.ramos@gep.example',      'HEALTH-EHR',  date '2025-03-03', null),
    ('raul.gil@gep.example',         'BANK-CORE',   date '2025-01-07', null),
    ('nuria.serrano@gep.example',    'HOSP-SCHED',  date '2026-01-12', date '2026-12-31'),
    ('sergio.molina@gep.example',    'BANK-MOBILE', date '2025-06-02', date '2026-12-31'),
    ('beatriz.ortega@gep.example',   'HEALTH-EHR',  date '2025-03-03', null),
    ('adrian.delgado@gep.example',   'BANK-CORE',   date '2025-01-07', null),
    ('cristina.castro@gep.example',  'RETAIL-ECOM', date '2025-02-03', null),
    ('marcos.ortiz@gep.example',     'ENERGY-IOT',  date '2025-10-06', null),
    ('alba.rubio@gep.example',       'ENERGY-IOT',  date '2025-10-06', null),
    ('ivan.marin@gep.example',       'TELCO-BSS',   date '2024-05-06', date '2025-12-31'),
    ('ivan.marin@gep.example',       'HOSP-SCHED',  date '2026-01-12', date '2026-12-31'),
    ('silvia.sanz@gep.example',      'HOSP-SCHED',  date '2026-01-12', date '2026-12-31'),
    ('ruben.iglesias@gep.example',   'BANK-CORE',   date '2025-02-03', null),
    ('natalia.medina@gep.example',   'RETAIL-ECOM', date '2025-02-03', null),
    ('oscar.garrido@gep.example',    'INS-CLAIMS',  date '2024-09-02', null),
    ('clara.cortes@gep.example',     'HEALTH-EHR',  date '2025-03-03', null),
    ('mario.castillo@gep.example',   'TELCO-BSS',   date '2024-10-07', date '2025-12-31'),
    ('rocio.santos@gep.example',     'TELCO-BSS',   date '2024-05-06', date '2025-12-31'),
    ('tomas.lozano@gep.example',     'ENERGY-IOT',  date '2025-10-06', null)
) as a (email, project_code, start_date, end_date)
join employee e on e.email = a.email
join project p on p.code = a.project_code;
