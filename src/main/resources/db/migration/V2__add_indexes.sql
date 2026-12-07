create index idx_applications_status on applications (status);
create index idx_applications_company_id on applications (company_id);
create index idx_interview_rounds_application_id on interview_rounds (application_id);
create index idx_status_history_application_id on status_history (application_id);