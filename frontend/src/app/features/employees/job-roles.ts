import { JobRole } from '../../core/api';

export const JOB_ROLE_LABELS: Record<JobRole, string> = {
  DEV_JUNIOR: $localize`:@@jobRole.DEV_JUNIOR:Junior developer`,
  DEV_SENIOR: $localize`:@@jobRole.DEV_SENIOR:Senior developer`,
  QA_JUNIOR: $localize`:@@jobRole.QA_JUNIOR:Junior QA`,
  QA_SENIOR: $localize`:@@jobRole.QA_SENIOR:Senior QA`,
  ANALYST: $localize`:@@jobRole.ANALYST:Analyst`,
  SCRUM_MASTER: $localize`:@@jobRole.SCRUM_MASTER:Scrum master`,
  TEAM_LEADER: $localize`:@@jobRole.TEAM_LEADER:Team leader`,
  PM: $localize`:@@jobRole.PM:Project manager`,
};

/** In the order of the enum, for selects. */
export const JOB_ROLES = Object.values(JobRole);
