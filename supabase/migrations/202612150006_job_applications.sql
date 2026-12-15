-- Starlette Recruiter: candidate applications and employer applicant review
create table if not exists public.job_applications (
  id uuid primary key default gen_random_uuid(),
  job_id uuid not null references public.jobs(id) on delete cascade,
  job_seeker_user_id uuid not null references public.job_seeker_profiles(user_id) on delete cascade,
  cover_note text not null default '',
  status text not null default 'applied' check (status in ('applied','shortlisted','rejected')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique(job_id, job_seeker_user_id)
);
create index if not exists job_applications_job_id_idx on public.job_applications(job_id);
create index if not exists job_applications_candidate_idx on public.job_applications(job_seeker_user_id);
alter table public.job_applications enable row level security;
grant select, insert, update on public.job_applications to authenticated;

drop policy if exists "Candidates can read own applications" on public.job_applications;
create policy "Candidates can read own applications" on public.job_applications
for select to authenticated using (job_seeker_user_id = (select auth.uid()));

drop policy if exists "Candidates can apply to open jobs once" on public.job_applications;
create policy "Candidates can apply to open jobs once" on public.job_applications
for insert to authenticated with check (
  job_seeker_user_id = (select auth.uid())
  and exists (
    select 1 from public.profiles p
    where p.id = (select auth.uid()) and p.role = 'job_seeker' and p.account_status = 'active'
  )
  and exists (select 1 from public.jobs j where j.id = job_id and j.status = 'open')
);

drop policy if exists "Employers can read applications for own jobs" on public.job_applications;
create policy "Employers can read applications for own jobs" on public.job_applications
for select to authenticated using (
  exists (
    select 1 from public.jobs j
    join public.employer_profiles e on e.user_id = j.employer_user_id
    join public.profiles p on p.id = e.user_id
    where j.id = job_applications.job_id
      and j.employer_user_id = (select auth.uid())
      and e.approval_status = 'approved'
      and p.role = 'employer' and p.account_status = 'active'
  )
);

drop policy if exists "Employers can update application status for own jobs" on public.job_applications;
create policy "Employers can update application status for own jobs" on public.job_applications
for update to authenticated using (
  exists (
    select 1 from public.jobs j
    join public.employer_profiles e on e.user_id = j.employer_user_id
    join public.profiles p on p.id = e.user_id
    where j.id = job_applications.job_id
      and j.employer_user_id = (select auth.uid())
      and e.approval_status = 'approved'
      and p.role = 'employer' and p.account_status = 'active'
  )
) with check (
  status in ('applied','shortlisted','rejected')
  and exists (
    select 1 from public.jobs j
    join public.employer_profiles e on e.user_id = j.employer_user_id
    join public.profiles p on p.id = e.user_id
    where j.id = job_applications.job_id
      and j.employer_user_id = (select auth.uid())
      and e.approval_status = 'approved'
      and p.role = 'employer' and p.account_status = 'active'
  )
);

drop policy if exists "Employers can view profiles of applicants to own jobs" on public.job_seeker_profiles;
create policy "Employers can view profiles of applicants to own jobs"
on public.job_seeker_profiles for select to authenticated using (
  exists (
    select 1 from public.job_applications a
    join public.jobs j on j.id = a.job_id
    join public.employer_profiles e on e.user_id = j.employer_user_id
    join public.profiles p on p.id = e.user_id
    where a.job_seeker_user_id = job_seeker_profiles.user_id
      and j.employer_user_id = (select auth.uid())
      and e.approval_status = 'approved'
      and p.role = 'employer' and p.account_status = 'active'
  )
);
