# Starlette Recruiter

Android recruitment platform for Job Seekers, HR / Employers, and Super Admin.

## Brand
Starlette purple-gradient S + black wordmark, purple/white interface.

## Planned access rules
- Job Seeker: free account; resume upload optional.
- HR / Employer: registration creates a pending account. Super Admin approval is required before employer dashboard or job-posting access.
- Super Admin: manages employers, job listings, candidates, reports, categories, and platform settings.

## Build
- JDK 17
- Android Gradle Plugin 8.7.3
- Gradle 8.9+
- Android SDK 35

Run: `gradle :app:assembleDebug`

## Important
The current commit is a UI starter scaffold only. Production authentication, Supabase database, storage, Row Level Security, and Play Store signing must be implemented and tested before release.
