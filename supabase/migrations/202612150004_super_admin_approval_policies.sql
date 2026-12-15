-- Super Admin approval permissions.
-- First promote the owner's existing auth account using the bootstrap SQL
-- shared separately. Do not expose this role through public sign-up.

create or replace function public.is_starlette_super_admin()
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
  select exists (
    select 1
    from public.profiles p
    where p.id = (select auth.uid())
      and p.role = 'super_admin'
      and p.account_status = 'active'
  );
$$;

revoke all on function public.is_starlette_super_admin() from public;
grant execute on function public.is_starlette_super_admin() to authenticated;

grant select, update on table public.profiles to authenticated;
grant select, update on table public.employer_profiles to authenticated;

drop policy if exists "Super admins can read all recruiter profiles" on public.profiles;
create policy "Super admins can read all recruiter profiles"
on public.profiles
for select to authenticated
using (public.is_starlette_super_admin());

drop policy if exists "Super admins can update recruiter profiles" on public.profiles;
create policy "Super admins can update recruiter profiles"
on public.profiles
for update to authenticated
using (public.is_starlette_super_admin())
with check (public.is_starlette_super_admin());

drop policy if exists "Super admins can read all employer applications" on public.employer_profiles;
create policy "Super admins can read all employer applications"
on public.employer_profiles
for select to authenticated
using (public.is_starlette_super_admin());

drop policy if exists "Super admins can review employer applications" on public.employer_profiles;
create policy "Super admins can review employer applications"
on public.employer_profiles
for update to authenticated
using (public.is_starlette_super_admin())
with check (public.is_starlette_super_admin());
