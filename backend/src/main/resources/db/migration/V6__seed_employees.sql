-- Sample employees. The first three are linked to the demo logins (V2).

insert into employee (first_name, last_name, national_id, email, job_role, department_id, hourly_cost, hire_date,
                      active, user_account_id)
select e.first_name, e.last_name, e.national_id, e.email, e.job_role, d.id, e.hourly_cost, e.hire_date, e.active, u.id
from (values
    ('Laura', 'Gómez', '87654313W', 'laura.gomez@gep.example', 'PM', 'PMO', 48.00, date '2015-03-02', true, 'admin@gep.example'),
    ('Carlos', 'Ruiz', '14913523R', 'carlos.ruiz@gep.example', 'TEAM_LEADER', 'DEV', 45.00, date '2016-09-12', true, 'manager@gep.example'),
    ('Marta', 'López', '05826758F', 'marta.lopez@gep.example', 'DEV_SENIOR', 'DEV', 38.00, date '2019-01-14', true, 'employee@gep.example'),
    ('Javier', 'Martín', '42318168P', 'javier.martin@gep.example', 'DEV_SENIOR', 'DEV', 37.00, date '2018-05-07', true, null),
    ('Lucía', 'Sánchez', '97856803Z', 'lucia.sanchez@gep.example', 'DEV_JUNIOR', 'DEV', 24.00, date '2023-09-04', true, null),
    ('Pablo', 'Fernández', '86726013M', 'pablo.fernandez@gep.example', 'DEV_JUNIOR', 'DEV', 23.50, date '2024-02-19', true, null),
    ('Elena', 'García', '08909248Z', 'elena.garcia@gep.example', 'DEV_SENIOR', 'DEV', 39.00, date '2017-11-20', true, null),
    ('Diego', 'Moreno', '64290658T', 'diego.moreno@gep.example', 'DEV_JUNIOR', 'DEV', 25.00, date '2022-06-01', true, null),
    ('Sara', 'Jiménez', '52059293N', 'sara.jimenez@gep.example', 'DEV_SENIOR', 'DEV', 36.50, date '2020-04-15', true, null),
    ('Hugo', 'Navarro', '66538503D', 'hugo.navarro@gep.example', 'TEAM_LEADER', 'DEV', 44.00, date '2014-10-06', true, null),
    ('Carmen', 'Romero', '67991738N', 'carmen.romero@gep.example', 'QA_SENIOR', 'QA', 34.00, date '2018-02-26', true, null),
    ('Álvaro', 'Torres', '78263148J', 'alvaro.torres@gep.example', 'QA_JUNIOR', 'QA', 22.00, date '2023-03-13', true, null),
    ('Paula', 'Díaz', '50261783K', 'paula.diaz@gep.example', 'QA_JUNIOR', 'QA', 22.50, date '2024-07-01', true, null),
    ('Andrés', 'Vázquez', '54350993S', 'andres.vazquez@gep.example', 'QA_SENIOR', 'QA', 33.00, date '2019-09-23', true, null),
    ('Irene', 'Ramos', '83074228E', 'irene.ramos@gep.example', 'ANALYST', 'CONS', 40.00, date '2017-01-09', true, null),
    ('Raúl', 'Gil', '84235638R', 'raul.gil@gep.example', 'ANALYST', 'CONS', 41.50, date '2016-05-30', true, null),
    ('Nuria', 'Serrano', '92464273H', 'nuria.serrano@gep.example', 'ANALYST', 'CONS', 39.50, date '2021-10-18', true, null),
    ('Sergio', 'Molina', '50163483T', 'sergio.molina@gep.example', 'SCRUM_MASTER', 'PMO', 42.00, date '2018-08-27', true, null),
    ('Beatriz', 'Ortega', '54156718K', 'beatriz.ortega@gep.example', 'SCRUM_MASTER', 'PMO', 41.00, date '2020-01-20', true, null),
    ('Adrián', 'Delgado', '82208128X', 'adrian.delgado@gep.example', 'PM', 'PMO', 50.00, date '2013-04-08', true, null),
    ('Cristina', 'Castro', '78666763R', 'cristina.castro@gep.example', 'PM', 'PMO', 47.00, date '2019-06-03', true, null),
    ('Marcos', 'Ortiz', '53975973X', 'marcos.ortiz@gep.example', 'DEV_SENIOR', 'OPS', 37.50, date '2018-12-10', true, null),
    ('Alba', 'Rubio', '81239208B', 'alba.rubio@gep.example', 'DEV_JUNIOR', 'OPS', 24.50, date '2023-01-16', true, null),
    ('Iván', 'Marín', '72180618V', 'ivan.marin@gep.example', 'DEV_SENIOR', 'OPS', 38.50, date '2017-07-24', true, null),
    ('Silvia', 'Sanz', '08869253Q', 'silvia.sanz@gep.example', 'QA_SENIOR', 'QA', 35.00, date '2016-03-14', true, null),
    ('Rubén', 'Iglesias', '65788463E', 'ruben.iglesias@gep.example', 'DEV_JUNIOR', 'DEV', 23.00, date '2025-02-03', true, null),
    ('Natalia', 'Medina', '64321698J', 'natalia.medina@gep.example', 'ANALYST', 'CONS', 38.00, date '2022-09-12', true, null),
    ('Óscar', 'Garrido', '54153108E', 'oscar.garrido@gep.example', 'TEAM_LEADER', 'QA', 43.00, date '2015-11-02', true, null),
    ('Clara', 'Cortés', '83071743K', 'clara.cortes@gep.example', 'DEV_SENIOR', 'DEV', 37.00, date '2021-05-17', true, null),
    ('Mario', 'Castillo', '85600953J', 'mario.castillo@gep.example', 'DEV_JUNIOR', 'DEV', 24.00, date '2024-10-07', false, null),
    ('Rocío', 'Santos', '03404188G', 'rocio.santos@gep.example', 'QA_JUNIOR', 'QA', 21.50, date '2022-02-14', false, null),
    ('Tomás', 'Lozano', '28125598W', 'tomas.lozano@gep.example', 'ANALYST', 'CONS', 39.00, date '2020-11-30', true, null)
) as e (first_name, last_name, national_id, email, job_role, department_code, hourly_cost, hire_date, active,
        user_email)
join department d on d.code = e.department_code
left join user_account u on u.email = e.user_email;
