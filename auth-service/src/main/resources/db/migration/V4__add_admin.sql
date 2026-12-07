ALTER TABLE users
    ADD column  use_nik      VARCHAR(255),
    add column  is_admin     boolean not null default false
;