create table if not exists `user`
(
    id           binary(16)  not null default (UUID_TO_BIN(UUID())),
    username     varchar(50) not null,
    firstname    varchar(255),
    surname      varchar(255),
    avatar       longtext,
    country_code varchar(50),
    primary key (id),
    constraint uk_user_username unique (username)
);

create table if not exists friendship
(
    requester_id binary(16)   not null,
    addressee_id binary(16)   not null,
    status       varchar(20)  not null,
    created_date timestamp    not null default current_timestamp,
    primary key (requester_id, addressee_id),
    constraint ck_friendship_distinct check (requester_id <> addressee_id),
    constraint fk_friendship_requester foreign key (requester_id) references `user` (id) on delete cascade,
    constraint fk_friendship_addressee foreign key (addressee_id) references `user` (id) on delete cascade
);

create index idx_friendship_requester_status on friendship (requester_id, status);
create index idx_friendship_addressee_status on friendship (addressee_id, status);

insert into `user` (id, username, firstname, surname, avatar, country_code)
values
    (UUID_TO_BIN('1ba62f37-a3da-4e4f-ac99-40d83daa099c'), 'barsik', 'Kotik', '', 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7Z0dQAAAAASUVORK5CYII=', 'ru'),
    (UUID_TO_BIN('28d4981f-f9c0-4b21-a250-825b935910a1'), 'bee', 'Pchela', '', null, 'ru'),
    (UUID_TO_BIN('fbe8f306-4bfe-4857-b1f1-090ecf7bd589'), 'beer', 'Beer', '', null, 'ru'),
    (UUID_TO_BIN('2e4bc114-c65c-4487-9fb3-dd9da16907ce'), 'duck', 'Utochka', '', null, 'ru');

insert into friendship (requester_id, addressee_id, status)
values
    (UUID_TO_BIN('28d4981f-f9c0-4b21-a250-825b935910a1'), UUID_TO_BIN('1ba62f37-a3da-4e4f-ac99-40d83daa099c'), 'PENDING'),
    (UUID_TO_BIN('fbe8f306-4bfe-4857-b1f1-090ecf7bd589'), UUID_TO_BIN('1ba62f37-a3da-4e4f-ac99-40d83daa099c'), 'FRIEND'),
    (UUID_TO_BIN('1ba62f37-a3da-4e4f-ac99-40d83daa099c'), UUID_TO_BIN('2e4bc114-c65c-4487-9fb3-dd9da16907ce'), 'PENDING');
