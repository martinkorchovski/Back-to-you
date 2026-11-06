CREATE TABLE users
(
    id                  bigserial primary key,
    full_name           varchar(255) not null,
    email               varchar(255) not null unique,
    password            varchar(255) not null,
    phone_number        varchar(50),
    profile_picture_url varchar(500),
    role                varchar(20) not null,
    created_at          timestamp with time zone not null
);