-- Initial schema. Monetary values use integer cents; timestamps retain timezone.
-- Unit-scoped relationships use composite foreign keys to reject cross-unit links.

create table organization_groups (
    id uuid primary key,
    name varchar(255),
    active boolean,
    version bigint not null default 0
);

create table units (
    id uuid primary key,
    group_id uuid,
    slug varchar(255),
    name varchar(255),
    timezone varchar(255),
    active boolean,
    version bigint not null default 0
);

create table users (
    id uuid primary key,
    email varchar(255),
    password_hash varchar(255),
    name varchar(255),
    active boolean,
    version bigint not null default 0
);

create table user_unit_roles (
    id uuid primary key,
    unit_id uuid,
    user_id uuid,
    role varchar(255),
    active boolean,
    version bigint not null default 0
);
alter table user_unit_roles add constraint uq_user_unit_roles_unit_id unique (unit_id, id);

create table user_sessions (
    id uuid primary key,
    unit_id uuid,
    user_id uuid,
    tab_id uuid,
    token_hash varchar(255),
    expires_at timestamp with time zone,
    revoked_at timestamp with time zone,
    version bigint not null default 0
);
alter table user_sessions add constraint uq_user_sessions_unit_id unique (unit_id, id);

create table dining_tables (
    id uuid primary key,
    unit_id uuid,
    label varchar(255),
    active boolean,
    version bigint not null default 0
);
alter table dining_tables add constraint uq_dining_tables_unit_id unique (unit_id, id);

create table occupancies (
    id uuid primary key,
    unit_id uuid,
    table_id uuid,
    opened_at timestamp with time zone,
    closed_at timestamp with time zone,
    version bigint not null default 0
);
alter table occupancies add constraint uq_occupancies_unit_id unique (unit_id, id);

create table tabs (
    id uuid primary key,
    unit_id uuid,
    occupancy_id uuid,
    customer_name varchar(255),
    origin_waiter_id uuid,
    status varchar(255),
    opened_at timestamp with time zone,
    closed_at timestamp with time zone,
    version bigint not null default 0
);
alter table tabs add constraint uq_tabs_unit_id unique (unit_id, id);

create table table_invites (
    id uuid primary key,
    unit_id uuid,
    table_id uuid,
    waiter_id uuid,
    token_hash varchar(255),
    expires_at timestamp with time zone,
    revoked_at timestamp with time zone,
    version bigint not null default 0
);
alter table table_invites add constraint uq_table_invites_unit_id unique (unit_id, id);

create table tab_transfers (
    id uuid primary key,
    unit_id uuid,
    tab_id uuid,
    from_occupancy_id uuid,
    to_occupancy_id uuid,
    author_id uuid,
    occurred_at timestamp with time zone,
    version bigint not null default 0
);
alter table tab_transfers add constraint uq_tab_transfers_unit_id unique (unit_id, id);

create table categories (
    id uuid primary key,
    unit_id uuid,
    name varchar(255),
    sort_order integer,
    active boolean,
    version bigint not null default 0
);
alter table categories add constraint uq_categories_unit_id unique (unit_id, id);

create table products (
    id uuid primary key,
    unit_id uuid,
    category_id uuid,
    sku varchar(255),
    name varchar(255),
    description varchar(255),
    price_cents bigint,
    promo_price_cents bigint,
    photo_key varchar(255),
    sort_order integer,
    featured boolean,
    published boolean,
    available boolean,
    version bigint not null default 0
);
alter table products add constraint uq_products_unit_id unique (unit_id, id);

create table customer_orders (
    id uuid primary key,
    unit_id uuid,
    tab_id uuid,
    status varchar(255),
    created_at timestamp with time zone,
    version bigint not null default 0
);
alter table customer_orders add constraint uq_customer_orders_unit_id unique (unit_id, id);

create table order_items (
    id uuid primary key,
    unit_id uuid,
    order_id uuid,
    product_id uuid,
    product_name varchar(255),
    unit_price_cents bigint,
    quantity integer,
    note varchar(255),
    version bigint not null default 0
);
alter table order_items add constraint uq_order_items_unit_id unique (unit_id, id);

create table item_quantity_states (
    id uuid primary key,
    unit_id uuid,
    order_item_id uuid,
    state varchar(255),
    quantity integer,
    changed_at timestamp with time zone,
    author_id uuid,
    version bigint not null default 0
);
alter table item_quantity_states add constraint uq_item_quantity_states_unit_id unique (unit_id, id);

create table service_calls (
    id uuid primary key,
    unit_id uuid,
    table_id uuid,
    tab_id uuid,
    type varchar(255),
    status varchar(255),
    assignee_id uuid,
    created_at timestamp with time zone,
    claimed_at timestamp with time zone,
    closed_at timestamp with time zone,
    version bigint not null default 0
);
alter table service_calls add constraint uq_service_calls_unit_id unique (unit_id, id);

create table item_events (
    id uuid primary key,
    unit_id uuid,
    order_item_id uuid,
    type varchar(255),
    quantity integer,
    author_id uuid,
    occurred_at timestamp with time zone,
    version bigint not null default 0
);
alter table item_events add constraint uq_item_events_unit_id unique (unit_id, id);

create table shifts (
    id uuid primary key,
    unit_id uuid,
    operator_id uuid,
    status varchar(255),
    opening_balance_cents bigint,
    opened_at timestamp with time zone,
    closed_at timestamp with time zone,
    version bigint not null default 0
);
alter table shifts add constraint uq_shifts_unit_id unique (unit_id, id);

create table cash_movements (
    id uuid primary key,
    unit_id uuid,
    shift_id uuid,
    author_id uuid,
    type varchar(255),
    amount_cents bigint,
    reason varchar(255),
    occurred_at timestamp with time zone,
    version bigint not null default 0
);
alter table cash_movements add constraint uq_cash_movements_unit_id unique (unit_id, id);

create table payments (
    id uuid primary key,
    unit_id uuid,
    shift_id uuid,
    registrar_id uuid,
    total_cents bigint,
    idempotency_key varchar(255),
    created_at timestamp with time zone,
    version bigint not null default 0
);
alter table payments add constraint uq_payments_unit_id unique (unit_id, id);

create table payment_parts (
    id uuid primary key,
    unit_id uuid,
    payment_id uuid,
    method varchar(255),
    amount_cents bigint,
    version bigint not null default 0
);
alter table payment_parts add constraint uq_payment_parts_unit_id unique (unit_id, id);

create table payment_allocations (
    id uuid primary key,
    unit_id uuid,
    payment_id uuid,
    tab_id uuid,
    amount_cents bigint,
    version bigint not null default 0
);
alter table payment_allocations add constraint uq_payment_allocations_unit_id unique (unit_id, id);

create table refunds (
    id uuid primary key,
    unit_id uuid,
    payment_id uuid,
    author_id uuid,
    amount_cents bigint,
    reason varchar(255),
    created_at timestamp with time zone,
    version bigint not null default 0
);
alter table refunds add constraint uq_refunds_unit_id unique (unit_id, id);

create table subscriptions (
    id uuid primary key,
    unit_id uuid,
    status varchar(255),
    started_at timestamp with time zone,
    ended_at timestamp with time zone,
    version bigint not null default 0
);
alter table subscriptions add constraint uq_subscriptions_unit_id unique (unit_id, id);

create table subscription_charges (
    id uuid primary key,
    unit_id uuid,
    subscription_id uuid,
    period varchar(255),
    amount_cents bigint,
    status varchar(255),
    due_at timestamp with time zone,
    paid_at timestamp with time zone,
    version bigint not null default 0
);
alter table subscription_charges add constraint uq_subscription_charges_unit_id unique (unit_id, id);

create table audit_events (
    id uuid primary key,
    unit_id uuid,
    author_id uuid,
    session_id uuid,
    operation varchar(255),
    reference_type varchar(255),
    reference_id uuid,
    changes_json varchar(255),
    occurred_at timestamp with time zone,
    version bigint not null default 0
);
alter table audit_events add constraint uq_audit_events_unit_id unique (unit_id, id);

alter table units add constraint fk_units_group_id foreign key (group_id) references organization_groups(id);
alter table user_unit_roles add constraint fk_user_unit_roles_unit_id foreign key (unit_id) references units(id);
alter table user_unit_roles add constraint fk_user_unit_roles_user_id foreign key (user_id) references users(id);
alter table user_sessions add constraint fk_user_sessions_unit_id foreign key (unit_id) references units(id);
alter table user_sessions add constraint fk_user_sessions_user_id foreign key (user_id) references users(id);
alter table user_sessions add constraint fk_user_sessions_tab_id foreign key (unit_id, tab_id) references tabs(unit_id, id);
alter table dining_tables add constraint fk_dining_tables_unit_id foreign key (unit_id) references units(id);
alter table occupancies add constraint fk_occupancies_unit_id foreign key (unit_id) references units(id);
alter table occupancies add constraint fk_occupancies_table_id foreign key (unit_id, table_id) references dining_tables(unit_id, id);
alter table tabs add constraint fk_tabs_unit_id foreign key (unit_id) references units(id);
alter table tabs add constraint fk_tabs_occupancy_id foreign key (unit_id, occupancy_id) references occupancies(unit_id, id);
alter table table_invites add constraint fk_table_invites_unit_id foreign key (unit_id) references units(id);
alter table table_invites add constraint fk_table_invites_table_id foreign key (unit_id, table_id) references dining_tables(unit_id, id);
alter table tab_transfers add constraint fk_tab_transfers_unit_id foreign key (unit_id) references units(id);
alter table tab_transfers add constraint fk_tab_transfers_tab_id foreign key (unit_id, tab_id) references tabs(unit_id, id);
alter table tab_transfers add constraint fk_tab_transfers_from_occupancy_id foreign key (unit_id, from_occupancy_id) references occupancies(unit_id, id);
alter table tab_transfers add constraint fk_tab_transfers_to_occupancy_id foreign key (unit_id, to_occupancy_id) references occupancies(unit_id, id);
alter table categories add constraint fk_categories_unit_id foreign key (unit_id) references units(id);
alter table products add constraint fk_products_unit_id foreign key (unit_id) references units(id);
alter table products add constraint fk_products_category_id foreign key (unit_id, category_id) references categories(unit_id, id);
alter table customer_orders add constraint fk_customer_orders_unit_id foreign key (unit_id) references units(id);
alter table customer_orders add constraint fk_customer_orders_tab_id foreign key (unit_id, tab_id) references tabs(unit_id, id);
alter table order_items add constraint fk_order_items_unit_id foreign key (unit_id) references units(id);
alter table order_items add constraint fk_order_items_order_id foreign key (unit_id, order_id) references customer_orders(unit_id, id);
alter table order_items add constraint fk_order_items_product_id foreign key (unit_id, product_id) references products(unit_id, id);
alter table item_quantity_states add constraint fk_item_quantity_states_unit_id foreign key (unit_id) references units(id);
alter table item_quantity_states add constraint fk_item_quantity_states_order_item_id foreign key (unit_id, order_item_id) references order_items(unit_id, id);
alter table service_calls add constraint fk_service_calls_unit_id foreign key (unit_id) references units(id);
alter table service_calls add constraint fk_service_calls_table_id foreign key (unit_id, table_id) references dining_tables(unit_id, id);
alter table service_calls add constraint fk_service_calls_tab_id foreign key (unit_id, tab_id) references tabs(unit_id, id);
alter table item_events add constraint fk_item_events_unit_id foreign key (unit_id) references units(id);
alter table item_events add constraint fk_item_events_order_item_id foreign key (unit_id, order_item_id) references order_items(unit_id, id);
alter table shifts add constraint fk_shifts_unit_id foreign key (unit_id) references units(id);
alter table cash_movements add constraint fk_cash_movements_unit_id foreign key (unit_id) references units(id);
alter table cash_movements add constraint fk_cash_movements_shift_id foreign key (unit_id, shift_id) references shifts(unit_id, id);
alter table payments add constraint fk_payments_unit_id foreign key (unit_id) references units(id);
alter table payments add constraint fk_payments_shift_id foreign key (unit_id, shift_id) references shifts(unit_id, id);
alter table payment_parts add constraint fk_payment_parts_unit_id foreign key (unit_id) references units(id);
alter table payment_parts add constraint fk_payment_parts_payment_id foreign key (unit_id, payment_id) references payments(unit_id, id);
alter table payment_allocations add constraint fk_payment_allocations_unit_id foreign key (unit_id) references units(id);
alter table payment_allocations add constraint fk_payment_allocations_payment_id foreign key (unit_id, payment_id) references payments(unit_id, id);
alter table payment_allocations add constraint fk_payment_allocations_tab_id foreign key (unit_id, tab_id) references tabs(unit_id, id);
alter table refunds add constraint fk_refunds_unit_id foreign key (unit_id) references units(id);
alter table refunds add constraint fk_refunds_payment_id foreign key (unit_id, payment_id) references payments(unit_id, id);
alter table subscriptions add constraint fk_subscriptions_unit_id foreign key (unit_id) references units(id);
alter table subscription_charges add constraint fk_subscription_charges_unit_id foreign key (unit_id) references units(id);
alter table subscription_charges add constraint fk_subscription_charges_subscription_id foreign key (unit_id, subscription_id) references subscriptions(unit_id, id);
alter table audit_events add constraint fk_audit_events_unit_id foreign key (unit_id) references units(id);

create unique index uq_units_slug on units (slug);
create unique index uq_dining_tables_unit_label on dining_tables (unit_id, label);
create unique index uq_occupancies_active_table on occupancies (unit_id, table_id) where closed_at is null;
create unique index uq_payments_idempotency on payments (unit_id, idempotency_key);
