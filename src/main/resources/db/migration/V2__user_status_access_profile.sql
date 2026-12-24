alter table users add column status varchar(255);
update users set status = case when active = true then 'ACTIVE' else 'INACTIVE' end;
alter table users alter column status set not null;
alter table users drop column active;

alter table users add column access_profile varchar(255) not null default 'EMPLOYEE';
alter table users alter column access_profile drop default;

alter table users add constraint ck_users_status check (status in ('ACTIVE', 'INACTIVE'));
alter table users add constraint ck_users_access_profile check (access_profile in ('EMPLOYEE', 'ADMIN', 'OWNER'));
create unique index uq_users_email_lower on users (lower(email));
