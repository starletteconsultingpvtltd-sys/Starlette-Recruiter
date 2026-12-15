-- Starlette Recruiter: employer job posting and management
create table if not exists public.jobs (
  id uuid primary key default gen_random_uuid(),
  employer_user_id uuid not null references public.profiles(id) on delete cascade,
  title text not null,
  description text not null,
  location text not null,
  employment_type text not null default 'Full-time'
    check (employment_type in ('Full-time','Part-time','Contract','Internship')),
  salary_min numeric(12,2),
  salary_max numeric(12,2),
  openings integer not null default 1 check (openings > 0),
  experience_required text,
  qualification text,
  skills jsonb not null default '[]'::jsonb,
  status text not null default 'open' check (status in ('open','closed')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists jobs_employer_user_id_idx on public.jobs(employer_user_id);
create index if not exists jobs_status_created_at_idx on public.jobs(status, created_at desc);

alter table public.jobs enable row level security;
grant select, insert, update, delete on public.jobs to authenticated;

drop policy if exists "Authenticated users can read jobs" on public.jobs;
create policy "Authenticated users can read jobs"
on public.jobs for select to authenticated using (true);

drop policy if exists "Approved employers can create own jobs" on public.jobs;
create policy "Approved employers can create own jobs"
on public.jobs for insert to authenticated
with check (
  employer_user_id = (select auth.uid())
  and exists (
    select 1 from public.employer_profiles e
    join public.profiles p on p.id = e.user_id
    where e.user_id = (select auth.uid())
      and e.approval_status = 'approved'
      and p.role = 'employer'
      and p.account_status = 'active'
  )
);

drop policy if exists "Approved employers can update own jobs" on public.jobs;
create policy "Approved employers can update own jobs"
on public.jobs for update to authenticated
using (
  employer_user_id = (select auth.uid())
  and exists (
    select 1 from public.employer_profiles e
    join public.profiles p on p.id = e.user_id
    where e.user_id = (select auth.uid())
      and e.approval_status = 'approved'
      and p.role = 'employer'
      and p.account_status = 'active'
  )
)
with check (
  employer_user_id = (select auth.uid())
  and exists (
    select 1 from public.employer_profiles e
    join public.profiles p on p.id = e.user_id
    where e.user_id = (select auth.uid())
      and e.approval_status = 'approved'
      and p.role = 'employer'
      and p.account_status = 'active'
  )
);

drop policy if exists "Approved employers can delete own jobs" on public.jobs;
create policy "Approved employers can delete own jobs"
on public.jobs for delete to authenticated
using (
  employer_user_id = (select auth.uid())
  and exists (
    select 1 from public.employer_profiles e
    join public.profiles p on p.id = e.user_id
    where e.user_id = (select auth.uid())
      and e.approval_status = 'approved'
      and p.role = 'employer'
      and p.account_status = 'active'
  )
);
