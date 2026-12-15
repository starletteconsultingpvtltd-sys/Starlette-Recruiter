-- Starlette Recruiter: least-privilege column updates
-- Prevent clients from changing identity, ownership, or application data fields
-- through broad table-level UPDATE grants.

revoke update on table public.profiles from authenticated;
grant update (account_status) on table public.profiles to authenticated;

revoke update on table public.employer_profiles from authenticated;
grant update (
  company_name,
  contact_name,
  phone,
  address,
  gst_number,
  website,
  document_urls,
  approval_status,
  rejection_reason,
  reviewed_at,
  reviewed_by
) on table public.employer_profiles to authenticated;

revoke update on table public.job_applications from authenticated;
grant update (status) on table public.job_applications to authenticated;
