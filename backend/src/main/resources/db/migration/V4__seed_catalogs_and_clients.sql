-- Sample catalogs and clients. Rows are referenced by their unique codes, never by generated ids.

insert into department (code, name) values
    ('DEV',  'Software Development'),
    ('QA',   'Quality Assurance'),
    ('PMO',  'Project Management Office'),
    ('CONS', 'Business Consulting'),
    ('OPS',  'Operations and Infrastructure');

insert into sector (code, name) values
    ('BANKING',   'Banking'),
    ('INSURANCE', 'Insurance'),
    ('HEALTH',    'Healthcare'),
    ('RETAIL',    'Retail'),
    ('ENERGY',    'Energy'),
    ('PUBLIC',    'Public Administration'),
    ('TELCO',     'Telecommunications');

insert into activity (code, name) values
    ('TRAINING',  'Training'),
    ('MEETING',   'Internal meetings'),
    ('PRESALES',  'Presales and proposals'),
    ('ADMIN',     'Administrative tasks'),
    ('SICK',      'Sick leave');

insert into client (name, tax_id, sector_id)
select c.name, c.tax_id, s.id
from (values
    ('Banco Atlántico S.A.',         'A58102344', 'BANKING'),
    ('Caja Rural del Norte',         'B83204172', 'BANKING'),
    ('Seguros Horizonte S.A.',       'A28475614', 'INSURANCE'),
    ('Clínicas Vitalia S.L.',        'B66120981', 'HEALTH'),
    ('Hospital San Rafael',          'Q2826004J', 'HEALTH'),
    ('Supermercados Ebro S.A.',      'A73015463', 'RETAIL'),
    ('Moda Urbana S.L.',             'B44589232', 'RETAIL'),
    ('Energías Renovables Sol S.A.', 'A91827360', 'ENERGY'),
    ('Telecom Iberia S.A.',          'A66291048', 'TELCO'),
    ('Redes Conecta S.L.',           'B30752190', 'TELCO')
) as c (name, tax_id, sector_code)
join sector s on s.code = c.sector_code;
