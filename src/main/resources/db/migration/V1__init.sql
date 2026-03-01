CREATE TABLE IF NOT EXISTS clients
(
    id               SERIAL PRIMARY KEY,
    client_system_id VARCHAR(255) UNIQUE NOT NULL,
    name             VARCHAR(255)        NOT NULL,
    storage_path     VARCHAR(500)        NOT NULL,
    password         VARCHAR(255)        NOT NULL,
    role             VARCHAR(255)        NOT NULL,
    status           VARCHAR(50),
    created_at       TIMESTAMP(6) DEFAULT NOW(),
    updated_at       TIMESTAMP(6) DEFAULT NOW(),
    deleted_at       TIMESTAMP(6)
);

CREATE TABLE client_access_logs
(
    id         SERIAL PRIMARY KEY,
    client_id  INTEGER NOT NULL REFERENCES clients (id) ON DELETE CASCADE,
    action     VARCHAR(50),
    ip_address VARCHAR(50),
    success    BOOLEAN,
    message    VARCHAR(1000),
    created_at TIMESTAMP(6) DEFAULT NOW()
);

CREATE TABLE stored_files
(
    id                   SERIAL PRIMARY KEY,
    client_id            bigint        NOT NULL,
    directory_id         bigint        NOT NULL,
    original_filename    VARCHAR(255)  NOT NULL,
    stored_filename      VARCHAR(255)  NOT NULL,
    content_type         VARCHAR(255)  NOT NULL,
    size                 BIGINT,
    path                 VARCHAR(1000) NOT NULL,
    uploaded_at          TIMESTAMP(6) DEFAULT NOW(),
    deleted              BOOLEAN      DEFAULT false,
    deleted_at           TIMESTAMP(6)
);

CREATE TABLE directories
(
    id         bigint primary key generated always as identity,
    client_id  bigint       not null,
    name       varchar(255) not null,
    system     boolean      not null default false,
    deleted    boolean      not null default false,
    created_at timestamp    not null,

    constraint fk_directory_client
        foreign key (client_id) references clients (id),

    constraint uq_client_directory_name
        unique (client_id, name)
);


CREATE TABLE refresh_tokens
(
    id         bigserial primary key,
    client_id  bigint    not null,
    token      text      not null unique,
    expires_at timestamp not null,
    revoked    boolean   not null default false,
    created_at timestamp not null default now()
);