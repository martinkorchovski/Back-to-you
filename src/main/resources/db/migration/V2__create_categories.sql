CREATE TABLE categories
(
    id   bigserial primary key,
    name varchar(100) not null unique
);

INSERT INTO categories (name) VALUES ('Accessories'),
       ('Bags & Wallets'),
       ('Clothing'),
       ('Documents & Cards'),
       ('Electronics'),
       ('Keys'),
       ('Pets'),
       ('Other');