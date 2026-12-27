alter table units add column cnpj varchar(14);

-- Existing demo data gets a sample CNPJ. Other pre-existing units can be filled
-- through the API without inventing identifiers for real establishments.
update units set cnpj = '12345678000195' where slug = 'restaurante-demo' and cnpj is null;

alter table units add constraint ck_units_cnpj_format
    check (cnpj is null or cnpj ~ '^[A-Z0-9]{12}[0-9]{2}$');
create unique index uq_units_cnpj on units (cnpj) where cnpj is not null;
