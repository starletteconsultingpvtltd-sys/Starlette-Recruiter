-- Allow job seekers to update only their own profile details.
grant select, update on table public.job_seeker_profiles to authenticated;

drop policy if exists "Seekers can update own profile" on public.job_seeker_profiles;
create policy "Seekers can update own profile"
on public.job_seeker_profiles
for update
to authenticated
using (user_id = (select auth.uid()))
with check (user_id = (select auth.uid()));
