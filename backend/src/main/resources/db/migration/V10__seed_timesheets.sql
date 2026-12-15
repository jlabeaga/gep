-- Phase 5 sample data: 14 weeks of timesheets (2026-09-07 .. 2026-12-07) for every active employee,
-- generated from their assignments so that the reports of phase 6 have data to show.
--
--   * Monday to Friday, 8 hours split between the projects the employee is assigned to that week.
--   * Every other Friday, 2 of those hours go to the TRAINING activity.
--   * Employees without projects that week log PRESALES; some take a week of VACATION.
--   * Status by week: INVOICED until October, APPROVED in November, the last two weeks are
--     SUBMITTED or DRAFT (one is REJECTED), so the review screen has work to do.
--   * Approved and invoiced project lines carry the snapshot of rate and cost.
--   * ENERGY-IOT has no QA rates: the weeks of its QA employee cannot be approved, so only the last
--     two (not approved) are kept. Approving them shows the TIMESHEET_RATE_MISSING error.

create temporary table seed_week on commit drop as
select week_start::date as week_start,
       ((week_start::date - date '2026-09-07') / 7)::int as week_index
from generate_series(date '2026-09-07', date '2026-12-07', interval '7 days') as week_start;

insert into timesheet (employee_id, week_start, status)
select e.id, w.week_start,
       case
           when w.week_start < date '2026-11-02' then 'INVOICED'
           when w.week_start < date '2026-11-30' then 'APPROVED'
           when w.week_start = date '2026-11-30' then 'SUBMITTED'
           when e.id % 2 = 0 then 'SUBMITTED'
           else 'DRAFT'
       end
from employee e
cross join seed_week w
where e.active and e.hire_date <= w.week_start;

-- A third of the employees take one week of vacation (which week depends on the employee)
create temporary table seed_vacation on commit drop as
select t.id as timesheet_id
from timesheet t
join seed_week w on w.week_start = t.week_start
where t.employee_id % 3 = 0 and w.week_index = t.employee_id % 14;

-- Project lines: assignments (and projects) that cover the whole working week
insert into timesheet_line (timesheet_id, type, project_id)
select t.id, 'PROJECT', a.project_id
from timesheet t
join project_assignment a on a.employee_id = t.employee_id
join project p on p.id = a.project_id
where a.start_date <= t.week_start and (a.end_date is null or a.end_date >= t.week_start + 4)
  and p.start_date <= t.week_start and (p.end_date is null or p.end_date >= t.week_start + 4)
  and t.id not in (select timesheet_id from seed_vacation)
order by t.id, a.project_id;

-- Training on Fridays of even weeks, for those working on projects
insert into timesheet_line (timesheet_id, type, activity_id)
select t.id, 'ACTIVITY', (select id from activity where code = 'TRAINING')
from timesheet t
join seed_week w on w.week_start = t.week_start
where w.week_index % 2 = 0
  and exists (select 1 from timesheet_line l where l.timesheet_id = t.id and l.type = 'PROJECT');

-- Presales for weeks without projects (and not on vacation)
insert into timesheet_line (timesheet_id, type, activity_id)
select t.id, 'ACTIVITY', (select id from activity where code = 'PRESALES')
from timesheet t
where not exists (select 1 from timesheet_line l where l.timesheet_id = t.id)
  and t.id not in (select timesheet_id from seed_vacation);

insert into timesheet_line (timesheet_id, type)
select timesheet_id, 'VACATION' from seed_vacation;

-- Hours of each working day (Monday = 0 .. Friday = 4)
insert into timesheet_entry (line_id, work_date, hours)
select l.id, t.week_start + d.day,
       case
           when l.type = 'PROJECT' then
               (case when d.day = 4 and training.id is not null then 6.0 else 8.0 end) / projects.count
           when l.activity_id = training_activity.id then 2.0
           else 8.0
       end
from timesheet_line l
join timesheet t on t.id = l.timesheet_id
cross join generate_series(0, 4) as d (day)
cross join (select id from activity where code = 'TRAINING') as training_activity
left join timesheet_line training
       on training.timesheet_id = t.id and training.activity_id = training_activity.id
cross join lateral (
    select count(*) as count from timesheet_line pl where pl.timesheet_id = t.id and pl.type = 'PROJECT'
) as projects
where l.activity_id is distinct from training_activity.id or d.day = 4;

-- A rejected week, waiting for the employee to fix it
update timesheet
set status = 'REJECTED',
    rejection_reason = 'Wednesday was the BANK-CORE training day: please log those hours as Training.'
where week_start = date '2026-11-30'
  and employee_id = (select id from employee where email = 'javier.martin@gep.example');

-- Weeks that could never have been approved: a project line without a rate for the job role
delete from timesheet t
where t.status in ('APPROVED', 'INVOICED')
  and exists (
      select 1
      from timesheet_line l
      join employee e on e.id = t.employee_id
      where l.timesheet_id = t.id and l.type = 'PROJECT'
        and not exists (select 1 from project_rate r where r.project_id = l.project_id and r.job_role = e.job_role));

-- Snapshot of the approved and invoiced weeks
update timesheet_line l
set hourly_rate = r.hourly_rate,
    hourly_cost = e.hourly_cost
from timesheet t, employee e, project_rate r
where l.timesheet_id = t.id
  and t.status in ('APPROVED', 'INVOICED')
  and l.type = 'PROJECT'
  and e.id = t.employee_id
  and r.project_id = l.project_id
  and r.job_role = e.job_role;
