-- Starlette Recruiter: initial secure identity and employer approval schema
-- Run once in Supabase SQL Editor for the Starlette Recruiter project.

create extension if not exists pgcrypto;

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  email text,
  full_name text,
  role text not null check (role in ('job_seeker','employer','super_admin')),
  account_status text not null default 'active'
    check (account_status in ('active','pending','rejected','suspended')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.employer_profiles (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null unique references public.profiles(id) on delete cascade,
  company_name text,
  contact_name text,
  phone text,
  address text,
  gst_number text,
  website text,
  document_urls jsonb not null default '[]'::jsonb,
  approval_status text not null default 'pending'
    check (approval_status in ('pending','approved','rejected','suspended')),
  rejection_reason text,
  reviewed_at timestamptz,
  reviewed_by uuid references public.profiles(id),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.job_seeker_profiles (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null unique references public.profiles(id) on delete cascade,
  full_name text,
  phone text,
  city text,
  state text,
  education text,
  skills text[] not null default '{}',
  experience_years numeric(4,1) not null default 0,
  resume_url text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create or replace function public.handle_new_recruiter_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  requested_role text;
begin
  requested_role := coalesce(new.raw_user_meta_data ->> 'role', 'job_seeker');
  if requested_role not in ('job_seeker','employer') then
    requested_role := 'job_seeker';
  end if;

  insert into public.profiles (id, email, role, account_status)
  values (
    new.id,
    new.email,
    requested_role,
    case when requested_role = 'employer' then 'pending' else 'active' end
  )
  on conflict (id) do nothing;

  if requested_role = 'employer' then
    insert into public.employer_profiles (user_id, approval_status)
    values (new.id, 'pending')
    on conflict (user_id) do nothing;
  else
    insert into public.job_seeker_profiles (user_id)
    values (new.id)
    on conflict (user_id) do nothing;
  end if;

  return new;
end;
$$;

drop trigger if exists on_auth_user_created_recruiter on auth.users;
create trigger on_auth_user_created_recruiter
after insert on auth.users
for each row execute procedure public.handle_new_recruiter_user();

alter table public.profiles enable row level security;
alter table public.employer_profiles enable row level security;
alter table public.job_seeker_profiles enable row level security;

drop policy if exists "Users can read own recruiter profile" on public.profiles;
create policy "Users can read own recruiter profile"
on public.profiles for select to authenticated
using (id = (select auth.uid()));

drop policy if exists "Employers can read own employer profile" on public.employer_profiles;
create policy "Employers can read own employer profile"
on public.employer_profiles for select to authenticated
using (user_id = (select auth.uid()));

drop policy if exists "Employers can submit own employer details" on public.employer_profiles;
create policy "Employers can submit own employer details"
on public.employer_profiles for insert to authenticated
with check (user_id = (select auth.uid()) and approval_status = 'pending');

drop policy if exists "Seekers can read own profile" on public.job_seeker_profiles;
create policy "Seekers can read own profile"
on public.job_seeker_profiles for select to authenticated
using (user_id = (select auth.uid()));

drop policy if exists "Seekers can create own profile" on public.job_seeker_profiles;
create policy "Seekers can create own profile"
on public.job_seeker_profiles for insert to authenticated
with check (user_id = (select auth.uid()));

-- No client-side UPDATE policy on profiles/employer approval fields.
-- This prevents users from promoting themselves to admin or approving their employer account.
