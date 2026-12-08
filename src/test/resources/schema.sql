drop table if exists orders;
drop table if exists member;

create table member
(
    member_id varchar(20) not null,
    money     int         not null default 0,
    primary key (member_id)
);

create table orders
(
    id        bigint       not null auto_increment,
    item      varchar(100) not null,
    amount    int          not null default 0,
    member_id varchar(20)  null,
    primary key (id)
);
