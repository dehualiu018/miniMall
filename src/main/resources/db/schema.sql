create database if not exists mini_mall default character set utf8mb4 collate utf8mb4_general_ci;

use mini_mall;

drop table if exists mall_order_item;
drop table if exists mall_order;
drop table if exists mall_product;
drop table if exists mall_user;

create table mall_user
(
    id         bigint primary key auto_increment,
    username   varchar(50)  not null,
    phone      varchar(20)  not null,
    created_at datetime     not null default current_timestamp,
    updated_at datetime     not null default current_timestamp on update current_timestamp,
    unique key uk_user_phone (phone)
);

create table mall_product
(
    id          bigint primary key auto_increment,
    name        varchar(100)   not null,
    description varchar(255)   not null,
    price       decimal(10, 2) not null,
    stock       int            not null,
    status      tinyint        not null default 1,
    created_at  datetime       not null default current_timestamp,
    updated_at  datetime       not null default current_timestamp on update current_timestamp,
    key idx_product_status (status)
);

create table mall_order
(
    id           bigint primary key auto_increment,
    order_no     varchar(40)    not null,
    user_id      bigint         not null,
    total_amount decimal(10, 2) not null,
    status       tinyint        not null,
    created_at   datetime       not null default current_timestamp,
    updated_at   datetime       not null default current_timestamp on update current_timestamp,
    unique key uk_order_no (order_no),
    key idx_order_user_id (user_id)
);

create table mall_order_item
(
    id            bigint primary key auto_increment,
    order_id      bigint         not null,
    product_id    bigint         not null,
    product_name  varchar(100)   not null,
    product_price decimal(10, 2) not null,
    quantity      int            not null,
    total_amount  decimal(10, 2) not null,
    key idx_order_item_order_id (order_id)
);

insert into mall_product (name, description, price, stock, status)
values ('Java入门书', '适合重新熟悉Java基础', 59.90, 100, 1),
       ('机械键盘', '办公和写代码都能用', 199.00, 50, 1),
       ('无线鼠标', '轻便耐用', 89.00, 80, 1);
