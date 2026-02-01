create table todo_item
(
    id          uuid primary key,
    description varchar(1024) not null,
    status      varchar(32)   not null,
    created_at  timestamp     not null,
    due_date    timestamp,
    done_at     timestamp,
    version     bigint        not null
);

create index idx_todo_item_created_at
    on todo_item (created_at);

create index idx_todo_item_due_date
    on todo_item (due_date);

create index idx_todo_item_status_created_at
    on todo_item (status, created_at);

create table if not exists shedlock
(
    name       varchar(64)  not null,
    lock_until timestamp    not null,
    locked_at  timestamp    not null,
    locked_by  varchar(255) not null,
    primary key (name)
);