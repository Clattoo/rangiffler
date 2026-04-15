create table if not exists photo
(
    id            binary(16) primary key default (UUID_TO_BIN(UUID(), true)),
    user_id       binary(16)  not null,
    username      varchar(255) not null,
    country_code  varchar(50)  not null,
    src           longblob     not null,
    description   varchar(1000),
    created_date  timestamp    not null default current_timestamp,
    constraint uk_photo_id unique (id)
);

create table if not exists photo_like
(
    id            binary(16) primary key default (UUID_TO_BIN(UUID(), true)),
    photo_id      binary(16)   not null,
    user_id       binary(16)   not null,
    username      varchar(255) not null,
    created_date  timestamp    not null default current_timestamp,
    constraint fk_photo_like_photo foreign key (photo_id) references photo (id) on delete cascade,
    constraint uk_photo_like_photo_user unique (photo_id, user_id)
);

create index idx_photo_username_created_date on photo (username, created_date desc);
create index idx_photo_country_code on photo (country_code);
create index idx_photo_like_photo on photo_like (photo_id);
create index idx_photo_like_user on photo_like (user_id);
