-- Allow an employer to edit only their own pending company verification form.
grant select, update on table public.employer_profiles to authenticated;

drop policy if exists "Employers can update own pending company details" on public.employer_profiles;
create policy "Employers can update own pending company details"
on public.employer_profiles
for update
to authenticated
using (
  user_id = (select auth.uid())
  and approval_status = 'pending'
)
with check (
  user_id = (select auth.uid())
  and approval_status = 'pending'
);
