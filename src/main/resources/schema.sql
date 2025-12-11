Create table currency(
    id serial primary key,
    code varchar(3) not null unique,
    name varchar(100) not null,
    symbol varchar(10) not null
);

CREATE SEQUENCE IF NOT EXISTS currency_seq;
