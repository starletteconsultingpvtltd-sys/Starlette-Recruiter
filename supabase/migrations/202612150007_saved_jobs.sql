-- Candidate saved jobs
create table if not exists public.saved_jobs (
    id uuid primary key default gen_random_uuid(),
    job_seeker_user_id uuid not null references public.job_seeker_profiles(user_id) on delete cascade,
    job_id uuid not null references public.jobs(id) on delete cascade,
    created_at timestamptz not null default now(),
    constraint saved_jobs_user_job_unique unique (job_seeker_user_id, job_id)
);

create index if not exists saved_jobs_candidate_created_idx
    on public.saved_jobs(job_seeker_user_id, created_at desc);

alter table public.saved_jobs enable row level security;
grant select, insert, delete on public.saved_jobs to authenticated;

drop policy if exists "Candidates read own saved jobs" on public.saved_jobs;
create policy "Candidates read own saved jobs"
on public.saved_jobs for select to authenticated
using (job_seeker_user_id = auth.uid());

drop policy if exists "Candidates save own jobs" on public.saved_jobs;
create policy "Candidates save own jobs"
on public.saved_jobs for insert to authenticated
with check (
    job_seeker_user_id = auth.uid()
    and exists (
        select 1 from public.profiles p
        where p.id = auth.uid()
          and p.role = 'job_seeker'
          and p.account_status = 'active'
    )
);

drop policy if exists "Candidates remove own saved jobs" on public.saved_jobs;
create policy "Candidates remove own saved jobs"
on public.saved_jobs for delete to authenticated
using (job_seeker_user_id = auth.uid());
