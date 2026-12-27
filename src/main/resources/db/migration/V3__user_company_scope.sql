alter table users add column group_id uuid;
alter table users add column unit_id uuid;

alter table users add constraint fk_users_group_id
    foreign key (group_id) references organization_groups(id);
alter table users add constraint fk_users_unit_id
    foreign key (unit_id) references units(id);

alter table users add constraint ck_users_company_scope check (
    (access_profile = 'OWNER' and group_id is not null and unit_id is null)
    or (access_profile = 'EMPLOYEE' and unit_id is not null and group_id is null)
    or (access_profile = 'ADMIN' and group_id is null and unit_id is null)
);
