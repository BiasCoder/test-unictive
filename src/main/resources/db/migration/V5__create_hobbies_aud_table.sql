create table hobbies_aud (
    id bigint not null,
    rev integer not null,
    revtype smallint,
    user_id bigint,
    name varchar(100),
    description varchar(255),
    created_at timestamp,
    updated_at timestamp,
    created_by varchar(100),
    updated_by varchar(100),
    primary key (id, rev),
    constraint fk_hobbies_aud_rev foreign key (rev) references revinfo(rev)
);
